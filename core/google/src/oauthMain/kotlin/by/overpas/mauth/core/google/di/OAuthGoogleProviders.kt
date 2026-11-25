package by.overpas.mauth.core.google.di

import by.overpas.mauth.core.google.signin.GoogleSession
import by.overpas.mauth.core.google.signin.GoogleSignIn
import by.overpas.mauth.core.google.signin.oauth.DefaultOAuthSession
import by.overpas.mauth.core.google.signin.oauth.GoogleOAuthConfig
import by.overpas.mauth.core.google.signin.oauth.GoogleOAuthSignIn
import by.overpas.mauth.core.google.signin.oauth.OAuthSession
import by.overpas.mauth.core.google.signin.oauth.RefreshTokenStore
import by.overpas.mauth.core.google.signin.oauth.SecureRefreshTokenStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object OAuthGoogleProviders {

    @Provides
    internal fun oAuthConfig(): GoogleOAuthConfig =
        GoogleOAuthConfig(
            authorizeUrl = "https://accounts.google.com/o/oauth2/v2/auth",
            tokenUrl = "https://oauth2.googleapis.com/token",
            driveScope = "https://www.googleapis.com/auth/drive.appdata",
            accountScopes = "openid email",
        )

    @Provides
    internal fun signIn(googleOAuthSignIn: GoogleOAuthSignIn): GoogleSignIn =
        googleOAuthSignIn

    @Provides
    internal fun oAuthSession(defaultOAuthSession: DefaultOAuthSession): OAuthSession =
        defaultOAuthSession

    @Provides
    internal fun session(oAuthSession: OAuthSession): GoogleSession =
        oAuthSession

    @Provides
    internal fun refreshTokenStore(
        secureRefreshTokenStore: SecureRefreshTokenStore,
    ): RefreshTokenStore =
        secureRefreshTokenStore
}
