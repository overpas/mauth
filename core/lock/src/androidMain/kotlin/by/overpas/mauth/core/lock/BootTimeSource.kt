package by.overpas.mauth.core.lock

import android.os.SystemClock
import kotlin.time.AbstractLongTimeSource
import kotlin.time.DurationUnit

internal object BootTimeSource : AbstractLongTimeSource(DurationUnit.NANOSECONDS) {

    override fun read(): Long =
        SystemClock.elapsedRealtimeNanos()
}
