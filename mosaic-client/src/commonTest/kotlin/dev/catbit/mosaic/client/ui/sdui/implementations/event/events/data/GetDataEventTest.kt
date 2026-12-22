package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.data

import dev.catbit.mosaic.client.exceptions.DataNotFoundException
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.core.data.schemas.event.data.AccessModeSchema
import dev.catbit.mosaic.core.data.schemas.event.data.DataSourceSchema
import dev.catbit.mosaic.core.data.schemas.event.events.data.GetDataEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.data.GetDataEventSchema.Reading
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class GetDataEventTest : PlatformUiTest() {

    private val tiles = listOf(checkbox("agree", checked = true), column("box"))
    private val inline = DataSourceSchema.Inline(mapOf("a" to 1, "b" to "two", "none" to null))

    private fun get(vararg readings: Reading) = GetDataEventSchema(
        "get", EventTriggers.onClick(),
        (outcomes() + listener("start", EventTriggers.onStart())).toPersistentList(),
        readings.toList().toPersistentList()
    )

    private fun single(id: String) = AccessModeSchema.Single(id)
    private fun batch(vararg ids: String, allowMissing: Boolean = false, unwrap: Boolean = false) =
        AccessModeSchema.Batch(ids.toList().toPersistentList(), allowMissing, unwrap)

    private fun dataTest(block: suspend EventHarness.() -> Unit) =
        eventTest(tiles, storage = true, navigationData = mapOf("from" to "home")) { it.block() }

    private suspend fun EventHarness.read(vararg readings: Reading): Any? {
        received.clear()
        runToEnd(get(*readings))
        return dataOf("onSuccess")
    }

    private suspend fun EventHarness.failure(vararg readings: Reading): Any? {
        received.clear()
        runToEnd(get(*readings))
        return dataOf("onFailure")
    }

    @Test
    fun onStartFiresBeforeTheReadingsAndOnSuccessCarriesTheResult() = dataTest {
        runToEnd(get(Reading(inline, single("a"))))

        assertEquals<List<Pair<String, Any?>>>(listOf("start" to null, "onSuccess" to 1), received)
    }

    @Test
    fun aLoneSingleReadingEmitsTheBareValueAndSeveralEmitAList() = dataTest {
        assertEquals(1, read(Reading(inline, single("a"))))
        assertEquals(listOf(1, "two"), read(Reading(inline, single("a")), Reading(inline, single("b"))))
    }

    @Test
    fun fullEmitsEverythingTheSourceHoldsAsAMap() = dataTest {
        assertEquals(mapOf("a" to 1, "b" to "two", "none" to null), read(Reading(inline, AccessModeSchema.Full)))
    }

    @Test
    fun batchEmitsAMapOrWithUnwrapAListOfValues() = dataTest {
        assertEquals(mapOf("a" to 1, "b" to "two"), read(Reading(inline, batch("a", "b"))))
        assertEquals(listOf(1, "two"), read(Reading(inline, batch("a", "b", unwrap = true))))
    }

    @Test
    fun aMapResultWinsOverAListResult() = dataTest {
        assertEquals(mapOf("a" to 1, "b" to "two"), read(Reading(inline, batch("a", unwrap = true)), Reading(inline, batch("b"))))
        assertEquals(mapOf("a" to 1, "b" to "two"), read(Reading(inline, batch("a")), Reading(inline, batch("b", unwrap = true))))
        assertEquals(mapOf("a" to 1, "b" to "two"), read(Reading(inline, single("a")), Reading(inline, batch("b"))))
    }

    @Test
    fun aLaterReadingOverwritesAnEarlierOneOnTheSameKey() = dataTest {
        val other = DataSourceSchema.Inline(mapOf("a" to "later"))

        assertEquals(mapOf("a" to "later", "b" to "two", "none" to null), read(Reading(inline, AccessModeSchema.Full), Reading(other, AccessModeSchema.Full)))
    }

    @Test
    fun singleReadingsOfTheSameIdKeepOnlyTheLastValue() = dataTest {
        val other = DataSourceSchema.Inline(mapOf("a" to "later"))

        assertEquals("later", read(Reading(inline, single("a")), Reading(other, single("a"))).let { (it as List<*>).single() })
    }

    @Test
    fun withNoReadingsOnSuccessCarriesAnEmptyList() = dataTest {
        assertEquals(emptyList<Any?>(), read())
    }

    @Test
    fun aMissingSingleValueAbortsWithDataNotFound() = dataTest {
        val failure = assertIs<DataNotFoundException>(failure(Reading(inline, single("a")), Reading(inline, single("none"))))

        assertEquals("Data with key 'none' not found.", failure.message)
        assertEquals(listOf("start", "onFailure"), ran)
    }

    @Test
    fun aMissingBatchIdAbortsUnlessMissingDataIsAllowed() = dataTest {
        assertEquals("Data with key 'x' not found.", assertIs<DataNotFoundException>(failure(Reading(inline, batch("a", "x")))).message)
        assertEquals(mapOf("a" to 1), read(Reading(inline, batch("a", "x", "none", allowMissing = true))))
    }

    @Test
    fun theHoldersAreRead() = dataTest {
        screen.holder.addPlainData(data = "s", dataId = "k")
        screen.holder.addSegmentedData(data = "ss", segmentId = "seg", dataId = "k")
        applicationData.addPlainData(data = "a", dataId = "k")
        applicationData.addSegmentedData(data = "as", segmentId = "seg", dataId = "k")
        screen.holder.addPlainData(data = "s2", dataId = "k2")
        screen.holder.addSegmentedData(data = "ss3", segmentId = "seg", dataId = "k3")
        applicationData.addPlainData(data = "a4", dataId = "k4")

        assertEquals(listOf("s2", "ss3", "a4", "as", "home"), read(
            Reading(DataSourceSchema.ScreenPlainData, single("k2")),
            Reading(DataSourceSchema.ScreenSegmentedData("seg"), single("k3")),
            Reading(DataSourceSchema.ApplicationPlainData, single("k4")),
            Reading(DataSourceSchema.ApplicationSegmentedData("seg"), single("k")),
            Reading(DataSourceSchema.ScreenNavigationData, single("from"))
        ))
        assertEquals(mapOf("k" to "s", "k2" to "s2"), read(Reading(DataSourceSchema.ScreenPlainData, AccessModeSchema.Full)))
        assertEquals(mapOf("k" to "ss"), read(Reading(DataSourceSchema.ScreenSegmentedData("seg"), batch("k"))))
        assertEquals(mapOf("k" to "a"), read(Reading(DataSourceSchema.ApplicationPlainData, batch("k"))))
        assertEquals(mapOf("k" to "as"), read(Reading(DataSourceSchema.ApplicationSegmentedData("seg"), AccessModeSchema.Full)))
        assertEquals(mapOf("from" to "home"), read(Reading(DataSourceSchema.ScreenNavigationData, AccessModeSchema.Full)))
        assertEquals(mapOf("from" to "home"), read(Reading(DataSourceSchema.ScreenNavigationData, batch("from"))))
        assertEquals(mapOf("k" to "s"), read(Reading(DataSourceSchema.ScreenPlainData, batch("k"))))
        assertEquals(mapOf("k" to "as"), read(Reading(DataSourceSchema.ApplicationSegmentedData("seg"), batch("k"))))
        assertEquals(mapOf("k" to "a", "k4" to "a4"), read(Reading(DataSourceSchema.ApplicationPlainData, AccessModeSchema.Full)))
        assertEquals(mapOf("k" to "ss", "k3" to "ss3"), read(Reading(DataSourceSchema.ScreenSegmentedData("seg"), AccessModeSchema.Full)))
    }

    @Test
    fun aSegmentThatDoesNotExistIsEmpty() = dataTest {
        assertEquals(emptyMap<String, Any?>(), read(Reading(DataSourceSchema.ScreenSegmentedData("none"), AccessModeSchema.Full)))
        assertEquals(emptyMap<String, Any?>(), read(Reading(DataSourceSchema.ApplicationSegmentedData("none"), AccessModeSchema.Full)))
    }

    @Test
    fun theDatabasesAreRead() = dataTest {
        repository.savePlainData("k", "p").getOrThrow()
        repository.savePlainData("j", "q").getOrThrow()
        repository.saveSegmentedData("seg", "k", "s").getOrThrow()

        assertEquals(listOf("q", "s"), read(Reading(DataSourceSchema.PlainDataBase, single("j")), Reading(DataSourceSchema.SegmentedDataBase("seg"), single("k"))))
        assertEquals(mapOf("k" to "p", "j" to "q"), read(Reading(DataSourceSchema.PlainDataBase, AccessModeSchema.Full)))
        assertEquals(mapOf("k" to "p"), read(Reading(DataSourceSchema.PlainDataBase, batch("k"))))
        assertEquals(mapOf("k" to "s"), read(Reading(DataSourceSchema.SegmentedDataBase("seg"), AccessModeSchema.Full)))
        assertEquals(mapOf("k" to "s"), read(Reading(DataSourceSchema.SegmentedDataBase("seg"), batch("k", "x", allowMissing = true))))
        assertIs<DataNotFoundException>(failure(Reading(DataSourceSchema.PlainDataBase, single("x"))))
    }

    @Test
    fun aTileIsReadThroughItsDataKeyWhichAlsoNamesTheEntryInFullAndBatch() = dataTest {
        assertEquals(true, read(Reading(DataSourceSchema.Tile("agree", "accepted"), single("ignored"))))
        assertEquals(mapOf("ignored" to true, "a" to 1), read(Reading(DataSourceSchema.Tile("agree", "accepted"), single("ignored")), Reading(inline, batch("a"))))
        assertEquals(mapOf("accepted" to true), read(Reading(DataSourceSchema.Tile("agree", "accepted"), AccessModeSchema.Full)))
        assertEquals(mapOf("accepted" to true), read(Reading(DataSourceSchema.Tile("agree", "accepted"), batch("accepted"))))
    }

    @Test
    fun aTileThatExposesNothingIsMissingForSingleAndEmptyForFull() = dataTest {
        assertIs<DataNotFoundException>(failure(Reading(DataSourceSchema.Tile("box", "k"), single("k"))))
        assertIs<DataNotFoundException>(failure(Reading(DataSourceSchema.Tile("missing", "k"), single("k"))))
        assertEquals(emptyMap<String, Any?>(), read(Reading(DataSourceSchema.Tile("box", "k"), AccessModeSchema.Full)))
        assertIs<DataNotFoundException>(failure(Reading(DataSourceSchema.Tile("box", "k"), batch("k"))))
    }

    @Test
    fun aFailedFullDatabaseReadAbortsWithTheThrowable() = eventTest(storage = true, additionalModule = failingStorage) { harness ->
        harness.runToEnd(get(Reading(DataSourceSchema.PlainDataBase, AccessModeSchema.Full)))
        assertIs<UnsupportedOperationException>(harness.dataOf("onFailure"))

        harness.received.clear()
        harness.runToEnd(get(Reading(DataSourceSchema.SegmentedDataBase("seg"), AccessModeSchema.Full)))
        assertIs<UnsupportedOperationException>(harness.dataOf("onFailure"))
    }

    @Test
    fun aFailedSingleOrBatchDatabaseReadLooksLikeMissingData() = eventTest(storage = true, additionalModule = failingStorage) { harness ->
        harness.runToEnd(get(Reading(DataSourceSchema.PlainDataBase, single("k"))))
        assertIs<DataNotFoundException>(harness.dataOf("onFailure"))

        harness.received.clear()
        harness.runToEnd(get(Reading(DataSourceSchema.SegmentedDataBase("seg"), single("k"))))
        assertIs<DataNotFoundException>(harness.dataOf("onFailure"))

        harness.received.clear()
        harness.runToEnd(get(Reading(DataSourceSchema.PlainDataBase, batch("k", allowMissing = true)), Reading(DataSourceSchema.SegmentedDataBase("seg"), batch("k", allowMissing = true))))
        assertEquals(emptyMap<String, Any?>(), harness.dataOf("onSuccess"))
    }
}
