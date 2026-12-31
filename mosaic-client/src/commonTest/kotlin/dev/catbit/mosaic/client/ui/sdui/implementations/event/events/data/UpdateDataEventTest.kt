package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.data

import dev.catbit.mosaic.core.data.schemas.event.data.DataSourceSchema
import dev.catbit.mosaic.core.data.schemas.event.events.data.UpdateDataEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.data.UpdateDataEventSchema.Update
import dev.catbit.mosaic.core.data.schemas.event.events.data.UpdateDataEventSchema.Update.UpdateDate
import dev.catbit.mosaic.core.data.schemas.event.events.data.UpdateDataEventSchema.Update.UpdateDate.Explicit.ExplicitValue
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals

class UpdateDataEventTest : PlatformUiTest() {

    private fun update(vararg updates: Update) =
        UpdateDataEventSchema("update", EventTriggers.onClick(), outcomes().toPersistentList(), updates.toList().toPersistentList())

    private fun inline(source: DataSourceSchema, vararg entries: Pair<String, Any?>) = Update(source, UpdateDate.Inline(mapOf(*entries)))

    @Test
    fun inlineEntriesAreWrittenToTheScreenHolderAndOnSuccessFiresWithoutData() = eventTest(storage = true) { harness ->
        whenever { harness.runToEnd(update(inline(DataSourceSchema.ScreenPlainData, "a" to 1, "b" to "x")), data = mapOf("c" to 3)) }

        then {
            assertEquals(mapOf<String, Any?>("a" to 1, "b" to "x"), harness.screen.holder.getAllPlainData())
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun incomingSpreadsAMapOfIncomingData() = eventTest(storage = true) { harness ->
        whenever { harness.runToEnd(update(Update(DataSourceSchema.ApplicationPlainData, UpdateDate.Incoming)), data = mapOf("a" to 1, "b" to 2)) }

        then {
            assertEquals(mapOf<String, Any?>("a" to 1, "b" to 2), harness.applicationData.getAllPlainData())
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun incomingDataThatIsNotAMapContributesNothingAndStillSucceeds() = eventTest(storage = true) { harness ->
        whenever { harness.runToEnd(update(Update(DataSourceSchema.ScreenPlainData, UpdateDate.Incoming)), data = "text") }

        then {
            assertEquals(emptyMap(), harness.screen.holder.getAllPlainData())
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun explicitWritesOneKnownIdFromIncomingDataOrALiteral() = eventTest(storage = true) { harness ->
        whenever {
            harness.runToEnd(
                update(
                    Update(DataSourceSchema.ScreenPlainData, UpdateDate.Explicit("whole", ExplicitValue.Incoming)),
                    Update(DataSourceSchema.ScreenPlainData, UpdateDate.Explicit("fixed", ExplicitValue.Inline(true)))
                ),
                data = "text"
            )
        }

        then { assertEquals(mapOf<String, Any?>("whole" to "text", "fixed" to true), harness.screen.holder.getAllPlainData()) }
    }

    @Test
    fun segmentedHoldersKeepEachSegmentApart() = eventTest(storage = true) { harness ->
        whenever {
            harness.runToEnd(
                update(
                    inline(DataSourceSchema.ScreenSegmentedData("s1"), "a" to 1),
                    inline(DataSourceSchema.ScreenSegmentedData("s2"), "a" to 2),
                    inline(DataSourceSchema.ApplicationSegmentedData("s1"), "b" to 3)
                )
            )
        }

        then {
            assertEquals(mapOf<String, Any?>("a" to 1), harness.screen.holder.getAllSegmentedData("s1"))
            assertEquals(mapOf<String, Any?>("a" to 2), harness.screen.holder.getAllSegmentedData("s2"))
            assertEquals(mapOf<String, Any?>("b" to 3), harness.applicationData.getAllSegmentedData("s1"))
        }
    }

    @Test
    fun theHoldersStoreAnExplicitNull() = eventTest(storage = true) { harness ->
        whenever { harness.runToEnd(update(inline(DataSourceSchema.ScreenPlainData, "gone" to null))) }

        then {
            assertEquals(mapOf<String, Any?>("gone" to null), harness.screen.holder.getAllPlainData())
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun laterUpdatesOfTheSameSourceOverwriteEarlierOnes() = eventTest(storage = true) { harness ->
        whenever {
            harness.runToEnd(update(inline(DataSourceSchema.ScreenPlainData, "a" to 1), inline(DataSourceSchema.ScreenPlainData, "a" to 2)))
        }

        then { assertEquals(mapOf<String, Any?>("a" to 2), harness.screen.holder.getAllPlainData()) }
    }

    @Test
    fun theDatabasesPersistTheEntriesAndSkipNulls() = eventTest(storage = true) { harness ->
        whenever {
            harness.runToEnd(
                update(
                    inline(DataSourceSchema.PlainDataBase, "a" to "one", "none" to null),
                    inline(DataSourceSchema.SegmentedDataBase("seg"), "b" to "two")
                )
            )
        }

        then {
            assertEquals(mapOf<String, Any>("a" to "one"), harness.repository.getAllPlainData().getOrThrow())
            assertEquals(mapOf<String, Any>("b" to "two"), harness.repository.getAllSegmentedData("seg").getOrThrow())
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun navigationTileAndInlineSourcesAreIgnored() = eventTest(storage = true) { harness ->
        whenever {
            harness.runToEnd(
                update(
                    inline(DataSourceSchema.ScreenNavigationData, "a" to 1),
                    inline(DataSourceSchema.Tile("t", "k"), "a" to 1),
                    inline(DataSourceSchema.Inline(emptyMap()), "a" to 1)
                )
            )
        }

        then {
            assertEquals(emptyMap(), harness.screen.holder.getAllNavigationData())
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun aFailedDatabaseWriteFiresOnFailureOnceAfterEveryWriteWasAttempted() = eventTest(storage = true, additionalModule = failingStorage) { harness ->
        whenever {
            harness.runToEnd(
                update(
                    inline(DataSourceSchema.PlainDataBase, "a" to 1),
                    inline(DataSourceSchema.SegmentedDataBase("seg"), "b" to 2),
                    inline(DataSourceSchema.ScreenPlainData, "c" to 3)
                )
            )
        }

        then {
            assertEquals(mapOf<String, Any?>("c" to 3), harness.screen.holder.getAllPlainData())
            assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to null), harness.received)
            assertEquals(2, harness.screen.logger.errors.count { "savePlainData" in it || "saveSegmentedData" in it }, "${harness.screen.logger.errors}")
        }
    }
}
