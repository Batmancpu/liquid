# Liquid — append-only engineering/session ledger

Every batch starts with its scope and base SHA, and ends with actual verification evidence. Do not silently remove earlier entries. `context.md` always points at the latest live state.

## 2026-11-16 IST — Batch 0: restore project continuity and investigate feasibility

- **Owner request:** “find my Liquid Glass repository, deeply think on it” and inspect the other actively developed repositories for “agents.md context files, AI files and everything”; “every change should be noted in there in small batches”. Follow-up: “make this keyboard exactly like that” and “Give me the best APK that I can install on my phone” with the critical constraint that glass must work “outside the app”.
- **Starting source:** `main` SHA `6417dffb89a7a05dcbfe6155c5f62181f5d51606`; clean checkout; latest pre-session Actions failure: https://github.com/Batmancpu/liquid/actions/runs/39292839403 .
- **Reference continuity practices inspected:** `Batmancpu/brrrBoard/AGENTS.md` + `PROJECT_CONTEXT.md`, `Batmancpu/Player/AGENTS.md` + `PROJECT_CONTEXT.md` + `DEVELOPMENT_LOG.md`, `Batmancpu/CurrentLens/AGENTS.md` + `context.md`. Adopt small, frequent commits; a short resume checkpoint; immutable chronology; exact tests/failures; separate implemented, CI verified and phone verified; maintain only `main`.
- **Investigation:** Native `android` module is currently an opaque custom `MangoKeyboardView`; it does not use `Window.setBackgroundBlurRadius`, `WindowManager.isCrossWindowBlurEnabled`, or custom Android optics. React `src/` has CSS blur/optics simulation but does not run as the system keyboard. The latest CI failed at `:app:checkDebugAarMetadata` because `android.useAndroidX` is absent. `docs/JULES_LIQUID_GLASS_TASK.md` calls for native IME blur but its status is aspirational; `docs/THIRD_PARTY.md` inaccurately says QWEA0 is pinned.
- **Research:** Apple's design guidance differentiates control-layer glass from ordinary content material and prioritizes legibility. Android AOSP supports cross-window compositor blur on API 31+ when enabled, but its runtime shader cannot automatically sample unrelated app content. References and chosen/rejected approaches: `docs/DECISIONS.md`.
- **Batch 0 changes:** Create `AGENTS.md` (agent contract), `context.md` (resume state), `docs/DECISIONS.md` (source-backed tradeoffs), `docs/ROADMAP.md` (ordered gates), and this ledger. These files are documentation only and cannot create an APK or prove device behavior.
- **Verification:** Repository source, previous workflow steps and failure logs inspected through GitHub; local checkout and `git log` checked. Full Android build **not yet run** in this batch.
- **Next:** Fix AndroidX build blocker and wire real native IME window blur in small batches. Run Actions, inspect logs and publish debug APK link only after successful artifact. Keep brrrBoard untouched.

## 2026-11-16 IST — Batch 1: AndroidX build unblock

- **Start SHA:** `d84bd36e0f655f1d25c8bbc762c8ec678b8928c0` (`main`, continuity docs committed).
- **Goal:** clear precisely evidenced `:app:checkDebugAarMetadata` failure so CI can reach the Kotlin compiler and actually assemble a debug APK.
- **Change:** root `gradle.properties` enables `android.useAndroidX=true` (AndroidX dependencies declared by `android/build.gradle.kts`), with bounded JVM allocation and Kotlin formatting convention. `context.md`, `docs/ROADMAP.md` and this ledger are updated in the same batch to keep the resume point honest.
- **Why:** previous run `39292839403` states `Configuration :app:debugRuntimeClasspath contains AndroidX dependencies, but ... android.useAndroidX ... is not enabled. Set android.useAndroidX=true in gradle.properties`. There was no file at repository root.
- **Choice / rejection:** change the missing Gradle property, not disable necessary AndroidX dependencies or upgrade unrelated toolchains.
- **Verification pending when authored:** `git diff --check`, `./scripts/audit-offline.sh`, then GitHub Actions `:app:assembleDebug`. If CI proceeds and reveals the next error, record and fix it separately. No APK/device validation claimed in this entry.
- **Follow-up:** pushed to `main` as `377de3e16c45abf061e1fdff5d4a48ce5cbb300f` through GitHub Git Data API after local `git push` lacked credentials. Local `scripts/audit-offline.sh` passed and `git diff --check` passed before commit. As of the initial follow-up check, a workflow run for that exact SHA had not appeared; **compile not yet verified**.
- **Next:** inspect the resulting Actions job, then implement native compositor blur in the IME service and transparent keyboard render in Batch 2.

