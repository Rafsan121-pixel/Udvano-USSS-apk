package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.PreferencesStore
import com.example.data.local.UserPreferencesSnapshot
import com.example.data.model.AccountStatus
import com.example.data.model.AppLanguage
import com.example.data.model.BottomTab
import com.example.data.remote.FirestoreUdvabonRepository
import com.example.data.remote.GoogleAuthHelper
import com.example.i18n.LocalStrings
import com.example.i18n.stringsFor
import com.example.ui.UdvabonViewModel
import com.example.ui.components.FloatingGlassBottomBar
import com.example.ui.components.GlassBackdrop
import com.example.ui.components.GlassCard
import com.example.ui.components.SplashOpeningOverlay
import com.example.ui.components.UdvabonTopHeader
import com.example.ui.screens.AboutUdvabonScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatBoxScreen
import com.example.ui.screens.DirectorAdminPanelDialog
import com.example.ui.screens.DirectorPopupOverlay
import com.example.ui.screens.GoogleSignInScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NoticeScreen
import com.example.ui.screens.OfficialInboxDialog
import com.example.ui.screens.PendingOrSuspendedGateScreen
import com.example.ui.screens.PopupManagerDialog
import com.example.ui.screens.SecretariatManagerDialog
import com.example.ui.screens.YouScreen
import com.example.ui.theme.UdvabonTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UdvabonAppRoot()
        }
    }
}

