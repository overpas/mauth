package by.overpas.mauth.core.google.drive

import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.drive.request.DriveFileMetadata
import by.overpas.mauth.core.google.drive.response.DriveFileInfo
import by.overpas.mauth.core.google.drive.response.DriveFileList
import by.overpas.mauth.core.google.error.mapRequestFailure
import by.overpas.mauth.core.google.signin.GoogleSession
import by.overpas.mauth.core.kotlinx.result.flatMap
import by.overpas.mauth.core.kotlinx.text.percentEncoded
import by.overpas.mauth.core.network.NetworkClient
import by.overpas.mauth.core.network.NetworkException
import by.overpas.mauth.core.network.NetworkMethod
import by.overpas.mauth.core.network.NetworkRequest
import by.overpas.mauth.core.network.NetworkResponse
import by.overpas.mauth.core.serialization.JsonCodec
import by.overpas.mauth.core.serialization.decode
import by.overpas.mauth.core.serialization.encode
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

private const val APP_DATA_FOLDER = "appDataFolder"
private const val BOUNDARY = "mauth-sync-boundary"
private const val JSON_TYPE = "application/json; charset=UTF-8"
private const val UNAUTHORIZED = 401
private const val CRLF = "\r\n"

@Inject
@SingleIn(AppScope::class)
internal class NetworkDriveApi(
    private val networkClient: NetworkClient,
    private val jsonCodec: JsonCodec,
    private val googleSession: GoogleSession,
    private val driveUrls: DriveUrls,
) : DriveApi {

    override suspend fun find(name: String): Result<List<DriveFile>> {
        val query = "name = '$name'".percentEncoded()
        val url = "${driveUrls.files}?spaces=$APP_DATA_FOLDER&q=$query" +
            "&orderBy=createdTime&fields=files(id,headRevisionId)"
        return send(NetworkRequest(NetworkMethod.GET, url))
            .flatMap { response -> jsonCodec.decode<DriveFileList>(response.body) }
            .mapRequestFailure()
            .map { list -> list.files.map { DriveFile(id = it.id, revision = it.headRevisionId) } }
    }

    override suspend fun download(id: String): Result<String> =
        send(NetworkRequest(NetworkMethod.GET, "${driveUrls.files}/$id?alt=media"))
            .map(NetworkResponse::body)

    override suspend fun create(
        name: String,
        content: String,
    ): Result<DriveFile> {
        val metadata = jsonCodec.encode(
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
                url = "${driveUrls.upload}?uploadType=multipart&fields=id,headRevisionId",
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
                url = "${driveUrls.upload}/$id?uploadType=media&fields=id,headRevisionId",
                headers = mapOf("Content-Type" to JSON_TYPE),
                body = content,
            ),
        ).toDriveFile()

    override suspend fun delete(id: String): Result<Unit> =
        send(NetworkRequest(NetworkMethod.DELETE, "${driveUrls.files}/$id")).map { }

    override suspend fun get(id: String): Result<DriveFile> =
        send(
            NetworkRequest(NetworkMethod.GET, "${driveUrls.files}/$id?fields=id,headRevisionId"),
        ).toDriveFile()

    private suspend fun send(request: NetworkRequest): Result<NetworkResponse> =
        googleSession.accessToken()
            .flatMap { token ->
                val response = send(request, token)
                if (response.isUnauthorized()) {
                    googleSession.invalidate(token)
                    googleSession.accessToken().flatMap { renewed -> send(request, renewed) }
                } else {
                    response
                }
            }
            .mapRequestFailure()

    private suspend fun send(
        request: NetworkRequest,
        accessToken: AccessToken,
    ): Result<NetworkResponse> =
        networkClient.send(
            request.copy(
                headers = request.headers + ("Authorization" to "Bearer ${accessToken.value}"),
            ),
        )

    private fun Result<NetworkResponse>.isUnauthorized(): Boolean =
        (exceptionOrNull() as? NetworkException.Http)?.status == UNAUTHORIZED

    private fun Result<NetworkResponse>.toDriveFile(): Result<DriveFile> =
        flatMap { response -> jsonCodec.decode<DriveFileInfo>(response.body) }
            .mapRequestFailure()
            .map { info -> DriveFile(id = info.id, revision = info.headRevisionId) }
}
