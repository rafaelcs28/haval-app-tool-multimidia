## 2026-12-18 — ApexGT navigation card below its header; two stale CI tests

- `TbtHostCardPolicy`: Topo takes the theme's `<TurnByTurn x/y>` (ApexGT 130, the others 80). Tests: `check-cluster-visibility.mjs` loads `getBarInsets`; `MainScreenGate` fake and assertion in `scripts/virtual-cluster-tests`.
- Validated: `:app:testDebugUnitTest` 1271 tests, 11 failed (the 10 Windows-only CarPlay ones and `SteeringWheelNativeConfigSourceContractTest`, a source hash; the local `ServiceManager.java` has CRLF, and the CI unit tests pass), 1 skipped. On an LF copy with JDK 17: `npm run check` and the virtual cluster suite (6 tests, 15 host cases) pass. Temporary emulator with sample guidance: card top 130 on ApexGT, 80 on Default and Minimalist. Not tried on the car.

## 2026-12-18 — Tank size changes reach an open cluster

- `InstrumentProjector2.kt`: the two tank keys added to the preference listener's list. No theme, bridge or contract change.
- Validated: `ClusterPreferenceListenerTest` fails without the fix and passes with it; `:app:testDebugUnitTest` 1270 tests, 10 failed (the same Windows-only CarPlay ones), 1 skipped; 48 -> 44 L live on a temporary emulator with fake data. Not tried on the car.

## 2026-12-18 — Tank size sent to the themes (`fuelTankLiters`)

- New additive `control()` key, default 60 L; Default 1.4.55, Minimalist 1.0.17 and ApexGT 1.0.22 compute litres from it, like the dashboard card. `fuelVolumeLiters` and the message 113 curve of PR #29 removed. Unrecognised models: 60 L.
- Validated: with the speed fallback below, `:app:testDebugUnitTest` 1268 tests, 10 failed (the same Windows-only CarPlay ones), 1 skipped; `:app:assembleDebug` OK (`-x installCarPlayAgentDependencies`); the three theme builds; ApexGT checks; theme checks 10 of 11 (`check-cluster-visibility` fails as on plain v10). Built Default and Minimalist opened in a browser at 60, 55 and an invalid size. Not tried on the car.

## 2026-12-18 — One speed source; "Ajuste de velocidade" removed

- The car's gauge speed (FDBus, PR #30) replaces the 1.07 formula in the cluster, v1.0 themes (through the bridge), HUD arcs, radar and dashboard. The old 1.07 formula stays only as the fallback while FDBus is missing or late. No theme or contract change for speed. Default bundle rebuilt for the fuel litres of PR #29.
- Validated: `:app:testDebugUnitTest` 1264 tests, 10 failed (`CarPlayBootstrapRootTest` and `CarPlaySafetyPublicationGateTest`, which need `/bin/sh`; Windows only), 1 skipped; `:app:assembleDebug` OK (`-x installCarPlayAgentDependencies`); Default `npm run build`. Theme checks: `check-cluster-visibility` (`getBarInsets`) and `check-ac-focus-themes` (pinned theme versions) fail the same on plain v10. Not tried on the car.

## 2026-12-18 — Minimalist 1.0.16: Mostrar has two options; guide lines retried sooner

- Mostrar: Neste menu / Sempre only, greyed out unless centred (curves and blind spot removed, `cameraTriggers.js` deleted). Guide lines: `GuideLinesTool` repeats the write, `CameraGuideLines.retryDelayMs` retries a failure after 1 s three times; `camera_guide_lines` logs `tries` and `sinceWantedMs`.
- Validated: `check-minimalist-camera.mjs`, `CameraGuideLinesTest`, `CameraViewTest`, `CompatTranslationLayerTest`, `:app:assembleDebug` (`-x installCarPlayAgentDependencies`), theme `npm run build`. Installed on the car 2026-12-18 (parked); owner tested; no reverse manoeuvre read yet.

## 2026-12-14 — First fuel-door press after a start now raises the INFO

- The alarm list is read at start, so the side camera hides for the car's fuel-door popup. No theme or bridge change.
- Validated: `RefuelReadyAlertTest` OK (`-x installCarPlayAgentDependencies`). Not checked on the car by this session.

## 2026-12-14 — The warning badge follows the car's own card

- ClusterService callback messages 141 + 74 say when the car has a warning card up. They now drive `isWarningActive`; the CAN key rules stay as the fallback while the car's state is unknown. Rule, evidence, limits: `docs/architecture/cluster-warning-visibility.md`.
- The fuel-door popup reads the white INFO on every press, not only the first of a trip: a climbing unlock % right after the car's card marks it (`watchCarCardForRefuel`, `RefuelReadyAlert.isReleasing`).
- Files: `RefuelReadyAlert.kt` + test, `projectors/CarWarningCard.kt` (new, 8 tests), `ServiceManager.java`, `ServiceManagerEventType.java`, `InstrumentProjector2.kt`. No theme or bridge change.
- Validated: `CarWarningCardTrackerTest`, `ClusterWarningPolicyTest`, `RefuelReadyAlertTest` (42/42) and `:app:assembleDebug`. Installed 18:38 and 18:43 in P; the owner saw the badge match the car's card every time, then fuel INFO and door WARN. The log agrees (7 cards).

## 2026-12-14 — Camera guide lines kept in reverse and on the 360° view

- `CameraGuideLines.wanted` now also shows the lines in R and while the cluster camera is `birdseye`/`full`; `ClusterCameraHost` reports the view. No theme or bridge change.
- Validated: `CameraGuideLinesTest` 3/3 and `:app:assembleDebug` OK (`-x installCarPlayAgentDependencies`). Installed 17:59 in P; lines seen on the 360° view.

## 2026-12-18 - CarPlay/Waze: nome de rua longo nao encolhe a seta

- Cluster: cartao cresce ate 640 px (era 485) na mesma escala; a altura define o tamanho. HUD: pecas (seta, distancia,
  rua, "em seguida") dimensionadas separadamente; linha longa ajustada ou omitida abaixo de 0.5x.
- Testes: check-host-tbt-card 13/13, CarPlayTurnCardPolicyTest 12, HudPictureTest 7, HudOverlayModelTest 28. Nao instalado.

## 2026-12-15 - CarPlay/Waze: tamanho do cartao no cluster e no HUD

- Dono: cartao do cluster grande demais para o conteudo; HUD pequeno, depois grande. So layout (vaos medidos, nada lido):
  `CarPlayTurnCardPolicy.compact` (cluster) e `stacked` (HUD: seta sobre distancia, "em seguida" embaixo, ate 0.8x).
- Testes: CarPlayTurnCardPolicyTest 11, HudPictureTest 5, HudOverlayModelTest 28 ok; build debug ok. Instalado 00:05,
  visto no carro parado com o Waze. No v10.

## 2026-12-14 - CarPlay: cartao de manobra do Waze ao lado do mapa e no HUD (instalado 18:27, sem teste com iPhone)

- O iPhone aceitou duas telas extras na mesma sessao (carro, 09:55, parado): mapa 1920x720 e cartao de manobra 640x240.
- Helper nativo: `card=1`, um canal por tela (stream, socket, key frame). Recusa do iPhone tira primeiro o cartao.
- HUD: a mesma imagem no lugar da seta/distancia (`HudOverlayController.onPicture`, `picturePlacement`), so sem
  orientacao com dados e sem radar; segue a cor do texto do HUD.
- Decoder: guarda os quadros desde o ultimo key frame (a 1a versao perdia quadro a 40 ms e o cartao ficava vazio).
  Replay da captura real no hardware do carro, processo separado: ok a 5/33/40/200 ms.
- App: `CarPlayTurnCard` + `CarPlayTurnCardPolicy`; so quando o app de navegacao nao manda dados (Waze). Desenho no card
  do host (`setPicture`), abaixo de radar e de orientacao com dados.
- Validacao: build debug ok em copia limpa (HEAD e258bffa + esta mudanca); 1226 testes, 11 falhas ja conhecidas no
  Windows (CarPlayBootstrapRootTest, CarPlaySafetyPublicationGateTest, SteeringWheelNativeConfigSourceContractTest); `check-host-tbt-card.mjs` 12/12.
  Render do card sobre a captura real do D3. App instalado no carro 18:27; falta o teste com o iPhone.

## 2026-12-14 — Modo Concessionária now turns off the HUD and the radar alert

- Bug: the mode kept `hudPreset` (a string) and `radarEnabled` (no `ENABLE_` prefix), so the HUD overlay and radar stayed on.
- Fix (`StealthModeManager`): both are switched off on enter and applied live; restored on exit; re-applied at boot for a car already in the mode (`enforceOffState`, called from `ServiceManager` before HUD/radar start). `HudOverlayController.setConfig` now also stops the map feed when nothing is wanted.
- Validated: `assembleDebug` OK (`-x installCarPlayAgentDependencies`); unit tests 1215 run, 11 failed (CarPlay shell tests needing `/bin/sh`, 1 source-hash test on a `ServiceManager` slice not edited). Not installed on the car.

## 2026-12-12 — Camera night: shadows never darker than the camera

- `GlFanout` fxBody: SCI gain floored at 1 for dark pixels (smoothstep 0.25–0.5). Owner found the night picture too dark.
- Validated: camera tests 14/14, assembleDebug OK; car GPU harness on 4 frames from tonight's drive: 25th percentile back to camera level; installed 19:50 in P, no crash.

## 2026-12-12 — CarPlay: guidance requested at route start, like the OEM app

- `CarPlayGuidanceRequest` (new), `CarPlayNavigationMonitor`: register when the phone starts navigating, leave when it stops; 3 s probe on connect. Experiment for Waze turn data.
- Validated: unit tests (CarPlay, NavigationOwnership, AA cluster), `:app:assembleDebug` OK; installed 20:15 in P. Waze still sends no turns, with and without the cluster display.
- Not verified: Google/Apple Maps guidance with this change.

## 2026-12-12 — CarPlay: cluster map for apps that send no route guidance (Waze)

- `CarPlayNavigationAppState` (new), `CarPlayNavigationMonitor` (OEM `onAppStatesChanged`), `CarPlayMapDemandPolicy`/`CarPlayClusterController`: the D3 map opens on guidance or on CarPlay's own navigation state. HUD, TBT card, themes, bridge and Android Auto unchanged.
- Validated: 156 unit tests (CarPlay, NavigationOwnership, AA cluster), `:app:assembleDebug` OK (`-x installCarPlayAgentDependencies`). Not installed; not verified: that Waze sets the state, whose map the stream shows.

## 2026-12-12 — Camera guide lines hidden while Impulse streams the camera

- New `streams/CameraGuideLines.kt`, `streams/GuideLinesTool.java` (root app_process helper), hook in `ImpulseStreams`, proguard keep, `CameraGuideLinesTest` (2 tests).
- Validated: camera tests 14/14, assembleDebug OK; installed 19:04 in P; on the car: hide while streaming, show when the 360° screen opened (0.8 s), hide when it closed.
- Not verified: real reverse; release build.

## 2026-12-12 — Camera sharpening level "forte" as default

- `GlFanout`: SHARPEN 3.5, overshoot 0.10, LOCAL_CONTRAST 0.4 (8 extra taps). Owner's pick over "muito forte". Docs: `docs/architecture/camera-vision.md`.
- Validated: CameraVisionMathTest 12/12, assembleDebug OK; car GPU harness render matches the prototype, picture ~15–16 ms; installed 14:16 in P, no Impulse crash, live picture crisper.
- Known: thin dark edge beside the camera's yellow guide line at night. Not yet seen live at night.

## 2026-12-12 — Camera: denoise + sharpening day/night, mild day contrast

- `GlFanout` (`CLEAN_FN`, `uGamma`), `CameraVeil` (day veil, `dayGamma`), `CameraVisionMathTest` (12 tests). Docs: `docs/architecture/camera-vision.md`.
- Validated: `:app:testDebugUnitTest --tests '*CameraVisionMathTest*'` 12/12, `:app:assembleDebug` OK; car GPU harness on 2 night + 2 day frames; GPU time measured (night ≈ 22–25 ms of 33). Installed 2026-12-12 13:41 in P, no Impulse crash.
- Not verified: live at night or on a dull day.

## 2026-11-21 — 74162 pausa opcional da dashcam durante recarga

Adicionada opção desativada por padrão para pausar a dashcam HiSilicon quando a
recarga está ativa e o veículo está parado. Implementação valida estado antes/depois,
preserva pausa manual, nunca pausa emergência, retoma somente pausa própria e tenta
novamente após falhas. Estado de propriedade não entra em backup. TDD RED comprovado;
Debug e Release final no SSD externo do Mac Mini passaram JVM, native, R8, lint e
assinatura. OTA 74162 publicada, validada e instalada sem reboot. Teste físico pendente.

## 2026-11-18 — 74161 corrige agendamento automático da cortina

Aplicada correção própria sobre a 160 em vez do merge direto do PR upstream #173.
No boot, a antecipação só ocorre quando READY já estava ativo ao armar; READY detectado
depois ainda recebe 20 segundos de estabilização. Falhas temporárias de temperatura
não consomem mais toda a janela. Fechamento mantém prioridade durante sobreposição de
horários. A atuação verificada e os oito retries existentes foram preservados.

TDD RED no commit `1d7123dc`; Debug/JVM GREEN no commit `35bd8b2a`. Release 74161
assinada no SSD externo do Mac Mini: 83 tarefas PASS em 5m10s. Publicados APK,
checksums e metadados; certificado, download público integral, SHA-256
`d0e216f0b5d1b9164d38432cebf6216544f2b0affc070f73a64de4f79598e816`, tamanho
104474415 e manifesto OTA foram verificados. Validação física no veículo pendente.

## 2026-11-15 — preparação da 160 com entrega real dos temas

Confirmado que a 159 já inclui o PR #167 e o fix HUD do PR #168. O problema estava
na distribuição: APK e catálogo público mantinham versões antigas, impedindo update.
Portado o fix/testes do #168 para a fonte CarPlay atual e alinhados os pacotes em
Default 1.4.49, Minimalist 1.0.9 e ApexGT 1.0.18. Apex e catálogo completo passam;
build assinado e publicação OTA permanecem pendentes.

## 2026-11-15 — integração seletiva do Netseek v10

Base sincronizada com o merge `1934f646` do GitHub do proprietário. Em vez de mesclar
todo o histórico v10/v9 divergente, foram cherry-picked os seis commits novos após o
último sync: defaults e pedido do mapa AA, fundo Minimalist, recuperação/hold da
sessão AA, ApexGT 1.0.17 com TBT e modos de projeção, e limite de altura do diálogo do
launcher. Artefatos Default/ApexGT foram reconstruídos pelas fontes e bridge1.0.2 foi
preservada. Corrigidas duas expectativas stale de versão 1.0.16 nos checks ApexGT.
Minimalist foi elevado de 1.0.8 para 1.0.9 porque seu novo fundo depende do mecanismo
de atualização dinâmica por versão; fonte, pacote e expectativa de teste foram alinhados.

ApexGT `npm run check` PASS; catálogo completo `npm run check` PASS, com46 cenários
de foco AC. `git diff --check` PASS. Mac Mini não iniciou o build porque o digest de
controle ainda não está allowlisted; branch publicada e PR #7 aberto como draft.
Nenhum fallback local, APK, release, merge ou ação no veículo.

## 2026-11-02 — adoção limitada do vibe-coding-toolkit

Aplicado somente o subconjunto compatível com o Haval Impulse: documentos canônicos
de produto/onboarding/design/qualidade/setup, README portátil, entrada do Claude,
workflow de sessão corrigido e política Mac Mini explicitada. Instaladas localmente,
com lockfile, seis skills selecionadas: gh-fix-ci, differential-review, Supabase
Postgres, web design, writing e find-skills. Context7 foi sugerido, mas conexão no
cliente permanece não confirmada. A memória `.ai-context` foi preservada e o topo foi
atualizado com o estado real da `.153`: bridge automática READY, Surface 1920x720,
zero packets/IDRs/codec/render e próximo teste armado antes da conexão do iPhone.

Comparação de instruções: baseline0/5, candidato5/5. Links Markdown, frontmatter das
skills, symlinks relativos, listagem Codex e cinco links Claude, além de
`git diff --check`, PASS. A suíte
portátil `cluster-widgets npm run check` também PASS, incluindo46 cenários globais de
foco AC. A skill `writing-guidelines` foi executada como revisão e levou à inclusão
de resumos objetivos nas novas páginas; as outras cinco foram somente instaladas.
Nenhum Gradle/build Android, veículo, serviço externo, commit, push ou publicação
foi executado.

## 2026-11-02 — recover interrupted CarPlay loader preflight

Real74152 boot proved the loader environment, hashes and Frida17.5.2 probe valid,
but the root control channel timed out at final receipt publication. This left the
boot/revision preflight directory without success.json; every manual retry entered
adopt-existing and failed immediately. Recovery now removes only five known regular,
root-owned mode400 incomplete leaves, refuses symlinks/unknown files, recreates the
mode700 directory and reruns the immutable probe. Existing success receipts remain
untouched. Final receipt publication alone receives a bounded30s timeout. Portable
lifecycle guards43PASS; full JVM/Release and physical retry pending Mini/new build.

## 2026-11-01 — clean-map pipeline trace and bounded active freshness grace

Joint Codex/Claude review accepted the Binder `TF_ACCEPT_FDS` correction and found
two still-conflated failures after Surface grant: a transient stale task snapshot and
missing native frames. Added strict-admission/active-only freshness grace, preserving
immediate AA/safety/slot/fresh-negative retirement. Added payload-free, power-of-two
native milestones from OEM getter through MediaCodec render plus app TextureView
presentation, with forced terminal collection into persistent diagnostics. Slow AM
reads use start timestamps, publish unknown after 1s and rest 100ms. Native ASan/
UBSan routing tests, 15 OEM modes, portable endpoint tests, pure policy javac and the
AA/CarPlay regression lock pass. Full JVM/Android Debug remains pending Mac Mini.

## 2026-10-27 — 149 cold direct-arm source implementation

Fresh no-phone boot evidence showed DCM active128/state4 despite no CP/AA visual and
no bridge. Exact APK constants identify this as USB Android Auto/CONNECTED, so it is
not safe to globally whitelist. Added a cold-only admission: exact cold OEM identity
and fresh visual absence may arm without DCM quiescence; every warm restart retains
the prior DCM/BT requirement. Added short-lived identity/ticket-bound cold safety
packets and distinct root verification. Warm interception remains forbidden. Version
defaults moved to149; Android Auto, themes, layouts and handoff untouched. Mini build
and physical validation pending. Vehicle OFF confirmed before source changes.

## 2026-10-27 — 147 DCM residual fix published and verified

Owner installed146 and it waited at central disconnect confirmation with no phone.
Read-only current-boot evidence identified DCM_RECORD_NOT_RETAINED: TX45 null/empty,
CP/AA visuals false, but an internal type0/WIFI-ready/available4096/active0 record.
Pinned OEM APK REA confirms type0 UNKNOWN, online is only map/nonterminal state, and
4096 is outside the firmware's mapped projection capabilities. 147 admits only this
exact inactive signature; any changed/projection/USB/BT/active fact still fails closed.
Added two JVM policy tests and a private ignored-count diagnostic.64 portable CarPlay
tests/OEM regression lock/diffcheck pass. FullJVM/Release/native/R8/lint/signing passed
on Mini in5m19s. PublicAPK2001c6fe...,104353699bytes/release425649180 and anonymous
whole download verified before preview74147 promotion/readback. Physical READY and
CarPlay map/HUD test remain owner steps; no vehicle mutation in this phase.

Owner subsequently authorized GWM ON/install/reboot/OFF. Fresh P/0kmh confirmed;
exact public APK downloaded and hash-checked on head unit, PM Success/version74147.
One full reboot produced newboot ad16cac1..., mapped bridge and both native/Java
proofs; persisted phase=ready/current identity and exact147 payload revision. The
previous DCM_RECORD_NOT_RETAINED row is now counted as inactive infrastructure and
no longer blocks. GWM OFF fresh-confirmed engine0. Phone map/HUD test still pending.

## 2026-10-27 — corrected146 published and verified for manual installation

Source d2e42013 fixes actualD0/D3 admission/boundedofferwaiting, freshpinnedpassiveAA
absenceproof, nativeHUDstreet+distanceTEXTstyle andprivatepolicy/frame diagnostics.
IndependentQA+41Python/12Node/3observerfixtures/OEMlock PASS. FullJVM/Release/R8/lint/
prodcert PASS onMini5m51s. ExactAPK31b52b02...,104353699bytes, payload74146-257a395751b7-8f807eaa3c7f.
Fourpublicassets/release425424712/tagPUBLIC048749ae verified; wholepublicdownload
matches BEFORE preview146promotion/publicmanifestreadback. Stable untouched/private
history notpublished. Ownermanualinstall/reboot/AppleMapstest remainsphysicalnextstep.
No carconnection/power/install/reboot/injection thisofflinephase. FinalHANDOFF complete.

## 2026-10-27 — owner requests corrected146 for offline/manual vehicle test

Supersedes remoteinstallationphase. Implementing realD0/D3 admission/fixedleasebounded
waiting, pinnedpassiveAAabsenceobservation/strictHUDselection, TEXTroad+distanceHUD
withoutarrow andprivateframe/decisiondiagnostics. Latestv9retained; bootstrap/native/
OEMassets/themes/AApublishedcontractunchanged. Agentmappingcompleted, independentQA
ongoing. New corrected146Mini/package/publication pending. No car calls in thisphase.

