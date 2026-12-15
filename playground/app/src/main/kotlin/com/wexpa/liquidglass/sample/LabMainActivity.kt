package com.wexpa.liquidglass.sample

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.wexpa.liquidglass.Glass
import com.wexpa.liquidglass.GlassStyle
import com.wexpa.liquidglass.GlassProfile
import com.wexpa.liquidglass.GlassInteraction
import com.wexpa.liquidglass.GlassPullShape
import com.wexpa.liquidglass.GlassSquircleShape
import com.wexpa.liquidglass.GlassSquircleShape
import com.wexpa.liquidglass.GlassTabBar
import com.wexpa.liquidglass.LiquidGlassSupport
import com.wexpa.liquidglass.LiquidGlassTheme
import com.wexpa.liquidglass.LocalGlassAdaptiveQuality
import com.wexpa.liquidglass.glassEffect
import kotlinx.coroutines.delay
import org.json.JSONObject
import kotlin.math.roundToInt

class LabMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { LiquidGlassLabApp() }
    }
}

enum class LabScene(val title: String, val advanced: Boolean = false) {
    PLAYGROUND("Playground"),
    TEXT("Text"),
    BACKDROP("Backdrop"),
    OVERLAYS("Overlays"),
    MERGE("Merge"),
    WIDGETS("Widgets"),
    LIST("List"),
    ADVANCED_COMPONENTS("Advanced Components", true),
    MOTION("Motion Lab", true),
    ACCESSIBILITY("Accessibility", true),
    PERFORMANCE("Performance", true)
}

private enum class LabSection(val label: String) {
    EXPLORE("Explore"), SETTINGS("Settings"), REPORTS("Reports")
}

