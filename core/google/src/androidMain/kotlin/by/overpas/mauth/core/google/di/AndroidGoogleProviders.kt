package by.overpas.mauth.core.google.di

import by.overpas.mauth.core.google.signin.AndroidGoogleSession
import by.overpas.mauth.core.google.signin.AndroidGoogleSignIn
import by.overpas.mauth.core.google.signin.GoogleSession
import by.overpas.mauth.core.google.signin.GoogleSignIn
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@BindingContainer
@ContributesTo(AppScope::class)
object AndroidGoogleProviders {

    @Provides
    @SingleIn(AppScope::class)
    internal fun signIn(androidGoogleSignIn: AndroidGoogleSignIn): GoogleSignIn =
        androidGoogleSignIn

    @Provides
    @SingleIn(AppScope::class)
    internal fun session(androidGoogleSession: AndroidGoogleSession): GoogleSession =
        androidGoogleSession
}
