# Liquid — live continuation checkpoint

Updated 16 November 2026 (IST). Read `AGENTS.md` before modifying anything; full chronology in `docs/SESSION_LEDGER.md`.

## Goal and boundaries

Deliver a first working, installable Android **Liquid Glass IME** from `Batmancpu/liquid`: keyboard works in unrelated apps; Android compositor can reveal live, app-dependent background haze where the device permits it; clean glass keycaps and readable layout; robust opaque/translucent fallback. Use public Android APIs and no screen capture. Keep `brrrBoard` untouched.

## Source of truth at start of this session

- Target repo: `https://github.com/Batmancpu/liquid`; branch `main`; audited starting SHA `6417dffb89a7a05dcbfe6155c5f62181f5d51606` (19 October 2026).
- Native Android source lives under `android/`, module `:app` by Gradle mapping. Package/application ID currently `com.mangoloads.expmango`, Android minSdk 26, compileSdk/targetSdk 34.
- React/Vite `src/` models the visual look **inside a web page**, and is not the deployed Android keyboard. README currently describes the React lab and overstates native optical implementation.
- Current native IME (`MangoImeService`, `MangoKeyboardView`) draws an opaque dark rectangle; it does **not** invoke `Window.setBackgroundBlurRadius` or monitor `isCrossWindowBlurEnabled`.
- Latest pre-session CI run `39292839403` failed at `:app:checkDebugAarMetadata`: root `gradle.properties` missing `android.useAndroidX=true`. No successful APK can be inferred from this run.
- `docs/JULES_LIQUID_GLASS_TASK.md` describes the environmental blur goal and QWEA0 optical reference, but QWEA0 is **not currently a Gradle dependency**. `docs/THIRD_PARTY.md` incorrectly presents it as pinned; verify claims before repeating.

## Feasibility and design decision

- Android 12+ cross-window background blur can show underlying app content via the system compositor if supported and enabled. It may be restricted by device settings, battery saving and some media scenes. API documentation: https://source.android.com/docs/core/display/window-blurs and https://developer.android.com/reference/android/view/Window.
- Android's AGSL shader can treat drawing **within the IME app**, but does not thereby obtain arbitrary other apps' pixels: https://developer.android.com/develop/ui/views/graphics/agsl/using-agsl.
- Apple guidance describes Liquid Glass as a distinct functional/control layer, advises sparing use and legibility: https://developer.apple.com/design/human-interface-guidelines/materials. We target a similar feel, not a claim of Apple's private implementation.
- Preferred approach: native cross-window blurred translucent IME chassis + custom key rim/specular drawing + opaque fallback. Avoid MediaProjection, screenshot loops and a WebView keyboard.

## Current batch and next action

**Batch 0 complete:** handoff foundation committed on `main` as `d84bd36e0f655f1d25c8bbc762c8ec678b8928c0`.

**Batch 1 committed:** AndroidX build configuration and handoff as `377de3e16c45abf061e1fdff5d4a48ce5cbb300f`. No successful Actions run for that SHA was yet visible when Batch 2 began; do not call Batch 1 independently compile-tested.

**Batch 2 committed:** `1aaae3c32be3f5e6caf18a4170e5deb69c3bdfb2` on `main`. Native `MangoImeService` sets the actual InputMethodService window transparent, observes cross-window blur enablement and sets `Window.setBackgroundBlurRadius` on Android 12+; `MangoKeyboardView` draws a semi-transparent light/dark glass surface with rim/specular details, measured phone-sized height and opaque fallback; launcher displays capability and cross-app test instructions; app/IME labels say Liquid Glass. Local `scripts/audit-offline.sh` and `git diff --check` passed. **No new CI build has appeared** for `377de3e` or `1aaae3c` after the Git Data API ref updates; only the preceding docs-only failed run is visible. The browser is not signed in to trigger Actions manually. Next: use the connected GitHub Contents API for a legitimate handoff checkpoint, re-check CI trigger, inspect build logs, resolve compiler errors, and offer an APK only after successful assembly. Cross-app behavior remains phone-unverified.

