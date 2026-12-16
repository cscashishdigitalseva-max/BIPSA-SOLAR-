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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Fence
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bipsasolar.customer.model.BrandIdentity
import com.bipsasolar.customer.model.GalleryCategoryId
import com.bipsasolar.customer.model.GalleryPhotoItem
import com.bipsasolar.customer.model.SolarGalleryCatalog
import com.bipsasolar.customer.ui.components.BipsaIdentityFooterCard
import com.bipsasolar.customer.ui.components.BipsaSectionHeader
import com.bipsasolar.customer.ui.theme.BipsaTheme
import com.bipsasolar.customer.ui.theme.OdiaFontFamily

private val GallerySolarGreen = Color(0xFF087C46)
private val GalleryDeepGreen = Color(0xFF073B35)
private val GalleryGoldenYellow = Color(0xFFF5B82E)
private val GallerySkyBlue = Color(0xFF21A4D8)
private val GalleryWarmWhite = Color(0xFFFFFDF5)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolarGalleryHomeScreen(
    onOpenCategory: (GalleryCategoryId) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenOfficialPortals: () -> Unit,
    onOpenMenu: () -> Unit
) {
    val ext = BipsaTheme.extended
    var selectedTopicFilter by remember { mutableStateOf<GalleryCategoryId?>(null) }
    var lightboxPhotos by remember { mutableStateOf<List<GalleryPhotoItem>>(emptyList()) }
    var lightboxIndex by remember { mutableIntStateOf(0) }

    val visiblePhotos = remember(selectedTopicFilter) {
        if (selectedTopicFilter == null) {
            SolarGalleryCatalog.galleryPhotos
        } else {
            SolarGalleryCatalog.photosForCategory(selectedTopicFilter!!)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Solar Education Gallery",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "ସୌର ଶିକ୍ଷା ଗ୍ୟାଲେରୀ · ${BrandIdentity.REGISTERED_BUSINESS_NAME}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = OdiaFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onOpenMenu,
                        modifier = Modifier.testTag("gallery_open_menu")
                    ) {
                        Icon(Icons.Filled.Menu, contentDescription = "Open customer menu")
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenOfficialPortals,
                        modifier = Modifier.testTag("gallery_open_portals")
                    ) {
                        Icon(Icons.Filled.Public, contentDescription = "Official Portals", tint = ext.skyBlue)
                    }
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("gallery_open_notifications")
                    ) {
                        Icon(Icons.Filled.Notifications, contentDescription = "Notifications", tint = ext.solarGreen)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .testTag("solar_gallery_home_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Premium Branded Hero Header
            item {
                GalleryHeroBanner(
                    onExploreStart = { onOpenCategory(GalleryCategoryId.PM_SURYA_GHAR) }
                )
            }

            // 5 Educational Category Cards
            item {
                BipsaSectionHeader(
                    title = "Educational Topics · ଶିକ୍ଷାମୂଳକ ବିଭାଗ",
                    icon = Icons.Filled.PhotoLibrary
                )
            }

            items(GalleryCategoryId.entries, key = { it.name }) { category ->
                GalleryCategoryCard(
                    category = category,
                    onClick = { onOpenCategory(category) }
                )
            }

            // Categorized Visual Photo Gallery with Full-Screen Zoom
            item {
                Spacer(Modifier.height(4.dp))
                BipsaSectionHeader(
                    title = "Photo Gallery · ଫଟୋ ଗ୍ୟାଲେରୀ (${visiblePhotos.size})",
                    icon = Icons.Filled.ZoomIn
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "ଯେକୌଣସି ଫଟୋ ଉପରେ ଟ୍ୟାପ୍ କରି ଫୁଲ୍-ସ୍କ୍ରିନ୍ ଜୁମ୍ ଓ ସମ୍ପୂର୍ଣ୍ଣ ଓଡ଼ିଆ ବ୍ୟାଖ୍ୟା ଦେଖନ୍ତୁ।",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = OdiaFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedTopicFilter == null,
                            onClick = { selectedTopicFilter = null },
                            label = { Text("All (${SolarGalleryCatalog.galleryPhotos.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GallerySolarGreen,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("gallery_filter_all")
                        )
                    }
                    items(GalleryCategoryId.entries) { cat ->
                        FilterChip(
                            selected = selectedTopicFilter == cat,
                            onClick = { selectedTopicFilter = cat },
                            label = { Text(cat.shortBadge) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GallerySolarGreen,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("gallery_filter_${cat.name.lowercase()}")
                        )
                    }
                }
            }

            itemsIndexed(visiblePhotos, key = { _, item -> item.id }) { idx, photo ->
                GalleryPhotoPreviewCard(
                    photo = photo,
                    onClick = {
                        lightboxPhotos = visiblePhotos
                        lightboxIndex = idx
                    }
                )
            }

            item {
                BipsaIdentityFooterCard()
            }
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
private fun GalleryHeroBanner(onExploreStart: () -> Unit) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(GalleryDeepGreen, GallerySolarGreen, GallerySkyBlue)
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = GalleryGoldenYellow,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "BIPSA - SOLAR · KNOWLEDGE HUB",
                            style = MaterialTheme.typography.labelSmall,
                            color = GalleryDeepGreen,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    text = "ସୌରଶକ୍ତି, ସରକାରୀ ଯୋଜନା, ଋଣ, ଚିତ୍ର ଓ କୃଷି ସୁରକ୍ଷା ଗ୍ୟାଲେରୀ",
                    style = MaterialTheme.typography.titleLarge.copy(lineHeight = 27.sp),
                    fontFamily = OdiaFontFamily,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Explore PM Surya Ghar, 10-step rooftop solar installation, bank loan guidance, On-Grid/Off-Grid/Hybrid electrical diagrams, and certified agricultural solar fencing — in clear Odia & English.",
                    style = MaterialTheme.typography.bodySmall,
                    color = GalleryWarmWhite.copy(alpha = 0.92f)
                )
                Spacer(Modifier.height(2.dp))
                Surface(
                    onClick = onExploreStart,
                    shape = RoundedCornerShape(12.dp),
                    color = GalleryGoldenYellow,
                    modifier = Modifier.testTag("gallery_hero_explore_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Start with PM Surya Ghar Guide",
                            style = MaterialTheme.typography.labelLarge,
                            color = GalleryDeepGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = GalleryDeepGreen,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GalleryCategoryCard(
    category: GalleryCategoryId,
    onClick: () -> Unit
) {
    val (accentColor, icon) = categoryStyle(category)
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gallery_category_${category.name.lowercase()}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                Image(
                    painter = painterResource(id = category.coverResId),
                    contentDescription = category.titleEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xCC062822))
                            )
                        )
                )
                Surface(
                    color = accentColor,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Text(
                            text = category.shortBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = category.titleOr,
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = OdiaFontFamily,
                        color = GalleryGoldenYellow,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = category.titleEn,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = category.summaryOr,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                    fontFamily = OdiaFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open ${category.titleEn}",
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun GalleryPhotoPreviewCard(
    photo: GalleryPhotoItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("gallery_photo_${photo.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
            ) {
                Image(
                    painter = painterResource(id = photo.imageResId),
                    contentDescription = photo.titleEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Surface(
                    color = Color(0xB3073B35),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Filled.ZoomIn,
                            contentDescription = "Tap to zoom",
                            tint = GalleryGoldenYellow,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Zoom",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = photo.titleOr,
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = OdiaFontFamily,
                    color = GallerySolarGreen,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = photo.titleEn,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = photo.explanationOr,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                    fontFamily = OdiaFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = photo.caption,
                    style = MaterialTheme.typography.labelSmall,
                    color = GallerySkyBlue
                )
            }
        }
    }
}

private fun categoryStyle(category: GalleryCategoryId): Pair<Color, ImageVector> = when (category) {
    GalleryCategoryId.PM_SURYA_GHAR -> GallerySolarGreen to Icons.Filled.WbSunny
    GalleryCategoryId.INSTALLATION_GUIDE -> GallerySkyBlue to Icons.Filled.Build
    GalleryCategoryId.SOLAR_LOAN -> Color(0xFFD98806) to Icons.Filled.AccountBalance
    GalleryCategoryId.ELECTRICAL_DIAGRAMS -> GalleryDeepGreen to Icons.Filled.ElectricBolt
    GalleryCategoryId.AGRI_FENCE -> Color(0xFF0A8754) to Icons.Filled.Fence
}