## 2026-10-27 — first owner145 Apple Maps field test captured, output failure isolated

Confirmed realnewboot145READY9nativehooks/Javaarmed. Owner five-minute test produced
265callbacks/0errors/0drops;244HUDeligible. Savedcomplete302record session by exact
235line overlap of two snapshots; wholehistoricalfile hash unavailable (35s timeout).
Cluster endpoint accepted then POLICY_DENIED beforeconsumer/Surface. HUDwindowAR/nav
present but no owner-visible text; policypublication unknown. SourceQA found possible
AAunknown starvation (unprovenfieldcause) and confirmedtext-onlystreetrendergap.
Corrected outdated129combined-test docs: current test attempts secondaryvideo.
146frozen/v9 update fixes neither; toldowner. No vehicle mutations/power commands.
Owner remains driving/awaitP+disconnect. Own temporaryHTTPSdelta removed,localAPK/
delta retained. Updatedprivatefieldreceipts/holdmetadata and handoff. NoAndroidbuild.

## 2026-10-27 — signed146 build and transport ready; remote installation pending

Owner requested wake/install/reboot/OFF. Bumped only default version fields to74146
above validated v9 sync. Mini full JVM / Release / R8 / lint / production signing
PASS in6m10s (source4cc520fd). Fetched checksums and actual signed APK payload/source/
version/feature markers verified: SHA5fe6262e...,104337311 bytes. Byte-exact delta
from145 tested using generated shell and full comparison (gzip4053999 bytes).
Current parked/open-air confirmation pending; no vehicle command, field validation,
public release or OTA promotion. Complete resume instructions in HANDOFF.

## 2026-10-27 — latest v9 HUD map/opacity integration validated

Merged Netseek83a63219 over145 (source9981c5c0): roundabout exits/ring progress,
straight-on route continuation, one-way exit filtering and per-part HUD opacity
with legacy street-colour migration. Combined renderer conflict with local RPM-bar
colours/alpha; two JVM regressions cover default/custom/BLUE interaction.41portable
lifecycle tests/OEM lock/diffcheck and independent read-only QA PASS. Authorized
Mini full JVM/Debug succeeded2m34s; artifacts fetched/checksumsverified. No version
bump, public update or car action. Installed145/CarPlay owner test unchanged.

## 2026-10-26 — 145 published and installed; automatic preparation verified after reboot

Source7b5d79b2 signed only on authorized Mini; fullJVM/Release/R8/lint/certificate
passed,10transport JVM and41portable tests. Exactinstalled/publicAPK d96beb68...,
104337315bytes. Fullpreparation then automaticnewbootprep verified9nativehooks +
Javaarmed with currentidentities/post-exitnonces; framework/policy stable. GWM OFF
freshconfirmed01:08:44UTC27Oct. Publicrelease145/wholeAPKdownload/previewmanifest
verified; stable untouched, no privatehistory published. Owner phone/route test
remains pending. Final HANDOFF has complete source/artifact/proof/publication refs.

## 2026-10-26 — current preparation READY; reboot preflight still incomplete

Af43 real9-hook/JavaREADY passed, then fullreboot correctly rejected oldproof but
leftunknownpreflight marker. No coldattemptnewboot. Added private durable probe
outputs/exit/stage/firstfailure and isolated childstdin inRootcontrolframe; no
one-shot/coldguard bypass.41portabletestsPASS,10JVMawaitMini. Auto prep paused;
GWM OFFconfirmed00:41:49UTC. No145publicrelease/readinessclaimuntilnewbootpasses.

## 2026-10-26 — confirmed protected-file prompt breaks repeated residency proof

Captured OEM mv overwrite prompt from the app's private timeout trace. Repeated
mode400 challenge publication blocked on interactive confirmation. Added mv-f only
for this atomic replacement, preserving all guards/mode/deadlines. Source-extracted
regressions test old failure and two forced replacements for both roles; 38PASS.
Actualheadunit inert fixture returnedend0 for two updates in0.88sec. Fullproduction
READY/reboot pending signedMini. Prep paused, GWM OFF confirmed00:20:31UTC.

## 2026-10-26 — bounded Telnet background queue reads, field validation pending

Third candidate again failed response timeout despite native exit0/ARMED and stable
framework/policy. Inert on-device replay completed; extra bytes were shell redraw.
Echo-mode change discarded after controlled comparison. Auto prep paused; GWM OFF
confirmed00:05:43UTC. Changed to socket timeout0 plus available-bounded polling under
the same outer deadline, preserving no replay. Added two JVM cases and bounded
private raw evidence on timeout. Source hazard established, historical cause not
proven. Signed Mini build and physical READY/reboot remain pending.

## 2026-10-26 — 145 native initialization passed; confirmation transport correction

Second private145 passed signed Mini/JVM build and exact installed APK verification.
Native preflight/CLI exit0/ARMED proof passed; policy and framework stayed unchanged.
Later resident-response command timed out. Automatic preparation paused and fresh
GWM OFF confirmed23:42:28Z. No READY/public145. Added bounded acknowledged compact
root packets and incremental completion scanning; six JVM tests await Mini. The
precise field timeout cause is not established; PTY-overflow hypothesis was not
reproduced. See architecture policy-preservation document and current HANDOFF.

## 2026-10-26 — 145 loader correction, field validation pending

First private candidate passed quiescence but lost Android framework during stock
injector startup. Vehicle OFF confirmed, automatic preparation paused. Added a
separate reproducible injector asset that preserves the existing permissive policy,
plus one-shot preflight and framework/policy identity guards. Original Frida resource,
OEM CP/AA patches, themes and cold deadlines preserved. 56 portable tests passed;
two Mini-only fixture tests skipped. Full JVM/build/physical validation pending.

## 2026-10-26 — 145 same-sample preparation diagnostics, source frozen

Owner requested ready-to-test145 and GWM ON/install/reboot/OFF; openairconfirmed.
Added detailed private facts to existing DCM/BT reads, no criteria/bind/TX changes.
Manager keeps samequiet/safety and stable waitdedup; unknownrecords get neutral UI.
43portable tests/OEMlock/independentQA PASS;4newJVMtests await signedMini build.
Includesv9through edc0cc61. No car action or publication yet. CurrentHANDOFF has
exact authorized workflow and private operation evidence.

## 2026-10-26 — integrate two further Netseek v9 HUD commits

Merged13e0341b/edc0cc61 without conflicts, preserving local CarPlay/AA/RPM guards.
Adds custom HUD colours, uniform blue, three direction-arrow modes, compact chips
and plain power ticks.42portable regression tests/OEMlock/diffcheck PASS.
Full JVM/Debug validation PASS on authorized Mini, source5a8f6b18, job ending1850,
2m36s/49tasks. Fetched DebugAPK/checksums verified; no public release/car action.

## 2026-10-26 — offline investigation of 144 preparation wait

Current fresh FALSE narrowed to three source branches; saved events cannot identify
which. Confirmed diagnostic imprecision: rejecting an unrecognized online-record
signature is labelled activeconnection without physical proof. Static REA on pinned
OEM and independent QA found no demonstrated Parcel-order/latched-FALSE cause.
No evidence tying BLElights to wait. Report and targeted capture fields documented.
Private diagnostic prototype passed portable wire/redaction fixtures and JS bundling,
but is NOT APPROVED for runtime: unload/callback lifecycle unvalidated. No app code,
Android build, release, car access or vehicle action. Vehicle remainsOFF.

## 2026-10-26 — 144 post-boot validation and requested GWM shutdown

Owner parked/reboot authorization followed by explicit shutdown request. One guarded
central reboot confirmed newboot1c592b4f/app3345.144 manager emits fresh precise
wait: hidden CP/AA, quiescentfalse, CARPLAY_NOT_KNOWN_INACTIVE. No144READY; historical
137READY/142failure excluded. Passive field evidence saved, no iPhone test/injection.
GWMoff accepted22:07:31Z and fresh hyEngSts0 confirmed22:07:41Z, newer cloud update.
Vehicle left OFF as requested. Source/build/publication unchanged.

## 2026-10-26 — 144 published, verified and remotely installed

Fixed OEM visibility reader compatibility and initial proof budget within the
conservative processbirth/gate bound. Exact reader passed on central.42Python tests,
independent QA and full Mini JVM/Release/signature passed. Public APK/OTA verified.
Installed74144 with PM Success and exact installedAPK hash4807d148affc0e08ba610be52edcfd72a0c7dfcb7550ddab689fe69ca5c90326.
Same appPID3133 and kernelboot preserved using --dont-kill. Owner explicitly allowed
installation during movement; no fullcentral reboot/test/injection/power command.
Owner reboot when parked activates144; actual READY/JNI/map remains pending.
CurrentHANDOFF contains source1740a814, build/public/install receipts and next steps.

## ACTIVE — 144 compatibility fix frozen; install authorized, owner will reboot later

Latest user explicitly authorized remote APK INSTALL NOW despite movement because
passenger is coordinating; OWNER will reboot central when parked. This supersedes
old blanket handoff "no install while moving" for this installation. Do NOT issue
full central reboot/GWMpower. Install only exact validated signed Mini APK, verify
actual installed version/hash and report activation pending owner reboot. pm help
supports --dont-kill (documented for feature splits; do not promise preservation
on a full update without checking old app PID). No install/reboot done yet.

Actual installed143 confirmed read-only, boot2044eaa6-bf1c-4bd2-8fb1-280e2365d80a,
OEM4163. Current attempt prefs remain historical142 boot43a1bd0a; not143 failure.
143 exact helper crashes OEM awk, preventing observe/attempt and causing generic
local-services UI. Basic awk works. Replaced complex parser with POSIX shell/grep;
exact live helper+guard passed12real/fixture cases on OEM, including actual stacks,
hidden, visibleD0/D3, missing/duplicate flags, errors and unknown. No callbacks,
radio/task/process mutation in those checks. Current safetyquiescent=false remains
an INDEPENDENT blocker; parser fix is not proof of READY or phone absence.

Historical142: successfulCLIexit39160, valid resident sample returned after caller
4s budget in41086, eligible/quiescent true before failure. Old nonce was overwritten
later, so original first-sample timing is unknown. 144 uses conservative target
birth+9s proof /birth+10s release (actual sysconfHZ), caps by overall attempt, checks
same-shell before fork/nonce/release and freshness, preserves strict late rejection.
Old cold-attach beyond bound fails without extra restart. Does not enlarge OEMgate.

Independent QA cleared5runtime/test paths.11visibility+31lifecycle Python/OEMlock/
diffcheck PASS;6newJVM budget tests (22residentproof total) await Mini ONLY. Parser
actual OEM compatibility passed BEFORE build. V9/AA/themes unchanged from143.
Private evidence originalworkspace test-artifacts/143-local-services-20261026/.
Use run_readonly_compressed.py for long scripts; legacy collect single-line octal
transport failed on large packs. No Android/Kotlin build on coordinator.
Next immutableaudit/fullJVM signedRelease144, fetch NEWdir/validatecert/hash/payload,
publicrelease+downloadverify/fixedpreviewLAST, then authorizedremoteinstall and
verify. Owner reboot afterwards, phone/projection quiescence and READY stillrequired.

## 2026-10-26 — 143 published and verified

Integrated Netseek v9 through30e301fb and fixed HUD RPM bar colour application.
Corrected projection visibility so explicit hidden tasks do not block preparation;
unknown/visible states and independent connection guards remain strict. Waiting
messages/private diagnostics distinguish missing evidence from observed activity.
40Python fixtures/OEM lock/independent QA and full Mini JVM/Release passed.
APK SHA3aecc77b8d20c2df5d0bc086a497fd3c5590d44892af4245bd912244aaae0faf; complete public download and fixed preview143 verified.
Themes unchanged. Source8e463602; exact receipts/current limitations in HANDOFF.
Latest142 cause could not be confirmed from current field logs; no car mutations.
143 physical validation pending; owner installs later. No further release work.

## 2026-10-26 — 143 source frozen for signed Mini validation

Merged upstream v9 commit30e301fb over142 and preserved its AA recovery/CP receipts.
HUD QA cleared additive colours/arcs/RPM/EV percent/map changes and narrow RPM bar
colour correction. CarPlay QA cleared shared visibility probe: only explicit,
well-formed hidden projection tasks count as inactive. Unknown or visible tasks
block. Observation and final same-root guard use identical parsing; DCM/Bluetooth,
identity, eligibility, actions and deadlines remain unchanged. Source-only false
positive was reproduced with archived full141 stackdump; current142 cause unknown.
WaitUI now distinguishes missing/recent evidence, visible UI and central-reported
connection. Private wait logs deduplicate enum/boolean/age-bucket combinations,
without device identifiers. Helper included in payload digest and Gradle inputs.

Root9visibility+31lifecycle Python tests/OEMregressionlock/diffcheck PASS. QAalso
checked17independent cases and actual archiveddump. JVM and signedRelease pending
MiniONLY. New HUD render instrumentation is integrated but not executed on a device.
Themes/bridge/contracts unchanged. No vehicle writes or new field validation.

## 2026-10-26 — 143 integrating new v9 and investigating142 preparation wait

Owner requested newv9pull/update, then reported installed142 still waitingforphone
absence/projectionservices (samegenericUI). Telnet andVPNping boundedreads didnot
respond; optional currentnetworkquestion pending. No car mutations/retestrequests.
Do not infer connectedphone or claim actual142fieldcause without currentevidence.
Ownerreport private originalworkspace test-artifacts/142-prep-waiting-20261026/.

Newupstream30e301fb00f30bafa0f540206fca48f3e2fe912e (singlecommitafter0fe2969c)
mergedwithoutconflicts over142a956ad64 onrelease/impulse-74143-v9, notcommittedyet.
IncludesHUDcolors/Blue, circularpowerarcs/segmentedRPM, realEVpercentfallbackV×I,
3Dmapbehindcar/fade/roundaboutroute. Prefs8colorfields additive; no bridge/theme
contract changes, no clusterresolution change. Retains localtextonlyCarPlayguard,
rawAApriority and142runtimefixes. QAclear onintegration; narrowRPMBARScolorfix
added(model/renderer/3JVMcases) tohonornewpicks/Bluewhilepreservingwhite/reddefaults.
ThemesDefault48/Minimalist8/ApexGT16 unchanged, nofrontendbuild/catalogpushneeded.

FoundindependentCPsourcefalsepositive: observe/warmkillguard countALL projection
tasks inamstacklist includingexplicitvisible=false. Archivedreal141AapActivity is
hiddenandstillcounted. Thiscanholdpreparation despiteclosedUI; notprovenaslatest
142fieldcause. Preparing sharedstrict visualtaskprobe: onlywellformedexplicitfalse
may beignored; visibletrue/ambiguous/truncated/error blocks. DCM/BTquiescence,
identity, safetygate, process actions anddeadlines remain. Honestwaitmessages/
boundedprivatewaitreason diagnostics alsoinprogress. No bypass ofrealconnections.
IndependentQA reviewingparser/fixtures; notfrozen/validatedyet.

Next freezeafterreview, source31+newfixtures/OEMregressionlock, immutablecommit
andaudit, fullJVM/signedRelease143 onauthorizedMiniONLY, verifyAPKproductioncert/
source/payload andpublicdownload, thenfixedpreviewmanifestLAST. NoVPSAndroidbuild.
Currentpublicrelease/OTA remains142 while143workinprogress; installationownerlater.
PhysicalHUDnewgeometry/roundabout,143bootstrap andCPmap/JNI validation pending.

## Current handoff — 142 published and independently verified; physical test pending

Owner confirmed141 installed and full AAmap disappearing when leaving primaryUI.
Readonly currentbootad748b68-f097-42b1-99e5-0aa8772113dd captured privately in original
workspace test-artifacts/141-aa-disappears-20261026/. No install/reboot/retry/reset/
injection/power or other vehicle mutations issued. Owner can drive/leave normally.

AA provenfailure12:05:02.622: ClusterFramePump CapacityExceededException (queuefull,
cleanstreamrestartrequired), sessionACTIVE andmapdemandtrue. Controller ignored
FAILED afterclearing surfaceAttached; ownerrouteoff/on restoredLIVE12:05:18.967.
142 adds bounded recovery for knownpostLIVE decoderfailure, preserves rawsession/
route/demand andstrict clientledger authenticatedRELEASEDbefore newoutput. Same
2-attemptbudget/60sbackoff; epoch/demand/surface guards, unknownownership/quarantine
cancel recovery. Does not modify OEMAAAPKs, queuesize, theme/contract or geometry.
Primaryvisibility asqueuepressuretrigger remains ownercorrelation, not proven.

CP141 samebootfailedelapsed36706 waitingforadmittedCLIreceipts while preFailureSafety
36428eligibletrue/quiescenttrue; exactexit0was36310. NativepeerlaterARMED/pinned/no
failure, noJava launch. Source race reproduced in actual141shell: initialpendingflag
ignored validexitarrivingduringattestation.142 classifies validated capturedsnapshots;
missingrequires admitted/attestedstartup, disappearingpairfatal, owner/mode/size/hash/
identity/exit0/noncepostexit stillstrict. Same4s/15s/330s/10sgate, noextrainjection,
no P/speedlockreturned. Fieldmidprobeordering compatiblebutunrecorded, notproven.

IndependentQA cleared both fixes.31Python lifecycle/receiptfixturesPASS(sixnew),
OEMCarPlayregressionlock/MD5PASS. FullJVM including14AAStreamHealth(sixnew) and16
residentproof tests passed on authorizedMiniONLY; Release/R8/lint/signingPASS.
Exact audited sourcec4ca65230392d1d188903f1731a86a2ea37f0e04, privatebranch
release/impulse-74142-runtime-recovery. Jobhaval-impulse-133-c4ca65230392d1d1-20261026T151409Z-12491
SUCCESS5m57s/83tasks finished2026-10-26T15:20:27Z. ControlDigest08acd40f4112d3914ad94bb574fc7cac00744c01958ca7025c33ba17cd011724;
archiveSHA75c0b72f081d876f7b28bbd7b3b16468dd13c3bc771961001e8841b4469ee09c.
FetchedNEW artifacts/impulse-74142-runtime-recovery-release-mini/; queueSHAverified.
APK74142/1.0.0.74.142-preview, 81634091bytes, SHA256:
baa0d1c7f331b857904ecc3f334c4bd3b6317fe7ab3b6b2fc835d86278d33a1a
Productioncert5efec0f94d84d90e769635a81d51e2f25953d5d5b3cea950a115705d3b5e83e0 unchanged. ActualAPKcode/name/cert,
controller/payloadhashes, runtimefixmarkers, Default48HTML/metadata and unchanged
OEMAAassets independentlyverified. Payloadrevision74142-ccf0d703f687-042cab399608.
No coordinator Android/Gradle/Kotlin build. Build log confirms fullJVM executed.

PUBLICreleasehttps://github.com/rafaelcs28/haval-app-tool-multimidia/releases/tag/1.0.0.74.142-preview
Release424415773; APK/SHA256SUMS/build-info.json only. Distributiontag uses
existingPUBLICmaster048749ae; private source/history remainedprivateorigin only.
GitHubassetdigest ANDentire unauthenticatedpublicAPKdownload matchMiniAPK. TENpublic
themebytes rechecked againstsource, unchanged141 artifactcommitb8662d26a4285f15f66d68bcee5ec7c7310ac1f0.
Default48/Minimalist8/ApexGT16 unchanged; no themerebuild/catalogpush. OnlyAFTERAPK
verified fixedapp-latest/app-preview.json advanced141→142, exactpublicmanifestbytes
independentlyverified. Stablechannel unchanged. Publicationreceipt/buildinfo/queue/
fullpublicAPK/OTA proofs: originalworkspace test-artifacts/publish-74142-20261026/.
Validator originalworkspace test-artifacts/install-133-persistent-20261025/validate_142.py.

No releasework remains. Ownerinstallwhenparked viaInformações→BuscarAtualizações.
AA checklater: startaroute, leaveprimaryAAUI withoutendingroute; mapshouldrecover
knownqueuefailure automatically, no needrestartnavigation. Actual142fieldbehavior
pending. ForCPtest restartcentralphonesoff, wait"Bridge preparada para esta sessão",
theniPhoneUSB/primaryD0/route/five-minutetest. IfprepFAILS collectactualboot/attempt/
preFailureSafety/times/receipts beforeanotherbuild; do not askrepeatedparkingloops
orblameBLE/phone fromgenericwaiting. Lastconfirmedinstalled141, not142. Do not
remoteinstall/reboot whiledriving. Successful CarPlaymap/JNI firstframeunproven.

## 2026-10-26 — 142 frozen for signed Mini validation

Independent QA cleared both runtime fixes after terminal ownership cancellation
and strict missing-snapshot admission edge cases were covered. Root ran31Python
lifecycle/receipt fixtures PASS (sixnew), CarPlay regressionlock/OEMMD5 PASS and
gitdiffcheck PASS. AA StreamHealth now14JVMtests(sixnew), execution pendingMini.
No unchangedtheme rebuild or OEMAPK regeneration needed. Immutable source audit,
fullJVM/signedRelease andartifact checks NEXT. No Android/Kotlin build onVPS.

## 2026-10-26 — 141 field evidence captured; 142 runtime corrections in progress

