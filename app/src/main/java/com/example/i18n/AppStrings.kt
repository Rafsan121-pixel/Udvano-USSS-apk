package com.example.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeOption
import com.example.data.model.ContentCategory
import com.example.data.model.SongSubCategory
import com.example.data.model.UserRole
import com.example.data.model.Wing

data class AppStringsExtras(
    val soundEffectsOnDesc: String,
    val soundEffectsOffDesc: String,
    val soundEffectsTurnedOnToast: String,
    val soundEffectsTurnedOffToast: String,
    val newMessageAlertTitle: String,
    val openChatAction: String,
    val dismissAction: String,
    val fullscreenVideoLabel: String,
    val exitFullscreenLabel: String,
    val rotateScreenLabel: String,
    val replayLabel: String,
    val muteLabel: String,
    val unmuteLabel: String,
    val appMakerBadge: String,
    val appMakerVerifiedAuthNote: String,
    val appMakerStudioTitle: String,
    val appMakerStudioSubtitle: String,
    val makerTabCustomize: String,
    val makerTabDiagnostics: String,
    val makerTabConfig: String,
    val makerResetDefaults: String,
    val makerResetConfirm: String,
    val makerDirectorLockNote: String,
    val apexGliderTitle: String,
    val apexGliderSubtitle: String,
    val apexGliderOfflineReady: String,
    val apexGliderPlayButton: String,
    val apexGliderPauseButton: String,
    val apexGliderResumeButton: String,
    val apexGliderRetryButton: String,
    val apexGliderScoreLabel: String,
    val apexGliderBestScoreLabel: String,
    val apexGliderAltitudeLabel: String,
    val apexGliderComboLabel: String,
    val apexGliderClimbButton: String,
    val apexGliderLeftButton: String,
    val apexGliderRightButton: String,
    val apexGliderControlsHintMobile: String,
    val apexGliderControlsHintPc: String,
    val apexGliderSoundOnBadge: String,
    val apexGliderSoundOffBadge: String,
    val apexGliderGameOverTitle: String,
    val apexGliderNewBestBadge: String,
    val apexGliderBlockedTitle: String,
    val apexGliderRevokedBody: String,
    val apexGliderSuspendedBody: String,
    val apexGliderViewOnlyHint: String,
    val apexGliderViewScreenButton: String,
    val apexGliderBlockedBadge: String,
    val revokeGameAccessButton: String,
    val restoreGameAccessButton: String,
    val revokeGameReasonHint: String,
    val gameAccessRevokedToast: String,
    val gameAccessRestoredToast: String
)

