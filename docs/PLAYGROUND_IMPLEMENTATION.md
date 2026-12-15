# Liquid Glass Playground — implementation specification

Owner approval: 15 December 2026. Target repository: Batmancpu/liquid, main. Completion gate: APK and SHA256 both present and verified in a GitHub Release.

## Product boundary

A new installable Compose Android app, package com.batmancpu.liquidglasslab, isolated under playground/. The existing keyboard/IME, its package ID and its Gradle build stay untouched. The app uses Shayxo's current Compose renderer; QWEA0 is the functional reference for scene inventory, controls, defaults and initial demo values, not a second rendering backend.

## Pinned source revisions

- QWEA0: QWEA0/Liquid-Glass-Android at 09006632f03cd07eb5341a27b16175eee0fcd1ab (8 December 2026).
- Shayxo: shayann07/liquidglass at 9effb52bcb9d36e8048666b935f9d4ac46b99b47 (18 November 2026).
- Workflow checks out these exact commits. Moving main heads are not used during a build.

## Scene inventory

### Seven retained QWEA0 scenes

1. Playground: live material preview, shapes, touch interaction, material switching and live settings.
2. Text: type scale/weight, text inside/outside glass, foreground contrast and background detail.
3. Backdrop: saturated/patterned/gradient/local-image backgrounds, brightness and dynamic content. Image access via Android Photo Picker; no broad storage permission.
4. Overlays: dialogs, dropdowns, sheets, toasts/panels and overlapping material.
5. Merge: multiple pieces inside GlassEffectContainer, spacing-driven fusion and separation.
6. Widgets: buttons, chips, tabs, navigation components, lens/interaction and foreground adaptation.
7. List: scrollable glass cards, selection and glassScrollEdge.

QWEA0 HOME and CONTROL_CENTER are excluded from code/navigation; app dashboard/navigation is a neutral scene launcher, not a reproduction of either removed demo.

### Four Advanced Labs

1. Advanced Components / Engine Gallery: Shayxo GlassGallery; Regular/Clear/Thick, squircle and arbitrary path, interactive glass, GlassEffectContainer, GlassTabBar, glassEffectID and namespaces, Glass.Lens, toolbar/tab variants and custom GlassStyle.
2. Motion & Tab Bar: interactive selection lens, tap/hold/drag/release, morph identity, liquid fusion and tab selection.
3. Accessibility & Fallback: reduce transparency, increase contrast, reduced motion policy, shader capability and visible fallback comparison. Android's lack of a system Reduce Transparency switch is represented as an app control, not misreported as a system setting.
4. Performance Lab: explicit start/stop timing sample; report Compose frame-clock interval distribution, average derived FPS and p50/p95 intervals, plus runtime heap, SDK/shader/backdrop capability and render-scale settings. Never label Compose frame-clock intervals as GPU-presented frame times.

## Settings and state

- Live settings grouped by material, refraction/geometry, dispersion/colour, interaction, grouping, render scale, accessibility and backgrounds.
- Controls: material/preset, refraction band/depth, blur radii, dispersion, index of refraction, bevel/corner power, specular, tint absorption, rim softness, render scale, reduce transparency and increase contrast.
- Save settings locally; restore on launch. Include reset-to-QWEA0 baseline, reset-to-Shayxo default, reset-current-scene and restore-last-saved.
- Custom named presets stored locally, with duplicate/save/delete and apply.
- Scene state is scoped; global appearance/material can be applied across scenes. No network account or cloud sync.

## Defaults and compatibility ledger

Maintain independent records for (a) QWEA0 LiquidGlassView constructor defaults, (b) QWEA0 demo initialisation (enableDynamicBackground=true and label), and (c) current Shayxo style/settings. Record QWEA0 commit and relevant source paths in exports.

Every QWEA0 setting is classified:
- Native: directly represented by a Shayxo public parameter/API.
- Mapped: equivalent public behaviour, with its mapping explained.
- Approximate: only a related visual effect can be expressed.
- Unsupported: no equivalent; display as unsupported, do not expose a fake live control.

Examples: QWEA0 refraction height/bevel/falloff map approximately to Shayxo refraction depth/band/style profile; dispersion strength maps to Shayxo dispersion; press response maps to .interactive(); shape corner radius maps to Compose Shape. QWEA0's classic C++/Kotlin CPU algorithms, CPU blur-method selection and exact per-channel aberration offsets are not Shayxo controls. A QWEA0 gravity-sensor highlight is not to be claimed as native Shayxo behaviour unless the pinned public API exposes it.

## Three one-tap reports

1. Copy QWEA0 defaults: fixed source-derived value inventory plus source revision/path.
2. Copy live system report: device make/model (not serial), Android release/API, display density/resolution/refresh rate when available, battery saver, available sensor types, LiquidGlassSupport.hasShaders and hasBackdropBlur, app version, active scene/settings and measured performance sample (or not sampled).
3. Copy complete report: combine the above with compatibility statuses and active preset.

Reports stay local; clipboard is written only after the user taps Copy. Exclude serial/IMEI/Android ID/advertising ID, installed-app inventory, personal image contents/URIs, screenshots, typed text, clipboard history and network telemetry.

## Build and release

- CI checks out exact Shayxo and QWEA0 source revisions; overlays committed app sources and config into Shayxo's sample app module; uses Shayxo's checked-in wrapper/catalog/toolchain and library modules.
- Build release APK; run available unit tests; validate package ID/version, APK readability and apksigner verify; compute SHA256.
- Publish APK and .sha256 sidecar to GitHub Releases as a prerelease; fetch release metadata and verify both assets.
- CI debug signing is temporary runner signing. It is not a stable keystore across independent runners; in-place updates are not promised. Never commit a private keystore.

## Acceptance

All seven original scenes usable; four advanced labs usable; Home and Control Center absent; settings affect the Shayxo renderer; unsupported QWEA0 controls honestly labelled; three copy actions produce accurate local reports; settings/presets persist; build checks pass; signed APK and checksum assets are downloadable from GitHub Releases. OPPO Reno10 5G visual/performance testing remains an owner-side device gate after release and is not inferred from CI.
