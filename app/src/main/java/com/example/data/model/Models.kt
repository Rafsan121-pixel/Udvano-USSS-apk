package com.example.data.model

import com.squareup.moshi.JsonClass

const val FIXED_DIRECTOR_EMAIL = "rakibccount@gmail.com"
const val APP_MAKER_EMAIL = "dangerrk121@gmail.com"

fun isPermanentDirectorEmail(email: String?): Boolean =
    email?.trim()?.equals(FIXED_DIRECTOR_EMAIL, ignoreCase = true) == true

fun isAppMakerEmail(email: String?): Boolean =
    email?.trim()?.equals(APP_MAKER_EMAIL, ignoreCase = true) == true

enum class MakerUiDensity {
    COMPACT,
    BALANCED,
    SPACIOUS
}

enum class MakerCornerStyle {
    SHARP,
    ROUNDED,
    PILL
}

enum class MakerGlassContrast {
    SOFT,
    STANDARD,
    HIGH
}

@JsonClass(generateAdapter = true)
data class MakerUiConfig(
    val density: MakerUiDensity = MakerUiDensity.BALANCED,
    val cornerStyle: MakerCornerStyle = MakerCornerStyle.ROUNDED,
    val glassContrast: MakerGlassContrast = MakerGlassContrast.STANDARD,
    val fontScale: Float = 1.0f
)

enum class AppLanguage {
    BN, EN
}

enum class AppThemeOption {
    ORANGE,
    GREEN,
    SKY_BLUE,
    PINK,
    LAVENDER,
    BLACK
}

enum class Wing {
    SHISHU,
    KISHOR
}

enum class UserRole(val hierarchyRank: Int) {
    DIRECTOR(1),
    ASSISTANT_DIRECTOR(2),
    BM_SECRETARY(3),
    SHISHU_DIRECTOR(4),
    SHISHU_ASST_DIRECTOR(5),
    KISHOR_DIRECTOR(6),
    KISHOR_ASST_DIRECTOR(7),
    CUSTOM_OFFICIAL(7),
    STUDENT(8);

    val isOfficial: Boolean
        get() = this != STUDENT

    val canAddContentAndLyrics: Boolean
        get() = this == DIRECTOR || this == ASSISTANT_DIRECTOR

    val isDirector: Boolean
        get() = this == DIRECTOR

    val canManageSecretariat: Boolean
        get() = this == DIRECTOR || this == ASSISTANT_DIRECTOR
}

enum class ChatChannel {
    SHISHU,
    KISHOR,
    SECRETARIAT,
    PROGRAM_PREP
}

enum class PerformanceMode {
    SOLO,
    GROUP
}

fun generateNextMemberId(
    existingIds: Collection<String>,
    wing: Wing,
    isOfficial: Boolean
): String {
    val prefix = when {
        isOfficial -> "UD-a"
        wing == Wing.SHISHU -> "UD-c"
        else -> "UD-k"
    }
    val regex = Regex("^${Regex.escape(prefix)}(\\d+)$", RegexOption.IGNORE_CASE)
    val maxNum = existingIds.mapNotNull { id ->
        regex.matchEntire(id.trim())?.groupValues?.getOrNull(1)?.toIntOrNull()
    }.maxOrNull()
    val nextNum = if (maxNum == null) 1 else maxNum + 7
    return "$prefix${nextNum.toString().padStart(3, '0')}"
}

enum class NoticeAudience {
    ALL,
    OFFICIALS_ONLY
}

enum class AccountStatus {
    ACTIVE,
    PENDING_APPROVAL,
    SUSPENDED,
    REJECTED
}

enum class ContentCategory {
    ALL,
    SONG,
    DRAMA,
    RECITATION
}

enum class SongSubCategory {
    ALL,
    HAMD,
    NAAT,
    RAMADAN,
    EID,
    JIBONMUKHI,
    PATRIOTIC
}

@JsonClass(generateAdapter = true)
data class StructuredAddress(
    val village: String = "",
    val postOffice: String = "",
    val upazila: String = "",
    val district: String = "",
    val division: String = ""
) {
    fun formatted(): String =
        listOf(village, postOffice, upazila, district, division)
            .filter { it.isNotBlank() }
            .joinToString(", ")
}

