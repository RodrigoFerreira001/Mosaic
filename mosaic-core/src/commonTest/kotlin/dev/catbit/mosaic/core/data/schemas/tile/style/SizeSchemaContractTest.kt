package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.serializer

class SizeSchemaContractTest {

    @Test
    fun sizeSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            SizeSchema(
                width = SizeSchema.Behavior.Horizontal.Fill(
                    max = 8
                ),
                height = SizeSchema.Behavior.Vertical.Fill(
                    max = 9
                )
            )
        }

        val wire = whenever { Contract.roundTrip(SizeSchema.serializer(), schema) }

        then {
            assertEquals(setOf("width", "height"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun behaviorHorizontalFillTravelsWithEveryField() = testCase {
        val schema = given {
            SizeSchema.Behavior.Horizontal.Fill(
                max = 10
            )
        }

        val wire = whenever { Contract.roundTrip(SizeSchema.Behavior.Horizontal.serializer(), schema) }

        then {
            assertEquals(setOf("type", "max"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun behaviorHorizontalFillFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"fill"}""" }

        val decoded = whenever { Contract.decode(SizeSchema.Behavior.Horizontal.serializer(), payload) }

        then {
            assertEquals(
                SizeSchema.Behavior.Horizontal.Fill(
                    max = null
                ),
                decoded
            )
        }
    }

    @Test
    fun behaviorHorizontalFixedTravelsWithEveryField() = testCase {
        val schema = given {
            SizeSchema.Behavior.Horizontal.Fixed(
                value = 2
            )
        }

        val wire = whenever { Contract.roundTrip(SizeSchema.Behavior.Horizontal.serializer(), schema) }

        then {
            assertEquals(setOf("type", "value"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun behaviorHorizontalWeightTravelsWithEveryField() = testCase {
        val schema = given {
            SizeSchema.Behavior.Horizontal.Weight(
                value = 0.875f
            )
        }

        val wire = whenever { Contract.roundTrip(SizeSchema.Behavior.Horizontal.serializer(), schema) }

        then {
            assertEquals(setOf("type", "value"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun behaviorHorizontalSpanTravelsWithEveryField() = testCase {
        val schema = given {
            SizeSchema.Behavior.Horizontal.Span(
                value = 4
            )
        }

        val wire = whenever { Contract.roundTrip(SizeSchema.Behavior.Horizontal.serializer(), schema) }

        then {
            assertEquals(setOf("type", "value"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun behaviorHorizontalFlexTravelsWithEveryField() = testCase {
        val schema = given {
            SizeSchema.Behavior.Horizontal.Flex(
                grow = 0.25f,
                shrink = 0.375f,
                basis = SizeSchema.Behavior.Horizontal.Flex.FlexBasis.Auto,
                alignSelf = SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Baseline,
                order = 7
            )
        }

        val wire = whenever { Contract.roundTrip(SizeSchema.Behavior.Horizontal.serializer(), schema) }

        then {
            assertEquals(setOf("type", "grow", "shrink", "basis", "alignSelf", "order"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun behaviorHorizontalFlexFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"flex"}""" }

        val decoded = whenever { Contract.decode(SizeSchema.Behavior.Horizontal.serializer(), payload) }

        then {
            assertEquals(
                SizeSchema.Behavior.Horizontal.Flex(
                    grow = null,
                    shrink = null,
                    basis = null,
                    alignSelf = null,
                    order = null
                ),
                decoded
            )
        }
    }

    @Test
    fun behaviorHorizontalFlexFlexBasisFixedTravelsWithEveryField() = testCase {
        val schema = given {
            SizeSchema.Behavior.Horizontal.Flex.FlexBasis.Fixed(
                value = 8
            )
        }

        val wire = whenever { Contract.roundTrip(SizeSchema.Behavior.Horizontal.Flex.FlexBasis.serializer(), schema) }

        then {
            assertEquals(setOf("type", "value"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun behaviorHorizontalFlexFlexBasisFractionTravelsWithEveryField() = testCase {
        val schema = given {
            SizeSchema.Behavior.Horizontal.Flex.FlexBasis.Fraction(
                value = 0.75f
            )
        }

        val wire = whenever { Contract.roundTrip(SizeSchema.Behavior.Horizontal.Flex.FlexBasis.serializer(), schema) }

        then {
            assertEquals(setOf("type", "value"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun behaviorHorizontalFlexFlexAlignSelfTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf>(), SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.entries) }

        then {
            assertEquals(
                mapOf(
                    SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Auto to "Auto",
                    SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Start to "Start",
                    SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Center to "Center",
                    SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.End to "End",
                    SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Stretch to "Stretch",
                    SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Baseline to "Baseline"
                ),
                wire.names
            )
            assertEquals(SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.entries, wire.decoded)
        }
    }

    @Test
    fun behaviorVerticalFillTravelsWithEveryField() = testCase {
        val schema = given {
            SizeSchema.Behavior.Vertical.Fill(
                max = 10
            )
        }

        val wire = whenever { Contract.roundTrip(SizeSchema.Behavior.Vertical.serializer(), schema) }

        then {
            assertEquals(setOf("type", "max"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun behaviorVerticalFillFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"fill"}""" }

        val decoded = whenever { Contract.decode(SizeSchema.Behavior.Vertical.serializer(), payload) }

        then {
            assertEquals(
                SizeSchema.Behavior.Vertical.Fill(
                    max = null
                ),
                decoded
            )
        }
    }

    @Test
    fun behaviorVerticalFixedTravelsWithEveryField() = testCase {
        val schema = given {
            SizeSchema.Behavior.Vertical.Fixed(
                value = 2
            )
        }

        val wire = whenever { Contract.roundTrip(SizeSchema.Behavior.Vertical.serializer(), schema) }

        then {
            assertEquals(setOf("type", "value"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun behaviorVerticalWeightTravelsWithEveryField() = testCase {
        val schema = given {
            SizeSchema.Behavior.Vertical.Weight(
                value = 0.25f
            )
        }

        val wire = whenever { Contract.roundTrip(SizeSchema.Behavior.Vertical.serializer(), schema) }

        then {
            assertEquals(setOf("type", "value"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun behaviorVerticalSpanTravelsWithEveryField() = testCase {
        val schema = given {
            SizeSchema.Behavior.Vertical.Span(
                value = 4
            )
        }

        val wire = whenever { Contract.roundTrip(SizeSchema.Behavior.Vertical.serializer(), schema) }

        then {
            assertEquals(setOf("type", "value"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun behaviorVerticalFillRowTravelsWithEveryField() = testCase {
        val schema = given {
            SizeSchema.Behavior.Vertical.FillRow(
                fraction = 0.5f
            )
        }

        val wire = whenever { Contract.roundTrip(SizeSchema.Behavior.Vertical.serializer(), schema) }

        then {
            assertEquals(setOf("type", "fraction"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun behaviorVerticalFillRowFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"type":"fillRow"}""" }

        val decoded = whenever { Contract.decode(SizeSchema.Behavior.Vertical.serializer(), payload) }

        then {
            assertEquals(
                SizeSchema.Behavior.Vertical.FillRow(
                    fraction = 1.0f
                ),
                decoded
            )
        }
    }
}