class AppStrings(
    val appTitleShort: String,
    val orgFullName: String,
    val orgLocation: String,
    val splashTagline: String,
    val tapToContinue: String,

    // Navigation Tabs
    val tabHome: String,
    val tabNotice: String,
    val tabChat: String,
    val tabAbout: String,
    val tabYou: String,

    // Header & Connection
    val officialInbox: String,
    val onlineSynced: String,
    val offlineMode: String,
    val noInternetTitle: String,
    val noInternetSubtitle: String,
    val retryConnection: String,
    val viewOfflineLyrics: String,
    val loadingContent: String,

    // Auth & Registration
    val authWelcomeTitle: String,
    val authWelcomeSubtitle: String,
    val googleSignInTitle: String,
    val googleSignInSubtitle: String,
    val googleSignInButton: String,
    val googleSigningInLabel: String,
    val googleSignInErrorFallback: String,
    val switchGoogleAccount: String,
    val completeRegistrationTitle: String,
    val fullName: String,
    val fatherName: String,
    val motherName: String,
    val mobileNumber: String,
    val address: String,
    val presentAddressTitle: String,
    val permanentAddressTitle: String,
    val sameAsPresentAddress: String,
    val villageLabel: String,
    val postOfficeLabel: String,
    val upazilaLabel: String,
    val districtLabel: String,
    val divisionLabel: String,
    val dateOfBirthLabel: String,
    val educationalInstitutionLabel: String,
    val gmail: String,
    val bloodGroupLabel: String,
    val facebookAccountOptional: String,
    val selectPhoto: String,
    val changePhoto: String,
    val selectWing: String,
    val selectPost: String,
    val multiPostSelectionHint: String,
    val fixedDirectorUnlockedNote: String,
    val initialSetupDirectNote: String,
    val directorLockedNote: String,
    val officialApprovalNote: String,
    val createAccountButton: String,
    val initialSetupSwitchLabel: String,
    val initialSetupSwitchHint: String,
    val pendingApprovalTitle: String,
    val pendingApprovalBody: String,
    val rejectedTitle: String,
    val rejectedBody: String,
    val suspendedTitle: String,
    val suspendedUntilLabel: String,
    val logout: String,

    // Home & Media
    val searchHint: String,
    val searchLyricsHint: String,
    val lyricsButton: String,
    val dramaThemeButton: String,
    val dramasLibraryTitle: String,
    val dramasLibrarySubtitle: String,
    val searchDramasHint: String,
    val addDramaThemeButton: String,
    val editDramaThemeButton: String,
    val dramaTopicLabel: String,
    val dramaCharactersLabel: String,
    val dramaThemeBodyLabel: String,
    val lyricsLibraryTitle: String,
    val lyricsLibrarySubtitle: String,
    val offlineLyricsTab: String,
    val allLyricsTab: String,
    val addContent: String,
    val addLyric: String,
    val editLyricButton: String,
    val editMediaButton: String,
    val deleteMediaButton: String,
    val downloadOffline: String,
    val savedOffline: String,
    val removeOffline: String,
    val watchVideo: String,
    val openInYoutube: String,
    val lyricistLabel: String,
    val composerLabel: String,
    val singerLabel: String,
    val performanceModeLabel: String,
    val soloArtistLabel: String,
    val groupPerformanceLabel: String,
    val noResultsFound: String,
    val changeLogo: String,
    val pasteLogoUrlOrPick: String,
    val changeCoverPhoto: String,
    val pasteCoverUrlOrPick: String,
    val editLocationTitle: String,
    val deleteLocationButton: String,
    val editTopicsButton: String,
    val topicsManagerTitle: String,
    val addCustomTopicButton: String,
    val addMediaTitle: String,
    val titleBnLabel: String,
    val titleEnLabel: String,
    val youtubeUrlLabel: String,
    val artistLabel: String,
    val lyricsTextLabel: String,
    val saveButton: String,
    val cancelButton: String,

    // Notice
    val noticesTitle: String,
    val postNotice: String,
    val viewOnlyNoticeHint: String,
    val newNoticeAlert: String,
    val noticeHeading: String,
    val noticeDetails: String,
    val noticeAudienceLabel: String,
    val noticeAudienceAll: String,
    val noticeAudienceOfficialsOnly: String,
    val officialsNoticeButton: String,
    val officialsOnlyBadge: String,
    val autoNoticeTag: String,
    val markAllRead: String,

    // Chat Box & Member List
    val chatBoxTitle: String,
    val chatRoomTab: String,
    val memberListTab: String,
    val callMemberLabel: String,
    val membersInGroupLabel: String,
    val secretariatChannelName: String,
    val secretariatAccessHint: String,
    val manageSecretariatTitle: String,
    val manageSecretariatSubtitle: String,
    val secretariatBadge: String,
    val programPrepChatTitle: String,
    val programPrepChatSubtitle: String,
    val manageProgramPrepTitle: String,
    val chatAccessHintShishu: String,
    val chatAccessHintKishor: String,
    val chatAccessHintOfficial: String,
    val typeMessageHint: String,
    val sendButton: String,
    val attachImage: String,

    // About Udvabon & Social QR / Links
    val aboutTitle: String,
    val editAboutBanner: String,
    val pasteAboutBannerUrlOrPick: String,
    val editAboutContent: String,
    val foundedYearLabel: String,
    val generalDescriptionBnLabel: String,
    val generalDescriptionEnLabel: String,
    val aboutHistoryTitle: String,
    val aboutHistoryBody: String,
    val aboutMissionTitle: String,
    val aboutMissionBody: String,
    val aboutWingsTitle: String,
    val aboutWingsBody: String,
    val leadershipTitle: String,
    val leadershipSubtitle: String,
    val secretariatHighlightTitle: String,
    val wingSliderHint: String,
    val sabekSectionTitle: String,
    val sabekSectionSubtitle: String,
    val addSabekButton: String,
    val tenureLabel: String,
    val connectOnlineTitle: String,
    val udvabonTvYoutube: String,
    val udvabonFacebook: String,
    val editLinkButton: String,
    val addNewLinkButton: String,
    val deleteLinkButton: String,
    val linkUrlLabel: String,
    val developedByCredit: String,

    // You / Self ID & Profile Dialog
    val selfIdTitle: String,
    val personalDetailsTitle: String,
    val memberIdLabel: String,
    val editProfileButton: String,
    val editMemberIdButton: String,
    val callActionLabel: String,
    val messageActionLabel: String,
    val facebookActionLabel: String,
    val gmailActionLabel: String,
    val themeSelectorTitle: String,
    val applicationLetterTitle: String,
    val applicationLetterSubtitle: String,
    val complaintSuggestionTitle: String,
    val complaintSuggestionSubtitle: String,
    val directorControlsTitle: String,
    val directorControlsSubtitle: String,
    val popupManagerTitle: String,
    val popupManagerSubtitle: String,
    val googleDriveSyncTitle: String,
    val googleDriveSyncSubtitle: String,
    val settingsTitle: String,
    val languageSetting: String,
    val notificationsSetting: String,

    // Forms & Modals
    val subjectLabel: String,
    val letterBodyLabel: String,
    val formalPreviewLabel: String,
    val submitButton: String,
    val typeComplaint: String,
    val typeSuggestion: String,
    val sendAnonymously: String,
    val detailsLabel: String,

    // Popup Manager
    val popupTitleBnLabel: String,
    val popupTitleEnLabel: String,
    val popupMessageBnLabel: String,
    val popupMessageEnLabel: String,
    val popupImageLabel: String,
    val popupDurationLabel: String,
    val popupDaysOption: String,
    val popupIndefiniteOption: String,
    val popupDaysCountLabel: String,
    val popupPublishButton: String,
    val popupRemoveButton: String,
    val popupActiveBadge: String,

    // Official Inbox & Director Admin
    val registrationRequestsTab: String,
    val applicationsTab: String,
    val complaintsTab: String,
    val acceptYes: String,
    val rejectNo: String,
    val markReviewed: String,
    val memberManagementTab: String,
    val changePost: String,
    val suspendAccount: String,
    val deleteAccount: String,
    val suspend3Days: String,
    val suspend7Days: String,
    val suspend1Month: String,
    val suspendCustomDays: String,
    val customDaysHint: String,
    val suspensionReasonHint: String,
    val confirmDeleteTitle: String,
    val confirmDeleteMessage: String,
    val appsScriptUrlLabel: String,
    val testSyncNow: String,
    val viewAppsScriptCode: String,
    val copyCode: String,
    val codeCopiedToast: String,
    val syncSuccessToast: String,
    val syncFallbackToast: String,
    val customOfficialPostsTitle: String,
    val addOfficialPostButton: String,
    val editOfficialPostTitle: String,
    val postTitleBnLabel: String,
    val postTitleEnLabel: String,
    val soundEffectsSetting: String,
    val requiredFieldErrorHint: String
) {
    private val extras: AppStringsExtras
        get() = if (this === StringsBn) ExtrasBn else ExtrasEn

    val soundEffectsOnDesc: String get() = extras.soundEffectsOnDesc
    val soundEffectsOffDesc: String get() = extras.soundEffectsOffDesc
    val soundEffectsTurnedOnToast: String get() = extras.soundEffectsTurnedOnToast
    val soundEffectsTurnedOffToast: String get() = extras.soundEffectsTurnedOffToast
    val newMessageAlertTitle: String get() = extras.newMessageAlertTitle
    val openChatAction: String get() = extras.openChatAction
    val dismissAction: String get() = extras.dismissAction
    val fullscreenVideoLabel: String get() = extras.fullscreenVideoLabel
    val exitFullscreenLabel: String get() = extras.exitFullscreenLabel
    val rotateScreenLabel: String get() = extras.rotateScreenLabel
    val replayLabel: String get() = extras.replayLabel
    val muteLabel: String get() = extras.muteLabel
    val unmuteLabel: String get() = extras.unmuteLabel
    val appMakerBadge: String get() = extras.appMakerBadge
    val appMakerVerifiedAuthNote: String get() = extras.appMakerVerifiedAuthNote
    val appMakerStudioTitle: String get() = extras.appMakerStudioTitle
    val appMakerStudioSubtitle: String get() = extras.appMakerStudioSubtitle
    val makerTabCustomize: String get() = extras.makerTabCustomize
    val makerTabDiagnostics: String get() = extras.makerTabDiagnostics
    val makerTabConfig: String get() = extras.makerTabConfig
    val makerResetDefaults: String get() = extras.makerResetDefaults
    val makerResetConfirm: String get() = extras.makerResetConfirm
    val makerDirectorLockNote: String get() = extras.makerDirectorLockNote
    val apexGliderTitle: String get() = extras.apexGliderTitle
    val apexGliderSubtitle: String get() = extras.apexGliderSubtitle
    val apexGliderOfflineReady: String get() = extras.apexGliderOfflineReady
    val apexGliderPlayButton: String get() = extras.apexGliderPlayButton
    val apexGliderPauseButton: String get() = extras.apexGliderPauseButton
    val apexGliderResumeButton: String get() = extras.apexGliderResumeButton
    val apexGliderRetryButton: String get() = extras.apexGliderRetryButton
    val apexGliderScoreLabel: String get() = extras.apexGliderScoreLabel
    val apexGliderBestScoreLabel: String get() = extras.apexGliderBestScoreLabel
    val apexGliderAltitudeLabel: String get() = extras.apexGliderAltitudeLabel
    val apexGliderComboLabel: String get() = extras.apexGliderComboLabel
    val apexGliderClimbButton: String get() = extras.apexGliderClimbButton
    val apexGliderLeftButton: String get() = extras.apexGliderLeftButton
    val apexGliderRightButton: String get() = extras.apexGliderRightButton
    val apexGliderControlsHintMobile: String get() = extras.apexGliderControlsHintMobile
    val apexGliderControlsHintPc: String get() = extras.apexGliderControlsHintPc
    val apexGliderSoundOnBadge: String get() = extras.apexGliderSoundOnBadge
    val apexGliderSoundOffBadge: String get() = extras.apexGliderSoundOffBadge
    val apexGliderGameOverTitle: String get() = extras.apexGliderGameOverTitle
    val apexGliderNewBestBadge: String get() = extras.apexGliderNewBestBadge
    val apexGliderBlockedTitle: String get() = extras.apexGliderBlockedTitle
    val apexGliderRevokedBody: String get() = extras.apexGliderRevokedBody
    val apexGliderSuspendedBody: String get() = extras.apexGliderSuspendedBody
    val apexGliderViewOnlyHint: String get() = extras.apexGliderViewOnlyHint
    val apexGliderViewScreenButton: String get() = extras.apexGliderViewScreenButton
    val apexGliderBlockedBadge: String get() = extras.apexGliderBlockedBadge
    val revokeGameAccessButton: String get() = extras.revokeGameAccessButton
    val restoreGameAccessButton: String get() = extras.restoreGameAccessButton
    val revokeGameReasonHint: String get() = extras.revokeGameReasonHint
    val gameAccessRevokedToast: String get() = extras.gameAccessRevokedToast
    val gameAccessRestoredToast: String get() = extras.gameAccessRestoredToast

    fun roleName(role: UserRole): String = when (this) {
        StringsBn -> when (role) {
            UserRole.DIRECTOR -> "পরিচালক"
            UserRole.ASSISTANT_DIRECTOR -> "সহকারী পরিচালক"
            UserRole.BM_SECRETARY -> "BM সম্পাদক"
            UserRole.SHISHU_DIRECTOR -> "শিশু বিভাগ পরিচালক"
            UserRole.SHISHU_ASST_DIRECTOR -> "শিশু সহকারী পরিচালক"
            UserRole.KISHOR_DIRECTOR -> "কিশোর বিভাগের পরিচালক"
            UserRole.KISHOR_ASST_DIRECTOR -> "কিশোর সহকারী পরিচালক"
            UserRole.CUSTOM_OFFICIAL -> "দায়িত্বশীল"
            UserRole.STUDENT -> "ছাত্রছাত্রী"
        }
        else -> when (role) {
            UserRole.DIRECTOR -> "Director"
            UserRole.ASSISTANT_DIRECTOR -> "Assistant Director"
            UserRole.BM_SECRETARY -> "BM Secretary"
            UserRole.SHISHU_DIRECTOR -> "Shishu Dept. Director"
            UserRole.SHISHU_ASST_DIRECTOR -> "Shishu Asst. Director"
            UserRole.KISHOR_DIRECTOR -> "Kishor Dept. Director"
            UserRole.KISHOR_ASST_DIRECTOR -> "Kishor Asst. Director"
            UserRole.CUSTOM_OFFICIAL -> "Official"
            UserRole.STUDENT -> "Student"
        }
    }

    fun roleBadgeLabel(role: UserRole): String = when (role) {
        UserRole.DIRECTOR -> "★ ${roleName(role)}"
        UserRole.ASSISTANT_DIRECTOR -> "❖ ${roleName(role)}"
        UserRole.STUDENT -> roleName(role)
        else -> "✓ ${roleName(role)}"
    }

    fun wingName(wing: Wing): String = when (this) {
        StringsBn -> if (wing == Wing.SHISHU) "শিশু বিভাগ" else "কিশোর বিভাগ"
        else -> if (wing == Wing.SHISHU) "Shishu Wing" else "Kishor Wing"
    }

    fun chatChannelName(channel: com.example.data.model.ChatChannel): String = when (channel) {
        com.example.data.model.ChatChannel.SHISHU -> wingName(Wing.SHISHU)
        com.example.data.model.ChatChannel.KISHOR -> wingName(Wing.KISHOR)
        com.example.data.model.ChatChannel.SECRETARIAT -> secretariatChannelName
        com.example.data.model.ChatChannel.PROGRAM_PREP -> programPrepChatTitle
    }

    fun userAllPostNames(user: com.example.data.model.UserAccount, language: AppLanguage): List<String> {
        val builtIns = user.activeBuiltInRoles().map { roleName(it) }
        val customs = user.activeCustomPosts().map { post ->
            if (language == AppLanguage.BN) post.titleBn.ifBlank { post.titleEn }
            else post.titleEn.ifBlank { post.titleBn }
        }.filter { it.isNotBlank() }
        return (builtIns + customs).distinct()
    }

    fun userAllRequestedPostNames(user: com.example.data.model.UserAccount, language: AppLanguage): List<String> {
        val builtIns = user.requestedBuiltInRoles().map { roleName(it) }
        val customs = user.requestedCustomPosts().map { post ->
            if (language == AppLanguage.BN) post.titleBn.ifBlank { post.titleEn }
            else post.titleEn.ifBlank { post.titleBn }
        }.filter { it.isNotBlank() }
        return (builtIns + customs).distinct()
    }

    fun categoryName(category: ContentCategory): String = when (this) {
        StringsBn -> when (category) {
            ContentCategory.ALL -> "সবগুলো"
            ContentCategory.SONG -> "গান"
            ContentCategory.DRAMA -> "নাটিকা"
            ContentCategory.RECITATION -> "আবৃত্তি"
        }
        else -> when (category) {
            ContentCategory.ALL -> "All"
            ContentCategory.SONG -> "Song"
            ContentCategory.DRAMA -> "Drama"
            ContentCategory.RECITATION -> "Recitation"
        }
    }

    fun displayCategoryName(category: ContentCategory, overrides: Map<String, String>): String {
        val key = if (this == StringsBn) "cat_${category.name}_bn" else "cat_${category.name}_en"
        return overrides[key]?.takeIf { it.isNotBlank() } ?: categoryName(category)
    }

    fun subCategoryName(sub: SongSubCategory): String = when (this) {
        StringsBn -> when (sub) {
            SongSubCategory.ALL -> "সব গান"
            SongSubCategory.HAMD -> "হামদ"
            SongSubCategory.NAAT -> "নাত"
            SongSubCategory.RAMADAN -> "রমজান"
            SongSubCategory.EID -> "ঈদ"
            SongSubCategory.JIBONMUKHI -> "জীবনমুখী"
            SongSubCategory.PATRIOTIC -> "দেশাত্মবোধক"
        }
        else -> when (sub) {
            SongSubCategory.ALL -> "All Songs"
            SongSubCategory.HAMD -> "Hamd"
            SongSubCategory.NAAT -> "Naat"
            SongSubCategory.RAMADAN -> "Ramadan"
            SongSubCategory.EID -> "Eid"
            SongSubCategory.JIBONMUKHI -> "Life-oriented"
            SongSubCategory.PATRIOTIC -> "Patriotic"
        }
    }

    fun displaySubCategoryName(sub: SongSubCategory, overrides: Map<String, String>): String {
        val key = if (this == StringsBn) "sub_${sub.name}_bn" else "sub_${sub.name}_en"
        return overrides[key]?.takeIf { it.isNotBlank() } ?: subCategoryName(sub)
    }

    fun themeName(option: AppThemeOption): String = when (this) {
        StringsBn -> when (option) {
            AppThemeOption.ORANGE -> "কমলা"
            AppThemeOption.GREEN -> "সবুজ"
            AppThemeOption.SKY_BLUE -> "আকাশী"
            AppThemeOption.PINK -> "হালকা গোলাপি"
            AppThemeOption.LAVENDER -> "ল্যাভেন্ডার"
            AppThemeOption.BLACK -> "কালো (ডার্ক)"
        }
        else -> when (option) {
            AppThemeOption.ORANGE -> "Light Orange"
            AppThemeOption.GREEN -> "Soft Green"
            AppThemeOption.SKY_BLUE -> "Sky Blue"
            AppThemeOption.PINK -> "Soft Pink"
            AppThemeOption.LAVENDER -> "Soft Lavender"
            AppThemeOption.BLACK -> "Black (Dark)"
        }
    }
}

