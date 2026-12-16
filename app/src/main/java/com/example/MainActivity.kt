package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.PreferencesStore
import com.example.data.local.UserPreferencesSnapshot
import com.example.data.model.AccountStatus
import com.example.data.model.AppLanguage
import com.example.data.model.BottomTab
import com.example.data.model.ChatChannel
import com.example.data.model.UserAccount
import com.example.data.remote.FirestoreUdvabonRepository
import com.example.data.remote.GoogleAuthHelper
import com.example.i18n.LocalStrings
import com.example.i18n.stringsFor
import com.example.ui.UdvabonViewModel
import com.example.ui.components.FloatingGlassBottomBar
import com.example.ui.components.FullscreenVideoPlayerOverlay
import com.example.ui.components.GlassBackdrop
import com.example.ui.components.GlassCard
import com.example.ui.components.SplashOpeningOverlay
import com.example.ui.components.UdvabonTopHeader
import com.example.ui.components.UserProfileDialog
import com.example.ui.screens.AboutUdvabonScreen
import com.example.ui.screens.ApexGliderScreen
import com.example.ui.screens.AppMakerStudioDialog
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
import com.example.ui.screens.ProgramPrepChatDialog
import com.example.ui.screens.ProgramPrepManagerDialog
import com.example.ui.screens.SecretariatManagerDialog
import com.example.ui.screens.YouScreen
import com.example.ui.theme.DirectorGoldPrimary
import com.example.ui.theme.UdvabonTheme
import com.example.util.AndroidSoundEffectsPlayer
import com.example.util.LocalSoundEffects
import com.example.util.NoticeNotifier
import com.example.util.SoundEffectsPlayer
import com.example.util.UiSoundDispatcher
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var pendingNavTarget by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pendingNavTarget = intent?.getStringExtra(NoticeNotifier.EXTRA_NAV_TARGET)
        setContent {
            UdvabonAppRoot(
                initialNavTarget = pendingNavTarget,
                onConsumedNavTarget = { pendingNavTarget = null }
            )
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingNavTarget = intent.getStringExtra(NoticeNotifier.EXTRA_NAV_TARGET)
    }
}

