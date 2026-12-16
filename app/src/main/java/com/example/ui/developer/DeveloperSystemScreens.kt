package com.bipsasolar.customer.ui.developer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bipsasolar.customer.model.AdminRecord
import com.bipsasolar.customer.model.AuditLog
import com.bipsasolar.customer.model.BrandIdentity
import com.bipsasolar.customer.model.DeveloperRoleType
import com.bipsasolar.customer.model.NotificationCategory
import com.bipsasolar.customer.model.SupportTicket
import com.bipsasolar.customer.model.SyncUiState
import com.bipsasolar.customer.model.TicketStatus
import com.bipsasolar.customer.model.UserProfile
import com.bipsasolar.customer.ui.components.BipsaBrandGradientBanner
import com.bipsasolar.customer.ui.components.BipsaEmptyStateCard
import com.bipsasolar.customer.ui.components.BipsaErrorStateCard
import com.bipsasolar.customer.ui.components.BipsaIdentityFooterCard
import com.bipsasolar.customer.ui.components.BipsaLoadingState
import com.bipsasolar.customer.ui.components.BipsaSectionHeader
import com.bipsasolar.customer.ui.components.BipsaSyncStatusBanner
import com.bipsasolar.customer.ui.components.BipsaTopBar
import com.bipsasolar.customer.ui.components.CloudSyncAndRecoveryGuideCard
import com.bipsasolar.customer.ui.components.formatTimestamp
import com.bipsasolar.customer.ui.theme.AppThemeMode
import com.bipsasolar.customer.viewmodel.UiState

