package com.wexpa.liquidglass.sample

import androidx.compose.foundation.Canvas
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wexpa.liquidglass.Glass
import com.wexpa.liquidglass.GlassEffectContainer
import com.wexpa.liquidglass.GlassGallery
import com.wexpa.liquidglass.GlassSquircleShape
import com.wexpa.liquidglass.GlassInteraction
import com.wexpa.liquidglass.GlassScrollEdges
import com.wexpa.liquidglass.GlassStyle
import com.wexpa.liquidglass.GlassTabBar
import com.wexpa.liquidglass.GlassSquircleShape
import com.wexpa.liquidglass.LiquidGlassTheme
import com.wexpa.liquidglass.glassEffect
import com.wexpa.liquidglass.glassEffectID
import com.wexpa.liquidglass.glassScrollEdge
import com.wexpa.liquidglass.rememberGlassNamespace
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Composable
fun GlobalBackdrop(dark: Boolean) {
    val colours = if (dark) {
        listOf(Color(0xFF10131D), Color(0xFF17264D), Color(0xFF40264B), Color(0xFF10131D))
    } else {
        listOf(Color(0xFFF1F3F8), Color(0xFFD8E9FF), Color(0xFFF5DDE7), Color(0xFFF1F3F8))
    }
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(colours))) {
        Canvas(Modifier.fillMaxSize()) {
            val alpha = if (dark) 0.16f else 0.28f
            for (i in 0..12) {
                val x = size.width * (i / 12f)
                drawLine(Color.White.copy(alpha = alpha), Offset(x, 0f), Offset(x, size.height), 1f)
            }
            for (i in 0..22) {
                val y = size.height * (i / 22f)
                drawLine(Color.White.copy(alpha = alpha * 0.7f), Offset(0f, y), Offset(size.width, y), 1f)
            }
            drawCircle(Color(0xFF7C91FF).copy(alpha = 0.20f), size.minDimension * 0.28f, Offset(size.width * 0.82f, size.height * 0.18f))
            drawCircle(Color(0xFFEE79AF).copy(alpha = 0.13f), size.minDimension * 0.35f, Offset(size.width * 0.12f, size.height * 0.75f))
        }
    }
}

@Composable
fun LabSceneContent(
    scene: LabScene,
    settings: LabSettings,
    onSettings: (LabSettings) -> Unit,
    onPerformance: (String) -> Unit
) {
    when (scene) {
        LabScene.PLAYGROUND -> PlaygroundScene(settings, onSettings)
        LabScene.TEXT -> TextScene(settings)
        LabScene.BACKDROP -> BackdropScene(settings)
        LabScene.OVERLAYS -> OverlaysScene(settings)
        LabScene.MERGE -> MergeScene(settings)
        LabScene.WIDGETS -> WidgetsScene(settings)
        LabScene.LIST -> ListScene(settings)
        LabScene.ADVANCED_COMPONENTS -> AdvancedComponentsScene(settings)
        LabScene.MOTION -> MotionScene(settings)
        LabScene.ACCESSIBILITY -> AccessibilityScene(settings, onSettings)
        LabScene.PERFORMANCE -> PerformanceScene(settings, onPerformance)
    }
}

@Composable
private fun SceneHeading(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
    }
}

