package com.bipsasolar.customer.ui.developer

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.bipsasolar.customer.data.DocumentPackageGenerator
import com.bipsasolar.customer.model.ApplicationDocument
import com.bipsasolar.customer.model.BipsaCatalog
import com.bipsasolar.customer.model.BrandIdentity
import com.bipsasolar.customer.model.DocumentType
import com.bipsasolar.customer.model.InstallationScheduleData
import com.bipsasolar.customer.model.InstallationStep
import com.bipsasolar.customer.model.MaterialDispatchData
import com.bipsasolar.customer.model.QuotationData
import com.bipsasolar.customer.model.SiteInspectionData
import com.bipsasolar.customer.model.SolarApplication
import com.bipsasolar.customer.model.StepCategory
import com.bipsasolar.customer.model.StepProgressState
import com.bipsasolar.customer.ui.components.Base64ThumbnailPreview
import com.bipsasolar.customer.ui.components.BipsaEmptyStateCard
import com.bipsasolar.customer.ui.components.BipsaSectionHeader
import com.bipsasolar.customer.ui.components.BipsaTopBar
import com.bipsasolar.customer.ui.components.formatInr
import com.bipsasolar.customer.ui.theme.BipsaTheme
import com.bipsasolar.customer.viewmodel.UiState

@Composable
private fun AppSelectorRow(
    apps: List<SolarApplication>,
    selectedId: String?,
    onSelect: (String) -> Unit
) {
    if (apps.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Select Customer Application", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(apps, key = { it.id }) { a ->
                FilterChip(
                    selected = a.id == selectedId,
                    onClick = { onSelect(a.id) },
                    label = { Text("${a.applicationCode} · ${a.applicantName.substringBefore(" ")}") }
                )
            }
        }
    }
}

