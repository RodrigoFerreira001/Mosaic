package dev.catbit.mosaic.client.ui.sdui.implementations.event.animation

import dev.catbit.mosaic.client.logger.DefaultMosaicLogger
import dev.catbit.mosaic.client.logger.MosaicLogger
import dev.catbit.mosaic.client.ui.sdui.foundation.animation.AnimationScreenTilesBroadcastData
import dev.catbit.mosaic.client.ui.sdui.foundation.data_holder.ScreenDataHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventManager
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunnerManager
import dev.catbit.mosaic.client.ui.sdui.foundation.screen.ScreenBehaviorsHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastData
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.manager.behaviors.TilesEditor
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.manager.behaviors.TilesEventDispatcher
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.manager.behaviors.TilesOverlaysEditor
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.manager.behaviors.TilesValueProducer
import dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation.pause.PauseAnimationEventRunner
import dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation.play.PlayAnimationEventRunner
import dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation.resume.ResumeAnimationEventRunner
import dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation.seek.SeekAnimationEventRunner
import dev.catbit.mosaic.client.ui.sdui.implementations.event.events.animation.stop.StopAnimationEventRunner
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.animation.PauseAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.animation.PlayAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.animation.ResumeAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.animation.SeekAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.animation.StopAnimationEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.runBlocking
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import java.lang.reflect.Proxy
import kotlin.test.Test
import kotlin.test.assertEquals

class AnimationEventRunnersTest {

    private val broadcasts = mutableListOf<ScreenTilesBroadcastData>()

    private inline fun <reified T : Any> stub(crossinline onCall: (String, Array<Any?>?) -> Any? = { _, _ -> null }): T =
        Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, method, args -> onCall(method.name, args) } as T

    private fun manager(): EventManager {
        val scope = koinApplication { modules(module { single<MosaicLogger> { DefaultMosaicLogger() } }) }.koin.createScope<Any>("test")
        val manager = EventManager(
            screenId = "screen",
            eventRunnerManager = EventRunnerManager(
                mapOf(
                    PlayAnimationEventSchema::class to PlayAnimationEventRunner,
                    PauseAnimationEventSchema::class to PauseAnimationEventRunner,
                    ResumeAnimationEventSchema::class to ResumeAnimationEventRunner,
                    StopAnimationEventSchema::class to StopAnimationEventRunner,
                    SeekAnimationEventSchema::class to SeekAnimationEventRunner,
                )
            ),
            koinScope = scope
        )
        manager.attachTilesEditor(stub<TilesEditor>())
        manager.attachTilesOverlaysEditor(stub<TilesOverlaysEditor>())
        manager.attachTilesEventDispatcher(stub<TilesEventDispatcher>())
        manager.attachDataHolder(stub<ScreenDataHolder>())
        manager.attachTilesValueProducer(stub<TilesValueProducer>())
        manager.attachScreenBehaviors(stub<ScreenBehaviorsHolder> { name, args ->
            if (name == "broadcastData") broadcasts += args!![0] as ScreenTilesBroadcastData
            null
        })
        return manager
    }

    private fun run(event: EventSchema) = runBlocking { manager().runEvent(event, data = null) }

    @Test
    fun playBroadcastsItsParametersToTheTargetTile() = testCase {
        whenever { run(PlayAnimationEventSchema("e", EventTriggers.onClick(), null, "spin", fromStart = false, reverse = true, speed = 2.5f)) }

        then { assertEquals(listOf<ScreenTilesBroadcastData>(AnimationScreenTilesBroadcastData.Play("spin", false, true, 2.5f)), broadcasts) }
    }

    @Test
    fun playKeepsItsDefaults() = testCase {
        whenever { run(PlayAnimationEventSchema("e", EventTriggers.onClick(), null, "spin")) }

        then { assertEquals(listOf<ScreenTilesBroadcastData>(AnimationScreenTilesBroadcastData.Play("spin", true, false, 1f)), broadcasts) }
    }

    @Test
    fun pauseAndResumeBroadcastTheirCommands() = testCase {
        whenever {
            run(PauseAnimationEventSchema("e", EventTriggers.onClick(), null, "spin"))
            run(ResumeAnimationEventSchema("e", EventTriggers.onClick(), null, "spin"))
        }

        then {
            assertEquals(
                listOf<ScreenTilesBroadcastData>(AnimationScreenTilesBroadcastData.Pause("spin"), AnimationScreenTilesBroadcastData.Resume("spin")),
                broadcasts
            )
        }
    }

    @Test
    fun stopBroadcastsTheResetFlag() = testCase {
        whenever {
            run(StopAnimationEventSchema("e", EventTriggers.onClick(), null, "spin"))
            run(StopAnimationEventSchema("e", EventTriggers.onClick(), null, "spin", reset = false))
        }

        then {
            assertEquals(
                listOf<ScreenTilesBroadcastData>(AnimationScreenTilesBroadcastData.Stop("spin", true), AnimationScreenTilesBroadcastData.Stop("spin", false)),
                broadcasts
            )
        }
    }

    @Test
    fun seekBroadcastsTheFractionUnclamped() = testCase {
        whenever { run(SeekAnimationEventSchema("e", EventTriggers.onClick(), null, "spin", fraction = 7f)) }

        then { assertEquals(listOf<ScreenTilesBroadcastData>(AnimationScreenTilesBroadcastData.Seek("spin", 7f)), broadcasts) }
    }

    @Test
    fun onlyTheChildrenOnSuccessRunAfterTheBroadcast() = testCase {
        val onSuccess = given { PauseAnimationEventSchema("a", EventTriggers.onSuccess(), null, "after") }
        val onFailure = given { PauseAnimationEventSchema("b", EventTriggers.onFailure(), null, "never") }

        whenever { run(PlayAnimationEventSchema("e", EventTriggers.onClick(), persistentListOf(onSuccess, onFailure), "spin")) }

        then {
            assertEquals(
                listOf<ScreenTilesBroadcastData>(AnimationScreenTilesBroadcastData.Play("spin", true, false, 1f), AnimationScreenTilesBroadcastData.Pause("after")),
                broadcasts
            )
        }
    }

    @Test
    fun anUnknownTileIdIsStillBroadcastAndSucceeds() = testCase {
        val child = given { PauseAnimationEventSchema("a", EventTriggers.onSuccess(), null, "child") }

        whenever { run(StopAnimationEventSchema("e", EventTriggers.onClick(), persistentListOf(child), "does_not_exist")) }

        then { assertEquals(2, broadcasts.size) }
    }
}
