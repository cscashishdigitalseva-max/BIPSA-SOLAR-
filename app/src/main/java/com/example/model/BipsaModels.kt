package com.bipsasolar.customer.model

enum class SyncStatus(val label: String) {
    SYNCED("Saved Locally"),
    SYNCING("Saving"),
    OFFLINE("Offline"),
    SYNC_FAILED("Save Failed")
}

data class SyncUiState(
    val status: SyncStatus = SyncStatus.SYNCED,
    val lastSyncedAtMillis: Long? = null,
    val pendingWritesCount: Int = 0,
    val isNetworkOnline: Boolean = true,
    val errorMessage: String? = null,
    val canRetry: Boolean = false
)

enum class DeveloperRoleType(val displayLabel: String) {
    SUPER_ADMIN("Super Admin"),
    VERIFIER("Document Verifier"),
    OPERATIONS("Solar Operations"),
    SUPPORT("Customer Support");

    companion object {
        fun fromRaw(raw: String?): DeveloperRoleType =
            entries.firstOrNull { it.name == raw } ?: VERIFIER
    }
}

enum class ApplicationStatus(val displayLabel: String) {
    PENDING("Pending"),
    UNDER_REVIEW("Under Review"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    REUPLOAD_REQUIRED("Re-upload Required"),
    COMPLETED("Completed");

    companion object {
        fun fromRaw(raw: String?): ApplicationStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class SystemType(val displayLabel: String) {
    ON_GRID("On-Grid Rooftop"),
    OFF_GRID("Off-Grid Solar"),
    HYBRID("Hybrid + Battery"),
    AGRI_PUMP("Solar Agri Pump");

    companion object {
        fun fromRaw(raw: String?): SystemType =
            entries.firstOrNull { it.name == raw } ?: ON_GRID
    }
}

enum class DocumentType(val displayLabel: String, val helperHint: String, val requiredForCustomer: Boolean) {
    AADHAAR("Aadhaar Card (Front)", "Front side photo or complete Aadhaar PDF", true),
    AADHAAR_BACK("Aadhaar Card (Back)", "Back side photo of Aadhaar Card (address side)", false),
    PAN("PAN Card", "Clear photo or PDF of applicant PAN Card", true),
    ELECTRICITY_BILL("Electricity Bill", "Recent bill showing consumer number (photo or PDF)", true),
    BANK_PASSBOOK("Bank Passbook / Cancelled Cheque", "Account holder name & IFSC visible", true),
    SIGNATURE("Applicant Signature", "Digital canvas signature or clear scanned photo/PDF", true),
    SUPPORTING_DOC("Other Supporting Document", "Land record, NOC, subsidy proof, or additional page", false),
    WORK_PHOTO("Installation Work Photo", "On-site solar mounting & wiring photo", false),
    SITE_REPORT("Site / Commissioning Report", "Technical survey or completion report", false);

    val supportsFrontBackHint: Boolean
        get() = this == AADHAAR || this == AADHAAR_BACK || this == SUPPORTING_DOC

    companion object {
        val customerRequiredDocs: List<DocumentType> =
            listOf(AADHAAR, PAN, ELECTRICITY_BILL, BANK_PASSBOOK, SIGNATURE)

        val customerFormKycDocs: List<DocumentType> =
            listOf(AADHAAR, AADHAAR_BACK, PAN, ELECTRICITY_BILL, BANK_PASSBOOK, SUPPORTING_DOC)

        val customerUploadDocs: List<DocumentType> =
            listOf(AADHAAR, AADHAAR_BACK, PAN, ELECTRICITY_BILL, BANK_PASSBOOK, SIGNATURE, SUPPORTING_DOC)

        fun fromRaw(raw: String?): DocumentType =
            entries.firstOrNull { it.name == raw } ?: AADHAAR
    }
}

enum class DocVerificationStatus(val displayLabel: String) {
    UPLOADED("Uploaded"),
    VERIFIED("Verified"),
    REJECTED("Rejected"),
    REUPLOAD_REQUIRED("Re-upload Required");

    companion object {
        fun fromRaw(raw: String?): DocVerificationStatus =
            entries.firstOrNull { it.name == raw } ?: UPLOADED
    }
}

enum class NotificationCategory(val displayLabel: String) {
    STATUS("Application Status"),
    DOCUMENT("Document Verification"),
    INSTALLATION("Installation Tracking"),
    QUOTATION("Quotation & Billing"),
    SYSTEM("BIPSA SOLAR Info");

    companion object {
        fun fromRaw(raw: String?): NotificationCategory =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

enum class StepCategory(val displayLabel: String) {
    INTERNAL_COMPANY("BIPSA SOLAR Internal Progress"),
    OFFICIAL_DISCOM("Official DISCOM / External Portal");

    companion object {
        fun fromRaw(raw: String?): StepCategory =
            entries.firstOrNull { it.name == raw } ?: INTERNAL_COMPANY
    }
}

enum class StepProgressState(val displayLabel: String) {
    COMPLETED("Completed"),
    CURRENT("In Progress"),
    UPCOMING("Upcoming");

    companion object {
        fun fromRaw(raw: String?): StepProgressState =
            entries.firstOrNull { it.name == raw } ?: UPCOMING
    }
}

enum class TicketStatus(val displayLabel: String) {
    OPEN("Open"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved");

    companion object {
        fun fromRaw(raw: String?): TicketStatus =
            entries.firstOrNull { it.name == raw } ?: OPEN
    }
}

data class UserProfile(
    val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val district: String = "",
    val state: String = "",
    val pincode: String = "",
    val consumerNumber: String = "",
    val photoUrl: String? = null,
    val notificationsEnabled: Boolean = true,
    val revision: Long = 1L,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

data class AdminRecord(
    val id: String = "",
    val adminUid: String = "",
    val email: String = "",
    val displayName: String = "",
    val role: String = DeveloperRoleType.SUPER_ADMIN.name,
    val addedBy: String = "",
    val createdAt: Long? = null
) {
    val parsedRole: DeveloperRoleType get() = DeveloperRoleType.fromRaw(role)
}

data class StatusHistoryEntry(
    val status: String = ApplicationStatus.PENDING.name,
    val note: String = "",
    val updatedBy: String = "",
    val timestampMillis: Long = 0L
)

data class ApplicationStatusHistoryRecord(
    val id: String = "",
    val applicationId: String = "",
    val userId: String = "",
    val status: String = ApplicationStatus.PENDING.name,
    val note: String = "",
    val updatedBy: String = "",
    val actorRole: String = "CUSTOMER",
    val createdAt: Long? = null
)

data class InstallationStep(
    val stepKey: String = "",
    val title: String = "",
    val category: String = StepCategory.INTERNAL_COMPANY.name,
    val state: String = StepProgressState.UPCOMING.name,
    val remarks: String = "",
    val officialRef: String = "",
    val dateLabel: String = "",
    val photoSummary: String = ""
)

data class SolarTrackingRecord(
    val id: String = "",
    val applicationId: String = "",
    val userId: String = "",
    val officialRefNumber: String = "",
    val steps: List<InstallationStep> = emptyList(),
    val updatedBy: String = "",
    val revision: Long = 1L,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)

data class SiteInspectionData(
    val scheduledDate: String = "",
    val inspectorName: String = "",
    val shadowFreeAreaSqFt: Double = 0.0,
    val roofCondition: String = "",
    val feasibilityStatus: String = "Scheduled",
    val notes: String = ""
)

data class QuotationData(
    val systemCapacityKw: Double = 0.0,
    val totalCostInr: Double = 0.0,
    val subsidyEstimateInr: Double = 0.0,
    val netPayableInr: Double = 0.0,
    val validUntil: String = "",
    val notes: String = "",
    val accepted: Boolean = false
)

data class InstallationScheduleData(
    val scheduledDate: String = "",
    val teamLead: String = "",
    val contactPhone: String = "",
    val status: String = "Scheduled",
    val notes: String = ""
)

data class MaterialDispatchData(
    val panelBrand: String = "",
    val inverterBrand: String = "",
    val dispatchDate: String = "",
    val trackingRef: String = "",
    val status: String = "Preparing",
    val notes: String = ""
)

data class SolarApplication(
    val id: String = "",
    val userId: String = "",
    val clientSubmissionId: String = "",
    val applicationCode: String = "",
    val applicantName: String = "",
    val fatherOrSpouseName: String = "",
    val phone: String = "",
    val email: String = "",
    val addressLine: String = "",
    val villageOrCity: String = "",
    val district: String = "",
    val state: String = "",
    val pincode: String = "",
    val consumerNumber: String = "",
    val sanctionedLoadKw: Double = 2.0,
    val proposedCapacityKw: Double = 3.0,
    val systemType: String = SystemType.ON_GRID.name,
    val roofType: String = "RCC Concrete Roof",
    val status: String = ApplicationStatus.PENDING.name,
    val developerRemarks: String = "",
    val reuploadNote: String = "",
    val officialRefNumber: String = "",
    val signatureName: String = "",
    val signatureSigned: Boolean = false,
    val statusHistory: List<StatusHistoryEntry> = emptyList(),
    val installationSteps: List<InstallationStep> = emptyList(),
    val siteInspection: SiteInspectionData? = null,
    val quotation: QuotationData? = null,
    val installationSchedule: InstallationScheduleData? = null,
    val materialDispatch: MaterialDispatchData? = null,
    val revision: Long = 1L,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
) {
    val parsedStatus: ApplicationStatus get() = ApplicationStatus.fromRaw(status)
    val parsedSystemType: SystemType get() = SystemType.fromRaw(systemType)
}

data class ApplicationDocument(
    val id: String = "",
    val userId: String = "",
    val applicationId: String = "",
    val docType: String = DocumentType.AADHAAR.name,
    val fileName: String = "",
    val mimeType: String = "image/jpeg",
    val sizeBytes: Long = 0L,
    val storagePath: String = "",
    val sha256Checksum: String = "",
    val thumbnailBase64: String = "",
    val verificationStatus: String = DocVerificationStatus.UPLOADED.name,
    val reviewerRemarks: String = "",
    val revision: Long = 1L,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
) {
    val parsedDocType: DocumentType get() = DocumentType.fromRaw(docType)
    val parsedVerificationStatus: DocVerificationStatus get() = DocVerificationStatus.fromRaw(verificationStatus)
}

data class AppNotification(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = NotificationCategory.SYSTEM.name,
    val applicationId: String? = null,
    val read: Boolean = false,
    val createdAt: Long? = null
) {
    val parsedCategory: NotificationCategory get() = NotificationCategory.fromRaw(category)
}

data class AuditLog(
    val id: String = "",
    val actorUid: String = "",
    val actorEmail: String = "",
    val actorRole: String = "DEVELOPER",
    val customerUid: String = "",
    val action: String = "",
    val targetType: String = "",
    val targetId: String = "",
    val summary: String = "",
    val createdAt: Long? = null
)

data class SupportTicket(
    val id: String = "",
    val userId: String = "",
    val subject: String = "",
    val message: String = "",
    val category: String = "General",
    val status: String = TicketStatus.OPEN.name,
    val adminReply: String = "",
    val revision: Long = 1L,
    val createdAt: Long? = null,
    val updatedAt: Long? = null
) {
    val parsedStatus: TicketStatus get() = TicketStatus.fromRaw(status)
}
