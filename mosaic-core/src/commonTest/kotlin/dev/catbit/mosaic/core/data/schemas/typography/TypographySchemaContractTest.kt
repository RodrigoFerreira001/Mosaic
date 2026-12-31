package dev.catbit.mosaic.core.data.schemas.typography

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.Serializable

class TypographySchemaContractTest {

    @Test
    fun typographySchemaTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(TypographySchemaWire.serializer(), ::TypographySchemaWire, TypographySchemaWire::value, TypographySchema.entries) }

        then {
            assertEquals(
                mapOf(
                    TypographySchema.DISPLAY_LARGE to "DISPLAY_LARGE",
                    TypographySchema.DISPLAY_MEDIUM to "DISPLAY_MEDIUM",
                    TypographySchema.DISPLAY_SMALL to "DISPLAY_SMALL",
                    TypographySchema.HEADLINE_LARGE to "HEADLINE_LARGE",
                    TypographySchema.HEADLINE_MEDIUM to "HEADLINE_MEDIUM",
                    TypographySchema.HEADLINE_SMALL to "HEADLINE_SMALL",
                    TypographySchema.TITLE_LARGE to "TITLE_LARGE",
                    TypographySchema.TITLE_MEDIUM to "TITLE_MEDIUM",
                    TypographySchema.TITLE_SMALL to "TITLE_SMALL",
                    TypographySchema.BODY_LARGE to "BODY_LARGE",
                    TypographySchema.BODY_MEDIUM to "BODY_MEDIUM",
                    TypographySchema.BODY_SMALL to "BODY_SMALL",
                    TypographySchema.LABEL_LARGE to "LABEL_LARGE",
                    TypographySchema.LABEL_MEDIUM to "LABEL_MEDIUM",
                    TypographySchema.LABEL_SMALL to "LABEL_SMALL"
                ),
                wire.names
            )
            assertEquals(TypographySchema.entries, wire.decoded)
        }
    }

    @Serializable
    private class TypographySchemaWire(val value: TypographySchema)
}
