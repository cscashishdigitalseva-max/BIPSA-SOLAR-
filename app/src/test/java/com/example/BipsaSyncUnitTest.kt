package com.bipsasolar.customer

import com.bipsasolar.customer.data.BipsaSyncTracker
import com.bipsasolar.customer.data.SyncIdempotency
import com.bipsasolar.customer.model.BrandIdentity
import com.bipsasolar.customer.model.DeveloperRoleType
import com.bipsasolar.customer.model.DocumentType
import com.bipsasolar.customer.model.OfficialPortalsCatalog
import com.bipsasolar.customer.model.SyncStatus
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BipsaSyncUnitTest {

    @Test
    fun syncTracker_transitionsAccuratelyAcrossOfflineQueueAndServerAck() = runBlocking {
        val tracker = BipsaSyncTracker(context = null)
        // Starts SYNCING until first real server ack
        assertEquals(SyncStatus.SYNCING, tracker.syncState.value.status)
        assertNull(tracker.syncState.value.lastSyncedAtMillis)

        // Go offline -> status becomes OFFLINE, queued write increments pending count and never reports SYNCED
        tracker.onNetworkChanged(false)
        assertEquals(SyncStatus.OFFLINE, tracker.syncState.value.status)
        tracker.onWriteStarted()
        assertEquals(SyncStatus.OFFLINE, tracker.syncState.value.status)
        assertEquals(1, tracker.syncState.value.pendingWritesCount)

        // Reconnect while write is still pending -> SYNCING (not yet SYNCED)
        tracker.onNetworkChanged(true)
        assertEquals(SyncStatus.SYNCING, tracker.syncState.value.status)

        // Server ack received -> SYNCED with real timestamp
        tracker.onWriteAcknowledged()
        assertEquals(SyncStatus.SYNCED, tracker.syncState.value.status)
        assertEquals(0, tracker.syncState.value.pendingWritesCount)
        assertNotNull(tracker.syncState.value.lastSyncedAtMillis)
    }

    @Test
    fun syncTracker_reportsFailureAndSupportsSafeRetry() = runBlocking {
        val tracker = BipsaSyncTracker(context = null)
        var retriedCount = 0

        tracker.onWriteStarted()
        tracker.onWriteFailed("Network timeout") {
            retriedCount += 1
            tracker.onWriteStarted()
            tracker.onWriteAcknowledged()
        }

        assertEquals(SyncStatus.SYNC_FAILED, tracker.syncState.value.status)
        assertEquals("Network timeout", tracker.syncState.value.errorMessage)
        assertTrue(tracker.syncState.value.canRetry)

        val didRetry = tracker.retryLastFailedWrite()
        assertTrue(didRetry)
        assertEquals(1, retriedCount)
        assertEquals(SyncStatus.SYNCED, tracker.syncState.value.status)
        assertNull(tracker.syncState.value.errorMessage)
        assertFalse(tracker.syncState.value.canRetry)
    }

    @Test
    fun syncIdempotency_generatesValidDeterministicIdsAndPrivateStoragePaths() {
        val idRegex = Regex("^[a-zA-Z0-9_\\-]{1,128}$")
        val storageRegex = Regex("^customer_documents/[a-zA-Z0-9_\\-]+/[a-zA-Z0-9_\\-]+/[a-zA-Z0-9_\\-.]+$")

        val subId1 = SyncIdempotency.generateClientSubmissionId("user_12345")
        val subId2 = SyncIdempotency.generateClientSubmissionId("user_12345")
        assertTrue(idRegex.matches(subId1))
        assertTrue(idRegex.matches(subId2))
        assertNotEquals(subId1, subId2)

        // KYC document IDs are deterministic per application + docType (prevents duplicate slots)
        val docIdA = SyncIdempotency.documentRecordId(subId1, DocumentType.AADHAAR)
        val docIdB = SyncIdempotency.documentRecordId(subId1, DocumentType.AADHAAR)
        assertEquals(docIdA, docIdB)
        assertTrue(idRegex.matches(docIdA))

        // Private storage path matches app-private document regex and is NEVER a public URL
        val path = SyncIdempotency.privateStoragePath("user_12345", subId1, DocumentType.ELECTRICITY_BILL, "my bill (final).pdf")
        assertTrue("Path $path should match private storage regex", storageRegex.matches(path))
        assertFalse(path.startsWith("http"))

        // SHA-256 hex is deterministic 64-char hex
        val hash1 = SyncIdempotency.sha256Hex("bipsa-solar-doc-payload")
        val hash2 = SyncIdempotency.sha256Hex("bipsa-solar-doc-payload")
        assertEquals(64, hash1.length)
        assertEquals(hash1, hash2)
    }

    @Test
    fun officialBrandIdentityAndPortals_remainExactAndUnmodified() {
        assertEquals("BIPSA SOLAR - AGREE SOLUTION & SERVICE", BrandIdentity.COMPANY_NAME)
        assertEquals("BIPSA SOLAR & AGRI SOLUTION", BrandIdentity.REGISTERED_BUSINESS_NAME)
        assertEquals("TPCODL/P&S/26/PMSGMBY/CR/7404", BrandIdentity.REGISTRATION_NUMBER)
        assertEquals("Your Energy, Your Growth, Our Commitment", BrandIdentity.OFFICIAL_TAGLINE)
        assertEquals(DeveloperRoleType.SUPER_ADMIN, DeveloperRoleType.fromRaw("SUPER_ADMIN"))
        assertEquals(DeveloperRoleType.VERIFIER, DeveloperRoleType.fromRaw("VERIFIER"))
        assertEquals(DeveloperRoleType.OPERATIONS, DeveloperRoleType.fromRaw("OPERATIONS"))
        assertEquals(DeveloperRoleType.SUPPORT, DeveloperRoleType.fromRaw("SUPPORT"))

        assertEquals(5, OfficialPortalsCatalog.portals.size)
        val urls = OfficialPortalsCatalog.portals.map { it.url }
        assertTrue(urls.contains("https://mobidyut.com"))
        assertTrue(urls.contains("https://mytatapowerplus.tatapower.com"))
        assertTrue(urls.contains("https://www.tpcentralodisha.com"))
        assertTrue(urls.contains("https://vendor.pmsuryaghar.gov.in/vendor/#/login"))
        assertTrue(urls.contains("https://consumer.pmsuryaghar.gov.in/consumer/#/login"))
    }

    @Test
    fun documentValidation_enforcesSupportedTypesAndMaxSize() {
        val jpg = com.bipsasolar.customer.data.DocumentPackageGenerator.validateDocumentFile(
            fileName = "aadhaar_front.jpg",
            reportedMime = "image/jpeg",
            sizeBytes = 512_000L
        )
        assertTrue(jpg is com.bipsasolar.customer.data.DocumentValidationResult.Valid)

        val png = com.bipsasolar.customer.data.DocumentPackageGenerator.validateDocumentFile(
            fileName = "pan_scan.png",
            reportedMime = "image/png",
            sizeBytes = 250_000L,
            imageOnly = true
        )
        assertTrue(png is com.bipsasolar.customer.data.DocumentValidationResult.Valid)

        val pdf = com.bipsasolar.customer.data.DocumentPackageGenerator.validateDocumentFile(
            fileName = "electricity_bill.pdf",
            reportedMime = "application/pdf",
            sizeBytes = 2_000_000L,
            pdfOnly = true
        )
        assertTrue(pdf is com.bipsasolar.customer.data.DocumentValidationResult.Valid)

        val rejectedType = com.bipsasolar.customer.data.DocumentPackageGenerator.validateDocumentFile(
            fileName = "archive.zip",
            reportedMime = "application/zip",
            sizeBytes = 10_000L
        )
        assertTrue(rejectedType is com.bipsasolar.customer.data.DocumentValidationResult.Invalid)

        val rejectedPdfWhenImageOnly = com.bipsasolar.customer.data.DocumentPackageGenerator.validateDocumentFile(
            fileName = "bill.pdf",
            reportedMime = "application/pdf",
            sizeBytes = 10_000L,
            imageOnly = true
        )
        assertTrue(rejectedPdfWhenImageOnly is com.bipsasolar.customer.data.DocumentValidationResult.Invalid)

        val oversized = com.bipsasolar.customer.data.DocumentPackageGenerator.validateDocumentFile(
            fileName = "huge_scan.jpg",
            reportedMime = "image/jpeg",
            sizeBytes = com.bipsasolar.customer.data.DocumentPackageGenerator.MAX_DOCUMENT_SIZE_BYTES + 1L
        )
        assertTrue(oversized is com.bipsasolar.customer.data.DocumentValidationResult.Invalid)

        val emptyFile = com.bipsasolar.customer.data.DocumentPackageGenerator.validateDocumentFile(
            fileName = "empty.pdf",
            reportedMime = "application/pdf",
            sizeBytes = 0L
        )
        assertTrue(emptyFile is com.bipsasolar.customer.data.DocumentValidationResult.Invalid)

        assertTrue(DocumentType.customerUploadDocs.containsAll(
            listOf(
                DocumentType.AADHAAR,
                DocumentType.AADHAAR_BACK,
                DocumentType.PAN,
                DocumentType.ELECTRICITY_BILL,
                DocumentType.BANK_PASSBOOK,
                DocumentType.SIGNATURE,
                DocumentType.SUPPORTING_DOC
            )
        ))
    }

    @Test
    fun solarGalleryCatalog_hasAllCategoriesStepsDiagramsPortalsAndEmiMath() {
        assertEquals(5, com.bipsasolar.customer.model.GalleryCategoryId.entries.size)
        assertEquals(10, com.bipsasolar.customer.model.SolarGalleryCatalog.installationSteps.size)
        assertEquals(
            (1..10).toList(),
            com.bipsasolar.customer.model.SolarGalleryCatalog.installationSteps.map { it.stepNumber }
        )
        assertEquals(
            "https://consumer.pmsuryaghar.gov.in/consumer/#/login",
            com.bipsasolar.customer.model.SolarGalleryCatalog.PM_SURYA_GHAR_CONSUMER_URL
        )
        assertEquals(3, com.bipsasolar.customer.model.SolarDiagramType.entries.size)
        com.bipsasolar.customer.model.SolarDiagramType.entries.forEach { dType ->
            assertTrue(com.bipsasolar.customer.model.SolarGalleryCatalog.diagramComponents[dType].orEmpty().isNotEmpty())
        }
        assertTrue(com.bipsasolar.customer.model.SolarGalleryCatalog.galleryPhotos.size >= 5)
        assertTrue(com.bipsasolar.customer.model.SolarGalleryCatalog.PM_SURYA_GHAR_DISCLAIMER_OR.isNotBlank())
        assertTrue(com.bipsasolar.customer.model.SolarGalleryCatalog.LOAN_DISCLAIMER_OR.isNotBlank())
        assertTrue(com.bipsasolar.customer.model.SolarGalleryCatalog.ELECTRICAL_SAFETY_NOTICE_OR.isNotBlank())
        assertTrue(com.bipsasolar.customer.model.SolarGalleryCatalog.AGRI_FENCE_SAFETY_NOTICE_OR.isNotBlank())

        // Neutral EMI math verification
        val zeroRate = com.bipsasolar.customer.model.SolarGalleryCatalog.calculateMonthlyEmi(120_000.0, 0.0, 12)
        assertEquals(10_000.0, zeroRate.monthlyEmi, 0.01)
        assertEquals(0.0, zeroRate.totalInterest, 0.01)

        val standard = com.bipsasolar.customer.model.SolarGalleryCatalog.calculateMonthlyEmi(100_000.0, 12.0, 12)
        assertTrue(standard.monthlyEmi > 8800.0 && standard.monthlyEmi < 8900.0)
        assertTrue(standard.totalPayment > 100_000.0)

        val invalid = com.bipsasolar.customer.model.SolarGalleryCatalog.calculateMonthlyEmi(0.0, 10.0, 0)
        assertEquals(0.0, invalid.monthlyEmi, 0.0)
    }

    @Test
    fun portalUrlPolicy_allowsAllFiveExactPortalsAndPreservesHashFragments() {
        val expected = listOf(
            "https://mobidyut.com" to "mobidyut.com",
            "https://mytatapowerplus.tatapower.com" to "mytatapowerplus.tatapower.com",
            "https://www.tpcentralodisha.com" to "www.tpcentralodisha.com",
            "https://vendor.pmsuryaghar.gov.in/vendor/#/login" to "vendor.pmsuryaghar.gov.in",
            "https://consumer.pmsuryaghar.gov.in/consumer/#/login" to "consumer.pmsuryaghar.gov.in"
        )

        expected.forEach { (url, expectedHost) ->
            val decision = com.bipsasolar.customer.model.PortalUrlPolicy.validateInitialPortalUrl(url)
            assertTrue(
                "Expected $url to be allowed in WebView but got $decision",
                decision is com.bipsasolar.customer.model.PortalNavigationDecision.AllowInWebView
            )
            val allowed = decision as com.bipsasolar.customer.model.PortalNavigationDecision.AllowInWebView
            assertEquals(url, allowed.normalizedUrl)
            assertEquals(expectedHost, allowed.host)
        }

        // Verify exact lookup by ID for all 5 portals
        assertNotNull(OfficialPortalsCatalog.findById(OfficialPortalsCatalog.ID_MO_BIDYUT))
        assertNotNull(OfficialPortalsCatalog.findById(OfficialPortalsCatalog.ID_MY_TATA_POWER_PLUS))
        assertNotNull(OfficialPortalsCatalog.findById(OfficialPortalsCatalog.ID_TPCODL))
        assertNotNull(OfficialPortalsCatalog.findById(OfficialPortalsCatalog.ID_PM_SURYA_GHAR_VENDOR))
        assertNotNull(OfficialPortalsCatalog.findById(OfficialPortalsCatalog.ID_PM_SURYA_GHAR_CONSUMER))
        assertNull(OfficialPortalsCatalog.findById("unknown_portal"))

        // Initial URL check rejects non-catalog URLs
        val nonCatalog = com.bipsasolar.customer.model.PortalUrlPolicy.validateInitialPortalUrl(
            "https://evil.example.com/login"
        )
        assertTrue(nonCatalog is com.bipsasolar.customer.model.PortalNavigationDecision.Blocked)
    }

    @Test
    fun portalUrlPolicy_enforcesHttpsDomainAllowlistBlocksUnsafeSchemesAndSanitizesFiles() {
        // Approved HTTPS redirects & government SSO domains stay in WebView with query/hash preserved
        val govtRedirect = com.bipsasolar.customer.model.PortalUrlPolicy.evaluateNavigationUrl(
            "https://janparichay.meripehchaan.gov.in/v1/api/login?service=pmsuryaghar#/step2"
        )
        assertTrue(govtRedirect is com.bipsasolar.customer.model.PortalNavigationDecision.AllowInWebView)
        assertEquals(
            "https://janparichay.meripehchaan.gov.in/v1/api/login?service=pmsuryaghar#/step2",
            (govtRedirect as com.bipsasolar.customer.model.PortalNavigationDecision.AllowInWebView).normalizedUrl
        )

        val tpcodlSubpage = com.bipsasolar.customer.model.PortalUrlPolicy.evaluateNavigationUrl(
            "https://www.tpcentralodisha.com/bill/pay?ca=123456"
        )
        assertTrue(tpcodlSubpage is com.bipsasolar.customer.model.PortalNavigationDecision.AllowInWebView)

        // Third-party external HTTPS domain and external device schemes trigger clear external-service dialog
        val thirdParty = com.bipsasolar.customer.model.PortalUrlPolicy.evaluateNavigationUrl(
            "https://payments.example-bank.com/checkout"
        )
        assertTrue(thirdParty is com.bipsasolar.customer.model.PortalNavigationDecision.RequiresExternalService)

        val telLink = com.bipsasolar.customer.model.PortalUrlPolicy.evaluateNavigationUrl("tel:1912")
        assertTrue(telLink is com.bipsasolar.customer.model.PortalNavigationDecision.RequiresExternalService)

        val upiLink = com.bipsasolar.customer.model.PortalUrlPolicy.evaluateNavigationUrl("upi://pay?pa=test@upi")
        assertTrue(upiLink is com.bipsasolar.customer.model.PortalNavigationDecision.RequiresExternalService)

        // Insecure HTTP, dangerous schemes, and local/private network addresses are strictly blocked
        val blockedInputs = listOf(
            "http://mobidyut.com",
            "http://consumer.pmsuryaghar.gov.in/consumer/#/login",
            "javascript:alert(1)",
            "file:///etc/passwd",
            "content://com.example.provider/secret",
            "data:text/html,<script>alert(1)</script>",
            "intent://scan/#Intent;scheme=zxing;end",
            "https://localhost/admin",
            "https://127.0.0.1/internal",
            "https://192.168.1.1/router",
            "https://10.0.0.1/private",
            ""
        )
        blockedInputs.forEach { badUrl ->
            val result = com.bipsasolar.customer.model.PortalUrlPolicy.evaluateNavigationUrl(badUrl)
            assertTrue(
                "Expected '$badUrl' to be blocked, got $result",
                result is com.bipsasolar.customer.model.PortalNavigationDecision.Blocked
            )
        }

        // PDF URL detection & download filename sanitization (prevents path traversal)
        assertTrue(
            com.bipsasolar.customer.model.PortalUrlPolicy.isLikelyPdfUrl(
                "https://www.tpcentralodisha.com/docs/net_meter_form.pdf?v=2"
            )
        )
        assertTrue(
            com.bipsasolar.customer.model.PortalUrlPolicy.isLikelyPdfUrl(
                "https://consumer.pmsuryaghar.gov.in/download?id=99",
                mimeType = "application/pdf"
            )
        )
        assertFalse(
            com.bipsasolar.customer.model.PortalUrlPolicy.isLikelyPdfUrl(
                "https://mobidyut.com/dashboard",
                mimeType = "text/html"
            )
        )

        val safeName = com.bipsasolar.customer.model.PortalUrlPolicy.sanitizeDownloadFileName(
            "../../etc/shadow?bad=1.pdf"
        )
        assertFalse(safeName.contains("/"))
        assertFalse(safeName.contains(".."))
        assertTrue(safeName.endsWith(".pdf"))
    }
}
