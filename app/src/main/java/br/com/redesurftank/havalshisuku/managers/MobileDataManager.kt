package br.com.redesurftank.havalshisuku.managers

import android.app.usage.NetworkStatsManager
import android.content.Context
import android.content.SharedPreferences
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.NetworkCapabilities
import android.net.TrafficStats
import android.util.Log
import br.com.redesurftank.App
import br.com.redesurftank.havalshisuku.models.SharedPreferencesKeys
import br.com.redesurftank.havalshisuku.utils.ShizukuUtils
import java.util.Calendar
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Controle dos dados MÓVEIS (4G) do carro. O usuário roteia tudo por WiFi (Starlink/celular) e não
 * quer que a multimídia gaste o pacote com apps em segundo plano.
 *
 * Modelo: um MASTER (isControlEnabled) liga/desliga todo o controle. Com ele ligado, um conjunto de
 * REGRAS (OR) decide se o 4G da tela fica cortado — tudo converge no avaliador central
 * [computeDesiredBlocked], que aplica `svc data disable/enable` conforme o estado desejado. Enquanto
 * bloqueado, o corte e reaplicado para neutralizar reativacoes de 4G feitas pelo hotspot/OEM:
 *   a) manual (corta agora, independente do resto)
 *   b) por consumo (>= teto no ciclo)
 *   c) quando conectado ao WiFi
 *   d) quando no Android Auto/CarPlay (projeção)
 *
 * COMO O CORTE É FEITO: nesta central o 4G não é telefonia da própria tela — é a rede "Mobile"
 * que o TBOX entrega pela vlan13. `svc data disable` responde ok e não corta nada (medido no carro
 * em 2026-11-22: mobile_data seguiu 1 e a rede Mobile seguiu conectada). Por isso o corte é um
 * firewall (chain `impulse_mobile_block` em OUTPUT e FORWARD, via Shizuku root) que recusa a saída
 * pela interface Mobile, liberando só a sub-rede do próprio TBOX (funções do carro). O estado é
 * VERIFICADO no sistema ([isBlockEnforced]); sem root o app diz que não consegue cortar, em vez
 * de mostrar o 4G como cortado.
 *
 * Contador: uso móvel no ciclo (dia de renovação configurável) via NetworkStatsManager; fallback pra
 * TrafficStats acumulado quando o NSM não estiver disponível. (A fatura inclui o TBOX, que a tela não
 * mede — o contador é só a fatia da multimídia.)
 */
object MobileDataManager {
    private const val TAG = "MobileDataManager"
    private const val MB = 1024L * 1024L
    private const val DAY_MS = 24L * 60L * 60L * 1000L
    const val DEFAULT_PLAN_MB = 3000
    const val MIN_PLAN_MB = 500
    const val MAX_PLAN_MB = 10000
    const val PLAN_STEP_MB = 500

    internal enum class OwnedBlockAction { NONE, DISABLE, ENABLE }

    private val worker by lazy {
        Executors.newSingleThreadExecutor { runnable ->
            Thread(runnable, "MobileDataGuard").apply { isDaemon = true }
        }
    }
    private val recomputeScheduled = AtomicBoolean(false)
    private val recomputeAgain = AtomicBoolean(false)

    private fun prefs(): SharedPreferences =
            App.getDeviceProtectedContext().getSharedPreferences("haval_prefs", Context.MODE_PRIVATE)

    // ================= Master + regras (toggles) =================
    fun isControlEnabled(): Boolean =
            prefs().getBoolean(SharedPreferencesKeys.MOBILE_DATA_CONTROL_ENABLED.key, false)
    fun setControlEnabled(enabled: Boolean) {
        prefs().edit()
            .putBoolean(SharedPreferencesKeys.MOBILE_DATA_CONTROL_ENABLED.key, enabled)
            .apply()
        ServiceManager.getInstance().onMobileDataControlChanged(enabled)
        ensureUsageStatsPermission(App.getContext())
        recomputeAndApply(App.getContext())
    }

