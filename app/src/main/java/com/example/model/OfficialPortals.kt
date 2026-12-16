package com.bipsasolar.customer.model

import java.net.URI
import java.util.Locale

enum class PortalAccentStyle {
    SOLAR_GREEN,
    SKY_BLUE,
    DEEP_FOREST,
    SOLAR_YELLOW,
    TEAL_MINT
}

data class OfficialPortal(
    val id: String,
    val title: String,
    val url: String,
    val categoryLabel: String,
    val customerDescription: String,
    val developerDescription: String,
    val accentStyle: PortalAccentStyle
)

sealed interface PortalNavigationDecision {
    data class AllowInWebView(val normalizedUrl: String, val host: String) : PortalNavigationDecision
    data class RequiresExternalService(val url: String, val host: String, val reason: String) : PortalNavigationDecision
    data class Blocked(val reason: String) : PortalNavigationDecision
}

object OfficialPortalsCatalog {
    const val ID_MO_BIDYUT = "mo_bidyut"
    const val ID_MY_TATA_POWER_PLUS = "my_tata_power_plus"
    const val ID_TPCODL = "tpcodl"
    const val ID_PM_SURYA_GHAR_VENDOR = "pm_surya_ghar_vendor"
    const val ID_PM_SURYA_GHAR_CONSUMER = "pm_surya_ghar_consumer"

    val portals: List<OfficialPortal> = listOf(
        OfficialPortal(
            id = ID_MO_BIDYUT,
            title = "Mo Bidyut",
            url = "https://mobidyut.com",
            categoryLabel = "Odisha Power Services",
            customerDescription = "Access electricity connection services, bill payments, and consumer utility requests inside the secure in-app browser.",
            developerDescription = "Reference consumer electricity service records, new connection applications, and utility status inside the secure in-app browser.",
            accentStyle = PortalAccentStyle.SOLAR_GREEN
        ),
        OfficialPortal(
            id = ID_MY_TATA_POWER_PLUS,
            title = "My Tata Power Plus",
            url = "https://mytatapowerplus.tatapower.com",
            categoryLabel = "Utility Consumer Portal",
            customerDescription = "View electricity account details, consumption history, and service updates directly inside the app.",
            developerDescription = "Open My Tata Power Plus inside the app for utility account guidance and consumer billing verification.",
            accentStyle = PortalAccentStyle.SKY_BLUE
        ),
        OfficialPortal(
            id = ID_TPCODL,
            title = "TPCODL",
            url = "https://www.tpcentralodisha.com",
            categoryLabel = "DISCOM Official Website",
            customerDescription = "Visit TP Central Odisha Distribution Limited inside the app for official DISCOM notices, rooftop guidelines, and net-metering services.",
            developerDescription = "Access official TPCODL circulars, technical feasibility guidelines, and DISCOM rooftop solar procedures inside the app.",
            accentStyle = PortalAccentStyle.DEEP_FOREST
        ),
        OfficialPortal(
            id = ID_PM_SURYA_GHAR_VENDOR,
            title = "PM Surya Ghar – Vendor Portal",
            url = "https://vendor.pmsuryaghar.gov.in/vendor/#/login",
            categoryLabel = "National Portal · Vendor",
            customerDescription = "Official PM Surya Ghar Vendor login portal used by solar vendors for installation workflow management.",
            developerDescription = "Open the official PM Surya Ghar Vendor Portal login directly inside the app to manage vendor submissions.",
            accentStyle = PortalAccentStyle.SOLAR_YELLOW
        ),
        OfficialPortal(
            id = ID_PM_SURYA_GHAR_CONSUMER,
            title = "PM Surya Ghar – Consumer Portal",
            url = "https://consumer.pmsuryaghar.gov.in/consumer/#/login",
            categoryLabel = "National Portal · Consumer",
            customerDescription = "Sign in directly on the official PM Surya Ghar Consumer Portal inside the app for rooftop solar registration and tracking.",
            developerDescription = "Open the official PM Surya Ghar Consumer Portal login page inside the app when guiding customers through registration.",
            accentStyle = PortalAccentStyle.TEAL_MINT
        )
    )

    val allowedUrls: Set<String> = portals.map { it.url }.toSet()

    fun findById(portalId: String?): OfficialPortal? =
        portals.firstOrNull { it.id == portalId }
}

/**
 * Pure Kotlin URL validation and domain allowlist policy for the In-App Official Portal WebView.
 * Enforces HTTPS-only navigation, preserves query params and SPA hash fragments (#/login),
 * allows approved portal & official government SSO domains, blocks insecure/local schemes,
 * and flags third-party external services for clear user explanation.
 */
