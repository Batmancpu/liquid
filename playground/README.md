# Liquid Glass Playground

Standalone Android playground source and build overlay. It does not modify the existing keyboard app.

See ../docs/PLAYGROUND_IMPLEMENTATION.md for the product scope, scene inventory, compatibility rules, reports, privacy boundaries and acceptance criteria.

See UPSTREAMS.md for pinned QWEA0 and Shayxo source revisions.

The playground/app tree is overlaid onto Shayxo's apps/sample module by .github/workflows/playground-release.yml. The workflow checks out Shayxo at the pinned revision, builds the release APK, validates package/signature, computes SHA256 and publishes both assets. To build manually, clone Shayxo at the exact recorded commit, copy playground/app over apps/sample, and run ./gradlew :sample:assembleRelease from the Shayxo root.