val StringsBn = AppStrings(
    appTitleShort = "Udvabon",
    orgFullName = "উদ্ভাবন সাহিত্য সাংস্কৃতিক সংসদ",
    orgLocation = "জয়পুরহাট, বাংলাদেশ",
    splashTagline = "সত্য, সুন্দর ও সুস্থ সংস্কৃতির আলোকবর্তিকা",
    tapToContinue = "এগিয়ে যেতে ট্যাপ করুন",

    tabHome = "হোম",
    tabNotice = "নোটিশ",
    tabChat = "চ্যাট বক্স",
    tabAbout = "পরিচিতি",
    tabYou = "আমি",

    officialInbox = "দায়িত্বশীল ইনবক্স",
    onlineSynced = "অনলাইন সিঙ্ক",
    offlineMode = "অফলাইন",
    noInternetTitle = "ইন্টারনেট সংযোগ নেই",
    noInternetSubtitle = "ভিডিও ও লাইভ সিঙ্ক চালু করতে ইন্টারনেট সংযোগ দিন। সংরক্ষিত অফলাইন লিরিক্স এখনই পড়তে পারবেন।",
    retryConnection = "পুনরায় চেষ্টা করুন",
    viewOfflineLyrics = "অফলাইন লিরিক্স দেখুন",
    loadingContent = "Udvabon কনটেন্ট লোড হচ্ছে...",

    authWelcomeTitle = "Udvabon পরিবারে স্বাগতম",
    authWelcomeSubtitle = "উদ্ভাবন সাহিত্য সাংস্কৃতিক সংসদ, জয়পুরহাট",
    googleSignInTitle = "Google অ্যাকাউন্ট দিয়ে প্রবেশ করুন",
    googleSignInSubtitle = "আপনার Udvabon সদস্য প্রোফাইল ও লাইভ ডেটা সিঙ্ক করতে Google অ্যাকাউন্ট ব্যবহার করুন।",
    googleSignInButton = "Google দিয়ে এগিয়ে যান",
    googleSigningInLabel = "Google অ্যাকাউন্ট যাচাই হচ্ছে...",
    googleSignInErrorFallback = "Google সাইন-ইন সম্পন্ন করা যায়নি। অনুগ্রহ করে আবার চেষ্টা করুন।",
    switchGoogleAccount = "অন্য Google অ্যাকাউন্ট ব্যবহার করুন",
    completeRegistrationTitle = "সদস্য নিবন্ধন ফর্ম পূরণ করুন",
    fullName = "নাম (Full Name)",
    fatherName = "পিতার নাম",
    motherName = "মাতার নাম",
    mobileNumber = "মোবাইল নাম্বার",
    address = "ঠিকানা",
    presentAddressTitle = "বর্তমান ঠিকানা",
    permanentAddressTitle = "স্থায়ী ঠিকানা",
    sameAsPresentAddress = "বর্তমান ঠিকানার অনুরূপ",
    villageLabel = "গ্রাম",
    postOfficeLabel = "পোস্ট",
    upazilaLabel = "উপজেলা",
    districtLabel = "জেলা",
    divisionLabel = "বিভাগ",
    dateOfBirthLabel = "জন্ম তারিখ (দিন-মাস-বছর)",
    educationalInstitutionLabel = "শিক্ষা প্রতিষ্ঠান",
    gmail = "ইমেইল",
    bloodGroupLabel = "রক্তের গ্রুপ (Blood Group)",
    facebookAccountOptional = "ফেসবুক অ্যাকাউন্ট (ঐচ্ছিক)",
    selectPhoto = "প্রোফাইল ছবি বাছুন",
    changePhoto = "ছবি পরিবর্তন করুন",
    selectWing = "বিভাগ নির্বাচন করুন",
    selectPost = "পদবি নির্বাচন করুন",
    multiPostSelectionHint = "একজন দায়িত্বশীল সদস্য একসাথে একাধিক পদ নির্বাচন করতে পারবেন",
    fixedDirectorUnlockedNote = "স্থায়ী পরিচালক অ্যাকাউন্ট (rakibccount@gmail.com) যাচাইকৃত — পরিচালক পদ নির্ধারিত হয়েছে।",
    initialSetupDirectNote = "প্রাথমিক সেটআপ মোড: প্রাথমিক দায়িত্বশীল পদগুলো কোনো পূর্বানুমোদন ছাড়াই সরাসরি চালু হবে।",
    directorLockedNote = "পরিচালক পদটি স্থায়ীভাবে নির্ধারিত — শুধুমাত্র নির্ধারিত পরিচালক অ্যাকাউন্ট এই পদে থাকতে পারবেন।",
    officialApprovalNote = "প্রাথমিক সেটআপ সম্পন্ন হয়েছে — এখন যেকোনো দায়িত্বশীল পদে রেজিস্ট্রেশন করলে পরিচালকের অনুমোদনের ('হ্যাঁ') পর অ্যাকাউন্ট সক্রিয় হবে।",
    createAccountButton = "জমা দিন (Submit)",
    initialSetupSwitchLabel = "প্রাথমিক সেটআপ সম্পন্ন (দায়িত্বশীল রেজিস্ট্রেশনে অনুমোদন আবশ্যক)",
    initialSetupSwitchHint = "চালু থাকলে নতুন দায়িত্বশীল আবেদনে পরিচালকের 'হ্যাঁ' অনুমোদন লাগবে; বন্ধ থাকলে প্রাথমিক দায়িত্বশীল পদ সরাসরি খোলা যাবে।",
    pendingApprovalTitle = "অনুমোদনের অপেক্ষায়",
    pendingApprovalBody = "আপনার দায়িত্বশীল পদের আবেদনটি পরিচালকের ইনবক্সে পাঠানো হয়েছে। পরিচালক 'হ্যাঁ' অনুমোদন দিলেই আপনার অ্যাকাউন্ট চালু হবে।",
    rejectedTitle = "আবেদন বাতিল করা হয়েছে",
    rejectedBody = "দুঃখিত, আপনার দায়িত্বশীল পদের আবেদনটি পরিচালকের মাধ্যমে বাতিল করা হয়েছে। অনুগ্রহ করে সংগঠনের দায়িত্বশীলদের সাথে যোগাযোগ করুন অথবা অন্য অ্যাকাউন্ট দিয়ে চেষ্টা করুন।",
    suspendedTitle = "অ্যাকাউন্ট সাময়িকভাবে স্থগিত",
    suspendedUntilLabel = "স্থগিতের মেয়াদ শেষ:",
    logout = "লগআউট",

    searchHint = "শিরোনাম বা লিরিক্স দিয়ে খুঁজুন...",
    searchLyricsHint = "গানের শিরোনাম, গীতিকার, সুরকার বা লিরিক্স দিয়ে খুঁজুন...",
    lyricsButton = "লিরিক্স",
    dramaThemeButton = "নাটকের থিম",
    dramasLibraryTitle = "নাটকের থিম ও চরিত্র সম্ভার",
    dramasLibrarySubtitle = "অনুষ্ঠানের নাটকের থিম, বিষয় ও চরিত্র তালিকা — পড়তে ট্যাপ করুন",
    searchDramasHint = "নাটকের নাম, বিষয় বা চরিত্র খুঁজুন...",
    addDramaThemeButton = "+ নাটকের থিম যোগ করুন",
    editDramaThemeButton = "এডিট",
    dramaTopicLabel = "নাটকের বিষয়/টপিক",
    dramaCharactersLabel = "চরিত্রসমূহ",
    dramaThemeBodyLabel = "নাটকের পূর্ণাঙ্গ থিম / কাহিনী",
    lyricsLibraryTitle = "গানের লিরিক্স সম্ভার",
    lyricsLibrarySubtitle = "শুধুমাত্র গানের শিরোনাম তালিকা — পড়তে যেকোনো গানে ট্যাপ করুন",
    offlineLyricsTab = "অফলাইন সংরক্ষিত",
    allLyricsTab = "সকল লিরিক্স",
    addContent = "নতুন কনটেন্ট",
    addLyric = "লিরিক্স যোগ করুন",
    editLyricButton = "লিরিক্স এডিট",
    editMediaButton = "ভিডিও এডিট",
    deleteMediaButton = "মুছুন",
    downloadOffline = "অফলাইনের জন্য ডাউনলোড",
    savedOffline = "অফলাইনে সংরক্ষিত ✓",
    removeOffline = "অফলাইন থেকে সরান",
    watchVideo = "ভিডিও চালান",
    openInYoutube = "ইউটিউবে দেখুন",
    lyricistLabel = "গীতিকার",
    composerLabel = "সুরকার",
    singerLabel = "শিল্পী",
    performanceModeLabel = "পরিবেশনার ধরন",
    soloArtistLabel = "শিল্পী (একক)",
    groupPerformanceLabel = "পরিবেশনা (দলগত)",
    noResultsFound = "কোনো ফলাফল পাওয়া যায়নি",
    changeLogo = "লোগো পরিবর্তন",
    pasteLogoUrlOrPick = "লোগোর ছবি বাছুন অথবা ইউআরএল দিন",
    changeCoverPhoto = "কভার ছবি পরিবর্তন",
    pasteCoverUrlOrPick = "হোম কভার ব্যানার ছবি বাছুন অথবা ইউআরএল দিন",
    editLocationTitle = "হোম ঠিকানা এডিট / মুছুন",
    deleteLocationButton = "ঠিকানা মুছুন",
    editTopicsButton = "টপিক এডিট",
    topicsManagerTitle = "টপিক ও বিভাগ ব্যবস্থাপনা",
    addCustomTopicButton = "+ নতুন টপিক যোগ করুন",
    addMediaTitle = "নতুন গান / নাটিকা / আবৃত্তি যোগ করুন",
    titleBnLabel = "শিরোনাম (বাংলা)",
    titleEnLabel = "শিরোনাম (ইংরেজি)",
    youtubeUrlLabel = "ইউটিউব ভিডিও লিংক",
    artistLabel = "শিল্পী / দল",
    lyricsTextLabel = "পূর্ণাঙ্গ লিরিক্স লিখুন",
    saveButton = "সংরক্ষণ করুন",
    cancelButton = "বাতিল",

    noticesTitle = "জরুরি নোটিশ বোর্ড",
    postNotice = "নতুন নোটিশ",
    viewOnlyNoticeHint = "ছাত্রছাত্রীদের জন্য শুধুমাত্র পঠনযোগ্য নোটিশ বোর্ড",
    newNoticeAlert = "নতুন নোটিশ প্রকাশিত হয়েছে!",
    noticeHeading = "নোটিশের শিরোনাম",
    noticeDetails = "বিস্তারিত বিবরণ",
    noticeAudienceLabel = "কারা নোটিশটি দেখতে পাবে?",
    noticeAudienceAll = "সকল সদস্য (সাধারণ)",
    noticeAudienceOfficialsOnly = "শুধুমাত্র দায়িত্বশীলবৃন্দ",
    officialsNoticeButton = "দায়িত্বশীল নোটিশ",
    officialsOnlyBadge = "শুধু দায়িত্বশীল",
    autoNoticeTag = "স্বয়ংক্রিয় বিজ্ঞপ্তি",
    markAllRead = "সব পঠিত চিহ্নিত করুন",

    chatBoxTitle = "Udvabon চ্যাট বক্স",
    chatRoomTab = "চ্যাট",
    memberListTab = "সদস্য তালিকা",
    callMemberLabel = "কল করুন",
    membersInGroupLabel = "গ্রুপের সদস্যবৃন্দ",
    secretariatChannelName = "সেক্রেটারিয়েট",
    secretariatAccessHint = "সেক্রেটারিয়েট চ্যাট গ্রুপ — শুধুমাত্র নির্বাচিত সেক্রেটারিয়েট সদস্যরাই দেখতে পাবেন",
    manageSecretariatTitle = "সেক্রেটারিয়েট সদস্য ব্যবস্থাপনা",
    manageSecretariatSubtitle = "পরিচালক ও সহকারী পরিচালক নির্দিষ্ট সদস্যদের সেক্রেটারিয়েটে যুক্ত বা বাদ দিতে পারবেন",
    secretariatBadge = "সেক্রেটারিয়েট",
    programPrepChatTitle = "অনুষ্ঠান প্রস্তুতি",
    programPrepChatSubtitle = "নির্বাচিত সদস্যদের জন্য অনুষ্ঠান প্রস্তুতি চ্যাট",
    manageProgramPrepTitle = "অনুষ্ঠান প্রস্তুতি সদস্য ব্যবস্থাপনা",
    chatAccessHintShishu = "আপনি শুধুমাত্র শিশু বিভাগ চ্যাট গ্রুপে যুক্ত আছেন",
    chatAccessHintKishor = "আপনি শুধুমাত্র কিশোর বিভাগ চ্যাট গ্রুপে যুক্ত আছেন",
    chatAccessHintOfficial = "দায়িত্বশীল হিসেবে আপনি শিশু ও কিশোর বিভাগে বার্তা পাঠাতে পারবেন",
    typeMessageHint = "আপনার বার্তা লিখুন...",
    sendButton = "পাঠান",
    attachImage = "ছবি সংযুক্ত করুন",

    aboutTitle = "উদ্ভাবন সাহিত্য সাংস্কৃতিক সংসদ",
    editAboutBanner = "ছবি পরিবর্তন",
    pasteAboutBannerUrlOrPick = "উদ্ভাবন পরিচিতি পেজের উপরের ছবি বাছুন বা ইউআরএল দিন",
    editAboutContent = "তথ্য এডিট",
    foundedYearLabel = "প্রতিষ্ঠাকাল",
    generalDescriptionBnLabel = "সংক্ষিপ্ত পরিচিতি (বাংলা)",
    generalDescriptionEnLabel = "সংক্ষিপ্ত পরিচিতি (English)",
    aboutHistoryTitle = "প্রতিষ্ঠাকাল ও ঐতিহ্য",
    aboutHistoryBody = "জয়পুরহাটের মাটিতে সুস্থ সাহিত্য, ইসলামি সংগীত, হামদ-নাত, আবৃত্তি ও নাট্যচর্চার বিকাশে প্রতিষ্ঠিত 'উদ্ভাবন সাহিত্য সাংস্কৃতিক সংসদ'। তরুণ ও শিশু-কিশোরদের নৈতিকতা, সৃজনশীলতা এবং দেশপ্রেমে উজ্জীবিত করাই আমাদের মূল প্রচেষ্টা।",
    aboutMissionTitle = "আমাদের লক্ষ্য",
    aboutMissionBody = "• নিয়মিত হামদ, নাত, রমজান ও ঈদ সংগীত প্রযোজনা\n• মঞ্চ নাটিকা, আবৃত্তি ও সাংগঠনিক প্রশিক্ষণ কর্মশালা\n• শিশু ও কিশোর বিভাগের প্রতিভা অন্বেষণ ও বার্ষিক অনুষ্ঠান",
    aboutWingsTitle = "উদ্দেশ্য ও বিভাগসমূহ",
    aboutWingsBody = "১. শিশু বিভাগ — কোমলমতি শিশুদের কণ্ঠচর্চা, ছড়া-আবৃত্তি ও নৈতিক শিক্ষা।\n২. কিশোর বিভাগ — সংগীত, নাটিকা, সাহিত্য আসর ও উদ্ভাবন টিভির প্রযোজনা।",
    leadershipTitle = "বর্তমান দায়িত্বশীল পরিষদ",
    leadershipSubtitle = "পদবি পরিবর্তন বা অনুমোদনের সাথে সাথে এই তালিকা স্বয়ংক্রিয়ভাবে হালনাগাদ হয়",
    secretariatHighlightTitle = "সেক্রেটারিয়েট পরিষদ",
    wingSliderHint = "শিশু ও কিশোর বিভাগ দেখতে ডানে-বামে সোয়াইপ বা ট্যাপ করুন",
    sabekSectionTitle = "সাবেক দায়িত্বশীলবৃন্দ (Sabek)",
    sabekSectionSubtitle = "সংগঠনের প্রাক্তন দায়িত্বশীল ও প্রবীণ সদস্যবৃন্দ",
    addSabekButton = "+ সাবেক যোগ করুন",
    tenureLabel = "কার্যকাল (যেমন: ২০১৮–২০২২)",
    connectOnlineTitle = "অফিসিয়াল চ্যানেল ও QR কোড",
    udvabonTvYoutube = "উদ্ভাবন টিভি (YouTube)",
    udvabonFacebook = "অফিসিয়াল ফেসবুক পেজ",
    editLinkButton = "এডিট",
    addNewLinkButton = "+ নতুন লিংক যোগ করুন",
    deleteLinkButton = "মুছুন",
    linkUrlLabel = "লিংক URL (https://...)",
    developedByCredit = "অ্যাপটি নির্মাণ ও উন্নয়ন করেছেন: রাফসান কবির (Rafsan Kabir)",

    selfIdTitle = "আমার প্রোফাইল (সেলফ আইডি)",
    personalDetailsTitle = "নিবন্ধিত পূর্ণাঙ্গ তথ্য",
    memberIdLabel = "সদস্য আইডি",
    editProfileButton = "প্রোফাইল / আইডি এডিট",
    editMemberIdButton = "আইডি এডিট",
    callActionLabel = "কল",
    messageActionLabel = "মেসেজ",
    facebookActionLabel = "ফেসবুক",
    gmailActionLabel = "জিমেইল",
    themeSelectorTitle = "অ্যাপের রঙ ও থিম বাছুন",
    applicationLetterTitle = "আবেদনের দরখাস্ত পত্র",
    applicationLetterSubtitle = "বিষয় ও মূল বক্তব্য লিখলেই প্রস্তুত ফরম্যাটে দরখাস্ত পরিচালকের কাছে যাবে",
    complaintSuggestionTitle = "অভিযোগ ও পরামর্শ",
    complaintSuggestionSubtitle = "সরাসরি পরিচালকের নিকট আপনার অভিযোগ বা পরামর্শ জানান",
    directorControlsTitle = "পরিচালক প্রশাসন প্যানেল",
    directorControlsSubtitle = "সদস্য ব্যবস্থাপনা, পদ পরিবর্তন, পদ যোগ ও স্থগিত নিয়ন্ত্রণ",
    popupManagerTitle = "পপআপ ঘোষণা / ইভেন্ট ম্যানেজার",
    popupManagerSubtitle = "সব ব্যবহারকারীর স্ক্রিনে প্রদর্শনের জন্য পপআপ ব্যানার তৈরি বা বন্ধ করুন",
    googleDriveSyncTitle = "গুগল ড্রাইভ / শিট ব্যাকএন্ড",
    googleDriveSyncSubtitle = "Apps Script Web App URL সংযুক্ত করুন ও কোড দেখুন",
    settingsTitle = "সেটিংস ও অ্যাকাউন্ট",
    languageSetting = "ভাষা (বাংলা / English)",
    notificationsSetting = "নোটিশ পুশ অ্যালার্ট",

    subjectLabel = "বিষয়",
    letterBodyLabel = "দরখাস্তের মূল বক্তব্য লিখুন",
    formalPreviewLabel = "প্রস্তুতকৃত ফরমাল দরখাস্ত প্রিভিউ",
    submitButton = "জমা দিন",
    typeComplaint = "অভিযোগ",
    typeSuggestion = "পরামর্শ",
    sendAnonymously = "নাম গোপন রেখে পাঠান",
    detailsLabel = "বিস্তারিত লিখুন",

    popupTitleBnLabel = "পপআপ শিরোনাম (বাংলা)",
    popupTitleEnLabel = "পপআপ শিরোনাম (English)",
    popupMessageBnLabel = "ঘোষণার বিবরণ (বাংলা)",
    popupMessageEnLabel = "ঘোষণার বিবরণ (English)",
    popupImageLabel = "পপআপ ব্যানার ছবি (ঐচ্ছিক)",
    popupDurationLabel = "মেয়াদ নির্ধারণ করুন",
    popupDaysOption = "নির্দিষ্ট দিন",
    popupIndefiniteOption = "পরিচালক বন্ধ না করা পর্যন্ত সক্রিয়",
    popupDaysCountLabel = "কত দিন সক্রিয় থাকবে?",
    popupPublishButton = "পপআপ প্রকাশ করুন",
    popupRemoveButton = "পপআপ বন্ধ/অপসারণ করুন",
    popupActiveBadge = "পপআপ সক্রিয় আছে",

    registrationRequestsTab = "রেজিস্ট্রেশন অনুরোধ",
    applicationsTab = "দরখাস্ত পত্র",
    complaintsTab = "অভিযোগ ও পরামর্শ",
    acceptYes = "হ্যাঁ (অনুমোদন)",
    rejectNo = "না (বাতিল)",
    markReviewed = "পর্যালোচিত",
    memberManagementTab = "সদস্য তালিকা",
    changePost = "পদ পরিবর্তন",
    suspendAccount = "স্থগিত করুন",
    deleteAccount = "মুছে ফেলুন",
    suspend3Days = "৩ দিন",
    suspend7Days = "৭ দিন",
    suspend1Month = "১ মাস",
    suspendCustomDays = "নিজস্ব দিন",
    customDaysHint = "দিন সংখ্যা লিখুন",
    suspensionReasonHint = "কারণ লিখুন (ঐচ্ছিক)",
    confirmDeleteTitle = "অ্যাকাউন্ট স্থায়ীভাবে মুছবেন?",
    confirmDeleteMessage = "এই সদস্যের অ্যাকাউন্টটি সম্পূর্ণভাবে মুছে ফেলা হবে।",
    appsScriptUrlLabel = "Google Apps Script Web App URL",
    testSyncNow = "এখনই সিঙ্ক করুন",
    viewAppsScriptCode = "Apps Script (Code.gs) ও শিট গাইড দেখুন",
    copyCode = "কোড কপি করুন",
    codeCopiedToast = "Apps Script কোড কপি হয়েছে",
    syncSuccessToast = "গুগল শিটের সাথে সিঙ্ক সম্পন্ন হয়েছে",
    syncFallbackToast = "অফলাইন / লোকাল মোডে চলছে (Apps Script URL যুক্ত করুন)",
    customOfficialPostsTitle = "নতুন / কাস্টম দায়িত্বশীল পদসমূহ",
    addOfficialPostButton = "+ নতুন দায়িত্বশীল পদ যোগ করুন",
    editOfficialPostTitle = "দায়িত্বশীল পদ এডিট করুন",
    postTitleBnLabel = "পদের নাম (বাংলা)",
    postTitleEnLabel = "পদের নাম (English)",
    soundEffectsSetting = "সাউন্ড ইফেক্টস (সতর্কতা ও সাফল্যের শব্দ)",
    requiredFieldErrorHint = "আবশ্যিক ঘর পূরণ করুন"
)

