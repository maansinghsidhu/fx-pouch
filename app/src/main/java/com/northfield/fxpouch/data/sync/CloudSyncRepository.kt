package com.northfield.fxpouch.data.sync

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.fxpouch.BuildConfig
import com.northfield.fxpouch.data.local.PreferencesStore
import com.northfield.fxpouch.domain.model.CurrencyEnvelope
import com.northfield.fxpouch.domain.model.FxExpense
import com.northfield.fxpouch.domain.model.Trip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAccountState(
    val isFirebaseConfigured: Boolean = false,
    val signedInUid: String? = null,
    val displayEmail: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncedEpochMs: Long = 0L,
    val statusMessage: String? = null,
)

class CloudSyncRepository(
    context: Context,
    private val preferencesStore: PreferencesStore,
) {
    private val appContext = context.applicationContext

    private val _accountState = MutableStateFlow(
        CloudAccountState(isFirebaseConfigured = isFirebaseInitialized()),
    )
    val accountState: StateFlow<CloudAccountState> = _accountState.asStateFlow()

    fun isFirebaseInitialized(): Boolean = runCatching {
        FirebaseApp.getApps(appContext).isNotEmpty()
    }.getOrDefault(false)

    private fun tenantAuthOrNull(): FirebaseAuth? {
        if (!isFirebaseInitialized()) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
    }

    private fun namedFirestoreOrNull(): FirebaseFirestore? {
        if (!isFirebaseInitialized()) return null
        return runCatching {
            FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
        }.getOrNull()
    }

    suspend fun refreshSession() {
        val lastSync = preferencesStore.getSnapshot().lastSyncEpochMs
        val auth = tenantAuthOrNull()
        val user = auth?.currentUser
        _accountState.update {
            it.copy(
                isFirebaseConfigured = isFirebaseInitialized(),
                signedInUid = user?.uid,
                displayEmail = user?.email ?: user?.displayName,
                lastSyncedEpochMs = lastSync,
            )
        }
    }

    suspend fun signInWithGoogle(activity: Activity): Result<String> = withContext(Dispatchers.IO) {
        val auth = tenantAuthOrNull()
        if (auth == null) {
            val msg = "Firebase sync unavailable in offline preview build."
            _accountState.update { it.copy(statusMessage = msg) }
            return@withContext Result.failure(IllegalStateException(msg))
        }

        val webClientIdRes = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName,
        )
        val serverClientId = if (webClientIdRes != 0) appContext.getString(webClientIdRes) else ""
        if (serverClientId.isBlank()) {
            val msg = "Google OAuth web client ID not yet configured in Firebase project."
            _accountState.update { it.copy(statusMessage = msg) }
            return@withContext Result.failure(IllegalStateException(msg))
        }

        runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(appContext)
            val result = credentialManager.getCredential(activity, request)
            val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val authResult = auth.signInWithCredential(firebaseCred).await()
            val user = authResult.user ?: error("Sign-in did not return a Firebase user.")
            _accountState.update {
                it.copy(
                    signedInUid = user.uid,
                    displayEmail = user.email ?: user.displayName,
                    statusMessage = "Signed in for encrypted Pro cloud backup.",
                )
            }
            user.uid
        }.onFailure { err ->
            _accountState.update { it.copy(statusMessage = err.message ?: "Google Sign-In failed.") }
        }
    }

    fun signOut() {
        tenantAuthOrNull()?.signOut()
        _accountState.update {
            it.copy(
                signedInUid = null,
                displayEmail = null,
                statusMessage = "Signed out. Local offline ledger remains intact.",
            )
        }
    }

    suspend fun syncLedgerSnapshot(
        trips: List<Trip>,
        envelopes: List<CurrencyEnvelope>,
        expenses: List<FxExpense>,
    ): Result<Long> = withContext(Dispatchers.IO) {
        val auth = tenantAuthOrNull()
        val db = namedFirestoreOrNull()
        val uid = auth?.currentUser?.uid
        if (auth == null || db == null || uid.isNullOrBlank()) {
            val msg = "Sign in to sync to Firebase (${BuildConfig.FIRESTORE_DATABASE_ID})."
            _accountState.update { it.copy(statusMessage = msg) }
            return@withContext Result.failure(IllegalStateException(msg))
        }

        _accountState.update { it.copy(isSyncing = true, statusMessage = null) }
        val result = runCatching {
            val userRoot = db.collection("users").document(uid)
            val recordsRoot = userRoot.collection("records")
            val batch = db.batch()

            for (trip in trips) {
                val doc = recordsRoot.document("trips").collection("items").document(trip.id)
                batch.set(
                    doc,
                    mapOf(
                        "id" to trip.id,
                        "name" to trip.name,
                        "homeCurrency" to trip.homeCurrency,
                        "timezoneId" to trip.timezoneId,
                        "startEpochDay" to trip.startEpochDay,
                        "endEpochDay" to trip.endEpochDay,
                        "createdAtEpochMs" to trip.createdAtEpochMs,
                        "archived" to trip.archived,
                    ),
                )
            }
            for (env in envelopes) {
                val doc = recordsRoot.document("currency_envelopes").collection("items").document(env.id)
                batch.set(
                    doc,
                    mapOf(
                        "id" to env.id,
                        "tripId" to env.tripId,
                        "label" to env.label,
                        "currencyCode" to env.currencyCode,
                        "kind" to env.kind.name,
                        "initialLocalAmount" to env.initialLocalAmount,
                        "remainingLocalAmount" to env.remainingLocalAmount,
                        "midMarketLocalPerHome" to env.midMarketLocalPerHome,
                        "customRateOverride" to env.customRateOverride,
                        "atmFlatFeeHome" to env.atmFlatFeeHome,
                        "atmPercentFee" to env.atmPercentFee,
                        "updatedAtEpochMs" to env.updatedAtEpochMs,
                    ),
                )
            }
            for (expense in expenses) {
                val doc = recordsRoot.document("trip_expenses").collection("items").document(expense.id)
                batch.set(
                    doc,
                    mapOf(
                        "id" to expense.id,
                        "tripId" to expense.tripId,
                        "envelopeId" to expense.envelopeId,
                        "merchant" to expense.merchant,
                        "category" to expense.category.name,
                        "localAmount" to expense.localAmount,
                        "currencyCode" to expense.currencyCode,
                        "homeEquivalentAmount" to expense.homeEquivalentAmount,
                        "appliedLocalPerHome" to expense.appliedLocalPerHome,
                        "feeAmortizedHome" to expense.feeAmortizedHome,
                        "note" to expense.note,
                        "timestampEpochMs" to expense.timestampEpochMs,
                        "isDccWarned" to expense.isDccWarned,
                    ),
                )
            }

            val nowMs = System.currentTimeMillis()
            val backupMeta = userRoot.collection("backups").document("latest")
            batch.set(
                backupMeta,
                mapOf(
                    "updatedAtEpochMs" to nowMs,
                    "tripCount" to trips.size,
                    "envelopeCount" to envelopes.size,
                    "expenseCount" to expenses.size,
                ),
            )
            batch.commit().await()
            preferencesStore.setLastSyncEpochMs(nowMs)
            nowMs
        }

        _accountState.update { state ->
            result.fold(
                onSuccess = { syncedAt ->
                    state.copy(
                        isSyncing = false,
                        lastSyncedEpochMs = syncedAt,
                        statusMessage = "Synced ${trips.size} trips and ${expenses.size} entries.",
                    )
                },
                onFailure = { err ->
                    state.copy(
                        isSyncing = false,
                        statusMessage = err.message ?: "Cloud sync failed.",
                    )
                },
            )
        }
        result
    }
}
