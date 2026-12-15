# Liquid — implementation and acceptance roadmap

Updated 16 November 2026 IST. Entries are **planned** unless checked and evidence is linked in the ledger.

## Phase 0 — reliability and memory

- [x] Inspect main branch, Android and React architecture, previous CI failure and license notes.
- [x] Research cross-window blur versus shader access and Apple's materials guidance.
- [x] Establish and commit `AGENTS.md`, `context.md`, chronological ledger and decision log (`d84bd36`).

## Phase 1 — first native cross-app Liquid test APK

- [x] Add missing `android.useAndroidX` configuration (independent compile result pending).
- [x] Implement a translucent IME window and paint an ambient-blur-compatible chassis (device result pending).
- [x] Implement Android cross-window background blur with runtime capability check/listener and visible fallback (device result pending).
- [x] Draw rounded keys with subtle rim highlights, key press response, high-contrast light/dark labels (visual test pending).
- [ ] Preserve functioning typing, delete, enter, shift, numeric mode and secure-field policies.
- [ ] Run offline/privacy audit, clean debug Android build and verify artifact path/package metadata.
- [ ] Offer installable APK and record exact run, source SHA and checksums when available.

## Phase 2 — device proof (owner on OPPO Reno10 5G, ColorOS 15)

- [ ] Enable/select Liquid as Android keyboard and type in **at least three unrelated apps**; don't accept only in-app demo.
- [ ] Test backgrounds with bright blue, red, green, grey, black, moving/scrolling imagery; record whether a real live haze responds.
- [ ] Test power saver, blur-disabled fallback, light/dark system theme, rotation, keyboard dismiss and resize; check transparency flicker.
- [ ] Confirm no input lag, excessive heat or idle rendering, crash or privacy issue. Record phone results as owner-reported.

## Phase 3 — optical polish after device gate

- [ ] Use evidence to tune blur radius, alpha and per-key rim response for legibility.
- [ ] Benchmark QWEA0 native optics against lightweight shaders. Keep any external library licenses and avoid incompatible GPL source.
- [ ] Tune touch affordance, suggestion strip, bottom row, switcher and accessibility to Apple-inspired proportions.
- [ ] Decide production naming/package/signing separately. No production merge into brrrBoard without an explicit user decision.

## Phase 4 — standalone Liquid Glass Playground (approved 15 December 2026)

- [x] Audit current QWEA0 and Shayxo main revisions and pin exact upstream commits.
- [x] Confirm repository boundary: preserve the existing keyboard and create a separate app under playground/.
- [x] Define seven retained QWEA0 scenes; exclude Home and Control Center.
- [x] Define four advanced labs and QWEA0-to-Shayxo setting compatibility rules.
- [ ] Create the Compose app overlay, manifest, independent application ID and release build configuration.
- [ ] Implement seven QWEA0-inspired scenes using Shayxo as the sole glass renderer.
- [ ] Implement Advanced Components/Engine Gallery, Motion & Tab Bar, Accessibility & Fallback, and Performance labs.
- [ ] Implement live settings, separate QWEA0 defaults, presets, persistence and reset/restore.
- [ ] Implement three local-only one-tap reports and verify their fields against source/runtime.
- [ ] Add pinned-upstream build workflow, unit/UI checks, APK/signature/package validation and SHA256.
- [ ] Publish APK and checksum in GitHub Releases; verify both download assets. This is the completion gate.
- Explicit exclusions: do not add QWEA0 Home or Control Center; do not alter the existing IME or brrrBoard; do not claim real-device performance until the owner tests the APK on the OPPO Reno10 5G.

## Phase 4 progress update — 15 December 2026

- [x] Pin QWEA0 and Shayxo commits and document the compatibility boundary.
- [x] Create isolated Compose app sources/configuration under playground/app/ (package com.batmancpu.liquidglasslab); preserve the existing keyboard.
- [x] Implement seven QWEA0-inspired scenes; Home and Control Center are excluded.
- [x] Add four advanced labs and Shayxo Material 3 showcase.
- [x] Add Photo Picker backdrop import, settings/presets and defaults/compatibility reports.
- [x] Add three local one-tap copy reports and third-party licence assets.
- [ ] Compile, run tests and validate APK metadata/signature on GitHub Actions.
- [ ] Publish and verify APK and SHA256 in GitHub Releases. No release is claimed until that gate passes.

## Phase 4 release result — 15 December 2026

- [x] Build and run app unit tests on GitHub Actions.
- [x] Assemble release APK.
- [x] Validate application ID com.batmancpu.liquidglasslab, version 1.0.0, zip alignment and APK signature.
- [x] Generate SHA256 sidecar.
- [x] Publish prerelease tag liquid-glass-playground-v1.0.0 and all APK/checksum/licence assets.
- [x] Download APK and checksum from GitHub Release and verify checksum in CI.
- [ ] Owner-side install and interaction/performance testing on OPPO Reno10 5G remains outstanding; CI success is not device verification.

Release URL: https://github.com/Batmancpu/liquid/releases/tag/liquid-glass-playground-v1.0.0
APK SHA256: f6f7a6af9d4e299de47660d8572683956334ec3076d9ac161e7ba10b8e780cbc

## 1.1.0 interaction/polish release — 15 December 2026

- [x] Add Calm, Rubbery, Jelly and Reduced motion interaction selections.
- [x] Add persisted elasticity strength, live system report fields and direct unit tests of pull response configuration.
- [x] Add dedicated free-body drag test capsule in Playground.
- [x] Keep list rows non-pullable to protect scroll gesture ownership.
- [x] Refine app header, Settings glass panels and squircle corners.
- [x] Build/test, validate package/version/signature, publish APK and SHA256, download assets and verify checksum.
- [ ] Re-test touch feel, UI and frame pacing physically on OPPO Reno10 5G.
  
Release: https://github.com/Batmancpu/liquid/releases/tag/liquid-glass-playground-v1.1.0
APK SHA256: 36274da82f4129417141d1e3fa2a408790170c1c560d7afc00a1116052ae4954
