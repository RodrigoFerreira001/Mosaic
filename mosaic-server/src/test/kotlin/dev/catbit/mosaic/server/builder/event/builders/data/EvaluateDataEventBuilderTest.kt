package dev.catbit.mosaic.server.builder.event.builders.data

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.data.AccessModeSchema
import dev.catbit.mosaic.core.data.schemas.event.data.DataSourceSchema
import dev.catbit.mosaic.core.data.schemas.event.events.data.EvaluateDataEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.data.EvaluateDataEventSchema.Expression
import dev.catbit.mosaic.core.data.schemas.event.events.data.EvaluateDataEventSchema.Expression.DataExpression
import dev.catbit.mosaic.core.data.schemas.event.events.data.EvaluateDataEventSchema.Expression.DataExpression.Data
import dev.catbit.mosaic.core.data.schemas.event.events.data.EvaluateDataEventSchema.Expression.DataExpression.Operation
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.data.screenPlainData
import dev.catbit.mosaic.server.builder.data.singleAccessMode
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals

class EvaluateDataEventBuilderTest {

    private val input = Data.IncomingData
    private val noon = LocalDateTime(2026, 12, 21, 12, 0)

    @Test
    fun evaluateDataCarriesEveryParameter() = testCase {
        val expression = given { incomingData().isNotNull() }

        val events = whenever {
            EventSchemaBuilderScope().apply {
                EvaluateData(id = "check", trigger = EventTriggers.onClick(), events = {
                    TriggerEvent(id = "next", trigger = EventTriggers.onSuccess(), eventId = "save")
                }, expression = expression)
            }.build()
        }

        then {
            assertEquals(
                listOf<EventSchema>(
                    EvaluateDataEventSchema(
                        id = "check",
                        trigger = EventTriggers.onClick(),
                        events = persistentListOf(TriggerEventEventSchema(id = "next", trigger = EventTriggers.onSuccess(), events = persistentListOf(), eventId = "save")),
                        expression = DataExpression(input, Operation.NullOperation.IsNotNull)
                    )
                ),
                events
            )
        }
    }

    @Test
    fun theDataHelpersNameTheIncomingDataOrAReading() = testCase {
        val results = whenever { listOf(incomingData(), dataSourceData(screenPlainData(), singleAccessMode("email"))) }

        then {
            assertEquals(
                listOf(
                    Data.IncomingData,
                    Data.DataSourceData(Data.DataSourceData.Reading(DataSourceSchema.ScreenPlainData, AccessModeSchema.Single("email")))
                ),
                results
            )
        }
    }

    @Test
    fun notAndAndOrNestTheirExpressionsInOrder() = testCase {
        val a = given { incomingData().isTrue() }
        val b = given { incomingData().isNull() }

        val c = whenever { incomingData().isBlank() }

        then {
            assertEquals(
                Expression.OrExpression(
                    leftExpression = Expression.AndExpression(leftExpression = Expression.NotExpression(a), rightExpression = b),
                    rightExpression = c
                ),
                not(a) and b or c
            )
        }
    }

