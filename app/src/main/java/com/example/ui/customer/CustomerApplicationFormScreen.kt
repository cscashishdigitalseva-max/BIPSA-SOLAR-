package com.bipsasolar.customer.ui.customer

import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.bipsasolar.customer.R
import com.bipsasolar.customer.data.DocumentPackageGenerator
import com.bipsasolar.customer.data.StagedDocumentUpload
import com.bipsasolar.customer.data.SyncIdempotency
import com.bipsasolar.customer.model.BrandIdentity
import com.bipsasolar.customer.model.DocumentType
import com.bipsasolar.customer.model.SystemType
import com.bipsasolar.customer.model.UserProfile
import com.bipsasolar.customer.ui.components.Base64ThumbnailPreview
import com.bipsasolar.customer.ui.components.BipsaBrandGradientBanner
import com.bipsasolar.customer.ui.components.BipsaTopBar
import com.bipsasolar.customer.ui.components.SignaturePadCard
import com.bipsasolar.customer.ui.components.rememberDocumentUploadController
import com.bipsasolar.customer.ui.theme.BipsaTheme
import com.bipsasolar.customer.viewmodel.ApplicationPrefill

@Composable
fun CustomerApplicationFormScreen(
    profile: UserProfile?,
    prefill: ApplicationPrefill,
    isBusy: Boolean,
    onBack: () -> Unit,
    onSubmit: (
        applicantName: String,
        fatherOrSpouseName: String,
        phone: String,
        email: String,
        addressLine: String,
        villageOrCity: String,
        district: String,
        state: String,
        pincode: String,
        consumerNumber: String,
        sanctionedLoadKw: Double,
        proposedCapacityKw: Double,
        systemType: SystemType,
        roofType: String,
        signatureName: String,
        signatureSigned: Boolean,
        stagedDocuments: List<StagedDocumentUpload>,
        clientSubmissionId: String
    ) -> Unit
) {
    val ext = BipsaTheme.extended

    val clientSubmissionId = rememberSaveable(profile?.userId) {
        SyncIdempotency.generateClientSubmissionId(profile?.userId ?: "usr")
    }

    val sectionTitles = listOf("Personal", "Address", "Contact", "Documents", "Signature")
    var currentStep by remember { mutableIntStateOf(0) }

    // Section 1: Personal & Solar Details
    var applicantName by remember(profile) { mutableStateOf(profile?.fullName.orEmpty()) }
    var fatherOrSpouseName by remember { mutableStateOf("") }
    var consumerNumber by remember(profile) { mutableStateOf(profile?.consumerNumber.orEmpty()) }
    var sanctionedLoadText by remember { mutableStateOf("2.0") }
    var proposedCapacityText by remember(prefill) { mutableStateOf(prefill.proposedCapacityKw.toString()) }
    var systemType by remember(prefill) { mutableStateOf(prefill.systemType) }
    var roofType by remember { mutableStateOf("RCC Concrete Roof") }

    // Section 2: Address
    var addressLine by remember(profile) { mutableStateOf(profile?.address.orEmpty()) }
    var villageOrCity by remember { mutableStateOf("") }
    var district by remember(profile) { mutableStateOf(profile?.district.orEmpty()) }
    var state by remember(profile) { mutableStateOf(profile?.state?.ifBlank { "Odisha" } ?: "Odisha") }
    var pincode by remember(profile) { mutableStateOf(profile?.pincode.orEmpty()) }

    // Section 3: Contact
    var phone by remember(profile) { mutableStateOf(profile?.phone.orEmpty()) }
    var email by remember(profile) { mutableStateOf(profile?.email.orEmpty()) }

    // Section 4 & 5: Documents + Signature
    val stagedDocs = remember { mutableStateMapOf<DocumentType, StagedDocumentUpload>() }
    var signatureName by remember(profile) { mutableStateOf(profile?.fullName.orEmpty()) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val uploadController = rememberDocumentUploadController(
        onDocumentReady = { docType, info ->
            stagedDocs[docType] = StagedDocumentUpload(
                docType = docType,
                fileName = info.fileName,
                mimeType = info.mimeType,
                sizeBytes = info.sizeBytes,
                thumbnailBase64 = info.thumbnailBase64
            )
            validationError = null
        },
        onError = { message ->
            validationError = message
        }
    )

    // Real Form Completion Progress (0f..1f)
    val completedChecks = listOf(
        applicantName.trim().length >= 2,
        addressLine.trim().length >= 3 && district.trim().length >= 2 && pincode.trim().length >= 4,
        phone.trim().length >= 7,
        stagedDocs.containsKey(DocumentType.AADHAAR),
        stagedDocs.containsKey(DocumentType.PAN),
        stagedDocs.containsKey(DocumentType.ELECTRICITY_BILL),
        stagedDocs.containsKey(DocumentType.BANK_PASSBOOK),
        stagedDocs.containsKey(DocumentType.SIGNATURE) || signatureName.trim().length >= 2
    )
    val completionFraction = completedChecks.count { it }.toFloat() / completedChecks.size.toFloat()

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = "Solar Application Form",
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
            item {
                BipsaBrandGradientBanner(
                    badgeText = if (prefill.label.isNotBlank()) prefill.label.uppercase() else "NEW SOLAR APPLICATION",
                    showRegistration = true
                )
            }

            // Completion Progress Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Form Completion Progress", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${(completionFraction * 100).toInt()}%",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { completionFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = ext.solarGreen,
                            trackColor = MaterialTheme.colorScheme.outlineVariant
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(sectionTitles.indices.toList()) { idx ->
                                FilterChip(
                                    selected = currentStep == idx,
                                    onClick = { currentStep = idx },
                                    label = { Text("${idx + 1}. ${sectionTitles[idx]}") },
                                    modifier = Modifier.testTag("form_step_chip_$idx")
                                )
                            }
                        }
                    }
                }
            }

            if (validationError != null) {
                item {
                    Surface(
                        color = ext.rejectedContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ext.rejected.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = ext.rejected)
                            Text(
                                text = validationError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.rejected
                            )
                        }
                    }
                }
            }

            // Active Section Body
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.animateContentSize()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (currentStep) {
                            0 -> {
                                SectionBannerRow(Icons.Filled.Person, "1. Personal & Solar System Details")
                                OutlinedTextField(
                                    value = applicantName,
                                    onValueChange = { applicantName = it; if (signatureName.isBlank()) signatureName = it },
                                    label = { Text("Full Name of Applicant *") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("form_applicant_name")
                                )
                                OutlinedTextField(
                                    value = fatherOrSpouseName,
                                    onValueChange = { fatherOrSpouseName = it },
                                    label = { Text("Father / Spouse Name") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = consumerNumber,
                                    onValueChange = { consumerNumber = it },
                                    label = { Text("Electricity Consumer Number (DISCOM)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("form_consumer_number")
                                )
                                Text("Solar System Type", style = MaterialTheme.typography.labelLarge)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(SystemType.entries) { st ->
                                        FilterChip(
                                            selected = systemType == st,
                                            onClick = { systemType = st },
                                            label = { Text(st.displayLabel) }
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = sanctionedLoadText,
                                        onValueChange = { sanctionedLoadText = it },
                                        label = { Text("Sanctioned (kW)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = proposedCapacityText,
                                        onValueChange = { proposedCapacityText = it },
                                        label = { Text("Proposed (kW)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                OutlinedTextField(
                                    value = roofType,
                                    onValueChange = { roofType = it },
                                    label = { Text("Roof / Installation Site Type") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            1 -> {
                                SectionBannerRow(Icons.Filled.LocationOn, "2. Site & Residential Address")
                                OutlinedTextField(
                                    value = addressLine,
                                    onValueChange = { addressLine = it },
                                    label = { Text("House / Plot / Street Address *") },
                                    minLines = 2,
                                    modifier = Modifier.fillMaxWidth().testTag("form_address_line")
                                )
                                OutlinedTextField(
                                    value = villageOrCity,
                                    onValueChange = { villageOrCity = it },
                                    label = { Text("Village / Town / City") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedTextField(
                                        value = district,
                                        onValueChange = { district = it },
                                        label = { Text("District *") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("form_district")
                                    )
                                    OutlinedTextField(
                                        value = pincode,
                                        onValueChange = { pincode = it.filter { ch -> ch.isDigit() }.take(6) },
                                        label = { Text("PIN Code *") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("form_pincode")
                                    )
                                }
                                OutlinedTextField(
                                    value = state,
                                    onValueChange = { state = it },
                                    label = { Text("State") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            2 -> {
                                SectionBannerRow(Icons.Filled.ContactPhone, "3. Contact Information")
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = { phone = it.take(15) },
                                    label = { Text("Mobile Number *") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("form_phone")
                                )
                                OutlinedTextField(
                                    value = email,
                                    onValueChange = { email = it },
                                    label = { Text("Email Address") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            3 -> {
                                SectionBannerRow(Icons.Filled.Badge, "4. KYC & Utility Documents")
                                Text(
                                    text = "Tap Upload on any document to take a photo with Camera (preview, crop & rotate), pick a JPG/PNG from Gallery, or select a PDF (max 10 MB). Upload both Front & Back for Aadhaar photos.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                DocumentType.customerFormKycDocs.forEach { docType ->
                                    val uploaded = stagedDocs[docType]
                                    DocumentUploadCard(
                                        docType = docType,
                                        fileName = uploaded?.fileName,
                                        mimeType = uploaded?.mimeType.orEmpty(),
                                        sizeBytes = uploaded?.sizeBytes ?: 0L,
                                        thumbnailBase64 = uploaded?.thumbnailBase64.orEmpty(),
                                        isProcessing = uploadController.processingDocType == docType,
                                        onPickFile = {
                                            uploadController.openUploadOptions(docType)
                                        },
                                        onRemoveFile = {
                                            stagedDocs.remove(docType)
                                        }
                                    )
                                }
                            }

                            4 -> {
                                SectionBannerRow(Icons.Filled.Draw, "5. Applicant Signature & Declaration")
                                OutlinedTextField(
                                    value = signatureName,
                                    onValueChange = { signatureName = it },
                                    label = { Text("Signatory Full Name *") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("form_signature_name")
                                )
                                val stagedSig = stagedDocs[DocumentType.SIGNATURE]
                                SignaturePadCard(
                                    existingBase64 = stagedSig?.thumbnailBase64.orEmpty(),
                                    onSignatureCaptured = { bmp ->
                                        val encoded = DocumentPackageGenerator.encodeBitmapThumbnail(bmp, maxDim = 480, quality = 80)
                                        stagedDocs[DocumentType.SIGNATURE] = StagedDocumentUpload(
                                            docType = DocumentType.SIGNATURE,
                                            fileName = "applicant_signature.jpg",
                                            mimeType = "image/jpeg",
                                            sizeBytes = (encoded.length * 3L) / 4L,
                                            thumbnailBase64 = encoded
                                        )
                                        validationError = null
                                    }
                                )
                                DocumentUploadCard(
                                    docType = DocumentType.SIGNATURE,
                                    fileName = stagedSig?.fileName,
                                    mimeType = stagedSig?.mimeType.orEmpty(),
                                    sizeBytes = stagedSig?.sizeBytes ?: 0L,
                                    thumbnailBase64 = stagedSig?.thumbnailBase64.orEmpty(),
                                    isProcessing = uploadController.processingDocType == DocumentType.SIGNATURE,
                                    onPickFile = {
                                        uploadController.openUploadOptions(DocumentType.SIGNATURE)
                                    },
                                    onRemoveFile = {
                                        stagedDocs.remove(DocumentType.SIGNATURE)
                                    }
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Text(
                                        text = "Declaration: I hereby submit this solar application to ${BrandIdentity.COMPANY_NAME} (${BrandIdentity.REGISTERED_BUSINESS_NAME}, Reg: ${BrandIdentity.REGISTRATION_NUMBER}) and confirm that the provided details and uploaded documents are accurate.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Navigation & Submit Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (currentStep > 0) {
                        OutlinedButton(
                            onClick = { currentStep -= 1 },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Previous")
                        }
                    }
                    if (currentStep < sectionTitles.lastIndex) {
                        Button(
                            onClick = { currentStep += 1 },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("form_next_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Next: ${sectionTitles[currentStep + 1]}")
                        }
                    } else {
                        Button(
                            onClick = {
                                when {
                                    applicantName.trim().length < 2 -> {
                                        validationError = "Please enter the applicant's full name in Section 1."
                                        currentStep = 0
                                    }
                                    addressLine.trim().length < 3 || district.trim().length < 2 || pincode.trim().length < 4 -> {
                                        validationError = "Please complete Address, District, and PIN Code in Section 2."
                                        currentStep = 1
                                    }
                                    phone.trim().length < 7 -> {
                                        validationError = "Please enter a valid phone number in Section 3."
                                        currentStep = 2
                                    }
                                    else -> {
                                        validationError = null
                                        onSubmit(
                                            applicantName,
                                            fatherOrSpouseName,
                                            phone,
                                            email,
                                            addressLine,
                                            villageOrCity,
                                            district,
                                            state,
                                            pincode,
                                            consumerNumber,
                                            sanctionedLoadText.toDoubleOrNull() ?: 2.0,
                                            proposedCapacityText.toDoubleOrNull() ?: 3.0,
                                            systemType,
                                            roofType,
                                            signatureName.ifBlank { applicantName },
                                            stagedDocs.containsKey(DocumentType.SIGNATURE) || signatureName.isNotBlank(),
                                            stagedDocs.values.toList(),
                                            clientSubmissionId
                                        )
                                    }
                                }
                            },
                            enabled = !isBusy,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("form_submit_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Submit Application")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionBannerRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        }
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DocumentUploadCard(
    docType: DocumentType,
    fileName: String?,
    mimeType: String,
    sizeBytes: Long,
    thumbnailBase64: String,
    isProcessing: Boolean,
    onPickFile: () -> Unit,
    onRemoveFile: () -> Unit
) {
    val ext = BipsaTheme.extended
    val isUploaded = !fileName.isNullOrBlank()
    val isPdf = mimeType.equals("application/pdf", ignoreCase = true) ||
        fileName.orEmpty().endsWith(".pdf", ignoreCase = true)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isUploaded) ext.approvedContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            1.dp,
            if (isUploaded) ext.approved.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isUploaded && thumbnailBase64.isNotBlank()) {
                    Base64ThumbnailPreview(
                        base64 = thumbnailBase64,
                        contentDescription = docType.displayLabel,
                        modifier = Modifier.size(52.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    isUploaded && isPdf -> ext.skyBlue.copy(alpha = 0.16f)
                                    isUploaded -> ext.approved.copy(alpha = 0.16f)
                                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                isUploaded && isPdf -> Icons.Filled.PictureAsPdf
                                isUploaded -> Icons.Filled.CheckCircle
                                else -> Icons.Filled.UploadFile
                            },
                            contentDescription = if (isPdf) stringResource(R.string.cd_pdf_document) else null,
                            tint = when {
                                isUploaded && isPdf -> ext.skyBlue
                                isUploaded -> ext.approved
                                else -> MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (docType.requiredForCustomer) docType.displayLabel else "${docType.displayLabel} (Optional)",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = if (isUploaded) {
                            "$fileName · ${DocumentPackageGenerator.formatFileSize(sizeBytes)}"
                        } else {
                            docType.helperHint
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (isUploaded && !isProcessing) {
                    IconButton(
                        onClick = onRemoveFile,
                        modifier = Modifier.testTag("remove_doc_${docType.name.lowercase()}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_remove_document),
                            tint = ext.rejected
                        )
                    }
                }

                OutlinedButton(
                    onClick = onPickFile,
                    enabled = !isProcessing,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("upload_card_${docType.name.lowercase()}")
                ) {
                    Text(if (isUploaded) "Replace" else "Upload", style = MaterialTheme.typography.labelMedium)
                }
            }

            if (isProcessing) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(50)),
                    color = ext.solarGreen
                )
            }
        }
    }
}
