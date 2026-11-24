package by.overpas.mauth.core.network

import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.SendCountExceedException
import io.ktor.http.BadContentTypeFormatException
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException

internal inline fun <T> catchingNetworkErrors(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: NetworkException) {
        Result.failure(e)
    } catch (e: HttpRequestTimeoutException) {
        Result.failure(NetworkException.Timeout(e))
    } catch (e: ConnectTimeoutException) {
        Result.failure(NetworkException.Timeout(e))
    } catch (e: SocketTimeoutException) {
        Result.failure(NetworkException.Timeout(e))
    } catch (e: IOException) {
        Result.failure(NetworkException.NoConnection(e))
    } catch (e: SendCountExceedException) {
        Result.failure(NetworkException.Unknown(e))
    } catch (e: BadContentTypeFormatException) {
        Result.failure(NetworkException.Unknown(e))
    }