**Build success:** GitHub Actions run `43800132882` on `60bace1` passed Android compile, APK assembly, offline audit and artifact upload. Earlier “no new CI” note is superseded.

**Batch 3:** ship a direct GitHub Releases APK using the gated `release:` Actions path and standard temporary debug signing. The release has to be verified before being called live. Critical known risk: Android docs require the window to be both translucent and floating for `setBackgroundBlurRadius` to show; the system IME may be nonfloating. This is a device feasibility test. Permanent signing needs securely configured GitHub Actions secrets; do not publish a keystore.

## Release state

No verified new APK from this session yet. Do not claim installation, OEM blur support, optical performance or battery performance without evidence.

## 2026-12-15 — New isolated Liquid Glass Playground

- Owner approved a standalone playground with all agreed QWEA0 demonstrations except Home and Control Center, Shayxo advanced components, motion, accessibility/fallback and performance labs, full settings/presets, three one-tap reports, and a signed APK plus SHA256 in GitHub Releases.
- Repository boundary: Batmancpu/liquid, branch main. Preserve the existing native IME and React project. New app source and release workflow live under playground/.
- Pinned upstreams: QWEA0/Liquid-Glass-Android at 09006632f03cd07eb5341a27b16175eee0fcd1ab (main, 8 December 2026); shayann07/liquidglass at 9effb52bcb9d36e8048666b935f9d4ac46b99b47 (main, 18 November 2026). Use exact commits, not moving branch heads.
- Architecture: separate Compose Android application assembled against the pinned Shayxo source checkout in CI. CI overlays only committed playground/app/ sources and app configuration into Shayxo's sample module. This avoids changing the existing android/ IME build toolchain. New package ID: com.batmancpu.liquidglasslab.
- Retained QWEA0 scenes: Playground, Text, Backdrop, Overlays, Merge, Widgets and List. Home and Control Center are excluded.
- Advanced labs: Shayxo Engine Gallery/advanced components, Motion & Tab Bar, Accessibility & Fallback, and Performance. Include a QWEA0-to-Shayxo compatibility map.
- Keep three separate configurations: QWEA0 library defaults, QWEA0 demo initialisation, and current Shayxo runtime settings. Provide Copy QWEA0 Defaults, Copy Live System Report and Copy Complete Report. Runtime reports use a strict field allowlist; no device identifiers, installed-app inventory, screenshots, typed content or network telemetry.
- Compatibility boundary: QWEA0 View/AGSL/classic CPU settings do not all have direct Shayxo Compose equivalents. Classify every setting as native, mapped, approximate or unsupported; never show a non-functional control as live.
- Release gate: build/test the new app from pinned Shayxo; verify APK package ID, version, metadata and signature; generate SHA256; publish APK and checksum in GitHub Releases; fetch the release and verify both assets. Temporary CI debug signing is not a stable key across independent runners, so do not promise in-place upgrade compatibility.
- Current status: source audit and plan complete; implementation and release workflow not yet committed at this checkpoint. No APK is claimed.
- Next: implement the isolated app sources in small commits, add release automation, and resolve CI errors until release assets are verified.

## Live checkpoint — 15 December 2026, playground implementation

- Latest source commit before release workflow: 995205d4d4a7ef0eaa6106ed9ff250286642803d.
- The isolated Compose app exists under playground/app/ with application ID com.batmancpu.liquidglasslab. Existing android/ IME and React lab remain untouched.
- Pinned build sources are in playground/UPSTREAMS.md. Shayxo main is the renderer; QWEA0 is a feature/defaults reference.
- Source implementation is committed: seven QWEA0-inspired scenes (not Home or Control Center), four advanced labs, Shayxo Material 3 showcase, app settings/presets, QWEA0 compatibility/default report and three local copy reports. Backdrop selection uses Photo Picker.
- Verification status: no Gradle compile/test has run yet. Do not describe the app as build-verified, installed or device-tested. No release APK exists at this checkpoint.
- Next: commit the dedicated playground-release workflow, monitor CI, inspect build logs, fix errors in small commits, and continue until APK plus SHA256 are published and verified in GitHub Releases.

## CI recovery — 15 December 2026

