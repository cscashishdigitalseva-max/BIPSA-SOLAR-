package com.bipsasolar.customer.ui.customer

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bipsasolar.customer.R
import com.bipsasolar.customer.model.AppNotification
import com.bipsasolar.customer.model.BrandIdentity
import com.bipsasolar.customer.model.SupportTicket
import com.bipsasolar.customer.model.SyncUiState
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
import com.bipsasolar.customer.ui.theme.BipsaTheme
import com.bipsasolar.customer.viewmodel.UiState

@Composable
fun NotificationsScreen(
    notificationsState: UiState<List<AppNotification>>,
    onMarkRead: (String) -> Unit,
    onOpenApplication: (String) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val ext = BipsaTheme.extended
    var unreadOnly by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = "Notifications",
                subtitle = BrandIdentity.REGISTERED_BUSINESS_NAME,
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !unreadOnly, onClick = { unreadOnly = false }, label = { Text("All Updates") })
                    FilterChip(selected = unreadOnly, onClick = { unreadOnly = true }, label = { Text("Unread Only") })
                }
            }

            when (notificationsState) {
                is UiState.Loading -> item { BipsaLoadingState("Loading notifications...") }
                is UiState.Error -> item { BipsaErrorStateCard(notificationsState.message) }
                is UiState.Success -> {
                    val items = if (unreadOnly) notificationsState.data.filter { !it.read } else notificationsState.data
                    if (items.isEmpty()) {
                        item {
                            BipsaEmptyStateCard(
                                title = "You're All Caught Up",
                                description = "Application status updates, quotation alerts, and installation tracking milestones from BIPSA SOLAR will appear here.",
                                icon = Icons.Filled.Notifications
                            )
                        }
                    } else {
                        items(items, key = { it.id }) { notif ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (!notif.read) onMarkRead(notif.id)
                                        notif.applicationId?.takeIf { it.isNotBlank() }?.let { onOpenApplication(it) }
                                    },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (!notif.read) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f)
                                    else MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (!notif.read) ext.solarGreen.copy(alpha = 0.45f)
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(if (!notif.read) ext.solarGreen else MaterialTheme.colorScheme.surfaceContainerHigh),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Filled.NotificationsActive,
                                            contentDescription = null,
                                            tint = if (!notif.read) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(notif.parsedCategory.displayLabel, style = MaterialTheme.typography.labelSmall, color = ext.skyBlue)
                                            Text(formatTimestamp(notif.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Text(notif.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(notif.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { BipsaIdentityFooterCard() }
        }
    }
}

@Composable
fun CustomerProfileScreen(
    profileState: UiState<UserProfile?>,
    themeMode: AppThemeMode,
    isBusy: Boolean,
    onSaveProfile: (String, String, String, String, String, String, String, Boolean) -> Unit,
    onChangeTheme: (AppThemeMode) -> Unit,
    onOpenAbout: () -> Unit,
    onOpenOfficialPortals: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenAccountDeletion: () -> Unit,
    onSignOut: () -> Unit,
    syncState: SyncUiState = SyncUiState(),
    onRetrySync: () -> Unit = {},
    onForceSync: () -> Unit = {}
) {
    val profile = (profileState as? UiState.Success)?.data
    var fullName by remember(profile) { mutableStateOf(profile?.fullName.orEmpty()) }
    var phone by remember(profile) { mutableStateOf(profile?.phone.orEmpty()) }
    var address by remember(profile) { mutableStateOf(profile?.address.orEmpty()) }
    var district by remember(profile) { mutableStateOf(profile?.district.orEmpty()) }
    var state by remember(profile) { mutableStateOf(profile?.state?.ifBlank { "Odisha" } ?: "Odisha") }
    var pincode by remember(profile) { mutableStateOf(profile?.pincode.orEmpty()) }
    var consumerNumber by remember(profile) { mutableStateOf(profile?.consumerNumber.orEmpty()) }
    var notifEnabled by remember(profile) { mutableStateOf(profile?.notificationsEnabled ?: true) }

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = "Customer Profile",
                subtitle = BrandIdentity.COMPANY_NAME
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
                    badgeText = "CUSTOMER ACCOUNT",
                    headline = profile?.fullName?.ifBlank { "BIPSA SOLAR Customer" } ?: "BIPSA SOLAR Customer",
                    showRegistration = true
                )
            }

            item {
                BipsaSyncStatusBanner(
                    syncState = syncState,
                    onRetry = onRetrySync,
                    onForceSync = onForceSync
                )
            }

            // Editable Customer Details
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BipsaSectionHeader(title = "Personal & Utility Details", icon = Icons.Filled.Person)
                        Text(
                            text = "Email: ${profile?.email.orEmpty()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone Number") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = consumerNumber,
                            onValueChange = { consumerNumber = it },
                            label = { Text("Electricity Consumer Number") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Address") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = district,
                                onValueChange = { district = it },
                                label = { Text("District") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = pincode,
                                onValueChange = { pincode = it.filter { ch -> ch.isDigit() }.take(6) },
                                label = { Text("PIN Code") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = state,
                            onValueChange = { state = it },
                            label = { Text("State") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Enable Status Notifications", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = notifEnabled, onCheckedChange = { notifEnabled = it })
                        }
                        Button(
                            onClick = { onSaveProfile(fullName, phone, address, district, state, pincode, consumerNumber, notifEnabled) },
                            enabled = !isBusy && fullName.trim().isNotEmpty(),
                            modifier = Modifier.fillMaxWidth().testTag("profile_save_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Save Profile")
                        }
                    }
                }
            }

            // Appearance Theme Selector
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BipsaSectionHeader(title = "Appearance Theme", icon = Icons.Filled.Palette)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = themeMode == mode,
                                    onClick = { onChangeTheme(mode) },
                                    label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) },
                                    modifier = Modifier.testTag("theme_chip_${mode.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            // Information, Support & Account Links
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column {
                        ProfileNavRow(Icons.Filled.Public, "Official Portals", "Mo Bidyut, Tata Power, TPCODL & PM Surya Ghar", onOpenOfficialPortals, "profile_nav_official_portals")
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ProfileNavRow(Icons.Filled.Info, "About BIPSA SOLAR", "Official identity & registration", onOpenAbout, "profile_nav_about")
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ProfileNavRow(Icons.AutoMirrored.Filled.HelpOutline, "Help & Support", "Submit inquiries & view replies", onOpenHelp, "profile_nav_help")
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ProfileNavRow(Icons.Filled.PrivacyTip, "Privacy Policy", "How we protect your KYC & data", onOpenPrivacy, "profile_nav_privacy")
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ProfileNavRow(Icons.Filled.Gavel, "Terms & Conditions", "Service & portal terms", onOpenTerms, "profile_nav_terms")
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ProfileNavRow(Icons.Filled.DeleteForever, "Account Deletion", "Permanently remove your account", onOpenAccountDeletion, "profile_nav_delete")
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("profile_sign_out_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out")
                }
            }

            item {
                CloudSyncAndRecoveryGuideCard(isDeveloperView = false)
            }

            item { BipsaIdentityFooterCard() }
        }
    }
}

