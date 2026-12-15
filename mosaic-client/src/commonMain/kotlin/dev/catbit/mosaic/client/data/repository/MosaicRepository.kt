package dev.catbit.mosaic.client.data.repository

import dev.catbit.mosaic.client.data.data_sources.network.UploadResult
import dev.catbit.mosaic.core.data.models.graph.GraphModel
import dev.catbit.mosaic.core.data.models.screen.ScreenModel
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import io.github.vinceglb.filekit.PlatformFile
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpMethod
import kotlinx.coroutines.flow.Flow

interface MosaicRepository {

    suspend fun getInitialGraph(): Result<GraphModel>

    /**
     * Checks the backend's cache-busting version against the locally stored one, wiping the
     * graph/screens cache when the remote version is newer. Never blocks the caller for long
     * (offline or any failure is captured in the returned [Result] rather than thrown).
     */
    suspend fun getVersion(): Result<Unit>

    suspend fun dropCaches(
        dropScreensCache: Boolean,
        dropInitialGraphCache: Boolean,
        dropVersionCache: Boolean
    ): Result<Unit>

    suspend fun getScreen(
        screenId: String,
        headers: Map<String, String>?,
        body: Any?,
        httpMethod: HttpMethod,
        timeouts: TimeoutsSchema? = null,
        navigationQueryParameters: Map<String, Any?>? = null
    ): Result<ScreenModel>

    suspend fun sendHttpRequest(
        url: String?,
        headers: Map<String, String>?,
        body: Any?,
        httpMethod: HttpMethod,
        timeouts: TimeoutsSchema? = null
    ): Result<HttpResponse>

    suspend fun downloadFileToMemory(
        url: String?,
        headers: Map<String, String>?,
        timeouts: TimeoutsSchema? = null,
        body: Any?,
        httpMethod: HttpMethod,
        onProgress: suspend (Float) -> Unit = {},
        onDownloadFinished: suspend (ByteArray) -> Unit = {},
        onDownloadFailure: suspend (Throwable) -> Unit = {}
    ): Result<Unit>

    suspend fun downloadFileToDisk(
        url: String?,
        headers: Map<String, String>?,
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
     * See [dev.catbit.mosaic.core.data.schemas.event.events.networking.DownloadFileEventSchema]
     * for the full per-platform behavior contract.
     */
    suspend fun downloadFile(
        url: String?,
        headers: Map<String, String>?,
        timeouts: TimeoutsSchema? = null,
        body: Any?,
        httpMethod: HttpMethod,
        targetFileName: String,
        mimeType: String?,
        onProgress: suspend (Float) -> Unit = {},
        onDownloadFinished: suspend () -> Unit = {},
        onDownloadFailure: suspend (Throwable) -> Unit = {}
    ): Result<Unit>

    suspend fun uploadFile(
        url: String?,
        headers: Map<String, String>?,
        timeouts: TimeoutsSchema? = null,
        httpMethod: HttpMethod,
        contentType: String?,
        platformFile: PlatformFile,
        onProgress: suspend (Float) -> Unit = {}
    ): Result<UploadResult>

    suspend fun getPlainData(
        dataKey: String
    ): Result<Any>

    suspend fun getAllPlainData(): Result<Map<String,Any>>

    suspend fun savePlainData(
        dataKey: String,
        data: Any
    ): Result<Unit>

    suspend fun getPlainDataByIds(
        dataKeys: List<String>
    ): Result<Map<String, Any>>

    suspend fun deletePlainData(
        dataKey: String,
    ): Result<Unit>

    suspend fun deletePlainDataByIds(
        dataKeys: List<String>
    ): Result<Unit>

    suspend fun wipePlainData(): Result<Unit>

    suspend fun getSegmentedData(
        segmentKey: String,
        dataKey: String
    ): Result<Any>

    suspend fun getAllSegmentedData(
        segmentKey: String
    ): Result<Map<String, Any>>

    suspend fun saveSegmentedData(
        segmentKey: String,
        dataKey: String,
        data: Any
    ): Result<Unit>

    suspend fun getSegmentedDataByIds(
        segmentKey: String,
        dataKeys: List<String>
    ): Result<Map<String, Any>>

    suspend fun deleteSegmentedData(
        segmentKey: String,
        dataKey: String
    ): Result<Unit>

    suspend fun deleteSegmentedDataByIds(
        segmentKey: String,
        dataKeys: List<String>
    ): Result<Unit>

    suspend fun wipeSegmentedData(
        segmentKey: String
    ): Result<Unit>

    suspend fun saveFile(
        fileName: String,
        data: ByteArray
    ): Result<Unit>

    suspend fun getFile(
        fileName: String
    ): Result<ByteArray?>

    suspend fun getFileStreaming(
        fileName: String
    ): Result<Flow<ByteArray>?>

    suspend fun getFilePlatformFile(
        fileName: String
    ): Result<PlatformFile?>

    suspend fun deleteFile(
        fileName: String
    ): Result<Unit>

    suspend fun listFiles(
        directory: String
    ): Result<List<String>>

    suspend fun fileExists(
        fileName: String
    ): Result<Boolean>
}