@Composable
fun UdvabonAppRoot(
    initialNavTarget: String? = null,
    onConsumedNavTarget: () -> Unit = {}
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val coroutineScope = rememberCoroutineScope()

    val prefsStore = remember(application) { PreferencesStore(application) }
    val prefs by prefsStore.preferencesFlow.collectAsStateWithLifecycle(initialValue = UserPreferencesSnapshot())
    val soundPlayer = remember(application) { AndroidSoundEffectsPlayer(application) }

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
    var pendingAccountSwitch by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (firebaseAuth.currentUser == null) {
            authHelper.attemptAutoSignIn(context)
        }
    }

    LaunchedEffect(firebaseUser, pendingAccountSwitch) {
        if (firebaseUser == null && pendingAccountSwitch) {
            pendingAccountSwitch = false
            isSigningIn = true
            authError = null
            authHelper.signInWithGoogle(context).onFailure { err ->
                if (err !is GetCredentialCancellationException) {
                    authError = err.localizedMessage ?: stringsFor(prefs.language).googleSignInErrorFallback
                }
            }
            isSigningIn = false
        }
    }

    val user = firebaseUser
    if (user == null) {
        val strings = stringsFor(prefs.language)
        val soundDispatcher = remember(prefs.soundEffectsEnabled, soundPlayer) {
            UiSoundDispatcher(enabled = prefs.soundEffectsEnabled, player = soundPlayer)
        }
        CompositionLocalProvider(
            LocalStrings provides strings,
            LocalSoundEffects provides soundDispatcher
        ) {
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
                                pendingAccountSwitch = false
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
                    repository = repository,
                    soundPlayer = soundPlayer
                )
            )
            AuthenticatedUdvabonApp(
                viewModel = viewModel,
                soundPlayer = soundPlayer,
                firebaseUser = user,
                initialNavTarget = initialNavTarget,
                onConsumedNavTarget = onConsumedNavTarget,
                onSwitchAccount = {
                    pendingAccountSwitch = true
                    coroutineScope.launch {
                        authHelper.signOut(context)
                    }
                },
                onSignOut = {
                    pendingAccountSwitch = false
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
    soundPlayer: SoundEffectsPlayer,
    firebaseUser: FirebaseUser,
    initialNavTarget: String?,
    onConsumedNavTarget: () -> Unit,
    onSwitchAccount: () -> Unit,
    onSignOut: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = stringsFor(state.language)
    val soundDispatcher = remember(state.soundEffectsEnabled, soundPlayer) {
        UiSoundDispatcher(enabled = state.soundEffectsEnabled, player = soundPlayer)
    }
    val snackbarHostState = remember { SnackbarHostState() }
    var inspectedUserFallback by remember { mutableStateOf<UserAccount?>(null) }

    LaunchedEffect(state.errorMessage) {
        val err = state.errorMessage
        if (!err.isNullOrBlank()) {
            snackbarHostState.showSnackbar(err)
            viewModel.clearError()
        }
    }

    LaunchedEffect(state.statusFeedbackMessage) {
        val msg = state.statusFeedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusFeedback()
        }
    }

    LaunchedEffect(initialNavTarget, state.activeUser?.status) {
        if (initialNavTarget != null && state.activeUser?.status == AccountStatus.ACTIVE) {
            when (initialNavTarget) {
                NoticeNotifier.NAV_TARGET_NOTICE -> viewModel.selectTab(BottomTab.NOTICE)
                NoticeNotifier.NAV_TARGET_CHAT -> viewModel.selectTab(BottomTab.CHAT)
            }
            onConsumedNavTarget()
        }
    }

    CompositionLocalProvider(
        LocalStrings provides strings,
        LocalSoundEffects provides soundDispatcher
    ) {
        UdvabonTheme(
            themeOption = state.themeOption,
            makerUiConfig = state.makerUiConfig
        ) {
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
                                    isFixedDirectorEmail = state.isCurrentUserFixedDirector,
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
                                if (activeUser.status == AccountStatus.SUSPENDED && state.isApexGliderOpen) {
                                    ApexGliderScreen(
                                        user = activeUser,
                                        bestScore = state.apexGliderBestScore,
                                        gamesPlayed = state.apexGliderGamesPlayed,
                                        soundEffectsEnabled = state.soundEffectsEnabled,
                                        language = state.language,
                                        onToggleSoundEffects = viewModel::setSoundEffectsEnabled,
                                        onRecordScore = viewModel::recordApexGliderScore,
                                        onBack = { viewModel.openApexGlider(false) }
                                    )
                                } else {
                                    PendingOrSuspendedGateScreen(
                                        user = activeUser,
                                        language = state.language,
                                        status = activeUser.status,
                                        onOpenApexGlider = { viewModel.openApexGlider(true) },
                                        onLogout = onSignOut
                                    )
                                }
                            }

                            else -> {
                                if (state.activeTab != BottomTab.HOME &&
                                    !state.isLyricsDirectoryOpen &&
                                    state.openedLyricId == null &&
                                    !state.isDramasDirectoryOpen &&
                                    state.openedDramaId == null &&
                                    !state.isApexGliderOpen
                                ) {
                                    BackHandler { viewModel.selectTab(BottomTab.HOME) }
                                }

                                Box(modifier = Modifier.fillMaxSize()) {
                                    if (state.isApexGliderOpen) {
                                        ApexGliderScreen(
                                            user = activeUser,
                                            bestScore = state.apexGliderBestScore,
                                            gamesPlayed = state.apexGliderGamesPlayed,
                                            soundEffectsEnabled = state.soundEffectsEnabled,
                                            language = state.language,
                                            onToggleSoundEffects = viewModel::setSoundEffectsEnabled,
                                            onRecordScore = viewModel::recordApexGliderScore,
                                            onBack = { viewModel.openApexGlider(false) }
                                        )
                                    } else {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        UdvabonTopHeader(
                                            language = state.language,
                                            isOnline = state.effectiveOnline,
                                            isOfficial = state.activeUserIsOfficial,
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
                                                    onLyricSearchChange = viewModel::setLyricSearchQuery,
                                                    onDramaSearchChange = viewModel::setDramaSearchQuery,
                                                    onSelectCategory = viewModel::selectCategory,
                                                    onSelectSubCategory = viewModel::selectSubCategory,
                                                    onOpenLyricsDirectory = viewModel::openLyricsDirectory,
                                                    onOpenLyricDetail = viewModel::openLyricDetail,
                                                    onOpenDramasDirectory = viewModel::openDramasDirectory,
                                                    onOpenDramaDetail = viewModel::openDramaDetail,
                                                    onOpenProgramPrepChat = { viewModel.openProgramPrepChat(true) },
                                                    onOpenProgramPrepManager = { viewModel.openProgramPrepManager(true) },
                                                    onToggleOfflineLyric = viewModel::toggleOfflineLyric,
                                                    onAddMediaAndLyric = viewModel::addMediaAndOptionalLyric,
                                                    onUpdateMediaItem = viewModel::updateMediaItem,
                                                    onDeleteMediaItem = viewModel::deleteMediaItem,
                                                    onAddLyricOnly = viewModel::addLyricOnly,
                                                    onUpdateLyricItem = viewModel::updateLyricItem,
                                                    onAddDramaTheme = viewModel::addDramaTheme,
                                                    onUpdateDramaTheme = viewModel::updateDramaTheme,
                                                    onDeleteDramaTheme = viewModel::deleteDramaTheme,
                                                    onUpdateOrgLogo = viewModel::updateOrgLogo,
                                                    onUpdateOrgCoverPhoto = viewModel::updateOrgCoverPhoto,
                                                    onUpdateHomeLocation = viewModel::updateHomeLocation,
                                                    onUpdateTopicsSettings = viewModel::updateTopicsSettings,
                                                    onRetryConnection = viewModel::retryConnection,
                                                    onOpenFullscreenVideo = viewModel::openFullscreenVideo,
                                                    onOpenApexGlider = { viewModel.openApexGlider(true) }
                                                )

                                                BottomTab.NOTICE -> NoticeScreen(
                                                    notices = state.visibleNoticesForActiveUser,
                                                    latestBanner = state.visibleLatestNoticeBanner,
                                                    language = state.language,
                                                    activeUser = activeUser,
                                                    isDirector = state.isDirector,
                                                    isOfficial = state.activeUserIsOfficial,
                                                    onDismissBanner = viewModel::dismissNoticeBanner,
                                                    onMarkRead = viewModel::markNoticeRead,
                                                    onMarkAllRead = viewModel::markAllNoticesRead,
                                                    onPublishNotice = viewModel::publishNotice
                                                )

                                                BottomTab.CHAT -> ChatBoxScreen(
                                                    chats = state.chats,
                                                    allUsers = state.users,
                                                    activeUser = activeUser,
                                                    isOfficial = state.activeUserIsOfficial,
                                                    canManageSecretariat = state.canManageSecretariat,
                                                    language = state.language,
                                                    availableChannels = state.visibleChatChannelsFor(activeUser),
                                                    effectiveChannel = state.effectiveChatChannelFor(activeUser),
                                                    onSelectChannel = viewModel::selectChatChannel,
                                                    onOpenSecretariatManager = { viewModel.openSecretariatManager(true) },
                                                    onInspectUser = { inspectedUserFallback = it },
                                                    onSendMessage = viewModel::sendChatMessage,
                                                    onToggleReaction = viewModel::toggleChatReaction
                                                )

                                                BottomTab.ABOUT -> AboutUdvabonScreen(
                                                    orgSettings = state.orgSettings,
                                                    officials = state.officials,
                                                    secretariatMembers = state.secretariatMembers,
                                                    activeUser = activeUser,
                                                    isDirector = state.isDirector,
                                                    language = state.language,
                                                    onInspectUser = { inspectedUserFallback = it },
                                                    onUpdateAboutBanner = viewModel::updateAboutBannerImage,
                                                    onUpdateAboutContent = viewModel::updateAboutContent,
                                                    onUpdatePrimaryChannelLink = viewModel::updatePrimaryChannelLink,
                                                    onUpsertCustomLink = viewModel::upsertCustomLink,
                                                    onDeleteCustomLink = viewModel::deleteCustomLink,
                                                    onUpsertSabek = viewModel::upsertSabekMember,
                                                    onDeleteSabek = viewModel::deleteSabekMember
                                                )

                                                BottomTab.YOU -> YouScreen(
                                                    activeUser = activeUser,
                                                    isDirector = state.isDirector,
                                                    canManageSecretariat = state.canManageSecretariat,
                                                    currentTheme = state.themeOption,
                                                    language = state.language,
                                                    notificationsEnabled = state.notificationsEnabled,
                                                    soundEffectsEnabled = state.soundEffectsEnabled,
                                                    appsScriptUrl = state.orgSettings.appsScriptWebAppUrl,
                                                    isSyncing = state.isSyncing,
                                                    syncFeedback = state.syncFeedbackMessage,
                                                    onSelectTheme = viewModel::setTheme,
                                                    onToggleLanguage = viewModel::toggleLanguage,
                                                    onToggleNotifications = viewModel::setNotificationsEnabled,
                                                    onToggleSoundEffects = viewModel::setSoundEffectsEnabled,
                                                    onUpdateOwnProfile = viewModel::updateOwnProfile,
                                                    onSubmitApplication = viewModel::submitApplication,
                                                    onSubmitComplaint = viewModel::submitComplaintOrSuggestion,
                                                    onOpenDirectorPanel = { viewModel.openDirectorPanel(true) },
                                                    onOpenSecretariatManager = { viewModel.openSecretariatManager(true) },
                                                    onOpenPopupManager = { viewModel.openPopupManager(true) },
                                                    onSaveAppsScriptAndSync = viewModel::saveAppsScriptUrlAndSync,
                                                    onSwitchAccount = onSwitchAccount,
                                                    onLogout = onSignOut,
                                                    isAppMaker = state.isAppMaker,
                                                    onOpenAppMakerStudio = { viewModel.openAppMakerStudio(true) }
                                                )
                                            }
                                        }
                                    }

                                    FloatingGlassBottomBar(
                                        activeTab = state.activeTab,
                                        unreadNoticeCount = state.unreadNoticeCount,
                                        unreadChatCount = state.unreadChatCount,
                                        onSelectTab = viewModel::selectTab,
                                        userPhotoUri = activeUser.photoUri,
                                        userName = activeUser.fullName,
                                        modifier = Modifier.align(Alignment.BottomCenter)
                                    )
                                    }
                                }

                                if (state.isOfficialInboxOpen && state.activeUserIsOfficial) {
                                    OfficialInboxDialog(
                                        activeUser = activeUser,
                                        isDirector = state.isDirector,
                                        isOfficial = state.activeUserIsOfficial,
                                        language = state.language,
                                        pendingRegistrations = state.pendingOfficialRequests,
                                        applications = state.applications,
                                        complaints = state.complaints,
                                        onDismiss = { viewModel.openOfficialInbox(false) },
                                        onInspectUser = { inspectedUserFallback = it },
                                        onRespondRegistration = viewModel::respondToOfficialRegistration,
                                        onRespondApplication = viewModel::respondToApplication,
                                        onMarkComplaintReviewed = viewModel::markComplaintReviewed
                                    )
                                }

                                if (state.isDirectorPanelOpen && state.isDirector) {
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
                                        onInspectUser = { inspectedUserFallback = it },
                                        onUpdateUserPosts = viewModel::updateUserPosts,
                                        onUpdateUserMemberId = viewModel::updateUserMemberId,
                                        onSetGameAccessRevoked = viewModel::setGameAccessRevoked,
                                        onSuspendUser = viewModel::suspendUser,
                                        onUnsuspendUser = viewModel::unsuspendUser,
                                        onDeleteUser = viewModel::deleteUser
                                    )
                                }

                                if (state.isPopupManagerOpen && state.isDirector) {
                                    PopupManagerDialog(
                                        activePopup = state.orgSettings.activePopup,
                                        onDismiss = { viewModel.openPopupManager(false) },
                                        onPublishPopup = viewModel::publishPopupBanner,
                                        onDisablePopup = viewModel::disableActivePopup
                                    )
                                }

                                if (state.isSecretariatManagerOpen && state.canManageSecretariat) {
                                    SecretariatManagerDialog(
                                        users = state.users,
                                        language = state.language,
                                        onToggleSecretariat = viewModel::setSecretariatMember,
                                        onDismiss = { viewModel.openSecretariatManager(false) }
                                    )
                                }

                                if (state.isProgramPrepChatOpen && state.canAccessProgramPrep) {
                                    ProgramPrepChatDialog(
                                        chats = state.chats,
                                        allUsers = state.users,
                                        activeUser = activeUser,
                                        isDirector = state.isDirector,
                                        language = state.language,
                                        onOpenProgramPrepManager = { viewModel.openProgramPrepManager(true) },
                                        onInspectUser = { inspectedUserFallback = it },
                                        onSendMessage = { text, uri ->
                                            viewModel.sendChatMessage(ChatChannel.PROGRAM_PREP, text, uri)
                                        },
                                        onToggleReaction = viewModel::toggleChatReaction,
                                        onDismiss = { viewModel.openProgramPrepChat(false) }
                                    )
                                }

                                if (state.isProgramPrepManagerOpen && state.isDirector) {
                                    ProgramPrepManagerDialog(
                                        users = state.users,
                                        language = state.language,
                                        onInspectUser = { inspectedUserFallback = it },
                                        onToggleProgramPrep = viewModel::setProgramPrepMember,
                                        onDismiss = { viewModel.openProgramPrepManager(false) }
                                    )
                                }

                                if (state.isAppMakerStudioOpen && state.isAppMaker) {
                                    AppMakerStudioDialog(
                                        state = state,
                                        onSelectTheme = viewModel::setTheme,
                                        onUpdateMakerConfig = viewModel::updateMakerUiConfig,
                                        onResetMakerConfig = viewModel::resetMakerUiConfig,
                                        onTriggerSoundPreview = viewModel::triggerSoundEffectPreview,
                                        onTriggerLocalTestNotification = viewModel::triggerLocalTestNotification,
                                        onDismiss = { viewModel.openAppMakerStudio(false) }
                                    )
                                }

                                inspectedUserFallback?.let { fallbackUser ->
                                    val resolvedUser = state.users.firstOrNull { it.id == fallbackUser.id } ?: fallbackUser
                                    UserProfileDialog(
                                        user = resolvedUser,
                                        currentUserIsDirector = state.isDirector,
                                        language = state.language,
                                        onDismiss = { inspectedUserFallback = null },
                                        onUpdateMemberId = viewModel::updateUserMemberId
                                    )
                                }
                            }
                        }
                    }

                    // Live In-App Message & Notice Alert Banner (non-blocking)
                    if (activeUser != null && activeUser.status == AccountStatus.ACTIVE && !state.showSplash && state.fullscreenMedia == null && !state.isApexGliderOpen) {
                        val incomingMsg = state.latestMessageBanner
                        val incomingNotice = if (state.activeTab != BottomTab.NOTICE) state.visibleLatestNoticeBanner else null
                        AnimatedVisibility(
                            visible = incomingMsg != null || incomingNotice != null,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .statusBarsPadding()
                                .padding(top = 74.dp, start = 14.dp, end = 14.dp)
                                .widthIn(max = 560.dp)
                        ) {
                            if (incomingMsg != null) {
                                val channelName = strings.chatChannelName(incomingMsg.effectiveChannel)
                                Surface(
                                    onClick = { viewModel.openMessageFromBanner(incomingMsg) },
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                                    border = BorderStroke(1.2.dp, DirectorGoldPrimary),
                                    shadowElevation = 6.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ChatBubble,
                                            contentDescription = strings.newMessageAlertTitle,
                                            tint = DirectorGoldPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${incomingMsg.senderName} • $channelName",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = incomingMsg.text.ifBlank { strings.newMessageAlertTitle },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        TextButton(onClick = { viewModel.openMessageFromBanner(incomingMsg) }) {
                                            Text(strings.openChatAction, style = MaterialTheme.typography.labelSmall)
                                        }
                                        IconButton(
                                            onClick = viewModel::dismissMessageBanner,
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = strings.dismissAction,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            } else if (incomingNotice != null) {
                                val noticeTitle = if (state.language == AppLanguage.BN) incomingNotice.titleBn else incomingNotice.titleEn
                                Surface(
                                    onClick = {
                                        viewModel.dismissNoticeBanner()
                                        viewModel.selectTab(BottomTab.NOTICE)
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                                    shadowElevation = 6.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.NotificationsActive,
                                            contentDescription = strings.newNoticeAlert,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = strings.newNoticeAlert,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = noticeTitle,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        IconButton(
                                            onClick = viewModel::dismissNoticeBanner,
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = strings.dismissAction,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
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

                    state.fullscreenMedia?.let { media ->
                        val title = if (state.language == AppLanguage.BN) media.titleBn else media.titleEn
                        FullscreenVideoPlayerOverlay(
                            youtubeUrl = media.youtubeUrl,
                            title = title,
                            onExitFullscreen = { viewModel.openFullscreenVideo(null) }
                        )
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