@Composable
private fun ProfileNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun AboutBipsaScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            BipsaTopBar(
                title = "About BIPSA SOLAR",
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
                BipsaBrandGradientBanner(badgeText = "OFFICIAL COMPANY IDENTITY", showRegistration = true)
            }
            item {
                Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth().height(175.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_solar_hero_1796830117474),
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BipsaSectionHeader(title = "Registered Identity", icon = Icons.Filled.Verified)
                        InfoLine("Company Name", BrandIdentity.COMPANY_NAME)
                        InfoLine("Registered Business Name", BrandIdentity.REGISTERED_BUSINESS_NAME)
                        InfoLine("Registration Number", BrandIdentity.REGISTRATION_NUMBER)
                        InfoLine("Official Tagline", "\"${BrandIdentity.OFFICIAL_TAGLINE}\"")
                    }
                }
            }
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BipsaSectionHeader(title = "Our Commitment", icon = Icons.Filled.Eco)
                        Text(
                            text = "${BrandIdentity.COMPANY_NAME} delivers solar rooftop power systems, agricultural solar water pumping solutions, technical site inspections, transparent documentation, and live step-by-step installation tracking for homes, farms, and enterprises.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Note: Internal project progress tracked in this application is maintained by ${BrandIdentity.REGISTERED_BUSINESS_NAME} and is presented separately from external electricity utility (DISCOM) or government portal approvals.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun HelpSupportScreen(
    ticketsState: UiState<List<SupportTicket>>,
    isBusy: Boolean,
    onSubmitTicket: (String, String, String, () -> Unit) -> Unit,
    onBack: () -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Application Help") }
    var message by remember { mutableStateOf("") }
    val categories = listOf("Application Help", "Document Upload", "Installation Tracking", "Quotation", "Other")

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = "Help & Support",
                subtitle = BrandIdentity.COMPANY_NAME,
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
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        BipsaSectionHeader(title = "Contact BIPSA SOLAR Support", icon = Icons.Filled.SupportAgent)
                        androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(categories) { cat ->
                                FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                            }
                        }
                        OutlinedTextField(
                            value = subject,
                            onValueChange = { subject = it },
                            label = { Text("Subject *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("support_subject_input")
                        )
                        OutlinedTextField(
                            value = message,
                            onValueChange = { message = it },
                            label = { Text("Describe your question or issue *") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth().testTag("support_message_input")
                        )
                        Button(
                            onClick = {
                                onSubmitTicket(subject, category, message) {
                                    subject = ""
                                    message = ""
                                }
                            },
                            enabled = !isBusy && subject.trim().length >= 2 && message.trim().length >= 3,
                            modifier = Modifier.fillMaxWidth().testTag("support_submit_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Send Support Request")
                        }
                    }
                }
            }

            item { BipsaSectionHeader(title = "My Support Tickets", icon = Icons.Filled.Description) }

            when (ticketsState) {
                is UiState.Loading -> item { BipsaLoadingState("Loading support tickets...") }
                is UiState.Error -> item { BipsaErrorStateCard(ticketsState.message) }
                is UiState.Success -> {
                    if (ticketsState.data.isEmpty()) {
                        item {
                            BipsaEmptyStateCard(
                                title = "No Support Requests Yet",
                                description = "Need assistance with documents, sizing, or installation scheduling? Send us a message above."
                            )
                        }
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
                                    if (ticket.adminReply.isNotBlank()) {
                                        Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f), shape = RoundedCornerShape(10.dp)) {
                                            Text(
                                                text = "BIPSA SOLAR Reply: ${ticket.adminReply}",
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { BipsaIdentityFooterCard() }
        }
    }
}

@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    LegalDocumentScreen(
        title = "Privacy Policy",
        sections = listOf(
            "1. Data Controller" to "${BrandIdentity.COMPANY_NAME} (Registered Business Name: ${BrandIdentity.REGISTERED_BUSINESS_NAME}, Registration No.: ${BrandIdentity.REGISTRATION_NUMBER}) operates this application to process solar energy and agriculture solution applications.",
            "2. Information Collected" to "We store your account name, email, contact details, installation address, electricity consumer number, KYC document uploads (Aadhaar, PAN, Electricity Bill, Bank Passbook), and digital signature strictly on your device for processing and tracking your solar service request.",
            "3. Zero-Permission Media Access" to "Documents and images are selected only when you choose them through Android's system document picker or photo picker. We never scan your device storage without your direct selection.",
            "4. Data Isolation & Security" to "All customer records are stored privately on your device inside an app-private Room SQLite database and DataStore preferences. No data is transmitted to external cloud databases.",
            "5. Your Rights & Account Deletion" to "You may update your profile details at any time or permanently delete your account and associated personal records from Profile → Account Deletion."
        ),
        onBack = onBack
    )
}

