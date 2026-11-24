package by.overpas.mauth.core.storage

import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.concurrent.atomics.updateAndFetch

@OptIn(ExperimentalAtomicApi::class)
internal class CachingSecureStorageFactory(
    private val secureStorageFactory: SecureStorageFactory,
) : SecureStorageFactory {

    private val storages = AtomicReference(emptyMap<String, SecureStorage>())

    override fun create(serviceName: String): SecureStorage =
        storages
            .updateAndFetch { created ->
                if (serviceName in created) {
                    created
                } else {
                    created + (serviceName to secureStorageFactory.create(serviceName))
                }
            }
            .getValue(serviceName)
}
