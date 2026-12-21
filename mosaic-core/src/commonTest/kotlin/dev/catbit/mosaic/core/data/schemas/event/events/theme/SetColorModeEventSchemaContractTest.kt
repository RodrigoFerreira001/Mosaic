package dev.catbit.mosaic.core.data.schemas.event.events.theme

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.serializer

class SetColorModeEventSchemaContractTest {

    @Test
    fun setColorModeEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        SetColorModeEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event),
            colorMode = SetColorModeEventSchema.ColorMode.SystemDefault
        ),
        "type", "id", "trigger", "events", "colorMode"
    )

    @Test
    fun setColorModeEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        SetColorModeEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null,
            colorMode = SetColorModeEventSchema.ColorMode.SystemDefault
        ),
        """{"type":"SetColorMode","id":"id","trigger":{"type":"OnClick"},"colorMode":"SystemDefault"}"""
    )

    @Test
    fun colorModeTravelsUnderItsWireNames() = Contract.assertEnumWire(
        serializer<SetColorModeEventSchema.ColorMode>(),
        SetColorModeEventSchema.ColorMode.entries,
        SetColorModeEventSchema.ColorMode.Light to "Light",
        SetColorModeEventSchema.ColorMode.Dark to "Dark",
        SetColorModeEventSchema.ColorMode.SystemDefault to "SystemDefault"
    )
}
