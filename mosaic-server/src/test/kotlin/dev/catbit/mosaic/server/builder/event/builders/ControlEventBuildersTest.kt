package dev.catbit.mosaic.server.builder.event.builders

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.CancelEventsEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.RunCancellableEventsEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.RunEventsEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.UpdateEventsEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.menu.ToggleMenuEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.navigation.NavigateClearingStackEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.navigation.NavigateEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.navigation.NavigateEventSchema.PopUpTo
import dev.catbit.mosaic.core.data.schemas.event.events.navigation.NavigateUpEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.popup.TogglePopupEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.pull_to_refresh.StopRefreshingEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.security.RequestPermissionEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.security.RequestPermissionEventSchema.Permissions
import dev.catbit.mosaic.core.data.schemas.event.events.system.BroadcastToSystemEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.system.BroadcastToSystemEventSchema.BroadcastData
import dev.catbit.mosaic.core.data.schemas.event.events.system.CheckIfHasInternetConnectionEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.system.DropCachesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.system.OpenExternalLinkEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.EventList
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.CancelEvents
import dev.catbit.mosaic.server.builder.event.builders.event.RunCancellableEvents
import dev.catbit.mosaic.server.builder.event.builders.event.RunEvents
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.event.builders.event.UpdateEvents
import dev.catbit.mosaic.server.builder.event.builders.menu.ToggleMenu
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.navigation.NavigateClearingStack
import dev.catbit.mosaic.server.builder.event.builders.navigation.NavigateUp
import dev.catbit.mosaic.server.builder.event.builders.navigation.poppingUpTo
import dev.catbit.mosaic.server.builder.event.builders.popup.TogglePopup
import dev.catbit.mosaic.server.builder.event.builders.pull_to_refresh.StopRefreshing
import dev.catbit.mosaic.server.builder.event.builders.security.RequestPermission
import dev.catbit.mosaic.server.builder.event.builders.security.cameraPermission
import dev.catbit.mosaic.server.builder.event.builders.security.contactsPermission
import dev.catbit.mosaic.server.builder.event.builders.security.galleryPermission
import dev.catbit.mosaic.server.builder.event.builders.security.locationPermission
import dev.catbit.mosaic.server.builder.event.builders.security.microphonePermission
import dev.catbit.mosaic.server.builder.event.builders.security.notificationPermission
import dev.catbit.mosaic.server.builder.event.builders.security.storagePermission
import dev.catbit.mosaic.server.builder.event.builders.system.BroadcastToSystem
import dev.catbit.mosaic.server.builder.event.builders.system.CheckIfHasInternetConnection
import dev.catbit.mosaic.server.builder.event.builders.system.DropCaches
import dev.catbit.mosaic.server.builder.event.builders.system.OpenExternalLink
import dev.catbit.mosaic.server.builder.event.builders.system.incomingBroadcastData
import dev.catbit.mosaic.server.builder.event.builders.system.inlineBroadcastData
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ControlEventBuildersTest {

    private fun build(block: EventSchemaBuilderScope.() -> Unit) = EventSchemaBuilderScope().apply(block).build()

    private val child = TriggerEventEventSchema(id = "next", trigger = EventTriggers.onSuccess(), events = persistentListOf(), eventId = "save")

    private val children: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "next", trigger = EventTriggers.onSuccess(), eventId = "save")
    }

    @Test
    fun theEventControlEventsCarryEveryParameter() = testCase {
        val result = whenever {
            build {
                    CancelEvents(id = "cancel", trigger = EventTriggers.onClick(), cancellableEventId = "job", events = children)
                    RunCancellableEvents(id = "run", trigger = EventTriggers.onClick(), cancellableEventId = "work", tieToScreenLifecycle = true, events = children)
                    RunEvents(id = "all", trigger = EventTriggers.onClick(), events = children)
                    UpdateEvents(id = "update", trigger = EventTriggers.onClick(), events = children) {
                        update(eventId = "fetch", data = mapOf("page" to 2))
                        update(eventId = "send", data = mapOf("draft" to null))
                    }
                }
        }

        then {
            assertEquals(listOf<EventSchema>(
                    CancelEventsEventSchema(id = "cancel", trigger = EventTriggers.onClick(), events = persistentListOf(child), cancellableEventId = "job"),
                    RunCancellableEventsEventSchema(id = "run", trigger = EventTriggers.onClick(), events = persistentListOf(child), cancellableEventId = "work", tieToScreenLifecycle = true),
                    RunEventsEventSchema(id = "all", trigger = EventTriggers.onClick(), events = persistentListOf(child)),
                    UpdateEventsEventSchema(
                        id = "update",
                        trigger = EventTriggers.onClick(),
                        events = persistentListOf(child),
                        updates = persistentListOf(
                            UpdateEventsEventSchema.Update(eventId = "fetch", data = mapOf("page" to 2)),
                            UpdateEventsEventSchema.Update(eventId = "send", data = mapOf("draft" to null))
                        )
                    )
                ), result)
        }
    }

    @Test
    fun theNavigationEventsCarryEveryParameter() = testCase {
        val result = whenever {
            build {
                    Navigate(
                        id = "go",
                        trigger = EventTriggers.onClick(),
                        events = children,
                        destination = "details",
                        navigatorId = "main",
                        popUpTo = poppingUpTo(destination = "home", inclusive = true),
                        launchSingleTop = false,
                        data = mapOf("productId" to 7)
                    )
                    NavigateClearingStack(
                        id = "reset",
                        trigger = EventTriggers.onClick(),
                        events = children,
                        destination = "login",
                        navigatorId = "root",
                        launchSingleTop = false,
                        data = mapOf("reason" to "expired")
                    )
                    NavigateUp(id = "up", trigger = EventTriggers.onClick(), events = children, navigatorId = "inner")
                }
        }

        then {
            assertEquals(listOf<EventSchema>(
                    NavigateEventSchema(
                        id = "go",
                        trigger = EventTriggers.onClick(),
                        events = persistentListOf(child),
                        destination = "details",
                        navigatorId = "main",
                        popUpTo = PopUpTo(destination = "home", inclusive = true),
                        launchSingleTop = false,
                        data = mapOf("productId" to 7)
                    ),
                    NavigateClearingStackEventSchema(
                        id = "reset",
                        trigger = EventTriggers.onClick(),
                        events = persistentListOf(child),
                        destination = "login",
                        navigatorId = "root",
                        launchSingleTop = false,
                        data = mapOf("reason" to "expired")
                    ),
                    NavigateUpEventSchema(id = "up", trigger = EventTriggers.onClick(), events = persistentListOf(child), navigatorId = "inner")
                ), result)
        }
    }

    @Test
    fun navigationPopsNothingSendsNoDataAndClearingTheStackLaunchesSingleTopByDefault() = testCase {
        val (navigate, clearing) = whenever {
            build {
                Navigate(trigger = EventTriggers.onClick(), destination = "a", navigatorId = "main")
                NavigateClearingStack(trigger = EventTriggers.onClick(), destination = "b", navigatorId = "main")
            }
        }

        then {
            assertNull((navigate as NavigateEventSchema).popUpTo)
            assertNull(navigate.data)
            assertEquals(true, (clearing as NavigateClearingStackEventSchema).launchSingleTop)
            assertNull(clearing.data)
        }
    }

    @Test
    fun theSystemAndOverlayToggleEventsCarryEveryParameter() = testCase {
        val result = whenever {
            build {
                    BroadcastToSystem(id = "broadcast", trigger = EventTriggers.onClick(), events = children, broadcastId = "logout", data = inlineBroadcastData(mapOf("user" to 1)))
                    CheckIfHasInternetConnection(id = "online", trigger = EventTriggers.onClick(), events = children)
                    DropCaches(id = "drop", trigger = EventTriggers.onClick(), events = children, dropScreensCache = true, dropInitialGraphCache = false, dropVersionCache = true)
                    DropCaches(id = "dropGraph", trigger = EventTriggers.onClick(), dropScreensCache = false, dropInitialGraphCache = true, dropVersionCache = false)
                    OpenExternalLink(id = "link", trigger = EventTriggers.onClick(), events = children, url = "https://example.com")
                    ToggleMenu(id = "menu", trigger = EventTriggers.onClick(), events = children, menuId = "more")
                    TogglePopup(id = "popup", trigger = EventTriggers.onClick(), events = children, popupId = "tip")
                    StopRefreshing(id = "stop", trigger = EventTriggers.onClick(), events = children, tileId = "feed")
                    RequestPermission(id = "ask", trigger = EventTriggers.onClick(), events = children, permissions = listOf(cameraPermission(), locationPermission()))
                }
        }

        then {
            assertEquals(listOf<EventSchema>(
                    BroadcastToSystemEventSchema(id = "broadcast", trigger = EventTriggers.onClick(), events = persistentListOf(child), broadcastId = "logout", data = BroadcastData.Inline(mapOf("user" to 1))),
                    CheckIfHasInternetConnectionEventSchema(id = "online", trigger = EventTriggers.onClick(), events = persistentListOf(child)),
                    DropCachesEventSchema(id = "drop", trigger = EventTriggers.onClick(), events = persistentListOf(child), dropScreensCache = true, dropInitialGraphCache = false, dropVersionCache = true),
                    DropCachesEventSchema(id = "dropGraph", trigger = EventTriggers.onClick(), events = persistentListOf(), dropScreensCache = false, dropInitialGraphCache = true, dropVersionCache = false),
                    OpenExternalLinkEventSchema(id = "link", trigger = EventTriggers.onClick(), events = persistentListOf(child), url = "https://example.com"),
                    ToggleMenuEventSchema(id = "menu", trigger = EventTriggers.onClick(), events = persistentListOf(child), menuId = "more"),
                    TogglePopupEventSchema(id = "popup", trigger = EventTriggers.onClick(), events = persistentListOf(child), popupId = "tip"),
                    StopRefreshingEventSchema(id = "stop", trigger = EventTriggers.onClick(), events = persistentListOf(child), tileId = "feed"),
                    RequestPermissionEventSchema(id = "ask", trigger = EventTriggers.onClick(), events = persistentListOf(child), permissions = persistentListOf(Permissions.CAMERA, Permissions.LOCATION))
                ), result)
        }
    }

    @Test
    fun everyPermissionAndBroadcastHelperBuildsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any?, Any?>>(
                listOf(cameraPermission(), galleryPermission(), storagePermission(), microphonePermission(), locationPermission(), notificationPermission(), contactsPermission()) to Permissions.entries.toList(),
                incomingBroadcastData() to BroadcastData.Incoming,
                inlineBroadcastData("bye") to BroadcastData.Inline("bye")
            )
        }

        then { values.forEach { (built, expected) -> assertEquals(expected, built) } }
    }

    @Test
    fun eventListBuildsTheDeclaredEventsAndIsEmptyByDefault() = testCase {
        val (declared, empty) = whenever { EventList(children) to EventList() }

        then {
            assertEquals<List<EventSchema>>(listOf(child), declared)
            assertEquals<List<EventSchema>>(emptyList(), empty)
        }
    }

    @Test
    fun withOnlyTheRequiredParametersEachEventGetsARandomIdAndNoChildren() = testCase {
        val events = whenever {
            build {
                CancelEvents(trigger = EventTriggers.onClick(), cancellableEventId = "job")
                RunCancellableEvents(trigger = EventTriggers.onClick(), cancellableEventId = "job")
                RunEvents(trigger = EventTriggers.onClick())
                TriggerEvent(trigger = EventTriggers.onClick(), eventId = "save")
                UpdateEvents(trigger = EventTriggers.onClick()) { update("fetch", mapOf()) }
                Navigate(trigger = EventTriggers.onClick(), destination = "a", navigatorId = "main")
                NavigateClearingStack(trigger = EventTriggers.onClick(), destination = "a", navigatorId = "main")
                NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "main")
                BroadcastToSystem(trigger = EventTriggers.onClick(), broadcastId = "a", data = incomingBroadcastData())
                CheckIfHasInternetConnection(trigger = EventTriggers.onClick())
                DropCaches(trigger = EventTriggers.onClick(), dropScreensCache = true, dropInitialGraphCache = true, dropVersionCache = true)
                OpenExternalLink(trigger = EventTriggers.onClick(), url = "https://example.com")
                ToggleMenu(trigger = EventTriggers.onClick(), menuId = "a")
                TogglePopup(trigger = EventTriggers.onClick(), popupId = "a")
                StopRefreshing(trigger = EventTriggers.onClick(), tileId = "a")
                RequestPermission(trigger = EventTriggers.onClick(), permissions = listOf(cameraPermission()))
            }
        }

        then {
            assertTrue(events.all { it.id.isNotBlank() && it.events == emptyList<EventSchema>() }, events.toString())
            assertEquals(events.size, events.map { it.id }.toSet().size)
        }
    }
}
