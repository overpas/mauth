package by.overpass.mauth.core.arch

import com.arkivanov.decompose.ComponentContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

context(componentContext: ComponentContext)
fun <T> Flow<T>.stateInComponent(
    initial: T,
    sharingStarted: SharingStarted = SharingStarted.WhileSubscribed(5000L),
): StateFlow<T> =
    stateIn(componentContext.instanceScope, sharingStarted, initial)