@Composable
fun TermsConditionsScreen(onBack: () -> Unit) {
    LegalDocumentScreen(
        title = "Terms & Conditions",
        sections = listOf(
            "1. Scope of Platform" to "This app is provided by ${BrandIdentity.COMPANY_NAME} (${BrandIdentity.REGISTERED_BUSINESS_NAME}, Reg: ${BrandIdentity.REGISTRATION_NUMBER}) for solar estimates, application submission, document management, PDF/ZIP sharing, and installation tracking.",
            "2. Solar Calculator Estimates" to "Savings, generation, and cost figures generated by the Solar Calculator are indicative estimates. Final capacity and pricing are confirmed in the written quotation following technical site inspection.",
            "3. Customer Document Responsibility" to "Applicants are responsible for uploading legible, accurate KYC and electricity utility documents. Incomplete or unclear documents may be marked as Re-upload Required.",
            "4. External DISCOM / Portal Approvals" to "Internal installation progress tracked by BIPSA SOLAR is separate from official electricity distribution company (DISCOM) feasibility, net metering, or external portal approvals, which remain subject to the respective authority's schedules and policies.",
            "5. Acceptable Use" to "Users agree not to submit fraudulent documents, attempt unauthorized access to other customer accounts, or misuse export features."
        ),
        onBack = onBack
    )
}

@Composable
private fun LegalDocumentScreen(
    title: String,
    sections: List<Pair<String, String>>,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            BipsaTopBar(
                title = title,
                subtitle = BrandIdentity.REGISTERED_BUSINESS_NAME,
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(sections) { (heading, body) ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(heading, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item { BipsaIdentityFooterCard() }
        }
    }
}

@Composable
fun AccountDeletionScreen(
    isBusy: Boolean,
    onConfirmDelete: () -> Unit,
    onBack: () -> Unit
) {
    val ext = BipsaTheme.extended
    var confirmText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = "Account Deletion",
                subtitle = BrandIdentity.REGISTERED_BUSINESS_NAME,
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
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = ext.rejectedContainer),
                    border = BorderStroke(1.5.dp, ext.rejected)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = ext.rejected, modifier = Modifier.size(28.dp))
                            Text("Permanent Account Deletion", style = MaterialTheme.typography.titleLarge, color = ext.rejected)
                        }
                        Text(
                            text = "Deleting your BIPSA SOLAR account will permanently remove your local customer profile, notifications, support requests, pending draft applications, uploaded documents, and active local session from this device.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "This action cannot be undone. Type DELETE below to confirm.",
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.rejected
                        )
                        OutlinedTextField(
                            value = confirmText,
                            onValueChange = { confirmText = it },
                            label = { Text("Type DELETE to confirm") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("delete_account_confirm_input")
                        )
                        Button(
                            onClick = onConfirmDelete,
                            enabled = !isBusy && confirmText.trim().equals("DELETE", ignoreCase = true),
                            colors = ButtonDefaults.buttonColors(containerColor = ext.rejected),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("delete_account_confirm_button")
                        ) {
                            Icon(Icons.Filled.DeleteForever, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Permanently Delete My Account")
                        }
                    }
                }
            }
            item { BipsaIdentityFooterCard() }
        }
    }
}
