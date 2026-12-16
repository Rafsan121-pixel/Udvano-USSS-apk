package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.OrgDefaults
import com.example.data.local.OfflineLyricEntity
import com.example.data.local.PreferencesStore
import com.example.data.local.UdvabonDatabase
import com.example.data.model.AboutContent
import com.example.data.model.AccountStatus
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeOption
import com.example.data.model.ApplicationLetter
import com.example.data.model.BottomTab
import com.example.data.model.ChatChannel
import com.example.data.model.ChatMessage
import com.example.data.model.ComplaintSuggestion
import com.example.data.model.ContentCategory
import com.example.data.model.CustomLinkItem
import com.example.data.model.CustomOfficialPost
import com.example.data.model.CustomTopicItem
import com.example.data.model.DramaItem
import com.example.data.model.LyricItem
import com.example.data.model.MakerUiConfig
import com.example.data.model.MediaContent
import com.example.data.model.NoticeAudience
import com.example.data.model.NoticeItem
import com.example.data.model.OrgSettings
import com.example.data.model.PerformanceMode
import com.example.data.model.PopupBanner
import com.example.data.model.SabekMember
import com.example.data.model.SongSubCategory
import com.example.data.model.StructuredAddress
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.model.Wing
import com.example.data.model.generateNextMemberId
import com.example.data.model.isAppMakerEmail
import com.example.data.model.isPermanentDirectorEmail
import com.example.data.remote.GoogleSheetsClient
import com.example.data.remote.NetworkMonitor
import com.example.data.remote.OrgConfigState
import com.example.data.remote.UdvabonCloudRepository
import com.example.util.AndroidSoundEffectsPlayer
import com.example.util.AppSoundEffect
import com.example.util.NoticeNotifier
import com.example.util.SoundEffectsPlayer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class UdvabonUiState(
    val currentUserId: String = "",
    val authenticatedEmail: String = "",
    val authenticatedDisplayName: String = "",
    val showSplash: Boolean = true,
    val profileLoaded: Boolean = false,
    val orgConfigLoaded: Boolean = false,
    val isMutating: Boolean = false,
    val errorMessage: String? = null,
    val language: AppLanguage = AppLanguage.BN,
    val themeOption: AppThemeOption = AppThemeOption.GREEN,
    val notificationsEnabled: Boolean = true,
    val soundEffectsEnabled: Boolean = true,
    val makerUiConfig: MakerUiConfig = MakerUiConfig(),
    val statusFeedbackMessage: String? = null,
    val isOnline: Boolean = true,
    val isSyncing: Boolean = false,
    val syncFeedbackMessage: String? = null,
    val activeTab: BottomTab = BottomTab.HOME,
    val ownUser: UserAccount? = null,
    val users: List<UserAccount> = emptyList(),
    val mediaItems: List<MediaContent> = emptyList(),
    val lyrics: List<LyricItem> = emptyList(),
    val dramas: List<DramaItem> = emptyList(),
    val offlineLyricIds: Set<String> = emptySet(),
    val offlineSavedLyrics: List<LyricItem> = emptyList(),
    val readNoticeIds: Set<String> = emptySet(),
    val notices: List<NoticeItem> = emptyList(),
    val latestNoticeBanner: NoticeItem? = null,
    val chats: List<ChatMessage> = emptyList(),
    val unreadChatIds: Set<String> = emptySet(),
    val latestMessageBanner: ChatMessage? = null,
    val selectedChatChannel: ChatChannel = ChatChannel.KISHOR,
    val fullscreenMedia: MediaContent? = null,
    val applications: List<ApplicationLetter> = emptyList(),
    val complaints: List<ComplaintSuggestion> = emptyList(),
    val orgConfigState: OrgConfigState = OrgConfigState(
        settings = OrgDefaults.defaultOrgSettings,
        existsInCloud = false,
        hasDirector = false
    ),
    val searchQuery: String = "",
    val lyricSearchQuery: String = "",
    val dramaSearchQuery: String = "",
    val selectedCategory: ContentCategory = ContentCategory.ALL,
    val selectedSubCategory: SongSubCategory = SongSubCategory.ALL,
    val isLyricsDirectoryOpen: Boolean = false,
    val openedLyricId: String? = null,
    val isDramasDirectoryOpen: Boolean = false,
    val openedDramaId: String? = null,
    val isProgramPrepChatOpen: Boolean = false,
    val isProgramPrepManagerOpen: Boolean = false,
    val isOfficialInboxOpen: Boolean = false,
    val isDirectorPanelOpen: Boolean = false,
    val isSecretariatManagerOpen: Boolean = false,
    val isPopupManagerOpen: Boolean = false,
    val isAppMakerStudioOpen: Boolean = false,
    val isApexGliderOpen: Boolean = false,
    val apexGliderBestScore: Int = 0,
    val apexGliderGamesPlayed: Int = 0,
    val isPopupDismissedByUser: Boolean = false
) {
    val orgSettings: OrgSettings
        get() = orgConfigState.settings

    val visiblePopup: PopupBanner?
        get() = if (!isPopupDismissedByUser) {
            orgSettings.activePopup?.takeIf { it.isCurrentlyValid() }
        } else null

    val effectiveOnline: Boolean
        get() = isOnline

    val activeUser: UserAccount?
        get() = ownUser

    val isCurrentUserFixedDirector: Boolean
        get() = isPermanentDirectorEmail(authenticatedEmail)

    val isDirector: Boolean
        get() = activeUser?.status == AccountStatus.ACTIVE &&
            activeUser?.role?.isDirector == true &&
            isCurrentUserFixedDirector

    val isAppMaker: Boolean
        get() = activeUser?.status == AccountStatus.ACTIVE &&
            isAppMakerEmail(authenticatedEmail)

    val canManageSecretariat: Boolean
        get() = activeUser?.status == AccountStatus.ACTIVE &&
            (isDirector || activeUser?.role == UserRole.ASSISTANT_DIRECTOR)

    val canAddContentAndLyrics: Boolean
        get() = activeUser?.status == AccountStatus.ACTIVE &&
            (isDirector || activeUser?.role == UserRole.ASSISTANT_DIRECTOR)

    val activeUserIsOfficial: Boolean
        get() = activeUser?.status == AccountStatus.ACTIVE &&
            (isDirector || (activeUser?.role?.isOfficial == true && activeUser?.role != UserRole.DIRECTOR))

    val canPlayApexGlider: Boolean
        get() = activeUser?.canPlayApexGlider == true

    val isApexGliderBlocked: Boolean
        get() = activeUser?.isGamePlayBlocked == true

    val currentDirector: UserAccount?
        get() = users.firstOrNull {
            it.role == UserRole.DIRECTOR &&
                it.status == AccountStatus.ACTIVE &&
                isPermanentDirectorEmail(it.gmail)
        } ?: users.firstOrNull { it.role == UserRole.DIRECTOR && it.status == AccountStatus.ACTIVE }

    val officials: List<UserAccount>
        get() = users
            .filter { it.role.isOfficial && it.status == AccountStatus.ACTIVE }
            .sortedBy { it.highestPriorityRole.hierarchyRank }

    val occupiedActiveRoles: Set<UserRole>
        get() = officials.flatMap { it.activeBuiltInRoles() }.toSet()

    val occupiedCustomPostIds: Set<String>
        get() = officials.flatMap { it.activeCustomPosts().map { p -> p.id } }.toSet()

    val secretariatMembers: List<UserAccount>
        get() = users
            .filter { it.status == AccountStatus.ACTIVE && it.isSecretariat }
            .sortedBy { it.highestPriorityRole.hierarchyRank }

    val canAccessProgramPrep: Boolean
        get() = activeUser?.status == AccountStatus.ACTIVE &&
            (isDirector || activeUser?.isProgramPrepMember == true)

    val programPrepMembers: List<UserAccount>
        get() = users
            .filter {
                it.status == AccountStatus.ACTIVE &&
                    (it.isProgramPrepMember || (it.role == UserRole.DIRECTOR && isPermanentDirectorEmail(it.gmail)))
            }
            .sortedBy { it.highestPriorityRole.hierarchyRank }

    val visibleNoticesForActiveUser: List<NoticeItem>
        get() {
            val isOfficial = activeUserIsOfficial
            return notices.filter { it.audience == NoticeAudience.ALL || isOfficial }
        }

    val visibleLatestNoticeBanner: NoticeItem?
        get() {
            val isOfficial = activeUserIsOfficial
            return latestNoticeBanner?.takeIf { it.audience == NoticeAudience.ALL || isOfficial }
        }

    val unreadNoticeCount: Int
        get() = visibleNoticesForActiveUser.count { !it.isRead }

    val unreadChatCount: Int
        get() = unreadChatIds.size

    val unreadProgramPrepCount: Int
        get() = chats.count { it.id in unreadChatIds && it.effectiveChannel == ChatChannel.PROGRAM_PREP }

    fun visibleChatChannelsFor(user: UserAccount?): List<ChatChannel> {
        if (user == null) return emptyList()
        val isEffOfficial = user.role.isOfficial && (user.role != UserRole.DIRECTOR || isDirector)
        val wingChannels = if (isEffOfficial) {
            listOf(ChatChannel.SHISHU, ChatChannel.KISHOR)
        } else {
            listOf(if (user.wing == Wing.SHISHU) ChatChannel.SHISHU else ChatChannel.KISHOR)
        }
        return buildList {
            addAll(wingChannels)
            if (user.isSecretariat) add(ChatChannel.SECRETARIAT)
            if (isDirector || user.isProgramPrepMember) add(ChatChannel.PROGRAM_PREP)
        }
    }

    fun effectiveChatChannelFor(user: UserAccount?): ChatChannel {
        val allowed = visibleChatChannelsFor(user)
        return if (selectedChatChannel in allowed) selectedChatChannel
        else allowed.firstOrNull() ?: ChatChannel.KISHOR
    }

    fun visibleChatMessagesFor(user: UserAccount?, channel: ChatChannel): List<ChatMessage> {
        if (user == null || channel !in visibleChatChannelsFor(user)) return emptyList()
        return chats.filter { it.effectiveChannel == channel }
    }

    val pendingOfficialRequests: List<UserAccount>
        get() = users.filter { it.status == AccountStatus.PENDING_APPROVAL }

    val officialInboxCount: Int
        get() = pendingOfficialRequests.size +
            applications.count { it.status == "PENDING" } +
            complaints.count { it.status == "OPEN" }

    val isInitialSetupMode: Boolean
        get() = !orgSettings.initialSetupComplete

    fun canRegisterOfficialDirectly(role: UserRole): Boolean {
        if (role == UserRole.DIRECTOR) return isCurrentUserFixedDirector
        if (!role.isOfficial) return true
        return !orgSettings.initialSetupComplete && role !in occupiedActiveRoles
    }
}