Owner confirmed141 and later full AA map disappearance when leaving primary AA UI.
Current readonly bootad748b68-f097-42b1-99e5-0aa8772113dd, OEMCarPlay7699/start3032.
Complete 2,093,894-byte daily log prefix SHA1e2799f6... and filtered logcat saved in
originalworkspace test-artifacts/141-aa-disappears-20261026/ with incident-summary.
AA12:04:24LIVE ->12:05:02.622 ClusterFramePump CapacityExceededException (queue full,
clean stream restart required), FAILED while sessionACTIVE/demandtrue. Owner route
restartoff/on ->12:05:18.967LIVE. Failed callback clears surfaceAttached, so old
healthloop cannot recover. Queue trigger by primary visibility is ownerreported,
not independently proven; decoder failure and missing recovery are established.

CarPlay sameboot failselapsed36706: Resident proof deadline expired: Admitted CLI
has not completed its birth/exit receipts. preFailureSafety elapsed36428 remained
eligibletrue/quiescenttrue. Matching nativeROOT400 birth+exit0(elapsed36310) exist;
postfailure resident response42800/43050 ARMED/pinned/no failure; noJava launch.
Native eligibility failure follows cancellation. Source race: initialmissingflag
latched before attestation/read ignores exit arriving during sameprobe. Actual
midprobe ordering is unrecorded; source race is compatible, not fieldproven.

142 branchrelease/impulse-74142-runtime-recovery combines narrow independent fixes:
AA bounded known-postLIVE decoder recovery through existing authenticated release
ledger, demandepoch/cancellation/backoff/budget; no newOEMAPK/geometry/theme/protocol.
CP uses validated captured receipts to decide pending; no weaker receipts/identity,
no newinjection and unchanged4s/15s/330s budgets/Pspeedremoval. QA/tests stillpending.
No car writes, install, reboot, reset, injection or vehiclepower operation issued.
Owner can drive/leave; logs saved. Publication/build pending;141 remains public.
Next freezeafterQA, sourcechecks, immutableaudit, signedMiniONLY fullJVM/Release,
validate cert/payload, then authorized previewpublication142; owner installlater.

## 2026-10-26 — New owner photos: preparation waiting; remote diagnosis unavailable

After141 publication owner supplied paused-after-failure screenshot, then clicked
retry and twice saw "Aguardando telefone desconectado e serviços de projeção livres".
This is NOT READY and does not prove a phone is connected. Owner confirmed installed141 in Informações. Currentboot and exact failure
remain unconfirmed. Bounded
readonly Telnet capture timed out; TCP23/5555 and Tailscale ping gave no response,
although VPN control status advertises peer online. No current failure payload or
preFailureSafety could be read. No installation/reboot/retry/injection/car write,
no speculative code change/build/publication.141 remains published and verified.
Private evidence: originalworkspace test-artifacts/141-photo-waiting-20261026/.
Next restore reachability, obtain actualversion/currentboot/cpBridgeLastFailure+
preFailureSafety and currentattempt evidence; do not blame BLE/phone from generic
UI or repeat parking/reboot loops. Experimentaltest should wait for realREADY.

## 2026-10-26 — 141 signed and published, independently verified

- Mini e6b81fa8 fullJVM (16residentproofcases)/Release/R8/lint/signing passed5m44s/83tasks. SourceQA,25Pythonlifecyclecases andCarPlayregressionlock passed; no coordinatorAndroidbuild.
- APK74141 SHA-256 00b5760d78933e694f2d0a5e0ec4a3c120b94c99966225717d620bd1438ec5e7, 81634083bytes; productioncert/source/payload/Default48bytes verified. Includes latestvalidatedNetseekv9 integration.
- Published APK/checksum/buildmetadata andmatchingcompiledcatalog(Default48/Minimalist8/ApexGT16) without privatehistory. FullpublicAPK SHA andTENthemebytes verified, then fixedpreview140→141 updatedLAST and exactpublicmanifestchecked.
- 140fieldcause/orderunknown. Fix addresses proven sourcepremature-abort paths andretainspriorfailure evidence; actual141boot/JNI/mapvalidationpending. No vehiclemutations; ownerinstallswhenconvenient.

## 2026-10-26 — 140 field diagnosis and 141 resident-proof correction

- Read-only140bootcapture proves validbirth/exit0 and stillresponsivepeer; nativeeligibilityfailure/appgenericprooferror captured. Fieldcausalorder unknown; no phoneUSB observed, no vehicle modifications.
- Fix independently verified premature-failure paths: typed Pending vs Fatal, sameattempt/deadline, ARMEDbeforeSOmapping, boundednoncelease, strictjointfreshproof/deadline beforeREADY, no duplicateinject/unload or weakerquiescence.
- Preserve boundedpreFailureSafety beforecancellation/overwrite. IndependentQA reviewed withoutblockers; focusedJVMtests and signedMini141 validation next. Inherits previouslyvalidatedNetseekv9HUD/theme/map updates.

## 2026-10-26 — Netseek v9 integration validated

- True merge4f774153 includes all four upstream commits through0fe2969c and preserves140 OEM/ACfocus/CarPlaybootstrap/catalog fixes. Integrationbranch only; published140 unchanged.
- Full JVM/Debug passed on authorizedMini in2m34s/49tasks. Fetchedchecksums/signature verified; actualAPK Default48 HTML/metadata, ACfocus JS methods and newthemevisibilitypolicy match integration source. SHA-256 ab1d6d1dc87e3dfdff53039b53b7fe63c2e81eabdc93f50965138e3c23000512.
- Theme build/aggregatechecks and independentbyteparity pass; added5 passing regressions for identical-payload toggle/dedup plus rawHUD/radar/alias preservation. No localAndroidbuild or vehicle action; physicalintegration pending.

## 2026-10-26 — Integrate four newer Netseek v9 commits

- True merge upstream5ccd91e2→0fe2969c onto140 integrationbranch: HUD arrows/range/trip, optionalthemeTBTcard toggle, route-tail junction bound. Preserved OEMbuttons/ACfocus/catalog and localCarPlay textOnly guard.
- Resolved generated/test conflicts via source builds, retaining both testpaths and advancing Default48/Minimalist8; aggregate Node suite and independentbyteparity pass.
- Fixed upstream identical-directions dedup issue so globaltheme card toggle applies immediately while rawHUD/radar stay unchanged. Added five JVM regressions; MiniDebug/fullJVM next. No release or vehicle action.

## 2026-10-25 — 140 signed, published and fully verified

- Exact source3dcbc3b1: full JVM/signedRelease/R8/lint passed on authorizedMini in5m47s/83tasks. APK74140 SHA-256 5588b006d48a0192e0bcf37483daa41a3d476662c0e560595a71e8f6488e7dea, 81616399 bytes, production certificate unchanged.
- Verified signed APK regeneratedDefault bytes/metadata, bridge method names and all CarPlay payload/source digests. Three theme builds, aggregate checks, six focus tests,46 integrated scenarios and Apex/parity QA passed.
- Published APK/checksum/buildmetadata; GitHubdigest and whole publicdownload verified. Fixedpreview139→140 updated LAST and exact publicbytes verified; stable untouched.
- Published only ten compiledtheme artifacts in a new orphan public themes-preview branch; all public bytes verified. Updated catalog delivers matching Default1.4.47/Minimalist1.0.7/ApexGT1.0.16; installed dynamic themes require owner update. Private code/history stays private.
- No vehicle actions or physical success claim. Owner installs himself; no more140 build/release work pending.

## 2026-10-25 — Integrate PR165/166 for 140

- Ported exact reviewed steering preservation and global AC focus commits, retaining our UI/v9 changes and all139 CarPlay code. Additive bridge1.0.2 keeps contractv1.0 and older themes compatible.
- Rebuilt Default1.4.47, Minimalist1.0.7 and ApexGT1.0.16 from sources, avoiding upstream version downgrades. Theme suites and generated parity pass; early prebuild parity failure resolved by normal regeneration.
- Prepared matching compiled-only public theme catalog delivery, preserving legacySport source/hashallowlist. No external CI workflow or upstream AI context imported. Full JVM/signedAndroidRelease queued next on authorizedMini only.

## 2026-10-25 — Review upstream PRs #165 / #166 (no integration)

- Reviewed code and verified successful exact-head fork CI for steering OEM preservation (688b9957) and global AC focus persistence (1228f84c); both remain draft/open.
- Confirmed neither is included in 139 or fixes CarPlay bootstrap. Identified local settings UI and theme-manifest differences; our Default/Minimalist versions are newer, so port logic without downgrading packages.
- Documented OEM double/long overlap, missing-backup limit and Android-host plus OTA-theme requirements. No local tests/build, merge, release or vehicle action. Current handoff retains exact evidence and integration constraints.

## 2026-10-25 — 139 signed, published and OTA verified

- Immutable source b663935a: full Mini JVM suite, ten residency proof tests, Release/R8/lint and signing passed in 6m9s / 83 tasks. Five real host supervisor fixtures also passed; no coordinator Android build.
- Verified version 74139, production certificate, controller/payload digests and APK SHA-256 8be913d17a86dae010ab277366bfa6e76f006d90421d99344c56c2257a267716 (81,615,171 bytes).
- Published authorized public prerelease with APK/checksum/build metadata. Verified GitHub digest and complete unauthenticated APK download, then updated fixed preview manifest to 139 and independently compared exact public bytes. Private source remains private; stable channel untouched.
- Owner needs to leave. No vehicle modification, remote install/reboot or vehicle power operation. Owner can install through Informações → Buscar Atualizações later. Physical 139 boot/JNI/map validation remains pending.

## 2026-10-25 — 139 birth-receipt barrier after 138 field evidence

- Owner installed138 and rebooted; captured actualCLI exit0/armed but missing launchreceipt/starttime0. Currentnextboot iswaitingforprojectionabsence after explicitretry; noPhoneUSB. No claim a current phone connection is proved.
- Replace fragile liveargv sampling with pre-exec barrier and root400 birthreceipt before exacttypedexec. Bind declaredarguments to reviewed supervisorSHA; preserve strict postexit/resident/dispose proofs.
- Avoid duplicate52MiBCLIhash work inside coldgate (payload alreadyattestedbeforegate). Five realhostshellfixtures passed, including immediateexit and delayedparent; tenJVMtests await Mini.
- User needs to go home. Experimental test remains off; no reinstall/reboot/servicekill requested. Build139 will proceed offline and publication follows existing authorizedpreview flow after artifactchecks.

## 2026-10-25 — 138 signed, published and verified; owner downloading

- Finalef26864f Mini fullJVM/Release/R8/lint/signing passed5m33s/83tasks; exactAPK/controller/payload validated. Code74138, size81615171, SHA e702d2d788ca0b5ae1aba846f1ef9c11f782c8c7c5cd35c5e6ce1986a6e9db9e, production certificate unchanged.
- Owner explicitly authorized publication and will install himself. Published publicversionedprerelease withAPK/checksum/buildmetadata; private sourcebranch remainedprivate.
- GitHub assetdigest and full unauthenticatedAPKdownload matchMiniartifact. Then updated fixedpreview manifest131to138 and independently verifiedexactbytes; stablechannel untouched.
- Owner confirms downloading through car. Procedure starts with wholecentralrestart AFTERupdate, phonesdisconnected, automaticprepON, waitREADY, theniPhoneUSB/principalD0/AppleMaps/test5min. Androidboot/JNI/mapverification remains pending; no oncar mutation thisturn.
- FinalrealFrida17.5.2/frozenhelper4cases include NativeCallback, replaceFast originaltrampoline andsend afterclientexit plus disposalnegative; native/Javaprotocolroles are notAndroidJNI.53Python/27Node, pinnedDEXsignature and4realsupervisorfixtures pass. No furtherbuildrequired.

## 2026-10-25 — 138 resident-agent implementation; reboot was manual

- Owner confirmed intentional reboot. Existing137 failure remains on boot28c59; no unexpected reset inferred and no further car action performed while offline.
- Replace external-client liveness with Frida-e and fresh post-exit, identity-bound two-sample proof. Native proof precedes gate release; native9/pinned plus Javaarmed proof precede READY.
- Add one-shot supervisor receipts, atomic challenge/response and terminal dispose revocation. Pin Java before callback publication; never unpin/reinject on failure. P/speed removal and phone/projection guards retained.
- Real Frida17.5.2 disposableLinux tests pass4cases: callbacks/trampolines survive clientexit; ordinarydetached pinned script rejects a fresh challenge. Supervisor4fixtures and53Python/27Node cases pass; exactDEXsignature regression passes. Android/JNI/OEM/map validation is pending.
- Defaults advanced to74138 /1.0.0.74.138-preview; nine newJVMtests and signedRelease await authorizedMini. NoVPSAndroidbuild, installation, reboot or vehiclepower action.

## 2026-10-25 — 137 new boot loses preparation owner; read-only diagnosis

- Screenshot retry warning belongs to NEW kernel28c59/OEM7707, not previously validated22c3/OEM15640. Current native state armed0/pinned with no injector or Java owner; failed circuit remains. No P/speed prerequisite restored.
- Exact137 R8 retrace identifies recovery identity/native-owner check at Manager521. Native owner absence observed independently; termination cause is not proven.
- Captured bounded kernel, lifecycle and crash buffers privately; no retained cpbridge/LMK/crash explanation. Source and installed APK unchanged; no reboot, retry, injection or installation issued.
- Asked owner whether the new headunit boot was intentional or spontaneous. Experimental map test remains pending; current session must be preserved.

## 2026-10-25 — 137 removes gear/speed prerequisites from multimedia preparation

- Owner explicitly requested removal of P and km/h locks, then clarified "Tira do preparo".
- Removed vehicle telemetry reads/fields from local bootstrap and policy; eligibility publication, coherent warm-host restart check and client refresh no longer depend on gear/speed.
- Keep fresh projection-absence observations, physical Bluetooth/DCM proof, process identity, revision/attempt circuit and preservation of published callback owners.
- Updated waiting messages and regression tests: shell packets without vehicle fields or with legacy D/45 km/h are accepted; stale, revoked, active/unknown projection and mismatched identities remain blocked.
- Mini source778647fc passed full JVM/Release/R8/lint/signing in 5m33s/83 tasks; 19 endpoint/assets and 25 lifecycle Python checks passed. Exact signed APK/controller digest verified.
- Installed74137 while fresh P0/no phones; PM Success, package registry74137 and actual installed APK SHA e851f4993aab3f9885e3b1c2324ebe763f572f9a5f599bc268a568f58b1be9d6 independently verified. Wrapper missed terminal rc after success; no relaunch. Public transport files removed.
- New observed boot22c3/OEM15640 automatically prepared native9pinned and Javaarmed with owners15779/17517. Real REVOKE/REQUEST/REVOKE callback dispatch passed without phone and unchanged OEM identity; gear/speed absent from runtime eligibility. No root-issued reboot, vehicle power or actual map-frame claim.

## 2026-10-25 — 136 signed APK ready; parked installation pending

- Mini acc346af passed full JVM, signed Release/R8/lint in 5m17s (83 tasks). Twelve Node lifecycle/real DEX-signature scenarios and eleven Python endpoint/assets checks passed.
- Verified exact signed APK SHA ddf7fb8c1407ef66b4cc02f3bdd23935f7ddf06171cd1babe9b819f1ee8fce1f and prepared a verified 4,009,641-byte gzip delta. No on-car installation yet; owner will notify when parked.
- Retrieved complete 135 capture read-only. First test preceded AbstractMethodError by 10ms and aborted at 32ms; second recorded214 guidance callbacks without error but did not validate video/map.
- Physical136 command preflight and map/frame validation remain pending. No vehicle changes while driving.

## 2026-10-25 — 135 field command failure and 136 callback correction

- 135 installed, exact APK verified, and full HU reboot automatically restored native9/Java/owners; source paired ONLINE classification fix worked.
- Starting the field test then crashed the OEM host with AbstractMethodError on BroadcastReceiver.onReceive(Context,Intent). Old runtime files did not describe the replacement process.
- Confirmed pinned Java bridge generated ()V for shorthand superclass callback. Explicit callback signatures now tested against actual registerClass/mkdex DEX output and twelve lifecycle scenarios.
- 136 packaging pending authorized Mini. No changes to vehicle while driving; no visual map/frame success claimed.

## 2026-10-25 — 134 installed and verified on the car

- Confirmed new boot55bd, fresh P/0 and no visual projection; reconstructed and installed the exact signed 134.
- Package manager reported Success; actual installed base.apk SHA matches 3c762663b1da384c17c2e0d9f7bc1d959a12029ec0658d39d0c969e30bad5f5b. Temporary download blob removed.
- Local automatic preparation enabled; live quiescence remains false, so preparation correctly waits. No current134 native attempt, owner or Java endpoint exists yet; recorded failed preferences belong to old133/boot9055.
- Owner was asked to disconnect phones also from Bluetooth/wireless CarPlay. Physical bridge/map readiness remains pending; no HU reboot or manual injection performed.

## 2026-10-25 — 134 signed APK validated, installation pending

- Mini commit 563123d9: full JVM task and seven new race tests passed; signed Release/R8/lint vital passed in 5m53s (83 tasks).
- Verified 74134 / 1.0.0.74.134-preview, production certificate, OEM/payload hashes and controller digest. APK SHA-256 3c762663b1da384c17c2e0d9f7bc1d959a12029ec0658d39d0c969e30bad5f5b.
- Eleven endpoint/assets Python tests passed. Prepared and locally validated a 4,009,451-byte gzip delta that reproduces the exact 81,582,375-byte APK.
- No vehicle modification in this preparation phase; installed 133 and physical bridge/map validation remain pending. Owner will turn on car after readiness notification.

## 2026-10-25 — 134 preparation, safety publication races

- Serialize attempt transitions and safety publication; latch cancelled tickets and discard samples for obsolete identities.
- Preserve the failure diagnostic in private preferences independently of the periodic safety packet.
- Read one coherent packet after expensive checks, immediately before the guarded OEM restart; add seven JVM regression tests including deterministic packet replacement.
- Include local bootstrap controller source in asset revision hashing and Gradle inputs; advance build defaults to 74134 / 1.0.0.74.134-preview.
- Eleven endpoint/assets Python tests and diff checks passed; JVM/release validation pending Mini. Actual native eligibility-loss cause and physical map test remain unproven.

## 2026-10-25 — pharmacy window, read-only runtime diagnosis

- Confirmed current boot/OEM identity and native failed state with zero replacements and no pin; Java endpoint remains unarmed.
- Runtime timestamps place the failure before the five-minute parked window. The later frozen safety packet does not establish the failure cause.
- No retry, process change, reboot, installation, vehicle power operation or build was performed. Experimental map test remains pending.
- Private diagnostic files were retained outside Git; handoff updated. No source change or new test result is claimed.

## ACTIVE — clean boot9055 detected; owner moving, experimental validation deferred

Latestownerrequest: continue/reboot/activatewhileMOVINGwithpassenger; ownerfrustrated
by5hworkflow. Acknowledgeactualexcessiveanalysis/iterativebuilddelay. Do NOTreboot,
installoractivateexperimentalbridgewhilemoving; onlylightreadonly/offlinework. Do not
keeprequestingbriefroadsidestops; userneedsstablePwindowuntilreadiness, ordestination.

CURRENTBOOT9055ddb9-85ac-4648-8105-6e6c1f43a377 (uptime12minat18:21UTC). ThusOLD
boot79/OEM20459/native20605/Java22512AREPREVIOUSBOOTandNOTcurrentowners. No Root
rebootcommandeverexecuted. LatestAPK133/source04ee/e531 remainsinstalled+verified.
CleanbootcurrentOEM4112/start1644, NOBridgeDLL/native-state/owners, Javaunarmed.
Automaticfirstattemptatbootelapsed~27sfailedBEFOREhostsignal, oldOEM4112unchanged.
Newfailurestackretrace: Managerattempt429 (guardedwarmrestartrootcommand), notJava.
MountedTsServiceMD5b61correct, SELinuxPermissive. Budgetcircuitclosedthisrevision.

OwnerconfirmedPtwice; machinefirstP0freshthenlaterD34.7, secondinitialD4.4age12s,
localwaitobservedP0butFULLamstackreadtimedoutBEFOREretrybroadcast, laterD41.7fresh.
NOprotectedretrybroadcastwassentthisturnandNOphysicalchanges. Lastmovement41.7D.
Normalreadonlymetadataworks; fullamstackoutputcan timeout. AtNEXTstableparkedP,
usebounded/filteredamstackread: captureoutputinremoteshell, returnknownStackmarker
andprojectionmatchesonly; don'ttransferentireoutput. FreshP0before/aftercheck. Then
CONFIGURE_CARPLAY_BRIDGE extra_enabled=true extra_retry=true alreadyauthorized,
onlyifnoBridge/owners (resetmethodenforcesthis). Currentbootisalreadyclean: another
fullHUrebootnotnecessarilyneeded. Wait15–20swithownerholdingP, readlatestrootstatus
+native/Javafiles; require9pinned/Javaarmed/bothownersbeforeaskingconnectiPhone.
Ifnewfailure, readpersistentSafetyfailureStack, retraceMini04ee mapping beforeactions.
NeveroverrideP0/phones/projection/identityguards. NoGWMpowercommands.

Codealreadycomplete/committed/pushed; Sourceworktree /root/projects/haval-impulse-133.
Functional04ee94e27f50df9c185315172b97ab38cae08c00; installedAPKsha
 e531c2a1bc4255ef0b704827903ba8c238533299a94327d54823547fdd984811.
