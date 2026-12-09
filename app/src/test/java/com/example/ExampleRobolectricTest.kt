package com.example

import android.app.Application
import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.example.data.OrgDefaults
import com.example.data.model.AboutContent
import com.example.data.model.AccountStatus
import com.example.data.model.ApplicationLetter
import com.example.data.model.ChatChannel
import com.example.data.model.ChatMessage
import com.example.data.model.ComplaintSuggestion
import com.example.data.model.LyricItem
import com.example.data.model.MediaContent
import com.example.data.model.NoticeAudience
import com.example.data.model.NoticeItem
import com.example.data.model.OrgSettings
import com.example.data.model.StructuredAddress
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.model.Wing
import com.example.data.remote.OrgConfigState
import com.example.data.remote.UdvabonCloudRepository
import com.example.ui.UdvabonViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

private class FakeUdvabonCloudRepository : UdvabonCloudRepository {
    val orgConfigFlow = MutableStateFlow(
        OrgConfigState(
            settings = OrgDefaults.defaultOrgSettings,
            existsInCloud = false,
            hasDirector = false,
            directorUid = null
        )
    )
    val usersFlow = MutableStateFlow<List<UserAccount>>(emptyList())
    val mediaFlow = MutableStateFlow<List<MediaContent>>(emptyList())
    val lyricsFlow = MutableStateFlow<List<LyricItem>>(emptyList())
    val noticesFlow = MutableStateFlow<List<NoticeItem>>(emptyList())
    val chatsFlow = MutableStateFlow<List<ChatMessage>>(emptyList())
    val applicationsFlow = MutableStateFlow<List<ApplicationLetter>>(emptyList())
    val complaintsFlow = MutableStateFlow<List<ComplaintSuggestion>>(emptyList())

    override fun observeOrgSettings(): Flow<Result<OrgConfigState>> =
        orgConfigFlow.map { Result.success(it) }

    override fun observeOwnUser(uid: String): Flow<Result<UserAccount?>> =
        usersFlow.map { list -> Result.success(list.firstOrNull { it.id == uid }) }

    override fun observeDirectoryUsers(uid: String, isOfficial: Boolean): Flow<Result<List<UserAccount>>> =
        usersFlow.map { list ->
            val filtered = if (isOfficial) list
            else list.filter { it.status == AccountStatus.ACTIVE || it.id == uid }
            Result.success(filtered)
        }

    override fun observeMedia(): Flow<Result<List<MediaContent>>> =
        mediaFlow.map { Result.success(it) }

    override fun observeLyrics(): Flow<Result<List<LyricItem>>> =
        lyricsFlow.map { Result.success(it) }

    override fun observeNotices(isOfficial: Boolean): Flow<Result<List<NoticeItem>>> =
        noticesFlow.map { list ->
            Result.success(list.filter { it.audience == NoticeAudience.ALL || isOfficial })
        }

    override fun observeChats(channels: List<ChatChannel>, currentUid: String): Flow<Result<List<ChatMessage>>> =
        chatsFlow.map { list ->
            Result.success(list.filter { it.effectiveChannel in channels })
        }

    override fun observeApplications(uid: String, isOfficial: Boolean): Flow<Result<List<ApplicationLetter>>> =
        applicationsFlow.map { list ->
            Result.success(if (isOfficial) list else list.filter { it.applicantId == uid })
        }

    override fun observeComplaints(uid: String, isOfficial: Boolean): Flow<Result<List<ComplaintSuggestion>>> =
        complaintsFlow.map { list ->
            Result.success(if (isOfficial) list else list.filter { it.senderId == uid })
        }

    override suspend fun registerUser(
        user: UserAccount,
        isFirstDirectorOnboarding: Boolean,
        orgConfigState: OrgConfigState
    ): Result<Unit> {
        usersFlow.value = usersFlow.value.filterNot { it.id == user.id } + user
        if (isFirstDirectorOnboarding) {
            orgConfigFlow.value = orgConfigFlow.value.copy(
                existsInCloud = true,
                hasDirector = true,
                directorUid = user.id
            )
        }
        return Result.success(Unit)
    }

