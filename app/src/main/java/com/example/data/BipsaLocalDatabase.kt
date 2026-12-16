package com.bipsasolar.customer.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.bipsasolar.customer.model.AdminRecord
import com.bipsasolar.customer.model.AppNotification
import com.bipsasolar.customer.model.ApplicationDocument
import com.bipsasolar.customer.model.ApplicationStatusHistoryRecord
import com.bipsasolar.customer.model.AuditLog
import com.bipsasolar.customer.model.InstallationScheduleData
import com.bipsasolar.customer.model.InstallationStep
import com.bipsasolar.customer.model.MaterialDispatchData
import com.bipsasolar.customer.model.QuotationData
import com.bipsasolar.customer.model.SiteInspectionData
import com.bipsasolar.customer.model.SolarApplication
import com.bipsasolar.customer.model.SolarTrackingRecord
import com.bipsasolar.customer.model.StatusHistoryEntry
import com.bipsasolar.customer.model.SupportTicket
import com.bipsasolar.customer.model.UserProfile
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

// =========================================================================
// ROOM ENTITIES (100% ON-DEVICE SQLITE PERSISTENCE — NO FIREBASE)
// =========================================================================

@Entity(tableName = "customer_profiles")
data class UserProfileEntity(
    @PrimaryKey val userId: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val address: String,
    val district: String,
    val state: String,
    val pincode: String,
    val consumerNumber: String,
    val photoUrl: String?,
    val notificationsEnabled: Boolean,
    val revision: Long,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain() = UserProfile(
        id = userId,
        userId = userId,
        fullName = fullName,
        email = email,
        phone = phone,
        address = address,
        district = district,
        state = state,
        pincode = pincode,
        consumerNumber = consumerNumber,
        photoUrl = photoUrl,
        notificationsEnabled = notificationsEnabled,
        revision = revision,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Entity(tableName = "developer_roles")
data class AdminRecordEntity(
    @PrimaryKey val adminUid: String,
    val email: String,
    val displayName: String,
    val role: String,
    val addedBy: String,
    val createdAt: Long
) {
    fun toDomain() = AdminRecord(
        id = adminUid,
        adminUid = adminUid,
        email = email,
        displayName = displayName,
        role = role,
        addedBy = addedBy,
        createdAt = createdAt
    )
}

@Entity(tableName = "applications")
data class SolarApplicationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val clientSubmissionId: String,
    val applicationCode: String,
    val applicantName: String,
    val fatherOrSpouseName: String,
    val phone: String,
    val email: String,
    val addressLine: String,
    val villageOrCity: String,
    val district: String,
    val state: String,
    val pincode: String,
    val consumerNumber: String,
    val sanctionedLoadKw: Double,
    val proposedCapacityKw: Double,
    val systemType: String,
    val roofType: String,
    val status: String,
    val developerRemarks: String,
    val reuploadNote: String,
    val officialRefNumber: String,
    val signatureName: String,
    val signatureSigned: Boolean,
    val statusHistoryJson: String,
    val installationStepsJson: String,
    val siteInspectionJson: String?,
    val quotationJson: String?,
    val installationScheduleJson: String?,
    val materialDispatchJson: String?,
    val revision: Long,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain() = SolarApplication(
        id = id,
        userId = userId,
        clientSubmissionId = clientSubmissionId,
        applicationCode = applicationCode,
        applicantName = applicantName,
        fatherOrSpouseName = fatherOrSpouseName,
        phone = phone,
        email = email,
        addressLine = addressLine,
        villageOrCity = villageOrCity,
        district = district,
        state = state,
        pincode = pincode,
        consumerNumber = consumerNumber,
        sanctionedLoadKw = sanctionedLoadKw,
        proposedCapacityKw = proposedCapacityKw,
        systemType = systemType,
        roofType = roofType,
        status = status,
        developerRemarks = developerRemarks,
        reuploadNote = reuploadNote,
        officialRefNumber = officialRefNumber,
        signatureName = signatureName,
        signatureSigned = signatureSigned,
        statusHistory = BipsaJsonCodec.decodeStatusHistory(statusHistoryJson),
        installationSteps = BipsaJsonCodec.decodeInstallationSteps(installationStepsJson),
        siteInspection = siteInspectionJson?.let { BipsaJsonCodec.decodeSiteInspection(it) },
        quotation = quotationJson?.let { BipsaJsonCodec.decodeQuotation(it) },
        installationSchedule = installationScheduleJson?.let { BipsaJsonCodec.decodeSchedule(it) },
        materialDispatch = materialDispatchJson?.let { BipsaJsonCodec.decodeDispatch(it) },
        revision = revision,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Entity(tableName = "documents")
data class ApplicationDocumentEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val applicationId: String,
    val docType: String,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val storagePath: String,
    val sha256Checksum: String,
    val thumbnailBase64: String,
    val verificationStatus: String,
    val reviewerRemarks: String,
    val revision: Long,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain() = ApplicationDocument(
        id = id,
        userId = userId,
        applicationId = applicationId,
        docType = docType,
        fileName = fileName,
        mimeType = mimeType,
        sizeBytes = sizeBytes,
        storagePath = storagePath,
        sha256Checksum = sha256Checksum,
        thumbnailBase64 = thumbnailBase64,
        verificationStatus = verificationStatus,
        reviewerRemarks = reviewerRemarks,
        revision = revision,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Entity(tableName = "application_status_history")
data class StatusHistoryEntity(
    @PrimaryKey val id: String,
    val applicationId: String,
    val userId: String,
    val status: String,
    val note: String,
    val updatedBy: String,
    val actorRole: String,
    val createdAt: Long
) {
    fun toDomain() = ApplicationStatusHistoryRecord(
        id = id,
        applicationId = applicationId,
        userId = userId,
        status = status,
        note = note,
        updatedBy = updatedBy,
        actorRole = actorRole,
        createdAt = createdAt
    )
}

@Entity(tableName = "solar_tracking")
data class SolarTrackingEntity(
    @PrimaryKey val applicationId: String,
    val userId: String,
    val officialRefNumber: String,
    val stepsJson: String,
    val updatedBy: String,
    val revision: Long,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain() = SolarTrackingRecord(
        id = applicationId,
        applicationId = applicationId,
        userId = userId,
        officialRefNumber = officialRefNumber,
        steps = BipsaJsonCodec.decodeInstallationSteps(stepsJson),
        updatedBy = updatedBy,
        revision = revision,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Entity(tableName = "notifications")
data class AppNotificationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val body: String,
    val category: String,
    val applicationId: String?,
    val read: Boolean,
    val createdAt: Long
) {
    fun toDomain() = AppNotification(
        id = id,
        userId = userId,
        title = title,
        body = body,
        category = category,
        applicationId = applicationId,
        read = read,
        createdAt = createdAt
    )
}

@Entity(tableName = "support_requests")
data class SupportTicketEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val subject: String,
    val message: String,
    val category: String,
    val status: String,
    val adminReply: String,
    val revision: Long,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain() = SupportTicket(
        id = id,
        userId = userId,
        subject = subject,
        message = message,
        category = category,
        status = status,
        adminReply = adminReply,
        revision = revision,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

@Entity(tableName = "activity_logs")
data class AuditLogEntity(
    @PrimaryKey val id: String,
    val actorUid: String,
    val actorEmail: String,
    val actorRole: String,
    val customerUid: String,
    val action: String,
    val targetType: String,
    val targetId: String,
    val summary: String,
    val createdAt: Long
) {
    fun toDomain() = AuditLog(
        id = id,
        actorUid = actorUid,
        actorEmail = actorEmail,
        actorRole = actorRole,
        customerUid = customerUid,
        action = action,
        targetType = targetType,
        targetId = targetId,
        summary = summary,
        createdAt = createdAt
    )
}

// =========================================================================
// JSON CODEC FOR EMBEDDED APPLICATION SUB-OBJECTS
// =========================================================================

object BipsaJsonCodec {
    fun encodeStatusHistory(list: List<StatusHistoryEntry>): String {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("status", item.status)
                    put("note", item.note)
                    put("updatedBy", item.updatedBy)
                    put("timestampMillis", item.timestampMillis)
                }
            )
        }
        return arr.toString()
    }

    fun decodeStatusHistory(raw: String): List<StatusHistoryEntry> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                StatusHistoryEntry(
                    status = o.optString("status", "PENDING"),
                    note = o.optString("note", ""),
                    updatedBy = o.optString("updatedBy", ""),
                    timestampMillis = o.optLong("timestampMillis", 0L)
                )
            }
        }.getOrDefault(emptyList())
    }

    fun encodeInstallationSteps(list: List<InstallationStep>): String {
        val arr = JSONArray()
        list.forEach { s ->
            arr.put(
                JSONObject().apply {
                    put("stepKey", s.stepKey)
                    put("title", s.title)
                    put("category", s.category)
                    put("state", s.state)
                    put("remarks", s.remarks)
                    put("officialRef", s.officialRef)
                    put("dateLabel", s.dateLabel)
                    put("photoSummary", s.photoSummary)
                }
            )
        }
        return arr.toString()
    }

    fun decodeInstallationSteps(raw: String): List<InstallationStep> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                InstallationStep(
                    stepKey = o.optString("stepKey", ""),
                    title = o.optString("title", ""),
                    category = o.optString("category", "INTERNAL_COMPANY"),
                    state = o.optString("state", "UPCOMING"),
                    remarks = o.optString("remarks", ""),
                    officialRef = o.optString("officialRef", ""),
                    dateLabel = o.optString("dateLabel", ""),
                    photoSummary = o.optString("photoSummary", "")
                )
            }
        }.getOrDefault(emptyList())
    }

    fun encodeSiteInspection(data: SiteInspectionData?): String? = data?.let {
        JSONObject().apply {
            put("scheduledDate", it.scheduledDate)
            put("inspectorName", it.inspectorName)
            put("shadowFreeAreaSqFt", it.shadowFreeAreaSqFt)
            put("roofCondition", it.roofCondition)
            put("feasibilityStatus", it.feasibilityStatus)
            put("notes", it.notes)
        }.toString()
    }

    fun decodeSiteInspection(raw: String): SiteInspectionData? = runCatching {
        val o = JSONObject(raw)
        SiteInspectionData(
            scheduledDate = o.optString("scheduledDate", ""),
            inspectorName = o.optString("inspectorName", ""),
            shadowFreeAreaSqFt = o.optDouble("shadowFreeAreaSqFt", 0.0),
            roofCondition = o.optString("roofCondition", ""),
            feasibilityStatus = o.optString("feasibilityStatus", "Scheduled"),
            notes = o.optString("notes", "")
        )
    }.getOrNull()

    fun encodeQuotation(data: QuotationData?): String? = data?.let {
        JSONObject().apply {
            put("systemCapacityKw", it.systemCapacityKw)
            put("totalCostInr", it.totalCostInr)
            put("subsidyEstimateInr", it.subsidyEstimateInr)
            put("netPayableInr", it.netPayableInr)
            put("validUntil", it.validUntil)
            put("notes", it.notes)
            put("accepted", it.accepted)
        }.toString()
    }

    fun decodeQuotation(raw: String): QuotationData? = runCatching {
        val o = JSONObject(raw)
        QuotationData(
            systemCapacityKw = o.optDouble("systemCapacityKw", 0.0),
            totalCostInr = o.optDouble("totalCostInr", 0.0),
            subsidyEstimateInr = o.optDouble("subsidyEstimateInr", 0.0),
            netPayableInr = o.optDouble("netPayableInr", 0.0),
            validUntil = o.optString("validUntil", ""),
            notes = o.optString("notes", ""),
            accepted = o.optBoolean("accepted", false)
        )
    }.getOrNull()

    fun encodeSchedule(data: InstallationScheduleData?): String? = data?.let {
        JSONObject().apply {
            put("scheduledDate", it.scheduledDate)
            put("teamLead", it.teamLead)
            put("contactPhone", it.contactPhone)
            put("status", it.status)
            put("notes", it.notes)
        }.toString()
    }

    fun decodeSchedule(raw: String): InstallationScheduleData? = runCatching {
        val o = JSONObject(raw)
        InstallationScheduleData(
            scheduledDate = o.optString("scheduledDate", ""),
            teamLead = o.optString("teamLead", ""),
            contactPhone = o.optString("contactPhone", ""),
            status = o.optString("status", "Scheduled"),
            notes = o.optString("notes", "")
        )
    }.getOrNull()

    fun encodeDispatch(data: MaterialDispatchData?): String? = data?.let {
        JSONObject().apply {
            put("panelBrand", it.panelBrand)
            put("inverterBrand", it.inverterBrand)
            put("dispatchDate", it.dispatchDate)
            put("trackingRef", it.trackingRef)
            put("status", it.status)
            put("notes", it.notes)
        }.toString()
    }

    fun decodeDispatch(raw: String): MaterialDispatchData? = runCatching {
        val o = JSONObject(raw)
        MaterialDispatchData(
            panelBrand = o.optString("panelBrand", ""),
            inverterBrand = o.optString("inverterBrand", ""),
            dispatchDate = o.optString("dispatchDate", ""),
            trackingRef = o.optString("trackingRef", ""),
            status = o.optString("status", "Preparing"),
            notes = o.optString("notes", "")
        )
    }.getOrNull()
}