## 2026-11-16 IST — Batch 2: real cross-app IME window blur and glass view

- **Start SHA:** `377de3e16c45abf061e1fdff5d4a48ce5cbb300f` (`main`, AndroidX patch on remote). This batch is scoped to native Android; React is deliberately unchanged.
- **Owner acceptance:** Glass must appear while using the keyboard in apps **other than Liquid's own launcher**; a web or Activity-only prototype does not satisfy it. Produce a first installable test APK, not a pixel-perfect finished Apple keyboard claim.
- **Plan:** `MangoImeService.kt` detects `WindowManager.isCrossWindowBlurEnabled`, monitors state changes, gives its IME window a transparent drawable and sets `Window.setBackgroundBlurRadius`; clear composing history between editors. `MangoKeyboardView.kt` supplies a measured-height glass chassis with translucent fills, light/dark labels, rim/specular highlights and opaque fallback; fix stale suggestion hitboxes. `MainActivity.kt` and `strings.xml` expose a clearly labelled Liquid Lab test entry and capability/status instructions. `context.md` and roadmap updated with truthfully pending validation.
- **Design choices:** compositor-owned blur only, a subtle translucent keyboard paint over it, visual fallback when unsupported. No MediaProjection, screenshot loop, background frame sampling, or heavy idle shader. Keep the current package/signing identity and offline policy. Refrain from promising pixel-wise external refraction.
- **Verification when planned:** GitHub Actions `:app:assembleDebug` after batch and `scripts/audit-offline.sh`; exact run and failures to be added later. Cross-app appearance on OPPO remains unverified until owner tests it.
- **Implemented file details:** `MangoImeService.kt` wires Android API 31+ background blur, cross-window state listener and teardown, clears preceding-word context on editor switch, and makes the actual IME `Dialog` window drawable transparent. `MangoKeyboardView.kt` adds explicit 290dp measurement, translucent system-night-aware paint, lighter keycaps/rims/highlight strokes, gesture press feedback, an always-present opaque fallback when system blur is off, new suggestion hitbox rebuilding, iOS-inspired modifier glyphs and punctuation bottom row. `MainActivity.kt` adds system blur enabled/disabled status and instructions to test in another app; `strings.xml` labels the app/keyboard Liquid Glass Lab. `context.md`, roadmap and this ledger track the batch.
- **Caveat:** Kotlin/Android compilation and phone performance have not yet been checked at authoring time. The Android blur flag is a system capability signal, not proof of pixel-visible blur on OPPO. No full optical cross-app refraction claim is made.

## 2026-11-16 IST — Batch 3: release-channel delivery

- **Owner request (verbatim excerpts):** “start giving me the releases and release section with a temporary signing key or a permanent signing key if you can make that without my interference”; “Dude, give me the direct APK download link. One click copy format right here”.
- **Starting SHA:** `60bace177472508ef3760f4cf2375d361aac1bb6` on `main`.
- **Verified:** run https://github.com/Batmancpu/liquid/actions/runs/43800132882 completed successfully: offline audit, `:app:assembleDebug`, APK path validation, artifact upload ID `14196356649` (ZIP 4,596,817 bytes). This does **not** prove phone-visible blur.
- **Changes:** `.github/workflows/build-test-apk.yml` adds `contents: write` for the workflow token and a strict `release:` commit / `main` / push gate for making a public prerelease APK + SHA256; `docs/RELEASE_NOTES_ALPHA.md` describes install, tests, temporary signer and known limitations; this ledger and `context.md` are updated for continuity.
- **Signing choice:** standard temporary Gradle debug signing, since these tools cannot set an encrypted GitHub Actions secret for a permanent key. Rejected committing a private keystore to a public repository. Future updates might require uninstall due to signature mismatch.
- **Critical research:** Android's `Window.setBackgroundBlurRadius` documentation requires a translucent **floating** window. A normal `InputMethodService` may be nonfloating. Do not call cross-app blur proven. Source: https://developer.android.com/reference/android/view/Window ; https://source.android.com/docs/core/display/window-blurs .
- **Verification pending:** push the `release:` commit, inspect build and publishing steps, verify the GitHub Release asset and direct download URL. Add a follow-up status entry with the result, SHA256 and next action.

