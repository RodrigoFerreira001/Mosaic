package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.MenuItemPart
import dev.catbit.mosaic.client.test.support.RedColor
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.assertReddish
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.eachColorPaintsOnlyItsPart
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.menuItemColors
import dev.catbit.mosaic.client.test.support.menuItemIcon
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.tapOutsidePopup
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.valuesReadBy
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.client.ui.modifiers.itemTestTag
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MenuItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DropdownListTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DropdownListTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")

    private val options = listOf("a" to "Apple", "b" to "Banana", "c" to "Cherry").map { (id, label) -> DropdownListTileSchema.SelectOption(id, label) }

    private val listeners = listOf(listener("open", EventTriggers.onDropdownListOpen()), listener("close", EventTriggers.onDropdownListClose())) +
        options.map { listener("pick ${it.id}", EventTriggers.onDropdownListItemSelected(it.id)) }

    private fun dropdown(
        expanded: Boolean = false,
        selected: String = "a",
        kind: DropdownListTileSchema.Kind = DropdownListTileSchema.Kind.OUTLINED,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = DropdownListTileSchema(
        id = TILE,
        events = listeners.toPersistentList(),
        style = StyleSchema(SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(280), SizeSchema.Behavior.Vertical.Wrap)),
        searchableTerms = null,
        visibility = visibility,
        expanded = expanded,
        options = options.toPersistentList(),
        selectedOptionId = selected,
        enabled = true,
        kind = kind,
        supportingText = null,
        state = DropdownListTileSchema.State.NORMAL
    )

    private fun TileScreen.item(id: String) = node(itemTestTag(TILE, id))

    private fun TileScreen.isOpen() = onAllNodes(hasTestTag(itemTestTag(TILE, "b")), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun TileScreen.tapField() {
        node().performTouchInput { click() }
        waitForIdle()
    }

    private fun TileScreen.menu(): PixelMap = onNode(isPopup()).captureToImage().toPixelMap()

    private suspend fun TileScreen.menuOf(tile: DropdownListTileSchema): PixelMap {
        show(tile)
        return menu()
    }

    private suspend fun TileScreen.itemOf(tile: DropdownListTileSchema, id: String = "b"): PixelMap {
        show(tile)
        return pixels(itemTestTag(TILE, id))
    }

    @Test
    fun theFieldShowsTheLabelOfTheSelectedOption() = tileScreenTest {
        forEachCase(DropdownListTileSchema.Kind.entries) { kind ->
            given {
                show(dropdown(selected = "b", kind = kind))
                assertEquals("Banana", fieldValue(), "$kind")
            }

            whenever { show(dropdown(selected = "nope", kind = kind)) }

            then { assertEquals("", fieldValue(), "$kind") }
        }
    }

    @Test
    fun openingAndPickingKeepsTheChoiceAndTellsEachStep() = tileScreenTest {
        forEachCase(DropdownListTileSchema.Kind.entries) { kind ->
            given {
                show(dropdown(kind = kind))
                assertFalse(isOpen())
            }

            case("a tap on the field") {
                whenever { tapField() }

                then {
                    assertTrue(isOpen())
                    options.forEach { item(it.id).assertExists() }
                }
            }

            case("a pick") {
                val read = given { valuesReadBy("pick b") }

                val readAtTheEnd = given { valuesReadBy("close") }

                whenever {
                    item("b").performTouchInput { click() }
                    waitForIdle()
                }

                then {
                    assertFalse(isOpen())
                    assertEquals("Banana", fieldValue())
                    assertEquals<List<Pair<String, Any?>>>(listOf("open" to null, "pick b" to null, "close" to null), harness.received)
                    assertEquals<List<Any?>>(listOf("b"), read, "its events already read the new choice")
                    assertEquals<List<Any?>>(listOf("b"), readAtTheEnd)
                }
            }
        }
    }

    @Test
    fun aTapOutsideClosesItAndKeepsTheChoice() = tileScreenTest {
        given {
            show(dropdown())
            tapField()
            tapOutsidePopup(Offset(300f, 500f))
            waitForIdle()
            assertFalse(isOpen())
            assertEquals(listOf("open", "close"), harness.ran)
            assertEquals("Apple", fieldValue())
        }

        whenever { tapField() }

        then { assertTrue(isOpen(), "it opens again") }
    }

    @Test
    fun aTapOnTheFieldWhileItIsOpenClosesItOnce() = tileScreenTest {
        given { show(dropdown()) }

        whenever {
            tapField()
            tapField()
        }

        then {
            assertFalse(isOpen())
            assertEquals(listOf("open", "close"), harness.ran)
        }
    }

    @Test
    fun aDisabledOneDoesNotOpen() = tileScreenTest {
        given {
            show(dropdown().copy(enabled = false))
            node().assertIsNotEnabled()
        }

        whenever { tapField() }

        then {
            assertFalse(isOpen())
            assertEquals(emptyList(), harness.ran)
        }
    }

    @Test
    fun theServerCanOpenItAndChooseWithoutFiringAnything() = tileScreenTest {
        given {
            show(dropdown())
            update("expanded" to true)
            assertTrue(isOpen())
        }

        whenever { update("expanded" to false, "selectedOptionId" to "c") }

        then {
            assertFalse(isOpen())
            assertEquals("Cherry", fieldValue())
            assertEquals(emptyList(), harness.ran - "update")
        }
    }

    @Test
    fun theFieldTextsShowOnlyWhenSetAndOnlyTheErrorStateIsAnError() = tileScreenTest {
        forEachCase(DropdownListTileSchema.Kind.entries) { kind ->
            case("no text") {
                whenever { show(dropdown(kind = kind, selected = "")) }

                then {
                    listOf("Fruit", "Pick one", "Help").forEach { assertFalse(shows(it), it) }
                    assertFalse(isInError())
                }
            }

            case("a label and a supporting text in error") {
                whenever { show(dropdown(kind = kind).copy(label = "Fruit", supportingText = "Help", state = DropdownListTileSchema.State.ERROR)) }

                then {
                    assertTrue(shows("Fruit") && shows("Help"))
                    assertTrue(isInError())
                }
            }

            case("a placeholder") {
                whenever { show(dropdown(kind = kind, selected = "").copy(placeholder = "Pick one")) }

                then { assertTrue(shows("Pick one")) }
            }
        }
    }

    @Test
    fun theShapeAndTheColorsOfTheFieldAreItsOwn() = tileScreenTest {
        forEachCase(DropdownListTileSchema.Kind.entries) { kind ->
            theFieldTakesItsShapeAndColors(listOf(FieldState.UNFOCUSED, FieldState.DISABLED, FieldState.ERROR)) { state, shape, colors ->
                dropdown(kind = kind).copy(
                    enabled = state.enabled, state = if (state.error) DropdownListTileSchema.State.ERROR else DropdownListTileSchema.State.NORMAL,
                    shape = shape, colors = colors
                )
            }
        }
    }

    @Test
    fun theMenuHasItsOwnColorShapeAndBorder() = tileScreenTest {
        val plain = given { dropdown(expanded = true) }

        case("the default color") {
            val item = whenever { itemOf(plain) }

            then { assertEquals(themeColor { surfaceContainer }, item.at(item.width - 4, item.height / 2)) }
        }

        forEachCase(mapOf(ShapeSchema.Rectangle to true, ShapeSchema.Theme(ShapeSchema.Theme.Shape.EXTRA_LARGE) to false)) { (shape, reachesTheCorner) ->
            val menu = whenever { menuOf(plain.copy(menuContainerColor = red, menuShape = shape)) }

            then {
                val (left, top) = assertNotNull(menu.boundsOf(redColor))
                assertEquals(reachesTheCorner, menu.at(left, top) == redColor)
            }
        }

        case("a border") {
            val (without, bordered) = whenever {
                listOf(null, BorderStrokeSchema(ColorSchema.Hex("#0000FF"), 3)).map { menuOf(plain.copy(menuBorder = it)) }
            }

            then {
                assertNull(without.boundsOf(blueColor))
                assertNotNull(bordered.boundsOf(blueColor))
            }
        }
    }

    @Test
    fun theTonalElevationTintsASurfaceColoredMenu() = tileScreenTest {
        val surface = given { dropdown(expanded = true).copy(menuContainerColor = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE)) }

        val (flat, raised) = whenever {
            listOf(0, 12).map { dp -> itemOf(surface.copy(menuTonalElevation = ElevationSchema.Dp(dp))).let { it.at(it.width - 4, it.height / 2) } }
        }

        then {
            assertEquals(themeColor { this.surface }, flat)
            assertNotEquals(flat, raised)
        }
    }

    @Test
    fun theMenuIsAsWideAsTheFieldUnlessToldNotTo() = tileScreenTest {
        suspend fun TileScreen.width(match: Boolean?): Int {
            show(dropdown(expanded = true).copy(menuMatchAnchorWidth = match))
            return item("b").fetchSemanticsNode().size.width
        }

        val results = whenever { listOf(width(null), width(true), width(false) < 200) }

        then { assertEquals(listOf(280, 280, true), results) }
    }

    @Test
    fun theOptionIconsAreAroundItsLabel() = tileScreenTest {
        suspend fun TileScreen.starOf(leading: IconSchema?, trailing: IconSchema?): List<Int>? =
            itemOf(dropdown(expanded = true).copy(options = persistentListOf(DropdownListTileSchema.SelectOption("b", "Banana", leading, trailing)))).boundsOf(redColor)

        val results = whenever {
            listOf(
                starOf(null, null),
                assertNotNull(starOf(IconSchema("star", red), null))[2] < 48,
                assertNotNull(starOf(null, IconSchema("star", red)))[0] > 280 - 48
            )
        }

        then { assertEquals(listOf(null, true, true), results) }
    }

    @Test
    fun eachItemColorPaintsOnlyItsPartAndTheDisabledOnesPaintNone() = tileScreenTest {
        val open = given {
            dropdown(expanded = true).copy(
                options = persistentListOf(DropdownListTileSchema.SelectOption("b", "HHH", menuItemIcon, menuItemIcon))
            )
        }

        val reds = given {
            listOf(
                RedColor("textColor", MenuItemColorsSchema(textColor = red), setOf(MenuItemPart.LABEL), setOf(Unit)),
                RedColor("leadingIconColor", MenuItemColorsSchema(leadingIconColor = red), setOf(MenuItemPart.LEADING), setOf(Unit)),
                RedColor("trailingIconColor", MenuItemColorsSchema(trailingIconColor = red), setOf(MenuItemPart.TRAILING), setOf(Unit)),
                RedColor("the disabled colors", MenuItemColorsSchema(disabledTextColor = red, disabledLeadingIconColor = red, disabledTrailingIconColor = red), emptySet(), emptySet())
            )
        }

        eachColorPaintsOnlyItsPart(listOf(Unit), reds, { menuItemColors(itemTestTag(TILE, "b"), "HHH") }, assertPainted = ::assertReddish) { _, colors ->
            open.copy(itemColors = colors)
        }
    }

    @Test
    fun theItemPaddingIsTheSpaceAroundItsContent() = tileScreenTest {
        fun TileScreen.start() = onNodeWithText("Banana", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left - item("b").fetchSemanticsNode().boundsInRoot.left

        val default = given { itemOf(dropdown(expanded = true)).height }

        given { assertEquals(12f, start()) }

        val padded = whenever {
            itemOf(dropdown(expanded = true).copy(itemContentPadding = PaddingSchema(top = 24, end = 12, bottom = 24, start = 40))).height
        }

        then {
            assertEquals(40f, start())
            assertTrue(padded > default, "$default $padded")
        }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsAClosedListWithTheDefaultLooks() = tileScreenTest {
        val expected = given { looks(dropdown().copy(style = wrapStyle, label = null, placeholder = null, shape = null, colors = null)) }

        val decoded = whenever {
            looks(
                plainPayload(
                    "DropdownList",
                    """"expanded":false,"options":[{"id":"a","label":"Apple"}],"selectedOptionId":"a","enabled":true,"kind":"OUTLINED","supportingText":null,"state":"NORMAL""""
                )
            )
        }

        then {
            assertFalse(isOpen())
            assertTrue(expected.sameAs(decoded))
        }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { dropdown(visibility = it) }
    }
}
