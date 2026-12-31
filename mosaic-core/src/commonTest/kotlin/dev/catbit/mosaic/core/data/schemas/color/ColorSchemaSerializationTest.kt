package dev.catbit.mosaic.core.data.schemas.color

import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ColorSchemaSerializationTest {

    private val serializer = MosaicSerializer()

    private fun encode(color: ColorSchema) = serializer.encodeToString<ColorSchema>(color)

    private fun decode(json: String) = serializer.decodeFromString<ColorSchema>(json)

    @Test
    fun themeWithoutAlphaEncodesWithoutAlphaKey() = testCase {
        val json = whenever { encode(ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY)) }

        then { assertFalse(json.contains("alpha"), json) }
    }

    @Test
    fun payloadsFromBeforeAlphaStillDecode() = testCase {
        val results = whenever {
            listOf(
                decode("""{"type":"theme","value":"SURFACE_CONTAINER_HIGHEST"}"""),
                decode("""{"type":"hex","value":"#FF5722"}"""),
                decode("""{"type":"rgba","r":1.0,"g":0.5,"b":0.0,"alpha":1.0}""")
            )
        }

        then {
            assertEquals(
                listOf(
                    ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE_CONTAINER_HIGHEST),
                    ColorSchema.Hex("#FF5722"),
                    ColorSchema.Rgba(1f, 0.5f, 0f, 1f)
                ),
                results
            )
        }
    }

    @Test
    fun themeWithAlphaRoundTrips() = testCase {
        val color = given { ColorSchema.Theme(ColorSchema.Theme.Color.ON_SURFACE, alpha = 0.38f) }

        val json = whenever { encode(color) }

        then {
            assertTrue(json.contains("alpha"), json)
            assertEquals(color, decode(json))
        }
    }

    @Test
    fun everyThemeRoleRoundTrips() = testCase {
        forEachCase(ColorSchema.Theme.Color.entries) { role ->
            val color = given { ColorSchema.Theme(role) }

            val result = whenever { decode(encode(color)) }

            then { assertEquals(color, result, role.name) }
        }
    }

    @Test
    fun fixedRolesAndSurfaceTintExist() = testCase {
        val names = given { ColorSchema.Theme.Color.entries.map { it.name }.toSet() }

        val expected = whenever {
            listOf("PRIMARY", "SECONDARY", "TERTIARY").flatMap { family ->
                listOf(
                    "${family}_FIXED",
                    "${family}_FIXED_DIM",
                    "ON_${family}_FIXED",
                    "ON_${family}_FIXED_VARIANT"
                )
            } + "SURFACE_TINT"
        }

        then { assertEquals(emptySet(), expected.toSet() - names) }
    }

    @Test
    fun existingRolesAreStillThere() = testCase {
        val names = whenever { ColorSchema.Theme.Color.entries.map { it.name }.toSet() }

        then {
            assertTrue(
                names.containsAll(listOf("PRIMARY", "ON_PRIMARY", "SURFACE_CONTAINER_LOWEST", "SCRIM", "INVERSE_PRIMARY"))
            )
        }
    }
}
