package dev.catbit.mosaic.core.data.schemas.animation

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class ContentTransitionSchemaContractTest {

    @Test
    fun contentTransitionSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            ContentTransitionSchema(
                enter = persistentListOf(EnterTransitionSchema.ExpandIn(
                    animationSpec = AnimationSpecSchema.Spring(
                        dampingRatio = 0.375f,
                        stiffness = 0.5f
                    )
                )),
                exit = persistentListOf(ExitTransitionSchema.FadeOut(
                    animationSpec = AnimationSpecSchema.Spring(
                        dampingRatio = 0.625f,
                        stiffness = 0.75f
                    ),
                    targetAlpha = 0.875f
                ))
            )
        }

        val wire = whenever { Contract.roundTrip(ContentTransitionSchema.serializer(), schema) }

        then {
            assertEquals(setOf("enter", "exit"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun contentTransitionSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(ContentTransitionSchema.serializer(), payload) }

        then {
            assertEquals(
                ContentTransitionSchema(
                    enter = persistentListOf(),
                    exit = persistentListOf()
                ),
                decoded
            )
        }
    }
}