    override suspend fun updateUserWithRoster(
        user: UserAccount,
        clearedOptionalFields: Set<String>
    ): Result<Unit> {
        usersFlow.value = usersFlow.value.map { if (it.id == user.id) user else it }
        return Result.success(Unit)
    }

    override suspend fun updateSecretariatMember(userId: String, isSecretariat: Boolean): Result<Unit> {
        usersFlow.value = usersFlow.value.map {
            if (it.id == userId) it.copy(isSecretariat = isSecretariat) else it
        }
        return Result.success(Unit)
    }

    override suspend fun deleteUserAccount(userId: String): Result<Unit> {
        usersFlow.value = usersFlow.value.filterNot { it.id == userId }
        return Result.success(Unit)
    }

    override suspend fun handoverDirector(
        outgoingDirector: UserAccount,
        incomingDirector: UserAccount
    ): Result<Unit> {
        usersFlow.value = usersFlow.value.map {
            when (it.id) {
                outgoingDirector.id -> outgoingDirector
                incomingDirector.id -> incomingDirector
                else -> it
            }
        }
        orgConfigFlow.value = orgConfigFlow.value.copy(
            hasDirector = true,
            directorUid = incomingDirector.id
        )
        return Result.success(Unit)
    }

    override suspend fun saveOrgSettings(
        updatedSettings: OrgSettings,
        affectedUsers: List<UserAccount>
    ): Result<Unit> {
        orgConfigFlow.value = orgConfigFlow.value.copy(
            settings = updatedSettings,
            existsInCloud = true
        )
        if (affectedUsers.isNotEmpty()) {
            val map = affectedUsers.associateBy { it.id }
            usersFlow.value = usersFlow.value.map { map[it.id] ?: it }
        }
        return Result.success(Unit)
    }

    override suspend fun addMedia(media: MediaContent, addedById: String): Result<Unit> {
        mediaFlow.value = listOf(media) + mediaFlow.value
        return Result.success(Unit)
    }

    override suspend fun addLyric(lyric: LyricItem, addedById: String): Result<Unit> {
        lyricsFlow.value = listOf(lyric) + lyricsFlow.value
        return Result.success(Unit)
    }

    override suspend fun addNotice(notice: NoticeItem, authorId: String): Result<Unit> {
        noticesFlow.value = listOf(notice) + noticesFlow.value
        return Result.success(Unit)
    }

    override suspend fun addChatMessage(message: ChatMessage): Result<Unit> {
        chatsFlow.value = chatsFlow.value + message
        return Result.success(Unit)
    }

    override suspend fun toggleChatReaction(messageId: String, emoji: String, uid: String): Result<Unit> {
        chatsFlow.value = chatsFlow.value.map { msg ->
            if (msg.id != messageId) msg
            else {
                val updatedCounts = msg.reactions.toMutableMap()
                val updatedMine = msg.myReactions.toMutableList()
                if (emoji in updatedMine) {
                    updatedMine.remove(emoji)
                    val nextCount = (updatedCounts[emoji] ?: 1) - 1
                    if (nextCount > 0) updatedCounts[emoji] = nextCount else updatedCounts.remove(emoji)
                } else {
                    updatedMine.add(emoji)
                    updatedCounts[emoji] = (updatedCounts[emoji] ?: 0) + 1
                }
                msg.copy(reactions = updatedCounts, myReactions = updatedMine)
            }
        }
        return Result.success(Unit)
    }

    override suspend fun addApplication(letter: ApplicationLetter): Result<Unit> {
        applicationsFlow.value = listOf(letter) + applicationsFlow.value
        return Result.success(Unit)
    }

    override suspend fun updateApplicationStatus(applicationId: String, status: String): Result<Unit> {
        applicationsFlow.value = applicationsFlow.value.map {
            if (it.id == applicationId) it.copy(status = status) else it
        }
        return Result.success(Unit)
    }

