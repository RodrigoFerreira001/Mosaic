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
import dev.catbit.mosaic.client.test.support.withEventHarness
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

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

    private fun dataTest(block: suspend TestCase<EventHarness>.() -> Unit) =
        withEventHarness(tiles, storage = true, navigationData = mapOf("from" to "home")) { harness -> testCase(harness) { block() } }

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
        whenever { runToEnd(get(Reading(inline, single("a")))) }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("start" to null, "onSuccess" to 1), received) }
    }

    @Test
    fun aLoneSingleReadingEmitsTheBareValueAndSeveralEmitAList() = dataTest {
        val results = whenever { listOf(read(Reading(inline, single("a"))), read(Reading(inline, single("a")), Reading(inline, single("b")))) }

        then { assertEquals(listOf(1, listOf(1, "two")), results) }
    }

    @Test
    fun fullEmitsEverythingTheSourceHoldsAsAMap() = dataTest {
        val result = whenever { read(Reading(inline, AccessModeSchema.Full)) }

        then { assertEquals(mapOf("a" to 1, "b" to "two", "none" to null), result) }
    }

    @Test
    fun batchEmitsAMapOrWithUnwrapAListOfValues() = dataTest {
        val results = whenever { listOf(read(Reading(inline, batch("a", "b"))), read(Reading(inline, batch("a", "b", unwrap = true)))) }

        then { assertEquals(listOf(mapOf("a" to 1, "b" to "two"), listOf(1, "two")), results) }
    }

    @Test
    fun aMapResultWinsOverAListResult() = dataTest {
        val results = whenever {
            listOf(
                read(Reading(inline, batch("a", unwrap = true)), Reading(inline, batch("b"))),
                read(Reading(inline, batch("a")), Reading(inline, batch("b", unwrap = true))),
                read(Reading(inline, single("a")), Reading(inline, batch("b")))
            )
        }

        then { assertEquals(listOf(mapOf("a" to 1, "b" to "two"), mapOf("a" to 1, "b" to "two"), mapOf("a" to 1, "b" to "two")), results) }
    }

    @Test
    fun aLaterReadingOverwritesAnEarlierOneOnTheSameKey() = dataTest {
        val other = given { DataSourceSchema.Inline(mapOf("a" to "later")) }

        val result = whenever { read(Reading(inline, AccessModeSchema.Full), Reading(other, AccessModeSchema.Full)) }

        then { assertEquals(mapOf("a" to "later", "b" to "two", "none" to null), result) }
    }

    @Test
    fun singleReadingsOfTheSameIdKeepOnlyTheLastValue() = dataTest {
        val other = given { DataSourceSchema.Inline(mapOf("a" to "later")) }

        val result = whenever { read(Reading(inline, single("a")), Reading(other, single("a"))) }

        then { assertEquals<Any?>(listOf("later"), result) }
    }

    @Test
    fun withNoReadingsOnSuccessCarriesAnEmptyList() = dataTest {
        val result = whenever { read() }

        then { assertEquals(emptyList<Any?>(), result) }
    }

    @Test
    fun aMissingSingleValueAbortsWithDataNotFound() = dataTest {
        val failure = whenever { failure(Reading(inline, single("a")), Reading(inline, single("none"))) }

        then {
            assertEquals("Data with key 'none' not found.", assertIs<DataNotFoundException>(failure).message)
            assertEquals(listOf("start", "onFailure"), ran)
        }
    }

    @Test
    fun aMissingBatchIdAbortsUnlessMissingDataIsAllowed() = dataTest {
        val (failure, allowed) = whenever {
            failure(Reading(inline, batch("a", "x"))) to read(Reading(inline, batch("a", "x", "none", allowMissing = true)))
        }

        then {
            assertEquals("Data with key 'x' not found.", assertIs<DataNotFoundException>(failure).message)
            assertEquals<Any?>(mapOf("a" to 1), allowed)
        }
    }

    @Test
    fun oneReadingOfEachHolderGivesTheirValuesInOrder() = dataTest {
        given { fillTheHolders() }

        val result = whenever {
            read(
                Reading(DataSourceSchema.ScreenPlainData, single("k2")),
                Reading(DataSourceSchema.ScreenSegmentedData("seg"), single("k3")),
                Reading(DataSourceSchema.ApplicationPlainData, single("k4")),
                Reading(DataSourceSchema.ApplicationSegmentedData("seg"), single("k")),
                Reading(DataSourceSchema.ScreenNavigationData, single("from"))
            )
        }

        then { assertEquals(listOf("s2", "ss3", "a4", "as", "home"), result) }
    }

    @Test
    fun eachHolderIsReadInFullAndInBatch() = dataTest {
        val table = given {
            fillTheHolders()
            mapOf(
                Reading(DataSourceSchema.ScreenPlainData, AccessModeSchema.Full) to mapOf("k" to "s", "k2" to "s2"),
                Reading(DataSourceSchema.ScreenPlainData, batch("k")) to mapOf("k" to "s"),
                Reading(DataSourceSchema.ScreenSegmentedData("seg"), AccessModeSchema.Full) to mapOf("k" to "ss", "k3" to "ss3"),
                Reading(DataSourceSchema.ScreenSegmentedData("seg"), batch("k")) to mapOf("k" to "ss"),
                Reading(DataSourceSchema.ApplicationPlainData, AccessModeSchema.Full) to mapOf("k" to "a", "k4" to "a4"),
                Reading(DataSourceSchema.ApplicationPlainData, batch("k")) to mapOf("k" to "a"),
                Reading(DataSourceSchema.ApplicationSegmentedData("seg"), AccessModeSchema.Full) to mapOf("k" to "as"),
                Reading(DataSourceSchema.ApplicationSegmentedData("seg"), batch("k")) to mapOf("k" to "as"),
                Reading(DataSourceSchema.ScreenNavigationData, AccessModeSchema.Full) to mapOf("from" to "home"),
                Reading(DataSourceSchema.ScreenNavigationData, batch("from")) to mapOf("from" to "home")
            )
        }

        forEachCase(table) { (reading, expected) ->
            val result = whenever { read(reading) }

            then { assertEquals<Any?>(expected, result) }
        }
    }

    private suspend fun EventHarness.fillTheHolders() {
        screen.holder.addPlainData(data = "s", dataId = "k")
        screen.holder.addSegmentedData(data = "ss", segmentId = "seg", dataId = "k")
        applicationData.addPlainData(data = "a", dataId = "k")
        applicationData.addSegmentedData(data = "as", segmentId = "seg", dataId = "k")
        screen.holder.addPlainData(data = "s2", dataId = "k2")
        screen.holder.addSegmentedData(data = "ss3", segmentId = "seg", dataId = "k3")
        applicationData.addPlainData(data = "a4", dataId = "k4")
    }

    @Test
    fun aSegmentThatDoesNotExistIsEmpty() = dataTest {
        val results = whenever {
            listOf(
                read(Reading(DataSourceSchema.ScreenSegmentedData("none"), AccessModeSchema.Full)),
                read(Reading(DataSourceSchema.ApplicationSegmentedData("none"), AccessModeSchema.Full))
            )
        }

        then { assertEquals(listOf(emptyMap<String, Any?>(), emptyMap<String, Any?>()), results) }
    }

    @Test
    fun oneReadingOfEachDatabaseGivesTheirValuesInOrder() = dataTest {
        given { fillTheDatabases() }

        val result = whenever { read(Reading(DataSourceSchema.PlainDataBase, single("j")), Reading(DataSourceSchema.SegmentedDataBase("seg"), single("k"))) }

        then { assertEquals(listOf("q", "s"), result) }
    }

    @Test
    fun eachDatabaseIsReadInFullAndInBatch() = dataTest {
        val table = given {
            fillTheDatabases()
            mapOf(
                Reading(DataSourceSchema.PlainDataBase, AccessModeSchema.Full) to mapOf("k" to "p", "j" to "q"),
                Reading(DataSourceSchema.PlainDataBase, batch("k")) to mapOf("k" to "p"),
                Reading(DataSourceSchema.SegmentedDataBase("seg"), AccessModeSchema.Full) to mapOf("k" to "s"),
                Reading(DataSourceSchema.SegmentedDataBase("seg"), batch("k", "x", allowMissing = true)) to mapOf("k" to "s")
            )
        }

        forEachCase(table) { (reading, expected) ->
            val result = whenever { read(reading) }

            then { assertEquals<Any?>(expected, result) }
        }
    }

    @Test
    fun aKeyThatIsNotInTheDatabaseFails() = dataTest {
        given { fillTheDatabases() }

        val failure = whenever { failure(Reading(DataSourceSchema.PlainDataBase, single("x"))) }

        then { assertIs<DataNotFoundException>(failure) }
    }

    private suspend fun EventHarness.fillTheDatabases() {
        repository.savePlainData("k", "p").getOrThrow()
        repository.savePlainData("j", "q").getOrThrow()
        repository.saveSegmentedData("seg", "k", "s").getOrThrow()
    }

    @Test
    fun aTileIsReadThroughItsDataKeyWhichAlsoNamesTheEntryInFullAndBatch() = dataTest {
        val results = whenever {
            listOf(
                read(Reading(DataSourceSchema.Tile("agree", "accepted"), single("ignored"))),
                read(Reading(DataSourceSchema.Tile("agree", "accepted"), single("ignored")), Reading(inline, batch("a"))),
                read(Reading(DataSourceSchema.Tile("agree", "accepted"), AccessModeSchema.Full)),
                read(Reading(DataSourceSchema.Tile("agree", "accepted"), batch("accepted")))
            )
        }

        then { assertEquals(listOf(true, mapOf("ignored" to true, "a" to 1), mapOf("accepted" to true), mapOf("accepted" to true)), results) }
    }

    @Test
    fun aTileThatExposesNothingIsMissingForSingleAndEmptyForFull() = dataTest {
        val (failures, full) = whenever {
            listOf(
                failure(Reading(DataSourceSchema.Tile("box", "k"), single("k"))),
                failure(Reading(DataSourceSchema.Tile("missing", "k"), single("k"))),
                failure(Reading(DataSourceSchema.Tile("box", "k"), batch("k")))
            ) to read(Reading(DataSourceSchema.Tile("box", "k"), AccessModeSchema.Full))
        }

        then {
            failures.forEach { assertIs<DataNotFoundException>(it) }
            assertEquals(emptyMap<String, Any?>(), full)
        }
    }

    @Test
    fun aFailedFullDatabaseReadAbortsWithTheThrowable() = eventTest(storage = true, additionalModule = failingStorage) { harness ->
        given {
            harness.runToEnd(get(Reading(DataSourceSchema.PlainDataBase, AccessModeSchema.Full)))
            assertIs<UnsupportedOperationException>(harness.dataOf("onFailure"))
            harness.received.clear()
        }

        whenever {
            harness.runToEnd(get(Reading(DataSourceSchema.SegmentedDataBase("seg"), AccessModeSchema.Full)))
        }

        then { assertIs<UnsupportedOperationException>(harness.dataOf("onFailure")) }
    }

    @Test
    fun aFailedReadOfAPlainKeyLooksLikeMissingData() = eventTest(storage = true, additionalModule = failingStorage) { harness ->
        whenever { harness.runToEnd(get(Reading(DataSourceSchema.PlainDataBase, single("k")))) }

        then { assertIs<DataNotFoundException>(harness.dataOf("onFailure")) }
    }

    @Test
    fun aFailedReadOfASegmentedKeyLooksLikeMissingData() = eventTest(storage = true, additionalModule = failingStorage) { harness ->
        whenever { harness.runToEnd(get(Reading(DataSourceSchema.SegmentedDataBase("seg"), single("k")))) }

        then { assertIs<DataNotFoundException>(harness.dataOf("onFailure")) }
    }

    @Test
    fun aFailedBatchReadLooksLikeMissingData() = eventTest(storage = true, additionalModule = failingStorage) { harness ->
        whenever {
            harness.runToEnd(get(Reading(DataSourceSchema.PlainDataBase, batch("k", allowMissing = true)), Reading(DataSourceSchema.SegmentedDataBase("seg"), batch("k", allowMissing = true))))
        }

        then { assertEquals(emptyMap<String, Any?>(), harness.dataOf("onSuccess")) }
    }
}
