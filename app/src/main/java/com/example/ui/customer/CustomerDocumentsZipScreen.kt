package com.bipsasolar.customer.ui.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bipsasolar.customer.data.DocumentPackageGenerator
import com.bipsasolar.customer.model.ApplicationDocument
import com.bipsasolar.customer.model.ApplicationStatus
import com.bipsasolar.customer.model.BrandIdentity
import com.bipsasolar.customer.model.DocVerificationStatus
import com.bipsasolar.customer.model.DocumentType
import com.bipsasolar.customer.model.SolarApplication
import com.bipsasolar.customer.ui.components.ApplicationStatusBadge
import com.bipsasolar.customer.ui.components.Base64ThumbnailPreview
import com.bipsasolar.customer.ui.components.BipsaEmptyStateCard
import com.bipsasolar.customer.ui.components.BipsaIdentityFooterCard
import com.bipsasolar.customer.ui.components.BipsaLoadingState
import com.bipsasolar.customer.ui.components.BipsaSectionHeader
import com.bipsasolar.customer.ui.components.BipsaTopBar
import com.bipsasolar.customer.ui.components.DocStatusBadge
import com.bipsasolar.customer.ui.components.SignaturePadCard
import com.bipsasolar.customer.ui.components.rememberDocumentUploadController
import com.bipsasolar.customer.ui.theme.BipsaTheme
import com.bipsasolar.customer.viewmodel.UiState