    override suspend fun addComplaint(complaint: ComplaintSuggestion): Result<Unit> {
        complaintsFlow.value = listOf(complaint) + complaintsFlow.value
        return Result.success(Unit)
    }

    override suspend fun markComplaintReviewed(complaintId: String): Result<Unit> {
        complaintsFlow.value = complaintsFlow.value.map {
            if (it.id == complaintId) it.copy(status = "REVIEWED") else it
        }
        return Result.success(Unit)
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private fun idle() {
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun newVm(
        repo: FakeUdvabonCloudRepository,
        uid: String,
        email: String = "$uid@gmail.com",
        name: String = uid
    ): UdvabonViewModel {
        val app = ApplicationProvider.getApplicationContext<Application>()
        return UdvabonViewModel(
            application = app,
            currentUserId = uid,
            authenticatedEmail = email,
            authenticatedDisplayName = name,
            repository = repo
        ).also { idle() }
    }

    @Test
    fun `app name matches USSS`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("USSS", context.getString(R.string.app_name))
    }

    @Test
    fun `fresh production cloud starts completely empty with no seeded demo data`() {
        val repo = FakeUdvabonCloudRepository()
        val vm = newVm(repo, "fresh_user_1")

        val state = vm.uiState.value
        assertTrue(state.profileLoaded)
        assertTrue(state.orgConfigLoaded)
        assertNull(state.activeUser)
        assertFalse(state.hasActiveDirector)
        assertFalse(state.orgSettings.initialSetupComplete)
        assertTrue(state.users.isEmpty())
        assertTrue(state.mediaItems.isEmpty())
        assertTrue(state.lyrics.isEmpty())
        assertTrue(state.notices.isEmpty())
        assertTrue(state.chats.isEmpty())
        assertTrue(state.applications.isEmpty())
        assertTrue(state.complaints.isEmpty())
        assertNull(state.visiblePopup)
        assertEquals("https://www.youtube.com/@udvabonjoy", state.orgSettings.youtubeChannelUrl)
        assertEquals("https://www.facebook.com/udvabonjoy", state.orgSettings.facebookPageUrl)
        assertFalse(state.orgSettings.youtubeChannelUrl.contains("sosasbd"))
        assertFalse(state.orgSettings.facebookPageUrl.contains("sosasbd"))
    }

    @Test
    fun `first director rule unlocks first director registration and locks subsequent director claims`() {
        val repo = FakeUdvabonCloudRepository()
        val dirVm = newVm(repo, "uid_dir_1")

        assertFalse(dirVm.uiState.value.hasActiveDirector)
        val firstDirector = dirVm.registerUser(
            fullName = "First Director",
            fatherName = "Father Name",
            motherName = "Mother Name",
            mobile = "01711000000",
            presentAddress = StructuredAddress("Shibpur", "Joypurhat", "Joypurhat Sadar", "Joypurhat", "Rajshahi"),
            permanentAddress = StructuredAddress("Shibpur", "Joypurhat", "Joypurhat Sadar", "Joypurhat", "Rajshahi"),
            gmail = "dir@gmail.com",
            facebookLink = "",
            dateOfBirth = "01-01-1998",
            educationalInstitution = "Joypurhat Govt College",
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRole = UserRole.DIRECTOR
        )
        idle()

        assertNotNull(firstDirector)
        assertEquals(UserRole.DIRECTOR, dirVm.uiState.value.activeUser?.role)
        assertEquals(AccountStatus.ACTIVE, dirVm.uiState.value.activeUser?.status)
        assertTrue(dirVm.uiState.value.hasActiveDirector)

        // Second user attempting DIRECTOR registration is blocked
        val secondVm = newVm(repo, "uid_user_2")
        assertTrue(secondVm.uiState.value.hasActiveDirector)
        val blocked = secondVm.registerUser(
            fullName = "Blocked Attempt",
            mobile = "01700000000",
            gmail = "user2@gmail.com",
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRole = UserRole.DIRECTOR
        )
        idle()
        assertNull(blocked)
        assertNotNull(secondVm.uiState.value.errorMessage)
    }

    @Test
    fun `initial setup allows initial officials directly then post setup requires director approval`() {
        val repo = FakeUdvabonCloudRepository()
        val dirVm = newVm(repo, "uid_dir")
        dirVm.registerUser(
            fullName = "Initial Director",
            mobile = "01700000001",
            gmail = "initdir@gmail.com",
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRole = UserRole.DIRECTOR
        )
        idle()

        // Initial setup incomplete -> Assistant Director activates directly without prior approval
        val asstVm = newVm(repo, "uid_asst")
        val initialAsst = asstVm.registerUser(
            fullName = "Initial Asst Director",
            mobile = "01700000002",
            gmail = "initasst@gmail.com",
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRole = UserRole.ASSISTANT_DIRECTOR
        )
        idle()
        assertNotNull(initialAsst)
        assertEquals(AccountStatus.ACTIVE, initialAsst?.status)
        assertEquals(UserRole.ASSISTANT_DIRECTOR, initialAsst?.role)

        // Director marks initial setup complete
        dirVm.setInitialSetupComplete(true)
        idle()
        assertTrue(dirVm.uiState.value.orgSettings.initialSetupComplete)

        // Subsequent official registration requires Director approval
        val shishuVm = newVm(repo, "uid_shishu_dir")
        val laterOfficial = shishuVm.registerUser(
            fullName = "Subsequent Shishu Director",
            mobile = "01700000003",
            gmail = "shishu@gmail.com",
            photoUri = null,
            wing = Wing.SHISHU,
            requestedRole = UserRole.SHISHU_DIRECTOR
        )
        idle()
        assertEquals(AccountStatus.PENDING_APPROVAL, laterOfficial?.status)
        assertEquals(AccountStatus.PENDING_APPROVAL, shishuVm.uiState.value.activeUser?.status)

        // Student registers directly even after setup complete
        val stuVm = newVm(repo, "uid_stu")
        val student = stuVm.registerUser(
            fullName = "General Student",
            mobile = "01733000000",
            gmail = "stu@gmail.com",
            photoUri = null,
            wing = Wing.SHISHU,
            requestedRole = UserRole.STUDENT
        )
        idle()
        assertEquals(AccountStatus.ACTIVE, student?.status)
        assertEquals(UserRole.STUDENT, student?.role)
    }

    @Test
    fun `director handover transfers role and posts auto notice`() {
        val repo = FakeUdvabonCloudRepository()
        val dirVm = newVm(repo, "uid_dir")
        dirVm.registerUser(
            fullName = "Outgoing Director",
            mobile = "01711000001",
            gmail = "dir@gmail.com",
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRole = UserRole.DIRECTOR
        )
        idle()

        val asstVm = newVm(repo, "uid_asst")
        asstVm.registerUser(
            fullName = "Incoming Director",
            mobile = "01711000002",
            gmail = "asst@gmail.com",
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRole = UserRole.ASSISTANT_DIRECTOR
        )
        idle()

        val noticesBefore = dirVm.uiState.value.notices.size
        dirVm.handoverDirector("uid_asst", UserRole.ASSISTANT_DIRECTOR)
        idle()

        assertEquals("uid_asst", dirVm.uiState.value.currentDirector?.id)
        assertEquals(UserRole.ASSISTANT_DIRECTOR, dirVm.uiState.value.activeUser?.role)
        assertEquals(UserRole.DIRECTOR, asstVm.uiState.value.activeUser?.role)
        assertEquals(noticesBefore + 1, asstVm.uiState.value.notices.size)
        assertTrue(asstVm.uiState.value.notices.first().isAutoGenerated)
    }

    @Test
    fun `director can edit about banner narrative and social links while students cannot`() {
        val repo = FakeUdvabonCloudRepository()
        val dirVm = newVm(repo, "uid_dir")
        dirVm.registerUser(
            fullName = "Director",
            mobile = "01711000001",
            gmail = "dir@gmail.com",
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRole = UserRole.DIRECTOR
        )
        idle()

        val stuVm = newVm(repo, "uid_stu")
        stuVm.registerUser(
            fullName = "Student",
            mobile = "01711000002",
            gmail = "stu@gmail.com",
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRole = UserRole.STUDENT
        )
        idle()

        // Student cannot update About banner
        stuVm.updateAboutBannerImage("https://example.com/blocked.jpg")
        idle()
        assertEquals("", stuVm.uiState.value.orgSettings.aboutBannerImageUrl)

        // Director updates About banner, text, and links
        dirVm.updateAboutBannerImage("https://example.com/about_hero.jpg")
        dirVm.updateAboutContent(
            AboutContent(
                foundedYear = "২০১৬",
                generalDescriptionBn = "নতুন সাধারণ বিবরণ",
                generalDescriptionEn = "Updated general overview",
                historyTitleBn = "ইতিহাস",
                historyTitleEn = "History",
                historyBodyBn = "হালনাগাদ ইতিহাস",
                historyBodyEn = "Updated history",
                missionTitleBn = "লক্ষ্য",
                missionTitleEn = "Mission",
                missionBodyBn = "হালনাগাদ লক্ষ্য",
                missionBodyEn = "Updated mission",
                objectivesTitleBn = "উদ্দেশ্য",
                objectivesTitleEn = "Objectives",
                objectivesBodyBn = "হালনাগাদ উদ্দেশ্য",
                objectivesBodyEn = "Updated objectives"
            )
        )
        dirVm.updatePrimaryChannelLink(
            isYoutube = true,
            titleBn = "উদ্ভাবন টিভি অফিসিয়াল",
            titleEn = "Udvabon TV Official",
            url = "https://www.youtube.com/@udvabonjoy"
        )
        dirVm.upsertCustomLink(
            existingId = null,
            titleBn = "উদ্ভাবন পোর্টাল",
            titleEn = "Udvabon Portal",
            url = "https://udvabon.example.org"
        )
        idle()

        assertEquals("https://example.com/about_hero.jpg", stuVm.uiState.value.orgSettings.aboutBannerImageUrl)
        assertEquals("২০১৬", stuVm.uiState.value.orgSettings.foundedYear)
        assertEquals("Udvabon TV Official", stuVm.uiState.value.orgSettings.youtubeTitleEn)
        assertEquals("Udvabon Portal", stuVm.uiState.value.orgSettings.customLinks.single().titleEn)
    }

    @Test
    fun `secretariat group chat and director officials only notices enforce role visibility`() {
        val repo = FakeUdvabonCloudRepository()
        val dirVm = newVm(repo, "uid_dir")
        dirVm.registerUser("Director", mobile = "0171", gmail = "d@g.com", photoUri = null, wing = Wing.KISHOR, requestedRole = UserRole.DIRECTOR)
        idle()

        val asstVm = newVm(repo, "uid_asst")
        asstVm.registerUser("Asst", mobile = "0172", gmail = "a@g.com", photoUri = null, wing = Wing.KISHOR, requestedRole = UserRole.ASSISTANT_DIRECTOR)
        idle()

        val shishuDirVm = newVm(repo, "uid_shishu")
        shishuDirVm.registerUser("Shishu Dir", mobile = "0173", gmail = "s@g.com", photoUri = null, wing = Wing.SHISHU, requestedRole = UserRole.SHISHU_DIRECTOR)
        idle()

        val stuVm = newVm(repo, "uid_stu")
        stuVm.registerUser("Student", mobile = "0174", gmail = "st@g.com", photoUri = null, wing = Wing.KISHOR, requestedRole = UserRole.STUDENT)
        idle()

        // Non-secretariat Shishu Director cannot see Secretariat channel initially
        assertFalse(ChatChannel.SECRETARIAT in shishuDirVm.uiState.value.visibleChatChannelsFor(shishuDirVm.uiState.value.activeUser))

        // Assistant Director adds Shishu Director to Secretariat
        asstVm.setSecretariatMember("uid_shishu", true)
        idle()
        assertTrue(ChatChannel.SECRETARIAT in shishuDirVm.uiState.value.visibleChatChannelsFor(shishuDirVm.uiState.value.activeUser))

        shishuDirVm.sendChatMessage(ChatChannel.SECRETARIAT, "Secretariat update check")
        idle()
        assertTrue(
            dirVm.uiState.value.visibleChatMessagesFor(dirVm.uiState.value.activeUser, ChatChannel.SECRETARIAT)
                .any { it.text == "Secretariat update check" }
        )
        assertTrue(stuVm.uiState.value.visibleChatMessagesFor(stuVm.uiState.value.activeUser, ChatChannel.SECRETARIAT).isEmpty())

        // Director publishes OFFICIALS_ONLY notice -> visible to officials, hidden from students
        dirVm.publishNotice(
            titleBn = "গোপন দায়িত্বশীল নির্দেশনা",
            titleEn = "Internal Officials Directive",
            bodyBn = "বিস্তারিত",
            bodyEn = "Details",
            audience = NoticeAudience.OFFICIALS_ONLY
        )
        idle()
        assertTrue(shishuDirVm.uiState.value.visibleNoticesForActiveUser.any { it.audience == NoticeAudience.OFFICIALS_ONLY })
        assertFalse(stuVm.uiState.value.visibleNoticesForActiveUser.any { it.audience == NoticeAudience.OFFICIALS_ONLY })
    }

    @Test
    fun `multi post registration approves all posts together and director can manage multiple posts per member`() {
        val repo = FakeUdvabonCloudRepository()
        val dirVm = newVm(repo, "uid_dir")
        dirVm.registerUser("Director", mobile = "0171", gmail = "d@g.com", photoUri = null, wing = Wing.KISHOR, requestedRole = UserRole.DIRECTOR)
        idle()

        dirVm.upsertCustomOfficialPost(null, "প্রচার সম্পাদক", "Publicity Secretary", Wing.KISHOR)
        dirVm.setInitialSetupComplete(true)
        idle()
        val publicityPost = dirVm.uiState.value.orgSettings.customOfficialPosts.single()

        val multiVm = newVm(repo, "uid_multi")
        val pending = multiVm.registerUser(
            fullName = "Multi Candidate",
            mobile = "01755000003",
            gmail = "multi@gmail.com",
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRoles = listOf(UserRole.ASSISTANT_DIRECTOR, UserRole.SHISHU_DIRECTOR),
            requestedCustomPosts = listOf(publicityPost)
        )
        idle()
        assertEquals(AccountStatus.PENDING_APPROVAL, pending?.status)

        dirVm.respondToOfficialRegistration("uid_multi", approveYes = true)
        idle()

        val approved = multiVm.uiState.value.activeUser!!
        assertEquals(AccountStatus.ACTIVE, approved.status)
        assertEquals(UserRole.ASSISTANT_DIRECTOR, approved.highestPriorityRole)
        assertEquals(listOf(UserRole.ASSISTANT_DIRECTOR, UserRole.SHISHU_DIRECTOR), approved.activeBuiltInRoles())
        assertEquals(listOf(publicityPost.id), approved.activeCustomPosts().map { it.id })

        // Deleting custom post preserves remaining built-in roles
        dirVm.deleteCustomOfficialPost(publicityPost.id)
        idle()
        val afterDelete = multiVm.uiState.value.activeUser!!
        assertTrue(afterDelete.activeCustomPosts().isEmpty())
        assertEquals(listOf(UserRole.ASSISTANT_DIRECTOR, UserRole.SHISHU_DIRECTOR), afterDelete.activeBuiltInRoles())
    }
}
