package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.camera.access.CameraAccessStoreFactory
import by.overpas.mauth.feature.accounts.add.AccountAddStoreFactory
import by.overpas.mauth.feature.accounts.image.AccountImageStoreFactory
import by.overpas.mauth.feature.accounts.list.AccountListStoreFactory
import by.overpas.mauth.feature.accounts.menu.AccountMenuStoreFactory
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStoreFactory
import dev.zacsweers.metro.Inject

@Inject
internal data class AccountsStoreFactories(
    val list: AccountListStoreFactory,
    val menu: AccountMenuStoreFactory,
    val notification: AccountNotificationStoreFactory,
    val add: AccountAddStoreFactory,
    val image: AccountImageStoreFactory,
    val cameraAccess: CameraAccessStoreFactory,
)
