package com.bipsasolar.customer.data

import android.content.Context
import com.bipsasolar.customer.model.AdminRecord
import com.bipsasolar.customer.model.AppNotification
import com.bipsasolar.customer.model.ApplicationDocument
import com.bipsasolar.customer.model.ApplicationStatus
import com.bipsasolar.customer.model.ApplicationStatusHistoryRecord
import com.bipsasolar.customer.model.AuditLog
import com.bipsasolar.customer.model.BipsaCatalog
import com.bipsasolar.customer.model.BrandIdentity
import com.bipsasolar.customer.model.DeveloperRoleType
import com.bipsasolar.customer.model.DocVerificationStatus
import com.bipsasolar.customer.model.DocumentType
import com.bipsasolar.customer.model.InstallationScheduleData
import com.bipsasolar.customer.model.InstallationStep
import com.bipsasolar.customer.model.MaterialDispatchData
import com.bipsasolar.customer.model.NotificationCategory
import com.bipsasolar.customer.model.QuotationData
import com.bipsasolar.customer.model.SiteInspectionData
import com.bipsasolar.customer.model.SolarApplication
import com.bipsasolar.customer.model.SolarTrackingRecord
import com.bipsasolar.customer.model.StatusHistoryEntry
import com.bipsasolar.customer.model.SupportTicket
import com.bipsasolar.customer.model.SyncUiState
import com.bipsasolar.customer.model.SystemType
import com.bipsasolar.customer.model.TicketStatus
import com.bipsasolar.customer.model.UserProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import java.util.UUID
import kotlin.random.Random

class OptimisticConflictException(
    message: String = "A newer update was already saved. Latest local data has been loaded—please review and try again."
) : IllegalStateException(message)

data class PaginatedCustomersResult(
    val items: List<UserProfile>,
    val nextOffset: Int,
    val hasMore: Boolean
)

/**
 * 100% On-Device Room SQLite Repository for BIPSA SOLAR (Firebase removed).
 */
