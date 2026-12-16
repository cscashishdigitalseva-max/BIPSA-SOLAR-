package com.bipsasolar.customer.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.os.Message
import android.os.ParcelFileDescriptor
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.SslErrorHandler
import android.webkit.URLUtil
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bipsasolar.customer.data.DocumentPackageGenerator
import com.bipsasolar.customer.model.OfficialPortal
import com.bipsasolar.customer.model.PortalNavigationDecision
import com.bipsasolar.customer.model.PortalUrlPolicy
import com.bipsasolar.customer.ui.theme.BipsaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

private const val MAX_PORTAL_DOWNLOAD_BYTES: Long = 25L * 1024L * 1024L

private data class PortalLoadError(
    val title: String,
    val message: String,
    val isOffline: Boolean
)

/**
 * Reusable hardened Android WebView In-App Browser for BIPSA - SOLAR Official Portals.
 * - Opens all 5 official portal URLs inside the app (no Chrome/ACTION_VIEW/Custom Tabs redirect)
 * - Preserves exact URL paths, query parameters, and SPA hash fragments (#/login)
 * - Enforces HTTPS-only + approved portal & government domain allowlist via PortalUrlPolicy
 * - Supports modern government portals (JS, DOM Storage, Cookies, file uploads, downloads & in-app PDF preview)
 * - Never collects or stores portal passwords or OTPs, never injects JS, never bypasses security
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfficialPortalWebViewScreen(
    portal: OfficialPortal,
    onFeedback: (String) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val ext = BipsaTheme.extended

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var pageTitle by remember(portal.id) { mutableStateOf(portal.title) }
    var currentHost by remember(portal.id) {
        val initial = PortalUrlPolicy.validateInitialPortalUrl(portal.url)
        mutableStateOf((initial as? PortalNavigationDecision.AllowInWebView)?.host ?: portal.title)
    }
    var loadingProgress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var canGoBackInWebView by remember { mutableStateOf(false) }
    var loadError by remember(portal.id) { mutableStateOf<PortalLoadError?>(null) }
    var externalNotice by remember { mutableStateOf<PortalNavigationDecision.RequiresExternalService?>(null) }
    var isDownloadingFile by remember { mutableStateOf(false) }
    var activePdfFile by remember { mutableStateOf<File?>(null) }

    // File upload callback for WebChromeClient.onShowFileChooser
    var pendingFileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }

    val singleDocUploadLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val callback = pendingFileCallback
        pendingFileCallback = null
        callback?.onReceiveValue(if (uri != null) arrayOf(uri) else null)
    }

    val multiDocUploadLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        val callback = pendingFileCallback
        pendingFileCallback = null
        callback?.onReceiveValue(if (uris.isNotEmpty()) uris.toTypedArray() else null)
    }

    fun startSecurePortalDownload(
        downloadUrl: String,
        contentDisposition: String?,
        mimeType: String?,
        userAgent: String?
    ) {
        val decision = PortalUrlPolicy.evaluateNavigationUrl(downloadUrl)
        when (decision) {
            is PortalNavigationDecision.Blocked -> {
                onFeedback(decision.reason)
                return
            }
            is PortalNavigationDecision.RequiresExternalService -> {
                externalNotice = decision
                return
            }
            is PortalNavigationDecision.AllowInWebView -> Unit
        }
        if (!isNetworkConnected(context)) {
            onFeedback("You appear to be offline. Reconnect to download documents.")
            return
        }

        isDownloadingFile = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                downloadPortalFileSafely(
                    context = context,
                    downloadUrl = downloadUrl,
                    contentDisposition = contentDisposition,
                    mimeType = mimeType,
                    userAgent = userAgent
                )
            }
            isDownloadingFile = false
            result.fold(
                onSuccess = { (file, resolvedMime) ->
                    val isPdf = resolvedMime.equals("application/pdf", ignoreCase = true) ||
                        file.name.endsWith(".pdf", ignoreCase = true) ||
                        hasPdfSignature(file)
                    if (isPdf) {
                        activePdfFile = file
                    } else {
                        try {
                            DocumentPackageGenerator.shareFile(
                                context = context,
                                file = file,
                                mimeType = resolvedMime.ifBlank { "application/octet-stream" },
                                chooserTitle = "Save or Open ${file.name}"
                            )
                            onFeedback("Downloaded ${file.name}")
                        } catch (_: Exception) {
                            onFeedback("File saved inside app cache: ${file.name}")
                        }
                    }
                },
                onFailure = { err ->
                    onFeedback(err.message ?: "Unable to download file from portal.")
                }
            )
        }
    }

    fun reloadOrLoadInitial() {
        if (!isNetworkConnected(context)) {
            isLoading = false
            loadError = PortalLoadError(
                title = "No Internet Connection",
                message = "Connect to mobile data or Wi-Fi to access ${portal.title}.",
                isOffline = true
            )
            return
        }
        val initialDecision = PortalUrlPolicy.validateInitialPortalUrl(portal.url)
        if (initialDecision !is PortalNavigationDecision.AllowInWebView) {
            isLoading = false
            loadError = PortalLoadError(
                title = "Blocked Portal URL",
                message = (initialDecision as? PortalNavigationDecision.Blocked)?.reason
                    ?: "URL did not pass official portal validation.",
                isOffline = false
            )
            return
        }
        loadError = null
        isLoading = true
        val view = webViewRef ?: return
        if (view.url.isNullOrBlank()) {
            view.loadUrl(initialDecision.normalizedUrl)
        } else {
            view.reload()
        }
    }

    // Check offline status on first entry
    LaunchedEffect(portal.id) {
        if (!isNetworkConnected(context)) {
            isLoading = false
            loadError = PortalLoadError(
                title = "No Internet Connection",
                message = "Connect to mobile data or Wi-Fi to load ${portal.title}.",
                isOffline = true
            )
        }
    }

    // Android Back button navigates WebView history first before closing the browser screen
    BackHandler(enabled = true) {
        val view = webViewRef
        if (view != null && view.canGoBack()) {
            loadError = null
            view.goBack()
        } else {
            onClose()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            pendingFileCallback?.onReceiveValue(null)
            pendingFileCallback = null
            webViewRef?.let { view ->
                view.stopLoading()
                view.webChromeClient = null
                view.destroy()
            }
            webViewRef = null
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = pageTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "HTTPS encrypted connection",
                                    tint = ext.solarGreen,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = currentHost,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                val view = webViewRef
                                if (view != null && view.canGoBack()) {
                                    loadError = null
                                    view.goBack()
                                } else {
                                    onClose()
                                }
                            },
                            modifier = Modifier.testTag("portal_webview_back")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (canGoBackInWebView) "Previous webpage" else "Close portal browser"
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { reloadOrLoadInitial() },
                            modifier = Modifier.testTag("portal_webview_refresh")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Refresh page")
                        }
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("portal_webview_close")
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Close browser")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )

                // Privacy & Official Portal Banner Strip
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = ext.solarGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Official Portal · BIPSA SOLAR never collects or stores your portal passwords or OTPs.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (isLoading || isDownloadingFile) {
                    if (isDownloadingFile || loadingProgress <= 0 || loadingProgress >= 100) {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp),
                            color = ext.solarGreen
                        )
                    } else {
                        LinearProgressIndicator(
                            progress = { loadingProgress / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp),
                            color = ext.solarGreen
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .testTag("portal_webview_container_${portal.id}")
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    createHardenedPortalWebView(
                        context = ctx,
                        portal = portal,
                        onTitleChanged = { newTitle ->
                            if (!newTitle.isNullOrBlank()) {
                                pageTitle = newTitle
                            }
                        },
                        onHostChanged = { host ->
                            if (host.isNotBlank()) currentHost = host
                        },
                        onProgressChanged = { progress ->
                            loadingProgress = progress
                            isLoading = progress in 1..99
                        },
                        onNavigationStateChanged = { canBack ->
                            canGoBackInWebView = canBack
                        },
                        onPageStarted = {
                            isLoading = true
                            loadError = null
                        },
                        onPageFinished = { view ->
                            isLoading = false
                            canGoBackInWebView = view.canGoBack()
                        },
                        onError = { err ->
                            isLoading = false
                            loadError = err
                        },
                        onExternalServiceRequired = { decision ->
                            externalNotice = decision
                        },
                        onBlockedNavigation = { reason ->
                            onFeedback(reason)
                        },
                        onDownloadRequested = { url, disposition, mime, ua ->
                            startSecurePortalDownload(url, disposition, mime, ua)
                        },
                        onFileChooserRequested = { callback, params ->
                            pendingFileCallback?.onReceiveValue(null)
                            pendingFileCallback = callback
                            val mimeTypes = extractAllowedPickerMimeTypes(params?.acceptTypes)
                            val allowMultiple = params?.mode == WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE
                            try {
                                if (allowMultiple) {
                                    multiDocUploadLauncher.launch(mimeTypes)
                                } else {
                                    singleDocUploadLauncher.launch(mimeTypes)
                                }
                                true
                            } catch (_: Exception) {
                                pendingFileCallback?.onReceiveValue(null)
                                pendingFileCallback = null
                                onFeedback("Unable to open Android file picker.")
                                false
                            }
                        }
                    ).also { created ->
                        webViewRef = created
                        if (isNetworkConnected(ctx)) {
                            val decision = PortalUrlPolicy.validateInitialPortalUrl(portal.url)
                            if (decision is PortalNavigationDecision.AllowInWebView) {
                                created.loadUrl(decision.normalizedUrl)
                            } else {
                                isLoading = false
                                loadError = PortalLoadError(
                                    title = "Blocked Portal URL",
                                    message = (decision as? PortalNavigationDecision.Blocked)?.reason
                                        ?: "Invalid portal URL.",
                                    isOffline = false
                                )
                            }
                        }
                    }
                }
            )

            // Downloading indicator badge
            if (isDownloadingFile) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 6.dp,
                    border = BorderStroke(1.dp, ext.solarGreen.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = ext.solarGreen
                        )
                        Text(
                            text = "Downloading portal document securely...",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Offline / Load Error Overlay Screen with Retry
            val activeErr = loadError
            if (activeErr != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = if (activeErr.isOffline) Icons.Filled.CloudOff else Icons.Filled.WarningAmber,
                                contentDescription = null,
                                tint = if (activeErr.isOffline) ext.skyBlue else ext.rejected,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = activeErr.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = activeErr.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onClose,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Back")
                                }
                                Button(
                                    onClick = { reloadOrLoadInitial() },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = ext.solarGreen),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("portal_webview_retry")
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Retry")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Explanation dialog when a portal requests a third-party external service / auth host
    val extReq = externalNotice
    if (extReq != null) {
        AlertDialog(
            onDismissRequest = { externalNotice = null },
            icon = { Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = ext.reupload) },
            title = { Text("External Service Requested") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = extReq.reason,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = extReq.url,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(extReq.url))
                        externalNotice = null
                        onFeedback("Copied link to clipboard.")
                    }
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Copy Link")
                }
            },
            dismissButton = {
                TextButton(onClick = { externalNotice = null }) {
                    Text("Stay in Portal")
                }
            }
        )
    }

    // In-App PDF Preview Dialog using Android PdfRenderer (no external browser needed)
    val pdfToView = activePdfFile
    if (pdfToView != null) {
        InAppPdfViewerDialog(
            pdfFile = pdfToView,
            onShare = {
                try {
                    DocumentPackageGenerator.shareFile(
                        context = context,
                        file = pdfToView,
                        mimeType = "application/pdf",
                        chooserTitle = "Share or Save ${pdfToView.name}"
                    )
                } catch (_: Exception) {
                    onFeedback("Unable to share PDF file.")
                }
            },
            onDismiss = { activePdfFile = null }
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun createHardenedPortalWebView(
    context: Context,
    portal: OfficialPortal,
    onTitleChanged: (String?) -> Unit,
    onHostChanged: (String) -> Unit,
    onProgressChanged: (Int) -> Unit,
    onNavigationStateChanged: (Boolean) -> Unit,
    onPageStarted: () -> Unit,
    onPageFinished: (WebView) -> Unit,
    onError: (PortalLoadError) -> Unit,
    onExternalServiceRequired: (PortalNavigationDecision.RequiresExternalService) -> Unit,
    onBlockedNavigation: (String) -> Unit,
    onDownloadRequested: (String, String?, String?, String?) -> Unit,
    onFileChooserRequested: (ValueCallback<Array<Uri>>, WebChromeClient.FileChooserParams?) -> Boolean
): WebView {
    return WebView(context).apply {
        setBackgroundColor(AndroidColor.WHITE)

        settings.apply {
            // Modern government portal compatibility (Angular/React SPAs, hash routing, sessions)
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            loadsImagesAutomatically = true
            useWideViewPort = true
            loadWithOverviewMode = true
            builtInZoomControls = true
            displayZoomControls = false
            setSupportMultipleWindows(true)
            javaScriptCanOpenWindowsAutomatically = false

            // Strict security hardening: disallow local file/content URI access and cleartext mixed content
            allowFileAccess = false
            allowContentAccess = false
            @Suppress("DEPRECATION")
            allowFileAccessFromFileURLs = false
            @Suppress("DEPRECATION")
            allowUniversalAccessFromFileURLs = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                safeBrowsingEnabled = true
            }
        }

        // Enable cookies for official portal sessions, OTP flows, and CAPTCHA validation
        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(this, true)

        setDownloadListener(DownloadListener { url, userAgent, contentDisposition, mimetype, _ ->
            onDownloadRequested(url, contentDisposition, mimetype, userAgent)
        })

        webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val targetUrl = request.url?.toString().orEmpty()
                return when (val decision = PortalUrlPolicy.evaluateNavigationUrl(targetUrl)) {
                    is PortalNavigationDecision.AllowInWebView -> {
                        if (PortalUrlPolicy.isLikelyPdfUrl(targetUrl)) {
                            onDownloadRequested(targetUrl, null, "application/pdf", view.settings.userAgentString)
                            true
                        } else {
                            onHostChanged(decision.host)
                            false
                        }
                    }
                    is PortalNavigationDecision.RequiresExternalService -> {
                        onExternalServiceRequired(decision)
                        true
                    }
                    is PortalNavigationDecision.Blocked -> {
                        onBlockedNavigation(decision.reason)
                        true
                    }
                }
            }

            override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                onPageStarted()
                if (!url.isNullOrBlank()) {
                    val decision = PortalUrlPolicy.evaluateNavigationUrl(url)
                    if (decision is PortalNavigationDecision.AllowInWebView) {
                        onHostChanged(decision.host)
                    }
                }
                onNavigationStateChanged(view.canGoBack())
            }

            override fun onPageFinished(view: WebView, url: String?) {
                super.onPageFinished(view, url)
                onPageFinished(view)
            }

            override fun onReceivedError(
                view: WebView,
                request: WebResourceRequest,
                error: WebResourceError
            ) {
                super.onReceivedError(view, request, error)
                if (!request.isForMainFrame) return
                val offline = !isNetworkConnected(context)
                val desc = error.description?.toString().orEmpty()
                onError(
                    PortalLoadError(
                        title = if (offline) "No Internet Connection" else "Unable to Load ${portal.title}",
                        message = if (offline) {
                            "Please check your internet connection and tap Retry."
                        } else {
                            "The official portal could not be reached right now${if (desc.isNotBlank()) " ($desc)" else ""}. Please try again."
                        },
                        isOffline = offline
                    )
                )
            }

            override fun onReceivedHttpError(
                view: WebView,
                request: WebResourceRequest,
                errorResponse: WebResourceResponse
            ) {
                super.onReceivedHttpError(view, request, errorResponse)
                if (request.isForMainFrame && errorResponse.statusCode >= 500) {
                    onError(
                        PortalLoadError(
                            title = "Portal Temporarily Unavailable",
                            message = "${portal.title} returned server status ${errorResponse.statusCode}. Please try again shortly.",
                            isOffline = false
                        )
                    )
                }
            }

            override fun onReceivedSslError(
                view: WebView,
                handler: SslErrorHandler,
                error: SslError
            ) {
                // Never bypass TLS certificate errors
                handler.cancel()
                onError(
                    PortalLoadError(
                        title = "Secure Connection Failed",
                        message = "The portal's HTTPS security certificate could not be verified. Connection was stopped for your safety.",
                        isOffline = false
                    )
                )
            }
        }

        webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                onProgressChanged(newProgress)
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                onTitleChanged(title)
            }

            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                return onFileChooserRequested(filePathCallback, fileChooserParams)
            }

            override fun onCreateWindow(
                view: WebView,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: Message?
            ): Boolean {
                // Route target="_blank" popup links safely through the same PortalUrlPolicy inside this WebView
                val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                val tempWebView = WebView(context).apply {
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(popupView: WebView, req: WebResourceRequest): Boolean {
                            val popupUrl = req.url?.toString().orEmpty()
                            when (val decision = PortalUrlPolicy.evaluateNavigationUrl(popupUrl)) {
                                is PortalNavigationDecision.AllowInWebView -> {
                                    if (PortalUrlPolicy.isLikelyPdfUrl(popupUrl)) {
                                        onDownloadRequested(popupUrl, null, "application/pdf", view.settings.userAgentString)
                                    } else {
                                        view.loadUrl(decision.normalizedUrl)
                                    }
                                }
                                is PortalNavigationDecision.RequiresExternalService -> {
                                    onExternalServiceRequired(decision)
                                }
                                is PortalNavigationDecision.Blocked -> {
                                    onBlockedNavigation(decision.reason)
                                }
                            }
                            popupView.destroy()
                            return true
                        }
                    }
                }
                transport.webView = tempWebView
                resultMsg.sendToTarget()
                return true
            }
        }
    }
}

@Composable
private fun InAppPdfViewerDialog(
    pdfFile: File,
    onShare: () -> Unit,
    onDismiss: () -> Unit
) {
    val ext = BipsaTheme.extended
    var pageCount by remember(pdfFile) { mutableIntStateOf(0) }
    var currentPageIndex by remember(pdfFile) { mutableIntStateOf(0) }
    var renderedBitmap by remember(pdfFile) { mutableStateOf<Bitmap?>(null) }
    var renderError by remember(pdfFile) { mutableStateOf<String?>(null) }

    LaunchedEffect(pdfFile, currentPageIndex) {
        val result = withContext(Dispatchers.IO) {
            runCatching {
                ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        val total = renderer.pageCount
                        if (total <= 0) throw IllegalStateException("PDF contains no pages.")
                        val safeIdx = currentPageIndex.coerceIn(0, total - 1)
                        renderer.openPage(safeIdx).use { page ->
                            val scale = 2
                            val bmp = Bitmap.createBitmap(
                                (page.width * scale).coerceAtMost(2048),
                                (page.height * scale).coerceAtMost(2800),
                                Bitmap.Config.ARGB_8888
                            )
                            bmp.eraseColor(AndroidColor.WHITE)
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            total to bmp
                        }
                    }
                }
            }
        }
        result.fold(
            onSuccess = { (total, bmp) ->
                pageCount = total
                renderedBitmap = bmp
                renderError = null
            },
            onFailure = { err ->
                renderError = err.message ?: "Unable to render PDF preview."
            }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
                .testTag("in_app_pdf_viewer_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = ext.skyBlue)
                        Column {
                            Text(
                                text = pdfFile.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (pageCount > 0) {
                                Text(
                                    text = "Page ${currentPageIndex + 1} of $pageCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Filled.Share, contentDescription = "Share or save PDF", tint = ext.solarGreen)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close PDF preview")
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color(0xFF10201D))
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = renderedBitmap
                    when {
                        renderError != null -> Text(
                            text = renderError.orEmpty(),
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        bmp != null -> Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "PDF page ${currentPageIndex + 1}",
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier.fillMaxWidth()
                        )
                        else -> CircularProgressIndicator(color = ext.solarYellow)
                    }
                }

                if (pageCount > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { if (currentPageIndex > 0) currentPageIndex -= 1 },
                            enabled = currentPageIndex > 0
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Prev")
                        }
                        Text("${currentPageIndex + 1} / $pageCount", style = MaterialTheme.typography.labelLarge)
                        Button(
                            onClick = { if (currentPageIndex < pageCount - 1) currentPageIndex += 1 },
                            enabled = currentPageIndex < pageCount - 1,
                            colors = ButtonDefaults.buttonColors(containerColor = ext.solarGreen)
                        ) {
                            Text("Next")
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

private fun isNetworkConnected(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

private fun extractAllowedPickerMimeTypes(acceptTypes: Array<String>?): Array<String> {
    val cleaned = acceptTypes
        .orEmpty()
        .flatMap { it.split(',') }
        .map { it.trim().lowercase() }
        .filter { it.isNotBlank() }
        .mapNotNull { token ->
            when {
                token == ".pdf" || token == "application/pdf" -> "application/pdf"
                token == ".jpg" || token == ".jpeg" || token == "image/jpeg" || token == "image/jpg" -> "image/jpeg"
                token == ".png" || token == "image/png" -> "image/png"
                token == "image/*" -> "image/*"
                token.contains("/") && token != "*/*" -> token
                else -> null
            }
        }
        .distinct()
    return if (cleaned.isNotEmpty()) cleaned.toTypedArray() else arrayOf("image/*", "application/pdf")
}

