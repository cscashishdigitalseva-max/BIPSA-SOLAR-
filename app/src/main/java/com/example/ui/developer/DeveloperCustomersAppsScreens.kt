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
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import com.bipsasolar.customer.model.ApplicationStatus
import com.bipsasolar.customer.model.BrandIdentity
import com.bipsasolar.customer.model.SolarApplication
import com.bipsasolar.customer.model.UserProfile
import com.bipsasolar.customer.ui.components.ApplicationStatusBadge
import com.bipsasolar.customer.ui.components.BipsaEmptyStateCard
import com.bipsasolar.customer.ui.components.BipsaErrorStateCard
import com.bipsasolar.customer.ui.components.BipsaLoadingState
import com.bipsasolar.customer.ui.components.BipsaTopBar
import com.bipsasolar.customer.ui.components.formatTimestamp
import com.bipsasolar.customer.viewmodel.UiState

@Composable
fun DeveloperCustomersScreen(
    customersState: UiState<List<UserProfile>>,
    applicationsState: UiState<List<SolarApplication>>,
    onNotifyCustomer: (UserProfile) -> Unit,
    onBack: () -> Unit,
    hasMoreCustomers: Boolean = false,
    isLoadingMoreCustomers: Boolean = false,
    onLoadMoreCustomers: () -> Unit = {}
) {
    var query by remember { mutableStateOf("") }
    val apps = (applicationsState as? UiState.Success)?.data.orEmpty()

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = "Customer Management",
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
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search by name, phone, district or consumer no.") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dev_customers_search")
                )
            }

            when (customersState) {
                is UiState.Loading -> item { BipsaLoadingState("Loading registered customers...") }
                is UiState.Error -> item { BipsaErrorStateCard(customersState.message) }
                is UiState.Success -> {
                    val filtered = customersState.data.filter { c ->
                        query.isBlank() ||
                            c.fullName.contains(query, true) ||
                            c.email.contains(query, true) ||
                            c.phone.contains(query, true) ||
                            c.district.contains(query, true) ||
                            c.consumerNumber.contains(query, true)
                    }
                    if (filtered.isEmpty()) {
                        item {
                            BipsaEmptyStateCard(
                                title = "No Matching Customers",
                                description = "Customers who sign in with Google to BIPSA SOLAR appear here automatically.",
                                icon = Icons.Filled.Groups
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { customer ->
                            val customerApps = apps.filter { it.userId == customer.userId }
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(customer.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text(customer.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(50)) {
                                            Text(
                                                "${customerApps.size} App(s)",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    if (customer.phone.isNotBlank() || customer.consumerNumber.isNotBlank()) {
                                        Text(
                                            text = "Phone: ${customer.phone.ifBlank { "-" }}  |  Consumer No.: ${customer.consumerNumber.ifBlank { "-" }}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    if (customer.district.isNotBlank() || customer.address.isNotBlank()) {
                                        Text(
                                            text = "${customer.address} ${customer.district} ${customer.pincode}".trim(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Joined ${formatTimestamp(customer.createdAt)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        FilledTonalButton(
                                            onClick = { onNotifyCustomer(customer) },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Notify", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                        if (hasMoreCustomers && query.isBlank()) {
                            item {
                                OutlinedButton(
                                    onClick = onLoadMoreCustomers,
                                    enabled = !isLoadingMoreCustomers,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("dev_customers_load_more"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    if (isLoadingMoreCustomers) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Loading next page...")
                                    } else {
                                        Text("Load More Customers")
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
fun DeveloperApplicationsScreen(
    applicationsState: UiState<List<SolarApplication>>,
    initialStatusFilter: ApplicationStatus? = null,
    onOpenVerificationWorkbench: (String) -> Unit,
    onOpenTrackingManagement: (String) -> Unit,
    onBack: () -> Unit
) {
    var statusFilter by remember(initialStatusFilter) { mutableStateOf(initialStatusFilter) }
    var searchQuery by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = if (initialStatusFilter == ApplicationStatus.REUPLOAD_REQUIRED) "Re-upload Requests" else "Application Management",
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search code, applicant, phone or district") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("dev_apps_search")
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = statusFilter == null,
                            onClick = { statusFilter = null },
                            label = { Text("All") }
                        )
                    }
                    items(ApplicationStatus.entries) { st ->
                        FilterChip(
                            selected = statusFilter == st,
                            onClick = { statusFilter = st },
                            label = { Text(st.displayLabel) }
                        )
                    }
                }
            }

            when (applicationsState) {
                is UiState.Loading -> item { BipsaLoadingState("Loading all applications...") }
                is UiState.Error -> item { BipsaErrorStateCard(applicationsState.message) }
                is UiState.Success -> {
                    val filtered = applicationsState.data.filter { app ->
                        (statusFilter == null || app.parsedStatus == statusFilter) &&
                            (searchQuery.isBlank() ||
                                app.applicationCode.contains(searchQuery, true) ||
                                app.applicantName.contains(searchQuery, true) ||
                                app.phone.contains(searchQuery, true) ||
                                app.district.contains(searchQuery, true))
                    }
                    if (filtered.isEmpty()) {
                        item {
                            BipsaEmptyStateCard(
                                title = "No Applications Match",
                                description = "Customer solar applications submitted through the BIPSA SOLAR app will appear here in real time.",
                                icon = Icons.Filled.Description
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { app ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenVerificationWorkbench(app.id) }
                                    .testTag("dev_app_card_${app.id}"),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(app.applicationCode, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                            Text(app.applicantName, style = MaterialTheme.typography.titleSmall)
                                        }
                                        ApplicationStatusBadge(app.parsedStatus)
                                    }
                                    Text(
                                        text = "${app.parsedSystemType.displayLabel} · ${app.proposedCapacityKw} kW · ${app.district}, ${app.pincode}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Phone: ${app.phone} · Consumer: ${app.consumerNumber.ifBlank { "-" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onOpenVerificationWorkbench(app.id) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(Icons.Filled.FactCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Verify & Review", style = MaterialTheme.typography.labelMedium)
                                        }
                                        FilledTonalButton(
                                            onClick = { onOpenTrackingManagement(app.id) },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(Icons.Filled.Timeline, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Tracking", style = MaterialTheme.typography.labelMedium)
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
}
