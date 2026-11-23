package by.overpas.mauth.core.google

import android.accounts.Account
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.RevokeAccessRequest
import com.google.android.gms.common.Scopes
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

private const val GOOGLE_ACCOUNT_TYPE = "com.google"

private val scopes = listOf(Scope(Scopes.DRIVE_APPFOLDER), Scope(Scopes.EMAIL))

internal fun authorizationRequest(email: String?): AuthorizationRequest =
    AuthorizationRequest.builder()
        .setRequestedScopes(scopes)
        .apply { email?.let { setAccount(Account(it, GOOGLE_ACCOUNT_TYPE)) } }
        .build()

internal fun revokeAccessRequest(email: String): RevokeAccessRequest =
    RevokeAccessRequest.builder()
        .setAccount(Account(email, GOOGLE_ACCOUNT_TYPE))
        .setScopes(scopes)
        .build()

internal suspend fun <T> Task<T>.await(): Result<T> =
    suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { value -> continuation.resume(Result.success(value)) }
        addOnFailureListener { failure -> continuation.resume(Result.failure(failure)) }
    }

internal fun Result<AuthorizationResult>.accessToken(): Result<String> =
    fold(
        onSuccess = { authorization ->
            authorization.takeUnless { it.hasResolution() }?.accessToken
                ?.let { Result.success(it) }
                ?: Result.failure(GoogleException.NoAccess())
        },
        onFailure = { failure -> Result.failure(failure.toGoogleException()) },
    )

internal fun Throwable.toGoogleException(): GoogleException =
    if (this is ApiException && statusCode == CommonStatusCodes.NETWORK_ERROR) {
        GoogleException.NoConnection()
    } else {
        GoogleException.NoAccess()
    }
