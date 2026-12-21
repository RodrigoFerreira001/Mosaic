package dev.catbit.mosaic.core.data.schemas.event.events.theme

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer

class ResetThemeEventSchemaContractTest {

    @Test
    fun resetThemeEventSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        PolymorphicSerializer(EventSchema::class),
        ResetThemeEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = persistentListOf(Contract.event)
        ),
        "type", "id", "trigger", "events"
    )

    @Test
    fun resetThemeEventSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        PolymorphicSerializer(EventSchema::class),
        ResetThemeEventSchema(
            id = "id",
            trigger = OnClickEventTrigger,
            events = null
        ),
        """{"type":"ResetTheme","id":"id","trigger":{"type":"OnClick"}}"""
    )
}
