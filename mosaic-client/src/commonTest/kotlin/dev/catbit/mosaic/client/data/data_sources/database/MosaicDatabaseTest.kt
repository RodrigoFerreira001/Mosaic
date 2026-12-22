package dev.catbit.mosaic.client.data.data_sources.database

import dev.catbit.mosaic.client.data.data_sources.database.entities.PlainDataEntity
import dev.catbit.mosaic.client.data.data_sources.database.entities.SegmentedDataEntity
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.withTestStorage
import dev.catbit.mosaic.core.data.responses.graph.GraphResponse
import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.test.runTest
import org.koin.core.Koin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MosaicDatabaseTest : PlatformUiTest() {

    private val graph = GraphResponse(
        entries = persistentListOf(
            GraphResponse.Entry(
                screenId = "home",
                initialTiles = persistentListOf(),
                initialEvents = persistentListOf(),
                failureTiles = persistentListOf(),
                failureEvents = persistentListOf()
            )
        ),
        startEntryId = "home",
        ttl = "1h"
    )

    private fun screen(id: String) = ScreenResponse(
        id = id,
        tiles = persistentListOf(),
        navigationDrawerTiles = null,
        events = null,
        ttl = "5m"
    )

    private fun test(block: suspend Koin.(MosaicDatabase, MosaicRoomDatabase) -> Unit) = runTest {
        withTestStorage { block(get(), get()) }
    }

    @Test
    fun anEmptyDatabaseHasNoGraphNoScreenAndNoVersion() = test { database, _ ->
        assertNull(database.getInitialGraph())
        assertNull(database.getScreen("home"))
        assertNull(database.getCacheVersion())
    }

    @Test
    fun theInitialGraphIsReadBackAsStored() = test { database, _ ->
        database.setInitialGraph(graph)

        assertEquals(graph, database.getInitialGraph())
    }

    @Test
    fun storingTheGraphAgainReplacesIt() = test { database, _ ->
        database.setInitialGraph(graph)
        database.setInitialGraph(graph.copy(startEntryId = "other"))

        assertEquals("other", database.getInitialGraph()?.startEntryId)
    }

    @Test
    fun anUnreadableGraphReadsAsMissingAndIsDeleted() = test { database, room ->
        room.mosaicCacheDao().upsert("MOSAIC_INITIAL_GRAPH", "not json")

        assertNull(database.getInitialGraph())
        assertNull(room.mosaicCacheDao().get("MOSAIC_INITIAL_GRAPH"))
    }

    @Test
    fun droppingTheGraphCacheRemovesOnlyTheGraph() = test { database, _ ->
        database.setInitialGraph(graph)
        database.setScreen("home", screen("home"))
        database.setCacheVersion(3)

        database.dropInitialGraphCache()

        assertNull(database.getInitialGraph())
        assertEquals(screen("home"), database.getScreen("home"))
        assertEquals(3, database.getCacheVersion())
    }

    @Test
    fun screensAreKeptByTheirCacheKey() = test { database, _ ->
        database.setScreen("a", screen("first"))
        database.setScreen("b", screen("second"))

        assertEquals(screen("first"), database.getScreen("a"))
        assertEquals(screen("second"), database.getScreen("b"))
        assertNull(database.getScreen("c"))
    }

    @Test
    fun anUnreadableScreenReadsAsMissingAndIsDeleted() = test { database, room ->
        room.mosaicCacheDao().upsert("MOSAIC_SCREEN_a", "{")

        assertNull(database.getScreen("a"))
        assertNull(room.mosaicCacheDao().get("MOSAIC_SCREEN_a"))
    }

    @Test
    fun droppingTheScreensCacheRemovesEveryScreenAndKeepsTheRest() = test { database, _ ->
        database.setInitialGraph(graph)
        database.setCacheVersion(3)
        database.setScreen("a", screen("a"))
        database.setScreen("b", screen("b"))

        database.dropScreensCache()

        assertNull(database.getScreen("a"))
        assertNull(database.getScreen("b"))
        assertEquals(graph, database.getInitialGraph())
        assertEquals(3, database.getCacheVersion())
    }

    @Test
    fun theCacheVersionIsReadBackAndReplaced() = test { database, _ ->
        database.setCacheVersion(1)
        database.setCacheVersion(Long.MAX_VALUE)

        assertEquals(Long.MAX_VALUE, database.getCacheVersion())
    }

    @Test
    fun aVersionThatIsNotANumberReadsAsMissing() = test { database, room ->
        room.mosaicCacheDao().upsert("MOSAIC_CACHE_VERSION", "v2")

        assertNull(database.getCacheVersion())
    }

    @Test
    fun droppingTheVersionCacheRemovesOnlyTheVersion() = test { database, _ ->
        database.setInitialGraph(graph)
        database.setCacheVersion(3)

        database.dropVersionCache()

        assertNull(database.getCacheVersion())
        assertEquals(graph, database.getInitialGraph())
    }

    @Test
    fun plainDataKeepsEveryJsonShape() = test { database, _ ->
        val values = mapOf(
            "text" to "hello",
            "int" to 7,
            "long" to 5_000_000_000L,
            "double" to 1.5,
            "boolean" to true,
            "list" to listOf(1, "two", null),
            "map" to mapOf("nested" to mapOf("deep" to false))
        )
        values.forEach { (key, value) -> database.setPlainData(key, value) }

        values.forEach { (key, value) -> assertEquals(value, database.getPlainData(key), key) }
        assertNull(database.getPlainData("missing"))
    }

    @Test
    fun storingPlainDataAgainReplacesIt() = test { database, _ ->
        database.setPlainData("k", "old")
        database.setPlainData("k", listOf("new"))

        assertEquals(listOf("new"), database.getPlainData("k"))
    }

    @Test
    fun allPlainDataAndPlainDataByIdsLeaveOutNullsAndMissingKeys() = test { database, room ->
        database.setPlainData("a", 1)
        database.setPlainData("b", "two")
        room.plainDataDao().upsert(PlainDataEntity(dataKey = "nothing", data = "null"))

        assertEquals(mapOf("a" to 1, "b" to "two"), database.getAllPlainData())
        assertEquals(mapOf("b" to "two"), database.getPlainDataByIds(listOf("b", "nothing", "missing")))
    }

    @Test
    fun anUnreadablePlainEntryMakesEveryReadThatTouchesItMissing() = test { database, room ->
        database.setPlainData("good", 1)
        room.plainDataDao().upsert(PlainDataEntity(dataKey = "bad", data = "{"))

        assertNull(database.getPlainData("bad"))
        assertNull(database.getAllPlainData())
        assertNull(database.getPlainDataByIds(listOf("good", "bad")))
        assertEquals(mapOf("good" to 1), database.getPlainDataByIds(listOf("good")))
    }

    @Test
    fun plainDataIsDeletedByKeyByKeysAndAllAtOnce() = test { database, _ ->
        listOf("a", "b", "c", "d").forEach { database.setPlainData(it, it) }

        database.deletePlainData("a")
        assertEquals(mapOf("b" to "b", "c" to "c", "d" to "d"), database.getAllPlainData())

        database.deletePlainDataByIds(listOf("b", "c", "missing"))
        assertEquals(mapOf("d" to "d"), database.getAllPlainData())

        database.wipePlainData()
        assertEquals(emptyMap(), database.getAllPlainData())
    }

    @Test
    fun segmentedDataIsKeptPerSegment() = test { database, _ ->
        database.setSegmentedData("s1", "k", "one")
        database.setSegmentedData("s2", "k", mapOf("two" to 2))
        database.setSegmentedData("s1", "k", "uno")

        assertEquals("uno", database.getSegmentedData("s1", "k"))
        assertEquals(mapOf("two" to 2), database.getSegmentedData("s2", "k"))
        assertNull(database.getSegmentedData("s3", "k"))
        assertNull(database.getSegmentedData("s1", "missing"))
    }

    @Test
    fun allSegmentedDataAndByIdsStayInTheSegmentAndLeaveOutNulls() = test { database, room ->
        database.setSegmentedData("s1", "a", 1)
        database.setSegmentedData("s1", "b", 2)
        database.setSegmentedData("s2", "a", 3)
        room.segmentedDataDao().upsert(SegmentedDataEntity(segmentKey = "s1", dataKey = "nothing", data = "null"))

        assertEquals(mapOf("a" to 1, "b" to 2), database.getAllSegmentedData("s1"))
        assertEquals(mapOf("a" to 3), database.getAllSegmentedData("s2"))
        assertEquals(mapOf("b" to 2), database.getSegmentedDataByIds("s1", listOf("b", "nothing", "missing")))
        assertEquals(emptyMap(), database.getAllSegmentedData("s3"))
    }

    @Test
    fun anUnreadableSegmentedEntryMakesEveryReadThatTouchesItMissing() = test { database, room ->
        database.setSegmentedData("s", "good", 1)
        room.segmentedDataDao().upsert(SegmentedDataEntity(segmentKey = "s", dataKey = "bad", data = "["))

        assertNull(database.getSegmentedData("s", "bad"))
        assertNull(database.getAllSegmentedData("s"))
        assertNull(database.getSegmentedDataByIds("s", listOf("good", "bad")))
        assertEquals(mapOf("good" to 1), database.getSegmentedDataByIds("s", listOf("good")))
    }

    @Test
    fun segmentedDataIsDeletedWithinItsSegmentOnly() = test { database, _ ->
        listOf("a", "b", "c", "d").forEach { database.setSegmentedData("s1", it, it) }
        database.setSegmentedData("s2", "a", "kept")

        database.deleteSegmentedData("s1", "a")
        database.deleteSegmentedDataByIds("s1", listOf("b", "c"))
        assertEquals(mapOf("d" to "d"), database.getAllSegmentedData("s1"))

        database.wipeSegmentedData("s1")
        assertEquals(emptyMap(), database.getAllSegmentedData("s1"))
        assertEquals(mapOf("a" to "kept"), database.getAllSegmentedData("s2"))
    }
}
