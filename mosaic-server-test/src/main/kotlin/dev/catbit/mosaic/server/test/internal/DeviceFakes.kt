package dev.catbit.mosaic.server.test.internal

import androidx.room3.Room
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import dev.catbit.mosaic.client.data.data_sources.database.MosaicRoomDatabase
import dev.catbit.mosaic.client.data.data_sources.database.MosaicRoomDatabaseConstructor
import dev.catbit.mosaic.client.data.data_sources.file_system.MosaicFileSystem
import dev.catbit.mosaic.client.data.data_sources.file_system.MosaicFileSystemImpl
import dev.catbit.mosaic.client.ui.sdui.foundation.camera.CameraManager
import dev.catbit.mosaic.client.ui.sdui.foundation.permission.PermissionManager
import dev.catbit.mosaic.client.ui.sdui.foundation.permission.PermissionResult
import dev.catbit.mosaic.core.data.schemas.event.events.security.RequestPermissionEventSchema.Permissions
import dev.catbit.mosaic.server.test.DeviceResources
import io.github.vinceglb.filekit.PlatformFile
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import javax.imageio.ImageIO
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach

internal class ResourcesState(initial: DeviceResources) {
    @Volatile var resources: DeviceResources = initial
}

internal class TestPermissionManager(private val state: ResourcesState) : PermissionManager {
    override suspend fun requestPermissions(permissions: List<Permissions>): PermissionResult =
        if (permissions.any { it in state.resources.deniedPermissions }) PermissionResult.Denied else PermissionResult.Granted
}

internal class TestCameraManager(private val state: ResourcesState) : CameraManager {
    override suspend fun takePicture(): ByteArray {
        val resources = state.resources
        if (!resources.cameraAvailable) throw IllegalStateException("No camera available on this device (simulated)")
        return resources.cameraImage ?: defaultImage
    }

    private val defaultImage: ByteArray by lazy {
        val image = BufferedImage(4, 4, BufferedImage.TYPE_INT_RGB)
        ByteArrayOutputStream().use { ImageIO.write(image, "png", it); it.toByteArray() }
    }
}

internal fun diskFull(): Nothing = throw IOException("No space left on device (simulated disk quota)")

/** The real [MosaicFileSystemImpl], charging every write against the session's disk quota. */
internal class QuotaFileSystem(
    private val storageRoot: File,
    private val filesRoot: File,
    private val state: ResourcesState,
    private val delegate: MosaicFileSystem = MosaicFileSystemImpl()
) : MosaicFileSystem by delegate {

    private fun used(): Long = storageRoot.walkBottomUp().filter { it.isFile }.sumOf { it.length() }

    private fun sizeOf(fileName: String): Long =
        File(filesRoot, fileName.replace('\\', '/').trimStart('/')).takeIf { it.isFile }?.length() ?: 0

    override suspend fun saveFile(fileName: String, data: ByteArray) {
        state.resources.diskQuotaBytes?.let { quota ->
            if (used() - sizeOf(fileName) + data.size > quota) diskFull()
        }
        delegate.saveFile(fileName, data)
    }

    override suspend fun saveFileStreaming(fileName: String, data: Flow<ByteArray>) {
        val quota = state.resources.diskQuotaBytes ?: return delegate.saveFileStreaming(fileName, data)
        val available = quota - (used() - sizeOf(fileName))
        var written = 0L
        try {
            delegate.saveFileStreaming(
                fileName,
                data.onEach { chunk ->
                    written += chunk.size
                    if (written > available) diskFull()
                }
            )
        } catch (error: Throwable) {
            runCatching { delegate.deleteFile(fileName) }
            throw error
        }
    }

    override suspend fun getFilePlatformFile(fileName: String): PlatformFile? = delegate.getFilePlatformFile(fileName)
}

/** Opens the client's Room database inside the session's storage, with the disk quota left when it opens. */
internal class SessionDatabase(
    private val path: File,
    private val storageRoot: File,
    private val state: ResourcesState
) {
    @Volatile private var opened: MosaicRoomDatabase? = null

    fun open(): MosaicRoomDatabase {
        path.parentFile.mkdirs()
        val quota = state.resources.diskQuotaBytes
        val driver = if (quota == null) BundledSQLiteDriver() else QuotaDriver(BundledSQLiteDriver(), storageRoot, quota)
        return Room.databaseBuilder<MosaicRoomDatabase>(name = path.absolutePath, factory = { MosaicRoomDatabaseConstructor.initialize() })
            .setDriver(driver)
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
            .also { opened = it }
    }

    fun close() {
        opened?.close()
        opened = null
    }
}

private class QuotaDriver(
    private val delegate: SQLiteDriver,
    private val storageRoot: File,
    private val quota: Long
) : SQLiteDriver by delegate {

    override fun open(fileName: String): SQLiteConnection {
        val connection = delegate.open(fileName)
        val usedByOthers = storageRoot.walkBottomUp().filter { it.isFile && !it.path.startsWith(fileName) }.sumOf { it.length() }
        val pages = ((quota - usedByOthers).coerceAtLeast(PAGE_SIZE) / PAGE_SIZE).coerceAtLeast(1)
        connection.execSQL("PRAGMA max_page_count = $pages")
        return connection
    }

    private companion object {
        const val PAGE_SIZE = 4096L
    }
}
