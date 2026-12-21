package dev.catbit.mosaic.core.data.schemas.event.events.data

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.data.AccessModeSchema
import dev.catbit.mosaic.core.data.schemas.event.data.DataSourceSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.PolymorphicSerializer

class EvaluateDataEventSchemaContractTest {

    @Test
    fun evaluateDataEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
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
        ),
        "type", "id", "trigger", "events", "expression"
    )

    @Test
    fun evaluateDataEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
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
        """{"type":"EvaluateData","id":"id","trigger":{"type":"OnClick"},"expression":{"type":"And","leftExpression":{"type":"And","leftExpression":{"type":"Not","expression":{"type":"Not","expression":{"type":"Not","expression":{"type":"Data","data":{"type":"IncomingData"},"operation":{"type":"Boolean_IsFalse"}}}}},"rightExpression":{"type":"Not","expression":{"type":"Not","expression":{"type":"Not","expression":{"type":"Data","data":{"type":"IncomingData"},"operation":{"type":"Boolean_IsFalse"}}}}}},"rightExpression":{"type":"And","leftExpression":{"type":"Not","expression":{"type":"Not","expression":{"type":"Not","expression":{"type":"Data","data":{"type":"IncomingData"},"operation":{"type":"Boolean_IsFalse"}}}}},"rightExpression":{"type":"Not","expression":{"type":"Not","expression":{"type":"Not","expression":{"type":"Data","data":{"type":"IncomingData"},"operation":{"type":"Boolean_IsFalse"}}}}}}}}"""
    )

    @Test
    fun expressionNotExpressionTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.serializer(),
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
        ),
        "type", "expression"
    )

    @Test
    fun expressionOrExpressionTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.serializer(),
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
        ),
        "type", "leftExpression", "rightExpression"
    )

    @Test
    fun expressionAndExpressionTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.serializer(),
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
        ),
        "type", "leftExpression", "rightExpression"
    )

    @Test
    fun expressionDataExpressionTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression(
            data = EvaluateDataEventSchema.Expression.DataExpression.Data.DataSourceData(
                reading = EvaluateDataEventSchema.Expression.DataExpression.Data.DataSourceData.Reading(
                    dataSource = DataSourceSchema.ApplicationPlainData,
                    accessMode = AccessModeSchema.Full
                )
            ),
            operation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
        ),
        "type", "data", "operation"
    )

    @Test
    fun expressionDataExpressionDataDataSourceDataTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Data.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Data.DataSourceData(
            reading = EvaluateDataEventSchema.Expression.DataExpression.Data.DataSourceData.Reading(
                dataSource = DataSourceSchema.ApplicationPlainData,
                accessMode = AccessModeSchema.Batch(
                    dataIds = persistentListOf("dataIds"),
                    allowMissingData = true,
                    unwrapValuesToList = true
                )
            )
        ),
        "type", "reading"
    )

    @Test
    fun expressionDataExpressionDataDataSourceDataReadingTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Data.DataSourceData.Reading.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Data.DataSourceData.Reading(
            dataSource = DataSourceSchema.ApplicationPlainData,
            accessMode = AccessModeSchema.Batch(
                dataIds = persistentListOf("dataIds"),
                allowMissingData = true,
                unwrapValuesToList = true
            )
        ),
        "dataSource", "accessMode"
    )

    @Test
    fun expressionDataExpressionOperationStringOperationIsEqualsToTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.IsEqualsTo(
            target = "target"
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationStringOperationIsLengthSmallerThanTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.IsLengthSmallerThan(
            length = 5
        ),
        "type", "length"
    )

    @Test
    fun expressionDataExpressionOperationStringOperationIsLengthSmallerThanOrEqualsTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.IsLengthSmallerThanOrEquals(
            length = 6
        ),
        "type", "length"
    )

    @Test
    fun expressionDataExpressionOperationStringOperationIsLengthEqualsToTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.IsLengthEqualsTo(
            length = 7
        ),
        "type", "length"
    )

    @Test
    fun expressionDataExpressionOperationStringOperationIsLengthBiggerThanTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.IsLengthBiggerThan(
            length = 8
        ),
        "type", "length"
    )

    @Test
    fun expressionDataExpressionOperationStringOperationIsLengthBiggerThanOrEqualsTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.IsLengthBiggerThanOrEquals(
            length = 9
        ),
        "type", "length"
    )

    @Test
    fun expressionDataExpressionOperationStringOperationMatchesRegexTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.MatchesRegex(
            regex = "regex"
        ),
        "type", "regex"
    )

    @Test
    fun expressionDataExpressionOperationStringOperationContainsTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.Contains(
            substring = "substring"
        ),
        "type", "substring"
    )

    @Test
    fun expressionDataExpressionOperationStringOperationStartsWithTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.StartsWith(
            prefix = "prefix"
        ),
        "type", "prefix"
    )

    @Test
    fun expressionDataExpressionOperationStringOperationEndsWithTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.EndsWith(
            suffix = "suffix"
        ),
        "type", "suffix"
    )

    @Test
    fun expressionDataExpressionOperationStringOperationEqualsIgnoreCaseTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.StringOperation.EqualsIgnoreCase(
            target = "target"
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationIntOperationIsSmallerThanTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.IntOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.IntOperation.IsSmallerThan(
            target = 10
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationIntOperationIsSmallerThanOrEqualsTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.IntOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.IntOperation.IsSmallerThanOrEquals(
            target = 2
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationIntOperationIsEqualsToTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.IntOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.IntOperation.IsEqualsTo(
            target = 3
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationIntOperationIsBiggerThanTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.IntOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.IntOperation.IsBiggerThan(
            target = 4
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationIntOperationIsBiggerThanOrEqualsTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.IntOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.IntOperation.IsBiggerThanOrEquals(
            target = 5
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationLongOperationIsSmallerThanTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.LongOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.LongOperation.IsSmallerThan(
            target = 6L
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationLongOperationIsSmallerThanOrEqualsTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.LongOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.LongOperation.IsSmallerThanOrEquals(
            target = 7L
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationLongOperationIsEqualsToTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.LongOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.LongOperation.IsEqualsTo(
            target = 8L
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationLongOperationIsBiggerThanTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.LongOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.LongOperation.IsBiggerThan(
            target = 9L
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationLongOperationIsBiggerThanOrEqualsTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.LongOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.LongOperation.IsBiggerThanOrEquals(
            target = 10L
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationFloatOperationIsSmallerThanTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.FloatOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.FloatOperation.IsSmallerThan(
            target = 0.625f
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationFloatOperationIsSmallerThanOrEqualsTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.FloatOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.FloatOperation.IsSmallerThanOrEquals(
            target = 0.75f
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationFloatOperationIsEqualsToTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.FloatOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.FloatOperation.IsEqualsTo(
            target = 0.875f
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationFloatOperationIsBiggerThanTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.FloatOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.FloatOperation.IsBiggerThan(
            target = 0.125f
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationFloatOperationIsBiggerThanOrEqualsTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.FloatOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.FloatOperation.IsBiggerThanOrEquals(
            target = 0.25f
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationDoubleOperationIsSmallerThanTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.DoubleOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.DoubleOperation.IsSmallerThan(
            target = 0.75
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationDoubleOperationIsSmallerThanOrEqualsTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.DoubleOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.DoubleOperation.IsSmallerThanOrEquals(
            target = 1.0
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationDoubleOperationIsEqualsToTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.DoubleOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.DoubleOperation.IsEqualsTo(
            target = 1.25
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationDoubleOperationIsBiggerThanTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.DoubleOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.DoubleOperation.IsBiggerThan(
            target = 1.5
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationDoubleOperationIsBiggerThanOrEqualsTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.DoubleOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.DoubleOperation.IsBiggerThanOrEquals(
            target = 1.75
        ),
        "type", "target"
    )

    @Test
    fun expressionDataExpressionOperationMapOperationContainsKeyTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.ContainsKey(
            key = "key"
        ),
        "type", "key"
    )

    @Test
    fun expressionDataExpressionOperationMapOperationContainsValueTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.ContainsValue(
            value = "any-value"
        ),
        "type", "value"
    )

    @Test
    fun expressionDataExpressionOperationMapOperationIsSizeSmallerThanTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.IsSizeSmallerThan(
            size = 3
        ),
        "type", "size"
    )

    @Test
    fun expressionDataExpressionOperationMapOperationIsSizeSmallerThanOrEqualsTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.IsSizeSmallerThanOrEquals(
            size = 4
        ),
        "type", "size"
    )

    @Test
    fun expressionDataExpressionOperationMapOperationIsSizeEqualsToTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.IsSizeEqualsTo(
            size = 5
        ),
        "type", "size"
    )

    @Test
    fun expressionDataExpressionOperationMapOperationIsSizeBiggerThanTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.IsSizeBiggerThan(
            size = 6
        ),
        "type", "size"
    )

    @Test
    fun expressionDataExpressionOperationMapOperationIsSizeBiggerThanOrEqualsTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.IsSizeBiggerThanOrEquals(
            size = 7
        ),
        "type", "size"
    )

    @Test
    fun expressionDataExpressionOperationMapOperationValueAtKeyEqualsTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.ValueAtKeyEquals(
            key = "key",
            value = "any-value"
        ),
        "type", "key", "value"
    )

    @Test
    fun expressionDataExpressionOperationMapOperationValueAtKeyValidateTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.MapOperation.ValueAtKeyValidate(
            key = "key",
            validation = EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsFalse
        ),
        "type", "key", "validation"
    )

    @Test
    fun expressionDataExpressionOperationListOperationContainsTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.Contains(
            value = "any-value"
        ),
        "type", "value"
    )

    @Test
    fun expressionDataExpressionOperationListOperationInTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.In(
            list = persistentListOf("any-list")
        ),
        "type", "list"
    )

    @Test
    fun expressionDataExpressionOperationListOperationIsSizeSmallerThanTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.IsSizeSmallerThan(
            size = 8
        ),
        "type", "size"
    )

    @Test
    fun expressionDataExpressionOperationListOperationIsSizeSmallerThanOrEqualsTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.IsSizeSmallerThanOrEquals(
            size = 9
        ),
        "type", "size"
    )

    @Test
    fun expressionDataExpressionOperationListOperationIsSizeEqualsToTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.IsSizeEqualsTo(
            size = 10
        ),
        "type", "size"
    )

    @Test
    fun expressionDataExpressionOperationListOperationIsSizeBiggerThanTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.IsSizeBiggerThan(
            size = 2
        ),
        "type", "size"
    )

    @Test
    fun expressionDataExpressionOperationListOperationIsSizeBiggerThanOrEqualsTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.IsSizeBiggerThanOrEquals(
            size = 3
        ),
        "type", "size"
    )

    @Test
    fun expressionDataExpressionOperationListOperationContainsAllTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.ContainsAll(
            items = persistentListOf("any-items")
        ),
        "type", "items"
    )

    @Test
    fun expressionDataExpressionOperationListOperationContainsAnyTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.ListOperation.ContainsAny(
            items = persistentListOf("any-items")
        ),
        "type", "items"
    )

    @Test
    fun expressionDataExpressionOperationLocalDateTimeOperationIsEqualToTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.LocalDateTimeOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.LocalDateTimeOperation.IsEqualTo(
            dateTime = LocalDateTime(2026, 12, 21, 10, 30)
        ),
        "type", "dateTime"
    )

    @Test
    fun expressionDataExpressionOperationLocalDateTimeOperationIsBeforeTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.LocalDateTimeOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.LocalDateTimeOperation.IsBefore(
            dateTime = LocalDateTime(2026, 12, 21, 10, 30)
        ),
        "type", "dateTime"
    )

    @Test
    fun expressionDataExpressionOperationLocalDateTimeOperationIsAfterTravelsWithEveryField() = Contract.assertRoundTrip(
        EvaluateDataEventSchema.Expression.DataExpression.Operation.LocalDateTimeOperation.serializer(),
        EvaluateDataEventSchema.Expression.DataExpression.Operation.LocalDateTimeOperation.IsAfter(
            dateTime = LocalDateTime(2026, 12, 21, 10, 30)
        ),
        "type", "dateTime"
    )
}
