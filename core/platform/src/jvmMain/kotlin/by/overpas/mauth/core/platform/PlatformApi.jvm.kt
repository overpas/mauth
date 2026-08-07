package by.overpas.mauth.core.platform

import by.overpas.mauth.core.platform.state.StateSaver
import java.util.Properties

actual interface PlatformApi {

    val properties: Properties

    val stateSaver: StateSaver
}
