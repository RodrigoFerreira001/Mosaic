package dev.catbit.mosaic.core.data.schemas.event.events.data

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class DataSchemaReadsTest {

    @Test
    fun anInlineUpdateKeepsItsDataAsPlainValues() = testCase {
        val update = whenever {
            Contract.json.decodeFromString(
                PolymorphicSerializer(UpdateDataEventSchema.Update.UpdateDate::class),
                """{"type":"Inline","data":{"name":"Ana","age":30,"tags":["a"],"missing":null}}"""
            )
        }

        then {
            assertEquals(
                mapOf("name" to "Ana", "age" to 30, "tags" to listOf("a"), "missing" to null),
                assertIs<UpdateDataEventSchema.Update.UpdateDate.Inline>(update).data
            )
        }
    }

    @Test
    fun theNullAndBooleanOperationsDecodeThroughTheirOwnFamily() = testCase {
        val operations = whenever {
            listOf(
                Contract.decode(EvaluateDataEventSchema.Expression.DataExpression.Operation.NullOperation.serializer(), """{"type":"Null_IsNotNull"}"""),
                Contract.decode(EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.serializer(), """{"type":"Boolean_IsTrue"}""")
            )
        }

        then {
            assertEquals(
                listOf(
                    EvaluateDataEventSchema.Expression.DataExpression.Operation.NullOperation.IsNotNull,
                    EvaluateDataEventSchema.Expression.DataExpression.Operation.BooleanOperation.IsTrue
                ),
                operations
            )
        }
    }
}
