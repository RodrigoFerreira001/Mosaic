package dev.catbit.mosaic.core.data.responses.screen

import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDisplayEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.HorizontalDividerTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class ScreenResponseTest {

    private val json = MosaicSerializer().json

    private val divider = """{"type":"HorizontalDivider","id":"divider","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE"}"""

    @Test
    fun aFullResponseDecodesEveryField() {
        val response = json.decodeFromString(
            ScreenResponse.serializer(),
            """{"id":"home","tiles":[$divider],"navigationDrawerTiles":[$divider],"events":[{"type":"TriggerEvent","id":"fire","trigger":{"type":"OnDisplay"},"eventId":"target"}],"ttl":"2026-12-21T10:00:00Z"}"""
        )

        assertEquals("home", response.id)
        assertIs<HorizontalDividerTileSchema>(response.tiles.single())
        assertIs<HorizontalDividerTileSchema>(response.navigationDrawerTiles!!.single())
        val event = assertIs<TriggerEventEventSchema>(response.events!!.single())
        assertEquals(OnDisplayEventTrigger, event.trigger)
        assertEquals("2026-12-21T10:00:00Z", response.ttl)
        assertEquals(response, json.decodeFromString(ScreenResponse.serializer(), json.encodeToString(ScreenResponse.serializer(), response)))
    }

    @Test
    fun theOptionalFieldsDecodeAsNullWhenAbsent() {
        val response = json.decodeFromString(ScreenResponse.serializer(), """{"id":"home","tiles":[]}""")

        assertEquals(0, response.tiles.size)
        assertNull(response.navigationDrawerTiles)
        assertNull(response.events)
        assertNull(response.ttl)
    }

    @Test
    fun aResponseBuiltOnTheServerLeavesItsNullFieldsOffTheWire() {
        val response = ScreenResponse(id = "home", tiles = persistentListOf(), navigationDrawerTiles = null, events = null)

        assertEquals(
            """{"id":"home","tiles":[]}""",
            json.encodeToString(ScreenResponse.serializer(), response)
        )
    }
}