@Composable
private fun TestBackdrop(modifier: Modifier = Modifier, variant: Int = 0, phase: Float = 0f) {
    val palette = when (variant % 5) {
        1 -> listOf(Color(0xFF15284D), Color(0xFF2F8CDB), Color(0xFF56C4AA), Color(0xFF17233F))
        2 -> listOf(Color(0xFF3D173D), Color(0xFFD64E78), Color(0xFFFFB56A), Color(0xFF452552))
        3 -> listOf(Color(0xFF161B2E), Color(0xFF6841A5), Color(0xFF287B85), Color(0xFF15192C))
        4 -> listOf(Color(0xFF101010), Color(0xFFF2C744), Color(0xFF101010), Color(0xFFE34C55))
        else -> listOf(Color(0xFF1B2A6B), Color(0xFFB3245F), Color(0xFFE86A2C), Color(0xFF128A6B))
    }
    Box(modifier.graphicsLayer { rotationZ = phase * 7f }.background(Brush.linearGradient(palette))) {
        Canvas(Modifier.fillMaxSize()) {
            val step = size.height / 14f
            for (i in 0..14) {
                val y = i * step
                drawLine(
                    if (i % 2 == 0) Color.White.copy(alpha = 0.42f) else Color.Black.copy(alpha = 0.24f),
                    Offset(0f, y), Offset(size.width, y), if (i % 3 == 0) 3f else 1.5f
                )
            }
            val w = size.width / 8f
            for (i in 0..7) {
                drawRect(
                    if (i % 2 == 0) Color.White.copy(alpha = 0.08f) else Color.Transparent,
                    topLeft = Offset(i * w, 0f),
                    size = androidx.compose.ui.geometry.Size(w, size.height)
                )
            }
        }
        Column(Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.SpaceEvenly) {
            repeat(8) {
                Text(
                    "0123456789  REFRACTION  DETAIL",
                    color = Color.White.copy(alpha = 0.82f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun GlassSample(
    title: String,
    settings: LabSettings,
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = GlassSquircleShape(28.dp, 4f),
    interactionEnabled: Boolean = true,
    freeBody: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val glassModifier = modifier.glassEffect(
        settings.glass(freeBody = freeBody, interactionEnabled = interactionEnabled),
        shape
    )
    Box(
        if (onClick == null) glassModifier else glassModifier.clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun PlaygroundScene(settings: LabSettings, onSettings: (LabSettings) -> Unit) {
    var backdrop by remember { mutableIntStateOf(0) }
    var freeBodyTaps by remember { mutableIntStateOf(0) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SceneHeading("Playground", "Touch, hold, pull sideways and release to feel the material spring back")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Prism", "Ocean", "Sunset", "Aurora", "High contrast").forEachIndexed { index, label ->
                FilterChip(selected = backdrop == index, onClick = { backdrop = index }, label = { Text(label) })
            }
        }
        Box(Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(28.dp))) {
            TestBackdrop(Modifier.fillMaxSize(), backdrop)
            Column(
                Modifier.fillMaxSize().padding(18.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GlassSample(
                    "Interactive lens",
                    settings,
                    Modifier.fillMaxWidth().height(132.dp),
                    GlassSquircleShape(34.dp, 4f)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Liquid Glass", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        Text("Touch · hold · drag · release", color = Color.White.copy(alpha = 0.88f), fontSize = 12.sp)
                        Text(settings.material + " material", color = Color.White.copy(alpha = 0.78f), fontSize = 11.sp)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassSample("Lens", settings, Modifier.size(58.dp), CircleShape) {
                        Text("L", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    GlassSample("Capsule", settings, Modifier.width(140.dp).height(58.dp), RoundedCornerShape(50)) {
                        Text("Adjustable pill", color = Color.White, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
                GlassSample(
                    "Free-body drag test",
                    settings,
                    Modifier.width(190.dp).height(58.dp),
                    RoundedCornerShape(50),
                    freeBody = true,
                    onClick = { freeBodyTaps++ }
                ) {
                    Text(
                        if (freeBodyTaps == 0) "Drag this glass" else "Released · $freeBodyTaps",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        Text("Touch response", fontWeight = FontWeight.SemiBold)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Calm", "Rubbery", "Jelly").forEach { mode ->
                FilterChip(
                    selected = settings.interactionMode == mode,
                    onClick = { onSettings(settings.copy(interactionMode = mode)) },
                    label = { Text(mode) }
                )
            }
        }
        QuickSlider("Elasticity", settings.elasticity, 0f..1f) {
            onSettings(settings.copy(elasticity = it))
        }
        Text("Quick adjustments", fontWeight = FontWeight.SemiBold)
        QuickSlider("Refraction depth", settings.refractionDepth, 0f..36f) { onSettings(settings.copy(refractionDepth = it)) }
        QuickSlider("Dispersion", settings.dispersion, 0f..0.4f) { onSettings(settings.copy(dispersion = it)) }
        QuickSlider("Specular", settings.specular, 0f..1f) { onSettings(settings.copy(specular = it)) }
        Text("For the complete parameter set, open Settings. Unsupported QWEA0-only controls are listed in the compatibility report.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun TextScene(settings: LabSettings) {
    var scale by remember { mutableFloatStateOf(1f) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SceneHeading("Text", "Readability, foreground contrast and optical distortion")
        Box(Modifier.fillMaxWidth().height(350.dp).clip(RoundedCornerShape(28.dp))) {
            TestBackdrop(Modifier.fillMaxSize(), 4)
            Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                GlassSample("Typography", settings, Modifier.fillMaxWidth().height(160.dp), RoundedCornerShape(26.dp)) {
                    Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("LIQUID", fontSize = (34f * scale).sp, color = Color.White, fontWeight = FontWeight.Black)
                        Text("GLASS", fontSize = (34f * scale).sp, color = Color.White, fontWeight = FontWeight.Light)
                        Text("0123456789 · fine text under the lens", fontSize = 11.sp, color = Color.White)
                    }
                }
                Text("This text remains outside the glass.", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                GlassSample("Caption", settings, Modifier.fillMaxWidth().height(78.dp), RoundedCornerShape(18.dp)) {
                    Text("A transparent material still needs readable content.", color = Color.White, fontSize = 13.sp)
                }
            }
        }
        Text("Typography scale", fontWeight = FontWeight.SemiBold)
        Slider(value = scale, onValueChange = { scale = it }, valueRange = 0.7f..1.6f)
        Text("Scale: " + String.format("%.2f", scale), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun BackdropScene(settings: LabSettings) {
    val context = LocalContext.current
    var backdrop by remember { mutableIntStateOf(0) }
    var moving by remember { mutableStateOf(false) }
    var phase by remember { mutableFloatStateOf(0f) }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var importedImage by remember { mutableStateOf<ImageBitmap?>(null) }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { imageUri = it }

    LaunchedEffect(moving) {
        while (moving) {
            phase = (phase + 0.035f) % 1f
            delay(48)
        }
    }
    LaunchedEffect(imageUri) {
        val uri = imageUri
        importedImage = if (uri == null) null else withContext(Dispatchers.IO) {
            runCatching {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                val longest = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
                val sample = (longest / 1800).coerceAtLeast(1)
                val options = BitmapFactory.Options().apply { inSampleSize = sample }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            }.getOrNull()
        }?.asImageBitmap()
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SceneHeading("Backdrop", "A lens needs detail, contrast and movement to reveal its optics")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Colour", "Stripes", "Warm", "Cool", "Dark").forEachIndexed { index, name ->
                FilterChip(selected = backdrop == index, onClick = { backdrop = index }, label = { Text(name) })
            }
        }
        Box(Modifier.fillMaxWidth().height(310.dp).clip(RoundedCornerShape(26.dp))) {
            TestBackdrop(Modifier.fillMaxSize(), backdrop, if (moving) phase else 0f)
            importedImage?.let {
                Image(bitmap = it, contentDescription = "Locally selected backdrop", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }
            Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.Center) {
                GlassSample("Backdrop", settings, Modifier.fillMaxWidth().height(118.dp), RoundedCornerShape(28.dp)) {
                    Text("Background sampling", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(18.dp))
                GlassSample("Caption", settings, Modifier.fillMaxWidth().height(68.dp), RoundedCornerShape(20.dp)) {
                    Text("Fine text · hard edges · saturated colour", color = Color.White, fontSize = 12.sp)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { moving = !moving }) { Text(if (moving) "Stop motion" else "Animate backdrop") }
            OutlinedButton(onClick = { imagePicker.launch("image/*") }) { Text("Choose local image") }
        }
        if (imageUri != null) {
            Text("Image selected locally. It is not uploaded or included in diagnostic reports.", style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = { imageUri = null }) { Text("Remove image") }
        }
        Text("The Android Photo Picker grants access only to the selected item; no broad storage permission is requested.", style = MaterialTheme.typography.bodySmall)
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun OverlaysScene(settings: LabSettings) {
    var showDialog by remember { mutableStateOf(false) }
    var showSheet by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SceneHeading("Overlays", "Glass panels, sheets and layered controls")
        Box(Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(24.dp))) {
            TestBackdrop(Modifier.fillMaxSize(), 2)
            Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.Center) {
                GlassSample("Floating panel", settings, Modifier.fillMaxWidth().height(100.dp)) {
                    Text("A glass surface over detailed content", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(12.dp))
                GlassSample("Toolbar", settings, Modifier.fillMaxWidth().height(64.dp), RoundedCornerShape(50)) {
                    Text("Share     Edit     More", color = Color.White)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { showDialog = true }) { Text("Open dialog") }
            Button(onClick = { showSheet = true }) { Text("Open sheet") }
        }
        OutlinedButton(onClick = { expanded = true }) { Text("Open popup menu") }
        Box {
            if (expanded) {
                androidx.compose.material3.DropdownMenu(expanded = true, onDismissRequest = { expanded = false }) {
                    listOf("Copy material values", "Duplicate surface", "Reset overlay").forEach {
                        androidx.compose.material3.DropdownMenuItem(text = { Text(it) }, onClick = { expanded = false })
                    }
                }
            }
        }
    }
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Glass dialog") },
            text = { Text("The dialog is a foreground overlay. The underlying app content remains in the same Compose scene.") },
            confirmButton = { TextButton(onClick = { showDialog = false }) { Text("Done") } }
        )
    }
    if (showSheet) {
        ModalBottomSheet(onDismissRequest = { showSheet = false }) {
            Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Up next", style = MaterialTheme.typography.titleLarge)
                Text("A sheet lets you examine a separate glass surface and the transition into it.")
                Button(onClick = { showSheet = false }) { Text("Close sheet") }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun MergeScene(settings: LabSettings) {
    var spacing by remember { mutableFloatStateOf(32f) }
    var showFourth by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SceneHeading("Merge", "Nearby shapes fuse through a shared distance field")
        TestBackdrop(Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(24.dp)), 1)
        Text("Merge spacing: " + spacing.roundToInt() + " dp", fontWeight = FontWeight.SemiBold)
        Slider(value = spacing, onValueChange = { spacing = it }, valueRange = 0f..70f)
        FilterChip(selected = showFourth, onClick = { showFourth = !showFourth }, label = { Text("Show extra member") })
        GlassEffectContainer(
            modifier = Modifier.fillMaxWidth().height(170.dp),
            spacing = spacing.dp,
            glass = Glass(settings.glassStyle())
        ) {
            Row(
                Modifier.fillMaxSize().padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.weight(1f).height(94.dp).glassEffect(shape = CircleShape))
                Box(Modifier.weight(1f).height(94.dp).glassEffect(shape = RoundedCornerShape(28.dp)))
                Box(Modifier.weight(1f).height(94.dp).glassEffect(shape = CircleShape))
                if (showFourth) Box(Modifier.weight(1f).height(94.dp).glassEffect(shape = RoundedCornerShape(28.dp)))
            }
        }
        Text("The container is limited to eight members. All pieces inside use the container's shared Glass style.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun WidgetsScene(settings: LabSettings) {
    var tab by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SceneHeading("Widgets", "Controls and reusable glass components")
        Box(Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(24.dp))) {
            TestBackdrop(Modifier.fillMaxSize(), 3)
            Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center) {
                GlassSample("Button", settings, Modifier.fillMaxWidth().height(60.dp), RoundedCornerShape(18.dp)) {
                    Text("Primary action", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassSample("Chip", settings, Modifier.weight(1f).height(52.dp), RoundedCornerShape(50)) {
                        Text("Filter", color = Color.White)
                    }
                    GlassSample("FAB", settings, Modifier.size(52.dp), CircleShape) {
                        Text("+", color = Color.White, fontSize = 24.sp)
                    }
                }
            }
        }
        Text("Interactive tab bar", fontWeight = FontWeight.SemiBold)
        GlassTabBar(itemCount = 3, selectedIndex = tab, onSelected = { tab = it }) { index, isSelected ->
            Text(
                listOf("Listen", "Browse", "Saved")[index],
                color = Color.White,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
            )
        }
        FilterChip(selected = selected, onClick = { selected = !selected }, label = { Text(if (selected) "Selected chip" else "Unselected chip") })
        Text("The tab selector is a functional glass lens, not a static highlighted shape.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ListScene(settings: LabSettings) {
    val state = rememberLazyListState()
    val rows = (1..42).map { index -> "Glass list item " + index }
    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp)) {
        SceneHeading("List", "Scroll-edge material, grouped rows and selected states")
        LazyColumn(
            state = state,
            modifier = Modifier.fillMaxSize().glassScrollEdge(
                state = state,
                ground = if (settings.dark) Color(0xFF10131D) else Color(0xFFF1F3F8),
                edges = GlassScrollEdges.Both,
                inverted = settings.dark
            ),
            contentPadding = PaddingValues(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(rows) { row ->
                GlassSample(
                    row,
                    settings,
                    Modifier.fillMaxWidth().height(64.dp),
                    RoundedCornerShape(18.dp),
                    interactionEnabled = false
                ) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(row, color = Color.White, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.weight(1f))
                        Text("›", color = Color.White, fontSize = 22.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdvancedComponentsScene(settings: LabSettings) {
    var selected by remember { mutableIntStateOf(0) }
    var spacing by remember { mutableFloatStateOf(24f) }
    var showMaterial3 by remember { mutableStateOf(false) }
    if (showMaterial3) {
        Box(Modifier.fillMaxSize()) {
            MaterialShowcase(onSwitchScreen = { showMaterial3 = false })
            TextButton(
                onClick = { showMaterial3 = false },
                modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
            ) { Text("Back to advanced labs") }
        }
        return
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SceneHeading("Advanced Components", "The pinned Shayxo gallery and public Compose APIs")
        GlassGallery(Modifier.fillMaxWidth().height(650.dp))
        Text("Live component laboratory", fontWeight = FontWeight.SemiBold)
        GlassTabBar(itemCount = 3, selectedIndex = selected, onSelected = { selected = it }) { index, active ->
            Text(
                listOf("One", "Two", "Three")[index],
                color = Color.White,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
            )
        }
        Text("GlassEffectContainer spacing: " + spacing.roundToInt() + " dp", style = MaterialTheme.typography.labelMedium)
        Slider(value = spacing, onValueChange = { spacing = it }, valueRange = 0f..56f)
        GlassEffectContainer(Modifier.fillMaxWidth().height(112.dp), spacing = spacing.dp, glass = Glass(settings.glassStyle())) {
            Row(
                Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Box(Modifier.size(58.dp).glassEffect(shape = CircleShape))
                Box(Modifier.size(58.dp).glassEffect(shape = GlassSquircleShape(24.dp, 4f)))
                Box(Modifier.width(88.dp).height(56.dp).glassEffect(shape = RoundedCornerShape(22.dp)))
            }
        }
        GlassSample("Lens variant", settings, Modifier.fillMaxWidth().height(82.dp), RoundedCornerShape(50)) {
            Text("Lens material · magnification profile", color = Color.White)
        }
        SettingsCard("Material 3 components") {
            Text("Open Shayxo's Material 3 integration showcase: native glass TopAppBar, NavigationBar, chips, segmented buttons, mini-player, menus, dialog and bottom sheet.")
            Button(onClick = { showMaterial3 = true }) { Text("Open Material 3 in Glass") }
        }
    }
}

@Composable
private fun MotionScene(settings: LabSettings) {
    var selected by remember { mutableIntStateOf(0) }
    var expanded by remember { mutableStateOf(false) }
    val namespace = rememberGlassNamespace()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SceneHeading("Motion Lab", "Press, drag, morph and release the material")
        TestBackdrop(Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(24.dp)), 2)
        GlassTabBar(itemCount = 4, selectedIndex = selected, onSelected = { selected = it }) { index, active ->
            Text(
                listOf("A", "B", "C", "D")[index],
                color = Color.White,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)
            )
        }
        Text("Selection: " + listOf("A", "B", "C", "D")[selected], style = MaterialTheme.typography.labelLarge)
        Text("Namespace morphing", fontWeight = FontWeight.SemiBold)
        GlassEffectContainer(Modifier.fillMaxWidth().height(132.dp), spacing = 20.dp, glass = Glass(settings.glassStyle())) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(62.dp)
                        .glassEffect(shape = CircleShape)
                        .glassEffectID("morph-source", namespace)
                        .clickable { expanded = !expanded }
                )
                if (expanded) {
                    Box(
                        Modifier.width(116.dp).height(72.dp)
                            .glassEffect(shape = RoundedCornerShape(28.dp))
                            .glassEffectID("morph-source", namespace)
                    )
                }
            }
        }
        OutlinedButton(onClick = { expanded = !expanded }) { Text(if (expanded) "Return to source shape" else "Morph into wide panel") }
        Text("The same glassEffectID inside one namespace lets the library animate a matching element between positions.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun AccessibilityScene(settings: LabSettings, onSettings: (LabSettings) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SceneHeading("Accessibility & Fallback", "Compare transparency, contrast and shader capability")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) {
                Text("Current", style = MaterialTheme.typography.labelMedium)
                GlassSample("Current settings", settings, Modifier.fillMaxWidth().height(112.dp)) {
                    Text("Glass", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Column(Modifier.weight(1f)) {
                Text("Opaque fallback", style = MaterialTheme.typography.labelMedium)
                Box(
                    Modifier.fillMaxWidth().height(112.dp)
                        .background(Color(0xFF252936), RoundedCornerShape(28.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("High contrast", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
        Text("Reduce transparency", fontWeight = FontWeight.SemiBold)
        Slider(value = settings.reduceTransparency, onValueChange = { onSettings(settings.copy(reduceTransparency = it)) })
        Text("Increase contrast", fontWeight = FontWeight.SemiBold)
        Slider(value = settings.increaseContrast, onValueChange = { onSettings(settings.copy(increaseContrast = it)) })
        Text("Shayxo shader capability: " + com.wexpa.liquidglass.LiquidGlassSupport.hasShaders)
        Text("Shayxo backdrop blur capability: " + com.wexpa.liquidglass.LiquidGlassSupport.hasBackdropBlur)
        Text("Android has no platform Reduce Transparency toggle exposed to apps. These controls are app-level comparisons; they are not presented as system settings.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun PerformanceScene(settings: LabSettings, onPerformance: (String) -> Unit) {
    var running by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("No sample yet. Start a measurement when ready.") }
    LaunchedEffect(running) {
        if (running) {
            val intervals = ArrayList<Long>()
            var previous = 0L
            val start = System.nanoTime()
            while (System.nanoTime() - start < 5_000_000_000L) {
                val frameTime = androidx.compose.runtime.withFrameNanos { it }
                if (previous != 0L) intervals.add(frameTime - previous)
                previous = frameTime
            }
            if (intervals.isNotEmpty()) {
                val sorted = intervals.sorted()
                val average = intervals.average()
                val p50 = sorted[sorted.size / 2]
                val p95 = sorted[((sorted.size - 1) * 0.95f).roundToInt()]
                val fps = if (average > 0.0) 1_000_000_000.0 / average else 0.0
                result = "Frames sampled: " + intervals.size +
                    "\nAverage derived FPS: " + String.format("%.1f", fps) +
                    "\nInterval p50: " + String.format("%.2f", p50 / 1_000_000.0) + " ms" +
                    "\nInterval p95: " + String.format("%.2f", p95 / 1_000_000.0) + " ms"
                onPerformance(result)
            }
            running = false
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SceneHeading("Performance Lab", "Explicit five-second Compose frame-clock sample")
        SettingsCard("Measurement") {
            Text(result)
            Button(onClick = { running = true }, enabled = !running) {
                Text(if (running) "Sampling…" else "Start 5-second sample")
            }
            Text("This measures Compose frame-clock intervals while this screen is active. It does not measure GPU-presented frames or guarantee panel refresh delivery.", style = MaterialTheme.typography.bodySmall)
        }
        SettingsCard("Renderer and workload") {
            Text("Shader support: " + com.wexpa.liquidglass.LiquidGlassSupport.hasShaders)
            Text("Backdrop blur: " + com.wexpa.liquidglass.LiquidGlassSupport.hasBackdropBlur)
            Text("Render scale: " + settings.renderScale)
            Text("Adaptive quality: " + settings.adaptiveQuality)
            Text("Fine blur: " + settings.blurRadius + " dp")
            Text("Wide kernel: " + settings.wideKernel + " dp")
            Text("Dispersion: " + settings.dispersion)
            Text("Memory estimate: " + ((Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024 * 1024)) + " MiB")
        }
    }
}

@Composable
private fun QuickSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onValue: (Float) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(String.format("%.2f", value), style = MaterialTheme.typography.labelMedium)
        }
        Slider(value = value.coerceIn(range), onValueChange = onValue, valueRange = range)
    }
}
