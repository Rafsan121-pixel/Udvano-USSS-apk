package com.example

import android.app.Application
import android.content.Context
import android.media.AudioManager
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.example.data.OrgDefaults
import com.example.data.model.APP_MAKER_EMAIL
import com.example.data.model.AboutContent
import com.example.data.model.AccountStatus
import com.example.data.model.ApplicationLetter
import com.example.data.model.BottomTab
import com.example.data.model.ChatChannel
import com.example.data.model.ChatMessage
import com.example.data.model.ComplaintSuggestion
import com.example.data.model.ContentCategory
import com.example.data.model.CustomTopicItem
import com.example.data.model.DramaItem
import com.example.data.model.FIXED_DIRECTOR_EMAIL
import com.example.data.model.LyricItem
import com.example.data.model.MakerCornerStyle
import com.example.data.model.MakerGlassContrast
import com.example.data.model.MakerUiConfig
import com.example.data.model.MakerUiDensity
import com.example.data.model.MediaContent
import com.example.data.model.NoticeAudience
import com.example.data.model.NoticeItem
import com.example.data.model.OrgSettings
import com.example.data.model.PerformanceMode
import com.example.data.model.SongSubCategory
import com.example.data.model.StructuredAddress
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.model.Wing
import com.example.data.model.generateNextMemberId
import com.example.data.remote.OrgConfigState
import com.example.data.remote.UdvabonCloudRepository
import com.example.ui.UdvabonViewModel
import com.example.util.AndroidSoundEffectsPlayer
import com.example.util.AppSoundEffect
import com.example.util.NoopSoundEffectsPlayer
import com.example.util.SoundEffectsPlayer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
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
    val dramasFlow = MutableStateFlow<List<DramaItem>>(emptyList())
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

    override fun observeDramas(): Flow<Result<List<DramaItem>>> =
        dramasFlow.map { Result.success(it) }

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
        isDirectorOnboarding: Boolean,
        orgConfigState: OrgConfigState
    ): Result<Unit> {
        usersFlow.value = usersFlow.value.filterNot { it.id == user.id } + user
        if (isDirectorOnboarding) {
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

    override suspend fun updateProgramPrepMember(userId: String, isProgramPrepMember: Boolean): Result<Unit> {
        usersFlow.value = usersFlow.value.map {
            if (it.id == userId) it.copy(isProgramPrepMember = isProgramPrepMember) else it
        }
        return Result.success(Unit)
    }

    override suspend fun updateUserGameAccess(userId: String, revoked: Boolean, reason: String?): Result<Unit> {
        usersFlow.value = usersFlow.value.map {
            if (it.id == userId) {
                it.copy(
                    gameAccessRevoked = revoked,
                    gameRevocationReason = reason?.trim()?.takeIf { r -> revoked && r.isNotBlank() }
                )
            } else it
        }
        return Result.success(Unit)
    }

    override suspend fun deleteUserAccount(userId: String): Result<Unit> {
        usersFlow.value = usersFlow.value.filterNot { it.id == userId }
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

    override suspend fun updateMedia(media: MediaContent): Result<Unit> {
        mediaFlow.value = mediaFlow.value.map { if (it.id == media.id) media else it }
        return Result.success(Unit)
    }

    override suspend fun deleteMedia(mediaId: String): Result<Unit> {
        mediaFlow.value = mediaFlow.value.filterNot { it.id == mediaId }
        return Result.success(Unit)
    }

    override suspend fun addLyric(lyric: LyricItem, addedById: String): Result<Unit> {
        lyricsFlow.value = listOf(lyric) + lyricsFlow.value
        return Result.success(Unit)
    }

    override suspend fun updateLyric(lyric: LyricItem): Result<Unit> {
        lyricsFlow.value = lyricsFlow.value.map { if (it.id == lyric.id) lyric else it }
        return Result.success(Unit)
    }

    override suspend fun addDrama(drama: DramaItem, addedById: String): Result<Unit> {
        dramasFlow.value = listOf(drama) + dramasFlow.value
        return Result.success(Unit)
    }

    override suspend fun updateDrama(drama: DramaItem): Result<Unit> {
        dramasFlow.value = dramasFlow.value.map { if (it.id == drama.id) drama else it }
        return Result.success(Unit)
    }

    override suspend fun deleteDrama(dramaId: String): Result<Unit> {
        dramasFlow.value = dramasFlow.value.filterNot { it.id == dramaId }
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

    private class RecordingSoundEffectsPlayer : SoundEffectsPlayer {
        val played = mutableListOf<AppSoundEffect>()
        val rawCalls = mutableListOf<Pair<AppSoundEffect, Boolean>>()

        override fun play(effect: AppSoundEffect, enabled: Boolean) {
            rawCalls.add(effect to enabled)
            if (enabled) played.add(effect)
        }
    }

    private fun newVm(
        repo: FakeUdvabonCloudRepository,
        uid: String,
        email: String = "$uid@gmail.com",
        name: String = uid,
        soundPlayer: SoundEffectsPlayer = NoopSoundEffectsPlayer
    ): UdvabonViewModel {
        val app = ApplicationProvider.getApplicationContext<Application>()
        return UdvabonViewModel(
            application = app,
            currentUserId = uid,
            authenticatedEmail = email,
            authenticatedDisplayName = name,
            repository = repo,
            soundPlayer = soundPlayer
        ).also { idle() }
    }

    @Test
    fun `app name matches Udvabon`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Udvabon", context.getString(R.string.app_name))
    }

    @Test
    fun `fresh production cloud starts completely empty with no seeded demo data`() {
        val repo = FakeUdvabonCloudRepository()
        val vm = newVm(repo, "fresh_user_1")

        val state = vm.uiState.value
        assertTrue(state.profileLoaded)
        assertTrue(state.orgConfigLoaded)
        assertNull(state.activeUser)
        assertNull(state.currentDirector)
        assertFalse(state.orgSettings.initialSetupComplete)
        assertTrue(state.users.isEmpty())
        assertTrue(state.mediaItems.isEmpty())
        assertTrue(state.lyrics.isEmpty())
        assertTrue(state.dramas.isEmpty())
        assertTrue(state.notices.isEmpty())
        assertTrue(state.chats.isEmpty())
        assertTrue(state.applications.isEmpty())
        assertTrue(state.complaints.isEmpty())
        assertNull(state.visiblePopup)
        assertEquals("https://www.youtube.com/@udvabonjoy", state.orgSettings.youtubeChannelUrl)
        assertEquals("https://www.facebook.com/udvabonjoy", state.orgSettings.facebookPageUrl)
        assertEquals("Udvabon Sahitto Sangscritik Songsod", state.orgSettings.orgNameEn)
    }

    @Test
    fun `only fixed director email can hold Director role while non-director accounts are blocked`() {
        val repo = FakeUdvabonCloudRepository()

        // Non-fixed email claiming DIRECTOR is blocked even on empty DB
        val unauthorizedVm = newVm(repo, "uid_random", email = "someone@gmail.com")
        val blocked = unauthorizedVm.registerUser(
            fullName = "Blocked Attempt",
            mobile = "01700000000",
            bloodGroup = "B+",
            gmail = "someone@gmail.com",
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRole = UserRole.DIRECTOR
        )
        idle()
        assertNull(blocked)
        assertNotNull(unauthorizedVm.uiState.value.errorMessage)

        // Fixed Director email (rakibccount@gmail.com) activates as permanent Director
        val dirVm = newVm(repo, "uid_dir_fixed", email = FIXED_DIRECTOR_EMAIL)
        assertTrue(dirVm.uiState.value.isCurrentUserFixedDirector)
        val director = dirVm.registerUser(
            fullName = "Rakibul Islam",
            fatherName = "Father Name",
            motherName = "Mother Name",
            mobile = "01711000000",
            bloodGroup = "O+",
            presentAddress = StructuredAddress("Shibpur", "Joypurhat", "Joypurhat Sadar", "Joypurhat", "Rajshahi"),
            permanentAddress = StructuredAddress("Shibpur", "Joypurhat", "Joypurhat Sadar", "Joypurhat", "Rajshahi"),
            gmail = FIXED_DIRECTOR_EMAIL,
            facebookLink = "",
            dateOfBirth = "01-01-1998",
            educationalInstitution = "Joypurhat Govt College",
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRole = UserRole.DIRECTOR
        )
        idle()

        assertNotNull(director)
        assertEquals(UserRole.DIRECTOR, dirVm.uiState.value.activeUser?.role)
        assertEquals(AccountStatus.ACTIVE, dirVm.uiState.value.activeUser?.status)
        assertEquals("UD-a001", dirVm.uiState.value.activeUser?.memberId)
        assertEquals("O+", dirVm.uiState.value.activeUser?.bloodGroup)
        assertTrue(dirVm.uiState.value.isDirector)
        assertNotNull(dirVm.uiState.value.currentDirector)
    }

    @Test
    fun `member ID increments by 7 per department prefix and Director can edit IDs`() {
        assertEquals("UD-a001", generateNextMemberId(emptyList(), Wing.KISHOR, isOfficial = true))
        assertEquals("UD-a008", generateNextMemberId(listOf("UD-a001"), Wing.SHISHU, isOfficial = true))
        assertEquals("UD-c001", generateNextMemberId(listOf("UD-a001", "UD-k001"), Wing.SHISHU, isOfficial = false))
        assertEquals("UD-c008", generateNextMemberId(listOf("UD-c001"), Wing.SHISHU, isOfficial = false))
        assertEquals("UD-k008", generateNextMemberId(listOf("UD-k001"), Wing.KISHOR, isOfficial = false))

        val repo = FakeUdvabonCloudRepository()
        val dirVm = newVm(repo, "uid_dir", email = FIXED_DIRECTOR_EMAIL)
        dirVm.registerUser(
            fullName = "Director",
            mobile = "01711000001",
            bloodGroup = "A+",
            gmail = FIXED_DIRECTOR_EMAIL,
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRole = UserRole.DIRECTOR
        )
        idle()

        val shishuStuVm = newVm(repo, "uid_s1", email = "s1@gmail.com")
        val s1 = shishuStuVm.registerUser(
            fullName = "Shishu 1",
            mobile = "01722000001",
            bloodGroup = "B+",
            gmail = "s1@gmail.com",
            photoUri = null,
            wing = Wing.SHISHU,
            requestedRole = UserRole.STUDENT
        )
        idle()
        assertEquals("UD-c001", s1?.memberId)

        val shishuStu2Vm = newVm(repo, "uid_s2", email = "s2@gmail.com")
        val s2 = shishuStu2Vm.registerUser(
            fullName = "Shishu 2",
            mobile = "01722000002",
            bloodGroup = "AB+",
            gmail = "s2@gmail.com",
            photoUri = null,
            wing = Wing.SHISHU,
            requestedRole = UserRole.STUDENT
        )
        idle()
        assertEquals("UD-c008", s2?.memberId)

        // Director updates s2's ID manually
        dirVm.updateUserMemberId("uid_s2", "UD-c099")
        idle()
        assertEquals("UD-c099", shishuStu2Vm.uiState.value.activeUser?.memberId)
    }

    @Test
    fun `initial setup allows initial officials directly then post setup requires director approval`() {
        val repo = FakeUdvabonCloudRepository()
        val dirVm = newVm(repo, "uid_dir", email = FIXED_DIRECTOR_EMAIL)
        dirVm.registerUser(
            fullName = "Initial Director",
            mobile = "01700000001",
            gmail = FIXED_DIRECTOR_EMAIL,
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRole = UserRole.DIRECTOR
        )
        idle()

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
        assertEquals("UD-a008", initialAsst?.memberId)

        dirVm.setInitialSetupComplete(true)
        idle()
        assertTrue(dirVm.uiState.value.orgSettings.initialSetupComplete)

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
    fun `director can edit about, links, home location, topics, and sabek list while students cannot`() {
        val repo = FakeUdvabonCloudRepository()
        val dirVm = newVm(repo, "uid_dir", email = FIXED_DIRECTOR_EMAIL)
        dirVm.registerUser(
            fullName = "Director",
            mobile = "01711000001",
            gmail = FIXED_DIRECTOR_EMAIL,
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

        // Student cannot update About banner or Sabek
        stuVm.updateAboutBannerImage("https://example.com/blocked.jpg")
        stuVm.upsertSabekMember(null, "Blocked", "Former", "01700", "2018-2020")
        idle()
        assertEquals("", stuVm.uiState.value.orgSettings.aboutBannerImageUrl)
        assertTrue(stuVm.uiState.value.orgSettings.sabekMembers.isEmpty())

        // Director updates About, Links, Home Location (including clearing it), Topics, and Sabek
        dirVm.updateAboutBannerImage("https://example.com/about_hero.jpg")
        dirVm.updateAboutContent(
            AboutContent(
                foundedYear = "২০১৬",
                generalDescriptionBn = "নতুন সাধারণ বিবরণ",
                generalDescriptionEn = "Updated general overview"
            )
        )
        dirVm.updateHomeLocation("", "")
        dirVm.updateTopicsSettings(
            topicOverrides = mapOf("SUB_HAMD" to "Hamd-e-Bari"),
            customTopics = listOf(CustomTopicItem("top_1", titleBn = "গজল", titleEn = "Ghazal"))
        )
        dirVm.upsertSabekMember(null, "Former Official", "Former Asst Director", "01755556666", "2019-2022", "Founding batch")
        idle()

        assertEquals("https://example.com/about_hero.jpg", stuVm.uiState.value.orgSettings.aboutBannerImageUrl)
        assertEquals("২০১৬", stuVm.uiState.value.orgSettings.foundedYear)
        assertEquals("", stuVm.uiState.value.orgSettings.locationBn)
        assertEquals("Hamd-e-Bari", stuVm.uiState.value.orgSettings.topicOverrides["SUB_HAMD"])
        assertEquals("Ghazal", stuVm.uiState.value.orgSettings.customTopics.single().titleEn)
        assertEquals("Former Official", stuVm.uiState.value.orgSettings.sabekMembers.single().name)

        // User edits own profile details
        stuVm.updateOwnProfile(
            fullName = "Edited Student",
            fatherName = "F Name",
            motherName = "M Name",
            mobile = "01799998888",
            bloodGroup = "AB-",
            presentAddress = StructuredAddress("A", "B", "C", "D", "E"),
            permanentAddress = StructuredAddress("A", "B", "C", "D", "E"),
            facebookLink = "https://facebook.com/stu",
            dateOfBirth = "02-02-2008",
            educationalInstitution = "School",
            photoUri = null,
            wing = Wing.KISHOR
        )
        idle()
        assertEquals("Edited Student", stuVm.uiState.value.activeUser?.fullName)
        assertEquals("AB-", stuVm.uiState.value.activeUser?.bloodGroup)
    }

    @Test
    fun `secretariat, program prep chat, and director officials only notices enforce role visibility`() {
        val repo = FakeUdvabonCloudRepository()
        val dirVm = newVm(repo, "uid_dir", email = FIXED_DIRECTOR_EMAIL)
        dirVm.registerUser("Director", mobile = "0171", gmail = FIXED_DIRECTOR_EMAIL, photoUri = null, wing = Wing.KISHOR, requestedRole = UserRole.DIRECTOR)
        idle()

        val shishuDirVm = newVm(repo, "uid_shishu")
        shishuDirVm.registerUser("Shishu Dir", mobile = "0173", gmail = "s@g.com", photoUri = null, wing = Wing.SHISHU, requestedRole = UserRole.SHISHU_DIRECTOR)
        idle()

        val stuVm = newVm(repo, "uid_stu")
        stuVm.registerUser("Student", mobile = "0174", gmail = "st@g.com", photoUri = null, wing = Wing.KISHOR, requestedRole = UserRole.STUDENT)
        idle()

        // Initially neither Student nor Shishu Dir sees SECRETARIAT or PROGRAM_PREP
        assertFalse(ChatChannel.SECRETARIAT in shishuDirVm.uiState.value.visibleChatChannelsFor(shishuDirVm.uiState.value.activeUser))
        assertFalse(ChatChannel.PROGRAM_PREP in stuVm.uiState.value.visibleChatChannelsFor(stuVm.uiState.value.activeUser))

        // Director adds Shishu Dir to Secretariat and Student to Program Prep
        dirVm.setSecretariatMember("uid_shishu", true)
        dirVm.setProgramPrepMember("uid_stu", true)
        idle()

        assertTrue(ChatChannel.SECRETARIAT in shishuDirVm.uiState.value.visibleChatChannelsFor(shishuDirVm.uiState.value.activeUser))
        assertTrue(ChatChannel.PROGRAM_PREP in stuVm.uiState.value.visibleChatChannelsFor(stuVm.uiState.value.activeUser))

        stuVm.sendChatMessage(ChatChannel.PROGRAM_PREP, "Stage rehearsal check")
        idle()
        assertTrue(
            dirVm.uiState.value.visibleChatMessagesFor(dirVm.uiState.value.activeUser, ChatChannel.PROGRAM_PREP)
                .any { it.text == "Stage rehearsal check" }
        )

        // OFFICIALS_ONLY notice visible to Shishu Dir, hidden from Student
        dirVm.publishNotice("দায়িত্বশীল নোটিশ", "Officials Notice", "বিস্তারিত", "Details", NoticeAudience.OFFICIALS_ONLY)
        idle()
        assertTrue(shishuDirVm.uiState.value.visibleNoticesForActiveUser.any { it.audience == NoticeAudience.OFFICIALS_ONLY })
        assertFalse(stuVm.uiState.value.visibleNoticesForActiveUser.any { it.audience == NoticeAudience.OFFICIALS_ONLY })
    }

    @Test
    fun `director can edit link-only media, lyrics with composer & group mode, and drama themes`() {
        val repo = FakeUdvabonCloudRepository()
        val dirVm = newVm(repo, "uid_dir", email = FIXED_DIRECTOR_EMAIL)
        dirVm.registerUser("Director", mobile = "0171", gmail = FIXED_DIRECTOR_EMAIL, photoUri = null, wing = Wing.KISHOR, requestedRole = UserRole.DIRECTOR)
        idle()

        val asstVm = newVm(repo, "uid_asst")
        asstVm.registerUser("Asst", mobile = "0172", gmail = "a@g.com", photoUri = null, wing = Wing.KISHOR, requestedRole = UserRole.ASSISTANT_DIRECTOR)
        idle()

        // Asst adds link-only video + lyric + drama theme
        asstVm.addMediaAndOptionalLyric(
            titleBn = "প্রাথমিক ভিডিও",
            titleEn = "Initial Video",
            category = ContentCategory.SONG,
            subCategory = SongSubCategory.HAMD,
            youtubeUrl = "https://youtube.com/watch?v=abc",
            artistName = "Udvabon",
            lyricsText = ""
        )
        asstVm.addLyricOnly(
            titleBn = "গানের লিরিক",
            titleEn = "Song Lyric",
            subCategory = SongSubCategory.NAAT,
            lyricist = "Poet A",
            composer = "Composer A",
            singer = "Singer A",
            performanceMode = PerformanceMode.SOLO,
            lyricsText = "Line 1\nLine 2",
            youtubeUrl = null
        )
        asstVm.addDramaTheme(
            titleBn = "প্রথম নাটিকা",
            titleEn = "First Drama",
            topic = "Morality",
            characters = "Karim, Rahim",
            themeText = "Full script",
            youtubeUrl = null
        )
        idle()

        val media = dirVm.uiState.value.mediaItems.single()
        val lyric = dirVm.uiState.value.lyrics.single()
        val drama = dirVm.uiState.value.dramas.single()

        // Non-director cannot edit
        asstVm.updateLyricItem(lyric.id, "Blocked", "Blocked", SongSubCategory.NAAT, "", "", "", "", PerformanceMode.GROUP, "x", null)
        asstVm.updateMediaItem(media.id, "Blocked", "Blocked", ContentCategory.SONG, SongSubCategory.HAMD, "", "https://x.com", "")
        idle()
        assertEquals("Initial Video", dirVm.uiState.value.mediaItems.single().titleEn)
        assertEquals(PerformanceMode.SOLO, dirVm.uiState.value.lyrics.single().performanceMode)

        // Director edits media, lyric (composer + Group performance), and drama theme
        dirVm.updateMediaItem(media.id, "সংশোধিত ভিডিও", "Fixed Video", ContentCategory.SONG, SongSubCategory.EID, "Eid Special", "https://youtube.com/watch?v=fixed", "Udvabon Ensemble")
        dirVm.updateLyricItem(lyric.id, "সংশোধিত লিরিক", "Fixed Lyric", SongSubCategory.NAAT, "Ramadan", "Poet B", "Composer B", "Udvabon Team", PerformanceMode.GROUP, "Updated verse", "https://youtube.com/watch?v=l")
        dirVm.updateDramaTheme(drama.id, "সংশোধিত নাটিকা", "Fixed Drama", "Youth", "Karim, Rahim, Hasan", "Updated script", "https://youtube.com/watch?v=d")
        idle()

        assertEquals("Fixed Video", asstVm.uiState.value.mediaItems.single().titleEn)
        assertEquals("Composer B", asstVm.uiState.value.lyrics.single().composer)
        assertEquals(PerformanceMode.GROUP, asstVm.uiState.value.lyrics.single().performanceMode)
        assertEquals("Fixed Drama", asstVm.uiState.value.dramas.single().titleEn)

        // Director deletes drama
        dirVm.deleteDramaTheme(drama.id)
        idle()
        assertTrue(asstVm.uiState.value.dramas.isEmpty())
    }

    @Test
    fun `multi post registration approves all posts together and director can manage multiple posts per member`() {
        val repo = FakeUdvabonCloudRepository()
        val dirVm = newVm(repo, "uid_dir", email = FIXED_DIRECTOR_EMAIL)
        dirVm.registerUser("Director", mobile = "0171", gmail = FIXED_DIRECTOR_EMAIL, photoUri = null, wing = Wing.KISHOR, requestedRole = UserRole.DIRECTOR)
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

        dirVm.deleteCustomOfficialPost(publicityPost.id)
        idle()
        val afterDelete = multiVm.uiState.value.activeUser!!
        assertTrue(afterDelete.activeCustomPosts().isEmpty())
        assertEquals(listOf(UserRole.ASSISTANT_DIRECTOR, UserRole.SHISHU_DIRECTOR), afterDelete.activeBuiltInRoles())
    }

    @Test
    fun `sound effects trigger on success, validation errors, program prep chat, notices, and respect toggle & mute`() {
        val repo = FakeUdvabonCloudRepository()
        val dirSound = RecordingSoundEffectsPlayer()
        val dirVm = newVm(repo, "uid_dir", email = FIXED_DIRECTOR_EMAIL, soundPlayer = dirSound)

        assertTrue(dirVm.uiState.value.soundEffectsEnabled)

        dirVm.registerUser(
            fullName = "Director",
            mobile = "0171",
            gmail = FIXED_DIRECTOR_EMAIL,
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRole = UserRole.DIRECTOR
        )
        idle()
        assertTrue(AppSoundEffect.SUCCESS in dirSound.played)

        // Saving lyric + drama theme plays SUCCESS
        dirSound.played.clear()
        dirVm.addLyricOnly(
            titleBn = "নতুন গান",
            titleEn = "New Song",
            subCategory = SongSubCategory.HAMD,
            lyricist = "L",
            composer = "C",
            singer = "S",
            performanceMode = PerformanceMode.SOLO,
            lyricsText = "Line 1",
            youtubeUrl = null
        )
        dirVm.addDramaTheme(
            titleBn = "নাটক",
            titleEn = "Drama",
            topic = "Youth",
            characters = "A, B",
            themeText = "Theme body",
            youtubeUrl = null
        )
        idle()
        assertEquals(listOf(AppSoundEffect.SUCCESS, AppSoundEffect.SUCCESS), dirSound.played)

        // Unauthorized Director claim plays ERROR
        val guestSound = RecordingSoundEffectsPlayer()
        val guestVm = newVm(repo, "uid_guest", email = "guest@gmail.com", soundPlayer = guestSound)
        guestVm.registerUser(
            fullName = "Guest",
            mobile = "0179",
            gmail = "guest@gmail.com",
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRole = UserRole.DIRECTOR
        )
        idle()
        assertTrue(AppSoundEffect.ERROR in guestSound.played)

        // Program Prep incoming message from member plays CHAT_POP for Director (but own sent msg does not)
        val prepVm = newVm(repo, "uid_prep", email = "prep@gmail.com", soundPlayer = NoopSoundEffectsPlayer)
        prepVm.registerUser(
            fullName = "Prep Member",
            mobile = "0178",
            gmail = "prep@gmail.com",
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRole = UserRole.STUDENT
        )
        idle()
        dirVm.setProgramPrepMember("uid_prep", true)
        idle()

        dirSound.played.clear()
        prepVm.sendChatMessage(ChatChannel.PROGRAM_PREP, "Stage mic ready!")
        idle()
        assertEquals(listOf(AppSoundEffect.CHAT_POP), dirSound.played)

        // Director's own message does NOT trigger CHAT_POP on Director's client
        dirSound.played.clear()
        dirVm.sendChatMessage(ChatChannel.PROGRAM_PREP, "Received!")
        idle()
        assertFalse(AppSoundEffect.CHAT_POP in dirSound.played)

        // Turning off sound effects disables playback
        dirSound.played.clear()
        dirSound.rawCalls.clear()
        dirVm.setSoundEffectsEnabled(false)
        idle()
        assertFalse(dirVm.uiState.value.soundEffectsEnabled)

        dirVm.updateHomeLocation("জয়পুরহাট", "Joypurhat")
        idle()
        assertTrue(dirSound.played.isEmpty())
        assertTrue(dirSound.rawCalls.any { it == (AppSoundEffect.SUCCESS to false) })

        // AndroidSoundEffectsPlayer respects silent/vibrate modes without throwing
        val app = ApplicationProvider.getApplicationContext<Application>()
        val audioManager = app.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val realPlayer = AndroidSoundEffectsPlayer(app)
        audioManager.ringerMode = AudioManager.RINGER_MODE_SILENT
        realPlayer.play(AppSoundEffect.ERROR, enabled = true)
        audioManager.ringerMode = AudioManager.RINGER_MODE_VIBRATE
        realPlayer.play(AppSoundEffect.CHAT_POP, enabled = true)
        realPlayer.play(AppSoundEffect.SUCCESS, enabled = false)
    }

    @Test
    fun `settings sound toggle confirmation, message alert banners, fullscreen video, and scoped app maker access work cleanly`() {
        val repo = FakeUdvabonCloudRepository()
        val dirVm = newVm(repo, "uid_dir", email = FIXED_DIRECTOR_EMAIL, soundPlayer = NoopSoundEffectsPlayer)
        dirVm.registerUser(
            fullName = "Director",
            mobile = "0171",
            gmail = FIXED_DIRECTOR_EMAIL,
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRole = UserRole.DIRECTOR
        )
        idle()

        val makerSound = RecordingSoundEffectsPlayer()
        val makerVm = newVm(repo, "uid_maker", email = APP_MAKER_EMAIL, soundPlayer = makerSound)
        // Attempting to claim DIRECTOR with App Maker email is strictly blocked
        makerVm.registerUser(
            fullName = "App Maker",
            mobile = "01799",
            gmail = APP_MAKER_EMAIL,
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRole = UserRole.DIRECTOR
        )
        idle()
        assertTrue(AppSoundEffect.ERROR in makerSound.played)
        assertNull(makerVm.uiState.value.activeUser)

        // Register App Maker cleanly as a normal member
        makerVm.clearError()
        makerVm.registerUser(
            fullName = "App Maker",
            mobile = "01799",
            gmail = APP_MAKER_EMAIL,
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRole = UserRole.STUDENT
        )
        idle()

        assertTrue(makerVm.uiState.value.isAppMaker)
        assertFalse(makerVm.uiState.value.isDirector)
        assertFalse(dirVm.uiState.value.isAppMaker)
        assertTrue(dirVm.uiState.value.isDirector)

        // Scoped Maker UI customization updates local config & plays SUCCESS without altering OrgSettings
        val orgBefore = dirVm.uiState.value.orgSettings
        makerVm.openAppMakerStudio(true)
        assertTrue(makerVm.uiState.value.isAppMakerStudioOpen)
        val customConfig = MakerUiConfig(
            density = MakerUiDensity.COMPACT,
            cornerStyle = MakerCornerStyle.PILL,
            glassContrast = MakerGlassContrast.HIGH,
            fontScale = 1.1f
        )
        makerVm.updateMakerUiConfig(customConfig)
        idle()
        assertEquals(customConfig, makerVm.uiState.value.makerUiConfig)
        assertEquals(orgBefore, dirVm.uiState.value.orgSettings)

        makerVm.resetMakerUiConfig()
        idle()
        assertEquals(MakerUiConfig(), makerVm.uiState.value.makerUiConfig)
        assertNotNull(makerVm.uiState.value.statusFeedbackMessage)
        makerVm.clearStatusFeedback()

        // Settings Sound Effects toggle emits clear confirmation status
        makerVm.setSoundEffectsEnabled(false)
        assertFalse(makerVm.uiState.value.soundEffectsEnabled)
        assertNotNull(makerVm.uiState.value.statusFeedbackMessage)
        makerVm.clearStatusFeedback()

        makerVm.setSoundEffectsEnabled(true)
        assertTrue(makerVm.uiState.value.soundEffectsEnabled)
        assertNotNull(makerVm.uiState.value.statusFeedbackMessage)

        // Unread message notifications & alert banner for incoming messages
        dirVm.setProgramPrepMember("uid_maker", true)
        idle()
        dirVm.sendChatMessage(ChatChannel.PROGRAM_PREP, "Rehearsal starts at 4 PM")
        idle()
        assertEquals(1, makerVm.uiState.value.unreadChatCount)
        assertEquals(1, makerVm.uiState.value.unreadProgramPrepCount)
        assertEquals("Rehearsal starts at 4 PM", makerVm.uiState.value.latestMessageBanner?.text)

        makerVm.openMessageFromBanner(makerVm.uiState.value.latestMessageBanner!!)
        assertTrue(makerVm.uiState.value.isProgramPrepChatOpen)
        assertEquals(0, makerVm.uiState.value.unreadProgramPrepCount)
        assertNull(makerVm.uiState.value.latestMessageBanner)

        // Regular wing message clears when switching to Chat tab
        dirVm.sendChatMessage(ChatChannel.KISHOR, "Kishor group update")
        idle()
        assertEquals(1, makerVm.uiState.value.unreadChatCount)
        makerVm.selectTab(BottomTab.CHAT)
        assertEquals(0, makerVm.uiState.value.unreadChatCount)

        // Fullscreen Home Video state opens & exits cleanly
        val sampleMedia = MediaContent(
            id = "med_test",
            titleBn = "হামদ",
            titleEn = "Hamd",
            category = ContentCategory.SONG,
            youtubeUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ"
        )
        makerVm.openFullscreenVideo(sampleMedia)
        assertEquals(sampleMedia, makerVm.uiState.value.fullscreenMedia)
        makerVm.openFullscreenVideo(null)
        assertNull(makerVm.uiState.value.fullscreenMedia)
    }

    @Test
    fun `apex glider runs offline, respects settings sound toggle, and enforces director revoke and suspension play blocks`() {
        val repo = FakeUdvabonCloudRepository()
        val dirVm = newVm(repo, "uid_dir", email = FIXED_DIRECTOR_EMAIL, soundPlayer = NoopSoundEffectsPlayer)
        dirVm.registerUser(
            fullName = "Director",
            mobile = "0171",
            gmail = FIXED_DIRECTOR_EMAIL,
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRole = UserRole.DIRECTOR
        )
        idle()

        val makerVm = newVm(repo, "uid_maker", email = APP_MAKER_EMAIL, soundPlayer = NoopSoundEffectsPlayer)
        makerVm.registerUser(
            fullName = "App Maker",
            mobile = "01799",
            gmail = APP_MAKER_EMAIL,
            photoUri = null,
            wing = Wing.KISHOR,
            requestedRole = UserRole.STUDENT
        )
        idle()

        val memberSound = RecordingSoundEffectsPlayer()
        val memberVm = newVm(repo, "uid_member", email = "player@gmail.com", soundPlayer = memberSound)
        memberVm.registerUser(
            fullName = "Player Member",
            mobile = "01755",
            gmail = "player@gmail.com",
            photoUri = null,
            wing = Wing.SHISHU,
            requestedRole = UserRole.STUDENT
        )
        idle()

        // Active member can open & play Apex Glider offline
        assertTrue(memberVm.uiState.value.canPlayApexGlider)
        assertFalse(memberVm.uiState.value.isApexGliderBlocked)
        memberVm.openApexGlider(true)
        assertTrue(memberVm.uiState.value.isApexGliderOpen)

        memberSound.played.clear()
        memberVm.recordApexGliderScore(42)
        idle()
        assertEquals(42, memberVm.uiState.value.apexGliderBestScore)
        assertEquals(1, memberVm.uiState.value.apexGliderGamesPlayed)
        assertTrue(AppSoundEffect.SUCCESS in memberSound.played)

        // Settings sound toggle controls Apex Glider sound cues
        memberSound.played.clear()
        memberSound.rawCalls.clear()
        memberVm.triggerSoundEffectPreview(AppSoundEffect.GLIDE_BOOST)
        memberVm.triggerSoundEffectPreview(AppSoundEffect.GLIDE_SCORE)
        assertEquals(listOf(AppSoundEffect.GLIDE_BOOST, AppSoundEffect.GLIDE_SCORE), memberSound.played)

        memberVm.setSoundEffectsEnabled(false)
        idle()
        memberSound.played.clear()
        memberSound.rawCalls.clear()
        memberVm.triggerSoundEffectPreview(AppSoundEffect.GLIDE_CRASH)
        assertTrue(memberSound.played.isEmpty())
        assertTrue(memberSound.rawCalls.any { it == (AppSoundEffect.GLIDE_CRASH to false) })
        memberVm.setSoundEffectsEnabled(true)
        idle()
        assertTrue(memberVm.uiState.value.soundEffectsEnabled)

        // Non-Director (including scoped App Maker) cannot revoke play access
        makerVm.setGameAccessRevoked("uid_member", true, "Unauthorized attempt")
        idle()
        assertFalse(memberVm.uiState.value.isApexGliderBlocked)
        assertTrue(memberVm.uiState.value.canPlayApexGlider)

        // Fixed Director revokes member's Apex Glider play access -> can still view screen, play blocked
        dirVm.setGameAccessRevoked("uid_member", true, "Excessive gaming during class")
        idle()
        assertTrue(memberVm.uiState.value.isApexGliderBlocked)
        assertFalse(memberVm.uiState.value.canPlayApexGlider)
        assertEquals("Excessive gaming during class", memberVm.uiState.value.activeUser?.gameRevocationReason)
        memberVm.openApexGlider(true)
        assertTrue(memberVm.uiState.value.isApexGliderOpen)
        memberVm.recordApexGliderScore(999)
        idle()
        assertEquals(42, memberVm.uiState.value.apexGliderBestScore)

        // Fixed Director restores play access -> member can play & record again
        dirVm.setGameAccessRevoked("uid_member", false)
        idle()
        assertFalse(memberVm.uiState.value.isApexGliderBlocked)
        assertTrue(memberVm.uiState.value.canPlayApexGlider)
        assertNull(memberVm.uiState.value.activeUser?.gameRevocationReason)

        // Suspending a member also keeps Apex Glider screen viewable while blocking gameplay
        dirVm.suspendUser("uid_member", 3, "Temporary suspension")
        idle()
        assertEquals(AccountStatus.SUSPENDED, memberVm.uiState.value.activeUser?.status)
        assertTrue(memberVm.uiState.value.isApexGliderBlocked)
        assertFalse(memberVm.uiState.value.canPlayApexGlider)
        memberVm.openApexGlider(true)
        assertTrue(memberVm.uiState.value.isApexGliderOpen)
        memberVm.recordApexGliderScore(500)
        idle()
        assertEquals(42, memberVm.uiState.value.apexGliderBestScore)
    }
}
