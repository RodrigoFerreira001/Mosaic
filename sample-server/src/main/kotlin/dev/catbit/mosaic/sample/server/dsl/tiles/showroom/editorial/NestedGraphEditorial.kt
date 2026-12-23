package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomProperty
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSchemaDoc
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.animation.fadeTransition
import dev.catbit.mosaic.server.builder.animation.slideOutToRightTransition
import dev.catbit.mosaic.server.builder.animation.slideOverTransition
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHighest
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.navigation.NavigateClearingStack
import dev.catbit.mosaic.server.builder.event.builders.navigation.NavigateUp
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.image.Icon
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NestedNavigationGraph
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleSmall

internal fun nestedGraphEditorial() = mapOf("NestedNavigationGraph" to nestedNavigationGraphEditorial())

private val helpTopics = listOf(
    Triple("billing", "Billing", "Invoices are issued on the 1st of each month and can be downloaded as PDF from the billing page."),
    Triple("account", "Account", "Change your name, email and password from the account page. Email changes need a confirmation link."),
    Triple("security", "Security", "Turn on two-step verification to protect your account. Recovery codes are shown only once."),
)

private val slowFade = fadeTransition(animationSpec = AnimationSpecSchema.Tween(durationMillis = 700))

private val wizardSteps = listOf(
    Triple("plan", "Choose a plan", "Pick the plan that fits your team. You can change it later."),
    Triple("team", "Invite your team", "Add the people who will use the workspace. You can skip this step."),
    Triple("done", "All set", "Your workspace is ready. Start over to run the wizard again."),
)

private fun EventSchemaBuilderScope.reportEntries(lineId: String, labels: Map<String, String>) {
    labels.forEach { (screenId, label) -> setText(EventTriggers.onNavigationEntrySet(screenId), lineId, label) }
}

private fun TileSchemaBuilderScope.panelEntryHeader(title: String, navigatorId: String, canGoBack: Boolean) {
    Row(arrangement = arrangeHorizontallySpacedBy(8), alignment = alignVerticallyToCenter(), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
        if (canGoBack) {
            Button(text = "Back", buttonType = textButton(), events = { NavigateUp(trigger = EventTriggers.onClick(), navigatorId = navigatorId) })
        }
        SimpleText(text = title, typography = typographyTitleMedium())
    }
}

