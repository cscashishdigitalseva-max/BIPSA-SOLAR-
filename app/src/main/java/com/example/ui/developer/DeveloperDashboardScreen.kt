package com.bipsasolar.customer.ui.developer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bipsasolar.customer.R
import com.bipsasolar.customer.model.ApplicationStatus
import com.bipsasolar.customer.model.BrandIdentity
import com.bipsasolar.customer.model.SolarApplication
import com.bipsasolar.customer.model.SupportTicket
import com.bipsasolar.customer.model.SyncUiState
import com.bipsasolar.customer.model.TicketStatus
import com.bipsasolar.customer.model.UserProfile
import com.bipsasolar.customer.ui.components.BipsaBrandGradientBanner
import com.bipsasolar.customer.ui.components.BipsaErrorStateCard
import com.bipsasolar.customer.ui.components.BipsaIdentityFooterCard
import com.bipsasolar.customer.ui.components.BipsaLoadingState
import com.bipsasolar.customer.ui.components.BipsaSectionHeader
import com.bipsasolar.customer.ui.components.BipsaStatMetricCard
import com.bipsasolar.customer.ui.components.BipsaSyncStatusBanner
import com.bipsasolar.customer.ui.theme.BipsaTheme
import com.bipsasolar.customer.viewmodel.UiState