private val ExtrasBn = AppStringsExtras(
    soundEffectsOnDesc = "চালু — ফর্ম, নোটিশ ও চ্যাটের শব্দ সক্রিয়",
    soundEffectsOffDesc = "বন্ধ — সব সাউন্ড ইফেক্টস নীরব আছে",
    soundEffectsTurnedOnToast = "সাউন্ড ইফেক্টস চালু করা হয়েছে ✓",
    soundEffectsTurnedOffToast = "সাউন্ড ইফেক্টস বন্ধ করা হয়েছে",
    newMessageAlertTitle = "নতুন বার্তা",
    openChatAction = "চ্যাট দেখুন",
    dismissAction = "বন্ধ",
    fullscreenVideoLabel = "ফুলস্ক্রিন",
    exitFullscreenLabel = "ফুলস্ক্রিন থেকে বের হন",
    rotateScreenLabel = "স্ক্রিন ঘোরান",
    replayLabel = "পুনরায়",
    muteLabel = "মিউট",
    unmuteLabel = "আনমিউট",
    appMakerBadge = "App Maker",
    appMakerVerifiedAuthNote = "অ্যাপ নির্মাতা অ্যাকাউন্ট (dangerrk121@gmail.com) যাচাইকৃত — নিরাপদ UI কাস্টমাইজেশন অ্যাক্সেস যুক্ত থাকবে।",
    appMakerStudioTitle = "App Maker কাস্টমাইজেশন স্টুডিও",
    appMakerStudioSubtitle = "UI লেআউট, ডায়াগনস্টিকস ও কনফিগারেশন পরিদর্শন (শুধু আপনার স্কোপে)",
    makerTabCustomize = "কাস্টমাইজ",
    makerTabDiagnostics = "ডায়াগনস্টিকস",
    makerTabConfig = "কনফিগ",
    makerResetDefaults = "ডিফল্ট UI রিসেট",
    makerResetConfirm = "UI সেটিংস ডিফল্টে রিসেট হয়েছে ✓",
    makerDirectorLockNote = "স্থায়ী পরিচালক ক্ষমতা শুধুমাত্র rakibccount@gmail.com-এর জন্য সংরক্ষিত; কোনো সাংগঠনিক ডেটা প্রভাবিত হবে না।",
    apexGliderTitle = "Apex Glider",
    apexGliderSubtitle = "অফলাইন গ্লাইডার আর্কেড • যেকোনো সময় খেলুন",
    apexGliderOfflineReady = "অফলাইনে খেলা যায়",
    apexGliderPlayButton = "খেলা শুরু করুন",
    apexGliderPauseButton = "বিরতি",
    apexGliderResumeButton = "চালু করুন",
    apexGliderRetryButton = "আবার খেলুন",
    apexGliderScoreLabel = "স্কোর",
    apexGliderBestScoreLabel = "সেরা স্কোর",
    apexGliderAltitudeLabel = "উচ্চতা",
    apexGliderComboLabel = "কম্বো",
    apexGliderClimbButton = "উপরে উঠুন",
    apexGliderLeftButton = "বামে",
    apexGliderRightButton = "ডানে",
    apexGliderControlsHintMobile = "স্ক্রিনে ট্যাপ/ধরে রাখুন অথবা নিচের বাটন দিয়ে গ্লাইডার নিয়ন্ত্রণ করুন",
    apexGliderControlsHintPc = "কীবোর্ড: Space / W / ↑ উপরে উঠুন • A / D ডানে-বামে • S নিচে • P বিরতি",
    apexGliderSoundOnBadge = "সাউন্ড চালু",
    apexGliderSoundOffBadge = "সেটিংস থেকে সাউন্ড বন্ধ",
    apexGliderGameOverTitle = "উড্ডয়ন সমাপ্ত!",
    apexGliderNewBestBadge = "নতুন সেরা স্কোর!",
    apexGliderBlockedTitle = "খেলা স্থগিত (Director-Enforced Block)",
    apexGliderRevokedBody = "পরিচালক আপনার Apex Glider খেলার অনুমতি স্থগিত করেছেন।",
    apexGliderSuspendedBody = "আপনার অ্যাকাউন্ট সাময়িকভাবে স্থগিত থাকায় Apex Glider খেলা বন্ধ আছে।",
    apexGliderViewOnlyHint = "আপনি গেম স্ক্রিন ও আপনার সেরা স্কোর দেখতে পারবেন, তবে খেলা শুরু করা বন্ধ রাখা হয়েছে।",
    apexGliderViewScreenButton = "Apex Glider দেখুন",
    apexGliderBlockedBadge = "খেলা বন্ধ",
    revokeGameAccessButton = "গেম বন্ধ করুন",
    restoreGameAccessButton = "গেম চালু করুন",
    revokeGameReasonHint = "কারণ লিখুন (ঐচ্ছিক)",
    gameAccessRevokedToast = "সদস্যের Apex Glider খেলার অনুমতি বন্ধ করা হয়েছে",
    gameAccessRestoredToast = "সদস্যের Apex Glider খেলার অনুমতি পুনরায় চালু হয়েছে ✓"
)

