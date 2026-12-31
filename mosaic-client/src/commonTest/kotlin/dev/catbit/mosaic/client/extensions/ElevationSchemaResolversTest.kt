package dev.catbit.mosaic.client.extensions

import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.test.support.composeTestCase
import dev.catbit.mosaic.client.test.support.composing
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatingActionButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SelectableChipElevationSchema
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@OptIn(ExperimentalTestApi::class)
class ElevationSchemaResolversTest : PlatformUiTest() {

    private fun inComposition(block: @Composable () -> Unit) = runComposeUiTest { setContent { block() } }

    @Test
    fun buttonRecipesEqualTheComposeDefaults() = composeTestCase {
        val (expected, resolved) = whenever {
            composing {
                listOf(
                    ButtonDefaults.buttonElevation(),
                    ButtonDefaults.elevatedButtonElevation(),
                    ButtonDefaults.filledTonalButtonElevation()
                ) to listOf(
                    ButtonElevationSchema().resolveFilled(),
                    ButtonElevationSchema().resolveElevated(),
                    ButtonElevationSchema().resolveFilledTonal()
                )
            }
        }

        then { assertEquals(expected, resolved) }
    }

    @Test
    fun chipRecipesEqualTheComposeDefaults() = composeTestCase {
        val (expected, resolved) = whenever {
            composing {
                listOf<Any>(
                    AssistChipDefaults.assistChipElevation(),
                    AssistChipDefaults.elevatedAssistChipElevation(),
                    SuggestionChipDefaults.suggestionChipElevation(),
                    SuggestionChipDefaults.elevatedSuggestionChipElevation(),
                    FilterChipDefaults.filterChipElevation(),
                    FilterChipDefaults.elevatedFilterChipElevation(),
                    InputChipDefaults.inputChipElevation()
                ) to listOf<Any>(
                    ChipElevationSchema().resolveAssist(),
                    ChipElevationSchema().resolveElevatedAssist(),
                    ChipElevationSchema().resolveSuggestion(),
                    ChipElevationSchema().resolveElevatedSuggestion(),
                    SelectableChipElevationSchema().resolveFilter(),
                    SelectableChipElevationSchema().resolveElevatedFilter(),
                    SelectableChipElevationSchema().resolveInput()
                )
            }
        }

        then { assertEquals(expected, resolved) }
    }

    @Test
    fun cardRecipesEqualTheComposeDefaults() = composeTestCase {
        val (expected, resolved) = whenever {
            composing {
                listOf(
                    CardDefaults.cardElevation(),
                    CardDefaults.elevatedCardElevation(),
                    CardDefaults.outlinedCardElevation()
                ) to listOf(
                    CardElevationSchema().resolveFilled(),
                    CardElevationSchema().resolveElevated(),
                    CardElevationSchema().resolveOutlined()
                )
            }
        }

        then { assertEquals(expected, resolved) }
    }

    @Test
    fun floatingActionButtonRecipeEqualsTheComposeDefault() = composeTestCase {
        val (expected, resolved) = whenever { composing { FloatingActionButtonDefaults.elevation() to FloatingActionButtonElevationSchema().resolve() } }

        then { assertEquals(expected, resolved) }
    }

    @Test
    fun theDriftGuardFailsWhenARecipeDiffersFromTheComposeDefault() = composeTestCase {
        val (default, overridden) = whenever {
            composing { ButtonDefaults.buttonElevation() to ButtonElevationSchema(pressedElevation = ElevationSchema.Dp(9)).resolveFilled() }
        }

        then { assertNotEquals(default, overridden) }
    }

    @Test
    fun overridingOneStateChangesOnlyThatState() = composeTestCase {
        val (expected, resolved) = whenever {
            composing {
                listOf(
                    ButtonDefaults.buttonElevation(pressedElevation = 9.dp),
                    CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) to listOf(
                    ButtonElevationSchema(pressedElevation = ElevationSchema.Dp(9)).resolveFilled(),
                    CardElevationSchema(defaultElevation = ElevationSchema.Dp(4)).resolveFilled()
                )
            }
        }

        then { assertEquals(expected, resolved) }
    }

    @Test
    fun restingElevationDrivesTheDerivedStatesOfFlatChips() = composeTestCase {
        val resting = given { ElevationSchema.Level(ElevationSchema.Level.Value.LEVEL_2) }

        val (expected, resolved) = whenever {
            composing {
                listOf(
                    AssistChipDefaults.assistChipElevation(elevation = 3.dp),
                    InputChipDefaults.inputChipElevation(elevation = 3.dp),
                    CardDefaults.outlinedCardElevation(defaultElevation = 3.dp)
                ) to listOf(
                    ChipElevationSchema(elevation = resting).resolveAssist(),
                    SelectableChipElevationSchema(elevation = resting).resolveInput(),
                    CardElevationSchema(defaultElevation = resting).resolveOutlined()
                )
            }
        }

        then { assertEquals<List<Any>>(expected, resolved) }
    }

    @Test
    fun levelsAndNegativeDpResolveToTheSpecAmounts() = testCase {
        val (levels, amounts) = whenever {
            ElevationSchema.Level.Value.entries.map { ElevationSchema.Level(it).toDp() } to listOf(-4, 5).map { ElevationSchema.Dp(it).toDp() }
        }

        then {
            assertEquals(listOf(0.dp, 1.dp, 3.dp, 6.dp, 8.dp, 12.dp), levels)
            assertEquals(listOf(0.dp, 5.dp), amounts)
        }
    }
}
