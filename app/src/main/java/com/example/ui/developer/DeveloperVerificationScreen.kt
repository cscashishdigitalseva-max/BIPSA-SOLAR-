package com.bipsasolar.customer.ui.developer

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bipsasolar.customer.data.DocumentPackageGenerator
import com.bipsasolar.customer.model.ApplicationDocument
import com.bipsasolar.customer.model.ApplicationStatus
import com.bipsasolar.customer.model.BrandIdentity
import com.bipsasolar.customer.model.DocVerificationStatus
import com.bipsasolar.customer.model.SolarApplication
import com.bipsasolar.customer.ui.components.ApplicationStatusBadge
import com.bipsasolar.customer.ui.components.Base64ThumbnailPreview
import com.bipsasolar.customer.ui.components.BipsaEmptyStateCard
import com.bipsasolar.customer.ui.components.BipsaSectionHeader
import com.bipsasolar.customer.ui.components.BipsaTopBar
import com.bipsasolar.customer.ui.components.DocStatusBadge
import com.bipsasolar.customer.ui.theme.BipsaTheme
import com.bipsasolar.customer.viewmodel.UiState

@Composable
fun DeveloperVerificationWorkbenchScreen(
    applicationsState: UiState<List<SolarApplication>>,
    selectedAppId: String?,
    documentsState: UiState<List<ApplicationDocument>>,
    isBusy: Boolean,
    onSelectApplication: (String) -> Unit,
    onUpdateApplicationStatus: (SolarApplication, ApplicationStatus, String, String, String) -> Unit,
    onVerifyDocument: (SolarApplication, ApplicationDocument, DocVerificationStatus, String) -> Unit,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val ext = BipsaTheme.extended
    val apps = (applicationsState as? UiState.Success)?.data.orEmpty()
    val app = apps.firstOrNull { it.id == selectedAppId } ?: apps.firstOrNull()

    LaunchedEffect(app?.id) {
        if (app != null && app.id != selectedAppId) {
            onSelectApplication(app.id)
        }
    }

    var remarks by remember(app?.id, app?.developerRemarks) { mutableStateOf(app?.developerRemarks.orEmpty()) }
    var reuploadNote by remember(app?.id, app?.reuploadNote) { mutableStateOf(app?.reuploadNote.orEmpty()) }
    var officialRef by remember(app?.id, app?.officialRefNumber) { mutableStateOf(app?.officialRefNumber.orEmpty()) }
    var docRemarkDraft by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = "Document Verification & Review",
                subtitle = app?.applicationCode ?: BrandIdentity.COMPANY_NAME,
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (app == null) {
                item {
                    BipsaEmptyStateCard(
                        title = "No Applications Available",
                        description = "Once a customer submits an application, you can verify documents, add remarks, and approve or reject it here."
                    )
                }
                return@LazyColumn
            }

            if (apps.size > 1) {
                item {
                    Text("Switch Application", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(apps, key = { it.id }) { itemApp ->
                            FilterChip(
                                selected = itemApp.id == app.id,
                                onClick = { onSelectApplication(itemApp.id) },
                                label = { Text("${itemApp.applicationCode} · ${itemApp.applicantName.substringBefore(" ")}") }
                            )
                        }
                    }
                }
            }

            val docs = (documentsState as? UiState.Success)?.data.orEmpty()

            // Applicant Overview & PDF/ZIP Export
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.applicationCode, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                                Text(app.applicantName, style = MaterialTheme.typography.titleSmall)
                            }
                            ApplicationStatusBadge(app.parsedStatus)
                        }
                        Text(
                            "${app.parsedSystemType.displayLabel} · ${app.proposedCapacityKw} kW (Sanctioned: ${app.sanctionedLoadKw} kW)",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            "${app.addressLine}, ${app.villageOrCity}, ${app.district}, ${app.state} - ${app.pincode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Phone: ${app.phone} · Email: ${app.email.ifBlank { "-" }} · Consumer: ${app.consumerNumber.ifBlank { "-" }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    try {
                                        val pdf = DocumentPackageGenerator.generateApplicationPdf(context, app, docs)
                                        DocumentPackageGenerator.shareFile(context, pdf, "application/pdf", "Share Application PDF")
                                        onFeedback("Exported ${pdf.name}")
                                    } catch (e: Exception) {
                                        onFeedback("PDF error: ${e.localizedMessage}")
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Export PDF", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = {
                                    try {
                                        val zip = DocumentPackageGenerator.generateApplicationZip(context, app, docs)
                                        DocumentPackageGenerator.shareFile(context, zip, "application/zip", "Share Application ZIP")
                                        onFeedback("Exported ${zip.name}")
                                    } catch (e: Exception) {
                                        onFeedback("ZIP error: ${e.localizedMessage}")
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.FolderZip, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Export ZIP", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Approve / Reject / Re-upload / Customer Remarks Console
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BipsaSectionHeader(title = "Decision, Remarks & Status", icon = Icons.Filled.RateReview)
                        OutlinedTextField(
                            value = remarks,
                            onValueChange = { remarks = it },
                            label = { Text("Customer-Visible Remarks") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth().testTag("dev_remarks_input")
                        )
                        OutlinedTextField(
                            value = reuploadNote,
                            onValueChange = { reuploadNote = it },
                            label = { Text("Re-upload Request Instructions (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("dev_reupload_note_input")
                        )
                        OutlinedTextField(
                            value = officialRef,
                            onValueChange = { officialRef = it },
                            label = { Text("Official DISCOM / Portal Ref Number (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("dev_official_ref_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onUpdateApplicationStatus(app, ApplicationStatus.APPROVED, remarks.ifBlank { "Application approved by BIPSA SOLAR." }, reuploadNote, officialRef)
                                },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = ext.approved),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).testTag("dev_approve_button")
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Approve")
                            }
                            Button(
                                onClick = {
                                    onUpdateApplicationStatus(app, ApplicationStatus.REJECTED, remarks.ifBlank { "Application rejected after review." }, reuploadNote, officialRef)
                                },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = ext.rejected),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).testTag("dev_reject_button")
                            ) {
                                Icon(Icons.Filled.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reject")
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onUpdateApplicationStatus(
                                        app,
                                        ApplicationStatus.REUPLOAD_REQUIRED,
                                        remarks.ifBlank { "Document re-upload requested." },
                                        reuploadNote.ifBlank { "Please re-upload clear copies of the flagged documents." },
                                        officialRef
                                    )
                                },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = ext.reupload),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).testTag("dev_reupload_button")
                            ) {
                                Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Re-upload")
                            }
                            Button(
                                onClick = {
                                    onUpdateApplicationStatus(app, ApplicationStatus.UNDER_REVIEW, remarks.ifBlank { "Under technical & KYC verification." }, reuploadNote, officialRef)
                                },
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = ext.underReview),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Reviewing")
                            }
                        }
                        Button(
                            onClick = {
                                onUpdateApplicationStatus(app, ApplicationStatus.COMPLETED, remarks.ifBlank { "Solar project commissioned and handed over." }, reuploadNote, officialRef)
                            },
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = ext.completed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("dev_complete_button")
                        ) {
                            Icon(Icons.Filled.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Mark Project Completed")
                        }
                    }
                }
            }

            // Uploaded Documents Verification Section
            item {
                BipsaSectionHeader(title = "Uploaded Documents (${docs.size})", icon = Icons.Filled.FactCheck)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = docRemarkDraft,
                    onValueChange = { docRemarkDraft = it },
                    label = { Text("Document verification note (applied on action)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (docs.isEmpty()) {
                item {
                    BipsaEmptyStateCard(
                        title = "No Documents Uploaded Yet",
                        description = "Customer has not uploaded KYC files for this application yet."
                    )
                }
            } else {
                items(docs, key = { it.id }) { doc ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Base64ThumbnailPreview(
                                    base64 = doc.thumbnailBase64,
                                    contentDescription = doc.parsedDocType.displayLabel,
                                    modifier = Modifier.size(60.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(doc.parsedDocType.displayLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        DocStatusBadge(doc.parsedVerificationStatus)
                                    }
                                    Text("${doc.fileName} (${(doc.sizeBytes / 1024).coerceAtLeast(1)} KB)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (doc.reviewerRemarks.isNotBlank()) {
                                        Text("Note: ${doc.reviewerRemarks}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Button(
                                    onClick = { onVerifyDocument(app, doc, DocVerificationStatus.VERIFIED, docRemarkDraft.ifBlank { "Verified by BIPSA SOLAR" }) },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = ext.approved),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Verify", style = MaterialTheme.typography.labelSmall) }
                                Button(
                                    onClick = { onVerifyDocument(app, doc, DocVerificationStatus.REUPLOAD_REQUIRED, docRemarkDraft.ifBlank { "Please upload a clearer copy." }) },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = ext.reupload),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Re-upload", style = MaterialTheme.typography.labelSmall) }
                                Button(
                                    onClick = { onVerifyDocument(app, doc, DocVerificationStatus.REJECTED, docRemarkDraft.ifBlank { "Document mismatch / invalid." }) },
                                    enabled = !isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = ext.rejected),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Reject", style = MaterialTheme.typography.labelSmall) }
                            }
                        }
                    }
                }
            }
        }
    }
}