val StringsEn = AppStrings(
    appTitleShort = "Udvabon",
    orgFullName = "Udvabon Sahitto Sangscritik Songsod",
    orgLocation = "Joypurhat, Bangladesh",
    splashTagline = "Beacon of Truth, Beauty & Wholesome Culture",
    tapToContinue = "Tap anywhere to continue",

    tabHome = "Home",
    tabNotice = "Notice",
    tabChat = "Chat Box",
    tabAbout = "About",
    tabYou = "You",

    officialInbox = "Official Inbox",
    onlineSynced = "Online Sync",
    offlineMode = "Offline",
    noInternetTitle = "No Internet Connection",
    noInternetSubtitle = "Connect to the internet for live video playback and sync. Your downloaded offline lyrics remain available.",
    retryConnection = "Retry",
    viewOfflineLyrics = "Open Offline Lyrics",
    loadingContent = "Loading Udvabon content...",

    authWelcomeTitle = "Welcome to Udvabon",
    authWelcomeSubtitle = "Udvabon Sahitto Sangscritik Songsod, Joypurhat",
    googleSignInTitle = "Sign in with Google",
    googleSignInSubtitle = "Use your Google account to sync your Udvabon member profile, notices, and live cloud updates.",
    googleSignInButton = "Continue with Google",
    googleSigningInLabel = "Signing in with Google...",
    googleSignInErrorFallback = "Could not complete Google Sign-In. Please try again.",
    switchGoogleAccount = "Switch Google Account",
    completeRegistrationTitle = "Complete Member Registration",
    fullName = "Full Name",
    fatherName = "Father's Name",
    motherName = "Mother's Name",
    mobileNumber = "Mobile Number",
    address = "Address",
    presentAddressTitle = "Present Address",
    permanentAddressTitle = "Permanent Address",
    sameAsPresentAddress = "Same as Present Address",
    villageLabel = "Village",
    postOfficeLabel = "Post Office",
    upazilaLabel = "Upazila",
    districtLabel = "District",
    divisionLabel = "Division",
    dateOfBirthLabel = "Date of Birth (DD-MM-YYYY)",
    educationalInstitutionLabel = "Educational Institution",
    gmail = "Email",
    bloodGroupLabel = "Blood Group",
    facebookAccountOptional = "Facebook Account (Optional)",
    selectPhoto = "Pick Profile Photo",
    changePhoto = "Change Photo",
    selectWing = "Select Wing",
    selectPost = "Select Official Post(s) / Role",
    multiPostSelectionHint = "Official members can hold and select multiple posts simultaneously",
    fixedDirectorUnlockedNote = "Verified permanent Director account (rakibccount@gmail.com) — Director role assigned.",
    initialSetupDirectNote = "Initial Setup Mode: Initial Designated Officials activate directly without prior approval.",
    directorLockedNote = "Director role is permanently assigned — only the fixed Director account can hold this role.",
    officialApprovalNote = "Initial setup is complete — registering for an official post requires Director approval ('Yes') before activation.",
    createAccountButton = "Submit",
    initialSetupSwitchLabel = "Initial Setup Complete (Require Director Approval)",
    initialSetupSwitchHint = "When enabled, subsequent official registrations wait for Director approval ('Yes'). Disable only for initial setup.",
    pendingApprovalTitle = "Awaiting Director Approval",
    pendingApprovalBody = "Your official post registration request has been sent to the Director's inbox. Your account will activate once the Director approves ('Yes').",
    rejectedTitle = "Registration Request Declined",
    rejectedBody = "Your official post registration request was declined by the Director. Please contact Udvabon leadership or sign in with a different Google account.",
    suspendedTitle = "Account Temporarily Suspended",
    suspendedUntilLabel = "Suspended until:",
    logout = "Logout",

    searchHint = "Search by title or lyrics...",
    searchLyricsHint = "Search lyrics by title, lyricist, composer...",
    lyricsButton = "Lyrics",
    dramaThemeButton = "Drama Theme",
    dramasLibraryTitle = "Drama Themes & Casts",
    dramasLibrarySubtitle = "Drama concepts, topics & cast lists — tap any item to view",
    searchDramasHint = "Search dramas by title, topic, or characters...",
    addDramaThemeButton = "+ Add Drama Theme",
    editDramaThemeButton = "Edit",
    dramaTopicLabel = "Drama Topic",
    dramaCharactersLabel = "Characters",
    dramaThemeBodyLabel = "Drama Theme / Script Outline",
    lyricsLibraryTitle = "Song Lyrics Library",
    lyricsLibrarySubtitle = "Song title directory only — tap any title to read full lyrics",
    offlineLyricsTab = "Saved Offline",
    allLyricsTab = "All Lyrics",
    addContent = "Add Content",
    addLyric = "Add Lyric",
    editLyricButton = "Edit Lyric",
    editMediaButton = "Edit Video",
    deleteMediaButton = "Delete",
    downloadOffline = "Download for Offline",
    savedOffline = "Saved Offline ✓",
    removeOffline = "Remove Offline",
    watchVideo = "Play Video",
    openInYoutube = "Watch on YouTube",
    lyricistLabel = "Lyricist",
    composerLabel = "Composer",
    singerLabel = "Singer",
    performanceModeLabel = "Performance Mode",
    soloArtistLabel = "Artist (Solo)",
    groupPerformanceLabel = "Performance (Group)",
    noResultsFound = "No matching items found",
    changeLogo = "Change Logo",
    pasteLogoUrlOrPick = "Pick a logo image or paste a URL",
    changeCoverPhoto = "Change Cover Photo",
    pasteCoverUrlOrPick = "Pick a Home cover banner photo or paste a URL",
    editLocationTitle = "Edit / Remove Home Address",
    deleteLocationButton = "Remove Address",
    editTopicsButton = "Edit Topics",
    topicsManagerTitle = "Topics & Categories Manager",
    addCustomTopicButton = "+ Add Custom Topic",
    addMediaTitle = "Add New Song / Drama / Recitation",
    titleBnLabel = "Title (Bangla)",
    titleEnLabel = "Title (English)",
    youtubeUrlLabel = "YouTube Video URL",
    artistLabel = "Artist / Performers",
    lyricsTextLabel = "Full Lyrics",
    saveButton = "Save",
    cancelButton = "Cancel",

    noticesTitle = "Notice Board",
    postNotice = "Post Notice",
    viewOnlyNoticeHint = "View-only notice board for general students",
    newNoticeAlert = "New notice published!",
    noticeHeading = "Notice Heading",
    noticeDetails = "Full Notice Details",
    noticeAudienceLabel = "Who can see this notice?",
    noticeAudienceAll = "Everyone (General)",
    noticeAudienceOfficialsOnly = "Officials Only",
    officialsNoticeButton = "Officials Notice",
    officialsOnlyBadge = "Officials Only",
    autoNoticeTag = "Auto-Notice",
    markAllRead = "Mark all read",

    chatBoxTitle = "Udvabon Chat Box",
    chatRoomTab = "Chat",
    memberListTab = "Members",
    callMemberLabel = "Call",
    membersInGroupLabel = "Group Members",
    secretariatChannelName = "Secretariat",
    secretariatAccessHint = "Secretariat private chat group — visible only to selected Secretariat members",
    manageSecretariatTitle = "Manage Secretariat",
    manageSecretariatSubtitle = "Director & Assistant Director can add or remove members in the Secretariat group",
    secretariatBadge = "Secretariat",
    programPrepChatTitle = "Program Prep",
    programPrepChatSubtitle = "Dedicated group chat for event preparation",
    manageProgramPrepTitle = "Manage Program Prep Group",
    chatAccessHintShishu = "You have access to the Shishu Wing chat room",
    chatAccessHintKishor = "You have access to the Kishor Wing chat room",
    chatAccessHintOfficial = "As an Official, you can view and chat in both wings",
    typeMessageHint = "Write a message...",
    sendButton = "Send",
    attachImage = "Attach Image",

    aboutTitle = "Udvabon Sahitto Sangscritik Songsod",
    editAboutBanner = "Edit Photo",
    pasteAboutBannerUrlOrPick = "Pick an About header banner image or paste a URL",
    editAboutContent = "Edit Text",
    foundedYearLabel = "Founded Year",
    generalDescriptionBnLabel = "General Description (Bangla)",
    generalDescriptionEnLabel = "General Description (English)",
    aboutHistoryTitle = "Founding & Heritage",
    aboutHistoryBody = "Founded in 2017 in Joypurhat, Bangladesh, Udvabon Sahitto Sangscritik Songsod nurtures wholesome Bengali literature, Hamd, Naat, inspiring music, recitation, and stage drama among children and youth.",
    aboutMissionTitle = "Our Mission",
    aboutMissionBody = "• Regular Hamd, Naat, Ramadan, Eid & patriotic music productions\n• Youth recitation, stage drama & cultural training workshops\n• Child & youth talent nurturing under Shishu & Kishor wings",
    aboutWingsTitle = "Objectives & Wings",
    aboutWingsBody = "1. Shishu Wing — Vocal grooming, rhymes, recitation & moral values for children.\n2. Kishor Wing — Music, drama, literary circles & Udvabon TV productions.",
    leadershipTitle = "Current Leadership & Post Holders",
    leadershipSubtitle = "Automatically updates whenever posts are assigned or updated",
    secretariatHighlightTitle = "Secretariat",
    wingSliderHint = "Tap or swipe between Shishu & Kishor departments",
    sabekSectionTitle = "Sabek (Former Members)",
    sabekSectionSubtitle = "Former designated officials & alumni",
    addSabekButton = "+ Add Sabek",
    tenureLabel = "Tenure (e.g., 2018–2022)",
    connectOnlineTitle = "Official Channels & QR Codes",
    udvabonTvYoutube = "Udvabon TV (YouTube)",
    udvabonFacebook = "Official Facebook Page",
    editLinkButton = "Edit",
    addNewLinkButton = "+ Add Link",
    deleteLinkButton = "Delete",
    linkUrlLabel = "Link URL (https://...)",
    developedByCredit = "App Designed & Developed by Rafsan Kabir",

    selfIdTitle = "You (Self ID)",
    personalDetailsTitle = "Registered Information",
    memberIdLabel = "Member ID",
    editProfileButton = "Edit Profile / ID",
    editMemberIdButton = "Edit ID",
    callActionLabel = "Call",
    messageActionLabel = "Message",
    facebookActionLabel = "Facebook",
    gmailActionLabel = "Gmail",
    themeSelectorTitle = "Personal UI Color Theme",
    applicationLetterTitle = "Application Letter",
    applicationLetterSubtitle = "Enter Subject & Reason to auto-generate a formal Udvabon letter to the Director",
    complaintSuggestionTitle = "Complaints & Suggestions",
    complaintSuggestionSubtitle = "Send feedback or complaints directly to the Director",
    directorControlsTitle = "Director Admin Controls",
    directorControlsSubtitle = "Manage members, assign posts, add custom posts & suspend/delete",
    popupManagerTitle = "Popup Announcement / Event Manager",
    popupManagerSubtitle = "Create or remove a centered announcement popup banner for all users",
    googleDriveSyncTitle = "Google Drive / Sheets Backend",
    googleDriveSyncSubtitle = "Configure Apps Script Web App URL & view setup script",
    settingsTitle = "Settings & Account",
    languageSetting = "Language (বাংলা / English)",
    notificationsSetting = "Notice Push Alerts",

    subjectLabel = "Subject",
    letterBodyLabel = "Main Body / Reason",
    formalPreviewLabel = "Formal Application Preview",
    submitButton = "Submit",
    typeComplaint = "Complaint",
    typeSuggestion = "Suggestion",
    sendAnonymously = "Send anonymously",
    detailsLabel = "Write details",

    popupTitleBnLabel = "Popup Title (Bangla)",
    popupTitleEnLabel = "Popup Title (English)",
    popupMessageBnLabel = "Message (Bangla)",
    popupMessageEnLabel = "Message (English)",
    popupImageLabel = "Popup Banner Image (Optional)",
    popupDurationLabel = "Active Duration",
    popupDaysOption = "Specific Days",
    popupIndefiniteOption = "Until Director Removes",
    popupDaysCountLabel = "Number of active days",
    popupPublishButton = "Publish Popup",
    popupRemoveButton = "Disable / Remove Popup",
    popupActiveBadge = "Popup Active",

    registrationRequestsTab = "Post Requests",
    applicationsTab = "Applications",
    complaintsTab = "Complaints",
    acceptYes = "Yes (Approve)",
    rejectNo = "Reject",
    markReviewed = "Mark Reviewed",
    memberManagementTab = "Members",
    changePost = "Change Post",
    suspendAccount = "Suspend",
    deleteAccount = "Delete",
    suspend3Days = "3 Days",
    suspend7Days = "7 Days",
    suspend1Month = "1 Month",
    suspendCustomDays = "Custom",
    customDaysHint = "Number of days",
    suspensionReasonHint = "Reason (optional)",
    confirmDeleteTitle = "Permanently Delete Account?",
    confirmDeleteMessage = "This member account will be permanently removed.",
    appsScriptUrlLabel = "Google Apps Script Web App URL",
    testSyncNow = "Sync Now",
    viewAppsScriptCode = "View Apps Script (Code.gs) & Sheet Guide",
    copyCode = "Copy Code",
    codeCopiedToast = "Apps Script code copied",
    syncSuccessToast = "Synced with Google Sheets",
    syncFallbackToast = "Running with local offline cache (add Apps Script URL to sync live)",
    customOfficialPostsTitle = "Custom Designated Official Posts",
    addOfficialPostButton = "+ Add New Official Post",
    editOfficialPostTitle = "Edit Official Post",
    postTitleBnLabel = "Post Title (Bangla)",
    postTitleEnLabel = "Post Title (English)",
    soundEffectsSetting = "Sound Effects",
    requiredFieldErrorHint = "This field is required"
)

