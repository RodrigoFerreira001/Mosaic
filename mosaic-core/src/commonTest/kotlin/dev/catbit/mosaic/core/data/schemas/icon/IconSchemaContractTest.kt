package dev.catbit.mosaic.core.data.schemas.icon

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.Serializable

class IconSchemaContractTest {

    @Test
    fun iconSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        IconSchema.serializer(),
        IconSchema(
            name = "name",
            color = ColorSchema.Hex(
                value = "value"
            ),
            size = 7,
            style = IconSchema.Style.SHARP
        ),
        "name", "color", "size", "style"
    )

    @Test
    fun iconSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        IconSchema.serializer(),
        IconSchema(
            name = "name",
            color = null,
            size = null,
            style = IconSchema.Style.OUTLINED
        ),
        """{"name":"name"}"""
    )

    @Test
    fun styleTravelsUnderItsWireNames() = Contract.assertEnumWire(
        StyleWire.serializer(),
        ::StyleWire,
        StyleWire::value,
        IconSchema.Style.entries,
        IconSchema.Style.OUTLINED to "OUTLINED",
        IconSchema.Style.ROUNDED to "ROUNDED",
        IconSchema.Style.SHARP to "SHARP"
    )

    @Serializable
    private class StyleWire(val value: IconSchema.Style)
}
