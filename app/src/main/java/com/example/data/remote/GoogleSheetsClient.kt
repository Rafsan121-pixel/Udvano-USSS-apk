package com.example.data.remote

import com.example.data.model.AboutContent
import com.example.data.model.ApplicationLetter
import com.example.data.model.ChatMessage
import com.example.data.model.ComplaintSuggestion
import com.example.data.model.CustomLinkItem
import com.example.data.model.CustomOfficialPost
import com.example.data.model.LyricItem
import com.example.data.model.MediaContent
import com.example.data.model.NoticeItem
import com.example.data.model.OrgSettings
import com.example.data.model.UserAccount
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class SheetSyncPayload(
    val ok: Boolean = true,
    val users: List<UserAccount> = emptyList(),
    val contentMedia: List<MediaContent> = emptyList(),
    val lyrics: List<LyricItem> = emptyList(),
    val notices: List<NoticeItem> = emptyList(),
    val chats: List<ChatMessage> = emptyList(),
    val applications: List<ApplicationLetter> = emptyList(),
    val complaints: List<ComplaintSuggestion> = emptyList(),
    val orgSettings: OrgSettings? = null,
    val popups: List<com.example.data.model.PopupBanner> = emptyList(),
    val links: List<CustomLinkItem> = emptyList(),
    val officialPosts: List<CustomOfficialPost> = emptyList(),
    val aboutContent: AboutContent? = null
)

@JsonClass(generateAdapter = true)
data class AppsScriptMutationRequest(
    val action: String,
    val dataJson: String
)

class GoogleSheetsClient {
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val syncAdapter = moshi.adapter(SheetSyncPayload::class.java)
    private val mutationAdapter = moshi.adapter(AppsScriptMutationRequest::class.java)

    suspend fun syncAll(webAppUrl: String): Result<SheetSyncPayload> = withContext(Dispatchers.IO) {
        runCatching {
            val trimmed = webAppUrl.trim()
            require(trimmed.startsWith("https://")) { "Invalid Apps Script URL" }
            val separator = if (trimmed.contains("?")) "&" else "?"
            val request = Request.Builder()
                .url("${trimmed}${separator}action=syncAll")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("HTTP ${response.code}")
                }
                val body = response.body?.string().orEmpty()
                syncAdapter.fromJson(body) ?: error("Empty Google Sheets response")
            }
        }
    }

    suspend fun postAction(
        webAppUrl: String,
        action: String,
        payloadObject: Any
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val trimmed = webAppUrl.trim()
            if (!trimmed.startsWith("https://")) return@runCatching
            @Suppress("UNCHECKED_CAST")
            val jsonData = when (payloadObject) {
                is String -> payloadObject
                else -> moshi.adapter<Any>(payloadObject::class.java).toJson(payloadObject)
            }
            val envelope = mutationAdapter.toJson(
                AppsScriptMutationRequest(action = action, dataJson = jsonData)
            )
            val request = Request.Builder()
                .url(trimmed)
                .post(envelope.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("HTTP ${response.code}")
                }
            }
        }
    }
}
