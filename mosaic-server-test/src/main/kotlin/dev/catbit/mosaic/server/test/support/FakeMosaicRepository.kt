package dev.catbit.mosaic.server.test.support

import dev.catbit.mosaic.client.data.data_sources.network.UploadResult
import dev.catbit.mosaic.client.data.repository.MosaicRepository
import dev.catbit.mosaic.core.data.models.graph.GraphModel
import dev.catbit.mosaic.core.data.models.screen.ScreenModel
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import io.github.vinceglb.filekit.PlatformFile
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpMethod
import kotlinx.coroutines.flow.Flow

/**
 * A [MosaicRepository] for client tests that need an app with a fixed graph and no network: it
 * returns [graph] as the initial graph and succeeds the version check; every other operation fails
 * with [UnsupportedOperationException] naming the method. Used by [mosaicContent].
 */
class FakeMosaicRepository(private val graph: GraphModel) : MosaicRepository {

    override suspend fun getInitialGraph(): Result<GraphModel> = Result.success(graph)

    override suspend fun getVersion(): Result<Unit> = Result.success(Unit)

    override suspend fun dropCaches(dropScreensCache: Boolean, dropInitialGraphCache: Boolean, dropVersionCache: Boolean): Result<Unit> = Result.failure(UnsupportedOperationException("dropCaches"))

    override suspend fun getScreen(screenId: String, headers: Map<String, String>?, body: Any?, httpMethod: HttpMethod, timeouts: TimeoutsSchema?, navigationQueryParameters: Map<String, Any?>?): Result<ScreenModel> = Result.failure(UnsupportedOperationException("getScreen"))

    override suspend fun sendHttpRequest(url: String?, headers: Map<String, String>?, body: Any?, httpMethod: HttpMethod, timeouts: TimeoutsSchema?): Result<HttpResponse> = Result.failure(UnsupportedOperationException("sendHttpRequest"))

    override suspend fun downloadFileToMemory(url: String?, headers: Map<String, String>?, timeouts: TimeoutsSchema?, body: Any?, httpMethod: HttpMethod, onProgress: suspend (Float) -> Unit, onDownloadFinished: suspend (ByteArray) -> Unit, onDownloadFailure: suspend (Throwable) -> Unit): Result<Unit> = Result.failure(UnsupportedOperationException("downloadFileToMemory"))

    override suspend fun downloadFileToDisk(url: String?, headers: Map<String, String>?, timeouts: TimeoutsSchema?, body: Any?, httpMethod: HttpMethod, targetFileName: String, onProgress: suspend (Float) -> Unit, onDownloadFinished: suspend () -> Unit, onDownloadFailure: suspend (Throwable) -> Unit): Result<Unit> = Result.failure(UnsupportedOperationException("downloadFileToDisk"))

    override suspend fun downloadFile(url: String?, headers: Map<String, String>?, timeouts: TimeoutsSchema?, body: Any?, httpMethod: HttpMethod, targetFileName: String, mimeType: String?, onProgress: suspend (Float) -> Unit, onDownloadFinished: suspend () -> Unit, onDownloadFailure: suspend (Throwable) -> Unit): Result<Unit> = Result.failure(UnsupportedOperationException("downloadFile"))

    override suspend fun uploadFile(url: String?, headers: Map<String, String>?, timeouts: TimeoutsSchema?, httpMethod: HttpMethod, contentType: String?, platformFile: PlatformFile, onProgress: suspend (Float) -> Unit): Result<UploadResult> = Result.failure(UnsupportedOperationException("uploadFile"))

    override suspend fun getPlainData(dataKey: String): Result<Any> = Result.failure(UnsupportedOperationException("getPlainData"))

    override suspend fun getAllPlainData(): Result<Map<String,Any>> = Result.failure(UnsupportedOperationException("getAllPlainData"))

    override suspend fun savePlainData(dataKey: String, data: Any): Result<Unit> = Result.failure(UnsupportedOperationException("savePlainData"))

    override suspend fun getPlainDataByIds(dataKeys: List<String>): Result<Map<String, Any>> = Result.failure(UnsupportedOperationException("getPlainDataByIds"))

    override suspend fun deletePlainData(dataKey: String): Result<Unit> = Result.failure(UnsupportedOperationException("deletePlainData"))

    override suspend fun deletePlainDataByIds(dataKeys: List<String>): Result<Unit> = Result.failure(UnsupportedOperationException("deletePlainDataByIds"))

    override suspend fun wipePlainData(): Result<Unit> = Result.failure(UnsupportedOperationException("wipePlainData"))

    override suspend fun getSegmentedData(segmentKey: String, dataKey: String): Result<Any> = Result.failure(UnsupportedOperationException("getSegmentedData"))

    override suspend fun getAllSegmentedData(segmentKey: String): Result<Map<String, Any>> = Result.failure(UnsupportedOperationException("getAllSegmentedData"))

    override suspend fun saveSegmentedData(segmentKey: String, dataKey: String, data: Any): Result<Unit> = Result.failure(UnsupportedOperationException("saveSegmentedData"))

    override suspend fun getSegmentedDataByIds(segmentKey: String, dataKeys: List<String>): Result<Map<String, Any>> = Result.failure(UnsupportedOperationException("getSegmentedDataByIds"))

    override suspend fun deleteSegmentedData(segmentKey: String, dataKey: String): Result<Unit> = Result.failure(UnsupportedOperationException("deleteSegmentedData"))

    override suspend fun deleteSegmentedDataByIds(segmentKey: String, dataKeys: List<String>): Result<Unit> = Result.failure(UnsupportedOperationException("deleteSegmentedDataByIds"))

    override suspend fun wipeSegmentedData(segmentKey: String): Result<Unit> = Result.failure(UnsupportedOperationException("wipeSegmentedData"))

    override suspend fun saveFile(fileName: String, data: ByteArray): Result<Unit> = Result.failure(UnsupportedOperationException("saveFile"))

    override suspend fun getFile(fileName: String): Result<ByteArray?> = Result.failure(UnsupportedOperationException("getFile"))

    override suspend fun getFileStreaming(fileName: String): Result<Flow<ByteArray>?> = Result.failure(UnsupportedOperationException("getFileStreaming"))

    override suspend fun getFilePlatformFile(fileName: String): Result<PlatformFile?> = Result.failure(UnsupportedOperationException("getFilePlatformFile"))

    override suspend fun deleteFile(fileName: String): Result<Unit> = Result.failure(UnsupportedOperationException("deleteFile"))

    override suspend fun listFiles(directory: String): Result<List<String>> = Result.failure(UnsupportedOperationException("listFiles"))

    override suspend fun fileExists(fileName: String): Result<Boolean> = Result.failure(UnsupportedOperationException("fileExists"))
}