data class LabSettings(
    val material: String = "Regular",
    val dark: Boolean = true,
    val interactive: Boolean = true,
    val adaptiveQuality: Boolean = false,
    val refractionDepth: Float = 14f,
    val refractionBand: Float = 24f,
    val blurRadius: Float = 1.5f,
    val wideKernel: Float = 10f,
    val dispersion: Float = 0.07f,
    val specular: Float = 0.55f,
    val tintAbsorption: Float = 0f,
    val tintAmount: Float = 0.10f,
    val tintPreset: String = "Blue",
    val rimSoftness: Float = 0f,
    val cornerPower: Float = 2f,
    val bevelPower: Float = 2f,
    val renderScale: Float = 1f,
    val reduceTransparency: Float = 0f,
    val increaseContrast: Float = 0f,
    val opticalProfile: String = "Measured",
    val indexOfRefraction: Float = 1.5f,
    val fineShare: Float = 0.34f,
    val bevel: Float = 1.5f,
    val fresnel: Float = 0.10f,
    val edgeLight: Float = 1f,
    val counterLight: Float = 0.35f,
    val contactShadow: Float = 1f,
    val innerShadow: Float = 0.07f,
    val tintLift: Float = 0f,
    val legibility: Float = 0.6f,
    val mirror: Float = 0f,
    val heldLens: Float = 0f,
    val heldMagnification: Float = 0f,
    val interactionMode: String = "Rubbery",
    val elasticity: Float = 0.75f
) {
    fun glassStyle(): GlassStyle {
        val base = when (material) {
            "Clear" -> GlassStyle.Clear
            "Thick" -> GlassStyle.Thick
            "Toolbar" -> GlassStyle.toolbar(dark)
            "Chrome" -> if (dark) GlassStyle.DarkChrome else GlassStyle.Chrome
            else -> GlassStyle.inApp(dark)
        }
        val tint = when (tintPreset) {
            "Rose" -> Color(0xFFFF5577)
            "Violet" -> Color(0xFF9B75FF)
            "Green" -> Color(0xFF45C88A)
            "Amber" -> Color(0xFFFFB547)
            else -> Color(0xFF5797FF)
        }
        return base.copy(
            profile = when (opticalProfile) {
                "Legacy" -> GlassProfile.Legacy
                "Held" -> GlassProfile.Held
                "Lens profile" -> GlassProfile.Lens
                else -> GlassProfile.Measured
            },
            refractionDepth = refractionDepth.dp,
            refractionBand = refractionBand.dp,
            blurRadius = blurRadius.dp,
            wideKernel = wideKernel.dp,
            dispersion = dispersion,
            specular = specular,
            tint = tint.copy(alpha = tintAmount),
            tintAbsorption = tintAbsorption,
            rimSoftness = rimSoftness.dp,
            cornerPower = cornerPower,
            bevelPower = bevelPower,
            indexOfRefraction = indexOfRefraction,
            fineShare = fineShare,
            bevel = bevel.dp,
            fresnel = fresnel,
            edgeLight = edgeLight,
            counterLight = counterLight,
            contactShadow = contactShadow,
            innerShadow = innerShadow,
            tintLift = tintLift,
            legibility = legibility,
            mirror = mirror,
            heldLens = heldLens,
            heldMagnification = heldMagnification
        )
    }

    fun interactionResponse(freeBody: Boolean = false): GlassInteraction {
        val strength = elasticity.coerceIn(0f, 1f)
        val pullShape = if (freeBody) GlassPullShape.Free else GlassPullShape.Adaptive
        return when (interactionMode) {
            "Calm" -> GlassInteraction.Calm
            "Reduced motion" -> GlassInteraction.ReducedMotion
            "Jelly" -> GlassInteraction.Pullable.copy(
                pressScale = 1.20f,
                pressGrowth = (5f + 2f * strength).dp,
                pressLift = 0.15f + 0.05f * strength,
                pullFollow = 0.20f,
                pullElongation = 0.09f + 0.034f * strength,
                pullWidthRatio = 1.0f,
                pullLimit = 0.5f,
                pullShape = pullShape
            )
            else -> GlassInteraction.Pullable.copy(
                pressScale = 1.10f + 0.05f * strength,
                pressGrowth = (3f + 2f * strength).dp,
                pressLift = 0.10f + 0.08f * strength,
                pullFollow = 0.20f,
                pullElongation = 0.06f + 0.05f * strength,
                pullWidthRatio = 1.0f,
                pullLimit = 0.5f,
                pullShape = pullShape
            )
        }
    }

    fun glass(freeBody: Boolean = false, interactionEnabled: Boolean = true): Glass {
        val selected = when (material) {
            "Identity" -> Glass.Identity
            "Lens" -> Glass.Lens(1.4f)
            else -> Glass(glassStyle())
        }
        return if (interactive && interactionEnabled && material != "Identity") {
            selected.interactive(response = interactionResponse(freeBody))
        } else selected
    }

    fun encode(): String = JSONObject()
        .put("material", material)
        .put("dark", dark)
        .put("interactive", interactive)
        .put("adaptiveQuality", adaptiveQuality)
        .put("refractionDepth", refractionDepth.toDouble())
        .put("refractionBand", refractionBand.toDouble())
        .put("blurRadius", blurRadius.toDouble())
        .put("wideKernel", wideKernel.toDouble())
        .put("dispersion", dispersion.toDouble())
        .put("specular", specular.toDouble())
        .put("tintAbsorption", tintAbsorption.toDouble())
        .put("tintAmount", tintAmount.toDouble())
        .put("tintPreset", tintPreset)
        .put("rimSoftness", rimSoftness.toDouble())
        .put("cornerPower", cornerPower.toDouble())
        .put("bevelPower", bevelPower.toDouble())
        .put("renderScale", renderScale.toDouble())
        .put("reduceTransparency", reduceTransparency.toDouble())
        .put("increaseContrast", increaseContrast.toDouble())
        .put("opticalProfile", opticalProfile)
        .put("indexOfRefraction", indexOfRefraction.toDouble())
        .put("fineShare", fineShare.toDouble())
        .put("bevel", bevel.toDouble())
        .put("fresnel", fresnel.toDouble())
        .put("edgeLight", edgeLight.toDouble())
        .put("counterLight", counterLight.toDouble())
        .put("contactShadow", contactShadow.toDouble())
        .put("innerShadow", innerShadow.toDouble())
        .put("tintLift", tintLift.toDouble())
        .put("legibility", legibility.toDouble())
        .put("mirror", mirror.toDouble())
        .put("heldLens", heldLens.toDouble())
        .put("heldMagnification", heldMagnification.toDouble())
        .put("interactionMode", interactionMode)
        .put("elasticity", elasticity.toDouble())
        .toString()

    companion object {
        private const val PREFS = "liquid_glass_lab_settings"

        fun load(context: Context): LabSettings {
            val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("settings", null)
            return runCatching { if (raw == null) LabSettings() else decode(raw) }.getOrDefault(LabSettings())
        }

        fun decode(raw: String): LabSettings {
            val j = JSONObject(raw)
            return LabSettings(
                material = j.optString("material", "Regular"),
                dark = j.optBoolean("dark", true),
                interactive = j.optBoolean("interactive", true),
                adaptiveQuality = j.optBoolean("adaptiveQuality", false),
                refractionDepth = j.optDouble("refractionDepth", 14.0).toFloat(),
                refractionBand = j.optDouble("refractionBand", 24.0).toFloat(),
                blurRadius = j.optDouble("blurRadius", 1.5).toFloat(),
                wideKernel = j.optDouble("wideKernel", 10.0).toFloat(),
                dispersion = j.optDouble("dispersion", 0.07).toFloat(),
                specular = j.optDouble("specular", 0.55).toFloat(),
                tintAbsorption = j.optDouble("tintAbsorption", 0.0).toFloat(),
                tintAmount = j.optDouble("tintAmount", 0.10).toFloat(),
                tintPreset = j.optString("tintPreset", "Blue"),
                rimSoftness = j.optDouble("rimSoftness", 0.0).toFloat(),
                cornerPower = j.optDouble("cornerPower", 2.0).toFloat(),
                bevelPower = j.optDouble("bevelPower", 2.0).toFloat(),
                renderScale = j.optDouble("renderScale", 1.0).toFloat(),
                reduceTransparency = j.optDouble("reduceTransparency", 0.0).toFloat(),
                increaseContrast = j.optDouble("increaseContrast", 0.0).toFloat(),
                opticalProfile = j.optString("opticalProfile", "Measured"),
                indexOfRefraction = j.optDouble("indexOfRefraction", 1.5).toFloat(),
                fineShare = j.optDouble("fineShare", 0.34).toFloat(),
                bevel = j.optDouble("bevel", 1.5).toFloat(),
                fresnel = j.optDouble("fresnel", 0.10).toFloat(),
                edgeLight = j.optDouble("edgeLight", 1.0).toFloat(),
                counterLight = j.optDouble("counterLight", 0.35).toFloat(),
                contactShadow = j.optDouble("contactShadow", 1.0).toFloat(),
                innerShadow = j.optDouble("innerShadow", 0.07).toFloat(),
                tintLift = j.optDouble("tintLift", 0.0).toFloat(),
                legibility = j.optDouble("legibility", 0.6).toFloat(),
                mirror = j.optDouble("mirror", 0.0).toFloat(),
                heldLens = j.optDouble("heldLens", 0.0).toFloat(),
                heldMagnification = j.optDouble("heldMagnification", 0.0).toFloat(),
                interactionMode = j.optString("interactionMode", "Rubbery"),
                elasticity = j.optDouble("elasticity", 0.75).toFloat()
            )
        }

        fun qweaApproximation(): LabSettings = LabSettings(
            material = "Regular",
            refractionDepth = 53f,
            refractionBand = 16f,
            blurRadius = 4f,
            wideKernel = 10f,
            dispersion = 0.10f,
            specular = 0.60f,
            interactive = true
        )

        fun save(context: Context, settings: LabSettings) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString("settings", settings.encode()).apply()
        }
    }
}

