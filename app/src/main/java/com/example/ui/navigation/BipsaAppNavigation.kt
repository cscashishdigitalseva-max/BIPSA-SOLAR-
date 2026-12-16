package com.bipsasolar.customer.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PostAdd
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.SolarPower
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.bipsasolar.customer.R
import com.bipsasolar.customer.data.AppPreferences
import com.bipsasolar.customer.data.BipsaRepository
import com.bipsasolar.customer.model.ApplicationStatus
import com.bipsasolar.customer.model.BrandIdentity
import com.bipsasolar.customer.model.GalleryCategoryId
import com.bipsasolar.customer.model.OfficialPortalsCatalog
import com.bipsasolar.customer.ui.auth.CustomerLoginScreen
import com.bipsasolar.customer.ui.components.BipsaBrandGradientBanner
import com.bipsasolar.customer.ui.components.OfficialPortalWebViewScreen
import com.bipsasolar.customer.ui.customer.AboutBipsaScreen
import com.bipsasolar.customer.ui.customer.AccountDeletionScreen
import com.bipsasolar.customer.ui.customer.ApplicationStatusScreen
import com.bipsasolar.customer.ui.customer.BipsaOnboardingScreen
import com.bipsasolar.customer.ui.customer.BipsaSplashScreen
import com.bipsasolar.customer.ui.customer.CustomerApplicationFormScreen
import com.bipsasolar.customer.ui.customer.CustomerDocumentsZipScreen
import com.bipsasolar.customer.ui.customer.CustomerHomeScreen
import com.bipsasolar.customer.ui.customer.CustomerOfficialPortalsScreen
import com.bipsasolar.customer.ui.customer.CustomerProfileScreen
import com.bipsasolar.customer.ui.customer.HelpSupportScreen
import com.bipsasolar.customer.ui.customer.MyApplicationsScreen
import com.bipsasolar.customer.ui.customer.NotificationsScreen
import com.bipsasolar.customer.ui.customer.PrivacyPolicyScreen
import com.bipsasolar.customer.ui.customer.SolarCalculatorScreen
import com.bipsasolar.customer.ui.customer.SolarGalleryCategoryDetailScreen
import com.bipsasolar.customer.ui.customer.SolarGalleryHomeScreen
import com.bipsasolar.customer.ui.customer.SolarInstallationTrackingScreen
import com.bipsasolar.customer.ui.customer.SolarProductsScreen
import com.bipsasolar.customer.ui.customer.SolarServicesScreen
import com.bipsasolar.customer.ui.customer.TermsConditionsScreen
import com.bipsasolar.customer.ui.developer.DeveloperApplicationsScreen
import com.bipsasolar.customer.ui.developer.DeveloperAuditLogsScreen
import com.bipsasolar.customer.ui.developer.DeveloperCustomersScreen
import com.bipsasolar.customer.ui.developer.DeveloperDashboardScreen
import com.bipsasolar.customer.ui.developer.DeveloperNotificationsScreen
import com.bipsasolar.customer.ui.developer.DeveloperOfficialPortalsScreen
import com.bipsasolar.customer.ui.developer.DeveloperQuotationScreen
import com.bipsasolar.customer.ui.developer.DeveloperSchedulingDispatchScreen
import com.bipsasolar.customer.ui.developer.DeveloperSettingsScreen
import com.bipsasolar.customer.ui.developer.DeveloperSiteInspectionScreen
import com.bipsasolar.customer.ui.developer.DeveloperTrackingManagementScreen
import com.bipsasolar.customer.ui.developer.DeveloperVerificationWorkbenchScreen
import com.bipsasolar.customer.ui.developer.DeveloperWorkPhotosScreen
import com.bipsasolar.customer.ui.theme.AppThemeMode
import com.bipsasolar.customer.viewmodel.CustomerViewModel
import com.bipsasolar.customer.viewmodel.DeveloperViewModel
import com.bipsasolar.customer.viewmodel.UiState
import kotlinx.coroutines.launch

object CustomerRoutes {
    const val HOME = "customer_home"
    const val APPLICATIONS = "customer_applications"
    const val TRACKING_TAB = "customer_tracking_tab"
    const val GALLERY = "customer_gallery"
    const val GALLERY_CATEGORY = "customer_gallery_category/{categoryId}"
    const val NOTIFICATIONS = "customer_notifications"
    const val PROFILE = "customer_profile"
    const val SERVICES = "customer_services"
    const val PRODUCTS = "customer_products"
    const val CALCULATOR = "customer_calculator"
    const val NEW_APPLICATION = "customer_new_application"
    const val DOCUMENTS_ZIP = "customer_documents_zip"
    const val APP_STATUS = "customer_app_status/{appId}"
    const val INSTALL_TRACKING = "customer_install_tracking/{appId}"
    const val ABOUT = "customer_about"
    const val HELP = "customer_help"
    const val PRIVACY = "customer_privacy"
    const val TERMS = "customer_terms"
    const val ACCOUNT_DELETION = "customer_account_deletion"
    const val OFFICIAL_PORTALS = "customer_official_portals"
    const val PORTAL_BROWSER = "customer_portal_browser/{portalId}"

