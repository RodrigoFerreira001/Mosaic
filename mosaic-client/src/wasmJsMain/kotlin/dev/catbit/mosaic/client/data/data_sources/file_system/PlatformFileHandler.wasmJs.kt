@file:OptIn(ExperimentalWasmJsInterop::class)

package dev.catbit.mosaic.client.data.data_sources.file_system

import io.github.vinceglb.filekit.BrowserFile
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.WebFile
import kotlin.js.JsArray
import kotlin.js.JsString
import kotlin.js.Promise
import kotlinx.coroutines.await
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.khronos.webgl.Int8Array
import org.khronos.webgl.toByteArray
import org.khronos.webgl.toInt8Array

internal val opfsClient: JsAny by lazy { createOpfsClient() }

actual object PlatformFileHandler {

    private const val STREAM_CHUNK_SIZE = 64 * 1024

    private val client: JsAny get() = opfsClient

    private val rootName = StorageLayout.filesRootPath

    private fun inRoot(path: String) = if (path.isEmpty()) rootName else "$rootName/$path"

    actual suspend fun saveFile(fileName: String, data: ByteArray) {
        val handleId = clientWriteOpen(client, inRoot(fileName)).await<JsAny?>()?.let(::getHandleId) ?: return
        try {
            clientWriteChunk(client, handleId, data.toInt8Array()).await<JsAny?>()
        } finally {
            clientWriteClose(client, handleId).await<JsAny?>()
        }
    }

    actual suspend fun getFile(fileName: String): ByteArray? =
        runCatching {
            val chunks = mutableListOf<ByteArray>()
            getFileStreaming(fileName)?.collectInto(chunks) ?: return@runCatching null
            concat(chunks)
        }.getOrNull()

    actual suspend fun getFilePlatformFile(fileName: String): PlatformFile? =
        runCatching {
            val result = clientGetFile(client, inRoot(fileName)).await<JsAny?>() ?: return@runCatching null
            if (isNotFound(result)) return@runCatching null
            val browserFile = getBrowserFileFromResult(result)?.unsafeCast<BrowserFile>() ?: return@runCatching null
            PlatformFile(WebFile.FileWrapper(file = browserFile, path = null, parent = null))
        }.getOrNull()

    actual suspend fun listFiles(directory: String): List<String>? =
        runCatching {
            val result = clientList(client, inRoot(directory)).await<JsAny?>() ?: return@runCatching null
            if (isNotFound(result)) return@runCatching if (directory.isEmpty()) emptyList() else null
            val files = getFilesFromResult(result)
            List(files.length) { index -> files[index].toString().removePrefix("$rootName/") }
        }.getOrNull()

    actual suspend fun deleteFile(fileName: String) {
        try {
            clientDelete(client, inRoot(fileName)).await<JsAny?>()
        } catch (e: Exception) {
            // The browser refuses to delete what is not there, which the other platforms take as done.
            if (fileExists(fileName) || listFiles(fileName) != null) throw e
        }
    }

    actual suspend fun fileExists(fileName: String): Boolean =
        runCatching {
            val result = clientExists(client, inRoot(fileName)).await<JsAny?>() ?: return@runCatching false
            isExists(result)
        }.getOrDefault(false)

    actual suspend fun saveFileStreaming(fileName: String, data: Flow<ByteArray>) {
        val openResult = clientWriteOpen(client, inRoot(fileName)).await<JsAny?>()
            ?: error("Failed to open OPFS file for writing: $fileName")
        val handleId = getHandleId(openResult)
        try {
            data.collect { chunk ->
                clientWriteChunk(client, handleId, chunk.toInt8Array()).await<JsAny?>()
            }
        } finally {
            clientWriteClose(client, handleId).await<JsAny?>()
        }
    }

    actual suspend fun getFileStreaming(fileName: String): Flow<ByteArray>? {
        val openResult = clientReadOpen(client, inRoot(fileName)).await<JsAny?>() ?: return null
        if (isNotFound(openResult)) return null
        val handleId = getHandleId(openResult)

        return flow {
            try {
                var done = false
                while (!done) {
                    val chunkResult = clientReadChunk(client, handleId, STREAM_CHUNK_SIZE).await<JsAny?>()
                        ?: break
                    val buffer = getBufferFromResult(chunkResult)
                    val bytes = buffer?.unsafeCast<Int8Array>()?.toByteArray()
                    if (bytes != null && bytes.isNotEmpty()) emit(bytes)
                    done = isDone(chunkResult)
                }
            } finally {
                clientReadClose(client, handleId).await<JsAny?>()
            }
        }
    }

    private suspend fun Flow<ByteArray>.collectInto(destination: MutableList<ByteArray>) {
        collect { chunk -> destination.add(chunk) }
    }

    private fun concat(chunks: List<ByteArray>): ByteArray {
        val result = ByteArray(chunks.sumOf { it.size })
        var offset = 0
        for (chunk in chunks) {
            chunk.copyInto(result, offset)
            offset += chunk.size
        }
        return result
    }
}

