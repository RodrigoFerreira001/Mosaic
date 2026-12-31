package dev.catbit.mosaic.sample.server.dsl.tiles.showroom

fun tileCatalogData(name: String): ShowroomCatalogData? = when (name) {
    "SimpleText" -> tileSimpleText()
    "RichText" -> tileRichText()
    "Button" -> tileButton()
    "FloatingActionButton" -> tileFloatingActionButton()
    "IconButton" -> tileIconButton()
    "ExtendedFloatingActionButton" -> tileExtendedFloatingActionButton()
    "IconToggleButton" -> tileIconToggleButton()
    "ToggleButton" -> tileToggleButton()
    "ButtonGroup" -> tileButtonGroup()
    "SingleChoiceSegmentedButtonRow" -> tileSingleChoiceSegmentedButtonRow()
    "MultiChoiceSegmentedButtonRow" -> tileMultiChoiceSegmentedButtonRow()
    "SplitButton" -> tileSplitButton()
    "FloatingActionButtonMenu" -> tileFloatingActionButtonMenu()
    "AssistChip" -> tileAssistChip()
    "FilterChip" -> tileFilterChip()
    "InputChip" -> tileInputChip()
    "SuggestionChip" -> tileSuggestionChip()
    "Checkbox" -> tileCheckbox()
    "Switch" -> tileSwitch()
    "Slider" -> tileSlider()
    "RangeSlider" -> tileRangeSlider()
    "TriStateCheckbox" -> tileTriStateCheckbox()
    "RadioButton" -> tileRadioButton()
    "DropdownList" -> tileDropdownList()
    "DatePicker" -> tileDatePicker()
    "TimePicker" -> tileTimePicker()
    "TextField" -> tileTextField()
    "DateRangePicker" -> tileDateRangePicker()
    "TimeInput" -> tileTimeInput()
    "Icon" -> tileIcon()
    "Image" -> tileImage()
    "AsyncImage" -> tileAsyncImage()
    "AdaptiveVisibility" -> tileAdaptiveVisibility()
    "AnimatedTransform" -> tileAnimatedTransform()
    "AnimatedVisibility" -> tileAnimatedVisibility()
    "AnimatedContent" -> tileAnimatedContent()
    "Box" -> tileBox()
    "Card" -> tileCard()
    "Surface" -> tileSurface()
    "Column" -> tileColumn()
    "LazyColumn" -> tileLazyColumn()
    "LazyRow" -> tileLazyRow()
    "Row" -> tileRow()
    "SelectionContainer" -> tileSelectionContainer()
    "Shimmer" -> tileShimmer()
    "Carousel" -> tileCarousel()
    "FlexBox" -> tileFlexBox()
    "FlowRow" -> tileFlowRow()
    "Grid" -> tileGrid()
    "LazyTiles" -> tileLazyTiles()
    "Pager" -> tilePager()
    "PullToRefresh" -> tilePullToRefresh()
    "VerticalPager" -> tileVerticalPager()
    "LazyVerticalGrid" -> tileLazyVerticalGrid()
    "LazyHorizontalGrid" -> tileLazyHorizontalGrid()
    "LazyVerticalStaggeredGrid" -> tileLazyVerticalStaggeredGrid()
    "LazyHorizontalStaggeredGrid" -> tileLazyHorizontalStaggeredGrid()
    "HorizontalCenteredHeroCarousel" -> tileHorizontalCenteredHeroCarousel()
    "TopAppBar" -> tileTopAppBar()
    "BottomAppBar" -> tileBottomAppBar()
    "FlexibleBottomAppBar" -> tileFlexibleBottomAppBar()
    "NavigationBar" -> tileNavigationBar()
    "NavigationRail" -> tileNavigationRail()
    "Tabs" -> tileTabs()
    "NestedNavigationGraph" -> tileNestedNavigationGraph()
    "NavigationDrawerItem" -> tileNavigationDrawerItem()
    "ModalNavigationDrawer" -> tileModalNavigationDrawer()
    "DismissibleNavigationDrawer" -> tileDismissibleNavigationDrawer()
    "PermanentNavigationDrawer" -> tilePermanentNavigationDrawer()
    "ShortNavigationBar" -> tileShortNavigationBar()
    "WideNavigationRail" -> tileWideNavigationRail()
    "CircularProgressIndicator" -> tileCircularProgressIndicator()
    "LinearProgressIndicator" -> tileLinearProgressIndicator()
    "LoadingIndicator" -> tileLoadingIndicator()
    "ContainedLoadingIndicator" -> tileContainedLoadingIndicator()
    "CircularWavyProgressIndicator" -> tileCircularWavyProgressIndicator()
    "LinearWavyProgressIndicator" -> tileLinearWavyProgressIndicator()
    "HorizontalDivider" -> tileHorizontalDivider()
    "VerticalDivider" -> tileVerticalDivider()
    "ListItem" -> tileListItem()
    "SegmentedListItem" -> tileSegmentedListItem()
    "Badge" -> tileBadge()
    "Menu" -> tileMenu()
    "Popup" -> tilePopup()
    "SearchBar" -> tileSearchBar()
    "DockedSearchBar" -> tileDockedSearchBar()
    "ExpandedFullScreenSearchBar" -> tileExpandedFullScreenSearchBar()
    "SystemBroadcastListener" -> tileSystemBroadcastListener()
    "Tooltip" -> tileTooltip()
    else -> null
}

private fun tileSimpleText() = ShowroomCatalogData(
    category = "Text",
    properties = listOf(
        ShowroomProperty("text", "String", "required", "Text content displayed."),
        ShowroomProperty("color", "ColorSchema?", "null", "Text color override."),
        ShowroomProperty("typography", "TypographySchema?", "null", "Base text style (size/weight/line-height as a set). Falls back to the ambient default."),
        ShowroomProperty("autoSize", "AutoSizeSchema?", "null", "Automatic font-size scaling to fit the available space."),
        ShowroomProperty("fontSize", "Float?", "null", "Font size override, in sp."),
        ShowroomProperty("fontStyle", "FontStyleSchema?", "null", "Font style override (e.g. italic)."),
        ShowroomProperty("fontWeight", "FontWeightSchema?", "null", "Font weight override."),
        ShowroomProperty("fontFamily", "FontFamilySchema?", "null", "Font family override."),
        ShowroomProperty("letterSpacing", "Float?", "null", "Letter spacing override, in sp."),
        ShowroomProperty("textDecoration", "TextDecorationSchema?", "null", "Text decoration override (e.g. underline)."),
        ShowroomProperty("textAlign", "TextAlignSchema?", "null", "Text alignment override."),
        ShowroomProperty("lineHeight", "Float?", "null", "Line height override, in sp."),
        ShowroomProperty("overflow", "TextOverflowSchema?", "null (clip)", "How overflowing text is handled."),
        ShowroomProperty("softWrap", "Boolean?", "null (true)", "Whether the text wraps at soft line breaks."),
        ShowroomProperty("maxLines", "Int?", "null (unbounded)", "Maximum number of lines shown."),
        ShowroomProperty("minLines", "Int?", "null (1)", "Minimum number of lines reserved."),
    ),
    triggers = "none.",
    notes = "style defaults to wrap-content on both axes (not the framework-wide fill/wrap default) so a bare SimpleText(\"Hello\") doesn't stretch to its parent's width. text is the DSL function's first parameter (ahead of id/events/style), so the minimal call is just SimpleText(\"Hello\").",
)

private fun tileRichText() = ShowroomCatalogData(
    category = "Text",
    properties = listOf(
        ShowroomProperty("text", "String", "required", "The characters the spans refer to."),
        ShowroomProperty("spans", "List<TextSpan>?", "null", "Style, paragraph, link and inline icon spans over text, in the order they are listed (an inner span listed after an outer one wins where they overlap)."),
        ShowroomProperty("color, typography, autoSize, fontSize, fontStyle, fontWeight, fontFamily, letterSpacing, textDecoration, textAlign, lineHeight, overflow, softWrap, maxLines, minLines", "as on SimpleText", "null", "The whole-text fields, with the same names, types and meaning as on SimpleText. typography is the base style and each other field replaces one property of it; a span overrides them over its range."),
    ),
    triggers = "OnClick (tapped) and OnLongPress (long pressed), each only when the tile declares an event for it, and OnTextLinkClick(tag) when a clickable link is activated or a tagged inline icon is tapped, so an event is wired to one tag; two links with one tag run the same events. A tile with neither OnClick nor OnLongPress has no click target of its own, but its links are always active.",
    notes = "a span that breaks 0 <= start < end <= text.length, or a second icon that overlaps an earlier one, fails when the server DSL builds the tile and is ignored by a client. The text of an inline icon span is kept in the string (the span replaces it visually), so every other index stays where the server put it. SpanStyle and ParagraphStyle properties not listed above (brush, shadow, fontFeatureSettings, fontSynthesis, textGeometricTransform, localeList, drawStyle, textDirection, lineBreak, hyphens) and onTextLayout are not carried. style defaults to wrap-content on both axes.",
)

private fun tileButton() = ShowroomCatalogData(
    category = "Buttons",
    properties = listOf(
        ShowroomProperty("text", "String", "required", "Label displayed on the button."),
        ShowroomProperty("icon", "IconSchema?", "null", "Optional icon rendered alongside the text."),
        ShowroomProperty("buttonType", "Type (FILLED/ELEVATED/FILLED_TONAL/OUTLINED/TEXT)", "FILLED", "Visual variant — DSL helpers filledButton(), elevatedButton(), filledTonalButton(), outlinedButton(), textButton()."),
        ShowroomProperty("shape", "ShapeSchema?", "null", "Shape of the container — circleShape(), roundedCornerShape(...), cutCornerShape(...), roundedCornerPercentShape(...), themeShape(themeShapeMedium()), .... null keeps the variant default (fully rounded). Breaking in 2.0.0: replaces the SQUARE/ROUNDED enum; squareButton() became themeShape(themeShapeMedium()) and roundedButton() is omitting shape."),
        ShowroomProperty("loading", "Boolean", "false", "Shows a 24dp spinner instead of the content, and forces the button disabled for real (see Notes)."),
        ShowroomProperty("enabled", "Boolean", "true", "Whether the button is interactive. Ignored (treated as disabled) while loading is true."),
        ShowroomProperty("iconPosition", "IconPosition (START/END)", "START", "Where the icon sits relative to the text — iconAtStart()/iconAtEnd(), separated by an 8dp spacer."),
        ShowroomProperty("colors", "ButtonColorsSchema?", "null", "Container, content, disabled container and disabled content colors — buttonColors(...). Each color set replaces the matching color of the variant's own default colors; the rest keep it."),
        ShowroomProperty("elevation", "ButtonElevationSchema?", "null", "Default, pressed, focused, hovered and disabled elevations — buttonElevation(...). A state left out keeps the variant default; outlined and text buttons have no elevation by default, so unset states are 0."),
        ShowroomProperty("border", "BorderStrokeSchema?", "null", "The button's own border — borderStroke(color, thickness), drawn along shape. Replaces the outlined variant's default outline. It is not style { border(...) }, which wraps the whole tile box and has its own radius."),
        ShowroomProperty("contentPadding", "PaddingSchema?", "null", "Space between the container edge and the content, replacing the variant's default (paddingValues(...) helper). It is not style { padding(...) }, which sits outside the container."),
    ),
    triggers = "OnClick — fired when tapped while interactive.",
    notes = "the button is interactive only when enabled is true and loading is false — the two combine into the single enabled the Material composable receives, so a loading button takes Material's real disabled colors and is reported as disabled to accessibility services, not just visually different. A slow action can't be submitted twice by mashing the button.",
)

private fun tileFloatingActionButton() = ShowroomCatalogData(
    category = "Buttons",
    properties = listOf(
        ShowroomProperty("icon", "IconSchema", "required", "Icon rendered inside the FAB; its size field is overridden based on size (24/24/28/36dp) regardless of what's passed in."),
        ShowroomProperty("size", "Size (SMALL/STANDARD/EXPRESSIVE_MEDIUM/LARGE, plus the original DEFAULT/MEDIUM)", "Size.DEFAULT (small)", "FAB size — DSL helpers smallFloatingActionButton(), standardFloatingActionButton(), expressiveMediumFloatingActionButton(), largeFloatingActionButton(). The misspelled defaultFloatingActionButon(), standardFloatingActionButton() and largeFloatingActionButon() still work but are deprecated."),
        ShowroomProperty("shape", "ShapeSchema?", "null", "Shape of the container, any shape schema. null keeps the default of the size (smallShape, shape, mediumShape, largeShape)."),
        ShowroomProperty("containerColor", "ColorSchema?", "null", "Container color, any color(...), passed straight to the composable (Compose has no colors type for the FAB). null keeps the FAB default."),
        ShowroomProperty("contentColor", "ColorSchema?", "null", "Content color. null is the color Compose picks to contrast with the container color in use, so setting only containerColor also changes the content color to stay readable."),
        ShowroomProperty("elevation", "FloatingActionButtonElevationSchema?", "null", "Default, pressed, focused and hovered elevations — floatingActionButtonElevation(...). A state left out keeps the default (6dp, 8dp when hovered)."),
    ),
    triggers = "OnClick — fired when tapped.",
    notes = "no enabled/loading — Material 3 FAB composables intentionally have no enabled parameter, since a disabled-but-visible FAB fights the emphasis it's meant to carry. Hide it via the inherited visibility field (\"GONE\"/\"VISIBLE\" via UpdateTiles) when its action isn't currently available, instead of trying to gray it out. style defaults to wrap-content on both axes.",
)

private fun tileIconButton() = ShowroomCatalogData(
    category = "Buttons",
    properties = listOf(
        ShowroomProperty("icon", "IconSchema", "required", "Icon rendered inside the button, with its color/size/style applied as-is."),
        ShowroomProperty("buttonType", "Type (DEFAULT/FILLED/FILLED_TONAL/OUTLINED)", "defaultIconButton()", "Visual variant — DSL helpers defaultIconButton(), filledIconButton(), filledTonalIconButton(), outlinedIconButton()."),
        ShowroomProperty("loading", "Boolean", "false", "Shows a 24dp spinner instead of the icon, and forces the button disabled for real."),
        ShowroomProperty("enabled", "Boolean", "required (no default)", "Whether the button is interactive. Ignored (treated as disabled) while loading is true."),
        ShowroomProperty("colors", "IconButtonColorsSchema?", "null", "Container, content, disabled container and disabled content colors — iconButtonColors(...). Each color set replaces the matching color of the variant's own default colors; the rest keep it."),
        ShowroomProperty("shape", "ShapeSchema?", "null", "Shape of the container, any shape schema, for all four variants. null keeps the variant default (standardShape, filledShape or outlinedShape)."),
        ShowroomProperty("badge", "tile block?", "null", "A tile (typically a Badge) drawn at the top end of the button's icon, overlapping it without enlarging the button; tapping the button still fires its events. Not drawn while loading. A child tile: findable by id and updatable with UpdateTiles. Only the last tile of the block is used."),
        ShowroomProperty("border", "BorderStrokeSchema?", "null", "The button's own border — borderStroke(color, thickness), drawn along shape. Only the outlined variant takes one in Compose: it replaces that variant's default outline and has no effect on the other three. Not style { border(...) }, which wraps the whole tile box."),
    ),
    triggers = "OnClick — fired when tapped while interactive.",
    notes = "unlike the FAB, IconButton's underlying Material composables do accept enabled natively, so it's forwarded directly rather than simulated. style defaults to wrap-content on both axes. enabled has no default — must always be passed explicitly.",
)

private fun tileExtendedFloatingActionButton() = ShowroomCatalogData(
    category = "Buttons",
    properties = listOf(
        ShowroomProperty("text", "String", "required", "Label of the button."),
        ShowroomProperty("icon", "IconSchema?", "null", "Icon drawn before the label. Defaults to none."),
        ShowroomProperty("expanded", "Boolean?", "null", "false collapses the button to its icon (needs an icon). Defaults to null, which is true."),
        ShowroomProperty("size", "Size", "Size.DEFAULT", "Size of the button; use defaultExtendedFloatingActionButton, smallExtendedFloatingActionButton, mediumExtendedFloatingActionButton or largeExtendedFloatingActionButton. Defaults to the default size."),
        ShowroomProperty("shape", "ShapeSchema?", "null", "Shape of the container. Defaults to the shape of the chosen size."),
        ShowroomProperty("containerColor", "ColorSchema?", "null", "Container color. Defaults to the Compose default."),
        ShowroomProperty("contentColor", "ColorSchema?", "null", "Content color. Defaults to the color that contrasts with the container."),
        ShowroomProperty("elevation", "FloatingActionButtonElevationSchema?", "null", "Elevation per state; each state left out keeps its default."),
    ),
    triggers = "OnClickEventTrigger — fired when the button is tapped.",
    notes = "text is the label and icon, when set, is drawn before it. When expanded is false the button collapses to the icon only; without an icon there is nothing to collapse to, so the label stays. expanded null keeps the Compose default (true). shape, containerColor, contentColor and elevation mean what they mean on FloatingActionButton: each left null keeps the Compose default of the chosen size, and when only containerColor is set the content color becomes the one that contrasts with it. like the other floating action buttons, the composable has no enabled parameter; use the inherited visibility to hide the button when its action is not available.",
)

private fun tileIconToggleButton() = ShowroomCatalogData(
    category = "Buttons",
    properties = listOf(
        ShowroomProperty("icon", "IconSchema", "required", "Icon drawn unchecked, and checked too when checkedIcon is null."),
        ShowroomProperty("checked", "Boolean", "required", "Current state; a tap flips it in the client. Fires onCheck/onUncheck and onCheckChanged."),
        ShowroomProperty("checkedIcon", "IconSchema?", "null", "Icon drawn while checked. Defaults to null, which draws icon."),
        ShowroomProperty("enabled", "Boolean?", "null", "false makes the button ignore taps. Defaults to null, which is true."),
        ShowroomProperty("buttonType", "Type", "Type.DEFAULT", "Variant; use defaultIconToggleButton, filledIconToggleButton, filledTonalIconToggleButton or outlinedIconToggleButton. Defaults to the default one."),
        ShowroomProperty("colors", "IconToggleButtonColorsSchema?", "null", "Color overrides; see iconToggleButtonColors. Defaults to the colors of the variant."),
        ShowroomProperty("shape", "ShapeSchema?", "null", "Shape of the container. Defaults to the shape of the variant."),
        ShowroomProperty("border", "BorderStrokeSchema?", "null", "Outline of the outlined variant. Defaults to the outline Compose draws."),
    ),
    triggers = "OnCheckEventTrigger — when the button becomes checked. OnUncheckEventTrigger — when the button becomes unchecked. OnCheckChangedEventTrigger — always, right after one of the two above.",
    notes = "checked is the current state. A tap flips it in the client without waiting for the server (a local IconToggleButtonTileEvents.OnCheckChanged updates the holder) and fires the triggers below; a server update replaces it. The tile exposes checked under the key a data read asks for. icon is drawn unchecked and checkedIcon while checked; when checkedIcon is null icon is drawn in both states. enabled false makes the button ignore taps and fire nothing; null keeps the Compose default (true). colors overrides any of the container, content, disabled and checked colors of the chosen variant; shape is any ShapeSchema, defaulting to the shape of the variant; border only applies to Type.OUTLINED and replaces the outline Compose draws. Every property left null keeps the Compose default.",
)

private fun tileToggleButton() = ShowroomCatalogData(
    category = "Buttons",
    properties = listOf(
        ShowroomProperty("checked", "Boolean", "required", "Current state; a tap flips it in the client. Fires onCheck/onUncheck and onCheckChanged."),
        ShowroomProperty("text", "String?", "null", "Label. Defaults to none."),
        ShowroomProperty("icon", "IconSchema?", "null", "Icon drawn before the label. Defaults to none."),
        ShowroomProperty("enabled", "Boolean?", "null", "false makes the button ignore taps. Defaults to null, which is true."),
        ShowroomProperty("buttonType", "Type", "Type.DEFAULT", "Variant; use defaultToggleButton, elevatedToggleButton, tonalToggleButton or outlinedToggleButton. Defaults to the default one."),
        ShowroomProperty("shapes", "ToggleButtonShapesSchema?", "null", "Resting, pressed and checked shapes; see toggleButtonShapes. Defaults to the Compose shapes."),
        ShowroomProperty("colors", "ToggleButtonColorsSchema?", "null", "Color overrides; see toggleButtonColors. Defaults to the colors of the variant."),
        ShowroomProperty("elevation", "ButtonElevationSchema?", "null", "Elevation per state, as on Button. Defaults to the elevation of the variant."),
        ShowroomProperty("border", "BorderStrokeSchema?", "null", "Outline. Defaults to the outline of the variant."),
        ShowroomProperty("contentPadding", "PaddingSchema?", "null", "Inner padding. Defaults to the Compose padding."),
    ),
    triggers = "OnCheckEventTrigger — when the button becomes checked. OnUncheckEventTrigger — when the button becomes unchecked. OnCheckChangedEventTrigger — always, right after one of the two above.",
    notes = "text is the label and icon, when set, is drawn before it; at least one of them should be set. checked is the current state. A tap flips it in the client without waiting for the server (a local ToggleButtonTileEvents.OnCheckChanged updates the holder) and fires the triggers below; a server update replaces it. The tile exposes checked under the key a data read asks for. enabled false makes the button ignore taps and fire nothing; null keeps the Compose default (true). shapes sets the resting, pressed and checked shapes, colors the container and content colors normal, disabled and checked, elevation the elevation per state (as on Button), border the outline and contentPadding the inner padding. Every property left null keeps the Compose default of the chosen variant.",
)

