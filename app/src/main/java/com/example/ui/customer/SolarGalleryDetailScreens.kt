package com.bipsasolar.customer.ui.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bipsasolar.customer.model.GalleryCategoryId
import com.bipsasolar.customer.model.GalleryEducationalStep
import com.bipsasolar.customer.model.GalleryInfoSection
import com.bipsasolar.customer.model.GalleryPhotoItem
import com.bipsasolar.customer.model.OfficialPortal
import com.bipsasolar.customer.model.OfficialPortalsCatalog
import com.bipsasolar.customer.model.SolarDiagramType
import com.bipsasolar.customer.model.SolarGalleryCatalog
import com.bipsasolar.customer.ui.components.BipsaIdentityFooterCard
import com.bipsasolar.customer.ui.components.BipsaSectionHeader
import com.bipsasolar.customer.ui.components.BipsaTopBar
import com.bipsasolar.customer.ui.theme.OdiaFontFamily
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

private val DetailSolarGreen = Color(0xFF087C46)
private val DetailDeepGreen = Color(0xFF073B35)
private val DetailGold = Color(0xFFF5B82E)
private val DetailSkyBlue = Color(0xFF21A4D8)
private val DetailWarningBg = Color(0xFFFFF6DB)
private val DetailWarningBorder = Color(0xFFE09F1F)
private val DetailDangerBg = Color(0xFFFFEBEB)
private val DetailDangerAccent = Color(0xFFC62828)