@JsFun("""() => {
    const pending = new Map();
    let nextId = 0;
    const worker = new Worker(new URL("@catbit.dev/opfs-wasm-worker/worker.js", import.meta.url));

    worker.onmessage = (e) => {
        const { id, data, error } = e.data;
        const cb = pending.get(id);
        if (cb) { pending.delete(id); cb(data, error); }
    };

    function call(cmd, extra, transfer) {
        return new Promise((resolve, reject) => {
            const id = nextId++;
            pending.set(id, (data, err) => err ? reject(new Error(err)) : resolve(data));
            worker.postMessage({ id, data: { cmd, ...extra } }, transfer ?? []);
        });
    }

    return {
        writeOpen: (fileName) => call('writeOpen', { fileName }),
        writeChunk: (handleId, int8Array) => call(
            'writeChunk',
            { handleId, buffer: int8Array },
            [int8Array.buffer]
        ),
        writeClose: (handleId) => call('writeClose', { handleId }),
        readOpen: (fileName) => call('readOpen', { fileName }),
        readChunk: (handleId, chunkSize) => call('readChunk', { handleId, chunkSize }),
        readClose: (handleId) => call('readClose', { handleId }),
        getFile: (fileName) => call('getFile', { fileName }),
        exists: (fileName) => call('exists', { fileName }),
        delete: (fileName) => call('delete', { fileName }),
        list: (directory) => call('list', { directory }),
    };
}""")
private external fun createOpfsClient(): JsAny

@JsFun("(client, fileName) => client.writeOpen(fileName)")
private external fun clientWriteOpen(client: JsAny, fileName: String): Promise<JsAny?>

@JsFun("(client, handleId, int8Array) => client.writeChunk(handleId, int8Array)")
private external fun clientWriteChunk(client: JsAny, handleId: Int, buffer: Int8Array): Promise<JsAny?>

@JsFun("(client, handleId) => client.writeClose(handleId)")
private external fun clientWriteClose(client: JsAny, handleId: Int): Promise<JsAny?>

@JsFun("(client, fileName) => client.readOpen(fileName)")
private external fun clientReadOpen(client: JsAny, fileName: String): Promise<JsAny?>

@JsFun("(client, handleId, chunkSize) => client.readChunk(handleId, chunkSize)")
private external fun clientReadChunk(client: JsAny, handleId: Int, chunkSize: Int): Promise<JsAny?>

@JsFun("(client, handleId) => client.readClose(handleId)")
private external fun clientReadClose(client: JsAny, handleId: Int): Promise<JsAny?>

@JsFun("(client, fileName) => client.getFile(fileName)")
private external fun clientGetFile(client: JsAny, fileName: String): Promise<JsAny?>

@JsFun("(client, fileName) => client.exists(fileName)")
private external fun clientExists(client: JsAny, fileName: String): Promise<JsAny?>