Privateevidence /root/projects/haval-impulse/test-artifacts/install-133-persistent-
20261025/clean-boot-9055-* includesprefsfailure, noNativepinscurrentboot. Physicalmap
orlatestJavaARMstillNOTvalidated. Nextteststaysdeferreduntilparked, noactivation
whileD evenifpassengercoordinates. Userasksnotificationwhenconnect; giveonlyafter
actualendpointreadyandparked. ExistingfactoryCarPlayseparatefromexperimentaltest.

## ACTIVE 2026-10-25 — owner DRIVING: read-only until explicit parked P

Latestownersteering: alreadyINMOTIONwithpassengercoordinating; maponotherphone.
UseraskswhenCarPlaytestcanstart. Answer: experimental133bridge/maptestneedsclean
headunitbootFIRST, thenconnectiPhoneafterreadiness. Thiswaitsforownerexplicitly
parkedinP+freshP0; NOrestart/install/experimentalactivationwhilemoving. Prior
rebootapproval("Pode reiniciar agora")persistsforlaterPstop, but NEVERexecuteinD
orontheassumptionpassengermakessafetydisplaysunnecessary. Do notaskpermissionagain
onceownerconfirmsP/freshmachineP0;performalreadyapprovedHUrebootthenvalidate.

IMPORTANT: NOREBOOTCOMMANDWASSENT. AttemptabortedatFIRSTfreshP0assertbecausegear/
speedunknown(-1),telemetryage56s; nextreadTelnetoffline. Ownerthenconfirmedmoving,
latertelemetryfreshD/speed0. WiFilossmatchesdepartinghouse. Onlylightread-only
queriesaftermovement; noFridaprobes/injection/callbackorvehiclepowerchanges.
LatestAPK04ee94e2 signedsource E531SHAinstalled+verifiedactualbase.apk; autooption
savedtrue; allfilesbundledlocalfornextboot. Upstreamv9still5ccd91e2(latestchecked).
NativeoldsessionlastconfirmedOEM20459/start1131261, nativeowner20605installed-
pinned9/pinnedtrue/failureNULL, Java22512oldentryfailedimplicitprocfsread0. Preserve
bothclients/OEM; do notunloadpinnedcallbacks. LatestAPKfixreadTextboundedinstalled
butnewcleanbootpending. Fullboot/Javaarmed/mapfirstframeNOTvalidatedyet. No5mintest.

FunctionalSource04ee94e27f50df9c185315172b97ab38cae08c00, personalbranch
release/impulse-74133-v9. Actualinstalledsha
e531c2a1bc4255ef0b704827903ba8c238533299a94327d54823547fdd984811,81582379bytes,
productioncert5efec0f94d84d90e769635a81d51e2f25953d5d5b3cea950a115705d3b5e83e0.
MiniRelease04eeSUCCESS5m17/83tasks;905JVM0fail1skip(sameAndroidsourceas9df),
25lifecyclePythonPASS,19endpoint/assetsPythonPASS,103NodeinterceptormodelPASS.
Corefixes: native/ESMassetsbundled;localbootmanager;firmwarepinnedstrictDCM/OEMBT
quiescence;parentROOT/versions/runtimeRoot0711;exactownerargvwithoptionalNUL;
procfsexplicitreadlength;failurestack;guardedexplicitretryDUMP;noGlobalpkill.
NoVPSAndroidbuilds. GitHubbranchcontainsfunctionalchanges;noPR15/OTA/tag/publicrelease.

Nextwhenparked: freshP0+noprojrootguard, approvedAndroidHUrebootONLY(noGWMpower).
Reconnectread-onlywithbackoff, requireNEWbootuuid, latestAPKe531, localselfprep
Nativeinstalled-pinned9+Javaarmed+bothowners; thensafeApprestartifneeded/appropriate.
TellownerWHENto connectiPhone; confirmoriginalD0normalparkedbeforeexperimentaltest.
Map/driving5mintestremainownerinitiated. Beforepark, onlyreviewandlightdatareads.
Privateevidence/helpers remain /root/projects/haval-impulse/test-artifacts/
install-133-persistent-20261025. Sourceworktree /root/projects/haval-impulse-133.

## ACTIVE 2026-10-25 18:05 UTC — FINAL133 installed; clean boot approval pending

CURRENT FUNCTIONAL SOURCE04ee94e27f50df9c185315172b97ab38cae08c00, branch
release/impulse-74133-v9. Latest signedMiniRelease
haval-impulse-133-04ee94e27f50df9c-20261025T175610Z-19343 SUCCESS5m17/83tasks.
FETCHED+VALIDATED+INSTALLED sameversion74133/1.0.0.74.133-preview. Actualinstalled
base.apk SHA e531c2a1bc4255ef0b704827903ba8c238533299a94327d54823547fdd984811,
81582379bytes, productioncert5efec0f94d84d90e769635a81d51e2f25953d5d5b3cea950a115705d3b5e83e0.
Artifactdir /root/projects/haval-impulse/artifacts/impulse-74133-procfs-release-mini.
Installationreceipt delta-install-20261025T180255Z... under private133directory;
helperstdoutconfirmed actualinstalledbase.apkSHA +Success. Publictempblobremoved.
AllAndroid/nativebuildsMiniONLY; noVPSfallback. Boot/mapphysicalvalidationpending.

Latestfunctionalfixboundedprocfsread: REALFridaFile.readText()withoutn returnsEMPTY
on/proc/self/stat andboot_id despiteexplicitread4096return288/37bytes. Primary
file-staged-result.txt usesdisposablesleep9866/root(noOEMtouch), stagecomplete.
Thusautomaticendpointfailedbeforepublishingloaded: invalidkernelbootidentity.
REGEXHYPOTHESISWASFALSE: actualAPKregexsingle92bytecorrect. eab1192d testsprovedit;
04ee94e2realfixusesreadText(max+1),boot128/stat4096,oversize/typeguards+close.
19Pythonendpoint/assets testsPASS. Testonlyeab+dacf25;905JVM0fail1skiplastMini9df,
latest04eeMiniReleasepassesDebugJVMagain. FullCarPlayregressionguardlastPASS.

CRITICAL CURRENT LIVE SESSION (old9dfpayload): kernelboot79f7b4b4-483e-4199-aba2-
122e8346027f, OEM20459/start1131261, Nativeowner20605 INSTALLED-PINNED9/pinnedtrue/
failureNULL. Nativecode/callbacksVALID; preserve20605andOEM. Javaowner22512alive
butoldprocess-prefixfailedbeforeloaded/receiver dueimplicitprocfsreadEMPTY; preserve
ittoo pendingcleanboot (nonewduplicateJavaarchive/unload). NoSurfacemaplease or5min
started. OldsessionnowpreviouspayloadrevisionafterlatestAPK; managerpreservesmapping
andawaitsnewboot. DO NOTexplicitretry/killOEM/killNativeowner whilepinned.
CurrentautoPrefTRUEpersists; controllerwaitsafteroldsession. FreshP0throughinstalls,
userconfirmedNOphones. RealOEMBTprobeall5supportedprofilesstate0SUCCESS+aggregate
empty, noactiveprojection. Firmwarefingerprintguardsinstalled. Parent0711DACfix
andowneroptionalNULfixalreadyinstalled/proven; oldfailed22453wasguardedTERMonly
prepublication, confirmedexitedbeforelaterrealNative9success. ItisNOTliveanymore.

ROOT HAS ASKED USER via async tool at18:05: "Posso reiniciar o Android da central
agora ... telas e áudio ..." choicesPode reiniciar agora/Prefiro reiniciar depois.
APPROVALISREQUIREDANDPENDING; elapsedtimeisNOTapproval. NeednewfreshP0+noprojection
immediatelybeforeanyauthorizedHUreboot. NoGWMvehiclepowercommands. Userdeferredmap
anddrivingtest. Ifapproved, rebootHUonly, reconnectboundedread-only afterboot, wait
localselfbootstrap, inspect_133.py LATESTvalidation withnewlabel. RequireNEWbootid,
Nativeinstalled-pinned9+Javaarmed+bothliveowners. Preserveanypublishedcallbacks.
Ifownerdefers, finishdocs/sourcepush+finalhonestlyallinstalled/autoconfigsaved but
fullboot/Javaarm/mapvalidationpending; don'tclaimbridgecompletelyreadycurrentboot.

CurrentGitfunctional04eecommitted,4AIcontextfilesmodified. Pushfinalbranchtoorigin
personal rafaelcs28/haval-impulse (previouspushonlya294); noPR15/OTA/tag/publicrelease.
UpdateoriginalnonGit/rootprojectAIcontext withfinalcurrentstate forfuturehandoff.
Privateevidence/helpers /root/projects/haval-impulse/test-artifacts/
install-133-persistent-20261025. Keyfinal-native receipt final-bootstrap-receipt.json
showsNative9+bothownersbutJavafalse (OLD9dfsession). Don'tmistakeitforfinalbootpass.

## ACTIVE 2026-10-25 17:22 UTC — final DAC/owner fix building, car 133 installed

CURRENT SOURCE9df7dd247f6a759557f309f1260ac34ca9aeb277, release/impulse-74133-v9.
Mini signedRelease job haval-impulse-133-9df7dd247f6a7595-20261025T172142Z-16514
RUNNING. Control digest37b9d1476d3e99e59973924f3f27a4d709b551d6464adcfa3c0fd35f6719d5a7.
NoVPSAndroidbuilds. LastsuccessfulMiniRelease21d5e55d(5m34/83tasks), installed
sameversion133 SHA b94ee548f201f43031c5c59097b24bddb0d78ab4b38763873fc01a4cdedc8b4c.
Signedcert5efec0f94d84d90e769635a81d51e2f25953d5d5b3cea950a115705d3b5e83e0.
Priorbaseline133APK SHA86426a2d416c08130f52c56538821a5e285316d7c84f3743b9e5737b84d2aa26
is STILL remote /data/local/tmp/impulse-74133-reviewed/app.apk; useasdeltaBASE.

PhysicalBTproblem SOLVED in21d: DCMtx45NULL=emptyonlyexactfirmware, EMPTYlist=pending;
retainedOFFLINEAndroidBTREADYrecord +noactivecaps admittedONLYafterOEMBTrawBinder
provesall5realprofileproxiesSUCCESS/state0, stablecachedaddressset andaggregateempty.
REALownAppreadonlyprobe confirmsall5state0/SUCCESS1,aggregate(-1)empty SUCCESS1,
adapterON12/code0quirk. UserexplicitlyconfirmsNOphonesconnected. ExactDCM/BTfirmware
hashespinned. ConnDevice FQCNkeptforOEMBundle. SourceData/Javawireunchanged.

FirstREALautoprep21d DID passP0/BTquiet and safewarmrestartedOEM6137->22287,
start952661, sameboot79f7b4b4-483e-4199-aba2-122e8346027f. Thenfailed BEFOREnative
publication. ROOTCAUSEparentversions/runtime0700ROOT underumask077: targetUID1000
CapEff0 cannotreadbridgeorwritestatus. NoBridgeDLLmapped, no cold-state; emptylog,
ownrootCLI22453/start952785 alive argsoldrevision74133-b311fc614550-07956bb33df3.
SourcecoldarmfileBytes BEFOREModule.load/anypin/hook proven byNodeEACCESfixture.
CurrentparentsareNOTyetfixedoncar. Rootguardedcleanup ofONLY22453 runninglocal
execsession58463 via private stop-unmodified-client.sh; checkresultbeforeproceed.
NEVERkillifbridge/pinnedstate appears. TargetOEM22287 mustremainuntoucheduntilnew
managerexplicitguardedretry. NoSurface/maplease, noGWMpower orfullcentralreboot.

9df fixesall3parents ROOT/versions/runtime ROOT:ROOT0711 BEFOREexisting-version
branch; childSystem permissionsunchanged. Alsoownerloop exactargs normalizesoptional
finalNUL (real/proc22453cmdlinewasunterminated; oldtrailing-spaceprefixwouldmissowner).
Persistentfailuremessage/stack nowinsafetyfile; DUMPconfigreceiver optionalboolean
extra_retry=true callsSAMEguardedUIreset(no mappings/no owners; freshworkerP0checks).
25lifecyclePythonPASS inclREALUID1000DACreproductionandowner4valid/24rejectcases.
NewBTpureJUnit11passedpreviousMini; needfinalMiniRelease/JVM.

NEXT: fetch9dfMiniRelease NEWdest, validate_apk.py --release exactsourcecommit.
Build transportdelta using PRIVATE build_transport_delta.py baselineold86426APK
->newsignedAPK ->newdir. install_delta_133.py baselineLocal newLocal deltadir
validatesprod/hashes/reconstructsMINIbytes, freshP0/noprojection/install-rsameversion,
verifiesactualinstalledAPKhash; transfersONLY~4MBgzip viaexistingtemporaryHTTPS.
First21d update successfullyusedthishelper(rootreviewed,18offlinechecks). DO NOT
retransfer69MBunlessnecessary. CurrenthelperBASEfixed86426andremotebaseunchanged.
Afternewinstall, rootbroadcast CONFIGURE_CARPLAY_BRIDGE --ez extra_enabled true
--ez extra_retry true -p package; thisexplicitlyclearsoldfailedbudgetONLYifno
mappedbridge/owner. Wait20sec, inspect_133.py NEWvalidation --label final-ready;
requireinstalled-pinned9,pinnedtrue,NULLfailure,Javaarmed,bothliveownersidentity.
VerifyApprestart ONLYP0/noproj: ownImpulseforce-stop+start, preserveOEM/injectors.
Fullcentralboot/maptestdeferredtolaterowner. Neverclaimmapfirstframevalidated.

Private helpers/evidence /root/projects/haval-impulse/test-artifacts/
install-133-persistent-20261025. Helpers inspect_133, validate_apk, delta builder,
delta installer allready. Ifnewattemptfails, newSafetyJSONpersistentfailurestack.
RepoAIcontextmodifieduncommitted; code9dfcommitted. Personaloriginbranchpushedonly
a29444d2 earlier; pushfinalcode+docsatcompletion. Upstreamv9tip5ccd91e2all6today
alreadymergedd6e2d216 andverifiedlatest. NoPR15/OTA/tag/publicrelease scope.

## ACTIVE 2026-10-25 16:04 UTC — final Release retry, central still 132

Current Android/build source a29444d257af49eac0ce2bc7448f49d5b02b291a.
Mini Debug6124febc SUCCESS2m27s/49tasks; fullJVM894 total,893pass/1skip,
including15bootstrappolicy+12quiescencewindow. DebugAPK verified assets/ELF/ESM,
156767461bytes, SHA2c620e2835c5c57d8f04fcd66bad8e01fd469afea1229ea4e61531a93e9edd81,
notproduction-signed and NOTinstalled. Private fetchedDebugdir
artifacts/impulse-74133-persistent-debug-mini.

FirstRelease6124febc failedafterR8 at generateReleaseLintVitalReportModel:
implicit generated-assets dependency. a29444d2 explicitly links ALL variantlint
consumers to asset generator; no Android/runtime source changes from Debugpass.
Audited control digest37b9d1476d3e99e59973924f3f27a4d709b551d6464adcfa3c0fd35f6719d5a7.
Current signedRelease74133 job
haval-impulse-133-a29444d257af49ea-20261025T160032Z-30377 RUNNING on Mini.
No VPS Android builds. No133 install or bridge enabled yet.

Owner confirms central online waiting. Readonly freshP0; boot79f7b4b4,
OEM6137/start2272, no projectiontasks, mountedserviceMD5b61 exact.
Currentvehicle132. Do NOT repeat oldmanualinjection. Await signedRelease,
fetchNEWdir, verify using private install-133-persistent-20261025/validate_apk.py
(--release --source-commit exactsha), prepare_https.py temporary artifact then
install_133.py APK transport-https.json (freshP0/no projection installguards).
Enable via DUMP-protected CONFIGURE_CARPLAY_BRIDGE with extra_enabled true;
inspect_133.py validation.json verifies nativeinstalled-pinned9/Javaarmed/owners.
Only aftersuccessfulready, safeP0/no projection, verifyImpulseapprestart survives
withouttouchingOEMowners. Fullcentralboot/map/driving validation deferred.
Do not GWMpoweron/off. NoOTA, tag, publicrelease or PR15 update this scope.

## ACTIVE 2026-10-25 15:51 UTC — final candidate 133 on Mini; central online

Current source 6124febc, release/impulse-74133-v9. User confirms central online
waiting for installation. Read-only telemetry fresh P/0. Still production74132;
no133 installed yet. No map/driving test or central reboot authorized this turn.

Mini attempts: 5bcb9fc9 rejected SourceSet Provider (fixed concrete file path);
3b218741 rejected private Shizuku.newProcess (fixed public IShizukuService Binder,
allpipeFDs closed); a73bc98c compiled+packaged native+assets+APK and ran893JVMtests,
1HUDtest failed/1skipped. Root cause real v9 integration regression: unconditional
AR straight-arrow fallback fabricated a maneuver for text-only CarPlay. 6124febc
restores text-only handling, preserves new AA cases, adds boundary test. NewMini
Debug pending, signedRelease after validation. Do not install earlierfailedsource.

Latest offline checks103NodePASS,42scopedPythonPASS,17lifecyclePythonPASS,
fullregressionlockPASS; generic59Python50pass9fixture-dependent skips. Audited
build-control digest07e4947a8985e28516cf19d853769e95231465703425a46d431e188b0a59af01.
No Android, Gradle, Kotlin or native compilation on VPS.

Pending: successful finalMiniDebug/JVM and productionRelease74133; verify APK
signature/hashes/version/OEMassets/embeddedbundle; freshP0/no projection install;
DUMP-protected CONFIGURE_CARPLAY_BRIDGE boolean extra_enabled=true; inspect local
bootstrapstate/owners withoutstartingmaplease. Physicalcoldboot/drivingtestlater.
Private install/evidence staging /root/projects/haval-impulse/test-artifacts/
install-133-persistent-20261025. Preserve all productionsettings/Minimalist/noOTA.

## ACTIVE 2026-10-25 — version 133 persistent local bootstrap + latest v9

User deferred driving tests and explicitly requested a new installed version that
prepares the bridge locally after central restarts, including Netseek changes today.
Active Git worktree `/root/projects/haval-impulse-133`, branch
`release/impulse-74133-v9`; upstream merge d6e2d216 includes all six v9 commits
through 5ccd91e29bd2eafe651d4c072e13e59567801f49. Personal changes preserved.

Implementation in progress: APK-bundled versioned native/Java assets, local root
bootstrap, boot/app/package receivers, strict DCM quiescence + fresh P/0 checks,
PID/starttime/boot identity, detached dedicated injectors, circuit breaker and UI.
Never persist map-test lease or Surface across boots. Native ELF built only on
Mini. Global legacy `pkill -f fridainjector` removed to preserve pinned callbacks.
Source review frozen for first Mini validation; no 133 install yet. Android/Gradle/Kotlin build ONLY authorized Mini queue,
immutable audited commit and exact build-control allowlist. No VPS fallback.

Read-only central recovery at 15:31 UTC: boot
79f7b4b4-483e-4199-aba2-122e8346027f, uptime~4148sec, stock OEM6137/start2272,
version74132, empty coldgate, no bridge or injector. Thus old PID5629 / injectors
5909/9338 below belong to a PREVIOUS BOOT and are no longer live. Boot reason
reported shutdown; cause of owner-reported restart remains unproven. Private
receipt `test-artifacts/133-current-readonly-20261025T153154Z/state.txt`.

Offline checks: 103 Node interceptor cases, 42 scoped Python packaging/controller
tests, 14 lifecycle guards and full CarPlay regression lock passed. Full generic
Python discovery: 59 cases, 50 pass/9 fixture-dependent skips. Root shell framing
was verified read-only on the central with >2300-byte command, case preserved.
Additional review: root single-flight boot marker, monotonic recovery deadline,
immediate opt-out eligibility revocation, strict unreadable maps/tasks failure,
30-second ready polling and one guarded OEM client refresh after own safe reload.

Pending: Mini Debug/JVM + signed Release133;
verify APK and stage/install once fresh safety allows; enable persisted auto option;
verify local readiness and document real boot/map validation limits. User will
perform the driving test later. Do not start map Surface lease, vehicle power,
central reboot, or repeat old manual injection. Earlier GWM OFF request fulfilled.

## COMPLETE 2026-10-25 11:11 — bridge ready; owner confirms current principalD0

Latestresultsupersedesallactivefailure/investigationnotesbelow. UserCorrija
completedsource+fieldbootstrap. OEM5629/starttime476590 isLIVE installed-pinned,
9entries,pinnedtrue,failureNULL. Nativeinjector5909 MUSTremainalive. NewESMJava
agent reportsloaded+armed; receiverregistered. OwnerreconnectediPhone AFTER
thisactivationandconfirmedprincipalCarPlaynormal. No5minteststartedthisturn,
noBinderSurface/type111/firstD3frameyet; doNOTclaimcleanmapworking.

