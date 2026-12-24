package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.AkMediaRepository
import com.example.data.CompanyData
import com.example.data.UiState
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.firebase.signOut
import com.example.ui.components.CommandTerminalSheet
import com.example.ui.components.NavRoutes
import com.example.ui.components.TechverseBackdrop
import com.example.ui.screens.AcademyScreen
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AdminConsoleScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AiLabScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CompanyProfileScreen
import com.example.ui.screens.CreativeStudioScreen
import com.example.ui.screens.EnquiryTerminalScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ImmersiveTechLabScreen
import com.example.ui.screens.IntroScreen
import com.example.ui.screens.PortfolioArchiveScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.ServiceDetailScreen
import com.example.ui.screens.ServicesScreen
import com.example.ui.theme.AkMediaTechTheme
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElevatedNavy
import com.example.ui.theme.MidnightBlack
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftWhite
import com.example.viewmodel.TechverseViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private const val PREFS_NAME = "techverse_prefs"
private const val KEY_INTRO_SEEN = "intro_seen"
private const val KEY_REDUCED_MOTION = "reduced_motion"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE any UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)

        // STEP 2: Full edge-to-edge with dark transparent system bars matching TECHVERSE 001.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )

        setContent {
            AkMediaTechTheme {
                TechverseRootApp()
            }
        }
    }
}

@Composable
private fun TechverseRootApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }

    var showIntro by rememberSaveable { mutableStateOf(!prefs.getBoolean(KEY_INTRO_SEEN, false)) }
    var reducedMotion by rememberSaveable { mutableStateOf(prefs.getBoolean(KEY_REDUCED_MOTION, false)) }

    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)

    val toggleReducedMotion = {
        reducedMotion = !reducedMotion
        prefs.edit().putBoolean(KEY_REDUCED_MOTION, reducedMotion).apply()
    }

    if (showIntro) {
        IntroScreen(
            reducedMotion = reducedMotion,
            onToggleReducedMotion = toggleReducedMotion,
            onEnterTechverse = {
                prefs.edit().putBoolean(KEY_INTRO_SEEN, true).apply()
                showIntro = false
            }
        )
    } else if (currentUser == null) {
        AuthScreen(
            reducedMotion = reducedMotion,
            onReplayIntro = { showIntro = true },
            onAuthSuccess = { }
        )
    } else {
        val user = currentUser!!
        key(user.uid) {
            AuthenticatedTechverseApp(
                currentUserId = user.uid,
                userEmail = user.email.orEmpty(),
                userDisplayName = user.displayName.orEmpty(),
                userEmailVerified = user.isEmailVerified,
                reducedMotion = reducedMotion,
                onToggleReducedMotion = toggleReducedMotion,
                onReplayIntro = { showIntro = true }
            )
        }
    }
}