@JsonClass(generateAdapter = true)
data class UserAccount(
    val id: String,
    val fullName: String,
    val fatherName: String = "",
    val motherName: String = "",
    val mobile: String,
    val address: String = "",
    val presentAddress: StructuredAddress = StructuredAddress(),
    val permanentAddress: StructuredAddress = StructuredAddress(),
    val gmail: String,
    val facebookLink: String = "",
    val bloodGroup: String = "",
    val memberId: String = "",
    val dateOfBirth: String = "",
    val educationalInstitution: String = "",
    val photoUri: String? = null,
    val wing: Wing,
    val role: UserRole,
    val requestedRole: UserRole = role,
    val additionalRoles: List<UserRole> = emptyList(),
    val additionalCustomPosts: List<CustomOfficialPost> = emptyList(),
    val customPostId: String? = null,
    val customPostTitleBn: String = "",
    val customPostTitleEn: String = "",
    val requestedCustomPostId: String? = customPostId,
    val requestedCustomPostTitleBn: String = customPostTitleBn,
    val requestedCustomPostTitleEn: String = customPostTitleEn,
    val requestedAdditionalRoles: List<UserRole> = emptyList(),
    val requestedAdditionalCustomPosts: List<CustomOfficialPost> = emptyList(),
    val status: AccountStatus = AccountStatus.ACTIVE,
    val isSecretariat: Boolean = false,
    val isProgramPrepMember: Boolean = false,
    val gameAccessRevoked: Boolean = false,
    val gameRevocationReason: String? = null,
    val suspendedUntilMillis: Long? = null,
    val suspensionReason: String? = null,
    val joinedAtMillis: Long = System.currentTimeMillis()
) {
    val isGamePlayBlocked: Boolean
        get() = status == AccountStatus.SUSPENDED || gameAccessRevoked

    val canPlayApexGlider: Boolean
        get() = status == AccountStatus.ACTIVE && !gameAccessRevoked

    fun activeBuiltInRoles(): List<UserRole> {
        val extras = additionalRoles.filter { it != UserRole.CUSTOM_OFFICIAL && it != UserRole.STUDENT }
        val primary = if (role != UserRole.CUSTOM_OFFICIAL && role != UserRole.STUDENT) listOf(role) else emptyList()
        val combined = (primary + extras).distinct().sortedBy { it.hierarchyRank }
        if (combined.isNotEmpty()) return combined
        return if (activeCustomPosts().isEmpty()) listOf(UserRole.STUDENT) else emptyList()
    }

    fun activeCustomPosts(): List<CustomOfficialPost> {
        val primary = if (role == UserRole.CUSTOM_OFFICIAL && !customPostId.isNullOrBlank()) {
            listOf(
                CustomOfficialPost(
                    id = customPostId,
                    titleBn = customPostTitleBn,
                    titleEn = customPostTitleEn,
                    defaultWing = wing
                )
            )
        } else emptyList()
        return (primary + additionalCustomPosts).distinctBy { it.id }
    }

    fun requestedBuiltInRoles(): List<UserRole> {
        val extras = requestedAdditionalRoles.filter { it != UserRole.CUSTOM_OFFICIAL && it != UserRole.STUDENT }
        val primary = if (requestedRole != UserRole.CUSTOM_OFFICIAL && requestedRole != UserRole.STUDENT) {
            listOf(requestedRole)
        } else emptyList()
        val combined = (primary + extras).distinct().sortedBy { it.hierarchyRank }
        if (combined.isNotEmpty()) return combined
        return if (requestedCustomPosts().isEmpty()) listOf(UserRole.STUDENT) else emptyList()
    }

    fun requestedCustomPosts(): List<CustomOfficialPost> {
        val primary = if (requestedRole == UserRole.CUSTOM_OFFICIAL && !requestedCustomPostId.isNullOrBlank()) {
            listOf(
                CustomOfficialPost(
                    id = requestedCustomPostId,
                    titleBn = requestedCustomPostTitleBn,
                    titleEn = requestedCustomPostTitleEn,
                    defaultWing = wing
                )
            )
        } else emptyList()
        return (primary + requestedAdditionalCustomPosts).distinctBy { it.id }
    }

    val highestPriorityRole: UserRole
        get() {
            val builtInTop = activeBuiltInRoles().minByOrNull { it.hierarchyRank }
            val customTop = if (activeCustomPosts().isNotEmpty()) UserRole.CUSTOM_OFFICIAL else null
            return listOfNotNull(builtInTop, customTop).minByOrNull { it.hierarchyRank } ?: role
        }

    fun displayPostTitle(language: AppLanguage): String =
        activeCustomPosts().joinToString(", ") { post ->
            if (language == AppLanguage.BN) post.titleBn.ifBlank { post.titleEn }
            else post.titleEn.ifBlank { post.titleBn }
        }

    fun displayRequestedPostTitle(language: AppLanguage): String =
        requestedCustomPosts().joinToString(", ") { post ->
            if (language == AppLanguage.BN) post.titleBn.ifBlank { post.titleEn }
            else post.titleEn.ifBlank { post.titleBn }
        }

    val displayPresentAddress: String
        get() = presentAddress.formatted().ifBlank { address }

    val displayPermanentAddress: String
        get() = permanentAddress.formatted().ifBlank { address }
}

