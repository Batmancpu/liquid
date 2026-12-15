# Pinned upstreams

The CI build must use these immutable revisions. Do not silently switch to a newer main; audit and record any version bump first.

| Project | Repository | Pinned revision | Source date | Purpose |
|---|---|---|---|---|
| QWEA0 | https://github.com/QWEA0/Liquid-Glass-Android | 09006632f03cd07eb5341a27b16175eee0fcd1ab | 2026-12-08 | Scenes, source defaults, settings inventory and reference interactions |
| Shayxo | https://github.com/shayann07/liquidglass | 9effb52bcb9d36e8048666b935f9d4ac46b99b47 | 2026-11-18 | Actual Compose Liquid Glass renderer, advanced components and library gallery |

## Build strategy

The playground-release.yml workflow clones Shayxo at the pinned revision and overlays app sources from this repository into the sample app module. This keeps Shayxo library modules and the Gradle catalog aligned with the exact renderer source. QWEA0 is pinned as the defaults/feature reference; the app does not bundle or use its View renderer.

## Known compatibility boundary

QWEA0 is an Android View library with its own AGSL and classic CPU/C++ pipelines. Shayxo is a Compose Multiplatform renderer. These APIs are not interchangeable. The playground must use Shayxo for every displayed glass effect and explicitly classify unmatched QWEA0-only parameters instead of pretending to support them.
