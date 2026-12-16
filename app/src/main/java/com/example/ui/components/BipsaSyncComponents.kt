package com.bipsasolar.customer.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bipsasolar.customer.model.BrandIdentity
import com.bipsasolar.customer.model.SyncStatus
import com.bipsasolar.customer.model.SyncUiState
import com.bipsasolar.customer.ui.theme.BipsaTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun formatSyncClock(millis: Long?): String {
    if (millis == null || millis <= 0L) return "Ready on device"
    return SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date(millis))
}

/**
 * Consistent local storage & connectivity indicator shared across both BIPSA SOLAR Customer App
 * and Developer Admin Console.
 */
@Composable
fun BipsaSyncStatusBanner(
    syncState: SyncUiState,
    onRetry: () -> Unit,
    onForceSync: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = BipsaTheme.extended
    val (accent, container, title, subtitle) = when (syncState.status) {
        SyncStatus.SYNCED -> Quad(
            ext.approved,
            ext.approvedContainer.copy(alpha = 0.55f),
            "Saved · On-Device Storage",
            "Last local update: ${formatSyncClock(syncState.lastSyncedAtMillis)}"
        )
        SyncStatus.SYNCING -> Quad(
            ext.skyBlue,
            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
            if (syncState.pendingWritesCount > 0) {
                "Saving (${syncState.pendingWritesCount} pending)..."
            } else {
                "Updating Local Database..."
            },
            "Shared live Room SQLite database for Customer & Developer views"
        )
        SyncStatus.OFFLINE -> Quad(
            ext.pending,
            ext.pendingContainer.copy(alpha = 0.6f),
            "Offline · On-Device Mode Active",
            "All applications & records work offline; internet needed only for external portals"
        )
        SyncStatus.SYNC_FAILED -> Quad(
            ext.rejected,
            ext.rejectedContainer.copy(alpha = 0.65f),
            "Storage Write Failed",
            syncState.errorMessage ?: "Could not write to local database. Tap Retry."
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("sync_status_banner"),
        shape = RoundedCornerShape(16.dp),
        color = container,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                when (syncState.status) {
                    SyncStatus.SYNCING -> CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = accent,
                        strokeWidth = 2.dp
                    )
                    SyncStatus.SYNCED -> Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Saved Locally",
                        tint = accent,
                        modifier = Modifier.size(19.dp)
                    )
                    SyncStatus.OFFLINE -> Icon(
                        imageVector = Icons.Filled.CloudOff,
                        contentDescription = "Offline Mode",
                        tint = accent,
                        modifier = Modifier.size(19.dp)
                    )
                    SyncStatus.SYNC_FAILED -> Icon(
                        imageVector = Icons.Filled.ErrorOutline,
                        contentDescription = "Storage Error",
                        tint = accent,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (syncState.status == SyncStatus.SYNC_FAILED) {
                FilledTonalButton(
                    onClick = onRetry,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = accent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("sync_retry_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Retry", style = MaterialTheme.typography.labelMedium)
                }
            } else {
                IconButton(
                    onClick = onForceSync,
                    modifier = Modifier.testTag("sync_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Refresh Local Storage",
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

/**
 * Transparent documentation of On-Device Room SQLite Storage, Document Export,
 * and Local Data Governance for BIPSA SOLAR.
 */
@Composable
fun CloudSyncAndRecoveryGuideCard(
    isDeveloperView: Boolean,
    modifier: Modifier = Modifier
) {
    val ext = BipsaTheme.extended
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cloud_sync_recovery_guide_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BipsaSectionHeader(
                title = if (isDeveloperView) "Local Storage & Data Governance" else "On-Device Storage & Data Safety",
                icon = Icons.Filled.Storage
            )

            GuideRow(
                icon = Icons.Filled.CheckCircle,
                accent = ext.approved,
                title = "Instant On-Device Persistence",
                body = "Your profile, solar applications, document verification status, installation tracking, quotations, and notifications are stored privately on this device in a Room SQLite database (${BrandIdentity.REGISTERED_BUSINESS_NAME}). Changes made in Customer or Developer views appear immediately without requiring cloud sign-in."
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            GuideRow(
                icon = Icons.Filled.FolderShared,
                accent = ext.skyBlue,
                title = "Private Documents & PDF/ZIP Export",
                body = "Uploaded KYC documents and site reports keep SHA-256 verification metadata and app-private references locally. Use the PDF Summary and ZIP Application Dossier export tools anytime to archive or share official copies."
            )

            if (isDeveloperView) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                GuideRow(
                    icon = Icons.Filled.Shield,
                    accent = ext.solarGreen,
                    title = "Backup & Device Storage Notice",
                    body = "Because all data is stored locally on this Android device without external cloud backends, clearing app data or uninstalling the app will erase local records. Export important application dossiers as PDF/ZIP before resetting the device."
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                GuideRow(
                    icon = Icons.Filled.Security,
                    accent = ext.deepForest,
                    title = "Role-Based Access & Conflict Safety",
                    body = "Developer roles (Super Admin, Document Verifier, Operations, Support) and immutable local audit logs are stored in Room SQLite. Submissions use deterministic IDs to prevent duplicate records."
                )
            }
        }
    }
}

@Composable
private fun GuideRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    body: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