@Composable
fun UdvabonAppRoot() {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val coroutineScope = rememberCoroutineScope()

    val prefsStore = remember(application) { PreferencesStore(application) }
    val prefs by prefsStore.preferencesFlow.collectAsStateWithLifecycle(initialValue = UserPreferencesSnapshot())

    val firebaseAuth = remember { Firebase.auth }
    val firestore = remember(context) {
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
    }
    val authHelper = remember(firebaseAuth) { GoogleAuthHelper(firebaseAuth) }
    val repository = remember(firestore, firebaseAuth) {
        FirestoreUdvabonRepository(firestore = firestore, auth = firebaseAuth)
    }

    val firebaseUser by authHelper.authStateFlow().collectAsStateWithLifecycle(initialValue = firebaseAuth.currentUser)

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (firebaseAuth.currentUser == null) {
            authHelper.attemptAutoSignIn(context)
        }
    }

    val user = firebaseUser
    if (user == null) {
        val strings = stringsFor(prefs.language)
        CompositionLocalProvider(LocalStrings provides strings) {
            UdvabonTheme(themeOption = prefs.themeOption) {
                GlassBackdrop {
                    GoogleSignInScreen(
                        language = prefs.language,
                        isSigningIn = isSigningIn,
                        errorMessage = authError,
                        onToggleLanguage = {
                            val next = if (prefs.language == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
                            coroutineScope.launch { prefsStore.setLanguage(next) }
                        },
                        onGoogleSignInClick = {
                            if (!isSigningIn) {
                                coroutineScope.launch {
                                    isSigningIn = true
                                    authError = null
                                    authHelper.signInWithGoogle(context).onFailure { err ->
                                        if (err !is GetCredentialCancellationException) {
                                            authError = err.localizedMessage ?: strings.googleSignInErrorFallback
                                        }
                                    }
                                    isSigningIn = false
                                }
                            }
                        }
                    )
                }
            }
        }
    } else {
        key(user.uid) {
            val viewModel: UdvabonViewModel = viewModel(
                key = user.uid,
                factory = UdvabonViewModel.factory(
                    application = application,
                    currentUserId = user.uid,
                    authenticatedEmail = user.email.orEmpty(),
                    authenticatedDisplayName = user.displayName.orEmpty(),
                    repository = repository
                )
            )
            AuthenticatedUdvabonApp(
                viewModel = viewModel,
                firebaseUser = user,
                onSignOut = {
                    coroutineScope.launch {
                        authHelper.signOut(context)
                    }
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedUdvabonApp(
    viewModel: UdvabonViewModel,
    firebaseUser: FirebaseUser,
    onSignOut: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = stringsFor(state.language)
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.errorMessage) {
        val err = state.errorMessage
        if (!err.isNullOrBlank()) {
            snackbarHostState.showSnackbar(err)
            viewModel.clearError()
        }
    }

    CompositionLocalProvider(LocalStrings provides strings) {
        UdvabonTheme(themeOption = state.themeOption) {
            GlassBackdrop {
                val activeUser = state.activeUser
                val isInitialCloudReady = state.profileLoaded && state.orgConfigLoaded

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxSize()
                    ) {
                        when {
                            !isInitialCloudReady -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    GlassCard(strong = true) {
                                        Column(
                                            modifier = Modifier.padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            CircularProgressIndicator(
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(Modifier.height(12.dp))
                                            Text(
                                                text = strings.loadingContent,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                }
                            }

                            activeUser == null -> {
                                AuthScreen(
                                    language = state.language,
                                    initialEmail = firebaseUser.email.orEmpty(),
                                    initialName = firebaseUser.displayName.orEmpty(),
                                    hasActiveDirector = state.hasActiveDirector,
                                    initialSetupComplete = state.orgSettings.initialSetupComplete,
                                    occupiedActiveRoles = state.occupiedActiveRoles,
                                    customOfficialPosts = state.orgSettings.customOfficialPosts,
                                    occupiedCustomPostIds = state.occupiedCustomPostIds,
                                    isSubmitting = state.isMutating,
                                    serverError = state.errorMessage,
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onSignOutGoogle = onSignOut,
                                    onRegister = viewModel::registerUser
                                )
                            }

                            activeUser.status == AccountStatus.PENDING_APPROVAL ||
                                activeUser.status == AccountStatus.SUSPENDED ||
                                activeUser.status == AccountStatus.REJECTED -> {
                                PendingOrSuspendedGateScreen(
                                    user = activeUser,
                                    language = state.language,
                                    status = activeUser.status,
                                    onLogout = onSignOut
                                )
                            }

                            else -> {
                                if (state.activeTab != BottomTab.HOME && !state.isLyricsDirectoryOpen && state.openedLyricId == null) {
                                    BackHandler { viewModel.selectTab(BottomTab.HOME) }
                                }

                                Box(modifier = Modifier.fillMaxSize()) {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        UdvabonTopHeader(
                                            language = state.language,
                                            isOnline = state.effectiveOnline,
                                            isOfficial = activeUser.role.isOfficial,
                                            officialInboxCount = state.officialInboxCount,
                                            onToggleLanguage = viewModel::toggleLanguage,
                                            onOpenOfficialInbox = { viewModel.openOfficialInbox(true) }
                                        )

                                        Box(modifier = Modifier.weight(1f)) {
                                            when (state.activeTab) {
                                                BottomTab.HOME -> HomeScreen(
                                                    state = state,
                                                    activeUser = activeUser,
                                                    onSearchChange = viewModel::setSearchQuery,
                                                    onSelectCategory = viewModel::selectCategory,
                                                    onSelectSubCategory = viewModel::selectSubCategory,
                                                    onOpenLyricsDirectory = viewModel::openLyricsDirectory,
                                                    onOpenLyricDetail = viewModel::openLyricDetail,
                                                    onToggleOfflineLyric = viewModel::toggleOfflineLyric,
                                                    onAddMediaAndLyric = viewModel::addMediaAndOptionalLyric,
                                                    onAddLyricOnly = viewModel::addLyricOnly,
                                                    onUpdateOrgLogo = viewModel::updateOrgLogo,
                                                    onUpdateOrgCoverPhoto = viewModel::updateOrgCoverPhoto,
                                                    onRetryConnection = viewModel::retryConnection
                                                )

                                                BottomTab.NOTICE -> NoticeScreen(
                                                    notices = state.visibleNoticesForActiveUser,
                                                    latestBanner = state.visibleLatestNoticeBanner,
                                                    language = state.language,
                                                    activeUser = activeUser,
                                                    onDismissBanner = viewModel::dismissNoticeBanner,
                                                    onMarkRead = viewModel::markNoticeRead,
                                                    onMarkAllRead = viewModel::markAllNoticesRead,
                                                    onPublishNotice = viewModel::publishNotice
                                                )

                                                BottomTab.CHAT -> ChatBoxScreen(
                                                    chats = state.chats,
                                                    allUsers = state.users,
                                                    activeUser = activeUser,
                                                    language = state.language,
                                                    availableChannels = state.visibleChatChannelsFor(activeUser),
                                                    effectiveChannel = state.effectiveChatChannelFor(activeUser),
                                                    onSelectChannel = viewModel::selectChatChannel,
                                                    onOpenSecretariatManager = { viewModel.openSecretariatManager(true) },
                                                    onSendMessage = viewModel::sendChatMessage,
                                                    onToggleReaction = viewModel::toggleChatReaction
                                                )

                                                BottomTab.ABOUT -> AboutUdvabonScreen(
                                                    orgSettings = state.orgSettings,
                                                    officials = state.officials,
                                                    activeUser = activeUser,
                                                    language = state.language,
                                                    onUpdateAboutBanner = viewModel::updateAboutBannerImage,
                                                    onUpdateAboutContent = viewModel::updateAboutContent,
                                                    onUpdatePrimaryChannelLink = viewModel::updatePrimaryChannelLink,
                                                    onUpsertCustomLink = viewModel::upsertCustomLink,
                                                    onDeleteCustomLink = viewModel::deleteCustomLink
                                                )

                                                BottomTab.YOU -> YouScreen(
                                                    activeUser = activeUser,
                                                    currentTheme = state.themeOption,
                                                    language = state.language,
                                                    notificationsEnabled = state.notificationsEnabled,
                                                    appsScriptUrl = state.orgSettings.appsScriptWebAppUrl,
                                                    isSyncing = state.isSyncing,
                                                    syncFeedback = state.syncFeedbackMessage,
                                                    onSelectTheme = viewModel::setTheme,
                                                    onToggleLanguage = viewModel::toggleLanguage,
                                                    onToggleNotifications = viewModel::setNotificationsEnabled,
                                                    onSubmitApplication = viewModel::submitApplication,
                                                    onSubmitComplaint = viewModel::submitComplaintOrSuggestion,
                                                    onOpenDirectorPanel = { viewModel.openDirectorPanel(true) },
                                                    onOpenSecretariatManager = { viewModel.openSecretariatManager(true) },
                                                    onOpenPopupManager = { viewModel.openPopupManager(true) },
                                                    onSaveAppsScriptAndSync = viewModel::saveAppsScriptUrlAndSync,
                                                    onLogout = onSignOut
                                                )
                                            }
                                        }
                                    }

                                    FloatingGlassBottomBar(
                                        activeTab = state.activeTab,
                                        unreadNoticeCount = state.unreadNoticeCount,
                                        onSelectTab = viewModel::selectTab,
                                        modifier = Modifier.align(Alignment.BottomCenter)
                                    )
                                }

                                if (state.isOfficialInboxOpen && activeUser.role.isOfficial) {
                                    OfficialInboxDialog(
                                        activeUser = activeUser,
                                        language = state.language,
                                        pendingRegistrations = state.pendingOfficialRequests,
                                        applications = state.applications,
                                        complaints = state.complaints,
                                        onDismiss = { viewModel.openOfficialInbox(false) },
                                        onRespondRegistration = viewModel::respondToOfficialRegistration,
                                        onRespondApplication = viewModel::respondToApplication,
                                        onMarkComplaintReviewed = viewModel::markComplaintReviewed
                                    )
                                }

                                if (state.isDirectorPanelOpen && activeUser.role.isDirector) {
                                    DirectorAdminPanelDialog(
                                        currentDirector = activeUser,
                                        users = state.users,
                                        customOfficialPosts = state.orgSettings.customOfficialPosts,
                                        language = state.language,
                                        initialSetupComplete = state.orgSettings.initialSetupComplete,
                                        onToggleInitialSetupComplete = viewModel::setInitialSetupComplete,
                                        onUpsertCustomOfficialPost = viewModel::upsertCustomOfficialPost,
                                        onDeleteCustomOfficialPost = viewModel::deleteCustomOfficialPost,
                                        onDismiss = { viewModel.openDirectorPanel(false) },
                                        onUpdateUserPosts = viewModel::updateUserPosts,
                                        onHandoverDirector = viewModel::handoverDirector,
                                        onSuspendUser = viewModel::suspendUser,
                                        onUnsuspendUser = viewModel::unsuspendUser,
                                        onDeleteUser = viewModel::deleteUser
                                    )
                                }

                                if (state.isPopupManagerOpen && activeUser.role.isDirector) {
                                    PopupManagerDialog(
                                        activePopup = state.orgSettings.activePopup,
                                        onDismiss = { viewModel.openPopupManager(false) },
                                        onPublishPopup = viewModel::publishPopupBanner,
                                        onDisablePopup = viewModel::disableActivePopup
                                    )
                                }

                                if (state.isSecretariatManagerOpen && activeUser.role.canManageSecretariat) {
                                    SecretariatManagerDialog(
                                        users = state.users,
                                        language = state.language,
                                        onToggleSecretariat = viewModel::setSecretariatMember,
                                        onDismiss = { viewModel.openSecretariatManager(false) }
                                    )
                                }
                            }
                        }
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 84.dp, start = 16.dp, end = 16.dp)
                    )

                    if (activeUser != null && activeUser.status == AccountStatus.ACTIVE && !state.showSplash) {
                        state.visiblePopup?.let { popup ->
                            DirectorPopupOverlay(
                                popup = popup,
                                language = state.language,
                                onDismiss = viewModel::dismissPopup
                            )
                        }
                    }

                    SplashOpeningOverlay(
                        visible = state.showSplash,
                        logoUrl = state.orgSettings.logoUrl,
                        onDismiss = viewModel::dismissSplash
                    )
                }
            }
        }
    }
}
