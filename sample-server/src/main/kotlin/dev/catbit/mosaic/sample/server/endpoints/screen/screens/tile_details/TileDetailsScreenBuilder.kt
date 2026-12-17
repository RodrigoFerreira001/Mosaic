package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNavigation
import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.endpoints.screen.ScreenBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.AdaptiveVisibilityTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.AssistChipTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.AsyncImageTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.BadgeTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.BottomAppBarTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.BoxTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.AnimatedTransformTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.AnimatedVisibilityTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.AnimatedContentTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.ButtonTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.CardTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.CarouselTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.CheckboxTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.CircularProgressIndicatorTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.ColumnTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.DatePickerTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.DropdownListTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.FilterChipTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.FlexBoxTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.FloatingActionButtonTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.FlowRowTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.GridTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.IconButtonTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.IconTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.ImageTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.InputChipTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.LazyColumnTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.LazyRowTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.LazyTilesTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.LinearProgressIndicatorTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.HorizontalDividerTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.VerticalDividerTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.SurfaceTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.ListItemTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.SegmentedListItemTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.MenuTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.NavigationBarTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.NavigationRailTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.NestedNavigationGraphTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.PagerTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.PopupTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.PullToRefreshTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.RadioButtonTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.RowTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.SearchBarTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.SelectionContainerTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.ShimmerTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.RichTextTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.SimpleTextTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.SuggestionChipTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.SwitchTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.SliderTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.RangeSliderTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.TriStateCheckboxTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.SystemBroadcastListenerTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.TabsTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.TextFieldTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.TimePickerTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.TooltipTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.TopAppBarTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.ExtendedFloatingActionButtonTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.IconToggleButtonTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.ToggleButtonTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.ButtonGroupTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.SingleChoiceSegmentedButtonRowTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.MultiChoiceSegmentedButtonRowTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.SplitButtonTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.FloatingActionButtonMenuTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.DateRangePickerTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.TimeInputTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.LoadingIndicatorTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.ContainedLoadingIndicatorTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.CircularWavyProgressIndicatorTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.LinearWavyProgressIndicatorTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.VerticalPagerTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.LazyVerticalGridTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.LazyHorizontalGridTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.LazyVerticalStaggeredGridTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.LazyHorizontalStaggeredGridTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.HorizontalCenteredHeroCarouselTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.DockedSearchBarTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.ExpandedFullScreenSearchBarTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.NavigationDrawerItemTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.ModalNavigationDrawerTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.DismissibleNavigationDrawerTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.PermanentNavigationDrawerTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.ShortNavigationBarTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.WideNavigationRailTileDetailBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders.FlexibleBottomAppBarTileDetailBuilder
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.dokkaTileDocsUrl
import dev.catbit.mosaic.server.builder.event.builders.navigation.NavigateUp
import dev.catbit.mosaic.server.builder.event.builders.system.OpenExternalLink
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.TopAppBar
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.text.ellipsisTextOverflow
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.builders.tooltip.Tooltip
import io.ktor.server.routing.RoutingCall

/**
 * Generic destination shared by every card in the Tiles catalog
 * ([dev.catbit.mosaic.sample.server.dsl.tiles.catalog.CatalogItem]) that reads the `event` query
 * parameter (sent by the entry's `GetScreen` from the navigation arguments the card's `Navigate`
 * carried, which hold the tile name) and delegates the actual content to [tileDetailBuilderManager] — one
 * dedicated [TileDetailBuilder] per tile name.
 */
