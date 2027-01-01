package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.file

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.implementations.event.events.data.failingStorage
import dev.catbit.mosaic.core.data.schemas.event.events.file.FileOutputType
import dev.catbit.mosaic.core.data.schemas.event.events.file.GetFileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.test.assertSameBytes
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.readBytes
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.test.Test

class GetFileEventTest : PlatformUiTest() {

    private val dir = freshDirectory()
    private val children = outcomes().toPersistentList()

    private fun get(fileName: String, outputType: FileOutputType) = GetFileEventSchema("get", EventTriggers.onClick(), children, fileName, outputType)

    @Test
    fun byDefaultTheContentComesAsAByteArray() = eventTest(storage = true) { harness ->
        given { harness.save("$dir/a.txt" to "olá") }

        whenever { harness.runToEnd(GetFileEventSchema("get", EventTriggers.onClick(), children, "/$dir\\a.txt"), data = "ignored") }

        then {
            assertContentEquals("olá".encodeToByteArray(), assertIs<ByteArray>(harness.dataOf("onSuccess")))
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun flowOfBytesStreamsTheContentInChunks() = eventTest(storage = true) { harness ->
        val content = given { ByteArray(200_000) { (it % 251).toByte() } }

        given { harness.files.saveFile("$dir/big.bin", content) }

        whenever { harness.runToEnd(get("$dir/big.bin", FileOutputType.FlowOfBytes)) }

        then {
            val chunks = assertIs<Flow<*>>(harness.dataOf("onSuccess")).toList().map { assertIs<ByteArray>(it) }
            assertTrue(chunks.size > 1, "${chunks.size} chunks")
            assertSameBytes(content, chunks.fold(ByteArray(0)) { all, chunk -> all + chunk })
        }
    }

    @Test
    fun platformFileIsAHandleToTheStoredFile() = eventTest(storage = true) { harness ->
        given { harness.save("$dir/a.txt" to "a") }

        whenever { harness.runToEnd(get("$dir/a.txt", FileOutputType.PlatformFile)) }

        then { assertEquals("a", assertIs<PlatformFile>(harness.dataOf("onSuccess")).readBytes().decodeToString()) }
    }

    @Test
    fun mapObjectDecodesAJsonObject() = eventTest(storage = true) { harness ->
        given { harness.save("$dir/a.json" to """{"name":"Ana","age":30,"tags":["x",null],"nested":{"ok":true}}""") }

        whenever { harness.runToEnd(get("$dir/a.json", FileOutputType.MapObject)) }

        then {
            assertEquals<Any?>(
                mapOf("name" to "Ana", "age" to 30, "tags" to listOf("x", null), "nested" to mapOf("ok" to true)),
                harness.dataOf("onSuccess")
            )
        }
    }

    @Test
    fun mapObjectOfAnythingButAJsonObjectFails() = eventTest(storage = true) { harness ->
        whenever {
            listOf("not json", "[1,2]", "").forEachIndexed { index, content ->
                harness.save("$dir/$index.json" to content)
                harness.runToEnd(get("$dir/$index.json", FileOutputType.MapObject))
            }
        }

        then {
            assertEquals(List(3) { "onFailure" }, harness.ran)
            harness.received.forEach { (_, failure) -> assertIs<Throwable>(failure) }
            assertEquals(3, harness.screen.logger.errors.size)
        }
    }

    @Test
    fun base64EncodesTheContent() = eventTest(storage = true) { harness ->
        given { harness.files.saveFile("$dir/a.bin", byteArrayOf(-1, 0, 62, 127, 5)) }

        whenever { harness.runToEnd(get("$dir/a.bin", FileOutputType.Base64)) }

        then { assertEquals<Any?>("/wA+fwU=", harness.dataOf("onSuccess")) }
    }

    @Test
    fun aMissingFileFailsWithANoSuchElementExceptionInEveryShape() = eventTest(storage = true) { harness ->
        whenever { FileOutputType.entries.forEach { harness.runToEnd(get("$dir/none", it)) } }

        then {
            assertEquals(FileOutputType.entries.map { "onFailure" }, harness.ran)
            harness.received.forEach { (_, failure) ->
                assertEquals("File not found: '$dir/none'", assertIs<NoSuchElementException>(failure).message, "$failure")
            }
            assertEquals(FileOutputType.entries.size, harness.screen.logger.errors.size)
            harness.screen.logger.errors.forEach { assertTrue(it.startsWith("GetFileEventRunner"), it) }
        }
    }

    @Test
    fun aReadThatFailsFiresOnFailureWithTheErrorInEveryShape() = eventTest(additionalModule = failingStorage) { harness ->
        whenever { FileOutputType.entries.forEach { harness.runToEnd(get("a", it)) } }

        then {
            assertEquals(
                listOf("getFile", "getFileStreaming", "getFilePlatformFile", "getFile", "getFile"),
                harness.received.map { (_, failure) -> assertIs<UnsupportedOperationException>(failure).message }
            )
            assertEquals(FileOutputType.entries.map { "onFailure" }, harness.ran)
        }
    }
}
