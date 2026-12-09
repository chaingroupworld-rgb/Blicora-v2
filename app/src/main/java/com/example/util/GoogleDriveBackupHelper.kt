package com.example.util

import android.app.Activity
import android.content.Intent
import androidx.activity.result.IntentSenderRequest
import com.example.data.model.StudyNote
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GoogleDriveBackupHelper {

    private const val DRIVE_FILE_SCOPE = "https://www.googleapis.com/auth/drive.file"

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(35, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    fun requestDriveAuthorization(
        activity: Activity,
        onNeedResolution: (IntentSenderRequest) -> Unit,
        onTokenReady: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        try {
            val request = AuthorizationRequest.builder()
                .setRequestedScopes(listOf(Scope(DRIVE_FILE_SCOPE)))
                .build()

            Identity.getAuthorizationClient(activity)
                .authorize(request)
                .addOnSuccessListener { result ->
                    if (result.hasResolution()) {
                        val pendingIntent = result.pendingIntent
                        if (pendingIntent != null) {
                            onNeedResolution(
                                IntentSenderRequest.Builder(pendingIntent.intentSender).build()
                            )
                        } else {
                            onError("Google Drive অনুমোদন স্ক্রিন খোলা যায়নি")
                        }
                    } else {
                        val token = result.accessToken
                        if (!token.isNullOrBlank()) {
                            onTokenReady(token)
                        } else {
                            onError("Google Drive অ্যাক্সেস টোকেন পাওয়া যায়নি")
                        }
                    }
                }
                .addOnFailureListener { e ->
                    onError(
                        "Google Drive সংযোগ করা যায়নি: " +
                            (e.localizedMessage ?: "ডিভাইসে Google অ্যাকাউন্ট লগইন আছে কি না দেখুন")
                    )
                }
        } catch (e: Exception) {
            onError("Google Drive চালু করা যায়নি: ${e.localizedMessage ?: "অজানা ত্রুটি"}")
        }
    }

    fun extractTokenFromResolutionResult(
        activity: Activity,
        data: Intent?,
        onTokenReady: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (data == null) {
            onError("Google Drive অনুমোদন বাতিল করা হয়েছে")
            return
        }
        try {
            val result = Identity.getAuthorizationClient(activity)
                .getAuthorizationResultFromIntent(data)
            val token = result.accessToken
            if (!token.isNullOrBlank()) {
                onTokenReady(token)
            } else {
                onError("Google Drive অ্যাক্সেস টোকেন পাওয়া যায়নি")
            }
        } catch (e: ApiException) {
            onError("Google Drive অনুমোদন ব্যর্থ হয়েছে (${e.statusCode})")
        } catch (e: Exception) {
            onError("Google Drive অনুমোদন ত্রুটি: ${e.localizedMessage ?: "অজানা সমস্যা"}")
        }
    }

    suspend fun uploadNotesBackupToDrive(
        accessToken: String,
        notes: List<StudyNote>
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val jsonPayload = NoteVaultManager.serializeNotesJson(notes)
            val metadataJson = JSONObject().apply {
                put("name", "blicora_notes_backup.json")
                put("mimeType", "application/json")
            }.toString()

            val multipartBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addPart(
                    metadataJson.toRequestBody("application/json; charset=utf-8".toMediaType())
                )
                .addPart(
                    jsonPayload.toRequestBody("application/json; charset=utf-8".toMediaType())
                )
                .build()

            val request = Request.Builder()
                .url("https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart")
                .addHeader("Authorization", "Bearer $accessToken")
                .post(multipartBody)
                .build()

            httpClient.newCall(request).execute().use { response ->
                val bodyText = response.body?.string().orEmpty()
                if (response.isSuccessful) {
                    val fileId = try {
                        JSONObject(bodyText).optString("id", "")
                    } catch (_: Exception) {
                        ""
                    }
                    Result.success(
                        if (fileId.isNotBlank()) {
                            "Google Drive-এ ${notes.size}টি নোট সফলভাবে ব্যাকআপ হয়েছে (ID: ${fileId.take(8)}...)"
                        } else {
                            "Google Drive-এ ${notes.size}টি নোট সফলভাবে ব্যাকআপ হয়েছে!"
                        }
                    )
                } else {
                    Result.failure(
                        IllegalStateException("Google Drive আপলোড ব্যর্থ হয়েছে (HTTP ${response.code})")
                    )
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
