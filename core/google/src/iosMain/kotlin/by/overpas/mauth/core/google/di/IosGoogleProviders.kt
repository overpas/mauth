package by.overpas.mauth.core.google.di

import by.overpas.mauth.core.google.signin.oauth.BrowserAuthorizer
import by.overpas.mauth.core.google.signin.oauth.GoogleClientConfig
import by.overpas.mauth.core.google.signin.oauth.IosBrowserAuthorizer
import by.overpas.mauth.core.google.signin.oauth.IosRefreshTokenStore
import by.overpas.mauth.core.google.signin.oauth.OAuthClientCredentials
import by.overpas.mauth.core.google.signin.oauth.RefreshTokenStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object IosGoogleProviders {

    @Provides
    internal fun clientCredentials(): OAuthClientCredentials =
        OAuthClientCredentials(id = GoogleClientConfig.IOS_CLIENT_ID, secret = null)

    @Provides
    internal fun browser(iosBrowserAuthorizer: IosBrowserAuthorizer): BrowserAuthorizer =
        iosBrowserAuthorizer

    @Provides
    internal fun tokens(iosRefreshTokenStore: IosRefreshTokenStore): RefreshTokenStore =
        iosRefreshTokenStore
}
