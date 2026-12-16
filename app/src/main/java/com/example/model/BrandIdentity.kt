package com.bipsasolar.customer.model

object BrandIdentity {
    const val COMPANY_NAME = "BIPSA SOLAR - AGREE SOLUTION & SERVICE"
    const val REGISTERED_BUSINESS_NAME = "BIPSA SOLAR & AGRI SOLUTION"
    const val REGISTRATION_NUMBER = "TPCODL/P&S/26/PMSGMBY/CR/7404"
    const val OFFICIAL_TAGLINE = "Your Energy, Your Growth, Our Commitment"
    const val BOOTSTRAPPED_ADMIN_EMAIL = "cscashishdigitalseva@gmail.com"
}

data class SolarServiceItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val recommendedSystemType: SystemType,
    val typicalCapacityKw: Double,
    val highlights: List<String>,
    val categoryTag: String
)

data class SolarProductItem(
    val id: String,
    val name: String,
    val category: String,
    val capacityLabel: String,
    val efficiencyOrSpec: String,
    val warrantyLabel: String,
    val summary: String,
    val systemType: SystemType,
    val defaultKw: Double
)

object BipsaCatalog {
    val services: List<SolarServiceItem> = listOf(
        SolarServiceItem(
            id = "svc_rooftop_ongrid",
            title = "Residential Rooftop Solar (On-Grid)",
            subtitle = "Clean daytime power with grid synchronization",
            description = "End-to-end rooftop site assessment, mounting structure engineering, inverter wiring, and application documentation support for homes.",
            recommendedSystemType = SystemType.ON_GRID,
            typicalCapacityKw = 3.0,
            highlights = listOf("Site feasibility & shadow analysis", "Bi-directional net meter coordination", "Performance monitoring setup"),
            categoryTag = "Residential"
        ),
        SolarServiceItem(
            id = "svc_agri_pump",
            title = "Solar Agriculture Water Pumping",
            subtitle = "Reliable daytime irrigation for farms & orchards",
            description = "DC and AC solar submersible and surface water pumping installations designed for rural farms, drip irrigation, and crop fields without diesel costs.",
            recommendedSystemType = SystemType.AGRI_PUMP,
            typicalCapacityKw = 5.0,
            highlights = listOf("3 HP to 10 HP pump sizing", "Heavy-duty galvanized field mounting", "Dry-run & surge controller protection"),
            categoryTag = "Agriculture"
        ),
        SolarServiceItem(
            id = "svc_hybrid_backup",
            title = "Hybrid Solar + Battery Storage",
            subtitle = "Uninterrupted clean energy day and night",
            description = "Smart hybrid inverter systems pairing rooftop solar generation with lithium battery backup for homes, clinics, cold storage, and rural offices.",
            recommendedSystemType = SystemType.HYBRID,
            typicalCapacityKw = 5.0,
            highlights = listOf("Automatic grid-to-battery switchover", "Lithium-ion LFP storage options", "Smart load priority management"),
            categoryTag = "Hybrid"
        ),
        SolarServiceItem(
            id = "svc_offgrid_rural",
            title = "Off-Grid Farm & Rural Electrification",
            subtitle = "Independent power where grid supply is erratic",
            description = "Standalone solar power plants tailored for farmhouses, poultry sheds, dairy chilling units, and remote agricultural processing hubs.",
            recommendedSystemType = SystemType.OFF_GRID,
            typicalCapacityKw = 3.0,
            highlights = listOf("Zero grid dependency", "Weather-sealed battery enclosures", "Scalable modular panel arrays"),
            categoryTag = "Off-Grid"
        ),
        SolarServiceItem(
            id = "svc_commercial",
            title = "Commercial & Agri-Enterprise Solar",
            subtitle = "High-yield arrays for mills, cold stores & shops",
            description = "Custom engineered rooftop and ground-mounted arrays for rice mills, warehouses, agricultural godowns, and commercial establishments.",
            recommendedSystemType = SystemType.ON_GRID,
            typicalCapacityKw = 10.0,
            highlights = listOf("Load profile & bill audit", "Elevated structural fabrication", "Preventive maintenance plans"),
            categoryTag = "Commercial"
        ),
        SolarServiceItem(
            id = "svc_amc_care",
            title = "Solar Inspection, Cleaning & AMC",
            subtitle = "Keep peak energy yield across all seasons",
            description = "Scheduled panel cleaning, thermal & inverter diagnostics, earthing resistance tests, and prompt troubleshooting by BIPSA SOLAR technicians.",
            recommendedSystemType = SystemType.ON_GRID,
            typicalCapacityKw = 3.0,
            highlights = listOf("Quarterly health reports", "Inverter & DC combiner checks", "Fast on-site technician dispatch"),
            categoryTag = "Service & AMC"
        )
    )

