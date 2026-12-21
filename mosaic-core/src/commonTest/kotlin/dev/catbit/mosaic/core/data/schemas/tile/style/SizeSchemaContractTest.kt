package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.serializer

class SizeSchemaContractTest {

    @Test
    fun sizeSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        SizeSchema.serializer(),
        SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Fill(
                max = 8
            ),
            height = SizeSchema.Behavior.Vertical.Fill(
                max = 9
            )
        ),
        "width", "height"
    )

    @Test
    fun behaviorHorizontalFillTravelsWithEveryField() = Contract.assertRoundTrip(
        SizeSchema.Behavior.Horizontal.serializer(),
        SizeSchema.Behavior.Horizontal.Fill(
            max = 10
        ),
        "type", "max"
    )

    @Test
    fun behaviorHorizontalFillFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        SizeSchema.Behavior.Horizontal.serializer(),
        SizeSchema.Behavior.Horizontal.Fill(
            max = null
        ),
        """{"type":"fill"}"""
    )

    @Test
    fun behaviorHorizontalFixedTravelsWithEveryField() = Contract.assertRoundTrip(
        SizeSchema.Behavior.Horizontal.serializer(),
        SizeSchema.Behavior.Horizontal.Fixed(
            value = 2
        ),
        "type", "value"
    )

    @Test
    fun behaviorHorizontalWeightTravelsWithEveryField() = Contract.assertRoundTrip(
        SizeSchema.Behavior.Horizontal.serializer(),
        SizeSchema.Behavior.Horizontal.Weight(
            value = 0.875f
        ),
        "type", "value"
    )

    @Test
    fun behaviorHorizontalSpanTravelsWithEveryField() = Contract.assertRoundTrip(
        SizeSchema.Behavior.Horizontal.serializer(),
        SizeSchema.Behavior.Horizontal.Span(
            value = 4
        ),
        "type", "value"
    )

    @Test
    fun behaviorHorizontalFlexTravelsWithEveryField() = Contract.assertRoundTrip(
        SizeSchema.Behavior.Horizontal.serializer(),
        SizeSchema.Behavior.Horizontal.Flex(
            grow = 0.25f,
            shrink = 0.375f,
            basis = SizeSchema.Behavior.Horizontal.Flex.FlexBasis.Auto,
            alignSelf = SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Baseline,
            order = 7
        ),
        "type", "grow", "shrink", "basis", "alignSelf", "order"
    )

    @Test
    fun behaviorHorizontalFlexFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        SizeSchema.Behavior.Horizontal.serializer(),
        SizeSchema.Behavior.Horizontal.Flex(
            grow = null,
            shrink = null,
            basis = null,
            alignSelf = null,
            order = null
        ),
        """{"type":"flex"}"""
    )

    @Test
    fun behaviorHorizontalFlexFlexBasisFixedTravelsWithEveryField() = Contract.assertRoundTrip(
        SizeSchema.Behavior.Horizontal.Flex.FlexBasis.serializer(),
        SizeSchema.Behavior.Horizontal.Flex.FlexBasis.Fixed(
            value = 8
        ),
        "type", "value"
    )

    @Test
    fun behaviorHorizontalFlexFlexBasisFractionTravelsWithEveryField() = Contract.assertRoundTrip(
        SizeSchema.Behavior.Horizontal.Flex.FlexBasis.serializer(),
        SizeSchema.Behavior.Horizontal.Flex.FlexBasis.Fraction(
            value = 0.75f
        ),
        "type", "value"
    )

    @Test
    fun behaviorHorizontalFlexFlexAlignSelfTravelsUnderItsWireNames() = Contract.assertEnumWire(
        serializer<SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf>(),
        SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.entries,
        SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Auto to "Auto",
        SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Start to "Start",
        SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Center to "Center",
        SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.End to "End",
        SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Stretch to "Stretch",
        SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Baseline to "Baseline"
    )

    @Test
    fun behaviorVerticalFillTravelsWithEveryField() = Contract.assertRoundTrip(
        SizeSchema.Behavior.Vertical.serializer(),
        SizeSchema.Behavior.Vertical.Fill(
            max = 10
        ),
        "type", "max"
    )

    @Test
    fun behaviorVerticalFillFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        SizeSchema.Behavior.Vertical.serializer(),
        SizeSchema.Behavior.Vertical.Fill(
            max = null
        ),
        """{"type":"fill"}"""
    )

    @Test
    fun behaviorVerticalFixedTravelsWithEveryField() = Contract.assertRoundTrip(
        SizeSchema.Behavior.Vertical.serializer(),
        SizeSchema.Behavior.Vertical.Fixed(
            value = 2
        ),
        "type", "value"
    )

    @Test
    fun behaviorVerticalWeightTravelsWithEveryField() = Contract.assertRoundTrip(
        SizeSchema.Behavior.Vertical.serializer(),
        SizeSchema.Behavior.Vertical.Weight(
            value = 0.25f
        ),
        "type", "value"
    )

    @Test
    fun behaviorVerticalSpanTravelsWithEveryField() = Contract.assertRoundTrip(
        SizeSchema.Behavior.Vertical.serializer(),
        SizeSchema.Behavior.Vertical.Span(
            value = 4
        ),
        "type", "value"
    )

    @Test
    fun behaviorVerticalFillRowTravelsWithEveryField() = Contract.assertRoundTrip(
        SizeSchema.Behavior.Vertical.serializer(),
        SizeSchema.Behavior.Vertical.FillRow(
            fraction = 0.5f
        ),
        "type", "fraction"
    )

    @Test
    fun behaviorVerticalFillRowFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        SizeSchema.Behavior.Vertical.serializer(),
        SizeSchema.Behavior.Vertical.FillRow(
            fraction = 1.0f
        ),
        """{"type":"fillRow"}"""
    )
}
