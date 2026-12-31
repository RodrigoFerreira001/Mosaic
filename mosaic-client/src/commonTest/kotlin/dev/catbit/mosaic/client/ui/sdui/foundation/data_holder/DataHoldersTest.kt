package dev.catbit.mosaic.client.ui.sdui.foundation.data_holder

import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

abstract class DataHolderContract {

    protected interface Store {
        fun addPlain(data: Any?, id: String)
        fun addSegmented(data: Any?, segment: String, id: String)
        fun removePlain(id: String)
        fun removeSegmented(segment: String, id: String)
        fun plain(id: String): Any?
        fun allPlain(): Map<String, Any?>
        fun segmented(id: String, segment: String): Any?
        fun allSegmented(segment: String): Map<String, Any?>?
        fun wipePlain()
        fun wipeSegment(segment: String)
        fun wipeSegments()
    }

    protected abstract fun newStore(): Store

    @Test
    fun plainEntriesAreKeptReplacedAndRemoved() = testCase {
        val store = given { newStore() }

        given {
            store.addPlain("Ana", "name")
            store.addPlain(null, "nickname")
            store.addPlain(30, "age")
            store.addPlain(31, "age")
        }

        val before = given { store.allPlain() }

        whenever {
            store.removePlain("name")
            store.removePlain("missing")
        }

        then {
            assertEquals(mapOf("name" to "Ana", "nickname" to null, "age" to 31), before)
            assertEquals(mapOf("nickname" to null, "age" to 31), store.allPlain())
            assertEquals(31, store.plain("age"))
            assertNull(store.plain("name"))
        }
    }

    @Test
    fun segmentsKeepTheirEntriesApart() = testCase {
        val store = given { newStore() }

        whenever {
            store.addSegmented("a1", "a", "x")
            store.addSegmented("a2", "a", "y")
            store.addSegmented("b1", "b", "x")
            store.removeSegmented("a", "y")
            store.removeSegmented("nowhere", "x")
        }

        then {
            assertEquals("a1", store.segmented("x", "a"))
            assertEquals("b1", store.segmented("x", "b"))
            assertNull(store.segmented("y", "a"))
            assertNull(store.segmented("x", "nowhere"))
            assertEquals(mapOf("x" to "a1"), store.allSegmented("a"))
            assertNull(store.allSegmented("nowhere"))
            assertEquals(emptyMap(), store.allPlain())
        }
    }

    @Test
    fun wipingASegmentLeavesTheOthers() = testCase {
        val store = given { newStore() }

        given {
            store.addPlain("p", "plain")
            store.addSegmented("a1", "a", "x")
            store.addSegmented("b1", "b", "x")
        }

        whenever {
            store.wipeSegment("a")
            store.wipeSegment("nowhere")
        }

        then {
            assertEquals(emptyMap(), store.allSegmented("a"))
            assertEquals(mapOf("x" to "b1"), store.allSegmented("b"))
        }
    }

    @Test
    fun wipingThePlainDataLeavesTheSegments() = testCase {
        val store = given { newStore() }

        given {
            store.addPlain("p", "plain")
            store.addSegmented("a1", "a", "x")
            store.addSegmented("b1", "b", "x")
        }

        whenever { store.wipePlain() }

        then {
            assertEquals(emptyMap(), store.allPlain())
            assertEquals("b1", store.segmented("x", "b"))
        }
    }

    @Test
    fun wipingTheSegmentsLeavesThePlainData() = testCase {
        val store = given { newStore() }

        given {
            store.addPlain("p", "plain")
            store.addSegmented("a1", "a", "x")
            store.addSegmented("b1", "b", "x")
        }

        whenever { store.wipeSegments() }

        then {
            assertNull(store.allSegmented("a"))
            assertNull(store.allSegmented("b"))
            assertEquals("p", store.plain("plain"))
        }
    }
}

class ApplicationDataHolderTest : DataHolderContract() {

    override fun newStore(): Store = object : Store {
        val holder = DefaultApplicationDataHolder()
        override fun addPlain(data: Any?, id: String) = holder.addPlainData(data, id)
        override fun addSegmented(data: Any?, segment: String, id: String) = holder.addSegmentedData(data, segment, id)
        override fun removePlain(id: String) = holder.removePlainData(id)
        override fun removeSegmented(segment: String, id: String) = holder.removeSegmentedData(segment, id)
        override fun plain(id: String) = holder.getPlainData(id)
        override fun allPlain() = holder.getAllPlainData()
        override fun segmented(id: String, segment: String) = holder.getSegmentedData(id, segment)
        override fun allSegmented(segment: String) = holder.getAllSegmentedData(segment)
        override fun wipePlain() = holder.wipePlainData()
        override fun wipeSegment(segment: String) = holder.wipeSegmentedData(segment)
        override fun wipeSegments() = holder.wipeSegmentedData()
    }
}

class ScreenDataHolderTest : DataHolderContract() {

    private fun screenStore(holder: ScreenDataHolder): Store = object : Store {
        override fun addPlain(data: Any?, id: String) = holder.addPlainData(data, id)
        override fun addSegmented(data: Any?, segment: String, id: String) = holder.addSegmentedData(data, segment, id)
        override fun removePlain(id: String) = holder.removePlainData(id)
        override fun removeSegmented(segment: String, id: String) = holder.removeSegmentedData(segment, id)
        override fun plain(id: String) = holder.getPlainData(id)
        override fun allPlain() = holder.getAllPlainData()
        override fun segmented(id: String, segment: String) = holder.getSegmentedData(id, segment)
        override fun allSegmented(segment: String) = holder.getAllSegmentedData(segment)
        override fun wipePlain() = holder.wipePlainData()
        override fun wipeSegment(segment: String) = holder.wipeSegmentedData(segment)
        override fun wipeSegments() = holder.wipeSegmentedData()
    }

    override fun newStore() = screenStore(DefaultScreenDataHolder(emptyMap()))

    @Test
    fun navigationDataIsReadOnlyAndSurvivesEveryWipe() = testCase {
        val holder = given { DefaultScreenDataHolder(mapOf("id" to "42")) }
        val store = given { screenStore(holder) }

        whenever {
            store.addPlain("other", "id")
            store.wipePlain()
            store.wipeSegments()
        }

        then {
            assertEquals("42", holder.getNavigationData("id"))
            assertNull(holder.getNavigationData("missing"))
            assertEquals(mapOf<String, Any>("id" to "42"), holder.getAllNavigationData())
            assertTrue(holder.getAllPlainData().isEmpty())
        }
    }
}
