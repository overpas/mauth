package by.overpas.mauth.core.lock

import platform.posix.CLOCK_MONOTONIC_RAW
import platform.posix.clock_gettime_nsec_np
import kotlin.time.AbstractLongTimeSource
import kotlin.time.DurationUnit

internal object BootTimeSource : AbstractLongTimeSource(DurationUnit.NANOSECONDS) {

    override fun read(): Long =
        clock_gettime_nsec_np(CLOCK_MONOTONIC_RAW.toUInt()).toLong()
}
