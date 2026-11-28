package by.overpas.mauth.feature.add.scan.scan

import com.arkivanov.mvikotlin.core.store.Store

internal fun interface ScanStoreFactory {

    fun create(): Store<ScanStore.Intent, ScanStore.State, ScanStore.Label>
}
