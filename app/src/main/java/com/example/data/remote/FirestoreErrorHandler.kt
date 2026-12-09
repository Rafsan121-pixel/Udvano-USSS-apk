package com.example.data.remote

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write")
}

data class FirestoreErrorInfo(
    val error: String,
    val operationType: String,
    val path: String?,
    val authInfo: AuthInfo
) {
    data class AuthInfo(
        val userId: String?,
        val email: String?,
        val emailVerified: Boolean?,
        val isAnonymous: Boolean?,
        val tenantId: String?,
        val providerInfo: List<ProviderInfo>
    )

    data class ProviderInfo(
        val providerId: String,
        val displayName: String?,
        val email: String?,
        val photoUrl: String?
    )
}

fun handleFirestoreError(
    error: Exception,
    operationType: OperationType,
    path: String?,
    auth: FirebaseAuth
): Nothing {
    val currentUser = auth.currentUser
    val providers = currentUser?.providerData?.map { p ->
        FirestoreErrorInfo.ProviderInfo(
            providerId = p.providerId,
            displayName = p.displayName,
            email = p.email,
            photoUrl = p.photoUrl?.toString()
        )
    } ?: emptyList()

    val authJson = JSONObject().apply {
        put("userId", currentUser?.uid ?: JSONObject.NULL)
        put("email", currentUser?.email ?: JSONObject.NULL)
        put("emailVerified", currentUser?.isEmailVerified ?: JSONObject.NULL)
        put("isAnonymous", currentUser?.isAnonymous ?: JSONObject.NULL)
        put("tenantId", currentUser?.tenantId ?: JSONObject.NULL)
        put(
            "providerInfo",
            JSONArray().apply {
                providers.forEach { p ->
                    put(
                        JSONObject().apply {
                            put("providerId", p.providerId)
                            put("displayName", p.displayName ?: JSONObject.NULL)
                            put("email", p.email ?: JSONObject.NULL)
                            put("photoUrl", p.photoUrl ?: JSONObject.NULL)
                        }
                    )
                }
            }
        )
    }

    val payloadJson = JSONObject().apply {
        put("error", error.message ?: "Unknown Firestore error")
        put("operationType", operationType.value)
        put("path", path ?: JSONObject.NULL)
        put("authInfo", authJson)
    }

    Log.e("FirestoreError", "Firestore Error: $payloadJson")
    throw RuntimeException("Firestore Error: $payloadJson", error)
}
