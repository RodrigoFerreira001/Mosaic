package dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping

import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.core.triggers.BuiltInTriggerRegistry
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ContainerLongPressTriggerTest {

    private val json = MosaicSerializer().json

    private val containers = listOf("FlowRow", "FlexBox", "LazyColumn", "LazyRow", "Carousel", "Pager")

    @Test
    fun theRegistryListsOnLongPressForEachOfTheSixContainers() = testCase {
        forEachCase(containers) { name ->
            val fired = whenever { assertNotNull(BuiltInTriggerRegistry[name]).fired.map { it.trigger } }

            then { assertTrue("OnLongPress" in fired, "$name fires $fired") }
        }
    }

    @Test
    fun theCarouselAndThePagerStillFireNoOnClick() = testCase {
        forEachCase(listOf("Carousel", "Pager")) { name ->
            val fired = whenever { assertNotNull(BuiltInTriggerRegistry[name]).fired.map { it.trigger } }

            then { assertTrue("OnClick" !in fired, "$name fires $fired") }
        }
    }

    @Test
    fun theFourContainersThatFiredOnClickStillDo() = testCase {
        forEachCase(listOf("FlowRow", "FlexBox", "LazyColumn", "LazyRow")) { name ->
            val fired = whenever { assertNotNull(BuiltInTriggerRegistry[name]).fired.map { it.trigger } }

            then { assertTrue("OnClick" in fired, "$name fires $fired") }
        }
    }

    @Test
    fun aPayloadWrittenBeforeTheTriggerStillDecodes() = testCase {
        val payload = given { """{"id":"flow","tiles":[],"style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE"}""" }

        val decoded = whenever { json.decodeFromString(FlowRowTileSchema.serializer(), payload) }

        then { assertEquals("flow", decoded.id) }
    }
}
