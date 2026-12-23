@file:OptIn(ExperimentalWasmJsInterop::class)

package dev.catbit.mosaic.client.test.support

import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.core.module.Module
import org.koin.dsl.module
import kotlin.io.encoding.Base64

@JsFun("""() => {
    const server = window.__mosaicTransfers = { original: window.XMLHttpRequest, sent: [], answer: null };
    window.XMLHttpRequest = class {
        constructor() { this.upload = {}; this.headers = {}; this.status = 0; this.statusText = ''; }
        open(method, url) { this.method = method; this.url = url; }
        setRequestHeader(name, value) { this.headers[name] = value; }
        getResponseHeader(name) { return name.toLowerCase() === 'content-type' ? server.answer.contentType : null; }
        send(body) {
            const answer = server.answer;
            const text = typeof body === 'string' ? Promise.resolve(body) : body ? body.text() : Promise.resolve(null);
            text.then((sent) => {
                server.sent.push([this.method, this.url, Object.entries(this.headers).flat().join('\n'), sent, String(this.timeout)]);
                if (!answer) return;
                if (this.upload.onprogress && sent) this.upload.onprogress({ lengthComputable: true, loaded: sent.length, total: sent.length });
                this.status = answer.status;
                this.response = answer.body.slice().buffer;
                const total = answer.body.length;
                if (this.onprogress && total) this.onprogress({ lengthComputable: true, loaded: total, total });
                this.onload();
            });
        }
    };
}""")
private external fun replaceXhr()

@JsFun("() => { window.XMLHttpRequest = window.__mosaicTransfers.original; }")
private external fun restoreXhr()

@JsFun("""(status, contentType, base64) => {
    window.__mosaicTransfers.answer = { status, contentType, body: Uint8Array.from(atob(base64), (c) => c.charCodeAt(0)) };
}""")
private external fun answerXhr(status: Int, contentType: String?, base64: String)

@JsFun("() => { window.__mosaicTransfers.answer = null; }")
private external fun holdXhr()

@JsFun("() => window.__mosaicTransfers.sent.length")
private external fun sentCount(): Int

@JsFun("(index, part) => window.__mosaicTransfers.sent[index][part]")
private external fun sentPart(index: Int, part: Int): String?

actual fun transferServer(): TransferServer = XhrTransferServer()

private class XhrTransferServer : TransferServer {
    override val transfers: List<Transfer>
        get() = List(sentCount()) { index ->
            Transfer(
                method = sentPart(index, 0).orEmpty(),
                url = sentPart(index, 1).orEmpty(),
                headers = sentPart(index, 2).orEmpty().split('\n').chunked(2).filter { it.size == 2 }.associate { (name, value) -> name to value },
                body = sentPart(index, 3),
                timeoutMillis = sentPart(index, 4)?.toLong()
            )
        }

    override val module: Module = module { }

    init {
        replaceXhr()
        respond()
    }

    override fun respond(status: Int, contentType: String?, body: ByteArray) = answerXhr(status, contentType, Base64.encode(body))

    override fun hold() = holdXhr()

    // The browser hands the request over on its own event loop, which virtual time does not turn.
    override suspend fun awaitTransfer() = withContext(Dispatchers.Default) {
        while (sentCount() == 0) delay(5)
    }

    override fun close() = restoreXhr()
}