private fun tileButtonGroup() = ShowroomCatalogData(
    category = "Buttons",
    properties = listOf(
        ShowroomProperty("items", "List<ButtonGroupItem>", "required", "Declares the items with clickableItem and toggleableItem; the ones that do not fit go to the overflow menu."),
        ShowroomProperty("expandedRatio", "Float?", "null", "How much the pressed item grows; 0f disables the animation. Defaults to null, the Compose default (0.15f)."),
        ShowroomProperty("arrangement", "ArrangementSchema.Horizontal?", "null", "Horizontal placement of the items. Defaults to the Compose default."),
        ShowroomProperty("verticalAlignment", "AlignmentSchema.Vertical?", "null", "Vertical alignment of an item shorter than the others. Defaults to the Compose default (top). With a fixed or fill height every item is stretched to it, so it has no effect."),
    ),
    triggers = "OnButtonGroupItemClickEventTrigger — when an item is tapped, carrying that item's ButtonGroupItem.id; a disabled item fires nothing. OnCheckEventTrigger and OnUncheckEventTrigger — when a toggleable item becomes checked or unchecked, carrying the item id as incoming data. OnCheckChangedEventTrigger — right after one of the two above, carrying the item id as incoming data.",
    notes = "each ButtonGroupItem is a button with a ButtonGroupItem.label and an optional icon. An item with ButtonGroupItem.checked null is clickable (clickableItem); one with a ButtonGroupItem.checked value is toggleable (toggleableItem) and keeps that state in the client, flipping on each tap without a server round trip. expandedRatio is how much the pressed item grows (the Compose default 0.15f when null; 0f disables the animation), arrangement places the items horizontally and verticalAlignment aligns vertically an item shorter than the others (the Compose defaults when null). With a fixed or fill height every item is stretched to it, so verticalAlignment has no effect.",
)

private fun tileSingleChoiceSegmentedButtonRow() = ShowroomCatalogData(
    category = "Buttons",
    properties = listOf(
        ShowroomProperty("items", "List<SegmentedButtonItemSchema>", "required", "Declares the segments with item; each gets the shape of its position."),
        ShowroomProperty("selectedItemId", "String?", "null", "Id of the selected segment. Defaults to none selected."),
        ShowroomProperty("space", "Int?", "null", "Overlap between neighbouring borders in dp. Defaults to null, the Compose default."),
    ),
    triggers = "OnSegmentedButtonItemClickEventTrigger — when a segment is tapped, carrying that segment's id; a disabled segment fires nothing.",
    notes = "the item whose id is selectedItemId is drawn selected and a tap selects the tapped one, clearing the previous. The change is kept in the client without a server round trip; a server update replaces it. space is the overlap between neighbouring borders in dp, the Compose default (SegmentedButtonDefaults.BorderWidth) when null.",
)

private fun tileMultiChoiceSegmentedButtonRow() = ShowroomCatalogData(
    category = "Buttons",
    properties = listOf(
        ShowroomProperty("items", "List<SegmentedButtonItemSchema>", "required", "Declares the segments with item; each gets the shape of its position."),
        ShowroomProperty("checkedItemIds", "List<String>?", "null", "Ids of the checked segments. Defaults to none checked."),
        ShowroomProperty("space", "Int?", "null", "Overlap between neighbouring borders in dp. Defaults to null, the Compose default."),
    ),
    triggers = "OnSegmentedButtonItemClickEventTrigger — when a segment is tapped, carrying that segment's id; a disabled segment fires nothing. OnCheckEventTrigger and OnUncheckEventTrigger — right after it, when the segment becomes checked or unchecked, carrying the segment id as incoming data. OnCheckChangedEventTrigger — right after one of the two above, carrying the segment id as incoming data.",
    notes = "every item whose id is in checkedItemIds is drawn checked and a tap flips the tapped one. The change is kept in the client without a server round trip; a server update replaces it. space is the overlap between neighbouring borders in dp, the Compose default (SegmentedButtonDefaults.BorderWidth) when null.",
)

private fun tileSplitButton() = ShowroomCatalogData(
    category = "Buttons",
    properties = listOf(
        ShowroomProperty("text", "String", "required", "Label of the leading button. Fires onClick when tapped."),
        ShowroomProperty("items", "List<SplitButtonItem>", "required", "Declares the menu entries with item; a tap fires onSplitButtonItemClick with the id."),
        ShowroomProperty("icon", "IconSchema?", "null", "Icon drawn before the label; it takes the room of its own size. Without a size it gets the one of the button size (the icon() helper sets 24). Defaults to none."),
        ShowroomProperty("buttonType", "Type", "Type.FILLED", "Variant; use filledSplitButton, tonalSplitButton, elevatedSplitButton or outlinedSplitButton. Defaults to filled."),
        ShowroomProperty("size", "Size", "Size.SMALL", "Size; use extraSmallSplitButton, smallSplitButton, mediumSplitButton, largeSplitButton or extraLargeSplitButton. Defaults to small."),
        ShowroomProperty("enabled", "Boolean?", "null", "false disables both buttons. Defaults to null, which is true."),
    ),
    triggers = "OnClickEventTrigger — when the leading button is tapped. OnSplitButtonItemClickEventTrigger — when a menu item is tapped, carrying that item's SplitButtonItem.id; the menu closes. A disabled item fires nothing.",
    notes = "text is the label of the leading button and icon, when set, is drawn before it, taking the room of its own size, or of the size Compose defines for the button when it has none. The trailing button shows an arrow that flips while the menu is open; the menu lists items, each with a label and an optional icon. The menu state is kept in the client. buttonType picks the variant — Type.FILLED (the default), Type.TONAL, Type.ELEVATED or Type.OUTLINED — and size the height, shapes and padding set Compose defines for each size (Size.SMALL by default). enabled false disables both buttons (true when null).",
)

private fun tileFloatingActionButtonMenu() = ShowroomCatalogData(
    category = "Buttons",
    properties = listOf(
        ShowroomProperty("icon", "IconSchema", "required", "Icon of the toggle button while the menu is closed. Its color defaults to the Compose one; its size is ignored, because the button animates it."),
        ShowroomProperty("items", "List<FabMenuItem>", "required", "Declares the menu entries with item; a tap fires onFabMenuItemClick with the id."),
        ShowroomProperty("checkedIcon", "IconSchema?", "null", "Icon of the toggle button while open. Defaults to null, which is the close icon. Its color and size work as those of icon."),
        ShowroomProperty("expanded", "Boolean?", "null", "true opens the menu. A tap on the toggle changes it in the client. Defaults to null, which is closed."),
        ShowroomProperty("itemsAlignment", "AlignmentSchema.Horizontal?", "null", "Horizontal alignment of the items. Defaults to null, which is the end."),
        ShowroomProperty("buttonContainerColor", "ColorSchema?", "null", "Toggle button color while closed. Defaults to the Compose color."),
        ShowroomProperty("buttonCheckedContainerColor", "ColorSchema?", "null", "Toggle button color while open. Defaults to the Compose color."),
        ShowroomProperty("size", "Size?", "null", "Toggle button size; use defaultFabMenuSize(), mediumFabMenuSize() or largeFabMenuSize(). Defaults to the default size."),
    ),
    triggers = "OnCheckEventTrigger — when the menu opens. OnUncheckEventTrigger — when the menu closes. OnFabMenuItemClickEventTrigger — when an item is tapped, carrying that item's FabMenuItem.id.",
    notes = "expanded true opens the menu (closed when null). A tap on the toggle button changes it in the client without a server round trip, and a server update of expanded replaces it. icon is the toggle button icon while closed and checkedIcon while open (the Compose close icon when null). The color of each defaults to the Compose one; their size is ignored, because the button animates it according to size. each FabMenuItem has a FabMenuItem.label, an FabMenuItem.icon and optional container and content colors; a tap closes the menu. itemsAlignment aligns the items horizontally (end when null) and buttonContainerColor and buttonCheckedContainerColor are the toggle button colors while closed and open (the Compose colors when null). size is the toggle button size, Size.DEFAULT when null.",
)

private fun tileAssistChip() = ShowroomCatalogData(
    category = "Chips",
    properties = listOf(
        ShowroomProperty("text", "String", "required", "Label displayed on the chip."),
        ShowroomProperty("leadingIcon", "IconSchema?", "null", "Optional icon before the text."),
        ShowroomProperty("trailingIcon", "IconSchema?", "null", "Optional icon after the text."),
        ShowroomProperty("enabled", "Boolean", "required (no default)", "Forwarded directly to the underlying Material composable."),
        ShowroomProperty("variant", "Variant (DEFAULT/ELEVATED)", "defaultAssistChip()", "Visual variant — defaultAssistChip()/elevatedAssistChip()."),
        ShowroomProperty("shape", "ShapeSchema?", "null", "Shape of the container, any shape schema. null keeps the default shape of the chip (AssistChipDefaults.shape)."),
        ShowroomProperty("colors", "ChipColorsSchema?", "null", "Chip colors — chipColors(...). Each color set replaces the matching color of the selected variant's default colors; the rest keep them."),
        ShowroomProperty("elevation", "ChipElevationSchema?", "null", "Elevation per state — chipElevation(...). A state left out keeps the default of the selected variant. On the default variant the pressed, focused, hovered and disabled states follow the resting elevation. draggedElevation has no visible effect: nothing puts a chip in the dragged state."),
        ShowroomProperty("border", "BorderStrokeSchema?", "null", "The chip's own border — borderStroke(color, thickness), drawn along shape. Absent: the default variant keeps its outline, the elevated one has none. Not style { border(...) }, which wraps the whole tile box."),
        ShowroomProperty("horizontalArrangement", "ArrangementSchema.Horizontal?", "null", "How the icons and the label are laid out (arrangeHorizontallySpacedBy(...) and the like). null keeps AssistChipDefaults.horizontalArrangement()."),
        ShowroomProperty("contentPadding", "PaddingSchema?", "null", "Space between the container edge and the content — paddingValues(...). Absent: AssistChipDefaults.ContentPadding. The label keeps 8dp of its own on each side besides it. Not style { padding(...) }, which sits outside the container."),
    ),
    triggers = "OnClick — fired when tapped.",
    notes = "stateless — no selected state. Both icons are purely decorative: tapping either one fires the same chip-level click as tapping anywhere else on the chip.",
)

private fun tileFilterChip() = ShowroomCatalogData(
    category = "Chips",
    properties = listOf(
        ShowroomProperty("text", "String", "required", "Label displayed on the chip."),
        ShowroomProperty("selected", "Boolean", "required (no default)", "Current selection state."),
        ShowroomProperty("leadingIcon", "IconSchema?", "null", "Optional icon before the text."),
        ShowroomProperty("trailingIcon", "IconSchema?", "null", "Optional icon after the text."),
        ShowroomProperty("enabled", "Boolean", "required (no default)", "Forwarded directly to the underlying Material composable."),
        ShowroomProperty("variant", "Variant (DEFAULT/ELEVATED)", "defaultFilterChip()", "Visual variant — defaultFilterChip()/elevatedFilterChip()."),
        ShowroomProperty("shape", "ShapeSchema?", "null", "Shape of the container, any shape schema. null keeps the default shape of the chip (FilterChipDefaults.shape)."),
        ShowroomProperty("colors", "FilterChipColorsSchema?", "null", "Chip colors — filterChipColors(...). Each color set replaces the matching color of the selected variant's default colors; the rest keep them."),
        ShowroomProperty("elevation", "SelectableChipElevationSchema?", "null", "Elevation per state — selectableChipElevation(...). A state left out keeps the default of the selected variant. On the default variant only the disabled state follows the resting elevation; pressed, focused and hovered keep their own defaults. draggedElevation has no visible effect: nothing puts a chip in the dragged state. filterChipColors(iconColor = ...) paints both icons; the selected* colors apply while selected."),
        ShowroomProperty("border", "BorderStrokeSchema?", "null", "The chip's own border — borderStroke(color, thickness), drawn along shape. Absent: the default variant keeps the border for its current enabled and selected state, the elevated one has none. Not style { border(...) }, which wraps the whole tile box."),
        ShowroomProperty("horizontalArrangement", "ArrangementSchema.Horizontal?", "null", "How the icons and the label are laid out (arrangeHorizontallySpacedBy(...) and the like). null keeps FilterChipDefaults.horizontalArrangement()."),
        ShowroomProperty("contentPadding", "PaddingSchema?", "null", "Space between the container edge and the content — paddingValues(...). Absent: FilterChipDefaults.ContentPadding. The label keeps 8dp of its own on each side besides it. Not style { padding(...) }, which sits outside the container."),
    ),
    triggers = null,
    notes = "tapping the chip flips selected locally first (no round trip needed for the visual state to update) — the triggers fire after that, so the events they run already read the new value. Being selected adds no check icon by itself: set leadingIcon for that. The holder exposes the current selected boolean by this tile's id, so GetData/EvaluateData can read it via the Tile data source.",
)

private fun tileInputChip() = ShowroomCatalogData(
    category = "Chips",
    properties = listOf(
        ShowroomProperty("text", "String", "required", "Label displayed on the chip."),
        ShowroomProperty("selected", "Boolean", "required (no default)", "Current selection state."),
        ShowroomProperty("leadingIcon", "IconSchema?", "null", "Optional icon before the text."),
        ShowroomProperty("trailingIcon", "IconSchema?", "null", "Optional icon after the text — decorative, see Notes."),
        ShowroomProperty("enabled", "Boolean", "required (no default)", "Forwarded directly to the underlying Material composable."),
        ShowroomProperty("shape", "ShapeSchema?", "null", "Shape of the container, any shape schema. null keeps the default shape of the chip (InputChipDefaults.shape)."),
        ShowroomProperty("colors", "InputChipColorsSchema?", "null", "Chip colors — inputChipColors(...). Each color set replaces the matching default color; the rest keep theirs."),
        ShowroomProperty("elevation", "SelectableChipElevationSchema?", "null", "Elevation per state — selectableChipElevation(...). A state left out keeps its default. The pressed, focused, hovered and disabled states follow the resting elevation. draggedElevation has no visible effect: nothing puts a chip in the dragged state. inputChipColors has separate leading and trailing icon colors and selected* colors."),
        ShowroomProperty("border", "BorderStrokeSchema?", "null", "The chip's own border — borderStroke(color, thickness), drawn along shape. Absent: the border for the current enabled and selected state. Not style { border(...) }, which wraps the whole tile box."),
        ShowroomProperty("horizontalArrangement", "ArrangementSchema.Horizontal?", "null", "How the icons and the label are laid out (arrangeHorizontallySpacedBy(...) and the like). null keeps InputChipDefaults.horizontalArrangement()."),
        ShowroomProperty("contentPadding", "PaddingSchema?", "null", "Space between the container edge and the content — paddingValues(...). Absent: the Compose padding for whether the chip has an avatar and icons. The label keeps 8dp of its own on each side besides it. Not style { padding(...) }, which sits outside the container."),
        ShowroomProperty("avatar", "TileSchema?", "null", "A child tile rendered at the start of the chip in the position of the leading icon, typically a round image. A full tile with its own events and style; it can be updated by its id. Built in the DSL with a block: avatar = { AsyncImage(...) }; only the last tile of the block is used. The chip cuts it into a circle, and draws it instead of leadingIcon when both are set. A tap on an avatar with OnClick events of its own runs them instead of toggling the chip."),
    ),
    triggers = null,
    notes = "same local-selection-first mechanism as FilterChip; the holder exposes selected by id for GetData/EvaluateData. trailingIcon does not fire a separate dismiss trigger despite what its position suggests — tapping anywhere on the chip toggles it the same way.",
)

private fun tileSuggestionChip() = ShowroomCatalogData(
    category = "Chips",
    properties = listOf(
        ShowroomProperty("text", "String", "required", "Label displayed on the chip."),
        ShowroomProperty("icon", "IconSchema?", "null", "Optional leading icon."),
        ShowroomProperty("enabled", "Boolean", "required (no default)", "Forwarded directly to the underlying Material composable."),
        ShowroomProperty("variant", "Variant (DEFAULT/ELEVATED)", "defaultSuggestionChip()", "Visual variant — defaultSuggestionChip()/elevatedSuggestionChip()."),
        ShowroomProperty("shape", "ShapeSchema?", "null", "Shape of the container, any shape schema. null keeps the default shape of the chip (SuggestionChipDefaults.shape)."),
        ShowroomProperty("colors", "ChipColorsSchema?", "null", "Chip colors — chipColors(...). Each color set replaces the matching color of the selected variant's default colors; the rest keep them."),
        ShowroomProperty("elevation", "ChipElevationSchema?", "null", "Elevation per state — chipElevation(...). A state left out keeps the default of the selected variant. On the default variant the pressed, focused, hovered and disabled states follow the resting elevation. draggedElevation has no visible effect: nothing puts a chip in the dragged state."),
        ShowroomProperty("border", "BorderStrokeSchema?", "null", "The chip's own border — borderStroke(color, thickness), drawn along shape. Absent: the default variant keeps its outline, the elevated one has none. Not style { border(...) }, which wraps the whole tile box."),
        ShowroomProperty("horizontalArrangement", "ArrangementSchema.Horizontal?", "null", "How the icons and the label are laid out (arrangeHorizontallySpacedBy(...) and the like). null keeps SuggestionChipDefaults.horizontalArrangement()."),
        ShowroomProperty("contentPadding", "PaddingSchema?", "null", "Space between the container edge and the content — paddingValues(...). Absent: SuggestionChipDefaults.ContentPadding. The label keeps 8dp of its own on each side besides it. Not style { padding(...) }, which sits outside the container."),
    ),
    triggers = "OnClick — fired when tapped.",
    notes = "stateless — no selected state. icon is decorative only.",
)

private fun tileCheckbox() = ShowroomCatalogData(
    category = "Inputs",
    properties = listOf(
        ShowroomProperty("checked", "Boolean", "false", "Current checked state."),
        ShowroomProperty("enabled", "Boolean", "true", "Forwarded directly to the underlying composable."),
        ShowroomProperty("colors", "CheckboxColorsSchema?", "null", "Checkmark, box, border and disabled colors per state — checkboxColors(...). Each color set replaces the matching color of the default colors; the rest keep the default. Material draws the mark in checkedCheckmarkColor even while disabled: uncheckedCheckmarkColor and disabledCheckmarkColor paint nothing."),
    ),
    triggers = null,
    notes = "toggling flips the state locally first (no round trip needed for the checkbox to visually update); the holder exposes checked by id for GetData/EvaluateData. style defaults to wrap-content on both axes.",
)

private fun tileSwitch() = ShowroomCatalogData(
    category = "Inputs",
    properties = listOf(
        ShowroomProperty("checked", "Boolean", "false", "Current on/off state."),
        ShowroomProperty("enabled", "Boolean", "true", "Forwarded directly to the underlying composable."),
        ShowroomProperty("colors", "SwitchColorsSchema?", "null", "Thumb, track, border and icon colors per state — switchColors(...). Each color set replaces the matching color of SwitchDefaults.colors(); the rest keep the default."),
        ShowroomProperty("thumbIcon", "IconSchema?", "null", "Icon drawn inside the thumb in both the checked and the unchecked state (Compose's thumbContent). null keeps a plain thumb. The thumb is sized for a 16dp icon (SwitchDefaults.IconSize), so give the icon size = 16. Its color comes from colors (checkedIconColor, uncheckedIconColor)."),
    ),
    triggers = null,
    notes = "same local-first toggle mechanism as Checkbox; the holder exposes checked by id for GetData/EvaluateData.",
)

private fun tileSlider() = ShowroomCatalogData(
    category = "Inputs",
    properties = listOf(
        ShowroomProperty("value", "Float", "0", "The number the thumb sits at; coerced into valueRange."),
        ShowroomProperty("valueRange", "FloatRangeSchema?", "null", "The interval the slider covers — floatRange(start, end). null keeps 0 to 1; a range whose start is not below its end also falls back to 0 to 1."),
        ShowroomProperty("steps", "Int?", "null", "Number of discrete stops between the two ends (4 gives five positions, ends included); null or 0 is continuous. A negative number counts as 0."),
        ShowroomProperty("enabled", "Boolean?", "null", "null keeps the Compose default (enabled); false makes the slider ignore touch and fire nothing."),
        ShowroomProperty("colors", "SliderColorsSchema?", "null", "Thumb, track and tick colors, normal and disabled — sliderColors(...). Each color set replaces the matching color of SliderDefaults.colors(); the rest keep the default."),
    ),
    triggers = "OnValueChanged on every change of the value while the user drags, with the new value (a number) as incoming data; OnValueChangeFinished once when the user lets go, with the final value. Neither fires while enabled is false.",
    notes = "the value is kept in the holder, so the thumb follows the finger with no round trip, and a server update of the tile replaces it. OnValueChanged fires on every drag step, so use OnValueChangeFinished for anything costly. The holder exposes the value (a number) by id for GetData/EvaluateData. The thumb and track slots, the SliderState overload and interactionSource are not serializable (see the parity matrix).",
)

private fun tileRangeSlider() = ShowroomCatalogData(
    category = "Inputs",
    properties = listOf(
        ShowroomProperty("value", "FloatRangeSchema", "—", "The start and end the two thumbs sit at — floatRange(start, end); both coerced into valueRange, and a start above the end is swapped."),
        ShowroomProperty("valueRange", "FloatRangeSchema?", "null", "As on Slider."),
        ShowroomProperty("steps", "Int?", "null", "As on Slider."),
        ShowroomProperty("enabled", "Boolean?", "null", "As on Slider."),
        ShowroomProperty("colors", "SliderColorsSchema?", "null", "As on Slider."),
    ),
    triggers = "OnValueChanged and OnValueChangeFinished as on Slider, with the range as a list of two numbers, start first, as incoming data.",
    notes = "same local-first mechanism as Slider; the holder exposes the range as a list of two numbers [start, end] by id. The startThumb, endThumb and track slots, the RangeSliderState overload and interactionSource are not serializable.",
)