    val products: List<SolarProductItem> = listOf(
        SolarProductItem(
            id = "prod_mono_550",
            name = "Mono-PERC Half-Cut Solar Panel",
            category = "Solar Modules",
            capacityLabel = "550 Wp",
            efficiencyOrSpec = "Up to 21.3% Module Efficiency",
            warrantyLabel = "25-Yr Performance Output",
            summary = "High-output monocrystalline half-cut cells engineered for strong low-light and high-temperature performance.",
            systemType = SystemType.ON_GRID,
            defaultKw = 3.0
        ),
        SolarProductItem(
            id = "prod_bifacial_580",
            name = "N-Type TOPCon Bifacial Module",
            category = "Solar Modules",
            capacityLabel = "580 Wp",
            efficiencyOrSpec = "Dual-Side Energy Harvest",
            warrantyLabel = "25+ Yr Linear Output",
            summary = "Captures both direct sunlight and reflected ground albedo for higher daily generation on elevated rooftops and farms.",
            systemType = SystemType.ON_GRID,
            defaultKw = 5.0
        ),
        SolarProductItem(
            id = "prod_ongrid_inv",
            name = "Smart On-Grid String Inverter",
            category = "Inverters",
            capacityLabel = "3 kW – 10 kW",
            efficiencyOrSpec = "Dual MPPT · IP65 Outdoor",
            warrantyLabel = "7-Yr Standard Support",
            summary = "High-efficiency grid-tied inverter with surge protection, anti-islanding safety, and live generation telemetry.",
            systemType = SystemType.ON_GRID,
            defaultKw = 3.0
        ),
        SolarProductItem(
            id = "prod_hybrid_inv",
            name = "Hybrid Solar Inverter + LFP Battery",
            category = "Energy Storage",
            capacityLabel = "5 kW / 5.12 kWh",
            efficiencyOrSpec = "48V Lithium Iron Phosphate",
            warrantyLabel = "6000+ Deep Cycles",
            summary = "Seamless solar-first power delivery with compact wall-mounted lithium storage for outage-free homes and farms.",
            systemType = SystemType.HYBRID,
            defaultKw = 5.0
        ),
        SolarProductItem(
            id = "prod_agri_pump_5hp",
            name = "Solar Submersible Agri Water Pump",
            category = "Agriculture Solar",
            capacityLabel = "3 HP / 5 HP / 7.5 HP",
            efficiencyOrSpec = "MPPT Pump Controller · Stainless Steel",
            warrantyLabel = "5-Yr System Support",
            summary = "High-head brushless solar pump package ideal for borewells, drip lines, and seasonal crop irrigation.",
            systemType = SystemType.AGRI_PUMP,
            defaultKw = 5.0
        ),
        SolarProductItem(
            id = "prod_gi_structure",
            name = "Hot-Dip Galvanized Mounting Structure",
            category = "Balance of System",
            capacityLabel = "Wind-Load Rated",
            efficiencyOrSpec = "80+ Micron Corrosion Shield",
            warrantyLabel = "Rust-Resistant Build",
            summary = "Precision-angled rooftop and elevated ground structures engineered for coastal humidity and storm resilience.",
            systemType = SystemType.ON_GRID,
            defaultKw = 3.0
        )
    )

