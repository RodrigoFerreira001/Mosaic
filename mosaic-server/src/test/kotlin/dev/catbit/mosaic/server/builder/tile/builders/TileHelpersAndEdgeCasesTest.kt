package dev.catbit.mosaic.server.builder.tile.builders

import dev.catbit.mosaic.core.data.schemas.animation.AnimatedValuesSchema
import dev.catbit.mosaic.core.data.schemas.animation.AnimationKeyframeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.CarouselTileSchema.CarouselTypeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PagerTileSchema.PageSizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DatePickerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DateRangePickerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DropdownListTileSchema
import dev.catbit.mosaic.server.builder.animation.animatedValues
import dev.catbit.mosaic.server.builder.animation.animationKeyframe
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.tile.builders.grouping.multiBrowse
import dev.catbit.mosaic.server.builder.tile.builders.grouping.pageFill
import dev.catbit.mosaic.server.builder.tile.builders.grouping.pageFixed
import dev.catbit.mosaic.server.builder.tile.builders.grouping.uncontained
import dev.catbit.mosaic.server.builder.tile.builders.inputs.datePickerYearRange
import dev.catbit.mosaic.server.builder.tile.builders.inputs.dateRangePickerYearRange
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardImeActionDone
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardTypeEmail
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TabDividerSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TabIndicatorSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.TopAppBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.AdaptiveVisibilityTileSchema.HeightBreakpoint
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.AdaptiveVisibilityTileSchema.HeightVisibility
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.AdaptiveVisibilityTileSchema.WidthBreakpoint
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.AdaptiveVisibilityTileSchema.WidthVisibility
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.GridTileSchema.GridTrackSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.AsyncImageTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TextFieldTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TextFieldTileSchema.KeyboardOptions
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationDrawerItemTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.DockedSearchBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.ExpandedFullScreenSearchBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.SearchBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.TextLinkStylesSchema
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.TopAppBar
import dev.catbit.mosaic.server.builder.tile.builders.grouping.gridColumnFlexible
import dev.catbit.mosaic.server.builder.tile.builders.grouping.gridColumnFraction
import dev.catbit.mosaic.server.builder.tile.builders.grouping.gridRowFlexible
import dev.catbit.mosaic.server.builder.tile.builders.grouping.gridRowFraction
import dev.catbit.mosaic.server.builder.tile.builders.grouping.heightVisibleFromCompact
import dev.catbit.mosaic.server.builder.tile.builders.grouping.heightVisibleFromExpanded
import dev.catbit.mosaic.server.builder.tile.builders.grouping.heightVisibleFromMedium
import dev.catbit.mosaic.server.builder.tile.builders.grouping.heightVisibleUntilCompact
import dev.catbit.mosaic.server.builder.tile.builders.grouping.heightVisibleUntilExpanded
import dev.catbit.mosaic.server.builder.tile.builders.grouping.heightVisibleUntilMedium
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleFromCompact
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleFromExpanded
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleFromExtraLarge
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleFromLarge
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleFromMedium
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleUntilCompact
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleUntilExpanded
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleUntilExtraLarge
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleUntilLarge
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleUntilMedium
import dev.catbit.mosaic.server.builder.tile.builders.image.arrayOfBytesImageModel
import dev.catbit.mosaic.server.builder.tile.builders.image.base64ImageModel
import dev.catbit.mosaic.server.builder.tile.builders.image.urlImageModel
import dev.catbit.mosaic.server.builder.tile.builders.inputs.DropdownList
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardCapitalizationCharacters
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardCapitalizationNone
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardCapitalizationSentences
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardCapitalizationUnspecified
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardCapitalizationWords
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardImeActionUnspecified
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardOptions
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardTypeUnspecified
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardVisualTransformationCustom
import dev.catbit.mosaic.server.builder.tile.builders.inputs.selectOption
import dev.catbit.mosaic.server.builder.tile.builders.list.SegmentedListItem
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationDrawerItem
import dev.catbit.mosaic.server.builder.tile.builders.navigation.tabDivider
import dev.catbit.mosaic.server.builder.tile.builders.navigation.tabIndicator
import dev.catbit.mosaic.server.builder.tile.builders.search.DockedSearchBar
import dev.catbit.mosaic.server.builder.tile.builders.search.ExpandedFullScreenSearchBar
import dev.catbit.mosaic.server.builder.tile.builders.search.SearchBar
import dev.catbit.mosaic.server.builder.tile.builders.text.RichText
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.builders.text.textLinkStyles
import dev.catbit.mosaic.server.builder.style.listItemShapes
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class TileHelpersAndEdgeCasesTest {

    private fun single(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    private val icon = TileSchemaBuilderScope().apply { SimpleText(id = "icon", text = "*") }.build().single()

    @Test
    fun everyBreakpointHelperNamesItsBreakpointAndDirection() = testCase {
        val results = whenever {
            listOf(
                listOf(
                        widthVisibleFromCompact(), widthVisibleFromMedium(), widthVisibleFromExpanded(), widthVisibleFromLarge(),
                        widthVisibleFromExtraLarge(), widthVisibleUntilCompact(), widthVisibleUntilMedium(), widthVisibleUntilExpanded(),
                        widthVisibleUntilLarge(), widthVisibleUntilExtraLarge()
                    ),
                listOf(
                        heightVisibleFromCompact(), heightVisibleFromMedium(), heightVisibleFromExpanded(),
                        heightVisibleUntilCompact(), heightVisibleUntilMedium(), heightVisibleUntilExpanded()
                    )
            )
        }

        then {
            assertEquals(
                listOf(
                    listOf(
                            WidthVisibility.VisibleFrom(WidthBreakpoint.Compact), WidthVisibility.VisibleFrom(WidthBreakpoint.Medium),
                            WidthVisibility.VisibleFrom(WidthBreakpoint.Expanded), WidthVisibility.VisibleFrom(WidthBreakpoint.Large),
                            WidthVisibility.VisibleFrom(WidthBreakpoint.ExtraLarge),
                            WidthVisibility.VisibleUntil(WidthBreakpoint.Compact), WidthVisibility.VisibleUntil(WidthBreakpoint.Medium),
                            WidthVisibility.VisibleUntil(WidthBreakpoint.Expanded), WidthVisibility.VisibleUntil(WidthBreakpoint.Large),
                            WidthVisibility.VisibleUntil(WidthBreakpoint.ExtraLarge)
                        ),
                    listOf(
                            HeightVisibility.VisibleFrom(HeightBreakpoint.Compact), HeightVisibility.VisibleFrom(HeightBreakpoint.Medium),
                            HeightVisibility.VisibleFrom(HeightBreakpoint.Expanded), HeightVisibility.VisibleUntil(HeightBreakpoint.Compact),
                            HeightVisibility.VisibleUntil(HeightBreakpoint.Medium), HeightVisibility.VisibleUntil(HeightBreakpoint.Expanded)
                        )
                ),
                results
            )
        }
    }

    @Test
    fun theGridTrackHelpersCarryTheirValue() = testCase {
        val result = whenever { listOf(gridRowFraction(0.25f), gridRowFlexible(2f), gridColumnFraction(0.75f), gridColumnFlexible(3f)) }

        then {
            assertEquals(listOf(GridTrackSchema.Fraction(0.25f), GridTrackSchema.Flexible(2f), GridTrackSchema.Fraction(0.75f), GridTrackSchema.Flexible(3f)), result)
        }
    }

    @Test
    fun theImageModelHelpersCarryTheirSource() = testCase {
        val bytes = given { byteArrayOf(1, 2, 3) }

        val models = whenever { listOf(urlImageModel("https://example.com/a.png"), base64ImageModel("AQID"), arrayOfBytesImageModel(bytes)) }

        then {
            assertEquals(
                listOf(
                    AsyncImageTileSchema.Model.Url("https://example.com/a.png"),
                    AsyncImageTileSchema.Model.Base64("AQID"),
                    AsyncImageTileSchema.Model.ArrayOfBytes(byteArrayOf(1, 2, 3))
                ),
                models
            )
        }
    }

    @Test
    fun keyboardOptionsLeavesEverythingUnspecifiedByDefault() = testCase {
        val results = whenever {
            listOf(
                keyboardOptions(),
                listOf(
                        keyboardCapitalizationUnspecified(), keyboardCapitalizationNone(), keyboardCapitalizationCharacters(),
                        keyboardCapitalizationWords(), keyboardCapitalizationSentences(), keyboardTypeUnspecified(),
                        keyboardImeActionUnspecified(), keyboardVisualTransformationCustom("###-###")
                    )
            )
        }

        then {
            assertEquals(
                listOf(
                    KeyboardOptions(
                            autoCorrectEnabled = null,
                            showKeyboardOnFocus = null,
                            capitalization = KeyboardOptions.KeyboardCapitalization.Unspecified,
                            keyboardType = KeyboardOptions.KeyboardType.Unspecified,
                            imeAction = KeyboardOptions.ImeAction.Unspecified
                        ),
                    listOf(
                            KeyboardOptions.KeyboardCapitalization.Unspecified, KeyboardOptions.KeyboardCapitalization.None,
                            KeyboardOptions.KeyboardCapitalization.Characters, KeyboardOptions.KeyboardCapitalization.Words,
                            KeyboardOptions.KeyboardCapitalization.Sentences, KeyboardOptions.KeyboardType.Unspecified,
                            KeyboardOptions.ImeAction.Unspecified, TextFieldTileSchema.VisualTransformation.Custom("###-###")
                        )
                ),
                results
            )
        }
    }

    @Test
    fun theTabIndicatorAndDividerLeaveEachPartToTheDefaultTabRow() = testCase {
        val results = whenever {
            listOf(
                tabIndicator(),
                tabDivider(),
                tabIndicator(color = ColorSchema.Hex("#112233"), width = 40, height = 3, shape = ShapeSchema.Circle)
            )
        }

        then {
            assertEquals(
                listOf(
                    TabIndicatorSchema(color = null, width = null, height = null, shape = null),
                    TabDividerSchema(visible = null, color = null, thickness = null),
                    TabIndicatorSchema(color = ColorSchema.Hex("#112233"), width = 40, height = 3, shape = ShapeSchema.Circle)
                ),
                results
            )
        }
    }

    @Test
    fun aUrlLinkAppendsItsTextAndCoversItWithTheLink() = testCase {
        val tile = whenever { single { RichText { urlLink("Mosaic", "https://example.com") } } }

        then {
            val text = assertIs<RichTextTileSchema>(tile)
            assertEquals("Mosaic", text.text)
            assertEquals<List<RichTextTileSchema.TextSpan>?>(listOf(RichTextTileSchema.TextSpan.Url(0, 6, "https://example.com", null)), text.spans)
        }
    }

    @Test
    fun theStylesOfALinkAreAllOptional() = testCase {
        val styles = whenever { textLinkStyles() }

        then { assertEquals(TextLinkStylesSchema(style = null, focusedStyle = null, hoveredStyle = null, pressedStyle = null), styles) }
    }

    @Test
    fun aTopAppBarWithoutATitleIsRefused() = testCase {
        val failure = whenever { failureOf { single { TopAppBar(title = {}) } } }

        then { assertEquals("TopAppBar requires at least one title", assertIs<IllegalArgumentException>(failure).message) }
    }

    @Test
    fun aTopAppBarKeepsTheTileDeclaredAsItsTitle() = testCase {
        val tile = whenever { single { TopAppBar(title = { SimpleText(id = "icon", text = "*") }) } }

        then { assertEquals(icon, assertIs<TopAppBarTileSchema>(tile).title) }
    }

    @Test
    fun aSegmentedListItemWithoutAHeadlineIsRefused() = testCase {
        val failure = whenever { failureOf { single { SegmentedListItem(shapes = listItemShapes(), headline = {}) } } }

        then { assertEquals("SegmentedListItem requires a headline", assertIs<IllegalArgumentException>(failure).message) }
    }

    @Test
    fun aDropdownListWhoseSelectionIsNotAnOptionIsRefused() = testCase {
        val failure = whenever {
            failureOf { single { DropdownList(options = listOf(selectOption(id = "a", label = "A")), selectedOptionId = "b") } }
        }

        then { assertEquals("The list of SelectOption must contain an option with id equals to b", assertIs<IllegalArgumentException>(failure).message) }
    }

    @Test
    fun aSearchBarWithEmptyIconSlotsHasNoIcons() = testCase {
        val tile = whenever { single { SearchBar(leadingIcon = {}, trailingIcon = {}) } }

        then {
            assertIs<SearchBarTileSchema>(tile)
            assertNull(tile.leadingIcon)
            assertNull(tile.trailingIcon)
        }
    }

    @Test
    fun aDockedSearchBarWithEmptyIconSlotsHasNoIcons() = testCase {
        val tile = whenever { single { DockedSearchBar(leadingIcon = {}, trailingIcon = {}) } }

        then {
            assertIs<DockedSearchBarTileSchema>(tile)
            assertNull(tile.leadingIcon)
            assertNull(tile.trailingIcon)
        }
    }

    @Test
    fun aFullScreenSearchBarWithEmptyIconSlotsHasNoIcons() = testCase {
        val tile = whenever { single { ExpandedFullScreenSearchBar(leadingIcon = {}, trailingIcon = {}) } }

        then {
            assertIs<ExpandedFullScreenSearchBarTileSchema>(tile)
            assertNull(tile.leadingIcon)
            assertNull(tile.trailingIcon)
        }
    }

    @Test
    fun aDrawerItemWithAnEmptyBadgeSlotHasNoBadge() = testCase {
        val tile = whenever { single { NavigationDrawerItem(label = "Inbox", selected = false, badge = {}) } }

        then {
            assertIs<NavigationDrawerItemTileSchema>(tile)
            assertNull(tile.badge)
        }
    }

    @Test
    fun keyboardOptionsPutsEachOptionInItsOwnField() = testCase {
        val result = whenever {
            keyboardOptions(
                    autoCorrectEnabled = false,
                    showKeyboardOnFocus = true,
                    capitalization = keyboardCapitalizationWords(),
                    keyboardType = keyboardTypeEmail(),
                    imeAction = keyboardImeActionDone()
                )
        }

        then {
            assertEquals(KeyboardOptions(
                    autoCorrectEnabled = false,
                    showKeyboardOnFocus = true,
                    capitalization = KeyboardOptions.KeyboardCapitalization.Words,
                    keyboardType = KeyboardOptions.KeyboardType.Email,
                    imeAction = KeyboardOptions.ImeAction.Done
                ), result)
        }
    }

    @Test
    fun theAnimationValueHelpersPutEachValueInItsOwnField() = testCase {
        val results = whenever {
            listOf(
                animatedValues(
                        alpha = 0.1f, rotationX = 2f, rotationY = 3f, rotationZ = 4f,
                        scaleX = 5f, scaleY = 6f, translationX = 7f, translationY = 8f
                    ),
                animatedValues(),
                animationKeyframe(0.4f, animatedValues(scaleX = 2f))
            )
        }

        then {
            assertEquals(
                listOf(
                    AnimatedValuesSchema(
                            alpha = 0.1f, rotationX = 2f, rotationY = 3f, rotationZ = 4f,
                            scaleX = 5f, scaleY = 6f, translationX = 7f, translationY = 8f
                        ),
                    AnimatedValuesSchema(alpha = null, rotationX = null, rotationY = null, rotationZ = null, scaleX = null, scaleY = null, translationX = null, translationY = null),
                    AnimationKeyframeSchema(fraction = 0.4f, values = AnimatedValuesSchema(scaleX = 2f))
                ),
                results
            )
        }
    }

    @Test
    fun theLayoutValueHelpersCarryTheirSizes() = testCase {
        val results = whenever {
            listOf(
                multiBrowse(120, minSmallItemWidth = 40, maxSmallItemWidth = 60),
                multiBrowse(120),
                uncontained(90),
                pageFixed(70),
                pageFill()
            )
        }

        then {
            assertEquals(
                listOf(
                    CarouselTypeSchema.MultiBrowse(preferredItemWidth = 120, minSmallItemWidth = 40, maxSmallItemWidth = 60),
                    CarouselTypeSchema.MultiBrowse(preferredItemWidth = 120, minSmallItemWidth = null, maxSmallItemWidth = null),
                    CarouselTypeSchema.Uncontained(itemWidth = 90),
                    PageSizeSchema.Fixed(value = 70),
                    PageSizeSchema.Fill
                ),
                results
            )
        }
    }

    @Test
    fun theInputValueHelpersCarryTheirValues() = testCase {
        val results = whenever {
            listOf(
                datePickerYearRange(1990, 2040),
                dateRangePickerYearRange(1980, 2050),
                selectOption(id = "a", label = "A", leadingIcon = icon("left"), trailingIcon = icon("right")),
                selectOption(id = "b", label = "B")
            )
        }

        then {
            assertEquals(
                listOf(
                    DatePickerTileSchema.YearRange(start = 1990, end = 2040),
                    DateRangePickerTileSchema.YearRange(start = 1980, end = 2050),
                    DropdownListTileSchema.SelectOption(id = "a", label = "A", leadingIcon = icon("left"), trailingIcon = icon("right")),
                    DropdownListTileSchema.SelectOption(id = "b", label = "B", leadingIcon = null, trailingIcon = null)
                ),
                results
            )
        }
    }
}