private fun tileTriStateCheckbox() = ShowroomCatalogData(
    category = "Inputs",
    properties = listOf(
        ShowroomProperty("state", "ToggleableStateSchema", "off", "The state drawn — toggleableOn(), toggleableOff() or toggleableIndeterminate()."),
        ShowroomProperty("enabled", "Boolean?", "null", "null keeps the Compose default (enabled); false makes it ignore taps and fire nothing."),
        ShowroomProperty("colors", "CheckboxColorsSchema?", "null", "The same schema Checkbox uses — checkboxColors(...), where uncheckedCheckmarkColor and disabledCheckmarkColor paint nothing. Each color set replaces the matching color of CheckboxDefaults.colors(); the rest keep the default."),
    ),
    triggers = null,
    notes = "a tap advances the state locally, with no round trip: off or indeterminate becomes on, and on becomes off. A backend that wants another rule sets the state itself with UpdateTiles from OnCheckChanged. The holder exposes the state (\"on\", \"off\" or \"indeterminate\") by id for GetData/EvaluateData. interactionSource is not serializable.",
)

private fun tileRadioButton() = ShowroomCatalogData(
    category = "Inputs",
    properties = listOf(
        ShowroomProperty("selected", "Boolean", "false", "Current selection state."),
        ShowroomProperty("enabled", "Boolean", "true", "Forwarded directly to the underlying composable."),
        ShowroomProperty("groupId", "String", "required", "Groups radio buttons together for mutual exclusion — see Notes."),
        ShowroomProperty("colors", "RadioButtonColorsSchema?", "null", "Selected, unselected and disabled colors — radioButtonColors(...). Each color set replaces the matching color of the default colors; the rest keep the default."),
    ),
    triggers = "OnSelect — fired only on the radio button that becomes selected. Tapping an already-selected radio fires nothing; radio buttons that lose selection fire nothing either.",
    notes = "mutual exclusion is handled entirely client-side — tapping a radio button broadcasts a group event that every RadioButton holder with the same groupId reacts to, flipping its own selected without any server round trip or UpdateTiles needed to clear the others. Radio buttons don't need to be siblings for this to work; only groupId matters. The holder exposes selected by id for GetData/EvaluateData. style defaults to wrap-content on both axes.",
)

private fun tileDropdownList() = ShowroomCatalogData(
    category = "Inputs",
    properties = listOf(
        ShowroomProperty("options", "List<SelectOption> (id, label, leadingIcon, trailingIcon)", "required", "The entries listed in the dropdown menu — selectOption(id, label, leadingIcon, trailingIcon). An option's optional leadingIcon/trailingIcon (IconSchema?) are drawn before and after its label."),
        ShowroomProperty("selectedOptionId", "String", "required", "Id of the option whose label is shown on the anchor."),
        ShowroomProperty("enabled", "Boolean", "true", "Forwarded to the underlying composable."),
        ShowroomProperty("kind", "Kind (FILLED/OUTLINED)", "outlinedDropdownList()", "Anchor field variant."),
        ShowroomProperty("supportingText", "String?", "null", "Helper text shown below the field."),
        ShowroomProperty("state", "State (NORMAL/ERROR)", "normalDropdownList()", "ERROR switches the field into Material's error styling."),
        ShowroomProperty("label", "String?", "null", "Floating label of the anchor field."),
        ShowroomProperty("placeholder", "String?", "null", "Placeholder of the anchor field."),
        ShowroomProperty("shape", "ShapeSchema?", "null", "Shape of the anchor field. null keeps the default shape of the kind."),
        ShowroomProperty("colors", "TextFieldColorsSchema?", "null", "Colors of the anchor field — textFieldColors(...). Each color set replaces the matching color of ExposedDropdownMenuDefaults.textFieldColors() / outlinedTextFieldColors(); the rest keep the default."),
        ShowroomProperty("menuShape", "ShapeSchema?", "null", "Shape of the dropdown menu. null keeps MenuDefaults.shape."),
        ShowroomProperty("menuContainerColor", "ColorSchema?", "null", "Container color of the menu. null keeps MenuDefaults.containerColor."),
        ShowroomProperty("menuTonalElevation", "ElevationSchema?", "null", "Tonal elevation of the menu — elevation(...). null keeps MenuDefaults.TonalElevation. It only tints a menu whose container color is the theme surface."),
        ShowroomProperty("menuShadowElevation", "ElevationSchema?", "null", "Shadow elevation of the menu — elevation(...). null keeps MenuDefaults.ShadowElevation."),
        ShowroomProperty("menuBorder", "BorderStrokeSchema?", "null", "Border drawn around the menu — borderStroke(color, thickness). null draws none."),
        ShowroomProperty("menuMatchAnchorWidth", "Boolean?", "null", "false sizes the menu by its content instead of the anchor's width. null is true."),
        ShowroomProperty("itemColors", "MenuItemColorsSchema?", "null", "Colors of every item — menuItemColors(...). Each color set replaces the matching color of MenuDefaults.itemColors(); the rest keep the default."),
        ShowroomProperty("itemContentPadding", "PaddingSchema?", "null", "Content padding of every item, replacing MenuDefaults.DropdownMenuItemContentPadding (paddingValues(...) helper)."),
    ),
    triggers = "OnDropdownListOpen (anchor tapped while closed) → OnDropdownListItemSelected (item picked; the picked id is part of the trigger, onDropdownListItemSelected(id), and there is no incoming data) → OnDropdownListClose (always fires whenever the menu closes: after picking an item, tapping the anchor while open, or dismissing by tapping outside).",
    notes = "selecting an item and closing the menu are both handled client-side, with no round trip needed. When selectedOptionId matches none of options, the anchor renders empty but the menu still lists every option, so the user can recover by picking one.",
)

private fun tileDatePicker() = ShowroomCatalogData(
    category = "Inputs",
    properties = listOf(
        ShowroomProperty("selectedDate", "String?", "null", "Selected date as an ISO string (yyyy-MM-dd); shown empty when null."),
        ShowroomProperty("enabled", "Boolean", "true", "Forwarded to the underlying composable."),
        ShowroomProperty("kind", "Kind (FILLED/OUTLINED)", "outlinedDatePicker()", "Field variant."),
        ShowroomProperty("confirmLabel", "String", "required", "Label of the dialog's confirm button."),
        ShowroomProperty("cancelLabel", "String", "required", "Label of the dialog's cancel button."),
        ShowroomProperty("supportingText", "String?", "null", "Helper text shown below the field."),
        ShowroomProperty("state", "State (NORMAL/ERROR)", "normalDatePicker()", "ERROR switches the field into Material's error styling."),
        ShowroomProperty("iconStyle", "Style (OUTLINED/ROUNDED/SHARP)", "outlinedDatePickerIcon()", "Glyph style variant of the leading calendar_month icon."),
        ShowroomProperty("label", "String?", "null", "Floating label of the anchor field."),
        ShowroomProperty("placeholder", "String?", "null", "Placeholder of the anchor field."),
        ShowroomProperty("shape", "ShapeSchema?", "null", "Shape of the anchor field. null keeps the default shape of the kind."),
        ShowroomProperty("colors", "TextFieldColorsSchema?", "null", "Colors of the anchor field — textFieldColors(...). Each color set replaces the matching color of the default colors; the rest keep the default."),
        ShowroomProperty("dialogShape", "ShapeSchema?", "null", "Shape of the dialog. null keeps DatePickerDefaults.shape."),
        ShowroomProperty("dialogTonalElevation", "ElevationSchema?", "null", "Tonal elevation of the dialog — elevation(...). null keeps DatePickerDefaults.TonalElevation."),
        ShowroomProperty("dialogDismissOnBackPress", "Boolean?", "null", "Whether the back press closes the dialog. null is true."),
        ShowroomProperty("dialogDismissOnClickOutside", "Boolean?", "null", "Whether a click outside closes the dialog. null is true."),
        ShowroomProperty("pickerColors", "DatePickerColorsSchema?", "null", "Colors of the picker and of its dialog (both take the same Compose type) — datePickerColors(...). Each color set replaces the matching color of DatePickerDefaults.colors(); the rest keep the default."),
        ShowroomProperty("pickerTitle", "String?", "null", "Replaces the default title of the picker. null keeps the default of the current display mode."),
        ShowroomProperty("pickerHeadline", "String?", "null", "Replaces the default headline (the selected date). null keeps the default."),
        ShowroomProperty("pickerShowModeToggle", "Boolean?", "null", "false hides the button that switches between the calendar and the text input. null is true."),
        ShowroomProperty("yearRange", "YearRange? (start, end)", "null", "Years that can be chosen — datePickerYearRange(start, end). null, or a range whose end is before its start, keeps DatePickerDefaults.YearRange (1900 to 2100)."),
        ShowroomProperty("displayMode", "DisplayMode? (PICKER/INPUT)", "null", "Mode the opened picker starts in — pickerDatePickerMode()/inputDatePickerMode(). null is the calendar."),
    ),
    triggers = "OnDatePickerOpen (field pressed while closed) → OnDateSelected (confirm pressed, the ISO date string is the event's incoming data) → OnDatePickerClose (always fires whenever the dialog closes: after confirming, on cancel, or on dismiss).",
    notes = "the Compose selectableDates predicate is not carried: it is a function and cannot be serialized, so every date in yearRange can be picked. The dialog keeps its platform-independent default width; only the two dismiss flags of DialogProperties are exposed. The confirm button stays disabled until a date is picked, so a confirm always yields a date. The renderer converts the ISO string to/from epoch millis only to drive Compose's DatePickerState — the schema always stores/produces the ISO string. All of open/confirm/cancel is handled client-side, no round trip needed. selectedDate produces no entry at all for GetData/EvaluateData when null, rather than an empty string.",
)

private fun tileTimePicker() = ShowroomCatalogData(
    category = "Inputs",
    properties = listOf(
        ShowroomProperty("selectedTime", "String?", "null", "Selected time as an ISO string (HH:mm); shown empty when null. Dialog opens at 00:00 when null or not a time of the day."),
        ShowroomProperty("enabled", "Boolean", "true", "Forwarded to the underlying composable."),
        ShowroomProperty("kind", "Kind (FILLED/OUTLINED)", "outlinedTimePicker()", "Field variant."),
        ShowroomProperty("confirmLabel", "String", "required", "Label of the dialog's confirm button."),
        ShowroomProperty("cancelLabel", "String", "required", "Label of the dialog's cancel button."),
        ShowroomProperty("supportingText", "String?", "null", "Helper text shown below the field."),
        ShowroomProperty("state", "State (NORMAL/ERROR)", "normalTimePicker()", "ERROR switches the field into Material's error styling."),
        ShowroomProperty("iconStyle", "Style (OUTLINED/ROUNDED/SHARP)", "outlinedTimePickerIcon()", "Glyph style variant of the leading alarm icon."),
        ShowroomProperty("label", "String?", "null", "Floating label of the anchor field."),
        ShowroomProperty("placeholder", "String?", "null", "Placeholder of the anchor field."),
        ShowroomProperty("shape", "ShapeSchema?", "null", "Shape of the anchor field. null keeps the default shape of the kind."),
        ShowroomProperty("colors", "TextFieldColorsSchema?", "null", "Colors of the anchor field — textFieldColors(...). Each color set replaces the matching color of the default colors; the rest keep the default."),
        ShowroomProperty("dialogShape", "ShapeSchema?", "null", "Shape of the dialog. null keeps TimePickerDialogDefaults.shape."),
        ShowroomProperty("dialogContainerColor", "ColorSchema?", "null", "Container color of the dialog. null keeps TimePickerDialogDefaults.containerColor."),
        ShowroomProperty("dialogTitle", "String?", "null", "Title of the dialog. null keeps the empty title the tile always had."),
        ShowroomProperty("dialogDismissOnBackPress", "Boolean?", "null", "Whether the back press closes the dialog. null is true."),
        ShowroomProperty("dialogDismissOnClickOutside", "Boolean?", "null", "Whether a click outside closes the dialog. null is true."),
        ShowroomProperty("pickerColors", "TimePickerColorsSchema?", "null", "Colors of the picker — timePickerColors(...). Each color set replaces the matching color of TimePickerDefaults.colors(); the rest keep the default."),
        ShowroomProperty("pickerLayoutType", "LayoutType? (VERTICAL/HORIZONTAL)", "null", "Layout of the picker — verticalTimePickerLayout()/horizontalTimePickerLayout(). null keeps vertical."),
        ShowroomProperty("is24Hour", "Boolean?", "null", "false shows a 12-hour clock with an AM and PM choice. null keeps 24-hour."),
    ),
    triggers = "OnTimePickerOpen → OnTimeSelected (confirm pressed, ISO time string as incoming data) → OnTimePickerClose (always fires on any close path).",
    notes = "the confirmed time is always the ISO HH:mm string, whatever the format shown. The dialog's mode toggle button (clock to text input) is not carried. Only the two dismiss flags of DialogProperties are exposed, and the dialog keeps its platform-independent default width. Same client-side open/confirm/cancel handling as DatePicker; selectedTime produces no GetData/EvaluateData entry when null.",
)

private fun tileTextField() = ShowroomCatalogData(
    category = "Inputs",
    properties = listOf(
        ShowroomProperty("value", "String", "\"\"", "Current text content."),
        ShowroomProperty("enabled", "Boolean", "true", "Forwarded to the underlying composable."),
        ShowroomProperty("leadingIcon", "IconSchema?", "null", "Icon before the text — plain by default (see clickableLeadingIcon)."),
        ShowroomProperty("clickableLeadingIcon", "Boolean", "false", "When true, wraps leadingIcon in an IconButton that fires OnLeadingIconClick."),
        ShowroomProperty("trailingIcon", "IconSchema?", "null", "Icon after the text — plain by default (see clickableTrailingIcon)."),
        ShowroomProperty("clickableTrailingIcon", "Boolean", "true", "When true, wraps trailingIcon in an IconButton that fires OnTrailingIconClick."),
        ShowroomProperty("prefixText", "String?", "null", "Fixed text rendered inside the field, before the value."),
        ShowroomProperty("suffixText", "String?", "null", "Fixed text rendered inside the field, after the value."),
        ShowroomProperty("placeholder", "String?", "null", "Text shown when value is empty."),
        ShowroomProperty("label", "String?", "null", "Floating label."),
        ShowroomProperty("supportingText", "String?", "null", "Helper text shown below the field."),
        ShowroomProperty("minLines", "Int", "1", "Minimum number of lines reserved."),
        ShowroomProperty("maxLines", "Int", "Int.MAX_VALUE", "Maximum number of lines shown."),
        ShowroomProperty("kind", "Kind (FILLED/OUTLINED)", "outlinedTextField()", "Field variant."),
        ShowroomProperty("state", "State (NORMAL/ERROR)", "normalTextField()", "ERROR switches the field into Material's error styling."),
        ShowroomProperty("keyboardOptions", "KeyboardOptions?", "null", "Capitalization, keyboard type, IME action, autocorrect, show-on-focus — see helpers below."),
        ShowroomProperty("visualTransformation", "VisualTransformation?", "null", "None, Password (dots) via keyboardVisualTransformationPassword(), or Custom(mask) via keyboardVisualTransformationCustom(mask)."),
        ShowroomProperty("shape", "ShapeSchema?", "null", "Shape of the field container (and of the outline of an outlined field) — roundedCornerShape(...), cutCornerShape(...), themeShape(themeShapeMedium()), .... null keeps the default shape of the kind."),
        ShowroomProperty("colors", "TextFieldColorsSchema?", "null", "Text, container, cursor, indicator, icon, label, placeholder, prefix, suffix and supporting text colors per state — textFieldColors(...). Each color set replaces the matching color of the default colors; the rest keep the default."),
        ShowroomProperty("readOnly", "Boolean?", "null", "true stops the text from being edited while the field can still be focused and selected. null is false."),
        ShowroomProperty("color", "ColorSchema?", "null", "Color of the typed text, over the text color of colors."),
        ShowroomProperty("typography", "TypographySchema?", "null", "Base text style of the typed text. null keeps the ambient LocalTextStyle."),
        ShowroomProperty("fontSize", "Float?", "null", "Font size of the typed text, in sp, over the base style."),
        ShowroomProperty("fontStyle", "FontStyleSchema?", "null", "Font style (NORMAL/ITALIC) of the typed text, over the base style."),
        ShowroomProperty("fontWeight", "FontWeightSchema?", "null", "Font weight of the typed text, over the base style."),
        ShowroomProperty("fontFamily", "FontFamilySchema?", "null", "Font family of the typed text, over the base style."),
        ShowroomProperty("letterSpacing", "Float?", "null", "Letter spacing of the typed text, in sp, over the base style."),
        ShowroomProperty("textDecoration", "TextDecorationSchema?", "null", "Text decoration of the typed text, over the base style."),
        ShowroomProperty("textAlign", "TextAlignSchema?", "null", "Text alignment of the typed text, over the base style."),
        ShowroomProperty("lineHeight", "Float?", "null", "Line height of the typed text, in sp, over the base style."),
    ),
    triggers = "OnTextChanged (every keystroke where the text actually changes vs. value, new text as incoming data) — plus, depending on keyboardOptions.imeAction, exactly one of OnKeyboardDone/OnKeyboardGo/OnKeyboardNext/OnKeyboardPrevious/OnKeyboardSearch/OnKeyboardSend — plus OnLeadingIconClick/OnTrailingIconClick, only when the matching clickable*Icon flag is true.",
    notes = "the ten text style fields are the same fields, types and meaning as on SimpleText: typography is the base style and each other field replaces one property of it. There is no singleLine field — maxLines = 1 is the equivalent, and unlike Compose's singleLine the field limits the line count but does not scroll horizontally. The Compose keyboardActions are the OnKeyboard* triggers above. clickableTrailingIcon defaults to true while clickableLeadingIcon defaults to false — a real asymmetry, not an oversight (matches the common \"clear button on the right\" pattern). The renderer re-syncs its local cursor state whenever the server pushes a new value (e.g. via UpdateTiles), placing the caret at the end of the new text — editing a field the user is actively focused on can move their cursor. GetData/EvaluateData see no entry at all when value is empty, not an empty string.",
)

private fun tileDateRangePicker() = ShowroomCatalogData(
    category = "Inputs",
    properties = listOf(
        ShowroomProperty("startDate", "String?", "null", "Selected start, as an ISO yyyy-MM-dd date. Defaults to none."),
        ShowroomProperty("endDate", "String?", "null", "Selected end, as an ISO yyyy-MM-dd date. Defaults to none."),
        ShowroomProperty("displayMode", "DisplayMode?", "null", "Initial mode, pickerDateRangePickerMode or inputDateRangePickerMode. Defaults to the calendar."),
        ShowroomProperty("yearRange", "YearRange?", "null", "Years that can be chosen, built with dateRangePickerYearRange. Defaults to the Compose range."),
        ShowroomProperty("colors", "DatePickerColorsSchema?", "null", "Picker colors, built with datePickerColors. Defaults to the Compose colors."),
        ShowroomProperty("title", "String?", "null", "Replaces the default title. Defaults to the Compose title."),
        ShowroomProperty("headline", "String?", "null", "Replaces the default headline. Defaults to the Compose headline."),
        ShowroomProperty("showModeToggle", "Boolean?", "null", "false hides the calendar/fields toggle. Defaults to null, which shows it."),
    ),
    triggers = "OnDateRangeSelectedEventTrigger — fired every time the user changes the selection, never by a server update, carrying the list of start and end ISO dates as incoming data (the end null while it is not chosen).",
    notes = "startDate and endDate are ISO yyyy-MM-dd dates and both optional. A selection the calendar cannot show (a date that does not parse or is outside of yearRange, an end without a start or before it) shows as no selection, and fires nothing. The user's picks are kept in the client without a server round trip, and a server update of the dates replaces the selection. The tile exposes the selection under the key a data read asks for, as a list of the two dates (the end null while it is not chosen), and produces nothing while no start date is chosen. displayMode picks the calendar (DisplayMode.PICKER, the default) or the text fields (DisplayMode.INPUT) as the initial mode; yearRange limits the selectable years (the Compose default when null or when its end is before its start); colors is the same schema DatePicker.pickerColors uses; title and headline replace the default title and headline text; showModeToggle false hides the button that switches between calendar and fields (shown when null).",
)

private fun tileTimeInput() = ShowroomCatalogData(
    category = "Inputs",
    properties = listOf(
        ShowroomProperty("time", "String?", "null", "Time shown, as an ISO HH:mm string. Defaults to none (midnight)."),
        ShowroomProperty("is24Hour", "Boolean?", "null", "false shows the 12-hour form with AM/PM. Defaults to null, which is 24-hour."),
        ShowroomProperty("colors", "TimePickerColorsSchema?", "null", "Colors, built with timePickerColors. Defaults to the Compose colors."),
    ),
    triggers = "OnTimeSelectedEventTrigger — fired every time the user changes the time, never by a server update, carrying the time as an ISO HH:mm string as incoming data.",
    notes = "time is an ISO HH:mm time, optional (midnight when null or when it is not a time of the day, such as 25:70). The user's input is kept in the client without a server round trip, and a server update of time replaces it. The tile exposes the time under the key a data read asks for. is24Hour false shows the 12-hour form with an AM/PM selector (24-hour when null) and colors is the same schema TimePicker.pickerColors uses; left null it keeps the Compose default.",
)

