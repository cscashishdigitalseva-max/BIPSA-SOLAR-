package com.bipsasolar.customer.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bipsasolar.customer.data.BipsaRepository
import com.bipsasolar.customer.data.StagedDocumentUpload
import com.bipsasolar.customer.data.SyncIdempotency
import com.bipsasolar.customer.model.AdminRecord
import com.bipsasolar.customer.model.AppNotification
import com.bipsasolar.customer.model.ApplicationDocument
import com.bipsasolar.customer.model.ApplicationStatus
import com.bipsasolar.customer.model.ApplicationStatusHistoryRecord
import com.bipsasolar.customer.model.AuditLog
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
import com.bipsasolar.customer.model.SupportTicket
import com.bipsasolar.customer.model.SyncUiState
import com.bipsasolar.customer.model.SystemType
import com.bipsasolar.customer.model.TicketStatus
import com.bipsasolar.customer.model.UserProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

private const val STOP_TIMEOUT = 5000L

private fun friendlyStorageMessage(error: Throwable, fallback: String): String =
    error.message?.takeIf { it.isNotBlank() } ?: fallback

private fun <T> Flow<T>.toSafeUiState(
    tag: String,
    fallbackError: String,
    scope: kotlinx.coroutines.CoroutineScope
): StateFlow<UiState<T>> =
    map<T, UiState<T>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(tag, fallbackError, error)
            emit(UiState.Error(friendlyStorageMessage(error, fallbackError)))
        }
        .stateIn(
            scope = scope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT),
            initialValue = UiState.Loading
        )

data class ApplicationPrefill(
    val systemType: SystemType = SystemType.ON_GRID,
    val proposedCapacityKw: Double = 3.0,
    val label: String = ""
)

