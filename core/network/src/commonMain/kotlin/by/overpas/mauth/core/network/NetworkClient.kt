package by.overpas.mauth.core.network

interface NetworkClient {

    suspend fun send(request: NetworkRequest): Result<NetworkResponse>
}
