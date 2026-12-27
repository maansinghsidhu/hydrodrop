package com.northfield.hydrodrop.data.cloud

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.hydrodrop.BuildConfig
import com.northfield.hydrodrop.data.local.HydraulicJobEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncState(
    val isFirebaseConfigured: Boolean = false,
    val signedInEmail: String? = null,
    val isBusy: Boolean = false,
    val lastSyncCount: Int = 0,
    val statusMessage: String? = null,
)

class HydroCloudSyncRepository(private val context: Context) {

    private val _state = MutableStateFlow(CloudSyncState())
    val state: StateFlow<CloudSyncState> = _state.asStateFlow()

    init {
        refreshAuthState()
    }

    fun refreshAuthState() {
        val configured = FirebaseApp.getApps(context).isNotEmpty()
        if (!configured) {
            _state.update { it.copy(isFirebaseConfigured = false, signedInEmail = null) }
            return
        }
        val auth = runCatching { tenantAuth() }.getOrNull()
        _state.update {
            it.copy(
                isFirebaseConfigured = auth != null,
                signedInEmail = auth?.currentUser?.email ?: auth?.currentUser?.uid,
            )
        }
    }

    suspend fun signInWithGoogle(activityContext: Context): Result<String> = withContext(Dispatchers.IO) {
        if (FirebaseApp.getApps(context).isEmpty()) {
            return@withContext Result.failure(IllegalStateException("Firebase not provisioned in this build"))
        }
        val clientIdRes = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        val webClientId = if (clientIdRes != 0) context.getString(clientIdRes) else ""
        if (webClientId.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("Google OAuth web client ID not yet configured on Firebase"),
            )
        }
        _state.update { it.copy(isBusy = true, statusMessage = null) }
        return@withContext runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activityContext)
            val result = credentialManager.getCredential(activityContext, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleToken = GoogleIdTokenCredential.createFrom(credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleToken.idToken, null)
                val authResult = tenantAuth().signInWithCredential(firebaseCred).await()
                val label = authResult.user?.email ?: authResult.user?.uid ?: "Signed In"
                _state.update { it.copy(isBusy = false, signedInEmail = label) }
                label
            } else {
                throw IllegalStateException("Unsupported credential response")
            }
        }.onFailure { err ->
            _state.update { it.copy(isBusy = false, statusMessage = err.message) }
        }
    }

    suspend fun syncJobs(jobs: List<HydraulicJobEntity>): Result<Int> = withContext(Dispatchers.IO) {
        if (FirebaseApp.getApps(context).isEmpty()) {
            return@withContext Result.failure(IllegalStateException("Firebase not configured"))
        }
        val auth = tenantAuth()
        val uid = auth.currentUser?.uid
            ?: return@withContext Result.failure(IllegalStateException("Sign in required for cloud sync"))

        _state.update { it.copy(isBusy = true, statusMessage = null) }
        return@withContext runCatching {
            val db = namedFirestore()
            val collection = db.collection("users")
                .document(uid)
                .collection("records")
                .document("plumbing_jobs")
                .collection("items")

            for (job in jobs) {
                val payload = mapOf(
                    "id" to job.id,
                    "name" to job.name,
                    "payloadJson" to job.payloadJson,
                    "totalWsfu" to job.totalWsfu,
                    "totalDfu" to job.totalDfu,
                    "recommendedSizeLabel" to job.recommendedSizeLabel,
                    "updatedAtEpochMs" to job.updatedAtEpochMs,
                )
                collection.document(job.id).set(payload, SetOptions.merge()).await()
            }
            _state.update { it.copy(isBusy = false, lastSyncCount = jobs.size) }
            jobs.size
        }.onFailure { err ->
            _state.update { it.copy(isBusy = false, statusMessage = err.message) }
        }
    }

    fun signOut() {
        if (FirebaseApp.getApps(context).isNotEmpty()) {
            runCatching { tenantAuth().signOut() }
        }
        _state.update { it.copy(signedInEmail = null, lastSyncCount = 0) }
    }

    private fun tenantAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }

    private fun namedFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance(
            FirebaseApp.getInstance(),
            BuildConfig.FIRESTORE_DATABASE_ID,
        )
    }
}