@Composable
fun DeveloperNotificationsScreen(
    customersState: UiState<List<UserProfile>>,
    ticketsState: UiState<List<SupportTicket>>,
    preselectedCustomerUid: String?,
    isBusy: Boolean,
    onSendNotification: (String, String, String, NotificationCategory) -> Unit,
    onReplyTicket: (SupportTicket, TicketStatus, String) -> Unit,
    onBack: () -> Unit
) {
    val customers = (customersState as? UiState.Success)?.data.orEmpty()
    var targetUid by remember(preselectedCustomerUid, customers) {
        mutableStateOf(preselectedCustomerUid ?: customers.firstOrNull()?.userId.orEmpty())
    }
    var category by remember { mutableStateOf(NotificationCategory.SYSTEM) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var replyDraft by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = "Notifications & Support",
                subtitle = BrandIdentity.COMPANY_NAME,
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BipsaSectionHeader("Send Customer Notification", Icons.Filled.Campaign)
                        if (customers.isNotEmpty()) {
                            Text("Recipient Customer", style = MaterialTheme.typography.labelMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(customers, key = { it.id }) { c ->
                                    FilterChip(
                                        selected = targetUid == c.userId,
                                        onClick = { targetUid = c.userId },
                                        label = { Text(c.fullName.substringBefore(" ").ifBlank { c.email.substringBefore("@") }) }
                                    )
                                }
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(NotificationCategory.entries) { cat ->
                                FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.displayLabel) })
                            }
                        }
                        OutlinedTextField(title, { title = it }, label = { Text("Notification Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth().testTag("dev_notif_title"))
                        OutlinedTextField(body, { body = it }, label = { Text("Notification Message *") }, minLines = 2, modifier = Modifier.fillMaxWidth().testTag("dev_notif_body"))
                        Button(
                            onClick = {
                                onSendNotification(targetUid, title, body, category)
                                title = ""
                                body = ""
                            },
                            enabled = !isBusy && targetUid.isNotBlank() && title.trim().isNotEmpty() && body.trim().isNotEmpty(),
                            modifier = Modifier.fillMaxWidth().testTag("dev_send_notif_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Send Notification")
                        }
                    }
                }
            }

            item {
                BipsaSectionHeader("Customer Support Tickets", Icons.Filled.SupportAgent)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = replyDraft,
                    onValueChange = { replyDraft = it },
                    label = { Text("Reply text (sent when tapping Resolve / In Progress)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            when (ticketsState) {
                is UiState.Loading -> item { BipsaLoadingState("Loading support tickets...") }
                is UiState.Error -> item { BipsaErrorStateCard(ticketsState.message) }
                is UiState.Success -> {
                    if (ticketsState.data.isEmpty()) {
                        item { BipsaEmptyStateCard("No Support Tickets", "Customer inquiries will appear here.") }
                    } else {
                        items(ticketsState.data, key = { it.id }) { ticket ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(ticket.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        Text(ticket.parsedStatus.displayLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    }
                                    Text(ticket.subject, style = MaterialTheme.typography.titleSmall)
                                    Text(ticket.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { onReplyTicket(ticket, TicketStatus.IN_PROGRESS, replyDraft.ifBlank { "Our engineering desk is reviewing your request." }) },
                                            enabled = !isBusy,
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(10.dp)
                                        ) { Text("In Progress", style = MaterialTheme.typography.labelSmall) }
                                        Button(
                                            onClick = { onReplyTicket(ticket, TicketStatus.RESOLVED, replyDraft.ifBlank { "Resolved by BIPSA SOLAR support." }) },
                                            enabled = !isBusy,
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(10.dp)
                                        ) { Text("Resolve", style = MaterialTheme.typography.labelSmall) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DeveloperAuditLogsScreen(
    auditLogsState: UiState<List<AuditLog>>,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            BipsaTopBar(
                title = "Audit Logs",
                subtitle = BrandIdentity.REGISTERED_BUSINESS_NAME,
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (auditLogsState) {
                is UiState.Loading -> item { BipsaLoadingState("Loading immutable audit trail...") }
                is UiState.Error -> item { BipsaErrorStateCard(auditLogsState.message) }
                is UiState.Success -> {
                    if (auditLogsState.data.isEmpty()) {
                        item {
                            BipsaEmptyStateCard(
                                title = "No Audit Entries Yet",
                                description = "Every status decision, document verification, quotation, and tracking update is logged immutably here.",
                                icon = Icons.Filled.History
                            )
                        }
                    } else {
                        items(auditLogsState.data, key = { it.id }) { log ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(50)) {
                                            Text(
                                                log.action,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        Text(formatTimestamp(log.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(log.summary, style = MaterialTheme.typography.bodyMedium)
                                    Text("Actor: ${log.actorEmail} · Target: ${log.targetType}/${log.targetId}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DeveloperSettingsScreen(
    adminsState: UiState<List<AdminRecord>>,
    themeMode: AppThemeMode,
    isBusy: Boolean,
    onChangeTheme: (AppThemeMode) -> Unit,
    onAddAdmin: (String, String, String, DeveloperRoleType) -> Unit,
    onRemoveAdmin: (String) -> Unit,
    onOpenOfficialPortals: () -> Unit,
    onSwitchToCustomer: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit,
    syncState: SyncUiState = SyncUiState(),
    onRetrySync: () -> Unit = {},
    onForceSync: () -> Unit = {}
) {
    var newUid by remember { mutableStateOf("") }
    var newEmail by remember { mutableStateOf("") }
    var newName by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(DeveloperRoleType.VERIFIER) }

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = "Developer Settings",
                subtitle = BrandIdentity.COMPANY_NAME,
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                BipsaBrandGradientBanner(badgeText = "ADMIN CONSOLE CONFIGURATION", showRegistration = true)
            }

            item {
                BipsaSyncStatusBanner(
                    syncState = syncState,
                    onRetry = onRetrySync,
                    onForceSync = onForceSync
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenOfficialPortals() }
                        .testTag("dev_settings_official_portals"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Filled.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Official Portals", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Open Mo Bidyut, My Tata Power Plus, TPCODL & PM Surya Ghar", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BipsaSectionHeader("Appearance Theme", Icons.Filled.Palette)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = themeMode == mode,
                                    onClick = { onChangeTheme(mode) },
                                    label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BipsaSectionHeader("Authorized Developer Admins", Icons.Filled.AdminPanelSettings)
                        Text(
                            "Primary Bootstrapped Admin: ${BrandIdentity.BOOTSTRAPPED_ADMIN_EMAIL}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        val admins = (adminsState as? UiState.Success)?.data.orEmpty()
                        admins.forEach { adm ->
                            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = RoundedCornerShape(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${adm.displayName} · ${adm.parsedRole.displayLabel}", style = MaterialTheme.typography.titleSmall)
                                        Text("${adm.email} (${adm.adminUid})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { onRemoveAdmin(adm.adminUid) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Remove admin")
                                    }
                                }
                            }
                        }
                        Text("Assign Developer Role (RBAC)", style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(DeveloperRoleType.entries) { role ->
                                FilterChip(
                                    selected = selectedRole == role,
                                    onClick = { selectedRole = role },
                                    label = { Text(role.displayLabel) }
                                )
                            }
                        }
                        OutlinedTextField(newUid, { newUid = it }, label = { Text("Developer User ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(newEmail, { newEmail = it }, label = { Text("Admin Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(newName, { newName = it }, label = { Text("Display Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Button(
                            onClick = {
                                onAddAdmin(newUid.trim(), newEmail.trim(), newName.trim(), selectedRole)
                                newUid = ""
                                newEmail = ""
                                newName = ""
                            },
                            enabled = !isBusy && newUid.trim().isNotEmpty() && newEmail.trim().contains("@"),
                            modifier = Modifier.fillMaxWidth().testTag("dev_grant_role_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Grant ${selectedRole.displayLabel}")
                        }
                    }
                }
            }

            item {
                CloudSyncAndRecoveryGuideCard(isDeveloperView = true)
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onSwitchToCustomer,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Customer App")
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Sign Out")
                    }
                }
            }

            item { BipsaIdentityFooterCard() }
        }
    }
}
