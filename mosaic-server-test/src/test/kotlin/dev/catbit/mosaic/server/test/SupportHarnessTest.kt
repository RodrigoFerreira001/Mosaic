package dev.catbit.mosaic.server.test

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.application.MosaicNavigationConfig
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalScreenTilesBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigationRouteRegistry
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.resources.DrawableResourcesHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.text.simple_text.SimpleTextTileRenderer
import dev.catbit.mosaic.core.data.models.graph.GraphModel
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnLongPressEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.SimpleTextTileSchema
import dev.catbit.mosaic.server.test.support.FakeMosaicRepository
import dev.catbit.mosaic.server.test.support.Recreation
import dev.catbit.mosaic.server.test.support.at
import dev.catbit.mosaic.server.test.support.awaitText
import dev.catbit.mosaic.server.test.support.blueColor
import dev.catbit.mosaic.server.test.support.clickablePixels
import dev.catbit.mosaic.server.test.support.mosaicContent
import dev.catbit.mosaic.server.test.support.recreate
import dev.catbit.mosaic.server.test.support.redColor
import dev.catbit.mosaic.server.test.support.renderTile
import dev.catbit.mosaic.server.test.support.themeColor
import dev.catbit.mosaic.server.test.support.wrapStyle
import dev.catbit.mosaic.test.coroutineTestCase
import dev.catbit.mosaic.test.testCase
import io.github.vinceglb.filekit.PlatformFile
import io.ktor.http.HttpMethod
import kotlinx.collections.immutable.persistentListOf
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.InternalResourceApi
import org.koin.compose.koinInject
import org.koin.core.context.GlobalContext
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNotSame
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SupportHarnessTest {

    @AfterTest
    fun stopApplication() {
        stopKoin()
    }

    private fun text(label: String, events: List<TriggerEventEventSchema>? = null) = SimpleTextTileSchema(
        id = "t_$label", events = events?.let { persistentListOf(*it.toTypedArray()) }, style = StyleSchema.default(),
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        text = label, color = null, typography = null, autoSize = null, fontSize = null, fontStyle = null, fontWeight = null,
        fontFamily = null, letterSpacing = null, textDecoration = null, textAlign = null, lineHeight = null, overflow = null,
        softWrap = null, maxLines = null, minLines = null
    )

    private class Probe(val content: @Composable TileRenderingScope.(SimpleTextTileSchema) -> Unit) : TileRenderer<SimpleTextTileSchema> {
        @Composable
        override fun TileRenderingScope.Render(tileSchema: SimpleTextTileSchema) = content(tileSchema)
    }

    private val redSquare = Probe { tile ->
        Box(Modifier.testTag(tile.id).size(10.dp).background(redColor).clickable { triggerEvent(OnClickEventTrigger) })
    }

    @Test
    fun `a rendered tile sends each trigger to onEvent with the events that listen to it, or none`() = composeTestCase {
        val received = given { mutableListOf<UIEvent>() }
        val listener = given { TriggerEventEventSchema(id = "on_click", trigger = OnClickEventTrigger, events = null, eventId = "x") }
        val other = given { TriggerEventEventSchema(id = "on_long", trigger = OnLongPressEventTrigger, events = null, eventId = "y") }
        val listening = given { text("listening", listOf(listener, other)) }

        given { renderTile(redSquare, listening, onEvent = { received += it }) }

        whenever { onNodeWithTag("t_listening").performClick() }

        then {
            assertEquals<List<UIEvent>>(
                listOf(UIEvent.EventSchemaHolderUIEvent(events = listOf(listener), data = null, originTileId = "t_listening", trigger = OnClickEventTrigger)),
                received
            )
        }
    }

    @Test
    fun `a tile without a listening event still reaches onEvent with an empty list`() = composeTestCase {
        val received = given { mutableListOf<UIEvent>() }

        given { renderTile(redSquare, text("plain"), onEvent = { received += it }) }

        whenever { onNodeWithTag("t_plain").performClick() }

        then { assertEquals<List<UIEvent>>(listOf(UIEvent.EventSchemaHolderUIEvent(emptyList(), null, "t_plain", OnClickEventTrigger)), received) }
    }

    @Test
    fun `the clickable node is captured in pixels and its colors read back in sRGB`() = composeTestCase {
        given { renderTile(redSquare, text("pixels"), density = 2f) }

        val pixels = whenever { clickablePixels() }

        then {
            assertEquals(20 to 20, pixels.width to pixels.height)
            assertEquals(redColor, pixels.at(0, 0))
            assertEquals(redColor, pixels.at(19, 19))
        }
    }

    @Test
    fun `without a density the tile keeps the test's own`() = composeTestCase {
        whenever { renderTile(redSquare, text("plain")) }

        then { assertEquals(10, clickablePixels().width) }
    }

    @Test
    fun `children are drawn by the renderers given for their schema class`() = composeTestCase {
        val parent = given { Probe { Column { RenderChild(text("CHILD")) } } }

        whenever { renderTile(parent, text("parent"), childRenderers = mapOf(SimpleTextTileSchema::class to SimpleTextTileRenderer)) }

        then { onNodeWithText("CHILD").assertExists() }
    }

    private val LocalLabel = compositionLocalOf { "none" }

    @Test
    fun `the broadcast channel and extra composition locals reach the renderer`() = composeTestCase {
        val channel = given { ScreenTilesBroadcastChannel() }

        var seen: ScreenTilesBroadcastChannel? = null

        val probe = given {
            Probe {
                seen = LocalScreenTilesBroadcastChannel.current
                BasicText(LocalLabel.current)
            }
        }

        whenever { renderTile(probe, text("locals"), broadcastChannel = channel, providers = arrayOf(LocalLabel provides "provided")) }

        then {
            onNodeWithText("provided").assertExists()
            assertSame(channel, seen)
        }
    }

    @OptIn(InternalResourceApi::class)
    @Test
    fun `drawables are served through an isolated Koin context`() = composeTestCase {
        val logo = given { DrawableResource("drawable:logo", emptySet()) }

        val probe = given {
            Probe {
                val holder = koinInject<DrawableResourcesHolder>()
                BasicText(if (holder["logo"] === logo && holder["other"] == null) "logo found" else "wrong")
            }
        }

        whenever { renderTile(probe, text("drawables"), drawables = mapOf("logo" to logo)) }

        then {
            onNodeWithText("logo found").assertExists()
            assertNull(GlobalContext.getOrNull())
        }
    }

    @Test
    fun `a Koin module is served through an isolated Koin context`() = composeTestCase {
        val probe = given { Probe { BasicText(koinInject<String>()) } }

        whenever { renderTile(probe, text("koin"), koinModule = module { single { "from the module" } }) }

        then {
            onNodeWithText("from the module").assertExists()
            assertNull(GlobalContext.getOrNull())
        }
    }

    @Test
    fun `the color helpers are what their names say`() = testCase {
        val helpers = whenever { listOf(themeColor { primary }, redColor, blueColor) }

        then { assertEquals(listOf(lightColorScheme().primary, Color(1f, 0f, 0f), Color(0f, 0f, 1f)), helpers) }
    }

    @Test
    fun `the wrap style wraps on both axes`() = testCase {
        val style = whenever { wrapStyle }

        then { assertEquals(StyleSchema(size = SizeSchema(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Wrap)), style) }
    }

    private val graph = GraphModel(
        entries = persistentListOf(
            GraphModel.Entry(
                screenId = "home",
                initialTiles = persistentListOf(text("HOME")),
                initialEvents = persistentListOf(),
                failureTiles = persistentListOf(),
                failureEvents = persistentListOf(),
                deepLinks = emptyList()
            )
        ),
        startEntryId = "home"
    )

    @Test
    fun `a configuration change keeps the ViewModel owner and the application`() = composeTestCase {
        val recreation = given { Recreation(processDeath = false) }
        val holder = given { NavigatorsHolder(NavigationRouteRegistry()) }

        given {
            mosaicContent(recreation, graph, holder, MosaicNavigationConfig())
            awaitText("HOME")
        }

        val owner = given { recreation.ownerOfGeneration() }
        val koin = given { GlobalContext.get() }

        whenever {
            recreate(recreation)
            awaitText("HOME")
        }

        then {
            assertEquals(1, recreation.generation)
            assertTrue(recreation.shown)
            assertNotNull(recreation.saved)
            assertFalse(recreation.killsProcess)
            assertSame(owner, recreation.ownerOfGeneration())
            assertSame(koin, GlobalContext.get())
            assertEquals(listOf("home"), holder.snapshot().root.map { it.screenId })
        }
    }

    @Test
    fun `a process death drops the ViewModels and Koin and starts again from the saved state`() = composeTestCase {
        val recreation = given { Recreation(processDeath = true) }
        val holder = given { NavigatorsHolder(NavigationRouteRegistry()) }

        given {
            mosaicContent(recreation, graph, holder, MosaicNavigationConfig())
            awaitText("HOME")
        }

        val owner = given { recreation.ownerOfGeneration() }
        val koin = given { GlobalContext.get() }

        whenever {
            recreate(recreation)
            awaitText("HOME")
        }

        then {
            assertTrue(recreation.killsProcess)
            assertNotSame(owner, recreation.ownerOfGeneration())
            assertNotSame(koin, GlobalContext.get())
            assertEquals(listOf("home"), holder.snapshot().root.map { it.screenId })
        }
    }

    @Test
    fun `the first generation owner is kept even when the recreation kills the process`() = testCase {
        val recreation = given { Recreation(processDeath = true) }

        val owner = whenever { recreation.ownerOfGeneration() }

        then {
            assertSame(owner, recreation.ownerOfGeneration())
            assertNull(recreation.registry)
            assertNull(recreation.saved)
        }
    }

    @Test
    fun `the fake repository serves its graph and version`() = coroutineTestCase {
        val repository = given { FakeMosaicRepository(graph) }

        val answers = whenever { listOf(repository.getInitialGraph(), repository.getVersion()) }

        then { assertEquals(listOf<Result<*>>(Result.success(graph), Result.success(Unit)), answers) }
    }

    @Test
    fun `the fake repository refuses every other call by name`() = coroutineTestCase {
        val repository = given { FakeMosaicRepository(graph) }
        val file = given { PlatformFile(File("unused")) }
        val calls = given {
            listOf<Pair<String, suspend () -> Result<*>>>(
                "dropCaches" to { repository.dropCaches(true, true, true) },
                "getScreen" to { repository.getScreen("home", null, null, HttpMethod.Get, null, null) },
                "sendHttpRequest" to { repository.sendHttpRequest(null, null, null, HttpMethod.Get, null) },
                "downloadFileToMemory" to { repository.downloadFileToMemory(null, null, null, null, HttpMethod.Get, {}, {}, {}) },
                "downloadFileToDisk" to { repository.downloadFileToDisk(null, null, null, null, HttpMethod.Get, "f", {}, {}, {}) },
                "downloadFile" to { repository.downloadFile(null, null, null, null, HttpMethod.Get, "f", null, {}, {}, {}) },
                "uploadFile" to { repository.uploadFile(null, null, null, HttpMethod.Post, null, file) {} },
                "getPlainData" to { repository.getPlainData("k") },
                "getAllPlainData" to { repository.getAllPlainData() },
                "savePlainData" to { repository.savePlainData("k", 1) },
                "getPlainDataByIds" to { repository.getPlainDataByIds(listOf("k")) },
                "deletePlainData" to { repository.deletePlainData("k") },
                "deletePlainDataByIds" to { repository.deletePlainDataByIds(listOf("k")) },
                "wipePlainData" to { repository.wipePlainData() },
                "getSegmentedData" to { repository.getSegmentedData("s", "k") },
                "getAllSegmentedData" to { repository.getAllSegmentedData("s") },
                "saveSegmentedData" to { repository.saveSegmentedData("s", "k", 1) },
                "getSegmentedDataByIds" to { repository.getSegmentedDataByIds("s", listOf("k")) },
                "deleteSegmentedData" to { repository.deleteSegmentedData("s", "k") },
                "deleteSegmentedDataByIds" to { repository.deleteSegmentedDataByIds("s", listOf("k")) },
                "wipeSegmentedData" to { repository.wipeSegmentedData("s") },
                "saveFile" to { repository.saveFile("f", byteArrayOf()) },
                "getFile" to { repository.getFile("f") },
                "getFileStreaming" to { repository.getFileStreaming("f") },
                "getFilePlatformFile" to { repository.getFilePlatformFile("f") },
                "deleteFile" to { repository.deleteFile("f") },
                "listFiles" to { repository.listFiles("d") },
                "fileExists" to { repository.fileExists("f") }
            )
        }

        forEachCase(calls) { (name, call) ->
            val answer = whenever { call() }

            then { assertEquals(name, assertIs<UnsupportedOperationException>(answer.exceptionOrNull()).message) }
        }
    }
}
