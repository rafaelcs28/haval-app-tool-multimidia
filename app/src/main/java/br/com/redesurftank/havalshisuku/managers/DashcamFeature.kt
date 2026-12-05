package br.com.redesurftank.havalshisuku.managers

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import br.com.redesurftank.App
import br.com.redesurftank.havalshisuku.models.SharedPreferencesKeys
import java.io.File

/**
 * The whole dashcam feature (owner, 2026-12-05): gallery tab, camera automation, stamping,
 * charging pause, GPS/car trails and the status the themes and the 3D card read. It belongs to
 * the owner's car (its camera, its Wi-Fi), so another car's install starts with it off and the
 * Dashcam tab hidden; Configurações > Recursos & integração turns it on.
 *
 * The first read decides the default and stores it: on if this install already used the dashcam
 * (any dashcam preference or state, or saved clips), off on a fresh install.
 */
object DashcamFeature {
    private const val PREFS = "haval_prefs"

    /** Compose reads this, so the menu and the screens follow a change at once. */
    val enabledState = mutableStateOf(false)
    @Volatile private var loaded = false

    @JvmStatic
    fun isEnabled(): Boolean {
        if (!loaded) load()
        return enabledState.value
    }

    @JvmStatic
    @Synchronized
    fun setEnabled(enabled: Boolean) {
        prefs().edit().putBoolean(SharedPreferencesKeys.ENABLE_DASHCAM_FEATURE.key, enabled).apply()
        enabledState.value = enabled
        loaded = true
    }

    @Synchronized
    private fun load() {
        if (loaded) return
        val p = prefs()
        val key = SharedPreferencesKeys.ENABLE_DASHCAM_FEATURE.key
        val value = if (p.contains(key)) {
            p.getBoolean(key, false)
        } else {
            val used = usedBefore(App.getDeviceProtectedContext(), p)
            p.edit().putBoolean(key, used).apply()
            used
        }
        enabledState.value = value
        loaded = true
    }

    /** Evidence that this install already ran the dashcam: then it stays on after the update. */
    private fun usedBefore(context: Context, p: android.content.SharedPreferences): Boolean {
        if (p.all.keys.any { it.startsWith("enableDashcam") || it.startsWith("dashcamStation") }) return true
        val state = context.getSharedPreferences(DashcamGalleryRepository.STATE_PREFS, Context.MODE_PRIVATE)
        if (state.all.isNotEmpty()) return true
        return runCatching {
            val app = App.getContext()
            val dirs = listOfNotNull(app.getExternalFilesDir("Dashcam"), File(app.filesDir, "Dashcam"))
            dirs.any { it.isDirectory && (it.list()?.isNotEmpty() == true) }
        }.getOrDefault(false)
    }

    private fun prefs() = App.getDeviceProtectedContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
