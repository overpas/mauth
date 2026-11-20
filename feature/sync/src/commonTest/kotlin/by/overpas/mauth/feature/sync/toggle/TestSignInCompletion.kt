package by.overpas.mauth.feature.sync.toggle

import by.overpas.mauth.core.sync.SyncRunner
import by.overpas.mauth.core.sync.SyncSwitch
import by.overpas.mauth.feature.sync.FakeSyncRunner

internal fun signInCompletion(
    syncSwitch: SyncSwitch,
    syncRunner: SyncRunner = FakeSyncRunner(),
    loader: SyncStateLoader = syncStateLoader(),
): SignInCompletion =
    SignInCompletion(
        syncSwitch = syncSwitch,
        syncRunner = syncRunner,
        loader = loader,
    )
