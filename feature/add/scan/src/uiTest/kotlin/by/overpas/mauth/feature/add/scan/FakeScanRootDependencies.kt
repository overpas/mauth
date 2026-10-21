package by.overpas.mauth.feature.add.scan

import by.overpas.mauth.feature.add.scan.di.ScanRootDependencies

class FakeScanRootDependencies(override val scanNavigator: ScanNavigator = FakeScanNavigator()) :
    ScanRootDependencies
