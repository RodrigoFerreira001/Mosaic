package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.navigation.navigate_up

import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunner
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunningScope
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.core.data.schemas.event.events.navigation.NavigateUpEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers

object NavigateUpEventRunner : EventRunner<NavigateUpEventSchema> {

    override suspend fun EventRunningScope.runEvent(event: NavigateUpEventSchema) {
        val navigator = get<NavigatorsHolder>()[event.navigatorId]
        if (navigator != null && navigator.canGoBack()) {
            navigator.goBack()
            onTrigger(EventTriggers.onSuccess())
        } else {
            onTrigger(EventTriggers.onFailure())
            logError(
                tag = "NavigateUpEventRunner",
                throwable = Throwable(
                    if (navigator == null) "No navigator registered under ${event.navigatorId}"
                    else "Nothing to go back to on ${event.navigatorId}"
                )
            )
        }
    }
}