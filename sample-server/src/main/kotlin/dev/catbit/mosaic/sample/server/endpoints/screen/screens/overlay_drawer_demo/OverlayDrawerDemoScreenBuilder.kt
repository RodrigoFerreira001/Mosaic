package dev.catbit.mosaic.sample.server.endpoints.screen.screens.overlay_drawer_demo

import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial.setText
import dev.catbit.mosaic.sample.server.endpoints.screen.ScreenBuilder
import dev.catbit.mosaic.server.builder.event.builders.navigation.NavigateUp
import dev.catbit.mosaic.server.builder.event.builders.overlays.navigation_drawer.DismissNavigationDrawer
import dev.catbit.mosaic.server.builder.event.builders.overlays.navigation_drawer.DisplayNavigationDrawer
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationDrawerItem
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium
import io.ktor.server.routing.RoutingCall

object OverlayDrawerDemoScreenBuilder : ScreenBuilder {

    override fun canBuild(screenId: String) = screenId == "overlayDrawerDemo"

    override suspend fun RoutingCall.build(): ScreenResponse = Screen(
        id = "overlayDrawerDemo",
        navigationDrawerTiles = {
            SimpleText(text = "Drawer content", typography = typographyTitleMedium(), style = { padding(horizontal = 16, vertical = 16) })
            listOf("Inbox" to "inbox", "Starred" to "star", "Sent" to "send").forEach { (label, iconName) ->
                NavigationDrawerItem(
                    label = label,
                    selected = false,
                    icon = icon(iconName),
                    events = {
                        DismissNavigationDrawer(trigger = EventTriggers.onClick())
                        setText(EventTriggers.onClick(), "od_result", "Picked $label inside the drawer, which closed it")
                    }
                )
            }
            Button(
                text = "Close from inside",
                buttonType = textButton(),
                events = {
                    DismissNavigationDrawer(
                        trigger = EventTriggers.onClick(),
                        events = { setText(EventTriggers.onSuccess(), "od_result", "DismissNavigationDrawer: onSuccess") }
                    )
                }
            )
        }
    ) {
        Column(
            style = {
                size(width = fillHorizontally(), height = fillVertically())
                windowInsets(windowInsetsSystemBars())
                padding(horizontal = 16, vertical = 12)
            },
            scrollable = true
        ) {
            Button(
                text = "Back to the documentation",
                buttonType = textButton(),
                events = { NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "root") }
            )
            SimpleText(text = "Navigation drawer demo", typography = typographyTitleMedium())
            SimpleText(
                text = "This screen declares navigationDrawerTiles, so it has a drawer. The two events below only broadcast a command to the screen. Swipe from the left edge, or use the buttons.",
                typography = typographyBodyMedium()
            )
            SimpleText(id = "od_result", text = "Nothing sent yet", typography = typographyBodyMedium())
            FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8)) {
                Button(
                    text = "DisplayNavigationDrawer",
                    buttonType = filledTonalButton(),
                    events = {
                        DisplayNavigationDrawer(
                            trigger = EventTriggers.onClick(),
                            events = { setText(EventTriggers.onSuccess(), "od_result", "DisplayNavigationDrawer: onSuccess") }
                        )
                    }
                )
                Button(
                    text = "DismissNavigationDrawer",
                    buttonType = textButton(),
                    events = {
                        DismissNavigationDrawer(
                            trigger = EventTriggers.onClick(),
                            events = { setText(EventTriggers.onSuccess(), "od_result", "DismissNavigationDrawer: onSuccess") }
                        )
                    }
                )
            }
        }
    }
}
