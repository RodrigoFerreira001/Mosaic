package dev.catbit.mosaic.server.builder.tile.builders.image

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema.Style
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterQualitySchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PainterSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.AsyncImageTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.ImageTileSchema
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.tintColorFilter
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class ImageTileParametersTest {

    private val events: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "tap", trigger = EventTriggers.onClick(), eventId = "save")
    }

    private val style: StyleSchemaBuilderScope.() -> Unit = { alpha(0.5f) }

    private val terms = persistentListOf("find", "me")

    private fun single(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun asyncImagePutsEveryParameterInItsField() = testCase {
        val modelValue = given { urlImageModel("https://example.com/model.png") }
        val contentDescriptionValue = given { "contentDescription" }
        val contentScaleValue = given { AsyncImageTileSchema.ContentScale.FILL_BOUNDS }
        val alphaValue = given { 642.5f }
        val clipToBoundsValue = given { false }
        val alignmentValue = given { AlignmentSchema.TwoDimensional.BottomEnd }
        val colorFilterValue = given { tintColorFilter(ColorSchema.Hex("#000285")) }
        val filterQualityValue = given { FilterQualitySchema.HIGH }
        val placeholderValue = given { PainterSchema.Resource(resourceName = "placeholder") }
        val errorValue = given { PainterSchema.Resource(resourceName = "error") }

        val fallbackValue = given { PainterSchema.Resource(resourceName = "fallback") }

        val built = whenever {
            single {
                AsyncImage(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    model = modelValue,
                    contentDescription = contentDescriptionValue,
                    contentScale = contentScaleValue,
                    alpha = alphaValue,
                    clipToBounds = clipToBoundsValue,
                    alignment = alignmentValue,
                    colorFilter = colorFilterValue,
                    filterQuality = filterQualityValue,
                    placeholder = placeholderValue,
                    error = errorValue,
                    fallback = fallbackValue
                )
            }
        }

        then {
            assertEquals(
                AsyncImageTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    model = modelValue,
                    contentDescription = contentDescriptionValue,
                    contentScale = contentScaleValue,
                    alpha = alphaValue,
                    clipToBounds = clipToBoundsValue,
                    alignment = alignmentValue,
                    colorFilter = colorFilterValue,
                    filterQuality = filterQualityValue,
                    placeholder = placeholderValue,
                    error = errorValue,
                    fallback = fallbackValue
                ),
                built
            )
        }
    }

    @Test
    fun asyncImageWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val modelValue = given { urlImageModel("https://example.com/model.png") }

        val built = whenever { single { AsyncImage(id = "t", model = modelValue) } }

        then {
            assertEquals(
                AsyncImageTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    model = modelValue,
                    contentDescription = null,
                    contentScale = fitContentScale(),
                    alpha = 1.0f,
                    clipToBounds = true,
                    alignment = alignToCenter(),
                    colorFilter = null,
                    filterQuality = null,
                    placeholder = null,
                    error = null,
                    fallback = null
                ),
                built
            )
        }
    }

    @Test
    fun iconPutsEveryParameterInItsField() = testCase {
        val iconValue = given { IconSchema(name = "icon", color = null, size = 655, style = IconSchema.Style.SHARP) }
        val contentDescriptionValue = given { "contentDescription" }
        val badge: TileSchemaBuilderScope.() -> Unit = given { { SimpleText(id = "badge", text = "badge") } }

        val result = whenever {
            single {
                    Icon(
                        id = "t",
                        events = events,
                        style = style,
                        visibility = gone(),
                        searchableTerms = terms,
                        icon = iconValue,
                        contentDescription = contentDescriptionValue,
                        badge = badge
                    )
                }
        }

        then {
            assertEquals(IconTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    icon = iconValue,
                    contentDescription = contentDescriptionValue,
                    badge = TileSchemaBuilderScope().apply(badge).build().single()
                ), result)
        }
    }

    @Test
    fun iconWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val iconValue = given { IconSchema(name = "icon", color = null, size = 655, style = IconSchema.Style.SHARP) }

        val result = whenever { single { Icon(id = "t", icon = iconValue) } }

        then {
            assertEquals(IconTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().apply { size(width = wrapHorizontally(), height = wrapVertically()) }.buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    icon = iconValue,
                    contentDescription = null,
                    badge = null
                ), result)
        }
    }

    @Test
    fun imagePutsEveryParameterInItsField() = testCase {
        val resourceNameValue = given { "resourceName" }
        val contentDescriptionValue = given { "contentDescription" }
        val contentScaleValue = given { ImageTileSchema.ContentScale.FILL_BOUNDS }
        val alphaValue = given { 666.5f }
        val alignmentValue = given { AlignmentSchema.TwoDimensional.BottomEnd }

        val colorFilterValue = given { tintColorFilter(ColorSchema.Hex("#00029C")) }

        val built = whenever {
            single {
                Image(
                    id = "t",
                    events = events,
                    style = style,
                    visibility = gone(),
                    searchableTerms = terms,
                    resourceName = resourceNameValue,
                    contentDescription = contentDescriptionValue,
                    contentScale = contentScaleValue,
                    alpha = alphaValue,
                    alignment = alignmentValue,
                    colorFilter = colorFilterValue
                )
            }
        }

        then {
            assertEquals(
                ImageTileSchema(
                    id = "t",
                    events = EventSchemaBuilderScope().apply(events).build(),
                    style = StyleSchemaBuilderScope().apply(style).buildStyle(),
                    searchableTerms = terms,
                    visibility = TileSchema.Visibility.GONE,
                    resourceName = resourceNameValue,
                    contentDescription = contentDescriptionValue,
                    contentScale = contentScaleValue,
                    alpha = alphaValue,
                    alignment = alignmentValue,
                    colorFilter = colorFilterValue
                ),
                built
            )
        }
    }

    @Test
    fun imageWithOnlyTheRequiredParametersTakesItsDefaults() = testCase {
        val resourceNameValue = given { "resourceName" }

        val result = whenever { single { Image(id = "t", resourceName = resourceNameValue) } }

        then {
            assertEquals(ImageTileSchema(
                    id = "t",
                    events = persistentListOf(),
                    style = StyleSchemaBuilderScope().buildStyle(),
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    resourceName = resourceNameValue,
                    contentDescription = null,
                    contentScale = imageFitContentScale(),
                    alpha = 1.0f,
                    alignment = alignToCenter(),
                    colorFilter = null
                ), result)
        }
    }
}