private fun tileIcon() = ShowroomCatalogData(
    category = "Images & icons",
    properties = listOf(
        ShowroomProperty("icon", "IconSchema", "required", "Material Symbol name, color, size and style."),
        ShowroomProperty("badge", "tile block?", "null", "A tile (typically a Badge) drawn at the top end of the icon like a BadgedBox, overlapping it without enlarging the tile. A child tile: findable by id and updatable with UpdateTiles; only the last tile of the block is used."),
        ShowroomProperty("contentDescription", "String?", "null", "Text assistive technology reads for the icon. null leaves the icon without a description."),
    ),
    triggers = "OnClick (tapped) and OnLongPress (long pressed), each only when the tile declares an event for it. A tile with neither renders with no click target; set a content description when a tile is made tappable. No OnDisplay. Use IconButton for a tappable icon with the Material button styling.",
    notes = "style defaults to wrap-content on both axes.",
)

private fun tileImage() = ShowroomCatalogData(
    category = "Images & icons",
    properties = listOf(
        ShowroomProperty("resourceName", "String", "required", "Name looked up in the client's DrawableResourcesHolder."),
        ShowroomProperty("contentDescription", "String?", "null", "Accessibility description."),
        ShowroomProperty("contentScale", "ContentScale (CROP/FIT/FILL_HEIGHT/FILL_WIDTH/INSIDE/FILL_BOUNDS)", "imageFitContentScale()", "How the image scales to its bounds."),
        ShowroomProperty("alpha", "Float", "1.0f", "Opacity."),
        ShowroomProperty("alignment", "AlignmentSchema.TwoDimensional", "alignToCenter()", "Placement of the image within its bounds when the aspect ratio doesn't fill them."),
        ShowroomProperty("colorFilter", "ColorFilterSchema?", "null", "Filter applied to the pixels the image draws — tintColorFilter(color, blendMode) (null mode is SRC_IN: opaque pixels take the color), colorMatrixFilter(values) (exactly 20 values, a 4×5 matrix in row-major order) or lightingColorFilter(multiply, add). null draws the image unchanged."),
    ),
    triggers = "OnClick (tapped) and OnLongPress (long pressed), each only when the tile declares an event for it. A tile with neither renders with no click target; set a content description when a tile is made tappable.",
    notes = "use AsyncImage for images from the network or raw bytes — this tile can only show assets bundled with the client app.",
)

private fun tileAsyncImage() = ShowroomCatalogData(
    category = "Images & icons",
    properties = listOf(
        ShowroomProperty("model", "Model (Url(url)/ArrayOfBytes(byteArray)/Base64(base64))", "required", "Image source — urlImageModel(url), arrayOfBytesImageModel(bytes), base64ImageModel(base64)."),
        ShowroomProperty("contentDescription", "String?", "null", "Accessibility description."),
        ShowroomProperty("contentScale", "ContentScale (CROP/FIT/FILL_HEIGHT/FILL_WIDTH/INSIDE/FILL_BOUNDS)", "fitContentScale()", "How the image scales to its bounds."),
        ShowroomProperty("alpha", "Float", "1.0f", "Opacity."),
        ShowroomProperty("clipToBounds", "Boolean", "true", "Whether the image is clipped to its layout bounds."),
        ShowroomProperty("alignment", "AlignmentSchema.TwoDimensional", "alignToCenter()", "Placement within its bounds."),
        ShowroomProperty("colorFilter", "ColorFilterSchema?", "null", "Filter applied to the pixels the image draws — tintColorFilter(...), colorMatrixFilter(...) or lightingColorFilter(...), as on Image. null draws the image unchanged."),
        ShowroomProperty("filterQuality", "FilterQualitySchema?", "null", "Resampling quality when the image is drawn at another size — filterQualityNone()/filterQualityLow()/filterQualityMedium()/filterQualityHigh(). null keeps the Coil default, low."),
        ShowroomProperty("placeholder", "PainterSchema?", "null", "Drawn while the image loads — resourcePainter(name) (a drawable of the client, as Image looks it up) or colorPainter(color). null draws nothing."),
        ShowroomProperty("error", "PainterSchema?", "null", "Drawn when loading fails; OnAsyncImageLoadFailure still fires. null draws nothing."),
        ShowroomProperty("fallback", "PainterSchema?", "null", "Drawn when the model is empty (a blank URL, no bytes, a blank base64 string). null uses error, as Coil does."),
    ),
    triggers = "OnAsyncImageLoadStart (Coil enters loading state), OnAsyncImageLoadSuccess (decoded and drawn), OnAsyncImageLoadFailure (load failed) — all three can fire more than once over the tile's lifetime, including on every reload triggered by model changing. Also OnClick (tapped) and OnLongPress (long pressed).",
    notes = "fires no OnDisplay. OnClick and OnLongPress are fired only when the tile declares an event for them. A tile with neither renders with no click target; set a content description when a tile is made tappable. A resource painter naming a drawable the client does not have draws nothing and does not fail. An empty model reaches Coil as no data, so fallback (or error) is drawn and the failure trigger fires. A base64 string that is not valid (a data: prefix or a line break included) is a load that fails: error is drawn and the failure trigger fires. A painter that changes while it is shown is drawn again without another load.",
)

private fun tileAdaptiveVisibility() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "required", "The children, composed only when both breakpoints are satisfied."),
        ShowroomProperty("widthVisibility", "WidthVisibility (VisibleFrom(bp)/VisibleUntil(bp), bp ∈ Compact/Medium/Expanded/Large/ExtraLarge)", "widthVisibleUntilExtraLarge()", "Width condition — VisibleFrom satisfied above the breakpoint (exclusive); VisibleUntil satisfied at or below it (inclusive)."),
        ShowroomProperty("heightVisibility", "HeightVisibility (same shape, bp ∈ Compact/Medium/Expanded — 3 levels, not 5)", "heightVisibleUntilExpanded()", "Height condition, same semantics as width."),
    ),
    triggers = "OnDisplay (always, once, regardless of whether the breakpoints are satisfied), OnWidthBreakpointSatisfied/OnWidthBreakpointNotSatisfied (on first composition and every width change), OnHeightBreakpointSatisfied/OnHeightBreakpointNotSatisfied (same, for height).",
    notes = "width and height conditions are evaluated independently — one can report satisfied while the other reports not satisfied, and in that case the children still stay hidden. Width has 5 breakpoint levels, height only 3 — a real asymmetry in the schema. When both conditions hold, children are hosted in a Box carrying this tile's style/visibility.",
)

private fun tileBox() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "{} (empty)", "Stacked children."),
        ShowroomProperty("alignment", "AlignmentSchema.TwoDimensional", "alignToTopStart()", "Placement applied to every child."),
    ),
    triggers = "OnDisplay (always), OnClick/OnLongPress (only if the matching event is declared on this tile — otherwise the box isn't made interactive at all).",
    notes = "never scrollable. Its children get only the Box scope: style { align(...) } and style { matchParentSize() } work, weight and the other column/row instructions are ignored. propagateMinConstraints is not carried: every tile's size resets minimum constraints, so a child could never observe it.",
)

private fun tileCard() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "required", "Children, stacked vertically."),
        ShowroomProperty("kind", "Kind (DEFAULT/ELEVATED/OUTLINED)", "defaultCard()", "Visual variant — defaultCard()/elevatedCard()/outlinedCard()."),
        ShowroomProperty("shape", "ShapeSchema?", "null", "Shape of the card, any shape helper (roundedCornerShape(...), cutCornerShape(...), themeShape(...)). null keeps the shape of the kind."),
        ShowroomProperty("colors", "CardColorsSchema?", "null", "cardColors(containerColor, contentColor, disabledContainerColor, disabledContentColor), applied over the defaults of the kind; a color left out keeps its default."),
        ShowroomProperty("elevation", "CardElevationSchema?", "null", "cardElevation(defaultElevation, pressedElevation, focusedElevation, hoveredElevation, draggedElevation, disabledElevation), applied over the defaults of the kind; a state left out keeps its default."),
        ShowroomProperty("border", "BorderStrokeSchema?", "null", "borderStroke(color, thickness) along the card's shape. The outlined kind draws it instead of its default outline, the default kind draws it when set, the elevated kind ignores it. Not style { border(...) }, which wraps the whole tile box."),
        ShowroomProperty("enabled", "Boolean?", "null (true)", "false turns the click of a card that declares OnClick or OnLongPress off and applies the disabled colors and elevation; no effect on a card with no event."),
    ),
    triggers = "OnDisplay (always), OnClick and OnLongPress (each only if declared).",
    notes = "the card is clickable only when it declares an event. With no event it is a plain card (no ripple, click action or button role); with OnClick it is the clickable Card; with OnLongPress it is a plain card whose surface also reacts to a long press, clipped to its shape (so the shadow of an elevated card is clipped too), and a tap does nothing unless OnClick is declared as well. Changed in 2.0.0: every card used to be clickable even with no event. Its children get only the Column scope, so weightVertically works.",
)

private fun tileSurface() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "required", "Children, stacked like in a Box."),
        ShowroomProperty("shape", "ShapeSchema?", "null (a rectangle)", "Shape of the surface, any shape helper (roundedCornerShape(...), cutCornerShape(...), themeShape(...))."),
        ShowroomProperty("color", "ColorSchema?", "null (the theme surface color)", "Color of the surface."),
        ShowroomProperty("contentColor", "ColorSchema?", "null (the color that contrasts with color)", "Color children that use the ambient content color (text and icons with no color of their own) draw with."),
        ShowroomProperty("tonalElevation", "ElevationSchema?", "null (none)", "elevation(...) that tints color by the elevation's amount."),
        ShowroomProperty("shadowElevation", "ElevationSchema?", "null (none)", "elevation(...) of the shadow drawn along the shape."),
        ShowroomProperty("border", "BorderStrokeSchema?", "null", "borderStroke(color, thickness) along the surface's shape."),
        ShowroomProperty("enabled", "Boolean?", "null (true)", "false turns off the reaction of a clickable, selectable or toggleable surface; no effect on a plain one."),
        ShowroomProperty("selected", "Boolean?", "null", "Makes the surface selectable and sets its selected state."),
        ShowroomProperty("checked", "Boolean?", "null", "Makes the surface toggleable and sets its checked state; wins over selected."),
    ),
    triggers = "OnClick (a clickable or selectable surface, only if declared), OnCheck, OnUncheck and OnCheckChanged (a toggleable surface). A plain surface fires none, and OnDisplay is not fired.",
    notes = "the mode comes from what the tile declares: plain with no OnClick event and neither selected nor checked; clickable with an OnClick event; selectable with selected; toggleable with checked, which wins over selected. A toggleable surface flips checked by itself on a tap, keeping it as state. With checked set, the tile exposes it under the key a data read asks for, so GetData and EvaluateData can read it; without it, it exposes nothing. A selectable surface does not change its own look: drive the selection with UpdateTiles. Unlike the Compose Surface, the children are not forced to fill it: they keep their own size and use align like in a Box.",
)

private fun tileColumn() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "required", "Children, stacked vertically."),
        ShowroomProperty("filterChildrenByTerm", "String?", "null", "When set, only renders children whose searchableTerms contain this term (case-insensitive substring); children without searchableTerms are filtered out."),
        ShowroomProperty("arrangement", "ArrangementSchema.Vertical", "arrangeVerticallyToTop()", "Spacing between children along the main axis."),
        ShowroomProperty("alignment", "AlignmentSchema.Horizontal", "alignHorizontallyToStart()", "Cross-axis alignment. Breaking in 2.0.0: the centered value's wire name is now center_horizontally (was center); a payload from an older server that centers a Column no longer decodes."),
        ShowroomProperty("scrollable", "Boolean", "false", "Whether the column can be scrolled vertically."),
    ),
    triggers = "OnDisplay (always), OnClick/OnLongPress (only if declared), OnScrolled (fires when scroll direction changes, so once however long the scroll is — ScrollDirection.Bottom forward, ScrollDirection.Top backward; only meaningful when scrollable is true).",
    notes = "its children get only the Column scope, so weightVertically works and weightHorizontally is ignored. A scroll command waits for the tiles added or removed just before it in the same chain. Also listens on the screen broadcast channel for programmatic scroll-to-top/bottom/offset commands addressed to its id — the offset variant is a pixel offset, not an item index (contrast with LazyColumn, below).",
)

private fun tileLazyColumn() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "required", "Children, virtualized."),
        ShowroomProperty("filterChildrenByTerm", "String?", "null", "Same substring filter as Column."),
        ShowroomProperty("arrangement", "ArrangementSchema.Vertical", "arrangeVerticallyToTop()", "Spacing between items."),
        ShowroomProperty("alignment", "AlignmentSchema.Horizontal", "alignHorizontallyToStart()", "Cross-axis alignment. Breaking in 2.0.0: the centered value's wire name is now center_horizontally (was center); a payload from an older server that centers a Column no longer decodes."),
        ShowroomProperty("scrollThreshold", "Int?", "null", "Infinite-scroll pagination guard: how many items from the end count as \"near the end\". See Notes."),
        ShowroomProperty("considerLoadingItemAtEndOnThresholdReached", "Boolean", "true", "Requires the list to have grown by more than one item to re-fire the threshold trigger, accounting for a trailing loading placeholder."),
        ShowroomProperty("contentPadding", "PaddingSchema?", "null", "Padding around the items inside the list, on its four sides in dp; the first and last item can scroll clear of it. null is no padding."),
        ShowroomProperty("reverseLayout", "Boolean?", "null (false)", "true lays the items out from the bottom: the list still starts at the first item, which sits at the bottom."),
        ShowroomProperty("userScrollEnabled", "Boolean?", "null (true)", "false stops scrolling by touch or wheel; the scroll commands addressed to this tile's id still work."),
        ShowroomProperty("displayScrollbar", "Boolean", "false", "Draws a vertical scrollbar on the trailing edge — honoured on every platform, typically useful on desktop/web."),
    ),
    triggers = "OnDisplay (always), OnClick and OnLongPress (each only if declared), OnScrolled (ScrollDirection.Bottom/Top, when the direction changes), OnScrollThresholdReached (only when scrollThreshold is set — fires at most once per item count, see Notes).",
    notes = "its items get only the lazy item scope: a weight means that fraction of the list (fillParentMaxHeight), not a share of what is left. The list itself obeys its style in its parent like any tile (weightVertically, align, matchParentSize, zIndex), and the scrollbar follows its margin and visibility.\n\nA scroll command waits for the tiles added or removed just before it in the same chain. Scrolling to the bottom shows the end of the last item even when it is taller than the list. Programmatic scroll-to-item commands take a child index, not a pixel offset (contrast with the non-lazy Column).\n\nOnScrollThresholdReached fires when the end comes within scrollThreshold items, and again each time the list grows while it stays that close, so pages too short to fill the list keep asking for the next one. It never repeats a failed page by itself: after the loading placeholder leaves without a page, it fires when the user scrolls away from the end and back. Cutting the list by two items or more starts it over. A scrollThreshold changed by the server takes effect at once.\n\nFor pagination via scrollThreshold, give the list a bounded height: a fixed one, fillVertically(), or weightVertically(1f) inside a Column. With a wrapped height inside a scrollable parent every item is laid out at once and it never scrolls. See skill/mosaic-server/SKILL.md §9 for the full pagination recipe.",
)

private fun tileLazyRow() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "required", "Children, virtualized."),
        ShowroomProperty("filterChildrenByTerm", "String?", "null", "Same substring filter."),
        ShowroomProperty("arrangement", "ArrangementSchema.Horizontal", "arrangeHorizontallyToStart()", "Spacing between items."),
        ShowroomProperty("alignment", "AlignmentSchema.Vertical", "alignVerticallyToTop()", "Cross-axis alignment. Breaking in 2.0.0: the centered value's wire name is now center_vertically (was center); a payload from an older server that centers a Row no longer decodes."),
        ShowroomProperty("scrollThreshold", "Int?", "null", "Same pagination guard as LazyColumn."),
        ShowroomProperty("considerLoadingItemAtEndOnThresholdReached", "Boolean", "true", "Same as LazyColumn."),
        ShowroomProperty("contentPadding", "PaddingSchema?", "null", "Padding around the items inside the list, on its four sides in dp; the first and last item can scroll clear of it. null is no padding."),
        ShowroomProperty("reverseLayout", "Boolean?", "null (false)", "true lays the items out from the end: the list still starts at the first item, which sits at the end."),
        ShowroomProperty("userScrollEnabled", "Boolean?", "null (true)", "false stops scrolling by touch or wheel; the scroll commands addressed to this tile's id still work."),
        ShowroomProperty("displayScrollbar", "Boolean", "false", "Draws a horizontal scrollbar along the bottom edge."),
    ),
    triggers = "OnDisplay, OnClick and OnLongPress (each only if declared), OnScrolled (ScrollDirection.End/Start, when the direction changes), OnScrollThresholdReached (same semantics as LazyColumn).",
    notes = "its items get only the lazy item scope: a weight means that fraction of the list (fillParentMaxWidth), not a share of what is left. The list itself obeys its style in its parent like any tile (weightHorizontally, align, matchParentSize, zIndex), and the scrollbar follows its margin and visibility.\n\nA scroll command waits for the tiles added or removed just before it in the same chain. Scrolling to the end shows the end of the last item even when it is wider than the list. Scroll-to-item commands take a child index.\n\nscrollThreshold behaves as in LazyColumn. For pagination, give the list a bounded width: a fixed one, fillHorizontally(), or weightHorizontally(1f) inside a Row. See skill/mosaic-server/SKILL.md §9 for the full pagination recipe.",
)

private fun tileRow() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "required", "Children, laid out horizontally."),
        ShowroomProperty("filterChildrenByTerm", "String?", "null", "Same substring filter as Column."),
        ShowroomProperty("arrangement", "ArrangementSchema.Horizontal", "arrangeHorizontallyToStart()", "Spacing between children."),
        ShowroomProperty("alignment", "AlignmentSchema.Vertical", "alignVerticallyToTop()", "Cross-axis alignment. Breaking in 2.0.0: the centered value's wire name is now center_vertically (was center); a payload from an older server that centers a Row no longer decodes."),
        ShowroomProperty("scrollable", "Boolean", "false", "Whether the row can be scrolled horizontally."),
    ),
    triggers = "OnDisplay, OnClick/OnLongPress (only if declared), OnScrolled (ScrollDirection.End/Start, when the direction changes; only meaningful when scrollable is true).",
    notes = "its children get only the Row scope, so weightHorizontally works and weightVertically is ignored. A scroll command waits for the tiles added or removed just before it in the same chain. Scroll-to-offset commands are a pixel offset, same as Column.",
)

private fun tileSelectionContainer() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "{} (empty)", "Children whose text becomes selectable."),
    ),
    triggers = "none — not even OnDisplay. events declared on this tile are never fired; wire events on the children instead.",
    notes = "its children get no parent scope (weight, align and matchParentSize are ignored) and are stacked, put a Column/Row inside for a specific arrangement. When style gives this tile a size, every child is stretched to at least that size.",
)

private fun tileShimmer() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "required", "The placeholder shapes to shimmer over."),
    ),
    triggers = "OnDisplay — always, once.",
    notes = "the shimmer is purely visual — children stay interactive, so build the placeholder out of non-clickable tiles to avoid confusing taps. The tile itself is never clickable; children are stacked and get only the Box scope, so align and matchParentSize work.",
)

private fun tileCarousel() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "required", "One child per carousel item."),
        ShowroomProperty("type", "CarouselTypeSchema — multiBrowse(preferredItemWidth, minSmallItemWidth?, maxSmallItemWidth?) or uncontained(itemWidth)", "required", "Layout strategy — see above."),
        ShowroomProperty("itemSpacing", "Int", "0", "Gap between items, dp."),
        ShowroomProperty("contentPadding", "Int", "0", "Horizontal padding around the carousel content, dp (horizontal only)."),
        ShowroomProperty("userScrollEnabled", "Boolean", "true", "Whether the user can swipe manually."),
    ),
    triggers = "OnDisplay (always), OnPageChanged (fires once per matching direction when the current item changes — Direction.Any always, Direction.Start/Direction.End when landing on the first/last item, Direction.Index(item) for the new index; the initial item doesn't fire; carries the new item index as incomingData), and OnLongPress (long pressed, only if declared; the tile fires no OnClick).",
    notes = "shares its scroll-control broadcast channel with Pager — the same ScrollColumnTile/ScrollPagerTile-style commands addressed to this tile's id drive it (begin/end/next/previous, clamped to the valid range, so requesting past the ends is a no-op). Its children get no parent scope: weight, align and matchParentSize are ignored in them. A scroll command waits for the tiles added or removed just before it in the same chain.",
)

private fun tileFlexBox() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "required", "Children, laid out with flexbox rules."),
        ShowroomProperty("filterChildrenByTerm", "String?", "null", "Same substring filter as Column."),
        ShowroomProperty("direction", "FlexDirectionSchema (Row/RowReverse/Column/ColumnReverse)", "flexDirectionRow()", "Main axis and its reversal."),
        ShowroomProperty("justifyContent", "FlexJustifyContentSchema (Start/Center/End/SpaceBetween/SpaceAround/SpaceEvenly)", "flexJustifyStart()", "Distribution along the main axis."),
        ShowroomProperty("alignItems", "FlexAlignItemsSchema (Start/End/Center/Stretch/Baseline)", "flexAlignItemsStart()", "Cross-axis alignment within a line."),
        ShowroomProperty("alignContent", "FlexAlignContentSchema (Start/End/Center/Stretch/SpaceBetween/SpaceAround)", "flexAlignContentStart()", "Distribution of the lines themselves — only takes effect when wrap allows multiple lines."),
        ShowroomProperty("wrap", "FlexWrapSchema (NoWrap/Wrap/WrapReverse)", "flexNoWrap()", "Whether items wrap onto new lines."),
        ShowroomProperty("columnGap", "Int", "0", "Column gap, dp."),
        ShowroomProperty("rowGap", "Int", "0", "Row gap, dp."),
    ),
    triggers = "OnDisplay (always), OnClick and OnLongPress (each only if declared).",
    notes = "its children get only the FlexBox scope (grow, shrink, basis, align-self, order). A child that measures its content lazily (LazyColumn, LazyRow, the lazy grids, pagers, carousels) can't take a flexHorizontally width: Compose asks it for an intrinsic size it can't give, and the screen fails. Give it a fixed or filling width. Never scrollable, every child composed eagerly.",
)

