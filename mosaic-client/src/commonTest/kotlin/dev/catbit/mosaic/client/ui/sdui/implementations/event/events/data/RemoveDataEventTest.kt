package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.data

import dev.catbit.mosaic.core.data.schemas.event.data.AccessModeSchema
import dev.catbit.mosaic.core.data.schemas.event.data.DataSourceSchema
import dev.catbit.mosaic.core.data.schemas.event.events.data.RemoveDataEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.data.RemoveDataEventSchema.Deletion
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

class RemoveDataEventTest : PlatformUiTest() {

    private fun remove(vararg deletions: Deletion) =
        RemoveDataEventSchema("remove", EventTriggers.onClick(), outcomes().toPersistentList(), deletions.toList().toPersistentList())

    private fun single(id: String) = AccessModeSchema.Single(id)
    private fun batch(vararg ids: String) = AccessModeSchema.Batch(ids.toList().toPersistentList(), allowMissingData = false, unwrapValuesToList = false)

    private fun EventHarness.fillHolders() {
        listOf("a", "b", "c").forEach {
            screen.holder.addPlainData(data = 1, dataId = it)
            screen.holder.addSegmentedData(data = 1, segmentId = "s", dataId = it)
            screen.holder.addSegmentedData(data = 1, segmentId = "t", dataId = it)
            applicationData.addPlainData(data = 1, dataId = it)
            applicationData.addSegmentedData(data = 1, segmentId = "s", dataId = it)
            applicationData.addSegmentedData(data = 1, segmentId = "t", dataId = it)
        }
    }