    /** (a) Bloqueio manual imediato. */
    fun isManualBlock(): Boolean =
            prefs().getBoolean(SharedPreferencesKeys.BLOCK_CAR_MOBILE_DATA.key, false)
    fun setManualBlock(b: Boolean) = setRule(SharedPreferencesKeys.BLOCK_CAR_MOBILE_DATA.key, b)

    /** (b) Bloqueio por consumo (>= teto no ciclo). */
    fun isAutoblockEnabled(): Boolean =
            prefs().getBoolean(SharedPreferencesKeys.MOBILE_DATA_AUTOBLOCK.key, false)
    fun setAutoblockEnabled(b: Boolean) = setRule(SharedPreferencesKeys.MOBILE_DATA_AUTOBLOCK.key, b)

    /**
     * (b') Teto liberado aos poucos: uma fração igual do teto por dia do ciclo, acumulada.
     * Desligado por padrão. Dono, 2026-12-10: com 3 GB no mês, o dia 1 começa com ~100 MB, o dia 2
     * passa a ~200 MB e assim por diante, sem precisar mexer no teto à mão; num mês de 31 dias o
     * teto não pode acabar no dia 30, então a divisão é pelos dias reais do ciclo.
     */
    fun isAutoblockProgressive(): Boolean =
            prefs().getBoolean(SharedPreferencesKeys.MOBILE_DATA_AUTOBLOCK_PROGRESSIVE.key, false)
    fun setAutoblockProgressive(b: Boolean) =
            setRule(SharedPreferencesKeys.MOBILE_DATA_AUTOBLOCK_PROGRESSIVE.key, b)

    /** (c) Bloquear quando conectado ao WiFi. */
    fun isBlockOnWifi(): Boolean =
            prefs().getBoolean(SharedPreferencesKeys.MOBILE_DATA_BLOCK_ON_WIFI.key, false)
    fun setBlockOnWifi(b: Boolean) = setRule(SharedPreferencesKeys.MOBILE_DATA_BLOCK_ON_WIFI.key, b)

    /** (d) Bloquear quando no Android Auto/CarPlay. */
    fun isBlockOnProjection(): Boolean =
            prefs().getBoolean(SharedPreferencesKeys.MOBILE_DATA_BLOCK_ON_PROJECTION.key, false)
    fun setBlockOnProjection(b: Boolean) = setRule(SharedPreferencesKeys.MOBILE_DATA_BLOCK_ON_PROJECTION.key, b)

    private fun setRule(key: String, value: Boolean) {
        prefs().edit().putBoolean(key, value).apply()
        ensureUsageStatsPermission(App.getContext())
        recomputeAndApply(App.getContext())
    }

    // ================= Estado de runtime (WiFi / projeção) =================
    /** WiFi é a rede ativa (default)? No caso do carro, quando a Starlink/celular está no ar, ela é a default. */
    fun isWifiConnected(context: Context): Boolean = try {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val net = cm?.activeNetwork
        val caps = if (net != null) cm.getNetworkCapabilities(net) else null
        caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
    } catch (t: Throwable) {
        false
    }

    /** AA ou CarPlay projetando em qualquer display (main 0 ou cluster 3). */
    fun isProjectionActive(): Boolean = try {
        DisplayAppLauncher.isProjectionMirrorOnDisplay(0) || DisplayAppLauncher.isProjectionMirrorOnDisplay(3)
    } catch (t: Throwable) {
        false
    }

    // ================= Avaliador central =================
    /** Regra que está cortando o 4G agora (pra UI), ou null se não está cortado. */
    fun blockReason(context: Context): String? {
        if (!isControlEnabled()) return null
        if (isManualBlock()) return "manual"
        if (isAutoblockEnabled() &&
                getMobileUsedMbThisCycle(context, System.currentTimeMillis()) >= getAutoblockThresholdMb())
            return if (isAutoblockProgressive()) "consumo do dia" else "consumo"
        if (isBlockOnWifi() && isWifiConnected(context)) return "WiFi"
        if (isBlockOnProjection() && isProjectionActive()) return "AA/CarPlay"
        return null
    }

    fun computeDesiredBlocked(context: Context): Boolean = blockReason(context) != null

    @Volatile private var lastAppliedBlock: Boolean? = null

