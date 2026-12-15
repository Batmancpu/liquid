# Liquid Glass Lab 1.1.0 — Interaction & polish update

A refinement release focused on tactile interaction and presentation, built on the same pinned Shayxo renderer.

## What changed

- Added four interaction feels: Calm, Rubbery, Jelly and Reduced motion.
- Added a persisted elasticity-strength control.
- Rubbery and Jelly use Shayxo's Pullable response: press growth, resisted pull, material stretch/squeeze and spring return.
- Added a dedicated free-body drag capsule in Playground so the stronger follow-and-release behaviour can be felt directly.
- Kept long list rows non-pullable so vertical scrolling does not compete with glass interaction.
- Updated Settings panels to use the theme-aware Glass.Regular material and squircle corners.
- Refined the app header and Playground instructions; touch-response controls are available without adding more screens.
- Preserved the original seven scenes, four advanced labs, QWEA0 defaults export and three local reports.

## Device-performance context

The previous OPPO CPH2531 report showed 59.7 average derived Compose frame-clock FPS with a 16.77 ms p95 interval. This is a useful 60 Hz frame-clock baseline, not a GPU-presented FPS measurement. This release adds interaction feedback in the existing renderer; physical-device touch feel and frame pacing still need a retest.

## Compatibility and limitations

- The rubber response is Shayxo's public Pullable interaction API; it does not port QWEA0's Android View scale animator pixel-for-pixel.
- The free-body mode is used only on the standalone demo capsule. Generic cards remain anchored; list rows do not pull; GlassEffectContainer members use the container's shared material and are not independently interactive.
- Reduced motion disables elastic geometry.
- No telemetry or network reporting is added.

## Installation and signing

Application ID remains com.batmancpu.liquidglasslab and versionCode increases to 2. The CI build uses the runner debug key. If Android rejects an in-place update because its signing certificate differs from the installed v1.0.0 build, uninstall v1.0.0 before installing v1.1.0. Export any reports or presets you need before uninstalling; app-private settings may be cleared by uninstall.