private fun tileFlowRow() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "required", "Children, wrapped across lines as needed."),
        ShowroomProperty("filterChildrenByTerm", "String?", "null", "Same substring filter as Column."),
        ShowroomProperty("horizontalArrangement", "ArrangementSchema.Horizontal", "arrangeHorizontallyToStart()", "Spacing between items within a line."),
        ShowroomProperty("verticalArrangement", "ArrangementSchema.Vertical", "arrangeVerticallyToTop()", "Spacing between the lines themselves."),
        ShowroomProperty("maxItemsInEachRow", "Int", "Int.MAX_VALUE", "Caps how many children a single line may hold."),
        ShowroomProperty("itemVerticalAlignment", "AlignmentSchema.Vertical?", "null (top)", "Vertical alignment of each item within its line, alignVerticallyTo…()."),
        ShowroomProperty("maxLines", "Int?", "null (unbounded)", "Maximum number of lines; items that do not fit are not laid out."),
        ShowroomProperty("overflow", "FlowOverflowSchema?", "null (clip)", "What happens to the items beyond maxLines: flowOverflowClip() or flowOverflowVisible() (keeps the clipped items drawn). The Compose expand indicators are not carried: they need a run-time item count."),
    ),
    triggers = "OnDisplay (always), OnClick and OnLongPress (each only if declared).",
    notes = "its children get only the FlowRow scope (weightHorizontally and fillRowVertically). Never scrollable, every child composed eagerly. Stable (not experimental), unlike FlexBox/Grid.",
)

private fun tileGrid() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "required", "Children, placed onto the grid."),
        ShowroomProperty("filterChildrenByTerm", "String?", "null", "Same substring filter as Column."),
        ShowroomProperty("columns", "List<GridTrackSchema>", "required", "Column tracks — gridColumnFixed(dp), gridColumnFraction(f), gridColumnFlexible(fr), gridColumnAuto(), gridColumnMaxContent(), gridColumnMinContent()."),
        ShowroomProperty("rows", "List<GridTrackSchema>", "required (builder), empty allowed in schema", "Row tracks — same helpers with gridRow* prefix. Empty derives row tracks implicitly."),
        ShowroomProperty("columnGap", "Int", "0", "Column gap, dp."),
        ShowroomProperty("rowGap", "Int", "0", "Row gap, dp."),
        ShowroomProperty("flow", "GridFlowSchema (Row/Column)", "flowGridThroughRows()", "Whether children are placed row-first or column-first."),
    ),
    triggers = "OnDisplay (always), OnClick/OnLongPress (only if declared).",
    notes = "the DSL function's rows parameter has no default, even though the underlying schema defaults it to an empty list — pass rows = emptyList() explicitly to get the \"derive row tracks implicitly\" behavior via the DSL. Its children get only the Grid scope (spanHorizontally and spanVertically, alone or together). Never scrollable, every child composed eagerly.",
)

private fun tileLazyTiles() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("url", "String", "required", "Endpoint fetched to load the real content."),
        ShowroomProperty("method", "HttpMethod", "httpGet()", "HTTP method used for the fetch."),
        ShowroomProperty("body", "AnySerializable?", "null", "Request body."),
        ShowroomProperty("headers", "Map<String, String>?", "null", "Request headers."),
        ShowroomProperty("failureTiles", "List<TileSchema>", "{} (empty)", "Rendered when the fetch or decode fails."),
        ShowroomProperty("placeholderTiles", "List<TileSchema>", "{} (empty)", "Rendered while the fetch is in flight."),
    ),
    triggers = "OnDisplay (always), OnLoadTilesStart (right before the request), then exactly one of OnLoadTilesSuccess (response received and decoded) or OnLoadTilesFailure (transport or decode error — the Throwable is the incoming data).",
    notes = "the expected response is a JSON array of tile schemas, replacing placeholderTiles/failureTiles once loaded. The fetch fires once, on the IO dispatcher, via a single-shot effect — since it bypasses the event pipeline entirely, it's not affected by event chaining and there's no trigger to hook the request itself to. Reloading is done remotely via the ReloadLazyTiles event, targeting this tile's id. OnLoadTilesSuccess and OnLoadTilesFailure fire once the result is on the screen: an event chained to the first can already update the loaded tiles, and a ReloadLazyTiles chained to the second asks again. Leaving the screen while loading is not a failure. Children are laid out in a plain Column that is never scrollable, and weightVertically works in them.",
)

private fun tilePager() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "required", "One child per page."),
        ShowroomProperty("pageSize", "PageSizeSchema (Fill/Fixed(dp))", "pageFill()", "Full-width pages or a fixed width — pageFill()/pageFixed(dp)."),
        ShowroomProperty("pageSpacing", "Int", "0", "Gap between pages, dp."),
        ShowroomProperty("contentPadding", "Int", "0", "Horizontal padding around the pager content, dp (horizontal only, unlike the four-sided contentPadding of LazyColumn/LazyRow)."),
        ShowroomProperty("beyondViewportPageCount", "Int", "0", "How many off-screen pages stay composed."),
        ShowroomProperty("verticalAlignment", "AlignmentSchema.Vertical?", "null (centered)", "Vertical alignment of a page shorter than the pager, alignVerticallyTo…()."),
        ShowroomProperty("userScrollEnabled", "Boolean?", "null (true)", "false stops swiping; the page commands addressed to this tile's id still work."),
        ShowroomProperty("reverseLayout", "Boolean?", "null (false)", "true lays the pages out from the end: the pager still starts at the first page, and the next one comes from the other side."),
    ),
    triggers = "OnDisplay (always), OnPageChanged (fires once per matching direction on every settled page change — Direction.Any always, Direction.Start/End on first/last page, Direction.Index(page) for the new index; the initial page doesn't fire; carries the new page index as incomingData. Wiring several directions means several chains run for the same page change), and OnLongPress (long pressed, only if declared; the tile fires no OnClick).",
    notes = "horizontal only. Same scroll-control broadcast mechanism as Carousel (begin/end/next/previous, clamped to valid range). Its children get no parent scope: weight, align and matchParentSize are ignored in them. A scroll command waits for the tiles added or removed just before it in the same chain.",
)

private fun tilePullToRefresh() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "required", "Content wrapped by the pull gesture — put a scrollable tile inside for the gesture to feel natural."),
        ShowroomProperty("isRefreshing", "Boolean", "false", "Whether the refresh indicator is currently shown."),
        ShowroomProperty("enabled", "Boolean?", "null (true)", "false turns the pull gesture off, so OnPull never fires."),
        ShowroomProperty("threshold", "Int?", "null (Material 3 default)", "Distance in dp the indicator must be pulled before the refresh starts; the finger moves about twice that."),
        ShowroomProperty("contentAlignment", "AlignmentSchema.TwoDimensional?", "null (top start)", "Alignment of tiles inside the container, alignTo…()."),
        ShowroomProperty("indicator", "TileSchema? (a tile block)", "null (default spinner)", "Tile drawn at the top center instead of the default spinner, only while refreshing. It gets no pull progress, so use a static or self-animated tile. Only the last tile of the block is used."),
    ),
    triggers = "OnDisplay (always), OnPull (fired when the user completes a pull gesture — hook the refresh work to this).",
    notes = "pulling sets isRefreshing = true locally, immediately, with no server round trip — but nothing turns it back off automatically. The server must chain a StopRefreshing event pointing at this tile's id onto both the success and the failure branch of the refresh flow, or the indicator spins forever. Children are stacked and get only the Box scope, so align and matchParentSize work.",
)

private fun tileVerticalPager() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "required", "Declares the pages, one child tile each."),
        ShowroomProperty("pageSize", "PagerTileSchema.PageSizeSchema", "PagerTileSchema.PageSizeSchema.Fill", "Page extent along the scroll axis, pageFill (default) or pageFixed in dp."),
        ShowroomProperty("pageSpacing", "Int", "0", "Gap between pages in dp. Defaults to 0."),
        ShowroomProperty("contentPadding", "Int", "0", "Vertical padding around the pages in dp. Defaults to 0."),
        ShowroomProperty("beyondViewportPageCount", "Int", "0", "Off-screen pages kept composed. Defaults to 0."),
        ShowroomProperty("horizontalAlignment", "AlignmentSchema.Horizontal?", "null", "Aligns narrower pages along the cross axis. Defaults to null, which centers them."),
        ShowroomProperty("userScrollEnabled", "Boolean?", "null", "false stops swiping. Defaults to null, which is true."),
        ShowroomProperty("reverseLayout", "Boolean?", "null", "true lays pages out from the end. Defaults to null, which is false."),
    ),
    triggers = "OnDisplayEventTrigger — fired once when the tile enters composition (keyed by tile id). OnPageChangedEventTrigger — fired whenever the settled current page changes (the initial page is skipped), once per direction the new page matches, exactly as Pager does: Direction.Any always, Direction.Start on the first page, Direction.End on the last page and Direction.Index(page) for the new index. OnLongPressEventTrigger — fired when the pager is long-pressed, but only if an OnLongPress event is declared on this tile. The tile fires no OnClick: a plain tap passes through.",
    notes = "horizontalAlignment aligns pages narrower than the pager along its cross axis (Alignment.CenterHorizontally when null). userScrollEnabled false stops the user from swiping it while the page commands addressed to its id still work (true when null). reverseLayout lays the pages out from the end; the pager still starts at the first page (false when null). the tile reacts to the same scroll-to-begin, scroll-to-end, next-page and previous-page commands addressed to its id as Pager, each optionally animated, with the page clamped to the valid range.",
)

private fun tileLazyVerticalGrid() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "required", "Declares the children, one cell each."),
        ShowroomProperty("columns", "GridCellsSchema", "required", "How the cross axis is divided; use fixedGridCells, adaptiveGridCells or fixedSizeGridCells."),
        ShowroomProperty("filterChildrenByTerm", "String?", "null", "Term used to filter tiles by their own searchableTerms. Defaults to none (no filtering)."),
        ShowroomProperty("contentPadding", "PaddingSchema?", "null", "Padding around the content. Defaults to none."),
        ShowroomProperty("verticalSpacing", "Int?", "null", "Vertical gap between cells in dp. Defaults to none."),
        ShowroomProperty("horizontalSpacing", "Int?", "null", "Horizontal gap between cells in dp. Defaults to none."),
        ShowroomProperty("reverseLayout", "Boolean?", "null", "true lays items out from the end. Defaults to null, which is false."),
        ShowroomProperty("userScrollEnabled", "Boolean?", "null", "false stops scrolling. Defaults to null, which is true."),
    ),
    triggers = "OnDisplayEventTrigger — fired once when the tile enters composition (keyed by tile id). OnClickEventTrigger — fired when the grid itself is tapped, but only if an OnClick event is declared on this tile. OnLongPressEventTrigger — fired when the grid is long-pressed, but only if an OnLongPress event is declared on this tile.",
    notes = "contentPadding pads the content, verticalSpacing and horizontalSpacing are the gaps between cells in dp (none when null), reverseLayout lays the items out from the end, where they stay when they do not fill the grid (false when null) and userScrollEnabled false stops the user from scrolling it (true when null). when filterChildrenByTerm is set, only children whose own searchableTerms contain it (case-insensitive) are shown; a child without searchableTerms is hidden while the filter is active. unlike LazyColumn and LazyRow, the grids have no scroll threshold, scroll direction triggers or scroll commands: Mosaic's pagination helpers observe a LazyListState, which grids do not have.",
)

private fun tileLazyHorizontalGrid() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "required", "Declares the children, one cell each."),
        ShowroomProperty("rows", "GridCellsSchema", "required", "How the cross axis is divided; use fixedGridCells, adaptiveGridCells or fixedSizeGridCells."),
        ShowroomProperty("filterChildrenByTerm", "String?", "null", "Term used to filter tiles by their own searchableTerms. Defaults to none (no filtering)."),
        ShowroomProperty("contentPadding", "PaddingSchema?", "null", "Padding around the content. Defaults to none."),
        ShowroomProperty("verticalSpacing", "Int?", "null", "Vertical gap between cells in dp. Defaults to none."),
        ShowroomProperty("horizontalSpacing", "Int?", "null", "Horizontal gap between cells in dp. Defaults to none."),
        ShowroomProperty("reverseLayout", "Boolean?", "null", "true lays items out from the end. Defaults to null, which is false."),
        ShowroomProperty("userScrollEnabled", "Boolean?", "null", "false stops scrolling. Defaults to null, which is true."),
    ),
    triggers = "OnDisplayEventTrigger — fired once when the tile enters composition (keyed by tile id). OnClickEventTrigger — fired when the grid itself is tapped, but only if an OnClick event is declared on this tile. OnLongPressEventTrigger — fired when the grid is long-pressed, but only if an OnLongPress event is declared on this tile.",
    notes = "contentPadding pads the content, verticalSpacing and horizontalSpacing are the gaps between cells in dp (none when null), reverseLayout lays the items out from the end, where they stay when they do not fill the grid (false when null) and userScrollEnabled false stops the user from scrolling it (true when null). when filterChildrenByTerm is set, only children whose own searchableTerms contain it (case-insensitive) are shown; a child without searchableTerms is hidden while the filter is active. unlike LazyColumn and LazyRow, the grids have no scroll threshold, scroll direction triggers or scroll commands: Mosaic's pagination helpers observe a LazyListState, which grids do not have.",
)

private fun tileLazyVerticalStaggeredGrid() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "required", "Declares the children, one cell each."),
        ShowroomProperty("columns", "GridCellsSchema", "required", "How the cross axis is divided; use fixedGridCells, adaptiveGridCells or fixedSizeGridCells."),
        ShowroomProperty("filterChildrenByTerm", "String?", "null", "Term used to filter tiles by their own searchableTerms. Defaults to none (no filtering)."),
        ShowroomProperty("contentPadding", "PaddingSchema?", "null", "Padding around the content. Defaults to none."),
        ShowroomProperty("verticalSpacing", "Int?", "null", "Vertical gap between cells in dp. Defaults to none."),
        ShowroomProperty("horizontalSpacing", "Int?", "null", "Horizontal gap between cells in dp. Defaults to none."),
        ShowroomProperty("reverseLayout", "Boolean?", "null", "true lays items out from the end. Defaults to null, which is false."),
        ShowroomProperty("userScrollEnabled", "Boolean?", "null", "false stops scrolling. Defaults to null, which is true."),
    ),
    triggers = "OnDisplayEventTrigger — fired once when the tile enters composition (keyed by tile id). OnClickEventTrigger — fired when the grid itself is tapped, but only if an OnClick event is declared on this tile. OnLongPressEventTrigger — fired when the grid is long-pressed, but only if an OnLongPress event is declared on this tile.",
    notes = "contentPadding pads the content, verticalSpacing and horizontalSpacing are the gaps between cells in dp (none when null), reverseLayout lays the items out from the end, where they stay when they do not fill the grid (false when null) and userScrollEnabled false stops the user from scrolling it (true when null). when filterChildrenByTerm is set, only children whose own searchableTerms contain it (case-insensitive) are shown; a child without searchableTerms is hidden while the filter is active. unlike LazyColumn and LazyRow, the grids have no scroll threshold, scroll direction triggers or scroll commands: Mosaic's pagination helpers observe a LazyListState, which grids do not have.",
)

private fun tileLazyHorizontalStaggeredGrid() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "required", "Declares the children, one cell each."),
        ShowroomProperty("rows", "GridCellsSchema", "required", "How the cross axis is divided; use fixedGridCells, adaptiveGridCells or fixedSizeGridCells."),
        ShowroomProperty("filterChildrenByTerm", "String?", "null", "Term used to filter tiles by their own searchableTerms. Defaults to none (no filtering)."),
        ShowroomProperty("contentPadding", "PaddingSchema?", "null", "Padding around the content. Defaults to none."),
        ShowroomProperty("verticalSpacing", "Int?", "null", "Vertical gap between cells in dp. Defaults to none."),
        ShowroomProperty("horizontalSpacing", "Int?", "null", "Horizontal gap between cells in dp. Defaults to none."),
        ShowroomProperty("reverseLayout", "Boolean?", "null", "true lays items out from the end. Defaults to null, which is false."),
        ShowroomProperty("userScrollEnabled", "Boolean?", "null", "false stops scrolling. Defaults to null, which is true."),
    ),
    triggers = "OnDisplayEventTrigger — fired once when the tile enters composition (keyed by tile id). OnClickEventTrigger — fired when the grid itself is tapped, but only if an OnClick event is declared on this tile. OnLongPressEventTrigger — fired when the grid is long-pressed, but only if an OnLongPress event is declared on this tile.",
    notes = "contentPadding pads the content, verticalSpacing and horizontalSpacing are the gaps between cells in dp (none when null), reverseLayout lays the items out from the end, where they stay when they do not fill the grid (false when null) and userScrollEnabled false stops the user from scrolling it (true when null). when filterChildrenByTerm is set, only children whose own searchableTerms contain it (case-insensitive) are shown; a child without searchableTerms is hidden while the filter is active. unlike LazyColumn and LazyRow, the grids have no scroll threshold, scroll direction triggers or scroll commands: Mosaic's pagination helpers observe a LazyListState, which grids do not have.",
)

private fun tileHorizontalCenteredHeroCarousel() = ShowroomCatalogData(
    category = "Containers & layout",
    properties = listOf(
        ShowroomProperty("tiles", "List<TileSchema>", "required", "Declares the items, one child tile each."),
        ShowroomProperty("maxItemWidth", "Int?", "null", "Cap on the width of the focused item in dp. Defaults to none."),
        ShowroomProperty("itemSpacing", "Int", "0", "Gap between items in dp. Defaults to 0."),
        ShowroomProperty("contentPadding", "Int", "0", "Horizontal padding around the items in dp. Defaults to 0."),
        ShowroomProperty("userScrollEnabled", "Boolean", "true", "false stops manual swiping. Defaults to true."),
        ShowroomProperty("minSmallItemWidth", "Int?", "null", "Lower bound of the side items' width in dp. Defaults to the Compose default."),
        ShowroomProperty("maxSmallItemWidth", "Int?", "null", "Upper bound of the side items' width in dp. Defaults to the Compose default."),
    ),
    triggers = "OnDisplayEventTrigger — fired once when the tile enters composition (keyed by tile id). OnPageChangedEventTrigger — fired whenever the current item changes (the initial item is skipped), once per direction the new item matches: Direction.Any always, Direction.Start on the first item, Direction.End on the last item and Direction.Index(item) for the new index. OnLongPressEventTrigger — fired when the carousel is long-pressed, but only if an OnLongPress event is declared on this tile. The tile fires no OnClick: a plain tap passes through.",
    notes = "maxItemWidth caps the width of the focused item in dp (unbounded when null) and minSmallItemWidth and maxSmallItemWidth bound the shrunken side items in dp (the CarouselDefaults values when null). itemSpacing and contentPadding are dp values (the padding is horizontal only) and userScrollEnabled toggles manual swiping. like Carousel, the tile reacts to the pager scroll commands (to begin, to end, next, previous, each optionally animated) addressed to its id, with the item clamped to the valid range.",
)

private fun tileTopAppBar() = ShowroomCatalogData(
    category = "App bars",
    properties = listOf(
        ShowroomProperty("title", "tile block", "required", "Fills the title slot — most often a SimpleText. Only the last tile of the block is used."),
        ShowroomProperty("navigationIcon", "tile block?", "null", "Fills the leading slot — typically an IconButton. Empty slot when omitted. Only the last tile of the block is used."),
        ShowroomProperty("actions", "tile block?", "null", "Fills the trailing slot, a row. Each one can use a horizontal weight and a vertical align. Empty slot when omitted."),
        ShowroomProperty("barStyle", "TopAppBarStyle (DEFAULT/CENTER_ALIGNED/MEDIUM/LARGE)", "defaultTopAppBar()", "Visual variant — defaultTopAppBar(), centerAlignedTopAppBar(), mediumTopAppBar(), largeTopAppBar()."),
        ShowroomProperty("colors", "TopAppBarColorsSchema?", "null", "topAppBarColors(containerColor, scrolledContainerColor, navigationIconContentColor, titleContentColor, actionIconContentColor, subtitleContentColor), applied over the defaults of the bar; a color left out keeps its default."),
        ShowroomProperty("containerInsets", "WindowInsetsSchema?", "null (the bar's default)", "The bar's own window insets, containerInsetsStatusBar() and the like: the background extends under the system area and the content sits below it. Not style { windowInsets(...) }, which pads outside the tile."),
        ShowroomProperty("expandedHeight", "Int?", "null", "Height of the expanded bar, dp."),
        ShowroomProperty("collapsedHeight", "Int?", "null", "Height of the collapsed bar, dp. MEDIUM and LARGE only."),
        ShowroomProperty("contentPadding", "PaddingSchema?", "null", "Padding around the content, paddingValues(...). DEFAULT and CENTER_ALIGNED only."),
        ShowroomProperty("subtitle", "tile block?", "null", "Tile drawn under the title. DEFAULT only; uses the Material 3 Expressive overload, experimental. Only the last tile of the block is used."),
        ShowroomProperty("titleHorizontalAlignment", "AlignmentSchema.Horizontal?", "null (start)", "Alignment of the title, alignHorizontallyTo…(). DEFAULT only; Expressive overload, experimental."),
        ShowroomProperty("scrollBehavior", "TopAppBarScrollBehaviorSchema?", "null (the bar does not react)", "pinnedScrollBehavior(), enterAlwaysScrollBehavior() or exitUntilCollapsedScrollBehavior(): how the bar reacts to the vertical scrolling of the screen's content. PINNED keeps it in place and applies its scrolled container color, ENTER_ALWAYS hides it on scroll down and shows it on scroll up, EXIT_UNTIL_COLLAPSED collapses MEDIUM/LARGE bars."),
    ),
    triggers = "none — not clickable. Wire events on the slot tiles (typically IconButtons inside navigationIcon/actions) instead.",
    notes = "title is required — omitting it throws at grid-build time on the server. title and navigationIcon only keep the last tile declared inside their block if more than one is added; declare exactly one. Scrolling: with scrollBehavior set, the screen applies the bar's scroll connection to its whole content area, so a vertical scroll of any scrollable tile of the screen (a LazyColumn, a scrollable Column, a Pager's vertical content) moves the bar and a horizontal scroll does not; no scrollable tile needs a field. With several bars that set it, the last one composed wins, and a bar that leaves the screen releases it. Without scrollBehavior the bar never moves.",
)

