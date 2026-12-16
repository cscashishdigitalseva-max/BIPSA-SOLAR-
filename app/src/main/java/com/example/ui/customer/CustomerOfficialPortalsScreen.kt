package com.bipsasolar.customer.ui.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.bipsasolar.customer.R
import com.bipsasolar.customer.model.OfficialPortal
import com.bipsasolar.customer.model.OfficialPortalsCatalog
import com.bipsasolar.customer.ui.components.BipsaBrandGradientBanner
import com.bipsasolar.customer.ui.components.BipsaIdentityFooterCard
import com.bipsasolar.customer.ui.components.BipsaSectionHeader
import com.bipsasolar.customer.ui.components.BipsaTopBar
import com.bipsasolar.customer.ui.components.ExternalPortalsSecurityNoticeCard
import com.bipsasolar.customer.ui.components.OfficialPortalCard

@Composable
fun CustomerOfficialPortalsScreen(
    onOpenPortalInApp: (OfficialPortal) -> Unit,
    onFeedback: (String) -> Unit,
    onBack: () -> Unit
) {
    val portals = OfficialPortalsCatalog.portals

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = stringResource(R.string.official_portals_title),
                subtitle = stringResource(R.string.official_portals_subtitle),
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
                    badgeText = "CUSTOMER · IN-APP OFFICIAL PORTALS",
                    headline = "Official Utility & Solar Portals",
                    showRegistration = true
                )
            }

            item {
                ExternalPortalsSecurityNoticeCard()
            }

            item {
                BipsaSectionHeader(
                    title = "Verified Official Portals (${portals.size})",
                    icon = Icons.Filled.Public
                )
            }

            itemsIndexed(portals, key = { _, item -> item.id }) { index, portal ->
                OfficialPortalCard(
                    portal = portal,
                    description = portal.customerDescription,
                    indexNumber = index + 1,
                    tagPrefix = "customer",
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
