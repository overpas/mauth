package by.overpas.mauth.core.work

import com.arkivanov.essenty.lifecycle.Lifecycle
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

internal fun Lifecycle.stops(): Flow<Unit> =
    callbackFlow {
        val callbacks = object : Lifecycle.Callbacks {
            override fun onStop() {
                trySend(Unit)
            }

            override fun onDestroy() {
                close()
            }
        }
        subscribe(callbacks)
        awaitClose { unsubscribe(callbacks) }
    }
