package by.overpas.mauth.core.google.di

import by.overpas.mauth.core.google.GoogleClientConfig
import by.overpas.mauth.core.google.JvmBrowserAuthorizer
import by.overpas.mauth.core.google.JvmRefreshTokenStore
import by.overpas.mauth.core.google.oauth.BrowserAuthorizer
import by.overpas.mauth.core.google.oauth.OAuthClient
import by.overpas.mauth.core.google.oauth.RefreshTokenStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object JvmGoogleProviders {

    @Provides
    internal fun client(): OAuthClient =
        OAuthClient(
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