@Composable
fun DeveloperTrackingManagementScreen(
    applicationsState: UiState<List<SolarApplication>>,
    selectedAppId: String?,
    isBusy: Boolean,
    onSelectApplication: (String) -> Unit,
    onSaveSteps: (SolarApplication, List<InstallationStep>, String) -> Unit,
    onBack: () -> Unit
) {
    val ext = BipsaTheme.extended
    val apps = (applicationsState as? UiState.Success)?.data.orEmpty()
    val app = apps.firstOrNull { it.id == selectedAppId } ?: apps.firstOrNull()

    LaunchedEffect(app?.id) {
        if (app != null && app.id != selectedAppId) onSelectApplication(app.id)
    }

    val editableSteps = remember(app?.id, app?.installationSteps) {
        mutableStateListOf<InstallationStep>().apply {
            addAll(app?.installationSteps?.ifEmpty { BipsaCatalog.defaultInstallationSteps() } ?: BipsaCatalog.defaultInstallationSteps())
        }
    }
    var officialRef by remember(app?.id, app?.officialRefNumber) { mutableStateOf(app?.officialRefNumber.orEmpty()) }

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = "Solar Tracking Management",
                subtitle = app?.applicationCode ?: BrandIdentity.COMPANY_NAME,
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (app == null) {
                item { BipsaEmptyStateCard("No Applications", "Customer applications will appear here for milestone tracking.") }
                return@LazyColumn
            }

            item { AppSelectorRow(apps, app.id, onSelectApplication) }

            item {
                OutlinedTextField(
                    value = officialRef,
                    onValueChange = { officialRef = it },
                    label = { Text("Official DISCOM / Portal Ref Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            itemsIndexed(editableSteps) { idx, step ->
                val isOfficial = StepCategory.fromRaw(step.category) == StepCategory.OFFICIAL_DISCOM
                val curState = StepProgressState.fromRaw(step.state)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isOfficial) ext.underReviewContainer.copy(alpha = 0.28f) else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, if (isOfficial) ext.underReview.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${idx + 1}. ${step.title}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isOfficial) "Official DISCOM / External Step" else "BIPSA SOLAR Internal Step",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isOfficial) ext.underReview else ext.solarGreen
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StepProgressState.entries.forEach { st ->
                                FilterChip(
                                    selected = curState == st,
                                    onClick = {
                                        editableSteps[idx] = step.copy(
                                            state = st.name,
                                            dateLabel = if (st == StepProgressState.COMPLETED) "Completed" else if (st == StepProgressState.CURRENT) "Active Now" else "Upcoming"
                                        )
                                    },
                                    label = { Text(st.displayLabel, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = step.remarks,
                            onValueChange = { editableSteps[idx] = step.copy(remarks = it) },
                            label = { Text("Step Remarks") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (isOfficial) {
                            OutlinedTextField(
                                value = step.officialRef,
                                onValueChange = { editableSteps[idx] = step.copy(officialRef = it) },
                                label = { Text("DISCOM / Portal Reference No.") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = { onSaveSteps(app, editableSteps.toList(), officialRef) },
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("dev_save_tracking_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Save Tracking & Notify Customer")
                }
            }
        }
    }
}

@Composable
fun DeveloperSiteInspectionScreen(
    applicationsState: UiState<List<SolarApplication>>,
    selectedAppId: String?,
    isBusy: Boolean,
    onSelectApplication: (String) -> Unit,
    onSaveInspection: (SolarApplication, SiteInspectionData) -> Unit,
    onBack: () -> Unit
) {
    val apps = (applicationsState as? UiState.Success)?.data.orEmpty()
    val app = apps.firstOrNull { it.id == selectedAppId } ?: apps.firstOrNull()
    LaunchedEffect(app?.id) { if (app != null && app.id != selectedAppId) onSelectApplication(app.id) }

    val existing = app?.siteInspection
    var scheduledDate by remember(app?.id, existing) { mutableStateOf(existing?.scheduledDate.orEmpty()) }
    var inspectorName by remember(app?.id, existing) { mutableStateOf(existing?.inspectorName.orEmpty()) }
    var areaText by remember(app?.id, existing) { mutableStateOf((existing?.shadowFreeAreaSqFt ?: 350.0).toString()) }
    var roofCondition by remember(app?.id, existing) { mutableStateOf(existing?.roofCondition?.ifBlank { "RCC Flat Roof - Good" } ?: "RCC Flat Roof - Good") }
    var feasibility by remember(app?.id, existing) { mutableStateOf(existing?.feasibilityStatus?.ifBlank { "Feasible" } ?: "Feasible") }
    var notes by remember(app?.id, existing) { mutableStateOf(existing?.notes.orEmpty()) }

    Scaffold(
        topBar = { BipsaTopBar("Site Inspection", app?.applicationCode ?: BrandIdentity.COMPANY_NAME, onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (app == null) {
                item { BipsaEmptyStateCard("No Applications", "Select an application once submitted by a customer.") }
                return@LazyColumn
            }
            item { AppSelectorRow(apps, app.id, onSelectApplication) }
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BipsaSectionHeader("Technical Site Survey", Icons.Filled.Engineering)
                        OutlinedTextField(scheduledDate, { scheduledDate = it }, label = { Text("Inspection Date (e.g. 15 Dec 2026)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(inspectorName, { inspectorName = it }, label = { Text("Assigned Solar Engineer") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(areaText, { areaText = it }, label = { Text("Shadow-Free Area (sq.ft)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(roofCondition, { roofCondition = it }, label = { Text("Roof / Land Structure Condition") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Scheduled", "Feasible", "Needs Modification", "Not Feasible").forEach { st ->
                                FilterChip(selected = feasibility == st, onClick = { feasibility = st }, label = { Text(st, style = MaterialTheme.typography.labelSmall) })
                            }
                        }
                        OutlinedTextField(notes, { notes = it }, label = { Text("Engineer Survey Notes") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                onSaveInspection(
                                    app,
                                    SiteInspectionData(
                                        scheduledDate = scheduledDate,
                                        inspectorName = inspectorName,
                                        shadowFreeAreaSqFt = areaText.toDoubleOrNull() ?: 0.0,
                                        roofCondition = roofCondition,
                                        feasibilityStatus = feasibility,
                                        notes = notes
                                    )
                                )
                            },
                            enabled = !isBusy,
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("dev_save_inspection_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Save Inspection Report")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DeveloperQuotationScreen(
    applicationsState: UiState<List<SolarApplication>>,
    selectedAppId: String?,
    isBusy: Boolean,
    onSelectApplication: (String) -> Unit,
    onSaveQuotation: (SolarApplication, QuotationData) -> Unit,
    onBack: () -> Unit
) {
    val apps = (applicationsState as? UiState.Success)?.data.orEmpty()
    val app = apps.firstOrNull { it.id == selectedAppId } ?: apps.firstOrNull()
    LaunchedEffect(app?.id) { if (app != null && app.id != selectedAppId) onSelectApplication(app.id) }

    val existing = app?.quotation
    var capacityText by remember(app?.id, existing) { mutableStateOf((existing?.systemCapacityKw ?: app?.proposedCapacityKw ?: 3.0).toString()) }
    var totalCostText by remember(app?.id, existing) { mutableStateOf((existing?.totalCostInr ?: ((app?.proposedCapacityKw ?: 3.0) * 58000.0)).toInt().toString()) }
    var adjustmentText by remember(app?.id, existing) { mutableStateOf((existing?.subsidyEstimateInr ?: 0.0).toInt().toString()) }
    var validUntil by remember(app?.id, existing) { mutableStateOf(existing?.validUntil?.ifBlank { "30 Days from Issue" } ?: "30 Days from Issue") }
    var notes by remember(app?.id, existing) { mutableStateOf(existing?.notes.orEmpty()) }

    val totalVal = totalCostText.toDoubleOrNull() ?: 0.0
    val adjVal = adjustmentText.toDoubleOrNull() ?: 0.0
    val netVal = (totalVal - adjVal).coerceAtLeast(0.0)

    Scaffold(
        topBar = { BipsaTopBar("Quotation Management", app?.applicationCode ?: BrandIdentity.COMPANY_NAME, onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (app == null) {
                item { BipsaEmptyStateCard("No Applications", "Customer applications will appear here for issuing quotations.") }
                return@LazyColumn
            }
            item { AppSelectorRow(apps, app.id, onSelectApplication) }
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BipsaSectionHeader("Create / Update Quotation", Icons.Filled.RequestQuote)
                        OutlinedTextField(capacityText, { capacityText = it }, label = { Text("Quoted System Capacity (kW)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(totalCostText, { totalCostText = it }, label = { Text("Total Project Cost (INR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(adjustmentText, { adjustmentText = it }, label = { Text("Indicative Benefit / Discount (INR)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Calculated Net Payable", style = MaterialTheme.typography.labelSmall)
                                Text(formatInr(netVal), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Text("Customer Acceptance: ${if (existing?.accepted == true) "Accepted" else "Awaiting Customer"}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        OutlinedTextField(validUntil, { validUntil = it }, label = { Text("Valid Until") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(notes, { notes = it }, label = { Text("Bill of Materials & Terms") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                onSaveQuotation(
                                    app,
                                    QuotationData(
                                        systemCapacityKw = capacityText.toDoubleOrNull() ?: app.proposedCapacityKw,
                                        totalCostInr = totalVal,
                                        subsidyEstimateInr = adjVal,
                                        netPayableInr = netVal,
                                        validUntil = validUntil,
                                        notes = notes,
                                        accepted = existing?.accepted ?: false
                                    )
                                )
                            },
                            enabled = !isBusy,
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("dev_save_quotation_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Issue Quotation & Notify Customer")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DeveloperSchedulingDispatchScreen(
    applicationsState: UiState<List<SolarApplication>>,
    selectedAppId: String?,
    focusDispatch: Boolean,
    isBusy: Boolean,
    onSelectApplication: (String) -> Unit,
    onSaveSchedule: (SolarApplication, InstallationScheduleData) -> Unit,
    onSaveDispatch: (SolarApplication, MaterialDispatchData) -> Unit,
    onBack: () -> Unit
) {
    val apps = (applicationsState as? UiState.Success)?.data.orEmpty()
    val app = apps.firstOrNull { it.id == selectedAppId } ?: apps.firstOrNull()
    LaunchedEffect(app?.id) { if (app != null && app.id != selectedAppId) onSelectApplication(app.id) }

    var activeTab by remember(focusDispatch) { mutableStateOf(if (focusDispatch) 1 else 0) }

    val sched = app?.installationSchedule
    var schedDate by remember(app?.id, sched) { mutableStateOf(sched?.scheduledDate.orEmpty()) }
    var teamLead by remember(app?.id, sched) { mutableStateOf(sched?.teamLead.orEmpty()) }
    var contactPhone by remember(app?.id, sched) { mutableStateOf(sched?.contactPhone.orEmpty()) }
    var schedStatus by remember(app?.id, sched) { mutableStateOf(sched?.status?.ifBlank { "Scheduled" } ?: "Scheduled") }
    var schedNotes by remember(app?.id, sched) { mutableStateOf(sched?.notes.orEmpty()) }

    val disp = app?.materialDispatch
    var panelBrand by remember(app?.id, disp) { mutableStateOf(disp?.panelBrand.orEmpty()) }
    var inverterBrand by remember(app?.id, disp) { mutableStateOf(disp?.inverterBrand.orEmpty()) }
    var dispatchDate by remember(app?.id, disp) { mutableStateOf(disp?.dispatchDate.orEmpty()) }
    var trackingRef by remember(app?.id, disp) { mutableStateOf(disp?.trackingRef.orEmpty()) }
    var dispStatus by remember(app?.id, disp) { mutableStateOf(disp?.status?.ifBlank { "Dispatched" } ?: "Dispatched") }
    var dispNotes by remember(app?.id, disp) { mutableStateOf(disp?.notes.orEmpty()) }

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = if (activeTab == 0) "Installation Scheduling" else "Material Dispatch",
                subtitle = app?.applicationCode ?: BrandIdentity.COMPANY_NAME,
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (app == null) {
                item { BipsaEmptyStateCard("No Applications", "Customer applications will appear here for scheduling and dispatch.") }
                return@LazyColumn
            }
            item { AppSelectorRow(apps, app.id, onSelectApplication) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = activeTab == 0, onClick = { activeTab = 0 }, label = { Text("Installation Schedule") })
                    FilterChip(selected = activeTab == 1, onClick = { activeTab = 1 }, label = { Text("Material Dispatch") })
                }
            }

            if (activeTab == 0) {
                item {
                    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            BipsaSectionHeader("Installation Team Schedule", Icons.Filled.CalendarMonth)
                            OutlinedTextField(schedDate, { schedDate = it }, label = { Text("Installation Date") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(teamLead, { teamLead = it }, label = { Text("Technician Team Lead") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(contactPhone, { contactPhone = it }, label = { Text("Team Contact Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Scheduled", "In Progress", "Completed", "Rescheduled").forEach { st ->
                                    FilterChip(selected = schedStatus == st, onClick = { schedStatus = st }, label = { Text(st, style = MaterialTheme.typography.labelSmall) })
                                }
                            }
                            OutlinedTextField(schedNotes, { schedNotes = it }, label = { Text("Work Scope & Notes") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    onSaveSchedule(app, InstallationScheduleData(schedDate, teamLead, contactPhone, schedStatus, schedNotes))
                                },
                                enabled = !isBusy,
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("dev_save_schedule_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) { Text("Save Installation Schedule") }
                        }
                    }
                }
            } else {
                item {
                    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            BipsaSectionHeader("Solar Material Dispatch", Icons.Filled.LocalShipping)
                            OutlinedTextField(panelBrand, { panelBrand = it }, label = { Text("Solar Panel Make / Wattage") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(inverterBrand, { inverterBrand = it }, label = { Text("Inverter / Pump Controller Make") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(dispatchDate, { dispatchDate = it }, label = { Text("Dispatch Date") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(trackingRef, { trackingRef = it }, label = { Text("Vehicle / LR / Tracking Ref") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Preparing", "Dispatched", "Delivered").forEach { st ->
                                    FilterChip(selected = dispStatus == st, onClick = { dispStatus = st }, label = { Text(st, style = MaterialTheme.typography.labelSmall) })
                                }
                            }
                            OutlinedTextField(dispNotes, { dispNotes = it }, label = { Text("Dispatch Checklist Notes") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    onSaveDispatch(app, MaterialDispatchData(panelBrand, inverterBrand, dispatchDate, trackingRef, dispStatus, dispNotes))
                                },
                                enabled = !isBusy,
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("dev_save_dispatch_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) { Text("Save Material Dispatch") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DeveloperWorkPhotosScreen(
    applicationsState: UiState<List<SolarApplication>>,
    selectedAppId: String?,
    documentsState: UiState<List<ApplicationDocument>>,
    isBusy: Boolean,
    onSelectApplication: (String) -> Unit,
    onUploadWorkAsset: (SolarApplication, DocumentType, String, String, Long, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val apps = (applicationsState as? UiState.Success)?.data.orEmpty()
    val app = apps.firstOrNull { it.id == selectedAppId } ?: apps.firstOrNull()
    LaunchedEffect(app?.id) { if (app != null && app.id != selectedAppId) onSelectApplication(app.id) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val target = app ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            val info = DocumentPackageGenerator.readSelectedUri(context, uri, "work_photo.jpg")
            onUploadWorkAsset(target, DocumentType.WORK_PHOTO, info.fileName, info.mimeType, info.sizeBytes, info.thumbnailBase64)
        }
    }

    val reportPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val target = app ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            val info = DocumentPackageGenerator.readSelectedUri(context, uri, "site_report.pdf")
            onUploadWorkAsset(target, DocumentType.SITE_REPORT, info.fileName, info.mimeType, info.sizeBytes, info.thumbnailBase64)
        }
    }

    val workDocs = ((documentsState as? UiState.Success)?.data.orEmpty()).filter {
        it.parsedDocType == DocumentType.WORK_PHOTO || it.parsedDocType == DocumentType.SITE_REPORT
    }

    Scaffold(
        topBar = { BipsaTopBar("Work Photos & Site Reports", app?.applicationCode ?: BrandIdentity.COMPANY_NAME, onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (app == null) {
                item { BipsaEmptyStateCard("No Applications", "Select an application to attach installation photos or commissioning reports.") }
                return@LazyColumn
            }
            item { AppSelectorRow(apps, app.id, onSelectApplication) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        enabled = !isBusy,
                        modifier = Modifier.weight(1f).testTag("dev_upload_work_photo_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Work Photo")
                    }
                    OutlinedButton(
                        onClick = { reportPicker.launch(arrayOf("application/pdf", "image/*")) },
                        enabled = !isBusy,
                        modifier = Modifier.weight(1f).testTag("dev_upload_site_report_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Report")
                    }
                }
            }

            if (workDocs.isEmpty()) {
                item {
                    BipsaEmptyStateCard(
                        title = "No Work Photos or Reports",
                        description = "Upload on-site solar installation photos and technical reports for ${app.applicationCode}."
                    )
                }
            } else {
                items(workDocs, key = { it.id }) { doc ->
                    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Base64ThumbnailPreview(doc.thumbnailBase64, doc.fileName, Modifier.size(64.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(doc.parsedDocType.displayLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text(doc.fileName, style = MaterialTheme.typography.titleSmall)
                                Text("${(doc.sizeBytes / 1024).coerceAtLeast(1)} KB", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
