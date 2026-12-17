package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.animation

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.logger.DefaultMosaicLogger
import dev.catbit.mosaic.client.logger.MosaicLogger
import dev.catbit.mosaic.client.ui.sdui.foundation.animation.AnimationScreenTilesBroadcastData
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.animation.animated_content.AnimatedContentTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.animation.animated_transform.AnimatedTransformTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.animation.animated_visibility.AnimatedVisibilityTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.wrapStyle
import dev.catbit.mosaic.core.data.schemas.animation.AnimatedValuesSchema
import dev.catbit.mosaic.core.data.schemas.animation.AnimationIterations
import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.EasingType
import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedContentTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedTransformTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedVisibilityTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.dsl.module
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class AnimationTileRenderersTest {

    private val red = Color(0xFFFF0000)
    private val green = Color(0xFF00FF00)

    private val childRenderers: Map<KClass<out TileSchema>, TileRenderer<*>> = mapOf(BoxTileSchema::class to BoxTileRenderer)

    private fun swatch(id: String, hex: String, height: Int = 40) = BoxTileSchema(
        id = id,
        tiles = persistentListOf(),
        events = null,
        style = StyleSchema(
            size = SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(40), SizeSchema.Behavior.Vertical.Fixed(height)),
            background = BackgroundSchema.SolidColor(color = ColorSchema.Hex(hex))
        ),
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        alignment = AlignmentSchema.TwoDimensional.Center
    )

    private fun hook(trigger: EventTrigger): EventSchema = TriggerEventEventSchema("hook", trigger, null, "target")

    private fun PixelMap.has(color: Color): Boolean {
        for (x in 0 until width) for (y in 0 until height) {
            val pixel = at(x, y)
            val tinted = if (color == red) pixel.red > 0.9f && pixel.green < 0.9f && pixel.blue < 0.9f
            else pixel.green > 0.9f && pixel.red < 0.9f && pixel.blue < 0.9f
            if (tinted) return true
        }
        return false
    }

    private fun ComposeUiTest.shows(color: Color) = onRoot().captureToImage().toPixelMap().has(color)

    private fun List<UIEvent>.triggers() = flatMap { (it as UIEvent.EventSchemaHolderUIEvent).events.map { event -> event.trigger } }

    private fun transform(
        from: AnimatedValuesSchema = AnimatedValuesSchema(alpha = 1f),
        to: AnimatedValuesSchema = AnimatedValuesSchema(alpha = 0f),
        autoPlay: Boolean = false,
        iterations: AnimationIterations = AnimationIterations.Finite(1),
        events: List<EventSchema>? = null,
    ) = AnimatedTransformTileSchema(
        id = "anim",
        events = events?.toImmutableList(),
        style = wrapStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        from = from,
        to = to,
        spec = AnimationSpecSchema.Tween(durationMillis = 1000, delayMillis = 0, easing = EasingType.LINEAR),
        iterations = iterations,
        autoPlay = autoPlay,
        tiles = persistentListOf(swatch("child", "#FF0000"))
    )

    private fun visibility(visible: Boolean, events: List<EventSchema>? = null, animateSize: AnimationSpecSchema? = null) = AnimatedVisibilityTileSchema(
        id = "vis",
        events = events?.toImmutableList(),
        style = wrapStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        visible = visible,
        enter = persistentListOf(EnterTransitionSchema.FadeIn(AnimationSpecSchema.Tween(500, 0, EasingType.LINEAR))),
        exit = persistentListOf(ExitTransitionSchema.FadeOut(AnimationSpecSchema.Tween(500, 0, EasingType.LINEAR))),
        animateSize = animateSize,
        tiles = persistentListOf(swatch("child", "#FF0000"))
    )

    private fun content(key: String, entries: List<AnimatedContentTileSchema.Entry>, events: List<EventSchema>? = null, animateSize: AnimationSpecSchema? = null) = AnimatedContentTileSchema(
        id = "content",
        events = events?.toImmutableList(),
        style = wrapStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        currentKey = key,
        contents = entries.toImmutableList(),
        animateSize = animateSize,
    )

    private fun entry(key: String, hex: String) = AnimatedContentTileSchema.Entry(key, persistentListOf(swatch("c_$key", hex)))

    private val slowSize = AnimationSpecSchema.Tween(durationMillis = 1000, delayMillis = 0, easing = EasingType.LINEAR)

    private fun ComposeUiTest.rootHeight() = onRoot().fetchSemanticsNode().size.height

    private fun tallEntry(key: String) = AnimatedContentTileSchema.Entry(key, persistentListOf(swatch("c_$key", "#00FF00", height = 120)))

    private val koin = module { single<MosaicLogger> { DefaultMosaicLogger() } }

    private fun send(channel: ScreenTilesBroadcastChannel, data: AnimationScreenTilesBroadcastData) {
        CoroutineScope(Dispatchers.Default).launch { channel.broadcast(data) }
        Thread.sleep(50)
    }

    @Test
    fun aTransformIsHeldAtItsFromValuesUntilPlayed() = runComposeUiTest {
        mainClock.autoAdvance = false
        renderTile(AnimatedTransformTileRenderer, transform(), childRenderers = childRenderers, density = 1f)
        mainClock.advanceTimeBy(2000)

        assertTrue(shows(red))
    }

    @Test
    fun aPlayCommandAnimatesTheChildAndTheEndTriggerFires() = runComposeUiTest {
        mainClock.autoAdvance = false
        val received = mutableListOf<UIEvent>()
        val channel = ScreenTilesBroadcastChannel()
        val events = listOf(hook(EventTriggers.onAnimationStart()), hook(EventTriggers.onAnimationEnd()))
        renderTile(AnimatedTransformTileRenderer, transform(events = events), onEvent = { received += it }, childRenderers = childRenderers, density = 1f, broadcastChannel = channel)
        mainClock.advanceTimeBy(100)

        send(channel, AnimationScreenTilesBroadcastData.Play("anim", fromStart = true, reverse = false, speed = 1f))
        mainClock.advanceTimeBy(300)
        assertEquals(listOf<EventTrigger>(EventTriggers.onAnimationStart()), received.triggers())
        assertTrue(shows(red))

        mainClock.advanceTimeBy(1500)
        assertEquals(listOf(EventTriggers.onAnimationStart(), EventTriggers.onAnimationEnd()), received.triggers())
        assertFalse(shows(red))
    }

    @Test
    fun aCommandForAnotherTileIsIgnored() = runComposeUiTest {
        mainClock.autoAdvance = false
        val received = mutableListOf<UIEvent>()
        val channel = ScreenTilesBroadcastChannel()
        renderTile(AnimatedTransformTileRenderer, transform(events = listOf(hook(EventTriggers.onAnimationStart()))), onEvent = { received += it }, childRenderers = childRenderers, density = 1f, broadcastChannel = channel)

        send(channel, AnimationScreenTilesBroadcastData.Play("other", fromStart = true, reverse = false, speed = 1f))
        mainClock.advanceTimeBy(500)

        assertTrue(received.triggers().isEmpty())
        assertTrue(shows(red))
    }

    @Test
    fun autoPlayStartsWithoutAnyCommand() = runComposeUiTest {
        mainClock.autoAdvance = false
        val received = mutableListOf<UIEvent>()
        renderTile(AnimatedTransformTileRenderer, transform(autoPlay = true, events = listOf(hook(EventTriggers.onAnimationStart()))), onEvent = { received += it }, childRenderers = childRenderers, density = 1f)
        mainClock.advanceTimeBy(200)

        assertEquals(listOf<EventTrigger>(EventTriggers.onAnimationStart()), received.triggers())
    }

    @Test
    fun seekMovesTheFrameWithoutPlaying() = runComposeUiTest {
        mainClock.autoAdvance = false
        val channel = ScreenTilesBroadcastChannel()
        renderTile(AnimatedTransformTileRenderer, transform(), childRenderers = childRenderers, density = 1f, broadcastChannel = channel)
        mainClock.advanceTimeBy(100)

        send(channel, AnimationScreenTilesBroadcastData.Seek("anim", 1f))
        mainClock.advanceTimeBy(100)
        assertFalse(shows(red))

        send(channel, AnimationScreenTilesBroadcastData.Seek("anim", 0f))
        mainClock.advanceTimeBy(100)
        assertTrue(shows(red))
    }

    @Test
    fun stopWithResetReturnsToTheFromValuesAndFiresCancel() = runComposeUiTest {
        mainClock.autoAdvance = false
        val received = mutableListOf<UIEvent>()
        val channel = ScreenTilesBroadcastChannel()
        renderTile(AnimatedTransformTileRenderer, transform(events = listOf(hook(EventTriggers.onAnimationCancel()))), onEvent = { received += it }, childRenderers = childRenderers, density = 1f, broadcastChannel = channel)
        mainClock.advanceTimeBy(100)

        send(channel, AnimationScreenTilesBroadcastData.Play("anim", true, false, 1f))
        mainClock.advanceTimeBy(500)
        send(channel, AnimationScreenTilesBroadcastData.Stop("anim", reset = true))
        mainClock.advanceTimeBy(100)

        assertEquals(listOf<EventTrigger>(EventTriggers.onAnimationCancel()), received.triggers())
        assertTrue(shows(red))
    }

    @Test
    fun aRepeatingTransformFiresRepeatWithTheIterationNumber() = runComposeUiTest {
        mainClock.autoAdvance = false
        val received = mutableListOf<UIEvent>()
        renderTile(
            AnimatedTransformTileRenderer,
            transform(autoPlay = true, iterations = AnimationIterations.Finite(3), events = listOf(hook(EventTriggers.onAnimationRepeat()))),
            onEvent = { received += it }, childRenderers = childRenderers, density = 1f
        )
        mainClock.advanceTimeBy(1500)

        val data = received.map { it as UIEvent.EventSchemaHolderUIEvent }.filter { it.events.isNotEmpty() }.map { it.data }
        assertEquals(listOf<Any?>(2), data)
    }

    @Test
    fun aVisibleTileIsShownOnTheFirstFrame() = runComposeUiTest {
        mainClock.autoAdvance = false
        val received = mutableListOf<UIEvent>()
        renderTile(AnimatedVisibilityTileRenderer, visibility(true, listOf(hook(EventTriggers.onAnimationStart()))), onEvent = { received += it }, childRenderers = childRenderers, density = 1f)
        mainClock.advanceTimeBy(16)

        assertTrue(shows(red))
        assertTrue(received.triggers().isEmpty())
    }

    @Test
    fun aHiddenTileRendersNothingUntilPlayedAndPlayShowsIt() = runComposeUiTest {
        mainClock.autoAdvance = false
        val received = mutableListOf<UIEvent>()
        val channel = ScreenTilesBroadcastChannel()
        val events = listOf(hook(EventTriggers.onAnimationStart()), hook(EventTriggers.onAnimationEnd()))
        renderTile(AnimatedVisibilityTileRenderer, visibility(false, events), onEvent = { received += it }, childRenderers = childRenderers, density = 1f, broadcastChannel = channel)
        mainClock.advanceTimeBy(500)
        assertFalse(shows(red))

        send(channel, AnimationScreenTilesBroadcastData.Play("vis", true, false, 1f))
        mainClock.advanceTimeBy(1000)

        assertTrue(shows(red))
        assertEquals(listOf(EventTriggers.onAnimationStart(), EventTriggers.onAnimationEnd()), received.triggers())
    }

    @Test
    fun aReversePlayHidesTheContent() = runComposeUiTest {
        mainClock.autoAdvance = false
        val channel = ScreenTilesBroadcastChannel()
        renderTile(AnimatedVisibilityTileRenderer, visibility(true), childRenderers = childRenderers, density = 1f, broadcastChannel = channel)
        mainClock.advanceTimeBy(100)

        send(channel, AnimationScreenTilesBroadcastData.Play("vis", true, true, 1f))
        mainClock.advanceTimeBy(1000)

        assertFalse(shows(red))
    }

    @Test
    fun aNonPlayCommandDoesNotChangeVisibility() = runComposeUiTest {
        mainClock.autoAdvance = false
        val channel = ScreenTilesBroadcastChannel()
        renderTile(AnimatedVisibilityTileRenderer, visibility(true), childRenderers = childRenderers, density = 1f, broadcastChannel = channel)
        mainClock.advanceTimeBy(100)

        send(channel, AnimationScreenTilesBroadcastData.Pause("vis"))
        send(channel, AnimationScreenTilesBroadcastData.Stop("vis", true))
        mainClock.advanceTimeBy(1000)

        assertTrue(shows(red))
    }

    @Test
    fun theContentFollowsTheCurrentKey() = runComposeUiTest {
        mainClock.autoAdvance = false
        renderTile(AnimatedContentTileRenderer, content("b", listOf(entry("a", "#FF0000"), entry("b", "#00FF00"))), childRenderers = childRenderers, density = 1f, koinModule = koin)
        mainClock.advanceTimeBy(300)

        assertTrue(shows(green))
        assertFalse(shows(red))
    }

    @Test
    fun anUnknownKeyRendersNothing() = runComposeUiTest {
        mainClock.autoAdvance = false
        renderTile(AnimatedContentTileRenderer, content("zzz", listOf(entry("a", "#FF0000"))), childRenderers = childRenderers, density = 1f, koinModule = koin)
        mainClock.advanceTimeBy(300)

        assertFalse(shows(red))
    }

    @Test
    fun theFirstEntryWinsWhenAKeyIsDuplicated() = runComposeUiTest {
        mainClock.autoAdvance = false
        renderTile(AnimatedContentTileRenderer, content("a", listOf(entry("a", "#00FF00"), entry("a", "#FF0000"))), childRenderers = childRenderers, density = 1f, koinModule = koin)
        mainClock.advanceTimeBy(300)

        assertTrue(shows(green))
        assertFalse(shows(red))
    }

    @Test
    fun withAnimateSizeAShowGrowsTheLayoutProgressively() = runComposeUiTest {
        mainClock.autoAdvance = false
        val channel = ScreenTilesBroadcastChannel()
        renderTile(AnimatedVisibilityTileRenderer, visibility(false, animateSize = slowSize), childRenderers = childRenderers, density = 1f, broadcastChannel = channel)
        mainClock.advanceTimeBy(100)
        val hidden = rootHeight()

        send(channel, AnimationScreenTilesBroadcastData.Play("vis", fromStart = true, reverse = false, speed = 1f))
        mainClock.advanceTimeBy(300)
        val midway = rootHeight()
        mainClock.advanceTimeBy(1500)
        val shown = rootHeight()

        assertTrue(midway > hidden, "midway=$midway hidden=$hidden")
        assertTrue(midway < shown, "midway=$midway shown=$shown")
        assertEquals(hidden + 40, shown)
    }

    @Test
    fun withoutAnimateSizeAShowTakesTheFinalLayoutAtOnce() = runComposeUiTest {
        mainClock.autoAdvance = false
        val channel = ScreenTilesBroadcastChannel()
        renderTile(AnimatedVisibilityTileRenderer, visibility(false), childRenderers = childRenderers, density = 1f, broadcastChannel = channel)
        mainClock.advanceTimeBy(100)
        val hidden = rootHeight()

        send(channel, AnimationScreenTilesBroadcastData.Play("vis", fromStart = true, reverse = false, speed = 1f))
        mainClock.advanceTimeBy(100)

        assertEquals(hidden + 40, rootHeight())
    }

    @Test
    fun withAnimateSizeAHideShrinksTheLayoutProgressively() = runComposeUiTest {
        mainClock.autoAdvance = false
        val channel = ScreenTilesBroadcastChannel()
        renderTile(AnimatedVisibilityTileRenderer, visibility(true, animateSize = slowSize), childRenderers = childRenderers, density = 1f, broadcastChannel = channel)
        mainClock.advanceTimeBy(100)
        val shown = rootHeight()

        send(channel, AnimationScreenTilesBroadcastData.Play("vis", fromStart = true, reverse = true, speed = 1f))
        mainClock.advanceTimeBy(300)
        val midway = rootHeight()
        mainClock.advanceTimeBy(1500)
        val hidden = rootHeight()

        assertTrue(midway < shown, "midway=$midway shown=$shown")
        assertTrue(midway > hidden, "midway=$midway hidden=$hidden")
        assertEquals(shown - 40, hidden)
    }

    @Test
    fun interruptingAShowReversesTheSizeWithoutJumping() = runComposeUiTest {
        mainClock.autoAdvance = false
        val channel = ScreenTilesBroadcastChannel()
        renderTile(AnimatedVisibilityTileRenderer, visibility(false, animateSize = slowSize), childRenderers = childRenderers, density = 1f, broadcastChannel = channel)
        mainClock.advanceTimeBy(100)
        val hidden = rootHeight()

        send(channel, AnimationScreenTilesBroadcastData.Play("vis", fromStart = true, reverse = false, speed = 1f))
        mainClock.advanceTimeBy(400)
        val beforeInterrupt = rootHeight()
        send(channel, AnimationScreenTilesBroadcastData.Play("vis", fromStart = true, reverse = true, speed = 1f))
        mainClock.advanceTimeBy(16)
        val afterInterrupt = rootHeight()

        assertTrue(beforeInterrupt > hidden)
        assertTrue(kotlin.math.abs(afterInterrupt - beforeInterrupt) <= 8, "before=$beforeInterrupt after=$afterInterrupt")
    }

    private fun keyDriven(key: androidx.compose.runtime.MutableState<String>) = object : TileRenderer<AnimatedContentTileSchema> {
        @androidx.compose.runtime.Composable
        override fun dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope.Render(tileSchema: AnimatedContentTileSchema) {
            with(AnimatedContentTileRenderer) { this@Render.Render(tileSchema.copy(currentKey = key.value)) }
        }
    }

    private fun swapHeights(animateSize: AnimationSpecSchema?): Triple<Int, Int, Int> {
        var small = 0
        var midway = 0
        var tall = 0
        runComposeUiTest {
            mainClock.autoAdvance = false
            val key = androidx.compose.runtime.mutableStateOf("a")
            val entries = listOf(entry("a", "#FF0000"), tallEntry("b"))
            renderTile(keyDriven(key), content("a", entries, animateSize = animateSize), childRenderers = childRenderers, density = 1f, koinModule = koin)
            mainClock.advanceTimeBy(100)
            small = rootHeight()

            key.value = "b"
            mainClock.advanceTimeBy(300)
            midway = rootHeight()
            mainClock.advanceTimeBy(1500)
            tall = rootHeight()
        }
        return Triple(small, midway, tall)
    }

    @Test
    fun withAnimateSizeAContentSwapAnimatesBetweenTheEntrySizes() {
        val (small, midway, tall) = swapHeights(slowSize)

        assertEquals(small + 80, tall)
        assertTrue(midway > small, "midway=$midway small=$small")
        assertTrue(midway < tall, "midway=$midway tall=$tall")
    }

    @Test
    fun withoutAnimateSizeAContentSwapChangesTheSizeAtOnce() {
        val (small, midway, tall) = swapHeights(null)

        assertEquals(small + 80, tall)
        assertEquals(tall, midway)
    }
}
