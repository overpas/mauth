package by.overpas.mauth.smoke

import by.overpas.mauth.feature.add.manual.ui.AddManualTags

object AddManualPage {

    fun assertAddManualRootContainerIsDisplayed() {
        SmokeDevice.assertDisplayed(AddManualTags.ROOT_CONTAINER)
    }

    fun typeName(name: String) {
        SmokeDevice.typeText(AddManualTags.NAME_FIELD, name)
    }

    fun typeIssuer(issuer: String) {
        SmokeDevice.typeText(AddManualTags.ISSUER_FIELD, issuer)
    }

    fun typeSecret(secret: String) {
        SmokeDevice.typeText(AddManualTags.SECRET_FIELD, secret)
    }

    fun clickSave() {
        SmokeDevice.click(AddManualTags.SAVE_BUTTON)
    }
}
