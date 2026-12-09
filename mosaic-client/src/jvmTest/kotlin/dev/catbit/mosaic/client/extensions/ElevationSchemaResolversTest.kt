package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.core.data.schemas.tile.style.ButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatingActionButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SelectableChipElevationSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@OptIn(ExperimentalTestApi::class)
class ElevationSchemaResolversTest {

    private fun <T> inComposition(block: @androidx.compose.runtime.Composable () -> T): T {
        var result: T? = null
        runComposeUiTest { setContent { result = block() } }
        @Suppress("UNCHECKED_CAST")
        return result as T
    }

    @Test
    fun buttonRecipesEqualTheComposeDefaults() {
        inComposition {
            assertEquals(ButtonDefaults.buttonElevation(), ButtonElevationSchema().resolveFilled())
            assertEquals(ButtonDefaults.elevatedButtonElevation(), ButtonElevationSchema().resolveElevated())
            assertEquals(ButtonDefaults.filledTonalButtonElevation(), ButtonElevationSchema().resolveFilledTonal())
        }
    }

    @Test
    fun chipRecipesEqualTheComposeDefaults() {
        inComposition {
            assertEquals(AssistChipDefaults.assistChipElevation(), ChipElevationSchema().resolveAssist())
            assertEquals(AssistChipDefaults.elevatedAssistChipElevation(), ChipElevationSchema().resolveElevatedAssist())
            assertEquals(SuggestionChipDefaults.suggestionChipElevation(), ChipElevationSchema().resolveSuggestion())
            assertEquals(
                SuggestionChipDefaults.elevatedSuggestionChipElevation(),
                ChipElevationSchema().resolveElevatedSuggestion()
            )
            assertEquals(FilterChipDefaults.filterChipElevation(), SelectableChipElevationSchema().resolveFilter())
            assertEquals(FilterChipDefaults.elevatedFilterChipElevation(), SelectableChipElevationSchema().resolveElevatedFilter())
            assertEquals(InputChipDefaults.inputChipElevation(), SelectableChipElevationSchema().resolveInput())
        }
    }

    @Test
    fun cardRecipesEqualTheComposeDefaults() {
        inComposition {
            assertEquals(CardDefaults.cardElevation(), CardElevationSchema().resolveFilled())
            assertEquals(CardDefaults.elevatedCardElevation(), CardElevationSchema().resolveElevated())
            assertEquals(CardDefaults.outlinedCardElevation(), CardElevationSchema().resolveOutlined())
        }
    }

    @Test
    fun floatingActionButtonRecipeEqualsTheComposeDefault() {
        inComposition {
            assertEquals(FloatingActionButtonDefaults.elevation(), FloatingActionButtonElevationSchema().resolve())
        }
    }

    @Test
    fun theDriftGuardFailsWhenARecipeDiffersFromTheComposeDefault() {
        assertFailsWith<AssertionError> {
            inComposition {
                assertEquals(ButtonDefaults.buttonElevation(), ButtonElevationSchema(pressedElevation = ElevationSchema.Dp(9)).resolveFilled())
            }
        }
    }

    @Test
    fun overridingOneStateChangesOnlyThatState() {
        inComposition {
            val pressed = ElevationSchema.Dp(9)

            assertEquals(
                ButtonDefaults.buttonElevation(pressedElevation = 9.dp),
                ButtonElevationSchema(pressedElevation = pressed).resolveFilled()
            )
            assertEquals(
                CardDefaults.cardElevation(defaultElevation = 4.dp),
                CardElevationSchema(defaultElevation = ElevationSchema.Dp(4)).resolveFilled()
            )
        }
    }

    @Test
    fun restingElevationDrivesTheDerivedStatesOfFlatChips() {
        inComposition {
            val resting = ElevationSchema.Level(ElevationSchema.Level.Value.LEVEL_2)

            assertEquals(
                AssistChipDefaults.assistChipElevation(elevation = 3.dp),
                ChipElevationSchema(elevation = resting).resolveAssist()
            )
            assertEquals(
                InputChipDefaults.inputChipElevation(elevation = 3.dp),
                SelectableChipElevationSchema(elevation = resting).resolveInput()
            )
            assertEquals(
                CardDefaults.outlinedCardElevation(defaultElevation = 3.dp),
                CardElevationSchema(defaultElevation = resting).resolveOutlined()
            )
        }
    }

    @Test
    fun levelsAndNegativeDpResolveToTheSpecAmounts() {
        assertEquals(
            listOf(0.dp, 1.dp, 3.dp, 6.dp, 8.dp, 12.dp),
            ElevationSchema.Level.Value.entries.map { ElevationSchema.Level(it).toDp() }
        )
        assertEquals(0.dp, ElevationSchema.Dp(-4).toDp())
        assertEquals(5.dp, ElevationSchema.Dp(5).toDp())
    }
}
