package com.bipsasolar.customer.ui.components

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.bipsasolar.customer.R
import com.bipsasolar.customer.data.DocumentCropPreset
import com.bipsasolar.customer.data.DocumentPackageGenerator
import com.bipsasolar.customer.data.DocumentReadResult
import com.bipsasolar.customer.data.DocumentValidationResult
import com.bipsasolar.customer.data.SelectedFileInfo
import com.bipsasolar.customer.model.DocumentType
import com.bipsasolar.customer.ui.theme.BipsaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private enum class ImageSourceOrigin {
    CAMERA,
    GALLERY
}

private data class PendingImageReview(
    val docType: DocumentType,
    val sourceOrigin: ImageSourceOrigin,
    val baseFileName: String,
    val originalBitmap: Bitmap
)

@Stable
class DocumentUploadController(
    private val onOpenSheet: (DocumentType) -> Unit,
    val processingDocType: DocumentType?
) {
    val isProcessing: Boolean get() = processingDocType != null

    fun openUploadOptions(docType: DocumentType) {
        onOpenSheet(docType)
    }
}

/**
 * Reusable Customer App document upload controller providing:
 * 1. Take Photo (Android Camera via FileProvider + on-demand CAMERA runtime permission)
 * 2. Choose from Gallery (zero-permission Android Photo Picker for JPG/PNG)
 * 3. Choose PDF (zero-permission Android Storage Access Framework for PDF)
 * Plus an interactive Preview, Retake, Crop & Rotate dialog before upload confirmation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun rememberDocumentUploadController(
    onDocumentReady: (DocumentType, SelectedFileInfo) -> Unit,
    onError: (String) -> Unit
): DocumentUploadController {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var sheetDocType by remember { mutableStateOf<DocumentType?>(null) }
    var activeTargetDocType by remember { mutableStateOf<DocumentType?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var processingDocType by remember { mutableStateOf<DocumentType?>(null) }
    var imageReview by remember { mutableStateOf<PendingImageReview?>(null) }
    var isSavingEditedImage by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { captured ->
        val docType = activeTargetDocType
        val file = pendingCameraFile
        val uri = pendingCameraUri
        pendingCameraFile = null
        pendingCameraUri = null

        if (!captured || docType == null || uri == null) {
            file?.delete()
            if (docType != null) {
                onError(context.getString(R.string.doc_camera_cancelled))
            }
            return@rememberLauncherForActivityResult
        }

        processingDocType = docType
        scope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                DocumentPackageGenerator.decodeSampledBitmap(context, uri, maxDimension = 1600)
            }
            file?.delete()
            processingDocType = null
            if (bitmap == null) {
                onError("Captured photo could not be loaded. Please try again.")
            } else {
                imageReview = PendingImageReview(
                    docType = docType,
                    sourceOrigin = ImageSourceOrigin.CAMERA,
                    baseFileName = "${docType.name.lowercase()}_camera.jpg",
                    originalBitmap = bitmap
                )
            }
        }
    }

    fun launchCameraFor(docType: DocumentType) {
        try {
            activeTargetDocType = docType
            val (file, uri) = DocumentPackageGenerator.createCameraCaptureUri(context, docType)
            pendingCameraFile = file
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } catch (_: ActivityNotFoundException) {
            pendingCameraFile?.delete()
            pendingCameraFile = null
            pendingCameraUri = null
            onError("No camera app was found on this device. Please choose from Gallery or PDF.")
        } catch (e: Exception) {
            pendingCameraFile?.delete()
            pendingCameraFile = null
            pendingCameraUri = null
            onError("Unable to open camera: ${e.localizedMessage ?: "unexpected error"}")
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val docType = activeTargetDocType
        if (granted && docType != null) {
            launchCameraFor(docType)
        } else {
            onError(context.getString(R.string.doc_camera_permission_denied))
        }
    }

    fun requestCameraAndLaunch(docType: DocumentType) {
        activeTargetDocType = docType
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            launchCameraFor(docType)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val docType = activeTargetDocType ?: return@rememberLauncherForActivityResult
        if (uri == null) return@rememberLauncherForActivityResult

        processingDocType = docType
        scope.launch {
            val loaded = withContext(Dispatchers.IO) {
                val resolver = context.contentResolver
                var name = "${docType.name.lowercase()}_gallery.jpg"
                var sizeBytes = -1L
                try {
                    resolver.query(uri, null, null, null, null)?.use { cursor ->
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (cursor.moveToFirst()) {
                            if (nameIdx >= 0) {
                                cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let { name = it }
                            }
                            if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                                sizeBytes = cursor.getLong(sizeIdx)
                            }
                        }
                    }
                } catch (_: Exception) {
                    // Use fallback metadata
                }

                val mime = resolver.getType(uri)
                val checkSize = if (sizeBytes > 0L) sizeBytes else 1L
                when (val validation = DocumentPackageGenerator.validateDocumentFile(
                    fileName = name,
                    reportedMime = mime,
                    sizeBytes = checkSize,
                    imageOnly = true
                )) {
                    is DocumentValidationResult.Invalid -> Result.failure<Pair<String, Bitmap>>(
                        IllegalArgumentException(validation.reason)
                    )
                    is DocumentValidationResult.Valid -> {
                        val bmp = DocumentPackageGenerator.decodeSampledBitmap(context, uri, maxDimension = 1600)
                        if (bmp == null) {
                            Result.failure(IllegalArgumentException("Unable to read selected image. Please choose a valid JPG or PNG file."))
                        } else {
                            Result.success(name to bmp)
                        }
                    }
                }
            }
            processingDocType = null
            loaded.fold(
                onSuccess = { (name, bmp) ->
                    imageReview = PendingImageReview(
                        docType = docType,
                        sourceOrigin = ImageSourceOrigin.GALLERY,
                        baseFileName = name,
                        originalBitmap = bmp
                    )
                },
                onFailure = { err ->
                    onError(err.message ?: "Unable to load selected photo.")
                }
            )
        }
    }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val docType = activeTargetDocType ?: return@rememberLauncherForActivityResult
        if (uri == null) return@rememberLauncherForActivityResult

        processingDocType = docType
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                DocumentPackageGenerator.readAndValidateSelectedUri(
                    context = context,
                    uri = uri,
                    docType = docType,
                    fallbackName = "${docType.name.lowercase()}.pdf",
                    pdfOnly = true
                )
            }
            processingDocType = null
            when (result) {
                is DocumentReadResult.Success -> onDocumentReady(docType, result.info)
                is DocumentReadResult.Error -> onError(result.message)
            }
        }
    }

    // Bottom sheet for choosing Camera, Gallery, or PDF
    val currentSheetDoc = sheetDocType
    if (currentSheetDoc != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { sheetDocType = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            modifier = Modifier.testTag("document_upload_bottom_sheet")
        ) {
            DocumentUploadBottomSheetContent(
                docType = currentSheetDoc,
                onTakePhoto = {
                    sheetDocType = null
                    requestCameraAndLaunch(currentSheetDoc)
                },
                onChooseGallery = {
                    sheetDocType = null
                    activeTargetDocType = currentSheetDoc
                    galleryLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onChoosePdf = {
                    sheetDocType = null
                    activeTargetDocType = currentSheetDoc
                    pdfLauncher.launch(arrayOf("application/pdf"))
                },
                onDismiss = { sheetDocType = null }
            )
        }
    }

    // Preview, Retake, Crop & Rotate dialog for Camera & Gallery photos
    val activeReview = imageReview
    if (activeReview != null) {
        DocumentImageReviewDialog(
            review = activeReview,
            isSaving = isSavingEditedImage,
            onDismiss = {
                if (!isSavingEditedImage) {
                    imageReview = null
                }
            },
            onRetake = {
                if (!isSavingEditedImage) {
                    val target = activeReview.docType
                    val origin = activeReview.sourceOrigin
                    imageReview = null
                    when (origin) {
                        ImageSourceOrigin.CAMERA -> requestCameraAndLaunch(target)
                        ImageSourceOrigin.GALLERY -> {
                            activeTargetDocType = target
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    }
                }
            },
            onConfirm = { editedBitmap ->
                isSavingEditedImage = true
                processingDocType = activeReview.docType
                scope.launch {
                    val saved = withContext(Dispatchers.IO) {
                        DocumentPackageGenerator.saveEditedBitmapToPrivateStorage(
                            context = context,
                            bitmap = editedBitmap,
                            docType = activeReview.docType,
                            baseFileName = activeReview.baseFileName
                        )
                    }
                    isSavingEditedImage = false
                    processingDocType = null
                    imageReview = null
                    when (saved) {
                        is DocumentReadResult.Success -> onDocumentReady(activeReview.docType, saved.info)
                        is DocumentReadResult.Error -> onError(saved.message)
                    }
                }
            }
        )
    }

    return remember(processingDocType) {
        DocumentUploadController(
            onOpenSheet = { docType ->
                if (processingDocType == null) {
                    sheetDocType = docType
                }
            },
            processingDocType = processingDocType
        )
    }
}

@Composable
private fun DocumentUploadBottomSheetContent(
    docType: DocumentType,
    onTakePhoto: () -> Unit,
    onChooseGallery: () -> Unit,
    onChoosePdf: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = BipsaTheme.extended
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.doc_upload_sheet_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = docType.displayLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("upload_sheet_close")
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Close upload options")
            }
        }

        if (docType.supportsFrontBackHint) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ext.solarYellow.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (docType == DocumentType.AADHAAR || docType == DocumentType.AADHAAR_BACK) {
                            "Tip: Upload both Aadhaar Front and Back photos separately, or upload a single combined PDF."
                        } else {
                            "Tip: You can capture a clear document photo, select JPG/PNG from Gallery, or attach a multi-page PDF (max 10 MB)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        HorizontalDivider()

        UploadOptionRow(
            title = stringResource(R.string.doc_upload_option_camera),
            subtitle = stringResource(R.string.doc_upload_option_camera_desc),
            icon = Icons.Filled.CameraAlt,
            accentColor = ext.solarGreen,
            containerColor = ext.approvedContainer.copy(alpha = 0.45f),
            testTag = "upload_option_camera",
            onClick = onTakePhoto
        )

        UploadOptionRow(
            title = stringResource(R.string.doc_upload_option_gallery),
            subtitle = stringResource(R.string.doc_upload_option_gallery_desc),
            icon = Icons.Filled.PhotoLibrary,
            accentColor = MaterialTheme.colorScheme.primary,
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            testTag = "upload_option_gallery",
            onClick = onChooseGallery
        )

        UploadOptionRow(
            title = stringResource(R.string.doc_upload_option_pdf),
            subtitle = stringResource(R.string.doc_upload_option_pdf_desc),
            icon = Icons.Filled.PictureAsPdf,
            accentColor = ext.skyBlue,
            containerColor = ext.skyBlue.copy(alpha = 0.12f),
            testTag = "upload_option_pdf",
            onClick = onChoosePdf
        )
    }
}

@Composable
private fun UploadOptionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DocumentImageReviewDialog(
    review: PendingImageReview,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onRetake: () -> Unit,
    onConfirm: (Bitmap) -> Unit
) {
    val ext = BipsaTheme.extended
    var rotationDegrees by remember(review) { mutableIntStateOf(0) }
    var cropPreset by remember(review) {
        mutableStateOf(
            if (review.docType == DocumentType.AADHAAR ||
                review.docType == DocumentType.AADHAAR_BACK ||
                review.docType == DocumentType.PAN
            ) DocumentCropPreset.ORIGINAL else DocumentCropPreset.ORIGINAL
        )
    }
    var trimPercent by remember(review) { mutableFloatStateOf(0f) }

    val previewBitmap = remember(review.originalBitmap, rotationDegrees, cropPreset, trimPercent) {
        val rotated = DocumentPackageGenerator.rotateBitmap(review.originalBitmap, rotationDegrees.toFloat())
        DocumentPackageGenerator.cropBitmap(rotated, cropPreset, trimPercent)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("document_image_review_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.doc_review_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${review.docType.displayLabel} · ${previewBitmap.width}×${previewBitmap.height} px",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss, enabled = !isSaving) {
                        Icon(Icons.Filled.Close, contentDescription = "Close preview")
                    }
                }

                // Live Cropped & Rotated Image Preview Frame
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF0E1D1A)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = "Preview of ${review.docType.displayLabel}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    )
                    if (isSaving) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = ext.solarYellow)
                        }
                    }
                }

                // Rotate Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { rotationDegrees = (rotationDegrees - 90 + 360) % 360 },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("doc_review_rotate_left")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.RotateLeft, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.doc_review_rotate_left))
                    }
                    OutlinedButton(
                        onClick = { rotationDegrees = (rotationDegrees + 90) % 360 },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("doc_review_rotate_right")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.RotateRight, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.doc_review_rotate_right))
                    }
                }

                // Crop Presets & Edge Trim
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Crop,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text("Crop Frame", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(DocumentCropPreset.entries) { preset ->
                            FilterChip(
                                selected = cropPreset == preset,
                                onClick = { if (!isSaving) cropPreset = preset },
                                label = { Text(preset.label) },
                                modifier = Modifier.testTag("doc_crop_${preset.name.lowercase()}")
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Trim Edges",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${(trimPercent * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Slider(
                        value = trimPercent,
                        onValueChange = { if (!isSaving) trimPercent = it },
                        valueRange = 0f..0.18f,
                        enabled = !isSaving,
                        modifier = Modifier.testTag("doc_crop_trim_slider")
                    )
                }

                // Retake & Confirm Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onRetake,
                        enabled = !isSaving,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("doc_review_retake")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (review.sourceOrigin == ImageSourceOrigin.CAMERA) {
                                stringResource(R.string.doc_review_retake)
                            } else {
                                "Change Photo"
                            }
                        )
                    }
                    Button(
                        onClick = { onConfirm(previewBitmap) },
                        enabled = !isSaving,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ext.solarGreen),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("doc_review_confirm")
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.doc_review_confirm))
                    }
                }
            }
        }
    }
}