## 2026-12-15 IST — Playground Batch 0: source audit and implementation authorization

- Owner request: create a standalone Android Liquid Glass playground using QWEA0 demonstrations and Shayxo LiquidGlass as the actual rendering engine; retain Playground, Text, Backdrop, Overlays, Merge, Widgets and List; exclude Home and Control Center; add advanced components, motion, accessibility/fallback and performance labs; implement settings, defaults/presets and three one-tap reports; publish APK and SHA256 in GitHub Releases.
- Approval: owner explicitly authorized implementation and APK creation on 15 December 2026.
- Start: main SHA 5bd5001961fe0ec4f0e69006ae55754518779044; parent tree 90481ba66ba49cbc2ad20c4de29a5874ccf7bb6f.
- Upstream pins: QWEA0 main 09006632f03cd07eb5341a27b16175eee0fcd1ab (8 December 2026; source currently declares app version 2.0.11); Shayxo main 9effb52bcb9d36e8048666b935f9d4ac46b99b47 (18 November 2026). Recorded in playground/UPSTREAMS.md.
- Repository inspection: Batmancpu/liquid already has a separate native IME app and legacy React lab. Do not replace or upgrade either. New package ID com.batmancpu.liquidglasslab; use a CI overlay on Shayxo's pinned sample project so its own library modules and Gradle catalogue remain aligned with the renderer source.
- QWEA0 inventory: source enumerates nine scene keys; retain seven and omit HOME and CONTROL_CENTER. Current LiquidGlassView.kt exposes lens, blur, dispersion, interaction, CPU/GPU, accessibility and debug controls. ProfessionalDemoActivity.createGlassView() initialises enableDynamicBackground=true and supplies a demo label; other constructor defaults remain source defaults in that method.
- Shayxo API inspected: LiquidGlassTheme, Glass/GlassStyle, Modifier.glassEffect, GlassEffectContainer, glassEffectID, rememberGlassNamespace, GlassTabBar, GlassGallery, Modifier.glassScrollEdge and LiquidGlassSupport. Shayxo Compose library is the only renderer. Unsupported QWEA0-specific CPU algorithms and sensor behaviour must be called out, not fabricated.
- No source files, branch refs or workflows changed in Batch 0. No build or APK claimed. Next batch creates the app shell and modules, followed by scene/settings/reporting implementation and release automation.

## 2026-12-15 IST — Playground Batch 1: app foundation and settings

- Start: 5bd5001961fe0ec4f0e69006ae55754518779044. Source and product specification were pinned in Batch 0.
- Commits: ac56324753f412318540845d8938c2edf5d558b6 (Compose entry point, persistent settings/presets, QWEA0 defaults/report layer); dcabaed1a8f5ce8e6d3f400e6843b3b0a42f38c4 (separate Android app build config, launcher manifest, unit-test scaffold); 76a89d50bfa3156d065c466f8323cfe66de602cd (full activity class name in manifest and expanded Shayxo optical model controls).
- New application ID: com.batmancpu.liquidglasslab. Source path playground/app/. Existing keyboard module and React lab were not modified.
- Implemented: app navigation, state saving, local named presets, seven original scene routes, four advanced-lab routes, material/profile and optical settings, reset-to-Shayxo defaults, QWEA0 approximation, and three one-tap reports. Copy actions are explicit and local. Reports exclude unique device IDs, installed apps, image contents/URIs and typed content.
- Verified against pinned QWEA0: enableDynamicBackground library default false, ProfessionalDemoActivity override true; aberrationUseBilinearInterpolation true; collectFrameStats true; GPU-blur preference true; debug API cap Int.MAX_VALUE; debug native backdrop false. Report differentiates library defaults and demo overrides.
- Tests added: QweaDefaultsTest checks pinned source reference, high-value defaults and unsupported CPU implementation labels. No Gradle run has occurred yet; compile/test status is pending.