    @Test
    fun everyOperationHelperBuildsItsOperationOverTheData() = testCase {
        val built = whenever {
            listOf<Pair<Expression, Operation>>(
                incomingData().isNull() to Operation.NullOperation.IsNull,
                incomingData().isNotNull() to Operation.NullOperation.IsNotNull,
                incomingData().isEqualsTo("a") to Operation.StringOperation.IsEqualsTo("a"),
                incomingData().isLengthSmallerThan(1) to Operation.StringOperation.IsLengthSmallerThan(1),
                incomingData().isLengthSmallerThanOrEquals(2) to Operation.StringOperation.IsLengthSmallerThanOrEquals(2),
                incomingData().isLengthEqualsTo(3) to Operation.StringOperation.IsLengthEqualsTo(3),
                incomingData().isLengthBiggerThan(4) to Operation.StringOperation.IsLengthBiggerThan(4),
                incomingData().isLengthBiggerThanOrEquals(5) to Operation.StringOperation.IsLengthBiggerThanOrEquals(5),
                incomingData().matchesRegex("^a$") to Operation.StringOperation.MatchesRegex("^a$"),
                incomingData().containsSubstring("b") to Operation.StringOperation.Contains("b"),
                incomingData().startsWith("c") to Operation.StringOperation.StartsWith("c"),
                incomingData().endsWith("d") to Operation.StringOperation.EndsWith("d"),
                incomingData().equalsIgnoreCase("E") to Operation.StringOperation.EqualsIgnoreCase("E"),
                incomingData().isBlank() to Operation.StringOperation.IsBlank,
                incomingData().isNotBlank() to Operation.StringOperation.IsNotBlank,
                incomingData().isIntEven() to Operation.IntOperation.IsEven,
                incomingData().isIntOdd() to Operation.IntOperation.IsOdd,
                incomingData().isSmallerThan(1) to Operation.IntOperation.IsSmallerThan(1),
                incomingData().isSmallerThanOrEquals(2) to Operation.IntOperation.IsSmallerThanOrEquals(2),
                incomingData().isEqualsTo(3) to Operation.IntOperation.IsEqualsTo(3),
                incomingData().isBiggerThan(4) to Operation.IntOperation.IsBiggerThan(4),
                incomingData().isBiggerThanOrEquals(5) to Operation.IntOperation.IsBiggerThanOrEquals(5),
                incomingData().isSmallerThan(1L) to Operation.LongOperation.IsSmallerThan(1L),
                incomingData().isSmallerThanOrEquals(2L) to Operation.LongOperation.IsSmallerThanOrEquals(2L),
                incomingData().isEqualsTo(3L) to Operation.LongOperation.IsEqualsTo(3L),
                incomingData().isBiggerThan(4L) to Operation.LongOperation.IsBiggerThan(4L),
                incomingData().isBiggerThanOrEquals(5L) to Operation.LongOperation.IsBiggerThanOrEquals(5L),
                incomingData().isSmallerThan(1f) to Operation.FloatOperation.IsSmallerThan(1f),
                incomingData().isSmallerThanOrEquals(2f) to Operation.FloatOperation.IsSmallerThanOrEquals(2f),
                incomingData().isEqualsTo(3f) to Operation.FloatOperation.IsEqualsTo(3f),
                incomingData().isBiggerThan(4f) to Operation.FloatOperation.IsBiggerThan(4f),
                incomingData().isBiggerThanOrEquals(5f) to Operation.FloatOperation.IsBiggerThanOrEquals(5f),
                incomingData().isSmallerThan(1.0) to Operation.DoubleOperation.IsSmallerThan(1.0),
                incomingData().isSmallerThanOrEquals(2.0) to Operation.DoubleOperation.IsSmallerThanOrEquals(2.0),
                incomingData().isEqualsTo(3.0) to Operation.DoubleOperation.IsEqualsTo(3.0),
                incomingData().isBiggerThan(4.0) to Operation.DoubleOperation.IsBiggerThan(4.0),
                incomingData().isBiggerThanOrEquals(5.0) to Operation.DoubleOperation.IsBiggerThanOrEquals(5.0),
                incomingData().isFalse() to Operation.BooleanOperation.IsFalse,
                incomingData().isTrue() to Operation.BooleanOperation.IsTrue,
                incomingData().containsKey("k") to Operation.MapOperation.ContainsKey("k"),
                incomingData().containsValue("v") to Operation.MapOperation.ContainsValue("v"),
                incomingData().isMapEmpty() to Operation.MapOperation.IsEmpty,
                incomingData().isMapNotEmpty() to Operation.MapOperation.IsNotEmpty,
                incomingData().isMapSizeSmallerThan(1) to Operation.MapOperation.IsSizeSmallerThan(1),
                incomingData().isMapSizeSmallerThanOrEquals(2) to Operation.MapOperation.IsSizeSmallerThanOrEquals(2),
                incomingData().isMapSizeEqualsTo(3) to Operation.MapOperation.IsSizeEqualsTo(3),
                incomingData().isMapSizeBiggerThan(4) to Operation.MapOperation.IsSizeBiggerThan(4),
                incomingData().isMapSizeBiggerThanOrEquals(5) to Operation.MapOperation.IsSizeBiggerThanOrEquals(5),
                incomingData().valueAtKeyEquals("k", "v") to Operation.MapOperation.ValueAtKeyEquals("k", "v"),
                incomingData().listContains("x") to Operation.ListOperation.Contains("x"),
                incomingData().inList(listOf("x", "y")) to Operation.ListOperation.In(persistentListOf("x", "y")),
                incomingData().isListEmpty() to Operation.ListOperation.IsEmpty,
                incomingData().isListNotEmpty() to Operation.ListOperation.IsNotEmpty,
                incomingData().isListSizeSmallerThan(1) to Operation.ListOperation.IsSizeSmallerThan(1),
                incomingData().isListSizeSmallerThanOrEquals(2) to Operation.ListOperation.IsSizeSmallerThanOrEquals(2),
                incomingData().isListSizeEqualsTo(3) to Operation.ListOperation.IsSizeEqualsTo(3),
                incomingData().isListSizeBiggerThan(4) to Operation.ListOperation.IsSizeBiggerThan(4),
                incomingData().isListSizeBiggerThanOrEquals(5) to Operation.ListOperation.IsSizeBiggerThanOrEquals(5),
                incomingData().listContainsAll(listOf("x", "y")) to Operation.ListOperation.ContainsAll(persistentListOf("x", "y")),
                incomingData().listContainsAny(listOf("x", "y")) to Operation.ListOperation.ContainsAny(persistentListOf("x", "y")),
                incomingData().isEqualTo(noon) to Operation.LocalDateTimeOperation.IsEqualTo(noon),
                incomingData().isBefore(noon) to Operation.LocalDateTimeOperation.IsBefore(noon),
                incomingData().isAfter(noon) to Operation.LocalDateTimeOperation.IsAfter(noon),
                incomingData().isWeekend() to Operation.LocalDateTimeOperation.IsWeekend,
                incomingData().isWeekday() to Operation.LocalDateTimeOperation.IsWeekday
            )
        }

        then { built.forEachIndexed { index, (expression, operation) -> assertEquals<Expression>(DataExpression(input, operation), expression, "helper #$index") } }
    }

