package dev.catbit.mosaic.client.device

import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread

/** An HTTP server on the device itself, which the app and the system reach through the real network stack. */
class DeviceServer(private val answers: Map<String, ByteArray>) : AutoCloseable {
    private val socket = ServerSocket(0, 50, InetAddress.getByName("127.0.0.1"))

    val url = "http://127.0.0.1:${socket.localPort}"

    init {
        thread(isDaemon = true) {
            while (!socket.isClosed) runCatching { socket.accept() }.onSuccess { client -> thread(isDaemon = true) { client.use(::answer) } }
        }
    }

    private fun answer(client: Socket) {
        val request = client.getInputStream().bufferedReader()
        val path = request.readLine().orEmpty().split(' ').getOrNull(1)?.substringBefore('?')
        while (!request.readLine().isNullOrEmpty()) Unit
        val body = answers[path]
        val status = if (body == null) "404 Not Found" else "200 OK"
        val type = if (path.orEmpty().substringAfterLast('/').contains('.')) "application/octet-stream" else "application/json"
        client.getOutputStream().run {
            write("HTTP/1.1 $status\r\nContent-Type: $type\r\nContent-Length: ${body?.size ?: 0}\r\nConnection: close\r\n\r\n".encodeToByteArray())
            body?.let(::write)
            flush()
        }
    }

    override fun close() = socket.close()
}
