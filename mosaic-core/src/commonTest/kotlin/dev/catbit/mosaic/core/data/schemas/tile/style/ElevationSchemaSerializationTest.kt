package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.core.test.Contract.AllOptional
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ElevationSchemaSerializationTest {

    private val json = MosaicSerializer().json
    private val two = ElevationSchema.Dp(2)
    private val level = ElevationSchema.Level(ElevationSchema.Level.Value.LEVEL_3)

    @Test
    fun elevationVariantsRoundTrip() = testCase {
        val values = given {
            listOf<ElevationSchema>(ElevationSchema.Dp(0), two, ElevationSchema.Dp(-4)) +
                ElevationSchema.Level.Value.entries.map { ElevationSchema.Level(it) }
        }

        forEachCase(values) { value ->
            val encoded = whenever { json.encodeToString(ElevationSchema.serializer(), value) }

            then { assertEquals(value, json.decodeFromString(ElevationSchema.serializer(), encoded), value.toString()) }
        }
    }

    @Test
    fun elevationLevelsAreTheSixMaterialLevels() = testCase {
        val levels = whenever { ElevationSchema.Level.Value.entries.map { it.name } }

        then { assertEquals(listOf("LEVEL_0", "LEVEL_1", "LEVEL_2", "LEVEL_3", "LEVEL_4", "LEVEL_5"), levels) }
    }

    @Test
    fun elevationUsesItsOwnTypeNames() = testCase {
        val results = whenever { listOf(json.encodeToString(ElevationSchema.serializer(), two), json.encodeToString(ElevationSchema.serializer(), level)) }

        then { assertEquals(listOf("""{"type":"dp","value":2}""", """{"type":"level","value":"LEVEL_3"}"""), results) }
    }

    @Test
    fun theElevationsOfTheComponentsAreAllOptional() = testCase {
        val schemas = given {
            listOf(
                AllOptional(ButtonElevationSchema.serializer(), ButtonElevationSchema(), ButtonElevationSchema(pressedElevation = two)),
                AllOptional(ChipElevationSchema.serializer(), ChipElevationSchema(), ChipElevationSchema(elevation = level, draggedElevation = two)),
                AllOptional(
                    SelectableChipElevationSchema.serializer(),
                    SelectableChipElevationSchema(),
                    SelectableChipElevationSchema(disabledElevation = two)
                ),
                AllOptional(CardElevationSchema.serializer(), CardElevationSchema(), CardElevationSchema(defaultElevation = level)),
                AllOptional(
                    FloatingActionButtonElevationSchema.serializer(),
                    FloatingActionButtonElevationSchema(),
                    FloatingActionButtonElevationSchema(hoveredElevation = two)
                )
            )
        }

        forEachCase(schemas) { schema ->
            val sent = whenever { schema.send() }

            then { assertEquals(Contract.everythingComesBack, sent) }
        }
    }

    @Test
    fun settingOneStateLeavesTheOthersNull() = testCase {
        val elevation = whenever { ButtonElevationSchema(pressedElevation = two) }

        then {
            assertNull(elevation.defaultElevation)
            assertNull(elevation.focusedElevation)
            assertNull(elevation.hoveredElevation)
            assertNull(elevation.disabledElevation)
        }
    }
}
