package by.overpas.mauth.core.google.di

import by.overpas.mauth.core.google.signin.oauth.BrowserAuthorizer
import by.overpas.mauth.core.google.signin.oauth.GoogleClientConfig
import by.overpas.mauth.core.google.signin.oauth.JvmBrowserAuthorizer
import by.overpas.mauth.core.google.signin.oauth.JvmRefreshTokenStore
import by.overpas.mauth.core.google.signin.oauth.OAuthClientCredentials
import by.overpas.mauth.core.google.signin.oauth.RefreshTokenStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object JvmGoogleProviders {

    @Provides
    internal fun clientCredentials(): OAuthClientCredentials =
        OAuthClientCredentials(
            id = GoogleClientConfig.DESKTOP_CLIENT_ID,
            secret = GoogleClientConfig.DESKTOP_CLIENT_SECRET.ifEmpty { null },
        )

    @Provides
    internal fun browser(jvmBrowserAuthorizer: JvmBrowserAuthorizer): BrowserAuthorizer =
        jvmBrowserAuthorizer

    @Provides
    internal fun tokens(jvmRefreshTokenStore: JvmRefreshTokenStore): RefreshTokenStore =
        jvmRefreshTokenStore
}