private fun tileBottomAppBar() = ShowroomCatalogData(
    category = "App bars",
    properties = listOf(
        ShowroomProperty("actions", "List<TileSchema>", "required", "Tiles laid out in a row on the leading side. Each one can use a horizontal weight and a vertical align."),
        ShowroomProperty("floatingActionButton", "tile block?", "null", "Any tile docked at the trailing edge, typically a FloatingActionButton. Only the last tile of the block is used."),
        ShowroomProperty("containerColor", "ColorSchema?", "null", "Color of the bar."),
        ShowroomProperty("contentColor", "ColorSchema?", "null (follows containerColor)", "Color of the bar's content."),
        ShowroomProperty("tonalElevation", "ElevationSchema?", "null", "Tints the bar only when its color is the theme's surface; it draws no shadow. Built with elevation(...)."),
        ShowroomProperty("contentPadding", "PaddingSchema?", "null", "Padding around the content, paddingValues(...)."),
        ShowroomProperty("containerInsets", "WindowInsetsSchema?", "null (the bar's default)", "The bar's own window insets, containerInsetsNavigationBar() and the like: the background extends under the system area. Not style { windowInsets(...) }."),
    ),
    triggers = "none — not clickable. Wire events on the action tiles instead.",
    notes = "floatingActionButton also keeps only the last declared tile if more than one is added.",
)

private fun tileFlexibleBottomAppBar() = ShowroomCatalogData(
    category = "App bars",
    properties = listOf(
        ShowroomProperty("content", "List<TileSchema>", "required", "Declares the tiles laid out in the bar."),
        ShowroomProperty("containerColor", "ColorSchema?", "null", "Color of the bar. Defaults to the Compose default."),
        ShowroomProperty("contentColor", "ColorSchema?", "null", "Color of the bar content. Defaults to the color that contrasts with the container."),
        ShowroomProperty("contentPadding", "PaddingSchema?", "null", "Padding around the content. Defaults to the Compose default."),
        ShowroomProperty("horizontalArrangement", "ArrangementSchema.Horizontal?", "null", "Placement of the content tiles along the row. Defaults to the Compose default."),
        ShowroomProperty("expandedHeight", "Int?", "null", "Height of the bar in dp. Defaults to the Compose default."),
        ShowroomProperty("containerInsets", "WindowInsetsSchema?", "null", "The bar's own window insets. Defaults to the Compose default."),
    ),
    triggers = "none. The bar itself emits no trigger and is not clickable; wire events on the content tiles instead.",
    notes = "every field below is optional and, when null, keeps the Compose default. containerColor and contentColor color the bar, contentPadding pads the content, horizontalArrangement places the content tiles along the row, expandedHeight is the bar height in dp and containerInsets its own window insets.",
)

private fun tileNavigationBar() = ShowroomCatalogData(
    category = "Navigation",
    properties = listOf(
        ShowroomProperty("items", "List<NavigationBarItem> (id, icon, label?, enabled?, badgeText?, selectedIcon?) — built via item(id, icon, label?, enabled?, badgeText?, selectedIcon?)", "required", "Entries, one per bar item. Items also take enabled (false: no click trigger, no selection change, disabled colors), badgeText (null none, \"\" the dot, other text as the badge's text, the rule of TabItem.badgeText) and selectedIcon (drawn instead of icon while selected; absent, icon is drawn filled)."),
        ShowroomProperty("selectedItemId", "String", "required", "Id of the currently highlighted item."),
        ShowroomProperty("containerColor", "ColorSchema?", "null", "Color of the bar."),
        ShowroomProperty("contentColor", "ColorSchema?", "null (follows containerColor)", "Color of the bar's content. It paints nothing of the items, which take their colors from colors."),
        ShowroomProperty("tonalElevation", "ElevationSchema?", "null", "Elevation of the bar, elevation(...)."),
        ShowroomProperty("containerInsets", "WindowInsetsSchema?", "null (the default)", "The bar's own window insets, containerInsets…(): the background extends under the system area. Not style { windowInsets(...) }, which pads outside the tile."),
        ShowroomProperty("colors", "NavigationBarItemColorsSchema?", "null", "navigationBarItemColors(selectedIconColor, selectedTextColor, indicatorColor, unselectedIconColor, unselectedTextColor, disabledIconColor, disabledTextColor) for every item; a color left out keeps its default."),
        ShowroomProperty("alwaysShowLabel", "Boolean?", "null (true)", "true shows every item's label, false only the selected item's."),
    ),
    triggers = "OnNavigationBarItemClick — fired on tap, carrying the tapped item's id (so events can be wired per item, matching the trigger's parameter). Tapping the already-selected item still fires it again.",
    notes = "selection moves locally, instantly, with no server round trip — the bar only tracks which item is highlighted; actually navigating is the job of whatever event you wire to the click. Not clickable itself, fires no OnDisplay. Navigation-bound selection: item(...) takes optional screenId and navigatorId (root when null) naming the screen it stands for. When at least one does, the highlighted item is the one whose screen is on top of its navigator's back stack, so the highlight follows deep links, the address bar, restoration and back navigation without a server round trip; while the top screen belongs to no item the item of the nearest screen below it in the stack stays highlighted and selectedItemId applies when no screen of the stack belongs to one. Without any screenId the selection works as before. Example: item(id = \"home\", icon = icon(\"home\"), label = \"Home\", screenId = \"home\").",
)

private fun tileNavigationRail() = ShowroomCatalogData(
    category = "Navigation",
    properties = listOf(
        ShowroomProperty("items", "List<NavigationRailItem> (id, icon, label?, enabled?, badgeText?, selectedIcon?) — built via addItem(id, icon, label?, enabled?, badgeText?, selectedIcon?)", "required", "Entries, one per rail item. Items also take enabled (false: no click trigger, no selection change, disabled colors), badgeText (null none, \"\" the dot, other text as the badge's text, the rule of TabItem.badgeText) and selectedIcon (drawn instead of icon while selected; absent, icon is drawn filled)."),
        ShowroomProperty("selectedItemId", "String", "required", "Id of the currently highlighted item."),
        ShowroomProperty("header", "tile block?", "null", "Rendered above the items. Only the last tile of the block is used."),
        ShowroomProperty("footer", "tile block?", "null", "Rendered at the bottom, pushed down by a weighted spacer. Only the last tile of the block is used."),
        ShowroomProperty("containerColor", "ColorSchema?", "null", "Color of the rail."),
        ShowroomProperty("contentColor", "ColorSchema?", "null (follows containerColor)", "Color of the rail's content."),
        ShowroomProperty("containerInsets", "WindowInsetsSchema?", "null (the default)", "The rail's own window insets, containerInsets…(): the background extends under the system area. Not style { windowInsets(...) }, which pads outside the tile."),
        ShowroomProperty("colors", "NavigationRailItemColorsSchema?", "null", "navigationRailItemColors(selectedIconColor, selectedTextColor, indicatorColor, unselectedIconColor, unselectedTextColor, disabledIconColor, disabledTextColor) for every item; a color left out keeps its default."),
        ShowroomProperty("alwaysShowLabel", "Boolean?", "null (true)", "true shows every item's label, false only the selected item's."),
    ),
    triggers = "OnNavigationRailItemClick — same semantics as NavigationBar's OnNavigationBarItemClick.",
    notes = "before this change the holder built the footer from the header tile, so a rail with a footer drew the header's tile there (and none without a header); header and footer are now distinct children, each found by its id. The wide modal rail (ModalWideNavigationRail) is a separate component and is not carried by this tile. The sub-builder for adding an item is named addItem here, not item (as in NavigationBar) — a real naming inconsistency between the two, not a typo in this catalog. Same \"selection is local-only, navigation is your job\" pattern as NavigationBar. Navigation-bound selection: item(...) takes optional screenId and navigatorId (root when null) naming the screen it stands for. When at least one does, the highlighted item is the one whose screen is on top of its navigator's back stack, so the highlight follows deep links, the address bar, restoration and back navigation without a server round trip; while the top screen belongs to no item the item of the nearest screen below it in the stack stays highlighted and selectedItemId applies when no screen of the stack belongs to one. Without any screenId the selection works as before. Example: item(id = \"home\", icon = icon(\"home\"), label = \"Home\", screenId = \"home\").",
)

private fun tileTabs() = ShowroomCatalogData(
    category = "Navigation",
    properties = listOf(
        ShowroomProperty("selectedTabId", "String", "required", "Id of the currently selected tab."),
        ShowroomProperty("tabItems", "List<TabItem> (id, label?, icon?, badgeText?, enabled?, screenId?, navigatorId?) — built via addTab(id, label?, icon?, badgeText?, enabled?, screenId?, navigatorId?)", "required", "Entries, one per tab. A tab with enabled = false fires no OnTabItemClick, does not change the selection and is announced as disabled, but looks like the others."),
        ShowroomProperty("tabType", "Type (PRIMARY/SECONDARY)", "primaryTabs()", "Visual emphasis — primaryTabs()/secondaryTabs()."),
        ShowroomProperty("scrollable", "Boolean", "required (no default)", "false for a fixed row, true for a horizontally scrollable one."),
        ShowroomProperty("containerColor", "ColorSchema?", "null", "Color of the row."),
        ShowroomProperty("contentColor", "ColorSchema?", "null", "Color of the row's content."),
        ShowroomProperty("selectedContentColor", "ColorSchema?", "null", "Content color of the selected tab."),
        ShowroomProperty("unselectedContentColor", "ColorSchema?", "null (follows selectedContentColor)", "Content color of the other tabs."),
        ShowroomProperty("indicator", "TabIndicatorSchema?", "null", "tabIndicator(color, width, height, shape): the indicator under the selected tab. A secondary row takes color and height only. Defaults (Material 3 1.12.0-alpha03): the tab's content width, 3dp, the primary color, a 3dp rounded rectangle."),
        ShowroomProperty("divider", "TabDividerSchema?", "null", "tabDivider(visible, color, thickness): the line under the row; tabDivider(visible = false) hides it."),
        ShowroomProperty("iconPosition", "IconPosition? (TOP/START)", "null (TOP)", "iconAboveLabel() (the Compose Tab) or iconBeforeLabel() (the LeadingIconTab), for tabs that have both an icon and a label."),
        ShowroomProperty("edgePadding", "Int?", "null", "Padding before the first tab, dp; scrollable rows only."),
        ShowroomProperty("minTabWidth", "Int?", "null", "Minimum width of a tab, dp; scrollable rows only."),
    ),
    triggers = "OnTabItemClick — fired on tap, carrying the tapped tab's id.",
    notes = "badgeText on a TabItem: null = no badge, empty string = small dot badge, any other value = badge with that text — 3 states, not 2. The badge attaches to the icon if present, otherwise to the label. When selectedTabId matches none of tabItems, the indicator goes under the first tab and no tab is drawn or announced as selected. An empty tabItems renders nothing. Selection is local-only, same as the other two navigation tiles. Navigation-bound selection: addTab(...) takes optional screenId and navigatorId (root when null) naming the screen it stands for. When at least one does, the highlighted tab is the one whose screen is on top of its navigator's back stack, so the highlight follows deep links, the address bar, restoration and back navigation without a server round trip; while the top screen belongs to no tab the tab of the nearest screen below it in the stack stays highlighted and selectedTabId applies when no screen of the stack belongs to one. Without any screenId the selection works as before. Example: addTab(id = \"all\", label = \"All\", screenId = \"all_tab\", navigatorId = \"inner\").",
)

private fun tileNestedNavigationGraph() = ShowroomCatalogData(
    category = "Navigation",
    properties = listOf(
        ShowroomProperty("navigatorId", "String", "required", "Id under which this graph's NavigationController is registered — Navigate/NavigateUp/NavigateClearingStack events target it by this id."),
        ShowroomProperty("startEntryId", "String", "required", "screenId of the entry shown first."),
        ShowroomProperty("entries", "NestedNavigationGraphEntryBuilderScope.() -> Unit — built via entry(screenId, initialTiles?, initialEvents?, failureTiles?, failureEvents?, transition?, popTransition?, predictivePopTransition?)", "required", "Every screen this graph can show. An entry's initialEvents defaults to GetScreen on display followed by ChangeScreenState to success, with the fixed ids \"<screenId>::getScreen\" and \"<screenId>::changeScreenState\"."),
        ShowroomProperty("defaultTransition", "ContentTransitionSchema?", "null", "Fallback enter/exit transition for entries that don't declare their own."),
        ShowroomProperty("defaultPopTransition", "ContentTransitionSchema?", "null", "Fallback transition for popping back."),
        ShowroomProperty("defaultPredictivePopTransition", "ContentTransitionSchema?", "null", "Fallback transition for the predictive-back gesture."),
    ),
    triggers = "OnNavigationEntrySet — fired whenever an entry is displayed, carrying that entry's screenId. Fires for the start destination too, and again every time navigation returns to an already-visited entry.",
    notes = "registration of the navigatorId and every entry is tied to this tile's own composition — both are undone the moment the tile leaves the screen, so events targeting this graph's navigatorId only work while it's actually on screen. Each entry's initialEvents defaults to the framework-wide GetScreen(onDisplay()) { ChangeScreenState(onSuccess(), successState()) } pair (see architecture.md §5) unless overridden. Each entry keeps its own saveable state and ViewModelStore, so navigating back and forth within the graph preserves screen state. The system back gesture pops this graph's own stack, not the screen's. Extras of this graph's entries are kept under its own navigatorId, so an entry may reuse the screen id of a root or other nested entry without colliding. The stack starts at startEntryId, unless a stack was requested for this navigatorId before the tile composed (a link or restored location targeting a screen inside it), in which case it starts from that stack; a request is used once.",
)

private fun tileNavigationDrawerItem() = ShowroomCatalogData(
    category = "Navigation",
    properties = listOf(
        ShowroomProperty("label", "String", "required", "Text of the item."),
        ShowroomProperty("selected", "Boolean", "required", "Whether the item is drawn selected. The server drives it; a tap fires onClick."),
        ShowroomProperty("icon", "IconSchema?", "null", "Icon drawn before the label. Defaults to none."),
        ShowroomProperty("badge", "TileSchema?", "null", "Declares the tile drawn as the badge at the end. Only the last tile of the block is used. Defaults to none."),
        ShowroomProperty("shape", "ShapeSchema?", "null", "Shape of the item and its selection indicator. Defaults to the Compose indicator shape."),
        ShowroomProperty("colors", "NavigationDrawerItemColorsSchema?", "null", "Color overrides; see navigationDrawerItemColors. Defaults to the Compose colors."),
        ShowroomProperty("screenId", "String?", "null", "Screen the item stands for; the item is selected while it is on top of navigatorId's back stack, whatever selected says."),
        ShowroomProperty("navigatorId", "String?", "null", "Navigator compared with screenId. Defaults to root."),
    ),
    triggers = "OnClickEventTrigger — fired when the item is tapped.",
    notes = "selected draws the item with the selected container, icon, text and badge colors. The selection is driven by the server (for example by UpdateTiles on a tap); the tile keeps no selection state of its own. shape is any ShapeSchema (the Compose indicator shape when null) and colors overrides any of the eight colors; each left null keeps the Compose default. Navigation-bound selection: with screenId set the item is selected while that screen is on top of its navigator (root when navigatorId is null), so it follows deep links, the address bar, restoration and back navigation, in the screen's drawer (navigationDrawerTiles) and in the drawer tiles alike. The item has no sibling to remember, so it is not selected while a screen of no item is on top. Without screenId, selected applies as before. Example: NavigationDrawerItem(label = \"Inbox\", selected = false, screenId = \"inbox\").",
)

private fun tileModalNavigationDrawer() = ShowroomCatalogData(
    category = "Navigation",
    properties = listOf(
        ShowroomProperty("drawerContent", "List<TileSchema>", "required", "Declares the tiles inside the drawer sheet, typically NavigationDrawerItems."),
        ShowroomProperty("content", "List<TileSchema>", "required", "Declares the tiles of the screen content."),
        ShowroomProperty("opened", "Boolean?", "null", "Whether the drawer is open. Defaults to null, which is closed."),
        ShowroomProperty("gesturesEnabled", "Boolean?", "null", "false turns the swipe gestures and the tap on the scrim off, so only the Escape key, the dismiss action of accessibility, a server update of opened or a control inside the sheet closes the drawer. Defaults to null, which is true."),
        ShowroomProperty("scrimColor", "ColorSchema?", "null", "Color over the content while open. Defaults to the Compose scrim."),
        ShowroomProperty("drawerShape", "ShapeSchema?", "null", "Shape of the drawer sheet. Defaults to the Compose default of this drawer."),
        ShowroomProperty("drawerContainerColor", "ColorSchema?", "null", "Container color of the sheet. Defaults to the Compose default."),
        ShowroomProperty("drawerContentColor", "ColorSchema?", "null", "Content color of the sheet. Defaults to the color that contrasts with the container."),
        ShowroomProperty("drawerTonalElevation", "ElevationSchema?", "null", "Tonal elevation of the sheet. Defaults to the Compose default."),
    ),
    triggers = "OnDrawerOpenEventTrigger — when the drawer opens. OnDrawerCloseEventTrigger — when the drawer closes.",
    notes = "drawerContent are the tiles drawn inside the drawer sheet, in a column (typically NavigationDrawerItem tiles), and content the tiles of the screen content next to the drawer, in a column. opened tells whether the drawer is open (closed when null). A swipe, a tap on the scrim, the Escape key, the dismiss action of accessibility or a server update of opened moves the drawer, the client keeps the state without a round trip, and every change after the first composition fires the triggers below. gesturesEnabled false turns the swipe gestures and the tap on the scrim off (true when null), so only the Escape key, the dismiss action of accessibility, a server update of opened or a control inside the sheet closes the drawer. drawerShape, drawerContainerColor, drawerContentColor and drawerTonalElevation style the ModalDrawerSheet; scrimColor is the color over the content while the drawer is open (the Compose scrim when null). Each left null keeps the Compose default of this drawer.",
)

private fun tileDismissibleNavigationDrawer() = ShowroomCatalogData(
    category = "Navigation",
    properties = listOf(
        ShowroomProperty("drawerContent", "List<TileSchema>", "required", "Declares the tiles inside the drawer sheet, typically NavigationDrawerItems."),
        ShowroomProperty("content", "List<TileSchema>", "required", "Declares the tiles of the screen content."),
        ShowroomProperty("opened", "Boolean?", "null", "Whether the drawer is open. Defaults to null, which is closed."),
        ShowroomProperty("gesturesEnabled", "Boolean?", "null", "false turns the swipe gestures off. Defaults to null, which is true."),
        ShowroomProperty("drawerShape", "ShapeSchema?", "null", "Shape of the drawer sheet. Defaults to the Compose default of this drawer."),
        ShowroomProperty("drawerContainerColor", "ColorSchema?", "null", "Container color of the sheet. Defaults to the Compose default."),
        ShowroomProperty("drawerContentColor", "ColorSchema?", "null", "Content color of the sheet. Defaults to the color that contrasts with the container."),
        ShowroomProperty("drawerTonalElevation", "ElevationSchema?", "null", "Tonal elevation of the sheet. Defaults to the Compose default."),
    ),
    triggers = "OnDrawerOpenEventTrigger — when the drawer opens. OnDrawerCloseEventTrigger — when the drawer closes.",
    notes = "drawerContent are the tiles drawn inside the drawer sheet, in a column (typically NavigationDrawerItem tiles), and content the tiles of the screen content next to the drawer, in a column. opened tells whether the drawer is open (closed when null). A swipe, the Escape key, the dismiss action of accessibility (a tap on the content does not close it) or a server update of opened moves the drawer, the client keeps the state without a round trip, and every change after the first composition fires the triggers below. gesturesEnabled false turns the swipe gestures off (true when null). drawerShape, drawerContainerColor, drawerContentColor and drawerTonalElevation style the DismissibleDrawerSheet; each left null keeps the Compose default of this drawer.",
)

