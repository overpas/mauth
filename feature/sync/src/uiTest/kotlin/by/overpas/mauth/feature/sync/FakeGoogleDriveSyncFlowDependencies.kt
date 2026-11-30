package by.overpas.mauth.feature.sync

import by.overpas.mauth.feature.sync.di.GoogleDriveSyncFlowDependencies

class FakeGoogleDriveSyncFlowDependencies(
    override val googleDriveSyncNavigator: GoogleDriveSyncNavigator =
        FakeGoogleDriveSyncNavigator(),
) : GoogleDriveSyncFlowDependencies