## 2026-12-15 IST — Playground Batch 2: scenes and advanced labs

- Commits: bd5780fe823239759c4375b20f9065e5d6c456a6 (seven QWEA0-inspired scenes plus four advanced labs); 4304a6b691630404a786b5de2c719e5880146d4d (shared settings-card access and report timestamp compatibility); 9545e4ffee575bf58f319700d5125bd6ea56669b (local Photo Picker and animated test backdrop); ddf26a5e0841934d5f01a6e93d4c1ce52bdd12af (Shayxo Material 3 showcase from pinned shared sample source).
- Retained scenes: Playground, Text, Backdrop, Overlays, Merge, Widgets and List. Home and Control Center are not in the LabScene enum/navigation and no demo implementation is copied for them.
- Advanced labs: Advanced Components includes the pinned Shayxo GlassGallery, GlassTabBar, GlassEffectContainer, squircle/custom geometry, namespace morphing and the actual MaterialShowcase from liquidglass-material3; Motion Lab includes interactive selector, tab bar and glass morph; Accessibility/Fallback Lab controls app-level reduceTransparency/contrast and reports Shayxo capabilities; Performance Lab measures a five-second Compose frame-clock interval sample and explicitly does not call it GPU-presented FPS.
- Backdrop image input uses Android Photo Picker and a downsampled in-memory bitmap. No broad media/storage permission, network request or report inclusion of the image URI/content is implemented.
- Settings expanded to cover Shayxo profile, index of refraction, fine share, bevel, Fresnel, edge/counter light, shadows, tint lift, legibility, mirror and held-lens parameters in addition to core controls.
- Verification status: source is committed but still not compiled or tested; the next CI run is the first compile test.

## 2026-12-15 IST — Playground Batch 3: distribution preparation

- Commit: 995205d4d4a7ef0eaa6106ed9ff250286642803d.
- Added complete QWEA0 MIT license, Shayxo Apache 2.0 license, Shayxo NOTICE, combined third-party notices and release notes under playground/.
- Signing plan: release APK uses Gradle's debug signing on the CI runner. This is an experimental installable build; do not promise an identical signer across fresh workflow runners or seamless in-place upgrades.
- No release workflow has yet run and no APK is claimed. Next: add the dedicated GitHub Actions workflow, build/test against the exact Shayxo commit, inspect compiler/build logs and publish/verify the APK and checksum.

## 2026-12-15 IST — Playground CI attempt 1 and build-script recovery

- Workflow commit: e743d7ae7a0011f6f5dc1a016f1d2543430f29b2; run 49512016538.
- Passed: own repo checkout, Java 21 setup, Gradle cache, pinned Shayxo fetch and revision verification, app overlay verification.
- Failed at Gradle script compilation before app Kotlin source compilation: Shayxo's pinned version catalogue has no `libs.junit` alias (unresolved reference in playground app build.gradle.kts). No APK was generated and no release step ran.
- Fix: declare JUnit 4.13.2 explicitly in the isolated app build file. API review also found that pinned Shayxo's glassScrollEdge extension expects `ground`, not `background`; corrected that argument.
- Next: rerun workflow and inspect first Kotlin compiler/test result.

## 2026-12-15 IST — Playground CI attempt 2 and namespace recovery

- Workflow run 49512395029 passed repository checkout, Java/Gradle setup, pinned Shayxo fetch and app overlay. Gradle configured and compiled Kotlin sources, but failed both debug/release compilation in the pinned upstream CalibrationActivity.kt because the app overlay changed the Android namespace from com.wexpa.liquidglass.sample and therefore generated R in a different package.
- This is an integration namespace mismatch, not an engine or rendering error. Fix: preserve Shayxo's original namespace com.wexpa.liquidglass.sample (required by its sample sources) while keeping the new installed applicationId com.batmancpu.liquidglasslab. The launcher activity stays fully qualified. No APK was produced.
- Next: rerun CI, address any subsequent application-specific compile or unit-test errors, then validate and publish.