    /** Resultado verificado do último corte pedido: null = nada pedido. */
    @Volatile private var lastEnforced: Boolean? = null
    @Volatile private var lastEnforceError: String? = null

    /** O corte pedido está de fato aplicado no sistema? null quando nenhuma regra pede corte. */
    fun isBlockEnforced(): Boolean? = lastEnforced

    /** Motivo de o corte não estar aplicado (ex.: "sem_root"), ou null. */
    fun blockEnforceError(): String? = lastEnforceError

    private const val CHAIN = "impulse_mobile_block"

    internal fun decideOwnedBlockActionForTest(
        desiredBlocked: Boolean,
        disabledByApp: Boolean,
        lastApplied: Boolean?,
        reassertBlock: Boolean = false
    ): OwnedBlockAction = when {
        // O hotspot/OEM pode religar o 4G sem alterar nossa memoria. Reemitir DISABLE e seguro e
        // necessario enquanto uma regra continua bloqueando; ownership segue persistido pelo app.
        desiredBlocked && (reassertBlock || !disabledByApp || lastApplied != true) ->
            OwnedBlockAction.DISABLE
        !desiredBlocked && disabledByApp -> OwnedBlockAction.ENABLE
        else -> OwnedBlockAction.NONE
    }

    /** Reavalia regras; enquanto bloqueado, reafirma o corte no boot/toggles/WiFi/tether/periódico. */
    fun recomputeAndApply(context: Context) {
        val appContext = context.applicationContext
        recomputeAgain.set(true)
        if (!recomputeScheduled.compareAndSet(false, true)) return
        worker.execute {
            try {
                do {
                    recomputeAgain.set(false)
                    try {
                        applyMobileData(computeDesiredBlocked(appContext))
                    } catch (e: Throwable) {
                        Log.w(TAG, "recomputeAndApply falhou: ${e.message}")
                    }
                } while (recomputeAgain.get())
            } finally {
                recomputeScheduled.set(false)
                if (recomputeAgain.get()) recomputeAndApply(appContext)
            }
        }
    }

