package dev.catbit.mosaic.server.test.snippets

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import dev.catbit.mosaic.client.ui.modifiers.itemTestTag
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.EventDefinition
import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.EventTriggerDefinition
import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunner
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunningScope
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnFailureEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSuccessEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.core.extensions.runSafely
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import dev.catbit.mosaic.core.triggers.BuiltInTriggerRegistry
import dev.catbit.mosaic.core.triggers.FiredTrigger
import dev.catbit.mosaic.core.triggers.NodeKind
import dev.catbit.mosaic.core.triggers.NodeTriggers
import dev.catbit.mosaic.core.triggers.TriggerRegistry
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilder
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.graph.Graph
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.test.MosaicTestOptions
import dev.catbit.mosaic.server.test.assertValid
import dev.catbit.mosaic.server.test.assertValidEventChains
import dev.catbit.mosaic.server.test.lambdaServer
import dev.catbit.mosaic.server.test.mosaicTest
import dev.catbit.mosaic.server.test.support.renderTile
import dev.catbit.mosaic.server.test.support.wrapStyle
import dev.catbit.mosaic.server.test.tree
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertTrue

// region custom/schemas
@Immutable
@Serializable
@SerialName("OnRated")
object OnRatedEventTrigger : EventTrigger

@Immutable
@Triggers([OnRatedEventTrigger::class])
@Serializable
@SerialName("Rating")
data class RatingTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("max") val max: Int
) : TileSchema

@Immutable
@Triggers([OnSuccessEventTrigger::class, OnFailureEventTrigger::class])
@Serializable
@SerialName("SubmitRating")
data class SubmitRatingEventSchema(
    @SerialName("id") override val id: String,
    @SerialName("trigger") override val trigger: EventTrigger,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("productId") val productId: String
) : EventSchema
// endregion

// region custom/server
internal class RatingTileSchemaBuilder(
    private val id: String,
    private val max: Int,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility
) : TileSchemaBuilder<RatingTileSchema>() {
    override fun build() = RatingTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        max = max
    )
}

fun TileSchemaBuilderScope.Rating(
    id: String = randomId(),
    max: Int = 5,
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    searchableTerms: List<String>? = null,
    visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
) {
    addBuilder(RatingTileSchemaBuilder(id, max, events, style, searchableTerms, visibility))
}

internal class SubmitRatingEventBuilder(
    private val id: String,
    private val trigger: EventTrigger,
    private val productId: String,
    private val events: EventSchemaBuilderScope.() -> Unit
) : EventSchemaBuilder<SubmitRatingEventSchema>() {
    override fun build() = SubmitRatingEventSchema(
        id = id,
        trigger = trigger,
        events = EventSchemaBuilderScope().apply(events).build(),
        productId = productId
    )
}

fun EventSchemaBuilderScope.SubmitRating(
    id: String = randomId(),
    trigger: EventTrigger,
    productId: String,
    events: EventSchemaBuilderScope.() -> Unit = {}
) {
    addBuilder(SubmitRatingEventBuilder(id, trigger, productId, events))
}

val ratingSerializer = MosaicSerializer(
    tileSerializers = mapOf(RatingTileSchema::class to RatingTileSchema.serializer()),
    eventSerializers = mapOf(SubmitRatingEventSchema::class to SubmitRatingEventSchema.serializer()),
    eventTriggerSerializers = mapOf(OnRatedEventTrigger::class to OnRatedEventTrigger.serializer())
)
// endregion

// region custom/gateway
fun interface RatingGateway {
    suspend fun submit(productId: String, stars: Int)
}
// endregion

// region custom/renderer
object RatingTileRenderer : TileRenderer<RatingTileSchema> {
    @Composable
    override fun TileRenderingScope.Render(tileSchema: RatingTileSchema) {
        with(tileSchema) {
            Row(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style)
            ) {
                (1..max).forEach { star ->
                    TextButton(
                        onClick = { triggerEvent(OnRatedEventTrigger, data = star) },
                        modifier = Modifier.testTag(itemTestTag(tileSchema.id, "star$star"))
                    ) { Text("$star") }
                }
            }
        }
    }
}
// endregion

// region custom/tile-client
class RatingTileHolder(
    override val id: String,
    override var tile: RatingTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>? = null
) : TileHolder<RatingTileSchema>() {
    override fun getTileSchema() = tile.copy(events = events.immutableMapTo { it.get() })
}

object RatingTileHolderBuilder : TileHolderBuilder<RatingTileSchema, RatingTileHolder> {
    override fun BuilderScope.build(tileModel: RatingTileSchema) = with(tileModel) {
        RatingTileHolder(id = id, tile = tileModel, events = events.buildEventHolders())
    }
}

object RatingTileDefinition : TileDefinition<RatingTileSchema> {
    override val tileSchemaClass = RatingTileSchema::class
    override val tileRenderer = RatingTileRenderer
    override val tileHolderBuilder = RatingTileHolderBuilder
}
// endregion