    fun statusRoute(appId: String) = "customer_app_status/$appId"
    fun trackingRoute(appId: String) = "customer_install_tracking/$appId"
    fun galleryCategoryRoute(category: GalleryCategoryId) = "customer_gallery_category/${category.name}"
    fun portalBrowserRoute(portalId: String) = "customer_portal_browser/$portalId"
}

object DeveloperRoutes {
    const val DASHBOARD = "dev_dashboard"
    const val CUSTOMERS = "dev_customers"
    const val APPLICATIONS = "dev_applications"
    const val REUPLOAD_QUEUE = "dev_reupload_queue"
    const val VERIFICATION = "dev_verification"
    const val TRACKING = "dev_tracking"
    const val INSPECTION = "dev_inspection"
    const val QUOTATION = "dev_quotation"
    const val SCHEDULING = "dev_scheduling"
    const val DISPATCH = "dev_dispatch"
    const val WORK_PHOTOS = "dev_work_photos"
    const val NOTIFICATIONS = "dev_notifications"
    const val AUDIT_LOGS = "dev_audit_logs"
    const val SETTINGS = "dev_settings"
    const val OFFICIAL_PORTALS = "dev_official_portals"
    const val PORTAL_BROWSER = "dev_portal_browser/{portalId}"

    fun portalBrowserRoute(portalId: String) = "dev_portal_browser/$portalId"
}

