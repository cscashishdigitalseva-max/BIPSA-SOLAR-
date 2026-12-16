package com.bipsasolar.customer.ui.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.SquareFoot
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bipsasolar.customer.R
import com.bipsasolar.customer.model.BipsaCatalog
import com.bipsasolar.customer.model.BrandIdentity
import com.bipsasolar.customer.model.SolarCalculatorEngine
import com.bipsasolar.customer.model.SystemType
import com.bipsasolar.customer.ui.components.BipsaIdentityFooterCard
import com.bipsasolar.customer.ui.components.BipsaStatMetricCard
import com.bipsasolar.customer.ui.components.BipsaTopBar
import com.bipsasolar.customer.ui.components.formatInr
import com.bipsasolar.customer.ui.theme.BipsaTheme

@Composable
fun SolarServicesScreen(
    onBack: () -> Unit,
    onApplyService: (SystemType, Double, String) -> Unit
) {
    val ext = BipsaTheme.extended
    val categories = remember { listOf("All") + BipsaCatalog.services.map { it.categoryTag }.distinct() }
    var selectedCategory by remember { mutableStateOf("All") }
    val filtered = remember(selectedCategory) {
        if (selectedCategory == "All") BipsaCatalog.services
        else BipsaCatalog.services.filter { it.categoryTag == selectedCategory }
    }

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = "Solar & Agri Services",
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
                    modifier = Modifier.fillMaxWidth().height(148.dp)
                ) {
                    Box {
                        Image(
                            painter = painterResource(id = R.drawable.img_onboarding_agri_1796830119232),
                            contentDescription = stringResource(R.string.cd_agri_illustration),
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, ext.deepForest.copy(alpha = 0.88f))
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Complete Solar Energy & Agri Engineering",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = BrandIdentity.COMPANY_NAME,
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.solarYellow
                            )
                        }
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { svc ->
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = svc.categoryTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "Suggested ${svc.typicalCapacityKw} kW",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(svc.title, style = MaterialTheme.typography.titleLarge)
                        Text(
                            svc.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            svc.highlights.forEach { hl ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = ext.solarGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(hl, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        Button(
                            onClick = { onApplyService(svc.recommendedSystemType, svc.typicalCapacityKw, svc.title) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("apply_service_${svc.id}"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Apply for This Service")
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            item { BipsaIdentityFooterCard() }
        }
    }
}

@Composable
fun SolarProductsScreen(
    onBack: () -> Unit,
    onSelectProductForApplication: (SystemType, Double, String) -> Unit
) {
    val ext = BipsaTheme.extended
    val categories = remember { listOf("All") + BipsaCatalog.products.map { it.category }.distinct() }
    var selectedCategory by remember { mutableStateOf("All") }
    val filtered = remember(selectedCategory) {
        if (selectedCategory == "All") BipsaCatalog.products
        else BipsaCatalog.products.filter { it.category == selectedCategory }
    }

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = "Solar Products",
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
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { prod ->
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.tertiaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.Inventory2,
                                        contentDescription = null,
                                        tint = ext.skyBlue
                                    )
                                }
                                Column {
                                    Text(prod.category, style = MaterialTheme.typography.labelSmall, color = ext.skyBlue)
                                    Text(prod.name, style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    prod.capacityLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    prod.warrantyLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Text(
                            prod.efficiencyOrSpec,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            prod.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = { onSelectProductForApplication(prod.systemType, prod.defaultKw, prod.name) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("product_apply_${prod.id}"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Request in Solar Application")
                        }
                    }
                }
            }

            item { BipsaIdentityFooterCard() }
        }
    }
}

@Composable
fun SolarCalculatorScreen(
    onBack: () -> Unit,
    onApplyWithEstimate: (SystemType, Double) -> Unit
) {
    val ext = BipsaTheme.extended
    var monthlyBill by remember { mutableDoubleStateOf(3500.0) }
    var unitTariff by remember { mutableDoubleStateOf(7.0) }
    var roofArea by remember { mutableDoubleStateOf(400.0) }
    var systemType by remember { mutableStateOf(SystemType.ON_GRID) }

    val result = remember(monthlyBill, unitTariff, systemType, roofArea) {
        SolarCalculatorEngine.calculate(monthlyBill, unitTariff, systemType, roofArea)
    }

    Scaffold(
        topBar = {
            BipsaTopBar(
                title = "Solar Savings Calculator",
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Output Banner
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(ext.deepForest, ext.solarGreen, ext.skyBlue)
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.WbSunny, contentDescription = null, tint = ext.solarYellow)
                                Text(
                                    text = "RECOMMENDED SOLAR CAPACITY",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFDDF5E8)
                                )
                            }
                            Text(
                                text = "${result.recommendedKw} kW ${systemType.displayLabel}",
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Est. Annual Savings", style = MaterialTheme.typography.labelSmall, color = Color(0xFFDDF5E8))
                                    Text(
                                        formatInr(result.estimatedAnnualSavingsInr),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ext.solarYellow,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Est. Payback", style = MaterialTheme.typography.labelSmall, color = Color(0xFFDDF5E8))
                                    Text(
                                        "${result.estimatedPaybackYears} Years",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // System Type Selector
            item {
                Text("Select Solar System Type", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SystemType.entries) { type ->
                        FilterChip(
                            selected = systemType == type,
                            onClick = { systemType = type },
                            label = { Text(type.displayLabel) },
                            modifier = Modifier.testTag("calc_type_${type.name.lowercase()}")
                        )
                    }
                }
            }

            // Sliders Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Average Monthly Electricity Bill", style = MaterialTheme.typography.titleSmall)
                                Text(formatInr(monthlyBill), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            }
                            Slider(
                                value = monthlyBill.toFloat(),
                                onValueChange = { monthlyBill = it.toDouble() },
                                valueRange = 800f..25000f,
                                colors = SliderDefaults.colors(thumbColor = ext.solarGreen, activeTrackColor = ext.solarGreen),
                                modifier = Modifier.testTag("calc_bill_slider")
                            )
                        }

                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Electricity Tariff (per Unit / kWh)", style = MaterialTheme.typography.titleSmall)
                                Text("₹${String.format("%.1f", unitTariff)}/unit", style = MaterialTheme.typography.titleMedium, color = ext.skyBlue)
                            }
                            Slider(
                                value = unitTariff.toFloat(),
                                onValueChange = { unitTariff = it.toDouble() },
                                valueRange = 4f..12f,
                                colors = SliderDefaults.colors(thumbColor = ext.skyBlue, activeTrackColor = ext.skyBlue)
                            )
                        }

                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Available Shadow-Free Area", style = MaterialTheme.typography.titleSmall)
                                Text("${roofArea.toInt()} sq.ft", style = MaterialTheme.typography.titleMedium, color = ext.solarYellow)
                            }
                            Slider(
                                value = roofArea.toFloat(),
                                onValueChange = { roofArea = it.toDouble() },
                                valueRange = 100f..3000f,
                                colors = SliderDefaults.colors(thumbColor = ext.solarYellow, activeTrackColor = ext.solarYellow)
                            )
                        }
                    }
                }
            }

            // Metrics Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BipsaStatMetricCard(
                            label = "Annual Generation",
                            value = "${result.estimatedAnnualUnits} kWh",
                            icon = Icons.Filled.Bolt,
                            accentColor = ext.solarYellow,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.weight(1f)
                        )
                        BipsaStatMetricCard(
                            label = "Monthly Savings",
                            value = formatInr(result.estimatedMonthlySavingsInr),
                            icon = Icons.Filled.Savings,
                            accentColor = ext.solarGreen,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        BipsaStatMetricCard(
                            label = "Area Required",
                            value = "${result.requiredShadowFreeAreaSqFt} sq.ft",
                            icon = Icons.Filled.SquareFoot,
                            accentColor = ext.skyBlue,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.weight(1f)
                        )
                        BipsaStatMetricCard(
                            label = "CO₂ Offset / Year",
                            value = "${result.annualCo2OffsetKg} kg",
                            icon = Icons.Filled.Eco,
                            accentColor = ext.deepForest,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Estimated Project Cost (Indicative): ${formatInr(result.estimatedProjectCostInr)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Final quotation is prepared by ${BrandIdentity.COMPANY_NAME} after technical site inspection and load verification.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = { onApplyWithEstimate(systemType, result.recommendedKw) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("calculator_apply_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Filled.Calculate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Apply for ${result.recommendedKw} kW System")
                }
            }

            item { BipsaIdentityFooterCard() }
        }
    }
}
