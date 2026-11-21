package by.overpas.mauth.core.google

import by.overpas.mauth.core.google.oauth.percentEncode
import by.overpas.mauth.core.google.request.DriveFileMetadata
import by.overpas.mauth.core.google.response.DriveFileInfo
import by.overpas.mauth.core.google.response.DriveFileList
import by.overpas.mauth.core.kotlinx.result.flatMap
import by.overpas.mauth.core.network.NetworkClient
import by.overpas.mauth.core.network.NetworkMethod
import by.overpas.mauth.core.network.NetworkRequest
import by.overpas.mauth.core.network.NetworkResponse
import by.overpas.mauth.core.serialization.JsonCodec
import by.overpas.mauth.core.serialization.decode
import by.overpas.mauth.core.serialization.encode

private const val APP_DATA_FOLDER = "appDataFolder"
private const val BOUNDARY = "mauth-sync-boundary"
private const val JSON_TYPE = "application/json; charset=UTF-8"
private const val CRLF = "\r\n"

internal class NetworkDriveApi(
    private val network: NetworkClient,
    private val codec: JsonCodec,
    private val signIn: GoogleSignIn,
    private val urls: DriveUrls,
) : DriveApi {

    override suspend fun find(name: String): Result<DriveFile?> {
        val query = "name = '$name'".percentEncode()
        val url = "${urls.files}?spaces=$APP_DATA_FOLDER&q=$query&fields=files(id,version)"
        return send(NetworkRequest(NetworkMethod.GET, url))
            .mapCatching { response ->
                codec.decode<DriveFileList>(response.body).getOrThrow()
                    .files
                    .firstOrNull()
                    ?.let { DriveFile(id = it.id, version = it.version) }
            }
    }

    override suspend fun download(id: String): Result<String> =
        send(NetworkRequest(NetworkMethod.GET, "${urls.files}/$id?alt=media"))
            .map(NetworkResponse::body)

    override suspend fun create(
        name: String,
        content: String,
    ): Result<DriveFile> {
        val metadata = codec.encode(
            DriveFileMetadata(name = name, parents = listOf(APP_DATA_FOLDER)),
        )
        val body = listOf(
            "--$BOUNDARY",
            "Content-Type: $JSON_TYPE",
            "",
            metadata,
            "--$BOUNDARY",
            "Content-Type: $JSON_TYPE",
            "",
            content,
            "--$BOUNDARY--",
        ).joinToString(CRLF)
        return send(
            NetworkRequest(
                method = NetworkMethod.POST,
                url = "${urls.upload}?uploadType=multipart&fields=id,version",
                headers = mapOf("Content-Type" to "multipart/related; boundary=$BOUNDARY"),
                body = body,
            ),
        ).toDriveFile()
    }

    override suspend fun update(
        id: String,
        content: String,
    ): Result<DriveFile> =
        send(
            NetworkRequest(
                method = NetworkMethod.PATCH,
                url = "${urls.upload}/$id?uploadType=media&fields=id,version",
                headers = mapOf("Content-Type" to JSON_TYPE),
                body = content,
            ),
        ).toDriveFile()

    override suspend fun delete(id: String): Result<Unit> =
        send(NetworkRequest(NetworkMethod.DELETE, "${urls.files}/$id")).map { }

    override suspend fun version(id: String): Result<DriveFile> =
        send(NetworkRequest(NetworkMethod.GET, "${urls.files}/$id?fields=id,version")).toDriveFile()

    private suspend fun send(request: NetworkRequest): Result<NetworkResponse> =
        signIn.accessToken().flatMap { token ->
            network
                .send(
                    request.copy(headers = request.headers + ("Authorization" to "Bearer $token")),
                )
                .mapGoogleFailure()
        }

    private fun Result<NetworkResponse>.toDriveFile(): Result<DriveFile> =
        mapCatching { response ->
            val info = codec.decode<DriveFileInfo>(response.body).getOrThrow()
            DriveFile(id = info.id, version = info.version)
        }
}
