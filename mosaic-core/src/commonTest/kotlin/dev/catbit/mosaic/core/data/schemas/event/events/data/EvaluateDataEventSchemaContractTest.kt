package dev.catbit.mosaic.core.data.schemas.event.events.data

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.data.AccessModeSchema
import dev.catbit.mosaic.core.data.schemas.event.data.DataSourceSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.PolymorphicSerializer

class EvaluateDataEventSchemaContractTest {

    @Test
    fun evaluateDataEventSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema(
                id = "id",
                trigger = OnClickEventTrigger,
                events = persistentListOf(Contract.event),
                expression = EvaluateDataEventSchema.Expression.AndExpression(
                    leftExpression = EvaluateDataEventSchema.Expression.AndExpression(
                        leftExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        ),
                        rightExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        )
                    ),
                    rightExpression = EvaluateDataEventSchema.Expression.AndExpression(
                        leftExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        ),
                        rightExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        )
                    )
                )
            )
        }

        val wire = whenever { Contract.roundTrip(PolymorphicSerializer(EventSchema::class), schema) }

        then {
            assertEquals(setOf("type", "id", "trigger", "events", "expression"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun evaluateDataEventSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"EvaluateData","id":"id","trigger":{"type":"OnClick"},"expression":{"type":"And","leftExpression":{"type":"And","leftExpression":{"type":"Not","expression":{"type":"Not","expression":{"type":"Not","expression":{"type":"Data","data":{"type":"IncomingData"},"operation":{"type":"Boolean_IsFalse"}}}}},"rightExpression":{"type":"Not","expression":{"type":"Not","expression":{"type":"Not","expression":{"type":"Data","data":{"type":"IncomingData"},"operation":{"type":"Boolean_IsFalse"}}}}}},"rightExpression":{"type":"And","leftExpression":{"type":"Not","expression":{"type":"Not","expression":{"type":"Not","expression":{"type":"Data","data":{"type":"IncomingData"},"operation":{"type":"Boolean_IsFalse"}}}}},"rightExpression":{"type":"Not","expression":{"type":"Not","expression":{"type":"Not","expression":{"type":"Data","data":{"type":"IncomingData"},"operation":{"type":"Boolean_IsFalse"}}}}}}}}""" }

        val decoded = whenever { Contract.decode(PolymorphicSerializer(EventSchema::class), payload) }

        then {
            assertEquals(
                EvaluateDataEventSchema(
                    id = "id",
                    trigger = OnClickEventTrigger,
                    events = null,
                    expression = EvaluateDataEventSchema.Expression.AndExpression(
                        leftExpression = EvaluateDataEventSchema.Expression.AndExpression(
                            leftExpression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.NotExpression(
                                        expression = EvaluateDataEventSchema.Expression.DataExpression(
                                            data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                            operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                        )
                                    )
                                )
                            ),
                            rightExpression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.NotExpression(
                                        expression = EvaluateDataEventSchema.Expression.DataExpression(
                                            data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                            operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                        )
                                    )
                                )
                            )
                        ),
                        rightExpression = EvaluateDataEventSchema.Expression.AndExpression(
                            leftExpression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.NotExpression(
                                        expression = EvaluateDataEventSchema.Expression.DataExpression(
                                            data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                            operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                        )
                                    )
                                )
                            ),
                            rightExpression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.NotExpression(
                                        expression = EvaluateDataEventSchema.Expression.DataExpression(
                                            data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                            operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                        )
                                    )
                                )
                            )
                        )
                    )
                ),
                decoded
            )
        }
    }

    @Test
    fun expressionNotExpressionTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.NotExpression(
                expression = EvaluateDataEventSchema.Expression.AndExpression(
                    leftExpression = EvaluateDataEventSchema.Expression.AndExpression(
                        leftExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        ),
                        rightExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        )
                    ),
                    rightExpression = EvaluateDataEventSchema.Expression.AndExpression(
                        leftExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        ),
                        rightExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        )
                    )
                )
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.serializer(), schema) }

        then {
            assertEquals(setOf("type", "expression"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionOrExpressionTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.OrExpression(
                leftExpression = EvaluateDataEventSchema.Expression.AndExpression(
                    leftExpression = EvaluateDataEventSchema.Expression.AndExpression(
                        leftExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        ),
                        rightExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        )
                    ),
                    rightExpression = EvaluateDataEventSchema.Expression.AndExpression(
                        leftExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        ),
                        rightExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        )
                    )
                ),
                rightExpression = EvaluateDataEventSchema.Expression.AndExpression(
                    leftExpression = EvaluateDataEventSchema.Expression.AndExpression(
                        leftExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        ),
                        rightExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        )
                    ),
                    rightExpression = EvaluateDataEventSchema.Expression.AndExpression(
                        leftExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        ),
                        rightExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        )
                    )
                )
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.serializer(), schema) }

        then {
            assertEquals(setOf("type", "leftExpression", "rightExpression"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionAndExpressionTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.AndExpression(
                leftExpression = EvaluateDataEventSchema.Expression.AndExpression(
                    leftExpression = EvaluateDataEventSchema.Expression.AndExpression(
                        leftExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        ),
                        rightExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        )
                    ),
                    rightExpression = EvaluateDataEventSchema.Expression.AndExpression(
                        leftExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        ),
                        rightExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        )
                    )
                ),
                rightExpression = EvaluateDataEventSchema.Expression.AndExpression(
                    leftExpression = EvaluateDataEventSchema.Expression.AndExpression(
                        leftExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        ),
                        rightExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        )
                    ),
                    rightExpression = EvaluateDataEventSchema.Expression.AndExpression(
                        leftExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        ),
                        rightExpression = EvaluateDataEventSchema.Expression.NotExpression(
                            expression = EvaluateDataEventSchema.Expression.NotExpression(
                                expression = EvaluateDataEventSchema.Expression.NotExpression(
                                    expression = EvaluateDataEventSchema.Expression.DataExpression(
                                        data = EvaluateDataEventSchema.Expression.DataExpression.Data.IncomingData,
                                        operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
                                    )
                                )
                            )
                        )
                    )
                )
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.serializer(), schema) }

        then {
            assertEquals(setOf("type", "leftExpression", "rightExpression"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression(
                data = EvaluateDataEventSchema.Expression.DataExpression.Data.DataSourceData(
                    reading = EvaluateDataEventSchema.Expression.DataExpression.Data.DataSourceData.Reading(
                        dataSource = DataSourceSchema.ApplicationPlainData,
                        accessMode = AccessModeSchema.Full
                    )
                ),
                operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.serializer(), schema) }

        then {
            assertEquals(setOf("type", "data", "operation"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionDataDataSourceDataTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Data.DataSourceData(
                reading = EvaluateDataEventSchema.Expression.DataExpression.Data.DataSourceData.Reading(
                    dataSource = DataSourceSchema.ApplicationPlainData,
                    accessMode = AccessModeSchema.Batch(
                        dataIds = persistentListOf("dataIds"),
                        allowMissingData = true,
                        unwrapValuesToList = true
                    )
                )
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Data.serializer(), schema) }

        then {
            assertEquals(setOf("type", "reading"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionDataDataSourceDataReadingTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Data.DataSourceData.Reading(
                dataSource = DataSourceSchema.ApplicationPlainData,
                accessMode = AccessModeSchema.Batch(
                    dataIds = persistentListOf("dataIds"),
                    allowMissingData = true,
                    unwrapValuesToList = true
                )
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Data.DataSourceData.Reading.serializer(), schema) }

        then {
            assertEquals(setOf("dataSource", "accessMode"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationStringOperationIsEqualsToTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.IsEqualsTo(
                target = "target"
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationStringOperationIsLengthSmallerThanTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.IsLengthSmallerThan(
                length = 5
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "length"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationStringOperationIsLengthSmallerThanOrEqualsTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.IsLengthSmallerThanOrEquals(
                length = 6
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "length"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationStringOperationIsLengthEqualsToTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.IsLengthEqualsTo(
                length = 7
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "length"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationStringOperationIsLengthBiggerThanTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.IsLengthBiggerThan(
                length = 8
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "length"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationStringOperationIsLengthBiggerThanOrEqualsTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.IsLengthBiggerThanOrEquals(
                length = 9
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "length"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationStringOperationMatchesRegexTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.MatchesRegex(
                regex = "regex"
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "regex"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationStringOperationContainsTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.Contains(
                substring = "substring"
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "substring"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationStringOperationStartsWithTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.StartsWith(
                prefix = "prefix"
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "prefix"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationStringOperationEndsWithTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.EndsWith(
                suffix = "suffix"
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "suffix"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationStringOperationEqualsIgnoreCaseTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.EqualsIgnoreCase(
                target = "target"
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationIntOperationIsSmallerThanTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.IntOperation.IsSmallerThan(
                target = 10
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.IntOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationIntOperationIsSmallerThanOrEqualsTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.IntOperation.IsSmallerThanOrEquals(
                target = 2
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.IntOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationIntOperationIsEqualsToTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.IntOperation.IsEqualsTo(
                target = 3
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.IntOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationIntOperationIsBiggerThanTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.IntOperation.IsBiggerThan(
                target = 4
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.IntOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationIntOperationIsBiggerThanOrEqualsTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.IntOperation.IsBiggerThanOrEquals(
                target = 5
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.IntOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationLongOperationIsSmallerThanTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.LongOperation.IsSmallerThan(
                target = 6L
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.LongOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationLongOperationIsSmallerThanOrEqualsTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.LongOperation.IsSmallerThanOrEquals(
                target = 7L
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.LongOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationLongOperationIsEqualsToTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.LongOperation.IsEqualsTo(
                target = 8L
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.LongOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationLongOperationIsBiggerThanTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.LongOperation.IsBiggerThan(
                target = 9L
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.LongOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationLongOperationIsBiggerThanOrEqualsTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.LongOperation.IsBiggerThanOrEquals(
                target = 10L
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.LongOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationFloatOperationIsSmallerThanTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.FloatOperation.IsSmallerThan(
                target = 0.625f
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.FloatOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationFloatOperationIsSmallerThanOrEqualsTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.FloatOperation.IsSmallerThanOrEquals(
                target = 0.75f
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.FloatOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationFloatOperationIsEqualsToTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.FloatOperation.IsEqualsTo(
                target = 0.875f
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.FloatOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationFloatOperationIsBiggerThanTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.FloatOperation.IsBiggerThan(
                target = 0.125f
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.FloatOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationFloatOperationIsBiggerThanOrEqualsTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.FloatOperation.IsBiggerThanOrEquals(
                target = 0.25f
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.FloatOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationDoubleOperationIsSmallerThanTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.DoubleOperation.IsSmallerThan(
                target = 0.75
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.DoubleOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationDoubleOperationIsSmallerThanOrEqualsTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.DoubleOperation.IsSmallerThanOrEquals(
                target = 1.0
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.DoubleOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationDoubleOperationIsEqualsToTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.DoubleOperation.IsEqualsTo(
                target = 1.25
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.DoubleOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationDoubleOperationIsBiggerThanTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.DoubleOperation.IsBiggerThan(
                target = 1.5
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.DoubleOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationDoubleOperationIsBiggerThanOrEqualsTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.DoubleOperation.IsBiggerThanOrEquals(
                target = 1.75
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.DoubleOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "target"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationMapOperationContainsKeyTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.ContainsKey(
                key = "key"
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "key"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationMapOperationContainsValueTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.ContainsValue(
                value = "any-value"
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "value"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationMapOperationIsSizeSmallerThanTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.IsSizeSmallerThan(
                size = 3
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "size"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationMapOperationIsSizeSmallerThanOrEqualsTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.IsSizeSmallerThanOrEquals(
                size = 4
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "size"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationMapOperationIsSizeEqualsToTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.IsSizeEqualsTo(
                size = 5
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "size"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationMapOperationIsSizeBiggerThanTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.IsSizeBiggerThan(
                size = 6
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "size"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationMapOperationIsSizeBiggerThanOrEqualsTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.IsSizeBiggerThanOrEquals(
                size = 7
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "size"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationMapOperationValueAtKeyEqualsTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.ValueAtKeyEquals(
                key = "key",
                value = "any-value"
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "key", "value"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationMapOperationValueAtKeyValidateTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.ValueAtKeyValidate(
                key = "key",
                validation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "key", "validation"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationListOperationContainsTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.Contains(
                value = "any-value"
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "value"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationListOperationInTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.In(
                list = persistentListOf("any-list")
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "list"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationListOperationIsSizeSmallerThanTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.IsSizeSmallerThan(
                size = 8
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "size"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationListOperationIsSizeSmallerThanOrEqualsTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.IsSizeSmallerThanOrEquals(
                size = 9
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "size"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationListOperationIsSizeEqualsToTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.IsSizeEqualsTo(
                size = 10
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "size"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationListOperationIsSizeBiggerThanTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.IsSizeBiggerThan(
                size = 2
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "size"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationListOperationIsSizeBiggerThanOrEqualsTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.IsSizeBiggerThanOrEquals(
                size = 3
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "size"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationListOperationContainsAllTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.ContainsAll(
                items = persistentListOf("any-items")
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "items"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationListOperationContainsAnyTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.ContainsAny(
                items = persistentListOf("any-items")
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "items"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationLocalDateTimeOperationIsEqualToTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.LocalDateTimeOperation.IsEqualTo(
                dateTime = LocalDateTime(2026, 12, 21, 10, 30)
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.LocalDateTimeOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "dateTime"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationLocalDateTimeOperationIsBeforeTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.LocalDateTimeOperation.IsBefore(
                dateTime = LocalDateTime(2026, 12, 21, 10, 30)
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.LocalDateTimeOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "dateTime"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun expressionDataExpressionOperationLocalDateTimeOperationIsAfterTravelsWithEveryField() = testCase {
        val schema = given {
            EvaluateDataEventSchema.Expression.DataExpression.Operation.LocalDateTimeOperation.IsAfter(
                dateTime = LocalDateTime(2026, 12, 21, 10, 30)
            )
        }

        val wire = whenever { Contract.roundTrip(EvaluateDataEventSchema.Expression.DataExpression.Operation.LocalDateTimeOperation.serializer(), schema) }

        then {
            assertEquals(setOf("type", "dateTime"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }
}