// region custom/event-client
object SubmitRatingEventRunner : EventRunner<SubmitRatingEventSchema> {
    override suspend fun EventRunningScope.runEvent(event: SubmitRatingEventSchema) {
        runSafely(onError = { onTrigger(EventTriggers.onFailure(), data = it) }) {
            get<RatingGateway>().submit(event.productId, incomingData as Int)
            onTrigger(EventTriggers.onSuccess())
        }
    }
}

class SubmitRatingEventHolder(
    override val id: String,
    override var event: SubmitRatingEventSchema,
    override val trigger: EventTrigger,
    override val events: List<EventHolder<*>>?,
    override val tiles: List<TileHolder<*>>? = null
) : EventHolder<SubmitRatingEventSchema>() {
    override fun getEventSchema() = event.copy(events = events?.immutableMapTo { it.get() })
}

object SubmitRatingEventHolderBuilder : EventHolderBuilder<SubmitRatingEventSchema, SubmitRatingEventHolder> {
    override fun BuilderScope.build(eventSchema: SubmitRatingEventSchema) = with(eventSchema) {
        SubmitRatingEventHolder(id = id, event = eventSchema, trigger = trigger, events = events.buildEventHolders())
    }
}

object SubmitRatingEventDefinition : EventDefinition<SubmitRatingEventSchema> {
    override val eventSchemaClass = SubmitRatingEventSchema::class
    override val eventRunner = SubmitRatingEventRunner
    override val eventHolderBuilder = SubmitRatingEventHolderBuilder
}

object OnRatedEventTriggerDefinition : EventTriggerDefinition<OnRatedEventTrigger> {
    override val eventTriggerClass = OnRatedEventTrigger::class
}
// endregion

class CustomComponentsSnippetsTest {

    // region custom/session
    private fun productScreen() = Screen(id = "product") {
        Rating(
            id = "rating",
            events = {
                SubmitRating(
                    id = "submit",
                    trigger = OnRatedEventTrigger,
                    productId = "p1",
                    events = {
                        Navigate(id = "to_thanks", trigger = EventTriggers.onSuccess(), destination = "thanks", navigatorId = "root")
                    }
                )
            }
        )
    }

    @Test
    fun `a custom tile, event and trigger run on the session's client`() {
        val submitted = mutableListOf<Pair<String, Int>>()
        mosaicTest(
            server = lambdaServer(serializer = ratingSerializer) {
                graph { Graph(startEntryId = "product") { entry("product"); entry("thanks") } }
                screen("product") { productScreen() }
                screen("thanks") { Screen(id = "thanks") { } }
            },
            options = MosaicTestOptions(
                tileDefinitions = listOf(RatingTileDefinition),
                eventDefinitions = listOf(SubmitRatingEventDefinition),
                eventTriggerDefinitions = listOf(OnRatedEventTriggerDefinition),
                additionalKoinModule = module {
                    single<RatingGateway> { RatingGateway { productId, stars -> submitted += productId to stars } }
                }
            )
        ) {
            start()
            tile("rating").assertVisible()

            item("rating", "star4").click()
            waitForIdle()

            assertEquals(listOf("p1" to 4), submitted)
            assertEquals("thanks", currentScreen)
            timeline.assertInOrder("tile:rating:OnRated", "start:submit", "trigger:submit:OnSuccess", "start:to_thanks")
        }
    }
    // endregion

    // region custom/validation
    private val ratingRegistry = TriggerRegistry(
        mapOf(
            "Rating" to NodeTriggers(NodeKind.TILE, listOf(FiredTrigger("OnRated"))),
            "SubmitRating" to NodeTriggers(NodeKind.EVENT, listOf(FiredTrigger("OnSuccess"), FiredTrigger("OnFailure")))
        )
    )

    @Test
    fun `custom schemas are validated with their serializer and registry`() {
        val registry = BuiltInTriggerRegistry + ratingRegistry
        productScreen().assertValid(ratingSerializer, registry)
        assertEquals(5, productScreen().tree(ratingSerializer, registry).tile<RatingTileSchema>("rating").max)

        val waitsForAClick = Screen(id = "product") {
            Rating(id = "rating", events = { SubmitRating(id = "submit", trigger = EventTriggers.onClick(), productId = "p1") })
        }
        val failure = assertFails { waitsForAClick.assertValidEventChains(ratingSerializer, registry) }
        assertTrue("OnClick" in failure.message.orEmpty(), failure.message)
    }
    // endregion

    // region renderer/alone
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `the renderer alone fires OnRated with the star as data`() = runComposeUiTest {
        val fired = mutableListOf<UIEvent>()
        val submit = SubmitRatingEventSchema(id = "submit", trigger = OnRatedEventTrigger, events = null, productId = "p1")
        renderTile(
            renderer = RatingTileRenderer,
            tile = RatingTileSchema(
                id = "rating",
                events = persistentListOf(submit),
                style = wrapStyle,
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                max = 3
            ),
            onEvent = { fired += it }
        )

        onNodeWithTag(itemTestTag("rating", "star2")).performClick()

        val event = fired.single() as UIEvent.EventSchemaHolderUIEvent
        assertEquals(2, event.data)
        assertEquals("rating", event.originTileId)
        assertEquals(listOf<EventSchema>(submit), event.events)
    }
    // endregion
}
