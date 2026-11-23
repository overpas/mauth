package by.overpas.mauth.core.google.di

import by.overpas.mauth.core.google.GoogleSignIn
import by.overpas.mauth.core.google.oauth.GoogleOAuthSignIn
import by.overpas.mauth.core.google.oauth.GoogleOAuthUrls
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object OAuthGoogleProviders {

    @Provides
    internal fun oAuthUrls(): GoogleOAuthUrls =
        GoogleOAuthUrls(
            authorize = "https://accounts.google.com/o/oauth2/v2/auth",
            token = "https://oauth2.googleapis.com/token",
            scopes = "https://www.googleapis.com/auth/drive.appdata openid email",
        )

    @Provides
    internal fun signIn(googleOAuthSignIn: GoogleOAuthSignIn): GoogleSignIn =
        googleOAuthSignIn
}
