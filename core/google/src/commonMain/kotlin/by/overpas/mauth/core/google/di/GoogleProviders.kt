package by.overpas.mauth.core.google.di

import by.overpas.mauth.core.google.DriveApi
import by.overpas.mauth.core.google.DriveUrls
import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.google.GoogleUserInfoApi
import by.overpas.mauth.core.google.GoogleUserInfoUrls
import by.overpas.mauth.core.google.NetworkDriveApi
import by.overpas.mauth.core.google.NetworkGoogleUserInfoApi
import by.overpas.mauth.core.google.SettingsGoogleAccountStore
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object GoogleProviders {

    @Provides
    internal fun accountStore(
        settingsGoogleAccountStore: SettingsGoogleAccountStore,
    ): GoogleAccountStore =
        settingsGoogleAccountStore

    @Provides
    internal fun driveUrls(): DriveUrls =
        DriveUrls(
            files = "https://www.googleapis.com/drive/v3/files",
            upload = "https://www.googleapis.com/upload/drive/v3/files",
        )

    @Provides
    internal fun userInfoUrls(): GoogleUserInfoUrls =
        GoogleUserInfoUrls(userInfo = "https://openidconnect.googleapis.com/v1/userinfo")

    @Provides
    internal fun driveApi(networkDriveApi: NetworkDriveApi): DriveApi =
        networkDriveApi

    @Provides
    internal fun userInfoApi(
        networkGoogleUserInfoApi: NetworkGoogleUserInfoApi,
    ): GoogleUserInfoApi =
        networkGoogleUserInfoApi
}
