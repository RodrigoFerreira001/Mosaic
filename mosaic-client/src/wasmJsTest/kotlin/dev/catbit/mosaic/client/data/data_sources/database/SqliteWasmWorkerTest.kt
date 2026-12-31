@file:OptIn(ExperimentalWasmJsInterop::class)

package dev.catbit.mosaic.client.data.data_sources.database

import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.w3c.dom.MessageEvent
import org.w3c.dom.Worker
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

private fun sqliteWorker(): Worker =
    js("""new Worker(new URL("@catbit.dev/sqlite-wasm-worker/worker.js", import.meta.url))""")

private fun openRequest(id: Int, fileName: String): JsAny =
    js("({ id: id, data: { cmd: 'open', fileName: fileName } })")

private fun prepareRequest(id: Int, databaseId: Int, sql: String): JsAny =
    js("({ id: id, data: { cmd: 'prepare', databaseId: databaseId, sql: sql } })")

private fun stepRequest(id: Int, statementId: Int): JsAny =
    js("({ id: id, data: { cmd: 'step', statementId: statementId, bindings: [] } })")

private fun closeStatementRequest(id: Int, statementId: Int): JsAny =
    js("({ id: id, data: { cmd: 'close', statementId: statementId, databaseId: null } })")

private fun closeDatabaseRequest(id: Int, databaseId: Int): JsAny =
    js("({ id: id, data: { cmd: 'close', statementId: null, databaseId: databaseId } })")

private fun messageId(message: JsAny): Int = js("message.id")

private fun errorOf(message: JsAny): String? = js("message.error ?? null")

private fun dataField(message: JsAny, name: String): Int = js("message.data[name]")

/**
 * Speaks the worker's protocol as the androidx `WebWorkerSQLiteDriver` does: a request waits for the
 * response with its id, and `close` is one-way.
 */
private class WorkerClient {
    private val worker = sqliteWorker()
    private val pending = mutableMapOf<Int, CompletableDeferred<JsAny>>()
    private var nextId = 0

    init {
        worker.onmessage = { event: MessageEvent ->
            val message = event.data!!
            pending.remove(messageId(message))?.complete(message)
        }
    }

    suspend fun ask(request: (Int) -> JsAny): JsAny {
        val id = nextId++
        val response = CompletableDeferred<JsAny>()
        pending[id] = response
        worker.postMessage(request(id))
        return response.await()
    }

    fun tell(request: (Int) -> JsAny) = worker.postMessage(request(nextId++))

    suspend fun open() = dataField(ask { openRequest(it, "worker-test-${Random.nextLong().toULong()}.db") }, "databaseId")

    fun terminate() = worker.terminate()
}

class SqliteWasmWorkerTest {

    private fun test(block: suspend TestCase<WorkerClient>.() -> Unit) = runTest {
        val client = WorkerClient()
        try {
            testCase(client) { block() }
        } finally {
            client.terminate()
        }
    }

    @Test
    fun theFirstDatabaseIsClosed() = test {
        val databaseId = given { open() }

        given {
            assertEquals(0, databaseId)
            tell { closeDatabaseRequest(it, databaseId) }
        }

        val afterClose = whenever { ask { prepareRequest(it, databaseId, "SELECT 1") } }

        then { assertEquals("Invalid database ID: 0", errorOf(afterClose)) }
    }

    @Test
    fun theFirstStatementIsClosed() = test {
        val databaseId = given { open() }
        val statementId = given { dataField(ask { prepareRequest(it, databaseId, "SELECT 1") }, "statementId") }

        given {
            assertEquals(0, statementId)
            tell { closeStatementRequest(it, statementId) }
        }

        val afterClose = whenever { ask { stepRequest(it, statementId) } }

        then { assertEquals("Invalid statement ID: 0", errorOf(afterClose)) }
    }

    @Test
    fun laterIdsAreClosedToo() = test {
        given { open() }

        val databaseId = given { open() }

        given {
            assertEquals(1, databaseId)
            tell { closeDatabaseRequest(it, databaseId) }
        }

        val afterClose = whenever { ask { prepareRequest(it, databaseId, "SELECT 1") } }

        then { assertEquals("Invalid database ID: 1", errorOf(afterClose)) }
    }
}
