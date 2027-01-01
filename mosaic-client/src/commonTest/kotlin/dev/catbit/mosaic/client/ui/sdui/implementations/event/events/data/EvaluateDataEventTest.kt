package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.data

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.core.data.schemas.event.data.AccessModeSchema
import dev.catbit.mosaic.core.data.schemas.event.data.DataSourceSchema
import dev.catbit.mosaic.core.data.schemas.event.events.data.EvaluateDataEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.data.EvaluateDataEventSchema.Expression
import dev.catbit.mosaic.core.data.schemas.event.events.data.EvaluateDataEventSchema.Expression.DataExpression
import dev.catbit.mosaic.core.data.schemas.event.events.data.EvaluateDataEventSchema.Expression.DataExpression.Data
import dev.catbit.mosaic.core.data.schemas.event.events.data.EvaluateDataEventSchema.Expression.DataExpression.Operation
import kotlinx.datetime.LocalDateTime
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.withEventHarness
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class EvaluateDataEventTest : PlatformUiTest() {

    private val tiles = listOf(checkbox("agree", checked = true), column("box"))
    private val saturday = LocalDateTime(2026, 12, 19, 10, 30)
    private val monday = LocalDateTime(2026, 12, 21, 10, 30)

    private fun evaluate(expression: Expression) =
        EvaluateDataEventSchema("evaluate", EventTriggers.onClick(), outcomes().toPersistentList(), expression)

    private fun incoming(operation: Operation) = DataExpression(Data.IncomingData, operation)

    private fun reading(source: DataSourceSchema, mode: AccessModeSchema, operation: Operation) =
        DataExpression(Data.DataSourceData(Data.DataSourceData.Reading(source, mode)), operation)

    private fun batch(vararg ids: String, unwrap: Boolean = false) =
        AccessModeSchema.Batch(ids.toList().toPersistentList(), allowMissingData = true, unwrapValuesToList = unwrap)

    private fun dataTest(block: suspend TestCase<EventHarness>.() -> Unit) =
        withEventHarness(tiles, storage = true, navigationData = mapOf("from" to "home")) { harness -> testCase(harness) { block() } }

    private suspend fun EventHarness.outcome(expression: Expression, data: Any? = null): Pair<String, Any?> {
        received.clear()
        runToEnd(evaluate(expression), data = data)
        return received.single()
    }

    private suspend fun EventHarness.isTrue(expression: Expression, data: Any? = null) = outcome(expression, data).first == "onSuccess"

    private val cases: List<Triple<Any?, Operation, Boolean>> = listOf(
        Triple(null, Operation.NullOperation.IsNull, true),
        Triple("x", Operation.NullOperation.IsNull, false),
        Triple("x", Operation.NullOperation.IsNotNull, true),
        Triple(null, Operation.NullOperation.IsNotNull, false),

        Triple("abc", Operation.StringOperation.IsEqualsTo("abc"), true),
        Triple("abc", Operation.StringOperation.IsEqualsTo("ABC"), false),
        Triple("abc", Operation.StringOperation.IsLengthSmallerThan(4), true),
        Triple("abc", Operation.StringOperation.IsLengthSmallerThan(3), false),
        Triple("abc", Operation.StringOperation.IsLengthSmallerThanOrEquals(3), true),
        Triple("abc", Operation.StringOperation.IsLengthSmallerThanOrEquals(2), false),
        Triple("abc", Operation.StringOperation.IsLengthEqualsTo(3), true),
        Triple("abc", Operation.StringOperation.IsLengthEqualsTo(2), false),
        Triple("abc", Operation.StringOperation.IsLengthBiggerThan(2), true),
        Triple("abc", Operation.StringOperation.IsLengthBiggerThan(3), false),
        Triple("abc", Operation.StringOperation.IsLengthBiggerThanOrEquals(3), true),
        Triple("abc", Operation.StringOperation.IsLengthBiggerThanOrEquals(4), false),
        Triple("abc", Operation.StringOperation.MatchesRegex("a.c"), true),
        Triple("abcd", Operation.StringOperation.MatchesRegex("a.c"), false),
        Triple("abc", Operation.StringOperation.Contains("bc"), true),
        Triple("abc", Operation.StringOperation.Contains("x"), false),
        Triple("abc", Operation.StringOperation.StartsWith("ab"), true),
        Triple("abc", Operation.StringOperation.StartsWith("bc"), false),
        Triple("abc", Operation.StringOperation.EndsWith("bc"), true),
        Triple("abc", Operation.StringOperation.EndsWith("ab"), false),
        Triple("abc", Operation.StringOperation.EqualsIgnoreCase("ABC"), true),
        Triple("abc", Operation.StringOperation.EqualsIgnoreCase("abd"), false),
        Triple(" ", Operation.StringOperation.IsBlank, true),
        Triple("a", Operation.StringOperation.IsBlank, false),
        Triple("a", Operation.StringOperation.IsNotBlank, true),
        Triple(" ", Operation.StringOperation.IsNotBlank, false),
        Triple(3, Operation.StringOperation.IsLengthEqualsTo(1), false),
        Triple(3, Operation.StringOperation.IsBlank, false),

        Triple(4, Operation.IntOperation.IsEven, true),
        Triple(3, Operation.IntOperation.IsEven, false),
        Triple(3, Operation.IntOperation.IsOdd, true),
        Triple(4, Operation.IntOperation.IsOdd, false),
        Triple(3, Operation.IntOperation.IsSmallerThan(4), true),
        Triple(4, Operation.IntOperation.IsSmallerThan(4), false),
        Triple(4, Operation.IntOperation.IsSmallerThanOrEquals(4), true),
        Triple(5, Operation.IntOperation.IsSmallerThanOrEquals(4), false),
        Triple(4, Operation.IntOperation.IsEqualsTo(4), true),
        Triple(5, Operation.IntOperation.IsEqualsTo(4), false),
        Triple(5, Operation.IntOperation.IsBiggerThan(4), true),
        Triple(4, Operation.IntOperation.IsBiggerThan(4), false),
        Triple(4, Operation.IntOperation.IsBiggerThanOrEquals(4), true),
        Triple(3, Operation.IntOperation.IsBiggerThanOrEquals(4), false),
        Triple(4L, Operation.IntOperation.IsEqualsTo(4), false),
        Triple("4", Operation.IntOperation.IsEven, false),

        Triple(3L, Operation.LongOperation.IsSmallerThan(4L), true),
        Triple(4L, Operation.LongOperation.IsSmallerThan(4L), false),
        Triple(4L, Operation.LongOperation.IsSmallerThanOrEquals(4L), true),
        Triple(5L, Operation.LongOperation.IsSmallerThanOrEquals(4L), false),
        Triple(4L, Operation.LongOperation.IsEqualsTo(4L), true),
        Triple(5L, Operation.LongOperation.IsEqualsTo(4L), false),
        Triple(5L, Operation.LongOperation.IsBiggerThan(4L), true),
        Triple(4L, Operation.LongOperation.IsBiggerThan(4L), false),
        Triple(4L, Operation.LongOperation.IsBiggerThanOrEquals(4L), true),
        Triple(3L, Operation.LongOperation.IsBiggerThanOrEquals(4L), false),
        Triple(4, Operation.LongOperation.IsEqualsTo(4L), false),

        Triple(1.5f, Operation.FloatOperation.IsSmallerThan(2f), true),
        Triple(2f, Operation.FloatOperation.IsSmallerThan(2f), false),
        Triple(2f, Operation.FloatOperation.IsSmallerThanOrEquals(2f), true),
        Triple(2.5f, Operation.FloatOperation.IsSmallerThanOrEquals(2f), false),
        Triple(2f, Operation.FloatOperation.IsEqualsTo(2f), true),
        Triple(2.5f, Operation.FloatOperation.IsEqualsTo(2f), false),
        Triple(2.5f, Operation.FloatOperation.IsBiggerThan(2f), true),
        Triple(2f, Operation.FloatOperation.IsBiggerThan(2f), false),
        Triple(2f, Operation.FloatOperation.IsBiggerThanOrEquals(2f), true),
        Triple(1.5f, Operation.FloatOperation.IsBiggerThanOrEquals(2f), false),
        Triple(2.0, Operation.FloatOperation.IsEqualsTo(2f), false),

        Triple(1.5, Operation.DoubleOperation.IsSmallerThan(2.0), true),
        Triple(2.0, Operation.DoubleOperation.IsSmallerThan(2.0), false),
        Triple(2.0, Operation.DoubleOperation.IsSmallerThanOrEquals(2.0), true),
        Triple(2.5, Operation.DoubleOperation.IsSmallerThanOrEquals(2.0), false),
        Triple(2.0, Operation.DoubleOperation.IsEqualsTo(2.0), true),
        Triple(2.5, Operation.DoubleOperation.IsEqualsTo(2.0), false),
        Triple(2.5, Operation.DoubleOperation.IsBiggerThan(2.0), true),
        Triple(2.0, Operation.DoubleOperation.IsBiggerThan(2.0), false),
        Triple(2.0, Operation.DoubleOperation.IsBiggerThanOrEquals(2.0), true),
        Triple(1.5, Operation.DoubleOperation.IsBiggerThanOrEquals(2.0), false),
        Triple(2, Operation.DoubleOperation.IsEqualsTo(2.0), false),

        Triple(true, Operation.BooleanOperation.IsTrue, true),
        Triple(false, Operation.BooleanOperation.IsTrue, false),
        Triple(false, Operation.BooleanOperation.IsFalse, true),
        Triple(true, Operation.BooleanOperation.IsFalse, false),
        Triple("true", Operation.BooleanOperation.IsTrue, false),
        Triple(null, Operation.BooleanOperation.IsFalse, false),

        Triple(mapOf("a" to 1), Operation.MapOperation.ContainsKey("a"), true),
        Triple(mapOf("a" to 1), Operation.MapOperation.ContainsKey("b"), false),
        Triple(mapOf("a" to 1), Operation.MapOperation.ContainsValue(1), true),
        Triple(mapOf("a" to 1), Operation.MapOperation.ContainsValue(2), false),
        Triple(emptyMap<String, Any>(), Operation.MapOperation.IsEmpty, true),
        Triple(mapOf("a" to 1), Operation.MapOperation.IsEmpty, false),
        Triple(mapOf("a" to 1), Operation.MapOperation.IsNotEmpty, true),
        Triple(emptyMap<String, Any>(), Operation.MapOperation.IsNotEmpty, false),
        Triple(mapOf("a" to 1), Operation.MapOperation.IsSizeSmallerThan(2), true),
        Triple(mapOf("a" to 1), Operation.MapOperation.IsSizeSmallerThan(1), false),
        Triple(mapOf("a" to 1), Operation.MapOperation.IsSizeSmallerThanOrEquals(1), true),
        Triple(mapOf("a" to 1), Operation.MapOperation.IsSizeSmallerThanOrEquals(0), false),
        Triple(mapOf("a" to 1), Operation.MapOperation.IsSizeEqualsTo(1), true),
        Triple(mapOf("a" to 1), Operation.MapOperation.IsSizeEqualsTo(2), false),
        Triple(mapOf("a" to 1), Operation.MapOperation.IsSizeBiggerThan(0), true),
        Triple(mapOf("a" to 1), Operation.MapOperation.IsSizeBiggerThan(1), false),
        Triple(mapOf("a" to 1), Operation.MapOperation.IsSizeBiggerThanOrEquals(1), true),
        Triple(mapOf("a" to 1), Operation.MapOperation.IsSizeBiggerThanOrEquals(2), false),
        Triple(mapOf("a" to 1), Operation.MapOperation.ValueAtKeyEquals("a", 1), true),
        Triple(mapOf("a" to 1), Operation.MapOperation.ValueAtKeyEquals("a", 2), false),
        Triple(mapOf("a" to 4), Operation.MapOperation.ValueAtKeyValidate("a", Operation.IntOperation.IsEven), true),
        Triple(mapOf("a" to 3), Operation.MapOperation.ValueAtKeyValidate("a", Operation.IntOperation.IsEven), false),
        Triple(mapOf("a" to null), Operation.MapOperation.ValueAtKeyValidate("a", Operation.NullOperation.IsNull), false),
        Triple(listOf(1), Operation.MapOperation.IsEmpty, false),

        Triple(listOf(1, 2), Operation.ListOperation.Contains(2), true),
        Triple(listOf(1, 2), Operation.ListOperation.Contains(3), false),
        Triple(2, Operation.ListOperation.In(persistentListOf(1, 2)), true),
        Triple(3, Operation.ListOperation.In(persistentListOf(1, 2)), false),
        Triple(emptyList<Any>(), Operation.ListOperation.IsEmpty, true),
        Triple(listOf(1), Operation.ListOperation.IsEmpty, false),
        Triple(listOf(1), Operation.ListOperation.IsNotEmpty, true),
        Triple(emptyList<Any>(), Operation.ListOperation.IsNotEmpty, false),
        Triple(listOf(1), Operation.ListOperation.IsSizeSmallerThan(2), true),
        Triple(listOf(1), Operation.ListOperation.IsSizeSmallerThan(1), false),
        Triple(listOf(1), Operation.ListOperation.IsSizeSmallerThanOrEquals(1), true),
        Triple(listOf(1), Operation.ListOperation.IsSizeSmallerThanOrEquals(0), false),
        Triple(listOf(1), Operation.ListOperation.IsSizeEqualsTo(1), true),
        Triple(listOf(1), Operation.ListOperation.IsSizeEqualsTo(2), false),
        Triple(listOf(1), Operation.ListOperation.IsSizeBiggerThan(0), true),
        Triple(listOf(1), Operation.ListOperation.IsSizeBiggerThan(1), false),
        Triple(listOf(1), Operation.ListOperation.IsSizeBiggerThanOrEquals(1), true),
        Triple(listOf(1), Operation.ListOperation.IsSizeBiggerThanOrEquals(2), false),
        Triple(listOf(1, 2, 3), Operation.ListOperation.ContainsAll(persistentListOf(1, 3)), true),
        Triple(listOf(1, 2, 3), Operation.ListOperation.ContainsAll(persistentListOf(1, 4)), false),
        Triple(listOf(1, 2, 3), Operation.ListOperation.ContainsAny(persistentListOf(4, 3)), true),
        Triple(listOf(1, 2, 3), Operation.ListOperation.ContainsAny(persistentListOf(4, 5)), false),
        Triple(mapOf("a" to 1), Operation.ListOperation.IsEmpty, false),

        Triple(saturday, Operation.LocalDateTimeOperation.IsEqualTo(saturday), true),
        Triple("2026-12-19T10:30:00", Operation.LocalDateTimeOperation.IsEqualTo(saturday), true),
        Triple(monday, Operation.LocalDateTimeOperation.IsEqualTo(saturday), false),
        Triple(saturday, Operation.LocalDateTimeOperation.IsBefore(monday), true),
        Triple(monday, Operation.LocalDateTimeOperation.IsBefore(saturday), false),
        Triple(monday, Operation.LocalDateTimeOperation.IsAfter(saturday), true),
        Triple(saturday, Operation.LocalDateTimeOperation.IsAfter(monday), false),
        Triple(saturday, Operation.LocalDateTimeOperation.IsWeekend, true),
        Triple("2026-12-20T00:00:00", Operation.LocalDateTimeOperation.IsWeekend, true),
        Triple(monday, Operation.LocalDateTimeOperation.IsWeekend, false),
        Triple(monday, Operation.LocalDateTimeOperation.IsWeekday, true),
        Triple(saturday, Operation.LocalDateTimeOperation.IsWeekday, false),
        Triple("19/12/2026", Operation.LocalDateTimeOperation.IsWeekend, false),
        Triple("19/12/2026", Operation.LocalDateTimeOperation.IsWeekday, false),
        Triple(20261219, Operation.LocalDateTimeOperation.IsBefore(monday), false),
    )

    @Test
    fun everyOperationAnswersAsDocumentedAndAWrongTypeIsFalse() = dataTest {
        val wrong = whenever {
            cases.mapNotNull { (value, operation, expected) ->
                val answer = isTrue(incoming(operation), value)
                if (answer == expected) null else "$operation on $value gave $answer"
            }
        }

        then { assertEquals(emptyList(), wrong) }
    }

    @Test
    fun theIncomingDataIsForwardedToTheTriggerThatFires() = dataTest {
        val (even, odd) = whenever { listOf(4, 3).map { outcome(incoming(Operation.IntOperation.IsEven), it) } }

        then {
            assertEquals<Pair<String, Any?>>("onSuccess" to 4, even)
            assertEquals<Pair<String, Any?>>("onFailure" to 3, odd)
        }
    }

    @Test
    fun notAndOrCombineTheLeaves() = dataTest {
        val table = given {
            val even = incoming(Operation.IntOperation.IsEven)
            val big = incoming(Operation.IntOperation.IsBiggerThan(10))
            mapOf(
                (Expression.NotExpression(even) to 3) to true,
                (Expression.NotExpression(even) to 4) to false,
                (Expression.AndExpression(even, big) to 12) to true,
                (Expression.AndExpression(even, big) to 4) to false,
                (Expression.OrExpression(even, big) to 4) to true,
                (Expression.OrExpression(even, big) to 3) to false
            )
        }

        forEachCase(table) { (row, expected) ->
            val holds = whenever { isTrue(row.first, row.second) }

            then { assertEquals(expected, holds) }
        }
    }

    @Test
    fun andAndOrStopAtTheFirstLeafThatDecides() = dataTest {
        val throws = given { incoming(Operation.StringOperation.MatchesRegex("[")) }

        val (and, or) = whenever {
            outcome(Expression.AndExpression(incoming(Operation.NullOperation.IsNull), throws), "x") to
                outcome(Expression.OrExpression(incoming(Operation.NullOperation.IsNotNull), throws), "x")
        }

        then {
            assertEquals<Pair<String, Any?>>("onFailure" to "x", and)
            assertEquals<Pair<String, Any?>>("onSuccess" to "x", or)
        }
    }

    @Test
    fun anEvaluationThatThrowsFiresOnFailureWithTheThrowableAndIsLogged() = dataTest {
        val (trigger, data) = whenever { outcome(incoming(Operation.StringOperation.MatchesRegex("[")), "x") }

        then {
            assertEquals("onFailure", trigger)
            assertIs<Throwable>(data)
            assertTrue(screen.logger.errors.any { "EvaluateDataEventRunner" in it }, "${screen.logger.errors}")
        }
    }

    @Test
    fun aLeafReadsEachDataSource() = dataTest {
        given {
            screen.holder.addPlainData(data = "s", dataId = "k")
            screen.holder.addSegmentedData(data = "ss", segmentId = "seg", dataId = "k")
            applicationData.addPlainData(data = "a", dataId = "k")
            applicationData.addSegmentedData(data = "as", segmentId = "seg", dataId = "k")
            repository.savePlainData("k", "p").getOrThrow()
            repository.saveSegmentedData("seg", "k", "ps").getOrThrow()
        }

        val sources = given {
            listOf(
                DataSourceSchema.Inline(mapOf("k" to "i")) to "i",
                DataSourceSchema.ScreenPlainData to "s",
                DataSourceSchema.ScreenSegmentedData("seg") to "ss",
                DataSourceSchema.ApplicationPlainData to "a",
                DataSourceSchema.ApplicationSegmentedData("seg") to "as",
                DataSourceSchema.PlainDataBase to "p",
                DataSourceSchema.SegmentedDataBase("seg") to "ps"
            )
        }

        val wrong = whenever {
            sources.flatMap { (source, value) ->
                listOf(
                    "single" to reading(source, AccessModeSchema.Single("k"), Operation.StringOperation.IsEqualsTo(value)),
                    "batch" to reading(source, batch("k", "missing"), Operation.MapOperation.IsSizeEqualsTo(1)),
                    "unwrapped" to reading(source, batch("k", unwrap = true), Operation.ListOperation.Contains(value)),
                    "full" to reading(source, AccessModeSchema.Full, Operation.MapOperation.ValueAtKeyEquals("k", value))
                ).filterNot { (_, expression) -> isTrue(expression) }.map { (mode, _) -> "$mode of $source" }
            }
        }

        then { assertEquals(emptyList(), wrong) }
    }

    @Test
    fun aLeafReadsTheNavigationDataAndATile() = dataTest {
        val results = whenever {
            listOf(
                isTrue(reading(DataSourceSchema.ScreenNavigationData, AccessModeSchema.Single("from"), Operation.StringOperation.IsEqualsTo("home"))),
                isTrue(reading(DataSourceSchema.ScreenNavigationData, batch("from"), Operation.MapOperation.ValueAtKeyEquals("from", "home"))),
                isTrue(reading(DataSourceSchema.ScreenNavigationData, AccessModeSchema.Full, Operation.MapOperation.ContainsKey("from"))),
                isTrue(reading(DataSourceSchema.Tile("agree", "ok"), AccessModeSchema.Single("ignored"), Operation.BooleanOperation.IsTrue)),
                isTrue(reading(DataSourceSchema.Tile("agree", "ok"), batch("ok"), Operation.MapOperation.ValueAtKeyEquals("ok", true))),
                isTrue(reading(DataSourceSchema.Tile("agree", "ok"), AccessModeSchema.Full, Operation.MapOperation.ValueAtKeyEquals("ok", true)))
            )
        }

        then { assertEquals(listOf(true, true, true, true, true, true), results) }
    }

    @Test
    fun aValueThatIsNotThereReadsAsNull() = dataTest {
        val results = whenever {
            listOf(
                isTrue(reading(DataSourceSchema.ScreenPlainData, AccessModeSchema.Single("missing"), Operation.NullOperation.IsNull)),
                isTrue(reading(DataSourceSchema.PlainDataBase, AccessModeSchema.Single("missing"), Operation.NullOperation.IsNull)),
                isTrue(reading(DataSourceSchema.Tile("box", "k"), AccessModeSchema.Single("k"), Operation.NullOperation.IsNull)),
                isTrue(reading(DataSourceSchema.Tile("box", "k"), AccessModeSchema.Full, Operation.NullOperation.IsNull)),
                isTrue(reading(DataSourceSchema.Tile("box", "k"), batch("k"), Operation.MapOperation.IsEmpty)),
                isTrue(reading(DataSourceSchema.ScreenSegmentedData("none"), AccessModeSchema.Full, Operation.NullOperation.IsNull)),
                isTrue(reading(DataSourceSchema.Inline(mapOf("k" to null)), AccessModeSchema.Full, Operation.MapOperation.IsEmpty)),
                isTrue(reading(DataSourceSchema.Inline(mapOf("k" to null)), batch("k"), Operation.MapOperation.IsEmpty))
            )
        }

        then { assertEquals(listOf(true, true, true, true, true, true, true, true), results) }
    }

    @Test
    fun aFailedDatabaseReadIsNullForFullAndSingleAndEmptyForBatch() = eventTest(storage = true, additionalModule = failingStorage) { harness ->
        val readings = given {
            listOf(
                reading(DataSourceSchema.PlainDataBase, AccessModeSchema.Full, Operation.NullOperation.IsNull),
                reading(DataSourceSchema.SegmentedDataBase("seg"), AccessModeSchema.Full, Operation.NullOperation.IsNull),
                reading(DataSourceSchema.SegmentedDataBase("seg"), AccessModeSchema.Single("k"), Operation.NullOperation.IsNull),
                reading(DataSourceSchema.PlainDataBase, batch("k"), Operation.MapOperation.IsEmpty),
                reading(DataSourceSchema.SegmentedDataBase("seg"), batch("k"), Operation.MapOperation.IsEmpty)
            )
        }

        forEachCase(readings) { reading ->
            val holds = whenever { harness.isTrue(reading) }

            then { assertTrue(holds) }
        }
    }
}
