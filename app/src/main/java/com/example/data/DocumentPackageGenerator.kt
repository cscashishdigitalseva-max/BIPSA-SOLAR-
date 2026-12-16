package com.bipsasolar.customer.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import androidx.core.content.FileProvider
import com.bipsasolar.customer.model.ApplicationDocument
import com.bipsasolar.customer.model.BrandIdentity
import com.bipsasolar.customer.model.DocumentType
import com.bipsasolar.customer.model.SolarApplication
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

import android.graphics.Matrix
import android.media.ExifInterface
import java.io.FileInputStream
import java.util.UUID
import kotlin.math.min
import kotlin.math.roundToInt

data class SelectedFileInfo(
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val thumbnailBase64: String,
    val localFilePath: String = ""
)

sealed interface DocumentValidationResult {
    data class Valid(val normalizedMimeType: String) : DocumentValidationResult
    data class Invalid(val reason: String) : DocumentValidationResult
}

sealed interface DocumentReadResult {
    data class Success(val info: SelectedFileInfo) : DocumentReadResult
    data class Error(val message: String) : DocumentReadResult
}

enum class DocumentCropPreset(val label: String, val aspectRatio: Float?) {
    ORIGINAL("Full", null),
    ID_CARD("ID Card", 1.586f),
    DOCUMENT_4_3("Document 4:3", 4f / 3f),
    SQUARE("Square 1:1", 1f)
}

object DocumentPackageGenerator {

    const val MAX_DOCUMENT_SIZE_BYTES: Long = 10L * 1024L * 1024L // 10 MB
    private val ALLOWED_IMAGE_MIME_TYPES = setOf("image/jpeg", "image/jpg", "image/png")
    private val ALLOWED_DOCUMENT_MIME_TYPES = ALLOWED_IMAGE_MIME_TYPES + "application/pdf"

    fun formatFileSize(sizeBytes: Long): String {
        if (sizeBytes <= 0L) return "0 KB"
        return if (sizeBytes >= 1024L * 1024L) {
            String.format(Locale.US, "%.2f MB", sizeBytes / (1024.0 * 1024.0))
        } else {
            "${(sizeBytes / 1024L).coerceAtLeast(1L)} KB"
        }
    }

    fun resolveDocumentMimeType(reportedMime: String?, fileName: String): String? {
        val cleaned = reportedMime?.trim()?.lowercase(Locale.US)
        val fromMime = when (cleaned) {
            "image/jpeg", "image/jpg" -> "image/jpeg"
            "image/png" -> "image/png"
            "application/pdf" -> "application/pdf"
            else -> null
        }
        if (fromMime != null) return fromMime

        val lowerName = fileName.trim().lowercase(Locale.US)
        return when {
            lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") -> "image/jpeg"
            lowerName.endsWith(".png") -> "image/png"
            lowerName.endsWith(".pdf") -> "application/pdf"
            else -> null
        }
    }

    fun validateDocumentFile(
        fileName: String,
        reportedMime: String?,
        sizeBytes: Long,
        pdfOnly: Boolean = false,
        imageOnly: Boolean = false
    ): DocumentValidationResult {
        val normalized = resolveDocumentMimeType(reportedMime, fileName)
            ?: return DocumentValidationResult.Invalid(
                "Unsupported file format. Please select a JPG, JPEG, PNG, or PDF file."
            )
        if (pdfOnly && normalized != "application/pdf") {
            return DocumentValidationResult.Invalid("Please select a valid PDF (.pdf) document.")
        }
        if (imageOnly && normalized !in ALLOWED_IMAGE_MIME_TYPES) {
            return DocumentValidationResult.Invalid("Please select a JPG, JPEG, or PNG image.")
        }
        if (normalized !in ALLOWED_DOCUMENT_MIME_TYPES) {
            return DocumentValidationResult.Invalid("Only JPG, JPEG, PNG, and PDF files are supported.")
        }
        if (sizeBytes <= 0L) {
            return DocumentValidationResult.Invalid("Selected file is empty or unreadable.")
        }
        if (sizeBytes > MAX_DOCUMENT_SIZE_BYTES) {
            return DocumentValidationResult.Invalid(
                "File is too large (${formatFileSize(sizeBytes)}). Maximum allowed size is 10 MB."
            )
        }
        return DocumentValidationResult.Valid(normalized)
    }