private object PresetStore {
    private const val PREFS = "liquid_glass_lab_presets"
    private const val NAMES = "names"

    fun load(context: Context): Map<String, LabSettings> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val names = prefs.getStringSet(NAMES, emptySet()) ?: emptySet()
        return names.mapNotNull { name ->
            val value = prefs.getString("preset_" + name, null) ?: return@mapNotNull null
            runCatching { name to LabSettings.decode(value) }.getOrNull()
        }.toMap()
    }

    fun save(context: Context, name: String, settings: LabSettings) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val names = (prefs.getStringSet(NAMES, emptySet()) ?: emptySet()).toMutableSet()
        names.add(name)
        prefs.edit().putString("preset_" + name, settings.encode()).putStringSet(NAMES, names).apply()
    }

    fun delete(context: Context, name: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val names = (prefs.getStringSet(NAMES, emptySet()) ?: emptySet()).toMutableSet()
        names.remove(name)
        prefs.edit().remove("preset_" + name).putStringSet(NAMES, names).apply()
    }
}

@Composable
private fun LiquidGlassLabApp() {
    val context = LocalContext.current
    var settings by remember { mutableStateOf(LabSettings.load(context)) }
    var scene by remember { mutableStateOf(LabScene.PLAYGROUND) }
    var section by remember { mutableIntStateOf(0) }
    var performanceSummary by remember { mutableStateOf("Not sampled in this session") }

    LaunchedEffect(settings) {
        delay(350)
        LabSettings.save(context, settings)
    }

    val ground = if (settings.dark) Color(0xFF10131D) else Color(0xFFF1F3F8)
    CompositionLocalProvider(LocalGlassAdaptiveQuality provides settings.adaptiveQuality) {
        LiquidGlassTheme(
            dark = settings.dark,
            background = ground,
            glass = settings.glass(),
            renderScale = settings.renderScale,
            reduceTransparency = settings.reduceTransparency,
            increaseContrast = settings.increaseContrast
        ) {
            Box(Modifier.fillMaxSize().background(ground)) {
                GlobalBackdrop(settings.dark)
                Column(
                    Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    Header(section, settings, onReset = { settings = LabSettings() })
                    when (section) {
                        0 -> {
                            ScenePicker(scene = scene, onScene = { scene = it })
                            Box(Modifier.weight(1f).fillMaxWidth()) {
                                LabSceneContent(
                                    scene = scene,
                                    settings = settings,
                                    onSettings = { settings = it },
                                    onPerformance = { performanceSummary = it }
                                )
                            }
                        }
                        1 -> SettingsScreen(settings = settings, onSettings = { settings = it })
                        else -> ReportsScreen(
                            scene = scene,
                            settings = settings,
                            performanceSummary = performanceSummary
                        )
                    }
                    GlassTabBar(
                        itemCount = 3,
                        selectedIndex = section,
                        onSelected = { section = it },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
                    ) { index, selected ->
                        Text(
                            LabSection.entries[index].label,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.72f),
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Header(section: Int, settings: LabSettings, onReset: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text("Liquid Glass Studio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                when (section) {
                    0 -> "Optical playground · Shayxo rendering engine"
                    1 -> "Material, optics and touch response"
                    else -> "Defaults · device diagnostics · export"
                },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (section == 0) {
            TextButton(onClick = onReset) { Text("Reset") }
        }
    }
}

@Composable
private fun ScenePicker(scene: LabScene, onScene: (LabScene) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Text("ORIGINAL DEMOS", Modifier.padding(start = 18.dp, bottom = 4.dp), style = MaterialTheme.typography.labelSmall)
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LabScene.entries.filter { !it.advanced }.forEach {
                FilterChip(selected = scene == it, onClick = { onScene(it) }, label = { Text(it.title) })
            }
        }
        Text("ADVANCED LABS", Modifier.padding(start = 18.dp, top = 4.dp, bottom = 4.dp), style = MaterialTheme.typography.labelSmall)
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LabScene.entries.filter { it.advanced }.forEach {
                FilterChip(selected = scene == it, onClick = { onScene(it) }, label = { Text(it.title) })
            }
        }
    }
}

@Composable
private fun SettingsScreen(settings: LabSettings, onSettings: (LabSettings) -> Unit) {
    val context = LocalContext.current
    var showSavePreset by remember { mutableStateOf(false) }
    var presetName by remember { mutableStateOf("") }
    var presets by remember { mutableStateOf(PresetStore.load(context)) }

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SettingsCard("Material and appearance") {
                Text("Material")
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Regular", "Clear", "Thick", "Toolbar", "Chrome", "Lens", "Identity").forEach { choice ->
                        FilterChip(
                            selected = settings.material == choice,
                            onClick = { onSettings(settings.copy(material = choice)) },
                            label = { Text(choice) }
                        )
                    }
                }
                SettingToggle("Dark appearance", settings.dark) { onSettings(settings.copy(dark = it)) }
                SettingToggle("Interactive glass response", settings.interactive) { onSettings(settings.copy(interactive = it)) }
            }
        }
        item {
            SettingsCard("Touch and elasticity") {
                Text("Interaction feel")
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Calm", "Rubbery", "Jelly", "Reduced motion").forEach { mode ->
                        FilterChip(
                            selected = settings.interactionMode == mode,
                            onClick = { onSettings(settings.copy(interactionMode = mode)) },
                            label = { Text(mode) }
                        )
                    }
                }
                SettingSlider("Elasticity strength", settings.elasticity, 0f..1f, "") {
                    onSettings(settings.copy(elasticity = it))
                }
                Text(
                    "Rubbery uses resisted pull and spring return. Jelly increases press growth and stretch. The free-body test in Playground is the strongest demonstration; list rows remain non-pullable to protect scrolling.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        item {
            SettingsCard("Optics and geometry") {
                SettingSlider("Refraction depth", settings.refractionDepth, 0f..36f, " dp") {
                    onSettings(settings.copy(refractionDepth = it))
                }
                SettingSlider("Refraction band", settings.refractionBand, 0f..64f, " dp") {
                    onSettings(settings.copy(refractionBand = it))
                }
                SettingSlider("Fine blur radius", settings.blurRadius, 0f..20f, " dp") {
                    onSettings(settings.copy(blurRadius = it))
                }
                SettingSlider("Wide blur kernel", settings.wideKernel, 0f..28f, " dp") {
                    onSettings(settings.copy(wideKernel = it))
                }
                SettingSlider("Corner exponent", settings.cornerPower, 2f..6f, "") {
                    onSettings(settings.copy(cornerPower = it))
                }
                SettingSlider("Bevel exponent", settings.bevelPower, 2f..6f, "") {
                    onSettings(settings.copy(bevelPower = it))
                }
                SettingSlider("Rim softness", settings.rimSoftness, 0f..12f, " dp") {
                    onSettings(settings.copy(rimSoftness = it))
                }
            }
        }
        item {
            SettingsCard("Advanced optical model") {
                Text("Optical profile")
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Measured", "Legacy", "Held", "Lens profile").forEach { profile ->
                        FilterChip(
                            selected = settings.opticalProfile == profile,
                            onClick = { onSettings(settings.copy(opticalProfile = profile)) },
                            label = { Text(profile) }
                        )
                    }
                }
                SettingSlider("Index of refraction", settings.indexOfRefraction, 1f..2.2f, "") {
                    onSettings(settings.copy(indexOfRefraction = it))
                }
                SettingSlider("Fine detail share", settings.fineShare, 0f..1f, "") {
                    onSettings(settings.copy(fineShare = it))
                }
                SettingSlider("Bevel width", settings.bevel, 0f..8f, " dp") {
                    onSettings(settings.copy(bevel = it))
                }
                SettingSlider("Fresnel response", settings.fresnel, 0f..1f, "") {
                    onSettings(settings.copy(fresnel = it))
                }
                SettingSlider("Edge light", settings.edgeLight, 0f..2f, "") {
                    onSettings(settings.copy(edgeLight = it))
                }
                SettingSlider("Counter light", settings.counterLight, 0f..2f, "") {
                    onSettings(settings.copy(counterLight = it))
                }
                SettingSlider("Contact shadow", settings.contactShadow, 0f..2f, "") {
                    onSettings(settings.copy(contactShadow = it))
                }
                SettingSlider("Inner shadow", settings.innerShadow, 0f..1f, "") {
                    onSettings(settings.copy(innerShadow = it))
                }
                SettingSlider("Tint lift", settings.tintLift, -0.2f..0.3f, "") {
                    onSettings(settings.copy(tintLift = it))
                }
                SettingSlider("Legibility", settings.legibility, 0f..1f, "") {
                    onSettings(settings.copy(legibility = it))
                }
                SettingSlider("Mirror response", settings.mirror, 0f..1f, "") {
                    onSettings(settings.copy(mirror = it))
                }
                SettingSlider("Held lens formation", settings.heldLens, 0f..1f, "") {
                    onSettings(settings.copy(heldLens = it))
                }
                SettingSlider("Held magnification", settings.heldMagnification, 0f..0.5f, "") {
                    onSettings(settings.copy(heldMagnification = it))
                }
            }
        }
        item {
            SettingsCard("Colour and lighting") {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Blue", "Violet", "Rose", "Green", "Amber").forEach { tint ->
                        FilterChip(
                            selected = settings.tintPreset == tint,
                            onClick = { onSettings(settings.copy(tintPreset = tint)) },
                            label = { Text(tint) }
                        )
                    }
                }
                SettingSlider("Tint amount", settings.tintAmount, 0f..0.8f, "") {
                    onSettings(settings.copy(tintAmount = it))
                }
                SettingSlider("Tint absorption", settings.tintAbsorption, 0f..1f, "") {
                    onSettings(settings.copy(tintAbsorption = it))
                }
                SettingSlider("Dispersion", settings.dispersion, 0f..0.4f, "") {
                    onSettings(settings.copy(dispersion = it))
                }
                SettingSlider("Specular intensity", settings.specular, 0f..1f, "") {
                    onSettings(settings.copy(specular = it))
                }
            }
        }
        item {
            SettingsCard("Rendering and accessibility") {
                SettingSlider("Render scale", settings.renderScale, 0.5f..1f, "") {
                    onSettings(settings.copy(renderScale = it))
                }
                SettingSlider("Reduce transparency", settings.reduceTransparency, 0f..1f, "") {
                    onSettings(settings.copy(reduceTransparency = it))
                }
                SettingSlider("Increase contrast", settings.increaseContrast, 0f..1f, "") {
                    onSettings(settings.copy(increaseContrast = it))
                }
                SettingToggle("Adaptive quality (Android)", settings.adaptiveQuality) {
                    onSettings(settings.copy(adaptiveQuality = it))
                }
                Text(
                    "Render scale changes shader resolution. Adaptive quality is Shayxo's opt-in Android policy; frame-clock readings in the Performance Lab are not GPU presentation measurements.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        item {
            SettingsCard("Defaults and saved presets") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onSettings(LabSettings()) }) { Text("Shayxo defaults") }
                    OutlinedButton(onClick = { onSettings(LabSettings.qweaApproximation()) }) { Text("QWEA0 approximation") }
                }
                Text(
                    "QWEA0 values are from a different View renderer and use pixel-based values. The approximation is a starting point, not a pixel-identical port.",
                    style = MaterialTheme.typography.bodySmall
                )
                Button(onClick = { presetName = ""; showSavePreset = true }) { Text("Save current as preset") }
                if (presets.isEmpty()) {
                    Text("No custom presets saved yet.", style = MaterialTheme.typography.bodySmall)
                } else {
                    presets.forEach { (name, preset) ->
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(name, fontWeight = FontWeight.SemiBold)
                                Text(preset.material + " · depth " + preset.refractionDepth + " dp", style = MaterialTheme.typography.labelSmall)
                            }
                            TextButton(onClick = { onSettings(preset) }) { Text("Apply") }
                            TextButton(onClick = {
                                PresetStore.delete(context, name)
                                presets = PresetStore.load(context)
                            }) { Text("Delete") }
                        }
                    }
                }
            }
        }
    }

    if (showSavePreset) {
        AlertDialog(
            onDismissRequest = { showSavePreset = false },
            title = { Text("Save preset") },
            text = {
                OutlinedTextField(
                    value = presetName,
                    onValueChange = { presetName = it.take(36) },
                    label = { Text("Preset name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val name = presetName.trim()
                    if (name.isNotEmpty()) {
                        PresetStore.save(context, name, settings)
                        presets = PresetStore.load(context)
                        showSavePreset = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showSavePreset = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .glassEffect(Glass.Regular, GlassSquircleShape(24.dp, 4f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        content()
    }
}

@Composable
private fun SettingToggle(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}

@Composable
private fun SettingSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, suffix: String, onValue: (Float) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(value.roundToInt().let { if (suffix == "") String.format("%.2f", value) else it.toString() + suffix }, style = MaterialTheme.typography.labelMedium)
        }
        Slider(value = value.coerceIn(range), onValueChange = onValue, valueRange = range)
    }
}

@Composable
private fun ReportsScreen(scene: LabScene, settings: LabSettings, performanceSummary: String) {
    val context = LocalContext.current
    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SettingsCard("One-tap diagnostic exports") {
                Text("All reports are generated locally. Clipboard access occurs only after you tap a copy action.")
                Button(onClick = { copyText(context, QweaDefaults.report(), "QWEA0 defaults copied") }, modifier = Modifier.fillMaxWidth()) {
                    Text("Copy QWEA0 defaults")
                }
                Button(
                    onClick = { copyText(context, liveSystemReport(context, scene, settings, performanceSummary), "Live system report copied") },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Copy live system report") }
                Button(
                    onClick = {
                        val complete = QweaDefaults.report() + "\n\n" + liveSystemReport(context, scene, settings, performanceSummary) +
                            "\n\n" + QweaDefaults.compatibilityReport()
                        copyText(context, complete, "Complete report copied")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Copy complete report") }
            }
        }
        item {
            SettingsCard("What the report contains") {
                Text("Source defaults and QWEA0 revision; device model and Android/API level; shader/backdrop capability; current scene and every active Shayxo setting; battery saver and sensor types; latest explicit performance sample; compatibility mapping.")
                Text("Excluded: serial numbers, advertising IDs, installed apps, image content, image URIs, screenshots, typed text and network telemetry.")
            }
        }
    }
}

private fun copyText(context: Context, text: String, confirmation: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Liquid Glass Lab report", text))
    Toast.makeText(context, confirmation, Toast.LENGTH_SHORT).show()
}

private fun liveSystemReport(
    context: Context,
    scene: LabScene,
    settings: LabSettings,
    performanceSummary: String
): String {
    val metrics = context.resources.displayMetrics
    val power = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    val sensors = (context.getSystemService(Context.SENSOR_SERVICE) as SensorManager)
        .getSensorList(Sensor.TYPE_ALL).map { it.stringType }.distinct().sorted()
    val appVersion = LabBuildInfo.APP_VERSION
    return buildString {
        appendLine("LIQUID GLASS LAB — LIVE SYSTEM REPORT")
        appendLine("Generated epoch millis: " + System.currentTimeMillis())
        appendLine()
        appendLine("APPLICATION")
        appendLine("Package: " + context.packageName)
        appendLine("Version: " + appVersion)
        appendLine("QWEA0 source: 09006632f03cd07eb5341a27b16175eee0fcd1ab")
        appendLine("Shayxo source: 9effb52bcb9d36e8048666b935f9d4ac46b99b47")
        appendLine()
        appendLine("DEVICE")
        appendLine("Manufacturer: " + Build.MANUFACTURER)
        appendLine("Model: " + Build.MODEL)
        appendLine("Android: " + Build.VERSION.RELEASE)
        appendLine("API level: " + Build.VERSION.SDK_INT)
        appendLine("Display pixels: " + metrics.widthPixels + " x " + metrics.heightPixels)
        appendLine("Density: " + metrics.density + " (" + metrics.densityDpi + " dpi)")
        appendLine("Battery saver: " + power.isPowerSaveMode)
        appendLine("Available sensor types: " + sensors.joinToString(", "))
        appendLine()
        appendLine("RENDERING CAPABILITY")
        appendLine("Shayxo shaders available: " + LiquidGlassSupport.hasShaders)
        appendLine("Shayxo backdrop blur available: " + LiquidGlassSupport.hasBackdropBlur)
        appendLine("Actual renderer: Shayxo Compose LiquidGlass; API capability is not proof of frame-time performance")
        appendLine()
        appendLine("ACTIVE SCENE")
        appendLine("Scene: " + scene.title)
        appendLine("Material: " + settings.material)
        appendLine("Dark appearance: " + settings.dark)
        appendLine("Interactive: " + settings.interactive)
        appendLine("Interaction mode: " + settings.interactionMode)
        appendLine("Elasticity strength: " + settings.elasticity)
        appendLine("Refraction depth: " + settings.refractionDepth + " dp")
        appendLine("Optical profile: " + settings.opticalProfile)
        appendLine("Refraction band: " + settings.refractionBand + " dp")
        appendLine("Index of refraction: " + settings.indexOfRefraction)
        appendLine("Fine detail share: " + settings.fineShare)
        appendLine("Bevel: " + settings.bevel + " dp")
        appendLine("Fine blur: " + settings.blurRadius + " dp")
        appendLine("Wide kernel: " + settings.wideKernel + " dp")
        appendLine("Dispersion: " + settings.dispersion)
        appendLine("Specular: " + settings.specular)
        appendLine("Fresnel: " + settings.fresnel)
        appendLine("Edge light: " + settings.edgeLight)
        appendLine("Counter light: " + settings.counterLight)
        appendLine("Contact shadow: " + settings.contactShadow)
        appendLine("Inner shadow: " + settings.innerShadow)
        appendLine("Tint lift: " + settings.tintLift)
        appendLine("Legibility: " + settings.legibility)
        appendLine("Mirror response: " + settings.mirror)
        appendLine("Held lens formation: " + settings.heldLens)
        appendLine("Held magnification: " + settings.heldMagnification)
        appendLine("Tint: " + settings.tintPreset + " / " + settings.tintAmount)
        appendLine("Tint absorption: " + settings.tintAbsorption)
        appendLine("Rim softness: " + settings.rimSoftness + " dp")
        appendLine("Corner power: " + settings.cornerPower)
        appendLine("Bevel power: " + settings.bevelPower)
        appendLine("Render scale: " + settings.renderScale)
        appendLine("Adaptive quality: " + settings.adaptiveQuality)
        appendLine("Reduce transparency: " + settings.reduceTransparency)
        appendLine("Increase contrast: " + settings.increaseContrast)
        appendLine()
        appendLine("PERFORMANCE")
        appendLine(performanceSummary)
        appendLine("Memory estimate: " + ((Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024 * 1024)) + " MiB")
        appendLine("Note: Compose frame-clock intervals are not GPU-presented frame times.")
    }
}
