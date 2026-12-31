package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.data.transform_data

import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class TemplateProcessorTest {

    // ── <||> root passthrough ─────────────────────────────────────────────────

    @Test
    fun `root placeholder with String incomingData returns String`() = testCase {
        val result = whenever { TemplateProcessor.applyTemplate("<||>", "hello") }

        then { assertEquals("hello", result) }
    }

    @Test
    fun `root placeholder with Int incomingData returns Int preserving type`() = testCase {
        val result = whenever { TemplateProcessor.applyTemplate("<||>", 42) }

        then { assertEquals(42, result) }
    }

    @Test
    fun `root placeholder with Boolean incomingData returns Boolean preserving type`() = testCase {
        val result = whenever { TemplateProcessor.applyTemplate("<||>", true) }

        then { assertEquals(true, result) }
    }

    @Test
    fun `root placeholder with null incomingData returns null`() = testCase {
        val result = whenever { TemplateProcessor.applyTemplate("<||>", null) }

        then { assertNull(result) }
    }

    @Test
    fun `root placeholder with List incomingData returns same List`() = testCase {
        val list = given { listOf(1, 2, 3) }

        val result = whenever { TemplateProcessor.applyTemplate("<||>", list) }

        then { assertEquals(list, result) }
    }

    @Test
    fun `root placeholder with Map incomingData returns same Map`() = testCase {
        val map = given { mapOf("a" to 1) }

        val result = whenever { TemplateProcessor.applyTemplate("<||>", map) }

        then { assertEquals(map, result) }
    }

    @Test
    fun `root placeholder embedded in string coerces incomingData to String`() = testCase {
        val result = whenever { TemplateProcessor.applyTemplate("value=<||>", 42) }

        then { assertEquals("value=42", result) }
    }

    // ── Key path navigation ───────────────────────────────────────────────────

    @Test
    fun `single key resolves value from map`() = testCase {
        val data = given { mapOf("name" to "Rodrigo") }

        val result = whenever { TemplateProcessor.applyTemplate("<|name|>", data) }

        then { assertEquals("Rodrigo", result) }
    }

    @Test
    fun `nested dot path resolves deeply`() = testCase {
        val data = given { mapOf("user" to mapOf("address" to mapOf("city" to "SP"))) }

        val result = whenever { TemplateProcessor.applyTemplate("<|user.address.city|>", data) }

        then { assertEquals("SP", result) }
    }

    @Test
    fun `key resolving to Int preserves native type when sole placeholder`() = testCase {
        val data = given { mapOf("age" to 30) }

        val result = whenever { TemplateProcessor.applyTemplate("<|age|>", data) }

        then { assertEquals(30, result) }
    }

    @Test
    fun `key resolving to Boolean preserves native type when sole placeholder`() = testCase {
        val data = given { mapOf("active" to false) }

        val result = whenever { TemplateProcessor.applyTemplate("<|active|>", data) }

        then { assertEquals(false, result) }
    }

    // ── Array index navigation ────────────────────────────────────────────────

    @Test
    fun `array index accesses correct element`() = testCase {
        val data = given { mapOf("items" to listOf("a", "b", "c")) }

        val result = whenever { TemplateProcessor.applyTemplate("<|items[1]|>", data) }

        then { assertEquals("b", result) }
    }

    @Test
    fun `nested array and key navigation`() = testCase {
        val data = given { mapOf("people" to listOf(mapOf("name" to "Alice"), mapOf("name" to "Bob"))) }

        val result = whenever { TemplateProcessor.applyTemplate("<|people[1].name|>", data) }

        then { assertEquals("Bob", result) }
    }

    @Test
    fun `root list accessed directly via index`() = testCase {
        val data = given { listOf("x", "y", "z") }

        val result = whenever { TemplateProcessor.applyTemplate("<|[2]|>", data) }

        then { assertEquals("z", result) }
    }

    @Test
    fun `deep nested array path`() = testCase {
        val data = given { mapOf("a" to listOf(mapOf("b" to listOf(10, 20, 30)))) }

        val result = whenever { TemplateProcessor.applyTemplate("<|a[0].b[1]|>", data) }

        then { assertEquals(20, result) }
    }

    // ── Mixed content strings ─────────────────────────────────────────────────

    @Test
    fun `mixed content string substitutes multiple placeholders`() = testCase {
        val data = given { mapOf("first" to "John", "last" to "Doe") }

        val result = whenever { TemplateProcessor.applyTemplate("<|first|> <|last|>", data) }

        then { assertEquals("John Doe", result) }
    }

    @Test
    fun `mixed content string coerces Int to String`() = testCase {
        val data = given { mapOf("score" to 99) }

        val result = whenever { TemplateProcessor.applyTemplate("Score: <|score|>", data) }

        then { assertEquals("Score: 99", result) }
    }

    // ── Recursive template structures ─────────────────────────────────────────

    @Test
    fun `map template applies placeholders to each value`() = testCase {
        val data = given { mapOf("a" to 1, "b" to "two") }

        val template = given { mapOf("x" to "<|a|>", "y" to "<|b|>") }

        val result = whenever { TemplateProcessor.applyTemplate(template, data) }

        then { assertEquals(mapOf("x" to 1, "y" to "two"), result) }
    }

    @Test
    fun `list template applies placeholders to each element`() = testCase {
        val data = given { mapOf("n" to 7) }

        val template = given { listOf("<|n|>", "literal", "<|n|>") }

        val result = whenever { TemplateProcessor.applyTemplate(template, data) }

        then { assertEquals(listOf(7, "literal", 7), result) }
    }

    @Test
    fun `nested map template resolves deeply`() = testCase {
        val data = given { mapOf("user" to mapOf("name" to "Ana", "age" to 25)) }

        val template = given { mapOf("info" to mapOf("label" to "<|user.name|>", "value" to "<|user.age|>")) }

        val result = whenever { TemplateProcessor.applyTemplate(template, data) }

        then { assertEquals(mapOf("info" to mapOf("label" to "Ana", "value" to 25)), result) }
    }

    @Test
    fun `root placeholder inside map template returns incomingData as-is`() = testCase {
        val data = given { listOf(1, 2, 3) }

        val template = given { mapOf("items" to "<||>") }

        val result = whenever { TemplateProcessor.applyTemplate(template, data) }

        then { assertEquals(mapOf("items" to listOf(1, 2, 3)), result) }
    }

    // ── Non-placeholder passthrough ───────────────────────────────────────────

    @Test
    fun `number template is returned as-is`() = testCase {
        val result = whenever { TemplateProcessor.applyTemplate(123, null) }

        then { assertEquals(123, result) }
    }

    @Test
    fun `boolean template is returned as-is`() = testCase {
        val result = whenever { TemplateProcessor.applyTemplate(false, null) }

        then { assertEquals(false, result) }
    }

    @Test
    fun `null template is returned as-is`() = testCase {
        val result = whenever { TemplateProcessor.applyTemplate(null, null) }

        then { assertNull(result) }
    }

    @Test
    fun `string without placeholders is returned as-is`() = testCase {
        val result = whenever { TemplateProcessor.applyTemplate("static", null) }

        then { assertEquals("static", result) }
    }

    // ── Error scenarios ───────────────────────────────────────────────────────

    @Test
    fun `missing key throws NoSuchElementException`() = testCase {
        val data = given { mapOf("a" to 1) }

        val failure = whenever { failureOf { TemplateProcessor.applyTemplate("<|missing|>", data) } }

        then { assertIs<NoSuchElementException>(failure) }
    }

    @Test
    fun `key navigation on non-map throws IllegalArgumentException`() = testCase {
        val failure = whenever { failureOf { TemplateProcessor.applyTemplate("<|key|>", "not a map") } }

        then { assertIs<IllegalArgumentException>(failure) }
    }

    @Test
    fun `index out of bounds throws IndexOutOfBoundsException`() = testCase {
        val data = given { mapOf("items" to listOf("a")) }

        val failure = whenever { failureOf { TemplateProcessor.applyTemplate("<|items[5]|>", data) } }

        then { assertIs<IndexOutOfBoundsException>(failure) }
    }

    @Test
    fun `index navigation on non-list throws IllegalArgumentException`() = testCase {
        val data = given { mapOf("items" to "not a list") }

        val failure = whenever { failureOf { TemplateProcessor.applyTemplate("<|items[0]|>", data) } }

        then { assertIs<IllegalArgumentException>(failure) }
    }

    @Test
    fun `invalid non-integer index throws IllegalArgumentException`() = testCase {
        val data = given { mapOf("items" to listOf("a")) }

        val failure = whenever { failureOf { TemplateProcessor.applyTemplate("<|items[abc]|>", data) } }

        then { assertIs<IllegalArgumentException>(failure) }
    }

    @Test
    fun `mixed content string with null-resolving placeholder throws IllegalArgumentException`() = testCase {
        val data = given { mapOf("value" to null) }

        val failure = whenever { failureOf { TemplateProcessor.applyTemplate("prefix-<|value|>", data) } }

        then { assertIs<IllegalArgumentException>(failure) }
    }

    // ── </...> root passthrough (always coerces to String) ────────────────────

    @Test
    fun `slash root placeholder with String incomingData returns String`() = testCase {
        val result = whenever { TemplateProcessor.applyTemplate("<//>", "hello") }

        then { assertEquals("hello", result) }
    }

    @Test
    fun `slash root placeholder with Int incomingData coerces to String`() = testCase {
        val result = whenever { TemplateProcessor.applyTemplate("<//>", 42) }

        then { assertEquals("42", result) }
    }

    @Test
    fun `slash root placeholder with Boolean incomingData coerces to String`() = testCase {
        val result = whenever { TemplateProcessor.applyTemplate("<//>", true) }

        then { assertEquals("true", result) }
    }

    @Test
    fun `slash root placeholder with null incomingData coerces to the literal string null`() = testCase {
        val result = whenever { TemplateProcessor.applyTemplate("<//>", null) }

        then { assertEquals("null", result) }
    }

    @Test
    fun `slash root placeholder with List incomingData coerces to its String form`() = testCase {
        val result = whenever { TemplateProcessor.applyTemplate("<//>", listOf(1, 2, 3)) }

        then { assertEquals("[1, 2, 3]", result) }
    }

    @Test
    fun `slash root placeholder with Map incomingData coerces to its String form`() = testCase {
        val result = whenever { TemplateProcessor.applyTemplate("<//>", mapOf("a" to 1)) }

        then { assertEquals("{a=1}", result) }
    }

    // ── </key> path navigation (always coerces to String) ─────────────────────

    @Test
    fun `slash key resolving to Int coerces to String as sole placeholder`() = testCase {
        val data = given { mapOf("age" to 30) }

        val result = whenever { TemplateProcessor.applyTemplate("</age/>", data) }

        then { assertEquals("30", result) }
    }

    @Test
    fun `slash key resolving to Boolean coerces to String as sole placeholder`() = testCase {
        val data = given { mapOf("active" to false) }

        val result = whenever { TemplateProcessor.applyTemplate("</active/>", data) }

        then { assertEquals("false", result) }
    }

    @Test
    fun `slash nested dot path resolves deeply and stays String`() = testCase {
        val data = given { mapOf("user" to mapOf("address" to mapOf("city" to "SP"))) }

        val result = whenever { TemplateProcessor.applyTemplate("</user.address.city/>", data) }

        then { assertEquals("SP", result) }
    }

    @Test
    fun `slash array index accesses correct element`() = testCase {
        val data = given { mapOf("items" to listOf("a", "b", "c")) }

        val result = whenever { TemplateProcessor.applyTemplate("</items[1]/>", data) }

        then { assertEquals("b", result) }
    }

    // ── Mixed content and recursive templates behave the same for both delimiters ──

    @Test
    fun `slash mixed content string coerces Int to String same as pipe`() = testCase {
        val data = given { mapOf("score" to 99) }

        val result = whenever { TemplateProcessor.applyTemplate("Score: </score/>", data) }

        then { assertEquals("Score: 99", result) }
    }

    @Test
    fun `map template with slash placeholders coerces every value to String`() = testCase {
        val data = given { mapOf("a" to 1, "b" to "two") }

        val template = given { mapOf("x" to "</a/>", "y" to "</b/>") }

        val result = whenever { TemplateProcessor.applyTemplate(template, data) }

        then { assertEquals(mapOf("x" to "1", "y" to "two"), result) }
    }

    // ── Mismatched delimiters are not a placeholder ────────────────────────────

    @Test
    fun `pipe opening with slash closing is left as literal text`() = testCase {
        val result = whenever { TemplateProcessor.applyTemplate("<|path/>", mapOf("path" to "x")) }

        then { assertEquals("<|path/>", result) }
    }

    // ── Error scenarios (shared path-resolution logic, delimiter-agnostic) ────

    @Test
    fun `slash missing key throws NoSuchElementException`() = testCase {
        val data = given { mapOf("a" to 1) }

        val failure = whenever { failureOf { TemplateProcessor.applyTemplate("</missing/>", data) } }

        then { assertIs<NoSuchElementException>(failure) }
    }

    @Test
    fun `slash index out of bounds throws IndexOutOfBoundsException`() = testCase {
        val data = given { mapOf("items" to listOf("a")) }

        val failure = whenever { failureOf { TemplateProcessor.applyTemplate("</items[5]/>", data) } }

        then { assertIs<IndexOutOfBoundsException>(failure) }
    }
}