Sourcee55014b1 pushedoriginrelease/impulse-74132-v9, withmainfix7e1f249d,
loaderflush ecff75e5, reviewedC++/MFIclosure3338b812, kerneltrampfix2763e827,
ESMpackaginge55014b1. Native/AndroidappinputsUNCHANGEDfromMini7eDebugsuccess
2m21s/47tasksincludingARM64JNIandunitstask; downloadedAPK/log/checksumsverified,
notinstalled(Debugcert). CurrentproductionAPKremains74132fromc591; bridge.so
stillMini2f793449d9, separatelystaged. No neednewAPK/versionforJSfieldfix.
54NodemodelPASS;49Pythontests=48pass1optionalconverterskip;fullregressionguardPASS.

ExactC++capture7,812,664bytesSHAd25fdec8..., REAiostreamroot/helper/imbueaudit,
pluspriorPlatformMediaidleworkerreview admitted9extraOEMdeps withnewlinkerprofile
digest5501d81df03cb9e7baf5dbc37d594ce973ae708e13390a4330d3dde5be977ae8.
ActualGumtrampprobed: ProcessrangeNULL,Cloaktrue,Memory.queryProtectionrwx.
KernelpermissionscheckedAFTERflush, null/self/duplicate/alignmentguardspreserved.
Priorfailedattemptsrollbackzero/unpinned verifiedbeforeidlemanualcoldrestarts;
nofailedpinnedkill/retry/unload. LastsuccessfulnativeprocessNOTrestarted.

EndpointrootcausewasCJSexportsbeforeJavaimport. BarearchiveisolatedReferenceError
reproduced; ESMtype=moduleisolatedarchiveexecuted. Newagentartifact
/root/projects/haval-impulse/artifacts/carplay-endpoint-agent-esm-132/clean-map-agent.js
SHA bfe37072bd70faa7399451d247508b077830208d1a688776079050df7c4d0cb9,
540424bytes; manifestpinsmetadata/moduleMode+entry+lock. Builder/readerrejectCJS.
Old1a429e6dendpointartifactINVALIDforruntime—nowrejectedasstale. Itsinjector7437
remainsidlewithuninitializedscript; firstCJSentrycannotreachJava/receiver and
receiverabsencewasverifiedbeforeloadingnewagent. DoNOTkillnative5909ornewESM
agent. No needalteroldidleclientduringphysicaltest; allfreedwithOEMexit.

Private evidence bridge-132-trampoline-fixed-20261025 includesendpoint-esm-result,
safetyproof, finalbridge-ready, commonJS/ESMisolatedprobes. Earlierattempts dirs
bridge-132-fixed-20261025T132412Z, bridge-132-fixed-cxx-20261025. Currentartifact
carplay-loader-fix-7e1f249d/validation.json hasfinalruntime +Mini receipts. Manifest
androidRuntimeValidatedtrueSCOPEmodule/JavaarmONLY; Binder/mapstagesnotvalidated.

Nextuserstep: AppleMapsroute, ImpulseRecursos->TesteCarPlaycaptura+HUD->Iniciarteste
CarPlay(5min), then pullprivatecaptures/cluster/endpointlogswhilecentralonline.
PrincipalD0normalalreadyconfirmedcurrentPID. CarPlay/AAisolation, safety/native
panels and leaseguardsremain. Nevermove/resize/restartprincipal orenableAA.
Ifcaroff/OEMdies, gateempty meansstockboot; newattendedP0/disconnectedcoldprep
needed. Userstartedcarthissession; earlierGWMshutdownrequestalreadyfulfilled.
NOvehiclepowercommands/APKinstalls/displaymoves/AAchangesinthiscorrection.

## 2026-10-25 — loader abort corrected in source; device validation pending

User explicitly requested correcting the failed attended bridge attempt. The
native bridge and installed132 APK are unchanged. The cold JS interceptor now
records module additions and pins/installs only on the attested internal
Android9 do_dlopen outermost successful return, before its public caller unlocks
the recursive loader mutex. It rejects incomplete/nested-failed groups, callers
outside the two verified wrapper sites, untracked threads and unknown new images.
New testdata/android9-linker-profile.json pins the real central linker and seven
reviewed OEM dependencies; existing module identity includes path/base/name/size.
New dependencies require exact file and executable hashes; baseline system libs
are reused, new unknown ones reject. PlatformMedia initializer has an idle worker,
not no worker: REA confirms empty queue, wake semaphore0, wait-before-dispatch.
No asynchronous installation/timing workaround; native module ownership and all
nine entries remain unchanged. Endpoint bundle remains1a429e6d and native remains
793449d9; updated launcher is required (old staged launcher must NOT be reused).

Controller status now bound to original live PID + stat starttime + cmdline and
bracketed reads. Old armed/installed/endpoint files after process death cannot
acknowledge a replacement/reused process. No additional cold-window roundtrips;
cleanup and no automatic retry/kill/unload remain. Code review addressed baseline
identity, cloned boundary manifest, explicit dependency errors and nestedNOLOAD.
Source tests:45Node interception scenarios;48Python tests(47pass,1optional skip),
including22controller and5launcher. Finalfullguard/Mini result follow below.

Read-only linker capture1741640bytes SHA63556e8d8a90ccfbff156c3330a75a2fd0e5955d87000ea77fad1e77c0def06b
is private under test-artifacts/linker-fix-20261025T130532Z. REA genuine dossiers:
loader wrapper ev_457e61e48dc02e84f00b991721b778a32db560ed07c40f409b7adbcf1a0ff6c1;
extwrapper ev_01b06092793110d59a04d344a1dc2a7e4d1340d2ffd94ee4f811d238660b4b66;
internaldo_dlopen ev_89e3ff5462e8e11b6ffa62e3514f4ab7bf716128e77db0f74c3a079559238077.
PlatformMedia4REA dossiers and closure manifest in private
bridge-132-platformmedia-review-20261025. Existing REA CLI6.7.0 used invocation-only
existing Ghidra12.1.4/Java21; no installation or client configuration edits.
No further live restart/injection/installation/power action after failed attempt.
Asked whether owner still parkedP/disconnected; current availability answer
pending. Do not retry merely from online telemetry; new source/build then fresh
coordinated P/0/no projection preflight required. Native map success still unproven.

## 2026-10-25 10:00 - attended cold bridge attempt FAILED; OEM recovered, no retry

Owner said Pronto, initially telemetryN/0; requestedP. Owner confirmedP and two
freshP/0 snapshots plus repeated final gate allowed one reviewed cold attempt.
Staged exact793449d9 native +1a429e6d bundledendpoint +969d2494 launcher reverified.
Private wrapper reused hash-verifiedstage; first pre-mutation wrapper check falsely
classified Telnet greeting as instrumentation (NO mutation); corrected marker-based
guard then one actualrestart6125->23426. Cold absentmodules confirmed, interceptor
armed and startupreleased. Asked owner to connect iPhone, keepP, nofive-minute yet.

OEM23426 then SIGABRT while loading modules. Injector.log actual abort:
linker_phdr.cpp170 Load CHECK did_read_ false; stack __loader_dlopen ->
NativeModulePins+656 (ELF0x127964, sourceinitial_entry_bootstrap.cpp66),
prepareInitialEntries -> namespacepreparation. Synchronous lastonAdded enters
install()/modulepinning while linkerloadunfinished. Nativeprepare precedesnine
replaceFast calls, so no completedentryinstallation/installed-pinned/endpoint.
Existing cold-state.json STALE armed/replacements0/pinnedtrue reflects Script.pin,
NOT healthy bridge. Do not trust status file without matchinglivePID.

Androidauto-recreatedOEM24700; app3260unchanged, no injector/bridge mappings in
newOEM. LocallySIGINTobserver after detectingPIDchange; controllerfinallycleared
optinpropertyandremovedreleasefile. No retry/kill/unload ofpinnedlivecallbacks,
noAPK/config/display/AA/powerchanges. Vehicleownerstartedthissession; previous
GWMshutdownrequestalreadyfulfilled. No remoteoffcommandissued.
Private evidence /root/projects/haval-impulse/test-artifacts/bridge-132-live-20261025T125436Z:
controllerlog, exactinjectorcrash/crashbuffer, systemevents, state/telemetry,
field-result.json andevidencehashes. No nativecodefix/build performed thissession.
Read-onlyreviewagent confirmedprobablereentrantlinkermechanismfromAOSP9; arbitrary
asyncsetTimeoutlosescoldbefore-first-use guarantee, NOT acceptablequickfix.
Next offline: designprovensafeloadercompletionboundary/moduleownership, tests for
incomplete-linkerstate, failPID-boundcontrollerobserver; Mini-onlynativebuild.
MapcleanNOTreleased. Physicalprincipalrendering stillawaitingownerresponse.

## 2026-10-25 09:47 - inert bridge assets staged and hash verified; no activation

Owner answered parkedP/disconnected, then said proceed despite movement.
Fresh rechecks contradicted parked status: D31.2, D34.7, briefP/0, thenD55.4,
D43.8km/h. Did NOT restart/inject/set gate or touch display/power.
Completed authorized stage-only to prepare inert files, preceded by noinjector/
nomappedbridge check and saved old status/log tails. Exact mounted/staged service
MD5b61f0e4d verified, CP/AA visualtasks0, OEM6125. Controller.stage succeeded:
native7798416bytes SHA793449d908e1755c6821362049da39e0efda41f3647ed55951b5929550cddbdf,
launcher template969d2494814b84090b64b84d6fc75498b5fd0a8150ec8af0688ce781e1fdae0d,
full endpoint archive1a429e6d1118e429628ffde3d3172290dd339b39b1b5388cb36558d1797ee895.
Private /root/projects/haval-impulse/test-artifacts/bridge-132-stage-20261025T124529Z
contains preflight, saved prior logs, stage receipt, post-state/telemetry. Stock
processes preserved. Actual activation pending stablefreshP/0 and parked session;
do not treat transient0 asparked or override absentmodules/visualtask guards.
Owner confirmation alreadyexists but fresh telemetry MUST also agree before
cold restart. Prepared assets alone are not installed-pinned/endpointarmed or
proof of principalD0/secondaryD3frame. No Android build or source edits.

## 2026-10-25 09:43 - bridge preparation deferred: vehicle moving

Owner reported car on; readiness read-only confirmed installed132, process3260,
foreground/accessibility services, Minimalist, no Impulse crash-buffer mentions.
Owner then explicitly authorized bridge preparation ("Faca"). Fresh telemetry
09:42:43 showed engine1, gearD,44.9km/h, age1.2s. No staging/restart/injection or
power command issued. Asked owner to report parkedP with CP/AA disconnected.
Required answer pending; do not proceed merely because speed temporarily reaches0.
OEM service mounted/staged MD5b61f0e4d63535a2ef447be559211697b; injector available,
no visual CP/AA tasks or bridge/Frida mapping observed in OEM6125. Local exact
Mini native793449d9 and bundled agent1a429e6d plus manifest verified offline.
Private evidence: /root/projects/haval-impulse/test-artifacts/readiness-132-20261025T124112Z.
When owner confirms parkedP, recheck freshP/0 + visual projection/task absence,
then reviewed controller with explicit native+endpoint-bundle paths. Require
installed-pinned and endpointarmed; keep pinned injectors alive, no hot bypass.
Vehicle was started by owner; previous remote-session shutdown was already
fulfilled. No power commands in this session.

# AI change log

## 2026-10-25 UTC — corrected132 installed and car switched off

- Correctedc591MiniRelease4m48s/81tasks;863JVMpass/1skip,0failures. GuardPASS;
  actualAPKsignature/manifest/hash/HTML/OEMassetsverified.
- cmdpackageinstall-rSuccess;actual74132andinstalledbasehash6de3d0f4...confirmed.
  MainActivityStatusok,processalive,noappfatalobserved,Minimalistpreserved.
- Temporarytransportremoved. GWMexplicitOFFaccepted00:17:20UTC,actualfresh
  engine0confirmed00:17:30UTC. CarleftOFF, noOTAorFridahooks.
- Slowdownloadresumedafterauto15minshutdownandownerContinue. Privateevidencein
  gwm-132-session-20261024 andimpulse-74132-overlays-release/validation.json.
- ManualCarPlay/steeringcasesandindependentD3mapremainunproven,nextattendedtest.

## 2026-10-25 UTC — parked baseline and actual overlay correction

- GWMstartcanonicalaccountVIN succeeded;freshAPK P/0kmh andcentralonline.
  OwnerexplicitlyrequestsGWMoffafterwork. Baseline131logs/screenshotsretained.
- Restoredphysicalinput/sessionauthorization andfullsyncordering; neutralcard
  visibilityfixedatbothDefaultcallers. No resolution/bridgekey/OEM/AAchanges.
- RebuiltDefaultHTML/catalog, unchangedCSS/XML. Guardchecksactualsessioncalls
  andactivefrontendpath, preservingallprohibitions/OEMhashes; fullguardpasses.
- SixNodefrontendmodels/ninePythonpatchtests pass;12JVMtestsaddedforMini.
- PendingnewimmutableMini132release/install/verifyandmandatoryGWMshutdown.

## 2026-10-24 — offline overlay review, live installation deferred

- Owner requestedreview+install, thenconfirmedcarstilloff anddeferredlive session.
  No target connection/power/install occurred.
- Mapped5guardfindingsto2functionalpolicy discrepancies +movedsource: card-only
  permission vsphysicalinputsession, andneutralcardhidesarmedmenu. Currenttheme
  stillretainspermission/screengate andselecteddisplay; physicalfailureunobserved.
- Verified exactcurrentbundledHTMLbytesinthe signedAPK. Reviewedhistoricalpolicy
  andcurrenttests/canonicalcardordering. No functional edits ortest/buildrerun.
- Savedfivecasebaselineplan. Contractrequires baseline/logs/screenshots before
  behavioradjustment. CandidateAPK remainsunchanged; checkercannotbe fakedgreen.

## 2026-10-24 — integrate complete v9 and prepare 74132

- Mini signedrelease validated fromb266cfe6:4m52s/81tasks;93suites/852JVMtests,
  851passed/1skip/0failures. Manifestversion and same131certificate independently
  checked. Queuechecksums/ZIP/OEMhashes verified, nativebridge absentfromAPK.
- APK impulse-74132-release/impulse-74132.apk,76105763bytes,SHA
  c529fdc15ec66b1e82f9de29f15f059d6133455136f9b14067c34e55c682040c.
  Artifact validation.json records source/job/test bounds. No OTA/installation.
- Personal131 plus namespace/Java endpoint fixes; all16 new v9 commits merged.
- Keep personal AA recovery/UI/connectivity/themes; adopt upstream radar timing,
  warning reset, HUD and map changes; retain roundabout reset guard.
- Version74132/1.0.0.74.132-preview; JVM tests required during assembly; OEM
  patcher manual, experimental native packaging unchanged.
- Offline32 Python tests pass/1optional skip,8 patch/guard tests,9 endpoint+30
  cold JS scenarios and observer models pass. Existingvenv resolves audit deps.
- Legacy guard5findings remain; fixed only nonzeroalpha falsepositive withtests.
- Android build assigned only to audited immutable Mini job; no car operations.

## 2026-10-23 — controlador do primeiro passthrough frio CarPlay

- Adicionou controlador operacional que pré-carrega bridge/launcher com hash,
  recusa tasks visuais CarPlay/AA e coordena somente hooks OEM em passthrough.
- A janela crítica especializa e confere o launcher pelo PID novo, exige módulos
  OEM ainda ausentes e estados `armed`/`installed-pinned`; limpa o opt-in em toda saída.
- Não anuncia segundo display, não cria decoder/Surface e não toca D3, resolução,
  SystemUI ou handoff atual. `failed-pinned` nunca reinicia ou tenta novamente sozinho.
- Quatro testes novos, 24 testes Python e 26 modelos Node passaram. ELF ARM64 exato
  do job Mini da branch 131 foi recuperado e teve SHA/exports conferidos.
- Preflight somente-leitura no carro não ocorreu porque o Tailscale estava offline;
  nenhum processo ou arquivo da central foi alterado.

## 2026-10-23 — OTA 74130: recuperação do mapa AA congelado no cluster

- Evidência de campo isolou o congelamento no vídeo CLUSTER: AA principal, HUD nativo e TBT
  Minimalist continuaram atualizando, com processos e displays vivos.
- Trocou o limite vitalício de duas recuperações por orçamento de rajada que rearma após
  60 segundos de frames saudáveis; manteve backoff e exigência de movimento.
- Adicionou timeout de 15 segundos para recuperação presa, com uma segunda reconciliação
  limitada e sem reiniciar a sessão principal do Android Auto.
- Ao perder LIVE, oculta o último frame em 300 ms, mantendo a Surface sob as regras existentes
  de ownership/ACK. Adicionou eventos persistentes de estado, aceite, release e timeout.
- Commit `7a588eed`; Debug/Release Mac Mini passaram, incluindo unit tests, R8 e lint vital.
- APK 74130 assinado pela identidade de produção fixada e publicado com SHA-256
  `9a9a91f9526ff383c53c1dda7f3362643f28d92acc57e820e90615762b9b7237`; download e OTA
  fixo foram conferidos contra os artefatos locais.

## 2026-10-23 — fluxo único de teste CarPlay para 74129

- Substituiu os controles separados de captura/HUD por um único botão de iniciar/encerrar.
- A sessão combinada habilita o HUD automaticamente, delimita os logs existentes do cluster
  com o mesmo UUID e encerra por timeout monotônico exato de cinco minutos.
- Usa lease process-local do logger sem alterar a preferência persistida; leases concorrentes
  não são desabilitadas ao final. Android Auto continua com prioridade e nenhum contrato de
  tema, resolução, Surface ou handoff foi alterado.
- Mantém seta desconhecida vazia e não anuncia mapa limpo: a ponte secundária continua
  default-off até existir uma Surface de produção validada.
- Validação Android/Gradle e assinatura 74129 destinadas exclusivamente à fila do Mac Mini.
- Debug passou no Mac Mini em 2m14s/49 tarefas; Release 74129 passou em 4m50s/83 tarefas,
  incluindo unit tests, R8 e lint vital. Certificado de produção igual ao fixado.
- APK publicado com SHA-256 `635a3b1b3ac55fe0c7a4a97ea61e863ebbaaf4861ba06e2049b91de3766ba932`;
  manifesto OTA fixo atualizado e download CDN com query de versão conferido pelo mesmo hash.

## 2026-10-23 — real Android loaded-code proof and isolated smoke passed

- Read real Android9/API28/ARM64 OEM maps and bounded RX memory; all three segments
  and13 bodies match v3 profile. Installed74127, resident OEM process unchanged.
- Audited immutable9ceda01b compiled on authorized Mini, JVM837/0 failures/errors/
  1 skip. New native ELF hash e7c12e3b... verified on Mini/VPS/car. Debug APK exactly
  unchanged and not installed. Native packaging remains excluded, no release/OTA.
- Added guarded isolated smoke JS in32a030d8; actual Android disposable sleep
  process passed ABI/guards, module observer and ARM64 replacement/trampoline/revert.
  Did not hook/inject into OEM or activate native bootstrap/secondary advertisement.
- Resolved Telnet IUCLC/Base64 corruption via verified lowercase hex/gzip transfer;
  discarded copies never loaded, temporary stage/child cleaned. HTTP/ADB attempts
  did not change authorization or firewall. Fresh P/0/engine0 before/after; no power.
- User permits a useful new CarPlay version; app activation/integration still missing,
  so no misleading clean-map release. Full cold OEM passthrough remains device gate.

## 2026-10-23 — cold Frida initial interception and full executable attestation

- Added inert cold-only installer with PID/cmdline validation, absent-module gate,
  synchronous new-module observation, full file/mapped RX/function attestation,
  bridge ELF validation and native pre-patching module pins. replaceFast originals
  feed existing C bridge; no JavaScript frame callback path or new ARM64 relocator.
- Added native prepare/bootstrap/release with exact RTLD_NOLOAD ownership and
  CoreUtils dlsym checks. Partial failure reverts only in cold window; code must
  reattest before releasing. Ambiguous state/rollback stays process/script pinned.
- 26 Node model scenarios passed; native 15 modes passed ASan/UBSan + TSan;
  Python 16 passed/1 existing converter skip. Warm-refusal test was updated to
  account for the new read-only process identity check. No production behavior
  changed, no Android build/version/signing/OTA or car operation.
- REA traced pinned stack initializer roots/helpers/message constructor; no video
  session or worker creation in inspected bodies. Frida API contracts checked
  against official docs. Android/runtime compatibility remains unproven.

## 2026-10-23 — OEM ABI entries, callback session capture and Unix authorization

- Added nine C entry thunks, gated observation/lifecycle boundary, retained CF UUID
  capture with parent-session TLS/epochs and stop/finalize race invalidation.
- Added single-use UID/token/request/revision/deadline permits, generation checks
  through publication, and real kernel-credential Unix packet endpoint. Protocol
  has no pointer/code/path fields; tokens are erased and ancillary rights rejected.
- Added exact-artifact entry manifest/tests without changing the observer digest.
  Fresh REA CF retain/release wrapper evidence retained privately.
- Final 14 portable modes passed ASan/UBSan and TSan, Python 15 passed/1 skip.
  An initial synthetic exception assertion was corrected to check runtime-level
  containment (the inner boundary catches first); final suite passed. A socket
  test helper name collision was qualified as ::send and recompiled successfully.
- No actual OEM interceptor/module attestation/bootstrap provisioning or car use.
  No Android build/version/signing/OTA; native packaging exclusion retained.

## 2026-10-23 — concrete callback dispatch admission and route publication

