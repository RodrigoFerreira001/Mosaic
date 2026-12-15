package dev.catbit.mosaic.client.data.repository

import dev.catbit.mosaic.client.data.data_sources.database.MosaicDatabase
import dev.catbit.mosaic.client.data.data_sources.file_system.MosaicFileSystem
import dev.catbit.mosaic.client.data.data_sources.network.MosaicNetwork
import dev.catbit.mosaic.client.data.data_sources.network.NetworkParametersHolder
import dev.catbit.mosaic.client.exceptions.DataNotFoundException
import dev.catbit.mosaic.client.exceptions.DirNotFoundException
import dev.catbit.mosaic.client.exceptions.NetworkResponseException
import dev.catbit.mosaic.client.extensions.safeResult
import dev.catbit.mosaic.core.data.models.graph.GraphModel
import dev.catbit.mosaic.core.data.models.screen.ScreenModel
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.core.extensions.currentDateTime
import dev.catbit.mosaic.core.extensions.toSafeLocalDateTime
import io.github.vinceglb.filekit.PlatformFile
import io.ktor.http.HttpMethod
import kotlinx.coroutines.flow.Flow

class MosaicRepositoryImpl(
    private val network: MosaicNetwork,
    private val database: MosaicDatabase,
    private val fileSystem: MosaicFileSystem,
    private val networkParametersHolder: NetworkParametersHolder
) : MosaicRepository {

    override suspend fun getInitialGraph(): Result<GraphModel> = safeResult {

        val cachedInitialGraph = database.getInitialGraph()
        val currentTime = currentDateTime()

        if (cachedInitialGraph != null) {
            val cachedInitialGraphTtl = cachedInitialGraph.ttl?.toSafeLocalDateTime()

            if (cachedInitialGraphTtl == null || cachedInitialGraphTtl > currentTime) {
                network.getInitialGraph().getOrNull()?.apply {
                    database.setInitialGraph(this)
                } ?: cachedInitialGraph
            } else cachedInitialGraph

        } else {
            network.getInitialGraph().getOrThrow().apply {
                database.setInitialGraph(this)
            }
        }
    }.map { initialGraphResponse ->
        GraphModel.fromGraphResponse(initialGraphResponse)
    }

    override suspend fun getVersion(): Result<Unit> = safeResult {
        val remoteVersion = network.getVersion().getOrThrow().version
        val localVersion = database.getCacheVersion()

        if (localVersion == null || remoteVersion > localVersion) {
            database.dropScreensCache()
            database.dropInitialGraphCache()
            database.setCacheVersion(remoteVersion)
        }
    }

    override suspend fun dropCaches(
        dropScreensCache: Boolean,
        dropInitialGraphCache: Boolean,
        dropVersionCache: Boolean
    ): Result<Unit> = safeResult {
        if (dropScreensCache) database.dropScreensCache()
        if (dropInitialGraphCache) database.dropInitialGraphCache()
        if (dropVersionCache) database.dropVersionCache()
    }

    override suspend fun getScreen(
        screenId: String,
        headers: Map<String, String>?,
        body: Any?,
        httpMethod: HttpMethod,
        timeouts: TimeoutsSchema?,
        navigationQueryParameters: Map<String, Any?>?
    ): Result<ScreenModel> = safeResult {

        val stagedNetworkParams = networkParametersHolder.peek()

        val cacheKey = buildScreenCacheKey(
            screenId = screenId,
            effectiveBody = body ?: stagedNetworkParams.body,
            queryParameters = navigationQueryParameters.orEmpty() + stagedNetworkParams.queryParameters.orEmpty()
        )

        val cachedScreen = database.getScreen(cacheKey)
        val currentTime = currentDateTime()

        if (cachedScreen != null) {
            val cachedScreenTtl = cachedScreen.ttl?.toSafeLocalDateTime()

            if (cachedScreenTtl == null || cachedScreenTtl > currentTime) {
                val networkResult = network.getScreen(
                    screenId = screenId,
                    headers = headers,
                    body = body,
                    httpMethod = httpMethod,
                    timeouts = timeouts,
                    navigationQueryParameters = navigationQueryParameters
                )
                when {
                    networkResult.isSuccess -> {
                        networkResult.getOrThrow().apply {
                            database.setScreen(cacheKey, this)
                        }
                    }
                    networkResult.exceptionOrNull() is NetworkResponseException -> throw networkResult.exceptionOrNull()!!
                    else -> cachedScreen
                }
            } else cachedScreen
        } else {
            network.getScreen(
                screenId = screenId,
                headers = headers,
                body = body,
                httpMethod = httpMethod,
                timeouts = timeouts,
                navigationQueryParameters = navigationQueryParameters
            ).getOrThrow().apply {
                database.setScreen(cacheKey, this)
            }
        }
    }.map { screenResponse ->
        ScreenModel.fromScreenResponse(screenResponse)
    }

    private fun buildScreenCacheKey(
        screenId: String,
        effectiveBody: Any?,
        queryParameters: Map<String, Any?>?
    ): String {
        val differentiators = buildList {
            queryParameters?.entries?.sortedBy { it.key }?.forEach { (key, value) -> add("$key=$value") }
            effectiveBody?.let { add("body=$it") }
        }

        return if (differentiators.isEmpty()) screenId else "$screenId?${differentiators.joinToString("&")}"
    }

    override suspend fun sendHttpRequest(
        url: String?,
        headers: Map<String, String>?,
        body: Any?,
        httpMethod: HttpMethod,
        timeouts: TimeoutsSchema?
    ) = network.sendHttpRequest(
        url = url,
        headers = headers,
        body = body,
        httpMethod = httpMethod,
        timeouts = timeouts,
    )

    override suspend fun downloadFileToMemory(
        url: String?,
        headers: Map<String, String>?,
        timeouts: TimeoutsSchema?,
        body: Any?,
        httpMethod: HttpMethod,
        onProgress: suspend (Float) -> Unit,
        onDownloadFinished: suspend (ByteArray) -> Unit,
        onDownloadFailure: suspend (Throwable) -> Unit
    ) = network.downloadFileToMemory(
        url = url,
        headers = headers,
        timeouts = timeouts,
        body = body,
        httpMethod = httpMethod,
        onProgress = onProgress,
        onDownloadFinished = onDownloadFinished,
        onDownloadFailure = onDownloadFailure,
    )

    override suspend fun downloadFileToDisk(
        url: String?,
        headers: Map<String, String>?,
        timeouts: TimeoutsSchema?,
        body: Any?,
        httpMethod: HttpMethod,
        targetFileName: String,
        onProgress: suspend (Float) -> Unit,
        onDownloadFinished: suspend () -> Unit,
        onDownloadFailure: suspend (Throwable) -> Unit
    ) = network.downloadFileToDisk(
        url = url,
        headers = headers,
        timeouts = timeouts,
        body = body,
        httpMethod = httpMethod,
        targetFileName = targetFileName,
        onProgress = onProgress,
        onDownloadFinished = onDownloadFinished,
        onDownloadFailure = onDownloadFailure,
    )

    override suspend fun downloadFile(
        url: String?,
        headers: Map<String, String>?,
        timeouts: TimeoutsSchema?,
        body: Any?,
        httpMethod: HttpMethod,
        targetFileName: String,
        mimeType: String?,
        onProgress: suspend (Float) -> Unit,
        onDownloadFinished: suspend () -> Unit,
        onDownloadFailure: suspend (Throwable) -> Unit
    ) = network.downloadFile(
        url = url,
        headers = headers,
        timeouts = timeouts,
        body = body,
        httpMethod = httpMethod,
        targetFileName = targetFileName,
        mimeType = mimeType,
        onProgress = onProgress,
        onDownloadFinished = onDownloadFinished,
        onDownloadFailure = onDownloadFailure,
    )

    override suspend fun uploadFile(
        url: String?,
        headers: Map<String, String>?,
        timeouts: TimeoutsSchema?,
        httpMethod: HttpMethod,
        contentType: String?,
        platformFile: PlatformFile,
        onProgress: suspend (Float) -> Unit
    ) = network.uploadFile(
        url = url,
        headers = headers,
        timeouts = timeouts,
        httpMethod = httpMethod,
        contentType = contentType,
        platformFile = platformFile,
        onProgress = onProgress,
    )

    override suspend fun getPlainData(
        dataKey: String
    ): Result<Any> = safeResult {
        database.getPlainData(dataKey) ?: throw DataNotFoundException(dataKey)
    }

    override suspend fun getAllPlainData(): Result<Map<String, Any>> = safeResult {
        database.getAllPlainData() ?: throw DataNotFoundException("All PlainData")
    }

    override suspend fun savePlainData(
        dataKey: String,
        data: Any
    ): Result<Unit> = safeResult {
        database.setPlainData(
            dataKey = dataKey,
            data = data
        )
    }

    override suspend fun getPlainDataByIds(
        dataKeys: List<String>
    ): Result<Map<String, Any>> = safeResult {
        database.getPlainDataByIds(dataKeys)
            ?: throw DataNotFoundException("PlainData for ids $dataKeys")
    }

    override suspend fun deletePlainData(
        dataKey: String
    ): Result<Unit> = safeResult {
        database.deletePlainData(dataKey)
    }

    override suspend fun deletePlainDataByIds(
        dataKeys: List<String>
    ): Result<Unit> = safeResult {
        database.deletePlainDataByIds(dataKeys)
    }

    override suspend fun wipePlainData(): Result<Unit> = safeResult {
        database.wipePlainData()
    }

    override suspend fun getSegmentedData(
        segmentKey: String,
        dataKey: String
    ): Result<Any> = safeResult {
        database.getSegmentedData(
            segmentKey = segmentKey,
            dataKey = dataKey
        ) ?: throw DataNotFoundException("$segmentKey $dataKey")
    }

    override suspend fun getAllSegmentedData(
        segmentKey: String
    ): Result<Map<String, Any>> = safeResult {
        database.getAllSegmentedData(segmentKey)
            ?: throw DataNotFoundException("All SegmentedData for $segmentKey")
    }

    override suspend fun saveSegmentedData(
        segmentKey: String,
        dataKey: String,
        data: Any
    ): Result<Unit> = safeResult {
        database.setSegmentedData(
            segmentKey = segmentKey,
            dataKey = dataKey,
            data = data
        )
    }

    override suspend fun getSegmentedDataByIds(
        segmentKey: String,
        dataKeys: List<String>
    ): Result<Map<String, Any>> = safeResult {
        database.getSegmentedDataByIds(segmentKey, dataKeys)
            ?: throw DataNotFoundException("SegmentedData for segment '$segmentKey' and ids $dataKeys")
    }

    override suspend fun deleteSegmentedData(
        segmentKey: String,
        dataKey: String
    ): Result<Unit> = safeResult {
        database.deleteSegmentedData(
            segmentKey = segmentKey,
            dataKey = dataKey
        )
    }

    override suspend fun deleteSegmentedDataByIds(
        segmentKey: String,
        dataKeys: List<String>
    ): Result<Unit> = safeResult {
        database.deleteSegmentedDataByIds(segmentKey, dataKeys)
    }

    override suspend fun wipeSegmentedData(
        segmentKey: String
    ): Result<Unit> = safeResult {
        database.wipeSegmentedData(segmentKey)
    }

    override suspend fun saveFile(
        fileName: String,
        data: ByteArray
    ): Result<Unit> = safeResult {
        require(fileName.isNotBlank()) { "fileName is blank, there is no file to write" }
        fileSystem.saveFile(
            fileName = fileName,
            data = data
        )
    }

    override suspend fun getFile(
        fileName: String
    ): Result<ByteArray?> = safeResult {
        fileSystem.getFile(fileName)
    }

    override suspend fun getFileStreaming(
        fileName: String
    ): Result<Flow<ByteArray>?> = safeResult {
        fileSystem.getFileStreaming(fileName)
    }

    override suspend fun getFilePlatformFile(
        fileName: String
    ): Result<PlatformFile?> = safeResult {
        fileSystem.getFilePlatformFile(fileName)
    }

    override suspend fun deleteFile(
        fileName: String
    ): Result<Unit> = safeResult {
        if (!fileSystem.fileExists(fileName)) throw NoSuchElementException("File not found: '$fileName'")
        fileSystem.deleteFile(fileName)
    }

    override suspend fun listFiles(
        directory: String
    ): Result<List<String>> = safeResult {
        fileSystem.listFiles(directory)?.sorted() ?: throw DirNotFoundException(directory)
    }

    override suspend fun fileExists(
        fileName: String
    ): Result<Boolean> = safeResult {
        fileSystem.fileExists(fileName)
    }
}