package dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping

import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.core.triggers.BuiltInTriggerRegistry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ContainerLongPressTriggerTest {

    private val json = MosaicSerializer().json

    private val containers = listOf("FlowRow", "FlexBox", "LazyColumn", "LazyRow", "Carousel", "Pager")

    @Test
    fun theRegistryListsOnLongPressForEachOfTheSixContainers() {
        containers.forEach { name ->
            val fired = assertNotNull(BuiltInTriggerRegistry[name], name).fired.map { it.trigger }

            assertTrue("OnLongPress" in fired, "$name fires $fired")
        }
    }

    @Test
    fun theCarouselAndThePagerStillFireNoOnClick() {
        listOf("Carousel", "Pager").forEach { name ->
            val fired = assertNotNull(BuiltInTriggerRegistry[name]).fired.map { it.trigger }

            assertTrue("OnClick" !in fired, "$name fires $fired")
        }
    }

    @Test
    fun theFourContainersThatFiredOnClickStillDo() {
        listOf("FlowRow", "FlexBox", "LazyColumn", "LazyRow").forEach { name ->
            assertTrue("OnClick" in assertNotNull(BuiltInTriggerRegistry[name]).fired.map { it.trigger }, name)
        }
    }

    @Test
    fun aPayloadWrittenBeforeTheTriggerStillDecodes() {
        val payload = """{"id":"flow","tiles":[],"style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE"}"""

        val decoded = json.decodeFromString(FlowRowTileSchema.serializer(), payload)

        assertEquals("flow", decoded.id)
    }
}