@Composable
fun SolarGalleryCategoryDetailScreen(
    initialCategory: GalleryCategoryId,
    onSelectCategory: (GalleryCategoryId) -> Unit,
    onOpenOfficialPortalInApp: (OfficialPortal) -> Unit,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit
) {
    val allCategories = GalleryCategoryId.entries
    val currentIdx = allCategories.indexOf(initialCategory).coerceAtLeast(0)
    val categoryPhotos = remember(initialCategory) { SolarGalleryCatalog.photosForCategory(initialCategory) }

    var lightboxPhotos by remember { mutableStateOf<List<GalleryPhotoItem>>(emptyList()) }
    var lightboxIndex by remember { mutableIntStateOf(0) }

    // Sub-states for Installation Guide & Electrical Diagrams
    var activeInstallStepIdx by remember(initialCategory) { mutableIntStateOf(0) }
    var activeDiagramType by remember(initialCategory) { mutableStateOf(SolarDiagramType.ON_GRID) }

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = initialCategory.titleEn,
                subtitle = initialCategory.titleOr,
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .testTag("gallery_detail_${initialCategory.name.lowercase()}"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Section Progress Navigation Bar across all 5 topics
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Topic ${currentIdx + 1} of ${allCategories.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = DetailSolarGreen,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = initialCategory.shortBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = DetailSkyBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (currentIdx + 1).toFloat() / allCategories.size.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = DetailSolarGreen
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            itemsIndexed(allCategories) { idx, cat ->
                                FilterChip(
                                    selected = cat == initialCategory,
                                    onClick = { onSelectCategory(cat) },
                                    label = { Text("${idx + 1}. ${cat.shortBadge}") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DetailSolarGreen,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("gallery_topic_tab_${cat.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            // Cover Photo Banner (tap to zoom)
            item {
                val leadPhoto = categoryPhotos.firstOrNull()
                if (leadPhoto != null) {
                    GalleryPhotoPreviewCard(
                        photo = leadPhoto,
                        onClick = {
                            lightboxPhotos = categoryPhotos
                            lightboxIndex = 0
                        }
                    )
                }
            }

            // Category-Specific Educational Body
            when (initialCategory) {
                GalleryCategoryId.PM_SURYA_GHAR -> {
                    item {
                        AdvisoryBannerCard(
                            title = "Official Rules & Subsidy Notice · ସରକାରୀ ନିୟମ ସୂଚନା",
                            bodyOr = SolarGalleryCatalog.PM_SURYA_GHAR_DISCLAIMER_OR,
                            isCriticalDanger = false
                        )
                    }
                    items(SolarGalleryCatalog.pmSuryaGharSections) { section ->
                        EducationalSectionCard(section = section)
                    }
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                            border = BorderStroke(1.2.dp, DetailSkyBlue.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.Public, contentDescription = null, tint = DetailSkyBlue)
                                    Text(
                                        text = "Official PM Surya Ghar Consumer Portal",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = SolarGalleryCatalog.PM_SURYA_GHAR_CONSUMER_URL,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = DetailSkyBlue
                                )
                                Text(
                                    text = "ଅଫିସିଆଲ୍ ସରକାରୀ ପୋର୍ଟାଲ୍‌ରେ ପଞ୍ଜୀକରଣ, ଆବେଦନ ସ୍ଥିତି ଓ ସବ୍‌ସିଡି ନିୟମାବଳୀ ସିଧାସଳଖ ଯାଞ୍ଚ କରନ୍ତୁ।",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = OdiaFontFamily,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = {
                                        val portal = OfficialPortalsCatalog.findById(OfficialPortalsCatalog.ID_PM_SURYA_GHAR_CONSUMER)
                                        if (portal != null) {
                                            onOpenOfficialPortalInApp(portal)
                                        } else {
                                            onFeedback("Official portal configuration unavailable.")
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = DetailSolarGreen),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("gallery_open_pm_surya_portal")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Open Official Consumer Portal")
                                }
                            }
                        }
                    }
                }

                GalleryCategoryId.INSTALLATION_GUIDE -> {
                    item {
                        val steps = SolarGalleryCatalog.installationSteps
                        val focusedStep = steps[activeInstallStepIdx.coerceIn(0, steps.lastIndex)]
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.2.dp, DetailSolarGreen.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Interactive Step Walkthrough",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = DetailDeepGreen
                                    )
                                    Text(
                                        text = "Step ${focusedStep.stepNumber} / ${steps.size}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = DetailSolarGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (activeInstallStepIdx + 1).toFloat() / steps.size.toFloat() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = DetailGold
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    itemsIndexed(steps) { idx, st ->
                                        FilterChip(
                                            selected = idx == activeInstallStepIdx,
                                            onClick = { activeInstallStepIdx = idx },
                                            label = { Text("${st.stepNumber}") },
                                            modifier = Modifier.testTag("install_step_chip_${st.stepNumber}")
                                        )
                                    }
                                }
                                InstallationStepSpotlight(
                                    step = focusedStep,
                                    onZoomPhoto = {
                                        val stepPhoto = GalleryPhotoItem(
                                            id = "step_${focusedStep.stepNumber}",
                                            category = GalleryCategoryId.INSTALLATION_GUIDE,
                                            imageResId = focusedStep.imageResId,
                                            titleEn = "Step ${focusedStep.stepNumber}: ${focusedStep.titleEn}",
                                            titleOr = "ପର୍ଯ୍ୟାୟ ${focusedStep.stepNumber}: ${focusedStep.titleOr}",
                                            explanationOr = focusedStep.descriptionOr,
                                            caption = focusedStep.keyPointEn
                                        )
                                        lightboxPhotos = steps.map { s ->
                                            GalleryPhotoItem(
                                                id = "step_${s.stepNumber}",
                                                category = GalleryCategoryId.INSTALLATION_GUIDE,
                                                imageResId = s.imageResId,
                                                titleEn = "Step ${s.stepNumber}: ${s.titleEn}",
                                                titleOr = "ପର୍ଯ୍ୟାୟ ${s.stepNumber}: ${s.titleOr}",
                                                explanationOr = s.descriptionOr,
                                                caption = s.keyPointEn
                                            )
                                        }
                                        lightboxIndex = activeInstallStepIdx.coerceIn(0, steps.lastIndex)
                                        stepPhoto // referenced via steps list
                                    }
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { if (activeInstallStepIdx > 0) activeInstallStepIdx -= 1 },
                                        enabled = activeInstallStepIdx > 0,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Prev Step")
                                    }
                                    Button(
                                        onClick = { if (activeInstallStepIdx < steps.lastIndex) activeInstallStepIdx += 1 },
                                        enabled = activeInstallStepIdx < steps.lastIndex,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = DetailSolarGreen),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Next Step")
                                        Spacer(Modifier.width(4.dp))
                                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }

                    item {
                        BipsaSectionHeader(
                            title = "All 10 Installation Stages · ୧୦ଟି ସଂସ୍ଥାପନ ପର୍ଯ୍ୟାୟ",
                            icon = Icons.Filled.CheckCircle
                        )
                    }

                    itemsIndexed(SolarGalleryCatalog.installationSteps, key = { _, s -> s.stepNumber }) { idx, step ->
                        InstallationStepListCard(
                            step = step,
                            isHighlighted = idx == activeInstallStepIdx,
                            onSelect = { activeInstallStepIdx = idx }
                        )
                    }
                }

                GalleryCategoryId.SOLAR_LOAN -> {
                    item {
                        AdvisoryBannerCard(
                            title = "Financing & Lender Transparency · ଋଣ ସୂଚନା",
                            bodyOr = SolarGalleryCatalog.LOAN_DISCLAIMER_OR,
                            isCriticalDanger = false
                        )
                    }
                    items(SolarGalleryCatalog.loanGuideSteps) { section ->
                        EducationalSectionCard(section = section)
                    }
                    item {
                        EducationalEmiCalculatorCard()
                    }
                }

                GalleryCategoryId.ELECTRICAL_DIAGRAMS -> {
                    item {
                        AdvisoryBannerCard(
                            title = "Electrical Safety Notice · ବିଦ୍ୟୁତ୍ ସୁରକ୍ଷା ସତର୍କତା",
                            bodyOr = SolarGalleryCatalog.ELECTRICAL_SAFETY_NOTICE_OR,
                            isCriticalDanger = true
                        )
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SolarDiagramType.entries) { dType ->
                                FilterChip(
                                    selected = activeDiagramType == dType,
                                    onClick = { activeDiagramType = dType },
                                    label = { Text(dType.titleEn.replace(" Solar System", "")) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DetailSolarGreen,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("diagram_tab_${dType.name.lowercase()}")
                                )
                            }
                        }
                    }
                    item {
                        SolarElectricalDiagramCard(diagramType = activeDiagramType)
                    }
                    item {
                        BipsaSectionHeader(
                            title = "Component Functions · ଉପାଦାନ କାର୍ଯ୍ୟ",
                            icon = Icons.Filled.ElectricBolt
                        )
                    }
                    val comps = SolarGalleryCatalog.diagramComponents[activeDiagramType].orEmpty()
                    items(comps) { comp ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${comp.nameEn} · ${comp.nameOr}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontFamily = OdiaFontFamily,
                                    color = DetailSolarGreen,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = comp.roleOr,
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                    fontFamily = OdiaFontFamily,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                GalleryCategoryId.AGRI_FENCE -> {
                    item {
                        AdvisoryBannerCard(
                            title = "Certified Systems Only · ନିରାପତ୍ତା ଓ ଆଇନଗତ ସତର୍କତା",
                            bodyOr = SolarGalleryCatalog.AGRI_FENCE_SAFETY_NOTICE_OR,
                            isCriticalDanger = true
                        )
                    }
                    item {
                        AgriFenceSystemDiagramCard()
                    }
                    items(SolarGalleryCatalog.agriFenceSections) { section ->
                        EducationalSectionCard(section = section)
                    }
                }
            }

            // Additional Category Photos (if > 1)
            if (categoryPhotos.size > 1) {
                item {
                    BipsaSectionHeader(
                        title = "More Topic Photos · ଅଧିକ ଫଟୋ",
                        icon = Icons.Filled.PhotoLibrary
                    )
                }
                itemsIndexed(categoryPhotos.drop(1), key = { _, p -> p.id }) { idx, photo ->
                    GalleryPhotoPreviewCard(
                        photo = photo,
                        onClick = {
                            lightboxPhotos = categoryPhotos
                            lightboxIndex = idx + 1
                        }
                    )
                }
            }

            // Bottom Topic Navigation Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (currentIdx > 0) {
                        OutlinedButton(
                            onClick = { onSelectCategory(allCategories[currentIdx - 1]) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(allCategories[currentIdx - 1].shortBadge)
                        }
                    }
                    if (currentIdx < allCategories.lastIndex) {
                        Button(
                            onClick = { onSelectCategory(allCategories[currentIdx + 1]) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DetailSolarGreen),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Next: ${allCategories[currentIdx + 1].shortBadge}")
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            item { BipsaIdentityFooterCard() }
        }
    }

    if (lightboxPhotos.isNotEmpty()) {
        GalleryPhotoLightboxDialog(
            photos = lightboxPhotos,
            initialIndex = lightboxIndex,
            onDismiss = { lightboxPhotos = emptyList() }
        )
    }
}

@Composable
private fun EducationalSectionCard(section: GalleryInfoSection) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = section.titleOr,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = OdiaFontFamily,
                color = DetailSolarGreen,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = section.titleEn,
                style = MaterialTheme.typography.labelLarge,
                color = DetailDeepGreen
            )
            Text(
                text = section.bodyOr,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                fontFamily = OdiaFontFamily,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (section.bulletsOr.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    section.bulletsOr.forEach { bullet ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 7.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(DetailGold)
                            )
                            Text(
                                text = bullet,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                                fontFamily = OdiaFontFamily,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdvisoryBannerCard(
    title: String,
    bodyOr: String,
    isCriticalDanger: Boolean
) {
    val bgColor = if (isCriticalDanger) DetailDangerBg else DetailWarningBg
    val borderColor = if (isCriticalDanger) DetailDangerAccent else DetailWarningBorder
    val icon = if (isCriticalDanger) Icons.Filled.Security else Icons.Filled.WarningAmber

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(1.3.dp, borderColor.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = borderColor,
                modifier = Modifier.size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = OdiaFontFamily,
                    color = borderColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = bodyOr,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                    fontFamily = OdiaFontFamily,
                    color = Color(0xFF1F2937)
                )
            }
        }
    }
}

@Composable
private fun InstallationStepSpotlight(
    step: GalleryEducationalStep,
    onZoomPhoto: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onZoomPhoto)
        ) {
            Image(
                painter = painterResource(id = step.imageResId),
                contentDescription = step.titleEn,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                color = Color(0xB3073B35),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.ZoomIn, contentDescription = null, tint = DetailGold, modifier = Modifier.size(14.dp))
                    Text("Zoom", style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
            }
        }
        Text(
            text = "${step.stepNumber}. ${step.titleOr}",
            style = MaterialTheme.typography.titleMedium,
            fontFamily = OdiaFontFamily,
            color = DetailSolarGreen,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = step.titleEn,
            style = MaterialTheme.typography.labelLarge,
            color = DetailDeepGreen
        )
        Text(
            text = step.descriptionOr,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
            fontFamily = OdiaFontFamily
        )
        Surface(
            color = DetailSkyBlue.copy(alpha = 0.12f),
            shape = RoundedCornerShape(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = DetailSkyBlue, modifier = Modifier.size(16.dp))
                Text(
                    text = step.keyPointEn,
                    style = MaterialTheme.typography.labelMedium,
                    color = DetailDeepGreen
                )
            }
        }
    }
}

