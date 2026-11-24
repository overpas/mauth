package by.overpas.mauth.core.storage

fun interface SecureStorageFactory {

    fun create(serviceName: String): SecureStorage
}
