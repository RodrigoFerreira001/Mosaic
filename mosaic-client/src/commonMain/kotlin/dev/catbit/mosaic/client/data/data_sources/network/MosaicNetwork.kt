package dev.catbit.mosaic.client.data.data_sources.network

import dev.catbit.mosaic.core.data.responses.graph.GraphResponse
import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.data.responses.version.VersionResponse
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import io.github.vinceglb.filekit.PlatformFile
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpMethod

interface MosaicNetwork {

    /**
     * Fetches the initial graph from `<baseUrl>/initialGraph`. A response outside `2xx` fails with a
     * `NetworkResponseException`; a body that does not decode as a [GraphResponse] also fails.
     */
    suspend fun getInitialGraph(): Result<GraphResponse>

    /**
     * Fetches the server's cache version from `<baseUrl>/version`, with the client's default timeouts.
     * At startup it runs before [getInitialGraph], which waits for it. A response outside `2xx` or a
     * body that does not decode as a [VersionResponse] fails.
     */
    suspend fun getVersion(): Result<VersionResponse>

    suspend fun getScreen(
        screenId: String,
        headers: Map<String, String>?,
        body: Any?,
        httpMethod: HttpMethod,
        timeouts: TimeoutsSchema? = null,
        navigationQueryParameters: Map<String, Any?>? = null
    ): Result<ScreenResponse>

    suspend fun sendHttpRequest(
        url: String?,
        headers: Map<String, String>? = null,
        body: Any?,
        httpMethod: HttpMethod,
        timeouts: TimeoutsSchema? = null
    ): Result<HttpResponse>

    suspend fun downloadFileToMemory(
        url: String?,
        headers: Map<String, String>? = null,
        timeouts: TimeoutsSchema? = null,
        body: Any?,
        httpMethod: HttpMethod,
        onProgress: suspend (Float) -> Unit = {},
        onDownloadFinished: suspend (ByteArray) -> Unit = {},
        onDownloadFailure: suspend (Throwable) -> Unit = {}
    ): Result<Unit>

    /** Streams the response body straight to [targetFileName], without ever holding the full file in memory. */
    suspend fun downloadFileToDisk(
        url: String?,
        headers: Map<String, String>? = null,
        timeouts: TimeoutsSchema? = null,
        body: Any?,
        httpMethod: HttpMethod,
        targetFileName: String,
        onProgress: suspend (Float) -> Unit = {},
        onDownloadFinished: suspend () -> Unit = {},
        onDownloadFailure: suspend (Throwable) -> Unit = {}
    ): Result<Unit>

    /**
     * Downloads a file into the device's public/general storage (system Downloads location).
     * Behavior is platform-specific — see
     * [dev.catbit.mosaic.core.data.schemas.event.events.networking.DownloadFileEventSchema].
     */
    suspend fun downloadFile(
        url: String?,
        headers: Map<String, String>? = null,
        timeouts: TimeoutsSchema? = null,
        body: Any?,
        httpMethod: HttpMethod,
        targetFileName: String,
        mimeType: String? = null,
        onProgress: suspend (Float) -> Unit = {},
        onDownloadFinished: suspend () -> Unit = {},
        onDownloadFailure: suspend (Throwable) -> Unit = {}
    ): Result<Unit>

    suspend fun uploadFile(
        url: String?,
        headers: Map<String, String>? = null,
        timeouts: TimeoutsSchema? = null,
        httpMethod: HttpMethod,
        contentType: String?,
        platformFile: PlatformFile,
        onProgress: suspend (Float) -> Unit = {}
    ): Result<UploadResult>

    /**
     * Probes whether the Mosaic server can be reached, with a GET to `<baseUrl>/version` limited to
     * 5 seconds. Only a `2xx` answer counts as connected; any other status and any exception (no
     * connection, DNS failure, timeout) count as "no connection" rather than propagating.
     */
    suspend fun hasInternetConnection(): Boolean
}