    @Synchronized
    private fun applyMobileData(block: Boolean) {
        val disabledByApp = prefs().getBoolean(
            SharedPreferencesKeys.MOBILE_DATA_DISABLED_BY_APP.key,
            false
        )
        val action = decideOwnedBlockActionForTest(
            block,
            disabledByApp,
            lastAppliedBlock,
            reassertBlock = true
        )
        if (action == OwnedBlockAction.NONE) {
            if (!block) {
                lastEnforced = null
                lastEnforceError = null
            }
            return
        }
        try {
            val disabling = action == OwnedBlockAction.DISABLE
            val error = applyFirewallBlock(disabling)
            lastEnforced = if (disabling) error == null else null
            lastEnforceError = if (disabling) error else null
            if (error != null) {
                Log.e(TAG, "Corte do 4G não aplicado: $error")
                return
            }
            prefs().edit()
                .putBoolean(SharedPreferencesKeys.MOBILE_DATA_DISABLED_BY_APP.key, disabling)
                .apply()
            val changed = lastAppliedBlock != block || disabledByApp != disabling
            lastAppliedBlock = block
            if (changed) {
                Log.w(TAG, "Dado movel do carro -> ${if (disabling) "BLOQUEADO" else "liberado"}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Falha ao aplicar dado movel", e)
        }
    }

    /** Interface e sub-rede (CIDR) da rede Mobile, lidas do sistema; fallback vlan13. */
    private fun mobileInterface(): Pair<String, String?> {
        try {
            val cm = App.getContext().getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            if (cm != null) {
                for (net in cm.allNetworks) {
                    val caps = cm.getNetworkCapabilities(net) ?: continue
                    if (!caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) continue
                    val lp: LinkProperties = cm.getLinkProperties(net) ?: continue
                    val iface = lp.interfaceName ?: continue
                    val v4 = lp.linkAddresses.firstOrNull { it.address is java.net.Inet4Address }
                    val cidr = v4?.let { subnetCidr(it.address.address, it.prefixLength) }
                    if (isSafeIface(iface)) return iface to cidr
                }
            }
        } catch (t: Throwable) {
            Log.w(TAG, "mobileInterface: ${t.message}")
        }
        return "vlan13" to null
    }

    internal fun isSafeIface(name: String): Boolean = name.matches(Regex("[A-Za-z0-9_.-]{1,15}"))

    /** Endereço de rede em notação CIDR, ex.: 172.16.13.0/24. */
    internal fun subnetCidr(address: ByteArray, prefix: Int): String? {
        if (address.size != 4 || prefix !in 8..32) return null
        var value = 0L
        for (b in address) value = (value shl 8) or (b.toLong() and 0xff)
        val mask = if (prefix == 0) 0L else (0xffffffffL shl (32 - prefix)) and 0xffffffffL
        val net = value and mask
        return "${(net shr 24) and 0xff}.${(net shr 16) and 0xff}.${(net shr 8) and 0xff}.${net and 0xff}/$prefix"
    }

    /** Script idempotente que liga (ou desliga) o firewall do 4G e imprime FIREWALL_OK se confere. */
    internal fun firewallScript(block: Boolean, iface: String, tboxCidr: String?): String {
        val jumps = "for t in OUTPUT FORWARD; do " +
            "while iptables -D \$t -j $CHAIN 2>/dev/null; do :; done; " +
            "while ip6tables -D \$t -j $CHAIN 2>/dev/null; do :; done; done; "
        if (!block) {
            return jumps +
                "iptables -F $CHAIN 2>/dev/null; iptables -X $CHAIN 2>/dev/null; " +
                "ip6tables -F $CHAIN 2>/dev/null; ip6tables -X $CHAIN 2>/dev/null; " +
                "iptables -C OUTPUT -j $CHAIN 2>/dev/null && exit 1; echo FIREWALL_OK"
        }
        val allowTbox = if (tboxCidr != null) "iptables -A $CHAIN -o $iface -d $tboxCidr -j RETURN; " else ""
        val intact = "iptables -C OUTPUT -j $CHAIN 2>/dev/null && iptables -C FORWARD -j $CHAIN 2>/dev/null && " +
            "iptables -S $CHAIN 2>/dev/null | grep -q -- '-o $iface -j REJECT'"
        return "[ \"\$(id -u)\" = 0 ] || { echo NOT_ROOT; exit 2; }; " +
            // Já aplicado (reafirmação a cada 15 s): não mexe, para não abrir brecha ao recriar.
            "if $intact; then echo FIREWALL_OK; exit 0; fi; " +
            "iptables -N $CHAIN 2>/dev/null; iptables -F $CHAIN; " +
            allowTbox +
            "iptables -A $CHAIN -o $iface -j REJECT; " +
            "ip6tables -N $CHAIN 2>/dev/null; ip6tables -F $CHAIN; " +
            "ip6tables -A $CHAIN -o $iface -j REJECT; " +
            jumps +
            "for t in OUTPUT FORWARD; do iptables -I \$t 1 -j $CHAIN; ip6tables -I \$t 1 -j $CHAIN; done; " +
            "iptables -C OUTPUT -j $CHAIN && iptables -C FORWARD -j $CHAIN && " +
            "iptables -S $CHAIN | grep -q -- '-o $iface -j REJECT' && echo FIREWALL_OK"
    }

    /** Aplica/retira o corte; null = conferido no sistema, senão o motivo da falha. */
    private fun applyFirewallBlock(block: Boolean): String? {
        // svc data continua sendo emitido (inofensivo; numa central com telefonia própria ajuda).
        ShizukuUtils.runCommandAndGetOutput(arrayOf("svc", "data", if (block) "disable" else "enable"))
        val (iface, cidr) = mobileInterface()
        val output = ShizukuUtils.runCommandAndGetOutput(arrayOf("sh", "-c", firewallScript(block, iface, cidr)))
        val lines = output.lineSequence().map { it.trim() }.toList()
        return when {
            lines.any { it == "FIREWALL_OK" } -> null
            lines.any { it == "NOT_ROOT" } -> "sem_root"
            else -> "firewall_nao_confirmado"
        }
    }

    // ================= Telemetria OEM (DataTrack -> nuvem) =================
    private const val DATATRACK_PKG = "com.beantechs.datatrackservice"

    fun isDatatrackBlocked(): Boolean =
            prefs().getBoolean(SharedPreferencesKeys.BLOCK_DATATRACK_TELEMETRY.key, false)

    fun setDatatrackBlocked(blocked: Boolean) {
        prefs().edit().putBoolean(SharedPreferencesKeys.BLOCK_DATATRACK_TELEMETRY.key, blocked).apply()
        applyDatatrackState()
    }

    /**
     * Congela/reativa o servico OEM de telemetria (com.beantechs.datatrackservice -> nuvem) via Shizuku.
     * Reversivel (pm enable). O impacto sobre remoto/OTA e outros consumidores OEM ainda precisa
     * de validacao fisica; por isso o estado default permanece totalmente inerte.
     */
    fun applyDatatrackState() {
        worker.execute { applyDatatrackStateBlocking() }
    }

    @Volatile private var lastAppliedDatatrackBlock: Boolean? = null

    @Synchronized
    private fun applyDatatrackStateBlocking() {
        val block = isDatatrackBlocked()
        val disabledByApp = prefs().getBoolean(
            SharedPreferencesKeys.DATATRACK_DISABLED_BY_APP.key,
            false
        )
        val action = decideOwnedBlockActionForTest(block, disabledByApp, lastAppliedDatatrackBlock)
        if (action == OwnedBlockAction.NONE) return
        try {
            val disabling = action == OwnedBlockAction.DISABLE
            if (!runVerifiedDatatrackCommand(disabling)) {
                Log.e(TAG, "Falha ao confirmar estado real do DataTrack")
                return
            }
            prefs().edit()
                .putBoolean(SharedPreferencesKeys.DATATRACK_DISABLED_BY_APP.key, disabling)
                .apply()
            lastAppliedDatatrackBlock = block
            Log.w(TAG, "Telemetria DataTrack -> ${if (disabling) "CONGELADA" else "reativada"}")
        } catch (e: Exception) {
            Log.e(TAG, "Falha ao aplicar estado do DataTrack", e)
        }
    }

    private fun runVerifiedDatatrackCommand(block: Boolean): Boolean {
        val packageLine = "package:$DATATRACK_PKG"
        val command = if (block) {
            "pm disable-user --user 0 $DATATRACK_PKG >/dev/null && " +
                "am force-stop $DATATRACK_PKG && " +
                "pm list packages -d | grep -qx '$packageLine' && echo DATATRACK_APPLIED"
        } else {
            "pm enable $DATATRACK_PKG >/dev/null && " +
                "! pm list packages -d | grep -qx '$packageLine' && echo DATATRACK_APPLIED"
        }
        val output = ShizukuUtils.runCommandAndGetOutput(arrayOf("sh", "-c", command))
        return output.lineSequence().any { it.trim() == "DATATRACK_APPLIED" }
    }

    // ================= Config (teto / ciclo) =================
    fun getCycleDay(): Int =
            prefs().getInt(SharedPreferencesKeys.MOBILE_DATA_CYCLE_DAY.key, 1).coerceIn(1, 31)
    /** Teto absoluto (MB) da MULTIMÍDIA (esta tela) em que o auto-bloqueio dispara (default 2 GB). */
    fun getAutoblockCapMb(): Int =
            prefs().getInt(SharedPreferencesKeys.MOBILE_DATA_AUTOBLOCK_CAP_MB.key, 2048).coerceAtLeast(0)
    /**
     * Limiar do auto-bloqueio = teto absoluto da tela. NÃO é % da linha: o eSIM fica no TBOX e a
     * multimídia é só um dos consumidores (via vlan13); a fatura inclui o TBOX, que a tela não mede.
     */
    fun getAutoblockThresholdMb(nowMillis: Long = System.currentTimeMillis()): Int =
            if (isAutoblockProgressive())
                progressiveThresholdMb(
                    getPlanMb(), getCycleStartMillis(nowMillis), nowMillis, getCycleLengthDays(nowMillis)
                )
            else getAutoblockCapMb()

    /** Quantos dias tem o ciclo atual (28 a 31), do dia de renovação até a véspera do próximo. */
    fun getCycleLengthDays(nowMillis: Long): Int {
        val start = getCycleStartMillis(nowMillis)
        val cal = Calendar.getInstance()
        cal.timeInMillis = start
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.add(Calendar.MONTH, 1)
        cal.set(Calendar.DAY_OF_MONTH, minOf(getCycleDay(), cal.getActualMaximum(Calendar.DAY_OF_MONTH)))
        // Meio-dia de folga: uma virada de horário de verão não muda a contagem.
        return ((cal.timeInMillis - start + DAY_MS / 2) / DAY_MS).toInt().coerceIn(28, 31)
    }

    /** Plano de dados do carro (MB) que a liberação diária divide pelos dias do ciclo (default 3.000). */
    fun getPlanMb(): Int =
            prefs().getInt(SharedPreferencesKeys.MOBILE_DATA_PLAN_MB.key, DEFAULT_PLAN_MB).coerceIn(MIN_PLAN_MB, MAX_PLAN_MB)

    fun setPlanMb(mb: Int) {
        prefs().edit().putInt(SharedPreferencesKeys.MOBILE_DATA_PLAN_MB.key, mb.coerceIn(MIN_PLAN_MB, MAX_PLAN_MB)).apply()
        recomputeAndApply(App.getContext())
        ConnectivityStatusManager.notifyChanged(App.getContext())
    }

    /** O total do ciclo que vale agora: o plano na liberação diária, senão o teto. */
    fun getCycleLimitMb(): Int = if (isAutoblockProgressive()) getPlanMb() else getAutoblockCapMb()

    /** Dia do ciclo, começando em 1 no dia de renovação. */
    internal fun cycleDayNumber(cycleStartMillis: Long, nowMillis: Long): Int =
            ((nowMillis - cycleStartMillis).coerceAtLeast(0L) / DAY_MS).toInt() + 1

    /**
     * Teto do dia no modo progressivo: cada dia do ciclo libera teto ÷ [cycleDays] e o que não foi
     * gasto continua valendo. O teto inteiro só fica disponível no último dia do ciclo, tenha ele
     * 28, 30 ou 31 dias; nunca passa do teto.
     */
    internal fun progressiveThresholdMb(capMb: Int, cycleStartMillis: Long, nowMillis: Long, cycleDays: Int): Int {
        val days = cycleDays.coerceAtLeast(1)
        val day = cycleDayNumber(cycleStartMillis, nowMillis).coerceAtMost(days)
        return (capMb.coerceAtLeast(0).toLong() * day / days).toInt()
    }

    /** Altera o teto do auto-bloqueio (MB) — reavalia na hora e avisa o EcoTrip. Pro comando remoto. */
    fun setAutoblockCapMb(mb: Int) {
        prefs().edit().putInt(SharedPreferencesKeys.MOBILE_DATA_AUTOBLOCK_CAP_MB.key, mb.coerceAtLeast(0)).apply()
        recomputeAndApply(App.getContext())
        ConnectivityStatusManager.notifyChanged(App.getContext())
    }

    /** Altera o dia de renovação do ciclo (1-31) — reavalia e avisa o EcoTrip. */
    fun setCycleDay(day: Int) {
        prefs().edit().putInt(SharedPreferencesKeys.MOBILE_DATA_CYCLE_DAY.key, day.coerceIn(1, 31)).apply()
        recomputeAndApply(App.getContext())
        ConnectivityStatusManager.notifyChanged(App.getContext())
    }

    // ================= Ciclo (dia de renovação configurável) =================
    /** Início do ciclo atual (dia de renovação, 00:00), em millis. */
    fun getCycleStartMillis(nowMillis: Long): Long {
        val day = getCycleDay()
        val cal = Calendar.getInstance()
        cal.timeInMillis = nowMillis
        val today = cal.get(Calendar.DAY_OF_MONTH)
        // se hoje ainda nao chegou no dia de renovacao, o ciclo comecou no mes passado
        if (today < day) cal.add(Calendar.MONTH, -1)
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH) // ex.: dia 31 em fev -> ultimo dia
        cal.set(Calendar.DAY_OF_MONTH, minOf(day, maxDay))
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    /** Tag do ciclo (ex.: "2026-7"), pra saber quando resetar o acumulador do fallback. */
    fun getCycleTag(nowMillis: Long): String {
        val cal = Calendar.getInstance()
        cal.timeInMillis = getCycleStartMillis(nowMillis)
        return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH) + 1}"
    }

    // ================= Uso =================
    /** Bytes moveis usados no ciclo. NetworkStatsManager (por range); fallback TrafficStats acumulado. */
    fun getMobileUsedBytesThisCycle(context: Context, nowMillis: Long): Long {
        val start = getCycleStartMillis(nowMillis)
        try {
            val nsm = context.getSystemService(Context.NETWORK_STATS_SERVICE) as? NetworkStatsManager
            if (nsm != null) {
                val bucket = nsm.querySummaryForDevice(
                        ConnectivityManager.TYPE_MOBILE, null, start, nowMillis)
                if (bucket != null) {
                    val total = bucket.rxBytes + bucket.txBytes
                    if (total >= 0) return total
                }
            }
        } catch (e: Throwable) {
            Log.w(TAG, "NetworkStatsManager indisponivel (${e.message}); fallback TrafficStats")
        }
        return getTrafficStatsAccumBytes(nowMillis)
    }

    fun getMobileUsedMbThisCycle(context: Context, nowMillis: Long): Long =
            getMobileUsedBytesThisCycle(context, nowMillis) / MB

    /** Acumula deltas do TrafficStats movel entre chamadas (robusto a reboot), resetando por ciclo. */
    @Synchronized
    fun getTrafficStatsAccumBytes(nowMillis: Long): Long {
        val p = prefs()
        val cycleTag = getCycleTag(nowMillis)
        var accum = p.getLong(SharedPreferencesKeys.MOBILE_DATA_TRAFFIC_ACCUM_BYTES.key, 0L)
        var last = p.getLong(SharedPreferencesKeys.MOBILE_DATA_TRAFFIC_LAST_READING.key, -1L)
        if (p.getString(SharedPreferencesKeys.MOBILE_DATA_TRAFFIC_CYCLE_TAG.key, "") != cycleTag) {
            accum = 0L
            last = -1L
        }
        val rx = TrafficStats.getMobileRxBytes()
        val tx = TrafficStats.getMobileTxBytes()
        val current = if (rx < 0 || tx < 0) -1L else rx + tx // UNSUPPORTED em alguns aparelhos
        if (current >= 0) {
            if (last in 0..current) accum += (current - last) // delta normal
            else if (last > current) accum += current // reboot (contador do SO zerou)
            last = current
        }
        p.edit()
                .putString(SharedPreferencesKeys.MOBILE_DATA_TRAFFIC_CYCLE_TAG.key, cycleTag)
                .putLong(SharedPreferencesKeys.MOBILE_DATA_TRAFFIC_ACCUM_BYTES.key, accum)
                .putLong(SharedPreferencesKeys.MOBILE_DATA_TRAFFIC_LAST_READING.key, last)
                .apply()
        return accum
    }

    /** Concede a permissao de uso de rede via Shizuku (pro NetworkStatsManager). Best-effort. */
    fun ensureUsageStatsPermission(context: Context) {
        if (!isControlEnabled() || !isAutoblockEnabled()) return
        val pkg = context.packageName
        worker.execute {
            try {
                ShizukuUtils.runCommandAndGetOutput(arrayOf("appops", "set", pkg, "GET_USAGE_STATS", "allow"))
                ShizukuUtils.runCommandAndGetOutput(arrayOf("pm", "grant", pkg, "android.permission.PACKAGE_USAGE_STATS"))
                ShizukuUtils.runCommandAndGetOutput(arrayOf("pm", "grant", pkg, "android.permission.READ_NETWORK_USAGE_HISTORY"))
            } catch (e: Exception) {
                Log.w(TAG, "ensureUsageStatsPermission: ${e.message}")
            }
        }
    }
}