private val ExtrasEn = AppStringsExtras(
    soundEffectsOnDesc = "On — Alert, success & chat chimes active",
    soundEffectsOffDesc = "Off — App sound effects are muted",
    soundEffectsTurnedOnToast = "Sound effects turned On ✓",
    soundEffectsTurnedOffToast = "Sound effects turned Off",
    newMessageAlertTitle = "New Message",
    openChatAction = "Open Chat",
    dismissAction = "Dismiss",
    fullscreenVideoLabel = "Fullscreen",
    exitFullscreenLabel = "Exit Fullscreen",
    rotateScreenLabel = "Rotate Screen",
    replayLabel = "Replay",
    muteLabel = "Mute",
    unmuteLabel = "Unmute",
    appMakerBadge = "App Maker",
    appMakerVerifiedAuthNote = "App Maker account (dangerrk121@gmail.com) verified — scoped UI customization & diagnostics enabled.",
    appMakerStudioTitle = "App Maker Customization Studio",
    appMakerStudioSubtitle = "Personal UI/layout customizer, diagnostics & config inspector",
    makerTabCustomize = "Customize",
    makerTabDiagnostics = "Diagnostics",
    makerTabConfig = "Config",
    makerResetDefaults = "Reset UI Defaults",
    makerResetConfirm = "Maker UI settings reset to defaults ✓",
    makerDirectorLockNote = "Director authority remains locked strictly to rakibccount@gmail.com; organization workflows & data stay untouched.",
    apexGliderTitle = "Apex Glider",
    apexGliderSubtitle = "Offline sky glider arcade • PC & mobile ready",
    apexGliderOfflineReady = "Offline Ready",
    apexGliderPlayButton = "Start Flight",
    apexGliderPauseButton = "Pause",
    apexGliderResumeButton = "Resume",
    apexGliderRetryButton = "Fly Again",
    apexGliderScoreLabel = "Score",
    apexGliderBestScoreLabel = "Best",
    apexGliderAltitudeLabel = "Altitude",
    apexGliderComboLabel = "Combo",
    apexGliderClimbButton = "Lift",
    apexGliderLeftButton = "Left",
    apexGliderRightButton = "Right",
    apexGliderControlsHintMobile = "Touch & hold the sky or use Lift / Left / Right controls below",
    apexGliderControlsHintPc = "PC Keys: Space / W / ↑ Climb • A / D Steer • S Dive • P Pause",
    apexGliderSoundOnBadge = "Sound On",
    apexGliderSoundOffBadge = "Muted (Settings)",
    apexGliderGameOverTitle = "Flight Ended",
    apexGliderNewBestBadge = "NEW BEST!",
    apexGliderBlockedTitle = "Play Blocked by Director",
    apexGliderRevokedBody = "Your Apex Glider play access has been revoked by the Director.",
    apexGliderSuspendedBody = "Your account is currently suspended, so Apex Glider gameplay is blocked.",
    apexGliderViewOnlyHint = "You can view the game screen and stats, but starting or playing is locked.",
    apexGliderViewScreenButton = "View Apex Glider",
    apexGliderBlockedBadge = "Play Blocked",
    revokeGameAccessButton = "Revoke Game",
    restoreGameAccessButton = "Restore Game",
    revokeGameReasonHint = "Revocation reason (optional)",
    gameAccessRevokedToast = "Apex Glider access revoked for member",
    gameAccessRestoredToast = "Apex Glider access restored for member ✓"
)

fun stringsFor(language: AppLanguage): AppStrings =
    if (language == AppLanguage.BN) StringsBn else StringsEn

val LocalStrings = staticCompositionLocalOf { StringsBn }