private val tileDetailBuilderManager = TileDetailBuilderManager(
    builders = listOf(
        AdaptiveVisibilityTileDetailBuilder,
        AnimatedTransformTileDetailBuilder,
        AnimatedVisibilityTileDetailBuilder,
        AnimatedContentTileDetailBuilder,
                AssistChipTileDetailBuilder,
                AsyncImageTileDetailBuilder,
                BadgeTileDetailBuilder,
                BottomAppBarTileDetailBuilder,
                BoxTileDetailBuilder,
                ButtonTileDetailBuilder,
                CardTileDetailBuilder,
                CarouselTileDetailBuilder,
                CheckboxTileDetailBuilder,
                CircularProgressIndicatorTileDetailBuilder,
                ColumnTileDetailBuilder,
                DatePickerTileDetailBuilder,
                DropdownListTileDetailBuilder,
                FilterChipTileDetailBuilder,
                FlexBoxTileDetailBuilder,
                FloatingActionButtonTileDetailBuilder,
                FlowRowTileDetailBuilder,
                GridTileDetailBuilder,
                IconButtonTileDetailBuilder,
                IconTileDetailBuilder,
                ImageTileDetailBuilder,
                InputChipTileDetailBuilder,
                LazyColumnTileDetailBuilder,
                LazyRowTileDetailBuilder,
                LazyTilesTileDetailBuilder,
                LinearProgressIndicatorTileDetailBuilder,
                HorizontalDividerTileDetailBuilder,
                VerticalDividerTileDetailBuilder,
                SurfaceTileDetailBuilder,
                ListItemTileDetailBuilder,
                SegmentedListItemTileDetailBuilder,
                MenuTileDetailBuilder,
                NavigationBarTileDetailBuilder,
                NavigationRailTileDetailBuilder,
                NestedNavigationGraphTileDetailBuilder,
                PagerTileDetailBuilder,
                PopupTileDetailBuilder,
                PullToRefreshTileDetailBuilder,
                RadioButtonTileDetailBuilder,
                RichTextTileDetailBuilder,
                RowTileDetailBuilder,
                SearchBarTileDetailBuilder,
                SelectionContainerTileDetailBuilder,
                ShimmerTileDetailBuilder,
                SimpleTextTileDetailBuilder,
                SuggestionChipTileDetailBuilder,
                SwitchTileDetailBuilder,
                SliderTileDetailBuilder,
                RangeSliderTileDetailBuilder,
                TriStateCheckboxTileDetailBuilder,
                SystemBroadcastListenerTileDetailBuilder,
                TabsTileDetailBuilder,
                TextFieldTileDetailBuilder,
                TimePickerTileDetailBuilder,
                TooltipTileDetailBuilder,
                TopAppBarTileDetailBuilder,
                ExtendedFloatingActionButtonTileDetailBuilder,
                IconToggleButtonTileDetailBuilder,
                ToggleButtonTileDetailBuilder,
                ButtonGroupTileDetailBuilder,
                SingleChoiceSegmentedButtonRowTileDetailBuilder,
                MultiChoiceSegmentedButtonRowTileDetailBuilder,
                SplitButtonTileDetailBuilder,
                FloatingActionButtonMenuTileDetailBuilder,
                DateRangePickerTileDetailBuilder,
                TimeInputTileDetailBuilder,
                LoadingIndicatorTileDetailBuilder,
                ContainedLoadingIndicatorTileDetailBuilder,
                CircularWavyProgressIndicatorTileDetailBuilder,
                LinearWavyProgressIndicatorTileDetailBuilder,
                VerticalPagerTileDetailBuilder,
                LazyVerticalGridTileDetailBuilder,
                LazyHorizontalGridTileDetailBuilder,
                LazyVerticalStaggeredGridTileDetailBuilder,
                LazyHorizontalStaggeredGridTileDetailBuilder,
                HorizontalCenteredHeroCarouselTileDetailBuilder,
                DockedSearchBarTileDetailBuilder,
                ExpandedFullScreenSearchBarTileDetailBuilder,
                NavigationDrawerItemTileDetailBuilder,
                ModalNavigationDrawerTileDetailBuilder,
                DismissibleNavigationDrawerTileDetailBuilder,
                PermanentNavigationDrawerTileDetailBuilder,
                ShortNavigationBarTileDetailBuilder,
                WideNavigationRailTileDetailBuilder,
                FlexibleBottomAppBarTileDetailBuilder,
    )
)

object TileDetailsScreenBuilder : ScreenBuilder {

    override fun canBuild(screenId: String) = ShowroomNavigation.baseOf(screenId) == "tileDetails"

    override suspend fun RoutingCall.build(): ScreenResponse =
        ShowroomNavigation.building(pathParameters["screenId"].orEmpty()) { buildScreen() }

    private fun RoutingCall.buildScreen(): ScreenResponse {
        val tileName = request.queryParameters["event"] ?: "?"

        return Screen(id = "tileDetails") {
            Column(
                style = {
                    size(width = fillHorizontally(), height = fillVertically())
                    windowInsets(windowInsetsSystemBars())
                }
            ) {
                TopAppBar(
                    style = {
                        size(
                            width = fillHorizontally()
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            icon = icon("arrow_back"),
                            events = {
                                NavigateUp(
                                    trigger = EventTriggers.onClick(),
                                    navigatorId = "root"
                                )
                            }
                        )
                    },
                    title = {
                        SimpleText(
                            text = tileName,
                            maxLines = 1,
                            overflow = ellipsisTextOverflow()
                        )
                    },
                    actions = {
                        Tooltip(text = "Open code reference") {
                            IconButton(
                                icon = icon("code"),
                                events = {
                                    OpenExternalLink(
                                        trigger = EventTriggers.onClick(),
                                        url = dokkaTileDocsUrl(tileName)
                                    )
                                }
                            )
                        }
                    }
                )

                with(tileDetailBuilderManager) {
                    buildDetail(tileName)
                }
            }
        }
    }
}