    @Test
    fun singleRemovesOneIdFromEveryHolderAndOnSuccessFiresWithoutData() = eventTest(storage = true) { harness ->
        given { harness.fillHolders() }

        whenever {
            harness.runToEnd(
                remove(
                    Deletion(DataSourceSchema.ScreenPlainData, single("a")),
                    Deletion(DataSourceSchema.ScreenSegmentedData("s"), single("a")),
                    Deletion(DataSourceSchema.ApplicationPlainData, single("a")),
                    Deletion(DataSourceSchema.ApplicationSegmentedData("s"), single("a"))
                )
            )
        }

        then {
            assertEquals(setOf("b", "c"), harness.screen.holder.getAllPlainData().keys)
            assertEquals(setOf("b", "c"), harness.screen.holder.getAllSegmentedData("s")!!.keys)
            assertEquals(setOf("a", "b", "c"), harness.screen.holder.getAllSegmentedData("t")!!.keys)
            assertEquals(setOf("b", "c"), harness.applicationData.getAllPlainData().keys)
            assertEquals(setOf("b", "c"), harness.applicationData.getAllSegmentedData("s")!!.keys)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun batchRemovesEveryListedIdIgnoringMissingOnes() = eventTest(storage = true) { harness ->
        given { harness.fillHolders() }

        whenever {
            harness.runToEnd(
                remove(
                    Deletion(DataSourceSchema.ScreenPlainData, batch("a", "b", "missing")),
                    Deletion(DataSourceSchema.ScreenSegmentedData("s"), batch("a", "b")),
                    Deletion(DataSourceSchema.ApplicationPlainData, batch("a", "b")),
                    Deletion(DataSourceSchema.ApplicationSegmentedData("s"), batch("a", "b"))
                )
            )
        }

        then {
            assertEquals(setOf("c"), harness.screen.holder.getAllPlainData().keys)
            assertEquals(setOf("c"), harness.screen.holder.getAllSegmentedData("s")!!.keys)
            assertEquals(setOf("c"), harness.applicationData.getAllPlainData().keys)
            assertEquals(setOf("c"), harness.applicationData.getAllSegmentedData("s")!!.keys)
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun fullWipesTheSourceAndOnlyThatSegment() = eventTest(storage = true) { harness ->
        given { harness.fillHolders() }

        whenever {
            harness.runToEnd(
                remove(
                    Deletion(DataSourceSchema.ScreenPlainData, AccessModeSchema.Full),
                    Deletion(DataSourceSchema.ScreenSegmentedData("s"), AccessModeSchema.Full),
                    Deletion(DataSourceSchema.ApplicationPlainData, AccessModeSchema.Full),
                    Deletion(DataSourceSchema.ApplicationSegmentedData("s"), AccessModeSchema.Full)
                )
            )
        }

        then {
            assertEquals(emptyMap(), harness.screen.holder.getAllPlainData())
            assertEquals(null, harness.screen.holder.getAllSegmentedData("s")?.takeIf { it.isNotEmpty() })
            assertEquals(setOf("a", "b", "c"), harness.screen.holder.getAllSegmentedData("t")!!.keys)
            assertEquals(emptyMap(), harness.applicationData.getAllPlainData())
            assertEquals(null, harness.applicationData.getAllSegmentedData("s")?.takeIf { it.isNotEmpty() })
            assertEquals(setOf("a", "b", "c"), harness.applicationData.getAllSegmentedData("t")!!.keys)
        }
    }

    @Test
    fun theDatabasesRemoveBySingleBatchAndFull() = eventTest(storage = true) { harness ->
        given {
            listOf("a", "b", "c", "d").forEach {
                harness.repository.savePlainData(it, "v").getOrThrow()
                harness.repository.saveSegmentedData("s", it, "v").getOrThrow()
                harness.repository.saveSegmentedData("t", it, "v").getOrThrow()
            }
            harness.runToEnd(
                remove(
                    Deletion(DataSourceSchema.PlainDataBase, single("a")),
                    Deletion(DataSourceSchema.PlainDataBase, batch("b", "c", "missing")),
                    Deletion(DataSourceSchema.SegmentedDataBase("s"), single("a")),
                    Deletion(DataSourceSchema.SegmentedDataBase("s"), batch("b", "c")),
                    Deletion(DataSourceSchema.SegmentedDataBase("t"), AccessModeSchema.Full)
                )
            )
            assertEquals(setOf("d"), harness.repository.getAllPlainData().getOrThrow().keys)
            assertEquals(setOf("d"), harness.repository.getAllSegmentedData("s").getOrThrow().keys)
            assertEquals(emptyMap(), harness.repository.getAllSegmentedData("t").getOrThrow())
            assertEquals(listOf("onSuccess"), harness.ran)
            harness.received.clear()
        }

        whenever {
            harness.runToEnd(remove(Deletion(DataSourceSchema.PlainDataBase, AccessModeSchema.Full)))
        }

        then {
            assertEquals(emptyMap(), harness.repository.getAllPlainData().getOrThrow())
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun navigationTileAndInlineSourcesAreIgnored() = eventTest(storage = true) { harness ->
        whenever {
            harness.runToEnd(
                remove(
                    Deletion(DataSourceSchema.ScreenNavigationData, AccessModeSchema.Full),
                    Deletion(DataSourceSchema.Tile("t", "k"), AccessModeSchema.Full),
                    Deletion(DataSourceSchema.Inline(emptyMap()), AccessModeSchema.Full)
                )
            )
        }

        then { assertEquals(listOf("onSuccess"), harness.ran) }
    }

    @Test
    fun aFailedDatabaseDeletionFiresOnFailureOnceAfterEveryDeletionWasAttempted() = eventTest(storage = true, additionalModule = failingStorage) { harness ->
        given { harness.fillHolders() }

        whenever {
            harness.runToEnd(
                remove(
                    Deletion(DataSourceSchema.PlainDataBase, single("a")),
                    Deletion(DataSourceSchema.PlainDataBase, batch("a")),
                    Deletion(DataSourceSchema.PlainDataBase, AccessModeSchema.Full),
                    Deletion(DataSourceSchema.SegmentedDataBase("s"), single("a")),
                    Deletion(DataSourceSchema.SegmentedDataBase("s"), batch("a")),
                    Deletion(DataSourceSchema.SegmentedDataBase("s"), AccessModeSchema.Full),
                    Deletion(DataSourceSchema.ScreenPlainData, AccessModeSchema.Full)
                )
            )
        }

        then {
            assertEquals(emptyMap(), harness.screen.holder.getAllPlainData())
            assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to null), harness.received)
        }
    }
}
