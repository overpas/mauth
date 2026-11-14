package by.overpas.mauth.feature.accounts.ui

import by.overpas.mauth.core.camera.access.CameraAccessComponent
import by.overpas.mauth.feature.accounts.AccountsComponent
import by.overpas.mauth.feature.accounts.add.AccountsAddComponent
import by.overpas.mauth.feature.accounts.image.AccountsImageComponent

data class AccountsScreen(
    val component: AccountsComponent,
    val add: AccountsAddComponent,
    val image: AccountsImageComponent,
    val cameraAccess: CameraAccessComponent,
)