    fun createCameraCaptureUri(context: Context, docType: DocumentType): Pair<File, Uri> {
        val captureDir = File(context.cacheDir, "camera_captures").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val tempFile = File(captureDir, "bipsa_${docType.name.lowercase(Locale.US)}_${stamp}_${UUID.randomUUID().toString().take(6)}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
        return tempFile to uri
    }

    fun decodeSampledBitmap(context: Context, uri: Uri, maxDimension: Int = 1600): Bitmap? {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        } ?: return null
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sampleSize = 1
        while (bounds.outWidth / sampleSize > maxDimension || bounds.outHeight / sampleSize > maxDimension) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return null

        val exifRotation = try {
            resolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        } catch (_: Exception) {
            0f
        }

        return if (exifRotation != 0f) rotateBitmap(decoded, exifRotation) else decoded
    }

    fun rotateBitmap(source: Bitmap, degrees: Float): Bitmap {
        val normalized = ((degrees % 360f) + 360f) % 360f
        if (normalized == 0f) return source
        val matrix = Matrix().apply { postRotate(normalized) }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    fun cropBitmap(
        source: Bitmap,
        preset: DocumentCropPreset,
        trimPercent: Float = 0f
    ): Bitmap {
        val safeTrim = trimPercent.coerceIn(0f, 0.2f)
        val insetX = (source.width * safeTrim).roundToInt()
        val insetY = (source.height * safeTrim).roundToInt()
        val baseLeft = insetX.coerceIn(0, (source.width - 32).coerceAtLeast(0))
        val baseTop = insetY.coerceIn(0, (source.height - 32).coerceAtLeast(0))
        val baseW = (source.width - baseLeft * 2).coerceAtLeast(32).coerceAtMost(source.width)
        val baseH = (source.height - baseTop * 2).coerceAtLeast(32).coerceAtMost(source.height)

        val targetRatio = preset.aspectRatio?.let { ratio ->
            // Match portrait vs landscape orientation of source for Document / ID presets
            if (preset != DocumentCropPreset.SQUARE && baseH > baseW && ratio > 1f) 1f / ratio else ratio
        }

        val (cropX, cropY, cropW, cropH) = if (targetRatio == null) {
            intArrayOf(baseLeft, baseTop, baseW, baseH)
        } else {
            val currentRatio = baseW.toFloat() / baseH.toFloat()
            if (currentRatio > targetRatio) {
                val desiredW = (baseH * targetRatio).roundToInt().coerceIn(32, baseW)
                val offsetX = baseLeft + (baseW - desiredW) / 2
                intArrayOf(offsetX, baseTop, desiredW, baseH)
            } else {
                val desiredH = (baseW / targetRatio).roundToInt().coerceIn(32, baseH)
                val offsetY = baseTop + (baseH - desiredH) / 2
                intArrayOf(baseLeft, offsetY, baseW, desiredH)
            }
        }

        if (cropX == 0 && cropY == 0 && cropW == source.width && cropH == source.height) {
            return source
        }
        return Bitmap.createBitmap(source, cropX, cropY, cropW, cropH)
    }

    fun saveEditedBitmapToPrivateStorage(
        context: Context,
        bitmap: Bitmap,
        docType: DocumentType,
        baseFileName: String
    ): DocumentReadResult {
        return try {
            val docsDir = File(context.filesDir, "documents").apply { mkdirs() }
            val cleanBase = baseFileName
                .substringBeforeLast('.')
                .replace(Regex("[^A-Za-z0-9_\\-]"), "_")
                .ifBlank { docType.name.lowercase(Locale.US) }
                .take(48)
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val finalName = "${cleanBase}_${stamp}.jpg"
            val outFile = File(docsDir, finalName)

            val scale = min(1f, 1600f / maxOf(bitmap.width, bitmap.height).coerceAtLeast(1))
            val exportBitmap = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    bitmap,
                    (bitmap.width * scale).roundToInt().coerceAtLeast(1),
                    (bitmap.height * scale).roundToInt().coerceAtLeast(1),
                    true
                )
            } else {
                bitmap
            }

            FileOutputStream(outFile).use { fos ->
                exportBitmap.compress(Bitmap.CompressFormat.JPEG, 88, fos)
            }
            val sizeBytes = outFile.length()
            when (val check = validateDocumentFile(finalName, "image/jpeg", sizeBytes, imageOnly = true)) {
                is DocumentValidationResult.Invalid -> {
                    outFile.delete()
                    DocumentReadResult.Error(check.reason)
                }
                is DocumentValidationResult.Valid -> {
                    val thumb = encodeBitmapThumbnail(exportBitmap)
                    DocumentReadResult.Success(
                        SelectedFileInfo(
                            fileName = finalName,
                            mimeType = check.normalizedMimeType,
                            sizeBytes = sizeBytes,
                            thumbnailBase64 = thumb,
                            localFilePath = outFile.absolutePath
                        )
                    )
                }
            }
        } catch (e: Exception) {
            DocumentReadResult.Error("Unable to save image: ${e.localizedMessage ?: "unexpected error"}")
        }
    }

    fun readAndValidateSelectedUri(
        context: Context,
        uri: Uri,
        docType: DocumentType,
        fallbackName: String,
        pdfOnly: Boolean = false,
        imageOnly: Boolean = false
    ): DocumentReadResult {
        val resolver = context.contentResolver
        var displayName = fallbackName
        var reportedSize = -1L
        try {
            resolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIndex >= 0) {
                        cursor.getString(nameIndex)?.takeIf { it.isNotBlank() }?.let { displayName = it }
                    }
                    if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                        reportedSize = cursor.getLong(sizeIndex)
                    }
                }
            }
        } catch (_: Exception) {
            // Continue with fallback metadata
        }

        val reportedMime = resolver.getType(uri)
        val preCheckSize = if (reportedSize > 0L) reportedSize else 1L
        val preValidation = validateDocumentFile(
            fileName = displayName,
            reportedMime = reportedMime,
            sizeBytes = preCheckSize,
            pdfOnly = pdfOnly,
            imageOnly = imageOnly
        )
        if (preValidation is DocumentValidationResult.Invalid) {
            return DocumentReadResult.Error(preValidation.reason)
        }
        val normalizedMime = (preValidation as DocumentValidationResult.Valid).normalizedMimeType

        val docsDir = File(context.filesDir, "documents").apply { mkdirs() }
        val ext = when (normalizedMime) {
            "application/pdf" -> "pdf"
            "image/png" -> "png"
            else -> "jpg"
        }
        val safeBase = displayName
            .substringBeforeLast('.')
            .replace(Regex("[^A-Za-z0-9_\\-]"), "_")
            .ifBlank { docType.name.lowercase(Locale.US) }
            .take(48)
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val storedFile = File(docsDir, "${safeBase}_${stamp}.$ext")

        var totalBytes = 0L
        try {
            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(storedFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        totalBytes += read
                        if (totalBytes > MAX_DOCUMENT_SIZE_BYTES) {
                            output.flush()
                            storedFile.delete()
                            return DocumentReadResult.Error(
                                "File exceeds the 10 MB maximum limit. Please choose a smaller document."
                            )
                        }
                        output.write(buffer, 0, read)
                    }
                }
            } ?: return DocumentReadResult.Error("Unable to open the selected file.")
        } catch (e: Exception) {
            storedFile.delete()
            return DocumentReadResult.Error("Failed to read file: ${e.localizedMessage ?: "access error"}")
        }

        val finalCheck = validateDocumentFile(
            fileName = displayName,
            reportedMime = normalizedMime,
            sizeBytes = totalBytes,
            pdfOnly = pdfOnly,
            imageOnly = imageOnly
        )
        if (finalCheck is DocumentValidationResult.Invalid) {
            storedFile.delete()
            return DocumentReadResult.Error(finalCheck.reason)
        }

        if (normalizedMime == "application/pdf") {
            val validPdfHeader = try {
                FileInputStream(storedFile).use { fis ->
                    val header = ByteArray(4)
                    fis.read(header) == 4 && String(header, Charsets.US_ASCII) == "%PDF"
                }
            } catch (_: Exception) {
                false
            }
            if (!validPdfHeader) {
                storedFile.delete()
                return DocumentReadResult.Error("The selected file is not a valid PDF document.")
            }
            val safeDisplayName = if (displayName.endsWith(".pdf", ignoreCase = true)) displayName else "$safeBase.pdf"
            return DocumentReadResult.Success(
                SelectedFileInfo(
                    fileName = safeDisplayName,
                    mimeType = normalizedMime,
                    sizeBytes = totalBytes,
                    thumbnailBase64 = "",
                    localFilePath = storedFile.absolutePath
                )
            )
        }

        // Image path
        val decoded = try {
            decodeSampledBitmap(context, Uri.fromFile(storedFile), maxDimension = 1200)
        } catch (_: Exception) {
            null
        }
        if (decoded == null) {
            storedFile.delete()
            return DocumentReadResult.Error("Unable to decode image. Please choose a valid JPG or PNG file.")
        }
        val thumbnailBase64 = encodeBitmapThumbnail(decoded)
        val safeDisplayName = if (
            displayName.endsWith(".jpg", ignoreCase = true) ||
            displayName.endsWith(".jpeg", ignoreCase = true) ||
            displayName.endsWith(".png", ignoreCase = true)
        ) displayName else "$safeBase.$ext"

        return DocumentReadResult.Success(
            SelectedFileInfo(
                fileName = safeDisplayName,
                mimeType = normalizedMime,
                sizeBytes = totalBytes,
                thumbnailBase64 = thumbnailBase64,
                localFilePath = storedFile.absolutePath
            )
        )
    }

    fun readSelectedUri(context: Context, uri: Uri, fallbackName: String): SelectedFileInfo {
        return when (
            val result = readAndValidateSelectedUri(
                context = context,
                uri = uri,
                docType = DocumentType.SUPPORTING_DOC,
                fallbackName = fallbackName
            )
        ) {
            is DocumentReadResult.Success -> result.info
            is DocumentReadResult.Error -> SelectedFileInfo(
                fileName = fallbackName,
                mimeType = "image/jpeg",
                sizeBytes = 0L,
                thumbnailBase64 = ""
            )
        }
    }

    fun encodeBitmapThumbnail(bitmap: Bitmap, maxDim: Int = 520, quality: Int = 72): String {
        val scale = minOf(1f, maxDim.toFloat() / maxOf(bitmap.width, bitmap.height).coerceAtLeast(1))
        val targetW = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val targetH = (bitmap.height * scale).toInt().coerceAtLeast(1)
        val scaled = if (scale < 1f) Bitmap.createScaledBitmap(bitmap, targetW, targetH, true) else bitmap
        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
        return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
    }

    fun decodeThumbnail(base64: String): Bitmap? {
        if (base64.isBlank()) return null
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }

    fun generateApplicationPdf(
        context: Context,
        application: SolarApplication,
        documents: List<ApplicationDocument>
    ): File {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeCode = application.applicationCode.replace(Regex("[^A-Za-z0-9_\\-]"), "_")
        val outFile = File(exportDir, "BIPSA_SOLAR_${safeCode}_Application.pdf")

        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val bgPaint = Paint().apply { color = Color.parseColor("#FFFDF5") }
        canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

        // Brand Header Banner
        val headerPaint = Paint().apply { color = Color.parseColor("#073B35") }
        canvas.drawRect(0f, 0f, 595f, 118f, headerPaint)
        val goldStripe = Paint().apply { color = Color.parseColor("#F5B82E") }
        canvas.drawRect(0f, 118f, 595f, 124f, goldStripe)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 17f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DDF5E8")
            textSize = 11f
        }
        val goldTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5B82E")
            textSize = 11f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        canvas.drawText(BrandIdentity.COMPANY_NAME, 32f, 38f, titlePaint)
        canvas.drawText("Registered Business: ${BrandIdentity.REGISTERED_BUSINESS_NAME}", 32f, 58f, subtitlePaint)
        canvas.drawText("Registration No.: ${BrandIdentity.REGISTRATION_NUMBER}", 32f, 76f, subtitlePaint)
        canvas.drawText("\"${BrandIdentity.OFFICIAL_TAGLINE}\"", 32f, 98f, goldTextPaint)

        val dateFmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        val generatedDate = dateFmt.format(Date())

        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#087C46")
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#3E5952")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#102520")
            textSize = 10.5f
        }
        val cardFill = Paint().apply { color = Color.WHITE }
        val cardBorder = Paint().apply {
            color = Color.parseColor("#BED8CB")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        var y = 148f
        canvas.drawText("SOLAR APPLICATION DOSSIER", 32f, y, sectionPaint)
        canvas.drawText("Generated: $generatedDate", 360f, y, labelPaint)
        y += 14f

        // Summary box
        val summaryRect = RectF(32f, y, 563f, y + 66f)
        canvas.drawRoundRect(summaryRect, 8f, 8f, cardFill)
        canvas.drawRoundRect(summaryRect, 8f, 8f, cardBorder)
        canvas.drawText("Application ID: ${application.applicationCode}", 46f, y + 22f, labelPaint)
        canvas.drawText("Status: ${application.parsedStatus.displayLabel}", 310f, y + 22f, sectionPaint)
        canvas.drawText("System Type: ${application.parsedSystemType.displayLabel} (${application.proposedCapacityKw} kW)", 46f, y + 42f, valuePaint)
        canvas.drawText("Official Ref: ${application.officialRefNumber.ifBlank { "Pending Authority Ref" }}", 310f, y + 42f, valuePaint)
        y += 86f

        // Personal & Contact Details
        canvas.drawText("1. APPLICANT & CONTACT DETAILS", 32f, y, sectionPaint)
        y += 16f
        drawRow(canvas, 32f, y, "Applicant Name:", application.applicantName, labelPaint, valuePaint)
        y += 18f
        drawRow(canvas, 32f, y, "Father / Spouse Name:", application.fatherOrSpouseName.ifBlank { "-" }, labelPaint, valuePaint)
        y += 18f
        drawRow(canvas, 32f, y, "Phone / Email:", "${application.phone}  |  ${application.email.ifBlank { "-" }}", labelPaint, valuePaint)
        y += 18f
        drawRow(canvas, 32f, y, "Address:", "${application.addressLine}, ${application.villageOrCity}", labelPaint, valuePaint)
        y += 18f
        drawRow(canvas, 32f, y, "District / State / PIN:", "${application.district}, ${application.state} - ${application.pincode}", labelPaint, valuePaint)
        y += 28f

        // Technical Details
        canvas.drawText("2. TECHNICAL & ELECTRICITY DETAILS", 32f, y, sectionPaint)
        y += 16f
        drawRow(canvas, 32f, y, "Consumer Number:", application.consumerNumber.ifBlank { "-" }, labelPaint, valuePaint)
        y += 18f
        drawRow(canvas, 32f, y, "Sanctioned / Proposed:", "${application.sanctionedLoadKw} kW  /  ${application.proposedCapacityKw} kW", labelPaint, valuePaint)
        y += 18f
        drawRow(canvas, 32f, y, "Roof / Site Type:", application.roofType.ifBlank { "-" }, labelPaint, valuePaint)
        y += 28f

        // Document Checklist
        canvas.drawText("3. UPLOADED DOCUMENTS & VERIFICATION", 32f, y, sectionPaint)
        y += 16f
        val checklistTypes = DocumentType.customerUploadDocs.filter { type ->
            type.requiredForCustomer || documents.any { it.parsedDocType == type }
        }
        for (docType in checklistTypes) {
            val found = documents.firstOrNull { it.parsedDocType == docType }
            val statusStr = found?.let { "${it.fileName} [${it.parsedVerificationStatus.displayLabel}]" } ?: "Not Uploaded"
            drawRow(canvas, 32f, y, "${docType.displayLabel}:", statusStr.take(65), labelPaint, valuePaint)
            y += 16f
        }
        y += 12f

        // Remarks & Signature
        canvas.drawText("4. REMARKS & APPLICANT SIGNATURE", 32f, y, sectionPaint)
        y += 16f
        drawRow(canvas, 32f, y, "Developer Remarks:", application.developerRemarks.ifBlank { "Under processing" }.take(70), labelPaint, valuePaint)
        y += 22f
        val sigDoc = documents.firstOrNull { it.parsedDocType == DocumentType.SIGNATURE }
        val sigBitmap = sigDoc?.let { decodeThumbnail(it.thumbnailBase64) }
        if (sigBitmap != null) {
            val sigBox = RectF(32f, y, 220f, y + 66f)
            canvas.drawRoundRect(sigBox, 6f, 6f, cardFill)
            canvas.drawRoundRect(sigBox, 6f, 6f, cardBorder)
            canvas.drawBitmap(sigBitmap, null, RectF(40f, y + 6f, 212f, y + 60f), null)
        } else {
            canvas.drawText("Signed By: ${application.signatureName.ifBlank { application.applicantName }}", 32f, y + 20f, valuePaint)
        }

        // Footer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#073B35")
            textSize = 9.5f
        }
        canvas.drawText(
            "${BrandIdentity.COMPANY_NAME} | Reg: ${BrandIdentity.REGISTRATION_NUMBER} | ${BrandIdentity.OFFICIAL_TAGLINE}",
            32f,
            815f,
            footerPaint
        )

        pdf.finishPage(page)
        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()
        return outFile
    }

    private fun drawRow(
        canvas: Canvas,
        x: Float,
        y: Float,
        label: String,
        value: String,
        labelPaint: Paint,
        valuePaint: Paint
    ) {
        canvas.drawText(label, x, y, labelPaint)
        canvas.drawText(value, x + 150f, y, valuePaint)
    }

    fun generateApplicationZip(
        context: Context,
        application: SolarApplication,
        documents: List<ApplicationDocument>
    ): File {
        val pdfFile = generateApplicationPdf(context, application, documents)
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeCode = application.applicationCode.replace(Regex("[^A-Za-z0-9_\\-]"), "_")
        val zipFile = File(exportDir, "BIPSA_SOLAR_${safeCode}_Package.zip")

        ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
            // 1. Branded Application PDF
            zos.putNextEntry(ZipEntry(pdfFile.name))
            zos.write(pdfFile.readBytes())
            zos.closeEntry()

            // 2. Branded Official Manifest Summary
            val manifestText = buildString {
                appendLine("============================================================")
                appendLine(BrandIdentity.COMPANY_NAME)
                appendLine("Registered Business Name: ${BrandIdentity.REGISTERED_BUSINESS_NAME}")
                appendLine("Registration Number: ${BrandIdentity.REGISTRATION_NUMBER}")
                appendLine("Tagline: \"${BrandIdentity.OFFICIAL_TAGLINE}\"")
                appendLine("============================================================")
                appendLine()
                appendLine("Application ID: ${application.applicationCode}")
                appendLine("Applicant: ${application.applicantName}")
                appendLine("Phone: ${application.phone}")
                appendLine("Email: ${application.email}")
                appendLine("Address: ${application.addressLine}, ${application.villageOrCity}, ${application.district}, ${application.state} - ${application.pincode}")
                appendLine("Consumer Number: ${application.consumerNumber}")
                appendLine("System Type: ${application.parsedSystemType.displayLabel}")
                appendLine("Proposed Capacity: ${application.proposedCapacityKw} kW")
                appendLine("Current Status: ${application.parsedStatus.displayLabel}")
                appendLine("Official Ref Number: ${application.officialRefNumber.ifBlank { "N/A" }}")
                appendLine("Developer Remarks: ${application.developerRemarks}")
                appendLine()
                appendLine("--- INCLUDED DOCUMENTS ---")
                documents.forEach { doc ->
                    appendLine("- ${doc.parsedDocType.displayLabel}: ${doc.fileName} (${doc.parsedVerificationStatus.displayLabel})")
                }
            }
            zos.putNextEntry(ZipEntry("BIPSA_SOLAR_MANIFEST.txt"))
            zos.write(manifestText.toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            // 3. Embedded Document Thumbnails / Images
            documents.forEachIndexed { idx, doc ->
                if (doc.thumbnailBase64.isNotBlank()) {
                    try {
                        val bytes = Base64.decode(doc.thumbnailBase64, Base64.DEFAULT)
                        val cleanDocName = "${idx + 1}_${doc.docType.lowercase()}.jpg"
                        zos.putNextEntry(ZipEntry("documents/$cleanDocName"))
                        zos.write(bytes)
                        zos.closeEntry()
                    } catch (_: Exception) {
                        // Skip invalid preview bytes gracefully
                    }
                }
            }
        }
        return zipFile
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "${BrandIdentity.COMPANY_NAME} - ${file.name}")
            putExtra(
                Intent.EXTRA_TEXT,
                "${BrandIdentity.COMPANY_NAME}\nReg: ${BrandIdentity.REGISTRATION_NUMBER}\n\"${BrandIdentity.OFFICIAL_TAGLINE}\""
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
