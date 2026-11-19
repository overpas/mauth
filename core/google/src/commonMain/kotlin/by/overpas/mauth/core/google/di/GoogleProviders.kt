package by.overpas.mauth.core.google.di

import by.overpas.mauth.core.google.DriveClient
import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.google.GoogleSignIn
import by.overpas.mauth.core.google.NetworkDriveClient
import by.overpas.mauth.core.google.SettingsGoogleAccountStore
import by.overpas.mauth.core.network.NetworkClient
import by.overpas.mauth.core.serialization.JsonCodec
import com.russhwolf.settings.Settings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@BindingContainer
@ContributesTo(AppScope::class)
object GoogleProviders {

    @Provides
    @SingleIn(AppScope::class)
    internal fun accountStore(settings: Settings): GoogleAccountStore =
        SettingsGoogleAccountStore(settings)

    @Provides
    @SingleIn(AppScope::class)
    internal fun driveClient(
        network: NetworkClient,
        codec: JsonCodec,
        signIn: GoogleSignIn,
    ): DriveClient =
        NetworkDriveClient(network = network, codec = codec, signIn = signIn)
}
