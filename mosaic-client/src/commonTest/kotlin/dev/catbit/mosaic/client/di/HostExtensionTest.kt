package dev.catbit.mosaic.client.di

import androidx.compose.foundation.clickable
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.ScriptedEvent
import dev.catbit.mosaic.client.test.support.TestScreen
import dev.catbit.mosaic.client.test.support.composeTestCase
import dev.catbit.mosaic.client.test.support.scriptedEvents
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.EventTriggerDefinition
import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.client.ui.sdui.foundation.screen.MosaicScreen
import dev.catbit.mosaic.client.ui.sdui.foundation.screen.ScreenBehaviorsHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.graph.ScreenNavKey
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.models.screen.ScreenModel
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.koin.compose.KoinIsolatedContext
import kotlin.test.Test
import kotlin.test.assertEquals

@Serializable
@SerialName("OnBadgeTapped")
object OnBadgeTapped : EventTrigger

@Serializable
@SerialName("HostBadge")
data class BadgeTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>? = null,
    @SerialName("style") override val style: StyleSchema = wrapStyle,
    @SerialName("visibility") override val visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>? = null,
    @SerialName("label") val label: String
) : TileSchema

class BadgeTileHolder(
    override var tile: BadgeTileSchema,
    override val events: MutableList<EventHolder<*>>
) : TileHolder<BadgeTileSchema>() {
    override val id = tile.id
    override val tiles: MutableList<TileHolder<*>>? = null
    override fun getTileSchema() = tile.copy(events = events.immutableMapTo { it.get() })
}

object BadgeTileDefinition : TileDefinition<BadgeTileSchema> {
    override val tileSchemaClass = BadgeTileSchema::class
    override val tileRenderer = object : TileRenderer<BadgeTileSchema> {
        @Composable
        override fun TileRenderingScope.Render(tileSchema: BadgeTileSchema) {
            Text(
                text = tileSchema.label,
                modifier = Modifier.testTag(tileSchema.id).clickable { triggerEvent(OnBadgeTapped) }
            )
        }
    }
    override val tileHolderBuilder = object : TileHolderBuilder<BadgeTileSchema, BadgeTileHolder> {
        override fun BuilderScope.build(tileModel: BadgeTileSchema) =
            BadgeTileHolder(tileModel, tileModel.events.buildEventHolders())
    }
}

object OnBadgeTappedDefinition : EventTriggerDefinition<OnBadgeTapped> {
    override val eventTriggerClass = OnBadgeTapped::class
}

@OptIn(ExperimentalTestApi::class)
class HostExtensionTest : PlatformUiTest() {

    private val badgeJson = """
        {"type":"HostBadge","id":"badge","label":"New",
         "events":[{"type":"Scripted","id":"tapped","trigger":{"type":"OnBadgeTapped"}}],
         "style":${Json.encodeToString(StyleSchema.serializer(), wrapStyle)}}
    """.trimIndent()

    private fun screen(ran: MutableList<String> = mutableListOf()) = TestScreen(
        initialTiles = emptyList(),
        tileDefinitions = listOf(BadgeTileDefinition),
        eventTriggerDefinitions = listOf(OnBadgeTappedDefinition),
        eventDefinitions = listOf(scriptedEvents { ran += it.id })
    )

    @Test
    fun aHostTileAndTriggerAreReadFromTheServerJson() = testCase {
        val tile = whenever { screen().koin.get<MosaicSerializer>().decodeTileFromJsonElement(Json.parseToJsonElement(badgeJson)) }

        then {
            assertEquals(
                BadgeTileSchema(
                    id = "badge",
                    label = "New",
                    events = persistentListOf(ScriptedEvent("tapped", OnBadgeTapped))
                ),
                tile
            )
        }
    }

    @Test
    fun aHostTileIsRenderedByItsRendererAndItsTriggerRunsItsEvents() = composeTestCase {
        val ran = given { mutableListOf<String>() }
        val screen = given { screen(ran) }
        val badge = given { screen.koin.get<MosaicSerializer>().decodeTileFromJsonElement(Json.parseToJsonElement(badgeJson)) }

        given {
            setContent {
                KoinIsolatedContext(screen.application) {
                    MosaicScreen(
                        navigatorId = NavigatorsHolder.ROOT_NAVIGATOR_ID,
                        screenId = "home",
                        navigationData = ScreenNavKey.NavigationData(null),
                        parent = null,
                        stateHolder = screen.holder
                    )
                }
            }
        }

        given { runOnIdle { screen.holder.setState(ScreenBehaviorsHolder.State.Success(ScreenModel(persistentListOf(badge), null, null))) } }

        given { onNodeWithTag("badge").assertTextEquals("New") }

        whenever { onNodeWithTag("badge").performClick() }

        then { runOnIdle { assertEquals(listOf("tapped"), ran) } }
    }
}