@OptIn(ExperimentalCoroutinesApi::class)
class CustomerViewModel(
    private val repository: BipsaRepository,
    val currentUserId: String,
    private val initialName: String,
    private val initialEmail: String,
    private val initialPhotoUrl: String?
) : ViewModel() {

    val syncState: StateFlow<SyncUiState> = repository.syncState

    private val _developerRole = MutableStateFlow<DeveloperRoleType?>(null)
    val developerRole: StateFlow<DeveloperRoleType?> = _developerRole.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _selectedAppId = MutableStateFlow<String?>(null)
    val selectedAppId: StateFlow<String?> = _selectedAppId.asStateFlow()

    private val _prefill = MutableStateFlow(ApplicationPrefill())
    val prefill: StateFlow<ApplicationPrefill> = _prefill.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toSafeUiState("CustomerVM", "Unable to load profile", viewModelScope)

    val applicationsState: StateFlow<UiState<List<SolarApplication>>> =
        repository.observeCustomerApplications(currentUserId)
            .toSafeUiState("CustomerVM", "Unable to load applications", viewModelScope)

    val notificationsState: StateFlow<UiState<List<AppNotification>>> =
        repository.observeNotifications(currentUserId)
            .toSafeUiState("CustomerVM", "Unable to load notifications", viewModelScope)

    val ticketsState: StateFlow<UiState<List<SupportTicket>>> =
        repository.observeCustomerSupportTickets(currentUserId)
            .toSafeUiState("CustomerVM", "Unable to load support requests", viewModelScope)

    val customerActivityLogsState: StateFlow<UiState<List<AuditLog>>> =
        repository.observeCustomerActivityLogs(currentUserId)
            .toSafeUiState("CustomerVM", "Unable to load activity log", viewModelScope)

    val selectedAppDocumentsState: StateFlow<UiState<List<ApplicationDocument>>> =
        _selectedAppId.flatMapLatest { appId ->
            if (appId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repository.observeApplicationDocuments(appId, currentUserId, isAdminView = false)
            }
        }.toSafeUiState("CustomerVM", "Unable to load application documents", viewModelScope)

    val selectedAppTrackingState: StateFlow<UiState<SolarTrackingRecord?>> =
        _selectedAppId.flatMapLatest { appId ->
            if (appId.isNullOrBlank()) {
                flowOf(null)
            } else {
                repository.observeSolarTracking(appId, currentUserId)
            }
        }.toSafeUiState("CustomerVM", "Unable to load installation tracking", viewModelScope)

    val selectedAppStatusHistoryState: StateFlow<UiState<List<ApplicationStatusHistoryRecord>>> =
        _selectedAppId.flatMapLatest { appId ->
            if (appId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repository.observeApplicationStatusHistory(appId, currentUserId, isDeveloperView = false)
            }
        }.toSafeUiState("CustomerVM", "Unable to load status history", viewModelScope)

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(initialName, initialEmail, initialPhotoUrl)
            val role = repository.checkDeveloperRole()
            _developerRole.value = role
            _isAdmin.value = role != null
        }
    }

    override fun onCleared() {
        repository.syncTracker.detach()
        super.onCleared()
    }

    fun retrySync() {
        viewModelScope.launch {
            val retried = repository.syncTracker.retryLastFailedWrite()
            if (!retried) {
                val res = repository.forceSyncCheck()
                res.onFailure {
                    _feedbackMessage.value = friendlyStorageMessage(it, "Unable to refresh local storage.")
                }
            }
        }
    }

    fun forceSync() {
        viewModelScope.launch {
            val res = repository.forceSyncCheck()
            _feedbackMessage.value = res.fold(
                onSuccess = { "Local database is up to date." },
                onFailure = { friendlyStorageMessage(it, "Unable to verify local database.") }
            )
        }
    }

    fun selectApplication(applicationId: String?) {
        _selectedAppId.value = applicationId
    }

    fun setApplicationPrefill(systemType: SystemType, capacityKw: Double, label: String = "") {
        _prefill.value = ApplicationPrefill(systemType, capacityKw, label)
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun showFeedback(message: String) {
        _feedbackMessage.value = message
    }

    fun saveProfile(
        fullName: String,
        phone: String,
        address: String,
        district: String,
        state: String,
        pincode: String,
        consumerNumber: String,
        notificationsEnabled: Boolean
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val currentRevision = (profileState.value as? UiState.Success)?.data?.revision
            val res = repository.updateUserProfile(
                fullName = fullName,
                phone = phone,
                address = address,
                district = district,
                state = state,
                pincode = pincode,
                consumerNumber = consumerNumber,
                notificationsEnabled = notificationsEnabled,
                expectedRevision = currentRevision
            )
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = { "Customer profile saved locally." },
                onFailure = { friendlyStorageMessage(it, "Failed to update profile.") }
            )
        }
    }

    fun submitSolarApplication(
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
        clientSubmissionId: String = SyncIdempotency.generateClientSubmissionId(currentUserId),
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitApplication(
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
                signatureName = signatureName,
                signatureSigned = signatureSigned,
                stagedDocuments = stagedDocuments,
                clientSubmissionId = clientSubmissionId
            )
            _isBusy.value = false
            res.fold(
                onSuccess = { newId ->
                    _selectedAppId.value = newId
                    _feedbackMessage.value = "Solar application submitted and saved locally!"
                    onSuccess(newId)
                },
                onFailure = { err ->
                    _feedbackMessage.value = friendlyStorageMessage(err, "Application submission failed.")
                }
            )
        }
    }

    fun uploadDocument(
        applicationId: String,
        docType: DocumentType,
        fileName: String,
        mimeType: String,
        sizeBytes: Long,
        thumbnailBase64: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.uploadOrReplaceDocument(
                applicationId = applicationId,
                targetUserId = currentUserId,
                docType = docType,
                fileName = fileName,
                mimeType = mimeType,
                sizeBytes = sizeBytes,
                thumbnailBase64 = thumbnailBase64,
                isAdminUpload = false
            )
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = { "${docType.displayLabel} saved locally." },
                onFailure = { friendlyStorageMessage(it, "Upload failed.") }
            )
        }
    }

    fun resubmitAfterReupload(application: SolarApplication) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.resubmitApplicationAfterReupload(application)
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = { "Application resubmitted for review." },
                onFailure = { friendlyStorageMessage(it, "Could not resubmit application.") }
            )
        }
    }

    fun acceptQuotation(application: SolarApplication) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.acceptQuotation(application)
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = { "Quotation accepted! BIPSA SOLAR team will proceed with scheduling." },
                onFailure = { friendlyStorageMessage(it, "Failed to accept quotation.") }
            )
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    fun submitSupportTicket(subject: String, category: String, message: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createSupportTicket(subject, category, message)
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _feedbackMessage.value = "Support request saved for BIPSA SOLAR team."
                    onDone()
                },
                onFailure = {
                    _feedbackMessage.value = friendlyStorageMessage(it, "Failed to submit support ticket.")
                }
            )
        }
    }

    fun deleteAccount(onDeleted: () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.deleteCustomerAccountData()
            _isBusy.value = false
            res.fold(
                onSuccess = {
                    _feedbackMessage.value = "Local account data deleted."
                    onDeleted()
                },
                onFailure = {
                    _feedbackMessage.value = friendlyStorageMessage(
                        it,
                        "Unable to delete local account data right now."
                    )
                }
            )
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class DeveloperViewModel(
    private val repository: BipsaRepository,
    val adminUid: String
) : ViewModel() {

    val syncState: StateFlow<SyncUiState> = repository.syncState

    private val _selectedAppId = MutableStateFlow<String?>(null)
    val selectedAppId: StateFlow<String?> = _selectedAppId.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    // Offset-based pagination state for large customer lists in Room
    private val _extraCustomers = MutableStateFlow<List<UserProfile>>(emptyList())
    private val _hasMoreCustomers = MutableStateFlow(true)
    val hasMoreCustomers: StateFlow<Boolean> = _hasMoreCustomers.asStateFlow()

    private val _isLoadingMoreCustomers = MutableStateFlow(false)
    val isLoadingMoreCustomers: StateFlow<Boolean> = _isLoadingMoreCustomers.asStateFlow()

    private var nextCustomerOffset: Int = 50

    val allApplicationsState: StateFlow<UiState<List<SolarApplication>>> =
        repository.observeAllApplications(adminUid)
            .toSafeUiState("DevVM", "Unable to load all applications", viewModelScope)

    val allCustomersState: StateFlow<UiState<List<UserProfile>>> =
        combine(
            repository.observeAllCustomers(adminUid, limitCount = 50),
            _extraCustomers
        ) { liveFirstPage, extraPages ->
            val byId = LinkedHashMap<String, UserProfile>()
            liveFirstPage.forEach { byId[it.id.ifBlank { it.userId }] = it }
            extraPages.forEach { keyItem ->
                val k = keyItem.id.ifBlank { keyItem.userId }
                if (!byId.containsKey(k)) byId[k] = keyItem
            }
            byId.values.toList()
        }.toSafeUiState("DevVM", "Unable to load customers", viewModelScope)

    val auditLogsState: StateFlow<UiState<List<AuditLog>>> =
        repository.observeAllAuditLogs(adminUid)
            .toSafeUiState("DevVM", "Unable to load audit logs", viewModelScope)

    val supportTicketsState: StateFlow<UiState<List<SupportTicket>>> =
        repository.observeAllSupportTickets(adminUid)
            .toSafeUiState("DevVM", "Unable to load support tickets", viewModelScope)

    val adminsState: StateFlow<UiState<List<AdminRecord>>> =
        repository.observeAllAdmins(adminUid)
            .toSafeUiState("DevVM", "Unable to load developer roles", viewModelScope)

    val selectedAppDocumentsState: StateFlow<UiState<List<ApplicationDocument>>> =
        _selectedAppId.flatMapLatest { appId ->
            if (appId.isNullOrBlank()) {
                flowOf(emptyList())
            } else {
                repository.observeApplicationDocuments(appId, adminUid, isAdminView = true)
            }
        }.toSafeUiState("DevVM", "Unable to load documents", viewModelScope)

    override fun onCleared() {
        repository.syncTracker.detach()
        super.onCleared()
    }

    fun retrySync() {
        viewModelScope.launch {
            val retried = repository.syncTracker.retryLastFailedWrite()
            if (!retried) {
                val res = repository.forceSyncCheck()
                res.onFailure {
                    _feedbackMessage.value = friendlyStorageMessage(it, "Unable to refresh local storage.")
                }
            }
        }
    }

    fun forceSync() {
        viewModelScope.launch {
            val res = repository.forceSyncCheck()
            _feedbackMessage.value = res.fold(
                onSuccess = { "Developer console refreshed from local Room database." },
                onFailure = { friendlyStorageMessage(it, "Unable to verify local storage.") }
            )
        }
    }

    fun loadMoreCustomers() {
        if (_isLoadingMoreCustomers.value || !_hasMoreCustomers.value) return
        viewModelScope.launch {
            _isLoadingMoreCustomers.value = true
            val nextPage = repository.loadCustomersPage(pageSize = 25, offset = nextCustomerOffset)
            nextPage.onSuccess { page ->
                nextCustomerOffset = page.nextOffset
                _hasMoreCustomers.value = page.hasMore
                _extraCustomers.value = _extraCustomers.value + page.items
            }.onFailure { err ->
                _feedbackMessage.value = friendlyStorageMessage(err, "Failed to load more customers.")
            }
            _isLoadingMoreCustomers.value = false
        }
    }

    fun selectApplication(appId: String?) {
        _selectedAppId.value = appId
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun showFeedback(msg: String) {
        _feedbackMessage.value = msg
    }

    fun updateApplicationStatus(
        application: SolarApplication,
        newStatus: ApplicationStatus,
        remarks: String,
        reuploadNote: String = application.reuploadNote,
        officialRef: String = application.officialRefNumber
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminUpdateApplicationStatus(application, newStatus, remarks, reuploadNote, officialRef)
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = { "${application.applicationCode} updated to ${newStatus.displayLabel}." },
                onFailure = { friendlyStorageMessage(it, "Status update failed.") }
            )
        }
    }

    fun verifyDocument(
        application: SolarApplication,
        document: ApplicationDocument,
        status: DocVerificationStatus,
        remarks: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminVerifyDocument(application, document, status, remarks)
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = { "${document.parsedDocType.displayLabel} marked ${status.displayLabel}." },
                onFailure = { friendlyStorageMessage(it, "Verification update failed.") }
            )
        }
    }

    fun uploadWorkAsset(
        application: SolarApplication,
        docType: DocumentType,
        fileName: String,
        mimeType: String,
        sizeBytes: Long,
        thumbnailBase64: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.uploadOrReplaceDocument(
                applicationId = application.id,
                targetUserId = application.userId,
                docType = docType,
                fileName = fileName,
                mimeType = mimeType,
                sizeBytes = sizeBytes,
                thumbnailBase64 = thumbnailBase64,
                isAdminUpload = true
            )
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = { "${docType.displayLabel} saved to ${application.applicationCode}." },
                onFailure = { friendlyStorageMessage(it, "Upload failed.") }
            )
        }
    }

    fun updateInstallationSteps(
        application: SolarApplication,
        steps: List<InstallationStep>,
        officialRefNumber: String
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminUpdateInstallationSteps(application, steps, officialRefNumber)
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = { "Installation tracking saved and customer notified." },
                onFailure = { friendlyStorageMessage(it, "Failed to update tracking.") }
            )
        }
    }

    fun saveSiteInspection(application: SolarApplication, data: SiteInspectionData) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminSaveSiteInspection(application, data)
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = { "Site inspection record saved." },
                onFailure = { friendlyStorageMessage(it, "Failed to save inspection.") }
            )
        }
    }

    fun saveQuotation(application: SolarApplication, data: QuotationData) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminSaveQuotation(application, data)
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = { "Quotation issued and sent to customer." },
                onFailure = { friendlyStorageMessage(it, "Failed to save quotation.") }
            )
        }
    }

    fun saveSchedule(application: SolarApplication, data: InstallationScheduleData) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminSaveInstallationSchedule(application, data)
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = { "Installation schedule saved." },
                onFailure = { friendlyStorageMessage(it, "Failed to save schedule.") }
            )
        }
    }

    fun saveDispatch(application: SolarApplication, data: MaterialDispatchData) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminSaveMaterialDispatch(application, data)
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = { "Material dispatch details updated." },
                onFailure = { friendlyStorageMessage(it, "Failed to save dispatch.") }
            )
        }
    }

    fun sendCustomerNotification(
        targetUserId: String,
        title: String,
        body: String,
        category: NotificationCategory,
        applicationId: String? = null
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminSendNotification(targetUserId, title, body, category, applicationId)
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = { "Notification sent to customer." },
                onFailure = { friendlyStorageMessage(it, "Failed to send notification.") }
            )
        }
    }

    fun replySupportTicket(ticket: SupportTicket, status: TicketStatus, reply: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminReplySupportTicket(ticket, status, reply)
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = { "Ticket updated and customer notified." },
                onFailure = { friendlyStorageMessage(it, "Failed to update ticket.") }
            )
        }
    }

    fun addAdmin(
        uid: String,
        email: String,
        name: String,
        role: DeveloperRoleType = DeveloperRoleType.SUPER_ADMIN
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminAddAdminRecord(uid, email, name, role)
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = { "Granted ${role.displayLabel} access." },
                onFailure = { friendlyStorageMessage(it, "Failed to grant developer role.") }
            )
        }
    }

    fun removeAdmin(uid: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.adminRemoveAdminRecord(uid)
            _isBusy.value = false
            _feedbackMessage.value = res.fold(
                onSuccess = { "Developer role revoked." },
                onFailure = { friendlyStorageMessage(it, "Failed to revoke developer role.") }
            )
        }
    }
}