@JsonClass(generateAdapter = true)
data class MediaContent(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val category: ContentCategory,
    val subCategory: SongSubCategory = SongSubCategory.ALL,
    val topicLabel: String = "",
    val youtubeUrl: String,
    val lyricId: String? = null,
    val artistName: String = "",
    val addedByName: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class LyricItem(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val subCategory: SongSubCategory = SongSubCategory.HAMD,
    val topicLabel: String = "",
    val lyricist: String = "",
    val composer: String = "",
    val singer: String = "",
    val performanceMode: PerformanceMode = PerformanceMode.SOLO,
    val lyricsText: String,
    val youtubeUrl: String? = null,
    val addedByName: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val isOfflineSaved: Boolean = false
)

@JsonClass(generateAdapter = true)
data class DramaItem(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val topic: String = "",
    val characters: String = "",
    val themeText: String,
    val youtubeUrl: String? = null,
    val addedByName: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class NoticeItem(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val bodyBn: String,
    val bodyEn: String,
    val authorName: String,
    val authorRole: UserRole,
    val authorCustomTitle: String = "",
    val audience: NoticeAudience = NoticeAudience.ALL,
    val dateLabel: String,
    val isAutoGenerated: Boolean = false,
    val isRead: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class ChatMessage(
    val id: String,
    val wing: Wing,
    val channel: ChatChannel? = null,
    val senderId: String,
    val senderName: String,
    val senderRole: UserRole,
    val senderCustomTitle: String = "",
    val senderPhotoUri: String? = null,
    val text: String,
    val attachmentUri: String? = null,
    val reactions: Map<String, Int> = emptyMap(),
    val myReactions: List<String> = emptyList(),
    val timeLabel: String,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val effectiveChannel: ChatChannel
        get() = channel ?: if (wing == Wing.SHISHU) ChatChannel.SHISHU else ChatChannel.KISHOR
}

@JsonClass(generateAdapter = true)
data class ApplicationLetter(
    val id: String,
    val applicantId: String,
    val applicantName: String,
    val applicantRole: UserRole,
    val applicantWing: Wing,
    val subject: String,
    val body: String,
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val directorNote: String = "",
    val dateLabel: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class ComplaintSuggestion(
    val id: String,
    val senderId: String,
    val senderName: String,
    val isComplaint: Boolean,
    val isAnonymous: Boolean = false,
    val subject: String,
    val details: String,
    val status: String = "OPEN", // OPEN, REVIEWED
    val dateLabel: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class PopupBanner(
    val id: String = "pop_default",
    val titleBn: String = "",
    val titleEn: String = "",
    val messageBn: String = "",
    val messageEn: String = "",
    val imageUrl: String = "",
    val isActive: Boolean = false,
    val isIndefinite: Boolean = false,
    val expiresAtMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    fun isCurrentlyValid(nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (!isActive) return false
        if (isIndefinite) return true
        return expiresAtMillis == null || nowMillis <= expiresAtMillis
    }
}

@JsonClass(generateAdapter = true)
data class CustomOfficialPost(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val defaultWing: Wing = Wing.KISHOR,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class CustomLinkItem(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val url: String
)

@JsonClass(generateAdapter = true)
data class AboutContent(
    val foundedYear: String = "২০১৭",
    val generalDescriptionBn: String = "উদ্ভাবন সাহিত্য সাংস্কৃতিক সংসদ জয়পুরহাটের একটি সুস্থ সাহিত্য ও সাংস্কৃতিক সংগঠন।",
    val generalDescriptionEn: String = "Udvabon Sahitto Sangscritik Songsod is a wholesome literary and cultural organization in Joypurhat.",
    val historyTitleBn: String = "প্রতিষ্ঠাকাল ও ঐতিহ্য",
    val historyTitleEn: String = "Founding & Heritage",
    val historyBodyBn: String = "২০১৭ সালে জয়পুরহাটের মাটিতে সুস্থ সাহিত্য, ইসলামি সংগীত, হামদ-নাত, আবৃত্তি ও নাট্যচর্চার বিকাশে প্রতিষ্ঠিত হয় 'উদ্ভাবন সাহিত্য সাংস্কৃতিক সংসদ'।",
    val historyBodyEn: String = "Founded in 2017 in Joypurhat, Bangladesh, Udvabon Sahitto Sangscritik Songsod nurtures wholesome Bengali literature, Hamd, Naat, inspiring music, recitation, and stage drama.",
    val missionTitleBn: String = "আমাদের লক্ষ্য",
    val missionTitleEn: String = "Our Mission",
    val missionBodyBn: String = "• নিয়মিত হামদ, নাত, রমজান ও ঈদ সংগীত প্রযোজনা\n• মঞ্চ নাটিকা, আবৃত্তি ও সাংগঠনিক প্রশিক্ষণ কর্মশালা\n• তরুণ ও শিশু-কিশোরদের নৈতিকতা, সৃজনশীলতা এবং দেশপ্রেমে উজ্জীবিত করা",
    val missionBodyEn: String = "• Regular Hamd, Naat, Ramadan, Eid & patriotic music productions\n• Youth recitation, stage drama & cultural training workshops\n• Inspiring children and youth with moral values, creativity, and patriotism",
    val objectivesTitleBn: String = "উদ্দেশ্য ও বিভাগসমূহ",
    val objectivesTitleEn: String = "Objectives & Wings",
    val objectivesBodyBn: String = "১. শিশু বিভাগ — কোমলমতি শিশুদের কণ্ঠচর্চা, ছড়া-আবৃত্তি ও নৈতিক শিক্ষা।\n২. কিশোর বিভাগ — সংগীত, নাটিকা, সাহিত্য আসর ও উদ্ভাবন টিভির প্রযোজনা।",
    val objectivesBodyEn: String = "1. Shishu Wing — Vocal grooming, rhymes, recitation & moral values for children.\n2. Kishor Wing — Music, drama, literary circles & Udvabon TV productions."
)

@JsonClass(generateAdapter = true)
data class SabekMember(
    val id: String,
    val name: String,
    val postTitle: String = "",
    val mobile: String = "",
    val tenure: String = "",
    val note: String = ""
)

@JsonClass(generateAdapter = true)
data class CustomTopicItem(
    val id: String,
    val scope: String = "SONG_SUB",
    val titleBn: String,
    val titleEn: String
)

@JsonClass(generateAdapter = true)
data class OrgSettings(
    val orgNameBn: String = "উদ্ভাবন সাহিত্য সাংস্কৃতিক সংসদ",
    val orgNameEn: String = "Udvabon Sahitto Sangscritik Songsod",
    val locationBn: String = "জয়পুরহাট, বাংলাদেশ",
    val locationEn: String = "Joypurhat, Bangladesh",
    val foundedYear: String = "২০১৭",
    val logoUrl: String = "",
    val coverPhotoUrl: String = "",
    val aboutBannerImageUrl: String = "",
    val youtubeTitleBn: String = "উদ্ভাবন টিভি (YouTube)",
    val youtubeTitleEn: String = "Udvabon TV (YouTube)",
    val youtubeChannelUrl: String = "https://www.youtube.com/@udvabonjoy",
    val facebookTitleBn: String = "অফিসিয়াল ফেসবুক পেজ",
    val facebookTitleEn: String = "Official Facebook Page",
    val facebookPageUrl: String = "https://www.facebook.com/udvabonjoy",
    val customOfficialPosts: List<CustomOfficialPost> = emptyList(),
    val customLinks: List<CustomLinkItem> = emptyList(),
    val customTopics: List<CustomTopicItem> = emptyList(),
    val topicOverrides: Map<String, String> = emptyMap(),
    val sabekMembers: List<SabekMember> = emptyList(),
    val aboutContent: AboutContent = AboutContent(),
    val initialSetupComplete: Boolean = true,
    val appsScriptWebAppUrl: String = "",
    val activePopup: PopupBanner? = null
)

enum class BottomTab {
    HOME,
    NOTICE,
    CHAT,
    ABOUT,
    YOU
}
