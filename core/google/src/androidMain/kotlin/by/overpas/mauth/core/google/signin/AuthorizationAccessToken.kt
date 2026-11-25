package by.overpas.mauth.core.google.signin

import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.google.error.mapPlayServicesFailure
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.common.Scopes

internal fun Result<AuthorizationResult>.accessToken(): Result<AccessToken> =
    fold(
        onSuccess = { authorization ->
            authorization
                .takeIf { Scopes.DRIVE_APPFOLDER in it.grantedScopes && !it.hasResolution() }
                ?.accessToken
                ?.let { Result.success(AccessToken(it)) }
                ?: Result.failure(GoogleException.NoAccess())
        },
        onFailure = { failure -> Result.failure(failure.mapPlayServicesFailure()) },
    )
