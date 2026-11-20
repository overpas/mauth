package by.overpas.mauth.core.google.di

import by.overpas.mauth.core.arch.di.IoDispatcher
import by.overpas.mauth.core.google.DriveApi
import by.overpas.mauth.core.google.DriveUrls
import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.google.GoogleSignIn
import by.overpas.mauth.core.google.NetworkDriveApi
import by.overpas.mauth.core.google.SettingsGoogleAccountStore
import by.overpas.mauth.core.google.oauth.GoogleOAuthUrls
import by.overpas.mauth.core.network.NetworkClient
import by.overpas.mauth.core.serialization.JsonCodec
import com.russhwolf.settings.Settings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher

@BindingContainer
@ContributesTo(AppScope::class)
object GoogleProviders {

    @Provides
    @SingleIn(AppScope::class)
    internal fun accountStore(
        settings: Lazy<Settings>,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ): GoogleAccountStore =
        SettingsGoogleAccountStore(settings = settings, ioDispatcher = ioDispatcher)

    @Provides
    internal fun driveUrls(): DriveUrls =
        DriveUrls(
            files = "https://www.googleapis.com/drive/v3/files",
            upload = "https://www.googleapis.com/upload/drive/v3/files",
        )

    @Provides
    internal fun oAuthUrls(): GoogleOAuthUrls =
        GoogleOAuthUrls(
            authorize = "https://accounts.google.com/o/oauth2/v2/auth",
            token = "https://oauth2.googleapis.com/token",
            userInfo = "https://openidconnect.googleapis.com/v1/userinfo",
        )

    @Provides
    @SingleIn(AppScope::class)
    internal fun driveApi(
        network: NetworkClient,
        codec: JsonCodec,
        signIn: GoogleSignIn,
        urls: DriveUrls,
    ): DriveApi =
        NetworkDriveApi(network = network, codec = codec, signIn = signIn, urls = urls)
}
