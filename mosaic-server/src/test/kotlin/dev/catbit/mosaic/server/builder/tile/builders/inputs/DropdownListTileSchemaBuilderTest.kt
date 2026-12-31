package dev.catbit.mosaic.server.builder.tile.builders.inputs

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MenuItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DropdownListTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOutline
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceVariant
import dev.catbit.mosaic.server.builder.style.borderStroke
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.menuItemColors
import dev.catbit.mosaic.server.builder.style.textFieldColors
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeLarge
import dev.catbit.mosaic.server.builder.style.themeShapeMedium
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class DropdownListTileSchemaBuilderTest {

    private val serializer = MosaicSerializer()

    private val options = listOf(selectOption("a", "A"), selectOption("b", "B"))

    private fun build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as DropdownListTileSchema

    @Test
    fun aDropdownWithoutAppearanceHasNoOptionalFields() = testCase {
        val tile = whenever { build { DropdownList(options = options, selectedOptionId = "a") } }

        then {
            assertNull(tile.label)
            assertNull(tile.placeholder)
            assertNull(tile.shape)
            assertNull(tile.colors)
            assertNull(tile.menuShape)
            assertNull(tile.menuContainerColor)
            assertNull(tile.menuTonalElevation)
            assertNull(tile.menuShadowElevation)
            assertNull(tile.menuBorder)
            assertNull(tile.menuMatchAnchorWidth)
            assertNull(tile.itemColors)
            assertNull(tile.itemContentPadding)
            val json = serializer.json.encodeToString(DropdownListTileSchema.serializer(), tile)
            listOf("placeholder", "shape", "colors", "menuShape", "itemColors", "leadingIcon").forEach { assertFalse(json.contains("\"$it\""), json) }
        }
    }

    @Test
    fun everyNewParameterReachesTheSchema() = testCase {
        val padding = given { PaddingSchema(top = 4, end = 16, bottom = 4, start = 16) }

        val tile = whenever {
            build {
                DropdownList(
                    options = options,
                    selectedOptionId = "a",
                    label = "Plan",
                    placeholder = "Pick one",
                    shape = themeShape(themeShapeMedium()),
                    colors = textFieldColors(unfocusedContainerColor = color(themeColorPrimary())),
                    menuShape = themeShape(themeShapeLarge()),
                    menuContainerColor = color(themeColorSurfaceVariant()),
                    menuTonalElevation = elevation(3),
                    menuShadowElevation = elevation(6),
                    menuBorder = borderStroke(color(themeColorOutline()), 1),
                    menuMatchAnchorWidth = false,
                    itemColors = menuItemColors(textColor = color(themeColorPrimary())),
                    itemContentPadding = padding
                )
            }
        }

        then {
            assertEquals("Plan", tile.label)
            assertEquals("Pick one", tile.placeholder)
            assertEquals(themeShape(themeShapeMedium()), tile.shape)
            assertEquals(TextFieldColorsSchema(unfocusedContainerColor = color(themeColorPrimary())), tile.colors)
            assertEquals(themeShape(themeShapeLarge()), tile.menuShape)
            assertEquals(color(themeColorSurfaceVariant()), tile.menuContainerColor)
            assertEquals(elevation(3), tile.menuTonalElevation)
            assertEquals(elevation(6), tile.menuShadowElevation)
            assertEquals(borderStroke(color(themeColorOutline()), 1), tile.menuBorder)
            assertEquals(false, tile.menuMatchAnchorWidth)
            assertEquals(MenuItemColorsSchema(textColor = color(themeColorPrimary())), tile.itemColors)
            assertEquals(padding, tile.itemContentPadding)
        }
    }

    @Test
    fun anOptionCarriesItsIcons() = testCase {
        val plain = given { selectOption("a", "A") }

        val withIcons = whenever { selectOption("b", "B", leadingIcon = IconSchema(name = "star"), trailingIcon = IconSchema(name = "check")) }

        then {
            assertNull(plain.leadingIcon)
            assertNull(plain.trailingIcon)
            assertEquals(IconSchema(name = "star"), withIcons.leadingIcon)
            assertEquals(IconSchema(name = "check"), withIcons.trailingIcon)
        }
    }
}
