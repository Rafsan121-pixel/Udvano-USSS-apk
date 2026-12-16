package com.example.data.remote

import com.example.data.OrgDefaults
import com.example.data.model.AboutContent
import com.example.data.model.AccountStatus
import com.example.data.model.ApplicationLetter
import com.example.data.model.ChatChannel
import com.example.data.model.ChatMessage
import com.example.data.model.ComplaintSuggestion
import com.example.data.model.ContentCategory
import com.example.data.model.CustomLinkItem
import com.example.data.model.CustomOfficialPost
import com.example.data.model.CustomTopicItem
import com.example.data.model.DramaItem
import com.example.data.model.LyricItem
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
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.WriteBatch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

data class OrgConfigState(
    val settings: OrgSettings = OrgDefaults.defaultOrgSettings,
    val existsInCloud: Boolean = false,
    val hasDirector: Boolean = false,
    val directorUid: String? = null
)

interface UdvabonCloudRepository {
    fun observeOrgSettings(): Flow<Result<OrgConfigState>>
    fun observeOwnUser(uid: String): Flow<Result<UserAccount?>>
    fun observeDirectoryUsers(uid: String, isOfficial: Boolean): Flow<Result<List<UserAccount>>>
    fun observeMedia(): Flow<Result<List<MediaContent>>>
    fun observeLyrics(): Flow<Result<List<LyricItem>>>
    fun observeDramas(): Flow<Result<List<DramaItem>>>
    fun observeNotices(isOfficial: Boolean): Flow<Result<List<NoticeItem>>>
    fun observeChats(channels: List<ChatChannel>, currentUid: String): Flow<Result<List<ChatMessage>>>
    fun observeApplications(uid: String, isOfficial: Boolean): Flow<Result<List<ApplicationLetter>>>
    fun observeComplaints(uid: String, isOfficial: Boolean): Flow<Result<List<ComplaintSuggestion>>>

    suspend fun registerUser(
        user: UserAccount,
        isDirectorOnboarding: Boolean,
        orgConfigState: OrgConfigState
    ): Result<Unit>

    suspend fun updateUserWithRoster(
        user: UserAccount,
        clearedOptionalFields: Set<String> = emptySet()
    ): Result<Unit>

    suspend fun updateSecretariatMember(
        userId: String,
        isSecretariat: Boolean
    ): Result<Unit>

    suspend fun updateProgramPrepMember(
        userId: String,
        isProgramPrepMember: Boolean
    ): Result<Unit>

    suspend fun updateUserGameAccess(
        userId: String,
        revoked: Boolean,
        reason: String?
    ): Result<Unit>

    suspend fun deleteUserAccount(userId: String): Result<Unit>

    suspend fun saveOrgSettings(
        updatedSettings: OrgSettings,
        affectedUsers: List<UserAccount> = emptyList()
    ): Result<Unit>

    suspend fun addMedia(media: MediaContent, addedById: String): Result<Unit>
    suspend fun updateMedia(media: MediaContent): Result<Unit>
    suspend fun deleteMedia(mediaId: String): Result<Unit>
    suspend fun addLyric(lyric: LyricItem, addedById: String): Result<Unit>
    suspend fun updateLyric(lyric: LyricItem): Result<Unit>
    suspend fun addDrama(drama: DramaItem, addedById: String): Result<Unit>
    suspend fun updateDrama(drama: DramaItem): Result<Unit>
    suspend fun deleteDrama(dramaId: String): Result<Unit>
    suspend fun addNotice(notice: NoticeItem, authorId: String): Result<Unit>
    suspend fun addChatMessage(message: ChatMessage): Result<Unit>
    suspend fun toggleChatReaction(messageId: String, emoji: String, uid: String): Result<Unit>
    suspend fun addApplication(letter: ApplicationLetter): Result<Unit>
    suspend fun updateApplicationStatus(applicationId: String, status: String): Result<Unit>
    suspend fun addComplaint(complaint: ComplaintSuggestion): Result<Unit>
    suspend fun markComplaintReviewed(complaintId: String): Result<Unit>
}

