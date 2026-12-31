package dev.catbit.mosaic.server.builder

import dev.catbit.mosaic.core.data.schemas.animation.AnimationDirection
import dev.catbit.mosaic.core.data.schemas.animation.AnimationIterations
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnPageChangedEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnScrolledEventTrigger
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema.Style
import dev.catbit.mosaic.core.data.schemas.text.FontFamilySchema
import dev.catbit.mosaic.core.data.schemas.text.FontStyleSchema
import dev.catbit.mosaic.core.data.schemas.text.FontWeightSchema
import dev.catbit.mosaic.core.data.schemas.text.TextAlignSchema
import dev.catbit.mosaic.core.data.schemas.text.TextDecorationSchema
import dev.catbit.mosaic.core.data.schemas.text.TextOverflowSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlendModeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurEdgeTreatmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterQualitySchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemIconPositionSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StrokeCapSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleableStateSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.TopAppBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ExtendedFloatingActionButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonMenuTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconToggleButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SplitButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ToggleButtonTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.AssistChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.FilterChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.SuggestionChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.CardTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlexBoxTileSchema.FlexAlignContentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlexBoxTileSchema.FlexAlignItemsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlexBoxTileSchema.FlexDirectionSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlexBoxTileSchema.FlexJustifyContentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlexBoxTileSchema.FlexWrapSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlowRowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.GridTileSchema.GridFlowSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.GridTileSchema.GridTrackSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PagerTileSchema.PageSizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.AsyncImageTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.ImageTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DatePickerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DateRangePickerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DropdownListTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TextFieldTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TimePickerTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.ShortNavigationBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.TabsTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.SearchBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.BaselineShiftSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.PlaceholderVerticalAlignSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.tooltip.TooltipTileSchema
import dev.catbit.mosaic.core.data.schemas.typography.TypographySchema
import dev.catbit.mosaic.server.builder.animation.alternateDirection
import dev.catbit.mosaic.server.builder.animation.infiniteIterations
import dev.catbit.mosaic.server.builder.animation.normalDirection
import dev.catbit.mosaic.server.builder.animation.reverseDirection
import dev.catbit.mosaic.server.builder.color.themeColorBackground
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.themeColorErrorContainer
import dev.catbit.mosaic.server.builder.color.themeColorInverseOnSurface
import dev.catbit.mosaic.server.builder.color.themeColorInversePrimary
import dev.catbit.mosaic.server.builder.color.themeColorInverseSurface
import dev.catbit.mosaic.server.builder.color.themeColorOnBackground
import dev.catbit.mosaic.server.builder.color.themeColorOnError
import dev.catbit.mosaic.server.builder.color.themeColorOnErrorContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimary
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimaryFixed
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimaryFixedVariant
import dev.catbit.mosaic.server.builder.color.themeColorOnSecondary
import dev.catbit.mosaic.server.builder.color.themeColorOnSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSecondaryFixed
import dev.catbit.mosaic.server.builder.color.themeColorOnSecondaryFixedVariant
import dev.catbit.mosaic.server.builder.color.themeColorOnSurface
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiary
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryFixed
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryFixedVariant
import dev.catbit.mosaic.server.builder.color.themeColorOutline
import dev.catbit.mosaic.server.builder.color.themeColorOutlineVariant
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryFixed
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryFixedDim
import dev.catbit.mosaic.server.builder.color.themeColorScrim
import dev.catbit.mosaic.server.builder.color.themeColorSecondary
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryFixed
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryFixedDim
import dev.catbit.mosaic.server.builder.color.themeColorSurface
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceBright
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainer
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHigh
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHighest
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerLow
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerLowest
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceDim
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceTint
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryFixed
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryFixedDim
import dev.catbit.mosaic.server.builder.icon.outlinedIcon
import dev.catbit.mosaic.server.builder.icon.roundedIcon
import dev.catbit.mosaic.server.builder.icon.sharpIcon
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToCenter
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToEnd
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToStart
import dev.catbit.mosaic.server.builder.placement.alignToBottomCenter
import dev.catbit.mosaic.server.builder.placement.alignToBottomEnd
import dev.catbit.mosaic.server.builder.placement.alignToBottomStart
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.placement.alignToCenterEnd
import dev.catbit.mosaic.server.builder.placement.alignToCenterStart
import dev.catbit.mosaic.server.builder.placement.alignToTopCenter
import dev.catbit.mosaic.server.builder.placement.alignToTopEnd
import dev.catbit.mosaic.server.builder.placement.alignToTopStart
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToBottom
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToTop
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallyToEnd
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallyToStart
import dev.catbit.mosaic.server.builder.placement.arrangeSpaceAround
import dev.catbit.mosaic.server.builder.placement.arrangeSpaceBetween
import dev.catbit.mosaic.server.builder.placement.arrangeSpaceEvenly
import dev.catbit.mosaic.server.builder.placement.arrangeToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallyToBottom
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallyToTop
import dev.catbit.mosaic.server.builder.style.blendModeClear
import dev.catbit.mosaic.server.builder.style.blendModeColor
import dev.catbit.mosaic.server.builder.style.blendModeColorBurn
import dev.catbit.mosaic.server.builder.style.blendModeColorDodge
import dev.catbit.mosaic.server.builder.style.blendModeDarken
import dev.catbit.mosaic.server.builder.style.blendModeDifference
import dev.catbit.mosaic.server.builder.style.blendModeDst
import dev.catbit.mosaic.server.builder.style.blendModeDstAtop
import dev.catbit.mosaic.server.builder.style.blendModeDstIn
import dev.catbit.mosaic.server.builder.style.blendModeDstOut
import dev.catbit.mosaic.server.builder.style.blendModeDstOver
import dev.catbit.mosaic.server.builder.style.blendModeExclusion
import dev.catbit.mosaic.server.builder.style.blendModeHardlight
import dev.catbit.mosaic.server.builder.style.blendModeHue
import dev.catbit.mosaic.server.builder.style.blendModeLighten
import dev.catbit.mosaic.server.builder.style.blendModeLuminosity
import dev.catbit.mosaic.server.builder.style.blendModeModulate
import dev.catbit.mosaic.server.builder.style.blendModeMultiply
import dev.catbit.mosaic.server.builder.style.blendModeOverlay
import dev.catbit.mosaic.server.builder.style.blendModePlus
import dev.catbit.mosaic.server.builder.style.blendModeSaturation
import dev.catbit.mosaic.server.builder.style.blendModeScreen
import dev.catbit.mosaic.server.builder.style.blendModeSoftlight
import dev.catbit.mosaic.server.builder.style.blendModeSrc
import dev.catbit.mosaic.server.builder.style.blendModeSrcAtop
import dev.catbit.mosaic.server.builder.style.blendModeSrcIn
import dev.catbit.mosaic.server.builder.style.blendModeSrcOut
import dev.catbit.mosaic.server.builder.style.blendModeSrcOver
import dev.catbit.mosaic.server.builder.style.blendModeXor
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.style.containerInsetsCaptionBar
import dev.catbit.mosaic.server.builder.style.containerInsetsDisplayCutout
import dev.catbit.mosaic.server.builder.style.containerInsetsIme
import dev.catbit.mosaic.server.builder.style.containerInsetsNavigationBar
import dev.catbit.mosaic.server.builder.style.containerInsetsStatusBar
import dev.catbit.mosaic.server.builder.style.containerInsetsSystemBars
import dev.catbit.mosaic.server.builder.style.containerInsetsWaterfall
import dev.catbit.mosaic.server.builder.style.elevationLevel0
import dev.catbit.mosaic.server.builder.style.elevationLevel1
import dev.catbit.mosaic.server.builder.style.elevationLevel2
import dev.catbit.mosaic.server.builder.style.elevationLevel3
import dev.catbit.mosaic.server.builder.style.elevationLevel4
import dev.catbit.mosaic.server.builder.style.elevationLevel5
import dev.catbit.mosaic.server.builder.style.filterQualityHigh
import dev.catbit.mosaic.server.builder.style.filterQualityLow
import dev.catbit.mosaic.server.builder.style.filterQualityMedium
import dev.catbit.mosaic.server.builder.style.filterQualityNone
import dev.catbit.mosaic.server.builder.style.navigationItemIconPositionStart
import dev.catbit.mosaic.server.builder.style.navigationItemIconPositionTop
import dev.catbit.mosaic.server.builder.style.rectangleBlurEdge
import dev.catbit.mosaic.server.builder.style.rectangleShape
import dev.catbit.mosaic.server.builder.style.themeShapeExtraExtraLarge
import dev.catbit.mosaic.server.builder.style.themeShapeExtraLarge
import dev.catbit.mosaic.server.builder.style.themeShapeExtraLargeIncreased
import dev.catbit.mosaic.server.builder.style.themeShapeExtraSmall
import dev.catbit.mosaic.server.builder.style.themeShapeLarge
import dev.catbit.mosaic.server.builder.style.themeShapeLargeIncreased
import dev.catbit.mosaic.server.builder.style.themeShapeMedium
import dev.catbit.mosaic.server.builder.style.themeShapeSmall
import dev.catbit.mosaic.server.builder.style.toggleableIndeterminate
import dev.catbit.mosaic.server.builder.style.toggleableOff
import dev.catbit.mosaic.server.builder.style.toggleableOn
import dev.catbit.mosaic.server.builder.style.unboundedBlurEdge
import dev.catbit.mosaic.server.builder.text.blackFontWeight
import dev.catbit.mosaic.server.builder.text.boldFontWeight
import dev.catbit.mosaic.server.builder.text.centerTextAlign
import dev.catbit.mosaic.server.builder.text.clipTextOverflow
import dev.catbit.mosaic.server.builder.text.cursiveFontFamily
import dev.catbit.mosaic.server.builder.text.defaultFontFamily
import dev.catbit.mosaic.server.builder.text.ellipsisTextOverflow
import dev.catbit.mosaic.server.builder.text.endTextAlign
import dev.catbit.mosaic.server.builder.text.extraBoldFontWeight
import dev.catbit.mosaic.server.builder.text.extraLightFontWeight
import dev.catbit.mosaic.server.builder.text.italicFontStyle
import dev.catbit.mosaic.server.builder.text.justifyTextAlign
import dev.catbit.mosaic.server.builder.text.leftTextAlign
import dev.catbit.mosaic.server.builder.text.lightFontWeight
import dev.catbit.mosaic.server.builder.text.lineThroughTextDecoration
import dev.catbit.mosaic.server.builder.text.mediumFontWeight
import dev.catbit.mosaic.server.builder.text.monospaceFontFamily
import dev.catbit.mosaic.server.builder.text.noneTextDecoration
import dev.catbit.mosaic.server.builder.text.normalFontStyle
import dev.catbit.mosaic.server.builder.text.normalFontWeight
import dev.catbit.mosaic.server.builder.text.rightTextAlign
import dev.catbit.mosaic.server.builder.text.sansSerifFontFamily
import dev.catbit.mosaic.server.builder.text.semiBoldFontWeight
import dev.catbit.mosaic.server.builder.text.serifFontFamily
import dev.catbit.mosaic.server.builder.text.startTextAlign
import dev.catbit.mosaic.server.builder.text.thinFontWeight
import dev.catbit.mosaic.server.builder.text.underlineTextDecoration
import dev.catbit.mosaic.server.builder.text.visibleTextOverflow
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.centerAlignedTopAppBar
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.defaultTopAppBar
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.enterAlwaysScrollBehavior
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.exitUntilCollapsedScrollBehavior
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.largeTopAppBar
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.mediumTopAppBar
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.pinnedScrollBehavior
import dev.catbit.mosaic.server.builder.tile.builders.buttons.defaultExtendedFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.defaultFabMenuSize
import dev.catbit.mosaic.server.builder.tile.builders.buttons.defaultFloatingActionButon
import dev.catbit.mosaic.server.builder.tile.builders.buttons.defaultIconButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.defaultIconToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.defaultToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.elevatedButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.elevatedSplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.elevatedToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.expressiveMediumFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.extraLargeSplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.extraSmallSplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledIconButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledIconToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledSplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalIconButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalIconToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.iconAtEnd
import dev.catbit.mosaic.server.builder.tile.builders.buttons.iconAtStart
import dev.catbit.mosaic.server.builder.tile.builders.buttons.largeExtendedFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.largeFabMenuSize
import dev.catbit.mosaic.server.builder.tile.builders.buttons.largeFloatingActionButon
import dev.catbit.mosaic.server.builder.tile.builders.buttons.largeFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.largeSplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.mediumExtendedFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.mediumFabMenuSize
import dev.catbit.mosaic.server.builder.tile.builders.buttons.mediumFloatingActionButon
import dev.catbit.mosaic.server.builder.tile.builders.buttons.mediumSplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedIconButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedIconToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedSplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.smallExtendedFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.smallFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.smallSplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.standardFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.tonalSplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.tonalToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.chips.defaultAssistChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.defaultFilterChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.defaultSuggestionChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.elevatedAssistChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.elevatedFilterChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.elevatedSuggestionChip
import dev.catbit.mosaic.server.builder.tile.builders.grouping.defaultCard
import dev.catbit.mosaic.server.builder.tile.builders.grouping.elevatedCard
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexAlignContentCenter
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexAlignContentEnd
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexAlignContentSpaceAround
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexAlignContentSpaceBetween
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexAlignContentStart
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexAlignContentStretch
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexAlignItemsBaseline
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexAlignItemsCenter
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexAlignItemsEnd
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexAlignItemsStart
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexAlignItemsStretch
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexDirectionColumn
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexDirectionColumnReverse
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexDirectionRow
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexDirectionRowReverse
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexJustifyCenter
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexJustifyEnd
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexJustifySpaceAround
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexJustifySpaceBetween
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexJustifySpaceEvenly
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexJustifyStart
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexNoWrap
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexWrap
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexWrapReverse
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flowGridThroughColumns
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flowGridThroughRows
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flowOverflowClip
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flowOverflowVisible
import dev.catbit.mosaic.server.builder.tile.builders.grouping.gridColumnAuto
import dev.catbit.mosaic.server.builder.tile.builders.grouping.gridColumnMaxContent
import dev.catbit.mosaic.server.builder.tile.builders.grouping.gridColumnMinContent
import dev.catbit.mosaic.server.builder.tile.builders.grouping.gridRowAuto
import dev.catbit.mosaic.server.builder.tile.builders.grouping.gridRowMaxContent
import dev.catbit.mosaic.server.builder.tile.builders.grouping.gridRowMinContent
import dev.catbit.mosaic.server.builder.tile.builders.grouping.outlinedCard
import dev.catbit.mosaic.server.builder.tile.builders.grouping.pageFill
import dev.catbit.mosaic.server.builder.tile.builders.image.cropContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.fillBoundsContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.fillHeightContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.fillWidthContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.fitContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.imageCropContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.imageFillBoundsContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.imageFillHeightContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.imageFillWidthContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.imageFitContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.imageInsideContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.insideContentScale
import dev.catbit.mosaic.server.builder.tile.builders.inputs.errorDatePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.errorDropdownList
import dev.catbit.mosaic.server.builder.tile.builders.inputs.errorTextField
import dev.catbit.mosaic.server.builder.tile.builders.inputs.errorTimePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.filledDatePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.filledDropdownList
import dev.catbit.mosaic.server.builder.tile.builders.inputs.filledTextField
import dev.catbit.mosaic.server.builder.tile.builders.inputs.filledTimePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.horizontalTimePickerLayout
import dev.catbit.mosaic.server.builder.tile.builders.inputs.inputDatePickerMode
import dev.catbit.mosaic.server.builder.tile.builders.inputs.inputDateRangePickerMode
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardCapitalizationNone
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardCapitalizationWords
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardImeActionDefault
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardImeActionDone
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardImeActionGo
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardImeActionNext
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardImeActionNone
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardImeActionPrevious
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardImeActionSearch
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardImeActionSend
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardImeActionUnspecified
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardTypeAscii
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardTypeDecimal
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardTypeEmail
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardTypeNumber
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardTypeNumberPassword
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardTypePassword
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardTypePhone
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardTypeText
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardTypeUnspecified
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardTypeUri
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardVisualTransformationNone
import dev.catbit.mosaic.server.builder.tile.builders.inputs.keyboardVisualTransformationPassword
import dev.catbit.mosaic.server.builder.tile.builders.inputs.normalDatePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.normalDropdownList
import dev.catbit.mosaic.server.builder.tile.builders.inputs.normalTextField
import dev.catbit.mosaic.server.builder.tile.builders.inputs.normalTimePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.outlinedDatePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.outlinedDatePickerIcon
import dev.catbit.mosaic.server.builder.tile.builders.inputs.outlinedDropdownList
import dev.catbit.mosaic.server.builder.tile.builders.inputs.outlinedTextField
import dev.catbit.mosaic.server.builder.tile.builders.inputs.outlinedTimePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.outlinedTimePickerIcon
import dev.catbit.mosaic.server.builder.tile.builders.inputs.pickerDatePickerMode
import dev.catbit.mosaic.server.builder.tile.builders.inputs.pickerDateRangePickerMode
import dev.catbit.mosaic.server.builder.tile.builders.inputs.roundedDatePickerIcon
import dev.catbit.mosaic.server.builder.tile.builders.inputs.roundedTimePickerIcon
import dev.catbit.mosaic.server.builder.tile.builders.inputs.sharpDatePickerIcon
import dev.catbit.mosaic.server.builder.tile.builders.inputs.sharpTimePickerIcon
import dev.catbit.mosaic.server.builder.tile.builders.inputs.verticalTimePickerLayout
import dev.catbit.mosaic.server.builder.tile.builders.navigation.iconAboveLabel
import dev.catbit.mosaic.server.builder.tile.builders.navigation.iconBeforeLabel
import dev.catbit.mosaic.server.builder.tile.builders.navigation.primaryTabs
import dev.catbit.mosaic.server.builder.tile.builders.navigation.secondaryTabs
import dev.catbit.mosaic.server.builder.tile.builders.navigation.shortNavigationBarCentered
import dev.catbit.mosaic.server.builder.tile.builders.navigation.shortNavigationBarEqualWeight
import dev.catbit.mosaic.server.builder.tile.builders.progress.strokeCapButt
import dev.catbit.mosaic.server.builder.tile.builders.progress.strokeCapRound
import dev.catbit.mosaic.server.builder.tile.builders.progress.strokeCapSquare
import dev.catbit.mosaic.server.builder.tile.builders.search.outlinedSearchBarClearIcon
import dev.catbit.mosaic.server.builder.tile.builders.search.roundedSearchBarClearIcon
import dev.catbit.mosaic.server.builder.tile.builders.search.sharpSearchBarClearIcon
import dev.catbit.mosaic.server.builder.tile.builders.text.aboveBaselineInlineIconAlign
import dev.catbit.mosaic.server.builder.tile.builders.text.bottomInlineIconAlign
import dev.catbit.mosaic.server.builder.tile.builders.text.centerInlineIconAlign
import dev.catbit.mosaic.server.builder.tile.builders.text.subscriptBaselineShift
import dev.catbit.mosaic.server.builder.tile.builders.text.superscriptBaselineShift
import dev.catbit.mosaic.server.builder.tile.builders.text.textBottomInlineIconAlign
import dev.catbit.mosaic.server.builder.tile.builders.text.textCenterInlineIconAlign
import dev.catbit.mosaic.server.builder.tile.builders.text.textTopInlineIconAlign
import dev.catbit.mosaic.server.builder.tile.builders.text.topInlineIconAlign
import dev.catbit.mosaic.server.builder.tile.builders.tooltip.tooltipPositionAbove
import dev.catbit.mosaic.server.builder.tile.builders.tooltip.tooltipPositionBelow
import dev.catbit.mosaic.server.builder.tile.builders.tooltip.tooltipPositionEnd
import dev.catbit.mosaic.server.builder.tile.builders.tooltip.tooltipPositionLeft
import dev.catbit.mosaic.server.builder.tile.builders.tooltip.tooltipPositionRight
import dev.catbit.mosaic.server.builder.tile.builders.tooltip.tooltipPositionStart
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.server.builder.tile.invisible
import dev.catbit.mosaic.server.builder.tile.visible
import dev.catbit.mosaic.server.builder.trigger.on_page_changed.onPageChangedToAny
import dev.catbit.mosaic.server.builder.trigger.on_page_changed.onPageChangedToEnd
import dev.catbit.mosaic.server.builder.trigger.on_page_changed.onPageChangedToStart
import dev.catbit.mosaic.server.builder.trigger.on_scrolled.onScrolledToBottom
import dev.catbit.mosaic.server.builder.trigger.on_scrolled.onScrolledToEnd
import dev.catbit.mosaic.server.builder.trigger.on_scrolled.onScrolledToStart
import dev.catbit.mosaic.server.builder.trigger.on_scrolled.onScrolledToTop
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyBodySmall
import dev.catbit.mosaic.server.builder.typography.typographyDisplayLarge
import dev.catbit.mosaic.server.builder.typography.typographyDisplayMedium
import dev.catbit.mosaic.server.builder.typography.typographyDisplaySmall
import dev.catbit.mosaic.server.builder.typography.typographyHeadlineLarge
import dev.catbit.mosaic.server.builder.typography.typographyHeadlineMedium
import dev.catbit.mosaic.server.builder.typography.typographyHeadlineSmall
import dev.catbit.mosaic.server.builder.typography.typographyLabelLarge
import dev.catbit.mosaic.server.builder.typography.typographyLabelMedium
import dev.catbit.mosaic.server.builder.typography.typographyLabelSmall
import dev.catbit.mosaic.server.builder.typography.typographyTitleLarge
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleSmall
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

