package dev.catbit.mosaic.client.data.data_sources.database

import dev.catbit.mosaic.client.data.data_sources.database.entities.PlainDataEntity
import dev.catbit.mosaic.client.data.data_sources.database.entities.SegmentedDataEntity
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.withTestStorage
import dev.catbit.mosaic.core.data.responses.graph.GraphResponse
import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase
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

    private fun test(block: suspend TestCase<Koin>.(MosaicDatabase, MosaicRoomDatabase) -> Unit) = runTest {
        withTestStorage { testCase(this) { block(this@withTestStorage.get(), this@withTestStorage.get()) } }
    }

    @Test
    fun anEmptyDatabaseHasNoGraphNoScreenAndNoVersion() = test { database, _ ->
        val results = whenever { listOf(database.getInitialGraph(), database.getScreen("home"), database.getCacheVersion()) }

        then { assertEquals(listOf(null, null, null), results) }
    }

    @Test
    fun theInitialGraphIsReadBackAsStored() = test { database, _ ->
        whenever { database.setInitialGraph(graph) }

        then { assertEquals(graph, database.getInitialGraph()) }
    }

    @Test
    fun storingTheGraphAgainReplacesIt() = test { database, _ ->
        whenever {
            database.setInitialGraph(graph)
            database.setInitialGraph(graph.copy(startEntryId = "other"))
        }

        then { assertEquals("other", database.getInitialGraph()?.startEntryId) }
    }

    @Test
    fun anUnreadableGraphReadsAsMissingAndIsDeleted() = test { database, room ->
        whenever { room.mosaicCacheDao().upsert("MOSAIC_INITIAL_GRAPH", "not json") }

        then {
            assertNull(database.getInitialGraph())
            assertNull(room.mosaicCacheDao().get("MOSAIC_INITIAL_GRAPH"))
        }
    }

    @Test
    fun droppingTheGraphCacheRemovesOnlyTheGraph() = test { database, _ ->
        given {
            database.setInitialGraph(graph)
            database.setScreen("home", screen("home"))
            database.setCacheVersion(3)
        }

        whenever { database.dropInitialGraphCache() }

        then {
            assertNull(database.getInitialGraph())
            assertEquals(screen("home"), database.getScreen("home"))
            assertEquals(3, database.getCacheVersion())
        }
    }

    @Test
    fun screensAreKeptByTheirCacheKey() = test { database, _ ->
        whenever {
            database.setScreen("a", screen("first"))
            database.setScreen("b", screen("second"))
        }

        then {
            assertEquals(screen("first"), database.getScreen("a"))
            assertEquals(screen("second"), database.getScreen("b"))
            assertNull(database.getScreen("c"))
        }
    }

    @Test
    fun anUnreadableScreenReadsAsMissingAndIsDeleted() = test { database, room ->
        whenever { room.mosaicCacheDao().upsert("MOSAIC_SCREEN_a", "{") }

        then {
            assertNull(database.getScreen("a"))
            assertNull(room.mosaicCacheDao().get("MOSAIC_SCREEN_a"))
        }
    }

    @Test
    fun droppingTheScreensCacheRemovesEveryScreenAndKeepsTheRest() = test { database, _ ->
        given {
            database.setInitialGraph(graph)
            database.setCacheVersion(3)
            database.setScreen("a", screen("a"))
            database.setScreen("b", screen("b"))
        }

        whenever { database.dropScreensCache() }

        then {
            assertNull(database.getScreen("a"))
            assertNull(database.getScreen("b"))
            assertEquals(graph, database.getInitialGraph())
            assertEquals(3, database.getCacheVersion())
        }
    }

    @Test
    fun theCacheVersionIsReadBackAndReplaced() = test { database, _ ->
        whenever {
            database.setCacheVersion(1)
            database.setCacheVersion(Long.MAX_VALUE)
        }

        then { assertEquals(Long.MAX_VALUE, database.getCacheVersion()) }
    }

    @Test
    fun aVersionThatIsNotANumberReadsAsMissing() = test { database, room ->
        whenever { room.mosaicCacheDao().upsert("MOSAIC_CACHE_VERSION", "v2") }

        then { assertNull(database.getCacheVersion()) }
    }

    @Test
    fun droppingTheVersionCacheRemovesOnlyTheVersion() = test { database, _ ->
        given {
            database.setInitialGraph(graph)
            database.setCacheVersion(3)
        }

        whenever { database.dropVersionCache() }

        then {
            assertNull(database.getCacheVersion())
            assertEquals(graph, database.getInitialGraph())
        }
    }

    @Test
    fun plainDataKeepsEveryJsonShape() = test { database, _ ->
        val values = given {
            mapOf(
                "text" to "hello",
                "int" to 7,
                "long" to 5_000_000_000L,
                "double" to 1.5,
                "boolean" to true,
                "list" to listOf(1, "two", null),
                "map" to mapOf("nested" to mapOf("deep" to false))
            )
        }

        whenever { values.forEach { (key, value) -> database.setPlainData(key, value) } }

        then {
            values.forEach { (key, value) -> assertEquals(value, database.getPlainData(key), key) }
            assertNull(database.getPlainData("missing"))
        }
    }

    @Test
    fun storingPlainDataAgainReplacesIt() = test { database, _ ->
        whenever {
            database.setPlainData("k", "old")
            database.setPlainData("k", listOf("new"))
        }

        then { assertEquals(listOf("new"), database.getPlainData("k")) }
    }

    @Test
    fun allPlainDataAndPlainDataByIdsLeaveOutNullsAndMissingKeys() = test { database, room ->
        whenever {
            database.setPlainData("a", 1)
            database.setPlainData("b", "two")
            room.plainDataDao().upsert(PlainDataEntity(dataKey = "nothing", data = "null"))
        }

        then {
            assertEquals(mapOf("a" to 1, "b" to "two"), database.getAllPlainData())
            assertEquals(mapOf("b" to "two"), database.getPlainDataByIds(listOf("b", "nothing", "missing")))
        }
    }

    @Test
    fun anUnreadablePlainEntryMakesEveryReadThatTouchesItMissing() = test { database, room ->
        whenever {
            database.setPlainData("good", 1)
            room.plainDataDao().upsert(PlainDataEntity(dataKey = "bad", data = "{"))
        }

        then {
            assertNull(database.getPlainData("bad"))
            assertNull(database.getAllPlainData())
            assertNull(database.getPlainDataByIds(listOf("good", "bad")))
            assertEquals(mapOf("good" to 1), database.getPlainDataByIds(listOf("good")))
        }
    }

    @Test
    fun plainDataIsDeletedByKey() = test { database, _ ->
        given { listOf("a", "b", "c", "d").forEach { database.setPlainData(it, it) } }

        whenever { database.deletePlainData("a") }

        then { assertEquals(mapOf("b" to "b", "c" to "c", "d" to "d"), database.getAllPlainData()) }
    }

    @Test
    fun plainDataIsDeletedByKeysThatMayBeMissing() = test { database, _ ->
        given {
            listOf("a", "b", "c", "d").forEach { database.setPlainData(it, it) }
        }

        whenever { database.deletePlainDataByIds(listOf("b", "c", "missing")) }

        then { assertEquals(mapOf("a" to "a", "d" to "d"), database.getAllPlainData()) }
    }

    @Test
    fun plainDataIsDeletedAllAtOnce() = test { database, _ ->
        given {
            listOf("a", "b", "c", "d").forEach { database.setPlainData(it, it) }
        }

        whenever { database.wipePlainData() }

        then { assertEquals(emptyMap(), database.getAllPlainData()) }
    }

    @Test
    fun segmentedDataIsKeptPerSegment() = test { database, _ ->
        whenever {
            database.setSegmentedData("s1", "k", "one")
            database.setSegmentedData("s2", "k", mapOf("two" to 2))
            database.setSegmentedData("s1", "k", "uno")
        }

        then {
            assertEquals("uno", database.getSegmentedData("s1", "k"))
            assertEquals(mapOf("two" to 2), database.getSegmentedData("s2", "k"))
            assertNull(database.getSegmentedData("s3", "k"))
            assertNull(database.getSegmentedData("s1", "missing"))
        }
    }

    @Test
    fun allSegmentedDataAndByIdsStayInTheSegmentAndLeaveOutNulls() = test { database, room ->
        whenever {
            database.setSegmentedData("s1", "a", 1)
            database.setSegmentedData("s1", "b", 2)
            database.setSegmentedData("s2", "a", 3)
            room.segmentedDataDao().upsert(SegmentedDataEntity(segmentKey = "s1", dataKey = "nothing", data = "null"))
        }

        then {
            assertEquals(mapOf("a" to 1, "b" to 2), database.getAllSegmentedData("s1"))
            assertEquals(mapOf("a" to 3), database.getAllSegmentedData("s2"))
            assertEquals(mapOf("b" to 2), database.getSegmentedDataByIds("s1", listOf("b", "nothing", "missing")))
            assertEquals(emptyMap(), database.getAllSegmentedData("s3"))
        }
    }

    @Test
    fun anUnreadableSegmentedEntryMakesEveryReadThatTouchesItMissing() = test { database, room ->
        whenever {
            database.setSegmentedData("s", "good", 1)
            room.segmentedDataDao().upsert(SegmentedDataEntity(segmentKey = "s", dataKey = "bad", data = "["))
        }

        then {
            assertNull(database.getSegmentedData("s", "bad"))
            assertNull(database.getAllSegmentedData("s"))
            assertNull(database.getSegmentedDataByIds("s", listOf("good", "bad")))
            assertEquals(mapOf("good" to 1), database.getSegmentedDataByIds("s", listOf("good")))
        }
    }

    @Test
    fun segmentedDataIsDeletedWithinItsSegmentOnly() = test { database, _ ->
        given {
            listOf("a", "b", "c", "d").forEach { database.setSegmentedData("s1", it, it) }
            database.setSegmentedData("s2", "a", "kept")
            database.deleteSegmentedData("s1", "a")
            database.deleteSegmentedDataByIds("s1", listOf("b", "c"))
            assertEquals(mapOf("d" to "d"), database.getAllSegmentedData("s1"))
        }

        whenever { database.wipeSegmentedData("s1") }

        then {
            assertEquals(emptyMap(), database.getAllSegmentedData("s1"))
            assertEquals(mapOf("a" to "kept"), database.getAllSegmentedData("s2"))
        }
    }
}
