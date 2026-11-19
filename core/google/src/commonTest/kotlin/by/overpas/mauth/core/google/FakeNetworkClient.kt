package by.overpas.mauth.core.google

import by.overpas.mauth.core.network.NetworkClient
import by.overpas.mauth.core.network.NetworkRequest
import by.overpas.mauth.core.network.NetworkResponse

internal class FakeNetworkClient(results: List<Result<NetworkResponse>> = emptyList()) :
    NetworkClient {

    private val queue = ArrayDeque(results)

    val requests = mutableListOf<NetworkRequest>()

    override suspend fun send(request: NetworkRequest): Result<NetworkResponse> {
        requests.add(request)
        return queue.removeFirst()
    }
}
