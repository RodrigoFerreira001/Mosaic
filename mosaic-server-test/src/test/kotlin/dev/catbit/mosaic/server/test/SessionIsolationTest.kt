package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.builders.data.UpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.inlineUpdateData
import dev.catbit.mosaic.server.builder.data.plainDataBase
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import io.github.vinceglb.filekit.filesDir
import io.github.vinceglb.filekit.path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SessionIsolationTest {

    private fun server() = lambdaServer {
        graph { graphOf("home") }
        screen("home") {
            screenOf("home") {
                SimpleText(id = "title", text = "Hello")
                Button(
                    id = "remember",
                    text = "Remember",
                    events = { SAVE_EVENT() }
                )
            }
        }
    }

    @Test
    fun `a session's saved data does not leak into the next session`() = testCase {
        given {
            mosaicTest(server()) {
                start()
                seedCheck()
                tile("remember").click()
                waitForIdle()
                assertEquals("Ada", savedPlainData("user"))
            }
        }
        var saved: Any? = "never read"

        whenever {
            mosaicTest(server()) {
                start()
                saved = savedPlainData("user")
            }
        }

        then { assertNull(saved) }
    }

    @Test
    fun `a session that fails is still closed and the next session runs normally`() = testCase {
        given {
            val failure = failureOf {
                mosaicTest(server()) {
                    start()
                    tile("nowhere").assertVisible()
                }
            }
            assertTrue("nowhere" in assertIs<AssertionError>(failure).message.orEmpty(), failure.message)
        }
        var requested = 0

        whenever {
            mosaicTest(server()) {
                start()
                tile("title").assertVisible()
                requested = requests.all.size
            }
        }

        then { assertEquals(3, requested) }
    }

    @Test
    fun `each session runs under its own application id and storage`() = testCase {
        val roots = given { mutableListOf<String>() }

        whenever {
            repeat(2) {
                mosaicTest(server()) {
                    start()
                    roots += io.github.vinceglb.filekit.FileKit.filesDir.path
                }
            }
        }

        then {
            assertTrue(roots[0] != roots[1], roots.toString())
            roots.forEach { assertTrue(!java.io.File(it).exists(), "$it was not deleted") }
        }
    }

    private fun MosaicTestSession.seedCheck() = assertNull(savedPlainData("user"))
}

private fun dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope.SAVE_EVENT() = UpdateData(
    trigger = EventTriggers.onClick(),
    updates = { update(dataSource = plainDataBase(), updateData = inlineUpdateData("user" to "Ada")) }
)
