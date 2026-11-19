package by.overpas.mauth.core.work

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.withIndex

internal fun Flow<Boolean>.toWorkStates(runsAtStart: Boolean): Flow<WorkState> =
    distinctUntilChanged()
        .withIndex()
        .map { (index, isOn) ->
            WorkState(
                isOn = isOn,
                isDue = isOn && (index > 0 || runsAtStart),
            )
        }
