package dev.catbit.mosaic.core.data.schemas

import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.serialization.SerializationException

class OlderClientCompatibilityTest {

    private val json = MosaicSerializer().json

    @Serializable
    private enum class PreviousThemeRole { PRIMARY, ON_SURFACE }

    @Serializable
    private data class PreviousTheme(
        @SerialName("value") val value: PreviousThemeRole
    )

    @Test
    fun aClientFromBeforeAlphaIgnoresItAndKeepsTheRole() = testCase {
        val wire = given { json.encodeToString(ColorSchema.serializer(), ColorSchema.Theme(ColorSchema.Theme.Color.ON_SURFACE, alpha = 0.38f)) }

        val previous = whenever { json.decodeFromString(PreviousTheme.serializer(), wire) }

        then { assertEquals(PreviousThemeRole.ON_SURFACE, previous.value) }
    }

    @Test
    fun aClientFromBeforeTheNewRolesFailsToDecodeThem() = testCase {
        val wire = given { json.encodeToString(ColorSchema.serializer(), ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY_FIXED)) }

        val failure = whenever { failureOf { json.decodeFromString(PreviousTheme.serializer(), wire) } }

        then { assertIs<SerializationException>(failure) }
    }

    @Test
    fun aColorWithoutOptionalFieldsHasOnlyItsTypeAndValueOnTheWire() = testCase {
        val wire = whenever { json.encodeToString(ColorSchema.serializer(), ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY)) }

        then { assertEquals("""{"type":"theme","value":"PRIMARY"}""", wire) }
    }

    @Test
    fun aClientThatDoesNotKnowAShapeTypeFailsToDecodeIt() = testCase {
        val wire = given { json.encodeToString(ShapeSchema.serializer(), ShapeSchema.Theme(ShapeSchema.Theme.Shape.MEDIUM)) }

        val failure = whenever { failureOf { json.decodeFromString(ShapeSchema.serializer(), wire.replace("\"theme\"", "\"unknown_shape\"")) } }

        then { assertIs<SerializationException>(failure) }
    }

    @Test
    fun theExistingTransitionVariantsKeepTheirWireNamesAndFields() = testCase {
        val enter = given { json.encodeToString(EnterTransitionSchema.serializer(), EnterTransitionSchema.FadeIn(initialAlpha = 0.25f)) }

        val exit = whenever { json.encodeToString(ExitTransitionSchema.serializer(), ExitTransitionSchema.SlideOutHorizontally()) }

        then {
            assertTrue(enter.startsWith("""{"type":"fadeIn","animationSpec":"""))
            assertTrue(enter.endsWith(""","initialAlpha":0.25}"""))
            assertTrue(exit.startsWith("""{"type":"slideOutHorizontally","animationSpec":"""))
            assertTrue(exit.contains(""""targetOffset":"""))
        }
    }

    @Test
    fun aClientThatDoesNotKnowTheNewTransitionVariantsFailsToDecodeThem() = testCase {
        val wire = given { json.encodeToString(EnterTransitionSchema.serializer(), EnterTransitionSchema.ScaleIn()) }

        val failure = whenever { failureOf { json.decodeFromString(EnterTransitionSchema.serializer(), wire.replace("\"scaleIn\"", "\"unknown_enter\"")) } }

        then { assertIs<SerializationException>(failure) }
    }
}
