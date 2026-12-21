package dev.catbit.mosaic.core.data.schemas.event.events.data

import dev.catbit.mosaic.core.test.Contract
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class DataSchemaReadsTest {

    @Test
    fun anInlineUpdateKeepsItsDataAsPlainValues() {
        val update = Contract.json.decodeFromString(
            PolymorphicSerializer(UpdateDataEventSchema.Update.UpdateDate::class),
            """{"type":"Inline","data":{"name":"Ana","age":30,"tags":["a"],"missing":null}}"""
        )

        assertEquals(
            mapOf("name" to "Ana", "age" to 30, "tags" to listOf("a"), "missing" to null),
            assertIs<UpdateDataEventSchema.Update.UpdateDate.Inline>(update).data
        )
    }

    @Test
    fun theNullAndBooleanOperationsDecodeThroughTheirOwnFamily() {
        assertEquals(
            EvaluateDataEventSchema.Expression.DataExpression.Operation.NullOperation.IsNotNull,
            Contract.json.decodeFromString(
                EvaluateDataEventSchema.Expression.DataExpression.Operation.NullOperation.serializer(),
                """{"type":"Null_IsNotNull"}"""
            )
        )
        assertEquals(
            EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsTrue,
            Contract.json.decodeFromString(
                EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.serializer(),
                """{"type":"Boolean_IsTrue"}"""
            )
        )
    }
}
