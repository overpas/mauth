import com.android.build.api.dsl.ApkSigningConfig
import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.InvalidUserDataException
import org.gradle.api.Project
import java.util.Properties

internal fun Project.createSigningConfig(
    android: ApplicationExtension,
    name: String,
    properties: Properties,
): ApkSigningConfig? {
    val values = listOf("storeFile", "storePassword", "keyAlias", "keyPassword")
        .associateWith { properties.getProperty("$name.$it").orEmpty() }
    val missing = values.filterValues(String::isBlank).keys.map { "$name.$it" }
    return when (missing.size) {
        0 -> android.signingConfigs.create(name) {
            storeFile = file(values.getValue("storeFile"))
            storePassword = values.getValue("storePassword")
            keyAlias = values.getValue("keyAlias")
            keyPassword = values.getValue("keyPassword")
        }
        values.size -> null
        else -> throw InvalidUserDataException(
            "The $name signing configuration in local.properties is incomplete. " +
                "Set ${missing.joinToString()}, or remove each $name signing property.",
        )
    }
}