private data class AdminModuleCard(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
fun DeveloperDashboardScreen(
    applicationsState: UiState<List<SolarApplication>>,
    customersState: UiState<List<UserProfile>>,
    ticketsState: UiState<List<SupportTicket>>,
    onSwitchToCustomer: () -> Unit,
    onOpenCustomers: () -> Unit,
    onOpenApplications: () -> Unit,
    onOpenDocVerification: () -> Unit,
    onOpenReuploadQueue: () -> Unit,
    onOpenTrackingMgmt: () -> Unit,
    onOpenSiteInspection: () -> Unit,
    onOpenQuotationMgmt: () -> Unit,
    onOpenScheduling: () -> Unit,
    onOpenMaterialDispatch: () -> Unit,
    onOpenWorkPhotos: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAuditLogs: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenOfficialPortals: () -> Unit,
    onOpenMenu: () -> Unit,
    syncState: SyncUiState = SyncUiState(),
    onRetrySync: () -> Unit = {},
    onForceSync: () -> Unit = {}
) {
    val ext = BipsaTheme.extended
    val apps = (applicationsState as? UiState.Success)?.data.orEmpty()
    val customers = (customersState as? UiState.Success)?.data.orEmpty()
    val tickets = (ticketsState as? UiState.Success)?.data.orEmpty()

    val pendingCount = apps.count { it.parsedStatus == ApplicationStatus.PENDING || it.parsedStatus == ApplicationStatus.UNDER_REVIEW }
    val approvedCount = apps.count { it.parsedStatus == ApplicationStatus.APPROVED }
    val reuploadCount = apps.count { it.parsedStatus == ApplicationStatus.REUPLOAD_REQUIRED }
    val completedCount = apps.count { it.parsedStatus == ApplicationStatus.COMPLETED }
    val openTicketsCount = tickets.count { it.parsedStatus != TicketStatus.RESOLVED }

    val modules = listOf(
        AdminModuleCard("Customers", "${customers.size} registered", Icons.Filled.Groups, ext.solarGreen, "dev_mod_customers", onOpenCustomers),
        AdminModuleCard("Applications", "${apps.size} total records", Icons.Filled.Description, ext.skyBlue, "dev_mod_apps", onOpenApplications),
        AdminModuleCard("Doc Verification", "Verify KYC & remarks", Icons.Filled.FactCheck, ext.solarGreen, "dev_mod_verify", onOpenDocVerification),
        AdminModuleCard("Re-upload Queue", "$reuploadCount pending action", Icons.Filled.UploadFile, ext.reupload, "dev_mod_reupload", onOpenReuploadQueue),
        AdminModuleCard("Solar Tracking", "Internal & DISCOM", Icons.Filled.Timeline, ext.skyBlue, "dev_mod_tracking", onOpenTrackingMgmt),
        AdminModuleCard("Site Inspection", "Roof & shadow survey", Icons.Filled.Engineering, ext.solarYellow, "dev_mod_inspection", onOpenSiteInspection),
        AdminModuleCard("Quotations", "Pricing & approvals", Icons.Filled.RequestQuote, ext.solarGreen, "dev_mod_quotation", onOpenQuotationMgmt),
        AdminModuleCard("Scheduling", "Install team calendar", Icons.Filled.CalendarMonth, ext.skyBlue, "dev_mod_schedule", onOpenScheduling),
        AdminModuleCard("Material Dispatch", "Panels & inverters", Icons.Filled.LocalShipping, ext.pending, "dev_mod_dispatch", onOpenMaterialDispatch),
        AdminModuleCard("Work Photos", "Site reports & media", Icons.Filled.PhotoCamera, ext.deepForest, "dev_mod_photos", onOpenWorkPhotos),
        AdminModuleCard("Notifications", "$openTicketsCount open tickets", Icons.Filled.Campaign, ext.solarYellow, "dev_mod_notif", onOpenNotifications),
        AdminModuleCard("Audit Logs", "Immutable admin log", Icons.Filled.History, ext.underReview, "dev_mod_audit", onOpenAuditLogs),
        AdminModuleCard("Official Portals", "5 external portals", Icons.Filled.Public, ext.skyBlue, "dev_mod_portals", onOpenOfficialPortals),
        AdminModuleCard("Settings", "Theme & admin access", Icons.Filled.Settings, ext.solarGreen, "dev_mod_settings", onOpenSettings)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onOpenMenu,
                        modifier = Modifier.testTag("dev_open_drawer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = stringResource(R.string.cd_open_menu),
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Developer Admin Console",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            BrandIdentity.REGISTERED_BUSINESS_NAME,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilledTonalButton(
                        onClick = onSwitchToCustomer,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("dev_switch_to_customer")
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Customer", style = MaterialTheme.typography.labelMedium)
                    }
                    FilledTonalButton(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("dev_open_settings")
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = "Developer Settings", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        item {
            BipsaSyncStatusBanner(
                syncState = syncState,
                onRetry = onRetrySync,
                onForceSync = onForceSync
            )
        }

        item {
            BipsaBrandGradientBanner(
                badgeText = "DEVELOPER & OPERATIONS CONSOLE",
                headline = BrandIdentity.COMPANY_NAME,
                showRegistration = true
            )
        }

        if (applicationsState is UiState.Loading) {
            item { BipsaLoadingState("Syncing live operations metrics...") }
        } else if (applicationsState is UiState.Error) {
            item { BipsaErrorStateCard(applicationsState.message) }
        }

        // Dense 2x3 Executive KPI Cards (Real Firestore Counts Only)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BipsaStatMetricCard(
                        label = "Total Apps",
                        value = apps.size.toString(),
                        icon = Icons.Filled.Description,
                        accentColor = ext.skyBlue,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenApplications
                    )
                    BipsaStatMetricCard(
                        label = "In Review",
                        value = pendingCount.toString(),
                        icon = Icons.Filled.HourglassTop,
                        accentColor = ext.pending,
                        containerColor = ext.pendingContainer.copy(alpha = 0.55f),
                        modifier = Modifier.weight(1f),
                        onClick = onOpenDocVerification
                    )
                    BipsaStatMetricCard(
                        label = "Approved",
                        value = approvedCount.toString(),
                        icon = Icons.Filled.CheckCircle,
                        accentColor = ext.approved,
                        containerColor = ext.approvedContainer.copy(alpha = 0.55f),
                        modifier = Modifier.weight(1f),
                        onClick = onOpenTrackingMgmt
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BipsaStatMetricCard(
                        label = "Completed",
                        value = completedCount.toString(),
                        icon = Icons.Filled.Verified,
                        accentColor = ext.completed,
                        containerColor = ext.completedContainer.copy(alpha = 0.55f),
                        modifier = Modifier.weight(1f),
                        onClick = onOpenApplications
                    )
                    BipsaStatMetricCard(
                        label = "Customers",
                        value = customers.size.toString(),
                        icon = Icons.Filled.Groups,
                        accentColor = ext.solarGreen,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenCustomers
                    )
                    BipsaStatMetricCard(
                        label = "Open Tickets",
                        value = openTicketsCount.toString(),
                        icon = Icons.Filled.SupportAgent,
                        accentColor = ext.solarYellow,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.weight(1f),
                        onClick = onOpenNotifications
                    )
                }
            }
        }

        // Live Application Pipeline Bar Chart (Custom Compose Canvas)
        item {
            PipelineDistributionChartCard(apps = apps)
        }

        // Featured Official Portals Quick-Launch Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenOfficialPortals() }
                    .testTag("dev_dashboard_official_portals_card"),
                shape = RoundedCornerShape(20.dp),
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
                                    ext.deepForest.copy(alpha = 0.12f),
                                    ext.skyBlue.copy(alpha = 0.14f)
                                )
                            )
                        )
                        .padding(15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(ext.skyBlue.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = stringResource(R.string.official_portals_title),
                            tint = ext.skyBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Official Portals (5 External Links)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Mo Bidyut · My Tata Power Plus · TPCODL · PM Surya Ghar Vendor & Consumer",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(color = ext.skyBlue, shape = RoundedCornerShape(11.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Official Portals",
                            tint = Color.White,
                            modifier = Modifier.padding(9.dp).size(18.dp)
                        )
                    }
                }
            }
        }

        // Operations Modules Grid
        item {
            BipsaSectionHeader(title = "Admin Management Modules", icon = Icons.Filled.AssignmentTurnedIn)
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                modules.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { mod ->
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { mod.onClick() }
                                    .testTag(mod.tag),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, mod.accent.copy(alpha = 0.28f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(mod.accent.copy(alpha = 0.14f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(mod.icon, contentDescription = null, tint = mod.accent, modifier = Modifier.size(20.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(mod.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(mod.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { BipsaIdentityFooterCard() }
    }
}

@Composable
private fun PipelineDistributionChartCard(apps: List<SolarApplication>) {
    val ext = BipsaTheme.extended
    val series = listOf(
        Triple("Pending", apps.count { it.parsedStatus == ApplicationStatus.PENDING }, ext.pending),
        Triple("Review", apps.count { it.parsedStatus == ApplicationStatus.UNDER_REVIEW }, ext.underReview),
        Triple("Re-up", apps.count { it.parsedStatus == ApplicationStatus.REUPLOAD_REQUIRED }, ext.reupload),
        Triple("Approved", apps.count { it.parsedStatus == ApplicationStatus.APPROVED }, ext.approved),
        Triple("Done", apps.count { it.parsedStatus == ApplicationStatus.COMPLETED }, ext.completed),
        Triple("Rejected", apps.count { it.parsedStatus == ApplicationStatus.REJECTED }, ext.rejected)
    )
    val maxVal = (series.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Live Application Pipeline", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "${apps.sumOf { it.proposedCapacityKw }.let { String.format("%.1f", it) }} kW Total",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                val count = series.size
                val slotW = size.width / count
                val barW = slotW * 0.52f
                series.forEachIndexed { idx, (_, value, color) ->
                    val frac = value.toFloat() / maxVal.toFloat()
                    val barH = (size.height - 16f) * frac.coerceAtLeast(0.08f)
                    val left = idx * slotW + (slotW - barW) / 2f
                    val top = size.height - barH
                    drawRoundRect(
                        color = color.copy(alpha = if (value == 0) 0.22f else 0.92f),
                        topLeft = Offset(left, top),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                series.forEach { (label, count, color) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(count.toString(), style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.Bold)
                        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    }
                }
            }
        }
    }
}
