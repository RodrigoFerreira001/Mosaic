package dev.catbit.mosaic.core.data.models.graph

import dev.catbit.mosaic.core.data.responses.graph.GraphResponse
import dev.catbit.mosaic.core.data.schemas.animation.ContentTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDisplayEventTrigger
import dev.catbit.mosaic.core.data.schemas.navigation.DeepLinkSchema
import dev.catbit.mosaic.core.data.schemas.navigation.RouteStep
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.HorizontalDividerTileSchema
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GraphModelTest {

    private fun divider(id: String) = HorizontalDividerTileSchema(
        id = id, events = null, style = StyleSchema.default(), searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE
    )

    private fun event(id: String) = TriggerEventEventSchema(id = id, trigger = OnDisplayEventTrigger, events = null, eventId = "target")

    private fun fade(alpha: Float) = ContentTransitionSchema(enter = persistentListOf(EnterTransitionSchema.FadeIn(initialAlpha = alpha)))

    @Test
    fun everyFieldOfTheResponseReachesTheModel() = testCase {
        val deepLink = given {
            DeepLinkSchema(pattern = "app://item/{id}", route = listOf(RouteStep(screenId = "item")))
        }

        val response = given {
            GraphResponse(
                entries = persistentListOf(
                    GraphResponse.Entry(
                        screenId = "home",
                        initialTiles = persistentListOf(divider("loading")),
                        initialEvents = persistentListOf(event("start")),
                        failureTiles = persistentListOf(divider("failure")),
                        failureEvents = persistentListOf(event("retry")),
                        transition = fade(0.1f),
                        popTransition = fade(0.2f),
                        predictivePopTransition = fade(0.3f),
                        deepLinks = listOf(deepLink)
                    )
                ),
                startEntryId = "home",
                ttl = "2026-12-21T10:00:00",
                defaultTransition = fade(0.4f),
                defaultPopTransition = fade(0.5f),
                defaultPredictivePopTransition = fade(0.6f)
            )
        }

        val model = whenever { GraphModel.fromGraphResponse(response) }

        then {
            val entry = model.entries.single()
            assertEquals("home", model.startEntryId)
            assertEquals(fade(0.4f), model.defaultTransition)
            assertEquals(fade(0.5f), model.defaultPopTransition)
            assertEquals(fade(0.6f), model.defaultPredictivePopTransition)
            assertEquals("home", entry.screenId)
            assertEquals(listOf<TileSchema>(divider("loading")), entry.initialTiles)
            assertEquals(listOf<EventSchema>(event("start")), entry.initialEvents)
            assertEquals(listOf<TileSchema>(divider("failure")), entry.failureTiles)
            assertEquals(listOf<EventSchema>(event("retry")), entry.failureEvents)
            assertEquals(fade(0.1f), entry.transition)
            assertEquals(fade(0.2f), entry.popTransition)
            assertEquals(fade(0.3f), entry.predictivePopTransition)
            assertEquals(listOf(deepLink), entry.deepLinks)
        }
    }

    @Test
    fun anEntryWithoutTransitionsOrDeepLinksKeepsTheDefaults() = testCase {
        val response = given {
            GraphResponse(
                entries = persistentListOf(
                    GraphResponse.Entry(
                        screenId = "home",
                        initialTiles = persistentListOf(),
                        initialEvents = persistentListOf(),
                        failureTiles = persistentListOf(),
                        failureEvents = persistentListOf()
                    )
                ),
                startEntryId = "home"
            )
        }

        val model = whenever { GraphModel.fromGraphResponse(response) }

        then {
            assertNull(model.defaultTransition)
            assertNull(model.defaultPopTransition)
            assertNull(model.defaultPredictivePopTransition)
            val entry = model.entries.single()
            assertNull(entry.transition)
            assertNull(entry.popTransition)
            assertNull(entry.predictivePopTransition)
            assertEquals(emptyList(), entry.deepLinks)
        }
    }
}
