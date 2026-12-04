package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.serialization.KSerializer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ElevationSchemaSerializationTest {

    private val json = MosaicSerializer().json
    private val two = ElevationSchema.Dp(2)
    private val level = ElevationSchema.Level(ElevationSchema.Level.Value.LEVEL_3)

    private fun <T> check(serializer: KSerializer<T>, empty: T, partial: T) {
        assertEquals("{}", json.encodeToString(serializer, empty), serializer.descriptor.serialName)
        assertEquals(empty, json.decodeFromString(serializer, "{}"))
        assertEquals(partial, json.decodeFromString(serializer, json.encodeToString(serializer, partial)))
    }

    @Test
    fun elevationVariantsRoundTrip() {
        val values = listOf<ElevationSchema>(ElevationSchema.Dp(0), two, ElevationSchema.Dp(-4)) +
            ElevationSchema.Level.Value.entries.map { ElevationSchema.Level(it) }

        values.forEach { value ->
            val encoded = json.encodeToString(ElevationSchema.serializer(), value)

            assertEquals(value, json.decodeFromString(ElevationSchema.serializer(), encoded), value.toString())
        }
    }

    @Test
    fun elevationLevelsAreTheSixMaterialLevels() {
        assertEquals(
            listOf("LEVEL_0", "LEVEL_1", "LEVEL_2", "LEVEL_3", "LEVEL_4", "LEVEL_5"),
            ElevationSchema.Level.Value.entries.map { it.name }
        )
    }

    @Test
    fun elevationUsesItsOwnTypeNames() {
        assertEquals("""{"type":"dp","value":2}""", json.encodeToString(ElevationSchema.serializer(), two))
        assertEquals("""{"type":"level","value":"LEVEL_3"}""", json.encodeToString(ElevationSchema.serializer(), level))
    }

    @Test
    fun componentElevationSchemasRoundTrip() {
        check(ButtonElevationSchema.serializer(), ButtonElevationSchema(), ButtonElevationSchema(pressedElevation = two))
        check(ChipElevationSchema.serializer(), ChipElevationSchema(), ChipElevationSchema(elevation = level, draggedElevation = two))
        check(
            SelectableChipElevationSchema.serializer(),
            SelectableChipElevationSchema(),
            SelectableChipElevationSchema(disabledElevation = two)
        )
        check(CardElevationSchema.serializer(), CardElevationSchema(), CardElevationSchema(defaultElevation = level))
        check(
            FloatingActionButtonElevationSchema.serializer(),
            FloatingActionButtonElevationSchema(),
            FloatingActionButtonElevationSchema(hoveredElevation = two)
        )
    }

    @Test
    fun settingOneStateLeavesTheOthersNull() {
        val elevation = ButtonElevationSchema(pressedElevation = two)

        assertNull(elevation.defaultElevation)
        assertNull(elevation.focusedElevation)
        assertNull(elevation.hoveredElevation)
        assertNull(elevation.disabledElevation)
    }
}