private fun tilePermanentNavigationDrawer() = ShowroomCatalogData(
    category = "Navigation",
    properties = listOf(
        ShowroomProperty("drawerContent", "List<TileSchema>", "required", "Declares the tiles inside the drawer sheet, typically NavigationDrawerItems."),
        ShowroomProperty("content", "List<TileSchema>", "required", "Declares the tiles of the screen content."),
        ShowroomProperty("drawerShape", "ShapeSchema?", "null", "Shape of the drawer sheet. Defaults to the Compose default of this drawer."),
        ShowroomProperty("drawerContainerColor", "ColorSchema?", "null", "Container color of the sheet. Defaults to the Compose default."),
        ShowroomProperty("drawerContentColor", "ColorSchema?", "null", "Content color of the sheet. Defaults to the color that contrasts with the container."),
        ShowroomProperty("drawerTonalElevation", "ElevationSchema?", "null", "Tonal elevation of the sheet. Defaults to the Compose default."),
    ),
    triggers = "none.",
    notes = "drawerContent are the tiles drawn inside the drawer sheet, in a column (typically NavigationDrawerItem tiles), and content the tiles of the screen content next to the drawer, in a column. the drawer is always visible; it has no open state and fires no trigger. drawerShape, drawerContainerColor, drawerContentColor and drawerTonalElevation style the PermanentDrawerSheet; each left null keeps the Compose default of this drawer.",
)

private fun tileShortNavigationBar() = ShowroomCatalogData(
    category = "Navigation",
    properties = listOf(
        ShowroomProperty("items", "List<ShortNavigationBarItem>", "required", "Declares the entries with addItem."),
        ShowroomProperty("selectedItemId", "String", "required", "Id of the selected item. A tap on an item moves it in the client and fires onNavigationBarItemClick."),
        ShowroomProperty("containerColor", "ColorSchema?", "null", "Color of the bar. Defaults to the Compose default."),
        ShowroomProperty("contentColor", "ColorSchema?", "null", "Color of the bar content. Defaults to the Compose default. It paints nothing of the items, which take their colors from itemColors."),
        ShowroomProperty("containerInsets", "WindowInsetsSchema?", "null", "The component's own window insets. Defaults to the Compose default."),
        ShowroomProperty("arrangement", "Arrangement?", "null", "Item placement; use shortNavigationBarEqualWeight() or shortNavigationBarCentered(). Defaults to the Compose default."),
        ShowroomProperty("iconPosition", "NavigationItemIconPositionSchema?", "null", "Icon above or before the label; use navigationItemIconPositionTop() or navigationItemIconPositionStart(). Defaults to the Compose default."),
        ShowroomProperty("itemColors", "NavigationItemColorsSchema?", "null", "Color overrides for every item, built with navigationItemColors. Defaults to none."),
    ),
    triggers = "OnNavigationBarItemClickEventTrigger — when an item is tapped, carrying that item's ShortNavigationBarItem.id.",
    notes = "every field below is optional and, when null, keeps the Compose default. containerColor and contentColor color the bar, containerInsets are its own window insets, arrangement places the items (Arrangement.EQUAL_WEIGHT or Arrangement.CENTERED), iconPosition puts every icon above or before its label and itemColors is applied over the defaults of every item. an item's enabled false turns it off (it fires nothing and takes the disabled colors). Its badgeText draws a badge on the icon: null no badge, an empty string the small dot, any other value as the badge's text. Its selectedIcon, when set, is drawn instead of icon while the item is selected. tapping an item stores the new selectedItemId in the client, so the highlight moves without a server round trip. Navigation-bound selection: addItem(...) takes optional screenId and navigatorId (root when null) naming the screen it stands for. When at least one does, the highlighted item is the one whose screen is on top of its navigator's back stack, so the highlight follows deep links, the address bar, restoration and back navigation without a server round trip; while the top screen belongs to no item the item of the nearest screen below it in the stack stays highlighted and selectedItemId applies when no screen of the stack belongs to one. Without any screenId the selection works as before. Example: addItem(id = \"home\", icon = icon(\"home\"), label = \"Home\", screenId = \"home\").",
)

private fun tileWideNavigationRail() = ShowroomCatalogData(
    category = "Navigation",
    properties = listOf(
        ShowroomProperty("items", "List<WideNavigationRailItem>", "required", "Declares the entries with addItem."),
        ShowroomProperty("selectedItemId", "String", "required", "Id of the selected item. A tap on an item moves it in the client and fires onNavigationRailItemClick."),
        ShowroomProperty("expanded", "Boolean?", "null", "true shows the wide rail, false or null the collapsed one."),
        ShowroomProperty("header", "TileSchema?", "null", "Declares the tile drawn above the items. Only the last tile of the block is used. Defaults to none."),
        ShowroomProperty("shape", "ShapeSchema?", "null", "Shape of the rail. Defaults to the Compose default."),
        ShowroomProperty("colors", "WideNavigationRailColorsSchema?", "null", "Rail colors, built with wideNavigationRailColors. Defaults to the Compose colors. Its modal colors paint nothing here: they are for a modal rail, which this tile is not."),
        ShowroomProperty("itemColors", "NavigationItemColorsSchema?", "null", "Color overrides for every item, built with navigationItemColors. Defaults to none."),
        ShowroomProperty("containerInsets", "WindowInsetsSchema?", "null", "The component's own window insets. Defaults to the Compose default."),
        ShowroomProperty("arrangement", "ArrangementSchema.Vertical?", "null", "Vertical placement of the items. Defaults to the Compose default."),
        ShowroomProperty("contentPadding", "PaddingSchema?", "null", "Padding around the items. Defaults to the Compose default."),
        ShowroomProperty("iconPosition", "NavigationItemIconPositionSchema?", "null", "Icon above or before the label; use navigationItemIconPositionTop() or navigationItemIconPositionStart(). Defaults to the Compose default."),
    ),
    triggers = "OnNavigationRailItemClickEventTrigger — when an item is tapped, carrying that item's WideNavigationRailItem.id.",
    notes = "expanded true shows the wide rail with labels beside the icons, false or null the collapsed one. The rail does not expand by itself: the server (or an event) changes expanded. iconPosition, when null, is the Compose default for the current expansion. header is an optional tile drawn above the items, shape, colors (the rail), itemColors (every item), containerInsets, arrangement (vertical placement of the items) and contentPadding each keep the Compose default when null. same fields and rules as the items of ShortNavigationBar. Navigation-bound selection: addItem(...) takes optional screenId and navigatorId (root when null) naming the screen it stands for. When at least one does, the highlighted item is the one whose screen is on top of its navigator's back stack, so the highlight follows deep links, the address bar, restoration and back navigation without a server round trip; while the top screen belongs to no item the item of the nearest screen below it in the stack stays highlighted and selectedItemId applies when no screen of the stack belongs to one. Without any screenId the selection works as before. Example: addItem(id = \"home\", icon = icon(\"home\"), label = \"Home\", screenId = \"home\").",
)

private fun tileCircularProgressIndicator() = ShowroomCatalogData(
    category = "Progress",
    properties = listOf(
        ShowroomProperty("progress", "Float?", "null (indeterminate)", "Determinate fraction, 0f–1f."),
        ShowroomProperty("color", "ColorSchema?", "null", "Color of the moving part."),
        ShowroomProperty("trackColor", "ColorSchema?", "null", "Color of the track behind it; its default differs for the determinate and indeterminate forms."),
        ShowroomProperty("strokeWidth", "Int?", "null", "Thickness of the ring, dp."),
        ShowroomProperty("strokeCap", "StrokeCapSchema?", "null", "strokeCapButt(), strokeCapRound() or strokeCapSquare(): how the ends of the stroke are drawn; the default differs by form."),
    ),
    triggers = "none — not clickable.",
    notes = "style defaults to a fixed 48×48dp size (the only progress tile with a non-trivial style default, since a circle has no intrinsic content to wrap). Drive a determinate indicator over time by pushing new progress values via UpdateTiles.",
)

private fun tileLinearProgressIndicator() = ShowroomCatalogData(
    category = "Progress",
    properties = listOf(
        ShowroomProperty("progress", "Float?", "null (indeterminate)", "Determinate fraction, 0f–1f."),
        ShowroomProperty("color", "ColorSchema?", "null", "Color of the moving part."),
        ShowroomProperty("trackColor", "ColorSchema?", "null", "Color of the track behind it."),
        ShowroomProperty("strokeCap", "StrokeCapSchema?", "null", "strokeCapButt(), strokeCapRound() or strokeCapSquare(): how the ends of the stroke are drawn; rounded by default."),
    ),
    triggers = "none — not clickable.",
    notes = "unlike CircularProgressIndicator, style uses the plain framework default (fill/wrap) — it can stretch horizontally on its own since it's a bar, not a circle.",
)

private fun tileLoadingIndicator() = ShowroomCatalogData(
    category = "Progress",
    properties = listOf(
        ShowroomProperty("progress", "Float?", "null", "Fraction from 0f to 1f for the determinate form. Defaults to null, which is indeterminate."),
        ShowroomProperty("color", "ColorSchema?", "null", "Indicator color. Defaults to the Compose default."),
    ),
    triggers = "none. The tile emits no trigger and is not clickable.",
    notes = "color is the indicator color; left null it keeps the Compose default. The morphing polygons are not serializable and keep the Compose defaults of the form in use. drive a determinate indicator by pushing new progress values with UpdateTiles.",
)

private fun tileContainedLoadingIndicator() = ShowroomCatalogData(
    category = "Progress",
    properties = listOf(
        ShowroomProperty("progress", "Float?", "null", "Fraction from 0f to 1f for the determinate form. Defaults to null, which is indeterminate."),
        ShowroomProperty("containerColor", "ColorSchema?", "null", "Container color. Defaults to the Compose default."),
        ShowroomProperty("indicatorColor", "ColorSchema?", "null", "Indicator color. Defaults to the Compose default."),
        ShowroomProperty("containerShape", "ShapeSchema?", "null", "Container shape. Defaults to the Compose default."),
    ),
    triggers = "none. The tile emits no trigger and is not clickable.",
    notes = "containerColor and indicatorColor are the container and the indicator colors and containerShape the shape of the container; each left null keeps the Compose default. The morphing polygons are not serializable and keep the Compose defaults of the form in use.",
)

private fun tileCircularWavyProgressIndicator() = ShowroomCatalogData(
    category = "Progress",
    properties = listOf(
        ShowroomProperty("progress", "Float?", "null", "Fraction from 0f to 1f for the determinate form. Defaults to null, which is indeterminate."),
        ShowroomProperty("color", "ColorSchema?", "null", "Wave color. Defaults to the Compose default."),
        ShowroomProperty("trackColor", "ColorSchema?", "null", "Track color. Defaults to the Compose default."),
        ShowroomProperty("strokeWidth", "Int?", "null", "Wave thickness in dp. Defaults to the Compose default."),
        ShowroomProperty("trackStrokeWidth", "Int?", "null", "Track thickness in dp. Defaults to the Compose default."),
        ShowroomProperty("gapSize", "Int?", "null", "Gap between the wave and the track in dp. Defaults to the Compose default."),
        ShowroomProperty("amplitude", "Float?", "null", "Wave height from 0f to 1f, constant over the progress. Defaults to the Compose default, which flattens the wave near the ends of a determinate indicator."),
        ShowroomProperty("wavelength", "Int?", "null", "Length of one wave in dp. Defaults to the Compose default."),
        ShowroomProperty("waveSpeed", "Int?", "null", "Wave speed in dp per second; 0 stands still. Defaults to wavelength."),
    ),
    triggers = "none. The tile emits no trigger and is not clickable.",
    notes = "color is the wave and trackColor the track; strokeWidth and trackStrokeWidth are the thickness of each. Widths, gapSize, wavelength and waveSpeed are in dp. amplitude is the wave height from 0f to 1f, constant over the progress; left null it keeps the Compose default, which fades the wave near the ends of a determinate indicator. waveSpeed defaults to wavelength, one wavelength per second. Every value left null keeps the Compose default.",
)

private fun tileLinearWavyProgressIndicator() = ShowroomCatalogData(
    category = "Progress",
    properties = listOf(
        ShowroomProperty("progress", "Float?", "null", "Fraction from 0f to 1f for the determinate form. Defaults to null, which is indeterminate."),
        ShowroomProperty("color", "ColorSchema?", "null", "Wave color. Defaults to the Compose default."),
        ShowroomProperty("trackColor", "ColorSchema?", "null", "Track color. Defaults to the Compose default."),
        ShowroomProperty("strokeWidth", "Int?", "null", "Wave thickness in dp. Defaults to the Compose default."),
        ShowroomProperty("trackStrokeWidth", "Int?", "null", "Track thickness in dp. Defaults to the Compose default."),
        ShowroomProperty("gapSize", "Int?", "null", "Gap between the wave and the track in dp. Defaults to the Compose default."),
        ShowroomProperty("amplitude", "Float?", "null", "Wave height from 0f to 1f, constant over the progress. Defaults to the Compose default, which flattens the wave near the ends of a determinate indicator."),
        ShowroomProperty("wavelength", "Int?", "null", "Length of one wave in dp. Defaults to the Compose default."),
        ShowroomProperty("waveSpeed", "Int?", "null", "Wave speed in dp per second; 0 stands still. Defaults to wavelength."),
        ShowroomProperty("stopSize", "Int?", "null", "Size in dp of the dot at the end of the determinate track. Defaults to the Compose default."),
    ),
    triggers = "none. The tile emits no trigger and is not clickable.",
    notes = "color is the wave and trackColor the track; strokeWidth and trackStrokeWidth are the thickness of each; stopSize is the size of the dot at the end of the track and only applies to the determinate form. Widths, gapSize, wavelength and waveSpeed are in dp. amplitude is the wave height from 0f to 1f, constant over the progress; left null it keeps the Compose default, which fades the wave near the ends of a determinate indicator. waveSpeed defaults to wavelength, one wavelength per second. Every value left null keeps the Compose default.",
)

private fun tileHorizontalDivider() = ShowroomCatalogData(
    category = "Dividers",
    properties = listOf(
        ShowroomProperty("thickness", "Int?", "null (1dp)", "Line thickness in dp; 0 draws no line."),
        ShowroomProperty("color", "ColorSchema?", "null (the Material 3 divider color)", "Line color."),
    ),
    triggers = "none — not clickable.",
    notes = "the line spans the width its parent gives it; a style margin insets it. A Spacer has no tile: an empty Box with size(...) or a weight does the same job.",
)

private fun tileVerticalDivider() = ShowroomCatalogData(
    category = "Dividers",
    properties = listOf(
        ShowroomProperty("thickness", "Int?", "null (1dp)", "Line thickness in dp; 0 draws no line."),
        ShowroomProperty("color", "ColorSchema?", "null (the Material 3 divider color)", "Line color."),
    ),
    triggers = "none — not clickable.",
    notes = "it needs a parent of bounded height, such as a Row with a fixed height, to have a length.",
)

private fun tileListItem() = ShowroomCatalogData(
    category = "Lists",
    properties = listOf(
        ShowroomProperty("headline", "TileSchema", "required", "The main content. In the DSL, the trailing block; the last tile it adds is used."),
        ShowroomProperty("overline", "TileSchema?", "null", "Content above the headline. Only the last tile of the block is used."),
        ShowroomProperty("supporting", "TileSchema?", "null", "Content below the headline. Only the last tile of the block is used."),
        ShowroomProperty("leading", "TileSchema?", "null", "Content at the start of the row. Only the last tile of the block is used."),
        ShowroomProperty("trailing", "TileSchema?", "null", "Content at the end of the row. Only the last tile of the block is used."),
        ShowroomProperty("colors", "ListItemColorsSchema?", "null", "listItemColors(...): container, content, leading, trailing, overline and supporting colors, each in its default, disabled, selected and dragged state, applied over the defaults of the form; a color left out keeps its default."),
        ShowroomProperty("tonalElevation", "ElevationSchema?", "null", "elevation(...) that tints the container. Stable form only."),
        ShowroomProperty("shadowElevation", "ElevationSchema?", "null", "elevation(...) of the shadow. Stable form only."),
        ShowroomProperty("elevation", "ListItemElevationSchema?", "null", "listItemElevation(elevation, draggedElevation). Interactive forms only."),
        ShowroomProperty("shapes", "ListItemShapesSchema?", "null", "listItemShapes(shape, selectedShape, pressedShape, focusedShape, hoveredShape, draggedShape). Interactive forms only."),
        ShowroomProperty("enabled", "Boolean?", "null (true)", "false stops an interactive row from reacting and from firing its triggers. Interactive forms only."),
        ShowroomProperty("selected", "Boolean?", "null", "Makes the row selectable and sets its selected state."),
        ShowroomProperty("checked", "Boolean?", "null", "Makes the row toggleable and sets its checked state; wins over selected."),
        ShowroomProperty("verticalAlignment", "AlignmentSchema.Vertical?", "null", "alignVerticallyToTop(), alignVerticallyToCenter() or alignVerticallyToBottom(); Compose centers a short row and tops a tall one by default. Interactive forms only."),
        ShowroomProperty("contentPadding", "PaddingSchema?", "null", "paddingValues(...) inside the row; defaults to the Material 3 list item padding. Interactive forms only."),
        ShowroomProperty("onLongClickLabel", "String?", "null", "Accessibility label of the long-press action. Interactive forms only."),
    ),
    triggers = "OnClick (clickable or selectable row, only if declared), OnLongPress (interactive row, only if declared), OnCheck, OnUncheck and OnCheckChanged (toggleable row).",
    notes = "the form comes from what the tile declares. With no OnClick or OnLongPress event and neither selected nor checked, it is the stable ListItem; with one of those events it is clickable; selected makes it selectable; checked makes it toggleable and wins over selected. A toggleable row flips checked by itself on a tap, before its triggers fire, so their events see the new state and can change it back. With checked set, the tile exposes it under the key a data read asks for, so GetData and EvaluateData can read it; without it, it exposes nothing. The interactive forms are experimental in Material 3 (ExperimentalMaterial3ExpressiveApi). The fields marked \"interactive forms only\" are ignored by the stable form, and tonalElevation and shadowElevation by the interactive ones. Adding a click event to a row changes its form, which changes its paddings and shape. The dragged colors, elevation and shape matter only to a client that sets the dragged state, which nothing in Mosaic does.",
)

private fun tileSegmentedListItem() = ShowroomCatalogData(
    category = "Lists",
    properties = listOf(
        ShowroomProperty("headline", "TileSchema", "required", "The main content. In the DSL, the trailing block; the last tile it adds is used."),
        ShowroomProperty("overline", "TileSchema?", "null", "Content above the headline. Only the last tile of the block is used."),
        ShowroomProperty("supporting", "TileSchema?", "null", "Content below the headline. Only the last tile of the block is used."),
        ShowroomProperty("leading", "TileSchema?", "null", "Content at the start of the row. Only the last tile of the block is used."),
        ShowroomProperty("trailing", "TileSchema?", "null", "Content at the end of the row. Only the last tile of the block is used."),
        ShowroomProperty("colors", "ListItemColorsSchema?", "null", "listItemColors(...): container, content, leading, trailing, overline and supporting colors, each in its default, disabled, selected and dragged state, applied over the segmented defaults; a color left out keeps its default."),
        ShowroomProperty("elevation", "ListItemElevationSchema?", "null", "listItemElevation(elevation, draggedElevation)."),
        ShowroomProperty("shapes", "ListItemShapesSchema", "required", "listItemShapes(...); each shape left out keeps the Compose default."),
        ShowroomProperty("enabled", "Boolean?", "null (true)", "false stops the row from reacting and from firing its triggers."),
        ShowroomProperty("selected", "Boolean?", "null", "Makes the row selectable and sets its selected state."),
        ShowroomProperty("checked", "Boolean?", "null", "Makes the row toggleable and sets its checked state; wins over selected."),
        ShowroomProperty("verticalAlignment", "AlignmentSchema.Vertical?", "null", "alignVerticallyToTop(), alignVerticallyToCenter() or alignVerticallyToBottom(); Compose centers a short row and tops a tall one by default."),
        ShowroomProperty("contentPadding", "PaddingSchema?", "null", "paddingValues(...) inside the row; defaults to the Material 3 list item padding."),
        ShowroomProperty("onLongClickLabel", "String?", "null", "Accessibility label of the long-press action."),
    ),
    triggers = "same as ListItem.",
    notes = "it is selectable with selected, toggleable with checked (which wins) and clickable otherwise; a row that declares no event is a clickable one whose click does nothing, because the Compose overloads need one. With checked set, the tile exposes it under the key a data read asks for, so GetData and EvaluateData can read it; without it, it exposes nothing. Experimental in Material 3 (ExperimentalMaterial3ExpressiveApi).",
)

private fun tileBadge() = ShowroomCatalogData(
    category = "Feedback & overlays",
    properties = listOf(
        ShowroomProperty("content", "String?", "null (dot form)", "Text shown inside the badge."),
        ShowroomProperty("containerColor", "ColorSchema?", "null", "Color of the badge."),
        ShowroomProperty("contentColor", "ColorSchema?", "null (follows containerColor)", "Color of the badge's text."),
    ),
    triggers = "OnClick (tapped) and OnLongPress (long pressed), each only when the tile declares an event for it. A tile with neither renders with no click target; set a content description when a tile is made tappable.",
    notes = "a standalone badge, not a BadgedBox — it doesn't attach itself to a sibling automatically. Position it yourself, typically inside a Box aligned over the tile it decorates (as in the example above), or hand it to the badge slot of an Icon or an IconButton, which draws it at their top end.",
)