private fun TileSchemaBuilderScope.helpGraph(prefix: String) {
    val navigator = "${prefix}_nav"
    Column(style = { size(width = fillHorizontally(), height = fixedVertically(220)); background(color(themeColorSurfaceContainerHighest())); clip(roundedCornerShape(20)) }) {
        NestedNavigationGraph(
            id = "${prefix}_graph",
            navigatorId = navigator,
            startEntryId = "${prefix}_home",
            defaultTransition = slideOverTransition(),
            defaultPopTransition = slideOutToRightTransition(),
            style = { size(width = fillHorizontally(), height = fillVertically()) },
            events = {
                reportEntries("${prefix}_line", mapOf("${prefix}_home" to "Help center") + helpTopics.associate { "${prefix}_${it.first}" to "Help center, ${it.second}" })
            },
            entries = {
                entry(
                    screenId = "${prefix}_home",
                    initialEvents = {},
                    initialTiles = {
                        Column(arrangement = arrangeVerticallySpacedBy(4), style = { size(width = fillHorizontally(), height = fillVertically()); padding(16) }) {
                            SimpleText(text = "How can we help?", typography = typographyTitleMedium())
                            helpTopics.forEach { (key, title, _) ->
                                Row(
                                    arrangement = arrangeHorizontallySpacedBy(12),
                                    alignment = alignVerticallyToCenter(),
                                    style = { size(width = fillHorizontally(), height = wrapVertically()); padding(vertical = 10) },
                                    events = { Navigate(trigger = EventTriggers.onClick(), navigatorId = navigator, destination = "${prefix}_$key") }
                                ) {
                                    SimpleText(text = title, typography = typographyBodyLarge(), style = { size(width = weightHorizontally(1f), height = wrapVertically()) })
                                    Icon(icon = icon("chevron_right"))
                                }
                            }
                        }
                    }
                )
                helpTopics.forEach { (key, title, text) ->
                    val own = if (key == "security") slowFade else null
                    entry(
                        screenId = "${prefix}_$key",
                        transition = own,
                        popTransition = own,
                        initialEvents = {},
                        initialTiles = {
                            Column(arrangement = arrangeVerticallySpacedBy(8), style = { size(width = fillHorizontally(), height = fillVertically()); padding(16) }) {
                                panelEntryHeader(title, navigator, canGoBack = true)
                                SimpleText(text = text, typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                            }
                        }
                    )
                }
            }
        )
    }
}

private fun TileSchemaBuilderScope.wizardGraph(prefix: String) {
    val navigator = "${prefix}_nav"
    Column(style = { size(width = fillHorizontally(), height = fixedVertically(220)); background(color(themeColorSurfaceContainerHighest())); clip(roundedCornerShape(20)) }) {
        NestedNavigationGraph(
            id = "${prefix}_graph",
            navigatorId = navigator,
            startEntryId = "${prefix}_plan",
            style = { size(width = fillHorizontally(), height = fillVertically()) },
            events = {
                reportEntries("${prefix}_line", wizardSteps.mapIndexed { i, s -> "${prefix}_${s.first}" to "Step ${i + 1} of ${wizardSteps.size}: ${s.second}" }.toMap())
            },
            entries = {
                wizardSteps.forEachIndexed { index, (key, title, text) ->
                    entry(
                        screenId = "${prefix}_$key",
                        initialEvents = {},
                        initialTiles = {
                            Column(arrangement = arrangeVerticallySpacedBy(12), style = { size(width = fillHorizontally(), height = fillVertically()); padding(16) }) {
                                SimpleText(text = title, typography = typographyTitleMedium())
                                SimpleText(text = text, typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                                Row(arrangement = arrangeHorizontallySpacedBy(8)) {
                                    if (index > 0 && index < wizardSteps.lastIndex) {
                                        Button(text = "Back", buttonType = outlinedButton(), events = { NavigateUp(trigger = EventTriggers.onClick(), navigatorId = navigator) })
                                    }
                                    if (index < wizardSteps.lastIndex) {
                                        Button(text = "Next", events = { Navigate(trigger = EventTriggers.onClick(), navigatorId = navigator, destination = "${prefix}_${wizardSteps[index + 1].first}") })
                                    } else {
                                        Button(
                                            text = "Start over",
                                            events = { NavigateClearingStack(trigger = EventTriggers.onClick(), navigatorId = navigator, destination = "${prefix}_${wizardSteps.first().first}") }
                                        )
                                    }
                                }
                            }
                        }
                    )
                }
            }
        )
    }
}

private fun nestedNavigationGraphEditorial() = ShowroomEditorial(
    summary = "A navigation back stack of its own inside a region of a screen.",
    overview = "NestedNavigationGraph hosts a Navigation 3 display inside a tile. The tile registers a navigator under `navigatorId`, starts the stack at `startEntryId` and shows whichever of its `entries` is on top. " +
        "Navigate, NavigateUp and NavigateClearingStack address it by that id, so the region moves between screens while the rest of the page stays where it is, and the system back gesture pops this stack, not the page's.\n\n" +
        "Each entry is declared with `entry(screenId, initialTiles, ...)`. Static tiles go in `initialTiles` and an empty `initialEvents` skips the screen request; leaving `initialEvents` out makes the entry load its content with GetScreen, " +
        "like a root screen. The graph fires OnNavigationEntrySet with the entry's id every time an entry is displayed, which is how the rest of the page can follow what the region is showing.",
    use = listOf(
        "A help or settings panel with its own drill-down next to other content.",
        "A wizard whose steps share one screen and one back stack.",
        "A master and detail layout where only the detail side navigates.",
        "A region that has to keep its own history while the page around it changes.",
    ),
    avoid = listOf(
        "Moving between whole screens: Navigate on the root navigator is enough.",
        "Switching sibling sections with no history: Tabs or NavigationBar.",
        "Showing and hiding a block: `visibility` is cheaper and keeps no stack.",
        "Two graphs with the same navigatorId on one page: they would answer to the same events.",
    ),
    schemas = listOf(
        ShowroomSchemaDoc(
            name = "Entry",
            description = "One screen of the graph, declared with `entry` inside the `entries` block.",
            rows = listOf(
                ShowroomProperty("screenId", "String", "required", "Identifies the entry. Matches `startEntryId` and the `destination` of Navigate events."),
                ShowroomProperty("initialTiles", "TileSchemaBuilderScope.() -> Unit", "{}", "Tiles shown for this entry, and while its data loads."),
                ShowroomProperty("initialEvents", "EventSchemaBuilderScope.() -> Unit", "GetScreen on display, then ChangeScreenState to success", "Events run when the entry is displayed. The default events have the fixed ids <screenId>::getScreen and <screenId>::changeScreenState. Pass an empty block for static content."),
                ShowroomProperty("failureTiles", "TileSchemaBuilderScope.() -> Unit", "{}", "Tiles shown if loading the entry fails."),
                ShowroomProperty("failureEvents", "EventSchemaBuilderScope.() -> Unit", "{}", "Events run when loading fails, such as a retry."),
                ShowroomProperty("transition", "ContentTransitionSchema?", "null", "Enter and exit transition for this entry. `null` uses the graph's `defaultTransition`."),
                ShowroomProperty("popTransition", "ContentTransitionSchema?", "null", "Transition when going back from this entry. `null` uses `defaultPopTransition`."),
                ShowroomProperty("predictivePopTransition", "ContentTransitionSchema?", "null", "Transition during the predictive back gesture. `null` uses `defaultPredictivePopTransition`."),
            )
        ),
    ),
    mainDemo = { helpGraph("ng_try") },
    useCases = listOf(
        ShowroomUseCase(
            title = "A help center that drills down inside its own box",
            scenario = "The box starts on a list of three topics. Tapping a topic opens it in the same box with a Back button, and the line under the box always says where the region is, starting at Help center. " +
                "Billing and Account slide over the list, the default of the graph, while Security declares its own transition and fades in and out slowly. Back returns to the list, and Back to the start resets the stack from outside the graph, which also works when it is already on the list.",
            code = """
                NestedNavigationGraph(
                    navigatorId = "help_nav",
                    startEntryId = "help_home",
                    defaultTransition = slideOverTransition(),
                    defaultPopTransition = slideOutToRightTransition(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onNavigationEntrySet("help_billing"),
                            updates = { update("help_line", inlineTileUpdateData("text" to "Help center, Billing")) }
                        )
                    },
                    entries = {
                        entry(
                            screenId = "help_home",
                            initialEvents = {},
                            initialTiles = {
                                Row(events = { Navigate(trigger = EventTriggers.onClick(), navigatorId = "help_nav", destination = "help_billing") }) {
                                    SimpleText(text = "Billing")
                                }
                            }
                        )
                        entry(
                            screenId = "help_billing",
                            initialEvents = {},
                            initialTiles = { Button(text = "Back", events = { NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "help_nav") }) }
                        )
                        entry(
                            screenId = "help_security",
                            transition = fadeTransition(animationSpec = AnimationSpecSchema.Tween(durationMillis = 700)),
                            popTransition = fadeTransition(animationSpec = AnimationSpecSchema.Tween(durationMillis = 700)),
                            initialEvents = {},
                            initialTiles = { SimpleText(text = "Security") }
                        )
                    }
                )
            """,
            demo = {
                Column(arrangement = arrangeVerticallySpacedBy(8), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    helpGraph("ng_help")
                    SimpleText(id = "ng_help_line", text = "Help center", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                    Button(
                        text = "Back to the start",
                        buttonType = textButton(),
                        events = { NavigateClearingStack(trigger = EventTriggers.onClick(), navigatorId = "ng_help_nav", destination = "ng_help_home") }
                    )
                }
            }
        ),
        ShowroomUseCase(
            title = "A three-step setup wizard",
            scenario = "Step 1 has only Next, step 2 has Back and Next, and step 3 has only Start over, so no button leads off either end of the stack. The line under the box reads Step n of 3 from OnNavigationEntrySet " +
                "and follows Back too. Start over clears the stack and returns to step 1, so the wizard can be run again from any state.",
            code = """
                NestedNavigationGraph(
                    navigatorId = "wizard_nav",
                    startEntryId = "wizard_plan",
                    events = { /* one OnNavigationEntrySet per step writes "Step n of 3" */ },
                    entries = {
                        entry(screenId = "wizard_plan", initialEvents = {}, initialTiles = {
                            Button(text = "Next", events = { Navigate(trigger = EventTriggers.onClick(), navigatorId = "wizard_nav", destination = "wizard_team") })
                        })
                        entry(screenId = "wizard_done", initialEvents = {}, initialTiles = {
                            Button(text = "Start over", events = { NavigateClearingStack(trigger = EventTriggers.onClick(), navigatorId = "wizard_nav", destination = "wizard_plan") })
                        })
                    }
                )
            """,
            demo = {
                Column(arrangement = arrangeVerticallySpacedBy(8), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    wizardGraph("ng_wiz")
                    SimpleText(id = "ng_wiz_line", text = "Step 1 of ${wizardSteps.size}: ${wizardSteps.first().second}", typography = typographyTitleSmall())
                }
            }
        ),
    ),
    related = listOf(
        eventRelation("Navigate", "Push an entry of the graph"),
        eventRelation("NavigateUp", "Pop the graph's own stack"),
        eventRelation("NavigateClearingStack", "Reset the stack to one entry"),
        tileRelation("Tabs", "Sections with no history"),
        tileRelation("NavigationBar", "Top-level destinations"),
        tileRelation("Pager", "Swipeable pages"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The navigator is registered while the tile is on screen and removed when it leaves, so events aimed at its `navigatorId` only work then."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "An empty `initialEvents` makes an entry static. Without it every entry runs GetScreen on display, so a screen with that id must exist on the server."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "OnNavigationEntrySet also fires for the start entry and again when navigation returns to an entry, so a status line stays correct after Back."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "Give a graph a bounded height. It fills its tile, and inside a scrolling page an unbounded height has nothing to fill."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "Entry state is kept per entry, so going Back and forward again keeps what the user typed in a field of that entry."),
    ),
    replacesVariations = true,
)