    fun defaultInstallationSteps(): List<InstallationStep> = listOf(
        InstallationStep(
            stepKey = "application_received",
            title = "Application & KYC Received",
            category = StepCategory.INTERNAL_COMPANY.name,
            state = StepProgressState.COMPLETED.name,
            remarks = "Application logged with BIPSA SOLAR - AGREE SOLUTION & SERVICE.",
            officialRef = "",
            dateLabel = "Logged",
            photoSummary = ""
        ),
        InstallationStep(
            stepKey = "document_verification",
            title = "Document Verification (Internal)",
            category = StepCategory.INTERNAL_COMPANY.name,
            state = StepProgressState.CURRENT.name,
            remarks = "Aadhaar, PAN, Electricity Bill, Bank Passbook, and Signature under review.",
            officialRef = "",
            dateLabel = "In Progress",
            photoSummary = ""
        ),
        InstallationStep(
            stepKey = "site_inspection",
            title = "Technical Site Inspection & Survey",
            category = StepCategory.INTERNAL_COMPANY.name,
            state = StepProgressState.UPCOMING.name,
            remarks = "Roof/land area measurement and shadow analysis by BIPSA SOLAR engineer.",
            officialRef = "",
            dateLabel = "Pending",
            photoSummary = ""
        ),
        InstallationStep(
            stepKey = "discom_feasibility",
            title = "DISCOM / Portal Feasibility & Approval",
            category = StepCategory.OFFICIAL_DISCOM.name,
            state = StepProgressState.UPCOMING.name,
            remarks = "Official electricity utility / portal feasibility check (external authority step).",
            officialRef = "",
            dateLabel = "Upcoming",
            photoSummary = ""
        ),
        InstallationStep(
            stepKey = "quotation_confirmation",
            title = "Quotation & Agreement Confirmation",
            category = StepCategory.INTERNAL_COMPANY.name,
            state = StepProgressState.UPCOMING.name,
            remarks = "Final bill of materials and system cost shared for customer approval.",
            officialRef = "",
            dateLabel = "Upcoming",
            photoSummary = ""
        ),
        InstallationStep(
            stepKey = "material_dispatch",
            title = "Solar Material Dispatch",
            category = StepCategory.INTERNAL_COMPANY.name,
            state = StepProgressState.UPCOMING.name,
            remarks = "Panels, inverter, mounting structure, ACDB/DCDB, and earthing kit dispatched.",
            officialRef = "",
            dateLabel = "Upcoming",
            photoSummary = ""
        ),
        InstallationStep(
            stepKey = "installation_work",
            title = "On-Site Installation & Wiring",
            category = StepCategory.INTERNAL_COMPANY.name,
            state = StepProgressState.UPCOMING.name,
            remarks = "Mounting, DC/AC cabling, lightning arrestor, and earthing completion with work photos.",
            officialRef = "",
            dateLabel = "Upcoming",
            photoSummary = ""
        ),
        InstallationStep(
            stepKey = "discom_net_metering",
            title = "Official DISCOM Inspection & Net Meter",
            category = StepCategory.OFFICIAL_DISCOM.name,
            state = StepProgressState.UPCOMING.name,
            remarks = "Official utility inspection, bi-directional meter installation & synchronization.",
            officialRef = "",
            dateLabel = "Upcoming",
            photoSummary = ""
        ),
        InstallationStep(
            stepKey = "commissioning_handover",
            title = "Commissioning & Final Handover",
            category = StepCategory.INTERNAL_COMPANY.name,
            state = StepProgressState.UPCOMING.name,
            remarks = "Final testing, handover dossier, and after-sales service activation.",
            officialRef = "",
            dateLabel = "Upcoming",
            photoSummary = ""
        )
    )
}

data class SolarCalculatorResult(
    val recommendedKw: Double,
    val estimatedMonthlyUnits: Int,
    val estimatedAnnualUnits: Int,
    val estimatedMonthlySavingsInr: Int,
    val estimatedAnnualSavingsInr: Int,
    val requiredShadowFreeAreaSqFt: Int,
    val estimatedProjectCostInr: Int,
    val estimatedPaybackYears: Double,
    val annualCo2OffsetKg: Int
)

object SolarCalculatorEngine {
    fun calculate(
        monthlyBillInr: Double,
        tariffPerUnitInr: Double,
        systemType: SystemType,
        availableAreaSqFt: Double
    ): SolarCalculatorResult {
        val safeTariff = tariffPerUnitInr.coerceAtLeast(3.0)
        val monthlyUnitsNeed = (monthlyBillInr / safeTariff).coerceAtLeast(40.0)
        // Average Indian solar yield ~120 units per kW per month (~4 kWh/day)
        val rawKw = monthlyUnitsNeed / 120.0
        val areaMaxKw = (availableAreaSqFt / 90.0).coerceAtLeast(1.0)
        val recommendedKw = ((rawKw.coerceAtMost(areaMaxKw)).coerceIn(1.0, 50.0) * 2.0).toInt() / 2.0

        val monthlyUnits = (recommendedKw * 120.0).toInt()
        val annualUnits = monthlyUnits * 12
        val monthlySavings = (monthlyUnits * safeTariff).toInt()
        val annualSavings = monthlySavings * 12
        val requiredArea = (recommendedKw * 90.0).toInt()

        val costPerKw = when (systemType) {
            SystemType.ON_GRID -> 58000.0
            SystemType.OFF_GRID -> 72000.0
            SystemType.HYBRID -> 84000.0
            SystemType.AGRI_PUMP -> 66000.0
        }
        val estimatedCost = (recommendedKw * costPerKw).toInt()
        val paybackYears = if (annualSavings > 0) {
            ((estimatedCost.toDouble() / annualSavings.toDouble()) * 10.0).toInt() / 10.0
        } else 0.0
        val co2Kg = (annualUnits * 0.82).toInt()

        return SolarCalculatorResult(
            recommendedKw = recommendedKw,
            estimatedMonthlyUnits = monthlyUnits,
            estimatedAnnualUnits = annualUnits,
            estimatedMonthlySavingsInr = monthlySavings,
            estimatedAnnualSavingsInr = annualSavings,
            requiredShadowFreeAreaSqFt = requiredArea,
            estimatedProjectCostInr = estimatedCost,
            estimatedPaybackYears = paybackYears,
            annualCo2OffsetKg = co2Kg
        )
    }
}