@Suppress("DEPRECATION")
class ValueHelpersTest {

    private fun assertEachReturnsItsValue(pairs: List<Pair<Any, Any>>) {
        pairs.forEach { (built, expected) -> assertEquals(expected, built) }
    }

    @Test
    fun everyAnimationValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                infiniteIterations() to AnimationIterations.Infinite,
                normalDirection() to AnimationDirection.Normal,
                reverseDirection() to AnimationDirection.Reverse,
                alternateDirection() to AnimationDirection.Alternate
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyColorValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                themeColorPrimary() to ColorSchema.Theme.Color.PRIMARY,
                themeColorOnPrimary() to ColorSchema.Theme.Color.ON_PRIMARY,
                themeColorPrimaryContainer() to ColorSchema.Theme.Color.PRIMARY_CONTAINER,
                themeColorOnPrimaryContainer() to ColorSchema.Theme.Color.ON_PRIMARY_CONTAINER,
                themeColorSecondary() to ColorSchema.Theme.Color.SECONDARY,
                themeColorOnSecondary() to ColorSchema.Theme.Color.ON_SECONDARY,
                themeColorSecondaryContainer() to ColorSchema.Theme.Color.SECONDARY_CONTAINER,
                themeColorOnSecondaryContainer() to ColorSchema.Theme.Color.ON_SECONDARY_CONTAINER,
                themeColorTertiary() to ColorSchema.Theme.Color.TERTIARY,
                themeColorOnTertiary() to ColorSchema.Theme.Color.ON_TERTIARY,
                themeColorTertiaryContainer() to ColorSchema.Theme.Color.TERTIARY_CONTAINER,
                themeColorOnTertiaryContainer() to ColorSchema.Theme.Color.ON_TERTIARY_CONTAINER,
                themeColorError() to ColorSchema.Theme.Color.ERROR,
                themeColorOnError() to ColorSchema.Theme.Color.ON_ERROR,
                themeColorErrorContainer() to ColorSchema.Theme.Color.ERROR_CONTAINER,
                themeColorOnErrorContainer() to ColorSchema.Theme.Color.ON_ERROR_CONTAINER,
                themeColorBackground() to ColorSchema.Theme.Color.BACKGROUND,
                themeColorOnBackground() to ColorSchema.Theme.Color.ON_BACKGROUND,
                themeColorSurface() to ColorSchema.Theme.Color.SURFACE,
                themeColorOnSurface() to ColorSchema.Theme.Color.ON_SURFACE,
                themeColorSurfaceVariant() to ColorSchema.Theme.Color.SURFACE_VARIANT,
                themeColorOnSurfaceVariant() to ColorSchema.Theme.Color.ON_SURFACE_VARIANT,
                themeColorOutline() to ColorSchema.Theme.Color.OUTLINE,
                themeColorOutlineVariant() to ColorSchema.Theme.Color.OUTLINE_VARIANT,
                themeColorScrim() to ColorSchema.Theme.Color.SCRIM,
                themeColorInverseSurface() to ColorSchema.Theme.Color.INVERSE_SURFACE,
                themeColorInverseOnSurface() to ColorSchema.Theme.Color.INVERSE_ON_SURFACE,
                themeColorInversePrimary() to ColorSchema.Theme.Color.INVERSE_PRIMARY,
                themeColorSurfaceDim() to ColorSchema.Theme.Color.SURFACE_DIM,
                themeColorSurfaceBright() to ColorSchema.Theme.Color.SURFACE_BRIGHT,
                themeColorSurfaceContainerLowest() to ColorSchema.Theme.Color.SURFACE_CONTAINER_LOWEST,
                themeColorSurfaceContainerLow() to ColorSchema.Theme.Color.SURFACE_CONTAINER_LOW,
                themeColorSurfaceContainer() to ColorSchema.Theme.Color.SURFACE_CONTAINER,
                themeColorSurfaceContainerHigh() to ColorSchema.Theme.Color.SURFACE_CONTAINER_HIGH,
                themeColorSurfaceContainerHighest() to ColorSchema.Theme.Color.SURFACE_CONTAINER_HIGHEST,
                themeColorSurfaceTint() to ColorSchema.Theme.Color.SURFACE_TINT,
                themeColorPrimaryFixed() to ColorSchema.Theme.Color.PRIMARY_FIXED,
                themeColorPrimaryFixedDim() to ColorSchema.Theme.Color.PRIMARY_FIXED_DIM,
                themeColorOnPrimaryFixed() to ColorSchema.Theme.Color.ON_PRIMARY_FIXED,
                themeColorOnPrimaryFixedVariant() to ColorSchema.Theme.Color.ON_PRIMARY_FIXED_VARIANT,
                themeColorSecondaryFixed() to ColorSchema.Theme.Color.SECONDARY_FIXED,
                themeColorSecondaryFixedDim() to ColorSchema.Theme.Color.SECONDARY_FIXED_DIM,
                themeColorOnSecondaryFixed() to ColorSchema.Theme.Color.ON_SECONDARY_FIXED,
                themeColorOnSecondaryFixedVariant() to ColorSchema.Theme.Color.ON_SECONDARY_FIXED_VARIANT,
                themeColorTertiaryFixed() to ColorSchema.Theme.Color.TERTIARY_FIXED,
                themeColorTertiaryFixedDim() to ColorSchema.Theme.Color.TERTIARY_FIXED_DIM,
                themeColorOnTertiaryFixed() to ColorSchema.Theme.Color.ON_TERTIARY_FIXED,
                themeColorOnTertiaryFixedVariant() to ColorSchema.Theme.Color.ON_TERTIARY_FIXED_VARIANT
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyIconValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                outlinedIcon() to Style.OUTLINED,
                roundedIcon() to Style.ROUNDED,
                sharpIcon() to Style.SHARP
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyAlignmentValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                alignVerticallyToTop() to AlignmentSchema.Vertical.Top,
                alignVerticallyToCenter() to AlignmentSchema.Vertical.Center,
                alignVerticallyToBottom() to AlignmentSchema.Vertical.Bottom,
                alignHorizontallyToStart() to AlignmentSchema.Horizontal.Start,
                alignHorizontallyToCenter() to AlignmentSchema.Horizontal.Center,
                alignHorizontallyToEnd() to AlignmentSchema.Horizontal.End,
                alignToTopStart() to AlignmentSchema.TwoDimensional.TopStart,
                alignToTopCenter() to AlignmentSchema.TwoDimensional.TopCenter,
                alignToTopEnd() to AlignmentSchema.TwoDimensional.TopEnd,
                alignToCenterStart() to AlignmentSchema.TwoDimensional.CenterStart,
                alignToCenter() to AlignmentSchema.TwoDimensional.Center,
                alignToCenterEnd() to AlignmentSchema.TwoDimensional.CenterEnd,
                alignToBottomStart() to AlignmentSchema.TwoDimensional.BottomStart,
                alignToBottomCenter() to AlignmentSchema.TwoDimensional.BottomCenter,
                alignToBottomEnd() to AlignmentSchema.TwoDimensional.BottomEnd
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyArrangementValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                arrangeVerticallyToTop() to ArrangementSchema.Vertical.Top,
                arrangeVerticallyToBottom() to ArrangementSchema.Vertical.Bottom,
                arrangeHorizontallyToStart() to ArrangementSchema.Horizontal.Start,
                arrangeHorizontallyToEnd() to ArrangementSchema.Horizontal.End,
                arrangeToCenter() to ArrangementSchema.HorizontalOrVertical.Center,
                arrangeSpaceEvenly() to ArrangementSchema.HorizontalOrVertical.SpaceEvenly,
                arrangeSpaceBetween() to ArrangementSchema.HorizontalOrVertical.SpaceBetween,
                arrangeSpaceAround() to ArrangementSchema.HorizontalOrVertical.SpaceAround
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyAppearanceValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                elevationLevel0() to ElevationSchema.Level.Value.LEVEL_0,
                elevationLevel1() to ElevationSchema.Level.Value.LEVEL_1,
                elevationLevel2() to ElevationSchema.Level.Value.LEVEL_2,
                elevationLevel3() to ElevationSchema.Level.Value.LEVEL_3,
                elevationLevel4() to ElevationSchema.Level.Value.LEVEL_4,
                elevationLevel5() to ElevationSchema.Level.Value.LEVEL_5,
                toggleableOn() to ToggleableStateSchema.ON,
                toggleableOff() to ToggleableStateSchema.OFF,
                toggleableIndeterminate() to ToggleableStateSchema.INDETERMINATE,
                navigationItemIconPositionTop() to NavigationItemIconPositionSchema.TOP,
                navigationItemIconPositionStart() to NavigationItemIconPositionSchema.START
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyBlurValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                rectangleBlurEdge() to BlurEdgeTreatmentSchema.Rectangle,
                unboundedBlurEdge() to BlurEdgeTreatmentSchema.Unbounded
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyContainerInsetsValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                containerInsetsSystemBars() to WindowInsetsSchema.SystemBars,
                containerInsetsCaptionBar() to WindowInsetsSchema.CaptionBar,
                containerInsetsStatusBar() to WindowInsetsSchema.StatusBar,
                containerInsetsNavigationBar() to WindowInsetsSchema.NavigationBar,
                containerInsetsIme() to WindowInsetsSchema.Ime,
                containerInsetsDisplayCutout() to WindowInsetsSchema.DisplayCutout,
                containerInsetsWaterfall() to WindowInsetsSchema.Waterfall
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyImageValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                filterQualityNone() to FilterQualitySchema.NONE,
                filterQualityLow() to FilterQualitySchema.LOW,
                filterQualityMedium() to FilterQualitySchema.MEDIUM,
                filterQualityHigh() to FilterQualitySchema.HIGH,
                blendModeClear() to BlendModeSchema.CLEAR,
                blendModeSrc() to BlendModeSchema.SRC,
                blendModeDst() to BlendModeSchema.DST,
                blendModeSrcOver() to BlendModeSchema.SRC_OVER,
                blendModeDstOver() to BlendModeSchema.DST_OVER,
                blendModeSrcIn() to BlendModeSchema.SRC_IN,
                blendModeDstIn() to BlendModeSchema.DST_IN,
                blendModeSrcOut() to BlendModeSchema.SRC_OUT,
                blendModeDstOut() to BlendModeSchema.DST_OUT,
                blendModeSrcAtop() to BlendModeSchema.SRC_ATOP,
                blendModeDstAtop() to BlendModeSchema.DST_ATOP,
                blendModeXor() to BlendModeSchema.XOR,
                blendModePlus() to BlendModeSchema.PLUS,
                blendModeModulate() to BlendModeSchema.MODULATE,
                blendModeScreen() to BlendModeSchema.SCREEN,
                blendModeOverlay() to BlendModeSchema.OVERLAY,
                blendModeDarken() to BlendModeSchema.DARKEN,
                blendModeLighten() to BlendModeSchema.LIGHTEN,
                blendModeColorDodge() to BlendModeSchema.COLOR_DODGE,
                blendModeColorBurn() to BlendModeSchema.COLOR_BURN,
                blendModeHardlight() to BlendModeSchema.HARDLIGHT,
                blendModeSoftlight() to BlendModeSchema.SOFTLIGHT,
                blendModeDifference() to BlendModeSchema.DIFFERENCE,
                blendModeExclusion() to BlendModeSchema.EXCLUSION,
                blendModeMultiply() to BlendModeSchema.MULTIPLY,
                blendModeHue() to BlendModeSchema.HUE,
                blendModeSaturation() to BlendModeSchema.SATURATION,
                blendModeColor() to BlendModeSchema.COLOR,
                blendModeLuminosity() to BlendModeSchema.LUMINOSITY
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyShapeValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                circleShape() to ShapeSchema.Circle,
                rectangleShape() to ShapeSchema.Rectangle,
                themeShapeExtraSmall() to ShapeSchema.Theme.Shape.EXTRA_SMALL,
                themeShapeSmall() to ShapeSchema.Theme.Shape.SMALL,
                themeShapeMedium() to ShapeSchema.Theme.Shape.MEDIUM,
                themeShapeLarge() to ShapeSchema.Theme.Shape.LARGE,
                themeShapeLargeIncreased() to ShapeSchema.Theme.Shape.LARGE_INCREASED,
                themeShapeExtraLarge() to ShapeSchema.Theme.Shape.EXTRA_LARGE,
                themeShapeExtraLargeIncreased() to ShapeSchema.Theme.Shape.EXTRA_LARGE_INCREASED,
                themeShapeExtraExtraLarge() to ShapeSchema.Theme.Shape.EXTRA_EXTRA_LARGE
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyFontFamilyValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                defaultFontFamily() to FontFamilySchema.DEFAULT,
                serifFontFamily() to FontFamilySchema.SERIF,
                sansSerifFontFamily() to FontFamilySchema.SANS_SERIF,
                monospaceFontFamily() to FontFamilySchema.MONOSPACE,
                cursiveFontFamily() to FontFamilySchema.CURSIVE
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyFontStyleValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                normalFontStyle() to FontStyleSchema.NORMAL,
                italicFontStyle() to FontStyleSchema.ITALIC
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyFontWeightValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                thinFontWeight() to FontWeightSchema.THIN,
                extraLightFontWeight() to FontWeightSchema.EXTRA_LIGHT,
                lightFontWeight() to FontWeightSchema.LIGHT,
                normalFontWeight() to FontWeightSchema.NORMAL,
                mediumFontWeight() to FontWeightSchema.MEDIUM,
                semiBoldFontWeight() to FontWeightSchema.SEMI_BOLD,
                boldFontWeight() to FontWeightSchema.BOLD,
                extraBoldFontWeight() to FontWeightSchema.EXTRA_BOLD,
                blackFontWeight() to FontWeightSchema.BLACK
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyTextAlignValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                leftTextAlign() to TextAlignSchema.LEFT,
                rightTextAlign() to TextAlignSchema.RIGHT,
                centerTextAlign() to TextAlignSchema.CENTER,
                justifyTextAlign() to TextAlignSchema.JUSTIFY,
                startTextAlign() to TextAlignSchema.START,
                endTextAlign() to TextAlignSchema.END
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyTextDecorationValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                noneTextDecoration() to TextDecorationSchema.NONE,
                underlineTextDecoration() to TextDecorationSchema.UNDERLINE,
                lineThroughTextDecoration() to TextDecorationSchema.LINE_THROUGH
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyTextOverflowValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                clipTextOverflow() to TextOverflowSchema.CLIP,
                ellipsisTextOverflow() to TextOverflowSchema.ELLIPSIS,
                visibleTextOverflow() to TextOverflowSchema.VISIBLE
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                visible() to TileSchema.Visibility.VISIBLE,
                invisible() to TileSchema.Visibility.INVISIBLE,
                gone() to TileSchema.Visibility.GONE
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyTopAppBarValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                defaultTopAppBar() to TopAppBarTileSchema.TopAppBarStyle.DEFAULT,
                centerAlignedTopAppBar() to TopAppBarTileSchema.TopAppBarStyle.CENTER_ALIGNED,
                mediumTopAppBar() to TopAppBarTileSchema.TopAppBarStyle.MEDIUM,
                largeTopAppBar() to TopAppBarTileSchema.TopAppBarStyle.LARGE,
                pinnedScrollBehavior() to TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.PINNED,
                enterAlwaysScrollBehavior() to TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.ENTER_ALWAYS,
                exitUntilCollapsedScrollBehavior() to TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.EXIT_UNTIL_COLLAPSED
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyButtonValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                filledButton() to ButtonTileSchema.Type.FILLED,
                elevatedButton() to ButtonTileSchema.Type.ELEVATED,
                filledTonalButton() to ButtonTileSchema.Type.FILLED_TONAL,
                outlinedButton() to ButtonTileSchema.Type.OUTLINED,
                textButton() to ButtonTileSchema.Type.TEXT,
                iconAtStart() to ButtonTileSchema.IconPosition.START,
                iconAtEnd() to ButtonTileSchema.IconPosition.END
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyExtendedFloatingActionButtonValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                defaultExtendedFloatingActionButton() to ExtendedFloatingActionButtonTileSchema.Size.DEFAULT,
                smallExtendedFloatingActionButton() to ExtendedFloatingActionButtonTileSchema.Size.SMALL,
                mediumExtendedFloatingActionButton() to ExtendedFloatingActionButtonTileSchema.Size.MEDIUM,
                largeExtendedFloatingActionButton() to ExtendedFloatingActionButtonTileSchema.Size.LARGE
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyFloatingActionButtonMenuValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                defaultFabMenuSize() to FloatingActionButtonMenuTileSchema.Size.DEFAULT,
                mediumFabMenuSize() to FloatingActionButtonMenuTileSchema.Size.MEDIUM,
                largeFabMenuSize() to FloatingActionButtonMenuTileSchema.Size.LARGE
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyFloatingActionButtonValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                smallFloatingActionButton() to FloatingActionButtonTileSchema.Size.SMALL,
                standardFloatingActionButton() to FloatingActionButtonTileSchema.Size.STANDARD,
                expressiveMediumFloatingActionButton() to FloatingActionButtonTileSchema.Size.EXPRESSIVE_MEDIUM,
                largeFloatingActionButton() to FloatingActionButtonTileSchema.Size.LARGE,
                defaultFloatingActionButon() to FloatingActionButtonTileSchema.Size.DEFAULT,
                mediumFloatingActionButon() to FloatingActionButtonTileSchema.Size.MEDIUM,
                largeFloatingActionButon() to FloatingActionButtonTileSchema.Size.LARGE
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyIconButtonValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                defaultIconButton() to IconButtonTileSchema.Type.DEFAULT,
                filledIconButton() to IconButtonTileSchema.Type.FILLED,
                filledTonalIconButton() to IconButtonTileSchema.Type.FILLED_TONAL,
                outlinedIconButton() to IconButtonTileSchema.Type.OUTLINED
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyIconToggleButtonValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                defaultIconToggleButton() to IconToggleButtonTileSchema.Type.DEFAULT,
                filledIconToggleButton() to IconToggleButtonTileSchema.Type.FILLED,
                filledTonalIconToggleButton() to IconToggleButtonTileSchema.Type.FILLED_TONAL,
                outlinedIconToggleButton() to IconToggleButtonTileSchema.Type.OUTLINED
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everySplitButtonValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                filledSplitButton() to SplitButtonTileSchema.Type.FILLED,
                tonalSplitButton() to SplitButtonTileSchema.Type.TONAL,
                elevatedSplitButton() to SplitButtonTileSchema.Type.ELEVATED,
                outlinedSplitButton() to SplitButtonTileSchema.Type.OUTLINED,
                extraSmallSplitButton() to SplitButtonTileSchema.Size.EXTRA_SMALL,
                smallSplitButton() to SplitButtonTileSchema.Size.SMALL,
                mediumSplitButton() to SplitButtonTileSchema.Size.MEDIUM,
                largeSplitButton() to SplitButtonTileSchema.Size.LARGE,
                extraLargeSplitButton() to SplitButtonTileSchema.Size.EXTRA_LARGE
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyToggleButtonValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                defaultToggleButton() to ToggleButtonTileSchema.Type.DEFAULT,
                elevatedToggleButton() to ToggleButtonTileSchema.Type.ELEVATED,
                tonalToggleButton() to ToggleButtonTileSchema.Type.TONAL,
                outlinedToggleButton() to ToggleButtonTileSchema.Type.OUTLINED
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyAssistChipValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                defaultAssistChip() to AssistChipTileSchema.Variant.DEFAULT,
                elevatedAssistChip() to AssistChipTileSchema.Variant.ELEVATED
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyFilterChipValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                defaultFilterChip() to FilterChipTileSchema.Variant.DEFAULT,
                elevatedFilterChip() to FilterChipTileSchema.Variant.ELEVATED
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everySuggestionChipValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                defaultSuggestionChip() to SuggestionChipTileSchema.Variant.DEFAULT,
                elevatedSuggestionChip() to SuggestionChipTileSchema.Variant.ELEVATED
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyCardValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                defaultCard() to CardTileSchema.Kind.DEFAULT,
                elevatedCard() to CardTileSchema.Kind.ELEVATED,
                outlinedCard() to CardTileSchema.Kind.OUTLINED
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyFlexBoxValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                flexDirectionRow() to FlexDirectionSchema.Row,
                flexDirectionRowReverse() to FlexDirectionSchema.RowReverse,
                flexDirectionColumn() to FlexDirectionSchema.Column,
                flexDirectionColumnReverse() to FlexDirectionSchema.ColumnReverse,
                flexJustifyStart() to FlexJustifyContentSchema.Start,
                flexJustifyCenter() to FlexJustifyContentSchema.Center,
                flexJustifyEnd() to FlexJustifyContentSchema.End,
                flexJustifySpaceBetween() to FlexJustifyContentSchema.SpaceBetween,
                flexJustifySpaceAround() to FlexJustifyContentSchema.SpaceAround,
                flexJustifySpaceEvenly() to FlexJustifyContentSchema.SpaceEvenly,
                flexAlignItemsStart() to FlexAlignItemsSchema.Start,
                flexAlignItemsCenter() to FlexAlignItemsSchema.Center,
                flexAlignItemsEnd() to FlexAlignItemsSchema.End,
                flexAlignItemsStretch() to FlexAlignItemsSchema.Stretch,
                flexAlignItemsBaseline() to FlexAlignItemsSchema.Baseline,
                flexAlignContentStart() to FlexAlignContentSchema.Start,
                flexAlignContentCenter() to FlexAlignContentSchema.Center,
                flexAlignContentEnd() to FlexAlignContentSchema.End,
                flexAlignContentStretch() to FlexAlignContentSchema.Stretch,
                flexAlignContentSpaceBetween() to FlexAlignContentSchema.SpaceBetween,
                flexAlignContentSpaceAround() to FlexAlignContentSchema.SpaceAround,
                flexNoWrap() to FlexWrapSchema.NoWrap,
                flexWrap() to FlexWrapSchema.Wrap,
                flexWrapReverse() to FlexWrapSchema.WrapReverse
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyFlowRowValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                flowOverflowClip() to FlowRowTileSchema.FlowOverflowSchema.Clip,
                flowOverflowVisible() to FlowRowTileSchema.FlowOverflowSchema.Visible
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyGridValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                flowGridThroughRows() to GridFlowSchema.Row,
                flowGridThroughColumns() to GridFlowSchema.Column,
                gridRowAuto() to GridTrackSchema.Auto,
                gridRowMaxContent() to GridTrackSchema.MaxContent,
                gridRowMinContent() to GridTrackSchema.MinContent,
                gridColumnAuto() to GridTrackSchema.Auto,
                gridColumnMaxContent() to GridTrackSchema.MaxContent,
                gridColumnMinContent() to GridTrackSchema.MinContent
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyPagerValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                pageFill() to PageSizeSchema.Fill
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyAsyncImageValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                cropContentScale() to AsyncImageTileSchema.ContentScale.CROP,
                fitContentScale() to AsyncImageTileSchema.ContentScale.FIT,
                fillHeightContentScale() to AsyncImageTileSchema.ContentScale.FILL_HEIGHT,
                fillWidthContentScale() to AsyncImageTileSchema.ContentScale.FILL_WIDTH,
                insideContentScale() to AsyncImageTileSchema.ContentScale.INSIDE,
                fillBoundsContentScale() to AsyncImageTileSchema.ContentScale.FILL_BOUNDS
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyImageTileValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                imageCropContentScale() to ImageTileSchema.ContentScale.CROP,
                imageFitContentScale() to ImageTileSchema.ContentScale.FIT,
                imageFillHeightContentScale() to ImageTileSchema.ContentScale.FILL_HEIGHT,
                imageFillWidthContentScale() to ImageTileSchema.ContentScale.FILL_WIDTH,
                imageInsideContentScale() to ImageTileSchema.ContentScale.INSIDE,
                imageFillBoundsContentScale() to ImageTileSchema.ContentScale.FILL_BOUNDS
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyDatePickerValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                filledDatePicker() to DatePickerTileSchema.Kind.FILLED,
                outlinedDatePicker() to DatePickerTileSchema.Kind.OUTLINED,
                normalDatePicker() to DatePickerTileSchema.State.NORMAL,
                errorDatePicker() to DatePickerTileSchema.State.ERROR,
                outlinedDatePickerIcon() to DatePickerTileSchema.Style.OUTLINED,
                roundedDatePickerIcon() to DatePickerTileSchema.Style.ROUNDED,
                sharpDatePickerIcon() to DatePickerTileSchema.Style.SHARP,
                pickerDatePickerMode() to DatePickerTileSchema.DisplayMode.PICKER,
                inputDatePickerMode() to DatePickerTileSchema.DisplayMode.INPUT
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyDateRangePickerValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                pickerDateRangePickerMode() to DateRangePickerTileSchema.DisplayMode.PICKER,
                inputDateRangePickerMode() to DateRangePickerTileSchema.DisplayMode.INPUT
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyDropdownListValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                filledDropdownList() to DropdownListTileSchema.Kind.FILLED,
                outlinedDropdownList() to DropdownListTileSchema.Kind.OUTLINED,
                normalDropdownList() to DropdownListTileSchema.State.NORMAL,
                errorDropdownList() to DropdownListTileSchema.State.ERROR
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyTextFieldValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                filledTextField() to TextFieldTileSchema.Kind.FILLED,
                outlinedTextField() to TextFieldTileSchema.Kind.OUTLINED,
                normalTextField() to TextFieldTileSchema.State.NORMAL,
                errorTextField() to TextFieldTileSchema.State.ERROR,
                keyboardCapitalizationNone() to TextFieldTileSchema.KeyboardOptions.KeyboardCapitalization.None,
                keyboardCapitalizationWords() to TextFieldTileSchema.KeyboardOptions.KeyboardCapitalization.Words,
                keyboardTypeUnspecified() to TextFieldTileSchema.KeyboardOptions.KeyboardType.Unspecified,
                keyboardTypeText() to TextFieldTileSchema.KeyboardOptions.KeyboardType.Text,
                keyboardTypeAscii() to TextFieldTileSchema.KeyboardOptions.KeyboardType.Ascii,
                keyboardTypeNumber() to TextFieldTileSchema.KeyboardOptions.KeyboardType.Number,
                keyboardTypePhone() to TextFieldTileSchema.KeyboardOptions.KeyboardType.Phone,
                keyboardTypeUri() to TextFieldTileSchema.KeyboardOptions.KeyboardType.Uri,
                keyboardTypeEmail() to TextFieldTileSchema.KeyboardOptions.KeyboardType.Email,
                keyboardTypePassword() to TextFieldTileSchema.KeyboardOptions.KeyboardType.Password,
                keyboardTypeNumberPassword() to TextFieldTileSchema.KeyboardOptions.KeyboardType.NumberPassword,
                keyboardTypeDecimal() to TextFieldTileSchema.KeyboardOptions.KeyboardType.Decimal,
                keyboardImeActionUnspecified() to TextFieldTileSchema.KeyboardOptions.ImeAction.Unspecified,
                keyboardImeActionDefault() to TextFieldTileSchema.KeyboardOptions.ImeAction.Default,
                keyboardImeActionNone() to TextFieldTileSchema.KeyboardOptions.ImeAction.None,
                keyboardImeActionGo() to TextFieldTileSchema.KeyboardOptions.ImeAction.Go,
                keyboardImeActionSearch() to TextFieldTileSchema.KeyboardOptions.ImeAction.Search,
                keyboardImeActionSend() to TextFieldTileSchema.KeyboardOptions.ImeAction.Send,
                keyboardImeActionPrevious() to TextFieldTileSchema.KeyboardOptions.ImeAction.Previous,
                keyboardImeActionNext() to TextFieldTileSchema.KeyboardOptions.ImeAction.Next,
                keyboardImeActionDone() to TextFieldTileSchema.KeyboardOptions.ImeAction.Done,
                keyboardVisualTransformationNone() to TextFieldTileSchema.VisualTransformation.None,
                keyboardVisualTransformationPassword() to TextFieldTileSchema.VisualTransformation.Password
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyTimePickerValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                filledTimePicker() to TimePickerTileSchema.Kind.FILLED,
                outlinedTimePicker() to TimePickerTileSchema.Kind.OUTLINED,
                normalTimePicker() to TimePickerTileSchema.State.NORMAL,
                errorTimePicker() to TimePickerTileSchema.State.ERROR,
                outlinedTimePickerIcon() to TimePickerTileSchema.Style.OUTLINED,
                roundedTimePickerIcon() to TimePickerTileSchema.Style.ROUNDED,
                sharpTimePickerIcon() to TimePickerTileSchema.Style.SHARP,
                verticalTimePickerLayout() to TimePickerTileSchema.LayoutType.VERTICAL,
                horizontalTimePickerLayout() to TimePickerTileSchema.LayoutType.HORIZONTAL
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyShortNavigationBarValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                shortNavigationBarEqualWeight() to ShortNavigationBarTileSchema.Arrangement.EQUAL_WEIGHT,
                shortNavigationBarCentered() to ShortNavigationBarTileSchema.Arrangement.CENTERED
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyTabsValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                primaryTabs() to TabsTileSchema.Type.PRIMARY,
                secondaryTabs() to TabsTileSchema.Type.SECONDARY,
                iconAboveLabel() to TabsTileSchema.IconPosition.TOP,
                iconBeforeLabel() to TabsTileSchema.IconPosition.START
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyCircularProgressIndicatorValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                strokeCapButt() to StrokeCapSchema.BUTT,
                strokeCapRound() to StrokeCapSchema.ROUND,
                strokeCapSquare() to StrokeCapSchema.SQUARE
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everySearchBarValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                outlinedSearchBarClearIcon() to SearchBarTileSchema.Style.OUTLINED,
                roundedSearchBarClearIcon() to SearchBarTileSchema.Style.ROUNDED,
                sharpSearchBarClearIcon() to SearchBarTileSchema.Style.SHARP
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyRichTextValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                superscriptBaselineShift() to BaselineShiftSchema.Superscript,
                subscriptBaselineShift() to BaselineShiftSchema.Subscript,
                aboveBaselineInlineIconAlign() to PlaceholderVerticalAlignSchema.ABOVE_BASELINE,
                topInlineIconAlign() to PlaceholderVerticalAlignSchema.TOP,
                bottomInlineIconAlign() to PlaceholderVerticalAlignSchema.BOTTOM,
                centerInlineIconAlign() to PlaceholderVerticalAlignSchema.CENTER,
                textTopInlineIconAlign() to PlaceholderVerticalAlignSchema.TEXT_TOP,
                textBottomInlineIconAlign() to PlaceholderVerticalAlignSchema.TEXT_BOTTOM,
                textCenterInlineIconAlign() to PlaceholderVerticalAlignSchema.TEXT_CENTER
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyTooltipValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                tooltipPositionAbove() to TooltipTileSchema.Position.ABOVE,
                tooltipPositionBelow() to TooltipTileSchema.Position.BELOW,
                tooltipPositionLeft() to TooltipTileSchema.Position.LEFT,
                tooltipPositionRight() to TooltipTileSchema.Position.RIGHT,
                tooltipPositionStart() to TooltipTileSchema.Position.START,
                tooltipPositionEnd() to TooltipTileSchema.Position.END
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyOnPageChangedValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                onPageChangedToStart() to OnPageChangedEventTrigger.Direction.Start,
                onPageChangedToEnd() to OnPageChangedEventTrigger.Direction.End,
                onPageChangedToAny() to OnPageChangedEventTrigger.Direction.Any
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyOnScrolledValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                onScrolledToTop() to OnScrolledEventTrigger.ScrollDirection.Top,
                onScrolledToBottom() to OnScrolledEventTrigger.ScrollDirection.Bottom,
                onScrolledToStart() to OnScrolledEventTrigger.ScrollDirection.Start,
                onScrolledToEnd() to OnScrolledEventTrigger.ScrollDirection.End
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    @Test
    fun everyTypographyValueHelperReturnsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any, Any>>(
                typographyDisplayLarge() to TypographySchema.DISPLAY_LARGE,
                typographyDisplayMedium() to TypographySchema.DISPLAY_MEDIUM,
                typographyDisplaySmall() to TypographySchema.DISPLAY_SMALL,
                typographyHeadlineLarge() to TypographySchema.HEADLINE_LARGE,
                typographyHeadlineMedium() to TypographySchema.HEADLINE_MEDIUM,
                typographyHeadlineSmall() to TypographySchema.HEADLINE_SMALL,
                typographyTitleLarge() to TypographySchema.TITLE_LARGE,
                typographyTitleMedium() to TypographySchema.TITLE_MEDIUM,
                typographyTitleSmall() to TypographySchema.TITLE_SMALL,
                typographyBodyLarge() to TypographySchema.BODY_LARGE,
                typographyBodyMedium() to TypographySchema.BODY_MEDIUM,
                typographyBodySmall() to TypographySchema.BODY_SMALL,
                typographyLabelLarge() to TypographySchema.LABEL_LARGE,
                typographyLabelMedium() to TypographySchema.LABEL_MEDIUM,
                typographyLabelSmall() to TypographySchema.LABEL_SMALL
            )
        }

        then { assertEachReturnsItsValue(values) }
    }

    companion object {
        fun helperValues(): Set<Any> = setOf(
            infiniteIterations(),
            normalDirection(),
            reverseDirection(),
            alternateDirection(),
            themeColorPrimary(),
            themeColorOnPrimary(),
            themeColorPrimaryContainer(),
            themeColorOnPrimaryContainer(),
            themeColorSecondary(),
            themeColorOnSecondary(),
            themeColorSecondaryContainer(),
            themeColorOnSecondaryContainer(),
            themeColorTertiary(),
            themeColorOnTertiary(),
            themeColorTertiaryContainer(),
            themeColorOnTertiaryContainer(),
            themeColorError(),
            themeColorOnError(),
            themeColorErrorContainer(),
            themeColorOnErrorContainer(),
            themeColorBackground(),
            themeColorOnBackground(),
            themeColorSurface(),
            themeColorOnSurface(),
            themeColorSurfaceVariant(),
            themeColorOnSurfaceVariant(),
            themeColorOutline(),
            themeColorOutlineVariant(),
            themeColorScrim(),
            themeColorInverseSurface(),
            themeColorInverseOnSurface(),
            themeColorInversePrimary(),
            themeColorSurfaceDim(),
            themeColorSurfaceBright(),
            themeColorSurfaceContainerLowest(),
            themeColorSurfaceContainerLow(),
            themeColorSurfaceContainer(),
            themeColorSurfaceContainerHigh(),
            themeColorSurfaceContainerHighest(),
            themeColorSurfaceTint(),
            themeColorPrimaryFixed(),
            themeColorPrimaryFixedDim(),
            themeColorOnPrimaryFixed(),
            themeColorOnPrimaryFixedVariant(),
            themeColorSecondaryFixed(),
            themeColorSecondaryFixedDim(),
            themeColorOnSecondaryFixed(),
            themeColorOnSecondaryFixedVariant(),
            themeColorTertiaryFixed(),
            themeColorTertiaryFixedDim(),
            themeColorOnTertiaryFixed(),
            themeColorOnTertiaryFixedVariant(),
            outlinedIcon(),
            roundedIcon(),
            sharpIcon(),
            alignVerticallyToTop(),
            alignVerticallyToCenter(),
            alignVerticallyToBottom(),
            alignHorizontallyToStart(),
            alignHorizontallyToCenter(),
            alignHorizontallyToEnd(),
            alignToTopStart(),
            alignToTopCenter(),
            alignToTopEnd(),
            alignToCenterStart(),
            alignToCenter(),
            alignToCenterEnd(),
            alignToBottomStart(),
            alignToBottomCenter(),
            alignToBottomEnd(),
            arrangeVerticallyToTop(),
            arrangeVerticallyToBottom(),
            arrangeHorizontallyToStart(),
            arrangeHorizontallyToEnd(),
            arrangeToCenter(),
            arrangeSpaceEvenly(),
            arrangeSpaceBetween(),
            arrangeSpaceAround(),
            elevationLevel0(),
            elevationLevel1(),
            elevationLevel2(),
            elevationLevel3(),
            elevationLevel4(),
            elevationLevel5(),
            toggleableOn(),
            toggleableOff(),
            toggleableIndeterminate(),
            navigationItemIconPositionTop(),
            navigationItemIconPositionStart(),
            rectangleBlurEdge(),
            unboundedBlurEdge(),
            containerInsetsSystemBars(),
            containerInsetsCaptionBar(),
            containerInsetsStatusBar(),
            containerInsetsNavigationBar(),
            containerInsetsIme(),
            containerInsetsDisplayCutout(),
            containerInsetsWaterfall(),
            filterQualityNone(),
            filterQualityLow(),
            filterQualityMedium(),
            filterQualityHigh(),
            blendModeClear(),
            blendModeSrc(),
            blendModeDst(),
            blendModeSrcOver(),
            blendModeDstOver(),
            blendModeSrcIn(),
            blendModeDstIn(),
            blendModeSrcOut(),
            blendModeDstOut(),
            blendModeSrcAtop(),
            blendModeDstAtop(),
            blendModeXor(),
            blendModePlus(),
            blendModeModulate(),
            blendModeScreen(),
            blendModeOverlay(),
            blendModeDarken(),
            blendModeLighten(),
            blendModeColorDodge(),
            blendModeColorBurn(),
            blendModeHardlight(),
            blendModeSoftlight(),
            blendModeDifference(),
            blendModeExclusion(),
            blendModeMultiply(),
            blendModeHue(),
            blendModeSaturation(),
            blendModeColor(),
            blendModeLuminosity(),
            circleShape(),
            rectangleShape(),
            themeShapeExtraSmall(),
            themeShapeSmall(),
            themeShapeMedium(),
            themeShapeLarge(),
            themeShapeLargeIncreased(),
            themeShapeExtraLarge(),
            themeShapeExtraLargeIncreased(),
            themeShapeExtraExtraLarge(),
            defaultFontFamily(),
            serifFontFamily(),
            sansSerifFontFamily(),
            monospaceFontFamily(),
            cursiveFontFamily(),
            normalFontStyle(),
            italicFontStyle(),
            thinFontWeight(),
            extraLightFontWeight(),
            lightFontWeight(),
            normalFontWeight(),
            mediumFontWeight(),
            semiBoldFontWeight(),
            boldFontWeight(),
            extraBoldFontWeight(),
            blackFontWeight(),
            leftTextAlign(),
            rightTextAlign(),
            centerTextAlign(),
            justifyTextAlign(),
            startTextAlign(),
            endTextAlign(),
            noneTextDecoration(),
            underlineTextDecoration(),
            lineThroughTextDecoration(),
            clipTextOverflow(),
            ellipsisTextOverflow(),
            visibleTextOverflow(),
            visible(),
            invisible(),
            gone(),
            defaultTopAppBar(),
            centerAlignedTopAppBar(),
            mediumTopAppBar(),
            largeTopAppBar(),
            pinnedScrollBehavior(),
            enterAlwaysScrollBehavior(),
            exitUntilCollapsedScrollBehavior(),
            filledButton(),
            elevatedButton(),
            filledTonalButton(),
            outlinedButton(),
            textButton(),
            iconAtStart(),
            iconAtEnd(),
            defaultExtendedFloatingActionButton(),
            smallExtendedFloatingActionButton(),
            mediumExtendedFloatingActionButton(),
            largeExtendedFloatingActionButton(),
            defaultFabMenuSize(),
            mediumFabMenuSize(),
            largeFabMenuSize(),
            smallFloatingActionButton(),
            standardFloatingActionButton(),
            expressiveMediumFloatingActionButton(),
            largeFloatingActionButton(),
            defaultFloatingActionButon(),
            mediumFloatingActionButon(),
            largeFloatingActionButon(),
            defaultIconButton(),
            filledIconButton(),
            filledTonalIconButton(),
            outlinedIconButton(),
            defaultIconToggleButton(),
            filledIconToggleButton(),
            filledTonalIconToggleButton(),
            outlinedIconToggleButton(),
            filledSplitButton(),
            tonalSplitButton(),
            elevatedSplitButton(),
            outlinedSplitButton(),
            extraSmallSplitButton(),
            smallSplitButton(),
            mediumSplitButton(),
            largeSplitButton(),
            extraLargeSplitButton(),
            defaultToggleButton(),
            elevatedToggleButton(),
            tonalToggleButton(),
            outlinedToggleButton(),
            defaultAssistChip(),
            elevatedAssistChip(),
            defaultFilterChip(),
            elevatedFilterChip(),
            defaultSuggestionChip(),
            elevatedSuggestionChip(),
            defaultCard(),
            elevatedCard(),
            outlinedCard(),
            flexDirectionRow(),
            flexDirectionRowReverse(),
            flexDirectionColumn(),
            flexDirectionColumnReverse(),
            flexJustifyStart(),
            flexJustifyCenter(),
            flexJustifyEnd(),
            flexJustifySpaceBetween(),
            flexJustifySpaceAround(),
            flexJustifySpaceEvenly(),
            flexAlignItemsStart(),
            flexAlignItemsCenter(),
            flexAlignItemsEnd(),
            flexAlignItemsStretch(),
            flexAlignItemsBaseline(),
            flexAlignContentStart(),
            flexAlignContentCenter(),
            flexAlignContentEnd(),
            flexAlignContentStretch(),
            flexAlignContentSpaceBetween(),
            flexAlignContentSpaceAround(),
            flexNoWrap(),
            flexWrap(),
            flexWrapReverse(),
            flowOverflowClip(),
            flowOverflowVisible(),
            flowGridThroughRows(),
            flowGridThroughColumns(),
            gridRowAuto(),
            gridRowMaxContent(),
            gridRowMinContent(),
            gridColumnAuto(),
            gridColumnMaxContent(),
            gridColumnMinContent(),
            pageFill(),
            cropContentScale(),
            fitContentScale(),
            fillHeightContentScale(),
            fillWidthContentScale(),
            insideContentScale(),
            fillBoundsContentScale(),
            imageCropContentScale(),
            imageFitContentScale(),
            imageFillHeightContentScale(),
            imageFillWidthContentScale(),
            imageInsideContentScale(),
            imageFillBoundsContentScale(),
            filledDatePicker(),
            outlinedDatePicker(),
            normalDatePicker(),
            errorDatePicker(),
            outlinedDatePickerIcon(),
            roundedDatePickerIcon(),
            sharpDatePickerIcon(),
            pickerDatePickerMode(),
            inputDatePickerMode(),
            pickerDateRangePickerMode(),
            inputDateRangePickerMode(),
            filledDropdownList(),
            outlinedDropdownList(),
            normalDropdownList(),
            errorDropdownList(),
            filledTextField(),
            outlinedTextField(),
            normalTextField(),
            errorTextField(),
            keyboardCapitalizationNone(),
            keyboardCapitalizationWords(),
            keyboardTypeUnspecified(),
            keyboardTypeText(),
            keyboardTypeAscii(),
            keyboardTypeNumber(),
            keyboardTypePhone(),
            keyboardTypeUri(),
            keyboardTypeEmail(),
            keyboardTypePassword(),
            keyboardTypeNumberPassword(),
            keyboardTypeDecimal(),
            keyboardImeActionUnspecified(),
            keyboardImeActionDefault(),
            keyboardImeActionNone(),
            keyboardImeActionGo(),
            keyboardImeActionSearch(),
            keyboardImeActionSend(),
            keyboardImeActionPrevious(),
            keyboardImeActionNext(),
            keyboardImeActionDone(),
            keyboardVisualTransformationNone(),
            keyboardVisualTransformationPassword(),
            filledTimePicker(),
            outlinedTimePicker(),
            normalTimePicker(),
            errorTimePicker(),
            outlinedTimePickerIcon(),
            roundedTimePickerIcon(),
            sharpTimePickerIcon(),
            verticalTimePickerLayout(),
            horizontalTimePickerLayout(),
            shortNavigationBarEqualWeight(),
            shortNavigationBarCentered(),
            primaryTabs(),
            secondaryTabs(),
            iconAboveLabel(),
            iconBeforeLabel(),
            strokeCapButt(),
            strokeCapRound(),
            strokeCapSquare(),
            outlinedSearchBarClearIcon(),
            roundedSearchBarClearIcon(),
            sharpSearchBarClearIcon(),
            superscriptBaselineShift(),
            subscriptBaselineShift(),
            aboveBaselineInlineIconAlign(),
            topInlineIconAlign(),
            bottomInlineIconAlign(),
            centerInlineIconAlign(),
            textTopInlineIconAlign(),
            textBottomInlineIconAlign(),
            textCenterInlineIconAlign(),
            tooltipPositionAbove(),
            tooltipPositionBelow(),
            tooltipPositionLeft(),
            tooltipPositionRight(),
            tooltipPositionStart(),
            tooltipPositionEnd(),
            onPageChangedToStart(),
            onPageChangedToEnd(),
            onPageChangedToAny(),
            onScrolledToTop(),
            onScrolledToBottom(),
            onScrolledToStart(),
            onScrolledToEnd(),
            typographyDisplayLarge(),
            typographyDisplayMedium(),
            typographyDisplaySmall(),
            typographyHeadlineLarge(),
            typographyHeadlineMedium(),
            typographyHeadlineSmall(),
            typographyTitleLarge(),
            typographyTitleMedium(),
            typographyTitleSmall(),
            typographyBodyLarge(),
            typographyBodyMedium(),
            typographyBodySmall(),
            typographyLabelLarge(),
            typographyLabelMedium(),
            typographyLabelSmall()
        )
    }
}