class BipsaRepository(
    private val dao: BipsaLocalDao,
    val syncTracker: BipsaSyncTracker,
    private val activeUserId: String,
    private val activeUserEmail: String,
    private val isDeveloperSession: Boolean = false
) {
    constructor(
        context: Context,
        activeUserId: String,
        activeUserEmail: String,
        isDeveloperSession: Boolean = false,
        syncTracker: BipsaSyncTracker = BipsaSyncTracker(context)
    ) : this(
        dao = BipsaLocalDatabase.getInstance(context).dao(),
        syncTracker = syncTracker,
        activeUserId = activeUserId,
        activeUserEmail = activeUserEmail,
        isDeveloperSession = isDeveloperSession
    )

    companion object {
        private const val MAX_PREVIEW_THUMBNAIL_CHARS = 32_000
    }

    val syncState: StateFlow<SyncUiState> get() = syncTracker.syncState

    private fun requireUserId(): String =
        activeUserId.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Please sign in to continue.")

    suspend fun forceSyncCheck(): Result<Unit> {
        syncTracker.onWriteStarted()
        syncTracker.onWriteAcknowledged()
        return Result.success(Unit)
    }

    // --- ROLE-BASED ACCESS CONTROL (LOCAL ROOM) ---

    suspend fun checkDeveloperRole(): DeveloperRoleType? {
        if (isDeveloperSession || activeUserEmail.equals(BrandIdentity.BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)) {
            return DeveloperRoleType.SUPER_ADMIN
        }
        val record = dao.getAdminById(activeUserId)
        return record?.let { DeveloperRoleType.fromRaw(it.role) }
    }

    suspend fun checkIsAdmin(): Boolean = checkDeveloperRole() != null

    // --- CUSTOMER PROFILES ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        dao.observeProfile(userId).map { entity ->
            syncTracker.onLocalReady()
            entity?.toDomain()
        }

    suspend fun ensureUserProfile(
        fullName: String,
        email: String,
        photoUrl: String?
    ): Result<Unit> = runCatching {
        val uid = requireUserId()
        val existing = dao.getProfileById(uid)
        val now = System.currentTimeMillis()
        if (existing == null) {
            syncTracker.onWriteStarted()
            val safeName = fullName.trim().ifBlank { email.substringBefore("@").ifBlank { "Customer" } }.take(120)
            val safeEmail = email.trim().ifBlank { "customer@bipsasolar.local" }.take(160)
            dao.upsertProfile(
                UserProfileEntity(
                    userId = uid,
                    fullName = safeName,
                    email = safeEmail,
                    phone = "",
                    address = "",
                    district = "",
                    state = "Odisha",
                    pincode = "",
                    consumerNumber = "",
                    photoUrl = photoUrl?.take(500),
                    notificationsEnabled = true,
                    revision = 1L,
                    createdAt = now,
                    updatedAt = now
                )
            )
            syncTracker.onWriteAcknowledged()
        }
        if (isDeveloperSession || email.equals(BrandIdentity.BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true)) {
            if (dao.getAdminById(uid) == null) {
                dao.upsertAdmin(
                    AdminRecordEntity(
                        adminUid = uid,
                        email = email.trim().ifBlank { BrandIdentity.BOOTSTRAPPED_ADMIN_EMAIL },
                        displayName = fullName.trim().ifBlank { "BIPSA Admin" },
                        role = DeveloperRoleType.SUPER_ADMIN.name,
                        addedBy = "local_bootstrap",
                        createdAt = now
                    )
                )
            }
        }
    }

    suspend fun updateUserProfile(
        fullName: String,
        phone: String,
        address: String,
        district: String,
        state: String,
        pincode: String,
        consumerNumber: String,
        notificationsEnabled: Boolean,
        expectedRevision: Long? = null
    ): Result<Unit> = try {
        val uid = requireUserId()
        val safeName = fullName.trim()
        require(safeName.isNotEmpty() && safeName.length <= 120) { "Please enter your full name." }
        syncTracker.onWriteStarted()

        val existing = dao.getProfileById(uid)
            ?: throw IllegalStateException("Profile not found.")
        if (expectedRevision != null && existing.revision != expectedRevision) {
            throw OptimisticConflictException()
        }
        val now = System.currentTimeMillis()
        dao.upsertProfile(
            existing.copy(
                fullName = safeName,
                phone = phone.trim().take(30),
                address = address.trim().take(300),
                district = district.trim().take(80),
                state = state.trim().take(80),
                pincode = pincode.trim().take(12),
                consumerNumber = consumerNumber.trim().take(60),
                notificationsEnabled = notificationsEnabled,
                revision = existing.revision + 1L,
                updatedAt = now
            )
        )
        recordActivityLog(
            actorRole = "CUSTOMER",
            customerUid = uid,
            action = "UPDATE_PROFILE",
            targetType = "customer_profile",
            targetId = uid,
            summary = "Customer updated profile contact & utility details"
        )
        syncTracker.onWriteAcknowledged()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        syncTracker.onWriteFailed(e.message ?: "Failed to save profile.") {
            updateUserProfile(fullName, phone, address, district, state, pincode, consumerNumber, notificationsEnabled, null)
        }
        Result.failure(e)
    }

    // --- CUSTOMER APPLICATIONS & TRACKING ---

    fun observeCustomerApplications(userId: String): Flow<List<SolarApplication>> =
        dao.observeCustomerApplications(userId).map { list ->
            syncTracker.onLocalReady()
            list.map { it.toDomain() }
        }

    fun observeSolarTracking(applicationId: String, expectedUid: String): Flow<SolarTrackingRecord?> =
        dao.observeSolarTracking(applicationId).map { it?.toDomain() }

    fun observeApplicationStatusHistory(
        applicationId: String,
        userId: String,
        isDeveloperView: Boolean
    ): Flow<List<ApplicationStatusHistoryRecord>> =
        dao.observeStatusHistory(applicationId).map { list ->
            list.filter { isDeveloperView || it.userId == userId }.map { it.toDomain() }
        }

    fun observeApplicationDocuments(
        applicationId: String,
        userId: String,
        isAdminView: Boolean
    ): Flow<List<ApplicationDocument>> =
        (if (isAdminView) dao.observeDocumentsForApp(applicationId)
        else dao.observeCustomerDocumentsForApp(applicationId, userId)).map { list ->
            list.map { it.toDomain() }
        }

    suspend fun submitApplication(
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
        clientSubmissionId: String = SyncIdempotency.generateClientSubmissionId(activeUserId)
    ): Result<String> = try {
        val uid = requireUserId()
        require(applicantName.trim().length in 2..120) { "Applicant name must be 2–120 characters." }
        require(phone.trim().length in 7..20) { "Enter a valid phone number." }
        require(addressLine.trim().length in 3..300) { "Enter complete address." }
        require(district.trim().length in 2..80) { "Enter district name." }
        require(pincode.trim().length in 4..12) { "Enter valid PIN code." }

        syncTracker.onWriteStarted()

        // Idempotent check: reuse existing record if already submitted
        val existing = dao.getApplicationById(clientSubmissionId)
        if (existing != null) {
            syncTracker.onWriteAcknowledged()
            return Result.success(clientSubmissionId)
        }

        val now = System.currentTimeMillis()
        val code = "BS-2026-${Random.nextInt(1000, 9999)}"
        val initialHistory = listOf(
            StatusHistoryEntry(
                status = ApplicationStatus.PENDING.name,
                note = "Application submitted to ${BrandIdentity.COMPANY_NAME}.",
                updatedBy = applicantName.trim(),
                timestampMillis = now
            )
        )
        val initialSteps = BipsaCatalog.defaultInstallationSteps()

        dao.upsertApplication(
            SolarApplicationEntity(
                id = clientSubmissionId,
                userId = uid,
                clientSubmissionId = clientSubmissionId,
                applicationCode = code,
                applicantName = applicantName.trim().take(120),
                fatherOrSpouseName = fatherOrSpouseName.trim().take(120),
                phone = phone.trim().take(20),
                email = email.trim().take(160),
                addressLine = addressLine.trim().take(300),
                villageOrCity = villageOrCity.trim().take(100),
                district = district.trim().take(80),
                state = state.trim().ifBlank { "Odisha" }.take(80),
                pincode = pincode.trim().take(12),
                consumerNumber = consumerNumber.trim().take(60),
                sanctionedLoadKw = sanctionedLoadKw.coerceIn(0.0, 1000.0),
                proposedCapacityKw = proposedCapacityKw.coerceIn(0.5, 1000.0),
                systemType = systemType.name,
                roofType = roofType.trim().take(80),
                status = ApplicationStatus.PENDING.name,
                developerRemarks = "Received. Awaiting initial verification by BIPSA SOLAR team.",
                reuploadNote = "",
                officialRefNumber = "",
                signatureName = signatureName.trim().take(120),
                signatureSigned = signatureSigned,
                statusHistoryJson = BipsaJsonCodec.encodeStatusHistory(initialHistory),
                installationStepsJson = BipsaJsonCodec.encodeInstallationSteps(initialSteps),
                siteInspectionJson = null,
                quotationJson = null,
                installationScheduleJson = null,
                materialDispatchJson = null,
                revision = 1L,
                createdAt = now,
                updatedAt = now
            )
        )

        dao.upsertSolarTracking(
            SolarTrackingEntity(
                applicationId = clientSubmissionId,
                userId = uid,
                officialRefNumber = "",
                stepsJson = BipsaJsonCodec.encodeInstallationSteps(initialSteps),
                updatedBy = applicantName.trim().take(120),
                revision = 1L,
                createdAt = now,
                updatedAt = now
            )
        )

        dao.insertStatusHistory(
            StatusHistoryEntity(
                id = "hist_${UUID.randomUUID().toString().take(12)}",
                applicationId = clientSubmissionId,
                userId = uid,
                status = ApplicationStatus.PENDING.name,
                note = "Application $code submitted to ${BrandIdentity.COMPANY_NAME}.",
                updatedBy = applicantName.trim().take(120),
                actorRole = "CUSTOMER",
                createdAt = now
            )
        )

        stagedDocuments.forEach { doc ->
            uploadOrReplaceDocument(
                applicationId = clientSubmissionId,
                targetUserId = uid,
                docType = doc.docType,
                fileName = doc.fileName,
                mimeType = doc.mimeType,
                sizeBytes = doc.sizeBytes,
                thumbnailBase64 = doc.thumbnailBase64,
                isAdminUpload = false
            )
        }

        dao.insertNotification(
            AppNotificationEntity(
                id = "notif_${UUID.randomUUID().toString().take(12)}",
                userId = uid,
                title = "Application $code Submitted",
                body = "Thank you for applying with ${BrandIdentity.REGISTERED_BUSINESS_NAME}. Your ${proposedCapacityKw} kW ${systemType.displayLabel} request is saved locally.",
                category = NotificationCategory.STATUS.name,
                applicationId = clientSubmissionId,
                read = false,
                createdAt = now
            )
        )

        recordActivityLog(
            actorRole = "CUSTOMER",
            customerUid = uid,
            action = "SUBMIT_APPLICATION",
            targetType = "application",
            targetId = clientSubmissionId,
            summary = "Submitted solar application $code ($proposedCapacityKw kW ${systemType.displayLabel})"
        )

        syncTracker.onWriteAcknowledged()
        Result.success(clientSubmissionId)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        syncTracker.onWriteFailed(e.message ?: "Application submission failed.")
        Result.failure(e)
    }

    suspend fun uploadOrReplaceDocument(
        applicationId: String,
        targetUserId: String,
        docType: DocumentType,
        fileName: String,
        mimeType: String,
        sizeBytes: Long,
        thumbnailBase64: String,
        isAdminUpload: Boolean
    ): Result<Unit> = try {
        requireUserId()
        syncTracker.onWriteStarted()

        val docId = SyncIdempotency.documentRecordId(applicationId, docType)
        val safeFileName = fileName.trim().ifBlank { "${docType.name.lowercase()}.bin" }.take(200)
        val safeMime = mimeType.trim().ifBlank { "application/octet-stream" }.take(100)
        val safeThumb = if (thumbnailBase64.length <= MAX_PREVIEW_THUMBNAIL_CHARS) thumbnailBase64 else ""
        val storagePath = SyncIdempotency.privateStoragePath(targetUserId, applicationId, docType, safeFileName)
        val checksum = SyncIdempotency.sha256Hex("$targetUserId|$applicationId|${docType.name}|$safeFileName|$sizeBytes|$safeThumb")
        val now = System.currentTimeMillis()
        val existing = dao.getDocumentById(docId)

        dao.upsertDocument(
            ApplicationDocumentEntity(
                id = docId,
                userId = targetUserId,
                applicationId = applicationId,
                docType = docType.name,
                fileName = safeFileName,
                mimeType = safeMime,
                sizeBytes = sizeBytes.coerceIn(0L, 52_428_800L),
                storagePath = storagePath,
                sha256Checksum = checksum,
                thumbnailBase64 = safeThumb,
                verificationStatus = if (isAdminUpload) DocVerificationStatus.VERIFIED.name else DocVerificationStatus.UPLOADED.name,
                reviewerRemarks = if (isAdminUpload) "Uploaded by BIPSA SOLAR team" else existing?.reviewerRemarks.orEmpty(),
                revision = (existing?.revision ?: 0L) + 1L,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now
            )
        )

        recordActivityLog(
            actorRole = if (isAdminUpload) "DEVELOPER" else "CUSTOMER",
            customerUid = targetUserId,
            action = if (isAdminUpload) "ADMIN_UPLOAD_${docType.name}" else "UPLOAD_DOC_${docType.name}",
            targetType = "document",
            targetId = docId,
            summary = "Saved ${docType.displayLabel} ($safeFileName)"
        )

        syncTracker.onWriteAcknowledged()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        syncTracker.onWriteFailed(e.message ?: "Failed to save document.")
        Result.failure(e)
    }

    suspend fun resubmitApplicationAfterReupload(application: SolarApplication): Result<Unit> = try {
        val uid = requireUserId()
        syncTracker.onWriteStarted()
        val existing = dao.getApplicationById(application.id)
            ?: throw IllegalStateException("Application not found.")
        val now = System.currentTimeMillis()
        val updatedHistory = BipsaJsonCodec.decodeStatusHistory(existing.statusHistoryJson) + StatusHistoryEntry(
            status = ApplicationStatus.UNDER_REVIEW.name,
            note = "Customer re-uploaded requested documents and resubmitted for verification.",
            updatedBy = application.applicantName.ifBlank { "Customer" },
            timestampMillis = now
        )
        dao.upsertApplication(
            existing.copy(
                status = ApplicationStatus.UNDER_REVIEW.name,
                statusHistoryJson = BipsaJsonCodec.encodeStatusHistory(updatedHistory),
                revision = existing.revision + 1L,
                updatedAt = now
            )
        )
        dao.insertStatusHistory(
            StatusHistoryEntity(
                id = "hist_${UUID.randomUUID().toString().take(12)}",
                applicationId = application.id,
                userId = uid,
                status = ApplicationStatus.UNDER_REVIEW.name,
                note = "Customer re-uploaded requested documents and resubmitted for verification.",
                updatedBy = application.applicantName.ifBlank { "Customer" },
                actorRole = "CUSTOMER",
                createdAt = now
            )
        )
        recordActivityLog(
            actorRole = "CUSTOMER",
            customerUid = uid,
            action = "RESUBMIT_APPLICATION",
            targetType = "application",
            targetId = application.id,
            summary = "Resubmitted ${application.applicationCode} after document re-upload"
        )
        syncTracker.onWriteAcknowledged()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        syncTracker.onWriteFailed(e.message ?: "Failed to resubmit application.")
        Result.failure(e)
    }

    suspend fun acceptQuotation(application: SolarApplication): Result<Unit> = try {
        val uid = requireUserId()
        val quote = application.quotation ?: throw IllegalStateException("No quotation available to accept.")
        syncTracker.onWriteStarted()
        val existing = dao.getApplicationById(application.id)
            ?: throw IllegalStateException("Application not found.")
        val now = System.currentTimeMillis()
        dao.upsertApplication(
            existing.copy(
                quotationJson = BipsaJsonCodec.encodeQuotation(quote.copy(accepted = true)),
                revision = existing.revision + 1L,
                updatedAt = now
            )
        )
        recordActivityLog(
            actorRole = "CUSTOMER",
            customerUid = uid,
            action = "ACCEPT_QUOTATION",
            targetType = "application",
            targetId = application.id,
            summary = "Customer accepted solar quotation for ${application.applicationCode}"
        )
        syncTracker.onWriteAcknowledged()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        syncTracker.onWriteFailed(e.message ?: "Failed to accept quotation.")
        Result.failure(e)
    }

    // --- NOTIFICATIONS ---

    fun observeNotifications(userId: String): Flow<List<AppNotification>> =
        dao.observeNotifications(userId).map { list -> list.map { it.toDomain() } }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> = runCatching {
        dao.markNotificationRead(notificationId)
    }

    // --- SUPPORT REQUESTS ---

    fun observeCustomerSupportTickets(userId: String): Flow<List<SupportTicket>> =
        dao.observeCustomerTickets(userId).map { list -> list.map { it.toDomain() } }

    suspend fun createSupportTicket(subject: String, category: String, message: String): Result<Unit> = try {
        val uid = requireUserId()
        require(subject.trim().length in 2..160) { "Subject must be 2–160 characters." }
        require(message.trim().length in 3..2000) { "Message must be at least 3 characters." }
        syncTracker.onWriteStarted()
        val now = System.currentTimeMillis()
        val id = "ticket_${UUID.randomUUID().toString().take(12)}"
        dao.upsertTicket(
            SupportTicketEntity(
                id = id,
                userId = uid,
                subject = subject.trim().take(160),
                message = message.trim().take(2000),
                category = category.trim().ifBlank { "General" }.take(60),
                status = TicketStatus.OPEN.name,
                adminReply = "",
                revision = 1L,
                createdAt = now,
                updatedAt = now
            )
        )
        recordActivityLog(
            actorRole = "CUSTOMER",
            customerUid = uid,
            action = "CREATE_SUPPORT_REQUEST",
            targetType = "support_request",
            targetId = id,
            summary = "Submitted support inquiry: ${subject.trim().take(80)}"
        )
        syncTracker.onWriteAcknowledged()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        syncTracker.onWriteFailed(e.message ?: "Failed to create support ticket.")
        Result.failure(e)
    }

    fun observeCustomerActivityLogs(userId: String): Flow<List<AuditLog>> =
        dao.observeCustomerActivityLogs(userId).map { list -> list.map { it.toDomain() } }

    // --- ACCOUNT DELETION (LOCAL) ---

    suspend fun deleteCustomerAccountData(): Result<Unit> = try {
        val uid = requireUserId()
        syncTracker.onWriteStarted()
        dao.deleteCustomerNotifications(uid)
        dao.deleteCustomerTickets(uid)
        dao.deleteCustomerDocuments(uid)
        dao.deleteCustomerSolarTracking(uid)
        dao.deletePendingCustomerApplications(uid)
        dao.deleteProfile(uid)
        syncTracker.onWriteAcknowledged()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        syncTracker.onWriteFailed(e.message ?: "Failed to delete local account data.")
        Result.failure(e)
    }

    // =========================================================================
    // DEVELOPER / ADMIN OPERATIONS (LOCAL ROOM)
    // =========================================================================

    fun observeAllApplications(adminUid: String): Flow<List<SolarApplication>> =
        dao.observeAllApplications().map { list ->
            syncTracker.onLocalReady()
            list.map { it.toDomain() }
        }

    fun observeAllCustomers(adminUid: String, limitCount: Int = 50): Flow<List<UserProfile>> =
        dao.observeAllProfiles(limitCount).map { list ->
            syncTracker.onLocalReady()
            list.map { it.toDomain() }
        }

    suspend fun loadCustomersPage(pageSize: Int = 25, offset: Int = 0): Result<PaginatedCustomersResult> = runCatching {
        val raw = dao.getProfilesPage(limit = pageSize + 1, offset = offset)
        val hasMore = raw.size > pageSize
        val page = if (hasMore) raw.dropLast(1) else raw
        PaginatedCustomersResult(
            items = page.map { it.toDomain() },
            nextOffset = offset + page.size,
            hasMore = hasMore
        )
    }

    fun observeAllAuditLogs(adminUid: String): Flow<List<AuditLog>> =
        dao.observeAllActivityLogs().map { list -> list.map { it.toDomain() } }

    fun observeAllSupportTickets(adminUid: String): Flow<List<SupportTicket>> =
        dao.observeAllTickets().map { list -> list.map { it.toDomain() } }

    fun observeAllAdmins(adminUid: String): Flow<List<AdminRecord>> =
        dao.observeAllAdmins().map { list -> list.map { it.toDomain() } }

    private suspend fun recordActivityLog(
        actorRole: String,
        customerUid: String,
        action: String,
        targetType: String,
        targetId: String,
        summary: String
    ) {
        val now = System.currentTimeMillis()
        dao.insertActivityLog(
            AuditLogEntity(
                id = "log_${UUID.randomUUID().toString().take(12)}",
                actorUid = activeUserId.ifBlank { "local_user" },
                actorEmail = activeUserEmail.ifBlank { "user@bipsasolar.local" },
                actorRole = actorRole,
                customerUid = customerUid.ifBlank { activeUserId },
                action = action.take(100),
                targetType = targetType.take(60),
                targetId = targetId.take(128),
                summary = summary.take(600),
                createdAt = now
            )
        )
    }

    suspend fun adminSendNotification(
        targetUserId: String,
        title: String,
        body: String,
        category: NotificationCategory,
        applicationId: String? = null
    ): Result<Unit> = try {
        requireUserId()
        require(title.trim().isNotEmpty() && body.trim().isNotEmpty()) { "Title and message are required." }
        syncTracker.onWriteStarted()
        val now = System.currentTimeMillis()
        val id = "notif_${UUID.randomUUID().toString().take(12)}"
        dao.insertNotification(
            AppNotificationEntity(
                id = id,
                userId = targetUserId,
                title = title.trim().take(160),
                body = body.trim().take(1000),
                category = category.name,
                applicationId = applicationId,
                read = false,
                createdAt = now
            )
        )
        recordActivityLog("DEVELOPER", targetUserId, "SEND_NOTIFICATION", "notification", id, "Sent '${title.trim()}' to customer")
        syncTracker.onWriteAcknowledged()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        syncTracker.onWriteFailed(e.message ?: "Notification failed.")
        Result.failure(e)
    }

    suspend fun adminUpdateApplicationStatus(
        application: SolarApplication,
        newStatus: ApplicationStatus,
        remarks: String,
        reuploadNote: String = "",
        officialRefNumber: String = application.officialRefNumber
    ): Result<Unit> = try {
        requireUserId()
        syncTracker.onWriteStarted()
        val existing = dao.getApplicationById(application.id)
            ?: throw IllegalStateException("Application not found.")
        val now = System.currentTimeMillis()
        val actorLabel = activeUserEmail.ifBlank { "BIPSA Admin" }
        val updatedHistory = BipsaJsonCodec.decodeStatusHistory(existing.statusHistoryJson) + StatusHistoryEntry(
            status = newStatus.name,
            note = remarks.trim().ifBlank { "Status updated to ${newStatus.displayLabel}" },
            updatedBy = actorLabel,
            timestampMillis = now
        )
        dao.upsertApplication(
            existing.copy(
                status = newStatus.name,
                developerRemarks = remarks.trim().take(1000),
                reuploadNote = reuploadNote.trim().take(1000),
                officialRefNumber = officialRefNumber.trim().take(100),
                statusHistoryJson = BipsaJsonCodec.encodeStatusHistory(updatedHistory),
                revision = existing.revision + 1L,
                updatedAt = now
            )
        )
        dao.insertStatusHistory(
            StatusHistoryEntity(
                id = "hist_${UUID.randomUUID().toString().take(12)}",
                applicationId = application.id,
                userId = application.userId,
                status = newStatus.name,
                note = remarks.trim().ifBlank { "Status updated to ${newStatus.displayLabel}" },
                updatedBy = actorLabel,
                actorRole = "DEVELOPER",
                createdAt = now
            )
        )
        adminSendNotification(
            targetUserId = application.userId,
            title = "${application.applicationCode}: ${newStatus.displayLabel}",
            body = remarks.trim().ifBlank { "Your application status has been updated to ${newStatus.displayLabel}." },
            category = NotificationCategory.STATUS,
            applicationId = application.id
        )
        recordActivityLog(
            actorRole = "DEVELOPER",
            customerUid = application.userId,
            action = "UPDATE_STATUS_${newStatus.name}",
            targetType = "application",
            targetId = application.id,
            summary = "Updated ${application.applicationCode} to ${newStatus.displayLabel}"
        )
        syncTracker.onWriteAcknowledged()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        syncTracker.onWriteFailed(e.message ?: "Failed to update status.")
        Result.failure(e)
    }

    suspend fun adminVerifyDocument(
        application: SolarApplication,
        document: ApplicationDocument,
        status: DocVerificationStatus,
        remarks: String
    ): Result<Unit> = try {
        requireUserId()
        syncTracker.onWriteStarted()
        val existing = dao.getDocumentById(document.id)
            ?: throw IllegalStateException("Document not found.")
        val now = System.currentTimeMillis()
        dao.upsertDocument(
            existing.copy(
                verificationStatus = status.name,
                reviewerRemarks = remarks.trim().take(600),
                revision = existing.revision + 1L,
                updatedAt = now
            )
        )
        adminSendNotification(
            targetUserId = application.userId,
            title = "${document.parsedDocType.displayLabel}: ${status.displayLabel}",
            body = remarks.trim().ifBlank { "Document verification updated to ${status.displayLabel}." },
            category = NotificationCategory.DOCUMENT,
            applicationId = application.id
        )
        recordActivityLog(
            actorRole = "DEVELOPER",
            customerUid = application.userId,
            action = "VERIFY_DOC_${status.name}",
            targetType = "document",
            targetId = document.id,
            summary = "${document.parsedDocType.displayLabel} marked ${status.displayLabel} on ${application.applicationCode}"
        )
        syncTracker.onWriteAcknowledged()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        syncTracker.onWriteFailed(e.message ?: "Document verification failed.")
        Result.failure(e)
    }

    suspend fun adminUpdateInstallationSteps(
        application: SolarApplication,
        steps: List<InstallationStep>,
        officialRefNumber: String
    ): Result<Unit> = try {
        requireUserId()
        syncTracker.onWriteStarted()
        val existing = dao.getApplicationById(application.id)
            ?: throw IllegalStateException("Application not found.")
        val now = System.currentTimeMillis()
        val encodedSteps = BipsaJsonCodec.encodeInstallationSteps(steps)
        dao.upsertApplication(
            existing.copy(
                installationStepsJson = encodedSteps,
                officialRefNumber = officialRefNumber.trim().take(100),
                revision = existing.revision + 1L,
                updatedAt = now
            )
        )
        val existingTrack = dao.getSolarTrackingById(application.id)
        dao.upsertSolarTracking(
            SolarTrackingEntity(
                applicationId = application.id,
                userId = application.userId,
                officialRefNumber = officialRefNumber.trim().take(100),
                stepsJson = encodedSteps,
                updatedBy = activeUserEmail.ifBlank { "BIPSA Operations" },
                revision = (existingTrack?.revision ?: 0L) + 1L,
                createdAt = existingTrack?.createdAt ?: now,
                updatedAt = now
            )
        )
        val completedCount = steps.count { it.state == "COMPLETED" }
        adminSendNotification(
            targetUserId = application.userId,
            title = "Installation Progress Updated",
            body = "${application.applicationCode}: $completedCount of ${steps.size} stages completed.",
            category = NotificationCategory.INSTALLATION,
            applicationId = application.id
        )
        recordActivityLog(
            actorRole = "DEVELOPER",
            customerUid = application.userId,
            action = "UPDATE_TRACKING",
            targetType = "solar_tracking",
            targetId = application.id,
            summary = "Updated installation milestones ($completedCount/${steps.size}) for ${application.applicationCode}"
        )
        syncTracker.onWriteAcknowledged()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        syncTracker.onWriteFailed(e.message ?: "Tracking update failed.")
        Result.failure(e)
    }

    suspend fun adminSaveSiteInspection(application: SolarApplication, data: SiteInspectionData): Result<Unit> =
        saveOperationalUpdate(
            application = application,
            action = "SAVE_INSPECTION",
            notifTitle = "Site Inspection Update",
            notifBody = "Scheduled ${data.scheduledDate} (${data.feasibilityStatus}) · Inspector: ${data.inspectorName}",
            category = NotificationCategory.INSTALLATION
        ) { entity ->
            entity.copy(siteInspectionJson = BipsaJsonCodec.encodeSiteInspection(data))
        }

    suspend fun adminSaveQuotation(application: SolarApplication, data: QuotationData): Result<Unit> =
        saveOperationalUpdate(
            application = application,
            action = "SAVE_QUOTATION",
            notifTitle = "Solar Quotation Issued",
            notifBody = "${data.systemCapacityKw} kW system · Net Payable ₹${data.netPayableInr.toLong()} (Valid until ${data.validUntil})",
            category = NotificationCategory.QUOTATION
        ) { entity ->
            entity.copy(quotationJson = BipsaJsonCodec.encodeQuotation(data))
        }

    suspend fun adminSaveInstallationSchedule(application: SolarApplication, data: InstallationScheduleData): Result<Unit> =
        saveOperationalUpdate(
            application = application,
            action = "SAVE_SCHEDULE",
            notifTitle = "Installation Scheduled",
            notifBody = "Date: ${data.scheduledDate} · Team Lead: ${data.teamLead} (${data.status})",
            category = NotificationCategory.INSTALLATION
        ) { entity ->
            entity.copy(installationScheduleJson = BipsaJsonCodec.encodeSchedule(data))
        }

    suspend fun adminSaveMaterialDispatch(application: SolarApplication, data: MaterialDispatchData): Result<Unit> =
        saveOperationalUpdate(
            application = application,
            action = "SAVE_DISPATCH",
            notifTitle = "Solar Material Dispatch Update",
            notifBody = "${data.panelBrand} / ${data.inverterBrand} · Status: ${data.status} (Ref: ${data.trackingRef})",
            category = NotificationCategory.INSTALLATION
        ) { entity ->
            entity.copy(materialDispatchJson = BipsaJsonCodec.encodeDispatch(data))
        }

    private suspend fun saveOperationalUpdate(
        application: SolarApplication,
        action: String,
        notifTitle: String,
        notifBody: String,
        category: NotificationCategory,
        transform: (SolarApplicationEntity) -> SolarApplicationEntity
    ): Result<Unit> = try {
        requireUserId()
        syncTracker.onWriteStarted()
        val existing = dao.getApplicationById(application.id)
            ?: throw IllegalStateException("Application not found.")
        val now = System.currentTimeMillis()
        dao.upsertApplication(
            transform(existing).copy(
                revision = existing.revision + 1L,
                updatedAt = now
            )
        )
        adminSendNotification(application.userId, notifTitle, notifBody, category, application.id)
        recordActivityLog("DEVELOPER", application.userId, action, "application", application.id, "$notifTitle for ${application.applicationCode}")
        syncTracker.onWriteAcknowledged()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        syncTracker.onWriteFailed(e.message ?: "Operations update failed.")
        Result.failure(e)
    }

    suspend fun adminReplySupportTicket(
        ticket: SupportTicket,
        status: TicketStatus,
        reply: String
    ): Result<Unit> = try {
        requireUserId()
        syncTracker.onWriteStarted()
        val existing = dao.getTicketById(ticket.id)
            ?: throw IllegalStateException("Ticket not found.")
        val now = System.currentTimeMillis()
        dao.upsertTicket(
            existing.copy(
                status = status.name,
                adminReply = reply.trim().take(1000),
                revision = existing.revision + 1L,
                updatedAt = now
            )
        )
        adminSendNotification(
            targetUserId = ticket.userId,
            title = "Support Reply: ${ticket.subject}",
            body = reply.trim().ifBlank { "Ticket status updated to ${status.displayLabel}." },
            category = NotificationCategory.SYSTEM
        )
        recordActivityLog("DEVELOPER", ticket.userId, "REPLY_SUPPORT", "support_request", ticket.id, "Marked ${status.displayLabel}")
        syncTracker.onWriteAcknowledged()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        syncTracker.onWriteFailed(e.message ?: "Support reply failed.")
        Result.failure(e)
    }

    suspend fun adminAddAdminRecord(
        adminUid: String,
        email: String,
        displayName: String,
        role: DeveloperRoleType = DeveloperRoleType.SUPER_ADMIN
    ): Result<Unit> = try {
        val actorUid = requireUserId()
        require(adminUid.matches(Regex("^[a-zA-Z0-9_\\-]{1,128}$"))) { "Invalid UID format." }
        syncTracker.onWriteStarted()
        dao.upsertAdmin(
            AdminRecordEntity(
                adminUid = adminUid,
                email = email.trim().take(160),
                displayName = displayName.trim().ifBlank { "BIPSA Developer" }.take(120),
                role = role.name,
                addedBy = actorUid,
                createdAt = System.currentTimeMillis()
            )
        )
        recordActivityLog("DEVELOPER", actorUid, "GRANT_DEVELOPER_ROLE", "developer_role", adminUid, "Granted ${role.displayLabel} to $email")
        syncTracker.onWriteAcknowledged()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        syncTracker.onWriteFailed(e.message ?: "Failed to grant developer role.")
        Result.failure(e)
    }

    suspend fun adminRemoveAdminRecord(adminUid: String): Result<Unit> = try {
        val actorUid = requireUserId()
        syncTracker.onWriteStarted()
        dao.deleteAdmin(adminUid)
        recordActivityLog("DEVELOPER", actorUid, "REVOKE_DEVELOPER_ROLE", "developer_role", adminUid, "Revoked Developer role for $adminUid")
        syncTracker.onWriteAcknowledged()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        syncTracker.onWriteFailed(e.message ?: "Failed to revoke developer role.")
        Result.failure(e)
    }
}

data class StagedDocumentUpload(
    val docType: DocumentType,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val thumbnailBase64: String
)