- First playground workflow run 49512016538 fetched the pinned Shayxo source and overlaid the app successfully, but failed during Kotlin DSL configuration because the pinned Gradle catalogue did not contain libs.junit. The compiler had not yet reached application Kotlin sources; no APK or Release was created.
- Fix committed: JUnit dependency now uses explicit Maven coordinate; scroll-edge call uses Shayxo's exact ground parameter. Next workflow rerun will be the first Kotlin source compilation.

## CI recovery — namespace adjustment (15 December 2026)

- Run 49512395029 passed the pinned-source checkout and overlay, then Kotlin compilation exposed that Shayxo's sample activities reference R in namespace com.wexpa.liquidglass.sample.
- The overlay now preserves that original resource namespace but uses independent applicationId com.batmancpu.liquidglasslab. No APK or release exists yet; next run verifies Kotlin compilation and tests.

## Release checkpoint — 15 December 2026

- First published playground: Liquid Glass Lab 1.0.0.
- Source commit: b581f91dbc6bc73c8d033cd2d922cf3b71e2b8c1.
- GitHub Actions run 49512992277 completed successfully. Unit tests, release assembly, package/application-ID validation, zip alignment, apksigner verification, artifact upload, release publication, release asset download and SHA256 sidecar verification all passed.
- Release: https://github.com/Batmancpu/liquid/releases/tag/liquid-glass-playground-v1.0.0
- APK asset: https://github.com/Batmancpu/liquid/releases/download/liquid-glass-playground-v1.0.0/LiquidGlassLab-v1.0.0.apk (10,432,450 bytes).
- SHA256: f6f7a6af9d4e299de47660d8572683956334ec3076d9ac161e7ba10b8e780cbc
- Checksum asset: https://github.com/Batmancpu/liquid/releases/download/liquid-glass-playground-v1.0.0/LiquidGlassLab-v1.0.0.apk.sha256
- Installed package ID: com.batmancpu.liquidglasslab. Signing uses the CI runner's debug signing configuration, not a persistent keystore; updates from fresh CI runners may require reinstall.
- Device verification: no owner-side installation/visual/performance test on OPPO Reno10 5G is claimed. CI proves build/tests/signature/package/release assets, not device runtime quality.
- QWEA0 defaults report: source verified against pinned commit. Library constructor defaults are separate from ProfessionalDemoActivity initialisation; the main demo override is enableDynamicBackground=true plus its demo label and glassAppearanceListener. Do not include HeroShowcaseActivity presentation-only values as the normal launch defaults.

## Liquid Glass Lab 1.1.0 — interaction refinement release (15 December 2026)

- Release: https://github.com/Batmancpu/liquid/releases/tag/liquid-glass-playground-v1.1.0
- APK: https://github.com/Batmancpu/liquid/releases/download/liquid-glass-playground-v1.1.0/LiquidGlassLab-v1.1.0.apk
- Package: com.batmancpu.liquidglasslab; version 1.1.0; APK size 10,448,834 bytes.
- SHA256: 36274da82f4129417141d1e3fa2a408790170c1c560d7afc00a1116052ae4954
- Checksum sidecar: https://github.com/Batmancpu/liquid/releases/download/liquid-glass-playground-v1.1.0/LiquidGlassLab-v1.1.0.apk.sha256
- CI run 49518390385 succeeded: tests, release build, APK package/version, zip alignment, signature, workflow artifact, release upload, download and sha256sum --check.
- Interaction refinement: selectable Calm/Rubbery/Jelly/Reduced motion modes; adjustable elasticity; Rubbery/Jelly use Shayxo GlassInteraction.Pullable; dedicated Free-body Playground capsule; list rows are deliberately non-pullable; settings panels use theme-aware Glass.Regular and squircle corners; updated header and Playground instructional copy.
- The prior OPPO CPH2531 frame-clock sample (59.7 derived FPS / 16.77ms p95) is a 1.0.0 baseline only. No physical-device touch/performance verification of 1.1.0 is claimed.
- CI debug signing remains temporary; a later CI build may not support in-place update. Back up/export anything needed before uninstall/reinstall.