private data class ActiveSessionScope(
    val uid: String,
    val status: AccountStatus?,
    val isOfficial: Boolean,
    val wing: Wing?,
    val isSecretariat: Boolean,
    val isProgramPrepMember: Boolean
)

@OptIn(ExperimentalCoroutinesApi::class)
class UdvabonViewModel(
    application: Application,
    private val currentUserId: String,
    authenticatedEmail: String = "",
    authenticatedDisplayName: String = "",
    private val repository: UdvabonCloudRepository,
    private val prefsStore: PreferencesStore = PreferencesStore(application),
    private val soundPlayer: SoundEffectsPlayer = AndroidSoundEffectsPlayer(application)
) : AndroidViewModel(application) {

    private val database = UdvabonDatabase.getInstance(application)
    private val offlineLyricDao = database.offlineLyricDao()
    private val sheetsClient = GoogleSheetsClient()
    private val networkMonitor = NetworkMonitor(application)

    private val knownNoticeIds = mutableSetOf<String>()
    private var initialNoticesSeeded = false
    private val knownChatIds = mutableSetOf<String>()
    private var initialChatsSeeded = false

    private val _domainState = MutableStateFlow(
        UdvabonUiState(
            currentUserId = currentUserId,
            authenticatedEmail = authenticatedEmail,
            authenticatedDisplayName = authenticatedDisplayName,
            isOnline = networkMonitor.isOnline.value
        )
    )
    val uiState: StateFlow<UdvabonUiState> = _domainState.asStateFlow()

    private fun playSound(effect: AppSoundEffect) {
        soundPlayer.play(effect, _domainState.value.soundEffectsEnabled)
    }

    init {
        viewModelScope.launch {
            delay(1800)
            _domainState.update { it.copy(showSplash = false) }
        }

        viewModelScope.launch {
            prefsStore.preferencesFlow.collect { prefs ->
                _domainState.update { state ->
                    val currentOrg = state.orgConfigState.settings
                    val effectiveAppsScript = currentOrg.appsScriptWebAppUrl.ifBlank { prefs.appsScriptUrl }
                    state.copy(
                        language = prefs.language,
                        themeOption = prefs.themeOption,
                        notificationsEnabled = prefs.notificationsEnabled,
                        soundEffectsEnabled = prefs.soundEffectsEnabled,
                        makerUiConfig = prefs.makerUiConfig,
                        apexGliderBestScore = prefs.apexGliderBestScore,
                        apexGliderGamesPlayed = prefs.apexGliderGamesPlayed,
                        readNoticeIds = prefs.readNoticeIds,
                        notices = state.notices.map { it.copy(isRead = it.id in prefs.readNoticeIds) },
                        orgConfigState = state.orgConfigState.copy(
                            settings = currentOrg.copy(appsScriptWebAppUrl = effectiveAppsScript)
                        )
                    )
                }
            }
        }

        viewModelScope.launch {
            offlineLyricDao.getAllOfflineLyrics().collect { offlineEntities ->
                val offlineIds = offlineEntities.map { it.id }.toSet()
                val offlineDomain = offlineEntities.map { it.toDomain() }
                _domainState.update { state ->
                    state.copy(
                        lyrics = state.lyrics.map { it.copy(isOfflineSaved = it.id in offlineIds) },
                        offlineLyricIds = offlineIds,
                        offlineSavedLyrics = offlineDomain
                    )
                }
            }
        }

        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                _domainState.update { it.copy(isOnline = online) }
            }
        }

        repository.observeOrgSettings()
            .onEach { result ->
                result.onSuccess { orgState ->
                    _domainState.update { state ->
                        state.copy(
                            orgConfigLoaded = true,
                            orgConfigState = orgState
                        )
                    }
                }.onFailure { err ->
                    _domainState.update {
                        it.copy(
                            orgConfigLoaded = true,
                            errorMessage = err.message
                        )
                    }
                }
            }
            .launchIn(viewModelScope)

        repository.observeOwnUser(currentUserId)
            .onEach { result ->
                result.onSuccess { own ->
                    _domainState.update { state ->
                        val preferredChannel = when {
                            own == null -> state.selectedChatChannel
                            state.ownUser == null -> if (own.wing == Wing.SHISHU) ChatChannel.SHISHU else ChatChannel.KISHOR
                            else -> state.selectedChatChannel
                        }
                        state.copy(
                            profileLoaded = true,
                            ownUser = own,
                            selectedChatChannel = preferredChannel
                        )
                    }
                }.onFailure { err ->
                    _domainState.update {
                        it.copy(
                            profileLoaded = true,
                            errorMessage = err.message
                        )
                    }
                }
            }
            .launchIn(viewModelScope)

        val sessionScopeFlow = _domainState
            .map { state ->
                val own = state.ownUser
                val effOfficial = state.activeUserIsOfficial
                ActiveSessionScope(
                    uid = state.currentUserId,
                    status = own?.status,
                    isOfficial = effOfficial,
                    wing = own?.wing,
                    isSecretariat = own?.isSecretariat == true,
                    isProgramPrepMember = (own?.isProgramPrepMember == true) || state.isDirector
                )
            }
            .distinctUntilChanged()

        // Always keep directory/roster observed appropriately (non-PII roster when unregistered/student, full users when active official)
        sessionScopeFlow
            .flatMapLatest { scope ->
                repository.observeDirectoryUsers(
                    uid = scope.uid,
                    isOfficial = scope.status == AccountStatus.ACTIVE && scope.isOfficial
                )
            }
            .onEach { result ->
                result.onSuccess { dirUsers ->
                    _domainState.update { state -> state.copy(users = dirUsers) }
                }.onFailure { err ->
                    _domainState.update { it.copy(errorMessage = err.message) }
                }
            }
            .launchIn(viewModelScope)

        // Active-member live collections (cancelled cleanly if user logs out or isn't ACTIVE)
        sessionScopeFlow
            .flatMapLatest { scope ->
                if (scope.status == AccountStatus.ACTIVE) repository.observeMedia()
                else flowOf(Result.success(emptyList()))
            }
            .onEach { result ->
                result.onSuccess { media -> _domainState.update { it.copy(mediaItems = media) } }
                    .onFailure { err -> _domainState.update { it.copy(errorMessage = err.message) } }
            }
            .launchIn(viewModelScope)

        sessionScopeFlow
            .flatMapLatest { scope ->
                if (scope.status == AccountStatus.ACTIVE) repository.observeLyrics()
                else flowOf(Result.success(emptyList()))
            }
            .onEach { result ->
                result.onSuccess { rawLyrics ->
                    _domainState.update { state ->
                        state.copy(lyrics = rawLyrics.map { it.copy(isOfflineSaved = it.id in state.offlineLyricIds) })
                    }
                }.onFailure { err ->
                    _domainState.update { it.copy(errorMessage = err.message) }
                }
            }
            .launchIn(viewModelScope)

        sessionScopeFlow
            .flatMapLatest { scope ->
                if (scope.status == AccountStatus.ACTIVE) repository.observeDramas()
                else flowOf(Result.success(emptyList()))
            }
            .onEach { result ->
                result.onSuccess { dramas -> _domainState.update { it.copy(dramas = dramas) } }
                    .onFailure { err -> _domainState.update { it.copy(errorMessage = err.message) } }
            }
            .launchIn(viewModelScope)

        sessionScopeFlow
            .flatMapLatest { scope ->
                if (scope.status == AccountStatus.ACTIVE) repository.observeNotices(scope.isOfficial)
                else flowOf(Result.success(emptyList()))
            }
            .onEach { result ->
                result.onSuccess { rawNotices ->
                    val isActiveSession = _domainState.value.activeUser?.status == AccountStatus.ACTIVE
                    val readIds = _domainState.value.readNoticeIds
                    val hydrated = rawNotices.map { it.copy(isRead = it.id in readIds) }
                    val newestIncoming = if (isActiveSession && initialNoticesSeeded) {
                        hydrated.firstOrNull { it.id !in knownNoticeIds && !it.isRead }
                    } else null
                    if (isActiveSession) {
                        knownNoticeIds.addAll(hydrated.map { it.id })
                        initialNoticesSeeded = true
                    }

                    _domainState.update { state ->
                        state.copy(
                            notices = hydrated,
                            latestNoticeBanner = newestIncoming ?: state.latestNoticeBanner
                        )
                    }
                    if (newestIncoming != null) {
                        playSound(AppSoundEffect.CHAT_POP)
                        if (_domainState.value.notificationsEnabled) {
                            val lang = _domainState.value.language
                            val t = if (lang == AppLanguage.BN) newestIncoming.titleBn else newestIncoming.titleEn
                            val b = if (lang == AppLanguage.BN) newestIncoming.bodyBn else newestIncoming.bodyEn
                            NoticeNotifier.showNoticeNotification(getApplication(), t, b)
                        }
                    }
                }.onFailure { err ->
                    _domainState.update { it.copy(errorMessage = err.message) }
                }
            }
            .launchIn(viewModelScope)

        sessionScopeFlow
            .flatMapLatest { scope ->
                if (scope.status == AccountStatus.ACTIVE) {
                    val channels = buildList {
                        if (scope.isOfficial) {
                            add(ChatChannel.SHISHU)
                            add(ChatChannel.KISHOR)
                        } else {
                            add(if (scope.wing == Wing.SHISHU) ChatChannel.SHISHU else ChatChannel.KISHOR)
                        }
                        if (scope.isSecretariat) add(ChatChannel.SECRETARIAT)
                        if (scope.isProgramPrepMember) add(ChatChannel.PROGRAM_PREP)
                    }
                    repository.observeChats(channels, scope.uid)
                } else {
                    flowOf(Result.success(emptyList()))
                }
            }
            .onEach { result ->
                result.onSuccess { msgs ->
                    val stateNow = _domainState.value
                    val isActiveSession = stateNow.activeUser?.status == AccountStatus.ACTIVE
                    val incomingFromOthers = if (isActiveSession && initialChatsSeeded) {
                        msgs.filter { msg ->
                            msg.id !in knownChatIds && msg.senderId != currentUserId
                        }
                    } else emptyList()

                    val unreadIncoming = incomingFromOthers.filter { msg ->
                        val ch = msg.effectiveChannel
                        val viewingProgramPrep = ch == ChatChannel.PROGRAM_PREP && stateNow.isProgramPrepChatOpen
                        val viewingChatTab = stateNow.activeTab == BottomTab.CHAT &&
                            stateNow.effectiveChatChannelFor(stateNow.activeUser) == ch
                        !viewingProgramPrep && !viewingChatTab
                    }
                    val playPop = incomingFromOthers.any { it.effectiveChannel == ChatChannel.PROGRAM_PREP } ||
                        unreadIncoming.isNotEmpty()
                    val newestBannerMsg = unreadIncoming.maxByOrNull { it.createdAtMillis }

                    if (isActiveSession) {
                        knownChatIds.addAll(msgs.map { it.id })
                        initialChatsSeeded = true
                    }

                    val existingMsgIds = msgs.map { it.id }.toSet()
                    _domainState.update { state ->
                        val prunedUnread = state.unreadChatIds.filter { it in existingMsgIds }.toSet()
                        state.copy(
                            chats = msgs,
                            unreadChatIds = prunedUnread + unreadIncoming.map { it.id },
                            latestMessageBanner = newestBannerMsg ?: state.latestMessageBanner
                        )
                    }

                    if (playPop) {
                        playSound(AppSoundEffect.CHAT_POP)
                    }
                    if (newestBannerMsg != null && stateNow.notificationsEnabled) {
                        val channelLabel = com.example.i18n.stringsFor(stateNow.language)
                            .chatChannelName(newestBannerMsg.effectiveChannel)
                        NoticeNotifier.showMessageNotification(
                            context = getApplication(),
                            senderName = newestBannerMsg.senderName,
                            channelTitle = channelLabel,
                            body = newestBannerMsg.text.ifBlank { "New attachment" }
                        )
                    }
                }.onFailure { err -> _domainState.update { it.copy(errorMessage = err.message) } }
            }
            .launchIn(viewModelScope)

        sessionScopeFlow
            .flatMapLatest { scope ->
                if (scope.status == AccountStatus.ACTIVE) repository.observeApplications(scope.uid, scope.isOfficial)
                else flowOf(Result.success(emptyList()))
            }
            .onEach { result ->
                result.onSuccess { apps -> _domainState.update { it.copy(applications = apps) } }
                    .onFailure { err -> _domainState.update { it.copy(errorMessage = err.message) } }
            }
            .launchIn(viewModelScope)

        sessionScopeFlow
            .flatMapLatest { scope ->
                if (scope.status == AccountStatus.ACTIVE) repository.observeComplaints(scope.uid, scope.isOfficial)
                else flowOf(Result.success(emptyList()))
            }
            .onEach { result ->
                result.onSuccess { cmps -> _domainState.update { it.copy(complaints = cmps) } }
                    .onFailure { err -> _domainState.update { it.copy(errorMessage = err.message) } }
            }
            .launchIn(viewModelScope)
    }

    fun dismissSplash() {
        _domainState.update { it.copy(showSplash = false) }
    }

    fun clearError() {
        _domainState.update { it.copy(errorMessage = null) }
    }

    fun clearStatusFeedback() {
        _domainState.update { it.copy(statusFeedbackMessage = null) }
    }

    fun toggleLanguage() {
        val next = if (_domainState.value.language == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
        _domainState.update { it.copy(language = next) }
        viewModelScope.launch { prefsStore.setLanguage(next) }
    }

    fun setLanguage(language: AppLanguage) {
        _domainState.update { it.copy(language = language) }
        viewModelScope.launch { prefsStore.setLanguage(language) }
    }

    fun setTheme(option: AppThemeOption) {
        _domainState.update { it.copy(themeOption = option) }
        viewModelScope.launch { prefsStore.setTheme(option) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        _domainState.update { it.copy(notificationsEnabled = enabled) }
        viewModelScope.launch { prefsStore.setNotificationsEnabled(enabled) }
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        val strings = com.example.i18n.stringsFor(_domainState.value.language)
        val confirmation = if (enabled) strings.soundEffectsTurnedOnToast else strings.soundEffectsTurnedOffToast
        _domainState.update {
            it.copy(
                soundEffectsEnabled = enabled,
                statusFeedbackMessage = confirmation
            )
        }
        viewModelScope.launch { prefsStore.setSoundEffectsEnabled(enabled) }
        if (enabled) {
            soundPlayer.play(AppSoundEffect.SUCCESS, true)
        }
    }

    fun selectTab(tab: BottomTab) {
        _domainState.update { state ->
            val currentChannel = state.effectiveChatChannelFor(state.activeUser)
            val remainingUnread = if (tab == BottomTab.CHAT) {
                val idsInChannel = state.chats
                    .filter { it.effectiveChannel == currentChannel }
                    .map { it.id }
                    .toSet()
                state.unreadChatIds - idsInChannel
            } else state.unreadChatIds
            val nextMsgBanner = if (tab == BottomTab.CHAT && state.latestMessageBanner?.effectiveChannel == currentChannel) {
                null
            } else state.latestMessageBanner
            state.copy(
                activeTab = tab,
                unreadChatIds = remainingUnread,
                latestMessageBanner = nextMsgBanner,
                isLyricsDirectoryOpen = false,
                openedLyricId = null,
                isDramasDirectoryOpen = false,
                openedDramaId = null
            )
        }
    }

    fun setSearchQuery(query: String) {
        _domainState.update { it.copy(searchQuery = query) }
    }

    fun setLyricSearchQuery(query: String) {
        _domainState.update { it.copy(lyricSearchQuery = query) }
    }

    fun setDramaSearchQuery(query: String) {
        _domainState.update { it.copy(dramaSearchQuery = query) }
    }

    fun selectCategory(category: ContentCategory) {
        _domainState.update {
            it.copy(
                selectedCategory = category,
                selectedSubCategory = if (category == ContentCategory.SONG) it.selectedSubCategory else SongSubCategory.ALL
            )
        }
    }

    fun selectSubCategory(sub: SongSubCategory) {
        _domainState.update { it.copy(selectedSubCategory = sub) }
    }

    fun openLyricsDirectory(open: Boolean) {
        _domainState.update {
            it.copy(
                isLyricsDirectoryOpen = open,
                openedLyricId = null,
                isDramasDirectoryOpen = false,
                openedDramaId = null
            )
        }
    }

    fun openLyricDetail(lyricId: String?) {
        _domainState.update { it.copy(openedLyricId = lyricId) }
    }

    fun openDramasDirectory(open: Boolean) {
        _domainState.update {
            it.copy(
                isDramasDirectoryOpen = open,
                openedDramaId = null,
                isLyricsDirectoryOpen = false,
                openedLyricId = null
            )
        }
    }

    fun openDramaDetail(dramaId: String?) {
        _domainState.update { it.copy(openedDramaId = dramaId) }
    }

    fun openProgramPrepChat(open: Boolean) {
        _domainState.update { state ->
            val nextUnread = if (open) {
                val prepIds = state.chats
                    .filter { it.effectiveChannel == ChatChannel.PROGRAM_PREP }
                    .map { it.id }
                    .toSet()
                state.unreadChatIds - prepIds
            } else state.unreadChatIds
            val nextBanner = if (open && state.latestMessageBanner?.effectiveChannel == ChatChannel.PROGRAM_PREP) {
                null
            } else state.latestMessageBanner
            state.copy(
                isProgramPrepChatOpen = open,
                unreadChatIds = nextUnread,
                latestMessageBanner = nextBanner
            )
        }
    }

    fun openProgramPrepManager(open: Boolean) {
        _domainState.update { it.copy(isProgramPrepManagerOpen = open) }
    }

    fun openOfficialInbox(open: Boolean) {
        _domainState.update { it.copy(isOfficialInboxOpen = open) }
    }

    fun openDirectorPanel(open: Boolean) {
        _domainState.update { it.copy(isDirectorPanelOpen = open) }
    }

    fun openSecretariatManager(open: Boolean) {
        _domainState.update { it.copy(isSecretariatManagerOpen = open) }
    }

    fun openPopupManager(open: Boolean) {
        _domainState.update { it.copy(isPopupManagerOpen = open) }
    }

    fun openFullscreenVideo(media: MediaContent?) {
        _domainState.update { it.copy(fullscreenMedia = media) }
    }

    fun openApexGlider(open: Boolean) {
        if (open) {
            val status = uiState.value.activeUser?.status ?: return
            if (status != AccountStatus.ACTIVE && status != AccountStatus.SUSPENDED) return
        }
        _domainState.update { it.copy(isApexGliderOpen = open) }
    }

    fun recordApexGliderScore(score: Int) {
        val state = uiState.value
        if (!state.canPlayApexGlider) return
        val cleanScore = score.coerceAtLeast(0)
        val isNewBest = cleanScore > state.apexGliderBestScore
        _domainState.update { cur ->
            cur.copy(
                apexGliderBestScore = maxOf(cur.apexGliderBestScore, cleanScore),
                apexGliderGamesPlayed = cur.apexGliderGamesPlayed + 1
            )
        }
        viewModelScope.launch {
            prefsStore.recordApexGliderRun(cleanScore)
        }
        if (isNewBest) {
            playSound(AppSoundEffect.SUCCESS)
        }
    }

    fun openAppMakerStudio(open: Boolean) {
        if (open && !uiState.value.isAppMaker) return
        _domainState.update { it.copy(isAppMakerStudioOpen = open) }
    }

    fun updateMakerUiConfig(config: MakerUiConfig) {
        if (!uiState.value.isAppMaker) return
        val clamped = config.copy(fontScale = config.fontScale.coerceIn(0.85f, 1.20f))
        _domainState.update { it.copy(makerUiConfig = clamped) }
        viewModelScope.launch { prefsStore.setMakerUiConfig(clamped) }
        playSound(AppSoundEffect.SUCCESS)
    }

    fun resetMakerUiConfig() {
        if (!uiState.value.isAppMaker) return
        val strings = com.example.i18n.stringsFor(_domainState.value.language)
        _domainState.update {
            it.copy(
                makerUiConfig = MakerUiConfig(),
                statusFeedbackMessage = strings.makerResetConfirm
            )
        }
        viewModelScope.launch { prefsStore.resetMakerUiConfig() }
        playSound(AppSoundEffect.SUCCESS)
    }

    fun triggerSoundEffectPreview(effect: AppSoundEffect) {
        soundPlayer.play(effect, _domainState.value.soundEffectsEnabled)
    }

    fun triggerLocalTestNotification() {
        if (!uiState.value.isAppMaker) return
        val state = _domainState.value
        val strings = com.example.i18n.stringsFor(state.language)
        playSound(AppSoundEffect.CHAT_POP)
        NoticeNotifier.showMessageNotification(
            context = getApplication(),
            senderName = strings.appMakerBadge,
            channelTitle = strings.programPrepChatTitle,
            body = if (state.language == AppLanguage.BN) {
                "লোকাল নোটিফিকেশন ও অ্যালার্ট সিস্টেম সঠিকভাবে কাজ করছে ✓"
            } else {
                "Local message & notice alert pipeline is active ✓"
            }
        )
        _domainState.update {
            it.copy(
                statusFeedbackMessage = if (state.language == AppLanguage.BN) {
                    "টেস্ট নোটিফিকেশন পাঠানো হয়েছে ✓"
                } else {
                    "Preview notification triggered ✓"
                }
            )
        }
    }

    fun dismissPopup() {
        _domainState.update { it.copy(isPopupDismissedByUser = true) }
    }

    fun retryConnection() {
        val online = networkMonitor.refresh()
        _domainState.update { it.copy(isOnline = online) }
        if (online && uiState.value.orgSettings.appsScriptWebAppUrl.isNotBlank()) {
            syncWithGoogleSheet()
        }
    }

    fun dismissNoticeBanner() {
        _domainState.update { it.copy(latestNoticeBanner = null) }
    }

    fun dismissMessageBanner() {
        _domainState.update { it.copy(latestMessageBanner = null) }
    }

    fun openMessageFromBanner(message: ChatMessage) {
        val channel = message.effectiveChannel
        if (channel == ChatChannel.PROGRAM_PREP && uiState.value.canAccessProgramPrep) {
            openProgramPrepChat(true)
        } else {
            _domainState.update { state ->
                val idsInChannel = state.chats
                    .filter { it.effectiveChannel == channel }
                    .map { it.id }
                    .toSet()
                state.copy(
                    activeTab = BottomTab.CHAT,
                    selectedChatChannel = channel,
                    unreadChatIds = state.unreadChatIds - idsInChannel,
                    latestMessageBanner = null
                )
            }
        }
    }

    fun clearSyncFeedback() {
        _domainState.update { it.copy(syncFeedbackMessage = null) }
    }

    fun selectChatChannel(channel: ChatChannel) {
        val active = uiState.value.activeUser
        if (active == null || channel in uiState.value.visibleChatChannelsFor(active)) {
            _domainState.update { state ->
                val idsInChannel = state.chats
                    .filter { it.effectiveChannel == channel }
                    .map { it.id }
                    .toSet()
                val nextBanner = if (state.latestMessageBanner?.effectiveChannel == channel) {
                    null
                } else state.latestMessageBanner
                state.copy(
                    selectedChatChannel = channel,
                    unreadChatIds = state.unreadChatIds - idsInChannel,
                    latestMessageBanner = nextBanner
                )
            }
        }
    }

    // ---- Registration & Initial Setup ----

    fun registerUser(
        fullName: String,
        fatherName: String = "",
        motherName: String = "",
        mobile: String,
        bloodGroup: String = "",
        address: String = "",
        presentAddress: StructuredAddress = StructuredAddress(),
        permanentAddress: StructuredAddress = StructuredAddress(),
        gmail: String,
        facebookLink: String = "",
        dateOfBirth: String = "",
        educationalInstitution: String = "",
        photoUri: String?,
        wing: Wing,
        requestedRole: UserRole = UserRole.STUDENT,
        requestedCustomPost: CustomOfficialPost? = null,
        requestedRoles: List<UserRole> = emptyList(),
        requestedCustomPosts: List<CustomOfficialPost> = emptyList()
    ): UserAccount? {
        val state = _domainState.value
        val isFixedDirector = state.isCurrentUserFixedDirector
        val combinedBuiltInInput = buildList {
            if (isFixedDirector) {
                add(UserRole.DIRECTOR)
            }
            if (requestedRole != UserRole.CUSTOM_OFFICIAL && requestedRole != UserRole.STUDENT) {
                add(requestedRole)
            }
            addAll(requestedRoles.filter { it != UserRole.CUSTOM_OFFICIAL && it != UserRole.STUDENT })
        }.distinct().sortedBy { it.hierarchyRank }

        val combinedCustomPosts = buildList {
            if (requestedCustomPost != null) add(requestedCustomPost)
            addAll(requestedCustomPosts)
        }.distinctBy { it.id }

        if (UserRole.DIRECTOR in combinedBuiltInInput && !isFixedDirector) {
            playSound(AppSoundEffect.ERROR)
            _domainState.update {
                it.copy(
                    errorMessage = if (it.language == AppLanguage.BN) {
                        "পরিচালক পদটি স্থায়ীভাবে নির্ধারিত — শুধুমাত্র নির্ধারিত পরিচালক অ্যাকাউন্ট এই পদে থাকতে পারবেন।"
                    } else {
                        "Director role is permanently assigned to the fixed Director email."
                    }
                )
            }
            return null
        }

        val highestRequestedRole = listOfNotNull(
            combinedBuiltInInput.firstOrNull(),
            if (combinedCustomPosts.isNotEmpty()) UserRole.CUSTOM_OFFICIAL else null
        ).minByOrNull { it.hierarchyRank } ?: UserRole.STUDENT

        val extraRequestedBuiltIn = combinedBuiltInInput.filter { it != highestRequestedRole }
        val primaryRequestedCustom = combinedCustomPosts.firstOrNull()

        val allRequestedSlotsUnoccupied =
            combinedBuiltInInput.filter { it != UserRole.DIRECTOR }.none { it in state.occupiedActiveRoles } &&
                combinedCustomPosts.none { it.id in state.occupiedCustomPostIds }

        val isDirectorOnboarding = isFixedDirector
        val isInitialOfficialDirect = highestRequestedRole.isOfficial &&
            highestRequestedRole != UserRole.DIRECTOR &&
            !state.orgSettings.initialSetupComplete &&
            allRequestedSlotsUnoccupied

        val status = when {
            isDirectorOnboarding -> AccountStatus.ACTIVE
            isInitialOfficialDirect -> AccountStatus.ACTIVE
            highestRequestedRole.isOfficial -> AccountStatus.PENDING_APPROVAL
            else -> AccountStatus.ACTIVE
        }
        val assignedRole = if (status == AccountStatus.ACTIVE) highestRequestedRole else UserRole.STUDENT
        val activeExtras = if (status == AccountStatus.ACTIVE) extraRequestedBuiltIn else emptyList()
        val activeCustomList = if (status == AccountStatus.ACTIVE) combinedCustomPosts else emptyList()
        val activePrimaryCustom = activeCustomList.firstOrNull()

        val generatedMemberId = generateNextMemberId(
            existingIds = state.users.map { it.memberId },
            wing = wing,
            isOfficial = assignedRole.isOfficial || highestRequestedRole.isOfficial
        )

        val resolvedSummaryAddress = presentAddress.formatted().ifBlank { address.trim() }
        val resolvedGmail = state.authenticatedEmail.trim().ifBlank { gmail.trim() }
        val newUser = UserAccount(
            id = currentUserId,
            fullName = fullName.trim(),
            fatherName = fatherName.trim(),
            motherName = motherName.trim(),
            mobile = mobile.trim(),
            bloodGroup = bloodGroup.trim(),
            memberId = generatedMemberId,
            address = resolvedSummaryAddress,
            presentAddress = presentAddress,
            permanentAddress = permanentAddress,
            gmail = resolvedGmail,
            facebookLink = facebookLink.trim(),
            dateOfBirth = dateOfBirth.trim(),
            educationalInstitution = educationalInstitution.trim(),
            photoUri = photoUri,
            wing = wing,
            role = assignedRole,
            requestedRole = highestRequestedRole,
            additionalRoles = activeExtras,
            additionalCustomPosts = activeCustomList,
            customPostId = activePrimaryCustom?.id,
            customPostTitleBn = activePrimaryCustom?.titleBn.orEmpty(),
            customPostTitleEn = activePrimaryCustom?.titleEn.orEmpty(),
            requestedCustomPostId = primaryRequestedCustom?.id,
            requestedCustomPostTitleBn = primaryRequestedCustom?.titleBn.orEmpty(),
            requestedCustomPostTitleEn = primaryRequestedCustom?.titleEn.orEmpty(),
            requestedAdditionalRoles = extraRequestedBuiltIn,
            requestedAdditionalCustomPosts = combinedCustomPosts,
            status = status,
            isSecretariat = isDirectorOnboarding,
            isProgramPrepMember = false
        )

        viewModelScope.launch {
            _domainState.update { it.copy(isMutating = true, errorMessage = null) }
            val result = repository.registerUser(
                user = newUser,
                isDirectorOnboarding = isDirectorOnboarding,
                orgConfigState = state.orgConfigState
            )
            _domainState.update { it.copy(isMutating = false) }
            result.onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("upsertUser", newUser)
                if (isDirectorOnboarding) {
                    publishAutoNotice(
                        titleBn = "পরিচালক দায়িত্ব গ্রহণ",
                        titleEn = "Director Account Activated",
                        bodyBn = "${newUser.fullName} উদ্ভাবন সাহিত্য সাংস্কৃতিক সংসদ-এর পরিচালক হিসেবে দায়িত্ব গ্রহণ করেছেন।",
                        bodyEn = "${newUser.fullName} has activated the Director account of Udvabon."
                    )
                }
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
        return newUser
    }

    fun setInitialSetupComplete(complete: Boolean) {
        if (!uiState.value.isDirector) return
        val updated = uiState.value.orgSettings.copy(initialSetupComplete = complete)
        persistOrgSettings(updated)
    }

    // ---- Director Controls & Official Inbox ----

    fun respondToOfficialRegistration(userId: String, approveYes: Boolean) {
        if (!uiState.value.isDirector) return
        val user = uiState.value.users.firstOrNull { it.id == userId } ?: return

        val reqBuiltIns = user.requestedBuiltInRoles().filter { it != UserRole.STUDENT }
        val reqCustoms = user.requestedCustomPosts()
        val topRole = listOfNotNull(
            reqBuiltIns.firstOrNull(),
            if (reqCustoms.isNotEmpty()) UserRole.CUSTOM_OFFICIAL else null
        ).minByOrNull { it.hierarchyRank } ?: user.requestedRole
        val extraRoles = reqBuiltIns.filter { it != topRole }
        val firstCustom = reqCustoms.firstOrNull()

        val updated = if (approveYes) {
            val ensuredId = if (user.memberId.isBlank() || !user.memberId.startsWith("UD-a", ignoreCase = true)) {
                generateNextMemberId(uiState.value.users.map { it.memberId }, user.wing, isOfficial = true)
            } else user.memberId
            user.copy(
                memberId = ensuredId,
                role = topRole,
                additionalRoles = extraRoles,
                additionalCustomPosts = reqCustoms,
                customPostId = firstCustom?.id,
                customPostTitleBn = firstCustom?.titleBn.orEmpty(),
                customPostTitleEn = firstCustom?.titleEn.orEmpty(),
                status = AccountStatus.ACTIVE
            )
        } else {
            user.copy(
                role = UserRole.STUDENT,
                additionalRoles = emptyList(),
                additionalCustomPosts = emptyList(),
                customPostId = null,
                customPostTitleBn = "",
                customPostTitleEn = "",
                status = AccountStatus.REJECTED
            )
        }
        val cleared = if (firstCustom == null || !approveYes) setOf("customPostId") else emptySet()

        viewModelScope.launch {
            repository.updateUserWithRoster(updated, cleared).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("upsertUser", updated)
                if (approveYes) {
                    val customTitleBn = updated.displayPostTitle(AppLanguage.BN)
                    val customTitleEn = updated.displayPostTitle(AppLanguage.EN)
                    publishAutoNotice(
                        titleBn = "নতুন দায়িত্বশীল অনুমোদিত",
                        titleEn = "New Official Post Approved",
                        bodyBn = if (customTitleBn.isNotBlank()) {
                            "${updated.fullName} ($customTitleBn) এর দায়িত্বশীল পদের আবেদন পরিচালক কর্তৃক অনুমোদিত হয়েছে।"
                        } else {
                            "${updated.fullName} এর দায়িত্বশীল পদের আবেদন পরিচালক কর্তৃক অনুমোদিত হয়েছে।"
                        },
                        bodyEn = if (customTitleEn.isNotBlank()) {
                            "${updated.fullName}'s request for $customTitleEn has been approved by the Director."
                        } else {
                            "${updated.fullName}'s official post request has been approved by the Director."
                        }
                    )
                }
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun suspendUser(userId: String, days: Int, reason: String) {
        val actor = uiState.value.activeUser ?: return
        if (!uiState.value.isDirector || userId == actor.id) return
        val target = uiState.value.users.firstOrNull { it.id == userId } ?: return
        val until = System.currentTimeMillis() + days.coerceAtLeast(1) * 86_400_000L
        val updated = target.copy(
            status = AccountStatus.SUSPENDED,
            suspendedUntilMillis = until,
            suspensionReason = reason.ifBlank { null }
        )
        val cleared = if (updated.suspensionReason == null) setOf("suspensionReason") else emptySet()
        viewModelScope.launch {
            repository.updateUserWithRoster(updated, cleared).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("upsertUser", updated)
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun unsuspendUser(userId: String) {
        if (!uiState.value.isDirector) return
        val target = uiState.value.users.firstOrNull { it.id == userId } ?: return
        val updated = target.copy(
            status = AccountStatus.ACTIVE,
            suspendedUntilMillis = null,
            suspensionReason = null
        )
        viewModelScope.launch {
            repository.updateUserWithRoster(
                updated,
                setOf("suspendedUntilMillis", "suspensionReason")
            ).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("upsertUser", updated)
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun deleteUser(userId: String) {
        val actor = uiState.value.activeUser ?: return
        if (!uiState.value.isDirector || userId == actor.id) return
        viewModelScope.launch {
            repository.deleteUserAccount(userId).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("deleteUser", mapOf("id" to userId))
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun changeUserRole(userId: String, newRole: UserRole, customPost: CustomOfficialPost? = null) {
        val builtIns = if (customPost == null && newRole != UserRole.CUSTOM_OFFICIAL && newRole != UserRole.STUDENT) {
            listOf(newRole)
        } else emptyList()
        val customs = listOfNotNull(customPost)
        updateUserPosts(userId = userId, builtInRoles = builtIns, customPosts = customs)
    }

    fun updateUserPosts(
        userId: String,
        builtInRoles: List<UserRole>,
        customPosts: List<CustomOfficialPost>
    ) {
        val actor = uiState.value.activeUser ?: return
        if (!uiState.value.isDirector) return
        val target = uiState.value.users.firstOrNull { it.id == userId } ?: return
        val isSelfDirector = userId == actor.id

        val cleanBuiltIn = buildList {
            if (isSelfDirector) add(UserRole.DIRECTOR)
            addAll(
                builtInRoles.filter {
                    it != UserRole.STUDENT &&
                        it != UserRole.CUSTOM_OFFICIAL &&
                        (isSelfDirector || it != UserRole.DIRECTOR)
                }
            )
        }.distinct().sortedBy { it.hierarchyRank }

        val cleanCustom = customPosts.distinctBy { it.id }

        val primaryRole = listOfNotNull(
            cleanBuiltIn.firstOrNull(),
            if (cleanCustom.isNotEmpty()) UserRole.CUSTOM_OFFICIAL else null
        ).minByOrNull { it.hierarchyRank } ?: UserRole.STUDENT

        val extraBuiltIn = cleanBuiltIn.filter { it != primaryRole }
        val primaryCustom = cleanCustom.firstOrNull()

        val updatedMemberId = if (target.memberId.isBlank()) {
            generateNextMemberId(
                uiState.value.users.map { it.memberId },
                target.wing,
                isOfficial = primaryRole.isOfficial
            )
        } else target.memberId

        val updated = target.copy(
            memberId = updatedMemberId,
            role = primaryRole,
            requestedRole = primaryRole,
            additionalRoles = extraBuiltIn,
            requestedAdditionalRoles = extraBuiltIn,
            additionalCustomPosts = cleanCustom,
            requestedAdditionalCustomPosts = cleanCustom,
            customPostId = primaryCustom?.id,
            customPostTitleBn = primaryCustom?.titleBn.orEmpty(),
            customPostTitleEn = primaryCustom?.titleEn.orEmpty(),
            requestedCustomPostId = primaryCustom?.id,
            requestedCustomPostTitleBn = primaryCustom?.titleBn.orEmpty(),
            requestedCustomPostTitleEn = primaryCustom?.titleEn.orEmpty(),
            status = AccountStatus.ACTIVE
        )
        val cleared = if (primaryCustom == null) setOf("customPostId", "requestedCustomPostId") else emptySet()

        viewModelScope.launch {
            repository.updateUserWithRoster(updated, cleared).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("upsertUser", updated)
                val allPostLabelsBn = updated.displayPostTitle(AppLanguage.BN)
                val allPostLabelsEn = updated.displayPostTitle(AppLanguage.EN)
                publishAutoNotice(
                    titleBn = "পদবি পরিবর্তন বিজ্ঞপ্তি",
                    titleEn = "Official Post Updated",
                    bodyBn = if (allPostLabelsBn.isNotBlank()) {
                        "${updated.fullName}-কে '$allPostLabelsBn' পদে দায়িত্ব অর্পণ করা হয়েছে।"
                    } else {
                        "${updated.fullName}-এর পদবি হালনাগাদ করে নতুন দায়িত্ব অর্পণ করা হয়েছে।"
                    },
                    bodyEn = if (allPostLabelsEn.isNotBlank()) {
                        "${updated.fullName} has been assigned official post(s): $allPostLabelsEn."
                    } else {
                        "${updated.fullName}'s organizational post(s) updated by the Director."
                    }
                )
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun updateOwnProfile(
        fullName: String,
        fatherName: String,
        motherName: String,
        mobile: String,
        bloodGroup: String,
        presentAddress: StructuredAddress,
        permanentAddress: StructuredAddress,
        facebookLink: String,
        dateOfBirth: String,
        educationalInstitution: String,
        photoUri: String?,
        wing: Wing
    ) {
        val actor = uiState.value.activeUser ?: return
        val resolvedSummary = presentAddress.formatted().ifBlank { actor.address }
        val updated = actor.copy(
            fullName = fullName.trim().ifBlank { actor.fullName },
            fatherName = fatherName.trim(),
            motherName = motherName.trim(),
            mobile = mobile.trim().ifBlank { actor.mobile },
            bloodGroup = bloodGroup.trim(),
            address = resolvedSummary,
            presentAddress = presentAddress,
            permanentAddress = permanentAddress,
            facebookLink = facebookLink.trim(),
            dateOfBirth = dateOfBirth.trim(),
            educationalInstitution = educationalInstitution.trim(),
            photoUri = photoUri?.takeIf { it.isNotBlank() },
            wing = wing
        )
        val cleared = if (updated.photoUri == null) setOf("photoUri") else emptySet()
        viewModelScope.launch {
            repository.updateUserWithRoster(updated, cleared).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("upsertUser", updated)
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun updateUserMemberId(userId: String, newMemberId: String) {
        if (!uiState.value.isDirector) return
        val target = uiState.value.users.firstOrNull { it.id == userId } ?: return
        val cleanId = newMemberId.trim()
        if (cleanId.isBlank()) {
            playSound(AppSoundEffect.ERROR)
            return
        }
        val updated = target.copy(memberId = cleanId)
        viewModelScope.launch {
            repository.updateUserWithRoster(updated).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("upsertUser", updated)
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun setSecretariatMember(userId: String, isMember: Boolean) {
        val actor = uiState.value.activeUser ?: return
        if (!uiState.value.canManageSecretariat) return
        val target = uiState.value.users.firstOrNull { it.id == userId } ?: return
        if (userId == actor.id && !isMember && _domainState.value.selectedChatChannel == ChatChannel.SECRETARIAT) {
            _domainState.update {
                it.copy(selectedChatChannel = if (actor.wing == Wing.SHISHU) ChatChannel.SHISHU else ChatChannel.KISHOR)
            }
        }
        viewModelScope.launch {
            repository.updateSecretariatMember(userId, isMember).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("upsertUser", target.copy(isSecretariat = isMember))
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun setProgramPrepMember(userId: String, isMember: Boolean) {
        if (!uiState.value.isDirector) return
        val target = uiState.value.users.firstOrNull { it.id == userId } ?: return
        viewModelScope.launch {
            repository.updateProgramPrepMember(userId, isMember).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("upsertUser", target.copy(isProgramPrepMember = isMember))
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun setGameAccessRevoked(userId: String, revoked: Boolean, reason: String = "") {
        val actor = uiState.value.activeUser ?: return
        if (!uiState.value.isDirector || userId == actor.id) return
        val target = uiState.value.users.firstOrNull { it.id == userId } ?: return
        val cleanReason = reason.trim().takeIf { revoked && it.isNotBlank() }
        val strings = com.example.i18n.stringsFor(_domainState.value.language)
        viewModelScope.launch {
            repository.updateUserGameAccess(userId, revoked, cleanReason).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                _domainState.update {
                    it.copy(
                        statusFeedbackMessage = if (revoked) {
                            strings.gameAccessRevokedToast
                        } else {
                            strings.gameAccessRestoredToast
                        }
                    )
                }
                pushSecondarySheetMutation(
                    "upsertUser",
                    target.copy(
                        gameAccessRevoked = revoked,
                        gameRevocationReason = cleanReason
                    )
                )
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun upsertCustomOfficialPost(
        existingId: String?,
        titleBn: String,
        titleEn: String,
        defaultWing: Wing = Wing.KISHOR
    ) {
        val actor = uiState.value.activeUser ?: return
        if (!uiState.value.isDirector) return
        val cleanBn = titleBn.trim()
        val cleanEn = titleEn.trim()
        if (cleanBn.isBlank() && cleanEn.isBlank()) return

        val isNew = existingId == null
        val post = CustomOfficialPost(
            id = existingId ?: "post_${UUID.randomUUID().toString().take(8)}",
            titleBn = cleanBn.ifBlank { cleanEn },
            titleEn = cleanEn.ifBlank { cleanBn },
            defaultWing = defaultWing
        )
        val currentPosts = uiState.value.orgSettings.customOfficialPosts
        val nextPosts = if (existingId != null && currentPosts.any { it.id == existingId }) {
            currentPosts.map { if (it.id == existingId) post else it }
        } else {
            currentPosts + post
        }
        val updatedOrg = uiState.value.orgSettings.copy(customOfficialPosts = nextPosts)
        val changedUsers = uiState.value.users.mapNotNull { user ->
            var updated = user
            if (user.customPostId == post.id) {
                updated = updated.copy(customPostTitleBn = post.titleBn, customPostTitleEn = post.titleEn)
            }
            if (user.requestedCustomPostId == post.id) {
                updated = updated.copy(
                    requestedCustomPostTitleBn = post.titleBn,
                    requestedCustomPostTitleEn = post.titleEn
                )
            }
            if (user.additionalCustomPosts.any { it.id == post.id }) {
                updated = updated.copy(
                    additionalCustomPosts = updated.additionalCustomPosts.map { if (it.id == post.id) post else it }
                )
            }
            if (user.requestedAdditionalCustomPosts.any { it.id == post.id }) {
                updated = updated.copy(
                    requestedAdditionalCustomPosts = updated.requestedAdditionalCustomPosts.map { if (it.id == post.id) post else it }
                )
            }
            if (updated != user) updated else null
        }

        viewModelScope.launch {
            repository.saveOrgSettings(updatedOrg, changedUsers).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("upsertOfficialPost", post)
                changedUsers.forEach { pushSecondarySheetMutation("upsertUser", it) }
                pushSecondarySheetMutation("updateSettings", updatedOrg)
                if (isNew) {
                    publishAutoNotice(
                        titleBn = "নতুন দায়িত্বশীল পদ যুক্ত হয়েছে",
                        titleEn = "New Official Post Added",
                        bodyBn = "পরিচালক ${actor.fullName} সংগঠনে '${post.titleBn}' নামে একটি নতুন দায়িত্বশীল পদ যুক্ত করেছেন।",
                        bodyEn = "Director ${actor.fullName} added a new designated official post: ${post.titleEn}."
                    )
                }
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun deleteCustomOfficialPost(postId: String) {
        if (!uiState.value.isDirector) return
        val updatedOrg = uiState.value.orgSettings.copy(
            customOfficialPosts = uiState.value.orgSettings.customOfficialPosts.filterNot { it.id == postId }
        )
        val changedUsers = uiState.value.users.mapNotNull { user ->
            var updated = user
            val remainingActiveCustom = updated.activeCustomPosts().filterNot { it.id == postId }
            val remainingBuiltIn = updated.activeBuiltInRoles().filter { it != UserRole.STUDENT }
            if (updated.customPostId == postId || updated.additionalCustomPosts.any { it.id == postId }) {
                val nextPrimary = listOfNotNull(
                    remainingBuiltIn.firstOrNull(),
                    if (remainingActiveCustom.isNotEmpty()) UserRole.CUSTOM_OFFICIAL else null
                ).minByOrNull { it.hierarchyRank } ?: UserRole.STUDENT
                val nextExtras = remainingBuiltIn.filter { it != nextPrimary }
                val nextPrimaryCustom = remainingActiveCustom.firstOrNull()
                updated = updated.copy(
                    role = nextPrimary,
                    additionalRoles = nextExtras,
                    additionalCustomPosts = remainingActiveCustom,
                    customPostId = nextPrimaryCustom?.id,
                    customPostTitleBn = nextPrimaryCustom?.titleBn.orEmpty(),
                    customPostTitleEn = nextPrimaryCustom?.titleEn.orEmpty()
                )
            }
            val remainingReqCustom = updated.requestedCustomPosts().filterNot { it.id == postId }
            val remainingReqBuiltIn = updated.requestedBuiltInRoles().filter { it != UserRole.STUDENT }
            if (updated.requestedCustomPostId == postId || updated.requestedAdditionalCustomPosts.any { it.id == postId }) {
                val nextReqPrimary = listOfNotNull(
                    remainingReqBuiltIn.firstOrNull(),
                    if (remainingReqCustom.isNotEmpty()) UserRole.CUSTOM_OFFICIAL else null
                ).minByOrNull { it.hierarchyRank } ?: UserRole.STUDENT
                val nextReqExtras = remainingReqBuiltIn.filter { it != nextReqPrimary }
                val nextReqCustom = remainingReqCustom.firstOrNull()
                updated = updated.copy(
                    requestedRole = nextReqPrimary,
                    requestedAdditionalRoles = nextReqExtras,
                    requestedAdditionalCustomPosts = remainingReqCustom,
                    requestedCustomPostId = nextReqCustom?.id,
                    requestedCustomPostTitleBn = nextReqCustom?.titleBn.orEmpty(),
                    requestedCustomPostTitleEn = nextReqCustom?.titleEn.orEmpty()
                )
            }
            if (updated != user) updated else null
        }

        viewModelScope.launch {
            repository.saveOrgSettings(updatedOrg, changedUsers).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("deleteOfficialPost", mapOf("id" to postId))
                changedUsers.forEach { pushSecondarySheetMutation("upsertUser", it) }
                pushSecondarySheetMutation("updateSettings", updatedOrg)
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun updateOrgLogo(logoUrl: String) {
        val actor = uiState.value.activeUser ?: return
        if (!uiState.value.isDirector) return
        val clean = logoUrl.trim()
        val updated = uiState.value.orgSettings.copy(logoUrl = clean)
        persistOrgSettings(updated) {
            publishAutoNotice(
                titleBn = "Udvabon লোগো পরিবর্তন করা হয়েছে",
                titleEn = "Udvabon Logo Updated",
                bodyBn = "পরিচালক ${actor.fullName} হোম স্ক্রিনের লোগো হালনাগাদ করেছেন।",
                bodyEn = "Director ${actor.fullName} has updated the Udvabon Home logo."
            )
        }
    }

    fun updateOrgCoverPhoto(coverUrl: String) {
        val actor = uiState.value.activeUser ?: return
        if (!uiState.value.isDirector) return
        val clean = coverUrl.trim()
        val updated = uiState.value.orgSettings.copy(coverPhotoUrl = clean)
        persistOrgSettings(updated) {
            publishAutoNotice(
                titleBn = "হোম কভার ছবি পরিবর্তন করা হয়েছে",
                titleEn = "Home Cover Photo Updated",
                bodyBn = "পরিচালক ${actor.fullName} হোম স্ক্রিনের কভার/ব্যানার ছবি হালনাগাদ করেছেন।",
                bodyEn = "Director ${actor.fullName} has updated the Home cover banner photo."
            )
        }
    }

    fun updateAboutBannerImage(bannerUrl: String) {
        if (!uiState.value.isDirector) return
        val updated = uiState.value.orgSettings.copy(aboutBannerImageUrl = bannerUrl.trim())
        persistOrgSettings(updated)
    }

    fun updateAboutContent(aboutContent: AboutContent) {
        if (!uiState.value.isDirector) return
        val updated = uiState.value.orgSettings.copy(
            foundedYear = aboutContent.foundedYear.trim().ifBlank { uiState.value.orgSettings.foundedYear },
            aboutContent = aboutContent
        )
        persistOrgSettings(updated) {
            pushSecondarySheetMutation("updateAbout", aboutContent)
        }
    }

    fun updatePrimaryChannelLink(
        isYoutube: Boolean,
        titleBn: String,
        titleEn: String,
        url: String
    ) {
        if (!uiState.value.isDirector) return
        val cleanUrl = url.trim()
        if (cleanUrl.isBlank()) return
        val current = uiState.value.orgSettings
        val updated = if (isYoutube) {
            current.copy(
                youtubeTitleBn = titleBn.trim().ifBlank { current.youtubeTitleBn },
                youtubeTitleEn = titleEn.trim().ifBlank { titleBn.trim().ifBlank { current.youtubeTitleEn } },
                youtubeChannelUrl = cleanUrl
            )
        } else {
            current.copy(
                facebookTitleBn = titleBn.trim().ifBlank { current.facebookTitleBn },
                facebookTitleEn = titleEn.trim().ifBlank { titleBn.trim().ifBlank { current.facebookTitleEn } },
                facebookPageUrl = cleanUrl
            )
        }
        persistOrgSettings(updated)
    }

    fun upsertCustomLink(
        existingId: String?,
        titleBn: String,
        titleEn: String,
        url: String
    ) {
        if (!uiState.value.isDirector) return
        val cleanUrl = url.trim()
        val cleanTitleBn = titleBn.trim()
        if (cleanUrl.isBlank() || (cleanTitleBn.isBlank() && titleEn.isBlank())) return

        val link = CustomLinkItem(
            id = existingId ?: "lnk_${UUID.randomUUID().toString().take(8)}",
            titleBn = cleanTitleBn.ifBlank { titleEn.trim() },
            titleEn = titleEn.trim().ifBlank { cleanTitleBn },
            url = cleanUrl
        )
        val currentLinks = uiState.value.orgSettings.customLinks
        val nextLinks = if (existingId != null && currentLinks.any { it.id == existingId }) {
            currentLinks.map { if (it.id == existingId) link else it }
        } else {
            currentLinks + link
        }
        val updated = uiState.value.orgSettings.copy(customLinks = nextLinks)
        persistOrgSettings(updated) {
            pushSecondarySheetMutation("upsertLink", link)
        }
    }

    fun updateHomeLocation(locationBn: String, locationEn: String) {
        if (!uiState.value.isDirector) return
        val updated = uiState.value.orgSettings.copy(
            locationBn = locationBn.trim(),
            locationEn = locationEn.trim()
        )
        persistOrgSettings(updated)
    }

    fun updateTopicsSettings(
        topicOverrides: Map<String, String>,
        customTopics: List<CustomTopicItem>
    ) {
        if (!uiState.value.isDirector) return
        val updated = uiState.value.orgSettings.copy(
            topicOverrides = topicOverrides.filterValues { it.isNotBlank() },
            customTopics = customTopics
        )
        persistOrgSettings(updated)
    }

    fun upsertSabekMember(
        existingId: String?,
        name: String,
        postTitle: String,
        mobile: String,
        tenure: String,
        note: String = ""
    ) {
        if (!uiState.value.isDirector) return
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        val entry = SabekMember(
            id = existingId ?: "sbk_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            postTitle = postTitle.trim(),
            mobile = mobile.trim(),
            tenure = tenure.trim(),
            note = note.trim()
        )
        val current = uiState.value.orgSettings.sabekMembers
        val nextList = if (existingId != null && current.any { it.id == existingId }) {
            current.map { if (it.id == existingId) entry else it }
        } else {
            current + entry
        }
        val updated = uiState.value.orgSettings.copy(sabekMembers = nextList)
        persistOrgSettings(updated) {
            pushSecondarySheetMutation("upsertSabek", entry)
        }
    }

    fun deleteSabekMember(sabekId: String) {
        if (!uiState.value.isDirector) return
        val updated = uiState.value.orgSettings.copy(
            sabekMembers = uiState.value.orgSettings.sabekMembers.filterNot { it.id == sabekId }
        )
        persistOrgSettings(updated) {
            pushSecondarySheetMutation("deleteSabek", mapOf("id" to sabekId))
        }
    }

    fun deleteCustomLink(linkId: String) {
        if (!uiState.value.isDirector) return
        val updated = uiState.value.orgSettings.copy(
            customLinks = uiState.value.orgSettings.customLinks.filterNot { it.id == linkId }
        )
        persistOrgSettings(updated) {
            pushSecondarySheetMutation("deleteLink", mapOf("id" to linkId))
        }
    }

    fun publishPopupBanner(
        titleBn: String,
        titleEn: String,
        messageBn: String,
        messageEn: String,
        imageUrl: String,
        isIndefinite: Boolean,
        durationDays: Int
    ) {
        if (!uiState.value.isDirector) return
        val expires = if (isIndefinite) null else {
            System.currentTimeMillis() + durationDays.coerceAtLeast(1) * 86_400_000L
        }
        val popup = PopupBanner(
            id = "pop_${UUID.randomUUID().toString().take(8)}",
            titleBn = titleBn.trim(),
            titleEn = titleEn.ifBlank { titleBn }.trim(),
            messageBn = messageBn.trim(),
            messageEn = messageEn.ifBlank { messageBn }.trim(),
            imageUrl = imageUrl.trim(),
            isActive = true,
            isIndefinite = isIndefinite,
            expiresAtMillis = expires
        )
        val updatedSettings = uiState.value.orgSettings.copy(activePopup = popup)
        _domainState.update { it.copy(isPopupDismissedByUser = false, isPopupManagerOpen = false) }
        persistOrgSettings(updatedSettings) {
            pushSecondarySheetMutation("upsertPopup", popup)
        }
    }

    fun disableActivePopup() {
        if (!uiState.value.isDirector) return
        val disabled = uiState.value.orgSettings.activePopup?.copy(isActive = false)
        val updatedSettings = uiState.value.orgSettings.copy(activePopup = disabled)
        _domainState.update { it.copy(isPopupManagerOpen = false) }
        persistOrgSettings(updatedSettings) {
            if (disabled != null) pushSecondarySheetMutation("upsertPopup", disabled)
        }
    }

    private fun persistOrgSettings(
        updated: OrgSettings,
        afterSuccess: (suspend () -> Unit)? = null
    ) {
        viewModelScope.launch {
            repository.saveOrgSettings(updated).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("updateSettings", updated)
                afterSuccess?.invoke()
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    // ---- Content, Lyrics & Offline Storage ----

    fun toggleOfflineLyric(lyric: LyricItem) {
        viewModelScope.launch {
            if (lyric.id in uiState.value.offlineLyricIds) {
                offlineLyricDao.deleteLyricById(lyric.id)
            } else {
                offlineLyricDao.insertLyric(OfflineLyricEntity.fromDomain(lyric))
                playSound(AppSoundEffect.SUCCESS)
            }
        }
    }

    fun addMediaAndOptionalLyric(
        titleBn: String,
        titleEn: String,
        category: ContentCategory,
        subCategory: SongSubCategory,
        topicLabel: String = "",
        youtubeUrl: String,
        artistName: String,
        composer: String = "",
        performanceMode: PerformanceMode = PerformanceMode.SOLO,
        lyricsText: String
    ) {
        val actor = uiState.value.activeUser ?: return
        if (!uiState.value.canAddContentAndLyrics) return
        val newLyricId = if (category == ContentCategory.SONG && lyricsText.isNotBlank()) {
            "lyr_${UUID.randomUUID().toString().take(8)}"
        } else null

        val lyric = newLyricId?.let { id ->
            LyricItem(
                id = id,
                titleBn = titleBn.trim(),
                titleEn = titleEn.ifBlank { titleBn }.trim(),
                subCategory = subCategory,
                topicLabel = topicLabel.trim(),
                lyricist = artistName.ifBlank { actor.fullName },
                composer = composer.trim(),
                singer = artistName.ifBlank { actor.fullName },
                performanceMode = performanceMode,
                lyricsText = lyricsText.trim(),
                youtubeUrl = youtubeUrl.trim(),
                addedByName = actor.fullName
            )
        }

        val media = MediaContent(
            id = "med_${UUID.randomUUID().toString().take(8)}",
            titleBn = titleBn.trim(),
            titleEn = titleEn.ifBlank { titleBn }.trim(),
            category = category,
            subCategory = subCategory,
            topicLabel = topicLabel.trim(),
            youtubeUrl = youtubeUrl.trim(),
            lyricId = newLyricId,
            artistName = artistName.trim(),
            addedByName = actor.fullName
        )

        viewModelScope.launch {
            if (lyric != null) {
                repository.addLyric(lyric, actor.id).onSuccess {
                    pushSecondarySheetMutation("upsertLyric", lyric)
                }.onFailure { err ->
                    playSound(AppSoundEffect.ERROR)
                    _domainState.update { it.copy(errorMessage = err.message) }
                }
            }
            repository.addMedia(media, actor.id).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("upsertMedia", media)
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun updateMediaItem(
        mediaId: String,
        titleBn: String,
        titleEn: String,
        category: ContentCategory,
        subCategory: SongSubCategory,
        topicLabel: String = "",
        youtubeUrl: String,
        artistName: String
    ) {
        if (!uiState.value.isDirector) return
        val existing = uiState.value.mediaItems.firstOrNull { it.id == mediaId } ?: return
        val updated = existing.copy(
            titleBn = titleBn.trim().ifBlank { existing.titleBn },
            titleEn = titleEn.trim().ifBlank { titleBn.trim() },
            category = category,
            subCategory = subCategory,
            topicLabel = topicLabel.trim(),
            youtubeUrl = youtubeUrl.trim(),
            artistName = artistName.trim()
        )
        viewModelScope.launch {
            repository.updateMedia(updated).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("upsertMedia", updated)
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun deleteMediaItem(mediaId: String) {
        if (!uiState.value.isDirector) return
        viewModelScope.launch {
            repository.deleteMedia(mediaId).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("deleteMedia", mapOf("id" to mediaId))
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun addLyricOnly(
        titleBn: String,
        titleEn: String,
        subCategory: SongSubCategory,
        topicLabel: String = "",
        lyricist: String,
        composer: String = "",
        singer: String,
        performanceMode: PerformanceMode = PerformanceMode.SOLO,
        lyricsText: String,
        youtubeUrl: String?
    ) {
        val actor = uiState.value.activeUser ?: return
        if (!uiState.value.canAddContentAndLyrics) return
        val lyric = LyricItem(
            id = "lyr_${UUID.randomUUID().toString().take(8)}",
            titleBn = titleBn.trim(),
            titleEn = titleEn.ifBlank { titleBn }.trim(),
            subCategory = subCategory,
            topicLabel = topicLabel.trim(),
            lyricist = lyricist.ifBlank { actor.fullName },
            composer = composer.trim(),
            singer = singer.ifBlank { "উদ্ভাবন শিল্পীগোষ্ঠী" },
            performanceMode = performanceMode,
            lyricsText = lyricsText.trim(),
            youtubeUrl = youtubeUrl?.takeIf { it.isNotBlank() },
            addedByName = actor.fullName
        )
        viewModelScope.launch {
            repository.addLyric(lyric, actor.id).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("upsertLyric", lyric)
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun updateLyricItem(
        lyricId: String,
        titleBn: String,
        titleEn: String,
        subCategory: SongSubCategory,
        topicLabel: String = "",
        lyricist: String,
        composer: String,
        singer: String,
        performanceMode: PerformanceMode,
        lyricsText: String,
        youtubeUrl: String?
    ) {
        if (!uiState.value.isDirector) return
        val existing = uiState.value.lyrics.firstOrNull { it.id == lyricId } ?: return
        val updated = existing.copy(
            titleBn = titleBn.trim().ifBlank { existing.titleBn },
            titleEn = titleEn.trim().ifBlank { titleBn.trim() },
            subCategory = subCategory,
            topicLabel = topicLabel.trim(),
            lyricist = lyricist.trim(),
            composer = composer.trim(),
            singer = singer.trim(),
            performanceMode = performanceMode,
            lyricsText = lyricsText.trim(),
            youtubeUrl = youtubeUrl?.trim()?.takeIf { it.isNotBlank() },
            updatedAtMillis = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.updateLyric(updated).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("upsertLyric", updated)
                if (lyricId in uiState.value.offlineLyricIds) {
                    offlineLyricDao.insertLyric(OfflineLyricEntity.fromDomain(updated))
                }
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun addDramaTheme(
        titleBn: String,
        titleEn: String,
        topic: String,
        characters: String,
        themeText: String,
        youtubeUrl: String?
    ) {
        val actor = uiState.value.activeUser ?: return
        if (!uiState.value.canAddContentAndLyrics) return
        val drama = DramaItem(
            id = "drm_${UUID.randomUUID().toString().take(8)}",
            titleBn = titleBn.trim(),
            titleEn = titleEn.ifBlank { titleBn }.trim(),
            topic = topic.trim(),
            characters = characters.trim(),
            themeText = themeText.trim(),
            youtubeUrl = youtubeUrl?.trim()?.takeIf { it.isNotBlank() },
            addedByName = actor.fullName
        )
        viewModelScope.launch {
            repository.addDrama(drama, actor.id).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("upsertDrama", drama)
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun updateDramaTheme(
        dramaId: String,
        titleBn: String,
        titleEn: String,
        topic: String,
        characters: String,
        themeText: String,
        youtubeUrl: String?
    ) {
        if (!uiState.value.isDirector) return
        val existing = uiState.value.dramas.firstOrNull { it.id == dramaId } ?: return
        val updated = existing.copy(
            titleBn = titleBn.trim().ifBlank { existing.titleBn },
            titleEn = titleEn.trim().ifBlank { titleBn.trim() },
            topic = topic.trim(),
            characters = characters.trim(),
            themeText = themeText.trim(),
            youtubeUrl = youtubeUrl?.trim()?.takeIf { it.isNotBlank() },
            updatedAtMillis = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.updateDrama(updated).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("upsertDrama", updated)
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun deleteDramaTheme(dramaId: String) {
        if (!uiState.value.isDirector) return
        viewModelScope.launch {
            repository.deleteDrama(dramaId).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                if (uiState.value.openedDramaId == dramaId) {
                    _domainState.update { it.copy(openedDramaId = null) }
                }
                pushSecondarySheetMutation("deleteDrama", mapOf("id" to dramaId))
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    // ---- Notices ----

    fun publishNotice(
        titleBn: String,
        titleEn: String,
        bodyBn: String,
        bodyEn: String,
        audience: NoticeAudience = NoticeAudience.ALL
    ) {
        val actor = uiState.value.activeUser ?: return
        if (!uiState.value.activeUserIsOfficial) return
        val effectiveAudience = if (uiState.value.isDirector) audience else NoticeAudience.ALL
        val notice = NoticeItem(
            id = "not_${UUID.randomUUID().toString().take(8)}",
            titleBn = titleBn.trim(),
            titleEn = titleEn.ifBlank { titleBn }.trim(),
            bodyBn = bodyBn.trim(),
            bodyEn = bodyEn.ifBlank { bodyBn }.trim(),
            authorName = actor.fullName,
            authorRole = actor.role,
            authorCustomTitle = actor.displayPostTitle(uiState.value.language),
            audience = effectiveAudience,
            dateLabel = currentDateLabel(),
            isAutoGenerated = false,
            isRead = true
        )
        viewModelScope.launch {
            repository.addNotice(notice, actor.id).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                prefsStore.markNoticeRead(notice.id)
                pushSecondarySheetMutation("addNotice", notice)
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    private fun publishAutoNotice(
        titleBn: String,
        titleEn: String,
        bodyBn: String,
        bodyEn: String,
        authorIdOverride: String? = null,
        authorNameOverride: String? = null
    ) {
        val actor = uiState.value.activeUser ?: return
        val authorId = authorIdOverride ?: actor.id
        val authorName = authorNameOverride ?: actor.fullName
        val notice = NoticeItem(
            id = "not_${UUID.randomUUID().toString().take(8)}",
            titleBn = titleBn,
            titleEn = titleEn,
            bodyBn = bodyBn,
            bodyEn = bodyEn,
            authorName = authorName,
            authorRole = UserRole.DIRECTOR,
            audience = NoticeAudience.ALL,
            dateLabel = currentDateLabel(),
            isAutoGenerated = true,
            isRead = false
        )
        viewModelScope.launch {
            repository.addNotice(notice, authorId).onSuccess {
                pushSecondarySheetMutation("addNotice", notice)
            }.onFailure { err ->
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun markNoticeRead(noticeId: String) {
        viewModelScope.launch {
            prefsStore.markNoticeRead(noticeId)
        }
    }

    fun markAllNoticesRead() {
        val visibleIds = uiState.value.visibleNoticesForActiveUser.map { it.id }
        _domainState.update { it.copy(latestNoticeBanner = null) }
        viewModelScope.launch {
            prefsStore.markAllNoticesRead(visibleIds)
        }
    }

    // ---- Chat Box ----

    fun sendChatMessage(channel: ChatChannel, text: String, attachmentUri: String? = null) {
        val actor = uiState.value.activeUser ?: return
        val allowed = when (channel) {
            ChatChannel.PROGRAM_PREP -> uiState.value.canAccessProgramPrep
            ChatChannel.SECRETARIAT -> actor.isSecretariat
            ChatChannel.SHISHU -> uiState.value.activeUserIsOfficial || actor.wing == Wing.SHISHU
            ChatChannel.KISHOR -> uiState.value.activeUserIsOfficial || actor.wing == Wing.KISHOR
        }
        if (!allowed) return
        if (text.isBlank() && attachmentUri == null) return
        val msg = ChatMessage(
            id = "cht_${UUID.randomUUID().toString().take(8)}",
            wing = if (channel == ChatChannel.SHISHU) Wing.SHISHU else actor.wing,
            channel = channel,
            senderId = actor.id,
            senderName = actor.fullName,
            senderRole = actor.role,
            senderCustomTitle = actor.displayPostTitle(uiState.value.language),
            senderPhotoUri = actor.photoUri,
            text = text.trim(),
            attachmentUri = attachmentUri,
            timeLabel = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        )
        viewModelScope.launch {
            repository.addChatMessage(msg).onSuccess {
                pushSecondarySheetMutation("addChat", msg)
            }.onFailure { err ->
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun toggleChatReaction(messageId: String, emoji: String) {
        val actor = uiState.value.activeUser ?: return
        viewModelScope.launch {
            repository.toggleChatReaction(messageId, emoji, actor.id).onFailure { err ->
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    // ---- Applications & Complaints ----

    fun submitApplication(subject: String, body: String) {
        val actor = uiState.value.activeUser ?: return
        val letter = ApplicationLetter(
            id = "app_${UUID.randomUUID().toString().take(8)}",
            applicantId = actor.id,
            applicantName = actor.fullName,
            applicantRole = actor.role,
            applicantWing = actor.wing,
            subject = subject.trim(),
            body = body.trim(),
            dateLabel = currentDateLabel()
        )
        viewModelScope.launch {
            repository.addApplication(letter).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("upsertApplication", letter)
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun respondToApplication(applicationId: String, approvedYes: Boolean) {
        val actor = uiState.value.activeUser ?: return
        if (!actor.role.isOfficial) return
        val status = if (approvedYes) "APPROVED" else "REJECTED"
        val current = uiState.value.applications.firstOrNull { it.id == applicationId }
        viewModelScope.launch {
            repository.updateApplicationStatus(applicationId, status).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                if (current != null) {
                    pushSecondarySheetMutation("upsertApplication", current.copy(status = status))
                }
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun submitComplaintOrSuggestion(
        isComplaint: Boolean,
        isAnonymous: Boolean,
        subject: String,
        details: String
    ) {
        val actor = uiState.value.activeUser ?: return
        val item = ComplaintSuggestion(
            id = "cmp_${UUID.randomUUID().toString().take(8)}",
            senderId = actor.id,
            senderName = if (isAnonymous) "গোপন সদস্য / Anonymous" else actor.fullName,
            isComplaint = isComplaint,
            isAnonymous = isAnonymous,
            subject = subject.trim(),
            details = details.trim(),
            dateLabel = currentDateLabel()
        )
        viewModelScope.launch {
            repository.addComplaint(item).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                pushSecondarySheetMutation("upsertComplaint", item)
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    fun markComplaintReviewed(complaintId: String) {
        val actor = uiState.value.activeUser ?: return
        if (!actor.role.isOfficial) return
        val current = uiState.value.complaints.firstOrNull { it.id == complaintId }
        viewModelScope.launch {
            repository.markComplaintReviewed(complaintId).onSuccess {
                playSound(AppSoundEffect.SUCCESS)
                if (current != null) {
                    pushSecondarySheetMutation("upsertComplaint", current.copy(status = "REVIEWED"))
                }
            }.onFailure { err ->
                playSound(AppSoundEffect.ERROR)
                _domainState.update { it.copy(errorMessage = err.message) }
            }
        }
    }

    // ---- Secondary Optional Google Sheets Apps Script Sync ----

    fun saveAppsScriptUrlAndSync(url: String) {
        val cleanUrl = url.trim()
        val isDir = uiState.value.isDirector
        viewModelScope.launch {
            prefsStore.setAppsScriptUrl(cleanUrl)
            if (isDir && uiState.value.orgConfigState.existsInCloud) {
                repository.saveOrgSettings(uiState.value.orgSettings.copy(appsScriptWebAppUrl = cleanUrl))
            }
            syncWithGoogleSheet(overrideUrl = cleanUrl)
        }
    }

    fun syncWithGoogleSheet(overrideUrl: String? = null) {
        val targetUrl = (overrideUrl ?: uiState.value.orgSettings.appsScriptWebAppUrl).trim()
        if (targetUrl.isBlank()) {
            _domainState.update {
                it.copy(
                    syncFeedbackMessage = if (it.language == AppLanguage.BN) {
                        "Firebase ক্লাউডে লাইভ সিঙ্ক চালু আছে (ঐচ্ছিক Google Sheets-এর জন্য URL দিন)"
                    } else {
                        "Live Firebase cloud sync active (add optional Apps Script URL for Sheets backup)"
                    }
                )
            }
            return
        }
        viewModelScope.launch {
            _domainState.update { it.copy(isSyncing = true, syncFeedbackMessage = null) }
            val result = sheetsClient.syncAll(targetUrl)
            result.onSuccess {
                _domainState.update { state ->
                    state.copy(
                        isSyncing = false,
                        syncFeedbackMessage = if (state.language == AppLanguage.BN) {
                            "গুগল শিটের সাথে সফলভাবে সিঙ্ক হয়েছে ✓"
                        } else {
                            "Synced with Google Sheets ✓"
                        }
                    )
                }
            }.onFailure { err ->
                _domainState.update {
                    it.copy(
                        isSyncing = false,
                        syncFeedbackMessage = "Sync failed: ${err.message ?: "Network error"}"
                    )
                }
            }
        }
    }

    private suspend fun pushSecondarySheetMutation(action: String, payload: Any) {
        val url = uiState.value.orgSettings.appsScriptWebAppUrl
        if (url.isNotBlank() && uiState.value.effectiveOnline) {
            runCatching { sheetsClient.postAction(url, action, payload) }
        }
    }

    private fun currentDateLabel(): String =
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())

    companion object {
        fun factory(
            application: Application,
            currentUserId: String,
            authenticatedEmail: String,
            authenticatedDisplayName: String,
            repository: UdvabonCloudRepository,
            soundPlayer: SoundEffectsPlayer = AndroidSoundEffectsPlayer(application)
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return UdvabonViewModel(
                    application = application,
                    currentUserId = currentUserId,
                    authenticatedEmail = authenticatedEmail,
                    authenticatedDisplayName = authenticatedDisplayName,
                    repository = repository,
                    soundPlayer = soundPlayer
                ) as T
            }
        }
    }
}
