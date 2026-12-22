package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.data

import dev.catbit.mosaic.core.data.schemas.event.events.data.TransformDataEventSchema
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

class TransformDataEventTest {

    private val person = mapOf(
        "name" to "Ana",
        "age" to 30,
        "tags" to listOf("a", "b"),
        "address" to mapOf("city" to "Recife"),
        "nickname" to null
    )

    private fun transform(template: Any, applyPerItem: Boolean = false) =
        TransformDataEventSchema("transform", EventTriggers.onClick(), outcomes().toPersistentList(), template, applyPerItem)

    private suspend fun EventHarness.result(template: Any, data: Any?, applyPerItem: Boolean = false): Any? {
        received.clear()
        run(transform(template, applyPerItem), data = data)
        return dataOf("onSuccess")
    }

    private suspend fun EventHarness.failure(template: Any, data: Any?): Throwable {
        received.clear()
        run(transform(template), data = data)
        return assertIs<Throwable>(dataOf("onFailure"))
    }

    @Test
    fun aWholeRawPlaceholderKeepsTheNativeType() = eventTest { harness ->
        assertEquals(30, harness.result("<|age|>", person))
        assertEquals(listOf("a", "b"), harness.result("<|tags|>", person))
        assertEquals(mapOf("city" to "Recife"), harness.result("<|address|>", person))
    }

    @Test
    fun aWholeStringPlaceholderAlwaysGivesAString() = eventTest { harness ->
        assertEquals("30", harness.result("</age/>", person))
        assertEquals("null", harness.result("</nickname/>", person))
    }

    @Test
    fun anEmptyPathIsTheWholeValue() = eventTest { harness ->
        assertEquals(person, harness.result("<||>", person))
        assertEquals("7", harness.result("<//>", 7))
    }

    @Test
    fun textAroundPlaceholdersMakesAString() = eventTest { harness ->
        assertEquals("Ana is 30 from Recife", harness.result("<|name|> is </age/> from <|address.city|>", person))
    }

    @Test
    fun dotsFollowMapKeysAndBracketsFollowListItems() = eventTest { harness ->
        val data = mapOf("people" to listOf(mapOf("names" to listOf("x", "y"))))

        assertEquals("y", harness.result("<|people[0].names[1]|>", data))
        assertEquals("b", harness.result("<|[1]|>", listOf("a", "b")))
    }

    @Test
    fun mapAndListTemplatesAreAppliedToEveryValueAndOtherValuesPassThrough() = eventTest { harness ->
        val template = mapOf("who" to "<|name|>", "list" to listOf("</age/>", 5, true), "fixed" to 1.5)

        assertEquals(mapOf("who" to "Ana", "list" to listOf("30", 5, true), "fixed" to 1.5), harness.result(template, person))
        assertEquals("plain", harness.result("plain", person))
        assertEquals(42, harness.result(42, person))
    }

    @Test
    fun aKeyHoldingNullGivesNullWhenItIsTheWholeTemplate() = eventTest { harness ->
        assertEquals(null, harness.result("<|nickname|>", person))
        assertEquals(listOf("onSuccess"), harness.ran)
    }

    @Test
    fun applyPerItemAppliesTheTemplateToEachItemInOrder() = eventTest { harness ->
        val people = listOf(mapOf("name" to "Ana"), mapOf("name" to "Bia"))

        assertEquals(listOf("Hi Ana", "Hi Bia"), harness.result("Hi <|name|>", people, applyPerItem = true))
        assertEquals(listOf(1, 2), harness.result("<||>", listOf(1, 2), applyPerItem = true))
        assertEquals(emptyList<Any?>(), harness.result("<||>", emptyList<Any?>(), applyPerItem = true))
    }

    @Test
    fun withoutApplyPerItemAListIsTransformedAsAWhole() = eventTest { harness ->
        assertEquals("a", harness.result("<|[0]|>", listOf("a", "b")))
    }

    @Test
    fun applyPerItemOnAValueThatIsNotAListTransformsItAsAWhole() = eventTest { harness ->
        assertEquals("Ana", harness.result("<|name|>", person, applyPerItem = true))
    }

    @Test
    fun aMissingKeyFailsWithTheThrowableAndIsLogged() = eventTest { harness ->
        val failure = harness.failure("<|missing|>", person)

        assertIs<NoSuchElementException>(failure)
        assertEquals("Key 'missing' not found in map", failure.message)
        assertTrue(harness.screen.logger.errors.any { "missing" in it }, "${harness.screen.logger.errors}")
    }

    @Test
    fun aKeyOnSomethingThatIsNotAMapFails() = eventTest { harness ->
        assertEquals("Expected a Map for key 'x' but got String", harness.failure("<|name.x|>", person).message)
        assertEquals("Expected a Map for key 'x' but got null", harness.failure("<|x|>", null).message)
    }

    @Test
    fun anIndexOnSomethingThatIsNotAListFails() = eventTest { harness ->
        assertEquals("Expected a List for index [0] but got String", harness.failure("<|name[0]|>", person).message)
    }

    @Test
    fun anIndexOutOfRangeFails() = eventTest { harness ->
        assertIs<IndexOutOfBoundsException>(harness.failure("<|tags[2]|>", person))
        assertIs<IndexOutOfBoundsException>(harness.failure("<|tags[-1]|>", person))
    }

    @Test
    fun anIndexThatIsNotANumberFails() = eventTest { harness ->
        assertEquals("Invalid array index 'x' in path 'tags[x]'", harness.failure("<|tags[x]|>", person).message)
    }

    @Test
    fun aNullInsideSurroundingTextFails() = eventTest { harness ->
        assertEquals("Path 'nickname' resolved to null in mixed-content string", harness.failure("Hi <|nickname|>", person).message)
    }

    @Test
    fun applyTemplateFalseIsTheDefault() {
        assertEquals(false, TransformDataEventSchema("t", EventTriggers.onClick(), null, "x").applyPerItem)
    }
}
