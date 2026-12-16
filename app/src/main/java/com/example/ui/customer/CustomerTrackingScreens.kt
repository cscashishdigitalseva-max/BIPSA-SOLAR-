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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bipsasolar.customer.R
import com.bipsasolar.customer.model.ApplicationDocument
import com.bipsasolar.customer.model.ApplicationStatus
import com.bipsasolar.customer.model.BipsaCatalog
import com.bipsasolar.customer.model.BrandIdentity
import com.bipsasolar.customer.model.DocumentType
import com.bipsasolar.customer.model.SolarApplication
import com.bipsasolar.customer.model.StepCategory
import com.bipsasolar.customer.model.StepProgressState
import com.bipsasolar.customer.ui.components.ApplicationStatusBadge
import com.bipsasolar.customer.ui.components.Base64ThumbnailPreview
import com.bipsasolar.customer.ui.components.BipsaEmptyStateCard
import com.bipsasolar.customer.ui.components.BipsaErrorStateCard
import com.bipsasolar.customer.ui.components.BipsaIdentityFooterCard
import com.bipsasolar.customer.ui.components.BipsaLoadingState
import com.bipsasolar.customer.ui.components.BipsaSectionHeader
import com.bipsasolar.customer.ui.components.BipsaTopBar
import com.bipsasolar.customer.ui.components.formatInr
import com.bipsasolar.customer.ui.components.formatMillis
import com.bipsasolar.customer.ui.components.formatTimestamp
import com.bipsasolar.customer.ui.theme.BipsaTheme
import com.bipsasolar.customer.viewmodel.UiState