class FirestoreUdvabonRepository(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : UdvabonCloudRepository {

    private companion object {
        const val COL_ORG_SETTINGS = "org_settings"
        const val DOC_CONFIG = "config"
        const val COL_USERS = "users"
        const val COL_ROSTER = "roster"
        const val COL_MEDIA = "media"
        const val COL_LYRICS = "lyrics"
        const val COL_DRAMAS = "dramas"
        const val COL_NOTICES = "notices"
        const val COL_CHATS = "chats"
        const val COL_APPLICATIONS = "applications"
        const val COL_COMPLAINTS = "complaints"
    }

    override fun observeOrgSettings(): Flow<Result<OrgConfigState>> = callbackFlow {
        val docRef = firestore.collection(COL_ORG_SETTINGS).document(DOC_CONFIG)
        val listener = docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                try {
                    handleFirestoreError(error, OperationType.GET, "$COL_ORG_SETTINGS/$DOC_CONFIG", auth)
                } catch (e: Exception) {
                    trySend(Result.failure(e))
                }
                return@addSnapshotListener
            }
            if (snapshot == null || !snapshot.exists()) {
                trySend(
                    Result.success(
                        OrgConfigState(
                            settings = OrgDefaults.defaultOrgSettings,
                            existsInCloud = false,
                            hasDirector = false,
                            directorUid = null
                        )
                    )
                )
            } else {
                try {
                    trySend(Result.success(parseOrgConfigState(snapshot)))
                } catch (e: Exception) {
                    trySend(Result.failure(e))
                }
            }
        }
        awaitClose { listener.remove() }
    }

    override fun observeOwnUser(uid: String): Flow<Result<UserAccount?>> = callbackFlow {
        val docRef = firestore.collection(COL_USERS).document(uid)
        val listener = docRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                try {
                    handleFirestoreError(error, OperationType.GET, "$COL_USERS/$uid", auth)
                } catch (e: Exception) {
                    trySend(Result.failure(e))
                }
                return@addSnapshotListener
            }
            if (snapshot == null || !snapshot.exists()) {
                trySend(Result.success(null))
            } else {
                try {
                    trySend(Result.success(parseUserAccount(snapshot)))
                } catch (e: Exception) {
                    trySend(Result.failure(e))
                }
            }
        }
        awaitClose { listener.remove() }
    }

    override fun observeDirectoryUsers(uid: String, isOfficial: Boolean): Flow<Result<List<UserAccount>>> {
        return if (isOfficial) {
            callbackFlow {
                val listener = firestore.collection(COL_USERS)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            try {
                                handleFirestoreError(error, OperationType.LIST, COL_USERS, auth)
                            } catch (e: Exception) {
                                trySend(Result.failure(e))
                            }
                            return@addSnapshotListener
                        }
                        val users = snapshot?.documents?.mapNotNull { doc ->
                            runCatching { parseUserAccount(doc) }.getOrNull()
                        }?.sortedBy { it.highestPriorityRole.hierarchyRank } ?: emptyList()
                        trySend(Result.success(users))
                    }
                awaitClose { listener.remove() }
            }
        } else {
            val rosterFlow: Flow<Result<List<UserAccount>>> = callbackFlow {
                val listener = firestore.collection(COL_ROSTER)
                    .whereEqualTo("status", AccountStatus.ACTIVE.name)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            try {
                                handleFirestoreError(error, OperationType.LIST, COL_ROSTER, auth)
                            } catch (e: Exception) {
                                trySend(Result.failure(e))
                            }
                            return@addSnapshotListener
                        }
                        val rosterUsers = snapshot?.documents?.mapNotNull { doc ->
                            runCatching { parseRosterAsUser(doc) }.getOrNull()
                        } ?: emptyList()
                        trySend(Result.success(rosterUsers))
                    }
                awaitClose { listener.remove() }
            }
            combine(observeOwnUser(uid), rosterFlow) { ownRes, rosterRes ->
                val failure = ownRes.exceptionOrNull() ?: rosterRes.exceptionOrNull()
                if (failure != null) {
                    Result.failure(failure)
                } else {
                    val own = ownRes.getOrNull()
                    val rosterList = rosterRes.getOrNull().orEmpty()
                    val merged = buildList {
                        if (own != null) add(own)
                        rosterList.forEach { member ->
                            if (own == null || member.id != own.id) {
                                add(member)
                            }
                        }
                    }.sortedBy { it.highestPriorityRole.hierarchyRank }
                    Result.success(merged)
                }
            }
        }
    }

    override fun observeMedia(): Flow<Result<List<MediaContent>>> = callbackFlow {
        val listener = firestore.collection(COL_MEDIA)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    try {
                        handleFirestoreError(error, OperationType.LIST, COL_MEDIA, auth)
                    } catch (e: Exception) {
                        trySend(Result.failure(e))
                    }
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    runCatching { parseMedia(doc) }.getOrNull()
                } ?: emptyList()
                trySend(Result.success(items))
            }
        awaitClose { listener.remove() }
    }

    override fun observeLyrics(): Flow<Result<List<LyricItem>>> = callbackFlow {
        val listener = firestore.collection(COL_LYRICS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    try {
                        handleFirestoreError(error, OperationType.LIST, COL_LYRICS, auth)
                    } catch (e: Exception) {
                        trySend(Result.failure(e))
                    }
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    runCatching { parseLyric(doc) }.getOrNull()
                } ?: emptyList()
                trySend(Result.success(items))
            }
        awaitClose { listener.remove() }
    }

    override fun observeDramas(): Flow<Result<List<DramaItem>>> = callbackFlow {
        val listener = firestore.collection(COL_DRAMAS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    try {
                        handleFirestoreError(error, OperationType.LIST, COL_DRAMAS, auth)
                    } catch (e: Exception) {
                        trySend(Result.failure(e))
                    }
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull { doc ->
                    runCatching { parseDrama(doc) }.getOrNull()
                } ?: emptyList()
                trySend(Result.success(items))
            }
        awaitClose { listener.remove() }
    }

    override fun observeNotices(isOfficial: Boolean): Flow<Result<List<NoticeItem>>> = callbackFlow {
        val query = if (isOfficial) {
            firestore.collection(COL_NOTICES)
        } else {
            firestore.collection(COL_NOTICES).whereEqualTo("audience", NoticeAudience.ALL.name)
        }
        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                try {
                    handleFirestoreError(error, OperationType.LIST, COL_NOTICES, auth)
                } catch (e: Exception) {
                    trySend(Result.failure(e))
                }
                return@addSnapshotListener
            }
            val items = snapshot?.documents?.mapNotNull { doc ->
                runCatching { parseNotice(doc) }.getOrNull()
            }?.sortedByDescending { it.createdAtMillis } ?: emptyList()
            trySend(Result.success(items))
        }
        awaitClose { listener.remove() }
    }

    override fun observeChats(channels: List<ChatChannel>, currentUid: String): Flow<Result<List<ChatMessage>>> {
        if (channels.isEmpty()) return flowOf(Result.success(emptyList()))
        val channelFlows = channels.distinct().map { channel ->
            observeChannelChats(channel, currentUid)
        }
        return combine(channelFlows) { results ->
            val failure = results.firstOrNull { it.isFailure }?.exceptionOrNull()
            if (failure != null) {
                Result.failure(failure)
            } else {
                val combined = results
                    .flatMap { it.getOrNull().orEmpty() }
                    .distinctBy { it.id }
                    .sortedBy { it.createdAtMillis }
                Result.success(combined)
            }
        }
    }

    private fun observeChannelChats(channel: ChatChannel, currentUid: String): Flow<Result<List<ChatMessage>>> = callbackFlow {
        val listener = firestore.collection(COL_CHATS)
            .whereEqualTo("channel", channel.name)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    try {
                        handleFirestoreError(error, OperationType.LIST, COL_CHATS, auth)
                    } catch (e: Exception) {
                        trySend(Result.failure(e))
                    }
                    return@addSnapshotListener
                }
                val msgs = snapshot?.documents?.mapNotNull { doc ->
                    runCatching { parseChatMessage(doc, currentUid) }.getOrNull()
                } ?: emptyList()
                trySend(Result.success(msgs))
            }
        awaitClose { listener.remove() }
    }

    override fun observeApplications(uid: String, isOfficial: Boolean): Flow<Result<List<ApplicationLetter>>> = callbackFlow {
        val query = if (isOfficial) {
            firestore.collection(COL_APPLICATIONS)
        } else {
            firestore.collection(COL_APPLICATIONS).whereEqualTo("applicantId", uid)
        }
        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                try {
                    handleFirestoreError(error, OperationType.LIST, COL_APPLICATIONS, auth)
                } catch (e: Exception) {
                    trySend(Result.failure(e))
                }
                return@addSnapshotListener
            }
            val items = snapshot?.documents?.mapNotNull { doc ->
                runCatching { parseApplication(doc) }.getOrNull()
            }?.sortedByDescending { it.createdAtMillis } ?: emptyList()
            trySend(Result.success(items))
        }
        awaitClose { listener.remove() }
    }

    override fun observeComplaints(uid: String, isOfficial: Boolean): Flow<Result<List<ComplaintSuggestion>>> = callbackFlow {
        val query = if (isOfficial) {
            firestore.collection(COL_COMPLAINTS)
        } else {
            firestore.collection(COL_COMPLAINTS).whereEqualTo("senderId", uid)
        }
        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                try {
                    handleFirestoreError(error, OperationType.LIST, COL_COMPLAINTS, auth)
                } catch (e: Exception) {
                    trySend(Result.failure(e))
                }
                return@addSnapshotListener
            }
            val items = snapshot?.documents?.mapNotNull { doc ->
                runCatching { parseComplaint(doc) }.getOrNull()
            }?.sortedByDescending { it.createdAtMillis } ?: emptyList()
            trySend(Result.success(items))
        }
        awaitClose { listener.remove() }
    }

    // ---- Write Operations ----

    override suspend fun registerUser(
        user: UserAccount,
        isDirectorOnboarding: Boolean,
        orgConfigState: OrgConfigState
    ): Result<Unit> {
        return runFirestoreWrite(OperationType.CREATE, "$COL_USERS/${user.id}") {
            val batch = firestore.batch()
            if (isDirectorOnboarding) {
                val orgRef = firestore.collection(COL_ORG_SETTINGS).document(DOC_CONFIG)
                if (!orgConfigState.existsInCloud) {
                    batch.set(
                        orgRef,
                        orgSettingsToMap(
                            settings = orgConfigState.settings,
                            hasDirector = true,
                            directorUid = user.id,
                            includeCreatedAt = true
                        )
                    )
                } else {
                    batch.update(
                        orgRef,
                        mapOf(
                            "hasDirector" to true,
                            "directorUid" to user.id,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.set(
                firestore.collection(COL_USERS).document(user.id),
                userToCreateMap(user)
            )
            batch.set(
                firestore.collection(COL_ROSTER).document(user.id),
                rosterToCreateMap(user)
            )
            batch.commit().await()
        }
    }

    override suspend fun updateUserWithRoster(
        user: UserAccount,
        clearedOptionalFields: Set<String>
    ): Result<Unit> {
        return runFirestoreWrite(OperationType.UPDATE, "$COL_USERS/${user.id}") {
            val batch = firestore.batch()
            val userUpdates = userToUpdateMap(user, clearedOptionalFields)
            val rosterUpdates = rosterToUpdateMap(user, clearedOptionalFields)
            batch.update(firestore.collection(COL_USERS).document(user.id), userUpdates)
            batch.update(firestore.collection(COL_ROSTER).document(user.id), rosterUpdates)
            batch.commit().await()
        }
    }

    override suspend fun updateSecretariatMember(
        userId: String,
        isSecretariat: Boolean
    ): Result<Unit> {
        return runFirestoreWrite(OperationType.UPDATE, "$COL_USERS/$userId") {
            val updates = mapOf(
                "isSecretariat" to isSecretariat,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val batch = firestore.batch()
            batch.update(firestore.collection(COL_USERS).document(userId), updates)
            batch.update(firestore.collection(COL_ROSTER).document(userId), updates)
            batch.commit().await()
        }
    }

    override suspend fun updateProgramPrepMember(
        userId: String,
        isProgramPrepMember: Boolean
    ): Result<Unit> {
        return runFirestoreWrite(OperationType.UPDATE, "$COL_USERS/$userId") {
            val updates = mapOf(
                "isProgramPrepMember" to isProgramPrepMember,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val batch = firestore.batch()
            batch.update(firestore.collection(COL_USERS).document(userId), updates)
            batch.update(firestore.collection(COL_ROSTER).document(userId), updates)
            batch.commit().await()
        }
    }

    override suspend fun updateUserGameAccess(
        userId: String,
        revoked: Boolean,
        reason: String?
    ): Result<Unit> {
        return runFirestoreWrite(OperationType.UPDATE, "$COL_USERS/$userId") {
            val cleanReason = reason?.trim()?.takeIf { it.isNotBlank() }?.take(300)
            val updates = buildMap<String, Any> {
                put("gameAccessRevoked", revoked)
                if (revoked && cleanReason != null) {
                    put("gameRevocationReason", cleanReason)
                } else {
                    put("gameRevocationReason", FieldValue.delete())
                }
                put("updatedAt", FieldValue.serverTimestamp())
            }
            val batch = firestore.batch()
            batch.update(firestore.collection(COL_USERS).document(userId), updates)
            batch.update(firestore.collection(COL_ROSTER).document(userId), updates)
            batch.commit().await()
        }
    }

    override suspend fun deleteUserAccount(userId: String): Result<Unit> {
        return runFirestoreWrite(OperationType.DELETE, "$COL_USERS/$userId") {
            val batch = firestore.batch()
            batch.delete(firestore.collection(COL_USERS).document(userId))
            batch.delete(firestore.collection(COL_ROSTER).document(userId))
            batch.commit().await()
        }
    }

    override suspend fun saveOrgSettings(
        updatedSettings: OrgSettings,
        affectedUsers: List<UserAccount>
    ): Result<Unit> {
        return runFirestoreWrite(OperationType.UPDATE, "$COL_ORG_SETTINGS/$DOC_CONFIG") {
            val batch = firestore.batch()
            batch.update(
                firestore.collection(COL_ORG_SETTINGS).document(DOC_CONFIG),
                orgSettingsToMap(
                    settings = updatedSettings,
                    hasDirector = null,
                    directorUid = null,
                    includeCreatedAt = false
                )
            )
            affectedUsers.forEach { user ->
                addBatchUserAndRosterUpdate(
                    batch = batch,
                    user = user,
                    clearedOptionalFields = setOf("customPostId", "requestedCustomPostId")
                        .filter { key ->
                            (key == "customPostId" && user.customPostId == null) ||
                                (key == "requestedCustomPostId" && user.requestedCustomPostId == null)
                        }.toSet()
                )
            }
            batch.commit().await()
        }
    }

    override suspend fun addMedia(media: MediaContent, addedById: String): Result<Unit> {
        return runFirestoreWrite(OperationType.CREATE, "$COL_MEDIA/${media.id}") {
            val payload = buildMap<String, Any> {
                put("titleBn", media.titleBn.take(200))
                put("titleEn", media.titleEn.take(200))
                put("category", media.category.name)
                put("subCategory", media.subCategory.name)
                if (media.topicLabel.isNotBlank()) put("topicLabel", media.topicLabel.take(80))
                put("youtubeUrl", media.youtubeUrl.take(500))
                media.lyricId?.takeIf { it.isNotBlank() }?.let { put("lyricId", it.take(128)) }
                put("artistName", media.artistName.take(160))
                put("addedById", addedById)
                put("addedByName", media.addedByName.ifBlank { "Udvabon" }.take(120))
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            firestore.collection(COL_MEDIA).document(media.id).set(payload).await()
        }
    }

    override suspend fun updateMedia(media: MediaContent): Result<Unit> {
        return runFirestoreWrite(OperationType.UPDATE, "$COL_MEDIA/${media.id}") {
            val updates = buildMap<String, Any> {
                put("titleBn", media.titleBn.take(200))
                put("titleEn", media.titleEn.take(200))
                put("category", media.category.name)
                put("subCategory", media.subCategory.name)
                put("topicLabel", media.topicLabel.take(80))
                put("youtubeUrl", media.youtubeUrl.take(500))
                put("artistName", media.artistName.take(160))
                put("updatedAt", FieldValue.serverTimestamp())
            }
            firestore.collection(COL_MEDIA).document(media.id).update(updates).await()
        }
    }

    override suspend fun deleteMedia(mediaId: String): Result<Unit> {
        return runFirestoreWrite(OperationType.DELETE, "$COL_MEDIA/$mediaId") {
            firestore.collection(COL_MEDIA).document(mediaId).delete().await()
        }
    }

    override suspend fun addLyric(lyric: LyricItem, addedById: String): Result<Unit> {
        return runFirestoreWrite(OperationType.CREATE, "$COL_LYRICS/${lyric.id}") {
            val payload = buildMap<String, Any> {
                put("titleBn", lyric.titleBn.take(200))
                put("titleEn", lyric.titleEn.take(200))
                put("subCategory", lyric.subCategory.name)
                if (lyric.topicLabel.isNotBlank()) put("topicLabel", lyric.topicLabel.take(80))
                put("lyricist", lyric.lyricist.take(160))
                put("composer", lyric.composer.take(160))
                put("singer", lyric.singer.take(160))
                put("performanceMode", lyric.performanceMode.name)
                put("lyricsText", lyric.lyricsText.take(15000))
                lyric.youtubeUrl?.takeIf { it.isNotBlank() }?.let { put("youtubeUrl", it.take(500)) }
                put("addedById", addedById)
                put("addedByName", lyric.addedByName.ifBlank { "Udvabon" }.take(120))
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            firestore.collection(COL_LYRICS).document(lyric.id).set(payload).await()
        }
    }

    override suspend fun updateLyric(lyric: LyricItem): Result<Unit> {
        return runFirestoreWrite(OperationType.UPDATE, "$COL_LYRICS/${lyric.id}") {
            val updates = buildMap<String, Any> {
                put("titleBn", lyric.titleBn.take(200))
                put("titleEn", lyric.titleEn.take(200))
                put("subCategory", lyric.subCategory.name)
                put("topicLabel", lyric.topicLabel.take(80))
                put("lyricist", lyric.lyricist.take(160))
                put("composer", lyric.composer.take(160))
                put("singer", lyric.singer.take(160))
                put("performanceMode", lyric.performanceMode.name)
                put("lyricsText", lyric.lyricsText.take(15000))
                val yt = lyric.youtubeUrl?.takeIf { it.isNotBlank() }
                if (yt != null) put("youtubeUrl", yt.take(500)) else put("youtubeUrl", FieldValue.delete())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            firestore.collection(COL_LYRICS).document(lyric.id).update(updates).await()
        }
    }

    override suspend fun addDrama(drama: DramaItem, addedById: String): Result<Unit> {
        return runFirestoreWrite(OperationType.CREATE, "$COL_DRAMAS/${drama.id}") {
            val payload = buildMap<String, Any> {
                put("titleBn", drama.titleBn.take(200))
                put("titleEn", drama.titleEn.take(200))
                put("topic", drama.topic.take(80))
                put("characters", drama.characters.take(2000))
                put("themeText", drama.themeText.take(15000))
                drama.youtubeUrl?.takeIf { it.isNotBlank() }?.let { put("youtubeUrl", it.take(500)) }
                put("addedById", addedById)
                put("addedByName", drama.addedByName.ifBlank { "Udvabon" }.take(120))
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            firestore.collection(COL_DRAMAS).document(drama.id).set(payload).await()
        }
    }

    override suspend fun updateDrama(drama: DramaItem): Result<Unit> {
        return runFirestoreWrite(OperationType.UPDATE, "$COL_DRAMAS/${drama.id}") {
            val updates = buildMap<String, Any> {
                put("titleBn", drama.titleBn.take(200))
                put("titleEn", drama.titleEn.take(200))
                put("topic", drama.topic.take(80))
                put("characters", drama.characters.take(2000))
                put("themeText", drama.themeText.take(15000))
                val yt = drama.youtubeUrl?.takeIf { it.isNotBlank() }
                if (yt != null) put("youtubeUrl", yt.take(500)) else put("youtubeUrl", FieldValue.delete())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            firestore.collection(COL_DRAMAS).document(drama.id).update(updates).await()
        }
    }

    override suspend fun deleteDrama(dramaId: String): Result<Unit> {
        return runFirestoreWrite(OperationType.DELETE, "$COL_DRAMAS/$dramaId") {
            firestore.collection(COL_DRAMAS).document(dramaId).delete().await()
        }
    }

    override suspend fun addNotice(notice: NoticeItem, authorId: String): Result<Unit> {
        return runFirestoreWrite(OperationType.CREATE, "$COL_NOTICES/${notice.id}") {
            val payload = buildMap<String, Any> {
                put("titleBn", notice.titleBn.take(200))
                put("titleEn", notice.titleEn.take(200))
                put("bodyBn", notice.bodyBn.take(5000))
                put("bodyEn", notice.bodyEn.take(5000))
                put("authorId", authorId)
                put("authorName", notice.authorName.ifBlank { "Udvabon" }.take(120))
                put("authorRole", notice.authorRole.name)
                put("authorCustomTitle", notice.authorCustomTitle.take(160))
                put("audience", notice.audience.name)
                put("dateLabel", notice.dateLabel.take(60))
                put("isAutoGenerated", notice.isAutoGenerated)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            firestore.collection(COL_NOTICES).document(notice.id).set(payload).await()
        }
    }

    override suspend fun addChatMessage(message: ChatMessage): Result<Unit> {
        return runFirestoreWrite(OperationType.CREATE, "$COL_CHATS/${message.id}") {
            val payload = buildMap<String, Any> {
                put("wing", message.wing.name)
                put("channel", message.effectiveChannel.name)
                put("senderId", message.senderId)
                put("senderName", message.senderName.ifBlank { "Member" }.take(120))
                put("senderRole", message.senderRole.name)
                put("senderCustomTitle", message.senderCustomTitle.take(160))
                message.senderPhotoUri?.takeIf { it.isNotBlank() }?.let { put("senderPhotoUri", it.take(1000)) }
                put("text", message.text.take(3000))
                message.attachmentUri?.takeIf { it.isNotBlank() }?.let { put("attachmentUri", it.take(1000)) }
                put("reactionUsers", emptyMap<String, List<String>>())
                put("timeLabel", message.timeLabel.take(40))
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            firestore.collection(COL_CHATS).document(message.id).set(payload).await()
        }
    }

    override suspend fun toggleChatReaction(messageId: String, emoji: String, uid: String): Result<Unit> {
        return runFirestoreWrite(OperationType.UPDATE, "$COL_CHATS/$messageId") {
            val docRef = firestore.collection(COL_CHATS).document(messageId)
            val snap = docRef.get().await()
            if (!snap.exists()) return@runFirestoreWrite
            val rawReactions = snap.get("reactionUsers") as? Map<*, *> ?: emptyMap<Any, Any>()
            val updated = mutableMapOf<String, List<String>>()
            for ((k, v) in rawReactions) {
                val key = k as? String ?: continue
                val users = (v as? List<*>)?.mapNotNull { it as? String }?.distinct() ?: emptyList()
                if (users.isNotEmpty()) updated[key] = users
            }
            val currentForEmoji = updated[emoji] ?: emptyList()
            val nextForEmoji = if (uid in currentForEmoji) {
                currentForEmoji - uid
            } else {
                currentForEmoji + uid
            }
            if (nextForEmoji.isEmpty()) {
                updated.remove(emoji)
            } else {
                updated[emoji] = nextForEmoji
            }
            docRef.update(
                mapOf(
                    "reactionUsers" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    override suspend fun addApplication(letter: ApplicationLetter): Result<Unit> {
        return runFirestoreWrite(OperationType.CREATE, "$COL_APPLICATIONS/${letter.id}") {
            val payload = mapOf(
                "applicantId" to letter.applicantId,
                "applicantName" to letter.applicantName.ifBlank { "Member" }.take(120),
                "applicantRole" to letter.applicantRole.name,
                "applicantWing" to letter.applicantWing.name,
                "subject" to letter.subject.take(250),
                "body" to letter.body.take(8000),
                "status" to letter.status,
                "directorNote" to letter.directorNote.take(1000),
                "dateLabel" to letter.dateLabel.take(60),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            firestore.collection(COL_APPLICATIONS).document(letter.id).set(payload).await()
        }
    }

    override suspend fun updateApplicationStatus(applicationId: String, status: String): Result<Unit> {
        return runFirestoreWrite(OperationType.UPDATE, "$COL_APPLICATIONS/$applicationId") {
            firestore.collection(COL_APPLICATIONS).document(applicationId).update(
                mapOf(
                    "status" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    override suspend fun addComplaint(complaint: ComplaintSuggestion): Result<Unit> {
        return runFirestoreWrite(OperationType.CREATE, "$COL_COMPLAINTS/${complaint.id}") {
            val payload = mapOf(
                "senderId" to complaint.senderId,
                "senderName" to complaint.senderName.ifBlank { "Member" }.take(120),
                "isComplaint" to complaint.isComplaint,
                "isAnonymous" to complaint.isAnonymous,
                "subject" to complaint.subject.take(250),
                "details" to complaint.details.take(5000),
                "status" to complaint.status,
                "dateLabel" to complaint.dateLabel.take(60),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            firestore.collection(COL_COMPLAINTS).document(complaint.id).set(payload).await()
        }
    }

    override suspend fun markComplaintReviewed(complaintId: String): Result<Unit> {
        return runFirestoreWrite(OperationType.UPDATE, "$COL_COMPLAINTS/$complaintId") {
            firestore.collection(COL_COMPLAINTS).document(complaintId).update(
                mapOf(
                    "status" to "REVIEWED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    // ---- Helper Serialization & Batch Helpers ----

    private fun addBatchUserAndRosterUpdate(
        batch: WriteBatch,
        user: UserAccount,
        clearedOptionalFields: Set<String>
    ) {
        batch.update(
            firestore.collection(COL_USERS).document(user.id),
            userToUpdateMap(user, clearedOptionalFields)
        )
        batch.update(
            firestore.collection(COL_ROSTER).document(user.id),
            rosterToUpdateMap(user, clearedOptionalFields)
        )
    }

    private suspend inline fun runFirestoreWrite(
        op: OperationType,
        path: String,
        crossinline block: suspend () -> Unit
    ): Result<Unit> {
        return try {
            block()
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            try {
                handleFirestoreError(e, op, path, auth)
            } catch (logged: Exception) {
                Result.failure(logged)
            }
        }
    }

    private fun userToCreateMap(user: UserAccount): Map<String, Any> = buildMap {
        put("uid", user.id)
        put("fullName", user.fullName.take(120))
        put("fatherName", user.fatherName.take(120))
        put("motherName", user.motherName.take(120))
        put("mobile", user.mobile.take(30))
        put("address", user.address.take(500))
        put("presentAddress", addressToMap(user.presentAddress))
        put("permanentAddress", addressToMap(user.permanentAddress))
        put("gmail", user.gmail.take(160))
        put("facebookLink", user.facebookLink.take(300))
        put("bloodGroup", user.bloodGroup.take(20))
        put("memberId", user.memberId.take(30))
        put("dateOfBirth", user.dateOfBirth.take(40))
        put("educationalInstitution", user.educationalInstitution.take(200))
        user.photoUri?.takeIf { it.isNotBlank() }?.let { put("photoUri", it.take(1000)) }
        put("wing", user.wing.name)
        put("role", user.role.name)
        put("requestedRole", user.requestedRole.name)
        put("additionalRoles", user.additionalRoles.map { it.name })
        put("additionalCustomPosts", user.additionalCustomPosts.map(::customPostToMap))
        user.customPostId?.takeIf { it.isNotBlank() }?.let { put("customPostId", it.take(128)) }
        put("customPostTitleBn", user.customPostTitleBn.take(120))
        put("customPostTitleEn", user.customPostTitleEn.take(120))
        user.requestedCustomPostId?.takeIf { it.isNotBlank() }?.let { put("requestedCustomPostId", it.take(128)) }
        put("requestedCustomPostTitleBn", user.requestedCustomPostTitleBn.take(120))
        put("requestedCustomPostTitleEn", user.requestedCustomPostTitleEn.take(120))
        put("requestedAdditionalRoles", user.requestedAdditionalRoles.map { it.name })
        put("requestedAdditionalCustomPosts", user.requestedAdditionalCustomPosts.map(::customPostToMap))
        put("status", user.status.name)
        put("isSecretariat", user.isSecretariat)
        put("isProgramPrepMember", user.isProgramPrepMember)
        user.suspendedUntilMillis?.let { put("suspendedUntilMillis", it) }
        user.suspensionReason?.takeIf { it.isNotBlank() }?.let { put("suspensionReason", it.take(300)) }
        put("joinedAtMillis", user.joinedAtMillis)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    private fun userToUpdateMap(
        user: UserAccount,
        clearedOptionalFields: Set<String>
    ): Map<String, Any> = buildMap {
        put("fullName", user.fullName.take(120))
        put("fatherName", user.fatherName.take(120))
        put("motherName", user.motherName.take(120))
        put("mobile", user.mobile.take(30))
        put("address", user.address.take(500))
        put("presentAddress", addressToMap(user.presentAddress))
        put("permanentAddress", addressToMap(user.permanentAddress))
        put("gmail", user.gmail.take(160))
        put("facebookLink", user.facebookLink.take(300))
        put("bloodGroup", user.bloodGroup.take(20))
        put("memberId", user.memberId.take(30))
        put("dateOfBirth", user.dateOfBirth.take(40))
        put("educationalInstitution", user.educationalInstitution.take(200))
        val photo = user.photoUri?.takeIf { it.isNotBlank() }
        if (photo != null) put("photoUri", photo.take(1000))
        else if ("photoUri" in clearedOptionalFields) put("photoUri", FieldValue.delete())

        put("wing", user.wing.name)
        put("role", user.role.name)
        put("requestedRole", user.requestedRole.name)
        put("additionalRoles", user.additionalRoles.map { it.name })
        put("additionalCustomPosts", user.additionalCustomPosts.map(::customPostToMap))

        val cpId = user.customPostId?.takeIf { it.isNotBlank() }
        if (cpId != null) put("customPostId", cpId.take(128))
        else if ("customPostId" in clearedOptionalFields) put("customPostId", FieldValue.delete())

        put("customPostTitleBn", user.customPostTitleBn.take(120))
        put("customPostTitleEn", user.customPostTitleEn.take(120))

        val reqCpId = user.requestedCustomPostId?.takeIf { it.isNotBlank() }
        if (reqCpId != null) put("requestedCustomPostId", reqCpId.take(128))
        else if ("requestedCustomPostId" in clearedOptionalFields) put("requestedCustomPostId", FieldValue.delete())

        put("requestedCustomPostTitleBn", user.requestedCustomPostTitleBn.take(120))
        put("requestedCustomPostTitleEn", user.requestedCustomPostTitleEn.take(120))
        put("requestedAdditionalRoles", user.requestedAdditionalRoles.map { it.name })
        put("requestedAdditionalCustomPosts", user.requestedAdditionalCustomPosts.map(::customPostToMap))
        put("status", user.status.name)
        put("isSecretariat", user.isSecretariat)
        put("isProgramPrepMember", user.isProgramPrepMember)

        val suspUntil = user.suspendedUntilMillis
        if (suspUntil != null) put("suspendedUntilMillis", suspUntil)
        else if ("suspendedUntilMillis" in clearedOptionalFields) put("suspendedUntilMillis", FieldValue.delete())

        val suspReason = user.suspensionReason?.takeIf { it.isNotBlank() }
        if (suspReason != null) put("suspensionReason", suspReason.take(300))
        else if ("suspensionReason" in clearedOptionalFields) put("suspensionReason", FieldValue.delete())

        put("joinedAtMillis", user.joinedAtMillis)
        put("updatedAt", FieldValue.serverTimestamp())
    }

    private fun rosterToCreateMap(user: UserAccount): Map<String, Any> = buildMap {
        put("uid", user.id)
        put("fullName", user.fullName.take(120))
        user.photoUri?.takeIf { it.isNotBlank() }?.let { put("photoUri", it.take(1000)) }
        put("bloodGroup", user.bloodGroup.take(20))
        put("memberId", user.memberId.take(30))
        put("wing", user.wing.name)
        put("role", user.role.name)
        put("additionalRoles", user.additionalRoles.map { it.name })
        put("additionalCustomPosts", user.additionalCustomPosts.map(::customPostToMap))
        user.customPostId?.takeIf { it.isNotBlank() }?.let { put("customPostId", it.take(128)) }
        put("customPostTitleBn", user.customPostTitleBn.take(120))
        put("customPostTitleEn", user.customPostTitleEn.take(120))
        put("status", user.status.name)
        put("isSecretariat", user.isSecretariat)
        put("isProgramPrepMember", user.isProgramPrepMember)
        put("joinedAtMillis", user.joinedAtMillis)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    private fun rosterToUpdateMap(
        user: UserAccount,
        clearedOptionalFields: Set<String>
    ): Map<String, Any> = buildMap {
        put("fullName", user.fullName.take(120))
        val photo = user.photoUri?.takeIf { it.isNotBlank() }
        if (photo != null) put("photoUri", photo.take(1000))
        else if ("photoUri" in clearedOptionalFields) put("photoUri", FieldValue.delete())

        put("bloodGroup", user.bloodGroup.take(20))
        put("memberId", user.memberId.take(30))
        put("wing", user.wing.name)
        put("role", user.role.name)
        put("additionalRoles", user.additionalRoles.map { it.name })
        put("additionalCustomPosts", user.additionalCustomPosts.map(::customPostToMap))

        val cpId = user.customPostId?.takeIf { it.isNotBlank() }
        if (cpId != null) put("customPostId", cpId.take(128))
        else if ("customPostId" in clearedOptionalFields) put("customPostId", FieldValue.delete())

        put("customPostTitleBn", user.customPostTitleBn.take(120))
        put("customPostTitleEn", user.customPostTitleEn.take(120))
        put("status", user.status.name)
        put("isSecretariat", user.isSecretariat)
        put("isProgramPrepMember", user.isProgramPrepMember)
        put("joinedAtMillis", user.joinedAtMillis)
        put("updatedAt", FieldValue.serverTimestamp())
    }

    private fun orgSettingsToMap(
        settings: OrgSettings,
        hasDirector: Boolean?,
        directorUid: String?,
        includeCreatedAt: Boolean
    ): Map<String, Any> = buildMap {
        put("orgNameBn", settings.orgNameBn.take(200))
        put("orgNameEn", settings.orgNameEn.take(200))
        put("locationBn", settings.locationBn.take(200))
        put("locationEn", settings.locationEn.take(200))
        put("foundedYear", settings.foundedYear.take(40))
        put("logoUrl", settings.logoUrl.take(1000))
        put("coverPhotoUrl", settings.coverPhotoUrl.take(1000))
        put("aboutBannerImageUrl", settings.aboutBannerImageUrl.take(1000))
        put("youtubeTitleBn", settings.youtubeTitleBn.take(120))
        put("youtubeTitleEn", settings.youtubeTitleEn.take(120))
        put("youtubeChannelUrl", settings.youtubeChannelUrl.take(500))
        put("facebookTitleBn", settings.facebookTitleBn.take(120))
        put("facebookTitleEn", settings.facebookTitleEn.take(120))
        put("facebookPageUrl", settings.facebookPageUrl.take(500))
        put("customOfficialPosts", settings.customOfficialPosts.map(::customPostToMap))
        put("customLinks", settings.customLinks.map(::customLinkToMap))
        put("customTopics", settings.customTopics.map(::customTopicToMap))
        put("topicOverrides", settings.topicOverrides)
        put("sabekMembers", settings.sabekMembers.map(::sabekMemberToMap))
        put("aboutContent", aboutContentToMap(settings.aboutContent))
        settings.activePopup?.let { put("activePopup", popupToMap(it)) }
        put("initialSetupComplete", settings.initialSetupComplete)
        if (hasDirector != null) put("hasDirector", hasDirector)
        if (!directorUid.isNullOrBlank()) put("directorUid", directorUid)
        put("appsScriptWebAppUrl", settings.appsScriptWebAppUrl.take(500))
        if (includeCreatedAt) put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }

    private fun addressToMap(addr: StructuredAddress): Map<String, Any> = mapOf(
        "village" to addr.village.take(100),
        "postOffice" to addr.postOffice.take(100),
        "upazila" to addr.upazila.take(100),
        "district" to addr.district.take(100),
        "division" to addr.division.take(100)
    )

    private fun customPostToMap(post: CustomOfficialPost): Map<String, Any> = mapOf(
        "id" to post.id,
        "titleBn" to post.titleBn.take(120),
        "titleEn" to post.titleEn.take(120),
        "defaultWing" to post.defaultWing.name,
        "createdAtMillis" to post.createdAtMillis
    )

    private fun customLinkToMap(link: CustomLinkItem): Map<String, Any> = mapOf(
        "id" to link.id,
        "titleBn" to link.titleBn.take(120),
        "titleEn" to link.titleEn.take(120),
        "url" to link.url.take(500)
    )

    private fun customTopicToMap(topic: CustomTopicItem): Map<String, Any> = mapOf(
        "id" to topic.id,
        "scope" to topic.scope.take(30),
        "titleBn" to topic.titleBn.take(80),
        "titleEn" to topic.titleEn.take(80)
    )

    private fun sabekMemberToMap(sabek: SabekMember): Map<String, Any> = mapOf(
        "id" to sabek.id,
        "name" to sabek.name.take(120),
        "postTitle" to sabek.postTitle.take(120),
        "mobile" to sabek.mobile.take(30),
        "tenure" to sabek.tenure.take(80),
        "note" to sabek.note.take(400)
    )

    private fun aboutContentToMap(about: AboutContent): Map<String, Any> = mapOf(
        "foundedYear" to about.foundedYear.take(40),
        "generalDescriptionBn" to about.generalDescriptionBn.take(2000),
        "generalDescriptionEn" to about.generalDescriptionEn.take(2000),
        "historyTitleBn" to about.historyTitleBn.take(200),
        "historyTitleEn" to about.historyTitleEn.take(200),
        "historyBodyBn" to about.historyBodyBn.take(3000),
        "historyBodyEn" to about.historyBodyEn.take(3000),
        "missionTitleBn" to about.missionTitleBn.take(200),
        "missionTitleEn" to about.missionTitleEn.take(200),
        "missionBodyBn" to about.missionBodyBn.take(3000),
        "missionBodyEn" to about.missionBodyEn.take(3000),
        "objectivesTitleBn" to about.objectivesTitleBn.take(200),
        "objectivesTitleEn" to about.objectivesTitleEn.take(200),
        "objectivesBodyBn" to about.objectivesBodyBn.take(3000),
        "objectivesBodyEn" to about.objectivesBodyEn.take(3000)
    )

    private fun popupToMap(popup: PopupBanner): Map<String, Any> = buildMap {
        put("id", popup.id)
        put("titleBn", popup.titleBn.take(200))
        put("titleEn", popup.titleEn.take(200))
        put("messageBn", popup.messageBn.take(2000))
        put("messageEn", popup.messageEn.take(2000))
        put("imageUrl", popup.imageUrl.take(1000))
        put("isActive", popup.isActive)
        put("isIndefinite", popup.isIndefinite)
        popup.expiresAtMillis?.let { put("expiresAtMillis", it) }
        put("createdAtMillis", popup.createdAtMillis)
    }

    // ---- Snapshot Deserialization (Null-Safe, ServerTimestampBehavior.ESTIMATE) ----

    private fun parseOrgConfigState(doc: DocumentSnapshot): OrgConfigState {
        val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE).orEmpty()
        val defaults = OrgDefaults.defaultOrgSettings
        val customPosts = (data["customOfficialPosts"] as? List<*>)?.mapNotNull { item ->
            (item as? Map<*, *>)?.let(::parseCustomOfficialPostMap)
        } ?: emptyList()
        val customLinks = (data["customLinks"] as? List<*>)?.mapNotNull { item ->
            (item as? Map<*, *>)?.let(::parseCustomLinkMap)
        } ?: emptyList()
        val customTopics = (data["customTopics"] as? List<*>)?.mapNotNull { item ->
            (item as? Map<*, *>)?.let(::parseCustomTopicMap)
        } ?: emptyList()
        val topicOverrides = (data["topicOverrides"] as? Map<*, *>)
            ?.mapNotNull { (k, v) ->
                val ks = k as? String
                val vs = v as? String
                if (!ks.isNullOrBlank() && vs != null) ks to vs else null
            }?.toMap() ?: emptyMap()
        val sabekMembers = (data["sabekMembers"] as? List<*>)?.mapNotNull { item ->
            (item as? Map<*, *>)?.let(::parseSabekMemberMap)
        } ?: emptyList()
        val aboutMap = data["aboutContent"] as? Map<*, *>
        val about = if (aboutMap != null) parseAboutContentMap(aboutMap) else defaults.aboutContent
        val popupMap = data["activePopup"] as? Map<*, *>
        val popup = popupMap?.let(::parsePopupMap)

        val settings = OrgSettings(
            orgNameBn = (data["orgNameBn"] as? String)?.ifBlank { defaults.orgNameBn } ?: defaults.orgNameBn,
            orgNameEn = (data["orgNameEn"] as? String)?.ifBlank { defaults.orgNameEn } ?: defaults.orgNameEn,
            locationBn = (data["locationBn"] as? String) ?: defaults.locationBn,
            locationEn = (data["locationEn"] as? String) ?: defaults.locationEn,
            foundedYear = (data["foundedYear"] as? String) ?: defaults.foundedYear,
            logoUrl = (data["logoUrl"] as? String) ?: "",
            coverPhotoUrl = (data["coverPhotoUrl"] as? String) ?: "",
            aboutBannerImageUrl = (data["aboutBannerImageUrl"] as? String) ?: "",
            youtubeTitleBn = (data["youtubeTitleBn"] as? String)?.ifBlank { defaults.youtubeTitleBn } ?: defaults.youtubeTitleBn,
            youtubeTitleEn = (data["youtubeTitleEn"] as? String)?.ifBlank { defaults.youtubeTitleEn } ?: defaults.youtubeTitleEn,
            youtubeChannelUrl = (data["youtubeChannelUrl"] as? String)?.ifBlank { defaults.youtubeChannelUrl } ?: defaults.youtubeChannelUrl,
            facebookTitleBn = (data["facebookTitleBn"] as? String)?.ifBlank { defaults.facebookTitleBn } ?: defaults.facebookTitleBn,
            facebookTitleEn = (data["facebookTitleEn"] as? String)?.ifBlank { defaults.facebookTitleEn } ?: defaults.facebookTitleEn,
            facebookPageUrl = (data["facebookPageUrl"] as? String)?.ifBlank { defaults.facebookPageUrl } ?: defaults.facebookPageUrl,
            customOfficialPosts = customPosts,
            customLinks = customLinks,
            customTopics = customTopics,
            topicOverrides = topicOverrides,
            sabekMembers = sabekMembers,
            aboutContent = about,
            initialSetupComplete = (data["initialSetupComplete"] as? Boolean) ?: false,
            appsScriptWebAppUrl = (data["appsScriptWebAppUrl"] as? String) ?: "",
            activePopup = popup
        )
        return OrgConfigState(
            settings = settings,
            existsInCloud = true,
            hasDirector = (data["hasDirector"] as? Boolean) ?: false,
            directorUid = data["directorUid"] as? String
        )
    }

    private fun parseUserAccount(doc: DocumentSnapshot): UserAccount {
        val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE).orEmpty()
        val uid = (data["uid"] as? String)?.ifBlank { doc.id } ?: doc.id
        val role = parseEnum((data["role"] as? String), UserRole.STUDENT)
        val requestedRole = parseEnum((data["requestedRole"] as? String), role)
        val wing = parseEnum((data["wing"] as? String), Wing.KISHOR)
        val status = parseEnum((data["status"] as? String), AccountStatus.ACTIVE)

        return UserAccount(
            id = uid,
            fullName = (data["fullName"] as? String) ?: "",
            fatherName = (data["fatherName"] as? String) ?: "",
            motherName = (data["motherName"] as? String) ?: "",
            mobile = (data["mobile"] as? String) ?: "",
            address = (data["address"] as? String) ?: "",
            presentAddress = parseAddressMap(data["presentAddress"] as? Map<*, *>),
            permanentAddress = parseAddressMap(data["permanentAddress"] as? Map<*, *>),
            gmail = (data["gmail"] as? String) ?: "",
            facebookLink = (data["facebookLink"] as? String) ?: "",
            bloodGroup = (data["bloodGroup"] as? String) ?: "",
            memberId = (data["memberId"] as? String) ?: "",
            dateOfBirth = (data["dateOfBirth"] as? String) ?: "",
            educationalInstitution = (data["educationalInstitution"] as? String) ?: "",
            photoUri = data["photoUri"] as? String,
            wing = wing,
            role = role,
            requestedRole = requestedRole,
            additionalRoles = parseRoleList(data["additionalRoles"]),
            additionalCustomPosts = parseCustomPostList(data["additionalCustomPosts"]),
            customPostId = data["customPostId"] as? String,
            customPostTitleBn = (data["customPostTitleBn"] as? String) ?: "",
            customPostTitleEn = (data["customPostTitleEn"] as? String) ?: "",
            requestedCustomPostId = data["requestedCustomPostId"] as? String,
            requestedCustomPostTitleBn = (data["requestedCustomPostTitleBn"] as? String) ?: "",
            requestedCustomPostTitleEn = (data["requestedCustomPostTitleEn"] as? String) ?: "",
            requestedAdditionalRoles = parseRoleList(data["requestedAdditionalRoles"]),
            requestedAdditionalCustomPosts = parseCustomPostList(data["requestedAdditionalCustomPosts"]),
            status = status,
            isSecretariat = (data["isSecretariat"] as? Boolean) ?: false,
            isProgramPrepMember = (data["isProgramPrepMember"] as? Boolean) ?: false,
            gameAccessRevoked = (data["gameAccessRevoked"] as? Boolean) ?: false,
            gameRevocationReason = data["gameRevocationReason"] as? String,
            suspendedUntilMillis = (data["suspendedUntilMillis"] as? Number)?.toLong(),
            suspensionReason = data["suspensionReason"] as? String,
            joinedAtMillis = (data["joinedAtMillis"] as? Number)?.toLong() ?: System.currentTimeMillis()
        )
    }

    private fun parseRosterAsUser(doc: DocumentSnapshot): UserAccount {
        val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE).orEmpty()
        val uid = (data["uid"] as? String)?.ifBlank { doc.id } ?: doc.id
        val role = parseEnum((data["role"] as? String), UserRole.STUDENT)
        val wing = parseEnum((data["wing"] as? String), Wing.KISHOR)
        val status = parseEnum((data["status"] as? String), AccountStatus.ACTIVE)

        return UserAccount(
            id = uid,
            fullName = (data["fullName"] as? String) ?: "",
            mobile = "",
            gmail = "",
            bloodGroup = (data["bloodGroup"] as? String) ?: "",
            memberId = (data["memberId"] as? String) ?: "",
            photoUri = data["photoUri"] as? String,
            wing = wing,
            role = role,
            requestedRole = role,
            additionalRoles = parseRoleList(data["additionalRoles"]),
            additionalCustomPosts = parseCustomPostList(data["additionalCustomPosts"]),
            customPostId = data["customPostId"] as? String,
            customPostTitleBn = (data["customPostTitleBn"] as? String) ?: "",
            customPostTitleEn = (data["customPostTitleEn"] as? String) ?: "",
            status = status,
            isSecretariat = (data["isSecretariat"] as? Boolean) ?: false,
            isProgramPrepMember = (data["isProgramPrepMember"] as? Boolean) ?: false,
            gameAccessRevoked = (data["gameAccessRevoked"] as? Boolean) ?: false,
            gameRevocationReason = data["gameRevocationReason"] as? String,
            joinedAtMillis = (data["joinedAtMillis"] as? Number)?.toLong() ?: System.currentTimeMillis()
        )
    }

    private fun parseMedia(doc: DocumentSnapshot): MediaContent {
        val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE).orEmpty()
        return MediaContent(
            id = doc.id,
            titleBn = (data["titleBn"] as? String) ?: "",
            titleEn = (data["titleEn"] as? String) ?: "",
            category = parseEnum((data["category"] as? String), ContentCategory.SONG),
            subCategory = parseEnum((data["subCategory"] as? String), SongSubCategory.ALL),
            topicLabel = (data["topicLabel"] as? String) ?: "",
            youtubeUrl = (data["youtubeUrl"] as? String) ?: "",
            lyricId = data["lyricId"] as? String,
            artistName = (data["artistName"] as? String) ?: "",
            addedByName = (data["addedByName"] as? String) ?: "",
            createdAtMillis = timestampToMillis(data["createdAt"])
        )
    }

    private fun parseLyric(doc: DocumentSnapshot): LyricItem {
        val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE).orEmpty()
        return LyricItem(
            id = doc.id,
            titleBn = (data["titleBn"] as? String) ?: "",
            titleEn = (data["titleEn"] as? String) ?: "",
            subCategory = parseEnum((data["subCategory"] as? String), SongSubCategory.HAMD),
            topicLabel = (data["topicLabel"] as? String) ?: "",
            lyricist = (data["lyricist"] as? String) ?: "",
            composer = (data["composer"] as? String) ?: "",
            singer = (data["singer"] as? String) ?: "",
            performanceMode = parseEnum((data["performanceMode"] as? String), PerformanceMode.SOLO),
            lyricsText = (data["lyricsText"] as? String) ?: "",
            youtubeUrl = data["youtubeUrl"] as? String,
            addedByName = (data["addedByName"] as? String) ?: "",
            updatedAtMillis = timestampToMillis(data["updatedAt"])
        )
    }

    private fun parseDrama(doc: DocumentSnapshot): DramaItem {
        val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE).orEmpty()
        return DramaItem(
            id = doc.id,
            titleBn = (data["titleBn"] as? String) ?: "",
            titleEn = (data["titleEn"] as? String) ?: "",
            topic = (data["topic"] as? String) ?: "",
            characters = (data["characters"] as? String) ?: "",
            themeText = (data["themeText"] as? String) ?: "",
            youtubeUrl = data["youtubeUrl"] as? String,
            addedByName = (data["addedByName"] as? String) ?: "",
            updatedAtMillis = timestampToMillis(data["updatedAt"])
        )
    }

    private fun parseNotice(doc: DocumentSnapshot): NoticeItem {
        val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE).orEmpty()
        return NoticeItem(
            id = doc.id,
            titleBn = (data["titleBn"] as? String) ?: "",
            titleEn = (data["titleEn"] as? String) ?: "",
            bodyBn = (data["bodyBn"] as? String) ?: "",
            bodyEn = (data["bodyEn"] as? String) ?: "",
            authorName = (data["authorName"] as? String) ?: "",
            authorRole = parseEnum((data["authorRole"] as? String), UserRole.DIRECTOR),
            authorCustomTitle = (data["authorCustomTitle"] as? String) ?: "",
            audience = parseEnum((data["audience"] as? String), NoticeAudience.ALL),
            dateLabel = (data["dateLabel"] as? String) ?: "",
            isAutoGenerated = (data["isAutoGenerated"] as? Boolean) ?: false,
            isRead = false,
            createdAtMillis = timestampToMillis(data["createdAt"])
        )
    }

    private fun parseChatMessage(doc: DocumentSnapshot, currentUid: String): ChatMessage {
        val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE).orEmpty()
        val rawReactions = data["reactionUsers"] as? Map<*, *> ?: emptyMap<Any, Any>()
        val counts = mutableMapOf<String, Int>()
        val mine = mutableListOf<String>()
        for ((k, v) in rawReactions) {
            val emoji = k as? String ?: continue
            val uids = (v as? List<*>)?.mapNotNull { it as? String }?.distinct() ?: emptyList()
            if (uids.isNotEmpty()) {
                counts[emoji] = uids.size
                if (currentUid in uids) mine.add(emoji)
            }
        }
        val wing = parseEnum((data["wing"] as? String), Wing.KISHOR)
        val channel = parseEnum((data["channel"] as? String), ChatChannel.KISHOR)
        return ChatMessage(
            id = doc.id,
            wing = wing,
            channel = channel,
            senderId = (data["senderId"] as? String) ?: "",
            senderName = (data["senderName"] as? String) ?: "",
            senderRole = parseEnum((data["senderRole"] as? String), UserRole.STUDENT),
            senderCustomTitle = (data["senderCustomTitle"] as? String) ?: "",
            senderPhotoUri = data["senderPhotoUri"] as? String,
            text = (data["text"] as? String) ?: "",
            attachmentUri = data["attachmentUri"] as? String,
            reactions = counts,
            myReactions = mine,
            timeLabel = (data["timeLabel"] as? String) ?: "",
            createdAtMillis = timestampToMillis(data["createdAt"])
        )
    }

    private fun parseApplication(doc: DocumentSnapshot): ApplicationLetter {
        val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE).orEmpty()
        return ApplicationLetter(
            id = doc.id,
            applicantId = (data["applicantId"] as? String) ?: "",
            applicantName = (data["applicantName"] as? String) ?: "",
            applicantRole = parseEnum((data["applicantRole"] as? String), UserRole.STUDENT),
            applicantWing = parseEnum((data["applicantWing"] as? String), Wing.KISHOR),
            subject = (data["subject"] as? String) ?: "",
            body = (data["body"] as? String) ?: "",
            status = (data["status"] as? String) ?: "PENDING",
            directorNote = (data["directorNote"] as? String) ?: "",
            dateLabel = (data["dateLabel"] as? String) ?: "",
            createdAtMillis = timestampToMillis(data["createdAt"])
        )
    }

    private fun parseComplaint(doc: DocumentSnapshot): ComplaintSuggestion {
        val data = doc.getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE).orEmpty()
        return ComplaintSuggestion(
            id = doc.id,
            senderId = (data["senderId"] as? String) ?: "",
            senderName = (data["senderName"] as? String) ?: "",
            isComplaint = (data["isComplaint"] as? Boolean) ?: true,
            isAnonymous = (data["isAnonymous"] as? Boolean) ?: false,
            subject = (data["subject"] as? String) ?: "",
            details = (data["details"] as? String) ?: "",
            status = (data["status"] as? String) ?: "OPEN",
            dateLabel = (data["dateLabel"] as? String) ?: "",
            createdAtMillis = timestampToMillis(data["createdAt"])
        )
    }

    private fun parseAddressMap(map: Map<*, *>?): StructuredAddress {
        if (map == null) return StructuredAddress()
        return StructuredAddress(
            village = (map["village"] as? String) ?: "",
            postOffice = (map["postOffice"] as? String) ?: "",
            upazila = (map["upazila"] as? String) ?: "",
            district = (map["district"] as? String) ?: "",
            division = (map["division"] as? String) ?: ""
        )
    }

    private fun parseRoleList(raw: Any?): List<UserRole> =
        (raw as? List<*>)?.mapNotNull { item ->
            (item as? String)?.let { name ->
                runCatching { UserRole.valueOf(name) }.getOrNull()
            }
        } ?: emptyList()

    private fun parseCustomPostList(raw: Any?): List<CustomOfficialPost> =
        (raw as? List<*>)?.mapNotNull { item ->
            (item as? Map<*, *>)?.let(::parseCustomOfficialPostMap)
        } ?: emptyList()

    private fun parseCustomOfficialPostMap(map: Map<*, *>): CustomOfficialPost? {
        val id = (map["id"] as? String)?.takeIf { it.isNotBlank() } ?: return null
        return CustomOfficialPost(
            id = id,
            titleBn = (map["titleBn"] as? String) ?: "",
            titleEn = (map["titleEn"] as? String) ?: "",
            defaultWing = parseEnum((map["defaultWing"] as? String), Wing.KISHOR),
            createdAtMillis = (map["createdAtMillis"] as? Number)?.toLong() ?: System.currentTimeMillis()
        )
    }

    private fun parseCustomLinkMap(map: Map<*, *>): CustomLinkItem? {
        val id = (map["id"] as? String)?.takeIf { it.isNotBlank() } ?: return null
        return CustomLinkItem(
            id = id,
            titleBn = (map["titleBn"] as? String) ?: "",
            titleEn = (map["titleEn"] as? String) ?: "",
            url = (map["url"] as? String) ?: ""
        )
    }

    private fun parseCustomTopicMap(map: Map<*, *>): CustomTopicItem? {
        val id = (map["id"] as? String)?.takeIf { it.isNotBlank() } ?: return null
        return CustomTopicItem(
            id = id,
            scope = (map["scope"] as? String) ?: "SONG_SUB",
            titleBn = (map["titleBn"] as? String) ?: "",
            titleEn = (map["titleEn"] as? String) ?: ""
        )
    }

    private fun parseSabekMemberMap(map: Map<*, *>): SabekMember? {
        val id = (map["id"] as? String)?.takeIf { it.isNotBlank() } ?: return null
        return SabekMember(
            id = id,
            name = (map["name"] as? String) ?: "",
            postTitle = (map["postTitle"] as? String) ?: "",
            mobile = (map["mobile"] as? String) ?: "",
            tenure = (map["tenure"] as? String) ?: "",
            note = (map["note"] as? String) ?: ""
        )
    }

    private fun parseAboutContentMap(map: Map<*, *>): AboutContent {
        val defaults = AboutContent()
        return AboutContent(
            foundedYear = (map["foundedYear"] as? String) ?: defaults.foundedYear,
            generalDescriptionBn = (map["generalDescriptionBn"] as? String) ?: defaults.generalDescriptionBn,
            generalDescriptionEn = (map["generalDescriptionEn"] as? String) ?: defaults.generalDescriptionEn,
            historyTitleBn = (map["historyTitleBn"] as? String) ?: defaults.historyTitleBn,
            historyTitleEn = (map["historyTitleEn"] as? String) ?: defaults.historyTitleEn,
            historyBodyBn = (map["historyBodyBn"] as? String) ?: defaults.historyBodyBn,
            historyBodyEn = (map["historyBodyEn"] as? String) ?: defaults.historyBodyEn,
            missionTitleBn = (map["missionTitleBn"] as? String) ?: defaults.missionTitleBn,
            missionTitleEn = (map["missionTitleEn"] as? String) ?: defaults.missionTitleEn,
            missionBodyBn = (map["missionBodyBn"] as? String) ?: defaults.missionBodyBn,
            missionBodyEn = (map["missionBodyEn"] as? String) ?: defaults.missionBodyEn,
            objectivesTitleBn = (map["objectivesTitleBn"] as? String) ?: defaults.objectivesTitleBn,
            objectivesTitleEn = (map["objectivesTitleEn"] as? String) ?: defaults.objectivesTitleEn,
            objectivesBodyBn = (map["objectivesBodyBn"] as? String) ?: defaults.objectivesBodyBn,
            objectivesBodyEn = (map["objectivesBodyEn"] as? String) ?: defaults.objectivesBodyEn
        )
    }

    private fun parsePopupMap(map: Map<*, *>): PopupBanner? {
        val id = (map["id"] as? String)?.takeIf { it.isNotBlank() } ?: return null
        return PopupBanner(
            id = id,
            titleBn = (map["titleBn"] as? String) ?: "",
            titleEn = (map["titleEn"] as? String) ?: "",
            messageBn = (map["messageBn"] as? String) ?: "",
            messageEn = (map["messageEn"] as? String) ?: "",
            imageUrl = (map["imageUrl"] as? String) ?: "",
            isActive = (map["isActive"] as? Boolean) ?: false,
            isIndefinite = (map["isIndefinite"] as? Boolean) ?: false,
            expiresAtMillis = (map["expiresAtMillis"] as? Number)?.toLong(),
            createdAtMillis = (map["createdAtMillis"] as? Number)?.toLong() ?: System.currentTimeMillis()
        )
    }

    private inline fun <reified T : Enum<T>> parseEnum(raw: String?, fallback: T): T {
        if (raw.isNullOrBlank()) return fallback
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
    }

    private fun timestampToMillis(raw: Any?): Long = when (raw) {
        is Timestamp -> raw.toDate().time
        is Number -> raw.toLong()
        else -> System.currentTimeMillis()
    }
}
