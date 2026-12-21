package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.Serializable

class ShapeSchemaContractTest {

    @Test
    fun roundedCornerRectangleTravelsWithEveryField() = Contract.assertRoundTrip(
        ShapeSchema.serializer(),
        ShapeSchema.RoundedCornerRectangle(
            radius = RadiusSchema(
                topStart = 8,
                topEnd = 9,
                bottomStart = 10,
                bottomEnd = 2
            )
        ),
        "type", "radius"
    )

    @Test
    fun cutCornerRectangleTravelsWithEveryField() = Contract.assertRoundTrip(
        ShapeSchema.serializer(),
        ShapeSchema.CutCornerRectangle(
            radius = RadiusSchema(
                topStart = 3,
                topEnd = 4,
                bottomStart = 5,
                bottomEnd = 6
            )
        ),
        "type", "radius"
    )

    @Test
    fun roundedCornerPercentRectangleTravelsWithEveryField() = Contract.assertRoundTrip(
        ShapeSchema.serializer(),
        ShapeSchema.RoundedCornerPercentRectangle(
            percent = CornerPercentSchema(
                topStart = 7,
                topEnd = 8,
                bottomStart = 9,
                bottomEnd = 10
            )
        ),
        "type", "percent"
    )

    @Test
    fun cutCornerPercentRectangleTravelsWithEveryField() = Contract.assertRoundTrip(
        ShapeSchema.serializer(),
        ShapeSchema.CutCornerPercentRectangle(
            percent = CornerPercentSchema(
                topStart = 2,
                topEnd = 3,
                bottomStart = 4,
                bottomEnd = 5
            )
        ),
        "type", "percent"
    )

    @Test
    fun themeTravelsWithEveryField() = Contract.assertRoundTrip(
        ShapeSchema.serializer(),
        ShapeSchema.Theme(
            value = ShapeSchema.Theme.Shape.EXTRA_EXTRA_LARGE
        ),
        "type", "value"
    )

    @Test
    fun themeShapeTravelsUnderItsWireNames() = Contract.assertEnumWire(
        ThemeShapeWire.serializer(),
        ::ThemeShapeWire,
        ThemeShapeWire::value,
        ShapeSchema.Theme.Shape.entries,
        ShapeSchema.Theme.Shape.EXTRA_SMALL to "EXTRA_SMALL",
        ShapeSchema.Theme.Shape.SMALL to "SMALL",
        ShapeSchema.Theme.Shape.MEDIUM to "MEDIUM",
        ShapeSchema.Theme.Shape.LARGE to "LARGE",
        ShapeSchema.Theme.Shape.LARGE_INCREASED to "LARGE_INCREASED",
        ShapeSchema.Theme.Shape.EXTRA_LARGE to "EXTRA_LARGE",
        ShapeSchema.Theme.Shape.EXTRA_LARGE_INCREASED to "EXTRA_LARGE_INCREASED",
        ShapeSchema.Theme.Shape.EXTRA_EXTRA_LARGE to "EXTRA_EXTRA_LARGE"
    )

    @Serializable
    private class ThemeShapeWire(val value: ShapeSchema.Theme.Shape)
}