- Added CoordinatedDispatch with RAII active calls, nonblocking freeze on idle,
  pending-entry admission, nested-call support, scoped thaw and single complete
  route-table publication. Added DispatchPreparedHooks integration with the
  coordinator, explicit native owners and capture/epoch providers.
- Eleven modes passed ASan/UBSan and TSan on final portable source; new cases
  exercise a blocked frame, nested callbacks, callback/capture/epoch exceptions,
  competing/cancelled freeze, all nine targets and principal forwarding after
  warm install/secondary close without original Initialize.
- Not a live inline hook engine: initial OEM interception, real authentication,
  module attestation and capture remain missing. No Android build/release or car use.

## 2026-10-23 — inert coordinated hook installation source

- Added explicit trusted preparation and quiescent publication capabilities;
  default disabled, nonblocking coordinator contention, fresh principal adoption
  and epoch recheck before process registration. Pins installation ownership in
  adapter. Failed atomic publication closes secondary and permanently consumes
  the process slot, retaining resources rather than risking an unload/retry.
- Added fake-backend success/failure/competing-registration modes, preserving
  original frame forwarding and zero original Initialize calls. No actual hook
  engine, authentication backend or vehicle operation. Android build deferred.
- Final source compiled on the Linux host with g++ C++17/Wall/Wextra/Werror.
  All nine modes passed ASan/UBSan and TSan (18 final mode executions), no sanitizer
  diagnostics. These are portable C++ tests, not coordinator-host Android builds.

## 2026-10-23 — exact OEM getter ownership and downstream caller analysis

- REA/Ghidra read-only queries traced the captured getter through displays delegate,
  platform copy-property and server info response. Getter call/status/extra retain
  corroborated in assembly; inline CFL displays constants correlated from ELF.
- Documented exact coordinates/hashes, six Evidence IDs, replacement ownership and
  the unresolved overall OEM reference balance. No speculative compensating release.
- No runtime edits, Android build, new version/OTA, library publication or car access.

## 2026-10-23 — combined Mac Mini Java/JNI/ARM64 and unit validation passed

- Source 1f1a1f7d pushed privately, exact build-control digest reviewed/allowlisted.
  Debug now depends on testDebugUnitTest, so the authorized queue actually runs it.
- Mini job finished successfully in 2m19s, 47 tasks. XML: 837 tests across 93 suites,
  zero failures/errors, one intentionally skipped radar seed generator (unset output).
  All seven experimental Debug unit tests executed/passed, plus AA/radar regressions.
- Actual linked AArch64 ELF and JNI/runtime exports verified; fetched hashes passed.
  Debug APK keeps four ABIs and unchanged manifest; native bridge remains excluded.
- No version bump, production signing, publication, install or vehicle operation.
  Debug artifact is internal and must not replace the vehicle release.

## 2026-10-23 — OEM C boundary, repeat getter and warm adoption source

- Added noexcept adapter C entries, exact original error/array fallback and owned
  replacement release accounting. Repeated/concurrent queries reuse generation,
  not a decoder. Legacy/runtime registration share a one-shot atomic reservation.
- Added explicit principal adoption without OEM Initialize for a future verified
  warm install; no automatic live capture/hook or source of principal proof added.
- Adapter six process modes passed ASan/UBSan and TSan, including concurrent getter,
  close during preparation and registration contention. Ingress/session/runtime
  regressions recompiled/passed. Tests use fake OEM arrays/callbacks/decoder only.
- No Android build, version, commit/push, signing, OTA or car commands. Caller must
  still validate real ownership/epoch/module targets and quiesce installation.

## 2026-10-23 — integrated native runtime, source/host tests only

- Added runtime linking pre-create ingress, generation/advertisement and secondary
  decoder, with exclusive runtime binding, geometry guard and principal isolation.
- Surface adapter now validates native window size before factory/runtime setup;
  Android additions remain uncompiled and no hook/enabled C bootstrap is installed.
- Six synthetic runtime scenarios passed ASan/UBSan (20 repeats) and TSan, including
  primary progress while secondary submit/close blocks. Current session regression
  recompiled/passed. No claim of OEM/Surface/codec/video execution.
- No Android build/version, commit/push, signing, OTA or vehicle commands. Combined
  Mini validation and seven Debug JUnit methods remain pending.

## 2026-10-23 — guarded experimental cluster host source

- Added dedicated-slot host connecting the consumer, with read-only AA/native
  CarPlay guards, fresh explicit authorization and teardown of its child only.
- Snapshot clock uses elapsedRealtime to expire permissions across deep sleep;
  checked on start/pre-draw/grant ACK/events plus active-only 250ms polling.
- Added three policy JUnit methods, not compiled/executed. Prior native regressions
  passed; no claim of host lifecycle/device validation or atomic global arbitration.
- No app call site, production layout/manifest change, build/version, commit/push,
  signing, OTA, install, AA mutation or vehicle command. Combined validation pending.

## 2026-10-23 — fresh cluster consumer source, not built

- Added explicitly enabled Debug-only display-3 TextureView consumer with fresh
  texture, off-UI-thread Binder grant/revoke, no principal Surface reuse or call site.
- Retains queue until confirmed producer retirement and framework detachment;
  unconfirmed revoke holds one bounded quarantine slot, preventing new consumers.
- Added four retirement JUnit tests (not executed). Native session ASan/UBSan/TSan,
  advertisement and lease regressions rerun successfully; not Android validation.
- No Java/Android build, version, commit/push, signing, OTA, install or car commands.

## 2026-10-23 — generation-scoped CarPlay session, source only

- Added SecondarySession coordinator, exclusive lease binding and guarded atomic
  ownership handoff against session/direct lease revoke; stale generations reject.
- Surface transport now retains session/generation and closes it on JNI revocation.
- Host session tests passed ASan/UBSan and TSan; fake backends/arrays only, no OEM
  execution. Includes close during preparation, parallel publication, rearm, direct
  retire and independent session progress. Prior lease/advertisement tests passed.
- No Android build, version bump, commit/push, signing, OTA or car commands. Current
  source requires combined Mini validation later; loader/consumer remain missing.

## 2026-10-23 — Netseek port and secondary advertisement source, no release

- Ported 7c4f9fc6 functional HUD/AA fix with narrower same-direction zeroed-EXIT
  retention, four boundary test methods, preserving radar/tracker protections.
- Added default-off copied-array alternate advertisement builder with explicit
  captured ABI, geometry, UUID and readiness checks, ownership/rollback tests.
- Added lease active-state and native Surface route readiness inspection. New
  host advertisement ASan/UBSan and lease ASan/UBSan/TSan passed; prior native
  bridge/ingress and observer mock tests passed. No Kotlin/Android tests run.
- User requested no new version yet: no build, version bump, signing, OTA, install,
  commit/push or vehicle command. Future combined Mini validation required.

## 2026-10-23 — independent Surface transport prototype

- Added explicit Debug-only Binder Surface endpoint and native bounded registry,
  with UID/token checks, owner death, single claim and independent revoke.
- Portable decoder lease passed ASan/UBSan and TSan, including blocked submission
  revocation and an independent decoder continuing to submit. Python 14 and prior
  bridge/ingress/observer host regressions passed; no Android runtime test claimed.
- REA/DWARF verified alternate-display API/signature and captured type 111; common
  dictionary builder accepts 110/111. No advertisement hook or runtime assumption.
- Native library remains excluded; no loader, Surface consumer, OTA or car commands.
- Source 7e707bc passed authorized Mac Mini Java/ARM64/assembleDebug in 1m55s.
  JNI exports and DEX class verified, manifest unchanged, four ABIs retained;
  native bridge still excluded. Fetched checksums verified, internal Debug only.

## 2026-10-22 — native bridge Mac Mini validation passed

- Private source commit 07567766ab6746a5fcc10ca2dfa64a06463e9915 pushed with consent.
- Audited/allowlisted Mac Mini job built and linked ARM64 backend and assembled
  Debug successfully in 2m9s; no Android build occurred on the coordinator.
- Fetched hashes verified; bridge .so/C++ shared runtime excluded from APK and
  all four existing APK ABIs retained. Debug artifact is not an OTA candidate.
- Native bridge passed ThreadSanitizer; all host ASan/UBSan and 12 Python tests
  passed. No Android runtime/CarPlay or vehicle validation claimed.

## 2026-10-22 — default-off native bridge prototype

- Implemented fixed-route OEM/secondary core, identity-before-creation gate,
  per-stream serialized decoder ownership and independent secondary shutdown.
- Added bounded avcC SPS/PPS parser and Android codec/window/worker backend,
  requiring explicit timestamp conversion; unknown completion variants rejected.
- Host ASan/UBSan routing/failure/concurrency tests and AVC fuzz fixtures passed.
- Added compile-only ARM64 CMake integration, excluding the result from APK and
  statically linking C++ to preserve existing runtime dependencies/ABIs.
- User approved private commit/push and Mac Mini validation only; no OTA/install.

## 2026-10-22 — first isolated native component and recovered callback ABI

- Recovered exact callback signatures/layout from captured stack DWARF and
  cross-checked main display/Start/ProcessData with Ghidra through REA CLI.
- Identified Initialize-before-UUID ordering; table-only routing is unsafe.
- Added bounded native NAL conversion and observed ABI header, not linked to app.
- Host ASan/UBSan passed 14 fixtures + 10,000 seeded cases; twelve Python tests
  passed, including real H.264 native-conversion/decode hash equality.
- No Android build, interception, vehicle change, publication or clean-map claim.

## 2026-10-22 — native loader/identity tracing and dual host decoder test

- Traced explicit CoreUtils proxy dlopen/dlsym and AirPlay per-string identity path.
- Extended audit with adjacent printable literal evidence and loader regression.
- Added real synthetic H.264 FFmpeg decoder lifecycle test with independent
  secondary stop/restart and changed dimensions; all 11 tests passed.
- No OEM/Android decoder, second CarPlay negotiation, vehicle or APK claims.

## 2026-10-22 — offline CarPlay secondary-video audit

- Added hash-pinned, read-only AArch64 function/PLT/callback-table auditor and tests.
- Identified seven stack video callbacks forwarded by the native proxy, without
  treating that boundary as a safe hook or proven second stream.
- Nine Python tests passed with private captured binaries; no OEM files committed.
- Documented native singleton blockers, loader/ABI/ownership gates and real
  dual-decoder validation requirements; no Android/runtime/vehicle changes.

## 2026-10-22 — experimental windshield HUD CarPlay text (74127)

- Added session-only opt-in text feed, generation/expiry/priority policy and regression tests.
- Only AA native-HUD deliveries use the selector; all AA fields and telemetry remain intact.
- Shared theme arrow fallback makes unknown CarPlay codes unsafe; therefore no CP JSON or guessed arrows are published.
- State-1 text only; arrival/pending/recalc/null/unknown states withdraw input, with documented existing HUD hide delay.
- Updated private-session evidence and architecture; no raw route data committed. Mac Mini signed release/R8/lint vital passed, 826 tests, zero failures/errors, one skipped; all 14 policy tests passed.
- User explicitly accepted windshield HUD display 4096 rather than cluster display 3 for this test. APK/OTA published and downloaded hashes verified; certificate matches 74117. User later took over manual installation; automation stopped at download_started before package install. Prior shutdown confirmed; no further vehicle commands authorized by this continuation.

## 2026-10-22 — OTA 74126 diagnostic preparation on 74125

- Compared 74125 against 74124; preserved HEV overlay crash fix and readability changes.
- Added pure, tested diagnostic payload classification; raw values and wire transport remain unchanged.
- Added null/inactive/candidate/unconfirmed counters, duration and route start/end markers.
- Prevented misleading “Orientações recebidas” status for non-null inactive/default callbacks.
- Waze vehicle capture delivered inactive defaults; follow-up Apple Maps provided 177 callbacks including 158 active-state payloads with roads/distances. No video stream proven.
- No private raw logs/report committed; Mac Mini unit/release/R8/lint vital passed: 812 tests, zero failures/errors, one skipped, including 11 new summary tests.
- Signed 74126 published, downloaded APK hash matched and fixed OTA manifest verified; pinned certificate matches 74117. No installation or road validation of 74126 performed.

## 2026-10-22 — OTA 74124 preparation

- Imported upstream `97f8ef1cbfbc45545a7581a950c9eb77a8448c0a` and `414a20fb2a99cbceaacad753d522289945f420b8` without conflicts.
- Kept AR map/radar coexistence and roundabout countdown changes.
- Guarded null roundabout steps before carrying approach minima across identities.
- Kept raw radar geometry and passed-camera thresholds while applying the 20-metre lead once to warning thresholds and displayed distance.
- Added six roundabout regression tests and three radar tests, each radar case exercising both road geometry and line fallback.
- Updated radar architecture and upstream provenance. Full unit tests and signed release assembly are assigned to the Mac Mini queue.

## 2026-10-21 — OTA 74123 preparation

- Imported Netseek PR 14 at `15ce75fa07d4cbe4bedd00f308a9ce2e298a6cf0` onto the signed 74122 base.
- Added manual sixty-minute CarPlay navigation capture in Resources with counts and app/incident markers.
- Added bounded Parcel decoding and a real-Android self-test before subscribing; unknown enums remain raw.
- Added generation-scoped bindings, explicit cleanup, bounded callback admission and private rotating no-backup logs.
- Added JVM tests for decoder order/truncation, log bounds/failures and concurrent queue admission.
- No publisher, AA, OEM APK, display, bridge or alert-threshold changes. Vehicle delivery remains unverified.
- `git diff --check` passed. Android unit tests and signed release build are assigned to the Mac Mini queue.
- The static CarPlay regression lock reports five missing legacy tokens/paths. All five are identical in the 74122 baseline; protected source bytes and OEM APK hashes are unchanged.
- First Mac Mini run compiled production and tests, then reported 791 tests, one failure and one skip. The new filesystem-failure test exposed rotation accepting a directory in place of a log file. Added explicit regular-file checks; rerun required. No failed artifact was published.
- Final Mac Mini run on `8918d3a771acb0ab21f717a01e0583840a53f02a`: 791 tests, zero failures/errors, one skipped; signed release, R8 and lint vital passed. Production certificate matched the pinned identity. Published 74123 and verified both downloaded APK SHA-256 and fixed OTA manifest. Vehicle installation, Android self-test execution and real guidance delivery remain pending.

## 2026-10-21 — OTA 74122

- Integrated Netseek PR 13 commit `749e34e500bdf85616abe473b50ace6eedcd1df9` onto the private `74121` source base.
- Scope is limited to radar cache validation, per-source refresh/retry state, settings text, tests and radar documentation.
- Preserved Android Auto cluster recovery, CarPlay, themes, alert thresholds and bundled radar datasets unchanged.
- Validation is delegated to the authorized Mac Mini release queue for unit tests, R8, lint vital, release assembly and signing-certificate verification.

## OEM ingress and observation preparation

Added bounded pre-creation identity adapter and exception-safe C ABI, default
passthrough, plus exact-library profile generator and manual bounded observer.
Python 14 tests, Node observer mocks and native ingress ASan/UBSan + TSan passed.
No runtime integration, OTA publication or vehicle operation. See README and handoff.
Private source 8e2f204 compiled/linked ARM64 and assembled Debug on Mac Mini in
2m; all 11 C exports verified. New native code remains excluded, so APK is byte
identical to the previous validation build. Checksums verified; no JVM suite or
vehicle runtime test claimed. Private coordinator receipt retained.
# Cold CarPlay startup gate and auto-arm tooling — source staged, 2026-10-23

- Added an opt-in 10-second gate before `CarPlayService.init()` in a staged OEM
  service patch. Default startup remains immediate; release requires PID plus a
  fresh 32-hex nonce and otherwise times out to stock.
- Added a reviewed-profile launcher generator with fixed bridge bounds and
  phase-only status messages.
- Added a Mac Mini build task that produces, signs and re-decodes the staged OEM
  APK without replacing the currently bundled asset.
- Local validation: six Python tests, 26 existing cold-interceptor Node models,
  shell syntax and diff checks passed. Android/Mini build still pending at this
  changelog entry; no APK, OTA or vehicle change was made.

- First immutable Mini run failed at aapt2 manifest relinking because the OEM
  APK has no resources table. Follow-up preserves the original binary manifest
  with Apktool `--copy-original`; no staged APK was produced by the failed run.
# 2026-10-23 — embed reviewed default-off CarPlay cold gate

- Incorporated the exact Mini-validated `TsCarPlayService` cold-gate artifact,
  SHA-256 `ad019ce091ef55bbf57f7e242ce9cdb647a8596f1e1f7d28d0c7f340957dba01`.
- The gate is inert without an explicit 32-hex nonce property and remains a
  passthrough-only test; no D3 Surface, second-display announcement or clean map.
- Debug and Release builds now re-decode and semantically verify the committed
  artifact instead of patching/re-signing it a second time.
## 2026-10-23 — CarPlay clean-map runtime handoff (source checkpoint)

- Connected the pinned cold entry bridge to Surface-backed runtime preparation without restarting the principal stream.
- Added authenticated OEM-to-app endpoint transport, a dedicated display-3 consumer slot, and automatic gating from the five-minute CarPlay test.
- Added live loaded-module display API resolution, type-111 advertisement preparation, JNI native registration, and a persistent OEM control script.
- Kept native packaging excluded and activation default-off; Android compile and vehicle stream/frame evidence remain pending.
- Follow-up `81923701` passed the authorized Mac Mini Debug build and JVM suite; extracted ARM64 bridge SHA-256 `aeefaa91be9dc805047e3006cfdb73ea45dd4b94ed67891d956f4cd40b534411` is now the controller default.
## 2026-10-27 — v9 bad577ea integrated; 148 held after manual-retry report

Merged the four new v9 commits; two are effective HUD preset/route-trace changes
and the apps change is reverted upstream. Corrected the automatic preparation
attempt scope from whole Android boot to exact OEM process identity, including the
failure circuit, root marker and explicit-reset cleanup.65 portable tests,12 endpoint
scenarios, OEM lock, full Mini JVM/Release/native/R8/lint/signing passed. Exact148
APK ad32b7b5... was verified. Owner then reported manual retry also fails, exposing
an unresolved orphaned/ambiguous-mapping path not fixed by process scoping. Release
returned to draft; preview remains147. No vehicle mutation or OTA promotion.

---

# Upstream netseek v10 changelog (merged into the dashcam branch on 2026-12-03)

The sections below come from `netseek/feature/new-screen-enhancements-v10` (oldest first, newest at the end). The sections above are this branch's own record (newest first).
## 2026-12-12 — 360° camera view on open (setting + wheel-button view)

- New `CameraView` (models), `CameraViewSelector` + root helper `CameraViewTool` (managers): when `sys.avm.preview_status` → 1, apply the wheel button's view or the general setting (`avmDefaultView`); front/rear/left/right via `HUT6_SGL_VIEW_SEL`, side-by-side via `HUT6_VIEW_SOFTSWITCHCMD`=1. Not in R; side-by-side released on close / R.
- Settings: "Vista da câmera 360° ao abrir" (Segurança); picking "Abrir a camera sem interrupções" for a wheel button pops up the view choice.
- Fix: theme bridge `TRIGGER_AVM_CAMERA` passed the enum name, so it never opened the camera; now passes the key (button 0 = general view).
- Tests: `CameraViewTest`. Car validation: see HANDOFF.
- 2026-12-13 (owner): general setting removed (`AVM_DEFAULT_VIEW` / `avmDefaultView`). Only a wheel-button open changes the view; when the car opens the camera by itself (R, radar, OEM button, theme `TRIGGER_AVM_CAMERA`) its own view stays. `CameraView.resolve(buttonView, gear)`; `CameraViewTest` 7 tests updated.

## 2026-12-12 — 360° camera view select (investigation, no code)

- Added `docs/avm-camera-commands.md`: every camera command found, with access path and test status.
- Car test 2026-12-11, in P: VHAL `HUT6_SGL_VIEW_SEL` 1/2/3/4 switches the open 360° screen to front/rear/side/side (cluster screenshots + `HAP_FD2_SIGVIEWINDCN` readback 9–12). Closed screen: no effect. Key codes 768–775: no effect.
- Not tested: side mapping, switch speed, touch frame. No app build or install by this task.

# Engineering changes — 2026-10-12

- Added Starlight development study from aligned-numeral revision 10
- Kept approved effects/menu typography; added explicit state renderer seam without changing the demo path
- Added mock-only canonical telemetry adapter, host guards and teardown
- Kept development pages out of contract/OTA catalogs; no native or installed-theme edits
- Added geometry/contract/boundary/browser checks and PR-only CI
- Obsidian is handled separately and excluded from this change

Baseline has no tracked `.ai-context` directory or `.agents/skills` packages. Existing AGENTS, theme/bridge/WebView architecture and exact repository code were consulted. These handoff files establish only this task's technical record.

## 2026-10-25 — Native steering preservation

- Added native-selection policy and durable backup/readback adapter for both buttons.
- Limit normal capture to custom short taps; preserve stealth and existing dispatch.
- Added warning UI documenting nonexclusive native/custom double and long actions.
- Added 33 focused tests and `docs/steering-native-preservation.md`; focused tests pass.
- Android integration and on-device UI/behavior validation remain separate checks.

- Isolated Android validation: 596 tests passed; unsigned debug assembly passed. No signing or deployment.

## 2026-10-25 — PR #165: confirmação durável do backup

