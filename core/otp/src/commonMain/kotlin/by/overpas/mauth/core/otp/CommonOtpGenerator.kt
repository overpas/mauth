package by.overpas.mauth.core.otp

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.reflect.KClass

interface CommonOtpGenerator {

    fun generate(config: OtpConfig): String
}

@Inject
@SingleIn(AppScope::class)
internal class DispatchingCommonOtpGenerator(
    private val generators: Map<KClass<*>, OtpGenerator<OtpConfig>>,
) : CommonOtpGenerator {

    override fun generate(config: OtpConfig): String {
        val generator = generators[config::class]
            ?: error("No OTP generator registered for $config")
        return generator.generate(config)
    }
}