object PortalUrlPolicy {

    /** Primary domains of the 5 official portals. */
    private val approvedPortalDomains = setOf(
        "mobidyut.com",
        "tatapower.com",
        "tpcentralodisha.com",
        "pmsuryaghar.gov.in"
    )

    /** Official Indian government / utility SSO, eKYC, and scheme domains that portals redirect to. */
    private val approvedGovernmentAuthDomains = setOf(
        "gov.in",
        "nic.in",
        "jansamarth.in"
    )

    private val blockedSchemes = setOf(
        "javascript",
        "file",
        "content",
        "data",
        "blob",
        "intent",
        "about"
    )

    private val externalAppSchemes = setOf(
        "tel",
        "mailto",
        "upi",
        "sms"
    )

    fun validateInitialPortalUrl(rawUrl: String): PortalNavigationDecision {
        val trimmed = rawUrl.trim()
        if (trimmed !in OfficialPortalsCatalog.allowedUrls) {
            return PortalNavigationDecision.Blocked("Only verified official portal URLs can be opened here.")
        }
        return evaluateNavigationUrl(trimmed)
    }

    fun evaluateNavigationUrl(rawUrl: String): PortalNavigationDecision {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) {
            return PortalNavigationDecision.Blocked("Empty URL cannot be loaded.")
        }

        val uri = try {
            URI(trimmed)
        } catch (_: Exception) {
            return PortalNavigationDecision.Blocked("Malformed URL blocked for security.")
        }

        val scheme = uri.scheme?.lowercase(Locale.US).orEmpty()
        if (scheme in blockedSchemes) {
            return PortalNavigationDecision.Blocked("Unsupported or unsafe URL scheme ($scheme:) blocked.")
        }
        if (scheme in externalAppSchemes) {
            return PortalNavigationDecision.RequiresExternalService(
                url = trimmed,
                host = scheme,
                reason = "This portal link requests an external device service ($scheme:), which is not executed automatically inside the in-app portal browser."
            )
        }
        if (scheme != "https") {
            return PortalNavigationDecision.Blocked("Only encrypted HTTPS connections are permitted for official portals.")
        }

        val host = uri.host?.lowercase(Locale.US)?.trimEnd('.').orEmpty()
        if (host.isEmpty() || isPrivateOrLoopbackHost(host)) {
            return PortalNavigationDecision.Blocked("Invalid or local network address blocked.")
        }

        val matchesApproved = approvedPortalDomains.any { matchesDomain(host, it) } ||
            approvedGovernmentAuthDomains.any { matchesDomain(host, it) }

        return if (matchesApproved) {
            PortalNavigationDecision.AllowInWebView(normalizedUrl = trimmed, host = host)
        } else {
            PortalNavigationDecision.RequiresExternalService(
                url = trimmed,
                host = host,
                reason = "This portal attempted to navigate to an external third-party service ($host). For your security, in-app navigation is restricted to verified official portal and government domains."
            )
        }
    }

    fun isLikelyPdfUrl(url: String, mimeType: String? = null): Boolean {
        if (mimeType.equals("application/pdf", ignoreCase = true)) return true
        val path = try {
            URI(url.trim()).path?.lowercase(Locale.US).orEmpty()
        } catch (_: Exception) {
            url.substringBefore('?').substringBefore('#').lowercase(Locale.US)
        }
        return path.endsWith(".pdf")
    }

    fun sanitizeDownloadFileName(suggestedName: String?, fallbackPrefix: String = "portal_document"): String {
        val clean = suggestedName
            .orEmpty()
            .substringAfterLast('/')
            .substringAfterLast('\\')
            .replace(Regex("[^A-Za-z0-9._\\-]"), "_")
            .trim('.')
            .take(80)
        return clean.ifBlank { "${fallbackPrefix}_${System.currentTimeMillis()}.pdf" }
    }

    private fun matchesDomain(host: String, allowedDomain: String): Boolean =
        host == allowedDomain || host.endsWith(".$allowedDomain")

    private fun isPrivateOrLoopbackHost(host: String): Boolean {
        if (host == "localhost" || host == "127.0.0.1" || host == "::1" || host == "0.0.0.0") return true
        if (host.startsWith("10.") || host.startsWith("192.168.") || host.startsWith("169.254.")) return true
        if (host.startsWith("172.")) {
            val second = host.split('.').getOrNull(1)?.toIntOrNull()
            if (second != null && second in 16..31) return true
        }
        return false
    }
}