@JsFun("(client, fileName) => client.delete(fileName)")
private external fun clientDelete(client: JsAny, fileName: String): Promise<JsAny?>

@JsFun("(client, directory) => client.list(directory)")
private external fun clientList(client: JsAny, directory: String): Promise<JsAny?>

@JsFun("(result) => result?.files ?? []")
private external fun getFilesFromResult(result: JsAny): JsArray<JsString>

@JsFun("(result) => result?.buffer ?? null")
private external fun getBufferFromResult(result: JsAny): JsAny?

@JsFun("(result) => result?.file ?? null")
private external fun getBrowserFileFromResult(result: JsAny): JsAny?

@JsFun("(result) => result?.handleId ?? -1")
private external fun getHandleId(result: JsAny): Int

@JsFun("(result) => result?.notFound === true")
private external fun isNotFound(result: JsAny): Boolean

@JsFun("(result) => result?.done === true")
private external fun isDone(result: JsAny): Boolean

@JsFun("(result) => result?.exists === true")
private external fun isExists(result: JsAny): Boolean


@JsFun("(result) => result?.size ?? -1")
private external fun getSize(result: JsAny): Double

private class WasmStorageBackend : StorageBackend {

    private val client get() = opfsClient

    override suspend fun list(path: String): List<StorageEntry>? {
        val result = clientList(client, path).await<JsAny?>() ?: return null
        if (isNotFound(result)) return null
        val names = getFilesFromResult(result)
        val prefix = if (path.isEmpty()) "" else "$path/"
        return List(names.length) { index -> StorageEntry(names[index].toString().removePrefix(prefix), isDirectory = false) }
    }

    override suspend fun exists(path: String): Boolean {
        val result = clientExists(client, path).await<JsAny?>() ?: return false
        return isExists(result)
    }

    override suspend fun size(path: String): Long? {
        val opened = clientReadOpen(client, path).await<JsAny?>() ?: return null
        if (isNotFound(opened)) return null
        val handleId = getHandleId(opened)
        val size = getSize(opened).toLong()
        clientReadClose(client, handleId).await<JsAny?>()
        return size
    }

    override suspend fun rename(from: String, to: String) = false

    override suspend fun copyFile(from: String, to: String) {
        val opened = clientReadOpen(client, from).await<JsAny?>()
        check(opened != null && !isNotFound(opened)) { "'$from' cannot be read" }
        val readHandle = getHandleId(opened)
        val writeHandle = getHandleId(clientWriteOpen(client, to).await<JsAny?>() ?: error("'$to' cannot be written"))
        try {
            var done = false
            while (!done) {
                val chunk = clientReadChunk(client, readHandle, COPY_CHUNK_SIZE).await<JsAny?>() ?: break
                val bytes = getBufferFromResult(chunk)?.unsafeCast<Int8Array>()?.toByteArray()
                if (bytes != null && bytes.isNotEmpty()) clientWriteChunk(client, writeHandle, bytes.toInt8Array()).await<JsAny?>()
                done = isDone(chunk)
            }
        } finally {
            clientWriteClose(client, writeHandle).await<JsAny?>()
            clientReadClose(client, readHandle).await<JsAny?>()
        }
    }

    override suspend fun delete(path: String) {
        runCatching { clientDelete(client, path).await<JsAny?>() }
    }

    override suspend fun createDirectories(path: String) = Unit

    override suspend fun writeEmptyFile(path: String) {
        val handleId = getHandleId(clientWriteOpen(client, path).await<JsAny?>() ?: error("'$path' cannot be written"))
        clientWriteClose(client, handleId).await<JsAny?>()
    }

    override fun join(parent: String, child: String) = if (parent.isEmpty()) child else "$parent/$child"

    private companion object {
        const val COPY_CHUNK_SIZE = 64 * 1024
    }
}

internal actual fun createStorageBackend(): StorageBackend = WasmStorageBackend()
