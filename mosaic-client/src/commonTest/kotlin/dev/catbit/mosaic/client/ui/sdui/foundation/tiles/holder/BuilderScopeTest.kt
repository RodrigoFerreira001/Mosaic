package dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder

import dev.catbit.mosaic.client.logger.Level
import dev.catbit.mosaic.client.logger.MosaicLogger
import dev.catbit.mosaic.client.test.support.ScriptedEvent
import dev.catbit.mosaic.client.test.support.TestScreen
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.scriptedEvents
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastData
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.test.testCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class BuilderScopeTest {

    @Serializable
    private data class Profile(@SerialName("name") val name: String, @SerialName("age") val age: Int)

    @BeforeTest
    fun useATestMainDispatcher() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun restoreTheMainDispatcher() {
        Dispatchers.resetMain()
    }

    private fun building(onBuild: BuilderScope.(ScriptedEvent) -> Unit) = TestScreen(
        initialTiles = listOf(checkbox("host", events = listOf(ScriptedEvent("built")))),
        eventDefinitions = listOf(scriptedEvents(onBuild = onBuild))
    )

    @Test
    fun dataDecodesIntoATypedValue() = testCase {
        val ana = given { Profile("Ana", 30) }

        val decoded = given { mutableListOf<Any?>() }

        whenever {
            building {
                val good = mapOf("name" to "Ana", "age" to 30)
                decoded += decode<Profile>(good)
                decoded += decode(Profile.serializer(), good)
                decoded += decodeOrNull<Profile>(good)
                decoded += decodeOrNull<Profile>(mapOf("name" to "Ana"))
                decoded += decodeOrNull<Profile>(null)
                decoded += runCatching { decode<Profile>(mapOf("age" to "thirty")) }.exceptionOrNull()?.let { "failed" }
            }
        }

        then { assertEquals<List<Any?>>(listOf(ana, ana, ana, null, null, "failed"), decoded) }
    }

    @Test
    fun holdersAreBuiltForEveryChildAndForNoChildren() = testCase {
        val built = given { mutableListOf<List<String>>() }

        whenever {
            building { event ->
                if (event.id != "built") return@building
                built += listOf<TileSchema>(column("a"), checkbox("b")).buildTileHolders().map { it.id }
                built += (null as List<TileSchema>?).buildTileHolders().map { it.id }
                built += listOf<EventSchema>(ScriptedEvent("e")).buildEventHolders().map { it.id }
                built += (null as List<EventSchema>?).buildEventHolders().map { it.id }
                built += listOf(buildTileHolder(checkbox("one")).id, buildEventHolder(ScriptedEvent("two")).id)
            }
        }

        then { assertEquals(listOf(listOf("a", "b"), emptyList(), listOf("e"), emptyList(), listOf("one", "two")), built) }
    }

    @Test
    fun aHolderReactingToATileEventBuildsThroughTheSameScope() = testCase {
        val built = given { mutableListOf<List<String>>() }

        whenever {
            building { event ->
                if (event.id != "built") return@building
                with(TileEventScope(this)) {
                    built += listOf<TileSchema>(column("a"), checkbox("b")).buildTileHolders().map { it.id }
                    built += listOf<EventSchema>(ScriptedEvent("e")).buildEventHolders().map { it.id }
                    built += listOf(buildTileHolder(checkbox("one")).id, buildEventHolder(ScriptedEvent("two")).id)
                }
            }
        }

        then { assertEquals(listOf(listOf("a", "b"), listOf("e"), listOf("one", "two")), built) }
    }

    @Test
    fun dependenciesComeFromTheScreenScope() = testCase {
        var logger: MosaicLogger? = null

        var present: MosaicLogger? = null

        var absent: ScreenTilesBroadcastData? = null

        var resolved = false

        var byClass: List<Any?> = emptyList()

        val screen = whenever {
            building {
                logger = get()
                present = getOrNull()
                absent = getOrNull()
                byClass = listOf(get(MosaicLogger::class), getOrNull(MosaicLogger::class), getOrNull(ScreenTilesBroadcastData::class))
                resolved = true
            }
        }

        then {
            assertTrue(resolved)
            assertEquals(listOf(screen.logger, screen.logger, null), byClass)
            assertSame(screen.logger, logger)
            assertSame(screen.logger, present)
            assertNull(absent)
        }
    }

    @Test
    fun logsGoToTheAppLoggerWithADefaultErrorTag() = testCase {
        val screen = whenever {
            building {
                log(Level.WARNING, "careful")
                logError(throwable = IllegalStateException("broken"))
                logError(tag = "Custom", throwable = IllegalStateException("again"))
            }
        }

        then {
            assertTrue(Level.WARNING to "careful" in screen.logger.messages, screen.logger.messages.toString())
            val (first, second) = screen.logger.errors
            assertTrue(first.startsWith("MosaicCommonError: ") && "broken" in first, first)
            assertTrue(second.startsWith("Custom: ") && "again" in second, second)
        }
    }
}
