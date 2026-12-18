## CURRENT — merge of netseek v10 into the dashcam branch (2026-12-03, not built)

Branch `merge/v10-into-dashcam`: `netseek/feature/new-screen-enhancements-v10` (155 commits since
bad577ea) merged into the dashcam branch (271 commits). Not built or installed yet: the Android build
runs on the Mac Mini queue.

- Navigation: upstream's NavigationOwnership/AaClusterDemandPolicy/ImpulseStreams model is kept in
  `AndroidAutoClusterController`; our recovery and watchdog logic (decoder failure before LIVE, budget
  re-arm, new-trip fresh demand, not-live watchdog, failed-recovery retry, `holdForSelfUpdate`, route
  watchdog, `StartupAppManager.onNavigationStarted()`) sits on top. The route watchdog now also needs
  upstream's single switch `CLUSTER_SHOW_NAVIGATION` (`navigationShownOnTheme()`), besides the mounted
  AA cluster Service (`isClusterServiceEnabled()`). Upstream's stall watchdog (AaClusterStallPolicy)
  stays removed, replaced by our `checkClusterStreamHealth`.
- CarPlay: upstream's versions of the CarPlay subsystem; our bridge revision pruning re-applied in
  `CarPlayBridgeBootstrapManager`. Our Oct/Nov clean-map diagnostics that were wired only into our old
  versions (cold-attach trace, preflight field diagnostic, grant failure cause, pipeline trace, task
  read, active freshness grace) were removed with their tests.
- Themes: upstream's generated packages; the Default theme's projection menu rule from c591cb53
  (`isRightMenuVisible`) was patched into the minified `app.html`/`index.html` by hand.
- Unchanged by upstream: AA Service APK (ours, md5 7f1aabdf), `scripts/aa-patches/integration/src`,
  `aa-cluster-mount-early.sh`.

## CURRENT — 74162 pausa opcional da dashcam durante recarga

Branch `feature/dashcam-pause-while-charging`, fonte `64dd015d`, publicada e instalada
como OTA 74162. A opção desativada por padrão pausa somente a dashcam HiSilicon em
recarga ativa e velocidade até 0,5 km/h. Preserva pausa manual e gravação de emergência;
retoma somente pausa própria. Build Release no SSD externo do Mac Mini, JVM/native/R8/
lint/assinatura PASS. APK público, manifesto OTA, SHA e tamanho validados. Central
confirmou 74162 sem reboot. Teste físico da pausa/retomada permanece pendente.

Handoff completo: `docs/handoff/HANDOFF-DASHCAM-PAUSA-RECARGA-74162.md`.

## CURRENT — 74161 publicada: cortina automática por horário mais confiável

Branch `fix/curtain-schedule-reliability`, fonte
`35bd8b2a0d88c9a4c4e03f1d9340210e58a9a44a`, parte da OTA 74160. Corrige quatro
falhas do agendamento da cortina: o boot só elimina a espera adicional de 20 segundos
quando `driving_ready` já estava ativo ao armar; READY tardio preserva a estabilização;
temperatura indisponível ou acima do limite libera nova avaliação dentro da janela; e
a janela de fechamento bloqueia a abertura durante toda a sobreposição. A verificação
com até oito tentativas de atuação da 160 foi preservada.

TDD comprovado: o commit de testes `1d7123dc` falhou na compilação pela ausência das
duas políticas; o commit `35bd8b2a` passou JVM Debug e `assembleDebug`. Release 74161
foi compilada no SSD externo do Mac Mini pelo job
`haval-impulse-133-35bd8b2a0d88c9a4-20261118T184854Z-5153`: 83 tarefas, R8, lint,
native, assinatura e assemble PASS em 5m10s. Certificado esperado
`5efec0f94d84d90e769635a81d51e2f25953d5d5b3cea950a115705d3b5e83e0`.

OTA `1.0.0.74.161-preview` publicada. APK público: 104474415 bytes, SHA-256
`d0e216f0b5d1b9164d38432cebf6216544f2b0affc070f73a64de4f79598e816`. Download
anônimo integral e manifesto fixo `app-latest/app-preview.json` foram validados após
a publicação. Teste físico da abertura/fechamento no veículo permanece pendente.

## CURRENT — 74160 corrige entrega dos temas e preserva o radar/HUD da 159

O canal OTA atual é 74159, não 74153. A 158 já incorporou o PR upstream #167 e
a 159 acrescentou o PR #168. A investigação encontrou o defeito de entrega: o APK
159 ainda declara Default 1.4.48 e a branch pública `themes-preview` ainda oferece
Default 1.4.48, Minimalist 1.0.8 e ApexGT 1.0.16. Assim, o comparador de versões não
oferece os pacotes novos. ApexGT 1.0.16 também não contém o card TBT/radar novo.

Branch `release/impulse-74160-themes-radar`: portou o fix funcional e os dois testes
do PR #168; alinhou Default 1.4.49, Minimalist 1.0.9 e ApexGT 1.0.18; regenerou os
três pacotes e o Default embarcado. Checks ApexGT e catálogo completo passam, incluindo
4 casos TBT/radar, paridade APK/OTA e 46 cenários de foco AC. Build Release 74160,
publicação dos três temas e avanço de `app-latest` ainda pendem. Publicar o manifesto
OTA por último e nunca substituir a 159 antes de verificar APK/certificado/download.

## CURRENT — GitHub atualizado e Netseek v10 integrado em branch dedicada

Branch `integration/netseek-v10-20261115` parte do merge mais novo do GitHub do
proprietário (`1934f646`, PR #6). O merge integral da v10 foi descartado porque
reintroduzia histórico v9 já integrado e gerava 16 conflitos. Foram aplicados somente
os seis commits novos de `upstream/feature/new-screen-enhancements-v10`: mapa AA no
cluster por padrão; Default/ApexGT solicitando o mapa; novo fundo Minimalist; sessão
AA mantida durante navegação; ApexGT 1.0.17 com retângulos Ampla/Janela e card TBT;
diálogo do Impulse Launcher limitado a 80% da tela.

Conflitos ficaram restritos a artefatos de temas e metadados. Default e ApexGT foram
recompilados pelas fontes. `minBridgeVersion=1.0.2` foi preservado. Dois checks locais
que ainda esperavam ApexGT 1.0.16 foram corrigidos no commit `2773533c`. `npm run
check` do ApexGT e de `cluster-widgets` passam, incluindo 20 casos de runtime, 6 de
projeção, 4 TBT e 46 cenários globais de foco AC. `git diff --check` passa.
Revisão final também elevou Minimalist de 1.0.8 para 1.0.9; sem isso, instalações
existentes não receberiam o novo fundo porque a atualização dinâmica compara versões.

Build Android/JVM não foi executado: a fila autorizada recusou o commit antes da
submissão com `build_controls_not_approved`, digest
`ab752f6557e1eccfb87aa85674d44764986682c7b89f20d103df3e63d18f621f`. Não houve
fallback local, APK, release ou ação no veículo. A branch foi publicada e o PR #7 foi
aberto como draft. Próximo passo: revisar/allowlist do digest, executar Debug no Mac
Mini e só então retirar o draft e considerar merge.

## CURRENT — 74153 bridge READY; clean-map stream still absent after Surface grant

Public/installed `.153` (`versionCode 74153`) completed automatic bridge preparation
after reboot. The owner then ran the five-minute Apple Maps experiment. The endpoint
accepted the grant and emitted `carplay_clean_map_surface_ready` at 1920x720, with no
policy denial during the observed active window, but the cluster remained blank.
Native pipeline evidence recorded zero packets, IDRs, codec inputs and rendered
frames after activation. The trace proves only `getter_entry gen=0` before the
secondary Surface became active; it does not prove `getter_runtime` or `session_111`.
Current leading explanation is that the already-established CarPlay session did not
renegotiate/re-advertise display111 after activation; this remains an inference until
a pre-connect experiment produces runtime/session111 or packet evidence. The HUD
showing street and distance without an arrow is current `TEXT` path
behavior: `CarPlayHudPolicy.textDirections()` does not decode `mManeuverType`.

Next owner-controlled field test: start the five-minute experiment before connecting
the iPhone, then connect CarPlay, start an Apple Maps route and return CarPlay to the
foreground. Capture the same-generation clean-map/native events. Do not claim the
root cause or visible cluster map until frames are observed and the owner confirms
the image. This documentation/toolkit session authorizes no vehicle action, build,
publication, commit or push.

## HISTORICAL — 74152 field preflight receipt timeout; narrow recovery implemented

Installed/public74152 on boot c87b364c showed bridge unmapped and the loader UI
blocked. Private first-failure evidence is conclusive: before/after environment
identical, injector/policy/fingerprint valid, `--version` returned17.5.2, then root
control timed out at stage `receipt`. Directory remained without success.json;
three owner retries reached `adopt-existing` and exited1. No injection/restart began.

Source now treats only an absent receipt plus the exact known root-owned/mode400
probe leaves as recoverable, deletes those leaves, requires rmdir success (unknown
entries fail closed), recreates root/mode700 and reruns the probe. A valid receipt is
never replaced. Receipt publication timeout is30s; all other bounds unchanged.
Lifecycle guard suite43PASS. Build/sign/install/reboot/READY still pending. Owner is
away at the gym and authorized resolving/installing/testing, including vehicle power
if needed; open/closed parking location was not provided, so do not remote-start a
combustion-capable vehicle until that condition is known. Current central remained
online during diagnosis; no phone or bridge mapping observed.

## ACTIVE — clean-map pipeline diagnostic build, 2026-11-01

Branch `diag/carplay-cleanmap-pipeline-trace` starts at field checkpoint
`fa3df9f3bbefeffe468430c30d41e0c5b3c70e4d`. Joint Codex/Claude source review says
the `TF_ACCEPT_FDS` grant fix is correct, but current evidence cannot distinguish
transient `SNAPSHOT_STALE` retirement from no frames after a valid Surface grant.

Implemented a conservative active-only grace: admission and grant remain strict;
only a Surface already marked ready may retain the last known-positive D0 task sample
through one bounded in-flight/unknown AM read. Live AA, safety UI, competing content,
slot loss and fresh CarPlay task negatives still retire immediately. The dedicated
sampler stamps observations at read start, declares reads over1s unknown and keeps a
100ms minimum post-read gap.

Added `ImpulseCPMap` native milestones for activation/getter/type111/dimensions/AVCC/
packet+IDR/codec input+output+render and app-side TextureView presentation. Logs are
payload-free and rate-limited at powers of two. Full tag capture is deduplicated into
cluster diagnostics on ready/first frame/failure/retirement/end, including forced
terminal capture inside the normal cooldown. Canonical design and field interpretation:
`docs/architecture/carplay-clean-map-pipeline-trace.md`.

Validation before commit: pure Java policy compile PASS; native VideoBridge and
SecondaryRuntime ASan/UBSan PASS; all15 OEM runtime modes ASan/UBSan PASS; endpoint
bundle8(1skip), runtime5, persistent assets7(2skip), residency3 PASS; regression lock
PASS and Android Auto patch unchanged. Local Node callback-signature test cannot run
because agent `node_modules` is intentionally absent; authorized Mac build must run
`npm ci` and full JVM/Android Debug. No vehicle operation or field validation in this
phase. Do not claim visible cluster output until a same-generation field trace reaches
app `frame_presented` and the owner confirms the image.

## ACTIVE — 149 cold direct arm implementation; vehicle OFF

Owner approved a connection experience analogous to Android Auto. Source review
confirmed that true warm injection is forbidden: the reviewed interceptor requires
the three OEM modules absent and installs nine hooks at their cold load boundary.
Implemented the safe equivalent on branch release/impulse-74149-cold-direct-arm:
a genuinely cold OEM process with a fresh explicit CP/AA visual-clear sample can arm
without treating retained DCM rows as a physical phone. Warm restart still requires
the complete DCM/Bluetooth quiescence proof and never runs against an active/unknown
projection. Added identity/ticket-bound short-lived coldAttach safety publication,
separate root packet verification and policy/shell tests. Version defaults are
74149/1.0.0.74.149-preview. Architecture: docs/architecture/
carplay-149-cold-direct-arm.md.

Vehicle capture before this work: installed147/new boot45cec528..., bridge unmapped,
visual CP/AA false, but DCM retained active128/state4/listcount1. Exact DCM APK static
evidence maps128 to USB Android Auto and state4 to CONNECTED; therefore this signature
cannot be ignored globally. Vehicle was switched OFF once and fresh telemetry
confirmed engine0 at23:16:08Z. Draft148 remains unpublished/held; installed/public
preview stays147. No install, reboot or new vehicle action is authorized by this
source phase. Next: commit/audit, authorized Mini full JVM/signed Release149, verify
artifact and publish only after successful validation; physical READY remains pending.

## COMPLETE — 147 installed; new-boot automatic preparation READY; vehicle OFF

Owner installed corrected146 and reported persistent “Aguardando confirmação de
desconexão pela central” with no device connected. Read-only current boot confirms
74146, app/OEM processes alive, visual CP/AA false, TX45 list null, and reason
DCM_RECORD_NOT_RETAINED. The rejected row is exact type0/accepted1/state1/
connection{3=3}/available4096/active0/no active states/no valid BT identity/no USB
nodes. This is an internal DCM/Wi-Fi infrastructure row, not proof of a phone.

Branch release/impulse-74147-dcm-residual classifies only that exact signature
as inactive infrastructure. Real projections, active/nonzero capability, valid BT
identity, USB nodes, changed state/shape and all unknowns still block. TX45 null,
visual absence, firmware identity and temporal settling remain mandatory. Version
74147/1.0.0.74.147-preview. Source926b8ee01762cf6bc7ad691d71208426d5f18b66.
64portable tests/OEM lock and fullJVM/Release/native/R8/lint/prodcert passed on Mini
job haval-impulse-133-926b8ee01762cf6b-20261027T152925Z-12337 in5m19s. ExactAPK
SHA2001c6fea9cffd09618af278c352068dfd9ff5ae74e44745116c269cbcc5fb99,
104353699bytes, payload74147-b7ba15626e9c-a9b5e39900a1. Publicrelease425649180,
tag/publicwholeAPK and preview asset682031213 readback verified. Stable untouched.
Owner then explicitly authorized GWM ON/install/reboot/OFF and confirmed the prior
P/open-area condition by replying “Pode fazer”. Fresh telemetry showed P/0kmh.
GWM ON was accepted once and fresh-confirmed. Head unit downloaded the public APK,
verified exact size/SHA, installed with PM Success/version74147, and rebooted once.
Newboot ad16cac1-a2c4-485c-83d8-4a7548eeb0f3 classified one exact inactive DCM
infrastructure row, completed BT settling, mapped the bridge and produced native+
Java residence proofs. Prefs show phase=ready, exact current identity9126-3808 and
revision74147-b7ba15626e9c-a9b5e39900a1. The false146 block is physically fixed.
GWM OFF was accepted once and fresh-confirmed engine0 at15:59:46Z. Vehicle leftOFF.
Only owner iPhone/Apple Maps five-minute map+HUD output test remains.

## COMPLETE — corrected146 published and verified; owner manual install/reboot/test next

Latest owner request: parked car has no internet; generate corrected146, owner will
install/restart/test later. Completed that request. NO vehicle connection, GWM power,
remote APK install, head unit restart, injection or other vehicle mutation in this
phase. Earlier remote-workflow/drive/parked prompts below are historical/superseded.
No wake/reboot schedule exists; do not resume old remote actions automatically.

Corrected application source d2e420133d6ce7098e241663dbbe750ce9080c27 on private
release/impulse-74146-v9-map-opacity. Includes Netseekv9 through83a63219. Version
74146 /1.0.0.74.146-preview. Separate older146/source4cc520fd/SHA5fe6262e is only a
superseded preliminary artifact; never distribute it. Corrected146 public artifact:
104353699bytes, SHA25631b52b0263a58100d63f0559e1e9ee33afb03a11b06ce5dcdf390dc10191ab74.
Production certificate5efec0f94d84d90e769635a81d51e2f25953d5d5b3cea950a115705d3b5e83e0.
Payload74146-257a395751b7-8f807eaa3c7f. Bootstrap/native agent/OEM CP+AA assets unchanged.

Mini job haval-impulse-133-d2e420133d6ce709-20261027T121606Z-24770 PASSED full JVM,
Release/R8/lint/production signing in5m51s, finished12:22:13UTC27Oct. All new JVM
map/HUD/observer cases executed in the full suite;41Pythonbootstrap/12Nodeendpoint/
3Pythonobserverfixtures, OEMregressionlock/diffcheck and independent sourceQA passed.
No coordinator Android/Kotlin build.1269tracked/1165content files audited;8build
controls unchanged, allowlistedf54a8a9c81f899a523e79591e30586dde4a350a69f96334c65a5e8da856d7a7c.
Archive17dc48dec1fddc32f5224a346eff7c1046596242057f70c44e03d26698fcdf0d. Signing stayed
onMini. ActualsignedAPKversion/cert/controllerdigest/payload/frida profile/Default/
bridge/OEMhashes/new HUDdecision/frame/mapdiagnostic markers verified after fetch.

Corrections: actualfreshD0/D3 stack sample instead of staleorchestrator enum; WAIT
before requesting endpoint, originaloffer5s preserved, max3requests/backoff1s only
before anyconsumer, overall300s and confirmedretirement remain. ThemeAArequested
alone cannot block when fresh explicitAAinactive is proven; realAA/session/surface
and safety/slot/concurrency/unknown guards remain. Sourceobserver bindflags0 only
on exactverifiedpatchedAAAPK, passiveTX21, no recovery/connect/activation commands;
settlednegatives require1s/twosamples500ms, TTL5s, unknown/transitionsfailclosed.
Legacyfalsecannotbypass it. TEXTstyle draws road+distance in existingfreeHUDbox,
no inferredarrow; native4096 frame/privatepolicy/admission reasons recorded without
new route/device/GPS text. UIinstructsreturnCarPlayD0 and explains waits. Captured
lease starts before map enable. AAJSON/controller/themecontract/layout unchanged.
Canonical architecture: docs/architecture/carplay-146-output-readiness.md.

Public release425424712, fourassets APK/SHA256SUMS/build-info/componentreproduction:
https://github.com/rafaelcs28/haval-app-tool-multimidia/releases/tag/1.0.0.74.146-preview
Publictag verifiedpointing to PUBLIC048749aebcb792ec163c3f7c601b574d75f0e9ba; no
privatehistory published. Downloaded ENTIREpublicAPK and verified exactsize/hash
before previewpromotion. app-latest/app-preview.json now74146, asset681531243,
anonymouspublicHTTPreadback matches.145precondition checked before promotion;
stablechannel untouched. Sourcecode/privateevidence never uploaded as release assets.

Final artifacts: originalworkspace/artifacts/impulse-74146-carplay-fix-release-mini/.
Operation/validation/REA/QA receipts: originalworkspace/test-artifacts/
release-74146-carplay-fix-20261027/. field-outcome.json is final phase receipt.
Final publication/downloadproof: originalworkspace/test-artifacts/
publish-74146-carplay-fixed-20261027/. Oldpublish-74146-20261027 remains explicitly
superseded/DO_NOT_PUBLISH_YET. All agents frozen, no appsource edits pending.

PHYSICAL LIMIT: original145test proved readiness+265callbacks/244HUDeligible but
not output. Its exact aggregatehostdenial/HUDpublication cause is not uniquely
proven. New146 fixes reproducedsourcegaps and adds discriminatingevidence; NO146
installation, actualnewbootREADY, firsttype111frame or physicalHUDtext verified
in thisofflinephase. Do not claim mapworking/vehicleinstalled/vehicleOFF.

Owner next: installcorrected146, fullcentralrestartWITHOUTphones, wait Bridge
preparada para esta sessão; connectiPhone/startAppleMapsroute; StarttestinImpulse
then RETURNtoCarPlayonD0. Checkstreet/distanceHUD(noarrow) andexperimentalclustermap.
Logs are local and persist withoutcentralinternet. Retrieve later whenowneronline;
ifwaiting/failing, use explicitreason/policy/frameprovenance ratherthanrepeating
preparation or relaxingAA/safety/retirement guards. No extra action required before
owner's manualtest. Do not rebuild just because later commits update docs only.

## CURRENT — corrected146 for manual installation; vehicle offline, no remote actions

Owner reports parked car without internet and explicitly requests146WITHcorrection,
then manual installation/reboot/test later. This supersedes the earlier remote
wake/install/reboot/OFF workflow for this phase. Do not contact or power vehicle.
Publish corrected146 preview after audited MiniRelease/JVM/certificate verification;
actualvehicle/newboot/map/HUD validation is deferred to owner's manual test and must
be labelledpending. No additional permission is needed for authorized routine fixes
or publication. Public146does not exist yet; existing publicpreview145 remains.

BaseprivateHEADa626060d/source4cc520fd preliminary146 only hadv9; it is held and must
NEVERbe published as corrected146. New op originalworkspace/test-artifacts/
release-74146-carplay-fix-20261027/; finalartifacts/pubdirectories must be NEW.
Oldpublish-74146-20261027/DO_NOT_PUBLISH_YET explicitlymarks superseded5fe6262eAPK.
New scope preserves Netseekv9through83a63219 and all145bootstrap/controller/native
assets. No OEM APK/hooks/bridge/theme/clustergeometry changes planned.

Implementation frozen after explicitAGENTScomplex-task agent mapping and independentQA:
root: TEXT HUDstyle draws road+distance inexistingfreebox, clamps/ellipsizes/clips,
no inferredarrow; native4096framebooleandiagnostics; testUIplainwaitreasons and return
toCarPlayD0instruction; Capturedeadlinepassed andleaseacquiredbeforefirstmapreason.
cp_141_deadline_review: actual AMtask sample/offmain500ms plusoriginalreadSTARTtimestamp
sharedcache; strictall-taskparser; pure boundedWAIT/REQUEST/OFFER/STARTledger, offer5s
notrenewed, overall300s, max3REQUESTs/backoff1s/preofferwait30s. No retries afterconsumer.
Use actual D0/D3 not staleorchestratorenum; AArawrequestedonlyintent whenfreshexplicit
AAinactiveproof exists; activeAA/session/surface/UIguards remain. OwnMapfilesonly.
runtime_fix_qa: pinned passive AAgetLinkStatus reader (flags0, workeroutsidecapture,
500ms/nonoverlap/epoch/session/deadline/1.5swatchdog) andHUDpolicy/diagnostics. Exact
APKc40147275d9bd0f32e89230d4fcce0e8b073877faf8e9d57f920033495e35cd7/2472405bytes
requiredBEFOREbindandperBinder. REAconfirms thisPATCHEDonServiceStartisNop+return;
onBindcannotactivateprojectionthroughit. No generalfirmwareclaim orAArecoverycommands.
TX21profilegetteronly; -1knownnoDevice/power/controller and1/5/6/10 mayproveinactive
onlyafter1ssettle +twofreshsamples>=500ms;3/7/8active;0/2/4/9/unknown/errors/mismatch
stayunknown. LegacyAAfalsecannotadmitCPalone; passivefreshnegativeREQUIRED, while
legacypositive/AAdata/session/surfacealwayswin. No AAcontroller/JSON edits.
aa_background_review: independentread-only QA of integration, especiallylatecallbacks,
proofages/ledger/retirement and negativelegacybypass. No localAndroid/Kotlin builds.

Known original145fieldcause still NOTuniquelyestablished: actualhostdenialwascollapsed
andHUDpublicationunrecorded. These are deterministic source/lifecycle gaps reproduced
in modeltests, plus discriminatingprivatebooleans/reasons for nexttest. Do not claim
physicalmap/HUDfixvalidated. REA skill read/informedowner; retained evidence private
qa-aa-absence-rea.json. Firmwareunknown and pendingAAtransitions must failclosed.

IndependentQA CLEAR; allagentsfrozen. Root additionally preserves AAobserverpoll scheduling
when Binder changes between firmware verification and TX.41Pythonlifecycle,12Nodeendpoint,
3Pythonobserverfixtures/OEMlock/diffcheck PASS. NewJVMcases awaitMini; no localcompile.
RootnativeHUDframe diagnostics only on actual4096 anddeduplicatedbooleans.

Next: immutable
commit/audit/allowlistcontrolsdigest(currentf54a8a9c...), signedRelease146 on authorized
MiniONLY. FetchNEWdir andverifyexactAPKsignature/version/runtime/assets/newmarkers.
Publishfourexplicitassets on publictagbase048749ae (NEVERprivatehistory), verifyfull
publicAPKbytes/SHA, promote app-latest/app-preview.json LAST withcurrent145precondition.
Provide release link and minimalmanualsteps: install146, rebootwithoutphones, waitREADY,
connectiPhone/startAppleMapsroute/starttest/returnCarPlayD0. Ownerphysicaltestpending.

## CURRENT — 145 owner test captured; 146 not installed; owner still driving

Owner confirmed parked/open-air, then manually powered on and started a five-minute
Apple Maps test on installed145 before remote installation. Latest reply: still on
the journey and will advise when parked. NO remote GWM command, file/process action,
APK install, restart, enable/reset or injection was issued. Car is being used by
owner; DO NOT turn it off or install/reboot while this state persists. Original
146/install/reboot/OFF authorization remains for the later parked window; do not
request authorization again. Await promised P + projection phones disconnected.
AA became live after the CP test; ensure BOTH CP and AA are disconnected for boot
preparation validation, not just the iPhone. Read-only queries are authorized.

Actual fresh145 boot174fdbf8-e3e0-4c38-be0d-cd5c1aeb3690/OEM7689 start3344/app3291:
canonicalREADY verified against exact145 APK manifest,9pinnednativehooks/Javaarmed,
bothCLIexit0/noncepairs/currentOEMmapping, proof ages16/15s within manager30s refresh.
AutomaticenabledTRUE. system_server1921/policy58d3... stable. No manualprep reset.
Proof receipt: owner-test-end-preparation-readiness.json in current146 operation.

Owner session a8e8e8f6-c9bb-4558-84f0-752aa69b0d8f ran08:07:22–08:12:22 local,
automaticstop300035ms,265callbacks/0errors/0dropped,244state1 texteligible payloads.
Owner confirmed Apple Maps and reported no cluster map or native-HUD text. Full
session reconstructed losslessly from raw JSONL lines of two ordered snapshots
with235exactcontiguousoverlaprows, matched start/stop/callback counts;302records,
165947bytes/SHA256cc08285ebbff04202662fb8c3864b36e87ca19fde1aed496adeddcba19b24b0a.
Do not claim a verified copy/hash of the entire988456byte historical capturefile:
that attempted full-prefix transfer timed out35s. The complete CURRENT session
is retained privately in owner-session-145-applemaps-complete.jsonl with summary.

Cluster: endpointaccepted generation1, then POLICY_DENIED/consumer=none before
Surface. Exact failing predicate unknown because guard aggregates slot state,
AA demand/session/surface, CP D0 state and warning/panel/competing-app snapshots.
Earlier commentary based on old129 docs incorrectly implied no map attempt;
corrected to owner when current source/log proved attempt. Architecture docs fixed.
HUD: layoutAR/navtrue/showTurnFrom0, overlaylaunch+window4096OK.244payloads are valid
text inputs, but policypublication/frame not recorded. Read-only QA found a possible
AAunknown starvation path: no bound Autolink + no AApositive evidence -> pollnull,
no fresh explicit AAinactive observation -> CP suppressed. Do NOT call this the
proven field cause. Separate confirmed renderer gap: text-only HERO/FAR renders
distance but never street (street is AR-only, which text-only intentionally avoids).
146source does NOT fix these. Owner was told that explicitly. No speculative bypass.
Later passive snapshot observed AAroute/CLUSTER_frame_rendered live08:17 after CP
ended08:12; its servicebinds do not establish AA state during the earlier CP test.
Need bounded private decision diagnostics (only booleans/ages/reasons) for exact
hostdenial/HUDsource/publication before functional changes. No rawroads/GPS toGit.
QA runtime_fix_qa complete/read-only/frozen. Existing146source stays immutable.

146 signed APK/source/build/validation details remain below: source4cc520fd,
SHA5fe6262e..., payload74146-19391fbb2963-8f807eaa3c7f; no new build required for docs.
Publicpreview/release remains145. Staged146 is clearly DO_NOT_PUBLISH_YET; metadata
now records failed145phone test as separate from its still-pending146fieldvalidation.
Private currentoperation originalworkspace/test-artifacts/release-74146-v9-20261027/.
Contains owner-session summary/privateJSONL, owner-capture-live/final, boundedAA/map
snapshot, verification receipts and updatedfield-outcome.json. All private only.
HTTPS4MB delta was prepared/verified but never sent to car, then own temporary
haval-146-delta directory removed. Immutable APK/localdelta retained. transport-plan
marks stagingRemoved; regenerate HTTPS URL with prepare_transport.py then rerun
make_deploy_scripts.py before any later transfer. No car-side files changed.

NEXT when owner confirms parked/disconnected: verify fresh P/0 + heartbeat + actual
projection absence, collect baseline, prepare transport, install exact146 and verify
hash/version. If already manually powered on, no unnecessary GWM ON. One guarded
fullreboot bound to realcurrentboot/installedhash; validate actualNEWBOOT146READY,
then freshparking and verified GWM OFF per originalinstruction. Do not claim146
fixes currentCPmap/HUD defects; it is the v9 update retaining145prep. Publish only
once exact146fieldchecks pass; verify entirepublicAPK then previewLAST. Preserve
strictAApriority, originalsession, publishedowners/preflight markers. Continue output
correction from this evidence within the existing project authorization; no renewed
permission is needed for routine fixes. Identify a safe cause before changing guards.

## 2026-10-27 — signed 146 ready; awaiting current parked/open-air confirmation

Owner requested GWM ON, installation, full central reboot, then GWM OFF. Prepared
version 74146 / 1.0.0.74.146-preview from validated v9 sync 83a63219 / 9981c5c0.
Application source commit: 4cc520fdc14db9c2f82887d3206106e4c4fcf2a7.
Private branch: release/impulse-74146-v9-map-opacity. Since the validated v9 Debug,
only functional change is the two default version fields; CP/AA logic is unchanged.

Authorized Mini job haval-impulse-133-4cc520fdc14db9c2-20261027T102654Z-22310
PASSED full JVM / Release / R8 / lint / pinned production certificate in 6m10s,
finished 10:33:35 UTC. No coordinator Android build. Audited eight build controls;
new allowlisted digest f54a8a9c81f899a523e79591e30586dde4a350a69f96334c65a5e8da856d7a7c.
The only build-control delta is versionCode/name 145 -> 146. Source scan passed
1259 tracked files / 1155 content files; signing material stayed on the Mini.
Archive SHA256: 49c122b6877526c35493e88e1f81762369aaf037d6b829b2ceaefa7d7e2dff09.

Exact signed APK: 104337311 bytes; SHA256
5fe6262ed0608a953f6e11cbc7b4049f45d2e640065cfb0f65bf7072a2652895.
Certificate: 5efec0f94d84d90e769635a81d51e2f25953d5d5b3cea950a115705d3b5e83e0.
Artifact directory: originalworkspace/artifacts/impulse-74146-v9-release-mini/.
APK signature/version, current controller source digest, bundled five-file payload,
original/modified injector profile, Default/theme/bridge, OEM CP hashes and HUD
opacity feature marker verified against actual signed APK. All fetched checksums pass.
Payload revision: 74146-19391fbb2963-8f807eaa3c7f.

Local transport delta from exact signed 145 d96beb68 is ready and verified by
actual generated shell + full byte comparison + SHA256. Transfer literal gzip:
4053999 bytes; 93.7 MB reused, twelve chunks. No HTTPS staging directory created.
Private operation: originalworkspace/test-artifacts/release-74146-v9-20261027/.
Contains source-audit.json, mini-job.json, field-outcome.json, authorization.json,
validated delta, prepare_transport.py (reuses checked delta), make_deploy_scripts.py,
validate_146.py, collect_state.py/field-read.sh/check_readiness.py, parking_snapshot.py,
and approved existing GWM power helper. All helper syntax checked; none contacted car.

Historical artifact-only phase: parked/open-air confirmation was pending then.
It has now arrived, followed by the owner manually powering on and conducting a
145 test while travelling. Current status is the field-test section above.
No remote GWM/install/reboot command has been issued; read-only collection occurred.
Do not claim 146 installed/boot-validated or vehicle currently OFF from old telemetry.
Automatic CarPlay preparation on 145 was previously verified; 146 still needs its
own actual new-boot proof. Owner's five-minute iPhone route/HUD test remains later.

Publication staging only: originalworkspace/test-artifacts/publish-74146-20261027/.
APK, checksums, build-info, component source and draft notes present; clearly marked
DO_NOT_PUBLISH_YET.json. No public release/tag/preview writes. Current public 145
preview pinned as precondition (app-latest release415373441 / asset680027969).

Resume once current parked/open-air reply arrives: record it, run prepare_transport
and make_deploy_scripts locally, then GWM ON/fresh cloud verification. Require fresh
P/zero speed and APK heartbeat before install and reboot. Capture read-only baseline,
verify exact 145 transport base/cache; install exact 146 and verify installedhash.
Old 145 pinned bridge may correctly remain until reboot; DO NOT force reinjection
or require 146 READY before the requested full reboot. Generate a one-time reboot
script bound to actual current boot, installed146 hash and fresh parking evidence.
After full reboot verify new boot and canonical 146 READY: nine pinned native hooks,
Java armed, both loader exits zero, live OEM identity, matching nonce/post-exit proof.
Never reset uncertain preflight or published owners. Preserve automatic enabled=true.
Always GWM OFF with fresh cloud verification after any ON, even on partial failure.
After successful field validation, publish four exact assets on public tag based on
PUBLIC048749aebcb792ec163c3f7c601b574d75f0e9ba, never private history; verify entire
public APK before promoting preview manifest LAST, only if pinned 145 precondition
still matches. Update staged metadata/notes/readiness and remove hold marker then.

## 2026-10-27 — latest Netseek v9 integrated and validated; installed/public145 preserved

Owner reported a new v9 commit. Merged exactly83a6321966786a561d3dddaa51cf9295dce18946
(one commit after edc0cc61) over completed145/ebe351a9. Private integration branch:
integration/netseek-v9-20261027-83a63219. Immutable tested source commit:
9981c5c072ec1e1cae5771c346b4dd6e9a11ad4c (real two-parent merge).

Changes: HUD roundabout exit selection/ring tracking, straight-on route continuation,
one-way exit filtering, and per-part colour opacity10–100%. Nine functional/test
files. One renderer conflict combined upstream opacity with local RPM bars. Default
white/redline RGB pair survives alpha changes; inactive red alpha derives once from
original77. Two integration JVM cases cover default/custom/BLUE at50% opacity.
Legacy opaque street colour reads at prior visual60%; saving marks new opacity.

Read-only independent QA CLEAR.41Python lifecycle tests, OEM CarPlay regression
lock/assets, diffcheck PASS. Full JVM/Debug PASS only on authorized Mini in2m34s:
job haval-impulse-133-9981c5c072ec1e1c-20261027T102031Z-28698, finished10:23:25UTC.
Audited8build controls unchanged, allowlisted digest f6becec6833767d6934be6f9f08015e32b0d6c8bbd334011d31576cbeeb70b05.
ArchiveSHA1ae31203185341281ba2f3816b87abc5e9bba2877eec540cb80c24521be9a93b;
1259tracked files,1155content files scanned; no sensitive files/keys transferred.
Fetched artifact/checksums verified. Debug APK is validation-only, no distribution.
Receipts: originalworkspace/test-artifacts/integration-v9-20261027-83a63219/.
Artifacts: originalworkspace/artifacts/integration-v9-20261027-83a63219-mini/.

No version bump, public release/OTA promotion or vehicle command in this source sync.
CP/AA runtime/controllers, OEM binaries, themes, contract/bridge and cluster geometry
unchanged. Installed/public145 below remains last field-validated release; its
physical five-minute iPhone route/HUD test remains pending owner. New map/opacity
also needs field validation. AA count beyond OSM count selects last exit by upstream
heuristic; old caches gain ring metadata only upon refetch. No cache clear performed.
Next: owner tests145; include this validated source in next requested numbered release.

## 145 completed — published, installed, automatic reboot preparation verified; vehicle OFF

Final application source: 7b5d79b2aeb13073c13860e32f4439b9bd33236d, private
release/impulse-74145-carplay-readiness branch. Version74145 /1.0.0.74.145-preview.
Signed Mini job haval-impulse-133-7b5d79b2aeb13073-20261027T005221Z-22631 passed
full JVM/Release/R8/lint/production certificate in6m6s;10transport JVM tests and
41portable lifecycle/probe tests pass. No coordinator Android build. Latest Netseek
v9 through edc0cc61 included; themes/OEM AA/CP assets preserved.

Exact signed/installed/public APK:104337315bytes, SHA256
 d96beb6834060643e9568f4060f18e8072dcfe389dba4f591fc153d676adb02a.
Production certificate5efec0f94d84d90e769635a81d51e2f25953d5d5b3cea950a115705d3b5e83e0.
Payload74145-cca41dfe4a54-8f807eaa3c7f. Real preparation and automatic preparation
AFTER full Android reboot both verified:9pinnednativehooks, Javaarmed, bothCLIexit0,
matchingpost-exitnonce samples and currentliveOEMidentity. Newbootbdba7dce-ff0a-
432b-b6e7-8e02776bf33c OEM9785/start4044; policy58d3.../system_server1966 unchanged.
No manual enable/reset after that reboot. Canonical controller enforces3sec proof
freshness; passive audit snapshots are within its30sec refresh interval.

GWM OFFaccepted01:08:29UTC27Oct, freshengine0confirmed01:08:44UTC. Vehicle OFF;
automatic prepTRUE preserved for next boot. No five-minute phone/route capture
was started. Owner iPhone navigation/capture/HUD test remains to be performed.
All prior LIVE ON/pending readiness headings below are historical and superseded.

Public release:
https://github.com/rafaelcs28/haval-app-tool-multimidia/releases/tag/1.0.0.74.145-preview
release424932275. Publictagpoints048749aebcb792ec163c3f7c601b574d75f0e9ba, notprivate
history. Four assets:APK/SHA256SUMS/build-info/component reproduction source tar.
Whole public APK downloaded and hash/sizeverified BEFORE app-latest/app-preview.json
promotion to74145; public manifest readback matches. Stable channel untouched.
Final publication artifacts: originalworkspace/test-artifacts/publish-74145-final-20261026/.
Oldpublish-74145-20261026 is preliminaryonly and marked DO_NOT_PUBLISH.json.
Private operation/evidence: originalworkspace/test-artifacts/release-74145-preflight-20261026/.
Own temporary HTTPS delta directories removed; immutable Mini artifacts/private traces retained.

Next: owner turns on central WITHOUT iPhone, waits Bridge preparada para esta sessão,
then connects USB iPhone, opens Apple Maps/Waze route and starts five-minute test.
Retrieve local logs later when online. Do not claim physical map/HUD route validated.
No further wake/reboot or scheduled action is needed for this completed release.

## FINAL145 fieldPASS — VEHICLE OFFconfirmed01:08:44UTC; publishexactAPKnext

Source7b5d79b2aeb13073c13860e32f4439b9bd33236d exactMiniAPK
 d96beb6834060643e9568f4060f18e8072dcfe389dba4f591fc153d676adb02a,
104337315bytes, productioncertverified. InstalledactualhashPMsuccess. Preflight
passedbothbeforeandafterfullreboot, boundedstdout17.5.2/stderrempty/exit0 andstable
kernelpolicy/framework. ActualautomaticNEWBOOT READYbdba7dce-ff0a-432b-b6e7-8e02776bf33c,
OEM9785/start4044,9nativepinnedhooks+Javaarmed, bothCLIexit0, matchingnonce2samples
perrole andcurrentliveOEMmapping. NOmanualenable/resetafterreboot. Oldboot625eae..
wasalsoREADY. Controllerenforces3secproofsatREADY;passivesnapshots10/9swithin30srefresh.
Evidencecheck_readiness andfield-outcome oprelease-74145-preflight-20261026.

GWM OFFaccepted01:08:29, freshengine0confirmed01:08:44UTC. CURRENT VEHICLE OFF.
AutomaticprepTRUEleftreadyfornextboot, no phone/captureteststarted. Ownerwilldo5min
CarPlayiPhoneroutetestlater. Do NOTclaimphysicalmap/HUDroutevalidated.

Publicrelease/OTA145STILLPENDING, preview144currently. FINALpublishdir originalworkspace
/test-artifacts/publish-74145-final-20261026 containscorrectd96APK, metadata, SHA256SUMS,
componenttar/notes. Oldpublish-74145-20261026 hasDO_NOT_PUBLISH.json (oldaf43prelim).
Nowcreateprerelease145withtagtargetPUBLIC048749aebcb792ec163c3f7c601b574d75f0e9ba,
explicit4assets, NEVERpushprivatehistory. VerifywholepublicAPKhashfirst, promote
app-latest/app-preview.json LAST aftercheckingcurrent144. Stablechannelunchanged.
Thenupdatefinaldocs/privatepush andreport145installed/autoREADY/off+shortteststeps.

## LIVE145 7b5 preflight/currentREADYpassed, fullrebootrequested, VEHICLE ON

ExactAPK d96beb6834060643e9568f4060f18e8072dcfe389dba4f591fc153d676adb02a installed,
source7b5d79b2, payload74145-cca41dfe4a54-8f807eaa3c7f. Preflightactualpassedstdout17.5.2,
exit0, before/afterenvsame, rootprobeoutputbounded/files400. ActualcurrentREADY9hooks/
Javaarmed/CLIs0, currentboot625eae3b-fea1-4209-8c35-f71c28ea7286 OEM14956/start15301,
systemserver1831/policy58d3same. Normalreceiver enabledtrue refreshed(no retry/reset);
proofages11/10secs atlastsnapshot (<30secmanagerrefreshperiod), sourcecanonicalREADY
itselfenforces3sec. check_readiness receipts after-enable-2 andbefore-reboot-fresh.

Oneguardedfullrebootrequested01:05UTC withfreshP/0, marker
/data/local/tmp/impulse-74145-reviewed-d96beb683406/reboot-once. DO NOTrepeat.
VehicleON fromGWMaccepted00:59:43/fresh1at01:00:23, timer~15min (until01:14:43).
WaitnewbootTCP, field-read.sh capturesprivatepreflight-state/firsterror andprobe
start/stdout/stderr/exit; no losingearlybootevidence now. No manualenableafterboot:
mustvalidateautomaticnewbootREADY viahelper. AlwaysGWM OFFfreshverifiedbeforeend.
Latestop originalworkspace/test-artifacts/release-74145-preflight-20261026/.
Publicpreviewstill144/no145release. Localpub145folderold33fartifactprelimonly; replace
withexactfinalartifactafternewbootREADY. OwneriPhone testlater; no phone interaction.

## LIVE145 preflight — VEHICLE ON, must verify GWM OFF before ending

Source7b5d79b2aeb13073c13860e32f4439b9bd33236d signedMini success6m6s, job
haval-impulse-133-7b5d79b2aeb13073-20261027T005221Z-22631, fullJVM10transportPASS,
41portablePASS. Artifact originalworkspace/artifacts/impulse-74145-preflight-release-mini/;
APK104337315bytes SHAd96beb6834060643e9568f4060f18e8072dcfe389dba4f591fc153d676adb02a,
productioncert5efec0...verified. Exact4MBbyte-delta prepared/HTTPSverified. No public145.

GWM ONaccepted00:59:43UTC27Oct, freshengine1confirmed01:00:23. CURRENT VEHICLE ON.
FreshP/0 andheartbeat/TCP23online01:00:54. Readingbefore-install now; noinstallYET.
Operation originalworkspace/test-artifacts/release-74145-preflight-20261026/.
Oldinstalledaf43 autoFALSE fromlastpause; lastkernelbootfailedpreflightunknownnoCLI
retry, but prioraf43actual9-hook/JavaREADY happenedpre-reboot. Newsource isolated
Rootstdin andseparateddurableprobe stdout/stderr/exit/start; keepsfirstprivatefailure
perboot/rev. Newfirstfailureevidence MUSTread ifblocked; no moreblindhypotheses.
Fullpreparedcurrent/newbootproofs stillneeded beforepublish. Userauthorization/openair
persists. AlwaysOFFverifiedevenifblocked. Localpublish145currentlyold33fONLY preliminary;
replace withfinalactualAPKonlyafterpropernewbootREADY, publictagbase048749ae.

## Current145 preflight IO/evidence correction — VEHICLE OFF confirmed00:41:49UTC

Sourceaf43 actualcurrentbootREADY PASS9hooks/Javaarmed/freshnonces. Authorizedfull
rebootconfirmednewbootc02af8dc.., but startupcreatedEMPTYpreflightmarker and no cold
attempt. Underlyingfirstexceptionlostbecauseallreleaselogsstripped. Bothscheduler
threadsidle(notdeadlocked); kernelCRNGinit0.394s; CLIroot500stable/frameworkstable.
DoNOTclaimautomaticbootREADYoradoptold0b5dREADY. No145publicrelease/previewupdate.
Auto prepFALSEverified, GWM OFFfresh00:41:49UTC. OldLIVEONheadingsbelowSUPERSEDED.

Newsourcewritten/reviewed: Rootcompoundstdin/devnull; typednonzeroRootrawprivate;
preflightrootstart/stdout/stderr/exit receipts, childfilelimit<=16KiB +timeout10
within15rootbudget; stdoutonlyexact17.5.2 +unchangedenv required. Missingtimeout
checkedBEFOREmarker. Private firsterrorperboot/rev retained despite30s retries.
No uncertainmarkerreset/reexecution. No claimstdincausedoldCLIproblem (upstream
versionreturnsbeforeApplicationstdinreading). Production/JVMsameframehelperwith
paddedchildstdinregression. 41portablelifecycle/probe testsPASS; 10JVMawaitMini.
cp_141_deadline_review sourceQAclear and frozeonlytestpath. No otheragentwrites.

Newop originalworkspace/test-artifacts/release-74145-preflight-20261026 prepared;
needsimmutablecommit/audit/signedMini145, validateexactartifact and install, then
actualcurrentREADY/fullreboot/newbootREADY/OFF. Captureprivatepreflightdiagnostics
androotprobefiles ifstillblocked; no blindrepeat. Userauthorizesworkflow/openair
alreadyconfirmed. OwneriPhonetestlater. Publictagbase048749ae, neverprivatehistory.
Localpublish-74145 folder has oldaf43APK33f prelimONLY, no publicrelease; mustreplace
withactualfinalverifiedartifactbeforepublish/publicdownloadverify/previewLAST.

## LIVE145 — actual current-boot READY passed; full reboot requested; VEHICLE ON

FINALsourceaf43c4b5 exactAPK33f03e922d19af69a74f9247ce328c47b02215f73d50e428572d381d87f2693d
installedPMsuccess/actualhash. Payload74145-46a3b080567f-b06609794669. Auto prepTRUE.
Actual READYverifiedboot0b5d2189-f7d0-4159-8113-3d8514b44896, OEM16670/start16296,
9pinnednativehooks/Javaarmed, bothCLIexit0, matchingfreshpost-exitnonceproof2samples
nativeages2520/2270ms andJava1360/1110ms. SamepolicySHA58d3ec6d.../system_server1906,
noAndroidrestart. Checkreadiness receipt after-enable-1-readiness.json in opfolder.
This is REAL successful prep, notfixtureorold137. Userphone teststilllater.

One guardedfullcentralreboot requested with freshP/0. Do NOTrequestagainifTCPslow.
Requestscript marker /data/local/tmp/impulse-74145-reviewed-33f03e922d19/reboot-once.
Waitnewkernelboot, collectfield-read.sh, check_readiness.py, no manualenable/reset
needed: bootreceiver must prepare automatically. CURRENT VEHICLE ON; ALWAYS GWMoff
confirmedbeforeend. Latestop originalworkspace/test-artifacts/
release-74145-atomic-challenge-20261026/. GWMtimerstarted00:28:03~15min, ampletime.
Publicpreviewstill144/no145releaseyet. AfternewbootREADY, OFF thenpublish145 exactAPK,
publicdownloadhashcheckandpreviewmanifestLAST. No privatehistorypublictag.

## LIVE145 atomic challenge — VEHICLE ON, must GWM OFF before ending

Latest sourceaf43c4b538116e98782fa1ade622e63421f36d3b signedMini success5m29s,
jobhaval-impulse-133-af43c4b538116e98-20261027T002152Z-16060. FullJVM8transport PASS,
38portable/OEMreglock PASS. APKvalidatedproductioncert/hash33f03e922d19af69a74f9247ce328c47b02215f73d50e428572d381d87f2693d,
104320931bytes; originalworkspace/artifacts/impulse-74145-atomic-challenge-release-mini/.

GWM ON accepted00:28:03Z, freshengine1confirmed00:28:49Z. CURRENT VEHICLE ON.
Operation originalworkspace/test-artifacts/release-74145-atomic-challenge-20261026/
has authorization/openair, power.jsonl/helper, exact4MBdelta plan and scripts.
CarP/0freshbutlocalengineflaglagged and TCP23notyetup00:28:52; WAITstartup, no install
yet. Oldinstalledac7 auto prepFALSE verifiedpreviouscycle. Newsource exactfix mv-f
for repeated mode400 residency challenge replacesinteractiveOEMprompt. Inertfield
2updatespass0.88s; mustactualcurrentbootREADY+reboot+newbootREADY thenGWMoffverified.

Ready helper check_readiness.py checksnewartifactmeta/actualOEMPIDstart/currentboot,
9nativehooks/Javaarmed/bothlaunch-exit/proofbindings; passivedatacanbe35sold due30s
managerrefresh. Needfreshproofcapture ifneededusingnormal OWN config enabledtrue
withoutretry (preservesliveowners), await~2s thenfieldread. No resetting failure
circuit/injectionoverpublishedowners. FullrebootONLYaftercurrentREADY andfreshP/0.
AlwaysGWMoffevenifprepfailed. No public145/OTA yet; preview144. Publishactualartifact
onlyoncephysicalready; publictagtarget048749aebcb792ec163c3f7c601b574d75f0e9ba,
NEVERprivatehistory. Ownerphone testlater, no needconnectiPhonenow.

## CONFIRMED145 cause/fix — atomic challenge replacement; vehicle OFF; Mini next

Sourceac7 private timeout captured EXACT prompt: mv: overwrite native-residency-
challenge.json (Y/n):. Existing challenge is mode400; plain mv prompts/consumes
remaining script stdin so no final frame. Same function for native+Java. Final
functional fix is ONE LINE mv-f for challenge.next->challenge only; no permission,
identity, nonce, deadline or immutable-receipt weakening. Source-extracted OEM shim
regressions added by cp_141_deadline_review to lifecycle file (onlyagenteditpath),
negative control and two native/Java replacements PASS; 38 tests PASS, sourceQAclear.
Actualheadunit INERT fixture preexisting400 + two forced updates returnedend0 in
0.88sec, never touched realprotocol. Root queue hardening/loaderfix retained.

Currentinstalledsourceac7 NOTREADY; nativeexit0/ARMED, stableframework/policy.
Auto prepFALSEverified, GWM OFF fresh00:20:31UTC27Oct. No fullreboot/public145.
Evidence originalworkspace/test-artifacts/release-74145-reader-20261026/ includes
raw timeout in after-enable-1.txt, probe-forced-twice-response.txt and receipts.
Newop release-74145-atomic-challenge-20261026 prepared. Need commit/audit/Mini signed145,
validateartifact, authorizedON/install/enable/currentbootREADY/reboot/newbootREADY/OFF,
then publishexactAPK/previewlast. Userexplicitlyauthorized/openairconfirmed persists.
OwnerwilltestiPhonelater; no needphoneinteractionnow. Do notclaimreadyfrom137history.

## Current 145 reader correction — source reviewed; vehicle OFF; Mini next

Third private145 source0b108ff8 passed fullMini/JVM(6newtests), exact APK installed.
Again failed Manager978 response: wire1728,received11647,beginSeen true. Nativeexit0/
ARMED, policy/system_server1872 stable. Inert exact source fixture oncar ended0 in
0.726s; extra8kchars are mkshredraw. Echo-off fixture did not help, do NOT ship echo
changes. Auto prepFALSE verified and GWM OFF fresh confirmed00:05:43UTC27Oct. No
full reboot/public145. Evidence originalworkspace/test-artifacts/release-74145-console-20261026/.

Narrow reader fix now reviewed/frozen: Commons background soTimeout0; single
consumer polls available and reads only already-present bytes; same outer deadline,
no retry. Eliminates source-established partial-buffer-loss hazard from background
SocketTimeoutException, not yet proven historical cause. Two new JVM cases (8total)
await Mini. Typed timeout stores bounded raw tail ONLY private filesDir, no raw in
shared failure/publicevents. New operation release-74145-reader-20261026 prepared.
Need immutable audit/signedMini, validateAPK, ON/install/enable, actual currentboot
READY then full reboot/newboot READY then OFF. User authorizes this/openair confirmed.
No iPhone interaction now; owner tests later. Never claim ready from historical137.

## Current 145 transport correction — pending review/Mini, vehicle OFF

Root transport now uses CRC-checked gzip/hex packets with same-session append ACKs
for commands over the single-line bound. Patterns are compiled once and scanned
incrementally. No timeout/retry/gate deadline expansion. Six new JVM tests await
Mini; source cp_141_deadline_review doing read-only review. Source0d649c14's field
result below is unchanged: native ARM/exit0 and stable framework/policy, but later
root response timeout and no READY. Vehicle OFF confirmed23:42:28Z, auto prepFALSE.
No public145. Need reviewed immutable commit and signed Mini build, then authorized
ON/install/enable/current-boot READY/reboot/new-boot READY/OFF before promotion.

## Current 145 field result — vehicle OFF, native loads; root confirmation times out

Second private145 source0d649c14, Mini signed Release PASS5m44s, fullJVM passed.
Actual APK104320931 bytes SHA4b848eb95ee67ee368936edbf15e6677d55cb9a704b62dd4d3100137d0cfacbc,
production certificate verified. Private evidence originalworkspace/test-artifacts/
release-74145-policy-preserved-20261026/. Payload74145-4f7ab2940517-cdf07272facd.
Installed exact APK and enabled through OWN receiver. New injector preflight passed;
native CLI exit0 and fresh ARMED resident response passed. SELinux policy unchanged,
system_server1914/start645 and app14475 stable. No framework restart.

Preparation still FAILED: Local root command timed out at Manager978, resident
response root call, inside observe551 -> recoverAttempt686 -> attempt663. Mapping
fetched read-only from Mini, private mapping.txt. Target16812/start15452 ticks;
response samples162260/162510, failure167084. Exact wire/stdout on timeout not saved.
Native eventually released safely after eligibility revoked; no READY/Java launch.
Do not misattribute historical137READY or claim ready. Root transport/response loop
needs investigation. cp_141_deadline_review is doing read-only source review.

Automatic preparation paused via OWN receiver, false VERIFIED; gate empty. GWM OFF
accepted23:42:13Z and fresh engine0 confirmed23:42:28Z. No full reboot requested in
this cycle because preparation failed first. Vehicle OFF; no public145/OTA yet.
User still authorizes finish145 and ON/install/reboot/validate/OFF, open air confirmed.
Need correct remaining issue offline, immutable Mini build and actual READY/new-boot
proof before publication. Preserve separate patched injector policy fix and deadlines.

## Current 145 correction — source reviewed; vehicle OFF; signed Mini build next

The first private 145 failed during native injector initialization: the SELinux
policy was reloaded just before system_server died. Correlation is established;
causality remains unproven. Quiescence itself passed. Automatic preparation was
paused through the app receiver and GWM OFF was freshly confirmed at 23:07 UTC.
No public 145 or preview update exists.

The new candidate keeps the original Frida resource and derives a separate
bootstrap injector on the Mini. A pinned four-byte initializer tail-call patch
omits the redundant policy reload on this already-permissive device. Admission
requires kernel permissive mode, a one-shot version probe, unchanged policy and
framework identity, and the existing full native/Java resident proofs. It never
changes SELinux mode. Full physical attach and new-boot READY remain unverified.
See docs/architecture/carplay-injector-policy-preservation.md.

Focused portable verification: 56 passed and two Mini-only asset fixtures skipped;
OEM regression lock and diff whitespace checks passed. New JVM tests await Mini.
All source/QA agents are frozen. Build only an audited immutable commit via the
signed Mini queue, version 74145 / 1.0.0.74.145-preview. Verify the exact derived
asset, original resource, production certificate, OEM assets and unchanged themes.

User authorizes GWM ON -> install -> central reboot -> validate -> GWM OFF and
explicitly confirmed open air. Build and transport first. Preparation is currently
disabled: enable only after corrected installation, let current-boot preparation
complete before requesting the full reboot, then validate automatic preparation
on the new boot. Always confirm GWM OFF even if field validation fails. The owner
will connect the iPhone later; do not request an interactive test now.

## LIVE145 UPDATE — VEHICLE NOW OFF; pause verified; investigate loader/policy reload

GWM OFF accepted23:06:55Z, freshengine0confirmed23:07:00Z(updateTime1793056019047).
Candidate145installed exactSHA fb1302e6...; rebootnewd550617b/appinitial3131 then12317.
Quiescence PASSED (retainedDCMvalid,TX45NULL,BTabsent). Nativeinjectchild9802start4250,
target9354start3887 exited4at44780ms: The connection is closed. No cold-state,
ARMED/residency/READY. Full systemrootcause read showsSELinuxpolicyreload42.77s,
then system_serverdead/zygoteSIGKILL43.59s, Androidframeworkrestart(app/systemUI died).
NO evidence OOM (2+GBfree). Relation toattach/policyreload NOTyetproven; don'tblameOEM
ambientlightingcrashstormor changeunrelatedvehiclecontrols. The kernelCMDLINE and
getenforce proveSELinuxalreadyPERMISSIVE beforeloader. PossibleunneededFridaautopolicy
reload; investigatepinnedFrida17.5.2source/artifactoffline, notglobalsetenforcechange.

To avoid nextboot repeatingfailedattach, usedOWN appDUMPreceiver explicitextra_enabled
false and clearedpersist.haval.carplay.experimental_cold_hook; both VERIFIED.
Disabledfeaturepreservesothercarapps/CPnative; no reinjection/reset/retry ofthisboot.
Old heading 'VEHICLE ON' below is SUPERSEDED. VehicleOFF, do notclaimready/complete.
UserstillwantsFINISHready145 thenauthorizedON/install/reboot/OFF whenactualfixready.
Currentopenairconfirmationpersists; no needrepeatapproval unlessconditionschange.
Private145evidencefirst-field-outcome.json/pause-preparation.txt/power.jsonl and
system-before-death.txt/system-root-cause-read.txt preserveallknownfacts. No public145
release/previewupdate yet; installedcandidate145needsfixbeforeuserCarPlaytest.

## LIVE145 — VEHICLE ON; installed/reboot requested; MUST GWM OFF before ending

GWM ON accepted22:55:41Z, fresh hyEngSts1 confirmed22:56:07Z. Current locationOPENAIR
confirmed, owner-authorized GWM ON/install/reboot/OFF. RootMcu freshP/0 confirmed
beforeinstallation and reboot. Signed145 built/validated/installed Success, actual
installedSHA fb1302e6e11328fdf2f60c134893a784daf0d459e3ac830dbddab6167ce3a832,
81666859bytes; UID10052, codePathZmjZohvGtPA19W_dXZj78g==, appPID16161 afterinstall.
One fullcentralreboot requested~22:59:23Z with guardoldboot90869374-54bf-4cb9-a973-3c778ffd6dda,
package145and onetimemarker/data/local/tmp/impulse-74145-reboot-90869374.
Do NOT repeatreboot. Waitnewboot thenread productionq_diagnostics/currentproof.

Mini source4cbd9336fd735b3c864d7bcaf0e6b3b4b180413c, jobhaval-impulse-133-4cbd9336fd735b3c-20261026T224758Z-13419 SUCCESS6m11s finished22:54:26Z.
FullJVM/Release/R8/lint/prodcert allPASS;4newJVM+43portable. Buildcontrolsdigest
f6becec6833767d6934be6f9f08015e32b0d6c8bbd334011d31576cbeeb70b05;
archiveSHA d30fdae826ee3d25a3c9dfd323d529e7125b1ea2d29a1aac6b9cf6a471246276.
Fetched originalworkspace artifacts/impulse-74145-readiness-release-mini/;
validator145PASS, cert5efec0..., payload74145-fa1a127f9224-f04082d4143e,
OEM AA/CPassets andthemesunchanged. Sourcebranchrelease/impulse-74145-carplay-readiness.

ExactAPK144->145delta only4MB compressed transferred via reviewedtemporaryHTTPS,
fulltargethashverified BEFOREPM andinstalledbaseAPKverifiedafter. Private evidence
originalworkspace test-artifacts/release-74145-20261026/ has transport-plan.json,
installation-receipt.json, mini-job.json, source-audit.json, power.jsonl, requests,
parkingreceipts. stage/data/local/tmp/impulse-74145-reviewed-fb1302e6e113.
Currentpublicpreview144; no145publicrelease yet. Readiness NOTconfirmed.

Next NOW: afterreboot use field-read.sh through readonlycompressedhelper, save new
boot/read and privateq_reasons. IfREADY mustmatchnewboot/PID/start/rev/freshnative9hooks
andJavaarmed, notold137READY/142failure. Ifstillblocked, exact145qfields nowavailable;
finish actualprep with evidence, neverbypassunknown state/claimsuccess. Then GWMoff
helper node originalworkspace/test-artifacts/release-74145-20261026/gwm_power.js off
(cwd/opt/gwm-bridge/haval-h6-mqtt), verify freshengine0. ALWAYS OFF evenifprepfailed.
Cleanup onlyownpublictemporarytransportdir afteruse. Publish145actualverifiedAPK +
publicdownloadverify/previewLAST oncefieldoutcomehonest; publictagbase048749ae,
neverpushprivatehistorypublic. OwnerwilltestiPhonelater, nophoneinteractionnow.

## ACTIVE145 — source FROZEN and QA clear; signed Mini build next, then field/OFF

User explicitly requests FINISH/GEnERATE ready-to-test CarPlay145; after completion,
GWM turnON, install, central reboot, validate and GWM turnOFF. CURRENT OPEN AIR
confirmed by user. Do not request these approvals again. No GWM/car action in145yet;
lastconfirmedvehicleOFF. Minimize powered time: build/validate/transport BEFORE ON.

Branchrelease/impulse-74145-carplay-readiness fromf691cad0 includes latestv9edc0cc61.
Source frozen, independentQA clear.145 adds same-sample readDetailed diagnostics
through EXISTING DCM/BT readers, preserves Boolean admission/firmware/binds/TX/
shortcircuits/windows. New private Reading/Reason and bounded numeric/bool factmaps,
no names/MAC/serial/path. Manager publishes samequiet/safety, logs q_ fields with
stable dedup, unknownrecord UI no longer claims activephone. No Frida diagnostic
agent, newcallbacks, recovery, P/speed change, AA/theme/resolution/contractchange.
New Reading included in source hash and Gradle inputs; version74145preview.
43 portable tests(32lifecycle+11visibility), OEMlock/diffcheck PASS;4newJVM diagnostics
tests await Mini. Source review cleared; no knownblockingbug; actualREADY unproven.

Next immutablecommit/sourceaudit/buildcontrols review (only145version+newinput),
exactallowlist and SIGNED RELEASE145 viaMiniONLY. Validate actualproductioncert/
version/hash/payload/unchangedOEMassets. Prefer private temporary HTTPS byte-exact
144->145 transport to install candidate BEFORE final publicOTA. No public145yet;
previewcurrently144. Public release/version promotion only after exactartifactchecks,
and describe fieldreadiness honestly. Use new currentboot facts if stillwaiting;
finish actualprep beforeclaiming ready. Owner will iPhone test later, not now.

Operation evidence originalworkspace test-artifacts/release-74145-20261026/ includes
explicitauthorization/location, GWM on/off helper NOTRUN, validate_145.py. Fresh cloud
powerstatus/correctconfiguredvehicle and freshlocalP/0beforeinstall/reboot. One powerON,
onePackageinstall/reboot ifsuccessful, then ALWAYS GWMoff verification evenifprepfailed.
Telnet100.111.14.79:23; helpers install-74144-20261026/run_authorized_script.py and
143-local-services-20261026/run_readonly_compressed.py. Legacycollectlongline truncates.

Delta builder (noAndroidbuild/repack/sign) originalworkspace
 test-artifacts/install-133-persistent-20261025/build_transport_delta.py creates exact
MiniAPKbytes with full localbytecomparison. Old144APKsource/hash known4807d148..., remote
/data/local/tmp/impulse-74144-reviewed-4807d148affc/app.apk or registeredbaseAPK hashverify.
PreviousHTTPSmetadata transport-https.json samefolder; publicroot/var/lib/loca-driver-downloads.
Use new randomtransportdir, onlycompressedAPKliterals; validate full targetSHA beforePM.
No earlier unsafe diagnostic prototype may be executed. Agentfiles FROZEN, noneediting.

## Current handoff — latest v9 integrated and Mini Debug/JVM PASS

Owner requested latest Netseekv9 commits. Fetched exact branch feature/new-screen-enhancements-v9
through edc0cc610cc5540809e6862b1b3d958ab4bb02ae. Two commits after30e301fb:
13e0341b (three direction-arrow modes/uniform blue) and edc0cc61 (HSV custom colours,
compact part chips, plain power ticks). Conflict-free true merge source
5a8f6b18edd41ee01ce00fd32e3e1f587c4aed6b, private branch
integration/netseek-v9-20261026-edc0cc61, pushed origin. Exact functional delta
stablepatchID b606ab3f72aae1124f2aae313533f6f63658b629 matches upstream delta.
Seven source/test files changed. Local RPMbar/default redline, text-only CP guard,
AA recovery, preparation144, themes, bridge contract and resolutions preserved.

42 portable CarPlay regression tests/OEMlock/diffcheck PASS. Audited immutable tree:
1249 tracked files,1145 content files,8 unchanged buildcontrols digest
ffb51eeec752bacd6ee930f17d21b9ba1115bb8833e0d293b6788f2ef68f4f22.
Mini job haval-impulse-133-5a8f6b18edd41ee0-20261026T223542Z-1850 SUCCESS,
full JVM tests/assembleDebug passed2m36s/49tasks, finished22:38:38Z26Oct.
ArchiveSHA e8b4f16ca3ed471285036577de7e6fdcc8ab425b51b2346a7780f9790914aadc.
Fetched NEW originalworkspace artifacts/v9-edc0cc61-debug-mini-20261026/,
checksums verified. DebugAPK SHA98b7aacb7dfdc5ed57a0707de2bf3d237ced39245db1d7d870db0dd870166fde,
bytes157019757; code74144 unchanged. This is Debug VALIDATION, not a
production release. Android instrumentation and physical HUD not executed.

No version bump/publicAPK/OTA/install/vehicle action. Vehicle remainsOFF; do not
wake for source sync.144 quiescence diagnosis remains unresolved and unchanged.
Next release can build from this integration plus reviewed fixes, with a new
version only when requested. Private receipts originalworkspace
test-artifacts/v9-sync-edc0cc61-20261026/. Sync doc
 docs/UPSTREAM_V9_SYNC_2026-10-26_HUD_COLORS.md. Prior investigation follows.

## Current handoff — offline 144 investigation complete; exact branch not captured

Owner requested investigation after confirmed GWM shutdown. No vehicle connection,
wake, reboot, install or power command during this investigation. Production144
unchanged; no Android/Gradle/Kotlin build, new version or release.

Reviewed current boot events + source + pinned OEM DCM/Bluetooth through REA and
independent read-only QA. Current FALSE has three possible origins: online DCM
record outside the narrow retained signature; nonempty active projection list;
Bluetooth aggregate/profile connected/transitioning. The current log stores only
the merged boolean, so WHICH branch occurred cannot be reconstructed. Unknown
record signature is not physical phone proof. UI text overstates that branch.
Binder/decode failures returnNULL, notFALSE; window does not latch oldFALSE.
ConnDevice field order matches archived OEM; no current evidence BLElights cause.
Historical133/134 retained records are not fresh144 measurements.

Report docs/architecture/carplay-preparation-144-investigation.md records evidence,
limits and exact next fields. Prefer granular private reason telemetry in existing
bound production readers; do not bypass guards or publish a speculative fix.
A separate diagnostic JS prototype was syntax/fixture/bundle checked locally but
review found unload/ServiceConnection lifecycle still unvalidated. Archived PRIVATE
ONLY under originalworkspace test-artifacts/quiescence-investigation-144-20261026/
prototype-not-approved/. NOT APPROVED for execution/staging. No collector in app.
Complete REA records and machine-checked investigation-facts.json in same private
evidence directory. Only documentation tracked. Next physical identification needs
fresh detailed DCM/BT data in a later authorized online session. Vehicle remainsOFF.

## Current handoff — 144 rebooted; preparation WAIT; vehicle OFF confirmed

Latest owner explicitly confirmed parked and authorized central reboot, then asked
for vehicle shutdown after validation and deferred the iPhone test. This supersedes
older reboot/power prohibitions below. ONE guarded Android reboot was issued at
2026-10-26 22:03Z. New kernel boot1c592b4f-d99c-438e-9127-63dd6a079193, appPID3345,
144 payload extracted. Automatic manager now produces precise wait events, without
143 OEM AWK crash: fresh observation, cp_visual=false, aa_visual=false,
quiescent=false, reasonCARPLAY_NOT_KNOWN_INACTIVE (22:03:58Z through22:07Z).
No current attempt/runtime/READY. The persisted142 failure and137 READY are historical;
do not mislabel them as144 failure/success. No iPhone/CarPlay test was performed.
Phone absence versus a stale/overbroad OEM connection signal remains UNRESOLVED.
Next offline work: trace quiescence/DCM/BT evidence; do not bypass unknown projection
ownership or claim a phone is connected from this boolean alone. No additional
reboot, restart, disconnect request or speculative release now.

Owner-authorized GWM TURN_OFF sent ONCE22:07:31Z. API accepted, then fresh cloud
hyEngSts changed1->0 at22:07:41Z (updateTime1793052461171 newer than pre-command
1793052441087), verification attempt3. Local preflightP/0 (speed age9.8s).
Vehicle OFF confirmed; do not turn it on again without a new owner request.
Evidence in originalworkspace test-artifacts/reboot-74144-20261026/ includes
boot/prefs/passive logs/stack reads, authorization/reboot marker, power.jsonl and
validation-and-shutdown-receipt.json. Only credentials-free receipts in Git.

## Current handoff — 144 PUBLISHED + INSTALLED; owner reboot/activation pending

Latest owner explicitly authorized remote INSTALL while moving because passenger
coordinates; owner will reboot central when parked. Installation completed with
PackageManager Success/exit0 using `pm install -r --dont-kill`. Installed registry
is74144/UID10052; actual installed baseAPK size/hash match validated Mini artifact.
App PID3133 preserved, kernel boot2044eaa6-bf1c-4bd2-8fb1-280e2365d80a unchanged.
No full central reboot, manual app restart, callback injection, test, radio/task
change or GWMpower command was issued. Old process/code remains running; do NOT
claim144 active/READY yet. Owner reboot is the next step. No more install needed.

143 current photo was genuine genericlocalservices; live EXACTvisibility helper
failed OEM AWK while basics worked. Replaced parser with POSIX shell/grep and
validated actual helper/guard on car BEFORE build:12cases real/hidden/visibleD0D3/
ambiguous/empty/error/nonzero correct, no segfault. Same visual/quiescence/identity
rules retained. Current143 safetyquiescent=false was separate and not bypassed.

Recovered HISTORICAL142boot43a1bd0a: CLIexit0elapsed39160; valid resident proof was
rejected after caller4s deadline at41086 while prior safety was eligible/quiettrue.
Original nonce/samples had been overwritten later; exact initial timing unknown.
144 uses conservative processbirth+9s proof/+10s release, actual sysconfHZ and cap
by overall attempt; same-shell time checks before fork/nonce/release, fresh identity/
quiescence/first sample and strict postreturn deadlines. No actual gate extension,
extra restart or accepting late proof. Old cold-attach beyond bound fails honestly.
Kernel AT_CLKTCK=100 read from target auxv. Receipt/hash/disposal/9hooks+Java guards
remain. V9 through30e301fb, AA recovery, themes and bridge contracts unchanged.

Independent source QA cleared both fixes.11visibility+31lifecycle Python/OEMlock/
diffcheck PASS. Full JVM including22residentproof tests(sixnew), Release/R8/lint/
production signing PASS on authorized Mini ONLY. Exact source1740a814c5df447836f2c9443504e0efeed41868,
privatebranchrelease/impulse-74144-bootstrap-compat. Jobhaval-impulse-133-1740a814c5df4478-20261026T214752Z-30212 SUCCESS5m42s/83tasks,
finished2026-10-26T21:53:50Z. Buildcontrols8 digestffb51eeec752bacd6ee930f17d21b9ba1115bb8833e0d293b6788f2ef68f4f22;
archiveSHA82b77c177831b6697f0cc616692fdff4d00713c67974f2ce5907fe572415eb86. No coordinator Android/Gradle/Kotlin build.
Fetched NEW artifacts/impulse-74144-bootstrap-compat-release-mini/; queueSHAverified.
Actual code/name/cert/payload/controller/helper/feature markers/Default48 and
unchanged OEMAA assets verified. APK74144/1.0.0.74.144-preview, 81650471bytes,
SHA256 4807d148affc0e08ba610be52edcfd72a0c7dfcb7550ddab689fe69ca5c90326
Production cert5efec0f94d84d90e769635a81d51e2f25953d5d5b3cea950a115705d3b5e83e0 unchanged. Payload74144-c8569e79199f-b54fa7c36655.
Validator originalworkspace test-artifacts/install-133-persistent-20261025/validate_144.py.

PUBLIC release https://github.com/rafaelcs28/haval-app-tool-multimidia/releases/tag/1.0.0.74.144-preview (release424812302).
APK/SHA256SUMS/build-info.json only; public distribution tag uses048749ae, private
source/history remainprivateorigin only. Whole unauthenticated publicAPK download
and GitHubdigest match MiniAPK. TEN unchanged public theme bytes rechecked; one
transient TLS reset recovered on retry. Default48/Minimalist8/ApexGT16 remain at
artifactcommitb8662d26a4285f15f66d68bcee5ec7c7310ac1f0. OnlyAFTERAPKverify did fixed
previewmanifest143→144 update; exact public bytes verified. Stable channel unchanged.
Private publication evidence originalworkspace test-artifacts/publish-74144-20261026/.

Remote downloaded exact publicAPK to/data/local/tmp/impulse-74144-reviewed-4807d148affc/,
verified bytes/SHA before PM. Installer one-shot directory and rc/log retained;
no retry/duplicate PM, no data clear/uninstall. Current installedAPK:
/data/app/br.com.redesurftank.havalshisuku-OfCK4t6eVrN430kf-tXtjw==/base.apk
Its exact SHA above proves production-signed artifact. Private plan/scripts/rc/
package registry/PID/boot/hash receipts originalworkspace test-artifacts/install-74144-20261026/.
Live diagnostics/packs/auxv evidence test-artifacts/143-local-services-20261026/;
use run_readonly_compressed.py for large reads (legacy octal long-line packs failed).

Next: tell owner144installed; reboot central when parked with phones disconnected,
open Impulse and wait"Bridge preparada para esta sessão" before connecting iPhone
USB/test. After owner reboot obtain NEWboot/currentattempt/ReadyRevision and fresh
native+Java receipts; historical137READY and142failure must not be adopted. No more
install or root restart now. Activation/nativeJNI/CarPlay map firstframe stillPENDING,
not implied by package install or visibility test. If waiting, use precise144state
and records, not another speculative build or repeated P/disconnection loop.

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

## Current handoff — 143 published and independently verified (2026-10-26)

User requested latest v9 pull/update and reported142 still waiting for phone
absence/services. Two bounded read-only connection attempts and a VPN ping did not
respond. Current142 boot/quiet/task state and precise field cause remain unknown;
no install, reboot, reset, injection, task action or other vehicle mutation issued.
Optional question about current internet/power is unanswered, not approval.
Private report: originalworkspace test-artifacts/142-prep-waiting-20261026/.

Integrated upstream30e301fb00f30bafa0f540206fca48f3e2fe912e, one commit after0fe2969c.
True merge source8e463602d173e0ac764c683e541edf4cb15f2e61 has parents142a956ad64
and upstream30e301fb. Private branchrelease/impulse-74143-v9. New HUD colour tab/
Blue, power arcs/segmented RPM, vehicle EV percentage fallbackV×I, map behind-car
fade and roundabout routes. Additive preferences, existing values retained. Narrow
local fix applies RPM picks/Blue to BARS too, preserving default white/red. Local
CarPlay text-only guard/AA priority and142 AA recovery/receipt fixes remain.
No theme source/artifact or bridge1.0.2/contractv1.0 change; HUD only geometry,
not cluster resolution. Render instrumentation integrated, NOT run on a device.

Found independent source defect: old visual probe counted any projection package
in amstacklist, including explicit visible=false historical tasks. Archived real141
full dump reproduced the false positive. Shared CarPlayProjectionVisibilityProbe
now ignores only well-formed explicitly hidden tasks; visible/ambiguous/malformed/
truncated/error evidence blocks. Same probe runs in observer and final same-root
idle-host guard. DCM/Bluetooth quiescence, fresh identity/safety, process actions,
4s/15s/330s/10s budgets and P/speed removal unchanged. New helper included in payload
source digest and Gradle inputs. Waiting UI distinguishes unavailable/stale evidence,
visible screens and connection reported by central. Private eventcarplay_preparation_wait
deduplicates reason/quiet/visual/age-bucket changes without device identifiers.
This fixes proven source behavior; it is NOT proof of this owner's latest142 cause.

Independent HUD and CP QA cleared source. Root9visibility+31lifecycle Python tests,
OEM regressionlock/MD5 and diffcheck PASS; independent17visibility cases plus archived
real dump PASS. Authorized Mini jobhaval-impulse-133-8e463602d173e0ac-20261026T200101Z-5015 SUCCESS6m9s/83tasks, finished2026-10-26T20:07:26Z.
Full JVM/testDebugUnitTest, Release/R8/lint/signing passed. No Android/Gradle/Kotlin
build on coordinator. Controls8 digest15ebc36fd58d1901c48bbe34cd6d638a8b7126e10207d3993cad90aa575af9fc;
archiveSHAd0238964ecd1ec5f6a60cb82787638e7ce240d1034d52915c84975620c31ed5d.
Fetched NEW artifacts/impulse-74143-v9-visibility-release-mini/, queue SHA verified.
APK74143/1.0.0.74.143-preview, 81649207bytes, SHA256:
3aecc77b8d20c2df5d0bc086a497fd3c5590d44892af4245bd912244aaae0faf
Production cert5efec0f94d84d90e769635a81d51e2f25953d5d5b3cea950a115705d3b5e83e0 unchanged. Actual code/name/cert,
Default48HTML/metadata, complete payload/controller/helper digest, new visibility/
HUD/retainedAA markers and unchanged OEMAA assets verified. Payload74143-1963436eab95-9ae6ffb10165.
Validator originalworkspace test-artifacts/install-133-persistent-20261025/validate_143.py.

PUBLIC release https://github.com/rafaelcs28/haval-app-tool-multimidia/releases/tag/1.0.0.74.143-preview
Release424708739, APK/SHA256SUMS/build-info.json only; distribution tag uses existing
PUBLICmaster048749ae. No private source/history pushed public. GitHub digest AND
entire unauthenticated public APK download match MiniAPK. TEN public theme files
rechecked, unchanged artifactcommitb8662d26a4285f15f66d68bcee5ec7c7310ac1f0:
Default1.4.48/Minimalist1.0.8/ApexGT1.0.16. No new theme build/catalog push needed.
Only AFTER public APK verification did fixedapp-latest/app-preview.json advance142→143;
exact public manifest bytes independently verified. Stable channel unchanged.
Private publication/build/queue/OTA/full public download evidence:
originalworkspace test-artifacts/publish-74143-20261026/.

No release work remains. Owner installs when parked via Informações→BuscarAtualizações;
for CarPlay preparation restart central with phones disconnected, wait READY, then
USB iPhone/primary CarPlay/test. Last owner-confirmed installed142, not143. Physical
143 HUD/roundabout/boot and CarPlay JNI/map-first-frame remain pending. If waiting
persists collect current boot/attempt/preFailureSafety and carplay_preparation_wait
before another speculative build. Do not blame BLE/phone from generic UI or ask
repeated P/disconnect/reboot loops. No remote installation/reboot while moving.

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

## Current handoff — 141 PUBLISHED/OTA verified; field validation still pending

Owner's140 screenshot after restart showedinterruptedprep. Readonly live capture
confirmed140/currentbootb753f2ea/OEM8544-start3549. Birth/exit0worked, nativepeerwas
stillresident/fresh but statefailed0/pinnedfalse/eligibilitylost; app reportedmissing
nativeproof. NoJava launch, noPhoneUSBobserved. Fieldcause/order remainsUNKNOWN:
oldfailure code overwrotepriorpacket. Never blamephone/Bluetooth or claim140READY.
No vehicle mutation, retry, injection, install, reboot or power command was issued.
Finalorderingquerytimedout; no morecarcalls. Owner was told hecanleave/testlater.
Privatefieldsummary: originalworkspace test-artifacts/140-photo-interrupted-20261026/.

141 addresses independently verified SOURCE premature-abort paths: ARMEDJS before
C++SOmapping, and missing/unfinished proof treated asfatal after one shortpoll.
TypedPending stays in SAMEticket/attempt/deadline; knownARMED/noSO canwait, startup
receipts pending onlywith just-admitted/attestedsupervisor. Terminalidentity/hash/
receipt/disposal/nativefailure/unknownphase/foreignmapping staysfatal. Noncereuse
prevents two-sample starvation. Bothsamples/BOTHroles revalidatedjointlyfresh after
finalidentity check; noREADYafterdeadline. Existing4s/15s/330s budgets andquiescence
remain; noextralaunch/unload/retry, no P/speed gate restored. Bounded4096parsed/
whitelistedpreFailureSafety captured UNDERlock BEFOREcancel/overwrite, withtimes.
No nativeJS/helper/protocol/lifecycle change. IndependentQA no remainingblockers.

Includes previously validatedNetseekv9 fourcommits through0fe2969c: HUDarrows/range/
2linetrip, themeTBTswitches andpostturnjunctiontail. Keeps140OEMbuttons/ACfocus/
bridge1.0.2/contractv1.0/catalog discipline. Default48/Minimalist8/ApexGT16 compiled
packages alreadypassed Node/46focus/byteparity; all are now published for141.

Exact signedMini SOURCE e6b81fa8215bb2d123a03c932379f4354d15d02b, privatebranchrelease/impulse-74141-v9.
Jobhaval-impulse-133-e6b81fa8215bb2d1-20261026T091527Z-14193: SUCCESS5m44s/83tasks, finished2026-10-26T09:21:26Z.
FullJVM including16residentproofcases, Release/R8/lint/production signing passed.
25Python lifecyclecases andCarPlayOEMregressionlock passed. No Android/Gradle/Kotlin
build onVPS. One SSHstatusquerytimedoutnearR8; queuecontinued andlaterfetchsucceeded.
APK74141/1.0.0.74.141-preview, 81634083bytes, SHA-256:
00b5760d78933e694f2d0a5e0ec4a3c120b94c99966225717d620bd1438ec5e7
Certificate5efec0f94d84d90e769635a81d51e2f25953d5d5b3cea950a115705d3b5e83e0 unchanged productionidentity.
Payloadrevision74141-93d2184c1e33-763540956e51. ExactAPKcode/name/cert/source/payloadhashes,
Default48HTML/manifest bytes andretainedACfocus JSmethods verified.

PUBLICrelease https://github.com/rafaelcs28/haval-app-tool-multimidia/releases/tag/1.0.0.74.141-preview
Release424048097, APKasset677643701; APK/SHA256SUMS/build-info.json uploaded.
GitHubdigest ANDcomplete unauthenticatedpublicAPKdownload matchMiniAPK. TENpublic
compiledthemefiles independentlyverified; artifactcommitb8662d26a4285f15f66d68bcee5ec7c7310ac1f0
fastforwardedfrompublicfeb9a001 historyONLY, no privatecode/history/sourcepublished.
OnlyTHEN fixed app-latest/app-preview.json advanced140→141 and exactpublicbytes were
independentlychecked. Stablechannel unchanged. Private sourcebranch onlypushed to
PRIVATErafaelcs28/haval-impulse; distributiontagusesexistingPUBLIC048749ae pattern.

Privateevidence under /root/projects/haval-impulse:
- artifacts/impulse-74141-pending-proof-release-mini/: APK/buildlog/metadata/queueSHA/
  validation.json. Newfetchdirverified.
- test-artifacts/publish-74141-20261026/: fullpublicAPK, before/afterOTA, verified
  publicationreceipt, buildinfo/queue, notes, checksums andTENthemeSHA/sizeproofs.
- test-artifacts/theme-catalog-74141-20261026/: cleanpubliccompiled-onlyGitclone.
- test-artifacts/install-133-persistent-20261025/validate_141.py.

Next OWNERinstall141 viaInformações→BuscarAtualizações WHENconvenient. Restartwhole
centralwithphonesdisconnected, wait"Bridge preparada para esta sessão", THENiPhoneUSB/
primaryCarPlay andtest. UpdateinstalledMinimalist fromthemeUIifused; Defaultisbundled.
Do NOT holdowneratcarforbuild oraskrepeatparking/disconnectionquestions. No root
remoteinstall/rebootauthorizedbylatestphoto. Installedlastconfirmed140, not141.
Actual141boot/JNI/map remainPENDING, fieldcausalorderunknown; neverclaimphysicalfix.
IfnewfailurecollectpreFailureSafety+times BEFOREsuggestinganotherbuild. 138+ clients
normallyexit; neveruse137externalPIDownercriteria. No releasework remains for141.

## 2026-10-26 — 141 fix ready for immutable audit and signed Mini validation

Follow-up to owner's140 interrupted-preparation photo. Resident launch/birth and
eternalized peer worked in observedboot; failed140state was preserved without any
vehicle mutation. Exactfieldcause/order unknown because oldcode overwrote safety.
Independently demonstrated source defects are addressed in141: ARMED beforeC++SO
mapping and temporary peer response delays no longer immediatelycancel sameattempt.

TypedPending is limited to verified not-yet-published/unfinished responses and
explicit just-admittedstartup. Valid persistentattempt/adoption and ARMED/noSO stay
within existing4s/15s/330s deadlines/ticket; no new injector/retry/unload. Invalid
identity/hash/receipt/disposal/nativefailure or foreignmap/unknownphase remains
terminal. Pendingnonce kept underboundedlease to avoid two-sample starvation. Both
samples for BOTHroles must remain jointlyfresh after finalidentity check before
READY/clientrefresh, and lateafterdeadline results are rejected. Quiescence/publish
cancellation never relaxed; no P/speed requirement restored.

Prior safety packet is captured bounded4096bytes, parsed/whitelisted, UNDERlock
BEFORE cancellation/writefailure, with failuretimes. SourceQA has no remaining
blockers; six newfocusedJVM regressions plus existing adjustments await MiniONLY.
Finalsource/lifecycle checks and controllerfreeze pending; do not stagewhileagent
stillchecks. Versiondefaults141, latestvalidatedNetseek changes inherited. No UI or
nativeJS helper/protocol change. Afterfreeze onlyone auditedsignedMiniRelease, then
artifact/productioncert/source validation, approvedpublicAPKandcompiledcatalog
publication andindependentchecks; fixedpreviewmanifestLAST. Ownerinstalls later.

## ACTIVE — 140 field failure captured; preparing141, no more vehicle operations

Owner installed140 and restarted, newphoto "O preparo foi interrompido; sessão atual
preservada". Readonly live query confirmed code74140, bootb753f2ea-415f-4028-b6b6-
35547e098a7a, OEM8544/start3549. Captured private evidence originalworkspace
 test-artifacts/140-photo-interrupted-20261026/field-summary.json plus initial/runtime
files. ONLYreadcommands issued; no install/reboot/kill/reset/retry/injection. Final
ordering/logcatquery timedout; no morecarcalls. Owner was told no needwait atcar,
leave experimentaltest off, preserve session. Do not ask anotherpark/disconnect loop.

140 firstpassed139 birth barrier: native-launch andexitROOT400 receipts PRESENT,
child9025/start3726, exactsamebinding, exit0 elapsed38820. Nativepeer remainsresident,
freshnonce2samples disposingfalse in SAMEOEMidentity, but its currentstatefailed0/
pinnedfalse with "Automatic eligibility lost before native preparation"; appfailure
"Native resident proof unavailable during preparation". NOJava launch. CurrentUSB
onlyroot hubs, noPhoneUSB; do NOT blameBluetooth/phonefromicon. Historicalready137
prefs irrelevant. Currentattemptticketfc54f1a2-9779-4980-ac77-7e51451749d0, revision
74140-ed95f3e47037-2d6479ac8ae2. FieldorderingUNKNOWN becausefailAttempt overwrote
prior safety packet. Nativefailure could be consequence of earlycontrollercancellation.

Source defects verified: (a) aftervalidpre-gateARMEDJSproof, C++SO maynotbemappedyet;
observe onlyasksresidentnativeproof whenmap==bundlebridge, recoverimmediatelyfails
null. (b) one1.2speerpolltimeout collapsesnull→failAttempt→gatefalse→nativeeligibility
failure. No proof either caused THISfieldattempt specifically. Do not claimfixphysical.

Preparing141 under ongoing projectfix/publication authorization; ownerinstalls later.
Branchrelease/impulse-74141-v9 fromvalidatedlatestNetseekintegration8557890d. Root
bumpedgradledefaults74141/1.0.0.74.141-preview. Controller_pid_fix owns manager/proof
andfocusedJVMtests: typedPending onlyexplicittemporarilymissing/unfinishedresponse,
samedeadline/ticket/noextrainjection, terminalidentity/receipt/dispose/nativefailed;
retainpendingnonce,handleARMEDnoSO,guardforeignmap/unknownphase, preservepreFailure
safetypacket. QA persistent_bridge_qa reviewing; NOTfrozen/committed/built yet. Avoid
blindtimeoutincrease or weakenedquiescence/READY. Pendingadoptionroute andjointfresh
native+Javaproof areQA requirements. NOAndroid/Kotlinbuild onVPS; allMiniONLY.

Root alreadyprepared:
- originalworkspace test-artifacts/install-133-persistent-20261025/validate_141.py
  checks productioncert,code141,payloadsource,Default48andbothACfocusmethods.
- test-artifacts/publish-74141-20261026/release-notes.txt,theme-artifacts.json.
- test-artifacts/theme-catalog-74141-20261026/ iscleanclonePUBLICcompiled-onlybranch,
  localartifactcommitb8662d2 (parentfeb9a001...), TENapprovedfiles(Default48/Minimalist8/
  ApexGT16). NOTpushedyet. No privatecode/history public.
Currentpublicrelease/OTA/catalog remain140 whilefixisbeingworked. LatestNetseek4
commits are alreadyintegrated andvalidatedDebug inbase;141willinclude them.

Remaining: freezefocusedfixafterQA/tests prepared, updateprovenance, immutablecommit+
/tmp/haval133-approve-build.py audit/allowlist, signedMini141 viawrapperONLY, fetchNEWdir,
validateAPK, publishversionedprereleaseassets toPUBLICapp-toolrepo usingexistingpublic
commit048749ae fordistributiontag. Publishcompiledcatalogbyfastforwardonly; independently
verifyTENpublicassetbytes+entirepublicAPKsha, THENfixedpreviewmanifestLAST. Private
sourcebranchONLYtoPRIVATEhaval-impulse. No carinstall/reboot. Finalmustexplain140failed,
141fixsourcevalidatedbutboot/mapphysicalpending; usercaninstallwhenconvenient.

## Current handoff — Netseek v9 pulled, merged and validated (2026-10-26)

Request "Teve update na v9 do netseek. Veja e puxa" COMPLETED as source integration.
Branch integration/netseek-v9-20261026, based on private published140 tip8bf470b3.
True merge commit 4f7741531caa16005daf28474cc1efd5c4dc9434 has parents8bf470b3 and exact upstream
0fe2969c94faf3ee485222a8a619613abd1f53b8; all four newer upstream commits are ancestors of HEAD.
Local refs/remotes/netseek/v9 now points to0fe2969c. Keep release140/publicAPK/OTA/
themes-preview as published; no new production version was requested or published.
No vehicle query, install, reboot or power command was issued.

Integrated four updates since5ccd91e2:
- fbae25f1 andf9a2c857: HUD next-turn default threshold1km (existing saved preference
  honored), larger two-line trip display, Sempre arrow follows the mapped road and
  uses the measured angle for soft curves.
- 34eb92c6: global/theme switches for the turn-by-turn card, enabled by default;
  inactive theme directions only, keeping rawHUD/radar data. Scoped Default and
  Minimalist option leaves independent radar alerts visible.
- 0fe2969c: post-turn route tail ends at the next real junction, excluding driveways,
  minimum5m and maximum120m, instead of guessing the route beyond that junction.

Preserved140 OEM steering backup/short-default policy, globalACfocus bridge1.0.2,
private source/public-artifact boundary and current catalogue URL. No CarPlaybootstrap,
experimentalnative/controller, ServiceManager, BasicSettings or workflow changes.
CarPlay uses the shared HUD visual changes; its local text-only/unknown-maneuver
AR guard/test and AndroidAuto precedence remain intact. Contractv1.0 and oldtheme
API/keys remain compatible. Six merge conflicts resolved through source regeneration
and retaining BOTH local text-only and new upstream soft-turn tests. Default48 and
Minimalist8 packages prepared; ApexGT16 unchanged. Never overwrite published47/7
packages with these new bytes under the same versions.

Found and fixed an actual upstream bug during integration: republishing the same
raw directions was suppressed before the theme visibility filter. Shared pure
ThemeNavigationDirectionsPolicy and pre-dedup effective comparison now deliver
on/off/on immediately while preserving raw bus/HUD/radar and otherkeydedup. Five
new JVM regressions passed in the full suite, including the real HUD arbiter and
alias/non-navigation preservation. No new lifecycle/listener behavior.

Validation COMPLETE on authorized Mac Mini ONLY:
Jobhaval-impulse-133-4f7741531caa1600-20261026T083243Z-6913, exact audited merge source above; SUCCESS2m34s/49tasks,
finished2026-10-26T08:35:35Z. FulltestDebugUnitTest and assembleDebug passed.
DebugAPK fetched into a NEW directory, queue SHA256SUMS verified; signature validates,
actual bundledDefault1.4.48/bridge1.0.2 and rawHTML bytes match source; retainedACfocus
JS methods and newvisibility policy are present. Debug artifact only, not for OTA.
APK SHA-256 ab1d6d1dc87e3dfdff53039b53b7fe63c2e81eabdc93f50965138e3c23000512, 156872297 bytes.
NormalNode builds forDefault/Minimalist and aggregate npmcheck passed, including46
ACfocus scenarios; independentQA checked all6 source/dist/APK/catalog parity groups.
CarPlay regression lock/OEM hashes and gitdiffcheck passed. No coordinator Android,
Gradle or Kotlin builds. No physical HUD/newtoggle/map validation claimed.

Private evidence relative to /root/projects/haval-impulse:
- artifacts/netseek-v9-20261026-debug-mini/: APK/build.log/SHA256SUMS/validation.json.
- test-artifacts/netseek-v9-20261026/integration-receipt.json: exact commits, queue
  archive/control digests, checks and artifact hashes.
- test-artifacts/build-default-v9-20261026.log, build-minimalist-v9-20261026.log,
  check-themes-v9-20261026.log.

Next only if requested: choose a NEW release number, signedRelease on Mini, validate
and publish matchingAPK plus compiled Default48/Minimalist8 catalogue assets using
existingartifact-only branch discipline. Never publish private source/history.
The current owner request requires no further build or publication work.

## Current handoff — Netseek v9 source integration, Android Debug validation next

Latest request2026-10-26: "Teve update na v9 do netseek. Veja e puxa". Integrate
source on integration/netseek-v9-20261026, based on published140/private8bf470b3.
No new version number or release APK requested. Keep published140 APK/OTA and its
matching publicthemes-preview catalogue frozen. No car commands or installation.

Fetched and true-Git-merged Netseek v9 exact0fe2969c94faf3ee485222a8a619613abd1f53b8,
old incorporatedancestor5ccd91e29bd2eafe651d4c072e13e59567801f49. Four commits:
fbae25f1/f9a2c857: HUD nextturn default1km, larger2line trip, Sempre chevron follows
road/softturnangles. Existing stored thresholds retained; HUDmodel also serves
CarPlay but localtextOnly/unknownmaneuver guard retained.
34eb92c6: optional global themeTBTcard control and scopedDefault/Minimalist option,
both defaultenabled; onlytheme-facing directions become inactive, rawHUD/radar
unchanged. 0fe2969c: afterturn route ends atnext realjunction (min5m, max120m,
driveways ignored) rather than inventing path through an unknownnextturn.

Resolved six conflicts by normal source regeneration and keeping BOTH localtextOnly
and upstreamsoftturn tests. Preserve140PR165 OEMbuttons, PR166focus/bridge1.0.2,
private-source/publiccompiledcatalog boundary and allCarPlaybootstrap/workflows.
Defaultadvanced1.4.47→1.4.48, Minimalist1.0.7→1.0.8; ApexGT1.0.16 unchanged.
NormalNodebuilds of both themes and aggregate npmcheck PASS, including46focuscases.
IndependentQA confirmed6source/dist/APK/catalog byte-parity groups.

Mapper found/fixed a real upstream integration bug: republishingidenticalrawJSON
was dropped by InstrumentProjector2dedup BEFOREThemeBridge masking. Newpure
ThemeNavigationDirectionsPolicy centralizes themevalue; dedup compares that while
forwarding originalraw payload toexistingbridge/HUD/radar. FiveJVM regressions cover
samepayload on/off/on, duplicates, hiddenupdates/latestrestore, initialread, realHUD
arbiter andunrelatedkeys. No newlisteners/lifecycle. Backcompatreview+CarPlayguard
PASS; fullJVM awaits authorizedMacMiniDebug ONLY, not local Kotlin/Gradle.

Next: commit audited merge, Mini Debug/fullJVM, inspectresult/artifacts, updatefinal
handoff andpush integrationbranch toPRIVATEorigin rafaelcs28/haval-impulse. Do not
publish a newAPK or update publicthemes/OTA as part of sourcepull. PhysicalHUD/map/
newtoggle integration remains untested. Published140 remains last verified release.

## Current handoff — 140 PUBLISHED: PR165/166, matching themes and OTA verified

Latest request: "Da pra puxar e gerar140?" COMPLETED. Owner installs himself;
no car queries, remote installation/reboot, service or vehicle power operation.
Told him 140 is available in Informações → Buscar Atualizações. If using Minimalist
or ApexGT, also update the installed theme from the theme screen. Default is bundled.

Exact reviewed public PRs ported into our private v9 source, preserving local UI:
- PR165 head688b99571a327f5cf33d00db64c25beda24fc75f: OEM steering selection preserved
  with default short/custom double/long; durable backup before capture, rereads and
  write confirmation, overlap warnings. OEM double/long overlap and missing-backup
  limitations remain documented; no dispatch/stealth/timing changes.
- PR166 head1228f84c2e134a22a284545bfd3e9b7824c6ffeb: additive bridge1.0.2 global AC
  focus read/save using existing lastClusterAcConfig. Restore before render; off/
  unknown telemetry cannot reset target; restore/save do not issue HVAC commands.
  Older bridge1.0.0/1.0.1 themes remain supported; contractv1.0/layout unchanged.
No upstream AI docs or GitHub Ubuntu Android build workflow imported. CarPlay code
and all its strict139 residence proofs are unchanged. Neither PR fixes CarPlay boot.

Built immutable private source 3dcbc3b1fd2d080dac20a8da0442f79224b5d182, branchrelease/impulse-74140-v9.
Authorized signed Mac Mini job haval-impulse-133-3dcbc3b1fd2d080d-20261025T225103Z-4717:
SUCCESS5m47s,83tasks, finished2026-10-25T22:57:05Z. Full JVM task, signedRelease/R8/
lint passed. Queue source scanned1139 text files; exact control/archive digests in
private publication build-queue.json. No Android/Gradle/Kotlin build on coordinator.
APK74140 /1.0.0.74.140-preview, 81616399 bytes, SHA-256:
5588b006d48a0192e0bcf37483daa41a3d476662c0e560595a71e8f6488e7dea
Production certificate unchanged: 5efec0f94d84d90e769635a81d51e2f25953d5d5b3cea950a115705d3b5e83e0.
Controller/payload digests and actual signed APK Default HTML/manifest bytes,
version1.4.47/minBridge1.0.2, plus both new JS interface method names verified.
Payload revision 74140-ed95f3e47037-2d6479ac8ae2.

Three theme source builds passed. Aggregate npmruncheck, six focus helper tests,
46 integrated focus scenarios, fullApex checks and independent source/dist/APK/
catalog byte-parity passed. First pre-build aggregate run saw expected oldmanifest
parity; regenerated by normal builds and rerunPASS. Updated versions preserve our
newer local base: Default1.4.47, Minimalist1.0.7, ApexGT1.0.16, minBridge1.0.2.
No pin/hash or source change to legacySport. Independent QA completed without blockers.

PUBLIC prerelease https://github.com/rafaelcs28/haval-app-tool-multimidia/releases/tag/1.0.0.74.140-preview
Release423713746; APKasset676354297. APK, SHA256SUMS and build-info.json published.
GitHub assetdigest AND complete unauthenticated HTTP download match MiniAPK. Only
then fixed app-latest/app-preview.json advanced139→140; exact public manifest bytes
independently verified. Stable channel unchanged. Private source branch pushed only
to rafaelcs28/haval-impulse, never to public distribution repository.

Dynamic-theme delivery is complete, not just private compiled files:
ThemeManager now uses rafaelcs28/haval-app-tool-multimidia:themes-preview,
cluster-widgets/Themes/v1.0. Published a NEW clean orphan Git repository containing
exactly TEN approved compiled package files; no private source/history or workflow.
Artifact commit feb9a001e19cd5f6ffeb76f14efc30bbdcbac239. All ten public raw file bytes independently
verified against their approved SHA/size. Legacy Sport catalogue remains upstream
preview, separately pinned. Existing139 still uses its old catalogue; new packages
require bridge1.0.2. A hidden customThemeRepoUrlProd could override downloads, but no
evidence owner has one; do not preemptively refactor unrelated preference handling.

Private receipts under /root/projects/haval-impulse:
- artifacts/impulse-74140-pr165-pr166-release-mini/: signedAPK, build.log,
  release metadata, checksums and validation.json.
- test-artifacts/publish-74140-20261025/: build-info/queue, release notes,
  SHA256SUMS, public-download-74140.apk, before/after fixedOTA and
  published-release.json; theme-artifacts.json contains all ten SHA/size proofs.
- test-artifacts/theme-catalog-74140-20261025/: clean artifact-only publicGit tree.
- test-artifacts/install-133-persistent-20261025/validate_140.py.
- test-artifacts/build-default-140.log, build-minimalist-140.log,
  check-themes-140.log. Artifact initial-root diff reports normal existing generated
  HTML final blank lines; bytes deliberately retained identical to build outputs.

Physical140 steering/AC integration and139/140 CarPlayboot/JNI/map remain untested
on vehicle. Last installed version independently confirmed was owner138; do not
claim140 installed or currentcarREADY. Owner can update at convenience. For later
CarPlay validation, wholeheadunit restart afterupdate with phones disconnected,
wait Bridge preparada para esta sessão, then iPhoneUSB/primaryCarPlay/route/5mintest.
Use current boot identity/proofs, not old137 external-owner criteria or historical
failed preferences. No further build or release work remains for140.

## Current handoff — 140 integrates upstream PR165/166; signed Mini build next

Owner explicitly requested "puxar e gerar140". Branch release/impulse-74140-v9,
based on private139 plus its publication/review docs. Ported exact public PR165
688b99571a327f5cf33d00db64c25beda24fc75f and PR166
1228f84c2e134a22a284545bfd3e9b7824c6ffeb (common base2d4e32e6). Imported production
logic/tests/docs only, preserving local UI and v9 changes, omitting upstream AI docs
and external Android CI workflow. No car/installation/reboot operation authorized
or performed; deliver a signed preview for owner to install himself.

165: preserve live OEM choice when shortDEFAULT; synchronous durable backup before
99 capture, reread race guards, write confirmation, two per-button overlap warnings.
Eight bounded files ported and reviewed; source contracts preserve stealth/dispatch.
166: additive bridge1.0.2 get/save global AC focus using existinglastClusterAcConfig;
restores before render, keeps selected target through off/unknown power telemetry.
Existing methods/keys/layout/contractv1.0 unchanged, legacySport untouched. No HVAC
commands during restoration/save. The preference still uses apply (acceptance, not
synchronous disk proof). All source/package versions advanced from our newer base:
Default1.4.47, Minimalist1.0.7, ApexGT1.0.16, allminBridge1.0.2.

Theme npmci (ignore-scripts), three normal theme builds, aggregate npmruncheck,
ApexGTfullchecks and six helpertests PASS. Aggregate first ran before generatedfiles
and failed expected oldmanifest parity; after builds rerunPASS. Fullsource/dist/
APK/catalog HTMLandmanifest parity independently reviewed. QA: additive bridge
backwardscompatible, existingUIretained, CarPlayandworkflowdiff139EMPTY. Full JVM
and AndroidsignedRelease must run ONLYauthorizedMini; not oncoordinator.

Delivery: actual prior catalog pointed NETSEEKv9, so private artifacts alone would
not reach owner. ThemeManager fixedcatalog nowpoints PUBLICdistributionrepo
rafaelcs28/haval-app-tool-multimidia branchthemes-preview/cluster-widgets/Themes/v1.0.
Only TEN compiledpackagefiles will be published in a clean artifact-only Gitbranch:
Default{index.html,theme.xml,thumbnail.png},minimalist{app.html,theme.xml,thumbnail.png,
car-bg.png},ApexGT{app.html,theme.xml,thumbnail.png}. NEVERpushprivatebranch/history
public. LegacySportcatalog/hashallowlist unchanged; hostcatalogtest adapted. After
signedAPKverification publishcompiledcatalog, versionedAPK release, independent
publicchecks, thenfixedpreviewmanifestLAST. Sourcebranch goesPRIVATEhaval-impulse.
No new issue/PRcomment to others. Owner normalthemeupdate needed forinstalleddynamic
packages; Defaultisembedded. Existinghidden customThemeRepoUrlProd mayoverride
packagedownload (noevidenceownerhasit); do not expand into unrelatedrefactor.

Next: finaldiff/sourceaudit immutablecommit, submit74140/1.0.0.74.140-preview signed
Mini, fetchNEWdirectory, validatecert/version/controllerandpayload/themeassetdigests.
PhysicalCarPlayboot/JNI/map remains pending from139;140doesnotclaimtofixthatpath.

## 2026-10-25 — Read-only review of upstream PRs 165 and 166

Owner asked to look at bobaoapae/haval-app-tool-multimidia PRs 165 and 166. Reviewed
metadata, changed-file patches, discussions and exact-head fork CI via GitHub
connector. Both OPEN/DRAFT, individually mergeable against upstream preview
2d4e32e6be039d6e741c5f764bf72ab34b92ede4. No discussion comments returned.

- 165 head 688b99571a327f5cf33d00db64c25beda24fc75f preserves live OEM button choices
  when short is DEFAULT, even with custom double/long. Requires successful synchronous
  backup commit before capture, rereads before writes, confirms writes. Limitation:
  custom double/long can still trigger OEM actions; a missing original backup cannot
  reconstruct a choice already overwritten by 99. Settings still has no atomic CAS.
- 166 head 1228f84c2e134a22a284545bfd3e9b7824c6ffeb adds optional bridge 1.0.2 methods
  for the existing global AC focus preference. Restores before component setup;
  telemetry/power changes no longer reset focus. Adds compatible Default, Minimalist,
  ApexGT packages; restore/save does not itself issue HVAC commands. apply() acceptance
  is not a synchronous durable-write guarantee. Dynamic theme packages also need update.
- Exact-head fork CI VERIFIED success, both theme regressions and Android debug build/
  JVM test job steps: runs 40232996153 and 40233024618. No local tests or Android builds
  were run for this review, and historical hardware claims were not independently tested.
- Neither correction is present in 139 (host bridge remains 1.0.1; current button policy
  still captures for any configured gesture). Neither addresses CarPlay preparation.
- Read-only git apply --check of selected production patches found real integration
  differences: PR165 BasicSettingsScreen; PR166 Default/Minimalist manifests. Our
  Default is already 1.4.46 (PR1.4.44), Minimalist1.0.6 (PR1.0.5). Port logic while
  retaining local changes and advance theme versions, never replace with older packages.
  Checks covered 4 production files for165 and16 for166, not missing generated HTML.
- No merge, source changes, new release, installation or car command authorized or made
  by this review. Recommended candidates for a future integrated version. On integration,
  preserve local AI docs, build policy and CarPlay source; review external CI workflow
  separately rather than importing the GitHub Ubuntu Android build path implicitly.

139 remains published and independently verified, with physical boot/JNI/map validation
pending as detailed below. Source tree was clean before documentation-only review entry.

## Current handoff — 139 published and independently verified; owner free to leave

Owner is leaving for home. Told him to use normal CarPlay and leave the experimental
test off. No remote install, reboot, service kill or vehicle power command was
issued during this follow-up. He will install when convenient; do not ask him to
wait at the car or repeat another roadside preparation attempt.

Release 1.0.0.74.139-preview is PUBLIC and the fixed preview OTA now points to 139:
https://github.com/rafaelcs28/haval-app-tool-multimidia/releases/tag/1.0.0.74.139-preview
Release ID 423702178; APK asset 676301027. GitHub SHA-256 and a complete independent
unauthenticated HTTP download match the signed Mini artifact. The fixed
app-latest/app-preview.json was updated LAST and its public bytes match the local
checked manifest. Stable channel unchanged. APK/checksum/build metadata only were
published to the public distribution repository; source remains PRIVATE.

Exact built source b663935a906929f65456e5fced70ddde2122f278, private source branch
release/impulse-74139-v9. Signed Mac Mini job:
haval-impulse-133-b663935a906929f6-20261025T222402Z-10596
Full JVM suite (including ten residency proof tests), Release/R8/lint and production
signing passed in 6m9s, 83 tasks. APK code 74139 / 1.0.0.74.139-preview,
81,615,171 bytes, SHA-256:
8be913d17a86dae010ab277366bfa6e76f006d90421d99344c56c2257a267716
Production certificate unchanged: 5efec0f94d84d90e769635a81d51e2f25953d5d5b3cea950a115705d3b5e83e0.
Payload revision 74139-57570b56ed98-2d6479ac8ae2. Exact controller and payload hashes
checked against reviewed source. Five real Linux supervisor fixtures passed,
including immediate child exit and delayed parent capture. Shared peer unchanged;
previous real Frida callback/trampoline/dispose checks still apply, not Android JNI.

139 replaces the missing launch-receipt race with a pre-exec birth barrier. It
records actual child PID/start and a root-owned atomic receipt before releasing the
exact command to exec, retaining PID/start. Both receipts require declared command
evidence and the exact generated supervisor SHA. Existing fresh post-exit resident
proofs and dispose rejection remain mandatory; P/speed are still absent from prep.

Private artifacts/evidence, relative to /root/projects/haval-impulse:
- artifacts/impulse-74139-birth-release-mini-fetch2/ (APK, validation.json, build log,
  release metadata and verified queue checksums). First fetch destination was empty;
  retry into a new directory completed successfully. Never reuse an existing fetch dir.
- test-artifacts/publish-74139-20261025/ (full public APK download, before/after OTA,
  published-release.json recording both independent checks, checksums and build info).
- test-artifacts/install-133-persistent-20261025/validate_139.py.

Car still last confirmed on owner-installed 138. Actual 139 boot, Android JNI and
secondary map/frame remain PENDING. The 138 current waiting guard cause is still
unidentified; USB showed only root hubs, no phone USB. Historical missing receipt
belongs to boot a83e95b3, not the later waiting boot 24f1efa0. Do not infer a connected
phone from UI alone or call an old persisted failure a new attempt.

Next field session: owner installs 139, restarts the whole headunit with phones
disconnected, opens Impulse with automatic prep on and waits for "Bridge preparada
para esta sessão". Only then connect iPhone USB, confirm normal primary display 0
CarPlay, choose a route and run the five-minute experimental test. If not ready,
collect current boot/target/receipt evidence before proposing another build. External
injectors normally exit in 138/139; old 137 PID-owner criteria are invalid. Read app
challenges passively; never overwrite them during manager work. No map success claimed.

Commands: mac-mini-build fetch JOB NEW_DIR; validate_139.py APK --source-commit SHA
--release; gh release create/edit/upload using notes file; independent curl downloads;
Python SHA/size/certificate/source and manifest comparisons. No coordinator Android build.

## Current handoff — 139 fixes missing birth receipt; owner leaving, no car wait

Ownerinstalled138 HIMSELF and manuallyrebooted. Firstphotoafterrestart showedfailed;
hepressedretry, secondphotoWAITINGphone/projectionfree. Latest "Vamos rápido ...
preciso ir embora pra casa". Told himGOHOMEusingnormalCarPlay, experimentaltestOFF;
wecollectedneededlogs andcontinueOFFLINE. Do NOT askanotherstop orremoteinstall/reboot.
No furthercarops planned; no criticalservice/HUpower mutations issued thisepisode.

Confirmedinstalled74138 bypackageXML. Currentkernel24f1efa0-6751-43b4-9b40-7a7016ec8806,
OEM4203, noexternalclients(expected138), currentquiescentFALSE/WAITING andresetcleared
AttemptPhase/AttemptBoot/circuit. USBONLYroot hubs: noPhoneUSB. Thus donotblameUSB
orclaimBluetoothlightsprovedconnected; remainingprojectionguardcauseunidentified.
PersistentLastFailure belongs to PREVIOUSboota83e95b3-4645-47ca-bebe-70b5917cb1ef,
target18139/start20735. Exact138runtime native-launch.json ABSENT; native-exit.json
root400 haschild18332/start0/exit0/exitElapsed209300, ARMED0/pinned nativefile andlog.
This provesreceiptadmissionfailed, notthatCLI-e orJNIfailed. Neveradoptzero-start.
CARreadonlyprocFILE/stdin/pipeSHA matched89c4..., disprovingstat0checksumhypothesis.
Private138-first-owner-boot/usb-and-package/launch-failure/proc-hash*.txt retained
originalworkspace test-artifacts/install-133-persistent-20261025/.

139 replacesliveargvscanwithpreEXECbirthbarrier: capturechildPID/startwhilewaiting,
atomicROOT400launchreceipt, thenROOT400uniqueinstancereleasefile, THENexec exacttyped
CLIcommand (samePID/start), wait/exitatomicreceipt. commandEvidence=declared-before-
exec-v1 plus actualSupervisorSHA mustmatchexpectedgeneratedsource BOTHreceipts;
roleScriptSHAcheckedbeforefork. Heavy52MiBCLIhash isALREADYverifiedinstallPayload
BEFOREcoldwindow, notduplicatedinside. Allpostexitnonce/dispose/native9/Javaarmed
proofs unchanged. P/speedremainremoved; phone/projectionguardkept. No newerbridge
script/helper/nativeAPIchange. Nativeclientmissing isNORMALafter-e, noterror.

Mapper/controller/QA reviewcomplete; decisive5hostshellfixturespassed including
immediate/bin/true andparent200msdelaybeforestat(oldpatternlosesPID), missingroleSHA
andfailedbirthwriteneverreleaseexec. TenJVMtests prepared forMiniONLY. SharedJSpeer
unchangedfrozenfc5f06aa... andrealFrida17.5.2/nativecallback/trampoline/send/dispose4
cases from138 remainvalid. NoVPSAndroidbuild. Sourceworktree133,branchrelease/
impulse-74139-v9; defaults74139/1.0.0.74.139-preview. Needfinalimmutableaudit+single
signedMini139build, validate/cert/source digest. Currentpublicpreview138stillpublished
andmatchingchecksum; ownerhasstanding"Pode publicar que instalo". Once139validated,
publishversionedpublicprereleaseAPK/checksum/info toPUBLICapp-toolrepo, independently
verifypublicAPK, thenupdatefixedpreviewmanifest LAST. KeepCODEinPRIVATEhaval-impulse;
no privatecodepushpublic. Ownerinstalls/rebootslater; do notholdhimoncarforbuild.

## Current handoff — 138 PUBLISHED/OTA VERIFIED; owner downloading on car

Latest owner: "já tô baixando aqui pelo carro ... abrirPulse, esperarpreparar,
conectariPhone, depoisiniciarteste?" AnswerYESWITHmandatoryfirststep: AFTERinstall138
restartwholeAndroidcentralwithphonesdisconnected, openImpulse/automaticoptionON,
wait"Bridgepreparadaparaestasessão", THENiPhoneUSB andprincipalCarPlayDISPLAY0,
AppleMapsroute, IniciartesteCarPlay, returntoprincipalCarPlay;5minautostop.
Ownerinstalls/reboots HIMSELF now. Do NOT install/reboot remotely or sendGWMpower.
No furtherpermission question needed. No physical138success/firstframeclaimed.

FINALsignedMiniAPKsourceef26864ff3f0f1d17c0dd2ae59cd79fe15603ddc SUCCESS5m33s/83tasks
jobhaval-impulse-133-ef26864ff3f0f1d1-20261025T215416Z-15985. FULLJVMpassedincluding9
newtests, Release/R8/lint/signingallPASS. APKcode74138/name1.0.0.74.138-preview,
size81615171, SHAe702d2d788ca0b5ae1aba846f1ef9c11f782c8c7c5cd35c5e6ce1986a6e9db9e,
certificate5efeunchanged. SourcecontrollerdigestANDallpayloadhashesverified;
revision74138-cdd0c0a4f94c-fa15c1bedf3c;residencyProtocol1/injectorModeeternalize.
Artifactoriginalworkspaceartifacts/impulse-74138-resident-release-mini/validation.json.
Preliminary668APKsuperseded, NOTpublished. No newbuildrequired.

PublicprereleaseANDfixedpreviewmanifest PUBLISHEDandindependentlyVERIFIED:
https://github.com/rafaelcs28/haval-app-tool-multimidia/releases/tag/1.0.0.74.138-preview
APKassetimpulse-74138.apk, release423689881, asset676247235. GitHubdigestANDcomplete
unauthenticatedHTTPdownloadsha matchsignedMiniAPK. Onlyafterthatfixedapp-latest/
app-preview.json updated131to138; downloadedmanifestmatchesexactlocalbytes.
AssetsalsoSHA256SUMS+build-info.json. SourcePRIVATEhaval-impulsebranchpushedprivately;
no privatecodepushedpublic. Publictagusesexistingpublicmastercommit048749ae,
followingprior131distributionpattern. No extraGitHubAndroidbuildtriggered.
Publicationreceipt: originalworkspace test-artifacts/publish-74138-20261025/
published-release.json; fullqueue/validationreceiptinstall-133-persistent-20261025/
build-138-queue.json. No rootinstallation or on-carcommands thisturn.

138 IMPORTANT: externalcpbridgeclients intentionally EXIT(-e); no PIDowner is
requiredaftertransfer. DO NOT use oldinspect_137.py todeclare138failed because
pidofcpbridgeisempty. Newreadyrequires2freshpost-exitchallengesamples natively
installed9/pinned/noFailure ANDJavaarmed. Bothnativearmed0andinstalled9 areaccepted
beforegateack tosupportnaturalcoldattach; actualREADYstillrequiresinstalled9.
Script.pinprotectedJavaBEFOREcallbackpublication andnativepinremain;dispose revokes
residenceproofwithoutunpin/revert. Preserveanyunknown/legacymappedcallbacks.

Forfielddiagnosis READcurrentboot/OEMpid+start+installedAPKversionfirst. Readper-role
launch/exitrootreceipts, app-ownedchallenge+responsefiles PASSIVELY (workerrefreshes
readiness~30s); neveroverwriteappchallengefilesduringpreparation/observation.
Lastpeerresponsescanbeolderthan3sbetweenchecks; stalefilealoneNOTproofscriptdied.
Old137LastFailurepref maypersistafter138success; currentidentity/revision/phase and
residentproofsdeterminehealth. 137oldboot28c59failurewasafterOWNERmanualreboot.
Test actual138boot + AndroidReceiver REVOKE/REQUEST/REVOKE and principalD0CarPlay
before claimingnewJNI/binding/mapvalidation. Linuxrealtests are NOTAndroidJNI:
4cases passfrozenhelperSHAfc5f06aa... inclactualNativeCallback/replaceFasttrampoline
and send() AFTERclientexit, plusordinarydetach+pinneddispose rejection.53Python,
27Node+actualpinnedJavaDEXsignature and4supervisorshellfixtures alsoPASS.

## Publication authorized — owner will install138 himself

Latest owner: "Pode publicar que instalo. Vou no carro agora". Publish138 once
FINALef26864ff3f0f1d17c0dd2ae59cd79fe15603ddc MiniAPK passes all verification.
Do NOT install/reboot remotely now: owner explicitly takes installation himself.
Finaljob haval-impulse-133-ef26864ff3f0f1d1-20261025T215416Z-15985 RUNNING; JVM
already passed, Release stillbuilding. Controldigest
 a493fad51b5d92fda269ecb3f7095f8fbd32d334a4374142ef728ca7bfd5c760
archiveSHA200f7fcae3b6a1e2f02678888b3b6f821289f4fab68ba2eb8b85f3cd27152452.
Preliminary6687f240 job was superseded by ef26864f: accept proven alreadyinstalled9
aswellasarmed0 beforegate acknowledgement, preservingvalidcoldattach timing.
Do NOT publish preliminary668 APK even though tests pass. Fetchfinal into NEW
artifacts/impulse-74138-resident-release-mini. Validator138 private prepared.

Publication destination is PUBLICrafaelcs28/haval-app-tool-multimidia, existing
pattern versionedprerelease1.0.0.74.138-preview assetimpulse-74138.apk thenLASTupdate
fixedapp-latest/app-preview.json. Sourcecode repo rafaelcs28/haval-impulse isPRIVATE;
DO NOT pushprivatecode intoPUBLICfork. Prior131publicrelease targetmaster; use
publicexistingcommit048749aebcb792ec163c3f7c601b574d75f0e9ba forpublictag, attach
onlyverifiedAPK/checksum/buildmetadata. Publicforkworkflow triggersONLYpushmaster/
preview orworkflow_dispatch; versionedrelease doesnottriggeranotherAndroidbuild.
Existingmanifest downloadedprivatepublish-74138-20261025/app-preview.json:131.
Releasebodypreparedrelease-notes.txt. GHCLIusedbecauseGitHubconnectordoesnotoffer
release/assetpublication. PublicAPKdownloadSHA mustmatch BEFORE updatingfixedOTA;
thenindependentlydownloadfixedmanifestwithcachebusterandverifyexactbytes/version.
No extra approval requested; owneralreadyauthorizedpublication. Stablechannelunchanged.
Afterinstall ownermustrestartcentralwithphonesdisconnected (current137mapping
cannotbehotreplaced), wait138ready thenconnectiPhone/principalD0. Physical138notyet
validated. Do not promise firstframe/map/type111. No vehiclepowercommand.

## Current handoff — 138 resident agents implemented; Mini build pending, car offline

Owner CONFIRMED manually restarted central after137. This is automatic bootstrap
failure after deliberate reboot, not evidence of spontaneous whole-HU reset.
Current installed137/boot28c59 remains failed/mapped; no on-car changes this turn.
Last telemetry stale15+minutes, gear/speedunknown; Telnet timeout. Do not reboot,
reset/reinject/kill existing mapped session. P/speed remain removed from PREPARATION.

138 removes external injector lifetime dependency with SAME pinnedFrida17.5.2
raw ELF (bdfa97cdd84ca678c5e5eea9eb6625c9528acff32b4f9413f1e5c58a3d15222e).
Exact binary has17.5.2/-e help strings. Native+Java launch-e under detached one-shot
supervisor, recordactualargvSHA/PID/start/exit atomically, thenrequire fresh challenge
AFTERclientexit with2advancingsamples fromresidentOEMagents. NativeARMED proof
BEFOREcoldgaterelease; READY requiresnative9/pin/nofailure plusJavaarmedproof.
New helper impulse_residency_peer.js and pureKotlin CarPlayResidentProof.kt. Peer
validatesactualprocidentity, compiledpaths/scriptSHA; dispose terminallyinvalidates
proof evenifordinaryunloadwaitsforpin. Java wrapper now pins BEFOREautoarm/callbacks;
no dispose/failure unpin. Existing pins/mappings, DCMquiescence, tickets, attempt
circuit and AndroidAuto isolation remain. Neveradopt old137statesasresident138.

READ-ONLY architecture/code audits completed bymapper/controller/QA beforechanges.
53Python checks pass(28asset/wrapper/launcher+25legacy lifecycle); Nodepeer15,
endpoint12 and realpinnedJava7.0.13 DEXsignature tests pass. Nine newJVMtests ready,
NOT run locally (Mini ONLY). RealFrida17.5.2 tests on OWN disposableLinuxprocesses
passed4cases with exacthelperSHAfc5f06aa122270ade0e8bc927bd66be121407399de0c66736b30eef1844290b4:
APIeternalize/detach/clientEXIT thenfreshnonces2xrole and actualNativeCallback+
replaceFast/originaltrampoline stillwork; ordinarydetach+pinneddispose rejectsnew
nonce. 'java' role here is protocolrole, NOTAndroidJava/JNI. Initial libcabsfixture
was too short tointercept; correctedtosacrificialRXfunction; finalallcasesPASS.
Actualgeneratedsupervisortemplate4Linuxfixtures passed(success0/error17/TERM143/
KILL137); noAndroidcompile. Private receipts under originalworkspace
 test-artifacts/residency-138/. No Android/Gradle/Kotlin/nativeAndroid build onVPS.

Next: finish exactsource review/audit immutableGitcommit, submit138ONLYauthorized
MacMini signedqueue, fetchintoNEWdirectory, verifyAPKversion/cert/controllerdigest.
Prepare exactdelta/guarded137to138install OFFLINE. Carstill137, not138. Physical
-e CLI/coldboot, native9+JavaJNIcallbacks and map/frame/type111 remain pending.
No PR/OTA/tag/GWMpower or new vehicle commands. Allsource inworktree133,
branchrelease/impulse-74138-v9; no sourcecommityet.

## Previous handoff — NEW BOOT 28c59: 137 NOT READY; owner retry screenshot

Owner sent screenshot "A sessão atual deve terminar antes de repetir o preparo".
Do NOT interpret this as current137ready or old UI text alone. Current kernel
28c59c97-f0b7-4338-9b02-17dcebf7c278 differs from validated boot22c3. Current OEM
7707/start3143 still matches persisted target. Automatic137 remains enabled,
AttemptPhasefailed and circuit137open. No cpbridge-inject owner in pidof OR whole
ps PID/PPID/NAME/ARGS search; no Java endpoint. Mapped native137 SO with cold-state
ARMED/replacements0/pinnedtrue/failurenull. Do not replace/unload this unknown
mapped session or reset the failure circuit manually. Old22c3 ready records and
actual command preflight remain HISTORICAL, not proof for this new boot.

Exact137 R8 mapping retrieved read-only from immutable Mini job; map_id matches
2937e763e2af8c21e6aecce54b27581b6d304bc227876d428fbcd17e246456ac. Exception y10.o473
retraces to Manager.kt521 check(state.id == identity && state.nativeOwner > 0),
called from attempt491/recoverAttempt. Current absence supports owner loss; exact
historical predicate/termination cause still unknown. No P/speed gate returned.
Retry UI text is generic reset catch; not evidence that clearing it is safe.

Collected read-only private evidence under original workspace
 test-artifacts/install-133-persistent-20261025/:137-photo-retry-*.txt,
137-new-boot-*.txt, mapping-137.txt, 137-kernel-private-*.txt (90680bytes),
137-boot-lifecycle-private-*.txt (102482bytes),137-current-crash-private-*.txt
(1410bytes). No retained kernel cpbridge/LMK/OOM match; targeted logcat and crash
buffers no cpbridge/frida hit. This DOES NOT prove no external termination;
early boot logs may have expired. No cause guessed as a software fix.

Read-only launch/source audit: already nohup+setsid and redirected3stdio; default
Frida CLI does not watch stdin without-i. No app cleanup targeting cpbridge found.
Official Shizuku RemoteProcessHolder only destroys short-shell Process; no tree
kill shown. Shipped server implementation not yet verified. External TERM/KILL,
LMK or injector native crash remain unproved. Do not add eternalize/reinjection
or permanent OOM protection based on speculation. Source remains e93a7846/778647fc,
installed137 unchanged; no new build, install, reboot, process kill or vehicle power
command this turn. Last telemetry freshP0 (earlierD0); no current road test started.

PENDING OWNER QUESTION via async: "Depois da instalação da137, você reiniciou a
central ou ela reiniciou sozinha?" Need distinguish intentional reboot/autoboot
failure from unexpected whole-headunit restart. Owner has not yet answered.
Do not tell owner to start five-minute test or connect for experimental validation
while this current boot is unprepared. Preserve existing native mapping/pins.

## Previous handoff — 137 INSTALLED / bridge READY / real command preflight PASSED

Owner explicitly removed P and km/h lock FROM PREPARATION ("Tira do preparo").
Done in all four bootstrap gates, including initial policy, publication, coherent
idle-host restart check and client refresh. No gear/speed reads or packet fields.
Projection absence/freshness, current process identity, attempt circuit, ticket
revocation and preservation of callback owners remain. Waiting text updated.

Installed74137 / 1.0.0.74.137-preview, source778647fc906a749d61549b8a3c1a7a856af59e77,
branch release/impulse-74137-v9. Mini job
haval-impulse-133-778647fc906a749d-20261025T205147Z-31853 SUCCESS5m33s /83tasks,
full JVM/Release/R8/lint and signing passed. Nineteen endpoint/assets +25 lifecycle
Python checks passed. Actual installed base.apk SHA
 e851f4993aab3f9885e3b1c2324ebe763f572f9a5f599bc268a568f58b1be9d6
size81582383, production cert unchanged. Packaged source digest verified against
reviewed controller; revision74137-237aeef69c42-77685850fb91.

NEW kernel22c3cdf4-507f-4b3a-ba39-5baba9c400b7 observed during build; ROOT DID NOT
issue a reboot. FreshP0/noProjection/noPhoneUSB verified before installation.
Exact APK reconstructed via4,009,406-byte gzip /12chunks; temporary public blob
AND script archive removed. PM reported Success and package registry74137 plus
actual installed APK hash/size independently verified. Installer wrapper timed
out waiting for absent install.rc AFTER success; DO NOT relaunch install. This
wrapper receipt failure is superseded by actual package/hash/runtime evidence.
Private run delta-install-20261025T205856Z-9c1ff5e16736; build-137-queue.json.

Automatic prep137 TRUE and READY. Live OEM15640/start14946, native15779, Java17517.
Current runtime uses kernel+PID+start above: native installed-pinned9 /pinnedtrue /
nofailure; Javaarmed, both owner starttime/argv exact and verified AFTER preflight.
Real Android REVOKE/REQUEST/REVOKE dispatched with no phone while parked; SAME OEM
identity remained alive and native9pinned. New safety packet has NO gear/speed.
This validates BroadcastReceiver dispatch that crashed135; no ServiceConnection
Binder offer, map firstframe or type111 success claimed (phone absent).

Next: owner connects ONLY iPhone USB, verifies primary CarPlay normal on DISPLAY0.
Then controlled combined five-minute test with AppleMaps route. Preserve all live
pins; no hot replacement or additional reboot needed for137. Test does not require
P/zero; initial on-car map validation still pending. Do not move principal toD3.
No new PR/OTA/tag/public release or GWM/vehicle-power action. Artifact:
/root/projects/haval-impulse/artifacts/impulse-74137-preparation-release-mini/
app_build_outputs_apk_release_app-release.apk, validation.json adjacent.
Private diagnostics/inspect/preflight receipt under original workspace
 test-artifacts/install-133-persistent-20261025/137-*.json and build-137-queue.json.

## Previous handoff — 137 preparation change; owner explicitly removes P/speed dependency

Owner: "Tira essa trava de P e km/h", clarified "Tira do preparo". Preparing137.
All four vehicle-state gates removed: bootstrap policy, publisher, coherent shell
check before idle-host restart, postbootstrap clients. Manager no longer reads
ServiceManager gear/speed or serializes them. Policy freshness renamed observation
age because it dates projection quiescence, not vehicle telemetry. Preserve fresh
phone/projection absence, firmware hashes, current boot/PID/start, attempt budget,
terminal ticket cancellation and all live published owners. Native interceptor
still validates eligible/identity/ticket/freshness; no change needed there.
UI waiting text no longer asks for P/zero. Five-minute test already had no gear gate.
Version74137 / 1.0.0.74.137-preview; build/physical validation pending. No car
mutation, reset, reboot, power command or installation performed in this change.
Current mapped failed136 remains untouched; see exact evidence below. Its precise
rejected field is unknown: removal of vehicle prerequisites is requested behavior,
not evidence that gear or speed caused that failure. Do not repeat136install.

## Previous handoff — 136 preparation FAILED; photo received, do not start map test

Owner sent photo showing "Preparo pausado após uma falha; sessão atual preservada".
Read-only collection at device 2026-10-25 17:48 -03 confirmed current OEM31530,
start458316, kernel b6ab050a-4e1c-4360-a947-78eb32c06319. Current136 runtime
cold-state.json: phase failed, replacements0, pinnedfalse, failure
"Automatic eligibility lost before native preparation". Native injector31707
is still alive with exact136 launcher argv; bridge SO mapped, noJavaendpoint.
cpBridgeLastFailure says Native preparation failed; circuit136 open and phasefailed.
Do not reset/reinject this mapped session or treat old135ready record as current.
All phone USB descriptors absent at observation (only root hubs). No new install,
reboot, broadcast, retry, process kill or vehicle power action was issued.

Precise rejected eligibility field NOT recorded, so do not claim owner shifted
gear or reconnected a phone. Last safety packet P0/quiescentnull/failed was stale
(17:45:53 vs read17:48); publisher intentionally skips blocked/failed terminal state.
Do not use it as fresh parking proof for remote reboot. Recovery instructions:
parkP, disconnect phone projections/dataUSB, full Android headunit restart,
then explicit UI retry if paused (circuit survivesboot), wait136ready and notify
before test. Never confuse screenoff with Androidrestart. Physical136 callback
REVOKE/REQUEST/REVOKE preflight still REQUIRED after recovery; no map proven.
Private evidence: original workspace test-artifacts/install-133-persistent-20261025/
photo136-{failure,native,fresh}-*.txt. Source and installed136 unchanged.

## Previous handoff — 136 INSTALLED; owner defers physical steps until later

Latest owner: "Não vou ao carro agora. Me fala passo a passo que faço daqui a pouco".
Give concise instructions for later; no further on-car changes now. 136 actualAPK
verified installed SHA ddf7fb8c1407ef66b4cc02f3bdd23935f7ddf06171cd1babe9b819f1ee8fce1f.
Do NOT repeat install/build. Automatic option136 TRUE (DUMP enableack received).
Current preparation WAITING, P0 confirmed, quiescent=false, no136attempt/owners yet.

Blocker identified DIRECTLY: USB2-1 vendor04e8/product6860 manufacturerSAMSUNG,
productSAMSUNG_Android still attached after iPhone removal. AndroidAutoAapActivity
was initially visible, then disappeared. BLElights are not the identified blocker.
Owner should later disconnect Samsung/Android data USB and all phone projections
from central, keeping lights BLE as is; leave PrepararCarPlayaoligar ON and wait
Bridgepreparadaparuestasessão. If Samsung providesinternet, linkmaydrop but local
bootstrap136doesnotneedVPS. Notify root whenready BEFOREtest: actual136 broadcast
callback preflight still REQUIRED; unit/DEX tests passed, physicaldispatchpending.

Transport firsttwoattempts failed BEFOREapply/install (mkdir thenrawTelnetupload
posthash). Their artifacts were NOTinstalled. Firstpublicfolder e286... removed.
Secondattempt recovered SAFELY through HTTPS tar of exact3scripts using existing
foldera9b...; reconstruction+PMsuccess+actualbase.apkSHAmatch verified. All second
publicfiles removed after verification. Private run delta-install-20261025T195122Z-a9b31f83a752,
resume-https.jsonl; launcher local
/tmp/resume-haval136-https.py. It also rechecked freshP0/noProjection/current135
before PMinstall. No136reboot/injection/preflightperformedyet.

Kernel lastknown b6ab050a-4e1c-4360-a947-78eb32c06319, OEM28661 uninstrumented.
Ownapp136PID7483. Old135sessionOEM11951/native12108/Java14297 DEAD; oldruntimeJSON9
pinned STALE. Preserve any newlydetected actualpins; never kill recycledPIDs.
Old135autoprep was DISABLED beforeupgrade; new136enabledafterverifiedinstall.

Remaining sequence when owner returns: freshP0+nophone+noproject; inspect_136.py
(requireNative9/pinned +Javaarmed +both exactowners). If cannotprep, inspectactual
current device evidence; do NOT ask repeated genericdisconnection or newbuild.
Once136ready, REVOKE/REQUEST/REVOKE real Android receiver preflight while app map
experimentdisabled, preservingOEMidentity/owners. Withphoneabsent epoch0 retries;
withphoneCP0 epoch>0 canvalidateoffer beforeMapgrant. Allow>5s offerTTLcleanup.
Onlythenask owner tostartmaptestparked; principalCarPlay staysD0 and AppleMapsroute.
Mapfirstframe/type111 NOTvalidated. Sourceacc346af/release/impulse-74136-v9;
all signedMini/JVM/Node12/Python11checks PASS, no newcodebuildrequired.

## Current handoff — 134 READY TO INSTALL; owner will turn on car

Owner requested notification when ready, then will turn on the car for installation
and test. The new APK is now ready and validated. Do not ask them to wait through
another build. Source worktree: /root/projects/haval-impulse-133, branch
release/impulse-74134-v9, functional commit 563123d984c3e7284a4501cbaf29c21f971bc73f.

Version 74134 / 1.0.0.74.134-preview. Authorized Mini job
haval-impulse-133-563123d984c3e728-20261025T184740Z-20158 SUCCESS, 5m53s, 83 tasks.
Full JVM task passed, including seven new safety race tests; Release/R8/lint vital
passed. Eleven local asset/endpoint Python tests passed. APK signature, version,
OEM patch hashes, packaged payload hashes and local controller digest verified.
APK: /root/projects/haval-impulse/artifacts/impulse-74134-safety-release-mini/
app_build_outputs_apk_release_app-release.apk (81,582,375 bytes).
SHA-256: 3c762663b1da384c17c2e0d9f7bc1d959a12029ec0658d39d0c969e30bad5f5b.
Production certificate unchanged. Payload revision 74134-4585aae86fb8-5715e2d41ca3.
No OTA/tag/PR publication. Car STILL has 133/e531; 134 NOT INSTALLED OR ROAD TESTED.

Prepared private delta-134-safety: 4,009,451 gzip bytes, 12 chunks, exact full-APK
reconstruction verified. Guarded install_delta_134.py accepts only validated signed
134 and current installed 133; --validate-only PASSED with no vehicle/public access.
Both scripts are under test-artifacts/install-133-persistent-20261025 in the original
/root/projects/haval-impulse directory. Cached remote baseline remains pinned at
/data/local/tmp/impulse-74133-reviewed/app.apk (86426a2d...); local corresponding APK
is artifacts/impulse-74133-persistent-release-mini/app_build_outputs_apk_release_app-release.apk.
No public blob served yet. Installer handles filtered stack reads to avoid long
Telnet transfer and rechecks P/0 freshness/no projection before replacement.

Next: owner turns on car; confirm fresh P/0 and no phones, install 134 via prepared
delta, verify ACTUAL installed base.apk SHA above. Determine current boot/OEM
identity; preserve any mapped/pinned callbacks. A clean HU boot may be needed if
previous failed mapping survives sleep. HU reboot has prior authorization while
parked; do not act while moving. Require native installed-pinned/9, Java armed,
both exact owners before asking for iPhone connection. Confirm factory D0 CarPlay
normal before the experimental map test. Do not promise bridge runtime fixed:
the two source races are proven; observed native eligibility-loss cause remains
unproven. User can drive AFTER preparation is confirmed, rather than during changes.

## Current work — version 134 offline preparation (2026-10-25)

Owner now wants notification ONLY AFTER the new APK is ready, then will turn on
the car for installation followed by a test. Do not wait on or assume a parked
car now. Prepare and validate offline; no vehicle modification in this phase.

Version 134 adds cancelled-ticket publication protection, a coherent single
warm-restart safety snapshot, and a separate persistent failure diagnostic.
Functional manager/helper/tests commit: 23b4e3d74576e938486f5da2f1f2e545b4600961.
Root also includes local controller source in the bundle revision digest and
Gradle asset inputs, so controller repairs receive a new failure-circuit revision.
Version defaults/build target: 74134 / 1.0.0.74.134-preview. No OTA/tag/PR update.
Eleven asset/endpoint Python tests passed. Seven new JVM tests await the authorized
Mini release job. Do not claim runtime cause identified or physical bridge fixed.
Installed car APK is STILL 133/e531; experimental bridge remains unready.

## Current handoff — 2026-10-25, pharmacy window ended; bridge not ready

The owner's five-minute window started around 18:32:53 UTC and has ended. Tell the
owner plainly that experimental preparation did not complete; do not keep them
parked or imply an experimental CarPlay/map test is ready. No new retry, install,
HU reboot, injector action or vehicle power command was sent during this window.
Only bounded read-only diagnostics were collected. Do not resume physical changes
on the assumption that the owner is still parked after the window.

Installed APK remains version 74133, source 04ee94e27f50df9c185315172b97ab38cae08c00,
SHA-256 e531c2a1bc4255ef0b704827903ba8c238533299a94327d54823547fdd984811.
Current boot is 9055ddb9-85ac-4648-8105-6e6c1f43a377; OEM PID 21258/start 130473;
native owner 21405 remains alive with the exact bundled bridge mapped. Native
cold-state is failed, replacements=0, pinned=false, failure "Automatic eligibility
lost before native preparation". Java endpoint is not armed. Do not confuse this
with the previous boot's successfully pinned nine replacements.

Timeline: launcher 18:30:42 UTC, native failure 18:31:10, final safety packet
18:32:27 (all before the pharmacy window). That packet has P/0 but unknown
quiescence and empty attempt identity; it is frozen and cannot diagnose the
conditions at native failure. Root did not establish which eligibility predicate
failed. Do not weaken guards or claim a software cause without evidence. The
mapped failed session prevents the current built-in reset; cleanup/restart needs
explicit proof and current safe conditions, never blanket process killing.

Evidence: private test-artifacts/install-133-persistent-20261025/pharmacy-window-
native-status.txt, pharmacy-final-readonly.txt and pharmacy-final-timeline.txt in
/root/projects/haval-impulse. No Android/native build or additional map validation
was performed during this window. Latest Netseek v9 remains incorporated; the
unresolved item is runtime bridge preparation and subsequent physical map test.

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
agent injector9338 reportsloaded+armed; receiverregistered. OwnerreconnectediPhone AFTER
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

## ACTIVE 2026-10-25 10:52 — FIRST REAL installed-pinned; preserve live injectors

CRITICAL: OEM5629 now installed-pinned,replacements9,pinnedtrue,failureNULL.
Nativeinjector5909 MUST stayalive forcallbacks. Endpointinjector7437 alsoalive,
unknowninitialization; DO NOTkill/restart/unload either orOEM whileinvestigating.
Controllerlocalexec24546 finished1 ONLYbecauseendpoint8s timeout; finallycleared
coldgate/releasefile. Nativehooksremainvalid, notrolledback. No secondarySurface/
mapteststarted. CarPlayphysicalprincipal stillneedsconfirmationforcurrentPID;
useransweredearlierattemptprincipalnormal, lastaskedCanIdisconnect; toldYES.
FreshP/noCPtasksobservedbeforethisactualattempt. Vehiclepowerownercontrolled.

CurrentcodeHEAD2763e827 after3338b812(c++MFIallowlist),ecff75e5(flush),7e1f249d
(loader/PIDfix). 2763notyetpushed;3338pushed. Native/Androidappinputsunchangedfrom
Mini7e success2m21/47tasks. 54Node+48Python47pass1skipaftertrampfix.
ActualisolatedreplaceFastprobe provedProcess.findRange(original)==null,
Cloaktrue,kernel/rwx, Memory.queryProtection(original and+3)=='rwx'.
Sourcefixcollects9distinct/nonself/alignedoriginals, flushes, verifies actualkernel
protection+Cloakownershipbeforebootstrap. NoCloakunhide/noXbypass. Actualsuccess
nowconfirmedcurrentcold-stateJSONunderstagedroot.

Privateattemptdir bridge-132-trampoline-fixed-20261025 hascontrollerlog,
activation-failure(endpointtimeout), installed-pinned-endpoint-check. Rootcurrently
runsbarefrida-compile18archiveprobein35sdisposablesleep: execsession... seeactive
sessions. Probeisolatesarchiveformat (noJava) fromstaticJavaimporthang. Newendpoint
archive540920bytesSHA1a429e6d compiledwithfrida-compile18/javaBridge7.0.13; stdout
log0 andnoendpointstatefile >60s. NOproofagentboot orJavaarmed. Plaincoldscript
works. Needpreserveunknownendpointscript; no duplicate receiver/rearm blindly.
Read-onlyagentcontroller_pid_fix investigatesdurablebootprogress/importJava/
performNow; noedits/caraccess. Rootisolatedarchiveprobewritesprivatearchive-probe
result; DO NOT touchliveOEMforformatprobe. Ifarchiveloaderworks, usepreludemodule
beforeJavaimport tolocalizeJavaRuntimeconstructorhang.

Remaining: Java control readiness thenfreshprincipalD0confirmation, explicit5min
capture andfirstD3frame onlyafteractualbridgeendpointarmed. Do notclaimcleanmap.
Userstillparked/connectedconditioncanchange; keepfreshP0beforeanyliveactions.
NoAPKinstalledthissession; production132stillactive, nativeexcludedfromAPK.

## ACTIVE 2026-10-25 10:34 — loader crash avoided; reviewing missing C++ dependency

Corrected live attempt24265 DID NOTcrash. It safely failed before nativepins/entries:
phasefailed,replacements0,pinnedfalse, failureUnreviewedcold-loaddependency
/vendor/app/TsCarPlayService/lib/arm64/libc++_shared.so. Controllerexited1, finally
clearedgate/releasefile. PID24265alive; injector24480attached butno OEMentryhooks,
scriptunpinned, nativebootstrapnevercalled onthisfailurepath. Noendpointstarted.
OwnerconnectedCarPlayandconfirmedprincipalD0normal, thenexplicitlyTireiCarPlay
(disconnectedagain). NeedcurrentP0+noCP/AA beforeanothercoldattempt afteraudit.

Read-onlyreviewagent bridge_crash_review nowfetches exactlibc++7,812,664bytes,
SHA d25fdec80cb2ab3b4ca02b189d909bc90a6378411bbf3d3a36a09512f2798638,
private bridge-132-libcxx-review-20261025. Partialfetchresumed afterchunk timeout,
now4.78MB; do NOTconcurrentlargeTelnetcaptures. ELFpreliminary1initentry0x91824,
needs libc+libdl only. AgentwillREAconstructorafterfullhashverified. Addonlyafter
review; also admitpreviouslyreviewedinitfree libmfiinterface.so actualstockmaps.
Currentallowlist7depomittedbothC++andMFI, doNOTwaive unknownlibs.

SourceHEADecff75e5 (JSflush) after7e1f249d (mainfix); ecffnotyetpushed.
Mini7eSUCCESS2m21s/47tasksJNI+unit; exactAndroid/native inputs unchangedinecff.
45NodePASS and48Python47pass1optionalskip; fullguardPASS. Finalisolatedprobe
PASS: directloader/trapsall/cooperative sawapprovedinternalenter/leave andnested
NOLOADsuccess underreviewedcompleteboundary. Firsttwo globaldlopenprobeshadno
hookevents, wereNOT successes. All3probesdisposable35ssleepprocessesnowexited.
Evidencefixedsession bridge-132-fixed-20261025T132412Z (includesactivation-failure).
Needupdateprofiledigest+NodefixturesincludeC++/MFI whenauditcomplete, commit,
restageupdatedlauncher. Oldmappedbridge/injector mayremain fromknownunmodified
failed attempt; wrapperpreflightmustdistinguishverifiedfailed0/unpinned vsunknown
orfailedpinned. Noautomatickill/retry/unload forfailedpinned/livecallbacks.

## ACTIVE 2026-10-25 10:30 — corrected cold attempt armed, awaiting iPhone

Owner explicitly says Corrija and confirmed stillparkedP/disconnected (Sim).
Sourcefix7e1f249d pushed; MiniDebug jobhaval-impulse-132-7e1f249d000595e5-20261025T132305Z-29383
SUCCESS2m21s/47tasks, JNIARM64 andtestDebugUnitTest. NativeCpp unchanged. Fetched
APK/log/checksums verified artifacts/carplay-loader-fix-7e1f249d/mini-debug; doNOT
installDebug APKoverproduction132. Additional runtimeJSflush commitecff75e5
ensuresloader listener activebeforestartuprelease; testmodelrequiresflush too.
Android/native sources identical to Mini-tested7e; no needcompileJavaforJSflush.

Three disposable35s sleep-process probes; firsttwo globaldlopen calls didn'thit
boundary (not successes), finaldirectpublicloader/trapsall/cooperative probePASS:
linkerfound,3bodyhashesexact, targetPatchedtrue, callerapproved, rootNOLOADsuccess,
nestedNOLOADfrominternalonLeave success. Evidence private bridge-132-fixed-20261025T132412Z.
NoOEMrestart inprobes; disposableprocessesautoexit35s, no retainedsessionhooks.
Thenoneactualcorrectedcoldattempt via privateactivate.py using exacthashreuse
forunchangednative793449d9 andendpoint1a429e6d; NEWlauncherfromecffsource.
FreshP/0 andCP/AAtasks0,noexistingOEMinstrumentation. OldOEM24700->24265,
absentmoduleschecked, boundPID/starttimecontroller armed. Startup released.
Running execsession82413observesup to5min, newlivePIDchecks preventstalestate.
Asked ownerconnectiPhone andconfirmCarPlayD0 normal; answerpending. KeepP and
no5mintest untilinstalled-pinned+endpointarmed+principalconfirmed. NoAPKinstall,
noAA/display/resolution/powerchange. Nativecode/production132remainunchanged.
Mustfinishobserving/pullstatus; neverkill/unload a livepinnedprocess onfailure.
Controllerfinallyclearsgate+releasefile. Native/endpointinjectorsmustremainalive
on success. Do notdeclaremapworkingwithoutsecondary111/firstD3frameevidence.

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

# Handoff

## COMPLETE — corrected132 installed; GWM shutdown explicitly confirmed

OwneraskedGWMstart/review/install132 andOFFwhenfinished. Workcomplete:
actualinstalled74132/1.0.0.74.132-preview fromc591cb53a80d89a92eebc79ec7dbbeb9e6e0d8b7.
Mini jobhaval-impulse-132-c591cb53a80d89a9-20261025T000314Z-1733 success4m48s,
81tasks,94JVMsuites/864tests=863pass/1skip/0failures/errors,all12newpolicycases.
GuardfullPASS,6Nodefrontendmodels,9Pythonpatchtests. Actualsignaturematches131,
manifest/ZIP/queuehashes/OEMassets/embeddedHTMLverified. CorrectedAPK76105795bytes
SHA6de3d0f410c46a2482dcecbbe9e76fcb92ec3574a197febff72b7999ce731198,
/root/projects/haval-impulse/artifacts/impulse-74132-overlays-release/impulse-74132.apk.

Devicehashofinstalledbase.apk EXACTmatch; cmdpackageinstall-rSuccess, actualpackage
132,MainActivitylaunchStatusok,process7836healthy,noappFatalExceptionobserved.
Minimalistselectionpreserved. Evidence/receipts/screenshots inprivate
/root/projects/haval-impulse/test-artifacts/gwm-132-session-20261024 andartifact
validation.json. Before-installcapture131satisfiedbaselinecontract; oldb266132
candidatearchivedneverinstalled. NewDefaultHTML1974322f...,CSS/XML/geometrysame.

GWMoffexplicitlysent2026-10-25T00:17:20.569Z,acceptedtrue; actualhyEngSts0with
freshupdateconfirmed00:17:30.756Z; cachedbridgeengine0/P/0kmh. CARLEFT OFF.
Do notsendanyadditionalpower-on. Installationauthorizationfulfilled; future
physicalphone/steering/secondarymapteststillrequiresanattendedparkedsession.
NoOTA/publicrelease,coldOEMrestart,Fridainjection,CPdisplaymove/resizeorAAwork.

Transportnotes: firstcarrootcurlcouldnotreachprivateTailnetHTTPport. Switchedto
temporaryunlistedHTTPSfileunderexistingCaddy/downloadsroute,NOserviceconfigchange.
Slowtransferhit120slimit; partialsaved. First15minGWMsessionautostopped. Owner
saidContinue; renewedcanonicalGWMstart00:14:01,engine1confirmed00:14:11, then
HTTPRange-resumeddownloadcompleted,hashverifiedbeforeinstall. Temporarystatic
file+directoryremovedimmediatelyafterdownload; HTTPserverstopped; remoteAPKs/gzip
removedafterinstall. Onlylogs/rcfilesremainintask-specificremotetmpdirectory.

NoGWMbridgeconfigurationedits. EnvVINlowercaseworksforreadsbecausegetCarInfo
uppercasesbutmustuseaccount-listcanonicalVINforcommands. Initialtwo551017
rejectionswereourdirecthelperparameterissue,notanaccountbindingproblem.
Posthealthinitialassertusedwrongprefkey(currentVirtualClusterTheme); corrected
readonlychecktoactualvirtualClusterTheme=Minimalist. Appwashealthythroughout.
Documentation-onlycommitafterc591recordsfinalresult,app/buildsourceunchanged.

## Latest — GWM on; baseline captured; overlay correction ready for Mini/install/off

Owner authorizedGWMstart,review/install132 andexplicitlyOFFwhenfinished; answered
remote startonlyelectric. GWMcarUtil.engine succeeded with canonicalVINreturnedby
getCarList. TwoinitiallowercaseconfiguredVINrequestsfailed551017 (notbound);
readqueriesuppercasedVINhadworked. No account/credential/serviceconfigchanges.
Canonicalstart23:57:09UTC succeeded000000;commandresult0,hyEngSts1confirmed23:57:39.
CurrentbridgeAPKfreshgearP/speed0;centralonline. Remoteoperationtime15min, doNOT
forgetexplicitGWMengineOFF +verify atworkend (canonicalVIN!), evenonfailure.

Private /root/projects/haval-impulse/test-artifacts/gwm-132-session-20261024 holds
powerreceiptandbaselinebeforefunctionalchanges: actual131,activities,display,
windows,preferences,processes,logcat,D0/D3screenshots. InstalledthemeMinimalist,
noactiveprojection; D3screenshotblackremotemode is notproofCarPlayfailure.
No coldrestart/hookinjection/CarPlaymove/resize orAAoperationthissession.

Functionaloverlayfixprotectsrule26: Sessionphysicalinputscope,bootstrapfalse,
neutralcardretention,identity/disconnect/resetclears; permissionbeforecanonical
cardincludingfullbatchsync. Defaultbothcallerssamepolicy,nonprojectionunchanged.
Restoredpolicy+12JVMcases,6Nodeactualhelper/callermodels,9Pythonpatchtests PASS.
Fullregressionguard NOWPASS: actualsessioncalls/policychecked, activethemepath
migrated,riskysourcecoverageextended, OEMhashesunaltered. No token-onlyfakefix.
RebuiltDefaultHTML/catalogidentical1840505bytesSHA1974322f5aec2ebf57abc5228fc5ea435822300855af57f8114177b1b509632f.
CSS/XML/geometry unchanged. Native/tools/Gradle unchangedfromb266132source.
Nextauditimmutablecommit, Mini signedrelease132, fetch/verifynewAPK, install-r
onlywhileparked/online, actualversion/healthcheck, thenGWMoffandverify.
Older132candidatekeptarchived, notinstalled. ManualCPwheelcasesremainunproven.

## Latest — offline overlay review; owner confirmed vehicle still off

Owner asked reviewing pendingitems and installing132, including a request to
"liga o carro". We explained no validated remotepower workflow and asked only
current parked/P/operator/central condition. Owner answered the car is stilloff
and "faremos depois". Live session deferred; no car connection/power/staging/
restart/injection/installation attempted. Installation authorization exists for
the requested132 workflow once the parked session is coordinated; do not infer
current safe conditions merely from future online presence.

Offline review completed, no functional/source behavior changed. Three stale
projector sentinels reflect one real missingphysicalinput/sessiongate; missing
policy deletedind3b5367a, oldimplementation/tests available691c5f4d. Current
projector uses card-backedmenu directly, physicalkeyevent only logs. Actualtheme
source moved but stillrequires cardId!=0 atbothrightmenurender sites, so neutral
card hidesalreadyauthorizedmenu. Existingboolean+menuscreengate andselected
display preservation remain. SignedAPKcontains exactrawHTML atres/xD.html SHA
3cabb47814a12aec575e25e62457506f48ea8a51238b0eb755e671824a41157b,1840492bytes.
These are staticfindings, notobservedphysicalfailures.

Contract Disciplina deMudanca item1 requires baseline/logs/screenshots before
functionaladjustment whenaccessible. Thus no blindrestoreofoldprojector or
token/pathchange tofakegreen. Fivecasebaselineplan savedin
docs/UPSTREAM_V9_SYNC_2026-10-24.md: bootstrapnokey, realkeymenu/AC, neutralcard
afterauthorization, teardown/newsession, camera/HVACKD0. Need currentthemeactual
andinstalledversion/stacks evidence. Then narrowport/test/rebuildMini ifneeded,
beforeinstallingchangedAPK. Existing132artifact/hash/signature unchanged.

## 2026-10-24 — 74132 integration candidate; installation deferred

BUILD COMPLETED: sourceb266cfe6a3af04be50ca1afd2e5eaaee6cf84875, Mini job
haval-impulse-132-b266cfe6a3af04be-20261024T232851Z-21744 success4m52s/81tasks.
93JVMsuites/852tests:851passed,1skip,0failure/error. ARM64/Kotlin/Java/lint and
signedrelease completed. Actualmanifest74132/1.0.0.74.132-preview and production
certificate5efec0f94d84d90e769635a81d51e2f25953d5d5b3cea950a115705d3b5e83e0
verified onMini. Queuechecksums and localAPKZIP pass. APK76105763bytes SHA
c529fdc15ec66b1e82f9de29f15f059d6133455136f9b14067c34e55c682040c.
Artifact /root/projects/haval-impulse/artifacts/impulse-74132-release/impulse-74132.apk,
validation.json/build.log/checksums alongside. OEMassets unchanged, bridge absent.
Final documentation commit afterb266 changes no build/app/native sources. Branch
pushed toorigin rafaelcs28/haval-impulse. No PR15 edits, tag/release/OTA publication
or car access. Five legacyguard failures remain; installation still deferred.

Owner requested all new Netseek v9 commits and version132. Release worktree
`/root/projects/haval-impulse-132`, branch `release/impulse-74132-v9`, starts at
complete personal131 a427ddde. Cherry-picked namespace2f6e6961 and Java568522b8;
capture ordering6a6277bb was already identical (empty cherry-pick skipped).
Merged v9 through165359a3, retaining personal features, AA recovery and strict
roundabout angle retention. New upstream radar passed-point decision adopted;
two personal tests updated, rather than retaining contradictory assertions.
Roundabout null reset retained with new upstream progress. Source-native remains
identical2f6e6961; Frida tools identical568522b8. App defaults74132/1.0.0.74.132-preview.
Assembly depends on JVM tests; OEM patch rebuild stays manual, bridge excluded.

Offline:32/33 Python native-analysis tests pass,1 optional converter skipped;
8 patch/guard tests pass;9 endpoint and30 cold JS scenarios plus observer models
pass. An initial broad system-Python invocation lackedcapstone/elftools; rerun
passed with existing /tmp/carplay-audit-controller venv and private captured
OEM binaries. Initial direct Node commands omitted fixture arguments; corrected
runs above passed. Java bundle reproducible and matches prior1a429e6d hash.

Legacy overlay checker still has5 preexisting failures, including real missing
physical-input authorization semantics and movedtheme. Not waived/removed.
Corrected only falsepositive zero-prefix match in0.25f with4 regressiontests.
Review docs/UPSTREAM_V9_SYNC_2026-10-24.md. Audited immutable source build through
Mini only; receipt/job/APK validation to follow. No car access or deployment.
Do NOT reconnect/stage/restart/inject/install merely because the car is online.
Owner deferred installation until a fresh coordinated parked session.
Before that deployment reconcile overlay contract discrepancy. Independent map
and firstD3frame remain unproven. Historical notes below are superseded.

## Cold passthrough controller prepared — no vehicle run yet

Added `scripts/carplay-native-analysis/cold_passthrough_controller.py` and four
tests. It stages verified inputs over Telnet, validates the exact mounted/staged
cold-gate patch, refuses visual CP/AA tasks, terminates only the idle OEM host,
specializes the launcher for the fresh PID and requires `armed` then
`installed-pinned`. Property/nonce cleanup runs on every exit; failed-pinned is
never killed/retried automatically. No AltScreen, Surface, decoder, D3, SystemUI,
resolution or handoff action exists in this controller.

Authorized Mini job for source `6d7254627a97c9843c182709e5360976ccba3c3b`
was already successful. Its exact ARM64 bridge was copied read-only from the job
work directory into the coordinator artifact store; SHA-256
`015beb71138ce812fb25f3c2fd9afaa304a064e7859b534154c6c9981a2f0eac`, expected
bootstrap/data/display exports present. This file is not tracked or published.

Validation: four controller tests passed; complete Python suite in a fresh isolated
venv passed 24 with one optional converter skip; all 26 cold-interceptor Node models
passed; `git diff --check` passed. Car read-only preflight timed out because Tailscale
was offline, so no device state changed and OEM passthrough remains unvalidated.

Next: commit/push this source, then with the head unit online run `--stage-only` and
the explicit cold passthrough. Validate principal CarPlay D0 startup/disconnect/
reconnect before implementing endpoint delivery and the independent D3 Surface.

## 74130 — recuperação restrita ao mapa AA do cluster

Durante uma viagem na 74129, o usuário observou o mapa limpo do Android Auto congelado
somente no cluster. A tela principal do AA, o HUD nativo do para-brisa e o TBT sobre o tema
Minimalist continuaram atualizando. Coleta read-only confirmou os processos vivos, a Activity
principal em D0 apresentando frames e a Presentation de D3 montada. Isso isola a ocorrência no
canal de vídeo CLUSTER/TextureView; não prova qual guarda interna encerrou a recuperação.

Commit de runtime `7a588eed7bbb2e19aa2454844c7814d3eabcc9d1` corrige três falhas objetivas:
o orçamento deixa de ser vitalício e rearma após 60 s de frames saudáveis; recuperação em voo
expira em 15 s e faz uma segunda reconciliação limitada; ao sair de LIVE, o quadro antigo some
sem desmontar o consumidor. Persistência agora registra estados, aceite, pedido/ACK de release,
timeout e rearme. O ciclo continua restrito ao output CLUSTER e não reinicia AA, HUD ou TBT.

Debug passou no Mac Mini em 2m11s/49 tarefas. Release passou em 4m44s/83 tarefas com unit tests,
R8 e lint vital. Versão `74130` / `1.0.0.74.130-preview`, APK SHA-256
`9a9a91f9526ff383c53c1dda7f3362643f28d92acc57e820e90615762b9b7237`, 76.072.923 bytes,
certificado de produção `5efec0f94d84d90e769635a81d51e2f25953d5d5b3cea950a115705d3b5e83e0`, igual à 74129
e à identidade fixada desde 74117. Release pública e `app-latest/app-preview.json` foram
publicados; ambos foram baixados e conferidos. Próximo passo é instalar manualmente a 74130 e
repetir uma navegação AA após sono longo. Se houver nova ocorrência, recuperar o logger
persistente antes de alternar a projeção.

## 74129 — teste combinado de um botão publicado

Release concluída a partir do commit imutável `13fb570e6dc29d295fa9acd53f2bd0ab2e7d4840`.
Debug Mac Mini passou em 2m14s/49 tarefas; Release passou em 4m50s/83 tarefas com
unit tests, R8 e lint vital. Versão `74129` / `1.0.0.74.129-preview`, APK SHA-256
`635a3b1b3ac55fe0c7a4a97ea61e863ebbaaf4861ba06e2049b91de3766ba932`, 76.072.927 bytes,
certificado de produção `5efec0f94d84d90e769635a81d51e2f25953d5d5b3cea950a115705d3b5e83e0`.
Release pública e manifesto OTA fixo foram publicados; download CDN com cache-buster foi
baixado e conferido byte a byte pelo hash. O usuário fará a instalação manual mais tarde.

Recursos agora oferece `Iniciar teste CarPlay`; um toque inicia captura Binder privada,
HUD textual experimental e logger correlacionado do cluster por cinco minutos. Durante a
sessão o botão vira `Encerrar teste`. Timeout, parada manual e falha passam pela mesma limpeza,
liberando somente sua lease process-local do logger. O UUID aparece nos delimitadores do cluster.

Arquivos alterados: CarPlayCaptureScreen.kt, CarPlayNavigationCapture.kt,
CarPlayExperimentalHud.kt, CarPlayHudPolicy.kt, CarPlayHudPolicyTest.kt,
ClusterPersistentEventLogger.kt, ClusterPersistentEventLoggerTest.kt,
FeaturesHubScreen.kt e docs/architecture/carplay-combined-five-minute-test.md.

Risco restante: isto captura o estado real do cluster e testa o HUD no mesmo intervalo, mas
não ativa nem finge a Surface de vídeo secundária. O bridge nativo segue excluído da release e
o host de Surface segue Debug-only/sem caller. Não chamar ausência de mapa de regressão da UI.
Próximo passo: instalar manualmente a 74129, tocar uma vez em Recursos > Teste CarPlay,
conectar CarPlay, percorrer até cinco minutos e encerrar no mesmo botão. Depois recuperar os
JSONL privados e o log do cluster delimitado pelo UUID. Não rodar Gradle na VPS.

## Real Android preflight + isolated ARM64 smoke PASSED — 2026-10-23

See docs/architecture/carplay-android-validation-2026-10-23.md. Car user says off,
charging, not inside. Fresh telemetry before/after P/0/engine0, age1s. No power,
charging, OEM restart or APK-install command. Do not turn the car off on our behalf:
we did not start it. Resident CarPlay service is not proof a phone is connected.

Android9/API28/ARM64, installed74127, OEM PID6495/app6170. Existing Frida17.5.2.
Real bounded /proc/PID/mem reads verified all 3 complete RX segments +13 bodies
against v3; same process start throughout. No Frida injection into OEM. Cold
installer rightly requires an earlier startup window, unavailable in loaded process.

Audited 9ceda01b Mini job haval-74126-work-9ceda01bac59c0b9-20261023T124407Z-5277
passed in2m14s/47 tasks, scanner1063. JVM837 total/0 failures/errors/1 radar seed skip.
Native ELF5477688B SHA e7c12e3b520a704aa3dc81ae9cc2e35965896b1d7c9890407b690af80db66223.
Debug APK unchanged byte-for-byte 8fd85d...; native remains excluded. Internal only.

Source32a030d8 adds guarded Android smoke JS. Ran actual new ELF in disposable
sleep PID1874 only: ABI1, invalid/missing-OEM bootstrap rejection, existing-module
observer, real ARM64 PC-relative literal replacement/original trampoline/revert all
passed. No active native bootstrap/OEM module in probe. Child exited naturally;
temporary files removed. OEM start/version unchanged and no experimental mapping.

Transport lesson: this Telnet retains IUCLC, corrupting Base64 even after stty
attempts. Lowercasing local Base64 reproduced exact wrong hashes. Gzip/lowercase
hex over noninteractive awk/xxd receiver passed size/SHA. Failed copies removed.
HTTP temporary port timed out, ADB unauthorized; no security/key/firewall changes.
Private receipts test-artifacts/carplay-android-preflight/20261023T123756Z, build
artifacts/carplay-android-9ceda01b. Local reusable driver /tmp/run-isolated-android-hex.py.

Latest user asks next step and authorizes a new version if useful for CarPlay.
No release yet: no app activation caller, packaging excluded/Debug-only consumers.
Next real gate is controlled cold OEM passthrough, then authenticated app/Surface/
exclusive cluster and secondary-video integration. Do not promise clean-map APK
from successful isolated smoke. Future useful combined release: same .117 key,
next free version, no automatic car power/install while user absent/charging.

## Cold initial interception and loaded-image attestation — source only

Added cold_oem_interceptor.js, cold_profile.py and initial_entry_bootstrap.{h,cpp}.
See native/COLD_INTERCEPTION.md for implementation/trust boundaries and seven
private REA initializer Evidence IDs. Default inert; explicit expected PID and
com.ts.carplay cmdline required. All OEM modules must be absent before observer
registration; existing/warm/raced modules are refused. The last new onAdded event
attests whole files, build notes, full RX segments and thirteen function bodies,
pins the three OEM modules and bridge with native RTLD_NOLOAD, reattests, then
uses replaceFast to obtain nine originals and creates/pins the passthrough bridge.

Manifest v3 canonical digest 31b878ba35c1a7fec07d7e854264837ef3702962a1e059fa5d020afa0d7c4d0f.
Earlier v1/v2 manifests unchanged. Bridge ELF executable bytes also checked against
trusted build file/hash; original CF helpers checked against pinned dlsym symbols.
Successful script/native ownership remains pinned. Rollback verifies pristine code
before releasing preparation; uncertain publication/rollback keeps failed-pinned.
No successful uninstall, warm replacement, force-stop/restart or car command.

Final checks: 26 Node Frida-model cases, 15 native portable modes with ASan/UBSan
and TSan (30 runs), Python 17 total/16 pass/1 converter skip. Binaries:
/tmp/carplay-cold-final-{asan,tsan}. Native success on actual Android/ARM64 and
Frida trampoline relocation/module-observer timing remain untested. Captured stack
initializers traced through containers and CarPlayMsg mutex/cond setup; bounded
static evidence, not live startup proof. No Android build/version/signing/OTA.

Next is authorized Mini compilation/bridge ELF review when requested, then a
controlled early cold-device passthrough test. Still need secure app/UID/token/
socket provisioning, real disconnect/teardown source mapping and AA/safety feeds.
Native library remains excluded and no production entry activates this script.

## OEM C entry bridge, live capture and Unix permit transport — source only

Added live_session_capture, hook_permit, oem_entry_bridge, unix_hook_endpoint and
native/OEM_ENTRY_BINDING.md. Nine noexcept C entries now feed CoordinatedDispatch;
its observation hooks retain UUID before original Start, capture only successful
principal Start nested in observed same-thread StartSession, and invalidate on
stop/finalize including a pending Start. Session replacement/old return races use
separate nonwrapping session epoch/capture revisions. Explicit teardown entry is
admitted through the same gate. No adoption of an old unobserved stream/log pointer.

HookPermit checks exact OS UID, 32-byte token, request ID, deadline and capture
revision, single-use under mutex. The authorized PreparedHooks wrapper rechecks
the authorized generation and deadline through publication, not just initial auth.
UnixHookEndpoint owns a duplicated connected local packet FD, validates kernel
SCM_CREDENTIALS against SO_PEERCRED, rejects extra/oversized payloads/rights and
closes received FD copies. No listener or Android client/socket provisioner exists.

Offline entry_profile.py verifies nine actual target offsets plus four CoreUtils
APIs on the exact captured ARM64 files. Canonical digest 2cd70fbc84b06ef7b69379f83f8629e0baea55a93704cfc852162dbea7c33940.
Original seven-function observer digest remains unchanged. REA retained CFRetain
and CFRelease wrappers verified; Evidence IDs are in OEM_ENTRY_BINDING.md.

Final portable validation: 14 modes passed ASan/UBSan and TSan (28 executions);
Python 16 tests, 15 passed/1 preexisting converter skip. Source uses fake OEM/CF
APIs/module owners but real Linux socket credentials in unix-peer. No Android
build, new version, signing, OTA, car access or production activation. Binary paths
/tmp/carplay-oem-complete-{asan,tsan}. Prior Mini receipt covers older source only.

Still missing: actual initial inline interceptor, attestation of loaded OEM module
bytes/trampolines, trusted UID/signature/token/socket bootstrap, Android app client,
real disconnect/teardown source mapping and proof all old calls retired. Native
packaging remains excluded. Do not claim this source has installed hooks in OEM.

## Concrete dispatch admission/publication backend — source only

Added coordinated_dispatch.{h,cpp} and COORDINATED_DISPATCH.md. Shared entry count
covers the seven video entries plus session/getter routed through this object;
tryFreeze rejects active calls instead of waiting/draining unknown OEM threads.
New arrivals wait while frozen. Complete table changes once under the gate;
scoped thaw restores admission on cancellation/exceptions and commit. Ordinary
nested callbacks supported; freeze-owner reentry rejected instead of self-deadlock.
DispatchPreparedHooks plugs this real dispatch logic into HookInstaller and pins
native ownership. No original Initialize during synthetic warm installation.

Added dispatch and dispatch-install modes. All eleven modes passed final g++
C++17/Wall/Wextra/Werror with ASan/UBSan and TSan (22 final executions). No reports.
See README command; binaries /tmp/carplay-dispatch-final-{asan,tsan}. Portable
host tests only. No Android build/version/signing/OTA/car commands.

Important: no actual OEM initial-entry interceptor, authenticated Binder bootstrap,
loaded-module attestation or real live capture provider exists. Gate cannot drain
calls predating interception or cover teardown events outside it. Full platform
backend remains incomplete. Source native CMake updated; Mini not rerun for this
source. Keep packaging exclusion/default off and validate overhead on hardware.

## Hook installation coordinator implemented — source only

Added native/hook_installation.{h,cpp} and HOOK_INSTALLATION.md. Default off,
no preparation backend/call site/export/JNI activation. Explicit trusted prepare
capability must authenticate and attest live targets; its transaction must drain
all OEM ingress and freeze principal epoch, then publish all hooks atomically.
Coordinator captures/validates/adopts principal without Initialize, checks epoch
again, pins module/UUID ownership in adapter before process registration, then
publishes under the quiescent transaction. A competing process owner rejects.
Publication failure consumes the process slot, closes secondary and pins resources;
no unload/reset/retry. Backend must restore all originals before returning false.

Portable fake-backend tests added to oem_runtime_adapter_test: install,
install-fail, install-contested, plus existing six modes. These are not a real
platform hook engine/authentication/vehicle proof. Native CMake includes source;
no Android build or new version/OTA. Real loaded-module authentication, hook
backend and app/AA/safety feeds remain implementation gates before deployment.
Validation: g++ C++17 -Wall -Wextra -Werror, all nine process modes passed both
ASan/UBSan and TSan on final source. Commands are in native-analysis README;
outputs /tmp/carplay-hook-final-{asan,tsan}. No sanitizer reports.

## Static OEM getter caller contract traced — 2026-10-23

See docs/architecture/carplay-getter-ownership.md for exact hashes, ELF/Ghidra
coordinates and six retained REA Evidence IDs. New read-only REA xrefs/function
queries traced getter -> stack displays delegate -> platform delegate -> server
info dictionary. Getter-owned replacement/release-once is supported for the exact
captured artifacts. Outer delegate adds CFRetain; do not duplicate or compensate
it in the getter hook. Entire OEM lifetime/refcount balance remains unproven.
No runtime source change/build/OTA/car operation. Existing Mini validation remains
the tested baseline. Next: authenticated quiescent installation with attested
live modules/principal identity, then real exclusive display ownership feeds.

## Combined Mini validation PASSED — source 1f1a1f7d

Private immutable source 1f1a1f7d9d6bb063377da7a170da7ac55ae5f51e pushed to
release/impulse-74125. Audited control digest
2a5246d117daef016b4bf08d06883b7b0f80de7cdceeb4f58491a654b5f55819.
Job haval-74126-work-1f1a1f7d9d6bb063-20261023T101355Z-5837 succeeded in 2m19s,
47 tasks including Java/Kotlin, ARM64 JNI/CMake/link, testDebugUnitTest and Debug.
XML totals: 93 suites, 837 tests, 0 failures, 0 errors, 1 skipped (RADAR_SEED_OUT
unset for RadarSeedGenerator.generate). Seven experimental Debug JUnit methods
actually executed and passed: policy 3, retirement 4. AA telemetry 12, roundabout
tracker 6 and radar engine 19 also passed. This is not GPU/Binder/vehicle testing.

Fetched SHA256SUMS verified. APK 148581473 bytes, SHA256
8fd85d22552d39a757aa936d3063b500994e378e5d03b4be5633e4e4f825a125.
Four ABIs retained, bridge/shared C++ runtime absent; four experimental classes
present in Debug DEX. Manifest unchanged (a2565b90f5bb8bda888b424c18759c3a73a2e9db596ac84f65a24cdce1360e30).
Actual linked AArch64 ELF SHA ee71ae6f66b23c6dc69c310724cc2efefee8da2f540ad0a54b6b5d9a06c0ddc3;
both JNI exports and all runtime C entries verified on Mini. Native .so excluded.

Private receipt/artifact: coordinator artifacts/carplay-combined-1f1a1f7d/VALIDACAO.md.
Internal Debug only, NOT production-signed, do not install over vehicle release.
No version bump, OTA, production signing, car commands or local Android builds.
Next gates remain real getter ownership/module/live-principal proof, authenticated
quiescent OEM loader, actual app/AA/safety provider and parked hardware negotiation.

## Combined Mac Mini validation preparation (historical, completed above)

User approved proceeding with compilation/JNI and unit validation, without version
change or OTA. Preparing an audited immutable private commit containing the Netseek
guarded port and experimental CarPlay source. assembleDebug now depends on
testDebugUnitTest so the existing authorized Debug queue runs the JVM suite,
including seven previously unexecuted src/testDebug methods. No release signing
or install is requested. Native library stays excluded and no app entry enables it.

## OEM C adapter/getter and explicit warm adoption implemented, no build

Added oem_runtime_adapter.{h,cpp,test.cpp}, noexcept C callbacks/session/getter/close
and diagnostic entry points. C++ faults retire secondary only; not a native signal
or bad-pointer recovery mechanism. Enabled getter requires owned original-return
contract and nonthrowing release. Successful replacement releases original once;
failure preserves original pointer/status. Null/error original results pass through.

Getter-specific private path permits repeated/concurrent immutable advertisements
on one generation without new decoder. Ordinary advertisement API stays single-use.
Commit is the ownership linearization point: a pre-close committed response can
return after close; secondary remains revoked. No promise of withdrawing that array.
One atomic registration reservation covers legacy ingress and runtime adapter,
preventing stacking/replacement. Adapters/modules stay pinned for process lifetime.

Found warm-start requirement: host requires CarPlay already on D0, so enabling a
bridge without the existing principal record would reject that stream's frames.
Added explicit adoptPrincipal through core/ingress/runtime/C API. It validates known
principal type+UUID, binds an existing stream and NEVER invokes OEM Initialize.
Actual loader must prove live principal/epoch, retain UUID and quiesce callbacks
before hook switch; no first-stream guesses, stale pointers or automatic adoption.

Six adapter process modes passed ASan/UBSan and TSan: off/enabled, legacy-first,
registration race, warm adoption and close-getter. Includes concurrent repeated
queries, exception containment, release accounting, original error/status preservation
and primary continuity. Prior ingress/session/runtime regressions recompiled/passed.
No actual OEM getter, Surface/codec/phone or Android execution; all fixtures synthetic.

Source C adapter is not a loader: no hook installation/injection, live attestation,
app entry or enabled Android bootstrap. No build/version/commit/push/signing/OTA/car.
Seven Debug JUnit tests remain unexecuted; pending combined Mini validation and
parked capture/ownership/lifecycle/negotiation tests. Native library stays excluded.

## Native runtime integration implemented and host-tested, no build/version

Added secondary_runtime.{h,cpp,test.cpp}: ties ingress, advertisement and decoder
factory to one exclusive session generation, default-off exact OEM passthrough.
Enabled runtime validates matching bridge/display identities, readiness, APIs and
owned module/UUID lifetime token (not binary attestation). Secondary session/factory
creation requires committed advertisement. Geometry wrapper rejects a different
video size. Close revokes captured generation only; old runtime cannot stop a new
generation or principal. SecondarySession.advertised/bindRuntime support the gate.

Android runtimeForSurface now checks actual native window dimensions, consumes
the explicit clock-backed factory, retains session/generation and constructs the
runtime; failure revokes captured generation. Adapter/NDK not compiled this batch.
No C/JNI enabled bootstrap or OEM hook installs it; existing C bootstrap is still
passthrough-only. Future loader must bind exception-contained C trampolines,
verified originals and retained CFL/module lifetimes, with quiescent teardown.

Six portable integration scenarios passed ASan/UBSan (20 repeated runs) and TSan:
default passthrough; ad before secondary create/configure/NAL conversion/frame;
principal unaffected by close; duplicate/mismatched runtime; stale-generation
close; geometry mismatch; primary delivery during blocked secondary submit/close.
Callbacks/arrays/decoder are synthetic, NOT actual OEM, Surface or decoded video.
Session regression recompiled and passed with current generation binding code.

Still no new Java/Kotlin/Android build, commit/push/version/signing/OTA/car action.
Seven Debug JUnit methods remain unexecuted. Worktree includes Netseek fix and all
experimental source. Next gates: authenticated actual loader/getter ownership,
authoritative display/AA/safety provider and app entry, clock/physical measurements,
combined Mini validation, then parked hardware negotiation/lifecycle tests.

## Experimental cluster host connected to consumer in source, no build

Added Debug-only CarPlaySecondaryClusterHost and CarPlayClusterHostPolicy, plus
three src/testDebug policy tests (not compiled/executed). Host owns only its child
in an explicit empty FrameLayout on D3. It creates no Presentation or app entry
point and changes no production layout, manifest, resolution or native handoff.

Requires fresh <=1000ms elapsedRealtime snapshot affirming opt-in, exclusive slot,
known AA inactivity, native CarPlay on D0, safety overlays/other apps clear. Direct
read-only checks also deny AA session/request/Surface or non-D0 CarPlay state.
Clock includes deep sleep so cached authorizations expire over vehicle sleep.
Provider must be fast/nonblocking and authoritative, not initial STOPPED defaults.
Checks on start, pre-draw, grant ACK, onInputsChanged and active-only 250ms poll.

Close detaches only its own consumer and unsubscribes callbacks; onHidden precedes
onRetired, which waits for GPU queue retirement. Consumer.isRetired handles start
failure before listener registration. Quarantine may retain view/context until
recovery; single-consumer gate bounds it. No automatic resume or AA mutations.
This is not a global atomic display arbiter: real owner/safety/AA event integration
still required, as are authenticated OEM bootstrap, clock and real negotiation.

Native session ASan/UBSan/TSan and advertisement/lease regressions passed again;
these do not validate new Java. No Java/Kotlin/Android build, version, commit/push,
signing, OTA or car command. All source remains in /tmp/haval-74126-work, including
the Netseek patch. Combined Mini compilation/unit tests and parked testing pending.

## Fresh display-3 consumer implemented in source, no build

Added internalDebug Java CarPlaySecondarySurfaceConsumer + CarPlayConsumerRetirement
and four src/testDebug JUnit methods. View starts hidden; explicit start requires
main thread, attached hardware-accelerated display 3, authenticated endpoint/token
and generation, and no existing texture. External SurfaceTextures are rejected.
It creates Surface from its own new TextureView callback, never the main output.
No call site, manifest entry, Presentation or display-policy change added.

Serial worker handles grant/revoke. onReady is grant acknowledgement only, not
video/maps. Size change closes the one-shot consumer. Framework texture destruction
returns application release ownership, retained until revoke ACK/peer death and
detachment. Unconfirmed revoke quarantines one queue and blocks new consumers;
resource releases execute outside the state monitor with a single drain owner.
explicit retry/peer death can finish. Host must close AND detach/remove the view.
Hung Binder can hold that worker/gate; GPU/codec teardown requires parked testing.

New Java/JUnit NOT compiled or executed per source-only/no-version instruction.
Native session ASan/UBSan + TSan, advertisement and lease host regressions rerun
successfully; these do not test new Android code. No Gradle/NDK build, commit/push,
version, signing, OTA, installation or vehicle command. Netseek port preserved.
Remaining: real host/AA visibility ownership, authenticated OEM loader/bootstrap,
clock validation, linking onReady to coordinated negotiation, actual iPhone/video
acceptance, and combined Mini validation. Library stays excluded; no working map claim.

## Generation coordinator implemented, no build/version

Added secondary_session.{h,cpp,test.cpp}: explicit default-off session, exclusive
lease binding, monotonic generation, one successful publication, and serialized
publish/revoke. Final owned-array handoff holds session and lease guards, including
against direct decoder retirement. Preparation remains outside the session lock;
stale/closed preparations cannot publish. Duplicate close waits for resource stop.
Publisher must be noexcept, prompt, non-reentrant and only transfer array ownership.
Factories/backends cannot reenter the coordinator under lease locks. Callers must
pin coordinator/config/borrowed array/UUID/module lifetimes until they finish.

Surface registry now retains session/generation after explicit factory creation;
JNI revoke removes the registry entry then closes the session. surfaceRouteReady
means active before/after publication, while session.ready means not yet advertised.
New CMake source and Android changes remain uncompiled per user's no-build request.
Host ASan/UBSan and TSan session tests passed, including blocked prepare/publication,
direct revoke, stale generation/rearm, duplicate close, backend failure, concurrent
single publication and another session progressing. No actual OEM publish tested.

At that earlier stage no loader/consumer/bootstrap/phone negotiation or map rendering
was added; the newer consumer source is described above. Close does
not withdraw an advertisement already handed off; callback quiescence still needed
before stream-address reuse/unload. Netseek port remains in working tree for later
combined version. No commit/push, APK/version, signing, OTA or car operation.

## Netseek imported and CarPlay continued — no version/build requested

User authorized importing 7c4f9fc6 and continuing CarPlay, explicitly postponing
a new version until a single combined release. Functional upstream port applied
manually to HudOverlayController and AndroidAutoNavigationTelemetry, preserving
our RoundaboutTracker/radar guards. Retention requires zero/zero EXIT, same
direction, complete prior pair. Four new Kotlin test methods cover road rename,
code 8, ENTER/direction change, partial/malformed data and reset/route boundaries.
Kotlin/JVM tests NOT executed; no Android/Gradle/NDK build submitted or version bump.

CarPlay: new secondary_advertisement.{h,cpp} prepares an owned copy of the display
array and appends the captured AltScreen API only with explicit geometry/identity
and route readiness. Default-off returns untouched borrowed original. RAII/move
ownership and rollback covered with fake arrays under ASan/UBSan. No runtime hook.
Added DecoderLease.active and surfaceRouteReady(handle); lease host ASan/UBSan
and TSan passed; existing bridge/ingress host and observer Node mocks passed.
New Android sources/native additions require future authorized Mini validation.

Two readiness checks alone are not atomic with revoke; the source coordinator
above now guards commit/generation/retirement. Independent consumer, authenticated
OEM loader/bootstrap, clock validation and actual iPhone negotiation remain gates.
Changes currently in the working tree /tmp/haval-74126-work; no commit/push or
build performed for this batch. No OTA, signing, installation or car command.

## Independent Surface transport compiled on Mac Mini

Added Debug/leanDebug-only CarPlaySurfaceEndpoint Binder class (no manifest,
registration, call sites or implicit library load), exact UID/32-byte session
token, single generation/grant, remote owner death and explicit revoke. Native
bounded handle registry imports its own ANativeWindow reference; a one-shot
surfaceDecoderFactory requires explicit clock conversion. Portable DecoderLease
serializes revoke/submission and retires only its own backend. CMake includes
both new native sources, still excludes .so from APK. Release Java unchanged.

Host lease ASan/UBSan and TSan passed; existing Python 14, observer Node mocks,
bridge/ingress host regressions passed. Actual Binder/Surface/JNI not exercised.
Source 7e707bccc120d0eab4319a1d02ea1cc2e1bbfbc5 pushed privately. Mac Mini job
haval-74126-work-7e707bccc120d0ea-20261023T083027Z-20507 passed Java compilation,
ARM64 CMake/link and assembleDebug in 1m55s (40 tasks). Native ELF64 AArch64 SHA
cf576150f93cb2f6d0ba088b2aa4cfa6bd95d574a97a926d6b44c12ea610841c;
both JNI Surface exports and surfaceDecoderFactory verified. Fetched checksums
passed; APK SHA bc136b0c1b375bc27a7d0462e9945dc18b01866542efa7ae1083f251ab7ec01f,
148548705 bytes. Debug class present in DEX; manifest unchanged from prior build,
four ABIs preserved, native bridge/shared C++ runtime absent. Internal Debug only,
not production signed or installable OTA; no JVM test suite in this job.
Receipt: artifacts/carplay-surface-7e707bc/VALIDACAO.md on coordinator.
New consumer/cluster Surface,
authenticated loader/bootstrap, clock validation and advertisement remain gates.
Surface provenance must prove independent BufferQueue; pointer inequality cannot.

Static REA confirmed captured AltScreen API passes type 111 to shared dictionary
builder (accepts 110/111), with DWARF argument widths. Evidence retained privately;
see architecture document. No iPhone acceptance proven, no advertisement enabled,
no car access, OTA or installation. Production remains unchanged.

## OEM ingress adapter and bounded observer validated on Mac Mini

Added native/oem_ingress.{h,cpp}, C ABI exception containment, pre-Initialize
thread-local identity, captured 32-bit CFL string API and one-shot process pin.
C bootstrap is passthrough only; no OEM hooks installed or APK inclusion enabled.
Original targets must be unmodified/trampolines and stay loaded; no unload API.
Added hash-pinned offline profile generator, inert explicit-start Frida observer
and Node mock tests. Hooks instrument code and need parked validation; no pixels
or raw UUIDs captured. Finalize event denotes entry, not resource-release proof.

Validation: Python 14/14 with private binaries and converter; Node syntax/mock
tests passed; ingress passthrough/enabled tests passed ASan/UBSan and TSan.
Source 8e2f20468bbee92bfacb7cc208c82bcae92c297c pushed privately. Mac Mini job
haval-74126-work-8e2f20468bbee92b-20261023T013650Z-32539 succeeded in 2m;
40 tasks executed, including configure/build/link ARM64 and assembleDebug.
Actual ELF64 AArch64 exports all 11 impulse_carplay C symbols, SHA256
807edb5c8e7ffedb3ecca6bf4976ac189a7c72312477ba0f7b65ffd89cd7c1de.
Fetched SHA256SUMS verified. APK excludes bridge/shared C++ runtime and keeps four
existing ABIs. APK byte-identical to previous internal validation artifact:
befc0fc48f44901f2dedf39fb85d267de6cbcccc22ea15a9b36082da96342fab,
148548705 bytes. Expected: all new native work remains excluded from packaging.
Not production signed; do not install. No JVM unit suite in this Debug job.
Private receipt: artifacts/carplay-oem-ingress-8e2f204/VALIDACAO.md on coordinator.
No local Android build, OTA, install or vehicle command. Production 127 unchanged.
Static REA decompilation confirms captured UpTicks uses monotonic nanoseconds;
frame path also supports synchronized NTP conversion. Runtime calibration pending.

Remaining gates: actual loader/interception, independent Surface IPC, second-video
advertisement/negotiation and parked lifecycle/priority tests. Do not claim clean
CarPlay map works. Current sources keep Android runtime and OEM packages untouched.

## Native bridge validation completed on Mac Mini

Built source 07567766ab6746a5fcc10ca2dfa64a06463e9915, pushed privately to
release/impulse-74125 after explicit authorization. Reviewed control digest
cc9c51fc77190f0f698437021ee3a7ba59b4c56536681efdbd087c958ceb8f15
allowlisted. Job haval-74126-work-07567766ab6746a5-20261023T011011Z-24713
succeeded: ARM64 CMake configure/build/link and assembleDebug, 2m9s. No new
Android JVM unit suite was run by this Debug job.

Fetched artifact and checksums verified; ZIP confirms bridge .so and shared C++
runtime absent, existing four ABIs retained. APK is internal Debug validation,
NOT production-signed OTA and must not be installed over the car release.
SHA256 befc0fc48f44901f2dedf39fb85d267de6cbcccc22ea15a9b36082da96342fab,
148548705 bytes. Private receipts at coordinator artifacts/carplay-native-bridge-0756776.

Host bridge also passed ThreadSanitizer in addition to ASan/UBSan. AVC parser
10,000 seeded cases; NAL converter 14 fixtures + 10,000 cases; Python 12 passed.
Runtime remains entirely unwired/excluded. No loader, Surface transfer, clock
calibration, secondary advertisement, user toggle or Android runtime test yet.
No OTA publication or vehicle operation; do not imply clean-map functionality.

Mac job native output also inspected directly (read-only): ELF64 AArch64 shared
object SHA256 839d58ce5a8e2759e7d2fbce19e47e1c1c7942103facd63fb193cfa1cd54e174.
This confirms an actual linked native binary, intentionally excluded from APK.

## Experimental native bridge implementation and authorized validation

User authorized commit/push to private repository and Mac Mini compilation,
explicitly without OTA publication/vehicle installation for this stage.

New VideoBridge core defaults to OEM passthrough; enabled mode requires identity
before Initialize, independent secondary factory, bounded copies and no OEM
fallback for retired secondary streams. Includes AVC configuration parser and
AndroidSecondaryDecoder (own codec/window/worker, explicit tick converter).
Host ASan/UBSan bridge fixtures and AVC parser tests passed; backend requires Mac
Mini ARM64 compilation. Android build config pins installed NDK27.1/CMake3.22.1,
builds only this native ARM64 target with static C++ runtime and excludes its .so
from APK packaging. No runtime loader/JNI/IPC/advertisement or UI added.

Remaining integration gates are explicit in README/architecture: pre-creation
OEM interception, independent Surface transfer, clock calibration, ABI-boundary
exception handling and callback quiescence on pointer reuse/destruction. Host
tests use synthetic decoder/factory; they do not prove AMediaCodec behavior.
Do not install a build or remove the native packaging exclusion as a shortcut.

## Native component implemented; initialization-order gate identified

Added native/packet_conversion.{h,cpp}, observed_video_abi.h, host CLI and C++
fixtures under scripts/carplay-native-analysis. No Android linkage or hook.
ASan/UBSan: 14 fixtures + 10,000 seeded malformed-input cases passed. Actual
C++ conversion of a ten-frame H.264 fixture preserved decoded hashes. Twelve
Python tests passed with CARPLAY_NATIVE_DIR and CARPLAY_PACKET_CONVERTER supplied.

Ghidra 12.1.4 now installed privately at /root/.local/share/haval-analysis, official
archive checksum verified; existing JDK 21 used with command-local environment.
No persistent REA/global Java changes. REA CLI full Evidence/snapshots privately
beside native capture; corrected Ghidra base is 0x100000, not ELF zero base.
Stack DWARF confirms callback ABI and 96-byte ScreenStreamPrivate. Header is an
observed layout, not permission to cast/hook arbitrary builds.

Critical next design constraint: StartSession calls Create/Initialize BEFORE
SetDelegateContext/Start(UUID). A seven-slot hook that classifies only at Start
would already have touched the singleton decoder. Need identity above creation,
verified lifecycle/reentrancy, then isolated AMediaCodec receiver and reversible
startup integration before secondary-display negotiation. No APK/OTA or car access.

## Continued native investigation and real host decoder experiment

Completed a further offline pass rather than requesting another continuation.
CoreUtils ScreenStreamCreate explicitly dlopens libcarplay_proxy_ts.so and dlsyms
ScreenStream callbacks. AirPlay maintains per-string stream contexts; the string
and integer propagate through StartSession/Start to the stack, whose observed Start
body discards their meaning and retains the shared platform context. Numeric type
semantics and replacement/namespace safety remain unproven. On the inspected
ProcessFrame branch, completion/context are null; do not generalize to every caller.

audit.py now preserves adjacent printable ADRP/ADD literals; added an exact-library
loader regression and test_dual_decoder.py. Eleven tests passed (5 portable,
5 captured-artifact, 1 real FFmpeg H.264 decoder isolation experiment). Secondary
stop/restart with changed dimensions did not stop the principal Linux process.
This is NOT OEM/Android decoder validation or map-clean support. No Android build,
APK, commit/push or car command. Private lifecycle/frame/CoreUtils disassembly and
loader-audit JSON are beside the native capture on coordinator.

Remaining engineering gate: real native receiver/loader integration preserving
the principal OEM video, and verified advertisement/negotiation. Host decoding is
not a reason to ship a flag-only APK. See the architecture report for exact limits.

## Autonomous clean-map investigation follow-up

User requested continuing useful work without repeated follow-up commands. No
vehicle operations are needed for the current offline stage. Captured native
libraries are private on coordinator in test-artifacts/carplay-apks/20261022-205614-telnet;
car was shut down with fresh P/0 km/h telemetry after collection.

Added scripts/carplay-native-analysis/{audit.py,test_audit.py,requirements.txt,README.md}
and docs/architecture/carplay-secondary-video-investigation.md. Read-only hash-pinned
AArch64 audit validates PLT→GOT and resolves the seven gVideoCallback relocations.
Nine tests passed, including four using exact captured binaries; git diff --check
passed. No Android build, source commit/push, OTA or runtime modifications.

New finding: proxy CarPlayVideoInit stores a callback table; ScreenStream wrappers
forward to seven stack callbacks. Candidate integration boundary only: indirect
linker resolution, ABI, lifetimes, completion and stream identity remain gates.
Existing global media codec/window/platform context prevents assuming a flag-only
second stream. Next: ABI/ownership analysis, then actual offline dual-decoder proof
and reversible native integration design. No generic synthetic policy test can
prove actual independent video or clean-map support from the iPhone.

## Current task

Offline APK analysis completed after the 74127 drive; no new APK built. Private technical
report and 61 REA/JADX Evidence records are on coordinator under test-artifacts/carplay-apks/
analysis-20261022. NavigationProxy confirms raw 1 left, 2 right, 4 driving-side-dependent
U-turn, 12 destination flag, 47 sharp-left. Raw 28..46 encode roundabout exit raw-27;
compact image table has 35 entries with index raw-19 for 47..53. Four central methods
match the located stock app reference; nine selected glyphs have identical decoded pixels.
Installed APKs match the fork's bundled carplay_patches assets. Original service binary
03cc69d1... not found; don't claim a full original-service diff or factory authenticity.
Time units remain unconfirmed. Cache is composed from partial updates; stale text/angles
can survive state changes. SourceName/description upstream are dropped before the public
11-field Binder, so do not extend the Parcel reads. METER/HUD RemoteViews path exists
statically but no secondary video/map or active cluster integration is proven. Next proposed
release would add only verified HUD glyphs, with unknowns blank and no ETA, preserving AA.

## Previous delivery status

Current follow-up: user requested experimental CarPlay guidance. Built source
adds CarPlayHudPolicy, CarPlayExperimentalHud and tests, routes only the two AA native-HUD
calls through a priority selector, and adds a session-only switch in CarPlayCaptureScreen.
Capture lifecycle supplies generation-scoped inputs. This phase is native HUD text only;
no arrows/codes/ETA are inferred, no theme/bridge/telemetry or AA map change. Full design,
cleanup limits and test procedure: docs/architecture/carplay-experimental-hud.md.
Source diff validation and full Mac Mini unit/release/R8/lint vital validation passed.
User approved commit/push and signed 74127 generation, without automatic installation.
Audit the immutable commit and use the Mac Mini release queue; verify tests, production
certificate and downloaded OTA before reporting readiness. No live validation claimed.

IMPORTANT scope clarification from TelasScreen: existing native HUD targets physical
display 4096 (windshield), not cluster display 3. Current implementation does NOT add
guidance to the cluster. User was informed and explicitly chose to receive 74127 for
the windshield-HUD test; publication may proceed after artifact validation. Cluster
integration is deferred separately. Unit results: 826 tests, zero failures/errors, one skipped; all 14
new policy tests passed. Build source: 3fc8ce4f203655f7e0fb0128199793a6aed6b558;
Mac Mini job haval-74126-work-3fc8ce4f203655f7-20261022T223038Z-14173.

74127 published; downloaded APK and fixed OTA manifest independently verified.
APK SHA-256 ccb606475373170680327dc96f93088955630afb0eb1f4229ef20ff1ea8bf0e3,
76072475 bytes; certificate matches pinned 74117 identity. User explicitly authorized
remote start, parked installation/version verification and shutdown afterwards.
User later took over manual installation. Coordinator automation was terminated at
download_started BEFORE any package install command. Do not claim 74127 installed.
First start failed at Telnet and shutdown was confirmed after an off retry; second
engine-on did not produce a started state and ended with fresh engine_state 0. Final
download-only attempt used the already-online head unit in P/0 km/h with engine_state 0.
Do not send further vehicle commands; user resumed control and is going to the car.
Receipt/details: coordinator artifacts/ota-74127/install-receipt.json and
manual-install-status.txt. Feature remains off by default. OTA 74127 is ready for manual
installation while parked in P. No navigation/visual test of 74127 has been performed.

Latest 74126 vehicle tests: Waze-only 6 inactive callbacks; mixed Waze/Maps 31 callbacks
with 14 state-1 (source app unidentified); Maps-only 109 with 98 state-1 and two state-2
arrival payloads that retained populated road/maneuver fields. No errors/drops; all three
manually stopped. Private raw source: coordinator test-artifacts/carplay-navigation/
20261022-126-three-tests/capture-0.jsonl (479 cumulative records, 212 new).
SHA-256 31bc64b6ed2a086ce2a7a50c0a50698089c50c6629f20e8696542d5c67db922a.

## Previous 74126 task

User authorized commit/push and signed OTA 74126 based on private 74125 commit
`0fcb11d03671eb89f3689bb55386bb1ea9963386`. Compared with 74124: two commits add the HEV
long-press overlay crash fix and readability UI changes; retain all 24 changed files.
Only CarPlay diagnostic screen/collector, a pure summary classifier and tests are modified.
No map-clean activation, AA, OEM APK, display/Surface/focus or bridge change is planned.
Added exclusive diagnostic payload counts, session duration and route start/end markers.
Built immutable source `68acf612a2dbcf9d744aaf8c7305eed4435b25a3` in Mac Mini job
`haval-74126-work-68acf612a2dbcf9d-20261022T215909Z-9946`: release/R8/lint vital passed
in 4m58s; 90 JUnit reports, 812 tests, zero failures/errors, one skipped (11 new summary tests passed).
Subsequent documentation changes do not alter this built source.

OTA 74126 published and independently downloaded/verified; fixed app-latest manifest
verified byte-for-byte. APK size 76056095; SHA-256
`4d2ed8b0ebe3a744f588c8e7f24565a4bee05f0e9bce732e462240151de51abc`.
Production certificate matches 74117:
`5efec0f94d84d90e769635a81d51e2f25953d5d5b3cea950a115705d3b5e83e0`.
Release: https://github.com/rafaelcs28/haval-app-tool-multimidia/releases/tag/1.0.0.74.126-preview.
Coordinator artifacts: /root/projects/haval-impulse/artifacts/release-74126-68acf612
and artifacts/ota-74126. No 74126 install or road validation claimed.
Combined private report for download: /mnt/data/Relatorio-CarPlay-Haval-Waze-AppleMaps-2026-10-22.md.
The collected cumulative JSONL contains 267 records (63 Waze plus 204 Apple Maps); its
SHA-256 is da1eb760b58aa3b206be0c97d713cad3122230149f4b473f189ba323147ccdab.

Real capture on 2026-10-22 was Waze (user confirmed): two inactive/default callbacks during
546.715 seconds, zero errors/drops, clean manual stop. No useful active-route data or video
stream proven in that Waze session. Follow-up Apple Maps on installed 74124 delivered
177 callbacks over 197.647s, including 158 state-1 payloads with roads/distances, zero
errors/drops and a clean stop. Active maneuver IDs 1/2/29/47 remain raw, not mapped to AA
arrows. No video stream proven. Raw records and combined downloadable report stay private
on VPS. Compare Waze using the same start/connect ordering; no Apple Maps repeat is needed
just to establish basic delivery. 74126 is diagnostic only, not runtime TBT integration.
Installation requires a fresh parked-in-P check. This trip was user-driven; do not start
or stop the car. For future agent-initiated maintenance startup, user requires shutdown
on completion unless explicitly requested otherwise, after confirming stationary in P.

## Previous task (historical)

Prepare signed OTA `1.0.0.74.124-preview` from the private signed `74123` base with the remaining v9 HUD updates and two protective fixes.

User requested all reviewed v9 changes with protections, explicitly including `97f8ef1c`.
The car is offline. Do not install 74124 automatically; publish/verify OTA and report readiness.
74123 was installed on 2026-10-21 21:32:20 -03 after the user confirmed parked in P.
User did not drive and capture was not started. A fresh manual capture is still needed at departure.

## 74124 changes and pending validation

- Imported `97f8ef1cbfbc45545a7581a950c9eb77a8448c0a` and `414a20fb2a99cbceaacad753d522289945f420b8` as clean cherry-picks.
- AR navigation map stays visible beside a radar card; roundabout progress retains approach history through exit-road renaming.
- Ordinary/non-roundabout steps reset the tracker before any new entry detection.
- Radar warning thresholds/output have a clamped 20-metre lead, but geometry/minima and passed-camera timing retain original coordinates.
- Added regression tests for reset boundaries, early warnings, real-position retention and late acquisition for cameras with/without road geometry.
- No changes to CarPlay capture, cluster recovery, OEM assets, theme sources or bridge contract.
- `git diff --check` and full Mac Mini unit/release validation required before publication.
- Signing identity remains the pinned 74117 certificate. Release code 74124 must exceed the current OTA 74123.

## Diagnostic extension

- Netseek PR 14 is imported at `15ce75fa07d4cbe4bedd00f308a9ce2e298a6cf0`.
- `navigation/CarPlayGuidanceReader.kt`, `CarPlayGuidanceParcel.kt`, `CarPlayCaptureGate.kt`,
  `CarPlayCaptureFiles.kt`, `CarPlayNavigationCapture.kt`, `CarPlayCaptureScreen.kt` implement capture.
- `FeaturesHubScreen.kt` adds its manual entry. Existing AA/HUD/CarPlay visual code is unchanged.
- The reader/queue/files have JVM tests; the actual Android Parcel adapter self-tests before subscription.
- `docs/architecture/carplay-navigation-capture.md` describes lifecycle, privacy, retrieval and vehicle steps.
- Records are in device-protected `noBackupFilesDir/carplay-navigation`, three files of at most 1 MiB each.
- Capture is off by default, lasts at most sixty minutes, continues after leaving its screen and ends on process death.
- Source rules and transaction layout derive from PR 14 static evidence, not a live car confirmation.
- Binding uses flags zero and transactions 7/8 only. No service auto-start, focus, Surface or video commands.
- Check actual callback counts before the drive; oneway subscription success alone is insufficient.

## Delivery and remaining vehicle validation

- Built commit: `8918d3a771acb0ab21f717a01e0583840a53f02a`.
- Mac Mini job: `haval-v9-sync-20261021-8918d3a771acb0ab-20261022T002004Z-18745`.
- JUnit XML: 88 reports, 791 tests, zero failures/errors and one skipped. Release, R8 and lint vital passed.
- The first run exposed accepting directories as rotating log files; regular-file guards fixed the regression before publication.
- Certificate SHA-256 matches 74117–74122: `5efec0f94d84d90e769635a81d51e2f25953d5d5b3cea950a115705d3b5e83e0`.
- Published release: `https://github.com/rafaelcs28/haval-app-tool-multimidia/releases/tag/1.0.0.74.123-preview`.
- APK SHA-256: `49835cf40f4a307be98b5e81d831a0c32746d0a881b938d6800964fad0d4b526`.
- Downloaded APK matched the hash before updating app-latest. Downloaded fixed OTA manifest matches the local 74123 manifest.
- Source is saved in private branch `rafaelcs28/haval-impulse:release/impulse-74123-carplay-capture`; the post-build handoff commit changes documentation only.
- Coordinator artifacts and detailed signing handoff remain under `/root/projects/haval-impulse`.
- 74123 installation was confirmed via Package Manager; the diagnostic remains off until manually started.
- User will message at arrival; collect all private JSONL files via authorized Telnet/Tailscale.
- Do not claim live monitoring, successful Binder delivery, or parser self-test execution until the car is online.

## Previous release context

## Changes

- Applied upstream PR commit `749e34e500bdf85616abe473b50ace6eedcd1df9` as a clean cherry-pick.
- Added source-specific OSM, ANTT and road refresh state and partial-failure retries.
- Added safe cache replacement and validation fallback to APK-bundled radar data.
- Added focused unit tests and updated radar architecture documentation.

## Risks

- The first run may check ANTT and make road data eligible sooner because legacy installs do not have all new per-source state.
- Manual refresh forces camera sources; road association remains governed by its seven-/thirty-day policy.
- Vehicle behavior still requires post-install observation; no production cache should be deleted to test failure handling.

## Validation

- `git cherry-pick` completed without conflicts.
- `git diff --check` passed.
- Full Android validation must run only through the authorized Mac Mini release queue.

## Previous release steps

1. Submit the immutable final commit as release `74122` / `1.0.0.74.122-preview`.
2. Verify queue tests, release APK, SHA-256 and production certificate fingerprint.
3. Publish the versioned GitHub prerelease and then atomically update the fixed `app-latest/app-preview.json` OTA manifest.
# Cold-start controller source staged — 2026-10-23

Implemented a deterministic, default-off gate immediately after
`CarPlayService.onCreate()` calls `super` and before `init()`. REA of the exact
embedded service APK found `carplay_jni` is loaded later from the
`CarPlayNative` constructor. Evidence and limitations are in
`docs/architecture/carplay-cold-start-controller.md`.

New patch helper waits at most 10s for `release.<pid>.<32hex nonce>`, cancels if
the property changes and otherwise continues stock. It does not load native
code. New launcher generator accepts only canonical v3 profile digest31b878...,
fixed private bridge path/hash/size, explicit PID and bounded principal UUID.
Six Python tests and all26 existing Node cold models pass locally.

Gradle Debug now also builds a staged OEM service patch into
`build/outputs/carplay-patches/`; it does not replace the bundled asset. Apktool
3.0.2 was copied on the authorized Mini into `$HOME/BuildQueue/tools` from an
existing trusted copy after SHA-256 eee4669... verification. Next: commit, audit
build-control digest, queue Debug, inspect staged output. No APK/OTA/car change.

First Mini job for f5c86cc6 failed safely before APK output: Apktool tried to
relink the decoded manifest of this resource-less OEM APK and aapt2 could not
resolve android:name. Source follow-up uses Apktool `--copy-original`, preserving
the original binary manifest while rebuilding only DEX; it requires a new commit
and queue run. Nothing was installed or copied into the bundled asset.

The first `--copy-original` retry still relinked because resources had already
been decoded. Next source follow-up adds decode `--no-res`, the documented pair
that keeps `resources.arsc`/binary manifest intact. Second failed job also made
no artifact or vehicle change.

The `--no-res` job rebuilt and signed SHA60e1fd8e... but failed closed in final
verification: comments/sentinel are intentionally absent after smali round-trip,
although both the helper class and service class were present. Follow-up verifies
the exact normalized helper plus the one call ordered strictly between Service
super.onCreate and mContext assignment. The rejected artifact was not embedded.
## HOLD — 148 built but not promoted; manual retry also fails in owner session

Owner requested latest Netseek v9 and reported that automatic CarPlay preparation
does not return after a normal vehicle restart unless preparation is done manually.
Netseek v9 advanced from83a63219 tobad577ea; effective commits02b14247/61874cf8
add HUD presets and route/trace changes. Commit227bf8f was immediately reverted by
bad577ea. Merge5c4187b4 preserves local CarPlay TEXT guidance and all147 changes.

Source review found147 spends its only attempt by Android boot ID. A vehicle sleep/
wake can replace com.ts.carplay inside the same kernel boot, so commit019565ab scopes
budget, failure circuit and root marker to boot+PID+starttime. Same process still gets
one automatic attempt; replacement process gets its own. Explicit retry now clears
all process-scoped keys. Version74148.65 portable/12endpoint/OEMlock PASS. Audited
1272tracked/1168content files,8controls,digest8f296bac.... Authorized Mini Release
job haval-impulse-133-019565abfc50ae49-20261027T225553Z-15142 passed fullJVM/native/
R8/lint/prodcert in6m31s. APK ad32b7b5...,104370083bytes, payload
74148-92981981aad5-487f9ab408c9. Branch pushed.

After the build, owner clarified the manual retry button also errors. This is a
separate unresolved state: resetFailureCircuit intentionally refuses when the exact
bridge remains mapped or resident ownership is ambiguous. Process scoping alone
does not safely repair an orphaned mapping in the same OEM process. Car was offline;
bounded read-only collection timed out, so the exact runtime branch is unproven.
The 148 GitHub release was briefly published only for byte verification, then moved
back to DRAFT. app-latest remains147 and stable is untouched. Do NOT install/promote
148 yet. On next online session, collect current identity/mapping/attempt+circuit
prefs and CarPlayBridgeBoot log before any retry/restart. A guarded orphan-process
restart requires evidence and must not be added speculatively.

---

# Upstream netseek v10 handoff (merged into the dashcam branch on 2026-12-03)

The sections below come from `netseek/feature/new-screen-enhancements-v10` (oldest first, newest at the end). The sections above are this branch's own record (newest first).
# 360° camera view on open — 2026-12-12 (built, on the car, NOT committed)
# ApexGT navigation card position; two stale CI tests — 2026-12-18

- Draft PR v10 -> `bobaoapae/preview`: #178. Its images live on the fork branch `pr-assets/v10-preview`; keep that branch.
- Owner approved fixing three points found while preparing it. Branch `fix/v10-apexgt-card-and-ci-tests`, for v10.
- Card: since 2026-12-04 every theme had it at y = 80, over ApexGT's drive mode ("NORMAL"). The default Topo position now uses the theme's `<TurnByTurn x/y>` again (ApexGT 130; Default and Minimalist 80). No theme, bridge or contract change. See `docs/architecture/tbt-host-card.md` §4.1, §11.
- `check-cluster-visibility.mjs`: the Minimalist sandbox also loads `getBarInsets`.
- Virtual cluster regression: new `MainScreenGate` fake, plus a check that each engine state reaches it once.
- On Windows, run these two checks on an LF checkout with JDK 17: with CRLF files `check-ac-focus-themes` fails ("live telemetry subscription"), and JDK 11 stops the Java one.
- Risk: a third-party theme with `owner="host"` and its own `x`/`y` now places the card there (clamped to the safe area).
- Tests: see `CHANGELOG-AI.md`. Next: CI on PR #178; on the car, the card on ApexGT over the map.

# Tank size change did not reach an open cluster — 2026-12-18

- Bug (from PR #29, kept in #32): `prefsListener` in `InstrumentProjector2.kt` handled the two tank keys inside a block whose key list did not include them. A new size (manual, or a model recognised late) only showed after the theme reloaded.
- Fix: both keys added to the list. New `ClusterPreferenceListenerTest` checks that every key handled in the block is listed. Branch `fix/v10-tank-size-live-update`, for v10.
- Seen on a temporary emulator (patched `simulator` build, fake car and FDBus data): Default 48 -> 44 L live; ApexGT and Minimalist 44 L at 55; speed 100 on the fallback, 97 from FDBus, 100 again when it goes; key alert on display 0 only, nothing in the three themes.
- Not tried on the car. The project's own `simulator` build cannot show the cluster: it never sends the EV/drive mode values (`NumberFormatException` in `MainMenu`).
- Owner: the key alert (PR #31) stays as it is, on display 0 only; legacy themes are no longer used (PRs #29-#32 did not change them).
- Owner: keep the manual tank size setting (PR #29) for now. Automatic detection has no 61 L (HEV2 MY26), and no confirmed code for the HEV2 Flex (55 L).
- For the owner to try: AVD `Impulse_v10_teste` (patched simulator build, fixed fake data).
- Tests: see `CHANGELOG-AI.md`.

# Tank size sent to the themes (`fuelTankLiters`) — 2026-12-18

- Owner: the themes get a tank size variable set by the backend, default 60 L, 55 L where it applies.
- App: `control('fuelTankLiters', …)` in the page-load snapshot and when the model or the manual value changes. An unrecognised model is now 60 L (was 55); known codes keep their size in `FuelTankPolicy`.
- Themes: litres = `fuelPercent` × `fuelTankLiters`, the same sum as the dashboard card. Default 1.4.55, Minimalist 1.0.17 (info screen), ApexGT 1.0.22. ApexGT's build also picked up the shared text-only turn card fix that was already in v10.
- Removed: PR #29's `fuelVolumeLiters` and the HEV2 curve from ClusterService message 113 (`clusterFuel113`). Trade-off: the HEV2 no longer uses those measured points, so cluster and dashboard agree but follow the percentage.
- Contract: additive `control()` key, no version change. Older themes keep 55 L until updated; Minimalist and ApexGT reach cars only from `bobaoapae/preview`.
- Files: `FuelTankPolicy.kt` + test, `FuelTankSettings.kt`, `InstrumentProjector2.kt`, `ServiceManager.java`, `ClusterMsgData.java`, `BottomBarUI.kt`, `DashboardCardLayout.kt` + test, the three themes, `THEME_GUIDE.md`, `themes-contract-v1.md`, version pins in `check-ac-focus-themes.mjs` and `check-package.mjs`.
- Tests: see `CHANGELOG-AI.md`. Next, on the car: same litres on cluster and dashboard in the three themes; change the manual value with the cluster open.

# One speed source; "Ajuste de velocidade" removed — 2026-12-18

- PRs #29, #30 and #31 are merged into v10 on GitHub (23063d555). Branch `feature/v10-single-speed-source` is this change and the tank size one on top. Not installed.
- Owner: the new FDBus speed replaces the old formula everywhere, in the backend, and the adjustment setting goes away.
- `VehicleSpeed` feeds the cluster, themes, HUD arcs, radar (diagnostics path too) and the dashboard card. Moving/parked checks and trip distance still use the SDK speed.
- v1.0 themes keep their formula; the bridge sends `ClusterSpeedPolicy.themeInput`. See `docs/architecture/themes-contract-v1.md`. The theme edit from PR #30 (`selectedVehicleSpeed`) was dropped.
- `SpeedSelection` cross-check: the allowed gap now grows 3 % with speed. With the owner's HUD reading (100 at a real 94) the original limits dropped a healthy signal.
- Tests: see `CHANGELOG-AI.md`. `check-cluster-visibility` already fails on v10 (`getBarInsets`, stale test) and will turn the preview PR red.
- Fallback (PR author, via the owner): FDBus can take a while to deliver in rare cases, so the old 1.07 formula (`ClusterSpeedPolicy.displayed`, without the adjustment) covers a missing or late signal. It replaces PR #30's `raw * 1.03 + 1.8` estimate, in the cross-check too.
- Risk: on PR #30's HEV2 the fallback may read up to about 2 km/h over the gauge near 100.
- Next, on the car: compare cluster, HUD and dashboard at 60/100/120; start without FDBus; a radar over the limit; the three v1.0 themes.

# Minimalist camera: Mostrar reduced to two options; guide lines retry — 2026-12-18

- Owner: the side camera sometimes stayed up without "Sempre"; keep it simple. Minimalist 1.0.16: Mostrar = Neste menu (default) / Sempre; the whole row is greyed out and skipped when the camera is not centred (Sempre is centred-only; OK did nothing on the right, owner 2026-12-18). Em curvas / Ponto cego / Ambos removed with `cameraTriggers.js`; a saved old value falls back to Neste menu. Bridge and contract unchanged (the turn light / steering keys stay in the app for other themes).
- Guide lines late in R: see `docs/architecture/camera-vision.md` (2026-12-18). The write tool repeats the write; failed writes retry after 1 s x3; log gains `tries` / `sinceWantedMs`.
- Tests: `check-minimalist-camera.mjs`, `CameraGuideLinesTest`, `CameraViewTest`, `CompatTranslationLayerTest`, `:app:assembleDebug` OK. Theme built to `Themes/v1.0/minimalist`. Installed on the car 2026-12-18 (app 09:31, theme 09:42, in P); the owner tested it and asked for the push.
- Next: read `camera_guide_lines` `sinceWantedMs` after real reverse manoeuvres (not yet read: nothing driven in R since the install).

# Side camera stayed up during the fuel-door popup — 2026-12-14

- Cause: `alarm_his_info_list` is only pushed on a change, so the first 063 after an app start was taken as the baseline and raised no INFO (car, 18:26:53).
- Fix: `seedAlarmListForRefuel()` in `InstrumentProjector2.kt` reads the list before the car changes it.
- Tests: `RefuelReadyAlertTest` OK in a clean copy (HEAD + this edit). Not tried on the car by this session.
- Next: check on the car after a head-unit restart (063 stays in the list until then). The warning-visibility session is putting the edit in its own car build.

# Warning badge follows the car's own card — 2026-12-14

- On the car since 18:43 (P): same code as df492bbb (CarPlay turn card and `seedAlarmListForRefuel` included) + this change. Committed on v10.
- Files: `projectors/CarWarningCard.kt` + test (new), `RefuelReadyAlert.kt` + test, `ServiceManager.java`, `ServiceManagerEventType.java`, `InstrumentProjector2.kt` (event, recompute, clear re-check, `carCard` log field, `watchCarCardForRefuel`). Doc: `docs/architecture/cluster-warning-visibility.md`.
- Park: `DRIVES_BADGE = false` in `CarWarningCard.kt`. Revert: drop the files/hunks above.
- Commands: `oatdump` of two OEM services (read-only), `setprop log.tag.ClusterService V` (reset), focused unit tests 42/42 (full suite not run), `:app:assembleDebug -x installCarPlayAgentDependencies`.
- Not tested: two separate cards queued, driving, power-on with cards already up, head unit asleep and back. Driving-assist popups are not in this signal (they never raised the badge).
- Fuel door: INFO on every press. Weak spot: pressed while already unlocked, the % only dips to 99 for <0.3 s; a missed read would show WARN.

# Camera guide lines in reverse and 360° — 2026-12-14

- Owner request: keep the path lines in R and on the 360° view; hidden only on "Principal" out of R.
- Files: `CameraGuideLines.kt`, `ClusterCameraHost.kt`, `CameraGuideLinesTest.kt`, `docs/architecture/camera-vision.md`. Theme unchanged.
- Risk: the switch takes 1–2 s, so lines appear a moment after changing view or gear. Hub widgets showing 360° are not covered.
- Installed 2026-12-14 17:59 (P), worktree build of 5838feef + these files only (no CarPlay WIP). Seen on the car: lines back on the 360° view. Next: check Principal (hidden), Ambas (shown) and R.
- Validation: `CameraGuideLinesTest` 3/3 and `:app:assembleDebug` OK (`-x installCarPlayAgentDependencies`); 360° seen on the car.

# Modo Concessionária and HUD — 2026-12-14

- HUD overlay and radar alert stayed on in the mode; fixed (files: `StealthModeManager.kt`, `ServiceManager.java`, `HudOverlayController.kt`). Not installed.
- Risk: at each boot in the mode the whole off-list is written again (same values as on enter; the exit snapshot is untouched).
- Next: install, then on the car enter the mode with a HUD style and radar on, confirm the HUD is factory-only, exit and confirm both come back.
- Commands: `gradlew :app:testDebugUnitTest :app:assembleDebug -x installCarPlayAgentDependencies` (11 test failures, none from this change by location).

# 360° camera view on open — 2026-12-12 (v10 dfa562c9) + 2026-12-13 button-only change (v10, installed)

- 2026-12-13 owner: when the car opens the camera by itself it must keep the car's own view, so the general setting is REMOVED (code, UI, `AVM_DEFAULT_VIEW`). Only a wheel-button open with a view chosen for that button changes it; theme `TRIGGER_AVM_CAMERA` (button 0) keeps the car's view. Built in a throwaway worktree `../haval-cv-build` (HEAD + only this change, so the Minimalist session's uncommitted `showSides` hunks stay out): `CameraViewTest` 7/7, `assembleDebug` OK. Installed on the car 2026-12-13 13:18:22 (after the Minimalist session's hold test). Car prefs: `avmDefaultView=sides` left in haval_prefs, now unread (remove with the edit + `kill -9` trick if wanted), `steeringAvmView_b1_short=sides` with button 1 short = `open_avm_once` (set by the owner through the new pop-up, so the UI works).
- Worktree build trap: a fresh worktree needs `local.properties` and `scripts/carplay-native-analysis/agent/node_modules` copied from the main checkout, or `generateCarPlayBridgeAssetsDebug` fails.

- (2026-12-12, superseded) What: general setting "Vista da câmera 360° ao abrir" (Segurança; pref `avmDefaultView`) + per-wheel-button view for "Abrir a camera sem interrupções" (picking that action pops up the view list; prefs `steeringAvmView_b<1|2>_<short|double|long>`; "Padrão" = use the general setting). Never in R; side-by-side released (soft switch 0) on close or R.
- Files: `models/CameraView.kt`, `managers/CameraViewSelector.kt`, `managers/CameraViewTool.java` (root, app_process via telnet), hooks in `ServiceManager.java` (data-change gear + preview_status, OPEN_AVM_ONCE), `SharedPreferencesKeys.kt` (AVM_DEFAULT_VIEW), `BasicSettingsScreen.kt` (selector + dialog + 6 `avmViewPrefKey`s), `ThemeBridgeImpl.kt` (TRIGGER_AVM_CAMERA bug fix: `.key`, button 0), test `CameraViewTest.kt`.
- Validated: `:app:testDebugUnitTest --tests CameraViewTest` 7/7, `:app:assembleDebug` OK; installed 19:55 on the car. On car (stopped, P): theme TRIGGER_AVM_CAMERA now opens the camera; with `avmDefaultView=sides` the open applied side-by-side 1.3 s after open (readback 20, event `camera_view ok=true`); close → `soft 0` released; helper direct: side-by-side→front 9, right 12, sides 20, `sel 9` refused.
- Not validated: the Settings UI and pop-up on the car screen; a real wheel press with a per-button view; reverse gear path; which side 3/4 really is (labels "esquerda"/"direita" inferred). The installed build predates the `reason` label fix (compiled only).
- Car state left: `avmDefaultView=sides` set by hand in haval_prefs (owner's requested behaviour; change in Settings).
- Trap: editing haval_prefs.xml by hand — Impulse respawns seconds after `am force-stop` and writes its old in-memory map back. Edit, then `kill -9` the pid in the same command.

# Camera view control investigation — 2026-12-11

- Owner reports an unreleased AutoPanel feature: 4-camera mosaic (views switched ~200 ms apart, each tile labelled with its age) + a bar button for one view. Method unknown; lead = `tsh.reg` ExecCmd. See project memory `project-avm-view-control`.

- Question: can Android choose the 360° camera view? **Yes (proven 2026-12-11 18:20, car in P):** write VHAL `HUT6_SGL_VIEW_SEL` (557854845 / 0x2140307d) while the 360° screen is open: 1 = front, 2 = rear, 3/4 = the two sides; readback `HAP_FD2_SIGVIEWINDCN` becomes 9/10/11/12. Values 5–11, 15 and 0 were ignored in that layout. With the screen closed it does nothing. Write path: root `app_process` tool → `car_service` `ICarProperty.setProperty` (scratch prototype `AvmView`, not in the repo).
- **Side-by-side view (2026-12-12):** `HUT6_VIEW_SOFTSWITCHCMD` (557854773) = 1 shows both side cameras (readback 20); 0 goes back. `SEL=20` and `sys.avm.view_mode_state` 8–24 do not work.
- Impulse bug found, not fixed: theme bridge `TRIGGER_AVM_CAMERA` passes `OPEN_AVM_ONCE.name` but `SteeringWheelCustomActionType.fromKey` wants `open_avm_once`, so it does nothing. A direct IVC open is closed by Impulse in 0.2 s while stopped when `disableAvmCarStopped` is on.
- Full command inventory (view, open/close, display, touch frame, host `ExecCmd` numbers, do-not-call list): `docs/avm-camera-commands.md`.
- Not done: which side is 3 vs 4; switching speed (the 200 ms mosaic); values 5–11 from other layouts; touch frame `HUT32_*` untested; nothing wired into Impulse. No code changed.
- Earlier dead ends: `sys.avm.view_mode_state`, `preview_mode_state`, `radar_view_mode`, `sys.rvc.view_mode` 0..7 (2026-11-05) and `input keyevent` 768-775 (2026-12-11) do nothing. `HUT17_AVMSWTREQ` is probably an amplifier-frame audio signal.
- Trap: the cluster went black during the sweep because another session reinstalled Impulse at 18:21 (`app_start` in cluster-diagnostics), not because of the camera.

# Theme study handoff — 2026-10-12

## 2026-12-14 - Cartao de manobra do Waze (CarPlay) no cluster

Estado: codigo pronto (cluster e HUD), no v10; **instalado no carro 2026-12-14 18:27** (e258bffa + esta mudanca):
helper novo montado com `card=1`, socket `impulse_cp_card` aberto, HUD e projetores no ar, sem crash. Duas telas extras provadas no carro com o helper novo
montado a mao de manha; arquivos de teste removidos.
Recepcao, decoder e desenho do HUD provados no carro com a captura, sem iPhone.
Proximos passos (com o iPhone): rota no Waze, ver `carplay_turn_card` no log; sair e voltar ao
CarPlay; Google Maps deve manter o card normal; conferir o HUD no vidro; depois dirigir.
Riscos: iPhone recusar a segunda tela (cai para so o mapa); iPhone nao responder ao pedido de key frame.
Detalhes: docs/architecture/carplay-early-mount-cluster.md e tbt-host-card.md secao 13.
2026-12-14 23:43: teste com iPhone ok (Waze). 12-15 00:05 instalado e no v10 (copia limpa C:/wt-tc3 = 761ac903 +
mudanca de avisos de outra sessao + esta): card do cluster fechado em volta do conteudo (`compact`), HUD com seta sobre
distancia e "em seguida" embaixo (`stacked`, ate 0.8x). Visto no carro parado. Falta: dirigir; quadros de transicao do
telefone (587x167, 420x145) aparecem por ~0.3 s ao abrir.
12-15 00:10-00:17: gravacoes do cartao e do mapa completo (Waze, parado): cartao so tem imagem (sem SEI/dados);
mapa completo sem a pilula de manobra, com e sem a tela do cartao. Helper restaurado (url mapa, card=1, sem gravacao).
12-18 (dono: nome de rua longo deixa tudo pequeno; sem carro): cluster ate 640 px de largura na mesma escala (era 485);
HUD com pecas dimensionadas separadamente (seta/distancia fixas, linha longa ajustada ou omitida abaixo de 0.5x).
Testes ok; NAO instalado nem visto no carro. Ainda nao sabemos onde o Waze poe o nome da rua dirigindo.
Proximo no carro: rua longa no Waze; opcional testar tela do cartao mais larga (960x240) para o Waze nao encolher.

## Scope

Draft PR to `preview`, based on `681bf61f052f746ccd792d5186d88a9e20a28cfc`. Add Starlight revision 10 as a development-only study and explicit contract-fixture laboratory. Obsidian is being handled in a separate PR by the owner's existing workflow and is excluded from this Starlight change.

## Files and boundaries

- `cluster-widgets/dev/studies/Starlight/`: frozen visual modules/fonts/licenses, synthetic preview, read-only fixture adapter/renderer, tests and source provenance
- `cluster-widgets/index.html`: development-study links, outside the theme picker
- `.github/workflows/starlight-study.yml`: PR-only tests, read-only repository permission
- No `theme.xml`, OTA package, APK, host bridge, certificate, permission, projection policy or warning-policy changes
- PR152 and the AA integration remain independent

## Validation and remaining work

Local Node/Canvas suite and exact-preview Theme Lab checks are run against the combined tree; PR CI is the final browser/Android verification source. The local sandbox cannot launch Chromium or share its loopback server with the managed browser. A repeatable Playwright suite is included for CI. Do not describe browser checks as passed until the exact PR head's job succeeds.

The opaque ADAS overlap is an accepted visual choice. Native warning visibility remains unresolved: the exact-preview host does not enable native-card pass-through on `warningActive`, its managed-app width reduction does not clear opaque WebView pixels, and Default contains warning-aware right-side handling absent from this study. BSD and other assistance notifications do not all map to `warningActive`. READY/TSR/ESP foreground priority is documented but the physical diagnostic matrix remains unfilled. See the study README and composition report; do not infer vehicle safety from synthetic tests.

Next steps: establish native-alert composition; decide the bounded real-host port, including lifecycle/calibration/projection and explicit controls, before creating any installable artifact.

## Native steering preservation — 2026-10-25

Isolated change against preview `2d4e32e6`: preserve each live OEM selection when
short tap is native DEFAULT, including custom double/long combinations. Persist the
live choice before capture, guard observed races, and confirm system writes. Both
button settings show nonexclusive-action warnings. Stealth and tap dispatch/timing
remain unchanged; no bootstrap, UID, firewall, theme or migration changes.

Focused production-policy/source-contract JUnit suite: 33 tests passed with Java 11.
Resource XML and whitespace checks passed. On the isolated preview-based tree,
`:app:testDebugUnitTest :app:assembleDebug` passed with 596 tests (73 suites), no
failures/errors/skips; debug assembly used an external unsigned init script, with no
key generation. No isolated-commit hardware or visual UI validation claimed.
Settings has no atomic compare-and-set; double/long OEM overlap remains documented.

## PR #165 — revisão de durabilidade do backup

ServiceManager não considera mais getString igual como confirmação de disco.
Todo saveBackup precisa de commit() true antes de a política gravar 99.
Alterados somente o adaptador, dois testes existentes e documentação da correção.
Os testes mantêm cache e disco distintos, falham após atualizar cache e exercitam
segunda reconciliação, retry bem-sucedido e reinício com backups antigos/ausentes.

Validação atual: javac via módulo jdk.compiler (Java 21, source/target 11) e JUnit
4.13.2 executaram 37 testes das três classes SteeringWheelNativeConfig: cinco
falhas antes da correção, zero depois. git diff --check passou. A execução de
./gradlew :app:testDebugUnitTest :app:assembleDebug --no-daemon parou no download
da distribuição Gradle 9.3.1 (Network is unreachable), antes dos testes/build.
Os 596 testes históricos acima não foram reexecutados para esta revisão.
Não houve teste na central nem instalação; CI Android do novo head continua necessário.
# Global AC focus handoff — 2026-10-25

## Local review scope

Based on preview `2d4e32e6be039d6e741c5f764bf72ab34b92ede4`, branch `review/ac-focus`.
Bridge1.0.2 adds only global UI-focus read/save over the existing preference; v1.0
contract, generic scoped preferences and HVAC handlers stay compatible. Default1.4.44,
Minimalist1.0.4 and ApexGT1.0.16 use the API; older theme requirements remain supported.
Do not add a compatibility polyfill that falsely promises global persistence.

Changed groups: bridge/helper/tests; shared helper/browser mock; three-theme source,
versions and generated assets; Theme Lab checks; API/system docs. No bootstrap/Telnet,
firewall, steering integration, UID, signing or migration files belong to this change.

## Validation

Executed on this worktree using existing approved pinned dependencies:
- `npm run build --prefix cluster-widgets/source/v1.0/default`: PASS.
- `npm run build --prefix cluster-widgets/source/v1.0/minimalist`: PASS.
- `npm run build --prefix cluster-widgets/source/v1.0/ApexGT`: PASS.
- `npm run check --prefix cluster-widgets`: PASS (includes six helper/Default tests
  and ten global-focus scenarios, including actual arrow-before-late-mock interaction).
- `npm run check --prefix cluster-widgets/source/v1.0/ApexGT`: PASS (actual-menu AC
  focus, runtime, display/motion/speed/projection and package checks).
- Generated package byte-parity and `git diff --check`: PASS.

On this isolated preview-based tree, `:app:testDebugUnitTest :app:assembleDebug`
passed with 570 tests (71 suites), no failures/errors/skips, including the added
native Sport compatibility contract. Debug assembly used an external unsigned init
script; no key generation. No visual browser or isolated-commit hardware result is claimed.

## Distribution and next review

Default is embedded via APK raw HTML + manifest; Minimalist and ApexGT remain separate
OTA theme files and are NOT installed by an APK-only update. No ThemeManager or install
mechanism changed. Source plus generated artifacts must be reviewed together.

No push, PR, issue or release-branch mutation performed. Open PR162 overlaps shared
runtime/Default/Minimalist files; check merge interactions before any later publication,
without importing its unrelated changes. Parked head-unit checks still need both focus
values across updated themes/restart, first-arrow targets and unchanged long-key behavior.

### Native Sport compatibility evidence

SportRed/SportRedLite packages and native AcControlScreen are unchanged. The new
bridge persists the same LAST_CLUSTER_AC_CONFIG enum names already read/written by
the native screen; a focused source-contract/enum test checks this compatibility.
`sh cluster-widgets/Themes/validate_sport_themes.sh` passes for both immutable
0.16.44 packages. Starlight remains a development-only study, not an OTA consumer.

## PR166 follow-up — 2026-10-25

The telemetry handler still contained a legacy reset after the initial focus
restoration. This follow-up removes that reset and covers the actual seed and
subscription callback paths before the first arrow, not only the visual component.
Minimalist source/OTA version is now 1.0.5; contract v1.0 and bridge 1.0.2 are unchanged.

Changed: Minimalist main.js, source/OTA theme.xml, generated OTA app.html,
check-ac-focus-themes.mjs and these handoff/changelog notes. Default/ApexGT packages,
Android source and CI workflows are unchanged.

Validation: new regression demonstrably failed before fix, then all 46 focus
scenarios passed; aggregate npm check and normal Minimalist npm build passed;
source/dist/OTA parity verified. Host Python suite passed 6 tests including 15
inner Java lifecycle cases. Android test/build was attempted but Gradle download
failed with Network is unreachable, so those tasks did not execute. No physical
vehicle or rendered-browser test was performed for this follow-up.

Next: publish this scoped update to the existing PR166 after parent QA, then
verify the exact remote SHA and upstream CI. CI execution may require maintainer
approval. No standalone installer/APK or change to the installed vehicle is part
of this follow-up.

## Navigation chevron distance - 2026-11-10 (draft PR)

Base: public preview 16a5bef612171ed144f73e0dba7bf786e91c32ce. Narrow model fix:
keep AA guideMeters for non-AR styles without an override; reject stale distance;
preserve AR distance interpolation, explicit overrides and roundabout handling.
The reported symptom is an upright still arrow near turns in Navigation / large
arrow mode; this source-level defect has not been confirmed on physical hardware.

Changed: HudOverlayModel.kt, HudArArrowTest.kt and these handoff/changelog notes.
Three new tests cover the real no-override Navigation path; existing AR/roundabout
tests are retained. No renderer, geometry, thresholds, bridge, theme or CI changes.

Validation performed: historical Git source comparison, manual call-path and diff
review, git diff --check. Tests and compilation were deliberately NOT run; the head
commit contains [skip ci] to avoid triggering PR compilation. No vehicle access.
Commands used: git log/show/diff, source reads, branch/commit/push and draft PR API.

Next: maintainer review, then authorized CI/unit/build validation on the exact PR
head and separate physical HUD acceptance. Do not infer passing tests or installed
behavior from this static review. The PR must remain a draft until validation.

## Validação na preview oficial — 10/11/2026

Autorizada execução de testes e compilação sobre a árvore pública da preview mais
esta correção. Este novo commit não contém [skip ci], para acionar o workflow de
regressões do PR168. O código e os testes do HUD permanecem idênticos ao commit
7c565f2a. Nenhum workflow de release ou assinatura será disparado; sem veículo.

Resultados desta execução ainda pendentes. Usar somente o SHA e os relatórios da
CI desta árvore ao atualizar a validação pública. PR continua como rascunho.
Comandos: git diff/check/commit/push; consulta de runs/jobs da CI pelo GitHub.

## CarPlay test integration — 2026-11-12 (local branch `integration/carplay-v10`, not pushed)

Worktree `C:\Users\vanes\StudioProjects\haval-carplay-test`. Contents:

1. v10 `c93373e9` merged with rafaelcs28 `port/carplay-onto-v9` (netseek PR #16).
2. Rafael's two fixes from the `.149` diag line.
3. HUD referee change: the first source to share navigation wins (`docs/architecture/hud-guidance-arbitration.md`).

Files touched by the referee change:
- `hud/HudGuidanceArbiter.kt` (new)
- `hud/HudOverlayController.kt`
- `managers/AndroidAutoClusterController.kt` (v10 content plus `isNavigationActive()`)
- `navigation/CarPlayExperimentalHud.kt`
- `navigation/CarPlayHudPolicy.kt`
- tests: `HudGuidanceArbiterTest`, `CarPlayHudPolicyTest`, `AndroidAutoCarPlayRegressionTest`

Risks:
- PR #16 says the CarPlay preflight fails at boot on `.149`. The cause is still open (rafaelcs28 PR #5).
- CarPlay HUD text skips its earlier wait for confirmed-inactive AA. It is now shown whenever CarPlay is the first source guiding.
- The HUD owner switch was not exercised on the car. A trace is logged as `hud_guidance_owner` in cluster-diagnostics.

Next:
1. Build the debug APK (CMake, npm and python3 asset generation).
2. Install it on the car.
3. Test AA-only, CarPlay-only and the handover.
4. Propose the referee to Rafael on PR #16.

Commands run: `:app:testDebugUnitTest` (see CHANGELOG-AI), Python guard tests.

## CarPlay via the Android Auto approach — 2026-11-24 (local `integration/carplay-v10`, not pushed)

State on the car (192.168.33.x via HAVAL_SEEK):
- Debug build of 1f0c9930+ installed 11-22 18:36. Themes Minimalist 1.0.11 and ApexGT 1.0.20 were pushed into files/themes. Default 1.4.51 is only in the next APK.
- **The CarPlay bridge pref is OFF on the car** (carplayBridgeAutomaticEnabled=false), set by hand. See the blocker below.

Blocker found on the car (cold boot 11-22 18:38):
- com.ts.carplay maps its AirPlay libs at process start (pid start ~11.8 s; libs loaded by the bridge's first decision at 22 s), so it is never "cold" for the bridge.
- The paired iPhone keeps a DCM record, so quiescence is false (DCM_RECORD_NOT_RETAINED) and the bridge waits forever (CARPLAY_NOT_KNOWN_INACTIVE).
- Meanwhile CarPlayPatchManager defers its boot reload to the bridge (automatic_bootstrap_owner), so CarPlay runs that boot without the v14 HVAC/camera patches. With the code default true, this would happen every boot.
- Fix direction (not implemented): let the bridge piggyback the patch manager's existing boot restart. Arm the cold gate (opt-in nonce), then restart under the patch manager's current conditions, so the new CarPlay process waits at the gate and the bridge attaches cold. Or fall back to the normal reload when the bridge has not started an attempt within N s. Until then, the code default should be false.

Next:
1. Decide the default and the boot fix (above).
2. Test with a SIM iPhone: carplay_session, carplay_navigation, navigation_owner CARPLAY, HUD TEXT, theme TBT text, carplay_cluster_map_wanted.
3. Proposed follow-up: theme-agnostic TBT, so Telas can enable it and set size, position and style.

### Update 2026-11-24 18:30 — bridge boot handoff

- 4b48ceaa (installed 07:40): an idle automatic bridge no longer defers the boot patch reload. It arms `persist.haval.carplay.experimental_cold_hook` first (`prepareForPatchReload`).
- Car start at 18:11 proved it: the gate was armed, the patch reload ran (patches loaded; host 3902→7259), and the restarted host was **cold**. The bridge chose COLD_ATTACH, but it saw the host only at +5.5 s, and the attempt failed with "Conservative cold startup window expired" (proof deadline = start + 9 s). That failure opened the circuit for this revision.
- 71eafe40 (built, NOT installed; it includes the HUD session's 60d8dd6f): a 200 ms boost tick after arming, the md5 re-check skipped when already verified this boot, and durable `carplay_bridge_step` timings.
- To test: when parked, install + AOT + `pm grant ... ACCESS_FINE_LOCATION`. Then reset the circuit with `am broadcast -a br.com.redesurftank.havalshisuku.CONFIGURE_CARPLAY_BRIDGE -n br.com.redesurftank.havalshisuku/.broadcastReceivers.CarPlayBridgeBootstrapReceiver --ez extra_enabled true --ez extra_retry true`. The next car start is the test; read `carplay_bridge_*` events. The HUD session holds the car until "car released".

### Update 2026-11-25 08:45 — cold attach passes the gate

- Boots 11-24 19:13 (f463f903) and 11-25 07:43 still failed on time. Each cold/clear observation (visibility probe `am stack list` over telnet) costs ~0.8–1.9 s at boot, and the cold lease TTL is 2.5 s. Failures: "Fresh projection quiescence unavailable" (lease lapsed before launch's check) and "Injector launch deadline expired".
- 424b6561: COLD_ATTACH drops the serial proof after host_found; launch()'s own pre-launch observation renews the lease. A daemon renewer repeats the refreshColdAttachProof check in parallel (renews only on exact cold/clear, revokes on a visible projection or another host). The release waits for a lease ≤ 1 s old. recoverAttempt keeps the same-key lease, and publishSafety drops stale snapshots (both from marcelofp a4eccf1f).
- Car boot 08:03 (424b6561): **the gate released at +5.79 s** (attempt +0.84, launched +2.6, cold_renewed +3.4 with probe 780 ms, resident_armed +5.06, lease 913 ms). The native install then failed with "Automatic eligibility lost before native preparation" (cold-state.json phase=failed, unpinned, hooks reverted). The OEM libs loaded after the lease lapsed.
- a8edc807: the renewer keeps renewing after the release while the host is still cold (no OEM libs, so no session can exist) and stops at the first warm sample (`host_warm` step, with lease_age_ms). Post-release renewals claim only the sample's start.
- Also merged for one car build (asked by the AVM/stream-hub and HUD sessions): feature/impulse-stream-hub (97365f5c) + 18a07fc4 (730254b1), the regression-test wording fix 59f7c5f9, and HUD 820e3634 (7c13fba7). AA cluster kill switch for the hub's GPU tee: haval_prefs aa_cluster_gpu_tee=false, then restart Impulse.
- Installed 7c13fba7 at 08:41 (speed 0 confirmed), circuit reset, reboot 08:42. Read `carplay_bridge_*` events on the next boot (diagnostics log under /sdcard/Android/data/br.com.redesurftank.havalshisuku/files/cluster-diagnostics/, ordered by elapsedMs). Native state is in /data/local/tmp/impulse-carplay/runtime/<boot>-<pid>-<start>/cold-state.json (root).
- Tests: :app:testDebugUnitTest 1017, only the 11 known Windows-only failures. Python guards: 57 tests, the same 16 POSIX-only failures. Nothing pushed.

### Update 2026-11-25 18:52 — supervisor runs; slow boots miss the proof deadline

- Boot 08:42 (7c13fba7): the supervisor never ran (empty supervisor log, no injector log), and one read-only receipt read hung 5 s (CommandTimeout, beginSeen=false). c4674402: launch() keeps the root console open until the supervisor's injector log exists (checked on the car's shell). This closes the hang-up race: there is no job control, so closing the console SIGHUPs a child that has not reached setsid yet. The receipt read is bounded to 2 s, and a timeout counts as Pending.
- Boot 08:54 (old build, the install had silently failed): the bridge-mapping probe said "unknown" at +19 s, so the patch reload was deferred (bridge_state_unknown) and CarPlay ran without the v14 patches all boot. 7bd9c828: re-probe every 500 ms for up to 8 s off the main thread. The event now carries `probe=`.
- Boot 18:22 (7bd9c828, the first boot of it): patches loaded, and the supervisor and injector ran (receipts, injector armed, exit 0). The attempt failed with "Cold startup deadline expired" at +9.0 s. On this loaded boot, launch took 2.0 s (the probe took 2.1 s), the injector 3.3 s (exit at +7.68 s), and the resident proof had 1.3 s left. CarPlay then started normally after the OEM gate's own 10 s timeout (native install failed closed, unpinned).
- 234cce02 (built, NOT installed): when the lease is ≤ 1.5 s old, launch() skips the visibility probe and re-reads only the host; requireFreshSafety still needs an eligible packet. It saves ~1–1.5 s.
- If loaded boots still miss: the remaining lever is the 10 s hold inside the patched TsCarPlayService (Rafael's cold-gate smali, md5 pinned as SERVICE_MD5). Changing it means a new patched APK and pins, so it is a decision for Marcel.
- The TBT session has merged feature/tbt-host-card onto this tip as tbt-on-carplay-v10 (e20c0f0e), in its own worktree. It is not merged here.

## Theme-agnostic turn-by-turn card — 2026-11-24/25 (local `feature/tbt-host-card`, from `integration/carplay-v10`, not pushed)

Owner request 2026-11-22: TBT independent of the theme, the theme can override it, and Telas controls it (on/off, size, position, style, frosted glass). Design note agreed with the owner: `docs/architecture/tbt-host-card.md`. Owner decisions are in §9: dark translucent default on every theme with no blur; the themes' "Exibir Card de Navegação" retired; native map blur documented only; Sport left out.

What changed:
- Host injects the shared card (`assets/tbt/hostTbtCard.js`, generated by `cluster-widgets/source/v1.0/shared/tbt/build-host-card.mjs` from `shared/tbt` + `hostTbtCard.js/.css`). This happens only into themes whose `theme.xml` has `<TurnByTurn owner="host"/>`. An older theme (no element) keeps its own card (`TbtHostCardPolicy.loadedThemeSpec`, tested).
- Kotlin:
  - `models/ThemeTurnByTurn.kt`, `projectors/TbtHostCardPolicy.kt` (owner, placement, safe area, JSON) and `projectors/TbtHostCard.kt` (inject, feed, configure, sample).
  - `InstrumentProjector2` hooks: page start/finish, `handleDataChanged`, `prefsListener`, the debug-HTML flag.
  - `ThemeManager` parses `<TurnByTurn>`.
  - Bridge 1.0.3: `getTurnByTurnHost()`.
  - Six `CLUSTER_TBT_*` prefs.
  - `ui/components/TbtCardSection.kt` replaces the "Navegação do Android Auto no painel" row in Telas; same `CLUSTER_SHOW_NAVIGATION` key.
- Themes: Default 1.4.52 (APK), Minimalist 1.0.12 and ApexGT 1.0.21 (OTA, built into `Themes/v1.0/`, not published). They declare `owner="host"`, mount their own card only on an older host (`shared/tbt/tbtOwner.js`), and stop subscribing to the directions and radar keys when the host draws the card.

Validation (Windows, JBR 21):
- `:app:testDebugUnitTest`: 1029 tests, 11 failed (the same Windows-only 10 CarPlay `/bin/sh` + 1 steering CRLF hash), 1 skipped. New `TbtHostCardPolicyTest` (17/17 after the old-theme cases). `:app:assembleDebug -x installCarPlayAgentDependencies` builds; the APK carries `assets/tbt/hostTbtCard.js`.
- `cluster-widgets npm run check` passes, including the new `dev/check-host-tbt-card.mjs` (10 cases). The stale version pins in `check-ac-focus-themes.mjs` (still 1.4.49/1.0.9/1.0.18 on the base) were updated.
- ApexGT `npm run check` passes. Default, Minimalist and ApexGT build.
- Headless Chrome 157 on the built packages: each theme mounts no card of its own when the host answers `host`, and the injected card renders at y=80 (ApexGT 130) with glass and no `backdrop-filter`. "Do tema" brings back Minimalist's opaque fill.

Not verified: anything on the car. Look over the Android Auto/CarPlay map, Chromium 91 behaviour, the cost on the head unit (protocol in §6 of the note), and the Telas UI on device.

Risks:
- Stacking: owner chose "Always on top" (2026-11-25): z-index 2147483000, above every theme layer, so it can cover a theme popup while guidance shows.
- Minimalist/ApexGT need publishing to the catalog branch before cars get them. Until then cars keep the theme-drawn card (fine).

Next:
1. Car session: install, check the default look on all three themes plus "Mostrar no cluster", then run the style cost protocol.
2. Publish Minimalist 1.0.12 / ApexGT 1.0.21.
3. Native map blur experiment only after `glass` is measured.

### Update 2026-11-25 19:10 — CarPlay bridge READY at boot (first time on this car)

- Installed 1f86bc46 at 19:02:53 = integration/carplay-v10 (234cce02) + merge of tbt-on-carplay-v10 (TBT host card). Pushed Minimalist 1.0.12 and ApexGT 1.0.21 into files/themes (md5 match). Deleted 4 stale bridge revisions in /data/local/tmp/impulse-carplay/versions (≈235 MB; /data 782 MB → 1.1 GB free). Rebooted at 19:04.
- Boot 19:04: patches loaded. COLD_ATTACH at +0.79 s, launched +3.12, resident_armed +7.33, **gate released +8.05 s** (lease 32 ms), host_warm +9.59 (lease 1.57 s). Native `installed-pinned`, 9 replacements, pinned. Clean-map endpoint `armed`. **carplay_bridge_ready pid=5907 at +50 s.** The host maps both the OEM libs and libcarplay_video_bridge.so.
- Wart: the first Java-endpoint wait failed at +31.6 s ("Resident proof deadline expired: Resident receipt read timed out", the 2 s receipt bound timing out repeatedly on a loaded boot). The next tick's recovery reached READY anyway. Worth a look: a longer bound for the java role, or count the stall, not fail.
- TBT: `cluster_tbt_host_card action=inject` (glass, 0.62, x=960 y=80) on Minimalist; the cluster renders live (screenshot 19:10). Not yet seen with navigation or the Telas "Mostrar no cluster por 15 s" test.
- Next: a CarPlay session with a SIM iPhone, to see whether the READY bridge gets video (Rafael's display-type-111 hypothesis). The HUD and AVM sessions are holding off the car until "car released".

### Update 2026-11-27 07:05 — CarPlay UI regression: client refresh fixed, UI still unconfirmed

- 11-25 19:07: an iPhone linked (car Settings showed it connected, link active), but no CarPlay UI and no dock/bottom-bar icon. Cause found: the boot patch reload replaces the CarPlay host, and the SystemUI/AppList refresh was skipped while a bridge attempt was in flight. The bridge's cold attach never refreshes (refreshClientsOnce is for its own warm restart only). Every boot with the bridge armed was left with stale clients.
- ebf251ad: after our own host reload, refresh once the new host is warm. 11-25 19:29 showed a loaded boot keeping the host cold for >15 s, so the fail-closed check skipped it again. c91ef990: wait up to 45 s, then refresh anyway, on its own thread. Installed 11-25 19:40 after freeing /data (5 stale revisions in files/carplay-bridge plus 1 in versions). The installer refuses below ~1 GB free ("Requested internal only, but not enough space"), and every build stages a new 58 MB revision in both places.
- 11-27 06:31 boot (c91ef990): the refresh ran (`carplay_client_refresh_after_reload host=host-warm waitedMs=27220`, SystemUI refreshed, AppList not running so it refreshes on launch). The bridge missed on a slow boot ("Cold startup deadline expired"; hooks reverted). CarPlay sessions were active 06:44–06:45 and again from 06:48, but `am stack list` showed no CarPlay task at 07:02. Whether the UI actually showed is NOT confirmed.
- If the UI still fails with the hooks reverted, the remaining differences from v10 are the cold-gate TsCarPlayService (b61f0e4d vs v10's f0269fc6) and the gate hold itself. A/B next: bridge pref off (no gate) for one start.

### Update 2026-11-27 07:20 — CarPlay UI back; guidance pipe confirmed; TBT pending a route

- The user confirmed the CarPlay UI worked on the 11-27 06:31 boot (c91ef990 client refresh). TBT and map were missing: no CarPlay guidance event; the bridge missed its window (slow boot).
- Binder codes verified against /vendor/framework/TsCarPlayAdapter.jar: ICarPlayService.startRouteGuidanceUpdates=7, stop=8, getLinkStatus=29, IRouteGuidanceUpdateCallback.onRouteGuidanceUpdate=1. The OEM app's NavigationProxy calls startRouteGuidanceUpdates only when mIsCarPlayConnect is set and the iPhone's navigation app state is active.
- ec5e85be (installed 07:15:21, includes the stream hub's aed3574b as c19e4390): `carplay_guidance_trace` records the callback outcomes (sample state, maneuver, units, hasDistance, hasRoad, active; dropped_uid, unreadable, unexpected_code, resubscribe_refused). It is bounded to 40 traces per binding and never records road names.
- First trace right after the install, iPhone in a CarPlay session (parked): state 0 → 3 (loading) → 5 (rerouting), maneuver -1/0, no distance, no road, so active=false. The pipe works (uid, parcel, codes). What arrives during a real route is still unknown: TBT shows only for state 1 (ROUTE_SET) with a road, a distance and a known unit.
- Next: after a drive with a route, grep carplay_guidance_trace, carplay_navigation and navigation_owner in cluster-events-YYYYMMDD.log.

### Update 2026-11-27 08:20 — CarPlay TBT on the cluster works; HUD needs work

- Installed 68a1c47c at 08:16:40 (car parked). Commits since ec5e85be:
  - f5f0ad97: stop+start of the guidance stream on CarPlay link-up and after 60 s of silence. The stream died across a reconnect.
  - 3c65e47b: route state 6 (proceed to route) with a complete maneuver counts as guidance.
  - 68a1c47c: iAP2 maneuver→AA turn tokens (CarPlayManeuvers), distance/remaining meters (unambiguous numbers only), remaining seconds. Shared card text-only hides only the glyph. Host card asset rebuilt. The session-up restart is skipped when guidance is live (it blinked ownership).
  - Also picked: a2866f29 (hub detach fix, ad87f4a2).
- Verified on the car with an Apple Maps route: trace `state=6 maneuver=11 turn=DEPART remainingM=450 timeLeftRaw=180` (seconds confirmed against "3 min"), navigation_owner CARPLAY, carplay_cluster_map_wanted=true. Cluster host card shows the arrow, Rua L, 5 m, 450 m, 3 min, 08:20.
- Open:
  1. HUD (display 4096, `screencap -d 5`) shows a checkered flag "0.5 km / 2 m" and a route ribbon, but no turn arrow or street for CarPlay DEPART. HudOverlayModel.tbtFor/hudIcon need a look for CarPlay tokens (DEPART at small distances).
  2. The cluster map needs the bridge READY at boot; it keeps missing on slow boots.
  3. The grey/garbled CarPlay video on reopen (no keyframe) is not investigated.
  4. cluster-widgets check-ac-focus-themes fails on the unchanged tree too.

### Update 2026-11-27 20:45 — frosted card; bridge READY again with b952f162

- ec5e0f9b: host TBT card default opacity 70 % (was 62 %) plus a static frost grain and sheen (no live backdrop-filter; doc §6.1). Installed 20:25; the inject shows opacity 0.70.
- Boot 20:09: resident armed at +8.86 s, then the release root command timed out. Boot 20:26: no attempt, because the 20:25 circuit reset was silently deferred (the bridge was still mapped in the host after the 20:09 attempt). Boot 20:29: the gate released at +8.9 s, but the OEM libs loaded only at +36.8 s and the lease (~1.4 s visual samples) was 3.6 s old, so the install lost eligibility.
- b952f162: after release only every third renewer sample runs the visibility probe (host-only samples renew while the last probe was clear). carplay_bridge_reset_deferred is now durable. Installed 20:39:55. The circuit was cleared by deleting cpBridgeCircuitRevision/Identity from haval_prefs.xml with Impulse force-stopped, because a reset is refused while the bridge is mapped.
- Boot 20:40: gate released at +6.7 s (lease 396 ms), libs loaded at +33.8 s, **carplay_bridge_ready at 20:42:53**. Native installed-pinned (9), endpoint armed, SystemUI and AppList refreshed.
- Next: a CarPlay session with a route, to see whether the cluster map gets frames (Rafael's display-type-111 hypothesis). The HUD for CarPlay tokens is still open. The AVM session is waiting for a ~15 min car slot (MAPA 3D, Impulse Home only).

### Update 2026-11-27 20:58 — CarPlay map reaches the native grant

- f1e0915d: the CarPlay map's safetyUiClear now uses the shown-warning condition (active and not dismissed), like the AA map window. syncAaClusterMapWindow re-checks CarPlay eligibility. Before, the persistent belt/TPMS warning kept it at SAFETY_UI_ACTIVE.
- With the bridge READY plus an Apple Maps route: eligibility ALLOWED → clean_map_request → endpoint accepted → GRANT_FAILED. 70d7ddca records the grant error: the second attempt (20:53) got `IllegalStateException: Native runtime activation failed: 6`, which is HookInstallResult.registrationUnavailable (activeApiOwner still set).
- live_surface_activation.cpp keeps the owner only for installed(8), alreadyInstalled(9) and publicationFailedPinned(7), and Java accepts only 8, so the first attempt (20:50, error not recorded) most likely returned 7. That fits Rafael's hypothesis: the secondary display (type 111, "impulse-navigation-v1") cannot be published into a CarPlay session that started without it. Unconfirmed. After that, grants fail with 6 until the CarPlay host restarts.
- Next: reboot, then connect CarPlay with a route. The first grant now logs carplay_clean_map_grant_error. If it is 7, the fix is to request or advertise the cluster display once the bridge is READY and before the iPhone session starts (the AA pattern), not when navigation begins.
- Also open: HUD for CarPlay tokens (DEPART shows a flag, no street).

### Update 2026-11-27 21:22 — bridge timing at boot: 2 of 7 READY; the 10 s gate is the limit

Boots tonight, with the fix each one led to:

| Boot | Result | Fix |
|---|---|---|
| 20:29 | libs at +36.8 s, lease lapsed | b952f162: fast post-release renewal |
| 20:40 | **READY** | |
| 20:57 | first post-release sample was the slow one | fcce3686: first sample host-only |
| 21:02 | release timed out; the fresh-lease wait ate the budget | 7f23b997 |
| 21:08 | lease lapsed; telnet samples take seconds at load 15 | a2a601e9: Shizuku host check |
| 21:14 | 34 renewals, but inline full probes left a gap | 6fe46339: watcher thread |
| 21:19 | load 18.7: a challenge root command timed out before resident_armed, at +9.1 s | |

The remaining limit is the patched TsCarPlayService's 10 s onCreate hold (Rafael's smali, md5 pinned). Injection takes 3–5 s on a loaded boot, and the OEM libs load anywhere from 1.5 to 30 s after release.

Options (owner's call):
- (a) a longer hold (≤ ~15–18 s, below the 20 s service-start timeout) in a re-patched service APK;
- (b) defer the patch-manager reload (and so the cold attempt) until boot load settles, at the cost of an unpatched CarPlay early in each drive;
- (c) keep the current code (READY on some boots).

The map grant after READY is also unproven: status 6 seen, 7 suspected (see 20:58).

### Update 2026-11-27 21:35 — how a working CarPlay cluster implementation does it

Static study of an existing working CarPlay-cluster implementation on this head unit (public release APK, read offline only; none of its code or binaries are copied here):

- **Early bind mount before com.ts.carplay forks.** Its root helper runs at ~11.4 s, CarPlay forks at ~13 s. The mount covers a patched TsCarPlayService.apk plus the stock lib/arm64 dir with one extra native helper library, and an empty oat dir; the dalvik-cache entry is cleared. The mounted APK carries the stock file's mtime (otherwise a PMS rescan fails "Signature mismatch for shared user" and wipes CarPlay), and the stock APK sha256 is checked before mounting.
- **Loading.** The patched service adds a tiny loader dex that calls loadLibrary on the helper at process start. The helper's constructor reads a hook mask from a /data/local/tmp flag file (an empty mask once broke every session).
- **Display advertisement.** The helper hooks the AirPlay info-array builder (AirPlayInfoArrayAdd{Main,Alt}ScreenDisplay[WithViewAreas]) and advertises an alternate display at session setup (size, mm, fps 30/60). The phone then streams that display separately; the helper forwards it to the app and can ShowUI/ForceKeyFrame/ViewAreaUpdate.
- **Consequence for our bridge.** Our secondary display ("impulse-navigation-v1", type 111) is only added at Surface-grant time, mid-session, after the phone has read the display list. That matches the native grant failure (6 after a pinned 7) and Rafael's .153 zero frames. The Frida cold attach also races a 10 s gate that loaded boots miss (2/7 READY tonight).
- 16 s gate APK built and verified but **not** embedded or installed: TsCarPlayService gate const 0x2710→0x3e80 at dex 0x270f86 in ImpulseColdStartGate.awaitController, re-signed with the debug key; in the scratchpad (gate16). It would only raise the READY rate; the advertisement problem remains.
- Decision pending (owner): (a) re-architect to the early-mount + advertise-at-setup design, or (b) keep the Frida bridge and make it advertise display 111 from READY, which still needs READY before the phone connects.

### Update 2026-11-30 19:25 - CarPlay helper stage 1 on the car; hotspot sharing fixed

- Stage 1 (docs/architecture/carplay-early-mount-cluster.md) mounted by hand and validated without a phone: helper loaded in com.ts.carplay (pid 29996), all import slots found, nothing rewritten, no crash. Sources: scripts/carplay-cluster-helper/impulse_cp_cluster.c (fcc7b2d1), scripts/carplay-patches/patch_cluster_helper_loader.py. Undone by a reboot. NOT embedded in Impulse. The Frida bridge pref is OFF on the car (since 11-27), its gate property is empty.
- Open on stage 1: the owner checks CarPlay with an iPhone on this host. Then stage 2 (advertise the alternate screen; mprotect the RELRO page).
- scripts/Share-Internet-And-Connect.ps1 (a85585cc here; same edit uncommitted in the main checkout, where the owner runs it): the car had a 155-byte stub of share_internet.sh, the Telnet presence check matched its own echo, dnsmasq had no forwarders (Android chose the dead vlan13 upstream). Now md5-checked, DNS DNATed to 8.8.8.8, success only from the car's own line. The car's uplink to the `seek` phone hotspot (2.4 GHz ch 1) is itself intermittent.
- Still open: HUD for CarPlay turns (DEPART), D0 projection size above the bottom bar (owner, 11-27), grey CarPlay video on reopen, CarPlayPatchManager mount without stock mtime, gate16 APK parked in the scratchpad.

## CarPlay cluster helper stage 2 — 2026-11-30 (integration/carplay-v10, local)

- Files: `scripts/carplay-cluster-helper/impulse_cp_cluster.c` (stage 2), `impulse_cp_shim.c` (loader in
  place of libcarplay_jni.so, no APK change), `mount_test.sh`, `docs/architecture/carplay-early-mount-cluster.md`.
- Finding: the OEM stack never lists `altScreen` in `enabledFeatures`, so the phone ignores any second
  display. The helper adds it plus the display, and keeps type-111 streams away from the OEM decoder.
- Correction: stage 1 was never validated with a phone. CarPlayPatchManager put b61f0e4d back at 19:22:53
  (ForegroundService recreated) and restarted the host without the helper.
- Validation: off-process smoke on the car (real OEM libs, mock stack, shim), 0 failures. Not mounted in
  CarPlay: the car was in gear. Next: parked, `mount_test.sh on`, connect an iPhone with a route, read
  `status.log` and `alt.h264` (root).
- Risk: the helper runs in the system-uid CarPlay host. `mount_test.sh` rolls back if the host is unhealthy;
  a reboot undoes the mount.
- Noticed, not investigated: today's log has 400 `webview_watchdog_reload` events, all card 3 / screen
  aircon, one every ~15 s since 18:11 (11-28 had 7 on card 3).

### Update 20:25

First run with an iPhone (20:06-20:14): the session looped, because the display was listed without the
feature; the phone did not offer altScreen. Helper removed, CarPlay stock. The fix (feature first, variant
ladder, automatic shut-off, request log) passes the off-process tests on the car (0 failures) and is not
mounted. No iPhone session has started since the removal. Next: owner's OK, `mount_test.sh on`, connect.

### Update 20:40

The iPhone accepted the display and streams a clean 1920x720 map (stage 2 proven). Stage 3 (forward,
decode, draw on D3) is written: `CarPlayClusterVideoHost/Decoder/StreamProtocol`, helper stage=3. Build ok;
1042 unit tests, 11 known Windows-only failures; off-process helper tests 0 real failures. Not installed.
Next: install Impulse + helper stage 3 (parked), then the mount at boot (stage 4).

### Update 21:05: the CarPlay map draws on the cluster

Installed 20:51 (parked): Impulse with CarPlayClusterVideoHost + helper stage 3 by manual mount (a reboot
removes it). Live 21:03:58 with an iPhone and Apple Maps. Fixed: avcC/key-frame restart loop. In the tree but
not on the car: a main-screen restart inside a healthy session no longer counts as a short session. Unit
tests 1043, the 11 known Windows-only failures. Next: stage 4 (mount at boot), drive test, AA handover.

## CarPlay cluster helper stage 4, map layout, D0 safe area — 2026-12-01 (integration/carplay-v10, local)

- Files: CarPlayClusterHelperManager, assets/carplay_cluster (2 libs, script, SHA256SUMS), build.sh, helper
  (safe areas, crash guard), CarPlayPatchManager hooks, CarPlayClusterVideoHost fades, bridge default off.
- Validation: assembleDebug; 1046 unit tests, the 11 known Windows-only failures; Python guards 57/16
  POSIX-only (same as before). NOT on the car: helper off-process tests, boot mount, fades, D0 safe area.
- The car rebooted after 2026-11-30 21:10 (IP .155), so the manual mount is gone. The AVM session asked for
  ~15 min of car time; only the owner frees the car.

### Update 2026-12-01 19:25

Off-process helper tests on the car: 0 real failures (main safe area, map safe area, ladder, crash guard). Installed
19:23 (parked): Impulse mounted the helper itself (CPCL_MOUNTED), replaced the idle host once, hooks installed, the
start counter cleared after 20 s. Pending: a head-unit reboot (boot mount), an iPhone session (fades, safe areas, D0).

### Update 2026-12-01 19:55

Boot mount proven (reboot 19:29). Map live with AA fades and safe area; main safe area accepted. Fixed in the
tree, not installed: inset 41 instead of 60 (view 700 for 720 lines); the live config on the car was set to 41.
Open: owner's choice on the smaller 2x CarPlay UI, drive test, AA handover, card changes.

### Update 2026-12-01 19:55 (second)

Owner report: CarPlay grey/partial on D0 after coming back to it, and the dock shows the phone-link icon while
CarPlay is in the background. Written, not installed: the helper asks for a main-screen key frame after each
CarPlayScreenInit (300/1000/2500 ms), and the dock follows CarPlayNavigationMonitor's session. Not checked in
the car: the hook on libCarPlayAPI (run the jni smoke before installing), and whether the key frame cures it.

### Update 2026-12-01 20:05

Installed 19:55 (5c751c39): hook on CarPlayScreenInit active in CarPlay (jni smoke passed). Three reopens on D0
asked for key frames (rc=0); the one captured (19:58) was clean, and the picture ends at y=660 (inset 41). Not
exhaustive. Found: the update reload dropped a connected iPhone; fixed in cbf46949, not installed. Cherry-picked
the AVM session's 4a1c7c58 (hub MAPA widget from CarPlay): reviewed, unit tests only, never on a car.

### Update 2026-12-01 20:12

Installed 20:08:50 (1eb35b30 tree: cbf46949 + hub map 643875bd). CarPlay host kept (pid 19263, session active), D3
map live 10 s after Impulse restarted, dock shows CarPlay with Home in front, map also on card 1 graphs. Hub map
stream published as available (-> 1). Not checked: a MAPA widget on screen (-> 2), driving, AA handover.

### Update 2026-12-02 13:20 (read-only checks)

- MAPA widget with CarPlay: not testable today, the phone session is Android Auto (widget shows the OSM map).
- TBT host card "frost": by design (ec5e0f9b, tbt-host-card.md 6.1) a static noise texture plus tint; a CSS
  backdrop blur never reaches the native map layers under the WebView. A real frost over the map needs a native
  blurred copy of the map under the card (proposal, not built).
- system_server OutOfMemoryError in rikka.shizuku.Jj.run: 6 crashes, all in the boot of 12-01 05:30 (first
  +2.5 h, then about every 75 min). None in later boots, none of which ran that long. Impulse runs about 155
  Shizuku commands per minute (ShizukuCmdStats: am stack list, dumpsys activity/audio). Lead, not proven: a
  per-command leak in Shizuku's server-side stream reader. Heap over 5 min (15-24 MB) shows GC noise, no trend.

### Update 2026-12-02 13:45

Native frost under the TBT card over the AA/CarPlay map: `ClusterCardFrost` (+ frostSource() in both map
hosts, projector wiring), design in tbt-host-card.md §10. Build ok, 1049 unit tests with the 11 known failures.
Not installed; the car's session today is Android Auto, which exercises the transform path.
## Backlog de configurações (nav / AA / CarPlay / A/C) — 25/11/2026

Só documentação; nenhum código alterado. Notas do owner para tocar depois, com o
mapeamento de código em `docs/handoff/BACKLOG-CONFIG-NAV-AA-CARPLAY-AC-2026-11-25.md`:
remover "Mover navegação para o cluster ao iniciar"; renomear/reposicionar
"Navegação do Android Auto no painel" (não é só texto: hoje só gateia o curva a
curva do tema); inventário de outras opções AA/CarPlay; remover o toggle "A/C pelo
Haval H6 3D" mantendo API; nova opção para manter o app de A/C do carro desativado.
Riscos: 4a muda o contrato da API do viewer; 4b perde a aba de A/C da nav-bar.
Comandos: só leitura (grep/sed). Testes: nenhum (não aplicável).

## Configurações nav/AA/A-C — implementação parcial — 27/11/2026

Itens 1, 4a e 4b do backlog implementados (detalhes e decisões no topo de
`docs/handoff/BACKLOG-CONFIG-NAV-AA-CARPLAY-AC-2026-11-25.md`). Item 2 aguarda decisão.
Arquivos: DisplayAppLauncher.kt, HvacPanelSuppressor.kt, HvacSuppressionPolicy.kt (+teste),
ServiceManager.java (guard do resume), StealthModeManager.kt, SharedPreferencesKeys.kt,
ViewerClimateBridgeService.kt, BasicSettingsScreen.kt.
Riscos: auto-start de AA/CarPlay passa a abrir no D0; viewer ganha a entrega do A/C sem
toggle; com 4b ligado a aba de A/C da nav-bar não abre. Sem teste no carro.
Comandos: gradlew :app:assembleDebug, :app:testDebugUnitTest (814, 1 falha pré-existente
de hash CRLF em SteeringWheelNativeConfigSourceContractTest). Nada commitado.

## Item 2 do backlog — 30/11/2026

CLUSTER_SHOW_NAVIGATION controla curva a curva e mapa no D3. v10: AaClusterDemandPolicy (+teste),
AndroidAutoClusterController, TelasScreen, SharedPreferencesKeys, ThemeBridgeImpl (comentário),
HvacPanelSuppressor (reconcile). CarPlay: worktree haval-carplay-nav-toggle. Nada commitado; sem
carro nem validação visual. v10: assembleDebug ok; 817 testes, 1 falha pré-existente (CRLF).
Próximo: instalar e testar no carro; juntar a parte CarPlay quando integration/carplay-v10 entrar.

## Barra inferior v2 "Grande" (90 px) e timeout de popups — 01/12/2026

Pref `bottomBarSize` (normal/large, padrão normal), só v2; em Configurações e no painel ⇅ da barra,
aplicada ao vivo. Altura e overscan em `utils/BottomBarGeometry.kt`: valores salvos seguem relativos à
barra de 60; a Grande soma 30 uma vez (depois do 3x de apps restaurados). Barra oculta mantém a faixa
de toque de 40. Tamanhos do layout em `V2Metrics`/`largeV2Metrics`; tile do app 72→56 conforme a quantidade.
Popups de ventilação/A-C, modos e HUDs de temperatura/volume fecham após 5 s sem toque (`PopupIdleTimeout`);
os HUDs continuam saindo 1 s após soltar.
Arquivos: BottomBarService, BottomBarUI, BottomBarV2Components, BottomBarState, SharedPreferencesKeys,
BasicSettingsScreen, DisplayAppLauncher, StealthModeManager, BottomBarBootReceiver + testes.
Riscos / conferir no carro: AA D0 em 1920x630 (toques, achatamento 12,5%), CarPlay D0 (30 px a mais sob a
barra), Impulse Home, YouTube, ocultar/mostrar a barra; app com override redimensionado pelo Impulse pode
guardar a faixa extra ao ocultar (comportamento que já existia com o overscan salvo).
Comandos: :app:assembleDebug, :app:testDebugUnitTest (825, 1 falha pré-existente CRLF),
BottomBarRenderTest no emulador (5 ok). Sem teste no carro.

### Update 2026-12-02 14:20: merged into v10 and pushed

origin feature/new-screen-enhancements-v10 = 5c889981 (fast-forward from 9bd2a061): local v10 up to e119ed2d plus
this branch. Conflicts: v10's single cluster navigation switch (new key) kept, host TBT settings kept; AA map
= v10 demand policy && navigation owner; stream hub keeps the CarPlay source; GlFanout camera BGR + CarPlay
branch. 1061 unit tests with the 11 known failures; CarPlay guards unchanged by the merge (127 run, same
failures before and after). The car runs the 13:47 build (frost) without 481247c5/e119ed2d/the bar option.
Frost on the car (13:48, CarPlay day map): soft blur under the card confirmed by screenshot; cost not
separable from gfxinfo (31% janky frames over 40 s for the whole app, no baseline).
Main checkout's local v10 is behind origin: fast-forward it when no session is editing there.

### Update 2026-12-02 18:55

Installed the merged v10 build (code of 5c889981) at 18:52:25, parked. The boot of 18:02 mounted the helper
by itself (CPCL_MOUNTED, one host reload); the install found it in place (CPCL_ALREADY) and kept the host.
No crash. Not checked: an iPhone session on this build, the camera at full rate/resolution.

## Cluster navigation switch: single switch and CarPlay gate (v10) — 2026-12-02

- Files: navigation/CarPlayClusterController.kt, ui/components/TbtCardSection.kt, ui/screens/TelasScreen.kt and docs/handoff/BACKLOG-CONFIG-NAV-AA-CARPLAY-AC-2026-11-25.md.
- Behaviour: CLUSTER_SHOW_NAVIGATION (default ON, new key) now gates the AA map, the CarPlay map and the TBT card. The only switch for it is in Telas "Exibição do cluster".
- Commands: `gradlew :app:assembleDebug :app:testDebugUnitTest -x installCarPlayAgentDependencies --continue`. The build passed. Tests: 1061 ran, with the same 14 failures as the baseline.
- Risks: not validated on the car. Turning the switch off while CarPlay is streaming should detach the map through reconcile("setting").
- Next: install on the car and check AA and CarPlay with the switch on and off. Delete the superseded branch and worktree feature/cluster-nav-toggle-carplay once the owner OKs it.

### Update 2026-12-02 20:05 (read-only investigation: steering keys, WARN dismiss, Shizuku OOM)

- Steering volume + BACK dead after installs: ROOT CAUSE PROVEN. `com.beantechs.inputservice` writes its per-scene key
  maps (`key_default_scene`, ...) into its own cache dir (ACache) only in `InputServiceApplication.onCreate`, and
  re-reads them on every key (`InputController.injectKeyEvent`). `/data` is 92% full (905 MB free; `/data/local/tmp`
  holds 2 GB of old APKs/traces), so `adb install` makes installd trim app caches: at 18:51 it emptied the cache of
  inputservice and ~12 other apps. From then on every key is received (logcat `BeanInputService ... s1={2006,1}`,
  2006 = METER_BACK) but maps to nothing: no volume, no BACK to Impulse (no `cluster_input_key` after the 13:47 and
  18:52 installs). The 19:56 WARN report is this. Recovery: reboot (or restart the inputservice process).
- Shizuku server OOM (`rikka.shizuku.Jj.run`): MECHANISM PROVEN IN CODE, not measured. Shizuku 13.6.0 r1086
  RemoteProcessHolder (`Fl`) links a DeathRecipient to the client's long-lived IShizukuApplication binder on every
  `newProcess` and never unlinks, so each command's holder + java.lang.Process stays reachable until Impulse dies.
  ~160 cmds/min (am stack list, dumpsys activity/audio); heap growth limit 96 MB; Jj.run is only where the 8 KB
  transfer buffer allocation fails. Fix belongs in Impulse: stop forking per command (binder calls via
  ShizukuBinderWrapper for the pollers, one persistent shell or a UserService for the rest).
- No code changed. Commands: adb/telnet reads, kill -3 of inputservice (stack dump only), apktool of the OEM
  inputservice and Shizuku APKs in the scratchpad.

### Update 2026-12-02 20:17: /data cleanup and reboot (owner approved)

Deleted from /data/local/tmp only the stale test APKs (impulse-*, viewer-*, havalh6*, h6-introfix), sys.trace,
sched.trace, v2all.log, abtest.log.1. Kept frida binaries, osm.tar, impulse_ce.tar, aa_patches, carplay_patches,
tailscale, themes, scripts. /data 92% -> 77% (2.4 GB free). Rebooted 20:10:25; inputservice ACache rebuilt
(18 key-map files at 20:10). After the reboot the car is on the home LAN at 192.168.1.69 (the PC left the
SoftAP). Steering keys not yet pressed/checked on this boot.

### Update 2026-12-02 20:20: bottom bar Grande at 80 px, wider normal gaps, "Configurações" shortcut

- Grande (v2 large) is now 80 px, not 90. The owner chose it from emulator renders at 70/75/80/90
  (BottomBarRenderTest#renderCandidateHeights). The large sizes still come from the 90 px design;
  largeV2Metrics blends each size between it and the normal bar by height. Fonts round to whole sp, because
  half sizes made Michroma's "ENVIAR" read "ENMAR". Overscan follows automatically: +20 px for Grande, AA at 1920x640.
- Normal v2 dock gap is 12 dp (was 10). 14 would push out the dynamic slot with 7 pinned apps (new unit test).
- In the apps popup, the "Ajustes" shortcut is now "Configurações" with the GWM logo.
- Files: utils/BottomBarGeometry.kt, models/BottomBarState.kt, ui/components/BottomBarV2Components.kt,
  ui/components/BottomBarUI.kt, BottomBarGeometryTest, BottomBarV2LayoutBudgetTest, androidTest BottomBarRenderTest.
- Commands: `gradlew :app:testDebugUnitTest -x installCarPlayAgentDependencies` (bar suites all pass;
  CarPlayBootstrapRootTest, CarPlaySafetyPublicationGateTest and SteeringWheelNativeConfigSourceContractTest fail
  the same without this change: /bin/sh and CRLF on Windows), `gradlew :app:assembleDebug` passed, and
  BottomBarRenderTest ran 6/6 on emulator hudtest.
- Build note: on Windows `installCarPlayAgentDependencies` cannot start `npm` (Gradle Exec needs npm.cmd), so builds
  need `-x installCarPlayAgentDependencies` while node_modules exists. Not fixed.
- Risks: not checked on the car (AA at 640, CarPlay D0, hide/show). Popups keep their normal size above the taller bar.
- Next: install on the car, check Grande + normal with 7 apps, and check AA above the bar.

### Update 2026-12-02 19:40: Impulse CPU with the CarPlay map (measured, not fixed)

Build 13ada156 installed 19:26. 30 s sample, CarPlay map live on D3, Impulse Home in front with camera + map
widgets: Impulse 26.7 s of CPU in 29.8 s (about 89% of one core). Per thread: impulse-streams 18.6% (GL fan-out for
the widgets), RenderThread 16%, main 10%, Chrome_InProcGpu 9.6% (theme WebView), Adreno driver threads 8.9%,
impulse-cam-reader 5.2%, hwuiTask1 3.8%, CarPlayClusterLink 2%. The app's windows drew 16 frames/s.
Lead: each map frame on the D3 TextureView redraws the projector window (RenderThread + WebView functor);
the frost's getBitmap at 5 Hz also goes through RenderThread. Not yet separated by an A/B.

### Update 2026-12-02 20:02: first A/B with the perf switches (87090b39 installed 19:56)

25 s per run, CarPlay map live, % of one core (Impulse total / RenderThread / adreno / surfaceflinger):
all on 21.6/5.9/1.5/6.3; frost off 20.9/5.1/0.8/6.7; widgets off 26.6; map off 14.9/0.9/0.1/27.4;
all off 26.2; all on again 53.3 (streams 14.2, adreno 5.9). Not controlled: YouTube was in front for the first
runs and Impulse Home's widgets appeared during the last ones (streams 0 -> 14%), so only frost (~1%) and the map
view (~6-7% in RenderThread + driver) are separable. surfaceflinger jumps from ~6% to ~27% at the third run for an
unknown reason (screen change on D0?). Rerun with Impulse Home in front for the whole series.

### Update 2026-12-02 20:08: A/B rerun with Impulse Home in front (camera + map widgets)

% of one core (total / streams / RenderThread / adreno): all on 54.5/13.6/6.8/5.8; frost off 44.0/11.8/3.9/4.8;
widgets off 39.3/7.4/5.1/1.5; map off 32.9/10.7/1.5/3.2 (YouTube was in front for this run); all off 30.0/6.3/1.4/0.2;
all on again 33.7/5.3/6.3/2.5. Same settings gave 54.5 and 33.7: the widgets' load varies a lot, so only the
direction is reliable. Reading: widget drawing ~6-8% in impulse-streams plus ~4% driver (texture uploads stay when
switched off, ~6%); the CarPlay map's window redraws ~5% RenderThread plus driver; frost 1-3% (its getBitmap goes
through RenderThread). Base without the three ~30%. surfaceflinger ~30% system-wide throughout.

### Update 2026-12-02 20:35: SurfaceView build installed, NOT verified

ea1c777a installed 20:30:46 (car rebooted ~20:10, IP .151; helper mounted at boot). No CarPlay session after the
install (carplay_session stopped), so the new map path, the frost source and the CPU saving are all unchecked;
the A/B run at 20:33 had no map and is not comparable (theme WebView GPU 20-34%, cause unknown). Next: with
CarPlay guiding, check surf_d3 screenshot, logcat CarPlayClusterGl errors, then rerun impulse-ab.sh. Not pushed.

### Update 2026-12-03 07:25: SurfaceView map VERIFIED on the car, CPU A/B

ea1c777a (installed 2026-12-02 20:30) with CarPlay guiding: map live on D3 at 07:20:47 ("map window=0,0,1920,720"),
SurfaceFlinger lists the new SurfaceView, no CarPlayClusterGl errors, screenshot shows fades, theme on top and the
frosted card. A/B 25 s per run (`smoke/ab.rt`), YouTube/Home in front, no widgets active, % of one core
(Impulse total / RenderThread): all on 18.2/2.0; frost off 13.2/0.9; widgets off 18.1; map off 12.8/0.7;
all off 13.1; all on again 19.3/2.6. RenderThread with the map fell from ~5.9 (TextureView) to ~2.0. The map itself
now costs little; most of the remaining ~5% is the frost (readback + ImageView invalidate at 5 Hz).
All debug.impulse.* switches set back to 1. Pushed to origin v10 after merging edad9788.
Next (optional): cheaper frost (lower rate, or capture only when the map frame changed); same SurfaceView path for AA.
### Update 2026-12-02 20:35: plan written (no code)
`docs/handoff/PLAN-BOOT-BACK-AND-SHIZUKU-2026-12-02.md`: pre-start BACK detection (needs one cold-boot trace to find
a warning-onset source first), Shizuku persistent-shell transport then binder reads for the 3 hot pollers, and an
inputservice cache watchdog. Measured on the new boot: 159 Shizuku cmds/min, ~100% from 3 DisplayAppLauncher helpers.

### Update 2026-12-03 07:20 — warn delay report (boot 06:32)
- inputservice ACache intact (files rewritten 07:15), /data cleanup holds → not the cache-trim failure.
- cluster-events-20261203: tirepress card 06:32:23 → first BACK reaching Impulse 06:35:22, cleared at once; belt card 07:00:13 → first BACK 07:00:44, cleared at once. No warning/BACK events 07:07–07:14.
- logcat had rolled (starts 07:13:51), so we cannot see whether earlier BACK presses reached the OEM inputservice. Next step: durable key trace (plan doc step 1) or pull logcat within 2 min of a repro.
- Side finding: `webview_watchdog_reload card=3 screen=aircon` every ~15 s all boot (162 since 06:32) — the theme heartbeat stalls on the aircon screen. Not investigated.

### Update 2026-12-03 — boot key trace (plan section 1, step 1) implemented
- New `app/src/main/java/.../diagnostics/BootPrestartTrace.kt` + `app/src/test/.../diagnostics/BootPrestartTraceTest.kt`.
- `ServiceManager.java`: new `onInputListenerRegistered(mode)` after both registrations → durable `input_listener_registered` + `BootPrestartTrace.captureOnceAsync`. Only change in that file.
- One Shizuku command per boot (`sh -c "logcat -d -b all -v epoch | grep -iE …"`), only if uptime < 5 min. No behaviour change.
- Build: `:app:assembleDebug -x installCarPlayAgentDependencies` OK in the shared checkout (the npm Exec task cannot start `npm` from Gradle on this Windows box: pre-existing). Unit tests could not compile in the shared checkout because a parallel session's in-progress UI work leaves `DriveModeBadgeTest`/`FanDragStepTest` unresolved; a clean-worktree test run then failed with "disk full" on the PC (C: 3.9 GB free), worktree removed. BootPrestartTraceTest has NOT run yet.
- Not committed, not installed on the car. Car test (owner): cold boot with a visible warning, press BACK before Impulse is up and again 3+ s later; then pull cluster-events and grep `boot_prestart|input_listener_registered`.

### Update 2026-12-03 07:40: Grande 75 px, adaptive dock gap, swipe DOWN closes an app, bigger app icons (installed)

- Grande (v2 large) is now 75 px (BottomBarGeometry.LARGE_HEIGHT_DP; it blends from the 90 px design).
  AA above it should be 1920x645.
- The standard v2 dock gap adapts (normalV2Metrics): 22 dp with few apps, narrowing to 12 dp with a full
  dock (7 apps + projection), always leaving room for the dynamic slot. The large bar keeps its own gap.
- App glyphs are 4 dp bigger (appTile - 10) inside unchanged tiles, so the dock width does not change.
- Closing an app is now a swipe DOWN on its tile (dockSwipeDownToClose), so a swipe up that starts on a tile
  reaches the bar's swipe-up action. Swiping down elsewhere on the bar still hides it.
- Built in a separate worktree (../haval-bar-build, HEAD + only these hunks), because Config Reorg had
  uncommitted work in the same files. Committed with git apply --cached; that work was left unstaged.
- Commands: `gradlew :app:testDebugUnitTest --tests "*BottomBar*" :app:assembleDebug -x installCarPlayAgentDependencies`
  passed. Installed on the car 07:39 (push + pm install -r -t), then `cmd package compile -m speed -f`.
  The car screenshot shows the bar up. Gestures and Grande are not yet tried by hand.
- Disk: C: hit 0 MB free mid-build. Stopping the hudtest emulator freed ~3.8 GB; 2.5 GB free after the build.
- Correction 07:45: the 07:39 install was cut from edad9788 and lacked ea1c777a (CarPlay SurfaceView). Merged
  origin v10 (6cda29d4) and reinstalled from it at 07:45:34 + compile -m speed.
- Next: owner tries swipe-down close, the gap, and Grande 75 on the car.

## Service on the main screen: swipe-up buttons and the cluster projection service — 2026-12-03

- Files: models/BottomBarState.kt (SwipeUpAction only), models/SharedPreferencesKeys.kt, services/BottomBarService.kt, ui/components/BottomBarUI.kt (performSwipeUpAction only), ui/components/ServiceChoiceButtons.kt (new), managers/ClusterServiceStartLatch.kt (new), managers/AndroidAutoClusterController.kt, navigation/CarPlayClusterController.kt, ui/screens/BasicSettingsScreen.kt and ui/screens/TelasScreen.kt. Test: models/ServiceChoiceTest.kt.
- Behaviour: the swipe-up options are now selector buttons, with Impulse Home first while it is installed. "Iniciar serviço na projeção no cluster" is in Telas, below the AA/CarPlay switch, and uses the same options (CLUSTER_PROJECTION_START_ACTION/_PACKAGE). It fires when the app is moved to D3, and once per trip when the AA/CarPlay cluster map starts.
- Commands: built in an isolated worktree that had only these hunks, with `gradlew :app:assembleDebug :app:testDebugUnitTest -x installCarPlayAgentDependencies --continue`. The build passed. 1067 tests ran with the same 14 pre-existing failures.
- Risks: not tested on the car. The chosen app can cover AA/CarPlay on the main screen when the map starts. An older build reads "impulse_home" as Impulse Drive. The main checkout is shared with other sessions, so stage hunks only. The C: drive ran out of space during one build.
- Next: on the car, test swipe up with Impulse Home installed and uninstalled, and the service start for AA and CarPlay on a trip.

### Update 2026-12-03 07:55: CarPlay card frost drawn by the GL renderer (5a883220, merged as 01767cae)

- Change: with CarPlay's map, ClusterCardFrost no longer reads a 240x90 copy back and redraws its ImageView at 5 Hz.
  It hands the card rectangle to CarPlayClusterRenderer.setFrost (Source.drawFrost); the renderer draws each new
  frame small into its texture and, inside the card's rounded rectangle, shows a 9-tap blur of it in the same
  pass. Android Auto (TextureView) keeps the ImageView path. Files: projectors/CarPlayClusterRenderer.kt,
  ClusterCardFrost.kt, CarPlayClusterVideoHost.kt.
- Commands: `gradlew :app:assembleDebug :app:testDebugUnitTest -x installCarPlayAgentDependencies --continue`:
  build passed; 1063 tests, the same 14 Windows failures (CarPlayBootstrapRootTest, CarPlayResidentProofTest,
  CarPlaySafetyPublicationGateTest, SteeringWheelNativeConfigSourceContractTest).
- Car: installed 07:52:10 (parked check in the script), merged with the bar session's 6cda29d4/5dc3ffcc so its
  bar changes stay. Map live 07:52:24. Frost proven by screenshots with debug.impulse.frost 0/1: the difference
  follows the map's edges and stops at the card's rounded border.
- A/B (Impulse's own app in front on D0, so the base is high: ~43%): total all_on 46.3 / widgets_off 43.3 /
  map_off 43.8 / all_off 43.2 / all_on_again 49.3; RenderThread 9.9 / 8.9 / 10.4 / 10.2 / 11.3. The frost and the
  map no longer show in RenderThread (before: frost off took RenderThread 2.0 -> 0.9 and total -5). The frost_off
  run (72%, streams 9.4) had widgets streaming and is not comparable. surfaceflinger ~17% with the map vs ~10%
  without: composing the map surface, outside Impulse.
- Risks: blur look differs slightly from the CPU box blur (not compared side by side by the owner).

### Update 2026-12-03 07:55 — install of the boot trace was overwritten
- 07:48 installed this checkout's APK (built 07:28, contains BootPrestartTrace). Verified on the car: `input_listener_registered mode=explicit` at 07:48:26.
- 07:52 the CarPlay session installed `haval-carplay-test` (integration/carplay-v10 @01767cae, APK 187402504 B, built 07:49) over it. That APK has NO boot trace (`grep -c boot_prestart_trace base.apk` = 0): my 3 files are still uncommitted here, and the other session committed its own work on v10 (489fc88e, e42f5342), which was merged into integration.
- Installed build is `status=speed`; inputservice ACache intact; /data 83%.
- To get the trace onto the car it has to be committed on v10 and merged into integration/carplay-v10 (the car build source), then built and installed from there.

### Update 2026-12-03 — one branch for all sessions (owner's decision)
- All sessions work in the main checkout on `feature/new-screen-enhancements-v10`; `integration/carplay-v10` (haval-carplay-test) and `bar-work` (haval-bar-build) are retired. Backups: `backup/v10-local-20261203`, `backup/integration-carplay-v10-20261203`, `backup/bar-work-20261203`.
- origin v10 = `35d5c014`: origin 6628165c + CarPlay frost (3683e308, c3f59c3d) + boot trace (35d5c014). The local duplicate e42f5342 (same code as 6628165c) was dropped. App code identical to the integration tip.
- Tests (run in haval-carplay-test, same app code): 1072, 14 failed = the known Windows-only CarPlayBootstrapRoot/ResidentProof/SafetyPublicationGate/SteeringWheelNativeConfigSourceContract; BootPrestartTraceTest 4/4.
- Main checkout: test compile fails on DriveModeBadgeTest/FanDragStepTest "Unresolved reference" although the built classes contain the functions. Not resolved; try deleting app/build/kotlin.
- The car still runs the 07:52 CarPlay build (no boot trace). Next: build v10 and install, then the owner's cold-boot test with a warning showing.
- Rules sent to the CarPlay and bar sessions: add only own files, small commits, `git pull --rebase` before push, build/install from v10.

### Update 2026-12-03 13:07: car runs v10 531112e9 (CarPlay session)

Installed the main checkout's debug APK (v10 531112e9: bar + settings + GPU card frost + boot trace) at ~13:05 via
`adb install -r -t` after the script read gear 3 / speed 0, then `cmd package compile -m speed -f`. Impulse
started 13:05:58; CarPlay session active 13:06:02, cluster map live 13:06:05; the D3 capture shows the map with
the frosted card. Helper mounted (CPCL_ALREADY), starts=0. Boot trace, bar and settings not checked by this session.


### Update 2026-12-03 13:10: Grande 70 px with the side groups moved in, narrower standard gap, WARN label alternates

- Grande (v2 large) is 70 px. Temperature and seat move inwards by up to 40 dp (largeSideInwardDp), taking only
  the room the current dock leaves. With 4 apps that is the full 40; a full dock gets little or none, so the move
  never costs a tile size or the dynamic slot. The dock computes it and publishes BottomBarState.largeSideInwardDp;
  the side groups glide to it (250 ms). Fan and volume sit halfway between centred and against the dock
  (fanVolumeTowardDock 0.5). Large-bar dock gap unchanged, as the owner asked.
- The standard v2 dock gap is now 12-16 dp (22 was too wide on the car).
- Minimalist 1.0.13: while a warning is up, the WARN label alternates 2 s "WARN" / 3 s "PRESS" + a back arrow
  (own inline SVG, not the Flaticon art). One setTimeout chain, stopped when the warning clears and in cleanup.
- Checks: bar unit tests pass (15 layout, 4 geometry); BottomBarRenderTest 6/6 on the emulator; Minimalist built
  (node --check ok). In the browser, window.control('warningActive', true) showed WARN at 0 s, PRESS at 2 s,
  WARN at 5 s, PRESS at 7.5 s; turning it off hides the label and clears the timer.
- Gotcha: a built theme served from a folder that also holds its theme.xml and images stayed blank in a
  plain browser; served alone it works. A preview artifact, not a theme bug.
- Minimalist 1.0.13 still needs publishing to the bobaoapae/preview catalog (netseek cannot push there).

### Update 2026-12-03 — Shizuku persistent shell (plan section 2, step 1)
- New `utils/ShizukuPersistentShell.kt` + `utils/ShizukuPersistentShellTest.kt` (11 tests); hook in `ShizukuUtils.runCommandAndGetOutputImpl`; `PerfSwitches.shizukuShell()` (debug kill switch `debug.impulse.shizuku_shell 0`). Details in the plan doc.
- Tests: full suite in the main checkout, 1084, 14 failed = the known Windows-only four classes. The main checkout's "Unresolved reference" test-compile error went away after deleting `app/build/kotlin`.
- Not on the car yet. Car checks: ShizukuCmdStats rate unchanged, `shizuku_shell_*` events in cluster-diagnostics (expect 2 starts per Impulse start), shizuku_server heap flat over 2+ h, kill shizuku_server mid-run → shells respawn (events show stopped/started), and AA/CarPlay top-app detection still correct.
- Boot trace: on the car since 13:07 (bar session installed v10 3adf87ef). Owner's cold-boot test still pending.


### Update 2026-12-03 13:35: WARN / PRESS label in every theme (bar session)

Commit f47edc0a, pushed to v10. Every theme with the red WARN label now alternates 2 s "WARN" with 3 s "PRESS" + a back-arrow icon, as Minimalist 1.0.13 does. It is one setTimeout chain, stopped when `warningActive` clears and in cleanup.
- **v1.0 Default 1.4.53:** bundled in the APK, so `res/raw/app.html` and `assets/Default/theme.xml` changed.
- **Legacy themes:** Basic 1.0.9, BasicLight 1.0.9 and Default 1.1.7, rebuilt from `source/noncontract/*` and copied by hand into `Themes/Basic/index.html`, `Themes/BasicLight/app_light.html` and `Themes/Default/{app,index}.html`. The noncontract `inline.js` copy to `source/app/...` always fails (stale path); that is harmless.
- **Skipped:** SportRed/SportRedLite have no source and are SHA-pinned by `validate_sport_themes.sh`; ApexGT has no WARN label.

Validation:
- `node --check` passes on every built module.
- In the browser, all four themes show WARN at 0.5 s, PRESS at 2.5 s and WARN at 5.5 s, and turning the warning off hides the label and clears `show-press`.
- BasicLight never runs its inline module in a plain browser (neither the HEAD build nor the new one), so it was tested by re-importing the module. Not a regression.

Not done:
- **No new APK is on the car.** The working tree holds another session's uncommitted projector refactor (ClusterMapRenderer rename), so no APK was built from it. The car's active Minimalist is already 1.0.13 with WARN / PRESS.
- **Catalog:** Minimalist 1.0.13 and the legacy themes still need publishing to the bobaoapae/preview catalog.
- **Correction:** the 13:07 block above says "car runs v10 531112e9"; the bar install at 13:07 was 3adf87ef.

### Update 2026-12-03 13:45: legacy themes reverted (bar session)

The owner said the non-contract themes don't need WARN / PRESS. deed9688 restores Basic, BasicLight and the legacy Default (sources and `Themes/`) to their state before f47edc0a; v1.0 Default 1.4.53 keeps it. ApexGT (v1.0, 1.0.21) has no warning label at all: it never subscribes to `warningActive`, so adding one would be a new feature, not a port.

### Update 2026-12-03 13:50 — first boot trace (reboot 13:43 by the CarPlay session, no BACK test)
- `boot_prestart_trace lines=7 firstLineElapsedMs=17186`, captured 1.1 s after `input_listener_registered` (uptime 18.6 s); shells started at 13:44:07.
- Lines: OEM `Its_IntelligentVehicleControlService` (IVC, pid 2521) logs at W `onDataChanged==> key: <car key>, value: <v>` and `onDataChanged send_package: <subscriber>, key ...` — here engine_oil_low_pressure_warning / oil_low_warning = 0 at 17.2 s, i.e. as Impulse subscribed. IVC is a candidate onset source; still unknown whether it logs warning changes before any app subscribes. No keyevent lines (nobody pressed keys).
- Still needed: owner's cold boot with a warning showing + BACK before Impulse.
- Shizuku shell: car rebooted 13:43 (and CarPlay session installed v10 8095b9ca + its uncommitted AA-map change at 13:37), so the server heap reset; memory loop restarted 13:46 (/data/local/tmp/shzloop.sh, 12 samples × 10 min, log shzmem.log). Before the fix: 23-24 MB post-GC after 21 min of Impulse uptime; after: 2.7 MB at 13:31, 3.5 MB at 13:45.


### Update 2026-12-03 14:00: Telas theme list fixes + Minimalist traction styles (bar session)

Commit f87cfae7, pushed to v10.

Telas:
- **Config dialog:** cards are keyed by theme, so an open config dialog no longer jumps to another theme when the downloadable catalog loads.
- **Settings list:** an installed theme now uses its own settings list, not the catalog copy's (which could be a different version).
- **Order:** the selected theme always leads the row.

Minimalist 1.0.14:
- **New setting:** `traction_icon_style` (Nenhum / Carro / Texto / 4x4) replaces `show_traction_icon`.
  - Texto shows FWD, RWD or AWD while driving, and REG while only recovering energy.
  - 4x4 shows only while both axles drive.
  - A stored "off" maps to Nenhum.
- **Fix:** `hide-traction-icon` was never cleared once set.

Contract extension, documented in THEME_GUIDE:
- **Tag:** optional `<optionImages>` on a combo. The dialog draws picture buttons, and animated WebP plays via ImageDecoder.
- **Older apps:** they ignore the tag.
- **Previews:** made by `scripts/make-traction-previews.py`, copied into `Themes/` by inline.js.

Validation:
- `assembleDebug` and the `*Theme*` unit tests pass.
- In the dev preview, every style switches, and the labels read AWD (with 4x4 on), FWD, RWD, REG, then blank.
- 1.0.14 is pushed to the car's theme folder.

Not done:
- **APK not installed:** the working tree still holds another session's uncommitted projector refactor, so the picture buttons and Telas fixes are not on the car.
- **Not seen on the car:** on the current APK the setting shows as text pills.

### Update 2026-12-03 13:55: Android Auto's cluster map in its own SurfaceView, GPU card frost (CarPlay session)

- Change: CarPlayClusterRenderer is now the neutral projectors/ClusterMapRenderer (thread name and a source
  rectangle as parameters; CarPlay passes "CarPlayClusterGl" and the panel, so it draws as before). In tee mode
  AaClusterVideoHost shows the map in a SurfaceView the size of mapBounds(): the GPU tee draws into a renderer's
  input (fanout.addLocalMapOutput), the shader does the left/right fades, the native-card edge fade, the 175 px
  shift + crop (streamRect) and the card frost. Without the tee, or if GL fails, the old TextureView path runs
  unchanged. No map fades (a transparent SurfaceView shows the car's cluster). debug.impulse.map/frost work for AA.
- Commands: `gradlew :app:assembleDebug :app:testDebugUnitTest -x installCarPlayAgentDependencies --continue`:
  build passed, 1084 tests, the same 14 Windows failures. The car APK was built in a clean worktree (v10
  8095b9ca + these files) so other sessions' uncommitted theme edits stayed off the car.
- Car: installed 13:37:33 (parked check), parked reboot 13:43:43. CarPlay map + frost still work after the
  rename (live 13:37:43). AA: log `CLUSTER map view=surface`; Android phone guiding at 13:49, D3 capture shows
  the map centred on the vehicle, left fade and the fade into the native card. Frost: with debug.impulse.frost
  1 vs 0 the edge energy in the card margins drops (8.98 -> 6.84) while the map below the card is unchanged.
- A/B (Impulse Home in front, its widgets streaming in the first four runs, so totals are noisy):
  RenderThread all_on 1.3 / frost_off 1.1 / map_off 1.1 / all_off 1.3: the AA map and frost no longer cost
  RenderThread. No AA TextureView baseline was measured (CarPlay's was ~5 % RenderThread).
- Risks: the AA map now appears/disappears without the 300 ms fade; not checked while driving or across a card
  change mid-route; non-tee mode untouched and untested here.

## Bar config popup and bar tweaks — 2026-12-03

- Files: ui/components/BottomBarConfigDialog.kt (new), ui/screens/BasicSettingsScreen.kt (the bar card's inline options moved into the popup), res/drawable-nodpi/bar_preview_*.webp (the real bar, cropped), androidTest ui/BottomBarConfigRenderTest.kt, ui/components/BottomBarV2Components.kt and BottomBarUI.kt (swipe up to close again, Normal gap -2dp, Grande temp +2sp and seat glyph x1.15), test BottomBarV2LayoutBudgetTest.
- Commands: built in throwaway worktrees with assembleDebug and assembleDebugAndroidTest. Full unit run: 1084 tests, only the 4 known failing classes, after the gap test was updated. Renders were made on the hudtest emulator (BottomBarConfigRenderTest, BottomBarRenderTest#render7Apps), and the emulator was stopped afterwards.
- Risks: not tested on the car. A swipe up that starts on a dock tile closes the app again instead of running the bar's swipe-up action. When the bar's look changes, regenerate the popup's bar pictures with BottomBarConfigRenderTest#renderRealBarsForPreviews.
- Next: owner checks on the car. The owner's message had an empty item 3, so ask what it was.

### Update 2026-12-04 00:40 — why BACK reaches the warning code late (investigation, no code)
- Path: inputservice binder thread → ServiceManager logs `cluster_input_key` → `dispatchServiceManagerEvent` → InstrumentProjector2 `eventListener` → `ensureUi` = post to the app MAIN looper → `cluster_input_key_projector` → `dismissWarnings()` (which reads System.currentTimeMillis() there, so lockout age and the next card's topSince are measured at handling time, not press time).
- Delay key→projector, 12-02..12-04, 39 pairs: median 3 ms; slow ones all BACK, all 2–6 min after a boot: 6310/4258 ms (18:52:31/33, main thread frozen: watchdog check itself ran 1.5 s+ late, missedHeartbeatMs=21520), 1540 ms (20:25:12, during a 1.37 s warning theme push), 541 ms (23:41:05, nothing logged), 270 ms (12-02 13:01).
- `webview_watchdog_reload` (725×/day on 12-03, every 15 s while the theme is visible) is NOT a reload: v1.0 Default/Minimalist never call `Android.heartbeat()` (only ApexGT does), and no `cluster_webview_loading reason=WATCHDOG_RELOAD` ever follows, i.e. `webView` is null where it fires. Log noise only; useful as a main-thread stall hint when missedHeartbeatMs > ~20000.
- Each BACK is handled by two projector instances (screen=main_menu and screen=unknown), each with its own warning state and lockout; at 20:25:13 one ignored and the other dismissed the same press. To review.
- Suspects for the main-thread stalls, unproven: WebView GPU alloc freezes (known), Shizuku commands run ON the main thread (ShizukuCmdStats `[MAIN]`: am stack list ~11/min, dumpsys activity, HvacPanelSuppressor pm/am) — with the new 2-shell pool a main-thread call can now queue behind two background commands (risk introduced by 8095b9ca; heavier at boot).
- Proposed next: (1) durable main-looper slow-message monitor (message >200 ms → target/callback + sampled main-thread stack); (2) shell pool: main thread never waits for a shell (tryLock only, else one-shot newProcess) + durable event when any caller waits >100 ms; (3) then the press-time fix for dismissWarnings.

### Update 2026-12-04: Minimalist 1.0.15, regen and RPM picture styles (bar session)

- `show_regen_icon` and `show_rpm_icon` (booleans) are replaced by picture combos, like `traction_icon_style`:
  - `regen_icon_style` (`regenIconStyle`): Nenhum, Estático (default, the old look), Dinâmico. Dinâmico pulses the REGEN label and the lit bars white → #3ee08a → white (1.4 s) while `powerState === 'regen'`. dashboardInfo.js toggles `.regenerating` on the indicator; the keyframes only apply under `.regen-style-dynamic`.
  - `rpm_icon_style` (`rpmIconStyle`): Nenhum, Dinâmico (default, the existing ring).
  - A stored `showRegenIcon` / `showRpmIcon` of false becomes Nenhum (`migrateLegacyIconSwitches`), unless a style was already chosen.
- Previews: `scripts/make-traction-previews.py` now also draws regen-{none,static,dynamic}.webp and rpm-{none,dynamic}.webp; the traction files came out byte-identical.
- Validated: `npm run build`; in the dev preview, classes and display for every style, `.regenerating` follows powerState, the animation runs only for Dinâmico + regen, and its colours at 0/350/700/1050 ms.
- Not done: not on the car, and not published to the bobaoapae/preview catalog (same as 1.0.14). The app picture buttons need f87cfae7 or newer; older apps show text pills.

### Update 2026-12-04 — main-thread stall monitor + shell no-wait rule
- New `diagnostics/MainThreadStallMonitor.kt`, started first thing in `App.onCreate`: a daemon thread pings the main
  looper every 100 ms; a ping pending >= 200 ms samples the main stack every 150 ms (max 8). Durable event
  `main_thread_stall` (stallMs, uptimeMs, startedAgoMs, samples, stack0..2 = "xN frames innermost first"), max 1/s.
- `ShizukuPersistentShell.run`: the main thread only takes a free shell; if both are busy it returns null (one-shot
  `newProcess` fallback). Events (max 1 per 5 s, with counts): `shizuku_shell_main_fallback`, and
  `shizuku_shell_wait` when any caller waited >= 100 ms for a shell (waitMs, onMain, command head).
- Tests: MainThreadStallMonitorTest (3), ShizukuPersistentShellTest +3 (acquire); build + those suites green.
- Read on the car: `grep -E "main_thread_stall|shizuku_shell_(wait|main_fallback)" cluster-events-YYYYMMDD.log`.
- Risk: monitor costs one tiny main-thread message per 100 ms; samples take `Thread.getStackTrace` only during a stall.

### Update 2026-12-04 07:15 — first on-car readings (26deb79e installed 07:13, speed-compiled)
- Monitor works. Startup stalls 07:13: 3.44 s in `ServiceManager.startClusterHeartbeat` (synchronized; main thread
  blocked on the ServiceManager monitor from `onServiceConnected`:955), 2.59 s `ProjectorManager.ensureProjectors`,
  1.85 s first WebView draw; later 221 ms = main thread itself running `am stack list`
  (`BottomBarService.isAndroidAutoMediaSessionReadyForDashboard` -> `DisplayAppLauncher.getStackList`), 646 ms a11y binder.
- Morning boot 06:32 (owner: "dismissed but another warning behind"): Impulse had 2 cards (door + tirepress) and the
  car's list had 2 (`Msg_IP_..._001`, `_007`), so the card behind is expected. 4 BACKs: 06:32:58.4 and 06:33:00.1
  ignored (door card re-appeared at 58.7 after the door toggled, lockout restarted), 06:33:01.98 cleared door,
  06:33:06.68 cleared tirepress. The DISMISS theme push took 1207 ms and the next BACK waited 1.23 s.
- Next: find who holds the ServiceManager monitor at startup; move main-thread shell calls off the main thread.

### Update 2026-12-04 07:35 — who holds the main thread at startup (investigation, no code)
Data: cold boot 07:20 (uptime 12-74 s) + app restart 07:13, all from `main_thread_stall`.
- **ServiceManager lock.** `ServiceManager.initializeServices` is `synchronized` and runs for seconds. `ForegroundService`
  starts it from two places: `backgroundHandler.post(shizukuBinderReceived)` (background) and
  `Shizuku.addBinderReceivedListenerSticky(this::shizukuBinderReceived)` with NO handler = main looper. At cold boot the
  binder arrives late, the sticky listener wins, so initializeServices runs ON MAIN (stall 2.6 s at uptime 21 s: one-shot
  shell read + queryBinder + dispatchAllData broadcasts). At 07:13 it ran on the background thread and main blocked 3.4 s in
  `onServiceConnected` -> `startClusterHeartbeat` (also `synchronized`) waiting for it.
  Also: `removeBinderReceivedListener(this::shizukuBinderReceived)` builds a new method ref, so it never removes anything (pre-existing).
  Fix proposed: sticky listener with `backgroundHandler` (API 13.1.5 has the overload, checked with javap), one listener field;
  `onServiceConnected` posts `startClusterHeartbeat` to ServiceManager's background handler.
- **Shell commands on main (steady state, likely BACK lag source).** `DisplayAppLauncher` `am stack list` / `dumpsys activity`
  / `dumpsys audio` called on main from: accessibility `onAppWindowChanged` (2.56 s at 55 s), `InstrumentProjector2.updateVirtualClusterVisibility`
  inside the ensureUi event listener (1.7 s at 30 s), `BottomBarService.isAndroidAutoMediaSessionReadyForDashboard` (Main coroutine,
  220-520 ms, repeats), `InstrumentProjector.onCreate`. Fix needs a cached/background stack snapshot — touches CarPlay/AA paths, separate.
- Others: 5.0 s WebView init blocked in `ConnectivityManager.getActiveNetwork` binder (28.7 s), 4.0 s BottomBar compose at 17.9 s,
  1.0 s `updateNativeMaskViews` decoding the background bitmap on page finish; D3 projector needed RETRY_1 (28 s).

## Fix: blank AA/CarPlay map on D3 after cb5b4259 — 2026-12-04
- Cause: `ClusterMapRenderer.drawQuad` set the `uSmall` sampler only while the frost was on, so `samplerExternalOES`
  and `sampler2D` both sat on unit 0 and every draw failed with GL_INVALID_OPERATION (0x502). Blank D3 map whenever
  the card was opaque. The 13:49 check missed it because that card was translucent.
- Fix: `uSmall` always points at unit 1 (texture 0 bound when there is no frost); GL draw errors are reported (max 3).
- Safety net in `AaClusterVideoHost`: 3 s after the surface turns on, if the renderer drew no frames while the tee
  is fresh, fall back to the TextureView path (`fallback reason=no_renderer_frames`).
- Durable trace (cluster-diagnostics): `aa_cluster_map` (view, surface, check, renderer_error, renderer_failed,
  fallback) and `aa_cluster_map_local` (added, add_failed, lost, first_frame) from `GlFanout`.
- Car 2026-12-04 07:24 (main-checkout build 00:59, which contains these files), cold boot, AA guiding, opaque card:
  `check rendererFrames=84 teeAgeMs=18`, no 0x502, map visible on D3 (screencap -d 4).
- Not checked: CarPlay map on D3 after the fix (same renderer); Impulse Home launch on projection; the D3
  `setAppDefaultDimensions` 280,0 1360x720 -> 0,0 1920x720 switch when the map goes live (theme behaviour, unchanged here).
- Files: projectors/ClusterMapRenderer.kt, projectors/AaClusterVideoHost.kt, streams/GlFanout.kt.
- Build: clean worktree `assembleDebug testDebugUnitTest -x installCarPlayAgentDependencies`: APK OK; 1127 tests,
  14 known Windows failures (CarPlayBootstrapRoot/ResidentProof/SafetyPublicationGate, SteeringWheelNativeConfigSourceContract).

### Update 2026-12-04: Grande bar — override pinned right, 6 apps at 55dp, 5 s popups (bar session)

- Grande (large v2) bar:
  - The override (SwapVert) button no longer drifts left with the inward shift. Its trailing space is fixed at the unshifted mirror of the Enviar/Trazer strip, and the shift goes into `overrideGap`, so the right temperature and seat mirror the left ones.
  - The dock holds one app fewer (6 + projection, or 7), via `LARGE_DOCK_APP_REDUCTION`. Tiles are capped at 55dp (`LARGE_APP_TILE_CAP_AT_90_DP` = 65 at the 90dp reference) and the gap is the blend + 1dp (11.5dp at 70dp). A full dock is 787dp (was 802). Apps past the limit stay in Telas but are not docked.
- Popup timeouts: tapping temperature or volume used to close the swipe HUD after 1 s, and the fan's AC menu after 5 s. They now all use `POPUP_IDLE_TIMEOUT_MS` (5 s), and so do the classic bar's vertical sliders (was 3 s). The 1 s close after a swipe/drag is unchanged.
- Validated: `BottomBar*` unit tests in a clean export (104 tests, 0 failures, including the new `largeBar_overrideStaysAtTheRightEdgeWhileTemperaturesMoveInward`).
- Not tested on the car.

### Update 2026-12-04 07:45 — startup off-main fix (c00c58cf, pushed; NOT on the car yet)
- `ForegroundService`: sticky Shizuku binder listener registered with `backgroundHandler`, one `binderReceivedListener`
  field used for add and all 4 removes (old fresh method refs never removed anything).
- `ServiceManager.onServiceConnected`: posts `startClusterHeartbeat()` to `backgroundHandler` (checked: initializeServices
  never waits on that handler, so no deadlock).
- Build green; no unit tests exist for these classes. Install failed 3x at 07:38-07:45 (adb write failures, a pushed file vanished
  from /data/local/tmp) while the CarPlay and Config Reorg sessions were active on the car; retry later.
- Verify after a cold boot: no `main_thread_stall` with `ServiceManager.initializeServices` / `startClusterHeartbeat` in stack0;
  `input_listener_registered` still logs and the cluster heartbeat still starts.


## Bar setting round 2 and Telas TBT title — 2026-12-04

- Files: ui/components/BottomBarConfigDialog.kt, CommonComponents.kt (SettingItem.headerAction), SettingsRedesign.kt (header action, alwaysShowCustomContent), ServiceChoiceButtons.kt, TbtCardSection.kt, ui/screens/BasicSettingsScreen.kt, models/BottomBarState.kt, services/BottomBarService.kt (version default only), test ServiceChoiceTest, androidTest BottomBarConfigRenderTest, renders in DOCS/handoff/bar-renders/ui/.
- Moderna is now the default for installs with no stored bar version. Lista de apps Haval is hidden as a swipe-up/cluster-service option unless it is already the stored choice.
- Commands: assembleDebug + assembleDebugAndroidTest + testDebugUnitTest --tests *ServiceChoiceTest* (isolated worktree, -x installCarPlayAgentDependencies, because npm ci fails offline; node_modules copied from the main checkout); emulator hudtest renders.
- Risks: not tested on the car. Animated previews use infinite transitions, but only while the popup is open.
- Next: the bottom-bar session hoists the dialog for its "Configurar barra" link. Details in DOCS/handoff/BACKLOG-CONFIG-NAV-AA-CARPLAY-AC-2026-11-25.md.

### Update 2026-12-04 12:40 — BACK on a revealed card: car does NOT restart its cooldown (evidence, no code)
- Boot 12:31: Impulse cards seat belt (top) + tirepress; car list 001+007. BACK 12:31:25.9 (handled +0.44 s, main busy in
  getStackList) dismissed belt; BACK 12:31:27.5 ignored by Impulse (tirepress top 1.51 s < 2970) but the car cleared its
  second popup -> owner saw car clear, Impulse WARN left. Same shape as 2026-12-03 23:41. Only 2 BACKs reached Impulse
  (listener at 19.1 s; prestart trace saw no key lines).
- Root: `ClusterWarningPolicy.dismissLockoutOnsetMs` = max(keyOnset, cardTopSince), added in d1908502 (Sep 16, no measurement)
  for "door closes by itself, buried belt revealed". Proposed (awaiting owner OK): revealed-by-BACK -> key onset only;
  revealed by the top card clearing itself -> keep re-arm; measure against the press time (cluster_input_key) not handling time.
- Install of c00c58cf: still not on the car. Retry at ~12:35 failed (`device offline`, car likely switched off). Reboot cleared
  the vmdl tmp dirs; /data/local/tmp/impulse.apk (176 MB, 07:44, owner unknown) still there.

### Update 2026-12-04 12:45 — door tests 12:37-12:38: dismissed belt card re-armed by the door (evidence, no code)
- c00c58cf IS on the car: install landed 12:39:14 (adb printed "device offline" at the end); speed-compile started ~12:44.
- 3 door-open rounds (12:37:50, 12:38:02, 12:38:21). Each time the door card rose, `ClusterWarningPolicy.cardsToRearm`
  re-armed the already-dismissed belt card (`car.basic.seat_belt_warning={1,0,0,0,0}` standing since boot), so Impulse
  showed door + belt (cardsShowing=2). Owner: the car showed ONLY the door warning. Result: extra BACKs for the belt
  (54.43 ignored by the revealed-card lockout, 57.32 accepted), and in round 3 closing the door left the belt card and WARN
  up (12:38:28 door telemetry pushed active=true) until BACK at 12:38:34.
- Door lockout itself matched: presses at 1.29 s and 2.64 s ignored, 3.63 s accepted (car needed 3 presses too).
- Conflict: cardsToRearm cites 2026-09-13 (belt card back after door open/close). Today contradicts it for a belt vector
  standing since boot with the car parked. A confirmar with the owner which case the car re-queues; candidate fix = add the
  belt card to `cardsTheCarDoesNotRequeue` (like tyre, 2026-10-19), or re-arm only cards whose lamp is lit.
- Owner parked the BACK timing fix ("keep this in mind"); evidence for it is in the 12:40 note.

### Update 2026-12-04 12:50 — owner test: door + belt are ONE card on the car
- Owner: door and belt show in the same car card; one BACK dismisses both; closing the door leaves a belt-only alert;
  with belt dismissed, opening the door shows door+belt again in one badge and one BACK clears both.
- Impulse has them as two cards (`warningCardGroups` has belt and tyre/oil groups, door alone), hence the extra BACKs.
  Log 12:42:20-12:43:54 shows the two-card stacking (cardsShowing=2, door over belt).
- Proposed fix (awaiting OK): add `car.ipk_light.door_warning` to the belt group (card id stays `car.basic.seat_belt_warning`,
  min of the set, so saved prefs keep working; card ids never reach the theme); and when the door key rises 0->active while
  that card is dismissed, re-open the card (only the door key: the belt lamp blinks ~1 Hz and must not reopen it).
  This supersedes the "belt re-armed by door" candidate in the 12:45 note (re-show is right, a separate card is not).

### Update 2026-12-04 13:05 — door + belt one card (implemented)
- `ClusterWarningPolicy.warningCardGroups`: `car.ipk_light.door_warning` joined the belt group (card id stays
  `car.basic.seat_belt_warning`). New `reopensDismissedCard(key, prev, new)`: only the door going inactive->active.
- `InstrumentProjector2` telemetry handler: reads the previous value before `trackWarningOnset`; a door opening while the card
  is dismissed un-dismisses it, persists, logs durable `cluster_warning_card_reopened` (warningCard, key, value), and runs
  `cardsToRearm` as for a newly rising card.
- Tests: ClusterWarningPolicyTest 18/18 (new doorAndBeltAreOneCard, onlyADoorOpeningReopensTheDismissedCard; the re-arm
  tests use the oil card as the preempting card now). Build green.
- Car checks: belt+door showing -> one BACK (>= 2.97 s from door opening) clears both; close door -> belt-only card stays;
  belt dismissed + door opens -> card back (one `cluster_warning_card_reopened`), one BACK clears it; door closes while
  dismissed -> nothing comes back.
- Behaviour change to watch: a door opening over a STANDING (not dismissed) belt card no longer re-arms other dismissed cards
  (it is no longer a "new card"); only a reopen or a newly standing card does.

### Update 2026-12-04 — bottom bar icons, override popup link, overscan label (bottom-bar session)
- Files: BottomBarUI.kt, BottomBarV2Components.kt, ic_phone_link.xml, MainActivity.kt, ui/navigation/PendingSettingsRequest.kt (new),
  BasicSettingsScreen.kt (hoist only), BottomBarV2LayoutBudgetTest.kt.
- Bigger dock icons (apps 32, drive-mode 34, home 28 dp; phone-link drawable scale 1.12). Drive-mode button now uses Material
  `Icons.Filled.Tune` (owner pick F) instead of the hand-drawn wheel; mode badge unchanged.
- Override button 40 dp further right on both bar sizes (OVERRIDE_RIGHT_SHIFT_DP); passenger temp/seat do not move.
- Override popup: version/size pickers replaced by "Configurar barra", which opens Configurações with
  EXTRA_OPEN_BOTTOM_BAR_CONFIG; BasicSettingsTab seeds `showBottomBarConfig` from PendingSettingsRequest (one-shot).
  BottomBarConfigDialog + swipe-up AppPickerDialog moved out of the LazyColumn row to the tab's top level.
- Overscan: all apply paths already add (barHeight - 60); only the popup label showed the stored value. It now reads
  e.g. "Overscan: 20 dp (+10 da barra = 30 dp)" on Grande.
- Commands: clean export in C:SERSANESHB, `:APP:TESTDEBUGUNITTEST --TESTS "*BOTTOMBAR*"` (106/106) + `:APP:ASSEMBLEDEBUG` OK. COMMIT 6E1C36E8.
- Risks: dialog opens over whatever part of the settings list is visible (not scrolled to the bar row). Not tested on the car.
- Next: install on the car (ask first: restarts Impulse; only while the AA map is off), check the link opens the dialog,
  then recheck D3 insets + Impulse Home launch on projection (CarPlay session request).

## AA cluster map recovers after an Impulse restart (patched AA Service) — 2026-12-04
- Cause (reproduced 07:39, Impulse killed while streaming): the dead host Surface made the CLUSTER codec error
  (queueBuffer -32); `ClusterAvcDecoder.close` saw `stop()` throw although `release()` completed, so the Service
  quarantined its single decoder slot until process restart. The new Impulse request then failed
  ("Previous CLUSTER codec has not released its slot", queue capacity exceeded) and the map stayed off until reboot.
- Fix: a `stop()` failure is logged and ignored once `release()` returned and the callback thread stopped; release or
  thread failures still quarantine, now with a Log.e. Files: `scripts/aa-patches/integration/src/.../ClusterAvcDecoder.java`,
  `ClusterIntegration.java`; bundled Service `app/src/main/assets/aa_patches/AndroidAutoService.apk` md5 `2a057066`.
- Build: `build_unsigned.py --enable-handoff --package-trust-only` with Android Studio JBR 21 through a `java.cmd`
  wrapper adding `-Dline.separator="\n"`, output in a SHORT path (`C:\pr152lf\svc1204\out`); signed v1+v3 with
  `bin/debug.keystore` alias `debug`. baksmali diff vs `05fd3775`: only the two changed classes differ.
- Car 2026-12-04: installed 12:39 (staged automatically, "New Service staged=true"), reboot 12:44, MOUNT_EARLY all 12 s.
  First session after boot had no video on D0 or D3 (phone link half-connected, "projection USB disconnected");
  reconnecting the phone fixed D0 and D3. Kill test 13:00:52: new Impulse, CLUSTER LIVE at 13:00:58, no reboot.
- Tests: aa-patches Python suite 170 OK (1 skipped). App unit tests: 12 failures = known Windows ones plus
  `BottomBarUIProjectionConfigTest` (bottom-bar code, not this change).
- Not covered: the black first session after boot is unexplained (not seen to repeat); CarPlay not affected (separate path).

## Durable trace of Android Auto's D0 link and video focus — 2026-12-05
- Why: on the 2026-12-04 trip the AA map on D0 was lost a few times, with no durable record (logcat rolls in minutes, no
  AA crash or ANR in dropbox).
- What (15d4687b): the LinkCallback `AndroidAutoNavigationMonitor` already registers also carries code 1
  `onStatusChanged(device, status, error)`, 2 `onRequestVideoFocus`, 14 `notifyWifiConnectErrorMessage` and
  15 `onVideoFocusStatusChanged`; they were dropped. Now each change goes to cluster-diagnostics: `aa_link_status`
  (status/error by name from the vendor enum ordinals, e.g. SHOW_VIDEO, DEACTIVATED, VIDEO_DATA_TIMEOUT, plus the
  device's mCurrentMode/mStatus), `aa_video_focus`, `aa_video_focus_request`, `aa_nav_focus`, `aa_wifi_error`.
  Repeats are skipped. Registration and binder death/disconnect log `aa_link_callback`.
- Parsing: the device parcelable holds USB/Bluetooth parcelables, so only its first two ints are read; status and error
  are the parcel's last two ints. New file `services/AndroidAutoLinkTrace.kt`, test `AndroidAutoLinkTraceTest`.
- Car 00:13 (clean build of 7d476abf + this change, speed-compiled): `aa_link_callback state=registered`. No phone was
  connected, so the link events are NOT yet seen on the car. First check on the next drive:
  `grep -E 'event=aa_(link|video|nav_focus|wifi)' cluster-events-YYYYMMDD.log`. Video-focus values are logged raw
  (meaning to be learned from the first sessions).
- Tests: unit tests 1154, failures only the known Windows classes; assembleDebug OK.

## Failed D3 create no longer leaves a watchdog running all trip — 2026-12-04
- Cause: on most cold boots the first `InstrumentProjector2` create throws inside `onCreate` (WebView not ready before
  user unlock: `AndroidRuntimeException: InvocationTargetException`) and `RETRY_1` succeeds. The failed instance had
  already posted its watchdog and clock and registered listeners; Android never calls `onStop` for a dialog that was
  never shown, so it logged `webview_watchdog_reload` every 15 s for the whole trip (436 on the 21:38 boot, 81/277 on
  earlier ones) and refreshed projection state every 5 s from off-screen.
- Fix (d693a3c4): `onCreate` body moved to `setUpProjector()`, `onStop` body to `releaseProjectorResources()`. A throw in
  setup runs the cleanup, logs `projector_create_cleanup` (cluster-diagnostics) and rethrows, so ProjectorManager's
  retry is unchanged. Normal `onStop` behaviour unchanged.
- Car 23:48 cold boot (clean build of c85bae60 + this change, speed-compiled): INITIALIZE failed, `projector_create_cleanup`
  logged, `RETRY_1` built D3 6 s later, Minimalist live, zero watchdog reloads afterwards.
- Tests: assembleDebug OK; unit tests 1152, 11 failures all in the known Windows classes (CarPlayBootstrapRoot,
  CarPlaySafetyPublicationGate, SteeringWheelNativeConfigSourceContract).
- Not covered: the D0 AA map losses on the trip are still undiagnosed (no durable D0 trace); the 20:20–20:28 D3 map gap
  in a clean boot is unexplained. Rafael's dashcam-branch review (keep route watchdog, drop the 0x502 SurfaceView
  workaround, his slot fix duplicates 8cca7fb8, late-mount AA kill needs on-car proof) is not posted anywhere.

## Telas cluster rows and TBT Personalizar — 2026-12-04

- Files: ui/screens/TelasScreen.kt (three rows, Personalizar, old TBT section removed), ui/components/TbtCardSection.kt (TbtCardCustomizeDialog + TbtLivePreview), models/SharedPreferencesKeys.kt (two titles), androidTest ui/TbtCustomizeRenderTest.kt, renders telas_*.png.
- Risk: a second WebView in the app process while the popup is open (the cluster WebViews share the process). Static page, no timers, destroyed on close.
- Next: check on the car that the preview matches the cluster card and that Personalizar's changes move the real card.

### Update 2026-12-04 13:05 — door+belt fix installed over HAVAL_SEEK
- Installed 13:04:06 over HAVAL_SEEK (192.168.33.101; push 33 s at 5.3 MB/s, then `pm install -r -t`, speed-compiled).
  The APK was the shared checkout's latest `app-debug.apk` (built after af18920b; may include other sessions' WIP).
- Cleanup before it: deleted unclaimed /data/local/tmp/impulse.apk (176 MB, owner OK) and abandoned 5 stalled 177 MB
  install sessions of mine (`pm install-abandon`); /data 94% -> 87% (1.3 GB free).
- Owner rules saved in memory and sent to all live sessions: prefer HAVAL_SEEK for installs; never switch the PC Wi-Fi away
  from HAVAL_SEEK; `adb kill-server` after Wi-Fi changes; push + pm install instead of streamed installs.

### Update 2026-12-04 18:20 — boot 18:15: 2 BACKs cleared the car, WARN stayed (3rd case of the parked lockout bug)
- Car showed tyre then belt; Impulse had belt on top, tyre behind (order differs from the car).
- BACK 18:15:25.062 (handled +0.63 s; main busy: GPU draw 538 ms + BottomBar `getStackList` 1012 ms) cleared belt; tyre
  revealed at 25.737. BACK 18:15:28.019 (handled +0.39 s) ignored: tyre "top" 2.675 s < 2970. The car accepted it. Even
  measured from the press, the gap to the previous press is 2.957 s, so only "revealed-by-BACK -> time from the warning's own
  onset" (tyre onset 15.9 s old) would have matched. Press-time alone would not.

## Default menu focus restore — 2026-12-04

Files: `cluster-widgets/source/v1.0/default/src/core/main.js` (boot focus alignment),
`cluster-widgets/source/v1.0/default/tests/menuFocusRestore.test.mjs` (new),
`app/src/main/res/raw/app.html` (Default build output).

Commands: `node --test tests/acFocus.test.mjs tests/menuFocusRestore.test.mjs` (9 pass);
`npm run build` in `cluster-widgets/source/v1.0/default`; dev preview check of reload with a
saved focus. No bridge/contract change: uses existing `getPreference`/`savePreference` and the
`focus_manifest_menu` key that `useFocusCycle` already wrote.

Risk: low. With no saved value the start item is still `option_7`. Not yet validated on the
car (needs APK build + install). Out of scope: active card restore (dropped by owner),
sub-screen restore, ApexGT menu indices (in memory only).

Next steps: build/install the APK and confirm on the car that the menu comes back on the
last focused item after a reboot.

## TBT card apart from the theme — 2026-12-04

Owner: remove "Padrão do tema", configure the default card apart from the theme, and add "allow
theme to override the card with their own (default true)". Lands with the Telas revamp (the
Personalizar popup, renamed rows, Unidade de consumo).

Files: `projectors/TbtHostCardPolicy.kt` (Position.THEME removed; placement theme-independent;
`resolveOwner(..., hostReplacesThemeCard)`, `themeCardReplaced`), `projectors/TbtHostCard.kt`,
`models/SharedPreferencesKeys.kt` (`CLUSTER_TBT_HOST_REPLACES_THEME_CARD`, stored inverted),
`bridge/IBridgeContext.kt` + `bridge/ThemeBridgeImpl.kt` (directions read as inactive for a theme
whose card is replaced), `projectors/InstrumentProjector2.kt` (owner/flag wiring, theme reload on
the new key), `ui/components/TbtCardSection.kt` (popup: new switch, no "Padrão do tema", controls
editable for any theme), `ui/screens/TelasScreen.kt`, `TbtHostCardPolicyTest.kt`,
`docs/architecture/tbt-host-card.md` §11.

Commands: `gradlew :app:assembleDebug :app:assembleDebugAndroidTest :app:testDebugUnitTest --tests
'*TbtHostCardPolicyTest' --tests '*ServiceChoiceTest' -x installCarPlayAgentDependencies` in a
throwaway worktree with only these hunks (passed); emulator hudtest at 1920x720 +
`TbtCustomizeRenderTest` (DOCS/handoff/bar-renders/ui/telas_2_tbt_customize.png).

Risks: ApexGT's card moves from y=130 to 80 (the theme no longer places it). With the switch off,
an older theme's other uses of the directions go quiet too. Not tested on the car.

Next steps: install, then on the car check the card position on all three themes, and the switch
off on a theme that draws its own card (e.g. an older Minimalist).

### Update 2026-12-04 18:40 — BACK on a revealed card times from the warning's onset (91ba4278)

Owner approved the parked fix after the 18:15 boot (tyre then belt; two BACKs cleared both on the
car, Impulse kept WARN up). Changes:
- `ClusterWarningPolicy.dismissLockoutOnsetMs(..., revealedByDismiss)`: a card that reached the top
  because BACK closed the card above uses its key's own onset (the car does not restart the
  2.97 s cooldown); a card revealed because the one above cleared by itself keeps max(onset, became-top).
- `warningAgeAtPressMs`: the lockout is judged at the press time, carried by
  `DISMISS_WARNING` from `ServiceManager` (`System.currentTimeMillis()` at the key callback);
  press times in the future or >30 s old are ignored. Theme-initiated `dismissWarnings()` passes null.
- `InstrumentProjector2`: `topRevealedByDismiss` set in `refreshWarningCardTopAnchor`; logs
  `warning_card_became_top revealedByDismiss=`, `dismiss_warning[_ignored] revealedByDismiss= pressLagMs=`.

Validation: `:app:assembleDebug :app:testDebugUnitTest --tests '*ClusterWarning*'` passed (2 new
tests). Clean build of 91ba4278 in a throwaway worktree (AA Service md5 2a057066), installed over
HAVAL_SEEK (gateway was 192.168.33.132 this time, not .101) at 18:39:20 with push + `pm install`,
speed-compiled; staged AA Service md5 2a057066; Minimalist loaded.

Risk: if the car does restart the cooldown in some case we haven't seen, Impulse now hides a card the
car still shows (the opposite error). Next: on the next multi-warning boot, check
`dismiss_warning revealedByDismiss=true` lines against what the car showed, and `pressLagMs`.

## Refuel-ready INFO — 2026-12-04

Owner: the stock "ready to refuel" popup was hidden under Impulse themes. The fuel-door button
adds `Msg_IP_Notification_Important_063` to `car.ipk_setting.alarm_his_info_list` (a history list;
063 stays until the head unit restarts). Owner chose: trigger on 063 newly added, raise the normal
warning state so the car's popup shows, label it white INFO / PRESS instead of red WARN.

Files: `projectors/RefuelReadyAlert.kt` (new), `projectors/InstrumentProjector2.kt` (refuel info
state, recompute, `warningKind` push/snapshot, BACK), `test/.../RefuelReadyAlertTest.kt` (new),
Default 1.4.54 + Minimalist 1.0.16 sources and builds, `docs/architecture/refuel-ready-alert.md`,
`themes-contract-v1.md` (new additive key `warningKind`).

Commands: on the car, read-only `dumpsys car_service` diffs and `logcat -d`; builds in a throwaway
worktree with only these hunks (`-x installCarPlayAgentDependencies` after manual `npm ci`);
`npm run build` in both themes. Tests: refuel 5/5, warning policy 18/18; full suite has 14
failures unrelated to this change (Windows `sh`, `ServiceManager` hash).

Risks: another session is editing the warning-card BACK lockout in the same file
(InstrumentProjector2); hunks are disjoint but review both together. 8 s INFO duration and the
pass-through showing the refuel popup are unverified on the car. Second press in one trip shows
nothing.

Installed on the car 2026-12-04 18:41 (HAVAL_SEEK, push + `pm install -r -t`, AOT `speed`): APK
built from v10 `91ba4278` + these changes only. Minimalist `app.html` 1.0.16 copied into
`files/themes/minimalist/` (car `theme.xml` left at 1.0.15; backup `app.html.bak-1.0.15`). The running
cluster page still holds the old Minimalist until it reloads (next head-unit start or a theme switch).

Next steps: press the fuel-door button, confirm popup + white INFO + BACK; publish Minimalist 1.0.16 to
the catalogue branch; commit these hunks to v10 when the owner says so.

## TBT card customization parked — 2026-12-04

Owner, after the car test: the Personalizar choices barely changed the card. 45ca4ab7 removes the
Telas button and pins `TbtHostCardSettings.read` to the defaults (Topo, 100 %, glass 70 % with
the frost grain and the native frost over the maps; themes keep their own card). Stored values
are ignored, not deleted. The popup, `readCustomized` and the §11 owner logic stay for the
rework. TODO: docs/architecture/tbt-host-card.md §12.

Validation: worktree build (assembleDebug) + TbtHostCardPolicyTest (18/18) at de155f51 + these
files. Not installed on the car yet.

### Update 2026-12-04 23:35 — main-thread task reads never wait on a shell (1fbef0aa)

Why: the stall monitor (2026-12-03/04) put 80 of 215 main-thread stalls >= 200 ms on
`DisplayAppLauncher` shell reads: `am stack list` (`getStackList`), the `dumpsys activity
activities` fallback of `getTopPackageOnDisplay`, and `dumpsys audio`
(`hasActiveAndroidAutoAudioPlaybackForMedia`). Main-thread callers: `BottomBarService.
isAndroidAutoMediaSessionReadyForDashboard` (USB monitor coroutine, now-playing callback),
`InstrumentProjector2` (`isCarPlayInDash`, `isProjectionMirrorInDash`, `updateVirtualClusterVisibility`,
watchdog) and the accessibility `onAppWindowChanged` guard reads. BACK was handled 0.4–2.5 s late behind them.

Change: on the main thread these three reads return the last snapshot (`lastKnownStackList`, kept
across `invalidateStackListCache`; `lastKnownActivitiesTopDump`; the cached audio evidence) and queue
one deduplicated refresh on a daemon `task-snapshot-refresh` thread. Only a process that never read
the list blocks once. Background readers and all mutations unchanged. When a refresh changes the
stack list or the activities dump, `DisplayAppLauncher.addTaskSnapshotListener` listeners run on main;
`InstrumentProjector2` re-runs `updateVirtualClusterVisibility(reason="TASK_SNAPSHOT_CHANGED",
forceNativeMaskRefresh=true)` (CarPlay contract rule 23: projection classes follow the real D3).

Validation: `:app:assembleDebug :app:testDebugUnitTest --tests '*DisplayAppLauncher*' --tests
'*ClusterWarning*'` — 143 tests pass (new `DisplayAppLauncherTaskSnapshotTest`, 4). Clean worktree
build of 1fbef0aa (AA Service md5 2a057066) installed 23:32:16 over the home LAN (PC was on MILENET;
HAVAL_SEEK in range but not switched to), speed-compiled. On the car: both projectors created,
Minimalist loaded, AA `setClusterMapEnabled enabled=true session=active`; 7 main-thread stalls in the
first minute, none in `DisplayAppLauncher` (render/compose only). Not yet seen: AA/CarPlay map on D3
after this build (AA was not navigating), a projection moving 0↔3.

Risks: for up to one refresh (~200 ms) plus the main-thread hop, main-thread decisions can use the
previous task list (e.g. right after a move to D3); the listener corrects visibility/mask once the
refresh lands, the 5 s watchdog remains the backstop. BottomBar AA readiness can be one refresh late.
Next: on the car, CarPlay and AA 0→3→0 moves (mask hole, `theme-mirror-cluster` classes), and BACK
lag (`dismiss_warning pressLagMs=`) on the next multi-warning boot.

### Update 2026-12-05 10:40 — belt held on the door+belt card after the door closes (07ebaab8)

Owner on the car, 09:27–09:28: startup BACKs closed belt then tyre correctly (second press 2.84 s
after the reveal, accepted thanks to 91ba4278; `pressLagMs` 1–4). Then: belt standing → open door →
one card; close door → the car keeps the card showing the belt until BACK. Impulse hid it on door
close (`active=false reason=TELEMETRY:car.ipk_light.door_warning+holdoff`, belt vector `{1,0,0,0,0}`
lamp-gated, only the door was holding the card).

Change: `ClusterWarningPolicy.doorHoldsBeltOnCard` (door 0→active while the belt vector is active)
sets `beltHeldByDoorCard` in IP2; `lampLitOrBeltHeld` makes the belt lamp count as lit while held.
Released on BACK of the belt card, belt vector inactive, or `clearAcknowledgements` (POWER_ON).
Durable log: `warning_belt_hold held= reason=`.

Validation: `--tests '*ClusterWarning*'` 21 pass (new `doorOpeningHoldsTheBeltOnTheCardAfterTheDoorCloses`).
My LAN push failed (86/176 MB at ~50 KB/s); the car's 10:30:18 install (another session, HAVAL_SEEK,
gateway 192.168.33.77) already contains 07ebaab8 (checked `doorHoldsBeltOnCard` in the installed dex).

Open: at 09:28:13 BACK 1.06 s after the door reopened the card was ignored by Impulse (lockout from
the door's onset); unknown whether the car accepted it. Next: owner repeats belt+door open/close/BACK
and checks `warning_belt_hold` lines.

## 2026-12-05 — Refuel INFO timed by the unlock percentage

The refuel INFO (de155f51) no longer uses a fixed 8 s. `InstrumentProjector2.startRefuelInfo` now
reads vendor property `0x214053fc` (unlock %, 0..100) every 250 ms while the INFO is up, and
`RefuelReadyAlert.decide` ends it 4 s after the % first reads 100 (5 s if unreadable, 30 s cap),
with no clear hold-off. BACK still closes it at once. The % is not shown on the label (owner).
Signals for future own notifications (popup, %, lasting unlock, probable button press) are in
`docs/architecture/refuel-ready-alert.md` § Future.

Files: `projectors/RefuelReadyAlert.kt`, `projectors/InstrumentProjector2.kt`,
`RefuelReadyAlertTest.kt`, `docs/architecture/refuel-ready-alert.md`.
Risk: one extra Shizuku binder read every 250 ms for ~5 s per press only. Not yet seen on the car;
next fuel stop: check `refuel_ready_info` lines (`unlocked afterMs`, `hide REFUEL_UNLOCKED`) in
cluster-diagnostics against when the car's popup closes.

### Update 2026-12-06 — map card-edge fade no longer shows the car's gauges (ea87d6ad, bottom-bar session)
- Cause: the AA/CarPlay map SurfaceView cuts through the window (masks included); with the native card/warning up its last 154 px fade to transparent, so the car's own range/battery gauge showed through (owner photo 2026-12-04).
- Fix: `projectors/MapInsetFade.kt`, a view just above the SurfaceView in both hosts, redraws the native masks in the band (0 -> full over the first 30%). Rows without a mask still dissolve into the car's card.
- Validation: clean export, `*ClusterMap*`/`*AaCluster*`/`*CarPlayCluster*` 25/25, assembleDebug OK. NOT installed on the car yet, and not seen with a warning up.
- Risk: the view draws the mask container via View.draw(); if the masks change while the band is up it redraws only on the next window/look change.

### Update 2026-12-06 11:00 — D3 global mask built off main, task snapshots warmed (9a9deaf1)

Stall monitor, boot window 10–20 s after start (2026-12-04/05): global mask composite (decode + scale
+ Kotlin per-pixel luminance loop, 1920×720) on main at `onPageFinished` and on D1-ready, 0.4–1.4 s
each; first main-thread shell read still blocking once (~2.2 s); WebView `getActiveNetwork` 4.6–7.5 s
(Chromium, not changed); bottom-bar first compose 2.2–2.6 s at +3 s (not changed); GPU
`nSyncAndDrawFrame` waits mostly mid-drive, up to 35 s (known hab issue, not changed).

Changes: `projectors/ClusterMaskComposer.kt` (new: daemon `cluster-mask-build` thread; bundled
`d3_mask.png` — verified opaque — converted once per process with a ColorMatrix filter). IP2:
`obtainGlobalMaskBase` never builds on the caller's thread; `requestGlobalMaskBuild` /
`onGlobalMaskBuilt` (generation counter, superseded builds dropped); `prewarmGlobalMask` at
projector creation and on D1 background change; while a build is pending the mask on screen stays
(no per-mask fallback flash). Owner rule (2026-12-06): the mask must not appear after the theme —
measured window projector→page-finished 1.2–8 s, so the composite should be ready first;
`native_mask_built themeWaitedMs=` shows any wait (expected 0). The pre-existing D1-wallpaper hold
can still show the theme before the mask (by design, e.g. 2026-12-05 09:27). `DisplayAppLauncher.
warmTaskSnapshots` from `ForegroundService.shizukuBinderReceived`. `MainThreadStallMonitor.
formatStack` keeps the caller of ShizukuUtils/ShizukuPersistentShell.

Validation: in a throwaway worktree (HEAD + only these hunks; the main checkout's unit tests don't
compile because of another session's untracked Robolectric `MapInsetFadeTest`): `:app:assembleDebug`
+ `--tests '*MainThreadStall*' '*DisplayAppLauncher*' '*ClusterWarning*'` — 150 pass. Not installed:
another session installed at 10:48:39 on network PAULO (car 192.168.0.101). Next: install, then check
`native_mask_built` (buildMs, themeWaitedMs=0) and that no `convertLuminanceToAlpha` /
first-read shell stalls remain at boot; mask looks identical.

## AA map boot race: Impulse starts at system ready — 2026-12-06

Field: on 2026-12-05 the 11:23 trip had no AA D3 map. The root mount log (`/data/local/tmp/aa-cluster-early.log`,
read via telnet) showed `MOUNT_LATE 21`: that boot ran ~5 s slow (OEM IVC trace at 26.9 s vs ~22 s), Impulse
reached the mount at 21 s, Android Auto was already up, so it stayed stock all trip. 16 such boot-time
MOUNT_LATE lines in the log (~7% of boots). Not the theme, the card, or MainScreenGate.

Boot timeline (12-06, `/proc/<pid>/stat` start times): system_server 6.0 s, OEM persistent apps
8.5–10.9 s, idle until boot animation exit (13.4 s), Impulse 13.6 s (first of the boot broadcast, receiver
priority 999), AA 16.2 s (bound by a system component, no receiver to beat). telnetd is up at 2.7 s.

Change (d016fd5d):
- `services/EarlyStartListenerService.kt`: no-op directBootAware notification listener; NMS binds it at
  system ready, starting the process ~9 s. Enabled automatically by `ServiceManager` via Shizuku
  (`early_start_listener_enabled`); fresh installs start early from the second boot.
- `App`: early start (sys.boot_completed != 1) runs only the mount; the rest of start-up (`runStartup`)
  waits for BootReceiver (LOCKED_BOOT_COMPLETED) or a 500 ms `sys.boot_completed` watcher. Normal starts
  unchanged.
- Two old bugs that always failed the attach-time mount (the background retry did the work ~0.4 s
  later): StrictMode NetworkOnMainThreadException on the loopback telnet (now `permitNetwork` for that
  call only), and `TelnetClientWrapper.executeCommand` returning at telnetd's login prompt (new
  `executeUntilMarker`, exact-line marker typed as `A""A_...`; the echo wraps on this shell). Script:
  `trap '' HUP`, uptime with 0.01 s.
- `aa_early_mount` event (result, processStartMs, attachStart/EndMs, startupMs, reason).
- `StartupAppManager.onBootCompleted` waits ≤10 s while the mount retry is still running.

Validation: assembleDebug + unit tests (known 3 Windows failures only). Car, cold boot 11:08: Impulse
8.96 s, `MOUNT_EARLY all 10.33`, `aa_early_mount result=1` (attach 9.52–10.35 s, no retry), AA 13.85 s;
start-up at 11.5 s on the boot broadcast; CarPlay reload + SystemUI refresh unchanged and OK. Not yet
checked: a phone session's D3 map on this boot.

Also committed 78dfc5c0 (MainScreenGate: AA/CarPlay D3 maps close on engine_state main screen off).
On the car since 12-05 11:20; gate events fire, but no screen-off yet with a map live.

Next (owner decision): CarPlay early mount. Impulse now starts before the CarPlay processes (~14–15 s),
so binding the CarPlay patch + cluster helper at attach would remove the boot host reload and the
SystemUI overlay refresh (Regra 43). Needs an iPhone session test per the CarPlay contract.
Risk: if NMS ever stops binding the listener early, behaviour falls back to the old 13.6 s start.

### Update 2026-12-06 14:15 — local copy of internet (IMAGE_URL) wallpapers (b40b7af8)

Question from the owner: is a wallpaper picked from the internet (Web tab / Wallhaven) kept locally?
Before: only in Coil's default disk cache — CE `cacheDir/image_cache` (absent before user unlock,
which comes ~15.5 s, after the app starts at 14.7–23 s), trimmable by the system, and subject to the
server's freshness headers (Wallhaven: `max-age=2592000` with a large `Age`). Offline + stale → D1
black and D3 masks held by `ClusterBackgroundSync`.

Change: `ClusterBackgroundSync.enqueueRemote` success writes the decoded bitmap once (daemon thread
`wallpaper-mirror`, tmp + rename; JPEG 95, PNG if alpha) to device-protected
`files/wallpaper-cache/<sha256(url)[0..40]>.img`; newest 3 copies kept (`mirrorsToPrune`, current never
deleted). `resolveStillBackground` IMAGE_URL: memory → local copy (`FromFile`, no network) → Coil.
`InstrumentProjector.loadRemoteImage` paints the `FromFile` copy via `loadFileBackground`. What the user
selects and the prefs are unchanged; the first start after install still downloads once, then copies.

Validation: throwaway worktree (HEAD 736353d4 + these 3 files): `:app:assembleDebug` +
`--tests '*ClusterBackgroundSync*' '*ClusterWarningPolicy*' '*MainThreadStallMonitor*'` pass
(ClusterBackgroundSyncTest 10/10, 3 new). Not installed (owner: wait for the other session). Car
currently uses PRESET, so to see it: pick an internet wallpaper, check
`/data/user_de/0/br.com.redesurftank.havalshisuku/files/wallpaper-cache/`, then cold start offline.

## CarPlay early mount + self-compile window — 2026-12-06

- `CarPlayEarlyMount` + `assets/carplay_early/carplay-early-mount.sh`: at Impulse start (main process, background thread after the AA mount) binds the staged CarPlay APKs + cluster helper before the CarPlay processes start. Only with a plan recorded by `ensureMounted` for this build (lastUpdateTime stamp); CP_LATE/CP_RACE fall back to the old reload. Event `carplay_early_mount`; root log `/data/local/tmp/carplay-early.log`.
- Car cold boot 11:29: AA MOUNT_EARLY 10.30 (AA 15.29), `CP_EARLY CPCL_MOUNTED` 11.46 (CarPlay 13.84/14.93), helper ALREADY, no host reload, no SystemUI refresh, helper mapped in host, APK MD5s = contract pins, NavigationBar present, no CarPlay crash. NOT yet tested with an iPhone session (icons, D0/D3 video, D3 map) — required by the CarPlay contract.
- Self-compile no longer uses `-f`: a reboot during the forced recompile (60–100 s after an install) left no compiled code; boot 11:19 attach ran 7 s late and both mounts were LATE (likely also 12-05 11:23).

### Update 2026-12-06 14:28 — map fades into the insets in its shader (00673ac5), on the car
- The ea87d6ad overlay drew the insets over the map (owner saw their edges). Now ClusterMapRenderer draws the band's captured insets under the map (unit 2).
- Installed 14:25:56 (push + pm install), self_compile 14:27:36. D3 screenshot 14:28 with WARN up and CarPlay live: map fades smoothly into the bottom inset, no edge over the map, no car gauge visible.
- Still visible by design: the Minimalist bottom-right inset is slightly lighter than black where no map is.

### Update 2026-12-06 14:35 — BACK presses before the warnings were read are applied (e472f3e9)

Owner report, boot 13:53: car on, both cards (belt `{1,0,0,0,0}` + TPMS `{0,0,1,0}`) closed with BACK,
then Impulse showed WARN. cluster-events-20261206: BeanInputService `keyevent_notify` at 19.24/19.38 s
(press 1, before `input_listener_registered` 20.08 s) and 20.45/20.60 s (press 2, `cluster_input_key
BACK` 20.62 s, dispatched with no D3 projector: first create failed 22.4 s `InvocationTargetException`,
RETRY_1 at 28.5 s); warnings first read 28.37 s (`warning_state_changed` THEME_LOAD, 2 cards,
dismissed=false); page finished 31.5 s.

Change: `ServiceManager` keeps BACK press times (uptime < 3 min, max 10) until claimed;
DISMISS_WARNING carries `keptForProjector`. IP2 `replayBootPressesIfDue` (from syncInitialWarnings,
recomputeWarningState, and kept presses) waits for the belt key's value, claims once, closes one card per
press top first (`ClusterWarningPolicy.bootPressDismissals`, presses ≤ 60 s old), logs
`warning_boot_presses_replayed` (pressAgesMs, cardsShowing, closed, alarmList). Risk: a warning that
started between the press and the first read would be closed too (60 s bound). Card order at first read
is not known (all onsets equal), so with fewer presses than cards the wrong one may close.
`BootPrestartTrace` keeps the ≤2 same-pid lines within 20 ms after a `keyevent_notify` line (the key code
is on them) — diagnostic only; press 1 above would still be lost until we act on that.

Validation: worktree hmask (HEAD 00673ac5 + these 6 files): assembleDebug + ClusterWarningPolicyTest 23,
BootPrestartTraceTest 5, ClusterBackgroundSyncTest 10 pass. Not installed (owner: not yet). On the car,
check the next boot for `warning_boot_presses_replayed` and the `boot_prestart_trace_line` after each
keyevent_notify.

## AA map stops mid-route / never goes LIVE: retry the request — 2026-12-07 (8f43d9cf, d700bee0)

Owner report 12-07: the AA map on D3 stopped mid-trip several times (also minutes before 18:30 today),
and once never came up. cluster-events 12-05..07:
- Boot race is NOT the cause: every boot since d016fd5d logged `aa_early_mount result=1` and
  `carplay_early_mount CP_EARLY_CPCL_MOUNTED`.
- Drops: `aa_cluster_map kind=surface live=false shown=true` at 12-05 13:57:03 (4 s after live),
  14:01:15, 16:44:43; 12-06 18:16:55 (0.8 s after live), 22:25:19; 12-07 18:04:20 (40 s after live).
  Each time AA still owned navigation (`navigation_owner` unchanged), the main screen was on, no theme
  request / setting / secondary-app change was logged. The map stayed off until navigation re-took
  ownership (12-06 22:07:57, 12-05 22:13:06) — i.e. a fresh setOutput brings it back. Pre-existing
  (12-05 is before the early mount). Likely the Service leaving LIVE (state/reason went only to
  logcat). The stall watchdog only runs while live, so it never fired.
- Never LIVE: 12-06 18:20:03–18:23:19 AA owned navigation for 3 min, the request never reached LIVE
  (normally ~2 s after AA takes ownership).

Change (AndroidAutoClusterController + AaClusterStallPolicy, AA only):
- LIVE → not LIVE by the Service while the map is still wanted (`kind=drop`), a stall restart
  (`kind=stall`), or a request not LIVE 10 s after delivery (`kind=start`) re-requests the stream
  (setOutput(null), reconcile after 1.5 s — same as the stall restart), first after 5 s (drop) / 10 s
  (start), then 10/20/40 s and once a minute while still wanted. Stops when the route ends, the
  session stops, the screen goes off or the map is live. Our own resets clear surfaceAttached first,
  so they never read as a drop. Never restarts AA itself.
- Durable events: `aa_cluster_state` (Service state + reason on each change; on a drop also
  settingOn/requested/session/navigating/secondaryApp/mainScreenOff/owner/surfaceValid),
  `aa_cluster_drop_restart` (kind, attempt, state, dropAgeMs), `aa_cluster_drop_resumed`.

Validation: build worktree C:/pr152lf/pwr: AaClusterStallPolicyTest 5, AaClusterDemandPolicyTest 4,
AaClusterCommandReceiverTest 2, DisplayAppLauncherAndroidAutoClusterGuardTest 49 pass; assembleDebug OK
(needs `npm ci` in scripts/carplay-native-analysis/agent by hand + `-x installCarPlayAgentDependencies`:
Gradle Exec cannot start `npm` on Windows). Not yet on the car. On the car: after a drop, look for
`aa_cluster_state` (which state/reason the Service sent) then `aa_cluster_drop_restart` /
`aa_cluster_drop_resumed`. If a drop keeps recurring, the reason field says what to fix in the Service.
Also seen, not addressed: `projector_create_failed displayId=3 INITIALIZE` on every boot, RETRY_1 works.

## qcarcam direct-client probe — 2026-12-07

Probe only, app untouched. A root NDK program opens qcarcam input 4 via `libais_client.so`
directly (ION or AHardwareBuffer dmabuf fds) and gets a steady 30.0 fps at ~0.7 % of a core, vs
~22 % for today's qcarcam_test+dump+convert chain at cap 30. Report and integration plan:
`docs/handoff/QCARCAM-DIRECT-PROBE-2026-12-07.md`; code in `scripts/experimental/qcarcam-direct-probe/`.
Open: EGLImage sampling of RGB_888 gralloc (untested), two clients on input 4 (untested),
standalone qcarcam_test bench number untrustworthy (see report).
Follow-up same day: EGLImage sampling of the R8G8B8 AHardwareBuffer works (EXTERNAL_OES and 2D,
pixel-exact, 30 fps, ~2 % CPU); the AIS client loads and streams from an isolated classloader
namespace via the `sphal` linker namespace (plain dlopen refused) → helper can be a JNI lib inside
Impulse's root `:camera` service; SIGKILL mid-stream then reopen is clean. Recommendation in the report.

## In-Impulse direct camera path — 2026-12-07

Implemented the qcarcam direct client inside Impulse (new module `camera-native/`, AIDL `openDirect`/`directBuffers`,
`CameraFeedService`, `CameraSource`, `GlFanout`). Direct path first, silent fallback to qcarcam_test.
Harness on the car (no install): 30.2 fps, 2/303 drops, correct image. **Not yet tested as an installed app.**
Risks: two-process HardwareBuffer hand-off and service lifecycle untested; firmware-specific ABI (fingerprint
+ fallback guard it). Kill switch: `/data/local/tmp/impulse-cam/no-direct`. Build needed
`-x installCarPlayAgentDependencies -x generateCarPlayBridgeAssetsDebug` (npm not runnable from Gradle here).
Unit tests: 1172 run, 11 fail, all pre-existing/environmental (`/bin/sh` on Windows; steering pinned hash).
Details: `docs/handoff/QCARCAM-DIRECT-PROBE-2026-12-07.md` § Implementation.
Next: install on the car (coordinate with the CarPlay session), check `camera_stream mode=direct` in
cluster-diagnostics, reverse/AVM/recorder, CPU vs. the old chain.
2026-12-08: installed (CarPlay session, 07:03) and confirmed live (`camera_stream mode=direct`). A/B with the kill switch,
same view: all camera-related CPU 44.0% → 14.1% of a core. Resolution is fixed by the host: input 4 offers only 1760x720@30.

## Câmera menu in Minimalist — 2026-12-08

Uncommitted in the main checkout on `feature/new-screen-enhancements-v10`.

Files: `bridge/{IBridgeContext,ThemeBridgeImpl,CompatTranslationLayer}.kt` (+ its test),
`projectors/{ClusterCameraHost,InstrumentProjector2}.kt`,
`streams/{GlFanout,ImpulseStreams,ImpulseHubService}.kt`,
`cluster-widgets/source/v1.0/minimalist/` (`components/camera/`, `mainMenu.js`, `main.js`,
`state.js`, `night.style.css`, `theme.xml`), `Themes/v1.0/minimalist/{app.html,theme.xml}`,
`cluster-widgets/{package.json,dev/check-minimalist-camera.mjs}`, THEME_GUIDE and architecture docs.

Risks, all to confirm on the car:
- Surface order on D3 (camera above the AA/CarPlay map, under the WebView).
- Stopping and re-requesting the phone map when "Sobrepor mapa" changes (1.2 s debounce).
- CPU with the camera on the cluster and a map or app running.
- "Principal" is whatever view the car's AVM has selected (rear by default).
- A regular app sent to the cluster would have the camera drawn over it.

Next steps: install the debug APK and Minimalist 1.0.17 (renumbered 1.0.10 at commit) on the car (a stale
`/data/local/tmp/app.html` overrides the theme in debug builds); publish the theme OTA only
after that check.

### Follow-up, same day

Centro = full XML app area; Ambas added (`ClusterCameraHost` accepts `full`). Note that Minimalist
overrides the XML area for apps at runtime (`updateAppDimensions`, e.g. x=400 y=0 1120×720 with the
default mask); the camera follows the XML, as asked. To check on the car: 360° centred is enlarged
2.7× and shows only the middle 30% of its height; graph labels over a pinned camera may be faint.

### Centred camera area, final

The centred camera follows the map, not the XML rect (this supersedes the note above): theme bar
insets, and x=1498 on card 0. Not mirrored: the manual `aaClusterMapCustomBounds` preference, which
no screen in the app writes. With a bar set to "Só com/sem Projeção" the camera follows the bars as
drawn, since the camera does not count as a projection.

## 2026-12-08 — Refuel INFO closes 500 ms later

Owner request: `AFTER_UNLOCK_MS` 4000 → 4500 and the no-reading fallback 5000 → 5500. BACK still
closes at once. `RefuelReadyAlertTest` 10/10; not installed or seen on the car.

### Installed on the car — 2026-12-08 08:16

Debug APK from v10 `4c2976f6` + the uncommitted camera changes; Minimalist 1.0.17 copied into
`files/themes/minimalist` (previous `app.html` / `theme.xml` kept as `*.bak-pre-camera`; the car had
1.0.15). AOT-compiled. Impulse process restarted once so the theme reloaded.

Seen on the car: Câmera item present, 360° on the right live in under a second, Principal centred
at 1920×720 with the side options, no crash or camera error logged, steering keys working. One CPU
sample with the camera on: Impulse 89% of one core (no baseline). The owner was testing live; map
interplay, warnings, the car's card and Ambas are not yet confirmed.

### Version at commit

The owner asked for the preview branch version + 0.0.1: `bobaoapae/preview` ships Minimalist 1.0.9,
so this is 1.0.10 (it replaces the local 1.0.16/1.0.17 numbering). The car's copy still says 1.0.17
and will not be offered 1.0.10 as an update; copy the files over when installing.

### Second round, same day (after commit `f9db2c8d`)

Uncommitted: `ClusterCameraHost.kt`, `GlFanout.kt`, `InstrumentProjector2.kt`,
`AaClusterVideoHost.kt` (`NATIVE_CARD_LEFT` now internal), the Minimalist camera files and
`night.style.css`, the check script, built theme and docs.

To confirm on the car (none of it run there):
- warning over a centred camera: crop at x=1498, fade into the native masks, no seam;
- the camera surface is now translucent (needed for that fade): check the picture looks as before;
- right camera over a running AA/CarPlay map (layer order is from code reading only);
- readability of the speed and menu with the new side bars; "Ambas" keeps a shorter left fade so
  the top view stays visible.

### Posição Centro → Direita did nothing on the car — 2026-12-09 (fixed, theme only)

Cause: `handleSteeringWheelKey` runs twice per wheel key (`window.onKeyEvent` plus
`bridge.subscribeKeys`); its 50 ms debounce drops the copy only if the first run ends in time. The new
side-shade canvases made that run take longer on the car, so the copy toggled the position straight
back (car log: side rect, then the centred rect 76–250 ms later, on every ENTER). Fix in
`minimalist/src/core/main.js`: the debounce window also starts when handling ends (`finally`);
`cameraScreen.js` keeps drawn shade masks in a Map. Reproduced in the simulator with a 150 ms
`toDataURL` and each key sent twice; after the fix each ENTER toggles once. Built theme md5
`0b67083edc9c32351243326cdcc6abf0` copied to the car (previous kept `app.html.bak-camera-r5`), Impulse
restarted once. Not yet confirmed by the owner pressing the keys. Risk: none outside Minimalist key
handling (debounce is only longer by the handling time).

### Camera tweaks from the owner — 2026-12-09 (theme only, on the car, not committed)

- No "Iniciando câmera…" text: the picture appears when the host reports `live` ("Câmera indisponível" stays).
- "Câmera oculta pelo mapa" fades after 4 s (once per appearance).
- New option "Direções" (after "Sobrepor mapa", enabled only for Centro + Sobrepor mapa = Sim): `ocultar`
  (default) hides the host's TBT card while the camera covers the map (`html.camera-tbt-off` hides
  `#impulse-tbt-host` and the theme's own `.dashboard-tbt-strip`), `compacto` shows a one-line TBT at the top
  (`camera/compactTbt.js`, theme-drawn, subscribes to `app.navigation.directions` only when first wanted),
  `padrao` leaves the card alone. No bridge, contract or Kotlin change.
- Map no longer stops when merely selecting "Câmera" with Sobrepor mapa = Sim: `blocksMap` is true only
  while the camera is pinned (Sempre visível = Sim). The slow return of the map came from that stop
  (AA/CarPlay slot restart). Unpinning still restarts the map; blocking nothing at all would be a one-line change.
- Theme md5 `be12467905e61407097451eeb3be0507` on the car (backup `app.html.bak-camera-r6`). Simulator-tested
  (host card stand-in, notice timer, option cycling, `dev/check-minimalist-camera.mjs`). Not yet seen on the car.

### Second round installed on the car — 2026-12-08 09:11

Debug APK (v10 `f9db2c8d` + the uncommitted second round) via `adb push` + `pm install -r -t`;
Minimalist 1.0.10 copied into `files/themes/minimalist` (previous files kept as `*.bak-camera-r1`).

Seen on the car: camera live in direct mode, centred "Principal" with the side bars (one screenshot);
the owner switched card 0 <-> 1 with the wheel and the camera went 1498 px + fade <-> 1920 px each
time (logs only, no picture of the faded edge); LEFT/RIGHT keys still delivered after the install.

Not checked: warning crop, right camera over a map, popup position, "Ambas". The car went out of
reach about 09:13 (PC back on the home Wi-Fi).
- `cmd package compile -m speed -f` answered Success but dumpsys still said `quicken`: recheck and
  recompile on the next connection (boot-time AA mount is sensitive to slow starts).
- With "Sobrepor mapa = Sim" the AA cluster stream was still `streaming=true` (no map shown on D3 and
  no theme `setAaClusterMapEnabled` call seen in logcat). Who asked for it: A confirmar.

## 2026-12-08 — Overscan reverted while the car is off

- Files: `services/BottomBarService.kt`, `broadcastReceivers/BottomBarBootReceiver.kt`. Not committed.
- Car check: power off, confirm `wm overscan` is 0 and `bottom_bar_overscan_power screenOn=false` is in cluster-diagnostics; power on, no inset before the bar, bar overscan back after.
- Risks: engine_state 10 (ACC) and 14 count as screen off, so apps run under the bar there. If the head unit loses power without an off event, or Shizuku is down then, the saved overscan stays.
- Installed on the car 2026-12-08 21:33 (debug, includes the uncommitted camera changes), AOT compiled. Bar service running, D0 overscan (0,0,0,10) with the screen on. Power cycle not yet checked.

### Camera sizing, 2026-12-08 evening (uncommitted; app on the car, theme not)

Replaces the "match width, crop top and bottom" rule for the centred camera (owner). The theme asks
for the picture's own rectangle: centred 360° 700x720, Principal 1056x720, Ambas 1756x720; right
1360..1920 x 95..660. `ClusterCameraHost` treats a centred rectangle as full screen.
To confirm on the car: the warning / card-0 fade in this new form (`GlFanout.setEdgeFade`).
Shared checkout note: `BottomBarService.kt` / `BottomBarBootReceiver.kt` had another session's edits;
leave them out of camera commits and camera APKs.

At 21:33 another session installed a build of this checkout, which already holds these app changes
(installed APK md5 = the checkout's 21:32 APK). The Minimalist theme on the car is still the 09:11
one: with that pair the centred camera has a hard edge on card 0 and is hidden during warnings,
until the new theme is copied. Unit tests not rerun after this round.

~21:42: new theme copied to the car (md5 e617bd26..., 1.0.10; backups `*.bak-camera-r2`), Impulse
restarted; camera live, owner testing with the wheel.

### Soft edges for the side camera, 2026-12-08 night (uncommitted, not on the car)

Owner: on Direita, no black filling around the camera; the picture itself dissolves on the curve of
the theme's side mask. `ClusterCameraHost` + `GlFanout.setFade` (was `setEdgeFade`): a non-centred
rectangle gets a left fade (45 % of its width) and 48 px top/bottom, to transparent; the native
masks under it are drawn back. Theme: ramp, black above/below and the CSS fades are gone for
Direita; Centro unchanged. Needs app **and** theme together (new theme on the old app = hard edges).
To confirm on the car: the look over wallpaper and over a running map.
Note for car screenshots: `screencap -d 4` has no wallpaper (transparent comes out black) and its
PNG is opaque, so it cannot be overlaid on `-d 1`.

21:55 app (md5 7f950b69...) and theme installed. Owner on the car: the right-hand black fade was
missing (the theme had switched `.mask-panel.right` off). 22:00 theme-only fix (md5 9ec3a431...,
backup `app.html.bak-camera-r4`): the right panel stays, thinned by a canvas-made CSS mask exactly
where the app lets the picture through (`SIDE_FADE_*` in cameraLogic.js must match
`ClusterCameraHost`; the check script asserts it). "OK para config" now hides after 5 s.
After the restart the camera was live. Owner confirmed on the car: the right side looks right.
Still to see: the warning / card-0 fade over the full-screen camera, and the side camera over a
running map. Rounds two to four are committed together on v10 (the "uncommitted" notes above are
how they stood at the time).

## Camera detection + night enhancement probe — 2026-12-08 (probe only)

Report: `DOCS/handoff/CAMERA-DETECTION-PROBE-2026-12-08.md`; code `scripts/experimental/camera-detection-probe/`
(force-added; the folder is gitignored). No app code changed, nothing installed.

- Real-time detection works with **YOLOv8n 320 on the TFLite GPU delegate**: 16–17 ms per frame,
  ~18–20 % of one core at 10 Hz. Cars found reliably; a partly hidden person ~10 m away scored 0.30–0.39.
- Not usable: NNAPI (no vendor driver), YOLO11n on the GPU (wrong output, TFLite 2.16.1), anything at 416 on the GPU
  (hangs in `hab_msg_dequeue` after 3–16 frames), Mirage for live boxes (1.1–1.9 s per frame; fine as a scene describer).
- Night: a tone-curve LUT (0.2 ms build, per-pixel step in the shader) is as good as Zero-DCE++ (22 ms CNN at 87x60) on these frames.
- Night frames are cluster screenshots (`screencap -d 4`), not raw qcarcam frames: Impulse's camera stream was open all evening.
- Risks: Ultralytics weights are AGPL-3.0 (A confirmar); the 416 hang may affect other GPU clients (A confirmar);
  GPU contention with the WebView cluster not measured.
- Next: people/animals behind the car (day and night) with the camera free; GL readback → detector → shader overlay
  prototype in GlFanout per the report's recommendation.
- Car state: `/data/local/tmp/detp/` (~140 MB of probe binaries, models and frames); `/data/local/tmp/det/` deleted.
- Commands: `tfl_detect` / `benchmark_model` / `mirage_probe` / `zdce_bench` on stored frames; `qcarcam_probe -n 3 -d`
  only at 07:51 with the camera idle. No Gradle build, no unit tests (no app code touched).

### Update 2026-12-09 17:50 — boot BACK replay: no press reached the head unit (06ad73cd)

Owner: after power-on, BACK took a long time to clear WARN again. Car (home LAN 192.168.1.69) runs the
12-08 21:55 camera build; its pulled base.apk contains `warning_boot_presses_replayed`,
`wallpaper-cache`, `cluster-mask-build`. Boot 17:28 (cluster-events-20261209): Impulse 13.9 s,
`aa_early_mount result=1`, `carplay_early_mount CP_EARLY`, input listener 18.6 s, boot prestart trace
(18.7–20 s) has NO `keyevent_notify`, warnings read 29.1 s (belt + TPMS), page finished 32.3 s; first
`cluster_input_key BACK` at 17:35:14 (closed belt), 17:35:16 (closed TPMS, WARN off). So the owner's
early presses (likely < ~18 s) never reached the head unit; the cluster gets the wheel keys directly.
No HU signal of the car closing a card is known (alarm list unchanged) — a confirmar.

Change: the replay now logs once per boot even with no presses (`presses`, `uptimeMs`,
`claimedEarlier`). Validation: hmask worktree (origin 7bd40d3d + this file): assembleDebug +
ClusterWarningPolicyTest 23 pass. Not installed.

## 2026-12-09 — Camera vision options (enhancer + detector)

- **Done, pushed to v10:** the two options and their implementation; design in `docs/architecture/camera-vision.md`; numbers and images in `DOCS/handoff/CAMERA-DETECTION-PROBE-2026-12-08.md` (addendum).
- **Files:**
  - `streams/GlFanout.kt` (effects programs, `visionTick`, labels);
  - new `streams/CameraVisionSettings.kt`, `CameraToneCurves.kt`, `CameraDetections.kt`, `CameraDetector.kt`;
  - `SharedPreferencesKeys` (2 keys), `BasicSettingsScreen` (2 toggles);
  - `app/build.gradle.kts` (TFLite deps, arm64-only TFLite libs, `noCompress tflite`);
  - `assets/camera_detect/` and `assets/licenses/camera-detect/NOTICE`;
  - `CameraVisionMathTest`;
  - harness `scripts/experimental/camera-detection-probe/harness/`.
- **Not done:** install and a look with the live camera, day and night (Impulse not installed by this session, per the CarPlay session's rule).
- **Risks:**
  - GPU contention with the WebView cluster and the projections (the app-freeze history in libgsl/hab);
  - GPU memory held while the detector option is on;
  - a run over 2 s parks the detector until the next process start (durable event `camera_detect kind=stalled`);
  - night tuning was only checked on cluster screenshots.
- **Next:**
  - install, turn both options on, and watch reverse at night;
  - check `cluster-diagnostics` `camera_detect` (ready/stats);
  - tune the `CameraToneCurves` constants if the look is too strong.
- **Car state:** `/data/local/tmp/fxh/` (harness dex) and `/data/local/tmp/detp/` (probe files, GPU cache). The 189 MB harness APK copy was deleted.

## 2026-12-10 — Camera vision v2 (detector tuning + options moved to Minimalist)

Installed on the car 09:37 (parked): debug APK from a clean worktree (HEAD + this change only, CarPlay assets copied in, same
file list as the usual build) and Minimalist 1.0.11 copied into `files/themes/minimalist` (old files `*.bak-camera-r7`). Theme
reloaded and logged `setClusterCameraVision enhance=true detect=false` (its defaults: the keys are new), so **detection is off
until the owner turns on Câmera > Avançado > Detecção de objetos**. Direct camera path confirmed this morning
(`camera_stream mode=direct state=live`, 08:36/08:46/09:06).

Changes:
- Missed car: the detector's 320 input aliased (one bilinear tap for a 3.3× shrink). Owner's frame: SUV 0.32 → 0.44 with
  four taps (`GlFanout.camDet`). Threshold 0.30 for every class (was 0.40 for vehicles).
- Outline: mask 160 × 160 from the interpolated logit (`CameraDetections.paintMask`, `EDGE_LOGIT`, `BOX_PAD`, `MASK_KEEP`),
  box easing (`BOX_EASE`), shader line where the mask crosses 0.5 (`FX_BODY`).
- Options: bridge 1.0.5 `setClusterCameraVision` → `CameraVisionSettings.set`; removed from `BasicSettingsScreen`. Minimalist
  menu restructured (`cameraLogic.js` pages, `cameraScreen.js` popup + `handleBack`, `main.js` BACK hook, CSS
  `.camera-advanced`). The "OK para config" hint was never hidden at start (visible when centred on the car): fixed.

Validation: unit tests 9/9, camera rules check ok, dev preview key flow, harness on the car (`suv.raw` made from the owner's
08:49 cluster screenshot; old overlays are baked into it, the new SUV outline is the thin one). Harness CPU with detect only:
45 % of one core for the harness process (same as before).

Risks / next:
- Threshold 0.30 for vehicles may add false "carro" hits; the 2-of-3 tracker should keep one-offs off. Watch on the car.
- `MASK_KEEP` 0.4 lags the outline ~0.1 s behind a moving object.
- Live check needed: turn detection on, reverse near parked cars, screenshot `screencap -d 4`.
- Publishing Minimalist 1.0.11 to the catalog is not done (bobaoapae/preview).

Commands: `./gradlew :app:testDebugUnitTest --tests "*CameraVisionMathTest*"`, `node cluster-widgets/dev/check-minimalist-camera.mjs`,
`npm run build` (Minimalist), worktree `assembleDebug -x installCarPlayAgentDependencies -x generateCarPlayBridgeAssetsDebug`,
harness `FxMain … suv.raw … detect`, push + `pm install -r -t`.

### Update 10:06 — effects on the cluster only, loading chip (installed)

Recordings (impulse-home's recorder is a hub subscriber) had the enhancement and detection burnt in; now only the cluster's own
picture gets them (`Output.effects` = not owned). Post-processing for recordings is a possible future feature in impulse-home's
player, not started. While the model loads, the cluster picture shows a pulsing "Detecção iniciando" chip. Harness: `FX_SUB=1`
adds a subscriber output (`<out>.sub.rgba`), checked plain. Installed 10:06 while parked (owner was in the Avançado popup);
detection still off on the car (theme default) until the owner turns it on.

### Update 13:43 — loading chip moved

Owner: the chip at the top right was mostly hidden. It is now centred at the bottom of the rear picture, 96 px (of 720) up so it
clears Minimalist's bottom bar, or above a side picture's soft edge. Harness-checked on the car, installed 13:43 while parked.
Owner dropped recording post-processing (no follow-up).

## CarPlay guidance without a maneuver distance — 2026-12-11 (399153ec)

Owner question: can CarPlay with Google Maps / Waze give arrows and the D3 map? A report from another
car (not measured on ours: this car has no CarPlay route since 12-07, only `carplay_session stopped`
and silent-stream restarts) said Apple Maps sends state + road + maneuver + distance; Google Maps sent
road + maneuver with no distance; Waze sent only state 0 (no route).

Code before: `CarPlayHudPolicy.textDirections` needed a guiding state AND road AND distance AND a known
unit, else inactive → no arrows and no cluster map (`CarPlayMapDemandPolicy` needs `navigating`).

Change: guiding state (ROUTE_SET / PROCEED_TO_ROUTE) + road = active. No distance or an unknown unit →
`distance=""`, `distanceM=null` (never guessed); the mapped turn/exit still go out; unmapped maneuver
stays text-only. Road still required; other states unchanged. HUD already handles an arrow with no
distance (AA does it too); theme contract unchanged (same fields, empty distance).

Validation: CarPlayHudPolicyTest 25 (new: roadAndManeuverWithoutDistance…, missingRoadFailsClosed;
updated proceedToRoute), CarPlayGuidanceTest 18, CarPlayGuidanceReaderTest 5, CarPlayMapDemandPolicyTest 6,
HudOverlayModelTest 28 pass; assembleDebug OK (build worktree C:/pr152lf/pwr). Not on the car.
Open: needs an iPhone route with Google Maps — check `carplay_guidance_trace kind=sample`
(hasDistance=false hasRoad=true active=true) and whether `carplay_cluster_video` follows (the phone
only sends cluster video if the app supports the CarPlay cluster display: A confirmar). Waze: nothing
to do on our side if it really sends no route; an always-on map while CarPlay is linked would only
help if Waze sends cluster video (A confirmar).

## 2026-12-11 — Overscan fix missing from the car build

- Inset before the bar at boot: the APK on the car (installed 2026-12-10 13:43) has neither `startOverscanPowerMonitoring` nor `bottom_bar_overscan_power`, and still writes overscan in the boot receiver. The fix is uncommitted, so a build made outside the main checkout drops it.
- Next: commit `BottomBarService.kt` + `BottomBarBootReceiver.kt`, install, test a power cycle.

## 2026-12-11 — Minimalist camera "Mostrar"
Files: minimalist `camera/{cameraLogic,cameraScreen,cameraTriggers(new),compactTbt}.js`, `core/{main,state}.js`, `styles/night.style.css`,
shared `car/carConstants.js`, `runtime/clusterRuntime.js`, `bridge/ThemeBridgeImpl.kt`, `dev/check-minimalist-camera.mjs`,
THEME_GUIDE, themes-contract-v1, built `Themes/v1.0/minimalist/app.html`. Theme version left at 1.0.11.
Commands: check script, `npm run build`, preview `minimalist-theme-dev`.
Risks / not verified:
- Turn-light and hazard values only seen at rest ("0") on the car; the 60/40 deg and 3 s thresholds are guesses to tune while driving.
- The camera may take a moment to start when called (it stays warm only 5 s after release): measure for the blind spot.
- Centro with "Sobrepor mapa = Não" and a map running: a called camera stays hidden by the map (existing rule).
Installed 2026-12-11 10:38 (parked): worktree build of d957a848 + the `ThemeBridgeImpl.kt` lines, theme copied (backup
`app.html.bak-camera-r8`). On the car the four keys are listed and readable (0/0/0/-11) and the saved "Sempre visível = Sim" shows
as "Sempre". Not yet tried: any triggered mode on the car (owner's setting left at Sempre).

### Update 2026-12-11 — detection parked, night de-bloom

- Owner: detection unreliable at speed, so parked: `CameraVisionSettings.DETECTION_ENABLED = false` (theme value ignored; Minimalist's row still shows but does nothing; another session was editing Minimalist camera files, so the row was left).
- Night enhancer de-bloom: `CameraVeil.kt` (dark-channel veil at 160x64), curves built after it, tile equalisation off, target 0.30, light unsharp. Day unchanged (scaled by darkness).
- Tuned on owner recordings 2026-12-09 19:43-20:08 (USB stick, /mnt/media_rw/1878-31DF/Android/data/com.havalh6.viewer/files/recordings, root via telnet to read). Before/after: DOCS/handoff/camera-night-debloom-before-after.jpg.
- Validation: CameraVisionMathTest 10/10; harness on the car with the new APK on 3 night frames (old vs new shader); installed 2026-12-11 10:59 parked (P), no crash, theme sent enhance=true detect=false. Not yet seen live at night.
- Risk: noise grows inside big lamp glows (gain cap 2.9x). Next: try SCI (tiny low-light model) offline on the same frames.

## Max AC na partida a frio — 2026-12-11

Arquivo: `app/src/main/java/br/com/redesurftank/havalshisuku/managers/ServiceManager.java`
(`scheduleMaxAcStartupCheck`, `traceMaxAc`, `enableMaxAcOn(String trigger)`). O Max AC não
rodava nunca na partida a frio porque só ouvia a transição de `driving_ready`, que acontece
antes do app subir. Agora há uma leitura ao vivo 20 s após o init, como a cortina já fazia.

Comandos: `gradlew :app:assembleDebug -x installCarPlayAgentDependencies` (ok); push +
`pm install -r -t` + `cmd package compile -m speed -f` no carro (192.168.1.69). O APK incluiu
alterações locais não commitadas de outras sessões (bottom bar, câmera Minimalist etc.).

Verificado no carro: o check roda e decide (`max_ac_skip below_threshold`, 25 °C < 35 °C).
Não verificado: a ativação de fato (precisa cabine ≥ limite) e o tempo de 20 s contra o HVAC
aceitar comandos tão cedo. Risco: se o app reiniciar com o carro ligado e a cabine quente, o
Max AC liga de novo (intencional). Próximo passo: num dia quente, conferir `max_ac_activate`
em `cluster-diagnostics`; o dono pode baixar o limite (padrão 35 °C, não configurado).

### Update 2026-12-11 17:31 — SCI on the camera

- Owner chose SCI after the offline compare (DOCS/handoff/camera-night-sci-compare.jpg). New `streams/CameraSci.kt` (weights + GLSL, MIT notice inside), `GlFanout.updateSci()` (conv1 pass per frame, flipV=true) and fxBody (conv2/conv3, luma gain mixed by `CameraVeil.night`). Veil now scaled by `night()` (0.32→0.24 mean) instead of darkness().
- Validation: CameraVisionMathTest 11/11; harness on car matches prototype after fixing an upside-down f1 texture; frame rate/CPU unchanged in harness; installed 17:31 parked, live day picture OK. Not seen live at night yet.
- Risk: extra GPU work per frame (one camera-sized pass + 25 fetches/pixel), unmeasured as GPU time.

## 2026-12-11 — Camera card-edge fade, OEM gauge showing through
Files: `projectors/ClusterCameraHost.kt` (`masksChanged`, `refreshInsets`, `logInsets`), `projectors/InstrumentProjector2.kt` (`updateNativeMaskViews` now wraps `applyNativeMaskViews` and calls `ClusterCameraHost.masksChanged()`).
Cause (inferred from the order of events in cluster-diagnostics): with a warning already up at theme load, the camera is placed ~0.4 s after `PAGE_STARTED`, before the native masks are visible, so the insets copy under the card-edge fade came out empty and the car's gauge showed through. The camera now copies the insets again when the masks change (150 ms debounce).
On the car: the first build (17:29) was reported as "still shows"; the 18:03 build (same fix + ac9708ba + `logInsets`) was reported fine. cluster-diagnostics 18:06: `cluster_camera kind=insets masks=true shown=true size=144x720 bottomOpaquePct=100` with a warning up. Why the 17:29 report differed is not known (A confirmar).
Risk: one inset copy + GL upload per mask update while the camera is up; `logInsets` samples ~3000 pixels per copy (log line only). AA and CarPlay maps copy their insets the same way and never re-copy on mask changes: same weakness possible, left alone (kept isolated).

## 2026-12-12 — Camera denoise + sharpening (day and night), mild day contrast

- Files: `streams/GlFanout.kt`, `streams/CameraVeil.kt`, `CameraVisionMathTest.kt`, `docs/architecture/camera-vision.md`, `DOCS/handoff/camera-clean-sharpen-*.jpg`.
- Commands: worktree build `:app:testDebugUnitTest --tests '*CameraVisionMathTest*' :app:assembleDebug -x installCarPlayAgentDependencies -x generateCarPlayBridgeAssetsDebug` (12/12, OK); installed on the car in P.
- Risks: GPU now ≈ 22–25 ms per night frame (of 33): watch for dropped camera frames on the cluster; the "Melhoria noturna" switch now also drives the daytime filter.
- Next: check live at night and on a dull day; owner should clean the rear lens (smudge low right).

## 2026-12-12 — Camera sharpening "forte" default

- File: `streams/GlFanout.kt` (constants + 8-tap local contrast in `CLEAN_FN`); docs `camera-vision.md`.
- Risk: crunchier grain/halo on very high-contrast edges (guide lines). Revert = constants back to 2.0 / 0.06 / 0.05 and drop LOCAL_CONTRAST.
- Next: owner to judge live at night.

## 2026-12-12 — Camera guide lines auto hide/show

- Files: `streams/CameraGuideLines.kt`, `streams/GuideLinesTool.java`, `streams/ImpulseStreams.kt`, `app/proguard-rules.pro`, test, `camera-vision.md`.
- Risk: lines reappear ~1 s after the car's camera screen opens (root telnet + app_process). If Impulse dies while hidden, the lines stay hidden until the next camera-screen open (that write shows them).
- Revert/off: pref `camera_hide_guide_lines` = false.

## 2026-12-12 — CarPlay map for Waze (installed 19:35, works) + D0 black recovered

- **Measured on the car:** Waze with an active route sent only guidance state 0 (19:21); Google/Apple Maps guidance and the D3 map worked (18:46-18:57).
- **Change:** see `docs/architecture/carplay-early-mount-cluster.md`, "Map for apps without route guidance". Files: `navigation/CarPlayNavigationAppState.kt` (new), `CarPlayNavigationMonitor.kt`, `CarPlayMapDemandPolicy.kt`, `CarPlayClusterController.kt`, two tests.
- **Car, 19:38, in P:** a new Waze route opened the D3 map in 0.8 s, with Waze's own map (screenshot + `carplay_phone_navigating`).
- **Next:** end a Maps route and check that the map closes (Waze: closed at 19:43:50).
- **Risk:** if CarPlay keeps the navigation state on after a Maps route ends, the map would stay open longer than before.
- **D0 black (cause unknown):** the OEM decoder was stuck; recovery steps in the same document. If it returns, capture logcat before restarting anything.

## 2026-12-12 — Waze turn data over CarPlay: open, continue 12-13

- **Goal (owner):** Waze turns as data for the HUD and the turn card. No picture reading for now.
- **Change:** guidance is requested at route start, like the OEM app: `navigation/CarPlayGuidanceRequest.kt` (new, 4 tests), `CarPlayNavigationMonitor.kt`. Background, test table and next steps: `docs/architecture/carplay-early-mount-cluster.md`, "Waze turn data".
- **On the car since 20:15:** this change plus the camera-view work. Waze still sent nothing, with the cluster display on and off.
- **RISK, check first:** Google/Apple Maps guidance was NOT tested with this change. Start a Maps route and look for `carplay_guidance_trace kind=sample state=1`. If it is missing, revert this commit.
- **Car state:** cluster display back on (`advertise=1`, CarPlay restarted 20:22), test files removed. Not checked after that: iPhone reconnected, map on D3.
- Checks: CarPlay, NavigationOwnership and AA cluster unit tests, `:app:assembleDebug` (`-x installCarPlayAgentDependencies`).

## 2026-12-12 — Night shadow floor

- File: `streams/GlFanout.kt` (one line in the SCI branch); docs + `DOCS/handoff/camera-night-shadow-floor.jpg`.
- Note: Impulse restarted twice at 19:49 before this install (not this session); another session's build may have been replaced.

## Max AC: limite, saída manual e rótulos — 2026-12-13

Arquivos: `managers/MaxAcPolicy.kt` (regras + teste), `ServiceManager.java`, `InstrumentProjector2.kt`,
`BottomBarUI.kt`, `BottomBarV2Components.kt`, `mainAcControl.js` (Minimalist), `themes-contract-v1.md`.
Instalado no carro em 2026-12-13 ~18:40 (APK + Minimalist); não commitado. O build do Minimalist
inclui as mudanças de câmera não commitadas da outra sessão (1.0.13).

Não verificado no carro: ativação com 34 °C, saída ao mexer no ventilador/temperatura e os rótulos
com o Max AC ligado (cabine abaixo do limite). Conferir `max_ac_end reason=user_change` em
`cluster-diagnostics`. Risco: mudança vinda do próprio carro até 4 s após uma escrita automática é
ignorada. Conhecido: se o Impulse reiniciar com o Max AC ligado e a cabine já abaixo do limite, o A/C
fica em 7/16 °C sem Max AC ativo (visto em 12/12 13:42).

## 2026-12-12 — Minimalist camera: shorter side fades on "Principal" (1.0.13)
- Owner: the side fades hide part of the principal view. Only that view changes: CSS fade left 22% → 10%, right 22% → 16% (menus on the right need it); 360 and "Ambas" unchanged; the right stays 0 with the car's card/warning.
- Files: minimalist `night.style.css`, `cameraScreen.js` (class `principal`), `theme.xml`, built `Themes/v1.0/minimalist`.
- Checks: `check-minimalist-camera.mjs` ok, computed fades checked in the simulator, `npm run build`. NOT installed, not seen on the car, not committed.
- Also checked: AA and CarPlay maps copy the card-edge insets only when the map window/card changes, never when the masks change (same weakness as the camera had; not observed). Not changed.

## 2026-12-12 — Side-by-side in the cluster camera: centre strip removed
- Owner asked: a side-by-side choice in the theme camera, restored after the car's 360° screen closes; strip with buttons removed.
- Measured (car in P, 20:16): the soft switch does nothing with the 360° screen closed, so a theme option is NOT added. Open test: does the picture keep side-by-side if the screen closes without `soft 0`?
- Done: while `CameraViewSelector` holds side-by-side, `GlFanout` draws only the two flanks (452 of 1056 columns each), joined in the middle; cleared at once on screen close and on R. Files: `streams/GlFanout.kt`, `managers/CameraViewSelector.kt`.
- Limit: if another view is tapped on the car's own screen while side-by-side is held, the cluster picture still has its centre removed until the screen closes (not tested).
- Checks: assembleDebug, `CameraViewTest`, `CameraVisionMathTest` pass. NOT installed, the crop not seen on the car, not committed.
- 2026-12-13 ~13:20: theme 1.0.13 (shorter fades) copied to the car (previous: `app.html.bak-camera-r9`). The app part (strip removal) is NOT installed yet: waiting for the camera-view session's install; build from a clean worktree, the main checkout holds other sessions' unfinished A/C and bottom-bar edits.
- 2026-12-13 18:33 (car in P): app installed = a407e388 + my `CameraViewSelector`/`GlFanout` hunks (clean worktree). App restarted, theme loaded, no crash. Strip removal not yet seen on the car.
- Hold test 2026-12-13 13:16 (owner, wheel button): side-by-side does NOT stay after the screen closes (single view 2 s and 15 s later; the app's `soft 0` ran at close, a close without it was not tried). So no theme option.
- Seen during the test: parking guide lines appeared on the cluster camera and `camera_guide_lines ok=false` was logged (value=1 not confirmed). Not investigated.

## 2026-12-14 — Camera "Lateral" tried and removed; side cameras findings

- Built a "Lateral" choice cut from the 360° top view (Minimalist 1.0.14, bridge 1.0.6); the owner wanted the
  car's real side camera instead, so it was removed before committing. Theme is 1.0.15; bridge stays 1.0.5.
- The real side camera (`SEL` 3/4) shows only while the car's 360° screen is open and does not survive closing
  (`docs/avm-camera-commands.md`). Open question for later, with the owner: open the screen on a blind spot
  (covers the centre display; behaviour at road speed untested).
- Committed with this: the shorter fades and the side-by-side strip removal. The strip removal also applies to
  hub subscribers' copies of the picture while side-by-side is on (not gated on `effects`).
- Validation: camera checks, `npm run build`, `:app:assembleDebug`, `CameraViewTest`, `CameraVisionMathTest`,
  `CompatTranslationLayerTest` (stale 1.0.5 expectation fixed). Strip removal not yet seen on the car.