- Removido o atalho por igualdade no cache do adaptador em ServiceManager.
- A captura exige commit síncrono bem-sucedido mesmo depois de uma falha que alterou a memória.
- FakeStore agora separa cache e disco; regressões cobrem repetição, recuperação e reinício com backup antigo/ausente nos dois botões.
- Atualizado o contrato de fonte para rejeitar o atalho defeituoso.
- Red/green local: 37 testes JUnit, 5 falhas antes e zero após a correção. Java 21 com source/target 11; não é compilação contra a API Java 11.
- Build/testes Android agregados não executados: wrapper falhou ao baixar Gradle 9.3.1 com Network is unreachable. Nenhuma alteração de APK instalado, central ou workflow CI.
## 2026-10-25 — Global cluster AC focus (local review branch)

- Added bridge1.0.2 focus read/save methods over the existing global preference;
  invalid reads fall back without writes and existing scoped preferences stay unchanged.
- Default1.4.44, Minimalist1.0.4 and ApexGT1.0.16 restore before first rendering,
  persist explicit selection, and preserve focus across off/unknown telemetry.
- Late development mock rehydration is one-shot, cleaned up, and cannot replace the
  selection after any valid AC input (including UP/DOWN).
- Rebuilt all three themes through their existing build scripts; Default APK output
  and separate Minimalist/ApexGT OTA packages match their generated source outputs.
- PASS: all three npm builds, cluster-widgets npm check, ApexGT npm check,
  generated package parity, git diff --check. Android validation coordinated separately.
- No bootstrap, firewall, steering integration, UID, signing, migration or deployment changes.

- Isolated Android validation: 570 tests passed; unsigned debug assembly passed. No signing or deployment.

## 2026-10-25 — PR166 follow-up: preserve focus through HVAC snapshots

- Removed the remaining Minimalist telemetry reset of focusArea on HVAC_POWER=0.
  Power telemetry changes power state only, not the restored or explicit selection.
- Added 36 regression scenarios to the existing 10: both saved values, initial
  cache seeding and live subscription callbacks, numeric/string off/on power,
  first UP/DOWN routing, and repeated off/unknown updates after explicit selection.
- Red-before-green: the new test failed on the original code with
  `seed power=0 must preserve temp`; all 46 scenarios pass after the fix.
- Bumped Minimalist to 1.0.5 and regenerated its HTML/manifest via the normal build.
- PASS: npm ci (locked dependencies), Minimalist build, aggregate npm check,
  package byte parity, host lifecycle regression (6 Python tests; 15 inner JVM cases),
  and git diff --check. No other theme, Android production code, bridge or CI change.
- Android assemble/unit tasks were attempted but the Gradle wrapper download was
  blocked by unavailable network (SocketException: Network is unreachable). No
  Android build/unit result or new vehicle/browser validation is claimed.

## 2026-11-10 - Navigation chevron distance (draft PR)

On preview 16a5bef612171ed144f73e0dba7bf786e91c32ce, frameFor replaced
Navigation's guideMeters with the AR-only arMeters (null without an override).
Consequently the always-visible chevron used Float.MAX_VALUE and stayed upright
near turns, while near-only chevrons disappeared. The existing both-layout test
provided an AR override and did not exercise the controller's Navigation path.

- Preserve reported guide distance for HERO/COMPACT/FAR when valid; retain explicit
  overrides, AR interpolation and roundabout exit handling.
- Add three regression tests without an AR override: both turn sides/always modes,
  distance thresholds, compact/far styles, hidden/stopped/disabled/stale cases.
- Static inspection and git diff --check only. Tests, Gradle tasks and APK builds
  were not executed at the requester's direction. No workflow, renderer, layout,
  bridge, theme or vehicle changes. The commit uses [skip ci] intentionally.
- Historical source trace: introduced in 4cc5798898e0862c03e5559bce64ebf7c3a664ef
  (2026-10-20), first merged to preview by PR162 / 2e45dfaa (2026-11-04).

## 10/11/2026 — validação da correção HUD na preview

- Autorizada execução da CI do PR168 sobre a árvore pública da preview.
- Novo commit documental sem [skip ci]; implementação e regressões mantidas.
- Resultados pendentes, sem assinatura, release, integração ou acesso ao veículo.

## 2026-11-12 — HUD guidance: first source to share navigation wins (local integration/carplay-v10)

