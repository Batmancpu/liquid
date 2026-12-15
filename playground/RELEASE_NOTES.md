# Liquid Glass Lab 1.0.0 — Experimental

A standalone Android experimentation app built on Shayxo LiquidGlass, with the QWEA0 demonstration inventory and settings/defaults as a source reference.

## Included

- Seven QWEA0-inspired scenes: Playground, Text, Backdrop, Overlays, Merge, Widgets and List.
- QWEA0 Home and Control Center scenes are intentionally excluded.
- Four additional labs: Advanced Components, Motion, Accessibility & Fallback, and Performance.
- Shayxo's engine gallery and Material 3 glass showcase.
- Live optical controls, named presets, local persistence, reset to Shayxo defaults and QWEA0 approximation.
- Three one-tap local reports: QWEA0 defaults, live system report and complete report.
- Local image selection through Android Photo Picker; no broad storage permission and no image upload.

## Rendering and compatibility

Shayxo LiquidGlass is the only renderer in the app. QWEA0's Android View renderer is not included. QWEA0-specific controls with no equivalent in Shayxo are labelled unsupported or approximate in the compatibility report.

The Performance Lab reports Compose frame-clock intervals, not GPU-presented frame times. Shader capability detection is not proof of device-specific performance.

## Privacy

No analytics, network telemetry, account, typed-content capture or screenshot capture is implemented. Reports are generated locally and copied only after the user taps a copy action. Reports exclude serial numbers, advertising IDs, installed-app inventory, personal image contents and image URIs.

## Device testing

This APK is a CI-built experimental release. It has not been verified on the owner's OPPO Reno10 5G. Please test installation, each scene, image selection, settings/preset persistence and report copying on the device. Report any failure with the Complete Report and a description of the steps that reproduced it.

## Signing

The APK uses the GitHub Actions runner's debug signing configuration. This certificate is temporary and may not match a later clean runner build; in-place updates between releases are not guaranteed.
