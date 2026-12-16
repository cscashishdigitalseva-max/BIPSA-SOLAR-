package com.bipsasolar.customer.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.util.Log
import com.bipsasolar.customer.model.DocumentType
import com.bipsasolar.customer.model.SyncStatus
import com.bipsasolar.customer.model.SyncUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.security.MessageDigest
import java.util.UUID

private const val SYNC_TAG = "BipsaLocalStorage"

/**
 * Tracks local Room database write status and device network availability (used for external official portals).
 */
class BipsaSyncTracker(context: Context? = null) {
    private val _syncState = MutableStateFlow(SyncUiState(status = SyncStatus.SYNCING))
    val syncState: StateFlow<SyncUiState> = _syncState.asStateFlow()

    @Volatile
    private var lastRetryAction: (suspend () -> Unit)? = null

    private var connectivityManager: ConnectivityManager? = null
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    init {
        if (context != null) {
            attachNetworkObserver(context.applicationContext)
        }
    }

    private fun attachNetworkObserver(appContext: Context) {
        try {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
            connectivityManager = cm
            val currentlyOnline = checkOnlineNow(cm)
            onNetworkChanged(currentlyOnline)

            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    onNetworkChanged(true)
                }

                override fun onLost(network: Network) {
                    onNetworkChanged(checkOnlineNow(cm))
                }

                override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                    val hasNet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    onNetworkChanged(hasNet)
                }
            }
            networkCallback = callback
            cm.registerDefaultNetworkCallback(callback)
        } catch (e: Exception) {
            Log.w(SYNC_TAG, "Network observer registration skipped: ${e.message}")
        }
    }

    private fun checkOnlineNow(cm: ConnectivityManager): Boolean {
        val active = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(active) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun onNetworkChanged(isOnline: Boolean) {
        _syncState.update { state ->
            val nextStatus = when {
                !isOnline -> SyncStatus.OFFLINE
                state.errorMessage != null -> SyncStatus.SYNC_FAILED
                state.pendingWritesCount > 0 -> SyncStatus.SYNCING
                state.lastSyncedAtMillis != null -> SyncStatus.SYNCED
                else -> SyncStatus.SYNCING
            }
            state.copy(isNetworkOnline = isOnline, status = nextStatus)
        }
    }

    fun onWriteStarted() {
        _syncState.update { state ->
            state.copy(
                status = if (state.isNetworkOnline) SyncStatus.SYNCING else SyncStatus.OFFLINE,
                pendingWritesCount = state.pendingWritesCount + 1,
                errorMessage = null,
                canRetry = false
            )
        }
    }

    fun onWriteAcknowledged() {
        lastRetryAction = null
        _syncState.update { state ->
            val remaining = (state.pendingWritesCount - 1).coerceAtLeast(0)
            state.copy(
                status = when {
                    !state.isNetworkOnline -> SyncStatus.OFFLINE
                    remaining > 0 -> SyncStatus.SYNCING
                    else -> SyncStatus.SYNCED
                },
                lastSyncedAtMillis = if (state.isNetworkOnline) System.currentTimeMillis() else state.lastSyncedAtMillis,
                pendingWritesCount = remaining,
                errorMessage = null,
                canRetry = false
            )
        }
    }

    fun onLocalReady() {
        _syncState.update { state ->
            if (state.status == SyncStatus.SYNC_FAILED || !state.isNetworkOnline) {
                state
            } else {
                state.copy(
                    status = SyncStatus.SYNCED,
                    lastSyncedAtMillis = System.currentTimeMillis(),
                    pendingWritesCount = 0
                )
            }
        }
    }

    fun onWriteFailed(reason: String, retryAction: (suspend () -> Unit)? = null) {
        lastRetryAction = retryAction
        _syncState.update { state ->
            val remaining = (state.pendingWritesCount - 1).coerceAtLeast(0)
            state.copy(
                status = SyncStatus.SYNC_FAILED,
                pendingWritesCount = remaining,
                errorMessage = reason,
                canRetry = retryAction != null
            )
        }
    }

    suspend fun retryLastFailedWrite(): Boolean {
        val action = lastRetryAction ?: return false
        action()
        return true
    }

    fun detach() {
        try {
            val cm = connectivityManager
            val cb = networkCallback
            if (cm != null && cb != null) {
                cm.unregisterNetworkCallback(cb)
            }
        } catch (_: Exception) {
        } finally {
            connectivityManager = null
            networkCallback = null
        }
    }
}

object SyncIdempotency {
    fun generateClientSubmissionId(userId: String): String {
        val safeUid = userId.replace(Regex("[^a-zA-Z0-9]"), "").take(10).ifBlank { "usr" }
        val suffix = UUID.randomUUID().toString().replace("-", "").take(14)
        return "app_${safeUid}_$suffix"
    }

    fun documentRecordId(applicationId: String, docType: DocumentType): String {
        val safeApp = applicationId.replace(Regex("[^a-zA-Z0-9_\\-]"), "").take(64)
        return if (docType == DocumentType.WORK_PHOTO || docType == DocumentType.SITE_REPORT) {
            "${safeApp}_${docType.name.lowercase()}_${System.currentTimeMillis()}"
        } else {
            "${safeApp}_${docType.name.lowercase()}"
        }
    }

    fun privateStoragePath(userId: String, applicationId: String, docType: DocumentType, fileName: String): String {
        val safeUid = userId.replace(Regex("[^a-zA-Z0-9_\\-]"), "").take(64).ifBlank { "user" }
        val safeApp = applicationId.replace(Regex("[^a-zA-Z0-9_\\-]"), "").take(64).ifBlank { "app" }
        val ext = fileName.substringAfterLast('.', "bin").replace(Regex("[^a-zA-Z0-9]"), "").take(8).ifBlank { "bin" }
        val fileKey = "${docType.name.lowercase()}_${System.currentTimeMillis()}.$ext"
        return "customer_documents/$safeUid/$safeApp/$fileKey"
    }

    fun sha256Hex(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