@Composable
fun CustomerDocumentsZipScreen(
    applicationsState: UiState<List<SolarApplication>>,
    selectedAppId: String?,
    documentsState: UiState<List<ApplicationDocument>>,
    isBusy: Boolean,
    onSelectApplication: (String) -> Unit,
    onUploadDocument: (String, DocumentType, String, String, Long, String) -> Unit,
    onResubmitReupload: (SolarApplication) -> Unit,
    onStartNewApplication: () -> Unit,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val ext = BipsaTheme.extended
    val apps = (applicationsState as? UiState.Success)?.data.orEmpty()
    val activeApp = apps.firstOrNull { it.id == selectedAppId } ?: apps.firstOrNull()

    LaunchedEffect(activeApp?.id) {
        if (activeApp != null && activeApp.id != selectedAppId) {
            onSelectApplication(activeApp.id)
        }
    }

    var showSignaturePad by remember { mutableStateOf(false) }

    val uploadController = rememberDocumentUploadController(
        onDocumentReady = { docType, info ->
            val app = activeApp ?: return@rememberDocumentUploadController
            onUploadDocument(
                app.id,
                docType,
                info.fileName,
                info.mimeType,
                info.sizeBytes,
                info.thumbnailBase64
            )
        },
        onError = { message ->
            onFeedback(message)
        }
    )

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = "Documents, PDF & ZIP",
                subtitle = BrandIdentity.REGISTRATION_NUMBER,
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
            if (applicationsState is UiState.Loading) {
                item { BipsaLoadingState("Loading your applications...") }
                return@LazyColumn
            }

            if (activeApp == null) {
                item {
                    BipsaEmptyStateCard(
                        title = "No Solar Applications Yet",
                        description = "Submit a solar application first to upload KYC documents, generate official BIPSA SOLAR PDFs, and share ZIP packages.",
                        icon = Icons.Filled.FolderZip,
                        actionLabel = "Create Application",
                        onAction = onStartNewApplication
                    )
                }
                item { BipsaIdentityFooterCard() }
                return@LazyColumn
            }

            // Application Switcher Chips
            if (apps.size > 1) {
                item {
                    Text("Select Application", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(apps, key = { it.id }) { app ->
                            FilterChip(
                                selected = app.id == activeApp.id,
                                onClick = { onSelectApplication(app.id) },
                                label = { Text("${app.applicationCode} (${app.proposedCapacityKw} kW)") }
                            )
                        }
                    }
                }
            }

            val docs = (documentsState as? UiState.Success)?.data.orEmpty()
            val requiredTypes = DocumentType.customerRequiredDocs
            val uploadedCount = requiredTypes.count { req -> docs.any { it.parsedDocType == req } }
            val progress = uploadedCount.toFloat() / requiredTypes.size.toFloat()

            // Summary & Progress Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                            Column {
                                Text(activeApp.applicationCode, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                                Text(activeApp.applicantName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            ApplicationStatusBadge(status = activeApp.parsedStatus)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("KYC & Signature Checklist", style = MaterialTheme.typography.labelLarge)
                            Text("$uploadedCount / ${requiredTypes.size} Uploaded", style = MaterialTheme.typography.labelLarge, color = ext.solarGreen)
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                            color = ext.solarGreen
                        )
                        if (isBusy) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }

            // Re-upload Required Banner
            if (activeApp.parsedStatus == ApplicationStatus.REUPLOAD_REQUIRED) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = ext.reuploadContainer),
                        border = BorderStroke(1.dp, ext.reupload)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = ext.reupload)
                                Text("Re-upload Requested by BIPSA SOLAR", style = MaterialTheme.typography.titleSmall, color = ext.reupload)
                            }
                            Text(
                                text = activeApp.reuploadNote.ifBlank { activeApp.developerRemarks.ifBlank { "Please replace the marked documents below and tap Resubmit." } },
                                style = MaterialTheme.typography.bodySmall
                            )
                            Button(
                                onClick = { onResubmitReupload(activeApp) },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("docs_resubmit_button")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Resubmit Application for Review")
                            }
                        }
                    }
                }
            }

            // Individual Document Upload Cards
            item {
                BipsaSectionHeader(title = "KYC, Signature & Supporting Documents", icon = Icons.Filled.UploadFile)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Tap Upload or Replace on any item to Take Photo with Camera (preview, crop & rotate), Choose from Gallery (JPG/PNG), or Choose PDF (max 10 MB).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(DocumentType.customerUploadDocs, key = { it.name }) { docType ->
                val existingDoc = docs.firstOrNull { it.parsedDocType == docType }
                val isPdf = existingDoc?.mimeType.equals("application/pdf", ignoreCase = true) ||
                    existingDoc?.fileName.orEmpty().endsWith(".pdf", ignoreCase = true)
                val isCardProcessing = uploadController.processingDocType == docType
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        when (existingDoc?.parsedVerificationStatus) {
                            DocVerificationStatus.VERIFIED -> ext.approved.copy(alpha = 0.5f)
                            DocVerificationStatus.REJECTED -> ext.rejected.copy(alpha = 0.6f)
                            DocVerificationStatus.REUPLOAD_REQUIRED -> ext.reupload.copy(alpha = 0.7f)
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (existingDoc != null && existingDoc.thumbnailBase64.isNotBlank()) {
                                Base64ThumbnailPreview(
                                    base64 = existingDoc.thumbnailBase64,
                                    contentDescription = docType.displayLabel,
                                    modifier = Modifier.size(56.dp)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (existingDoc != null && isPdf) ext.skyBlue.copy(alpha = 0.16f)
                                            else MaterialTheme.colorScheme.primaryContainer
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = when {
                                            existingDoc != null && isPdf -> Icons.Filled.PictureAsPdf
                                            existingDoc != null -> Icons.Filled.CheckCircle
                                            else -> Icons.Filled.Description
                                        },
                                        contentDescription = null,
                                        tint = if (existingDoc != null && isPdf) ext.skyBlue else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (docType.requiredForCustomer) docType.displayLabel else "${docType.displayLabel} (Optional)",
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (existingDoc != null) {
                                        DocStatusBadge(existingDoc.parsedVerificationStatus)
                                    }
                                }
                                Text(
                                    text = existingDoc?.let { "${it.fileName} · ${DocumentPackageGenerator.formatFileSize(it.sizeBytes)}" }
                                        ?: docType.helperHint,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (isCardProcessing) {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = ext.solarGreen
                            )
                        }

                        if (!existingDoc?.reviewerRemarks.isNullOrBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "Reviewer note: ${existingDoc!!.reviewerRemarks}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    uploadController.openUploadOptions(docType)
                                },
                                enabled = !isBusy && !uploadController.isProcessing,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("doc_center_upload_${docType.name.lowercase()}")
                            ) {
                                Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (existingDoc == null) "Upload Document" else "Replace")
                            }
                            if (docType == DocumentType.SIGNATURE) {
                                Button(
                                    onClick = { showSignaturePad = !showSignaturePad },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(if (showSignaturePad) "Hide Pad" else "Draw Signature")
                                }
                            }
                        }

                        if (docType == DocumentType.SIGNATURE && showSignaturePad) {
                            SignaturePadCard(
                                existingBase64 = existingDoc?.thumbnailBase64.orEmpty(),
                                onSignatureCaptured = { bmp ->
                                    val encoded = DocumentPackageGenerator.encodeBitmapThumbnail(bmp, maxDim = 480, quality = 80)
                                    onUploadDocument(
                                        activeApp.id,
                                        DocumentType.SIGNATURE,
                                        "applicant_signature.jpg",
                                        "image/jpeg",
                                        (encoded.length * 3L) / 4L,
                                        encoded
                                    )
                                    showSignaturePad = false
                                }
                            )
                        }
                    }
                }
            }

            // PDF & ZIP Creation and Sharing Card
            item {
                BipsaSectionHeader(title = "Branded PDF & ZIP Sharing", icon = Icons.Filled.FolderZip)
                Spacer(Modifier.height(8.dp))
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, ext.skyBlue.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Generate & Share Official BIPSA SOLAR Package",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Exports include ${BrandIdentity.COMPANY_NAME} (${BrandIdentity.REGISTRATION_NUMBER}) branding, applicant details, verification checklist, and attached documents.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    try {
                                        val pdf = DocumentPackageGenerator.generateApplicationPdf(context, activeApp, docs)
                                        DocumentPackageGenerator.shareFile(
                                            context,
                                            pdf,
                                            "application/pdf",
                                            "Share BIPSA SOLAR PDF Dossier"
                                        )
                                        onFeedback("PDF generated: ${pdf.name}")
                                    } catch (e: Exception) {
                                        onFeedback("PDF export failed: ${e.localizedMessage}")
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_share_pdf_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ext.solarGreen)
                            ) {
                                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("PDF Share")
                            }
                            Button(
                                onClick = {
                                    try {
                                        val zip = DocumentPackageGenerator.generateApplicationZip(context, activeApp, docs)
                                        DocumentPackageGenerator.shareFile(
                                            context,
                                            zip,
                                            "application/zip",
                                            "Share BIPSA SOLAR ZIP Package"
                                        )
                                        onFeedback("ZIP archive created: ${zip.name}")
                                    } catch (e: Exception) {
                                        onFeedback("ZIP export failed: ${e.localizedMessage}")
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_share_zip_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ext.skyBlue)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("ZIP Share")
                            }
                        }
                    }
                }
            }

            item { BipsaIdentityFooterCard() }
        }
    }
}