private data class NavTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun BipsaRootApp(
    preferences: AppPreferences,
    themeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit
) {
    val scope = rememberCoroutineScope()
    val onboardingDone by preferences.onboardingCompletedFlow.collectAsStateWithLifecycle(initialValue = true)
    val currentSession by preferences.currentSessionFlow.collectAsStateWithLifecycle(initialValue = null)
    var showSplash by rememberSaveable { mutableStateOf(true) }

    when {
        showSplash -> {
            BipsaSplashScreen(onFinished = { showSplash = false })
        }
        !onboardingDone -> {
            BipsaOnboardingScreen(
                onComplete = {
                    scope.launch { preferences.setOnboardingCompleted(true) }
                }
            )
        }
        currentSession == null -> {
            CustomerLoginScreen(
                onAuthSuccess = { sessionUser ->
                    scope.launch {
                        preferences.saveSession(sessionUser.copy(isDeveloperPortal = false))
                    }
                }
            )
        }
        else -> {
            val user = currentSession!!
            key(user.uid) {
                AuthenticatedWorkspaceHost(
                    userId = user.uid,
                    userName = user.displayName,
                    userEmail = user.email,
                    userPhotoUrl = null,
                    onSignOut = {
                        scope.launch { preferences.clearSession() }
                    },
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedWorkspaceHost(
    userId: String,
    userName: String,
    userEmail: String,
    userPhotoUrl: String?,
    onSignOut: () -> Unit,
    themeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit
) {
    val customerVm: CustomerViewModel = viewModel(
        key = "customer_$userId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                CustomerViewModel(
                    repository = BipsaRepository(
                        context = app.applicationContext,
                        activeUserId = userId,
                        activeUserEmail = userEmail,
                        isDeveloperSession = false
                    ),
                    currentUserId = userId,
                    initialName = userName,
                    initialEmail = userEmail,
                    initialPhotoUrl = userPhotoUrl
                )
            }
        }
    )

    CustomerAppShell(
        viewModel = customerVm,
        themeMode = themeMode,
        onThemeModeChange = onThemeModeChange,
        onSignOut = onSignOut
    )
}

@Composable
private fun CustomerAppShell(
    viewModel: CustomerViewModel,
    themeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val applicationsState by viewModel.applicationsState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val ticketsState by viewModel.ticketsState.collectAsStateWithLifecycle()
    val selectedAppId by viewModel.selectedAppId.collectAsStateWithLifecycle()
    val selectedDocsState by viewModel.selectedAppDocumentsState.collectAsStateWithLifecycle()
    val prefill by viewModel.prefill.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    val tabs = remember {
        listOf(
            NavTabItem(CustomerRoutes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
            NavTabItem(CustomerRoutes.APPLICATIONS, "My Apps", Icons.Filled.Description, Icons.Outlined.Description),
            NavTabItem(CustomerRoutes.TRACKING_TAB, "Track", Icons.Filled.Timeline, Icons.Outlined.Timeline),
            NavTabItem(CustomerRoutes.GALLERY, "Gallery", Icons.Filled.PhotoLibrary, Icons.Outlined.PhotoLibrary),
            NavTabItem(CustomerRoutes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
        )
    }
    val railTabs = remember {
        tabs + NavTabItem(CustomerRoutes.OFFICIAL_PORTALS, "Portals", Icons.Filled.Public, Icons.Outlined.Public)
    }
    val customerDrawerItems = remember {
        listOf(
            Triple(CustomerRoutes.HOME, "Home Dashboard", Icons.Filled.Home),
            Triple(CustomerRoutes.GALLERY, "Solar Education Gallery", Icons.Filled.PhotoLibrary),
            Triple(CustomerRoutes.OFFICIAL_PORTALS, "Official Portals", Icons.Filled.Public),
            Triple(CustomerRoutes.NEW_APPLICATION, "New Solar Application", Icons.Filled.PostAdd),
            Triple(CustomerRoutes.APPLICATIONS, "My Applications", Icons.Filled.Description),
            Triple(CustomerRoutes.DOCUMENTS_ZIP, "Documents & ZIP Share", Icons.Filled.FolderZip),
            Triple(CustomerRoutes.TRACKING_TAB, "Installation Tracking", Icons.Filled.Timeline),
            Triple(CustomerRoutes.SERVICES, "Solar & Agri Services", Icons.Filled.Eco),
            Triple(CustomerRoutes.PRODUCTS, "Solar Products", Icons.Filled.Inventory2),
            Triple(CustomerRoutes.CALCULATOR, "Solar Calculator", Icons.Filled.Calculate),
            Triple(CustomerRoutes.NOTIFICATIONS, "Notifications", Icons.Filled.Notifications),
            Triple(CustomerRoutes.PROFILE, "Customer Profile", Icons.Filled.Person),
            Triple(CustomerRoutes.HELP, "Help & Support", Icons.AutoMirrored.Filled.HelpOutline),
            Triple(CustomerRoutes.ABOUT, "About BIPSA SOLAR", Icons.Filled.Info)
        )
    }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelNav = tabs.any { it.route == currentRoute }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = showTopLevelNav || currentRoute == CustomerRoutes.OFFICIAL_PORTALS,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.widthIn(max = 310.dp)) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp)
                ) {
                    BipsaBrandGradientBanner(
                        badgeText = "CUSTOMER MENU",
                        headline = BrandIdentity.REGISTERED_BUSINESS_NAME,
                        showRegistration = true
                    )
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(8.dp))
                    customerDrawerItems.forEach { (route, label, icon) ->
                        val selected = currentRoute == route
                        NavigationDrawerItem(
                            label = { Text(label) },
                            selected = selected,
                            onClick = {
                                drawerScope.launch { drawerState.close() }
                                if (currentRoute != route) {
                                    navController.navigate(route) {
                                        launchSingleTop = true
                                    }
                                }
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            modifier = Modifier
                                .padding(NavigationDrawerItemDefaults.ItemPadding)
                                .testTag("customer_drawer_$route")
                        )
                    }
                }
            }
        }
    ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.navigationBars,
            bottomBar = {
                if (showTopLevelNav && !useRail) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        tabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(CustomerRoutes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("customer_nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        railTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(CustomerRoutes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = if (useRail) Modifier.widthIn(max = 840.dp).fillMaxSize() else Modifier.fillMaxSize()
                    NavHost(
                        navController = navController,
                        startDestination = CustomerRoutes.HOME,
                        modifier = contentModifier
                    ) {
                        composable(CustomerRoutes.HOME) {
                            CustomerHomeScreen(
                                profileState = profileState,
                                applicationsState = applicationsState,
                                notificationsState = notificationsState,
                                onOpenNewApplication = { navController.navigate(CustomerRoutes.NEW_APPLICATION) },
                                onOpenServices = { navController.navigate(CustomerRoutes.SERVICES) },
                                onOpenProducts = { navController.navigate(CustomerRoutes.PRODUCTS) },
                                onOpenCalculator = { navController.navigate(CustomerRoutes.CALCULATOR) },
                                onOpenDocumentsZip = { appId ->
                                    appId?.let { viewModel.selectApplication(it) }
                                    navController.navigate(CustomerRoutes.DOCUMENTS_ZIP)
                                },
                                onOpenMyApplications = { navController.navigate(CustomerRoutes.APPLICATIONS) },
                                onOpenApplicationStatus = { appId ->
                                    viewModel.selectApplication(appId)
                                    navController.navigate(CustomerRoutes.statusRoute(appId))
                                },
                                onOpenInstallationTracking = { appId ->
                                    viewModel.selectApplication(appId)
                                    navController.navigate(CustomerRoutes.trackingRoute(appId))
                                },
                                onOpenNotifications = { navController.navigate(CustomerRoutes.NOTIFICATIONS) },
                                onOpenAbout = { navController.navigate(CustomerRoutes.ABOUT) },
                                onOpenOfficialPortals = { navController.navigate(CustomerRoutes.OFFICIAL_PORTALS) },
                                onOpenMenu = { drawerScope.launch { drawerState.open() } },
                                syncState = syncState,
                                onRetrySync = viewModel::retrySync,
                                onForceSync = viewModel::forceSync
                            )
                        }

                        composable(CustomerRoutes.APPLICATIONS) {
                            MyApplicationsScreen(
                                applicationsState = applicationsState,
                                onOpenNewApplication = { navController.navigate(CustomerRoutes.NEW_APPLICATION) },
                                onOpenStatus = { appId ->
                                    viewModel.selectApplication(appId)
                                    navController.navigate(CustomerRoutes.statusRoute(appId))
                                },
                                onOpenTracking = { appId ->
                                    viewModel.selectApplication(appId)
                                    navController.navigate(CustomerRoutes.trackingRoute(appId))
                                },
                                onOpenDocsZip = { appId ->
                                    viewModel.selectApplication(appId)
                                    navController.navigate(CustomerRoutes.DOCUMENTS_ZIP)
                                }
                            )
                        }

                        composable(CustomerRoutes.TRACKING_TAB) {
                            val apps = (applicationsState as? UiState.Success)?.data.orEmpty()
                            val active = apps.firstOrNull { it.id == selectedAppId } ?: apps.firstOrNull()
                            SolarInstallationTrackingScreen(
                                application = active,
                                documentsState = selectedDocsState,
                                onSelectApplication = { viewModel.selectApplication(it) },
                                onBack = { navController.navigate(CustomerRoutes.HOME) }
                            )
                        }

                        composable(CustomerRoutes.GALLERY) {
                            SolarGalleryHomeScreen(
                                onOpenCategory = { category ->
                                    navController.navigate(CustomerRoutes.galleryCategoryRoute(category))
                                },
                                onOpenNotifications = { navController.navigate(CustomerRoutes.NOTIFICATIONS) },
                                onOpenOfficialPortals = { navController.navigate(CustomerRoutes.OFFICIAL_PORTALS) },
                                onOpenMenu = { drawerScope.launch { drawerState.open() } }
                            )
                        }

                        composable(
                            route = CustomerRoutes.GALLERY_CATEGORY,
                            arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
                        ) { entry ->
                            val category = GalleryCategoryId.fromRaw(entry.arguments?.getString("categoryId"))
                            SolarGalleryCategoryDetailScreen(
                                initialCategory = category,
                                onSelectCategory = { nextCategory ->
                                    if (nextCategory != category) {
                                        navController.navigate(CustomerRoutes.galleryCategoryRoute(nextCategory)) {
                                            popUpTo(CustomerRoutes.GALLERY)
                                        }
                                    }
                                },
                                onOpenOfficialPortalInApp = { portal ->
                                    navController.navigate(CustomerRoutes.portalBrowserRoute(portal.id))
                                },
                                onFeedback = viewModel::showFeedback,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(CustomerRoutes.NOTIFICATIONS) {
                            NotificationsScreen(
                                notificationsState = notificationsState,
                                onMarkRead = { viewModel.markNotificationRead(it) },
                                onOpenApplication = { appId ->
                                    viewModel.selectApplication(appId)
                                    navController.navigate(CustomerRoutes.statusRoute(appId))
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(CustomerRoutes.PROFILE) {
                            CustomerProfileScreen(
                                profileState = profileState,
                                themeMode = themeMode,
                                isBusy = isBusy,
                                onSaveProfile = viewModel::saveProfile,
                                onChangeTheme = onThemeModeChange,
                                onOpenAbout = { navController.navigate(CustomerRoutes.ABOUT) },
                                onOpenOfficialPortals = { navController.navigate(CustomerRoutes.OFFICIAL_PORTALS) },
                                onOpenHelp = { navController.navigate(CustomerRoutes.HELP) },
                                onOpenPrivacy = { navController.navigate(CustomerRoutes.PRIVACY) },
                                onOpenTerms = { navController.navigate(CustomerRoutes.TERMS) },
                                onOpenAccountDeletion = { navController.navigate(CustomerRoutes.ACCOUNT_DELETION) },
                                onSignOut = onSignOut,
                                syncState = syncState,
                                onRetrySync = viewModel::retrySync,
                                onForceSync = viewModel::forceSync
                            )
                        }

                        composable(CustomerRoutes.SERVICES) {
                            SolarServicesScreen(
                                onBack = { navController.popBackStack() },
                                onApplyService = { type, kw, title ->
                                    viewModel.setApplicationPrefill(type, kw, title)
                                    navController.navigate(CustomerRoutes.NEW_APPLICATION)
                                }
                            )
                        }

                        composable(CustomerRoutes.PRODUCTS) {
                            SolarProductsScreen(
                                onBack = { navController.popBackStack() },
                                onSelectProductForApplication = { type, kw, name ->
                                    viewModel.setApplicationPrefill(type, kw, name)
                                    navController.navigate(CustomerRoutes.NEW_APPLICATION)
                                }
                            )
                        }

                        composable(CustomerRoutes.CALCULATOR) {
                            SolarCalculatorScreen(
                                onBack = { navController.popBackStack() },
                                onApplyWithEstimate = { type, kw ->
                                    viewModel.setApplicationPrefill(type, kw, "Calculator Estimate ($kw kW)")
                                    navController.navigate(CustomerRoutes.NEW_APPLICATION)
                                }
                            )
                        }

                        composable(CustomerRoutes.NEW_APPLICATION) {
                            CustomerApplicationFormScreen(
                                profile = (profileState as? UiState.Success)?.data,
                                prefill = prefill,
                                isBusy = isBusy,
                                onBack = { navController.popBackStack() },
                                onSubmit = { name, father, phone, email, addr, village, dist, st, pin, cons, sanc, prop, sysType, roof, sigName, sigSigned, staged, clientSubmissionId ->
                                    viewModel.submitSolarApplication(
                                        applicantName = name,
                                        fatherOrSpouseName = father,
                                        phone = phone,
                                        email = email,
                                        addressLine = addr,
                                        villageOrCity = village,
                                        district = dist,
                                        state = st,
                                        pincode = pin,
                                        consumerNumber = cons,
                                        sanctionedLoadKw = sanc,
                                        proposedCapacityKw = prop,
                                        systemType = sysType,
                                        roofType = roof,
                                        signatureName = sigName,
                                        signatureSigned = sigSigned,
                                        stagedDocuments = staged,
                                        clientSubmissionId = clientSubmissionId,
                                        onSuccess = { newId ->
                                            navController.navigate(CustomerRoutes.statusRoute(newId)) {
                                                popUpTo(CustomerRoutes.NEW_APPLICATION) { inclusive = true }
                                            }
                                        }
                                    )
                                }
                            )
                        }

                        composable(CustomerRoutes.DOCUMENTS_ZIP) {
                            CustomerDocumentsZipScreen(
                                applicationsState = applicationsState,
                                selectedAppId = selectedAppId,
                                documentsState = selectedDocsState,
                                isBusy = isBusy,
                                onSelectApplication = { viewModel.selectApplication(it) },
                                onUploadDocument = viewModel::uploadDocument,
                                onResubmitReupload = viewModel::resubmitAfterReupload,
                                onStartNewApplication = { navController.navigate(CustomerRoutes.NEW_APPLICATION) },
                                onFeedback = viewModel::showFeedback,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = CustomerRoutes.APP_STATUS,
                            arguments = listOf(navArgument("appId") { type = NavType.StringType })
                        ) { entry ->
                            val appId = entry.arguments?.getString("appId")
                            val apps = (applicationsState as? UiState.Success)?.data.orEmpty()
                            val app = apps.firstOrNull { it.id == appId } ?: apps.firstOrNull()
                            ApplicationStatusScreen(
                                application = app,
                                isBusy = isBusy,
                                onAcceptQuotation = viewModel::acceptQuotation,
                                onOpenTracking = { id ->
                                    viewModel.selectApplication(id)
                                    navController.navigate(CustomerRoutes.trackingRoute(id))
                                },
                                onOpenDocsZip = { id ->
                                    viewModel.selectApplication(id)
                                    navController.navigate(CustomerRoutes.DOCUMENTS_ZIP)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = CustomerRoutes.INSTALL_TRACKING,
                            arguments = listOf(navArgument("appId") { type = NavType.StringType })
                        ) { entry ->
                            val appId = entry.arguments?.getString("appId")
                            val apps = (applicationsState as? UiState.Success)?.data.orEmpty()
                            val app = apps.firstOrNull { it.id == appId } ?: apps.firstOrNull()
                            SolarInstallationTrackingScreen(
                                application = app,
                                documentsState = selectedDocsState,
                                onSelectApplication = { viewModel.selectApplication(it) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(CustomerRoutes.ABOUT) {
                            AboutBipsaScreen(onBack = { navController.popBackStack() })
                        }

                        composable(CustomerRoutes.HELP) {
                            HelpSupportScreen(
                                ticketsState = ticketsState,
                                isBusy = isBusy,
                                onSubmitTicket = viewModel::submitSupportTicket,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(CustomerRoutes.PRIVACY) {
                            PrivacyPolicyScreen(onBack = { navController.popBackStack() })
                        }

                        composable(CustomerRoutes.TERMS) {
                            TermsConditionsScreen(onBack = { navController.popBackStack() })
                        }

                        composable(CustomerRoutes.ACCOUNT_DELETION) {
                            AccountDeletionScreen(
                                isBusy = isBusy,
                                onConfirmDelete = { viewModel.deleteAccount(onDeleted = onSignOut) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(CustomerRoutes.OFFICIAL_PORTALS) {
                            CustomerOfficialPortalsScreen(
                                onOpenPortalInApp = { portal ->
                                    navController.navigate(CustomerRoutes.portalBrowserRoute(portal.id))
                                },
                                onFeedback = viewModel::showFeedback,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = CustomerRoutes.PORTAL_BROWSER,
                            arguments = listOf(navArgument("portalId") { type = NavType.StringType })
                        ) { entry ->
                            val portalId = entry.arguments?.getString("portalId")
                            val portal = OfficialPortalsCatalog.findById(portalId)
                            if (portal != null) {
                                OfficialPortalWebViewScreen(
                                    portal = portal,
                                    onFeedback = viewModel::showFeedback,
                                    onClose = { navController.popBackStack() }
                                )
                            } else {
                                LaunchedEffect(portalId) {
                                    viewModel.showFeedback("Official portal could not be found.")
                                    navController.popBackStack()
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
private fun DeveloperAppShell(
    viewModel: DeveloperViewModel,
    themeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onSwitchToCustomer: () -> Unit,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()

    val appsState by viewModel.allApplicationsState.collectAsStateWithLifecycle()
    val customersState by viewModel.allCustomersState.collectAsStateWithLifecycle()
    val auditLogsState by viewModel.auditLogsState.collectAsStateWithLifecycle()
    val ticketsState by viewModel.supportTicketsState.collectAsStateWithLifecycle()
    val adminsState by viewModel.adminsState.collectAsStateWithLifecycle()
    val selectedAppId by viewModel.selectedAppId.collectAsStateWithLifecycle()
    val selectedDocsState by viewModel.selectedAppDocumentsState.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()
    val hasMoreCustomers by viewModel.hasMoreCustomers.collectAsStateWithLifecycle()
    val isLoadingMoreCustomers by viewModel.isLoadingMoreCustomers.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val feedback by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    var preselectedNotifUid by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedback()
        }
    }

    val devTabs = remember {
        listOf(
            NavTabItem(DeveloperRoutes.DASHBOARD, "Admin", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
            NavTabItem(DeveloperRoutes.APPLICATIONS, "Apps", Icons.Filled.Description, Icons.Outlined.Description),
            NavTabItem(DeveloperRoutes.VERIFICATION, "Verify", Icons.Filled.FactCheck, Icons.Outlined.FactCheck),
            NavTabItem(DeveloperRoutes.TRACKING, "Track", Icons.Filled.SolarPower, Icons.Outlined.SolarPower),
            NavTabItem(DeveloperRoutes.CUSTOMERS, "Users", Icons.Filled.Groups, Icons.Outlined.Groups)
        )
    }
    val devRailTabs = remember {
        devTabs + NavTabItem(DeveloperRoutes.OFFICIAL_PORTALS, "Portals", Icons.Filled.Public, Icons.Outlined.Public)
    }
    val devDrawerItems = remember {
        listOf(
            Triple(DeveloperRoutes.DASHBOARD, "Admin Dashboard", Icons.Filled.Dashboard),
            Triple(DeveloperRoutes.OFFICIAL_PORTALS, "Official Portals", Icons.Filled.Public),
            Triple(DeveloperRoutes.APPLICATIONS, "Applications", Icons.Filled.Description),
            Triple(DeveloperRoutes.VERIFICATION, "Document Verification", Icons.Filled.FactCheck),
            Triple(DeveloperRoutes.REUPLOAD_QUEUE, "Re-upload Queue", Icons.Filled.UploadFile),
            Triple(DeveloperRoutes.TRACKING, "Solar Tracking", Icons.Filled.SolarPower),
            Triple(DeveloperRoutes.CUSTOMERS, "Customer Management", Icons.Filled.Groups),
            Triple(DeveloperRoutes.INSPECTION, "Site Inspection", Icons.Filled.Engineering),
            Triple(DeveloperRoutes.QUOTATION, "Quotation Management", Icons.Filled.RequestQuote),
            Triple(DeveloperRoutes.SCHEDULING, "Installation Scheduling", Icons.Filled.CalendarMonth),
            Triple(DeveloperRoutes.DISPATCH, "Material Dispatch", Icons.Filled.LocalShipping),
            Triple(DeveloperRoutes.WORK_PHOTOS, "Work Photos & Reports", Icons.Filled.PhotoCamera),
            Triple(DeveloperRoutes.NOTIFICATIONS, "Notifications & Support", Icons.Filled.Campaign),
            Triple(DeveloperRoutes.AUDIT_LOGS, "Audit Logs", Icons.Filled.History),
            Triple(DeveloperRoutes.SETTINGS, "Developer Settings", Icons.Filled.Settings)
        )
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showDevNav = devTabs.any { it.route == currentRoute }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = showDevNav || currentRoute == DeveloperRoutes.OFFICIAL_PORTALS,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.widthIn(max = 310.dp)) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp)
                ) {
                    BipsaBrandGradientBanner(
                        badgeText = "DEVELOPER CONSOLE MENU",
                        headline = BrandIdentity.REGISTERED_BUSINESS_NAME,
                        showRegistration = true
                    )
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(Modifier.height(8.dp))
                    devDrawerItems.forEach { (route, label, icon) ->
                        val selected = currentRoute == route
                        NavigationDrawerItem(
                            label = { Text(label) },
                            selected = selected,
                            onClick = {
                                drawerScope.launch { drawerState.close() }
                                if (currentRoute != route) {
                                    navController.navigate(route) {
                                        launchSingleTop = true
                                    }
                                }
                            },
                            icon = { Icon(icon, contentDescription = label) },
                            modifier = Modifier
                                .padding(NavigationDrawerItemDefaults.ItemPadding)
                                .testTag("dev_drawer_$route")
                        )
                    }
                }
            }
        }
    ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.navigationBars,
            bottomBar = {
                if (showDevNav && !useRail) {
                    NavigationBar(windowInsets = WindowInsets.navigationBars) {
                        devTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(DeveloperRoutes.DASHBOARD) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("dev_nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (showDevNav && useRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        devRailTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(DeveloperRoutes.DASHBOARD) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, tab.label) },
                                label = { Text(tab.label) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    val contentModifier = if (useRail) Modifier.widthIn(max = 920.dp).fillMaxSize() else Modifier.fillMaxSize()
                    NavHost(
                        navController = navController,
                        startDestination = DeveloperRoutes.DASHBOARD,
                        modifier = contentModifier
                    ) {
                        composable(DeveloperRoutes.DASHBOARD) {
                            DeveloperDashboardScreen(
                                applicationsState = appsState,
                                customersState = customersState,
                                ticketsState = ticketsState,
                                onSwitchToCustomer = onSwitchToCustomer,
                                onOpenCustomers = { navController.navigate(DeveloperRoutes.CUSTOMERS) },
                                onOpenApplications = { navController.navigate(DeveloperRoutes.APPLICATIONS) },
                                onOpenDocVerification = { navController.navigate(DeveloperRoutes.VERIFICATION) },
                                onOpenReuploadQueue = { navController.navigate(DeveloperRoutes.REUPLOAD_QUEUE) },
                                onOpenTrackingMgmt = { navController.navigate(DeveloperRoutes.TRACKING) },
                                onOpenSiteInspection = { navController.navigate(DeveloperRoutes.INSPECTION) },
                                onOpenQuotationMgmt = { navController.navigate(DeveloperRoutes.QUOTATION) },
                                onOpenScheduling = { navController.navigate(DeveloperRoutes.SCHEDULING) },
                                onOpenMaterialDispatch = { navController.navigate(DeveloperRoutes.DISPATCH) },
                                onOpenWorkPhotos = { navController.navigate(DeveloperRoutes.WORK_PHOTOS) },
                                onOpenNotifications = { navController.navigate(DeveloperRoutes.NOTIFICATIONS) },
                                onOpenAuditLogs = { navController.navigate(DeveloperRoutes.AUDIT_LOGS) },
                                onOpenSettings = { navController.navigate(DeveloperRoutes.SETTINGS) },
                                onOpenOfficialPortals = { navController.navigate(DeveloperRoutes.OFFICIAL_PORTALS) },
                                onOpenMenu = { drawerScope.launch { drawerState.open() } },
                                syncState = syncState,
                                onRetrySync = viewModel::retrySync,
                                onForceSync = viewModel::forceSync
                            )
                        }

                        composable(DeveloperRoutes.CUSTOMERS) {
                            DeveloperCustomersScreen(
                                customersState = customersState,
                                applicationsState = appsState,
                                onNotifyCustomer = { cust ->
                                    preselectedNotifUid = cust.userId
                                    navController.navigate(DeveloperRoutes.NOTIFICATIONS)
                                },
                                onBack = { navController.popBackStack() },
                                hasMoreCustomers = hasMoreCustomers,
                                isLoadingMoreCustomers = isLoadingMoreCustomers,
                                onLoadMoreCustomers = viewModel::loadMoreCustomers
                            )
                        }

                        composable(DeveloperRoutes.APPLICATIONS) {
                            DeveloperApplicationsScreen(
                                applicationsState = appsState,
                                initialStatusFilter = null,
                                onOpenVerificationWorkbench = { appId ->
                                    viewModel.selectApplication(appId)
                                    navController.navigate(DeveloperRoutes.VERIFICATION)
                                },
                                onOpenTrackingManagement = { appId ->
                                    viewModel.selectApplication(appId)
                                    navController.navigate(DeveloperRoutes.TRACKING)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(DeveloperRoutes.REUPLOAD_QUEUE) {
                            DeveloperApplicationsScreen(
                                applicationsState = appsState,
                                initialStatusFilter = ApplicationStatus.REUPLOAD_REQUIRED,
                                onOpenVerificationWorkbench = { appId ->
                                    viewModel.selectApplication(appId)
                                    navController.navigate(DeveloperRoutes.VERIFICATION)
                                },
                                onOpenTrackingManagement = { appId ->
                                    viewModel.selectApplication(appId)
                                    navController.navigate(DeveloperRoutes.TRACKING)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(DeveloperRoutes.VERIFICATION) {
                            DeveloperVerificationWorkbenchScreen(
                                applicationsState = appsState,
                                selectedAppId = selectedAppId,
                                documentsState = selectedDocsState,
                                isBusy = isBusy,
                                onSelectApplication = viewModel::selectApplication,
                                onUpdateApplicationStatus = viewModel::updateApplicationStatus,
                                onVerifyDocument = viewModel::verifyDocument,
                                onFeedback = viewModel::showFeedback,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(DeveloperRoutes.TRACKING) {
                            DeveloperTrackingManagementScreen(
                                applicationsState = appsState,
                                selectedAppId = selectedAppId,
                                isBusy = isBusy,
                                onSelectApplication = viewModel::selectApplication,
                                onSaveSteps = viewModel::updateInstallationSteps,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(DeveloperRoutes.INSPECTION) {
                            DeveloperSiteInspectionScreen(
                                applicationsState = appsState,
                                selectedAppId = selectedAppId,
                                isBusy = isBusy,
                                onSelectApplication = viewModel::selectApplication,
                                onSaveInspection = viewModel::saveSiteInspection,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(DeveloperRoutes.QUOTATION) {
                            DeveloperQuotationScreen(
                                applicationsState = appsState,
                                selectedAppId = selectedAppId,
                                isBusy = isBusy,
                                onSelectApplication = viewModel::selectApplication,
                                onSaveQuotation = viewModel::saveQuotation,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(DeveloperRoutes.SCHEDULING) {
                            DeveloperSchedulingDispatchScreen(
                                applicationsState = appsState,
                                selectedAppId = selectedAppId,
                                focusDispatch = false,
                                isBusy = isBusy,
                                onSelectApplication = viewModel::selectApplication,
                                onSaveSchedule = viewModel::saveSchedule,
                                onSaveDispatch = viewModel::saveDispatch,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(DeveloperRoutes.DISPATCH) {
                            DeveloperSchedulingDispatchScreen(
                                applicationsState = appsState,
                                selectedAppId = selectedAppId,
                                focusDispatch = true,
                                isBusy = isBusy,
                                onSelectApplication = viewModel::selectApplication,
                                onSaveSchedule = viewModel::saveSchedule,
                                onSaveDispatch = viewModel::saveDispatch,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(DeveloperRoutes.WORK_PHOTOS) {
                            DeveloperWorkPhotosScreen(
                                applicationsState = appsState,
                                selectedAppId = selectedAppId,
                                documentsState = selectedDocsState,
                                isBusy = isBusy,
                                onSelectApplication = viewModel::selectApplication,
                                onUploadWorkAsset = viewModel::uploadWorkAsset,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(DeveloperRoutes.NOTIFICATIONS) {
                            DeveloperNotificationsScreen(
                                customersState = customersState,
                                ticketsState = ticketsState,
                                preselectedCustomerUid = preselectedNotifUid,
                                isBusy = isBusy,
                                onSendNotification = { uid, title, body, cat ->
                                    viewModel.sendCustomerNotification(uid, title, body, cat)
                                },
                                onReplyTicket = viewModel::replySupportTicket,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(DeveloperRoutes.AUDIT_LOGS) {
                            DeveloperAuditLogsScreen(
                                auditLogsState = auditLogsState,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(DeveloperRoutes.SETTINGS) {
                            DeveloperSettingsScreen(
                                adminsState = adminsState,
                                themeMode = themeMode,
                                isBusy = isBusy,
                                onChangeTheme = onThemeModeChange,
                                onAddAdmin = viewModel::addAdmin,
                                onRemoveAdmin = viewModel::removeAdmin,
                                onOpenOfficialPortals = { navController.navigate(DeveloperRoutes.OFFICIAL_PORTALS) },
                                onSwitchToCustomer = onSwitchToCustomer,
                                onSignOut = onSignOut,
                                onBack = { navController.popBackStack() },
                                syncState = syncState,
                                onRetrySync = viewModel::retrySync,
                                onForceSync = viewModel::forceSync
                            )
                        }

                        composable(DeveloperRoutes.OFFICIAL_PORTALS) {
                            DeveloperOfficialPortalsScreen(
                                onOpenPortalInApp = { portal ->
                                    navController.navigate(DeveloperRoutes.portalBrowserRoute(portal.id))
                                },
                                onFeedback = viewModel::showFeedback,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(
                            route = DeveloperRoutes.PORTAL_BROWSER,
                            arguments = listOf(navArgument("portalId") { type = NavType.StringType })
                        ) { entry ->
                            val portalId = entry.arguments?.getString("portalId")
                            val portal = OfficialPortalsCatalog.findById(portalId)
                            if (portal != null) {
                                OfficialPortalWebViewScreen(
                                    portal = portal,
                                    onFeedback = viewModel::showFeedback,
                                    onClose = { navController.popBackStack() }
                                )
                            } else {
                                LaunchedEffect(portalId) {
                                    viewModel.showFeedback("Official portal could not be found.")
                                    navController.popBackStack()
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