@Composable
fun MyApplicationsScreen(
    applicationsState: UiState<List<SolarApplication>>,
    onOpenNewApplication: () -> Unit,
    onOpenStatus: (String) -> Unit,
    onOpenTracking: (String) -> Unit,
    onOpenDocsZip: (String) -> Unit
) {
    var statusFilter by remember { mutableStateOf<ApplicationStatus?>(null) }

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = "My Applications",
                subtitle = BrandIdentity.COMPANY_NAME
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenNewApplication,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("my_apps_fab_new")
            ) {
                Icon(Icons.Filled.Add, contentDescription = "New Solar Application")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = statusFilter == null,
                            onClick = { statusFilter = null },
                            label = { Text("All") }
                        )
                    }
                    items(ApplicationStatus.entries) { st ->
                        FilterChip(
                            selected = statusFilter == st,
                            onClick = { statusFilter = st },
                            label = { Text(st.displayLabel) }
                        )
                    }
                }
            }

            when (applicationsState) {
                is UiState.Loading -> item { BipsaLoadingState("Loading your applications...") }
                is UiState.Error -> item { BipsaErrorStateCard(applicationsState.message) }
                is UiState.Success -> {
                    val filtered = if (statusFilter == null) applicationsState.data
                    else applicationsState.data.filter { it.parsedStatus == statusFilter }

                    if (filtered.isEmpty()) {
                        item {
                            BipsaEmptyStateCard(
                                title = if (statusFilter == null) "No Applications Submitted" else "No ${statusFilter?.displayLabel} Applications",
                                description = "Start a new rooftop solar or agricultural pump application with BIPSA SOLAR.",
                                icon = Icons.Filled.SolarPower,
                                actionLabel = "Apply Now",
                                onAction = onOpenNewApplication
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { app ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenStatus(app.id) }
                                    .testTag("application_card_${app.id}"),
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = app.applicationCode,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "${app.parsedSystemType.displayLabel} · ${app.proposedCapacityKw} kW",
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                        ApplicationStatusBadge(app.parsedStatus)
                                    }

                                    Text(
                                        text = "${app.district}, ${app.state} · Updated ${formatTimestamp(app.updatedAt ?: app.createdAt)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    if (app.developerRemarks.isNotBlank()) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text(
                                                text = app.developerRemarks,
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        FilledTonalButton(
                                            onClick = { onOpenStatus(app.id) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                                        ) {
                                            Text("Status", style = MaterialTheme.typography.labelMedium)
                                        }
                                        Button(
                                            onClick = { onOpenTracking(app.id) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                                        ) {
                                            Text("Track", style = MaterialTheme.typography.labelMedium)
                                        }
                                        FilledTonalButton(
                                            onClick = { onOpenDocsZip(app.id) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                                        ) {
                                            Text("Docs/ZIP", style = MaterialTheme.typography.labelMedium)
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
}

@Composable
fun ApplicationStatusScreen(
    application: SolarApplication?,
    isBusy: Boolean,
    onAcceptQuotation: (SolarApplication) -> Unit,
    onOpenTracking: (String) -> Unit,
    onOpenDocsZip: (String) -> Unit,
    onBack: () -> Unit
) {
    val ext = BipsaTheme.extended

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = "Application Status",
                subtitle = application?.applicationCode ?: BrandIdentity.REGISTERED_BUSINESS_NAME,
                onBack = onBack
            )
        }
    ) { padding ->
        if (application == null) {
            Box(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                BipsaEmptyStateCard(
                    title = "Application Not Found",
                    description = "Select an application from My Applications to inspect its live status."
                )
            }
            return@Scaffold
        }

        val status = application.parsedStatus
        val (statusAccent, statusBg) = when (status) {
            ApplicationStatus.PENDING -> ext.pending to ext.pendingContainer
            ApplicationStatus.UNDER_REVIEW -> ext.underReview to ext.underReviewContainer
            ApplicationStatus.APPROVED -> ext.approved to ext.approvedContainer
            ApplicationStatus.REJECTED -> ext.rejected to ext.rejectedContainer
            ApplicationStatus.REUPLOAD_REQUIRED -> ext.reupload to ext.reuploadContainer
            ApplicationStatus.COMPLETED -> ext.completed to ext.completedContainer
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Status Hero Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = statusBg),
                    border = BorderStroke(1.5.dp, statusAccent.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("APPLICATION ID", style = MaterialTheme.typography.labelSmall, color = statusAccent)
                                Text(
                                    application.applicationCode,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            ApplicationStatusBadge(status)
                        }
                        Text(
                            text = "${application.applicantName} · ${application.parsedSystemType.displayLabel} (${application.proposedCapacityKw} kW)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Last Updated: ${formatTimestamp(application.updatedAt ?: application.createdAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (application.officialRefNumber.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "Official Reference No.: ${application.officialRefNumber}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ext.underReview,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onOpenTracking(application.id) },
                                modifier = Modifier.weight(1f).testTag("status_open_tracking_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.Timeline, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Solar Tracking")
                            }
                            FilledTonalButton(
                                onClick = { onOpenDocsZip(application.id) },
                                modifier = Modifier.weight(1f).testTag("status_open_docs_button"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.FolderZip, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Docs & ZIP")
                            }
                        }
                    }
                }
            }

            // Developer Remarks Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Developer Remarks", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = application.developerRemarks.ifBlank { "Your application is queued with BIPSA SOLAR." },
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (application.reuploadNote.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Surface(color = ext.reuploadContainer, shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    text = "Re-upload Instructions: ${application.reuploadNote}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.reupload,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Quotation Card (if issued by Developer Admin)
            application.quotation?.let { quote ->
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        border = BorderStroke(1.dp, ext.solarYellow)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Filled.RequestQuote, contentDescription = null, tint = ext.solarYellow)
                                    Text("Official Quotation", style = MaterialTheme.typography.titleMedium)
                                }
                                if (quote.accepted) {
                                    Surface(color = ext.approvedContainer, shape = RoundedCornerShape(50)) {
                                        Text(
                                            "Accepted",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ext.approved,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Text("Capacity: ${quote.systemCapacityKw} kW · Valid Until: ${quote.validUntil}", style = MaterialTheme.typography.bodySmall)
                            Text("Total Cost: ${formatInr(quote.totalCostInr)}  |  Est. Benefit/Adjustment: ${formatInr(quote.subsidyEstimateInr)}", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "Net Payable: ${formatInr(quote.netPayableInr)}",
                                style = MaterialTheme.typography.titleLarge,
                                color = ext.solarGreen,
                                fontWeight = FontWeight.Bold
                            )
                            if (quote.notes.isNotBlank()) {
                                Text(quote.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (!quote.accepted && status != ApplicationStatus.COMPLETED) {
                                Button(
                                    onClick = { onAcceptQuotation(application) },
                                    enabled = !isBusy,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("accept_quotation_button")
                                ) {
                                    Text("Approve & Accept Quotation")
                                }
                            }
                        }
                    }
                }
            }

            // Inspection, Schedule & Dispatch Cards if populated
            application.siteInspection?.let { insp ->
                item {
                    InfoDetailCard(
                        icon = Icons.Filled.Verified,
                        title = "Site Inspection (${insp.feasibilityStatus})",
                        lines = listOf(
                            "Date: ${insp.scheduledDate} · Inspector: ${insp.inspectorName}",
                            "Shadow-Free Area: ${insp.shadowFreeAreaSqFt} sq.ft · Roof: ${insp.roofCondition}",
                            insp.notes
                        ).filter { it.isNotBlank() }
                    )
                }
            }

            application.materialDispatch?.let { disp ->
                item {
                    InfoDetailCard(
                        icon = Icons.Filled.LocalShipping,
                        title = "Material Dispatch (${disp.status})",
                        lines = listOf(
                            "Panels: ${disp.panelBrand} · Inverter: ${disp.inverterBrand}",
                            "Dispatch Date: ${disp.dispatchDate} · Ref: ${disp.trackingRef}",
                            disp.notes
                        ).filter { it.isNotBlank() }
                    )
                }
            }

            application.installationSchedule?.let { sched ->
                item {
                    InfoDetailCard(
                        icon = Icons.Filled.Schedule,
                        title = "Installation Schedule (${sched.status})",
                        lines = listOf(
                            "Date: ${sched.scheduledDate} · Team Lead: ${sched.teamLead}",
                            "Contact: ${sched.contactPhone}",
                            sched.notes
                        ).filter { it.isNotBlank() }
                    )
                }
            }

            // Complete Status History Timeline
            item {
                BipsaSectionHeader(title = "Complete Status History", icon = Icons.Filled.Description)
            }

            val history = application.statusHistory.reversed()
            itemsIndexed(history) { idx, entry ->
                val entryStatus = ApplicationStatus.fromRaw(entry.status)
                val dotColor = when (entryStatus) {
                    ApplicationStatus.PENDING -> ext.pending
                    ApplicationStatus.UNDER_REVIEW -> ext.underReview
                    ApplicationStatus.APPROVED -> ext.approved
                    ApplicationStatus.REJECTED -> ext.rejected
                    ApplicationStatus.REUPLOAD_REQUIRED -> ext.reupload
                    ApplicationStatus.COMPLETED -> ext.completed
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        if (idx < history.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(54.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                            )
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f).padding(bottom = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ApplicationStatusBadge(entryStatus)
                                Text(formatMillis(entry.timestampMillis), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (entry.note.isNotBlank()) {
                                Text(entry.note, style = MaterialTheme.typography.bodySmall)
                            }
                            if (entry.updatedBy.isNotBlank()) {
                                Text("By: ${entry.updatedBy}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            item { BipsaIdentityFooterCard() }
        }
    }
}

@Composable
private fun InfoDetailCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    lines: List<String>
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            lines.forEach { line ->
                Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun SolarInstallationTrackingScreen(
    application: SolarApplication?,
    documentsState: UiState<List<ApplicationDocument>>,
    onSelectApplication: (String) -> Unit,
    onBack: () -> Unit
) {
    val ext = BipsaTheme.extended

    LaunchedEffect(application?.id) {
        application?.id?.let { onSelectApplication(it) }
    }

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = "Solar Installation Tracking",
                subtitle = application?.applicationCode ?: BrandIdentity.COMPANY_NAME,
                onBack = onBack
            )
        }
    ) { padding ->
        if (application == null) {
            Box(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
                BipsaEmptyStateCard(
                    title = "No Application Selected",
                    description = "Choose an application to view live installation milestones and DISCOM status."
                )
            }
            return@Scaffold
        }

        val steps = application.installationSteps.ifEmpty { BipsaCatalog.defaultInstallationSteps() }
        val completedCount = steps.count { StepProgressState.fromRaw(it.state) == StepProgressState.COMPLETED }
        val workDocs = ((documentsState as? UiState.Success)?.data.orEmpty()).filter {
            it.parsedDocType == DocumentType.WORK_PHOTO || it.parsedDocType == DocumentType.SITE_REPORT
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Illustrated Banner
            item {
                Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Box(modifier = Modifier.fillMaxWidth().height(132.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_solar_installation_1796830118626),
                                contentDescription = stringResource(R.string.cd_installation_illustration),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Surface(
                                color = ext.deepForest.copy(alpha = 0.88f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                            ) {
                                Text(
                                    text = "$completedCount of ${steps.size} Steps Completed",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ext.solarYellow,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(application.applicationCode, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                                ApplicationStatusBadge(application.parsedStatus)
                            }
                            if (application.officialRefNumber.isNotBlank()) {
                                Text(
                                    text = "Official DISCOM / Portal Ref: ${application.officialRefNumber}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ext.underReview
                                )
                            }
                        }
                    }
                }
            }

            // Legend Distinguishing Internal Company Progress vs Official DISCOM Approval
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = ext.approvedContainer.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, ext.approved.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Business, contentDescription = null, tint = ext.approved, modifier = Modifier.size(16.dp))
                            Text(
                                "BIPSA SOLAR Internal",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.approved,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = ext.underReviewContainer.copy(alpha = 0.8f),
                        border = BorderStroke(1.dp, ext.underReview.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = ext.underReview, modifier = Modifier.size(16.dp))
                            Text(
                                "Official DISCOM / Portal",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.underReview,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Connected Step-by-Step Timeline Nodes
            itemsIndexed(steps) { index, step ->
                val state = StepProgressState.fromRaw(step.state)
                val category = StepCategory.fromRaw(step.category)
                val isOfficial = category == StepCategory.OFFICIAL_DISCOM

                val nodeBg = when (state) {
                    StepProgressState.COMPLETED -> if (isOfficial) ext.underReview else ext.solarGreen
                    StepProgressState.CURRENT -> ext.solarYellow
                    StepProgressState.UPCOMING -> MaterialTheme.colorScheme.outlineVariant
                }
                val cardBorderColor = when {
                    state == StepProgressState.CURRENT -> ext.solarYellow
                    isOfficial -> ext.underReview.copy(alpha = 0.45f)
                    state == StepProgressState.COMPLETED -> ext.solarGreen.copy(alpha = 0.35f)
                    else -> MaterialTheme.colorScheme.outlineVariant
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Timeline Connector Column
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(nodeBg),
                            contentAlignment = Alignment.Center
                        ) {
                            when (state) {
                                StepProgressState.COMPLETED -> Icon(
                                    Icons.Filled.Check,
                                    contentDescription = "Completed",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                StepProgressState.CURRENT -> Text(
                                    "${index + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF2B1C00),
                                    fontWeight = FontWeight.Bold
                                )
                                StepProgressState.UPCOMING -> Text(
                                    "${index + 1}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (index < steps.lastIndex) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(92.dp)
                                    .background(
                                        if (state == StepProgressState.COMPLETED) ext.solarGreen.copy(alpha = 0.6f)
                                        else MaterialTheme.colorScheme.outlineVariant
                                    )
                            )
                        }
                    }

                    // Step Detail Card
                    Card(
                        modifier = Modifier.weight(1f).padding(bottom = 10.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isOfficial) ext.underReviewContainer.copy(alpha = 0.25f)
                            else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(if (state == StepProgressState.CURRENT) 1.8.dp else 1.dp, cardBorderColor)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = if (isOfficial) ext.underReviewContainer else ext.approvedContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = if (isOfficial) "OFFICIAL DISCOM / EXTERNAL" else "BIPSA SOLAR INTERNAL",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isOfficial) ext.underReview else ext.approved,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = step.dateLabel.ifBlank { state.displayLabel },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Text(
                                text = step.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "State: ${state.displayLabel}",
                                style = MaterialTheme.typography.labelMedium,
                                color = when (state) {
                                    StepProgressState.COMPLETED -> ext.solarGreen
                                    StepProgressState.CURRENT -> ext.pending
                                    StepProgressState.UPCOMING -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )

                            if (step.remarks.isNotBlank()) {
                                Text(
                                    text = step.remarks,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (step.officialRef.isNotBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "Ref No.: ${step.officialRef}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.underReview,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Work Photos & Reports Gallery (Uploaded by Engineering Team)
            item {
                BipsaSectionHeader(title = "Work Photos & Site Reports", icon = Icons.Filled.PhotoLibrary)
            }

            if (workDocs.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Work photos and site reports uploaded by BIPSA SOLAR engineers during inspection and installation will appear here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            } else {
                items(workDocs, key = { it.id }) { photoDoc ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Base64ThumbnailPreview(
                                base64 = photoDoc.thumbnailBase64,
                                contentDescription = photoDoc.fileName,
                                modifier = Modifier.size(64.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(photoDoc.parsedDocType.displayLabel, style = MaterialTheme.typography.labelSmall, color = ext.solarGreen)
                                Text(photoDoc.fileName, style = MaterialTheme.typography.titleSmall)
                                if (photoDoc.reviewerRemarks.isNotBlank()) {
                                    Text(photoDoc.reviewerRemarks, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            item { BipsaIdentityFooterCard() }
        }
    }
}
