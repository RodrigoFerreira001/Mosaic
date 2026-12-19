package dev.catbit.mosaic.sample.server.endpoints.screen.screens.about

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.HubTone
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubCards
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubHero
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubScaffold
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubTitle
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.goToHomeTab
import dev.catbit.mosaic.sample.server.endpoints.screen.ScreenBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.events.eventCatalogEntries
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tiles.tileCatalogEntries
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimary
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeExtraLarge
import dev.catbit.mosaic.server.builder.text.boldFontWeight
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium
import io.ktor.server.routing.RoutingCall

private class AboutStep(val title: String, val text: String)

private val journey = listOf(
    AboutStep("The client asks", "When a screen is needed, the client requests it by id. Nothing about the screen is compiled into the app."),
    AboutStep("The server builds", "Kotlin code on the backend assembles the screen as a tree of tiles, with the events each one can fire, using the typed DSL."),
    AboutStep("The wire carries data", "The tree is serialized to JSON using the schemas of mosaic-core, the same Kotlin types the client reads back."),
    AboutStep("The client renders", "Each tile is handed to the Compose renderer registered for its schema, so a Button becomes a real Material button."),
    AboutStep("Events run", "A tap, a typed value or a network answer fires a trigger. The events wired to it run in a chain and can update tiles, call the server or navigate."),
)

private class AboutModule(val icon: String, val name: String, val text: String, val tab: String? = null)

private val modules = listOf(
    AboutModule("data_object", "mosaic-core", "The contract. Every tile and event schema, the polymorphic serializer and the responses. Server and client both depend on it, and only on it."),
    AboutModule("code", "mosaic-server", "The backend DSL. Type-safe builders for tiles, events, screens and navigation graphs. A plain JVM library, with no HTTP server of its own."),
    AboutModule("devices", "mosaic-client", "The engine. It deserializes schemas, renders them with Compose Multiplatform on Android, iOS, Desktop and Web, and runs the events."),
    AboutModule("rule", "mosaic-ksp", "Optional. Reads the trigger annotations on schemas and generates a registry of which node fires which trigger, for tooling and tests."),
    AboutModule("science", "mosaic-server-test", "Optional. Runs the real client offscreen against your backend in a unit test, on simulated devices and networks, and validates screens without a client.", tab = "testing"),
)

private class AboutStrength(val icon: String, val title: String, val text: String)

private val strengths = listOf(
    AboutStrength("sync_alt", "One contract, both sides", "Server and client share the same Kotlin schema types, so a change to a tile breaks the build on both sides instead of breaking a screen in production."),
    AboutStrength("data_object", "A DSL, not JSON", "Screens are written in Kotlin with autocomplete and compile-time checks, then serialized for you."),
    AboutStrength("bolt", "Change a screen without a release", "Because the server describes the screen on every request, a new flow or a fixed string is a backend deploy."),
    AboutStrength("link", "Behavior as data", "Events chain: read data, transform it, call an API, update tiles, navigate. The result of each step reaches the next as incoming data."),
    AboutStrength("widgets", "Material 3 components", "The catalog maps tiles to Compose Material 3 components, and the project tracks which parameters of each one are already exposed."),
    AboutStrength("extension", "Extensible by design", "A new tile or event is a schema, a builder and a renderer or runner, registered next to the built-in ones, with no change to the core."),
)

object AboutScreenBuilder : ScreenBuilder {

    override fun canBuild(screenId: String) = screenId == "about"