private fun tileMenu() = ShowroomCatalogData(
    category = "Feedback & overlays",
    properties = listOf(
        ShowroomProperty("tiles", "tile block", "required", "The anchor — laid out with Box semantics, carries style/visibility."),
        ShowroomProperty("items", "List<MenuItem> (id, label, leadingIcon?, trailingIcon?, enabled?) — built via addMenuItem(id, label, leadingIcon?, trailingIcon?, enabled?)", "required", "Entries in the dropdown."),
        ShowroomProperty("expanded", "Boolean", "false", "Whether the menu is currently open."),
        ShowroomProperty("offsetX", "Int?", "null", "Horizontal offset of the dropdown from its anchor, dp."),
        ShowroomProperty("offsetY", "Int?", "null", "Vertical offset of the dropdown from its anchor, dp."),
        ShowroomProperty("focusable, dismissOnBackPress, dismissOnClickOutside", "Boolean?", "null (true)", "The popup properties, named as on Popup. With dismissOnClickOutside = false a tap outside no longer closes the menu; with focusable = false going back does not reach it, whatever dismissOnBackPress says."),
        ShowroomProperty("shape", "ShapeSchema?", "null (large theme shape)", "Shape of the dropdown, any shape helper."),
        ShowroomProperty("containerColor", "ColorSchema?", "null", "Color of the dropdown."),
        ShowroomProperty("tonalElevation, shadowElevation", "ElevationSchema?", "null", "elevation(...) of the dropdown."),
        ShowroomProperty("border", "BorderStrokeSchema?", "null", "borderStroke(color, thickness) along the dropdown's shape."),
        ShowroomProperty("colors", "MenuItemColorsSchema?", "null", "menuItemColors(textColor, leadingIconColor, trailingIconColor, disabledTextColor, ...) for every item; a color left out keeps its default."),
        ShowroomProperty("contentPadding", "PaddingSchema?", "null", "Padding inside every item, paddingValues(...)."),
    ),
    triggers = "OnMenuItemClick — fired when an item is tapped, carrying that item's id.",
    notes = "an item with enabled = false fires no OnMenuItemClick and takes the disabled colors. Absent appearance fields keep the current look (large theme shape, 400dp maximum height), not the Compose menu defaults. dismissing by gesture (tap outside, back) closes the menu locally, no round trip needed. Opening the menu, or closing it programmatically (e.g. after acting on a selection), requires the ToggleMenu event pointed at this tile's id — it's a toggle, not separate open/close events. style/visibility apply only to the anchor; the dropdown itself is positioned by Material and unaffected by them.",
)

private fun tilePopup() = ShowroomCatalogData(
    category = "Feedback & overlays",
    properties = listOf(
        ShowroomProperty("tiles", "tile block", "required", "The anchor."),
        ShowroomProperty("popupTiles", "tile block", "required", "Content of the floating popup — unstyled by default, see Notes."),
        ShowroomProperty("expanded", "Boolean", "false", "Whether the popup is currently shown."),
        ShowroomProperty("alignment", "AlignmentSchema.TwoDimensional", "alignToTopStart()", "Placement relative to the anchor's bounds — see behavior notes below."),
        ShowroomProperty("offsetX", "Int", "0", "Horizontal dp offset — meaning depends on alignment (see Notes)."),
        ShowroomProperty("offsetY", "Int", "0", "Vertical dp offset — meaning depends on alignment."),
        ShowroomProperty("focusable", "Boolean", "false", "Whether the popup can take focus. With true the popup captures the tap that dismisses it, so a tap on the anchor only closes the popup; with false that tap also reaches the anchor, and a TogglePopup wired to it reopens the popup right after the dismissal closed it."),
        ShowroomProperty("dismissOnBackPress", "Boolean", "true", "Whether the back gesture dismisses it. It reaches only a focusable popup, so with the default focusable = false going back does not close it."),
        ShowroomProperty("dismissOnClickOutside", "Boolean", "true", "Whether tapping outside dismisses it."),
    ),
    triggers = "none. events declared on this tile are never fired — wire events on the anchor and popup tiles instead.",
    notes = "the meaning of offsetX/offsetY is not uniform across alignment values: Top*/Bottom* alignments put the popup fully above/below the anchor with offsetY as the gap; CenterStart/CenterEnd put it fully to the side with offsetX as the gap (mirrored in RTL); corner alignments flush-align the matching edges, with offsetX as a plain translation (mirrored in RTL too). The final position is always clamped to the window — a popup can never be pushed off screen. Dismissal by gesture sets expanded to false locally, no round trip; programmatic open/close is via TogglePopup pointed at this tile's id, typically wired to the anchor's click — set focusable = true so that a tap on the anchor while the popup is open closes it instead of reopening it. popupTiles renders completely unstyled — add a Card or a styled Box inside if you want a visible surface behind the content.",
)

private fun tileSearchBar() = ShowroomCatalogData(
    category = "Feedback & overlays",
    properties = listOf(
        ShowroomProperty("query", "String", "\"\"", "Current search text."),
        ShowroomProperty("placeholder", "String?", "null", "Shown when query is empty."),
        ShowroomProperty("leadingIcon", "tile block?", "null", "Any tile in the leading slot (not just IconSchema). Only the last tile of the block is used."),
        ShowroomProperty("trailingIcon", "tile block?", "null", "Any tile in the trailing slot — cross-fades out for a built-in clear button once query has text, see Notes. Only the last tile of the block is used."),
        ShowroomProperty("clearIconStyle", "Style (OUTLINED/ROUNDED/SHARP)", "outlinedSearchBarClearIcon()", "Glyph style variant of the built-in clear icon shown once query has text."),
        ShowroomProperty("shape", "ShapeSchema?", "null (extra-large theme shape)", "Shape of the field's surface and of the dropdown."),
        ShowroomProperty("containerColor", "ColorSchema?", "null", "Color of the surface (default surfaceContainerHigh)."),
        ShowroomProperty("contentColor", "ColorSchema?", "null (follows containerColor)", "Color of the typed text, the placeholder, the icons and the suggestions. null uses the color that goes with a theme containerColor (such as onPrimary on primary); on any other color the field keeps the theme's default text colors, so set it on a dark hex container."),
        ShowroomProperty("tonalElevation, shadowElevation", "ElevationSchema?", "null", "elevation(...) of the surface."),
        ShowroomProperty("border", "BorderStrokeSchema?", "null", "borderStroke(color, thickness) along the surface's shape."),
        ShowroomProperty("suggestions", "tile block?", "null", "Child tiles drawn in a docked dropdown right under the field, as wide as the field, while expanded is true. Findable by id and updatable with UpdateTiles. No suggestions never draws the dropdown. A suggestion reacts to a tap only if its tile fires a trigger: SimpleText fires none, so wrap it in a Box with an onClick event."),
        ShowroomProperty("expanded", "Boolean?", "null (collapsed)", "Whether the dropdown is open. Focusing the field expands it (when there are suggestions); a search, a tap outside or Back collapses it; the server can set it with UpdateTiles."),
    ),
    triggers = "OnQueryChanged (every keystroke, new text as incoming data — clearing also fires it, with an empty string), OnQueryCleared (clear button pressed, fires right before OnQueryChanged above), OnSearch (IME \"Search\" pressed, current query as incoming data), OnSearchBarExpand and OnSearchBarCollapse (once each time the dropdown opens or closes, each only if an event for it is declared).",
    notes = "without suggestions the tile is only the input field; a full-screen expanded search bar is not supported. leadingIcon/trailingIcon accept any tile, not just an icon — the one exception among all icon-bearing fields across the tile catalog. The trailing slot is shared with a built-in clear button: while query is empty it shows trailingIcon (if set); as soon as there's text it cross-fades to clear, so a custom trailing icon and the clear button are never visible together. To show results in the page instead of suggestions, pair it with a LazyColumn/Column's filterChildrenByTerm, as in the example.",
)

private fun tileDockedSearchBar() = ShowroomCatalogData(
    category = "Feedback & overlays",
    properties = listOf(
        ShowroomProperty("query", "String", "\"\"", "Text in the input. Defaults to empty; typing keeps it in the client."),
        ShowroomProperty("placeholder", "String?", "null", "Text shown while the query is empty. Defaults to none."),
        ShowroomProperty("leadingIcon", "TileSchema?", "null", "Declares the tile drawn in the leading slot. Only the last tile of the block is used. Defaults to none."),
        ShowroomProperty("trailingIcon", "TileSchema?", "null", "Declares the tile drawn in the trailing slot while the query is empty. Only the last tile of the block is used. Defaults to none."),
        ShowroomProperty("clearIconStyle", "SearchBarTileSchema.Style", "SearchBarTileSchema.Style.OUTLINED", "Glyph style of the clear button; see outlinedSearchBarClearIcon. Defaults to outlined."),
        ShowroomProperty("containerColor", "ColorSchema?", "null", "Container color. Defaults to the Compose default."),
        ShowroomProperty("dividerColor", "ColorSchema?", "null", "Divider color between input and panel. Defaults to the Compose default."),
        ShowroomProperty("tonalElevation", "ElevationSchema?", "null", "Tonal elevation. Defaults to the Compose default."),
        ShowroomProperty("shadowElevation", "ElevationSchema?", "null", "Shadow elevation. Defaults to the Compose default."),
        ShowroomProperty("suggestions", "List<TileSchema>?", "null", "Declares the tiles shown in the expanded panel. Defaults to none. A suggestion reacts to a tap only if its tile fires a trigger: SimpleText fires none, so wrap it in a Box with an onClick event."),
        ShowroomProperty("expanded", "Boolean?", "null", "Whether the panel is open. Defaults to null, which is false."),
        ShowroomProperty("enabled", "Boolean?", "null", "false disables the input and its clear button. Defaults to null, which is true."),
        ShowroomProperty("shape", "ShapeSchema?", "null", "Shape of the bar and its panel. Defaults to SearchBarDefaults.dockedShape."),
    ),
    triggers = "OnQueryChangedEventTrigger — on every keystroke, with the new text as the incoming data; pressing clear also fires it, with an empty string. OnQueryClearedEventTrigger — when the clear button is pressed, right before the query-changed trigger above. OnSearchEventTrigger — when the IME \"Search\" action is pressed, with the current query as the incoming data. It also collapses the panel. OnSearchBarExpandEventTrigger and OnSearchBarCollapseEventTrigger — once each time the search bar expands or collapses, only if an event for it is declared.",
    notes = "typing dispatches a local event that updates the holder, so the text survives without a round trip to the server; the clear button (shown once query has text, drawn in the clearIconStyle glyph style) empties it. leadingIcon is an arbitrary tile in the leading slot; the trailing slot shows trailingIcon while query is empty and the clear button once it has text. containerColor and dividerColor are the two colors of Compose's SearchBarColors, tonalElevation and shadowElevation its elevations, and enabled false disables the input and its clear button (true when null); each left null keeps the Compose default. suggestions is the block of child tiles shown in the expanded panel; the server sets expanded with UpdateTiles and the holder keeps the state, so expanding and collapsing by gesture needs no round trip. The suggestion tiles can be found by their ids and updated with UpdateTiles. shape is the shape of the docked bar and its panel; null keeps SearchBarDefaults.dockedShape.",
)

private fun tileExpandedFullScreenSearchBar() = ShowroomCatalogData(
    category = "Feedback & overlays",
    properties = listOf(
        ShowroomProperty("query", "String", "\"\"", "Text in the input. Defaults to empty; typing keeps it in the client."),
        ShowroomProperty("placeholder", "String?", "null", "Text shown while the query is empty. Defaults to none."),
        ShowroomProperty("leadingIcon", "TileSchema?", "null", "Declares the tile drawn in the leading slot. Only the last tile of the block is used. Defaults to none."),
        ShowroomProperty("trailingIcon", "TileSchema?", "null", "Declares the tile drawn in the trailing slot while the query is empty. Only the last tile of the block is used. Defaults to none."),
        ShowroomProperty("clearIconStyle", "SearchBarTileSchema.Style", "SearchBarTileSchema.Style.OUTLINED", "Glyph style of the clear button; see outlinedSearchBarClearIcon. Defaults to outlined."),
        ShowroomProperty("containerColor", "ColorSchema?", "null", "Container color. Defaults to the Compose default."),
        ShowroomProperty("dividerColor", "ColorSchema?", "null", "Divider color between input and panel. Defaults to the Compose default."),
        ShowroomProperty("tonalElevation", "ElevationSchema?", "null", "Tonal elevation. Defaults to the Compose default."),
        ShowroomProperty("shadowElevation", "ElevationSchema?", "null", "Shadow elevation. Defaults to the Compose default."),
        ShowroomProperty("suggestions", "List<TileSchema>?", "null", "Declares the tiles shown in the expanded panel. Defaults to none. A suggestion reacts to a tap only if its tile fires a trigger: SimpleText fires none, so wrap it in a Box with an onClick event."),
        ShowroomProperty("expanded", "Boolean?", "null", "Whether the panel is open. Defaults to null, which is false."),
        ShowroomProperty("enabled", "Boolean?", "null", "false disables the input and its clear button. Defaults to null, which is true."),
        ShowroomProperty("collapsedShape", "ShapeSchema?", "null", "Shape of the collapsed bar. Defaults to SearchBarDefaults.inputFieldShape."),
        ShowroomProperty("dismissOnBackPress", "Boolean?", "null", "false keeps the expanded surface on Back and on the Escape key. Defaults to null, which is true."),
        ShowroomProperty("dismissOnClickOutside", "Boolean?", "null", "Passed to the dialog, but it changes nothing: the expanded surface covers the screen, so no tap is outside it. Defaults to null, which is true."),
    ),
    triggers = "OnQueryChangedEventTrigger — on every keystroke, with the new text as the incoming data; pressing clear also fires it, with an empty string. OnQueryClearedEventTrigger — when the clear button is pressed, right before the query-changed trigger above. OnSearchEventTrigger — when the IME \"Search\" action is pressed, with the current query as the incoming data. The surface stays open: set expanded to false to close it. OnSearchBarExpandEventTrigger and OnSearchBarCollapseEventTrigger — once each time the search bar expands or collapses, only if an event for it is declared.",
    notes = "typing dispatches a local event that updates the holder, so the text survives without a round trip to the server; the clear button (shown once query has text, drawn in the clearIconStyle glyph style) empties it. leadingIcon is an arbitrary tile in the leading slot; the trailing slot shows trailingIcon while query is empty and the clear button once it has text. containerColor and dividerColor are the two colors of Compose's SearchBarColors, tonalElevation and shadowElevation its elevations, and enabled false disables the input and its clear button (true when null); each left null keeps the Compose default. suggestions is the block of child tiles shown in the expanded panel; the server sets expanded with UpdateTiles and the holder keeps the state, so expanding and collapsing by gesture needs no round trip. The suggestion tiles can be found by their ids and updated with UpdateTiles. collapsedShape is the shape of the bar while collapsed (SearchBarDefaults.inputFieldShape when null); dismissOnBackPress and dismissOnClickOutside are the matching DialogProperties of the expanded surface (true when null); dismissOnBackPress also covers the Escape key on the field, and dismissOnClickOutside changes nothing, as the surface covers the screen.",
)

private fun tileSystemBroadcastListener() = ShowroomCatalogData(
    category = "Feedback & overlays",
    properties = listOf(
        ShowroomProperty("tiles", "tile block", "required", "Children, hosted in a Box."),
    ),
    triggers = "OnSystemBroadcast — fired per broadcast received, carrying the broadcast's own id (so events can be wired per broadcast) with the payload as incoming data.",
    notes = "this is how host-app signals (push notifications, connectivity changes, anything the app publishes on the system broadcast channel — see architecture.md §4) drive server-declared event flows. The subscription lives only as long as the tile is composed — off screen, broadcasts aren't observed. Multiple instances across different screens each react independently to the same broadcast.",
)

private fun tileTooltip() = ShowroomCatalogData(
    category = "Feedback & overlays",
    properties = listOf(
        ShowroomProperty("tiles", "tile block", "required", "The anchor content."),
        ShowroomProperty("text", "String", "required", "Tooltip text."),
        ShowroomProperty("position", "Position (ABOVE/BELOW/LEFT/RIGHT/START/END)", "tooltipPositionAbove()", "Where the tooltip appears relative to the anchor."),
        ShowroomProperty("spacing", "Int?", "null (Material default)", "Gap from the anchor, dp."),
        ShowroomProperty("showCaret", "Boolean", "false", "Whether to show the little pointer arrow."),
        ShowroomProperty("maxWidth", "Int?", "null", "Maximum tooltip width, dp."),
        ShowroomProperty("shape", "ShapeSchema?", "null", "Overrides the tooltip surface's shape."),
        ShowroomProperty("contentColor", "ColorSchema?", "null", "Overrides the tooltip text color."),
        ShowroomProperty("containerColor", "ColorSchema?", "null", "Overrides the tooltip surface color."),
        ShowroomProperty("tonalElevation", "ElevationSchema?", "null (0dp)", "Tonal elevation of the tooltip surface, elevation(...)."),
        ShowroomProperty("shadowElevation", "ElevationSchema?", "null (0dp)", "Shadow elevation of the tooltip surface, elevation(...)."),
        ShowroomProperty("focusable", "Boolean?", "null (false)", "true makes the tooltip consume touch while shown and move accessibility focus into it. Android only: Material ignores it on the other platforms."),
        ShowroomProperty("enableUserInput", "Boolean?", "null (true)", "false stops a long press, hover or keyboard focus on the anchor from showing the tooltip."),
        ShowroomProperty("hasAction", "Boolean?", "null (false)", "Tells Material the tooltip contains an action, which forces it focusable for assistive technology. Android only, like focusable."),
    ),
    triggers = "OnTooltipDismiss — when the user taps outside the shown tooltip, which dismisses it, and only if an event for it is declared (a tooltip that goes away on its own, a moment after a long press or when the pointer leaves, does not fire it). Other events declared on this tile are never fired — wire events on the wrapped tiles.",
    notes = "style/visibility apply to the TooltipBox (the anchor), not to the tooltip surface — that's controlled by shape/contentColor/containerColor above. Only plain tooltips are supported, no rich variant with a title/actions.",
)

private fun tileAnimatedTransform() = ShowroomCatalogData(
    category = "Animation",
    properties = listOf(
        ShowroomProperty("from", "AnimatedValuesSchema", "empty", "Values at progress 0 of a normal iteration."),
        ShowroomProperty("to", "AnimatedValuesSchema", "empty", "Values at progress 1."),
        ShowroomProperty("keyframes", "List<AnimationKeyframeSchema>?", "null", "Intermediate sets, each at a fraction strictly between 0 and 1."),
        ShowroomProperty("spec", "AnimationSpecSchema (Tween/Spring)", "Tween()", "Timing of one iteration; a tween honours the speed of PlayAnimation, a spring does not."),
        ShowroomProperty("iterations", "AnimationIterations — finiteIterations(n), infiniteIterations()", "finiteIterations(1)", "How many iterations to run; a finite count of 0 or less runs once."),
        ShowroomProperty("direction", "AnimationDirection — normalDirection(), reverseDirection(), alternateDirection()", "normal", "Which way each iteration runs."),
        ShowroomProperty("delayMillis", "Int", "0", "Wait before the first iteration of a run, in ms."),
        ShowroomProperty("autoPlay", "Boolean", "false", "Start on first composition."),
        ShowroomProperty("transformOriginX / transformOriginY", "Float", "0.5f", "Pivot of rotation and scale as a fraction of the width and height."),
        ShowroomProperty("tiles", "List<TileSchema>", "required", "The animated children."),
    ),
    triggers = "OnDisplay (once, on first composition), OnAnimationStart (a run starts — a play event or autoPlay; not on resume), OnAnimationRepeat (start of every iteration after the first; the iteration number is the incoming data), OnAnimationEnd (a finite animation completes its last iteration), OnAnimationCancel (a running animation is stopped, or the tile leaves composition while running). A pause fires none.",
    notes = "Each property interpolates linearly in progress between consecutive sets (from, the sorted keyframes that set it, to); a property absent from a set takes its neutral value there and one absent from every set is never touched. Translation is in dp, rotation in degrees, alpha is clamped to 0..1. PlayAnimation with its defaults restarts in every state. SeekAnimation sets the time position and leaves the animation paused. A speed of 0, negative or NaN counts as 1.",
)

private fun tileAnimatedVisibility() = ShowroomCatalogData(
    category = "Animation",
    properties = listOf(
        ShowroomProperty("visible", "Boolean", "true", "Whether the children are shown."),
        ShowroomProperty("enter", "List<EnterTransitionSchema>", "emptyList()", "Transitions combined when the children appear."),
        ShowroomProperty("exit", "List<ExitTransitionSchema>", "emptyList()", "Transitions combined when the children disappear."),
        ShowroomProperty("tiles", "List<TileSchema>", "required", "The children shown and hidden."),
    ),
    triggers = "OnDisplay (once), OnAnimationStart (an enter or exit transition starts), OnAnimationEnd (it finishes), OnAnimationCancel (interrupted by another change of the flag, or the tile leaves composition mid-transition).",
    notes = "A tile first composed with visible = true shows its children at once, without running enter. An empty list means no animation in that direction. PlayAnimation addressed to the tile sets the flag to true (or false with reverse = true); the other animation events do nothing here.",
)

private fun tileAnimatedContent() = ShowroomCatalogData(
    category = "Animation",
    properties = listOf(
        ShowroomProperty("currentKey", "String", "required", "Key of the entry to show."),
        ShowroomProperty("contents", "AnimatedContentScope.() -> Unit — content(key) { tiles }", "required", "The keyed entries."),
        ShowroomProperty("transition", "ContentTransitionSchema", "ContentTransitionSchema()", "Enter and exit transitions of the swap; fadeThrough() is a ready crossfade."),
    ),
    triggers = "OnDisplay (once), OnAnimationStart (a swap starts), OnAnimationEnd (it finishes), OnAnimationCancel (interrupted by another change of currentKey).",
    notes = "A currentKey that matches no entry renders nothing and logs a warning; with two entries on the same key the first is used. Setting currentKey to the value it already has runs no transition. The animation control events do nothing on this tile.",
)
