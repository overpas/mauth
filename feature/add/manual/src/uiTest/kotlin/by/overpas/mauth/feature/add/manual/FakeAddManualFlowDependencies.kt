package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.feature.add.manual.di.AddManualFlowDependencies

class FakeAddManualFlowDependencies(
    override val addManualNavigator: AddManualNavigator = FakeAddManualNavigator(),
) : AddManualFlowDependencies
