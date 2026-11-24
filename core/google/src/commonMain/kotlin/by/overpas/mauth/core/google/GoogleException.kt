package by.overpas.mauth.core.google

sealed class GoogleException(message: String) : Exception(message) {

    class NoConnection : GoogleException("No connection")

    class NoAccess : GoogleException("No access")

    class StorageFull : GoogleException("Storage full")

    class NotFound : GoogleException("Not found")

    class Unknown : GoogleException("Unknown")
}