- Branch = v10 c93373e9 + rafaelcs28 `port/carplay-onto-v9` (netseek PR #16) + Rafael's fixes e93ce5b5 (loader preflight recovery) and fa3df9f3 (TF_ACCEPT_FDS surface grant guard, hand-ported).
- PR #16 routed Android Auto's HUD updates through `CarPlayExperimentalHud.onAndroidAuto`, with AA always winning. Replaced by the neutral `hud/HudGuidanceArbiter`: the first source to share guidance owns the HUD until it stops, then hands over to a source still guiding.
- `AndroidAutoClusterController` is back to its v10 content, plus a read-only `isNavigationActive()` (the CarPlay map gate keeps its old inputs). `CarPlayHudPolicy` no longer rules on AA for the HUD. The map gate (`isAndroidAutoKnownInactive`) is unchanged.
- Tests: new `HudGuidanceArbiterTest` (9). `CarPlayHudPolicyTest`: AA-priority cases moved to the arbiter, and map-gate cases now assert the gate. `AndroidAutoCarPlayRegressionTest` section 2 pins direct AA→HUD (source contract + arbiter).
- Validation (Windows, JBR 21): `:app:testDebugUnitTest` 999 tests, 988 passed, 1 skipped, 11 failed. All 11 also fail on the pre-change baseline and are Windows-only: 10 CarPlay tests need `/bin/sh`, and 1 steering source-hash test is hit by the CRLF checkout (the LF blob matches the pin). Python guards `test_carplay_aa_observer_guards` 3/3 and the new preflight-recovery guard pass (with an `os.geteuid` stub and PYTHONUTF8=1).
- Not done: APK build (NDK auto-installed; CMake/npm/Frida asset generation not run yet), and no on-car test.

## 2026-11-22..24 — CarPlay the Android Auto way (local integration/carplay-v10)

- d279a95e: embedded the cold-gate TsCarPlayService (md5 b61f0e4d…) that PR #16 had omitted. The bridge's service check now passes on the car.
- da34a720: managers/NavigationOwnership. The first source to share navigation owns the HUD, app.navigation.directions and the D3 map. With AA alone the theme sequence is unchanged (NavigationOwnershipCoreTest replays old vs new).
- 4ee7924f: CarPlayNavigationMonitor, always on, mirrors AndroidAutoNavigationMonitor. It sends guidance to the owner and publishes app.carplay.session from the OEM GET_LINK_STATUS.
- 1f0c9930: CarPlayClusterController + CarPlayMapDemandPolicy (AA rules: setting, theme request, session, navigation, owner, 5 s debounce). Persistent demand in CarPlayCleanMapCoordinator; carPlayClusterInDash in the projector; "Mapa no cluster" in the CarPlay card (code default true).
- cbc416d8 / fc7fe0bd: themes Default 1.4.51, Minimalist 1.0.11 and ApexGT 1.0.20. They request the CarPlay map and treat carPlayClusterInDash like aaClusterInDash. The shared tbtCard hides the glyph for text-only guidance and draws slight/sharp/keep/off-ramp turns at the HUD angles.
- Validation: :app:testDebugUnitTest 1014 tests, all pass except the same 11 Windows-only failures. ApexGT npm run check passes. On the car: install + AOT, cold boot healthy, MOUNT_EARLY all 11/12. AA navigation on 11-24 06:35–06:48 went through NavigationOwnership (navigation_owner AA→NONE). Minimalist 1.0.11 had no console errors and no watchdog reloads.
- Not verified: the CarPlay map and HUD text with a real iPhone route (the test iPhone has no SIM, so it can't navigate over wireless CarPlay), and whether the AA map was on D3 on 11-24 (no durable trace).

## 2026-11-24/25 — Theme-agnostic turn-by-turn card (local feature/tbt-host-card)

- Design note `docs/architecture/tbt-host-card.md`, agreed with the owner. Injecting the shared JS card was chosen over a native layer.
- Finding: only ApexGT really blurs behind the card today. Parcel's minifier keeps only `-webkit-backdrop-filter` in Default/Minimalist, and Chromium ignores it. Desktop proxy (`cluster-widgets/dev/bench-tbt-glass.mjs`): blur ≈ 4–6× the compositor CPU of a tinted card.
- Host card on themes declaring `<TurnByTurn owner="host"/>`, with bridge 1.0.3 `getTurnByTurnHost()`. Telas "Card de navegação no cluster": position presets/custom, 70–130 %, styles glass/solid/theme/glass_blur, fill opacity, 15 s sample. Old themes keep their own card.
- Themes: Default 1.4.52, Minimalist 1.0.12, ApexGT 1.0.21. "Exibir Card de Navegação" retired (owner).
- Validation: `:app:testDebugUnitTest` 1029 tests, only the 11 known Windows-only failures; cluster-widgets and ApexGT `npm run check` pass; three theme builds; headless-Chrome check of the injected card on the built packages. No car test.

## 2026-11-30 — CarPlay cluster helper stage 2 (local, not mounted in CarPlay)

- Helper announces the alternate display and altScreen, and observes its stream; loader shim instead of an
  APK patch; manual mount script with rollback. Off-process tests on the car: 0 failures. No Impulse build
  change, no Gradle run (native and docs only).
## 2026-11-25 — Backlog de configurações nav/AA/CarPlay/A-C (só documentação)

- Criado `docs/handoff/BACKLOG-CONFIG-NAV-AA-CARPLAY-AC-2026-11-25.md` com as 4 notas do owner e os locais de código.
- Nenhum código, build ou teste alterado/executado.

## 2026-11-27 — Itens 1, 4a, 4b do backlog de configurações

- Removido "Mover navegação para o cluster ao iniciar"; auto-start nunca move AA/CarPlay para o D3.
- Removido toggle "A/C pelo Haval H6 3D"; pedido do viewer pela API é o opt-in.
- Nova opção HIDE_HVAC_SCREEN (holder do HvacPanelSuppressor); resume do ServiceManager respeita isHeld().
- Validação: assembleDebug ok; 814 testes, 1 falha pré-existente (hash LF vs checkout CRLF). Sem teste no carro.

## 2026-11-30 — Toggle único de navegação no cluster

- Mapa AA no D3 e curva a curva seguem CLUSTER_SHOW_NAVIGATION; linha movida para o card "Exibição do cluster".
- Parte CarPlay em branch separada. v10: 817 testes, 1 falha pré-existente (CRLF). Sem teste no carro.

## 2026-12-01 — Barra v2 Grande e timeout de popups

- Opção de tamanho da barra v2 (60/90 px) com overscan derivado; popups fecham após 5 s sem toque.
- Validação: assembleDebug ok; 825 testes, 1 falha pré-existente (CRLF); 5 testes no emulador com renders. Sem carro.

## 2026-12-02 — Bottom bar Grande 80 px, normal gap 12 dp, "Configurações" shortcut

- Grande is now 80 px; the large metrics scale by height from the 90 px design, with fonts rounded to whole sp.
- Normal v2 dock gap 10 -> 12 dp. The apps popup's "Ajustes" is renamed "Configurações", with the GWM logo.
- Validation: bar unit suites pass; assembleDebug passes; BottomBarRenderTest 6/6 on the emulator. Not tested on the car.

## 2026-12-03 — Bottom bar: Grande 75 px, adaptive gap, swipe down closes, bigger icons

- Grande 75 px; standard dock gap 12-22 dp depending on room; app glyphs +4 dp; swipe DOWN on a tile closes the app.
- Validation: bar unit tests pass, assembleDebug passes, installed on the car (07:39). Gestures not yet tried by hand.

## 2026-12-03 — Bottom bar Grande 70 px with side groups moved in; Minimalist 1.0.13 WARN/PRESS label

- Grande 70 px; temp/seat move inwards by up to 40 dp when the dock leaves room; fan/volume nearer the dock.
- Standard dock gap 12-16 dp. Minimalist WARN label alternates 2 s WARN / 3 s PRESS + back arrow.
- Validation: bar unit tests, emulator renders, the theme label timing checked in a browser.

## 2026-12-03 — WARN / PRESS label in Default and legacy themes

- Ported the Minimalist 1.0.13 WARN/PRESS alternation to v1.0 Default (1.4.53) and the legacy Basic (1.0.9), BasicLight (1.0.9) and Default (1.1.7) themes.
- Validation: `npm run build` for each theme, `node --check` on each built module, browser timing check in all four (WARN at 0.5 s, PRESS at 2.5 s, WARN at 5.5 s, off clears it).
- No APK build or install: another session's uncommitted changes are in the working tree.

- 2026-12-03 13:45: reverted the legacy non-contract theme changes (deed9688), as the owner asked; only v1.0 Default and Minimalist carry WARN / PRESS.

## 2026-12-03 — Telas theme list + Minimalist traction styles

- Telas: theme cards keyed by theme (config dialog no longer switches theme when the catalog loads); installed themes keep their own settings; selected theme first.
- Minimalist 1.0.14: traction_icon_style Nenhum/Carro/Texto/4x4 with animated picture buttons (new optional theme.xml `<optionImages>`).
- Validation: assembleDebug, `*Theme*` unit tests, dev-preview style/label checks. APK not installed (another session's uncommitted work in the tree).

## 2026-12-04: Minimalist 1.0.15, regen and RPM indicator styles
- regen_icon_style (Nenhum / Estático / Dinâmico, green pulse while regenerating) and rpm_icon_style (Nenhum / Dinâmico) with animated picture buttons; the old on/off switches migrate to Nenhum.
- Validation: npm run build in cluster-widgets/source/v1.0/minimalist; checked in the Vite dev preview (state classes, animation only during regen, pulse colours). Not tested on the car.

## 2026-12-04: D3 cluster map blank with an opaque card (GL 0x502) fixed
- ClusterMapRenderer always binds the frost sampler to its own texture unit; draw errors are reported.
- AaClusterVideoHost falls back to the TextureView path if the GPU renderer draws nothing for 3 s; durable `aa_cluster_map` / `aa_cluster_map_local` events.
- Validation: assembleDebug + unit tests (14 known Windows failures); on the car, AA guiding with an opaque card, 84 frames in 3 s and the map on D3. CarPlay not retested.

## 2026-12-04 — Grande bottom bar layout + 5 s popup timeout
- Override button pinned at the right edge, right temp/seat mirror the left; Grande docks 6 apps (+projection) at 55dp tiles, gap +1dp; tap popups (temp/volume/fan, classic sliders) close after 5 s.
- Validation: `:app:testDebugUnitTest --tests '*BottomBar*'` in a clean export, 104/104. Not on the car.

## 2026-12-04 — Bottom bar: bigger icons, tune drive-mode icon, override popup links to bar config
- Apps/phone/drive-mode/home icons larger; drive-mode uses Material Tune; override 40 dp further right; popup "Configurar barra" opens the bar config dialog (hoisted out of the settings LazyColumn); overscan label shows the applied value on Grande.
- Validation: see the test line in HANDOFF (clean export, `*BottomBar*` tests + assembleDebug). Not on the car.

## 2026-12-04: AA cluster map comes back after Impulse restarts mid-stream
- Patched AA Service frees its CLUSTER decoder slot when the codec was released even though stop() failed on the dead host Surface; bundled Service md5 2a057066.
- Validation: aa-patches Python tests 170 OK; on the car Impulse was killed while the map streamed and the map was live again 6 s later without a reboot.

## 2026-12-04 — Default: foco do menu restaurado após reboot

- Bug: `useFocusCycle` restaurava `focus_manifest_menu`, mas o alinhamento de boot em `default/src/core/main.js` lia só o default estático `option_7`, sobrescrevia e regravava o foco. O menu sempre voltava em Gráficos.
- Correção: o boot lê `bridge.getPreference('focus_manifest_menu')`; se for um id válido do manifest, vira `focusedMenuItem` e índice do controller; senão mantém `option_7`.
- Novo teste `default/tests/menuFocusRestore.test.mjs` (3 casos) executa o bloco real do main.js. `node --test` nos dois arquivos de teste do Default: 9/9 passam.
- `npm run build` do Default: atualizou `app/src/main/res/raw/app.html`.
- Dev preview (porta 1235): com `pref_focus_manifest_menu=option_2` e reload, menu volta focado em "Modo EV", sem erros de console.
- Não validado: build do APK, instalação e teste na central. Card ativo continua sem persistência (sem comando HU→carro conhecido; ideia descartada pelo dono).

## 2026-12-04 — TBT card apart from the theme + Telas revamp

- Telas rows renamed and aligned; TBT controls moved into a "Personalizar" popup with a live card preview.
- "Padrão do tema" removed; card placement no longer comes from the theme (ApexGT 130 → 80).
- New "Permitir que o tema use o próprio card" (default on, pref stored inverted).
- Validation: assembleDebug, assembleDebugAndroidTest, TbtHostCardPolicyTest and ServiceChoiceTest passed in an isolated worktree; emulator render checked. Not tested on the car.

## 2026-12-04 — Tanque pronto para abastecer como INFO no mecanismo de aviso

- Medido no carro (2 vezes): o botão da tampa adiciona `Msg_IP_Notification_Important_063` em `car.ipk_setting.alarm_his_info_list`; a lista é histórico (063 fica até reiniciar a central), então só a entrada nova dispara.
- Decisão do dono: usar o mecanismo de aviso (o popup do próprio carro aparece), mas com etiqueta branca INFO alternando com PRESS ⟲. O primeiro rascunho (popup desenhado pelo host) foi descartado antes de qualquer commit.
- Host: `RefuelReadyAlert.kt` + `InstrumentProjector2` (`refuelInfoActive` por 8 s ou até BACK, entra em `recomputeWarningState`; novo valor `warningKind` empurrado antes de `warningActive` e no snapshot). Aditivo ao contrato v1.0.
- Temas: Default 1.4.54 e Minimalist 1.0.16 com `.dashboard-warning-label.info` (branco) e texto INFO; título do Minimalist vira "Informação". `npm run build` dos dois ok.
- Testes (worktree descartável, HEAD f5fb318a + só esta mudança): `RefuelReadyAlertTest` 5/5, `ClusterWarningPolicyTest` 18/18. Suite completa: 1145 testes, 14 falhas fora desta mudança (13 precisam de `sh`, ausente no Windows; 1 hash de `ServiceManager.java`). `assembleDebug` ok com `-x installCarPlayAgentDependencies` após `npm ci` manual.
- Preview Default (1235) e Minimalist (1234) a 1920×720: INFO branco ↔ PRESS, volta a WARN vermelho com `warningKind='warn'`; sem erros de console.
- Instalado no carro 18:41 (APK de v10 91ba4278 + esta mudança; `app.html` do Minimalist 1.0.16 copiado para `files/themes/minimalist/`). Não validado ainda com o botão da tampa. Minimalist 1.0.16 ainda não publicado no catálogo.
- Doc: `docs/architecture/refuel-ready-alert.md`, `themes-contract-v1.md`.

## 2026-12-04 — Failed D3 projector create cleans up after itself

- `InstrumentProjector2`: a throw in `onCreate` (WebView before unlock) now runs the `onStop` cleanup and logs `projector_create_cleanup` before rethrowing; the orphan's watchdog no longer reloads every 15 s all trip.
- Validation: assembleDebug OK; unit tests 1152 with only the known Windows failures; car cold boot 23:48 showed the cleanup event, RETRY_1 success and zero watchdog reloads.

## 2026-12-05 — Durable D0 Android Auto link/video-focus trace

- `AndroidAutoNavigationMonitor` + new `AndroidAutoLinkTrace`: LinkCallback codes 1/2/3/14/15 go to cluster-diagnostics on change (`aa_link_status`, `aa_video_focus`, `aa_video_focus_request`, `aa_nav_focus`, `aa_wifi_error`, `aa_link_callback`).
- Validation: assembleDebug OK; unit tests with only the known Windows failures (new `AndroidAutoLinkTraceTest` 2/2); installed on the car 00:13, callback registered; link events not yet seen (no phone connected).

## 2026-12-05 — Refuel INFO ends 4 s after the unlock % reaches 100

- `RefuelReadyAlert`: `UNLOCK_PERCENT_PROPERTY_ID = 0x214053fc`, `parsePercent`, `decide` (4 s after 100 %, 5 s with no reading, 30 s cap); `INFO_MS` removed.
- `InstrumentProjector2`: `refuelInfoJob` polls the % only while the INFO is up; ends with `immediate = true`; cancelled on BACK and teardown.
- Docs: `refuel-ready-alert.md` updated with the % signal and a "future own notifications" section.

## 2026-12-11 — CarPlay: route guidance without a maneuver distance

- `CarPlayHudPolicy.textDirections`: a guiding state with a road is a route even with no distance (or an unknown unit); published with an empty distance, never a guessed one. Aims at Google Maps over CarPlay (reported to send road + maneuver only). Arrows and the D3 map request now follow such a route.
- Validated: CarPlay guidance/map/HUD unit tests (82) + assembleDebug. Not tested with Google Maps on an iPhone.

## 2026-12-07 — AA map: retry a dropped or never-live D3 stream

- AndroidAutoClusterController re-requests the CLUSTER stream when the Service leaves LIVE mid-route, when a stall restart does not come back, or when a request is not LIVE 10 s after delivery; 5 s/10 s first, backing off to once a minute while the map is still wanted (AaClusterStallPolicy.dropRetryDelayMs).
- Durable `aa_cluster_state` (Service state + reason, demand inputs on a drop), `aa_cluster_drop_restart`, `aa_cluster_drop_resumed`.
- Field cause: map stops 12-05..07 with AA still guiding and owning navigation; 12-06 18:20 never went live. Not the boot race.
- Validated: AA cluster unit tests (60) + assembleDebug in a build worktree. Not yet tested on the car.

## 2026-12-06 — Map card-edge fade shows the insets, not the car gauges
- MapInsetFade redraws the native masks over the AA/CarPlay map fade band (ea87d6ad). Tests 25/25 + assembleDebug in a clean export; not on the car yet.

## 2026-12-06 — Impulse starts at system ready (AA map boot race)
- New `EarlyStartListenerService` (directBootAware no-op listener, auto-enabled via Shizuku); `App` defers start-up to the boot broadcast on an early start; `BootReceiver` runs it.
- Fixed the attach-time mount (StrictMode on the loopback socket; telnet read stopping at the login prompt → `executeUntilMarker`); script ignores SIGHUP; `aa_early_mount` event; startup apps wait for the mount retry.
- Validation: assembleDebug + unit tests (known 3 failures only); car cold boot: Impulse 8.96 s, MOUNT_EARLY 10.33 s (result=1), AA 13.85 s (d016fd5d).
- Committed MainScreenGate (78dfc5c0): close on a live map not yet observed on the car.

## 2026-12-06 — CarPlay early mount; self-compile without -f
- `CarPlayEarlyMount` + `carplay-early-mount.sh`: CarPlay patches + cluster helper bound at Impulse start, before the CarPlay processes; plan recorded by `ensureMounted`; CP_LATE/CP_RACE keep the reload path (de7eda1b).
- Post-install self-compile no longer forces (`-f`): a reboot during it left no compiled code and delayed Impulse 7 s (boot 11:19, both mounts LATE).
- Validation: unit tests (known 3 failures only); car boots 11:29 and owner's 13:53 with iPhone: CP_EARLY, no host reload, CarPlay and AA D3 maps live, no CarPlay restart.

## 2026-12-07 — qcarcam direct-client probe (no app change)

- Added `scripts/experimental/qcarcam-direct-probe/` (probe C source, bench script, README) and `docs/handoff/QCARCAM-DIRECT-PROBE-2026-12-07.md`.
- Validated on the car (root telnet): ION and AHardwareBuffer buffers, 30.0 fps, 3 interleaved bench rounds; frames verified as images. No Gradle build (no app code touched).
- Follow-up: added `gl_sample.c` (EGLImage test) and `nstest/` (namespace test); both run on the car, results in the report. Still no app code changed.

## 2026-12-07 — In-Impulse direct camera path

- Added `camera-native/` module (JNI `libimpulsecam.so` + `AisCamera`); AIDL `openDirect()`/`directBuffers()`.
- `CameraFeedService` serves direct mode; `CameraSource` prefers it with durable-logged fallback; `GlFanout` samples EGLImage buffers.
- Fixed ack-ordering bug found on the car (15 → 30 fps).
- Validation: `:app:assembleDebug` OK (CarPlay npm tasks skipped); `:app:testDebugUnitTest` 1172 run, 11 failed, all unrelated (Windows `/bin/sh`, steering pinned hash); on-car harness 30.2 fps, correct image. Installed-app test not done.
- 2026-12-08 on-car validation of the installed app: direct mode live; A/B 44.0% → 14.1% total CPU; fixed a durable-log key collision (cbd4445a, not yet installed).

## 2026-12-08 — Câmera menu in Minimalist (bridge 1.0.4)

- Added `setClusterCamera` and `ClusterCameraHost`: car camera on a Surface under the theme WebView
  on D3, fed by the existing `CameraSource` → `GlFanout` path. `GlFanout` accepts surfaces it does
  not own; the camera is now shared by the stream hub and the cluster.
- Minimalist 1.0.10 (numbered 1.0.17 while uncommitted): new menu item "Câmera" (360°/Principal, Direita/Centro, Sobrepor mapa,
  Sempre visível, Voltar). Bridge contract stays v1.0; the item is hidden on older apps.
- Passed: `dev/check-minimalist-camera.mjs`, `:app:assembleDebug`, theme build, browser simulator
  (right, centred, config menu, map on/off) with a stand-in picture.
- `:app:testDebugUnitTest`: 1172 run, 14 failed, 1 skipped. Failures are in `CarPlayBootstrapRootTest`,
  `CarPlaySafetyPublicationGateTest`, `CarPlayResidentProofTest` (IOException starting a host process
  on Windows) and `SteeringWheelNativeConfigSourceContractTest` (source hash); none of those sources
  were changed. Gradle was run with `-x installCarPlayAgentDependencies` (`npm` does not start from
  Gradle on Windows; `node_modules` already present).
- `cluster-widgets` `npm run check` stops at `check-ac-focus-themes.mjs` (outdated version pins and
  CRLF checkout). Its scenarios pass with both normalised.
- Not tested on the car. Not installed, committed or published.

## 2026-12-08 — Câmera menu follow-up (owner requests)

- Centro now fills theme.xml `AppDefaultPosition` (1920×596): width matched, top and bottom cropped.
- Centro keeps the options visible on the right (OK moves focus into them); the "OK para config"
  popup remains only with the camera on the right.
- Added "Ambas" (360° + Principal side by side, host variant `full`).
- Passed: `dev/check-minimalist-camera.mjs` (now compares the centred rect with theme.xml),
  `:app:assembleDebug`, theme build, browser simulator with a stand-in picture. Unit tests not rerun.
  Not tested on the car.

## 2026-12-08 — Centred camera follows the map area (owner request)

- Replaces the XML `AppDefaultPosition` rect: full width between the theme's bars (1920×720 with the
  default settings), stopping at x=1498 on the car's own card, with a fade to black at that edge.
- Theme only. Passed: `dev/check-minimalist-camera.mjs` (keeps 1498 in step with
  `AaClusterVideoHost`), theme build, browser simulator (bars hidden, bars shown, car card).
  Not tested on the car.

## 2026-12-09 — Camera position could not leave Centro on the car

- Wheel keys reach `handleSteeringWheelKey` twice; the 50 ms debounce stopped covering the copy once
  the right-hand shade made the first call slow, so ENTER toggled the position twice. Debounce now also
  restarts at the end of the handler; shade masks cached per rect.
- Theme only (Minimalist main.js, cameraScreen.js). Passed: simulator with slow mask + doubled keys,
  `dev/check-minimalist-camera.mjs`, theme build. On the car: theme copied (md5 0b67083e…), Impulse
  restarted; the owner has not confirmed the keys yet.

## 2026-12-09 — Camera: no loading text, timed notice, "Direções", map kept running

- Minimalist: loading text removed; "oculta pelo mapa" fades after 4 s; option "Direções" (ocultar /
  compacto / padrão) for Centro + Sobrepor mapa; the map is stopped only while the camera is pinned.
- Theme only (no bridge/contract/Kotlin change). Passed: `dev/check-minimalist-camera.mjs`, theme build,
  simulator. On the car (md5 be124679…), not yet confirmed by the owner.

## 2026-12-08 — Refuel INFO closes 500 ms later

Owner request: `AFTER_UNLOCK_MS` 4000 → 4500 and the no-reading fallback 5000 → 5500. BACK still
closes at once. `RefuelReadyAlertTest` 10/10; not installed or seen on the car.

## 2026-12-08 — Camera menu installed on the car

- `pm install -r -t` of the debug APK, Minimalist 1.0.17 copied over 1.0.15, `compile -m speed`.
- On-car checks: right 360° and centred Principal screenshots from display 3; `cluster_camera` /
  `camera_stream mode=direct state=live` events; no crash entries.

## 2026-12-08 — Camera menu, second round (owner requests)

- Minimalist (still 1.0.10): centred camera gets black side bars and deeper fades; the options use the
  Ajustes slot and classes (plain menu when centred, popup box when on the right); "Sobrepor mapa"
  applies only to Centro, the right camera always shows and never stops the map.
- A warning no longer removes the centred camera: the app ends it at x=1498 and fades it out over the
  native masks like the map (`ClusterCameraHost.setCarArea`, `GlFanout.setEdgeFade`, camera surface
  now translucent).
- Passed: `dev/check-minimalist-camera.mjs`, theme build, `:app:assembleDebug`, browser simulator.
  `:app:testDebugUnitTest`: 1172 run, the same 14 Windows failures as before, 1 skipped.
  Not committed, not installed on the car.

## 2026-12-08 09:11 — Camera second round installed on the car

- APK + Minimalist 1.0.10. Camera live; full-screen crop/fade follows card 0 in the logs; wheel keys ok.
  Warning, right-over-map and popup not checked on the car. Dexopt left at `quicken` (see HANDOFF).

## 2026-12-08 evening — Camera sizing (owner, after seeing it on the car)

- Full screen was cropped too much at the top: the centred picture is now whole, at the full height of
  the map area, in the middle, with black sides it fades into. Right position: narrower column
  (560 px) with black above and below. "Ambas" is offered only for Centro.
- App: the full-screen picture is recognised by being centred; beside the car's card / a warning it
  fades out between x=1344 and 1498 without being resized.
- Passed: `dev/check-minimalist-camera.mjs`, theme build, browser simulator. APK built in a temporary
  copy (another session had unfinished edits in the checkout). Theme not copied to the car; the app
  changes reached it through another session's 21:33 install.
- ~21:42: theme copied to the car (md5 match), camera live.

## 2026-12-08 night — Soft edges for the side camera (owner request)

- Direita: nothing black painted around the picture; the app fades it to transparent on its left
  (the theme mask's curve) and 48 px at top and bottom. Centro unchanged.
- Passed: `dev/check-minimalist-camera.mjs`, theme build, simulator DOM check of both positions, the
  new shader compiled and sampled in WebGL, `:app:assembleDebug` (APK md5 7f950b69...). Unit tests:
  1172 run, 14 failed (the CarPlay / steering-wheel ones that already fail on Windows), 1 skipped.
  Not installed on the car (installed 21:55, below).
- 21:55 app and theme installed. 22:00 theme fix after the owner looked: the theme's right-hand black
  fade is back, with the picture coming out of it; "OK para config" hides 5 s after arriving.
  Checked in the simulator (stand-in picture, hint timing) and `dev/check-minimalist-camera.mjs`;
  on the car the camera is live. Warning fade over the full-screen camera still not seen.

## 2026-12-08 — Camera detection + night enhancement probe (probe only)

- Added `scripts/experimental/camera-detection-probe/` (TFLite detector runner, Mirage runner, Zero-DCE++/LUT bench,
  PyTorch-free Zero-DCE++ loader, render helpers) and `DOCS/handoff/CAMERA-DETECTION-PROBE-2026-12-08.md` with images.
- Measured on the car with real frames: YOLOv8n/YOLO11n at 320/416 on GPU/CPU/NNAPI, EfficientDet-Lite0, Mirage,
  LUT vs Zero-DCE++. Validation = these on-car runs plus PC cross-checks (TFLite output vs PyTorch; C vs numpy Zero-DCE++).
- No app code, no install, no Gradle build or unit tests (nothing in the app changed).

## 2026-12-09 — Camera: night enhancer + people/animal/vehicle highlight (options, off by default)

- New options in Configurações → Segurança: `cameraEnhance` and `cameraDetect` (`CameraVisionSettings`). Both off by default; off, GlFanout draws as before.
- Enhancer (`CameraToneCurves` + GlFanout effects shader): per-tile curves (gamma by darkness, local equalisation, soft knee against bloom, black point), ~3 Hz from a 160 × 64 readback, smoothed.
- Detector (`CameraDetector`, `CameraDetections`): YOLOv8n-seg 320 fp16 on the TFLite 2.16.1 GPU delegate, ≤10 Hz, tracker 2-of-3 + 350 ms hold. Mask tint + brighten + outline, label chips "pessoa 82%". Rear pane only. Model in the APK (6.9 MB, AGPL-3.0 notice); APK +11.7 MB.
- Validation: `:app:assembleDebug` and `CameraVisionMathTest` (9 tests) passed. On the car via the off-app harness (stored frames, no install, no camera): GPU = CPU output; 1800 runs at 10 Hz with no hang; +25 % of one core with both options on; model load 2.0–2.4 s with the GPU cache (14.6 s cold); day frame unchanged. **Not installed; not seen with the live camera.**

## 2026-12-10 — Camera vision v2: SUV found, thin outline, options in Minimalist

- Owner on the car: a dark SUV not highlighted; border too thick and noisy; wants the options in the theme only.
- Detector input shrunk with 4 bilinear taps per pixel (`camDet` programs): on the owner's frame one tap scored the SUV 0.32, four taps 0.44. Score cut-off 0.30 for every class (vehicles were 0.40).
- Mask 160 × 160: the instance logit interpolated between the 80 × 80 protos, 0.5 on the edge; 40 % of the last mask kept; boxes eased 0.6 per run; box crop padded 3 input px. Shader: thin outline where the mask crosses 0.5, fade carried in rgb.
- Bridge 1.0.5 `setClusterCameraVision(enhance, detect)` (additive); the two switches leave Configurações. Minimalist 1.0.11: Câmera / Posição / Sempre visível / Avançado; Avançado popup = Sobrepor mapa, Direções, Melhoria noturna (Sim), Detecção de objetos (Não), Voltar; BACK leaves the popup first. "OK para config" no longer sticks when centred.
- Validation: `CameraVisionMathTest` 9/9; `dev/check-minimalist-camera.mjs` ok; Minimalist dev preview (keys driven); harness on the car with the new APK: SUV now "carro 40%" with the thin outline (`DOCS/handoff/camera-detection-probe/app-detect-v2-suv.png`). Installed 09:37 (clean worktree build) + theme 1.0.11; theme sent enhance=true detect=false. Not yet seen live with detection on.

## 2026-12-10 — Camera effects on the cluster only; detection loading chip

- Owner: recordings must keep the raw camera (effects, if ever, as post-processing); show that detection is loading.
- `GlFanout`: enhancement, mask and labels only on outputs Impulse does not own (the cluster's `ClusterCameraHost` surface); hub subscribers (impulse-home widgets, recorder) get the plain camera; nothing computed while only subscribers watch. "Detecção iniciando" chip (pulsing, top right of the rear picture) while the model loads (`CameraDetector.ready` / `failed`).
- Validation: harness on the car with `FX_SUB=1`: cluster output has chip at 1 s and the outline at 8 s, subscriber output identical in both runs and plain. Installed 10:06 (clean worktree build), no crash; not yet seen live.

- 2026-12-10 13:43: detection loading chip moved to the bottom centre of the picture, above the theme bottom bar (was hidden at the top right). Harness-checked, installed.

## 2026-12-08 — Overscan reverted while the car is off

- `BottomBarService`: all its `wm overscan` writes go through `writeOverscan`; 0 while `car.basic.engine_state` means main screen off, restored when it is on. Durable event `bottom_bar_overscan_power`.
- `BottomBarBootReceiver`: no longer writes overscan at boot; the service does it once the bar is up.
- Validation: `:app:assembleDebug` passed. `:app:testDebugUnitTest`: 1172 run, 11 failed (CarPlayBootstrapRoot / CarPlaySafetyPublicationGate: no `/bin/sh` on Windows and shell transport; SteeringWheelNativeConfigSourceContract: hash mismatch), none in the changed code. Not installed or tested on the car. Gradle run with `-x installCarPlayAgentDependencies`.

## 2026-12-11 — Minimalist camera "Mostrar"; "Turn-by-turn" label
- "Sempre visível" -> "Mostrar": Neste menu (default) / Em curvas / Ponto cego / Ambos / Sempre (Centro only). A saved "Sempre visível = Sim" becomes "Sempre". "Direções" renamed "Turn-by-turn".
- Em curvas: turn light (ignored with hazards) or wheel >= 60 deg (off below 40). Ponto cego: `bsdLeft`/`bsdRight`. Both stay 3 s after the cause ends. A called side camera hides the screen in the right slot.
- App: four read-only keys added to `ThemeBridgeImpl.getAvailableKeys()` (turn lights, hazard, steering angle); contract doc and THEME_GUIDE updated.
- Validation: `node cluster-widgets/dev/check-minimalist-camera.mjs` ok; browser simulator (doubled keys, fake car values) ok; `npm run build` ok.

- 2026-12-11: camera detection parked (DETECTION_ENABLED=false); night enhancer de-bloom (CameraVeil, curves EQ off, target 0.30, unsharp). Tests 10/10, harness on car, installed 10:59.

## 2026-12-11 — Max AC na partida a frio

- Causa: o Max AC só era avaliado na transição de `driving_ready` para ligado; o app sobe (~13 s) com o carro já pronto, então a transição nunca chegava (cluster-diagnostics de 09–11/12: toda partida a cortina dispara por `driving_ready_poll`).
- `ServiceManager.scheduleMaxAcStartupCheck()`: leitura ao vivo de `driving_ready` 20 s após o init; se ligado, avalia o Max AC (uma vez por processo). O evento continua avaliando; `!isMaxAcActive` evita duplicar.
- `inside_temp` nulo/não numérico agora reentra no mesmo retry (5×1 s) em vez de sair calado.
- Traces duráveis: `max_ac_startup_check`, `max_ac_activate`, `max_ac_skip` (reason `below_threshold` / `already_active` / `temp_unavailable`).
- Validação: `:app:assembleDebug` ok; instalado no carro (push + `pm install -r -t`, compile speed). No carro: `max_ac_startup_check ready=true` e `max_ac_skip insideTemp=25.0 reason=below_threshold threshold=35.0`. Ativação real não exercitada (cabine abaixo do limite). Testes unitários não rodados.
- Cortina do teto 11/12 10:12: não é bug — janela de fechar 09:00–18:00 ativa, abrir usa o padrão 18:00–09:00.

- 2026-12-11 17:31: SCI (CVPR 2022, MIT) on the night camera after the de-bloom, luma gain, night-gated; tests 11/11, harness on car, installed.

- 2026-12-11 18:01: Minimalist 1.0.12: "Detecção de objetos" row removed, always sends detect=false; check script ok; on the car (theme files + reinstall of the same APK to reload), theme sent enhance=true detect=false.

## 2026-12-11 — Camera card-edge fade: car's gauge showed through with a warning up
- Cause (from the cluster-diagnostics order of events, not seen on the OEM layer): with a warning already active at theme load, `cluster_camera card_edge faded=true` comes ~0.4 s after `PAGE_STARTED`, before the native masks are visible (they wait for `onPageFinished`), so `MapInsetFade.capture` returned null and the faded band stayed transparent.
- Fix: `ClusterCameraHost.masksChanged()` (150 ms debounce) copies the insets again; called from `InstrumentProjector2.updateNativeMaskViews()`. AA/CarPlay maps untouched (same weakness possible, not reproduced).
- Validation: assembleDebug OK; installed 17:29 and 18:03 (with `logInsets`). Owner: fine on the 18:03 build; cluster-diagnostics with a warning up shows the insets copy 144x720, bottom strip 100% opaque. Not seen on the OEM layer by me (screencap does not show it).

## 2026-12-13 — Max AC: limite, saída manual e rótulos

- Limite: a tela mostrava 34 °C (padrão dela) sem valor salvo e o serviço usava 35. Agora os dois usam 34 (`MaxAcPolicy.DEFAULT_START_TEMP`). Em 13/12 13:05:52 o sensor do carro deu 35,0 na partida.
- Mudar ventilador/temperatura (barra, tema, volante, Impulse Home ou botões do carro), desligar o A/C ou ligar o AUTO encerra o Max AC, mantém o que foi escolhido e restaura o resto. Antes só algumas telas cancelavam, e o ajuste automático desfazia a mudança (log de 13/12: 7→5 às 13:06, de volta a 6 às 13:08).
- Snapshot de outra viagem é descartado (13/12 restaurou 23,5 no lugar de 24,5). Temperaturas automáticas em passos de 0,5.
- Estado visível: `maxauto` também nos snapshots do tema; pill MAX depois de RECYCLE (Minimalist); MAX à esquerda do ventilador na barra v2; MAX AUTO ON no menu A/C; chave `app.impulse.max_ac_active` para o Impulse Home (aditiva).
- Traces: `max_ac_end` (reason/source/key/value) e `max_ac_temp`.
- Validação: `MaxAcPolicyTest` 10/10; suíte completa: 15 falhas fora desta mudança (14 por `/bin/sh` ou CRLF no Windows, 1 `CompatTranslationLayerTest` com a bridge 1.0.5); renders no emulador (`renderMaxAc`) e tema no simulador. `check-ac-focus-themes.mjs` falha em "live telemetry subscription" (não investigado).

## 2026-12-12 — Minimalist 1.0.13: shorter side fades on the principal camera
- "Principal" centred: fade 10% left / 16% right (was 22/22). Other views unchanged. Not installed on the car.

## 2026-12-12 — Cluster camera: side-by-side without the centre strip
- Flanks only while side-by-side is held (app). Not installed. Soft switch confirmed to do nothing with the 360° screen closed.

## 2026-12-14 — Minimalist 1.0.15: shorter "Principal" fades, side-by-side without the strip

Committed set: the two 2026-12-12 entries above. A "Lateral" choice cut from the 360° view was built and
removed at the owner's request (they want the car's real side camera, which needs the 360° screen open).
