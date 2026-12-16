package com.bipsasolar.customer.ui.developer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bipsasolar.customer.R
import com.bipsasolar.customer.model.BrandIdentity
import com.bipsasolar.customer.model.OfficialPortal
import com.bipsasolar.customer.model.OfficialPortalsCatalog
import com.bipsasolar.customer.ui.components.BipsaBrandGradientBanner
import com.bipsasolar.customer.ui.components.BipsaIdentityFooterCard
import com.bipsasolar.customer.ui.components.BipsaSectionHeader
import com.bipsasolar.customer.ui.components.BipsaTopBar
import com.bipsasolar.customer.ui.components.ExternalPortalsSecurityNoticeCard
import com.bipsasolar.customer.ui.components.OfficialPortalCard
import com.bipsasolar.customer.ui.theme.BipsaTheme

@Composable
fun DeveloperOfficialPortalsScreen(
    onOpenPortalInApp: (OfficialPortal) -> Unit,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit
) {
    val ext = BipsaTheme.extended
    val portals = OfficialPortalsCatalog.portals

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = stringResource(R.string.official_portals_title),
                subtitle = "Developer Console · ${BrandIdentity.REGISTERED_BUSINESS_NAME}",
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                BipsaBrandGradientBanner(
                    badgeText = "DEVELOPER CONSOLE · OFFICIAL PORTALS",
                    headline = "Official Utility & Vendor Portals",
                    showRegistration = true
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                    border = BorderStroke(1.dp, ext.solarGreen.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            tint = ext.solarGreen,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Direct Operations Launchpad",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Open official DISCOM and PM Surya Ghar vendor/consumer portals directly inside the secure in-app browser.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                ExternalPortalsSecurityNoticeCard()
            }

            item {
                BipsaSectionHeader(
                    title = "Official Portals (${portals.size})",
                    icon = Icons.Filled.Public
                )
            }

            itemsIndexed(portals, key = { _, item -> item.id }) { index, portal ->
                OfficialPortalCard(
                    portal = portal,
                    description = portal.developerDescription,
                    indexNumber = index + 1,
                    tagPrefix = "developer",
                    onOpenPortal = { target -> onOpenPortalInApp(target) },
                    onUrlCopied = { target ->
                        onFeedback("Copied ${target.title} link to clipboard.")
                    }
                )
            }

            item {
                BipsaIdentityFooterCard()
            }
        }
    }
}
