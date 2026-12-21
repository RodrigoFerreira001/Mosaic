package dev.catbit.mosaic.core.data.schemas.animation

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf

class ContentTransitionSchemaContractTest {

    @Test
    fun contentTransitionSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        ContentTransitionSchema.serializer(),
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
        ),
        "enter", "exit"
    )

    @Test
    fun contentTransitionSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ContentTransitionSchema.serializer(),
        ContentTransitionSchema(
            enter = persistentListOf(),
            exit = persistentListOf()
        ),
        """{}"""
    )
}
