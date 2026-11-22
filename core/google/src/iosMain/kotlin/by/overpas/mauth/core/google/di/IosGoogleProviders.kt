package by.overpas.mauth.core.google.di

import by.overpas.mauth.core.google.GoogleClientConfig
import by.overpas.mauth.core.google.IosBrowserAuthorizer
import by.overpas.mauth.core.google.IosRefreshTokenStore
import by.overpas.mauth.core.google.oauth.BrowserAuthorizer
import by.overpas.mauth.core.google.oauth.OAuthClient
import by.overpas.mauth.core.google.oauth.RefreshTokenStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object IosGoogleProviders {

    @Provides
    internal fun client(): OAuthClient =
        OAuthClient(id = GoogleClientConfig.IOS_CLIENT_ID, secret = null)

    @Provides
    internal fun browser(iosBrowserAuthorizer: IosBrowserAuthorizer): BrowserAuthorizer =
        iosBrowserAuthorizer

    @Provides
    internal fun tokens(iosRefreshTokenStore: IosRefreshTokenStore): RefreshTokenStore =
        iosRefreshTokenStore
}