    override suspend fun RoutingCall.build() = Screen(id = "about") {
        ShowroomHubScaffold(id = "about_root") {
            ShowroomHubHero(
                eyebrow = "About",
                iconName = "info",
                title = "Mosaic",
                text = "A Server-Driven UI framework for Kotlin Multiplatform. The backend describes each screen, its styling and its behavior as a typed tree, " +
                    "and the client renders and runs it with Compose Multiplatform. Ship a UI change by deploying Kotlin on the server.",
                ctaLabel = "Browse the tiles",
                ctaEntry = "tiles"
            )

            ShowroomHubTitle(
                "You are using it right now",
                iconName = "play_circle", tone = HubTone.PRIMARY, description = "Every screen of this showroom, including this one, is a Mosaic screen served by the sample server and rendered by the sample client. " +
                    "The demos on the tile and event pages are real tiles and real events, so what you tap is what the framework does."
            )
            ShowroomHubCards(basis = 380) {
                ShowroomHubCard(iconName = "widgets", tone = HubTone.PRIMARY, title = "Try a tile", text = "Open the catalog, pick any tile and use its demo.", events = { goToHomeTab("tiles") })
                ShowroomHubCard(iconName = "bolt", tone = HubTone.SECONDARY, title = "Follow an event", text = "Events are the behavior side: chain them and watch data flow.", events = { goToHomeTab("events") })
                ShowroomHubCard(iconName = "rocket_launch", tone = HubTone.TERTIARY, title = "Build your first screen", text = "From the dependencies to a running screen, step by step.", events = { goToHomeTab("get_started") })
            }

            ShowroomHubTitle("How a screen reaches the user", iconName = "route", tone = HubTone.SECONDARY, description = "Five steps, the same for every screen and every platform.")
            ShowroomHubCards(basis = 240) {
                journey.forEachIndexed { index, step -> journeyStep(index + 1, step) }
            }

            ShowroomHubTitle("What it gives you", iconName = "auto_awesome", tone = HubTone.TERTIARY)
            ShowroomHubCards(basis = 380) {
                strengths.forEachIndexed { i, it -> ShowroomHubCard(iconName = it.icon, title = it.title, text = it.text, tone = HubTone.cycle(i)) }
            }

            ShowroomHubTitle("The modules", iconName = "deployed_code", tone = HubTone.PRIMARY, description = "Server and client never depend on each other, only on the shared contract.")
            ShowroomHubCards(basis = 280) {
                modules.forEachIndexed { i, it -> ShowroomHubCard(iconName = it.icon, title = it.name, text = it.text, tone = HubTone.cycle(i), events = { it.tab?.let { tab -> goToHomeTab(tab) } }) }
            }

            ShowroomHubTitle("Know before you adopt", iconName = "info", tone = HubTone.SECONDARY)
            ShowroomHubCards(basis = 480) {
                ShowroomHubCard(
                    iconName = "construction",
                    tone = HubTone.TERTIARY, title = "In active development",
                    text = "Mosaic is built and maintained by one person. Some subsystems, such as persisted data and offline caching, are still being reworked, so check the documentation of what you rely on.",
                    basis = 420
                )
                ShowroomHubCard(
                    iconName = "menu_book",
                    tone = HubTone.PRIMARY, title = "Where the facts live",
                    text = "The KDoc of each schema is the source of truth. The tile and event pages of this showroom are written from it, and the API reference is generated from the same source.",
                    basis = 420
                )
            }
        }
    }
}

private fun TileSchemaBuilderScope.journeyStep(number: Int, step: AboutStep) {
    val tone = HubTone.cycle(number - 1)
    Row(
        style = {
            size(width = flexHorizontally(grow = 1f, basis = flexBasisFixed(240), alignSelf = flexAlignSelfStretch()), height = fillVertically())
            clip(themeShape(themeShapeExtraLarge()))
            background(color(tone.container))
            padding(horizontal = 24, vertical = 24)
        },
        arrangement = arrangeHorizontallySpacedBy(14)
    ) {
        Box(
            alignment = alignToCenter(),
            style = {
                size(width = fixedHorizontally(36), height = fixedVertically(36))
                clip(circleShape())
                background(color(tone.accent))
            }
        ) {
            SimpleText(text = number.toString(), typography = typographyTitleMedium(), fontWeight = boldFontWeight(), color = color(tone.onAccent))
        }
        Column(arrangement = arrangeVerticallySpacedBy(6), style = { size(width = weightHorizontally(1f), height = wrapVertically()) }) {
            SimpleText(text = step.title, typography = typographyTitleMedium(), fontWeight = boldFontWeight(), color = color(tone.onContainer))
            SimpleText(text = step.text, typography = typographyBodyMedium(), color = color(tone.onContainer))
        }
    }
}
