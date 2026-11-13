package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.feature.add.manual.di.AddManualRootDependencies

class FakeAddManualRootDependencies(
    override val addManualNavigator: AddManualNavigator = FakeAddManualNavigator(),
) : AddManualRootDependencies