@Composable
private fun InstallationStepListCard(
    step: GalleryEducationalStep,
    isHighlighted: Boolean,
    onSelect: () -> Unit
) {
    Card(
        onClick = onSelect,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isHighlighted) DetailSolarGreen.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            if (isHighlighted) DetailSolarGreen else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (isHighlighted) DetailSolarGreen else DetailDeepGreen),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${step.stepNumber}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = step.titleOr,
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = OdiaFontFamily,
                    color = DetailSolarGreen,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = step.titleEn,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = step.descriptionOr,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    fontFamily = OdiaFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EducationalEmiCalculatorCard() {
    var principalText by remember { mutableStateOf("") }
    var rateText by remember { mutableStateOf("") }
    var tenureText by remember { mutableStateOf("") }

    val principal = principalText.toDoubleOrNull() ?: 0.0
    val rate = rateText.toDoubleOrNull() ?: 0.0
    val tenure = tenureText.toIntOrNull() ?: 0
    val hasValidInputs = principal > 0.0 && tenure > 0 && rate >= 0.0

    val emiResult = remember(principal, rate, tenure) {
        if (hasValidInputs) SolarGalleryCatalog.calculateMonthlyEmi(principal, rate, tenure) else null
    }
    val inrFormat = remember { NumberFormat.getNumberInstance(Locale("en", "IN")) }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.3.dp, DetailSolarGreen.copy(alpha = 0.5f)),
        modifier = Modifier.testTag("gallery_emi_calculator_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Calculate, contentDescription = null, tint = DetailSolarGreen)
                Column {
                    Text(
                        text = "Optional EMI Calculator · ଇଏମ୍‌ଆଇ ଗଣନା ଯନ୍ତ୍ର",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = OdiaFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = DetailDeepGreen
                    )
                    Text(
                        text = "Enter your bank's verified loan amount, rate & tenure to check math",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "ଇଏମ୍‌ଆଇ (EMI) ହେଉଛି ପ୍ରତି ମାସରେ ଦେବାକୁ ଥିବା ସମାନ କିସ୍ତି (ମୂଳଧନ + ସୁଧ)। ଆପଣଙ୍କ ବ୍ୟାଙ୍କ୍ ଦ୍ୱାରା ଦିଆଯାଇଥିବା ପ୍ରକୃତ ସୁଧ ହାର ଓ ଅବଧି ଏଠାରେ ଭରି ଆନୁମାନିକ କିସ୍ତି ଜାଣିପାରିବେ।",
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                fontFamily = OdiaFontFamily,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = principalText,
                onValueChange = { principalText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(9) },
                label = { Text("Loan Amount in ₹ (e.g. bank quote)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("emi_input_principal")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = rateText,
                    onValueChange = { rateText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5) },
                    label = { Text("Bank Rate (% p.a.)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("emi_input_rate")
                )
                OutlinedTextField(
                    value = tenureText,
                    onValueChange = { tenureText = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text("Months") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("emi_input_tenure")
                )
            }

            if (emiResult != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DetailSolarGreen.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, DetailSolarGreen.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Illustrative Monthly EMI", style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = "₹${inrFormat.format(emiResult.monthlyEmi.roundToLong())} / mo",
                                style = MaterialTheme.typography.titleMedium,
                                color = DetailSolarGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total Interest", style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "₹${inrFormat.format(emiResult.totalInterest.roundToLong())}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total Repayment", style = MaterialTheme.typography.bodySmall)
                            Text(
                                text = "₹${inrFormat.format(emiResult.totalPayment.roundToLong())}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "Note: Pure mathematical illustration only. Processing fees, insurance, and actual bank EMI schedules depend solely on your bank/lender.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