    @Test
    fun everyValueAtKeyHelperValidatesTheValueUnderThatKey() = testCase {
        val name = whenever { incomingData().valueAtKey("name") }

        then {
            listOf(
                name.isNull() to Operation.NullOperation.IsNull,
                name.isNotNull() to Operation.NullOperation.IsNotNull,
                name.isEqualsTo("a") to Operation.StringOperation.IsEqualsTo("a"),
                name.isLengthSmallerThan(1) to Operation.StringOperation.IsLengthSmallerThan(1),
                name.isLengthSmallerThanOrEquals(2) to Operation.StringOperation.IsLengthSmallerThanOrEquals(2),
                name.isLengthEqualsTo(3) to Operation.StringOperation.IsLengthEqualsTo(3),
                name.isLengthBiggerThan(4) to Operation.StringOperation.IsLengthBiggerThan(4),
                name.isLengthBiggerThanOrEquals(5) to Operation.StringOperation.IsLengthBiggerThanOrEquals(5),
                name.matchesRegex("^a$") to Operation.StringOperation.MatchesRegex("^a$"),
                name.containsSubstring("b") to Operation.StringOperation.Contains("b"),
                name.startsWith("c") to Operation.StringOperation.StartsWith("c"),
                name.endsWith("d") to Operation.StringOperation.EndsWith("d"),
                name.equalsIgnoreCase("E") to Operation.StringOperation.EqualsIgnoreCase("E"),
                name.isBlank() to Operation.StringOperation.IsBlank,
                name.isNotBlank() to Operation.StringOperation.IsNotBlank,
                name.isEven() to Operation.IntOperation.IsEven,
                name.isOdd() to Operation.IntOperation.IsOdd,
                name.isSmallerThan(1) to Operation.IntOperation.IsSmallerThan(1),
                name.isSmallerThanOrEquals(2) to Operation.IntOperation.IsSmallerThanOrEquals(2),
                name.isEqualsTo(3) to Operation.IntOperation.IsEqualsTo(3),
                name.isBiggerThan(4) to Operation.IntOperation.IsBiggerThan(4),
                name.isBiggerThanOrEquals(5) to Operation.IntOperation.IsBiggerThanOrEquals(5),
                name.isSmallerThan(1L) to Operation.LongOperation.IsSmallerThan(1L),
                name.isSmallerThanOrEquals(2L) to Operation.LongOperation.IsSmallerThanOrEquals(2L),
                name.isEqualsTo(3L) to Operation.LongOperation.IsEqualsTo(3L),
                name.isBiggerThan(4L) to Operation.LongOperation.IsBiggerThan(4L),
                name.isBiggerThanOrEquals(5L) to Operation.LongOperation.IsBiggerThanOrEquals(5L),
                name.isSmallerThan(1f) to Operation.FloatOperation.IsSmallerThan(1f),
                name.isSmallerThanOrEquals(2f) to Operation.FloatOperation.IsSmallerThanOrEquals(2f),
                name.isEqualsTo(3f) to Operation.FloatOperation.IsEqualsTo(3f),
                name.isBiggerThan(4f) to Operation.FloatOperation.IsBiggerThan(4f),
                name.isBiggerThanOrEquals(5f) to Operation.FloatOperation.IsBiggerThanOrEquals(5f),
                name.isSmallerThan(1.0) to Operation.DoubleOperation.IsSmallerThan(1.0),
                name.isSmallerThanOrEquals(2.0) to Operation.DoubleOperation.IsSmallerThanOrEquals(2.0),
                name.isEqualsTo(3.0) to Operation.DoubleOperation.IsEqualsTo(3.0),
                name.isBiggerThan(4.0) to Operation.DoubleOperation.IsBiggerThan(4.0),
                name.isBiggerThanOrEquals(5.0) to Operation.DoubleOperation.IsBiggerThanOrEquals(5.0),
                name.isTrue() to Operation.BooleanOperation.IsTrue,
                name.isFalse() to Operation.BooleanOperation.IsFalse,
                name.isEqualTo(noon) to Operation.LocalDateTimeOperation.IsEqualTo(noon),
                name.isBefore(noon) to Operation.LocalDateTimeOperation.IsBefore(noon),
                name.isAfter(noon) to Operation.LocalDateTimeOperation.IsAfter(noon),
                name.isWeekend() to Operation.LocalDateTimeOperation.IsWeekend,
                name.isWeekday() to Operation.LocalDateTimeOperation.IsWeekday
            ).forEachIndexed { index, (built, validation) ->
                assertEquals<Expression>(DataExpression(input, Operation.MapOperation.ValueAtKeyValidate("name", validation)), built, "helper #$index")
            }
        }
    }
}
