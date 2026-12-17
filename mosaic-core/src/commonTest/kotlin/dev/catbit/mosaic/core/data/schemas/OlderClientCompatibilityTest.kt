package dev.catbit.mosaic.core.data.schemas

import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OlderClientCompatibilityTest {

    private val json = MosaicSerializer().json

    @Serializable
    private enum class PreviousThemeRole { PRIMARY, ON_SURFACE }

    @Serializable
    private data class PreviousTheme(
        @SerialName("value") val value: PreviousThemeRole
    )

    @Test
    fun aClientFromBeforeAlphaIgnoresItAndKeepsTheRole() {
        val wire = json.encodeToString(ColorSchema.serializer(), ColorSchema.Theme(ColorSchema.Theme.Color.ON_SURFACE, alpha = 0.38f))

        val previous = json.decodeFromString(PreviousTheme.serializer(), wire)

        assertEquals(PreviousThemeRole.ON_SURFACE, previous.value)
    }

    @Test
    fun aClientFromBeforeTheNewRolesFailsToDecodeThem() {
        val wire = json.encodeToString(ColorSchema.serializer(), ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY_FIXED))

        val failed = runCatching { json.decodeFromString(PreviousTheme.serializer(), wire) }.isFailure

        assertTrue(failed)
    }

    @Test
    fun aClientNeverSeesTheNewFieldsOfAnUntouchedColor() {
        val wire = json.encodeToString(ColorSchema.serializer(), ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY))

        assertEquals("""{"type":"theme","value":"PRIMARY"}""", wire)
    }

    @Test
    fun aClientThatDoesNotKnowAShapeTypeFailsToDecodeIt() {
        val wire = json.encodeToString(ShapeSchema.serializer(), ShapeSchema.Theme(ShapeSchema.Theme.Shape.MEDIUM))

        val failed = runCatching { json.decodeFromString(ShapeSchema.serializer(), wire.replace("\"theme\"", "\"unknown_shape\"")) }.isFailure

        assertTrue(failed)
    }

    @Test
    fun theExistingTransitionVariantsKeepTheirWireNamesAndFields() {
        val enter = json.encodeToString(EnterTransitionSchema.serializer(), EnterTransitionSchema.FadeIn(initialAlpha = 0.25f))
        val exit = json.encodeToString(ExitTransitionSchema.serializer(), ExitTransitionSchema.SlideOutHorizontally())

        assertTrue(enter.startsWith("""{"type":"fadeIn","animationSpec":"""))
        assertTrue(enter.endsWith(""","initialAlpha":0.25}"""))
        assertTrue(exit.startsWith("""{"type":"slideOutHorizontally","animationSpec":"""))
        assertTrue(exit.contains(""""targetOffset":"""))
    }

    @Test
    fun aClientThatDoesNotKnowTheNewTransitionVariantsFailsToDecodeThem() {
        val wire = json.encodeToString(EnterTransitionSchema.serializer(), EnterTransitionSchema.ScaleIn())

        val failed = runCatching {
            json.decodeFromString(EnterTransitionSchema.serializer(), wire.replace("\"scaleIn\"", "\"unknown_enter\""))
        }.isFailure

        assertTrue(failed)
    }
}
