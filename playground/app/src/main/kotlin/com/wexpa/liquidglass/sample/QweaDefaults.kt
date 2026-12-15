package com.wexpa.liquidglass.sample

object QweaDefaults {
    const val SOURCE_REVISION = "09006632f03cd07eb5341a27b16175eee0fcd1ab"
    const val SOURCE_URL = "https://github.com/QWEA0/Liquid-Glass-Android"

    private val values = linkedMapOf(
        "enableBackdropBlur" to "true",
        "enableChromaticAberration" to "true",
        "enableChromaticDispersion" to "false",
        "enableShadow" to "false",
        "enableEdgeHighlight" to "true",
        "edgeHighlightBorderWidth" to "1.5 px",
        "edgeHighlightOpacity" to "100 (0–100)",
        "blurMethod" to "SMART",
        "highQualityBlur" to "false",
        "downsampleScale" to "2",
        "globalDownsampleFactor" to "1.0",
        "enableOptimizedCapture" to "false",
        "aberrationDownsample" to "0.5",
        "aberrationRedOffset" to "0.0",
        "aberrationGreenOffset" to "-0.05",
        "aberrationBlueOffset" to "-0.10",
        "dispersionThickness" to "100.0",
        "dispersionFactor" to "1.5",
        "dispersionGain" to "7.0",
        "dispersionDownsample" to "0.5",
        "displacementScale" to "70.0",
        "blurAmount" to "0.0625",
        "saturation" to "140",
        "aberrationIntensity" to "2.0",
        "elasticity" to "0.15",
        "enablePressEffect" to "true",
        "pressScale" to "0.95",
        "cornerRadius" to "999 px",
        "overLight" to "false",
        "displacementMode" to "STANDARD",
        "useShaderPipeline" to "true",
        "material" to "REGULAR",
        "bevelWidth" to "48 px",
        "refractionHeight" to "160 px",
        "edgeSoftness" to "0",
        "adaptiveLensScale" to "true",
        "refractionOutward" to "false",
        "refractionNoFold" to "false",
        "refractionFalloff" to "2.0",
        "dispersionStrength" to "0.10",
        "enableSensorHighlight" to "false",
        "enableAdaptiveTint" to "false",
        "glassTint" to "TRANSPARENT (0x00000000)",
        "accessibilityMode" to "AUTO",
        "enableDynamicBackground (library default)" to "false",
        "enableDynamicBackground (demo initialisation)" to "true",
        "useHardwareBlurWhenPossible" to "true",
        "chromaticAberrationMode" to "AUTO (automatic implementation selection)",
        "aberrationUseBilinearInterpolation" to "true",
        "collectFrameStats" to "true",
        "debugApiLevelCap" to "Int.MAX_VALUE (no cap)",
        "debugUseNativeBackdrop" to "false",
        "backdropSource" to "null (direct parent)",
        "primaryShape" to "null (whole view)",
        "secondaryShape" to "null (no secondary shape)",
        "shapeBlendSmoothing" to "48 px",
        "cornerRadiusTopLeft/TopRight/BottomRight/BottomLeft" to "999 px (pill defaults)"
    )

    fun report(): String = buildString {
        appendLine("QWEA0 LIQUID GLASS — SOURCE DEFAULTS")
        appendLine("Repository: " + SOURCE_URL)
        appendLine("Pinned source revision: " + SOURCE_REVISION)
        appendLine("Source paths: liquidglass/src/main/java/com/example/liquidglass/LiquidGlassView.kt")
        appendLine("Demo initialisation: app/src/main/java/com/example/liquidglass/ProfessionalDemoActivity.kt")
        appendLine("These are QWEA0 View-engine constructor defaults, not Shayxo defaults. The main demo activity additionally sets enableDynamicBackground=true. Units/ranges remain as declared by QWEA0.")
        appendLine()
        values.forEach { (name, value) -> appendLine(name + ": " + value) }
        appendLine()
        appendLine("The demo activity additionally sets the main glass view's enableDynamicBackground=true and installs a demo label/appearance listener.")
        appendLine("The QWEA0 scene inventory has nine scene identifiers; this playground intentionally retains seven and excludes HOME and CONTROL_CENTER.")
    }

    fun compatibilityReport(): String = """
        QWEA0 → SHAYXO COMPATIBILITY
        Native: Shayxo GlassStyle material variants, refraction depth/band, fine/wide blur, dispersion, specular, tint absorption, rim softness, corner/bevel powers, renderScale, reduceTransparency and increaseContrast.
        Mapped/approximate: QWEA0 pressScale and touch elasticity → Glass.interactive(response = GlassInteraction.Pullable), adding press growth, resisted pull, material stretch/squeeze and spring return; the geometry is not pixel-identical to QWEA0's View transform. QWEA0 cornerRadius → Compose Shape; QWEA0 merge geometry → GlassEffectContainer; QWEA0 scroll-edge blur → glassScrollEdge.
        Approximate: QWEA0 refractionHeight/bevelWidth/falloff → Shayxo refractionDepth/refractionBand/GlassStyle profile; QWEA0 blurAmount/saturation/edge opacity → related Shayxo material parameters; adaptive tint → Shayxo material/appearance settings.
        Unsupported: QWEA0 SMART/BOX/IIR/NEON CPU blur selection; C++ vs Kotlin aberration backend; exact per-channel RGB aberration offsets; QWEA0 native backdrop-capture/debug switches; automatic gravity-sensor highlight unless supported by the pinned Shayxo public API.
        A compatibility label is not evidence of pixel-identical output. The app uses Shayxo for rendering and does not run QWEA0's View renderer.
    """.trimIndent()
}
