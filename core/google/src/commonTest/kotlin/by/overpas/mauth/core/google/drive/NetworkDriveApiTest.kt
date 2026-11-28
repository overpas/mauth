package by.overpas.mauth.core.google.drive

import by.overpas.mauth.core.google.FakeNetworkClient
import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.google.signin.FakeGoogleSession
import by.overpas.mauth.core.network.NetworkException
import by.overpas.mauth.core.network.NetworkMethod
import by.overpas.mauth.core.network.NetworkRequest
import by.overpas.mauth.core.network.NetworkResponse
import by.overpas.mauth.core.serialization.JsonCodec
import by.overpas.mauth.core.test.TestJsonCodec
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class NetworkDriveApiTest {

    private val googleSession = FakeGoogleSession(listOf(Result.success(AccessToken("token"))))
    private val jsonCodec: JsonCodec = TestJsonCodec()
    private val driveUrls = DriveUrls(
        files = "https://www.googleapis.com/drive/v3/files",
        upload = UPLOAD_URL,
    )
    private val authorization = mapOf("Authorization" to "Bearer token")
    private val unauthorized = NetworkException.Http(status = 401, body = "")
    private val quotaExceeded = NetworkException.Http(
        status = 403,
        body = QUOTA_BODY,
    )
    private val forbidden = NetworkException.Http(status = 403, body = "insufficient")
    private val rateLimit = NetworkException.Http(
        status = 403,
        body = """{"error":{"errors":[{"reason":"rateLimitExceeded"}]}}""",
    )
    private val userRateLimit = NetworkException.Http(
        status = 403,
        body = """{"error":{"errors":[{"reason":"userRateLimitExceeded"}]}}""",
    )
    private val dailyLimit = NetworkException.Http(
        status = 403,
        body = """{"error":{"errors":[{"reason":"dailyLimitExceeded"}]}}""",
    )
    private val itemCreationLimit = NetworkException.Http(
        status = 403,
        body = """{"error":{"errors":[{"reason":"activeItemCreationLimitExceeded"}]}}""",
    )
    private val missing = NetworkException.Http(status = 404, body = "")
    private val unavailable = NetworkException.Http(status = 503, body = "")
    private val conflict = NetworkException.Http(status = 409, body = "")
    private val unknown = NetworkException.Unknown(null)
    private val lost = NetworkException.NoConnection(null)
    private val timedOut = NetworkException.Timeout(null)
    private val noAccess = GoogleException.NoAccess()

    @Test
    fun `find lists the backups in the app data folder by name oldest first`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(
                    Result.success(
                        NetworkResponse(
                            """{"files":[{"id":"f1","headRevisionId":"7"},""" +
                                """{"id":"f2","headRevisionId":"1"}]}""",
                        ),
                    ),
                ),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )
            val expected = listOf(
                NetworkRequest(
                    method = NetworkMethod.GET,
                    url = "https://www.googleapis.com/drive/v3/files?spaces=appDataFolder" +
                        "&q=name%20%3D%20%27mauth-sync.json%27&orderBy=createdTime" +
                        "&fields=files(id,headRevisionId)",
                    headers = authorization,
                ),
            ) to listOf(DriveFile(id = "f1", revision = "7"), DriveFile(id = "f2", revision = "1"))

            val file = sut.find("mauth-sync.json").getOrNull()
            val actual = network.requests.toList() to file

            assertEquals(expected, actual)
        }

    @Test
    fun `find gives nothing when the folder has no such file`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.success(NetworkResponse("""{"files":[]}"""))),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )
            val expected = Result.success(emptyList<DriveFile>())

            val actual = sut.find("mauth-sync.json")

            assertEquals(expected, actual)
        }

    @Test
    fun `download reads the media of the file`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.success(NetworkResponse("content"))),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )
            val expected = listOf(
                NetworkRequest(
                    method = NetworkMethod.GET,
                    url = "https://www.googleapis.com/drive/v3/files/f1?alt=media",
                    headers = authorization,
                ),
            ) to "content"

            val content = sut.download("f1").getOrNull()
            val actual = network.requests.toList() to content

            assertEquals(expected, actual)
        }

    @Test
    fun `create uploads a multipart file into the app data folder`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(
                    Result.success(NetworkResponse("""{"id":"f2","headRevisionId":"1"}""")),
                ),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )
            val expected = listOf(
                NetworkMethod.POST,
                "$UPLOAD_URL?uploadType=multipart&fields=id,headRevisionId",
                "multipart/related; boundary=mauth-sync-boundary",
                true,
                true,
            ) to DriveFile(id = "f2", revision = "1")

            val file = sut.create("mauth-sync.json", """{"formatVersion":1}""").getOrNull()
            val request = network.requests.single()
            val actual = listOf(
                request.method,
                request.url,
                request.headers["Content-Type"],
                request.body?.contains(""""name":"mauth-sync.json","parents":["appDataFolder"]"""),
                request.body?.contains("""{"formatVersion":1}"""),
            ) to file

            assertEquals(expected, actual)
        }

    @Test
    fun `update replaces the media of the file`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(
                    Result.success(NetworkResponse("""{"id":"f1","headRevisionId":"8"}""")),
                ),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )
            val expected = listOf(
                NetworkRequest(
                    method = NetworkMethod.PATCH,
                    url = "https://www.googleapis.com/upload/drive/v3/files/f1" +
                        "?uploadType=media&fields=id,headRevisionId",
                    headers = authorization + ("Content-Type" to "application/json; charset=UTF-8"),
                    body = "new",
                ),
            ) to DriveFile(id = "f1", revision = "8")

            val file = sut.update("f1", "new").getOrNull()
            val actual = network.requests.toList() to file

            assertEquals(expected, actual)
        }

    @Test
    fun `delete removes the file`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.success(NetworkResponse(""))),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )
            val expected = listOf(
                NetworkRequest(
                    method = NetworkMethod.DELETE,
                    url = "https://www.googleapis.com/drive/v3/files/f1",
                    headers = authorization,
                ),
            )

            sut.delete("f1")
            val actual = network.requests.toList()

            assertEquals(expected, actual)
        }

    @Test
    fun `get reads the head revision`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(
                    Result.success(NetworkResponse("""{"id":"f1","headRevisionId":"9"}""")),
                ),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )
            val expected = listOf(
                NetworkRequest(
                    method = NetworkMethod.GET,
                    url = "https://www.googleapis.com/drive/v3/files/f1?fields=id,headRevisionId",
                    headers = authorization,
                ),
            ) to DriveFile(id = "f1", revision = "9")

            val file = sut.get("f1").getOrNull()
            val actual = network.requests.toList() to file

            assertEquals(expected, actual)
        }

    @Test
    fun `a file with no head revision has no revision`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.success(NetworkResponse("""{"id":"f1"}"""))),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )
            val expected = Result.success(DriveFile(id = "f1", revision = null))

            val actual = sut.get("f1")

            assertEquals(expected, actual)
        }

    @Test
    fun `a rejected token is an access failure without a request`() =
        runTest {
            val network = FakeNetworkClient()
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = FakeGoogleSession(listOf(Result.failure(noAccess))),
                driveUrls = driveUrls,
            )

            val actual = sut.download("f1").exceptionOrNull()

            assertIs<GoogleException.NoAccess>(actual)
        }

    @Test
    fun `unauthorized is no access`() =
        runTest {
            val network = FakeNetworkClient(
                List(2) { Result.failure(unauthorized) },
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )

            val actual = sut.download("f1").exceptionOrNull()

            assertIs<GoogleException.NoAccess>(actual)
        }

    @Test
    fun `a request with a rejected cached token is sent again with a new token`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(
                    Result.failure(unauthorized),
                    Result.success(NetworkResponse("content")),
                ),
            )
            val session = FakeGoogleSession(
                listOf(
                    Result.success(AccessToken("cached")),
                    Result.success(AccessToken("renewed")),
                ),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = session,
                driveUrls = driveUrls,
            )
            val expected = listOf(
                Result.success("content"),
                listOf(AccessToken("cached")),
                listOf("Bearer cached", "Bearer renewed"),
            )

            val content = sut.download("f1")
            val actual = listOf(
                content,
                session.invalidated,
                network.requests.map { it.headers["Authorization"] },
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `exceeded quota is storage full`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(
                    Result.failure(
                        quotaExceeded,
                    ),
                ),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )

            val actual = sut.update("f1", "x").exceptionOrNull()

            assertIs<GoogleException.StorageFull>(actual)
        }

    @Test
    fun `forbidden for another reason is no access`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.failure(forbidden)),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )

            val actual = sut.update("f1", "x").exceptionOrNull()

            assertIs<GoogleException.NoAccess>(actual)
        }

    @Test
    fun `an exceeded rate limit is an unknown failure`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.failure(rateLimit)),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )

            val actual = sut.update("f1", "x").exceptionOrNull()

            assertIs<GoogleException.Unknown>(actual)
        }

    @Test
    fun `an exceeded user rate limit is an unknown failure`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.failure(userRateLimit)),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )

            val actual = sut.update("f1", "x").exceptionOrNull()

            assertIs<GoogleException.Unknown>(actual)
        }

    @Test
    fun `an exceeded daily limit is an unknown failure`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.failure(dailyLimit)),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )

            val actual = sut.update("f1", "x").exceptionOrNull()

            assertIs<GoogleException.Unknown>(actual)
        }

    @Test
    fun `an exceeded item creation limit is an unknown failure`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.failure(itemCreationLimit)),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )

            val actual = sut.update("f1", "x").exceptionOrNull()

            assertIs<GoogleException.Unknown>(actual)
        }

    @Test
    fun `missing file is not found`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.failure(missing)),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )

            val actual = sut.download("f1").exceptionOrNull()

            assertIs<GoogleException.NotFound>(actual)
        }

    @Test
    fun `server error is an unknown failure`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.failure(unavailable)),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )

            val actual = sut.download("f1").exceptionOrNull()

            assertIs<GoogleException.Unknown>(actual)
        }

    @Test
    fun `another client error is an unknown failure`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.failure(conflict)),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )

            val actual = sut.download("f1").exceptionOrNull()

            assertIs<GoogleException.Unknown>(actual)
        }

    @Test
    fun `an unknown network failure is an unknown failure`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.failure(unknown)),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )

            val actual = sut.download("f1").exceptionOrNull()

            assertIs<GoogleException.Unknown>(actual)
        }

    @Test
    fun `an unreadable file list is an unknown failure`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.success(NetworkResponse("{not json"))),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )

            val actual = sut.find("a.json").exceptionOrNull()

            assertIs<GoogleException.Unknown>(actual)
        }

    @Test
    fun `an unreadable file is an unknown failure`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.success(NetworkResponse("{not json"))),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )

            val actual = sut.get("f1").exceptionOrNull()

            assertIs<GoogleException.Unknown>(actual)
        }

    @Test
    fun `a lost connection is no connection`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.failure(lost)),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )

            val actual = sut.download("f1").exceptionOrNull()

            assertIs<GoogleException.NoConnection>(actual)
        }

    @Test
    fun `a timeout is no connection`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.failure(timedOut)),
            )
            val sut = NetworkDriveApi(
                networkClient = network,
                jsonCodec = jsonCodec,
                googleSession = googleSession,
                driveUrls = driveUrls,
            )

            val actual = sut.download("f1").exceptionOrNull()

            assertIs<GoogleException.NoConnection>(actual)
        }

    private companion object {

        const val UPLOAD_URL = "https://www.googleapis.com/upload/drive/v3/files"

        const val QUOTA_BODY = """{"error":{"errors":[{"reason":"storageQuotaExceeded"}]}}"""
    }
}
