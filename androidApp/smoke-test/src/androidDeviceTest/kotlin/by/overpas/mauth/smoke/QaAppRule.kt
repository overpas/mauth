package by.overpas.mauth.smoke

import by.overpas.mauth.core.ui.test.lock.DevicePin
import org.junit.rules.ExternalResource

class QaAppRule(private val devicePin: String? = null) : ExternalResource() {

    override fun before() {
        QaApp.clearData()
        devicePin?.let(DevicePin::set)
    }

    override fun after() {
        try {
            QaApp.forceStop()
            QaApp.clearData()
        } finally {
            devicePin?.let(DevicePin::clear)
        }
    }
}
