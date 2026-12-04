package dev.catbit.mosaic.core.data.schemas.color

import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ColorSchemaSerializationTest {

    private val serializer = MosaicSerializer()

    private fun encode(color: ColorSchema) = serializer.encodeToString<ColorSchema>(color)

    private fun decode(json: String) = serializer.decodeFromString<ColorSchema>(json)

    @Test
    fun themeWithoutAlphaEncodesWithoutAlphaKey() {
        val json = encode(ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY))

        assertFalse(json.contains("alpha"), json)
    }

    @Test
    fun payloadsFromBeforeAlphaStillDecode() {
        assertEquals(
            ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE_CONTAINER_HIGHEST),
            decode("""{"type":"theme","value":"SURFACE_CONTAINER_HIGHEST"}""")
        )
        assertEquals(ColorSchema.Hex("#FF5722"), decode("""{"type":"hex","value":"#FF5722"}"""))
        assertEquals(
            ColorSchema.Rgba(1f, 0.5f, 0f, 1f),
            decode("""{"type":"rgba","r":1.0,"g":0.5,"b":0.0,"alpha":1.0}""")
        )
    }

    @Test
    fun themeWithAlphaRoundTrips() {
        val color = ColorSchema.Theme(ColorSchema.Theme.Color.ON_SURFACE, alpha = 0.38f)

        val json = encode(color)

        assertTrue(json.contains("alpha"), json)
        assertEquals(color, decode(json))
    }

    @Test
    fun everyThemeRoleRoundTrips() {
        ColorSchema.Theme.Color.entries.forEach { role ->
            val color = ColorSchema.Theme(role)

            assertEquals(color, decode(encode(color)), role.name)
        }
    }

    @Test
    fun fixedRolesAndSurfaceTintExist() {
        val names = ColorSchema.Theme.Color.entries.map { it.name }.toSet()
        val expected = listOf("PRIMARY", "SECONDARY", "TERTIARY").flatMap { family ->
            listOf(
                "${family}_FIXED",
                "${family}_FIXED_DIM",
                "ON_${family}_FIXED",
                "ON_${family}_FIXED_VARIANT"
            )
        } + "SURFACE_TINT"

        assertEquals(emptySet(), expected.toSet() - names)
    }

    @Test
    fun existingRolesAreStillThere() {
        val names = ColorSchema.Theme.Color.entries.map { it.name }.toSet()

        assertTrue(
            names.containsAll(listOf("PRIMARY", "ON_PRIMARY", "SURFACE_CONTAINER_LOWEST", "SCRIM", "INVERSE_PRIMARY"))
        )
    }
}