private fun downloadPortalFileSafely(
    context: Context,
    downloadUrl: String,
    contentDisposition: String?,
    mimeType: String?,
    userAgent: String?
): Result<Pair<File, String>> = runCatching {
    val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
    val suggested = URLUtil.guessFileName(downloadUrl, contentDisposition, mimeType)
    val safeFileName = PortalUrlPolicy.sanitizeDownloadFileName(suggested)
    val targetFile = File(exportsDir, safeFileName)
    // Strict path confinement inside app-private exports cache directory
    val canonicalBase = exportsDir.canonicalPath + File.separator
    require(targetFile.canonicalPath.startsWith(canonicalBase)) { "Invalid download file path." }

    val conn = (URL(downloadUrl).openConnection() as HttpURLConnection).apply {
        connectTimeout = 15_000
        readTimeout = 20_000
        instanceFollowRedirects = false
        requestMethod = "GET"
        val cookies = CookieManager.getInstance().getCookie(downloadUrl)
        if (!cookies.isNullOrBlank()) {
            setRequestProperty("Cookie", cookies)
        }
        if (!userAgent.isNullOrBlank()) {
            setRequestProperty("User-Agent", userAgent)
        }
    }

    try {
        val code = conn.responseCode
        if (code !in 200..299) {
            throw IllegalStateException("Portal returned HTTP $code while downloading file.")
        }
        val resolvedMime = conn.contentType?.substringBefore(';')?.trim().orEmpty()
            .ifBlank { mimeType.orEmpty() }
        var total = 0L
        conn.inputStream.use { input ->
            FileOutputStream(targetFile).use { output ->
                val buffer = ByteArray(16 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    total += read
                    if (total > MAX_PORTAL_DOWNLOAD_BYTES) {
                        output.flush()
                        targetFile.delete()
                        throw IllegalStateException("Downloaded file exceeded 25 MB safety limit.")
                    }
                    output.write(buffer, 0, read)
                }
            }
        }
        if (total <= 0L) {
            targetFile.delete()
            throw IllegalStateException("Downloaded file was empty.")
        }
        targetFile to resolvedMime
    } finally {
        conn.disconnect()
    }
}

private fun hasPdfSignature(file: File): Boolean = try {
    FileInputStream(file).use { fis ->
        val header = ByteArray(4)
        fis.read(header) == 4 && String(header, Charsets.US_ASCII) == "%PDF"
    }
} catch (_: Exception) {
    false
}
