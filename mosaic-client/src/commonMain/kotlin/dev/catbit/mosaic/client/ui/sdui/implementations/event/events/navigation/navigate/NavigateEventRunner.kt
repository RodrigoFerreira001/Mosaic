package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.navigation.navigate

import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunner
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunningScope
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.screen.ScreenExtrasHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.poppingUpTo
import dev.catbit.mosaic.core.data.schemas.event.events.navigation.NavigateEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers

object NavigateEventRunner : EventRunner<NavigateEventSchema> {

    override suspend fun EventRunningScope.runEvent(event: NavigateEventSchema) {
        val navigator = get<NavigatorsHolder>()[event.navigatorId]
        val isDeclared = get<ScreenExtrasHolder>().forNavigator(event.navigatorId)
            .getExtraOrNull(event.destination) != null
        navigator?.takeIf { isDeclared }?.navigate(
            destination = event.destination,
            // Navigation args are never null by design, so nulls from incomingData are dropped here.
            navigationData = incomingData.asMapAny().orEmpty().filterValues { it != null }
                .mapValues { it.value as Any } + event.data.orEmpty(),
            poppingUpTo = event.popUpTo?.let { popUpTo ->
                poppingUpTo(
                    target = popUpTo.destination,
                    inclusive = popUpTo.inclusive
                )
            },
            launchSingleTop = event.launchSingleTop
        )?.also {
            onTrigger(EventTriggers.onSuccess())
        } ?: run {
            onTrigger(EventTriggers.onFailure())
            logError(
                tag = "NavigateEventRunner",
                throwable = Throwable(
                    if (navigator == null) "No navigator registered under ${event.navigatorId}"
                    else "Destination ${event.destination} is not declared by ${event.navigatorId}"
                )
            )
        }
    }
}