package by.overpas.mauth.core.google.di

import by.overpas.mauth.core.google.GoogleSignIn
import by.overpas.mauth.core.google.OAuthGoogleSignInFactory
import by.overpas.mauth.core.google.oauth.GoogleOAuthUrls
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@BindingContainer
@ContributesTo(AppScope::class)
object OAuthGoogleProviders {

    @Provides
    internal fun oAuthUrls(): GoogleOAuthUrls =
        GoogleOAuthUrls(
            authorize = "https://accounts.google.com/o/oauth2/v2/auth",
            token = "https://oauth2.googleapis.com/token",
        )

    @Provides
    @SingleIn(AppScope::class)
    internal fun signIn(factory: OAuthGoogleSignInFactory): GoogleSignIn =
        factory.create()
}