private data class TopNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val MAIN_NAV_ITEMS = listOf(
    TopNavItem(NavRoutes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    TopNavItem(NavRoutes.SERVICES, "Services", Icons.Rounded.GridView, Icons.Outlined.GridView),
    TopNavItem(NavRoutes.AI_ASSISTANT, "AI", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    TopNavItem(NavRoutes.ENQUIRY, "Enquire", Icons.Rounded.Mail, Icons.Outlined.MailOutline),
    TopNavItem(NavRoutes.ACCOUNT, "Account", Icons.Rounded.Person, Icons.Outlined.PersonOutline),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedTechverseApp(
    currentUserId: String,
    userEmail: String,
    userDisplayName: String,
    userEmailVerified: Boolean,
    reducedMotion: Boolean,
    onToggleReducedMotion: () -> Unit,
    onReplayIntro: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    // Keyed ViewModel factory resolving custom R.string.firestore_database_id at DI boundary
    val vm: TechverseViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                TechverseViewModel(
                    repository = AkMediaRepository(db),
                    currentUserId = currentUserId,
                    userEmail = userEmail,
                    userDisplayName = userDisplayName,
                    userEmailVerified = userEmailVerified,
                )
            }
        }
    )

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: NavRoutes.HOME

    var commandSheetOpen by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val profileState by vm.userProfile.collectAsStateWithLifecycle()
    val enquiriesState by vm.myEnquiries.collectAsStateWithLifecycle()
    val bookmarksState by vm.bookmarks.collectAsStateWithLifecycle()
    val coursesState by vm.catalogCourses.collectAsStateWithLifecycle()
    val projectsState by vm.catalogProjects.collectAsStateWithLifecycle()
    val notificationsState by vm.myNotifications.collectAsStateWithLifecycle()
    val settingsState by vm.appSettings.collectAsStateWithLifecycle()
    val isAdmin by vm.isAdmin.collectAsStateWithLifecycle()
    val adminEnquiriesState by vm.adminEnquiries.collectAsStateWithLifecycle()
    val aiMessagesState by vm.aiMessages.collectAsStateWithLifecycle()
    val aiStreamState by vm.aiStreamState.collectAsStateWithLifecycle()
    val feedback by vm.feedbackMessage.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()
    val prefillType by vm.prefilledEnquiryType.collectAsStateWithLifecycle()
    val prefillTitle by vm.prefilledEnquiryTitle.collectAsStateWithLifecycle()
    val prefillMode by vm.prefilledEnquiryMode.collectAsStateWithLifecycle()

    LaunchedEffect(feedback) {
        feedback?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearFeedback()
        }
    }

    val navigateTo: (String) -> Unit = { route ->
        val isTopLevel = MAIN_NAV_ITEMS.any { it.route == route }
        navController.navigate(route) {
            if (isTopLevel) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                restoreState = true
            }
            launchSingleTop = true
        }
    }

    val startEnquiryFlow: (String, String, String) -> Unit = { type, title, mode ->
        vm.setEnquiryPrefill(type, title, mode)
        navigateTo(NavRoutes.ENQUIRY)
    }

    val bookmarks = (bookmarksState as? UiState.Success)?.data.orEmpty()
    val courses = (coursesState as? UiState.Success)?.data.orEmpty()
    val projects = (projectsState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val appSetting = (settingsState as? UiState.Success)?.data
    val myEnquiries = (enquiriesState as? UiState.Success)?.data.orEmpty()

    TechverseBackdrop(reducedMotion = reducedMotion) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    CenterAlignedTopAppBar(
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = DeepNavy.copy(alpha = 0.85f),
                            titleContentColor = SoftWhite
                        ),
                        title = {
                            Text(
                                text = CompanyData.COMPANY_NAME.uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = SoftWhite
                            )
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = { commandSheetOpen = true },
                                modifier = Modifier.testTag("open_command_sheet_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Terminal,
                                    contentDescription = "Open command navigation",
                                    tint = NeonCyan
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { navigateTo(NavRoutes.AI_ASSISTANT) },
                                modifier = Modifier.testTag("topbar_ai_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "Open AI Assistant",
                                    tint = NeonPurple
                                )
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(containerColor = DeepNavy.copy(alpha = 0.96f)) {
                            MAIN_NAV_ITEMS.forEach { item ->
                                val selected = currentRoute == item.route ||
                                    (item.route == NavRoutes.SERVICES && currentRoute.startsWith("service_detail"))
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTo(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = NeonCyan,
                                        selectedTextColor = NeonCyan,
                                        indicatorColor = ElevatedNavy,
                                        unselectedIconColor = MutedSlate,
                                        unselectedTextColor = MutedSlate
                                    ),
                                    modifier = Modifier.testTag("nav_${item.label.lowercase()}")
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    if (currentRoute != NavRoutes.AI_ASSISTANT && currentRoute != NavRoutes.ENQUIRY) {
                        FloatingActionButton(
                            onClick = { navigateTo(NavRoutes.AI_ASSISTANT) },
                            containerColor = NeonPurple,
                            contentColor = SoftWhite,
                            modifier = Modifier.testTag("fab_ai_assistant")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = "Ask AI Assistant")
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = DeepNavy.copy(alpha = 0.92f),
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            MAIN_NAV_ITEMS.forEach { item ->
                                val selected = currentRoute == item.route ||
                                    (item.route == NavRoutes.SERVICES && currentRoute.startsWith("service_detail"))
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.label
                                        )
                                    },
                                    label = { Text(item.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = NeonCyan,
                                        selectedTextColor = NeonCyan,
                                        indicatorColor = ElevatedNavy,
                                        unselectedIconColor = MutedSlate,
                                        unselectedTextColor = MutedSlate
                                    )
                                )
                            }
                        }
                        Spacer(Modifier.width(4.dp))
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = NavRoutes.HOME,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable(NavRoutes.HOME) {
                                HomeScreen(
                                    userDisplayName = userDisplayName,
                                    reducedMotion = reducedMotion,
                                    appSetting = appSetting,
                                    myEnquiries = myEnquiries,
                                    isAdmin = isAdmin,
                                    onNavigate = navigateTo,
                                    onOpenCommandSheet = { commandSheetOpen = true },
                                    onStartEnquiry = { t, title -> startEnquiryFlow(t, title, "FLEXIBLE") }
                                )
                            }
                            composable(NavRoutes.PROFILE_COMPANY) {
                                CompanyProfileScreen(appSetting = appSetting)
                            }
                            composable(NavRoutes.SERVICES) {
                                ServicesScreen(
                                    bookmarks = bookmarks,
                                    onOpenService = { id -> navigateTo(NavRoutes.serviceDetail(id)) },
                                    onToggleBookmark = vm::toggleBookmark,
                                    onEnquireService = { s -> startEnquiryFlow("SERVICE", s.title, "FLEXIBLE") }
                                )
                            }
                            composable(NavRoutes.SERVICE_DETAIL) { entry ->
                                val sid = entry.arguments?.getString("serviceId").orEmpty()
                                ServiceDetailScreen(
                                    serviceId = sid,
                                    bookmarks = bookmarks,
                                    onBack = { navController.popBackStack() },
                                    onOpenService = { id -> navigateTo(NavRoutes.serviceDetail(id)) },
                                    onToggleBookmark = vm::toggleBookmark,
                                    onEnquireService = { s -> startEnquiryFlow("SERVICE", s.title, "FLEXIBLE") }
                                )
                            }
                            composable(NavRoutes.AI_LAB) {
                                AiLabScreen(
                                    onOpenAiAssistant = { navigateTo(NavRoutes.AI_ASSISTANT) },
                                    onEnquire = { t, title -> startEnquiryFlow(t, title, "FLEXIBLE") }
                                )
                            }
                            composable(NavRoutes.IMMERSIVE_LAB) {
                                ImmersiveTechLabScreen(
                                    onEnquire = { t, title -> startEnquiryFlow(t, title, "FLEXIBLE") }
                                )
                            }
                            composable(NavRoutes.CREATIVE_STUDIO) {
                                CreativeStudioScreen(
                                    catalogProjects = projects,
                                    onEnquire = { t, title -> startEnquiryFlow(t, title, "FLEXIBLE") }
                                )
                            }
                            composable(NavRoutes.ACADEMY) {
                                AcademyScreen(
                                    remoteCourses = courses,
                                    bookmarks = bookmarks,
                                    onToggleBookmark = vm::toggleBookmark,
                                    onEnquireCourse = { title, mode -> startEnquiryFlow("COURSE", title, mode) }
                                )
                            }
                            composable(NavRoutes.PROJECTS) {
                                ProjectsScreen(
                                    remoteProjects = projects,
                                    onEnquire = { t, title -> startEnquiryFlow(t, title, "FLEXIBLE") }
                                )
                            }
                            composable(NavRoutes.PORTFOLIO) {
                                PortfolioArchiveScreen(
                                    remoteProjects = projects,
                                    onEnquire = { t, title -> startEnquiryFlow(t, title, "FLEXIBLE") }
                                )
                            }
                            composable(NavRoutes.ENQUIRY) {
                                EnquiryTerminalScreen(
                                    defaultName = (profileState as? UiState.Success)?.data?.displayName ?: userDisplayName,
                                    defaultEmail = userEmail,
                                    prefillType = prefillType,
                                    prefillTitle = prefillTitle,
                                    prefillMode = prefillMode,
                                    enquiriesState = enquiriesState,
                                    isBusy = isBusy,
                                    onSubmitEnquiry = vm::submitEnquiry,
                                    onUpdateEnquiry = vm::updateMyEnquiry,
                                    onDeleteEnquiry = vm::deleteEnquiry
                                )
                            }
                            composable(NavRoutes.AI_ASSISTANT) {
                                AiAssistantScreen(
                                    messagesState = aiMessagesState,
                                    streamState = aiStreamState,
                                    onSendMessage = vm::sendAiPrompt,
                                    onDismissError = vm::dismissAiError,
                                    onClearHistory = vm::clearAiConversation
                                )
                            }
                            composable(NavRoutes.ACCOUNT) {
                                AccountScreen(
                                    userEmail = userEmail,
                                    userDisplayName = userDisplayName,
                                    profileState = profileState,
                                    bookmarks = bookmarks,
                                    notifications = notifications,
                                    isAdmin = isAdmin,
                                    reducedMotion = reducedMotion,
                                    onToggleReducedMotion = onToggleReducedMotion,
                                    onSaveProfile = vm::saveProfile,
                                    onMarkNotificationRead = vm::markNotificationRead,
                                    onRemoveBookmark = { b ->
                                        vm.toggleBookmark(b.itemKey, b.category, b.title, b.subtitle)
                                    },
                                    onOpenAdmin = { navigateTo(NavRoutes.ADMIN) },
                                    onReplayIntro = onReplayIntro,
                                    onSignOut = {
                                        signOut(credentialManager, scope)
                                    }
                                )
                            }
                            composable(NavRoutes.ADMIN) {
                                AdminConsoleScreen(
                                    isAdmin = isAdmin,
                                    adminEnquiriesState = adminEnquiriesState,
                                    courses = courses,
                                    projects = projects,
                                    appSetting = appSetting,
                                    isBusy = isBusy,
                                    onUpdateEnquiry = vm::adminUpdateEnquiry,
                                    onSaveCourse = vm::adminSaveCourse,
                                    onAddProject = vm::adminAddProject,
                                    onDeleteProject = vm::adminDeleteProject,
                                    onSaveSettings = vm::adminSaveSettings
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (commandSheetOpen) {
        CommandTerminalSheet(
            currentRoute = currentRoute,
            isAdmin = isAdmin,
            onNavigate = navigateTo,
            onRestartIntro = onReplayIntro,
            onDismiss = { commandSheetOpen = false }
        )
    }
}
