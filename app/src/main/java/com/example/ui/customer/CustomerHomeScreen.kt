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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bipsasolar.customer.R
import com.bipsasolar.customer.model.AppNotification
import com.bipsasolar.customer.model.BipsaCatalog
import com.bipsasolar.customer.model.BrandIdentity
import com.bipsasolar.customer.model.SolarApplication
import com.bipsasolar.customer.model.SyncUiState
import com.bipsasolar.customer.model.UserProfile
import com.bipsasolar.customer.ui.components.ApplicationStatusBadge
import com.bipsasolar.customer.ui.components.BipsaBrandGradientBanner
import com.bipsasolar.customer.ui.components.BipsaIdentityFooterCard
import com.bipsasolar.customer.ui.components.BipsaSectionHeader
import com.bipsasolar.customer.ui.components.BipsaStatMetricCard
import com.bipsasolar.customer.ui.components.BipsaSyncStatusBanner
import com.bipsasolar.customer.ui.components.formatTimestamp
import com.bipsasolar.customer.ui.theme.BipsaTheme
import com.bipsasolar.customer.viewmodel.UiState

private data class QuickActionTile(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val bg: Color,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
fun CustomerHomeScreen(
    profileState: UiState<UserProfile?>,
    applicationsState: UiState<List<SolarApplication>>,
    notificationsState: UiState<List<AppNotification>>,
    onOpenNewApplication: () -> Unit,
    onOpenServices: () -> Unit,
    onOpenProducts: () -> Unit,
    onOpenCalculator: () -> Unit,
    onOpenDocumentsZip: (String?) -> Unit,
    onOpenMyApplications: () -> Unit,
    onOpenApplicationStatus: (String) -> Unit,
    onOpenInstallationTracking: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAbout: () -> Unit,
    onOpenOfficialPortals: () -> Unit,
    onOpenMenu: () -> Unit,
    syncState: SyncUiState = SyncUiState(),
    onRetrySync: () -> Unit = {},
    onForceSync: () -> Unit = {}
) {
    val ext = BipsaTheme.extended
    val profile = (profileState as? UiState.Success)?.data
    val apps = (applicationsState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val unreadCount = notifications.count { !it.read }
    val latestApp = apps.firstOrNull()

    val quickActions = listOf(
        QuickActionTile(
            title = "Apply Solar",
            subtitle = "New request",
            icon = Icons.Filled.PostAdd,
            accent = ext.solarGreen,
            bg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            tag = "home_action_apply",
            onClick = onOpenNewApplication
        ),
        QuickActionTile(
            title = "Calculator",
            subtitle = "kW & savings",
            icon = Icons.Filled.Calculate,
            accent = ext.solarYellow,
            bg = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
            tag = "home_action_calculator",
            onClick = onOpenCalculator
        ),
        QuickActionTile(
            title = "Docs & ZIP",
            subtitle = "Upload / Share",
            icon = Icons.Filled.FolderZip,
            accent = ext.skyBlue,
            bg = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.75f),
            tag = "home_action_docs",
            onClick = { onOpenDocumentsZip(latestApp?.id) }
        ),
        QuickActionTile(
            title = "Track Solar",
            subtitle = "Live stages",
            icon = Icons.Filled.Timeline,
            accent = ext.deepForest,
            bg = ext.completedContainer.copy(alpha = 0.75f),
            tag = "home_action_track",
            onClick = {
                if (latestApp != null) onOpenInstallationTracking(latestApp.id)
                else onOpenMyApplications()
            }
        ),
        QuickActionTile(
            title = "Services",
            subtitle = "Solar & Agri",
            icon = Icons.Filled.Eco,
            accent = ext.solarGreen,
            bg = MaterialTheme.colorScheme.surfaceContainer,
            tag = "home_action_services",
            onClick = onOpenServices
        ),
        QuickActionTile(
            title = "Products",
            subtitle = "Panels & Pumps",
            icon = Icons.Filled.Inventory2,
            accent = ext.skyBlue,
            bg = MaterialTheme.colorScheme.surfaceContainer,
            tag = "home_action_products",
            onClick = onOpenProducts
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Greeting & Top Utility Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onOpenMenu,
                        modifier = Modifier.testTag("customer_open_drawer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = stringResource(R.string.cd_open_menu),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Welcome, ${profile?.fullName?.substringBefore(" ")?.ifBlank { "Customer" } ?: "Customer"}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = BrandIdentity.OFFICIAL_TAGLINE,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge { Text(unreadCount.coerceAtMost(99).toString()) }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = "Notifications",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
        }

        // Real-Time Cloud Sync Status Banner
        item {
            BipsaSyncStatusBanner(
                syncState = syncState,
                onRetry = onRetrySync,
                onForceSync = onForceSync
            )
        }

        // Official Brand Banner
        item {
            BipsaBrandGradientBanner(
                badgeText = "SOLAR & AGRI CUSTOMER PORTAL",
                trailingAction = {
                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = CircleShape,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onOpenAbout() }
                            .testTag("home_about_badge")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "About BIPSA SOLAR",
                            tint = Color.White,
                            modifier = Modifier.padding(7.dp).size(18.dp)
                        )
                    }
                }
            )
        }

        // Visual Hero Card with Illustration & CTA
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_solar_hero_1796830117474),
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        ext.deepForest.copy(alpha = 0.90f),
                                        ext.deepForest.copy(alpha = 0.55f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Power Your Roof & Farm",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Rooftop solar, agri water pumps & live installation tracking.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFEAF7F0),
                                modifier = Modifier.fillMaxWidth(0.72f)
                            )
                        }
                        Button(
                            onClick = onOpenNewApplication,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ext.solarYellow,
                                contentColor = Color(0xFF2B1C00)
                            ),
                            modifier = Modifier.testTag("hero_apply_solar_button")
                        ) {
                            Text("Start Solar Application", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Live Account Statistics (Real Firestore Data Only)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BipsaStatMetricCard(
                    label = "My Applications",
                    value = apps.size.toString(),
                    icon = Icons.Filled.Description,
                    accentColor = ext.solarGreen,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenMyApplications
                )
                BipsaStatMetricCard(
                    label = "Total Capacity",
                    value = "${apps.sumOf { it.proposedCapacityKw }.let { if (it == 0.0) "0" else String.format("%.1f", it) }} kW",
                    icon = Icons.Filled.SolarPower,
                    accentColor = ext.skyBlue,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenCalculator
                )
                BipsaStatMetricCard(
                    label = "Unread Alerts",
                    value = unreadCount.toString(),
                    icon = Icons.Filled.Notifications,
                    accentColor = ext.solarYellow,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenNotifications
                )
            }
        }

        // Active Application Spotlight (if present)
        if (latestApp != null) {
            item {
                BipsaSectionHeader(
                    title = "Active Application",
                    icon = Icons.Filled.Timeline,
                    actionLabel = "All (${apps.size})",
                    onActionClick = onOpenMyApplications
                )
                Spacer(Modifier.height(10.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenApplicationStatus(latestApp.id) }
                        .testTag("home_latest_app_card"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = latestApp.applicationCode,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${latestApp.parsedSystemType.displayLabel} · ${latestApp.proposedCapacityKw} kW",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            ApplicationStatusBadge(status = latestApp.parsedStatus)
                        }
                        if (latestApp.developerRemarks.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = latestApp.developerRemarks,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(10.dp),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { onOpenApplicationStatus(latestApp.id) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Live Status", style = MaterialTheme.typography.labelMedium)
                            }
                            Button(
                                onClick = { onOpenInstallationTracking(latestApp.id) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Track Steps", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        Text(
                            text = "Updated ${formatTimestamp(latestApp.updatedAt ?: latestApp.createdAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Quick Actions Grid (2 rows of 3)
        item {
            BipsaSectionHeader(
                title = "Solar & Agri Services",
                icon = Icons.Filled.SolarPower,
                actionLabel = "Explore All",
                onActionClick = onOpenServices
            )
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                quickActions.chunked(3).forEach { rowTiles ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowTiles.forEach { tile ->
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { tile.onClick() }
                                    .testTag(tile.tag),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = tile.bg),
                                border = BorderStroke(1.dp, tile.accent.copy(alpha = 0.22f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(tile.accent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = tile.icon,
                                            contentDescription = tile.title,
                                            tint = tile.accent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Text(
                                        text = tile.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = tile.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Official Portals Quick-Access Banner Card
        item {
            BipsaSectionHeader(
                title = stringResource(R.string.official_portals_title),
                icon = Icons.Filled.Public,
                actionLabel = "View All (5)",
                onActionClick = onOpenOfficialPortals
            )
            Spacer(Modifier.height(10.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenOfficialPortals() }
                    .testTag("home_official_portals_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.2.dp, ext.skyBlue.copy(alpha = 0.45f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    ext.skyBlue.copy(alpha = 0.14f),
                                    ext.solarGreen.copy(alpha = 0.10f)
                                )
                            )
                        )
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ext.skyBlue.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = stringResource(R.string.official_portals_title),
                            tint = ext.skyBlue,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Official Utility & Solar Portals",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Mo Bidyut · My Tata Power Plus · TPCODL · PM Surya Ghar (Vendor & Consumer)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        color = ext.skyBlue,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Official Portals",
                            tint = Color.White,
                            modifier = Modifier.padding(10.dp).size(18.dp)
                        )
                    }
                }
            }
        }

        // Featured Solutions Horizontal Carousel
        item {
            BipsaSectionHeader(
                title = "Featured Solutions",
                icon = Icons.Filled.Eco,
                actionLabel = "Products",
                onActionClick = onOpenProducts
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(BipsaCatalog.services.take(4)) { svc ->
                    Card(
                        modifier = Modifier
                            .width(248.dp)
                            .clickable { onOpenServices() },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = svc.categoryTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = svc.title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = svc.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Typical: ${svc.typicalCapacityKw} kW",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Official Identity Footer
        item {
            BipsaIdentityFooterCard(
                modifier = Modifier.clickable { onOpenAbout() }
            )
        }
    }
}
