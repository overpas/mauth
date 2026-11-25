package by.overpas.mauth.core.google.signin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.error.GoogleException
import com.google.android.gms.auth.api.identity.Identity
import kotlinx.coroutines.launch

@Composable
actual fun rememberGoogleConsentLauncher(
    onResult: (Result<AccessToken>) -> Unit,
): (GoogleAccount?) -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentOnResult by rememberUpdatedState(onResult)
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
    ) { activityResult ->
        currentOnResult(
            activityResult.data
                ?.let { data ->
                    Identity.getAuthorizationClient(context)
                        .runCatching { getAuthorizationResultFromIntent(data) }
                        .accessToken()
                }
                ?: Result.failure(GoogleException.NoAccess()),
        )
    }
    return { loginHint ->
        scope.launch {
            val authorization = Identity.getAuthorizationClient(context)
                .authorize(authorizationRequest(loginHint))
                .await()
            val pendingIntent = authorization.getOrNull()
                ?.takeIf { it.hasResolution() }
                ?.pendingIntent
            if (pendingIntent == null) {
                currentOnResult(authorization.accessToken())
            } else {
                launcher.launch(IntentSenderRequest.Builder(pendingIntent.intentSender).build())
            }
        }
    }
}
