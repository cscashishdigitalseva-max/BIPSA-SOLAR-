package com.bipsasolar.customer.ui.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.Fence
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bipsasolar.customer.model.GalleryPhotoItem
import com.bipsasolar.customer.model.SolarDiagramType
import com.bipsasolar.customer.ui.theme.BipsaTheme
import com.bipsasolar.customer.ui.theme.OdiaFontFamily

private val DiagramDeepGreen = Color(0xFF073B35)
private val DiagramSolarGreen = Color(0xFF087C46)
private val DiagramGold = Color(0xFFF5B82E)
private val DiagramSkyBlue = Color(0xFF21A4D8)
private val DiagramWarmWhite = Color(0xFFFFFDF5)

@Composable
fun SolarElectricalDiagramCard(
    diagramType: SolarDiagramType,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("solar_diagram_${diagramType.name.lowercase()}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = DiagramWarmWhite),
        border = BorderStroke(1.5.dp, DiagramSolarGreen.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.horizontalGradient(listOf(DiagramDeepGreen, DiagramSolarGreen))
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "EDUCATIONAL BLOCK DIAGRAM · ଶିକ୍ଷାମୂଳକ ଚିତ୍ର",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = OdiaFontFamily,
                        color = DiagramGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${diagramType.titleEn} · ${diagramType.titleOr}",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = OdiaFontFamily,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            when (diagramType) {
                SolarDiagramType.ON_GRID -> {
                    DiagramNodeBox(
                        titleEn = "1. Solar Panels (PV Array)",
                        titleOr = "ସୋଲାର୍ ପ୍ୟାନେଲ୍",
                        badge = "DC SOURCE",
                        accent = DiagramGold,
                        icon = Icons.Filled.SolarPower
                    )
                    DiagramFlowArrow(label = "DC Power · ଡିସି ଶକ୍ତି", accent = DiagramGold)
                    DiagramNodeBox(
                        titleEn = "2. DC Protection Box (DCDB / SPD)",
                        titleOr = "DC ସୁରକ୍ଷା ବକ୍ସ (ଫ୍ୟୁଜ୍ ଓ ସର୍ଜ୍ ପ୍ରୋଟେକ୍ସନ୍)",
                        badge = "DC SAFETY",
                        accent = Color(0xFFD97706),
                        icon = Icons.Filled.Security
                    )
                    DiagramFlowArrow(label = "Protected DC", accent = DiagramSolarGreen)
                    DiagramNodeBox(
                        titleEn = "3. Grid-Tied Solar Inverter",
                        titleOr = "ଗ୍ରିଡ୍-ଟାଇଡ୍ ଇନଭର୍ଟର୍ (DC → AC)",
                        badge = "DC TO AC",
                        accent = DiagramSolarGreen,
                        icon = Icons.Filled.Bolt
                    )
                    DiagramFlowArrow(label = "Synchronized AC", accent = DiagramSkyBlue)
                    DiagramNodeBox(
                        titleEn = "4. AC Protection / Distribution Board (ACDB)",
                        titleOr = "AC ସୁରକ୍ଷା ଓ ବିତରଣ ବୋର୍ଡ (ଘରୋଇ ଲୋଡ୍)",
                        badge = "AC SAFETY",
                        accent = DiagramSkyBlue,
                        icon = Icons.Filled.Home
                    )
                    DiagramFlowArrow(label = "Import / Export", accent = DiagramSkyBlue, bidirectional = true)
                    DiagramNodeBox(
                        titleEn = "5. Bidirectional Net Meter",
                        titleOr = "ବାଇ-ଡିରେକ୍ସନାଲ୍ ନେଟ୍ ମିଟର୍",
                        badge = "METERING",
                        accent = DiagramDeepGreen,
                        icon = Icons.Filled.ElectricMeter
                    )
                    DiagramFlowArrow(label = "Export Surplus / Import Need", accent = DiagramDeepGreen, bidirectional = true)
                    DiagramNodeBox(
                        titleEn = "6. Electricity Grid (DISCOM)",
                        titleOr = "ବିଦ୍ୟୁତ୍ ଗ୍ରିଡ୍",
                        badge = "UTILITY GRID",
                        accent = DiagramDeepGreen,
                        icon = Icons.Filled.ElectricBolt
                    )
                }

                SolarDiagramType.OFF_GRID -> {
                    DiagramNodeBox(
                        titleEn = "1. Solar Panels (PV Array)",
                        titleOr = "ସୋଲାର୍ ପ୍ୟାନେଲ୍",
                        badge = "DC SOURCE",
                        accent = DiagramGold,
                        icon = Icons.Filled.SolarPower
                    )
                    DiagramFlowArrow(label = "DC Power + DC Protection", accent = DiagramGold)
                    DiagramNodeBox(
                        titleEn = "2. Solar Charge Controller / Off-Grid Inverter",
                        titleOr = "ସୋଲାର୍ ଚାର୍ଜ କଣ୍ଟ୍ରୋଲର୍ / ଅଫ୍-ଗ୍ରିଡ୍ ଇନଭର୍ଟର୍",
                        badge = "CONTROL & CONVERT",
                        accent = DiagramSolarGreen,
                        icon = Icons.Filled.Bolt
                    )
                    DiagramFlowArrow(label = "Charge & Backup Discharge", accent = DiagramSolarGreen, bidirectional = true)
                    DiagramNodeBox(
                        titleEn = "3. Battery Bank",
                        titleOr = "ବ୍ୟାଟେରୀ ବ୍ୟାଙ୍କ୍ (ରାତି ପାଇଁ ଶକ୍ତି ସଞ୍ଚୟ)",
                        badge = "STORAGE",
                        accent = DiagramDeepGreen,
                        icon = Icons.Filled.BatteryChargingFull
                    )
                    DiagramFlowArrow(label = "Protected AC Output", accent = DiagramSkyBlue)
                    DiagramNodeBox(
                        titleEn = "4. Protected AC Distribution Board",
                        titleOr = "ସୁରକ୍ଷିତ AC ବିତରଣ ବୋର୍ଡ (MCB / RCCB)",
                        badge = "AC SAFETY",
                        accent = DiagramSkyBlue,
                        icon = Icons.Filled.Security
                    )
                    DiagramFlowArrow(label = "Safe AC Supply", accent = DiagramSkyBlue)
                    DiagramNodeBox(
                        titleEn = "5. Home Loads",
                        titleOr = "ଘରୋଇ ଲୋଡ୍ (ବଲ୍ବ, ପଙ୍ଖା ଓ ଉପକରଣ)",
                        badge = "HOME USE",
                        accent = DiagramSolarGreen,
                        icon = Icons.Filled.Home
                    )
                }

                SolarDiagramType.HYBRID -> {
                    DiagramNodeBox(
                        titleEn = "1. Solar Panels + DC Protection",
                        titleOr = "ସୋଲାର୍ ପ୍ୟାନେଲ୍ ଓ DC ସୁରକ୍ଷା",
                        badge = "DC SOURCE",
                        accent = DiagramGold,
                        icon = Icons.Filled.SolarPower
                    )
                    DiagramFlowArrow(label = "Protected DC Input", accent = DiagramGold)
                    DiagramNodeBox(
                        titleEn = "2. Hybrid Solar Inverter",
                        titleOr = "ହାଇବ୍ରିଡ୍ ଇନଭର୍ଟର୍ (ସୋଲାର୍ + ବ୍ୟାଟେରୀ + ଗ୍ରିଡ୍)",
                        badge = "SMART HUB",
                        accent = DiagramSolarGreen,
                        icon = Icons.Filled.SwapHoriz
                    )
                    DiagramFlowArrow(label = "Charge ↔ Backup", accent = DiagramDeepGreen, bidirectional = true)
                    DiagramNodeBox(
                        titleEn = "3. Battery Bank",
                        titleOr = "ବ୍ୟାଟେରୀ ବ୍ୟାଙ୍କ୍ (ବିଦ୍ୟୁତ୍ କାଟ୍ ବ୍ୟାକ୍‌ଅପ୍)",
                        badge = "BACKUP STORAGE",
                        accent = DiagramDeepGreen,
                        icon = Icons.Filled.BatteryChargingFull
                    )
                    DiagramFlowArrow(label = "Split Protected AC Flow", accent = DiagramSkyBlue, bidirectional = true)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DiagramCompactBranchBox(
                            titleEn = "Protected Home Loads",
                            titleOr = "ଘରୋଇ ଲୋଡ୍ (ACDB)",
                            accent = DiagramSolarGreen,
                            icon = Icons.Filled.Home,
                            modifier = Modifier.weight(1f)
                        )
                        DiagramCompactBranchBox(
                            titleEn = "Net Meter & Grid",
                            titleOr = "ନେଟ୍ ମିଟର୍ ଓ ଗ୍ରିଡ୍",
                            accent = DiagramSkyBlue,
                            icon = Icons.Filled.ElectricMeter,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AgriFenceSystemDiagramCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("agri_fence_block_diagram"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = DiagramWarmWhite),
        border = BorderStroke(1.5.dp, DiagramSolarGreen.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.horizontalGradient(listOf(DiagramDeepGreen, DiagramSolarGreen)))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "CERTIFIED AGRICULTURAL SYSTEM · ଶିକ୍ଷାମୂଳକ ବ୍ଲକ୍ ଚିତ୍ର",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = OdiaFontFamily,
                        color = DiagramGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Solar Electric Fence Overview · ସୋଲାର୍ ଫେନ୍ସ ପ୍ରଣାଳୀ",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = OdiaFontFamily,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            DiagramNodeBox(
                titleEn = "1. Dedicated Solar Panel",
                titleOr = "ସୋଲାର୍ ପ୍ୟାନେଲ୍ (ଦିନରେ ଚାର୍ଜିଂ)",
                badge = "SOLAR",
                accent = DiagramGold,
                icon = Icons.Filled.WbSunny
            )
            DiagramFlowArrow(label = "Low-Voltage DC Charging", accent = DiagramGold)
            DiagramNodeBox(
                titleEn = "2. 12V Battery & Charge Controller",
                titleOr = "୧୨ ଭୋଲ୍ଟ୍ ବ୍ୟାଟେରୀ ଓ କଣ୍ଟ୍ରୋଲର୍",
                badge = "12V DC",
                accent = DiagramDeepGreen,
                icon = Icons.Filled.BatteryChargingFull
            )
            DiagramFlowArrow(label = "Safe 12V Input", accent = DiagramSolarGreen)
            DiagramNodeBox(
                titleEn = "3. Certified Commercial Pulse Energizer",
                titleOr = "ସାର୍ଟିଫାଏଡ୍ ପଲ୍ସ ଏନର୍ଜାଇଜର୍ (ନିୟନ୍ତ୍ରିତ ସୁରକ୍ଷିତ ପଲ୍ସ)",
                badge = "CERTIFIED UNIT",
                accent = DiagramSolarGreen,
                icon = Icons.Filled.Security
            )
            DiagramFlowArrow(label = "Controlled Timed Pulse", accent = DiagramSkyBlue)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DiagramCompactBranchBox(
                    titleEn = "Insulated Fence & Signs",
                    titleOr = "ଇନସୁଲେଟେଡ୍ ତାର ଓ ଚେତାବନୀ ବୋର୍ଡ",
                    accent = DiagramSolarGreen,
                    icon = Icons.Filled.Fence,
                    modifier = Modifier.weight(1f)
                )
                DiagramCompactBranchBox(
                    titleEn = "Dedicated Earth Rods",
                    titleOr = "ମାନକ ପୃଥକ୍ ଆର୍ଥିଂ ରଡ୍",
                    accent = DiagramSkyBlue,
                    icon = Icons.Filled.WarningAmber,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DiagramNodeBox(
    titleEn: String,
    titleOr: String,
    badge: String,
    accent: Color,
    icon: ImageVector
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f)),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = titleEn,
                    style = MaterialTheme.typography.titleSmall,
                    color = DiagramDeepGreen,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = titleOr,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = OdiaFontFamily,
                    color = Color(0xFF284840)
                )
            }
            Surface(
                color = accent.copy(alpha = 0.14f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun DiagramCompactBranchBox(
    titleEn: String,
    titleOr: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Text(
                text = titleEn,
                style = MaterialTheme.typography.labelLarge,
                color = DiagramDeepGreen,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = titleOr,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = OdiaFontFamily,
                color = Color(0xFF284840)
            )
        }
    }
}

@Composable
private fun DiagramFlowArrow(
    label: String,
    accent: Color,
    bidirectional: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Canvas(modifier = Modifier.size(width = 20.dp, height = 26.dp)) {
            val cx = size.width / 2f
            drawLine(
                color = accent,
                start = Offset(cx, 2f),
                end = Offset(cx, size.height - 2f),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
            val downHead = Path().apply {
                moveTo(cx, size.height)
                lineTo(cx - 7f, size.height - 9f)
                lineTo(cx + 7f, size.height - 9f)
                close()
            }
            drawPath(downHead, color = accent)
            if (bidirectional) {
                val upHead = Path().apply {
                    moveTo(cx, 0f)
                    lineTo(cx - 7f, 9f)
                    lineTo(cx + 7f, 9f)
                    close()
                }
                drawPath(upHead, color = accent)
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = OdiaFontFamily,
            color = accent,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * Full-screen interactive photo gallery viewer supporting pinch-to-zoom, double-tap zoom,
 * pan, zoom buttons, next/previous navigation, and bilingual Odia + English captions.
 */
@Composable
fun GalleryPhotoLightboxDialog(
    photos: List<GalleryPhotoItem>,
    initialIndex: Int,
    onDismiss: () -> Unit
) {
    if (photos.isEmpty()) return
    val ext = BipsaTheme.extended

    var currentIndex by remember(photos, initialIndex) {
        mutableIntStateOf(initialIndex.coerceIn(0, photos.lastIndex))
    }
    var scale by remember(currentIndex) { mutableFloatStateOf(1f) }
    var offsetX by remember(currentIndex) { mutableFloatStateOf(0f) }
    var offsetY by remember(currentIndex) { mutableFloatStateOf(0f) }
    var showDetails by remember { mutableStateOf(true) }

    val activePhoto = photos[currentIndex]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF041411))
                .testTag("gallery_photo_lightbox")
        ) {
            // Zoomable & Pannable Full-Screen Photo
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(currentIndex) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val nextScale = (scale * zoom).coerceIn(1f, 3.5f)
                            scale = nextScale
                            if (nextScale > 1f) {
                                val maxOffset = 450f * (nextScale - 1f)
                                offsetX = (offsetX + pan.x).coerceIn(-maxOffset, maxOffset)
                                offsetY = (offsetY + pan.y).coerceIn(-maxOffset, maxOffset)
                            } else {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        }
                    }
                    .pointerInput(currentIndex) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1.2f) {
                                    scale = 1f
                                    offsetX = 0f
                                    offsetY = 0f
                                } else {
                                    scale = 2.2f
                                }
                            },
                            onTap = { showDetails = !showDetails }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = activePhoto.imageResId),
                    contentDescription = activePhoto.titleEn,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offsetX
                            translationY = offsetY
                        }
                )
            }

            // Top Controls Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Color(0xB3041A16))
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = ext.solarGreen.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "${currentIndex + 1} / ${photos.size} · ${activePhoto.category.shortBadge}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            scale = (scale - 0.5f).coerceAtLeast(1f)
                            if (scale <= 1f) {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        },
                        modifier = Modifier.testTag("gallery_viewer_zoom_out")
                    ) {
                        Icon(Icons.Filled.ZoomOut, contentDescription = "Zoom out", tint = Color.White)
                    }
                    IconButton(
                        onClick = { scale = (scale + 0.5f).coerceAtMost(3.5f) },
                        modifier = Modifier.testTag("gallery_viewer_zoom_in")
                    ) {
                        Icon(Icons.Filled.ZoomIn, contentDescription = "Zoom in", tint = Color.White)
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("gallery_viewer_close")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close viewer", tint = Color.White)
                    }
                }
            }

            // Bottom Caption, Odia Explanation & Next/Previous Navigation
            if (showDetails) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    color = Color(0xE606241E),
                    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = activePhoto.titleOr,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = OdiaFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = DiagramGold
                        )
                        Text(
                            text = activePhoto.titleEn,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                        Text(
                            text = activePhoto.explanationOr,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                            fontFamily = OdiaFontFamily,
                            color = Color(0xFFE6F6EE)
                        )
                        Text(
                            text = "${activePhoto.caption} · Pinch or double-tap to zoom",
                            style = MaterialTheme.typography.labelSmall,
                            color = DiagramSkyBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.14f)
                            ) {
                                IconButton(
                                    onClick = {
                                        currentIndex = if (currentIndex > 0) currentIndex - 1 else photos.lastIndex
                                    },
                                    enabled = photos.size > 1,
                                    modifier = Modifier.testTag("gallery_viewer_prev")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Previous photo",
                                        tint = Color.White
                                    )
                                }
                            }

                            Text(
                                text = "Zoom ${(scale * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )

                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.14f)
                            ) {
                                IconButton(
                                    onClick = {
                                        currentIndex = if (currentIndex < photos.lastIndex) currentIndex + 1 else 0
                                    },
                                    enabled = photos.size > 1,
                                    modifier = Modifier.testTag("gallery_viewer_next")
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "Next photo",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