## 2026-12-15 IST — Playground release 1.0.0: verified success

- Final source SHA: b581f91dbc6bc73c8d033cd2d922cf3b71e2b8c1 on main.
- Workflow run: https://github.com/Batmancpu/liquid/actions/runs/49512992277 — completed success.
- Verification steps passed: pinned Shayxo revision fetch, app overlay, :sample:testDebugUnitTest, :sample:assembleRelease, APK discovery, aapt package/version check, zipalign check, apksigner verification, SHA256 generation/check, artifact upload, GitHub Release publication, release asset download and downloaded checksum verification.
- Release: https://github.com/Batmancpu/liquid/releases/tag/liquid-glass-playground-v1.0.0 (published prerelease).
- APK: LiquidGlassLab-v1.0.0.apk, 10,432,450 bytes; package com.batmancpu.liquidglasslab; SHA256 f6f7a6af9d4e299de47660d8572683956334ec3076d9ac161e7ba10b8e780cbc.
- Checksum: LiquidGlassLab-v1.0.0.apk.sha256; workflow downloaded the release asset and sha256sum --check passed.
- Other release assets: QWEA0 MIT license, Shayxo Apache 2.0 license, Shayxo NOTICE and combined third-party notices.
- Signing note: the release uses the CI runner's debug key. It is temporary and not guaranteed to be identical across fresh runners; a later fresh release may require uninstall/reinstall.
- Device gate outstanding: APK is not claimed as installed or visually/performance verified on the owner's OPPO Reno10 5G. Owner should test scenes, Photo Picker, settings persistence and reports; CI cannot emulate the OEM runtime.
- Defaults-report fidelity audit: pinned QWEA0 LiquidGlassView constructor defaults were checked. ProfessionalDemoActivity.createGlassView() for the normal playground initialises enableDynamicBackground=true and sets a demo label plus a glassAppearanceListener; it does not override the lens/blur values in that normal initialisation block. The separate HeroShowcaseActivity overrides are presentation-only and must not be conflated with the standard playground's initial values.

## 2026-12-15 IST — Liquid Glass Lab 1.1.0 interaction refinement: verified release

- Final feature source commit: 9a53d8af9702c46536952991aabff3c7aa4a421a.
- CI workflow run: https://github.com/Batmancpu/liquid/actions/runs/49518390385 — completed success.
- Passed: pinned Shayxo fetch, app overlay, app unit tests (including Rubber/Jelly/Reduced Motion parameter checks), release build, package/version validation, ZIP alignment, apksigner verification, workflow artifact upload, Release publication, Release asset download and checksum verification.
- Release: https://github.com/Batmancpu/liquid/releases/tag/liquid-glass-playground-v1.1.0
- APK: LiquidGlassLab-v1.1.0.apk; 10,448,834 bytes; package com.batmancpu.liquidglasslab; versionCode 2 / versionName 1.1.0.
- SHA256: 36274da82f4129417141d1e3fa2a408790170c1c560d7afc00a1116052ae4954
- Features: Rubbery and Jelly use Shayxo GlassInteraction.Pullable, with persisted strength; free-body test capsule uses GlassPullShape.Free; normal generic surfaces use Adaptive; long list rows are non-pullable; ReducedMotion response disables elastic pull; settings cards/header and corner shape were refined.
- Test recovery history: removed test relying on Android local JVM org.json stub; corrected test import to com.wexpa.liquidglass.GlassPullShape. Final unit tests passed.
- Signing caveat: runner debug certificate is temporary; future CI release may require uninstall/reinstall if signer differs and app-private settings/data may be lost.
- Device verification: no physical OPPO CPH2531 run of 1.1.0 is claimed. Previous 1.0.0 report was a baseline only; owner should check actual tactile response and frame pacing on device.
