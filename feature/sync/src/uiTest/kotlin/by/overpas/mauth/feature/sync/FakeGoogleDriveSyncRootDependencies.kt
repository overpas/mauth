package by.overpas.mauth.feature.sync

import by.overpas.mauth.feature.sync.di.GoogleDriveSyncRootDependencies

class FakeGoogleDriveSyncRootDependencies(
    override val googleDriveSyncNavigator: GoogleDriveSyncNavigator =
        FakeGoogleDriveSyncNavigator(),
) : GoogleDriveSyncRootDependencies
