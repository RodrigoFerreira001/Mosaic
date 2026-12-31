package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.Serializable

class ShapeSchemaContractTest {

    @Test
    fun roundedCornerRectangleTravelsWithEveryField() = testCase {
        val schema = given {
            ShapeSchema.RoundedCornerRectangle(
                radius = RadiusSchema(
                    topStart = 8,
                    topEnd = 9,
                    bottomStart = 10,
                    bottomEnd = 2
                )
            )
        }

        val wire = whenever { Contract.roundTrip(ShapeSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "radius"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun cutCornerRectangleTravelsWithEveryField() = testCase {
        val schema = given {
            ShapeSchema.CutCornerRectangle(
                radius = RadiusSchema(
                    topStart = 3,
                    topEnd = 4,
                    bottomStart = 5,
                    bottomEnd = 6
                )
            )
        }

        val wire = whenever { Contract.roundTrip(ShapeSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "radius"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun roundedCornerPercentRectangleTravelsWithEveryField() = testCase {
        val schema = given {
            ShapeSchema.RoundedCornerPercentRectangle(
                percent = CornerPercentSchema(
                    topStart = 7,
                    topEnd = 8,
                    bottomStart = 9,
                    bottomEnd = 10
                )
            )
        }

        val wire = whenever { Contract.roundTrip(ShapeSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "percent"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun cutCornerPercentRectangleTravelsWithEveryField() = testCase {
        val schema = given {
            ShapeSchema.CutCornerPercentRectangle(
                percent = CornerPercentSchema(
                    topStart = 2,
                    topEnd = 3,
                    bottomStart = 4,
                    bottomEnd = 5
                )
            )
        }

        val wire = whenever { Contract.roundTrip(ShapeSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "percent"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun themeTravelsWithEveryField() = testCase {
        val schema = given {
            ShapeSchema.Theme(
                value = ShapeSchema.Theme.Shape.EXTRA_EXTRA_LARGE
            )
        }

        val wire = whenever { Contract.roundTrip(ShapeSchema.serializer(), schema) }

        then {
            assertEquals(setOf("type", "value"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun themeShapeTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(ThemeShapeWire.serializer(), ::ThemeShapeWire, ThemeShapeWire::value, ShapeSchema.Theme.Shape.entries) }

        then {
            assertEquals(
                mapOf(
                    ShapeSchema.Theme.Shape.EXTRA_SMALL to "EXTRA_SMALL",
                    ShapeSchema.Theme.Shape.SMALL to "SMALL",
                    ShapeSchema.Theme.Shape.MEDIUM to "MEDIUM",
                    ShapeSchema.Theme.Shape.LARGE to "LARGE",
                    ShapeSchema.Theme.Shape.LARGE_INCREASED to "LARGE_INCREASED",
                    ShapeSchema.Theme.Shape.EXTRA_LARGE to "EXTRA_LARGE",
                    ShapeSchema.Theme.Shape.EXTRA_LARGE_INCREASED to "EXTRA_LARGE_INCREASED",
                    ShapeSchema.Theme.Shape.EXTRA_EXTRA_LARGE to "EXTRA_EXTRA_LARGE"
                ),
                wire.names
            )
            assertEquals(ShapeSchema.Theme.Shape.entries, wire.decoded)
        }
    }

    @Serializable
    private class ThemeShapeWire(val value: ShapeSchema.Theme.Shape)
}
