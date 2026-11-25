package by.overpas.mauth.core.platform

import by.overpas.mauth.core.platform.state.StateSaver
import com.russhwolf.settings.Settings
import java.util.Properties

actual interface PlatformApi {

    val properties: Properties

    val stateSaver: StateSaver

    val settings: Settings
}
