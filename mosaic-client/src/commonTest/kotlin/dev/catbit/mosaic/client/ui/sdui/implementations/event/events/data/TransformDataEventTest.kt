package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.data

import dev.catbit.mosaic.core.data.schemas.event.events.data.TransformDataEventSchema
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.test.testCase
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
        val results = whenever { listOf(harness.result("<|age|>", person), harness.result("<|tags|>", person), harness.result("<|address|>", person)) }

        then { assertEquals(listOf(30, listOf("a", "b"), mapOf("city" to "Recife")), results) }
    }

    @Test
    fun aWholeStringPlaceholderAlwaysGivesAString() = eventTest { harness ->
        val results = whenever { listOf(harness.result("</age/>", person), harness.result("</nickname/>", person)) }

        then { assertEquals(listOf("30", "null"), results) }
    }

    @Test
    fun anEmptyPathIsTheWholeValue() = eventTest { harness ->
        val results = whenever { listOf(harness.result("<||>", person), harness.result("<//>", 7)) }

        then { assertEquals(listOf(person, "7"), results) }
    }

    @Test
    fun textAroundPlaceholdersMakesAString() = eventTest { harness ->
        val result = whenever { harness.result("<|name|> is </age/> from <|address.city|>", person) }

        then { assertEquals("Ana is 30 from Recife", result) }
    }

    @Test
    fun dotsFollowMapKeysAndBracketsFollowListItems() = eventTest { harness ->
        val data = given { mapOf("people" to listOf(mapOf("names" to listOf("x", "y")))) }

        val results = whenever {
            listOf(
                harness.result("<|people[0].names[1]|>", data),
                harness.result("<|[1]|>", listOf("a", "b"))
            )
        }

        then { assertEquals<List<Any?>>(listOf("y", "b"), results) }
    }

    @Test
    fun mapAndListTemplatesAreAppliedToEveryValueAndOtherValuesPassThrough() = eventTest { harness ->
        val template = given { mapOf("who" to "<|name|>", "list" to listOf("</age/>", 5, true), "fixed" to 1.5) }

        val results = whenever {
            listOf(
                harness.result(template, person),
                harness.result("plain", person),
                harness.result(42, person)
            )
        }

        then { assertEquals<List<Any?>>(listOf(mapOf("who" to "Ana", "list" to listOf("30", 5, true), "fixed" to 1.5), "plain", 42), results) }
    }

    @Test
    fun aKeyHoldingNullGivesNullWhenItIsTheWholeTemplate() = eventTest { harness ->
        val result = whenever { harness.result("<|nickname|>", person) }

        then {
            assertEquals(null, result)
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun applyPerItemAppliesTheTemplateToEachItemInOrder() = eventTest { harness ->
        val people = given { listOf(mapOf("name" to "Ana"), mapOf("name" to "Bia")) }

        val results = whenever {
            listOf(
                harness.result("Hi <|name|>", people, applyPerItem = true),
                harness.result("<||>", listOf(1, 2), applyPerItem = true),
                harness.result("<||>", emptyList<Any?>(), applyPerItem = true)
            )
        }

        then { assertEquals<List<Any?>>(listOf(listOf("Hi Ana", "Hi Bia"), listOf(1, 2), emptyList<Any?>()), results) }
    }

    @Test
    fun withoutApplyPerItemAListIsTransformedAsAWhole() = eventTest { harness ->
        val result = whenever { harness.result("<|[0]|>", listOf("a", "b")) }

        then { assertEquals("a", result) }
    }

    @Test
    fun applyPerItemOnAValueThatIsNotAListTransformsItAsAWhole() = eventTest { harness ->
        val result = whenever { harness.result("<|name|>", person, applyPerItem = true) }

        then { assertEquals("Ana", result) }
    }

    @Test
    fun aMissingKeyFailsWithTheThrowableAndIsLogged() = eventTest { harness ->
        val failure = whenever { harness.failure("<|missing|>", person) }

        then {
            assertIs<NoSuchElementException>(failure)
            assertEquals("Key 'missing' not found in map", failure.message)
            assertTrue(harness.screen.logger.errors.any { "missing" in it }, "${harness.screen.logger.errors}")
        }
    }

    @Test
    fun aKeyOnSomethingThatIsNotAMapFails() = eventTest { harness ->
        val results = whenever { listOf(harness.failure("<|name.x|>", person).message, harness.failure("<|x|>", null).message) }

        then { assertEquals(listOf("Expected a Map for key 'x' but got String", "Expected a Map for key 'x' but got null"), results) }
    }

    @Test
    fun anIndexOnSomethingThatIsNotAListFails() = eventTest { harness ->
        val result = whenever { harness.failure("<|name[0]|>", person).message }

        then { assertEquals("Expected a List for index [0] but got String", result) }
    }

    @Test
    fun anIndexOutOfRangeFails() = eventTest { harness ->
        forEachCase(listOf("<|tags[2]|>", "<|tags[-1]|>")) { template ->
            val failure = whenever { harness.failure(template, person) }

            then { assertIs<IndexOutOfBoundsException>(failure) }
        }
    }

    @Test
    fun anIndexThatIsNotANumberFails() = eventTest { harness ->
        val result = whenever { harness.failure("<|tags[x]|>", person).message }

        then { assertEquals("Invalid array index 'x' in path 'tags[x]'", result) }
    }

    @Test
    fun aNullInsideSurroundingTextFails() = eventTest { harness ->
        val result = whenever { harness.failure("Hi <|nickname|>", person).message }

        then { assertEquals("Path 'nickname' resolved to null in mixed-content string", result) }
    }

    @Test
    fun applyTemplateFalseIsTheDefault() = testCase {
        val event = whenever { TransformDataEventSchema("t", EventTriggers.onClick(), null, "x") }

        then { assertEquals(false, event.applyPerItem) }
    }
}