// =========================================================================
// ROOM DAO
// =========================================================================

@Dao
interface BipsaLocalDao {
    // Profiles
    @Query("SELECT * FROM customer_profiles WHERE userId = :userId LIMIT 1")
    fun observeProfile(userId: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM customer_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getProfileById(userId: String): UserProfileEntity?

    @Query("SELECT * FROM customer_profiles ORDER BY createdAt DESC LIMIT :limit")
    fun observeAllProfiles(limit: Int): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM customer_profiles ORDER BY createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getProfilesPage(limit: Int, offset: Int): List<UserProfileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(entity: UserProfileEntity)

    @Query("DELETE FROM customer_profiles WHERE userId = :userId")
    suspend fun deleteProfile(userId: String)

    // Developer Roles
    @Query("SELECT * FROM developer_roles ORDER BY createdAt DESC")
    fun observeAllAdmins(): Flow<List<AdminRecordEntity>>

    @Query("SELECT * FROM developer_roles WHERE adminUid = :uid LIMIT 1")
    suspend fun getAdminById(uid: String): AdminRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAdmin(entity: AdminRecordEntity)

    @Query("DELETE FROM developer_roles WHERE adminUid = :uid")
    suspend fun deleteAdmin(uid: String)

    // Applications
    @Query("SELECT * FROM applications WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeCustomerApplications(userId: String): Flow<List<SolarApplicationEntity>>

    @Query("SELECT * FROM applications ORDER BY updatedAt DESC")
    fun observeAllApplications(): Flow<List<SolarApplicationEntity>>

    @Query("SELECT * FROM applications WHERE id = :appId LIMIT 1")
    suspend fun getApplicationById(appId: String): SolarApplicationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertApplication(entity: SolarApplicationEntity)

    @Query("DELETE FROM applications WHERE userId = :userId AND status = 'PENDING'")
    suspend fun deletePendingCustomerApplications(userId: String)

    // Documents
    @Query("SELECT * FROM documents WHERE applicationId = :appId ORDER BY updatedAt DESC")
    fun observeDocumentsForApp(appId: String): Flow<List<ApplicationDocumentEntity>>

    @Query("SELECT * FROM documents WHERE applicationId = :appId AND userId = :userId ORDER BY updatedAt DESC")
    fun observeCustomerDocumentsForApp(appId: String, userId: String): Flow<List<ApplicationDocumentEntity>>

    @Query("SELECT * FROM documents WHERE id = :docId LIMIT 1")
    suspend fun getDocumentById(docId: String): ApplicationDocumentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDocument(entity: ApplicationDocumentEntity)

    @Query("DELETE FROM documents WHERE userId = :userId")
    suspend fun deleteCustomerDocuments(userId: String)

    // Status History
    @Query("SELECT * FROM application_status_history WHERE applicationId = :appId ORDER BY createdAt DESC")
    fun observeStatusHistory(appId: String): Flow<List<StatusHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatusHistory(entity: StatusHistoryEntity)

    // Solar Tracking
    @Query("SELECT * FROM solar_tracking WHERE applicationId = :appId LIMIT 1")
    fun observeSolarTracking(appId: String): Flow<SolarTrackingEntity?>

    @Query("SELECT * FROM solar_tracking WHERE applicationId = :appId LIMIT 1")
    suspend fun getSolarTrackingById(appId: String): SolarTrackingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSolarTracking(entity: SolarTrackingEntity)

    @Query("DELETE FROM solar_tracking WHERE userId = :userId")
    suspend fun deleteCustomerSolarTracking(userId: String)

    // Notifications
    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeNotifications(userId: String): Flow<List<AppNotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(entity: AppNotificationEntity)

    @Query("UPDATE notifications SET read = 1 WHERE id = :notificationId")
    suspend fun markNotificationRead(notificationId: String)

    @Query("DELETE FROM notifications WHERE userId = :userId")
    suspend fun deleteCustomerNotifications(userId: String)

    // Support Requests
    @Query("SELECT * FROM support_requests WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeCustomerTickets(userId: String): Flow<List<SupportTicketEntity>>

    @Query("SELECT * FROM support_requests ORDER BY createdAt DESC")
    fun observeAllTickets(): Flow<List<SupportTicketEntity>>

    @Query("SELECT * FROM support_requests WHERE id = :ticketId LIMIT 1")
    suspend fun getTicketById(ticketId: String): SupportTicketEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTicket(entity: SupportTicketEntity)

    @Query("DELETE FROM support_requests WHERE userId = :userId")
    suspend fun deleteCustomerTickets(userId: String)

    // Activity & Audit Logs
    @Query("SELECT * FROM activity_logs WHERE customerUid = :userId ORDER BY createdAt DESC")
    fun observeCustomerActivityLogs(userId: String): Flow<List<AuditLogEntity>>

    @Query("SELECT * FROM activity_logs ORDER BY createdAt DESC")
    fun observeAllActivityLogs(): Flow<List<AuditLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(entity: AuditLogEntity)
}

@Database(
    entities = [
        UserProfileEntity::class,
        AdminRecordEntity::class,
        SolarApplicationEntity::class,
        ApplicationDocumentEntity::class,
        StatusHistoryEntity::class,
        SolarTrackingEntity::class,
        AppNotificationEntity::class,
        SupportTicketEntity::class,
        AuditLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BipsaLocalDatabase : RoomDatabase() {
    abstract fun dao(): BipsaLocalDao

    companion object {
        @Volatile
        private var INSTANCE: BipsaLocalDatabase? = null

        fun getInstance(context: Context): BipsaLocalDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BipsaLocalDatabase::class.java,
                    "bipsa_solar_local.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
