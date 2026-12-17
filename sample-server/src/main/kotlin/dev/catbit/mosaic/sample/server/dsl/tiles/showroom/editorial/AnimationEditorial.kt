package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.ContentTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.EasingType
import dev.catbit.mosaic.core.data.schemas.animation.EnterTransitionSchema
import dev.catbit.mosaic.core.data.schemas.animation.ExitTransitionSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomProperty
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.animation.alternateDirection
import dev.catbit.mosaic.server.builder.animation.animatedValues
import dev.catbit.mosaic.server.builder.animation.animationKeyframe
import dev.catbit.mosaic.server.builder.animation.fadeThrough
import dev.catbit.mosaic.server.builder.animation.finiteIterations
import dev.catbit.mosaic.server.builder.animation.infiniteIterations
import dev.catbit.mosaic.server.builder.animation.reverseDirection
import dev.catbit.mosaic.server.builder.animation.spin
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.animation.PauseAnimation
import dev.catbit.mosaic.server.builder.event.builders.animation.PlayAnimation
import dev.catbit.mosaic.server.builder.event.builders.animation.ResumeAnimation
import dev.catbit.mosaic.server.builder.event.builders.animation.SeekAnimation
import dev.catbit.mosaic.server.builder.event.builders.animation.StopAnimation
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.animation.AnimatedContent
import dev.catbit.mosaic.server.builder.tile.builders.animation.AnimatedTransform
import dev.catbit.mosaic.server.builder.tile.builders.animation.AnimatedVisibility
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium

internal fun animationTilesEditorial() = mapOf(
    "AnimatedTransform" to animatedTransformEditorial(),
    "AnimatedVisibility" to animatedVisibilityEditorial(),
    "AnimatedContent" to animatedContentEditorial(),
)

internal fun animationEventsEditorial() = mapOf(
    "PlayAnimation" to playAnimationEditorial(),
    "PauseAnimation" to pauseAnimationEditorial(),
    "ResumeAnimation" to resumeAnimationEditorial(),
    "StopAnimation" to stopAnimationEditorial(),
    "SeekAnimation" to seekAnimationEditorial(),
)

private val slowTween = AnimationSpecSchema.Tween(durationMillis = 2000, delayMillis = 0, easing = EasingType.LINEAR)

private val squareStyle: StyleSchemaBuilderScope.() -> Unit = {
    size(width = fixedHorizontally(72), height = fixedVertically(72))
    clip(roundedCornerShape(16))
    background(color(themeColorPrimaryContainer()))
}

private fun TileSchemaBuilderScope.square(label: String, id: String? = null) {
    if (id == null) {
        Box(alignment = alignToCenter(), style = squareStyle) { SimpleText(text = label, typography = typographyTitleMedium()) }
    } else {
        Box(id = id, alignment = alignToCenter(), style = squareStyle) { SimpleText(text = label, typography = typographyTitleMedium()) }
    }
}

private fun TileSchemaBuilderScope.panel(label: String, height: Int) {
    Box(
        alignment = alignToCenter(),
        style = {
            size(width = fillHorizontally(), height = fixedVertically(height))
            clip(roundedCornerShape(16))
            background(color(themeColorPrimaryContainer()))
        }
    ) { SimpleText(text = label, typography = typographyTitleMedium()) }
}

private fun TileSchemaBuilderScope.caption(id: String, text: String) {
    SimpleText(id = id, text = text, typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
}

private fun EventSchemaBuilderScope.logTriggers(lineId: String, vararg parts: Pair<dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger, String>) {
    parts.forEach { (trigger, text) -> setText(trigger, lineId, text) }
}

private fun EventSchemaBuilderScope.play(tileId: String, resultId: String, fromStart: Boolean = true, reverse: Boolean = false, speed: Float = 1f, label: String) {
    PlayAnimation(
        trigger = EventTriggers.onClick(),
        tileId = tileId,
        fromStart = fromStart,
        reverse = reverse,
        speed = speed,
        events = { setText(EventTriggers.onSuccess(), resultId, label) }
    )
}

private fun transformDemo(prefix: String, autoPlay: Boolean = false): TileSchemaBuilderScope.() -> Unit = {
    editResult(prefix, "Press Play")
    caption("${prefix}_log", "Triggers: none yet")
    AnimatedTransform(
        id = "${prefix}_tile",
        from = animatedValues(translationX = 0f, rotationZ = 0f),
        to = animatedValues(translationX = 120f, rotationZ = 180f),
        spec = slowTween,
        autoPlay = autoPlay,
        events = {
            logTriggers(
                "${prefix}_log",
                EventTriggers.onAnimationStart() to "Triggers: start",
                EventTriggers.onAnimationEnd() to "Triggers: start, end",
                EventTriggers.onAnimationCancel() to "Triggers: start, cancel",
            )
        }
    ) { square("A") }
    editButtons {
        editButton("Play") { play("${prefix}_tile", "${prefix}_result", label = "PlayAnimation sent") }
        editButton("Pause", tonal = false) {
            PauseAnimation(trigger = EventTriggers.onClick(), tileId = "${prefix}_tile", events = { setText(EventTriggers.onSuccess(), "${prefix}_result", "PauseAnimation sent") })
        }
        editButton("Resume", tonal = false) {
            ResumeAnimation(trigger = EventTriggers.onClick(), tileId = "${prefix}_tile", events = { setText(EventTriggers.onSuccess(), "${prefix}_result", "ResumeAnimation sent") })
        }
        editButton("Stop", tonal = false) {
            StopAnimation(trigger = EventTriggers.onClick(), tileId = "${prefix}_tile", events = { setText(EventTriggers.onSuccess(), "${prefix}_result", "StopAnimation sent (reset)") })
        }
    }
}

private fun animatedTransformEditorial() = ShowroomEditorial(
    summary = "Animates the alpha, rotation, scale and position of its children over time, and can be played, paused, resumed, stopped and sought by events.",
    overview = "AnimatedTransform moves its children between a `from` and a `to` set of values (alpha, rotation on three axes, scale and translation), optionally through `keyframes`, over a `spec` that is a tween or a spring. " +
        "It does not start by itself unless `autoPlay` is true: a `PlayAnimation` event addressed to its `id` starts it, and `PauseAnimation`, `ResumeAnimation`, `StopAnimation` and `SeekAnimation` control it afterwards. " +
        "With `iterations = infiniteIterations()` it covers spin, pulse and shake loops, and `direction` makes the loop go back and forth.\n\n" +
        "The values are applied while the tile is drawn, so the children keep their size and position in the layout and are not recomposed on every frame. " +
        "Translation is in dp, rotation in degrees, scale and alpha are plain factors. The tile fires `OnAnimationStart`, `OnAnimationRepeat`, `OnAnimationEnd` and `OnAnimationCancel`, which the demos below print.",
    use = listOf(
        "A spinner, a pulse on a badge or a shake on a wrong password.",
        "A card that slides and fades in when a button is pressed.",
        "A progress-like effect driven by `SeekAnimation`.",
    ),
    avoid = listOf(
        "Showing and hiding content: AnimatedVisibility removes the children from composition.",
        "Swapping one piece of content for another: AnimatedContent does it.",
        "A fixed rotation or scale: the style's `rotate` and `scale` do not animate and cost nothing.",
    ),
    related = listOf(tileRelation("AnimatedVisibility"), tileRelation("AnimatedContent"), eventRelation("PlayAnimation")),
    mainDemo = transformDemo("at_m"),
    replacesVariations = true,
    useCases = listOf(
        ShowroomUseCase(
            title = "A spinner",
            scenario = "A loading mark that turns forever from the moment it appears.",
            code = """
                AnimatedTransform(preset = spin(), autoPlay = true) { Icon(icon("progress_activity")) }
            """.trimIndent(),
            demo = {
                AnimatedTransform(preset = spin(durationMillis = 1200), autoPlay = true) { square("↻") }
            }
        ),
        ShowroomUseCase(
            title = "A pulse that the user can stop",
            scenario = "A badge that grows and shrinks until a button stops it.",
            code = """
                AnimatedTransform(
                    id = "badge", autoPlay = true,
                    from = animatedValues(scaleX = 1f, scaleY = 1f), to = animatedValues(scaleX = 1.3f, scaleY = 1.3f),
                    iterations = infiniteIterations(), direction = alternateDirection()
                ) { /* badge */ }
                Button(text = "Stop", events = { StopAnimation(trigger = EventTriggers.onClick(), tileId = "badge") })
            """.trimIndent(),
            demo = {
                AnimatedTransform(
                    id = "at_uc_badge",
                    autoPlay = true,
                    from = animatedValues(scaleX = 1f, scaleY = 1f),
                    to = animatedValues(scaleX = 1.3f, scaleY = 1.3f),
                    iterations = infiniteIterations(),
                    direction = alternateDirection()
                ) { square("●") }
                editButtons {
                    editButton("Stop") { StopAnimation(trigger = EventTriggers.onClick(), tileId = "at_uc_badge") }
                    editButton("Play again", tonal = false) { PlayAnimation(trigger = EventTriggers.onClick(), tileId = "at_uc_badge") }
                }
            }
        ),
        ShowroomUseCase(
            title = "A scrubber",
            scenario = "A tile that follows a position chosen with buttons, without ever playing.",
            code = """
                SeekAnimation(trigger = EventTriggers.onClick(), tileId = "slider_tile", fraction = 0.5f)
            """.trimIndent(),
            demo = {
                AnimatedTransform(
                    id = "at_uc_seek",
                    from = animatedValues(translationX = 0f),
                    to = animatedValues(translationX = 160f)
                ) { square("S") }
                editButtons {
                    listOf(0f, 0.25f, 0.5f, 1f).forEach { fraction ->
                        editButton("$fraction", tonal = false) { SeekAnimation(trigger = EventTriggers.onClick(), tileId = "at_uc_seek", fraction = fraction) }
                    }
                }
            }
        ),
    ),
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "from and to",
            signature = "AnimatedValuesSchema · animatedValues(...) · default: empty",
            description = "The values at the start and at the end of one iteration. Each of the eight values is optional: a value left out on one side takes its neutral value there (alpha 1, rotation 0, scale 1, translation 0), and a value left out on both sides is never touched.",
            points = listOf(
                "Alpha is clamped to 0..1 when drawn.",
                "Translation is in dp, rotation in degrees.",
                "`from` is also what the tile shows before it is played and after a `StopAnimation` with the default reset.",
            ),
            reference = listOf(
                ShowroomProperty("alpha", "Float?", "null", "Opacity factor, 1 is opaque."),
                ShowroomProperty("rotationX", "Float?", "null", "Rotation around the horizontal axis, in degrees (a flip)."),
                ShowroomProperty("rotationY", "Float?", "null", "Rotation around the vertical axis, in degrees."),
                ShowroomProperty("rotationZ", "Float?", "null", "Rotation in the plane of the screen, in degrees."),
                ShowroomProperty("scaleX", "Float?", "null", "Horizontal scale factor."),
                ShowroomProperty("scaleY", "Float?", "null", "Vertical scale factor."),
                ShowroomProperty("translationX", "Float?", "null", "Horizontal shift in dp."),
                ShowroomProperty("translationY", "Float?", "null", "Vertical shift in dp."),
            ),
            referenceHeaders = Triple("Value", "Type · default", "What it does"),
            demo = {
                editResult("at_ft", "A value on one side only")
                AnimatedTransform(
                    id = "at_ft_tile",
                    to = animatedValues(alpha = 0.2f, scaleX = 1.5f, scaleY = 1.5f, rotationZ = 90f, translationY = 24f),
                    spec = slowTween
                ) { square("A") }
                editButtons {
                    editButton("Play") { play("at_ft_tile", "at_ft_result", label = "Only `to` is set: the missing `from` values are neutral") }
                    editButton("Stop", tonal = false) { StopAnimation(trigger = EventTriggers.onClick(), tileId = "at_ft_tile") }
                }
            },
            code = """
                AnimatedTransform(
                    from = animatedValues(alpha = 1f),
                    to = animatedValues(alpha = 0.2f, scaleX = 1.5f, scaleY = 1.5f, rotationZ = 90f, translationY = 24f)
                ) { /* children */ }
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "keyframes",
            signature = "List<AnimationKeyframeSchema>? · animationKeyframe(fraction, values) · default: null",
            description = "Intermediate sets inside one iteration. Each keyframe sits at a `fraction` strictly between 0 and 1, and the values are interpolated linearly between consecutive sets in fraction order: `from`, the keyframes sorted by fraction, `to`. A keyframe at 0 or 1 or outside that range is ignored. A keyframe that does not set a value does not constrain that value.",
            points = listOf("The declaration order does not matter, the fractions are sorted.", "The easing of a tween is applied to the progress before the keyframes are read."),
            demo = {
                editResult("at_kf", "Press Play")
                AnimatedTransform(
                    id = "at_kf_tile",
                    from = animatedValues(translationX = 0f),
                    to = animatedValues(translationX = 0f),
                    keyframes = listOf(animationKeyframe(0.25f, animatedValues(translationX = 60f)), animationKeyframe(0.75f, animatedValues(translationX = -60f))),
                    spec = slowTween
                ) { square("K") }
                editButtons { editButton("Play") { play("at_kf_tile", "at_kf_result", label = "0 → +60 → -60 → 0") } }
            },
            code = """
                AnimatedTransform(
                    from = animatedValues(translationX = 0f),
                    to = animatedValues(translationX = 0f),
                    keyframes = listOf(
                        animationKeyframe(0.25f, animatedValues(translationX = 60f)),
                        animationKeyframe(0.75f, animatedValues(translationX = -60f))
                    )
                ) { /* children */ }
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "spec",
            signature = "AnimationSpecSchema · Tween(durationMillis, delayMillis, easing) or Spring(dampingRatio, stiffness) · default Tween()",
            description = "The timing of one iteration. A tween runs for its duration and applies its easing to the progress, a spring settles on its own and ignores the duration. `speed` of `PlayAnimation` changes the timing of a tween and has no effect on a spring.",
            points = listOf("Pausing a tween keeps the time it had left; resuming spends exactly that."),
            demo = {
                editResult("at_sp", "Tween on the left, spring on the right")
                AnimatedTransform(id = "at_sp_tween", from = animatedValues(translationX = 0f), to = animatedValues(translationX = 140f), spec = AnimationSpecSchema.Tween(1000, 0, EasingType.EASE_IN_OUT)) { square("T") }
                AnimatedTransform(id = "at_sp_spring", from = animatedValues(translationX = 0f), to = animatedValues(translationX = 140f), spec = AnimationSpecSchema.Spring(dampingRatio = 0.4f, stiffness = 200f)) { square("S") }
                editButtons {
                    editButton("Play both") {
                        play("at_sp_tween", "at_sp_result", label = "Tween: 1 s, ease in-out")
                        play("at_sp_spring", "at_sp_result", label = "Spring: settles with a bounce")
                    }
                }
            },
            code = """
                spec = AnimationSpecSchema.Tween(durationMillis = 1000, easing = EasingType.EASE_IN_OUT)
                spec = AnimationSpecSchema.Spring(dampingRatio = 0.4f, stiffness = 200f)
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "iterations",
            signature = "AnimationIterations · finiteIterations(n) or infiniteIterations() · default finiteIterations(1)",
            description = "How many iterations a run has. A finite count runs that many times, fires `OnAnimationRepeat` at the start of every iteration after the first (with the iteration number as data) and `OnAnimationEnd` after the last. A count of zero or less runs once. An infinite run never ends on its own: only `StopAnimation` or leaving the screen stops it, and `OnAnimationEnd` never fires.",
            demo = {
                editResult("at_it", "Press Play")
                caption("at_it_log", "Repeat: none yet")
                AnimatedTransform(
                    id = "at_it_tile",
                    from = animatedValues(rotationZ = 0f),
                    to = animatedValues(rotationZ = 90f),
                    spec = AnimationSpecSchema.Tween(600, 0, EasingType.LINEAR),
                    iterations = finiteIterations(3),
                    events = {
                        setTextFromIncoming(EventTriggers.onAnimationRepeat(), "at_it_log", "Repeat: iteration <||> started")
                        setText(EventTriggers.onAnimationEnd(), "at_it_result", "OnAnimationEnd after the 3rd iteration")
                    }
                ) { square("3×") }
                editButtons { editButton("Play") { play("at_it_tile", "at_it_result", label = "Running 3 iterations") } }
            },
            code = """
                iterations = finiteIterations(3)
                iterations = infiniteIterations()
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "direction",
            signature = "AnimationDirection · normalDirection(), reverseDirection(), alternateDirection() · default normal",
            description = "Which way each iteration runs. Normal goes from `from` to `to`, reverse goes from `to` to `from`, and alternate runs the first iteration normally, the second backwards, and so on. `reverse = true` on `PlayAnimation` flips the direction for that run.",
            demo = {
                editResult("at_di", "Press Play")
                AnimatedTransform(id = "at_di_rev", from = animatedValues(translationX = 0f), to = animatedValues(translationX = 140f), spec = slowTween, direction = reverseDirection()) { square("R") }
                AnimatedTransform(id = "at_di_alt", from = animatedValues(translationX = 0f), to = animatedValues(translationX = 140f), spec = AnimationSpecSchema.Tween(800, 0, EasingType.LINEAR), iterations = finiteIterations(2), direction = alternateDirection()) { square("A") }
                editButtons {
                    editButton("Play both") {
                        play("at_di_rev", "at_di_result", label = "Reverse starts at `to`, alternate goes and comes back")
                        play("at_di_alt", "at_di_result", label = "Reverse starts at `to`, alternate goes and comes back")
                    }
                }
            },
            code = """
                direction = reverseDirection()
                direction = alternateDirection()
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "delayMillis and autoPlay",
            signature = "Int · default 0   ·   Boolean · default false",
            description = "`delayMillis` waits before the first iteration of every run, holding the starting values meanwhile. `autoPlay = true` starts a run when the tile first appears, without any event; with the default `false` the tile waits at `from` for a `PlayAnimation`.",
            demo = {
                editResult("at_dl", "The right tile started by itself, after 1 second")
                AnimatedTransform(id = "at_dl_manual", from = animatedValues(translationX = 0f), to = animatedValues(translationX = 140f), spec = slowTween) { square("M") }
                AnimatedTransform(id = "at_dl_auto", from = animatedValues(translationX = 0f), to = animatedValues(translationX = 140f), spec = slowTween, delayMillis = 1000, autoPlay = true) { square("A") }
                editButtons { editButton("Play the manual one") { play("at_dl_manual", "at_dl_result", label = "Played on request") } }
            },
            code = """
                AnimatedTransform(autoPlay = true, delayMillis = 1000, ...) { /* children */ }
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "transformOriginX and transformOriginY",
            signature = "Float · default 0.5",
            description = "The pivot of rotation and scale as a fraction of the width and height of the tile: 0.5 and 0.5 is the center, 0 and 0 the top-left corner. It does not affect translation or alpha.",
            demo = {
                editResult("at_or", "Both turn 45°: the left one around its center, the right one around its top-left corner")
                AnimatedTransform(id = "at_or_c", from = animatedValues(rotationZ = 0f), to = animatedValues(rotationZ = 45f), spec = slowTween) { square("C") }
                AnimatedTransform(id = "at_or_k", from = animatedValues(rotationZ = 0f), to = animatedValues(rotationZ = 45f), spec = slowTween, transformOriginX = 0f, transformOriginY = 0f) { square("K") }
                editButtons {
                    editButton("Play both") {
                        play("at_or_c", "at_or_result", label = "Both turn 45°: the left one around its center, the right one around its top-left corner")
                        play("at_or_k", "at_or_result", label = "Both turn 45°: the left one around its center, the right one around its top-left corner")
                    }
                }
            },
            code = """
                AnimatedTransform(transformOriginX = 0f, transformOriginY = 0f, ...) { /* children */ }
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "Triggers",
            signature = "OnAnimationStart · OnAnimationRepeat · OnAnimationEnd · OnAnimationCancel",
            description = "Start fires when a run begins (a play event or `autoPlay`), not on resume. Repeat fires at the start of every iteration after the first, with the iteration number as data. End fires when a finite run completes. Cancel fires when a running or paused animation is stopped or the tile leaves the screen while running. A pause fires nothing.",
            demo = transformDemo("at_tr"),
            code = """
                AnimatedTransform(
                    events = {
                        UpdateTiles(trigger = EventTriggers.onAnimationEnd(), ...)
                    }
                ) { /* children */ }
            """.trimIndent()
        ),
    ),
)

private fun visibilityDemo(prefix: String, enter: List<EnterTransitionSchema>, exit: List<ExitTransitionSchema>, visible: Boolean = false): TileSchemaBuilderScope.() -> Unit = {
    editResult(prefix, "Press Show or Hide")
    caption("${prefix}_log", "Triggers: none yet")
    caption("${prefix}_cancelled", "Cancelled: no")
    AnimatedVisibility(
        id = "${prefix}_tile",
        visible = visible,
        enter = enter,
        exit = exit,
        events = {
            logTriggers(
                "${prefix}_log",
                EventTriggers.onAnimationStart() to "Triggers: start",
                EventTriggers.onAnimationEnd() to "Triggers: start, end",
                EventTriggers.onAnimationCancel() to "Triggers: start, cancel",
            )
            setText(EventTriggers.onAnimationCancel(), "${prefix}_cancelled", "Cancelled: yes")
        }
    ) { square("V") }
    editButtons {
        editButton("Show") { play("${prefix}_tile", "${prefix}_result", label = "PlayAnimation sent: show") }
        editButton("Hide", tonal = false) { play("${prefix}_tile", "${prefix}_result", reverse = true, label = "PlayAnimation sent with reverse: hide") }
    }
}

private val sizeSpec = AnimationSpecSchema.Tween(durationMillis = 700, delayMillis = 0, easing = EasingType.FAST_OUT_SLOW_IN)

private fun sizeVisibilityDemo(prefix: String, animateSize: AnimationSpecSchema?, visible: Boolean = false, withFade: Boolean = true): TileSchemaBuilderScope.() -> Unit = {
    editResult(prefix, "Press Show or Hide, and watch the line below the panel")
    AnimatedVisibility(
        id = "${prefix}_tile",
        visible = visible,
        enter = if (withFade) listOf(EnterTransitionSchema.FadeIn(sizeSpec)) else emptyList(),
        exit = if (withFade) listOf(ExitTransitionSchema.FadeOut(sizeSpec)) else emptyList(),
        animateSize = animateSize,
    ) { panel("Panel", 96) }
    caption("${prefix}_below", "I am the tile below the panel")
    editButtons {
        editButton("Show") { play("${prefix}_tile", "${prefix}_result", label = "PlayAnimation sent: show") }
        editButton("Hide", tonal = false) { play("${prefix}_tile", "${prefix}_result", reverse = true, label = "PlayAnimation sent with reverse: hide") }
    }
}

private val fade = AnimationSpecSchema.Tween(durationMillis = 700, delayMillis = 0, easing = EasingType.LINEAR)

private fun animatedVisibilityEditorial() = ShowroomEditorial(
    summary = "Shows or hides its children with enter and exit transitions; the children leave composition after the exit.",
    overview = "AnimatedVisibility composes its children while `visible` is true and removes them when it is false, running the `enter` transitions when they appear and the `exit` transitions when they go. " +
        "The transitions of each list are combined: `listOf(FadeIn(), ScaleIn())` fades and grows at once. An empty list means no animation in that direction. Fade, slide and scale only change how the children are drawn; to make the layout itself grow and shrink, set `animateSize`.\n\n" +
        "A tile that is first shown with `visible = true` shows its children at once, without running `enter`. " +
        "The tile keeps a local copy of the flag: a screen update that changes `visible` replaces it, and `PlayAnimation` addressed to the tile sets it to true, or to false when the event has `reverse = true`. The other animation events do nothing here.",
    use = listOf(
        "A details panel that opens under a row.",
        "A banner or an error message that fades in.",
        "Anything whose children should not exist while hidden.",
    ),
    avoid = listOf(
        "Keeping the children alive while hidden: they are not composed, so their state is lost. Use the tile's `visibility` instead.",
        "Looping or timed motion of a visible tile: AnimatedTransform does that.",
    ),
    related = listOf(tileRelation("AnimatedTransform"), tileRelation("AnimatedContent"), eventRelation("PlayAnimation")),
    mainDemo = visibilityDemo("av_m", listOf(EnterTransitionSchema.FadeIn(fade), EnterTransitionSchema.ScaleIn(fade)), listOf(ExitTransitionSchema.FadeOut(fade), ExitTransitionSchema.ScaleOut(fade))),
    replacesVariations = true,
    useCases = listOf(
        ShowroomUseCase(
            title = "A details panel",
            scenario = "A button that opens and closes a panel with a fade and a slide.",
            code = """
                AnimatedVisibility(
                    id = "panel", visible = false,
                    enter = listOf(EnterTransitionSchema.FadeIn(), EnterTransitionSchema.SlideInVertically()),
                    exit = listOf(ExitTransitionSchema.FadeOut(), ExitTransitionSchema.SlideOutVertically())
                ) { /* panel */ }
                PlayAnimation(trigger = EventTriggers.onClick(), tileId = "panel")
                PlayAnimation(trigger = EventTriggers.onClick(), tileId = "panel", reverse = true)
            """.trimIndent(),
            demo = visibilityDemo("av_uc1", listOf(EnterTransitionSchema.FadeIn(fade), EnterTransitionSchema.SlideInVertically(fade)), listOf(ExitTransitionSchema.FadeOut(fade), ExitTransitionSchema.SlideOutVertically(fade)))
        ),
        ShowroomUseCase(
            title = "A card that pushes the tiles below",
            scenario = "A panel that opens under a row: the rows below slide down while it appears, instead of jumping.",
            code = """
                AnimatedVisibility(
                    id = "panel", visible = false,
                    enter = listOf(EnterTransitionSchema.FadeIn()),
                    exit = listOf(ExitTransitionSchema.FadeOut()),
                    animateSize = AnimationSpecSchema.Tween(durationMillis = 700, delayMillis = 0, easing = EasingType.FAST_OUT_SLOW_IN)
                ) { /* panel */ }
            """.trimIndent(),
            demo = sizeVisibilityDemo("av_uc4", sizeSpec)
        ),
        ShowroomUseCase(
            title = "Only the size animates",
            scenario = "No fade, slide or scale: `enter` and `exit` are empty and `animateSize` alone makes the panel grow and shrink, pushing the line below.",
            code = """
                AnimatedVisibility(
                    visible = false,
                    animateSize = AnimationSpecSchema.Tween(durationMillis = 700, delayMillis = 0, easing = EasingType.FAST_OUT_SLOW_IN)
                ) { /* panel */ }
            """.trimIndent(),
            demo = sizeVisibilityDemo("av_uc5", sizeSpec, withFade = false)
        ),
        ShowroomUseCase(
            title = "A hint that is there from the start",
            scenario = "A tile first shown visible: it appears at once, and only later changes animate.",
            code = """
                AnimatedVisibility(visible = true, enter = listOf(EnterTransitionSchema.FadeIn()), exit = listOf(ExitTransitionSchema.FadeOut())) { /* hint */ }
            """.trimIndent(),
            demo = visibilityDemo("av_uc2", listOf(EnterTransitionSchema.FadeIn(fade)), listOf(ExitTransitionSchema.FadeOut(fade)), visible = true)
        ),
        ShowroomUseCase(
            title = "No animation in one direction",
            scenario = "It fades in and disappears at once.",
            code = """
                AnimatedVisibility(enter = listOf(EnterTransitionSchema.FadeIn()), exit = emptyList()) { /* content */ }
            """.trimIndent(),
            demo = visibilityDemo("av_uc3", listOf(EnterTransitionSchema.FadeIn(fade)), emptyList())
        ),
    ),
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "visible",
            signature = "Boolean · default true",
            description = "Whether the children are shown. It is the starting value of the local flag: a server update of `visible` replaces the flag, `PlayAnimation` changes it, and a tile composed with `true` shows its children without running `enter`.",
            demo = {
                editResult("av_vi", "Starts hidden: the left tile is not composed, the right one is")
                AnimatedVisibility(id = "av_vi_off", visible = false, enter = listOf(EnterTransitionSchema.FadeIn(fade)), exit = listOf(ExitTransitionSchema.FadeOut(fade))) { square("off") }
                AnimatedVisibility(id = "av_vi_on", visible = true, enter = listOf(EnterTransitionSchema.FadeIn(fade)), exit = listOf(ExitTransitionSchema.FadeOut(fade))) { square("on") }
                editButtons {
                    editButton("Show the left one") { play("av_vi_off", "av_vi_result", label = "The left one faded in") }
                    editButton("Hide the right one", tonal = false) { play("av_vi_on", "av_vi_result", reverse = true, label = "The right one faded out") }
                    editButton("Update visible from the server", tonal = false) {
                        setTileField(EventTriggers.onClick(), "av_vi_off", "visible", true)
                    }
                }
            },
            code = """
                AnimatedVisibility(visible = false, ...) { /* children */ }

                UpdateTiles(trigger = EventTriggers.onClick(), updates = {
                    update(tileId = "panel", updateData = inlineTileUpdateData("visible" to true))
                })
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "enter",
            signature = "List<EnterTransitionSchema> · default empty",
            description = "The transitions combined when the children appear. Every variant has an `animationSpec` (tween or spring).",
            reference = listOf(
                ShowroomProperty("FadeIn", "animationSpec, initialAlpha = 0", "", "Fades from `initialAlpha` to opaque."),
                ShowroomProperty("SlideInHorizontally", "animationSpec, initialOffset = Full", "", "Slides in from the side by the given offset."),
                ShowroomProperty("SlideInVertically", "animationSpec, initialOffset = Full", "", "Slides in from above or below."),
                ShowroomProperty("ScaleIn", "animationSpec, initialScale = 0", "", "Grows from `initialScale` to full size around the center; only the drawing scales, the layout keeps its final size (see `animateSize`)."),
                ShowroomProperty("ExpandIn", "animationSpec", "", "Grows the measured size of the box from nothing, revealing the content; the tiles around it move with it."),
                ShowroomProperty("None", "", "", "No animation."),
            ),
            referenceHeaders = Triple("Variant", "Parameters · default", "What it does"),
            demo = visibilityDemo("av_en", listOf(EnterTransitionSchema.ScaleIn(fade, initialScale = 0.2f), EnterTransitionSchema.FadeIn(fade)), emptyList()),
            code = """
                enter = listOf(EnterTransitionSchema.ScaleIn(initialScale = 0.2f), EnterTransitionSchema.FadeIn())
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "exit",
            signature = "List<ExitTransitionSchema> · default empty",
            description = "The transitions combined when the children go. The children leave composition when every exit transition has finished.",
            reference = listOf(
                ShowroomProperty("FadeOut", "animationSpec, targetAlpha = 0", "", "Fades to `targetAlpha`."),
                ShowroomProperty("SlideOutHorizontally", "animationSpec, targetOffset = Full", "", "Slides out to the side."),
                ShowroomProperty("SlideOutVertically", "animationSpec, targetOffset = Full", "", "Slides out up or down."),
                ShowroomProperty("ScaleOut", "animationSpec, targetScale = 0", "", "Shrinks to `targetScale` around the center."),
                ShowroomProperty("ShrinkOut", "animationSpec", "", "Shrinks the box to nothing."),
                ShowroomProperty("KeepUntilTransitionsFinished", "", "", "Keeps the children until the other transitions end."),
                ShowroomProperty("None", "", "", "No animation."),
            ),
            referenceHeaders = Triple("Variant", "Parameters · default", "What it does"),
            demo = visibilityDemo("av_ex", emptyList(), listOf(ExitTransitionSchema.ShrinkOut(fade), ExitTransitionSchema.FadeOut(fade)), visible = true),
            code = """
                exit = listOf(ExitTransitionSchema.ShrinkOut(), ExitTransitionSchema.FadeOut())
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "animateSize",
            signature = "AnimationSpecSchema? · default null",
            description = "Makes the real measured size of the tile animate. Fade, slide and scale only change how the children are drawn: without `animateSize` the tiles below and the parent container take the final size on the first frame, and only then does the visual effect run. With it, the height grows from zero on show and shrinks to zero on hide along the spec, in parallel with `enter` and `exit`, so the tiles below are pushed progressively. It adds an expand to `enter` and a shrink to `exit`; when a list already holds an `ExpandIn` or `ShrinkOut`, none is added in that direction. The animation is vertical. A flip of the flag mid-transition reverses from the current size without a jump.",
            demo = {
                caption("av_as_off_title", "Without animateSize: the line below moves at once")
                sizeVisibilityDemo("av_as_off", null)()
                caption("av_as_on_title", "With animateSize: the line below follows the panel")
                sizeVisibilityDemo("av_as_on", sizeSpec)()
            },
            code = """
                AnimatedVisibility(
                    visible = false,
                    enter = listOf(EnterTransitionSchema.FadeIn()),
                    exit = listOf(ExitTransitionSchema.FadeOut()),
                    animateSize = AnimationSpecSchema.Tween(durationMillis = 700, delayMillis = 0, easing = EasingType.FAST_OUT_SLOW_IN)
                ) { /* panel */ }
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "Triggers",
            signature = "OnAnimationStart · OnAnimationEnd · OnAnimationCancel",
            description = "Start fires when an enter or exit transition begins, End when it finishes, Cancel when another change of the flag interrupts it or the tile leaves the screen mid-transition. An interruption by a new target fires Cancel and then Start for the new transition. Press Show and Hide quickly in the demo: the Cancelled line flips to yes.",
            demo = visibilityDemo("av_tr", listOf(EnterTransitionSchema.FadeIn(AnimationSpecSchema.Tween(1500, 0, EasingType.LINEAR))), listOf(ExitTransitionSchema.FadeOut(AnimationSpecSchema.Tween(1500, 0, EasingType.LINEAR)))),
            code = """
                AnimatedVisibility(events = { UpdateTiles(trigger = EventTriggers.onAnimationEnd(), ...) }, ...) { /* children */ }
            """.trimIndent()
        ),
    ),
)

private fun contentDemo(prefix: String, transition: ContentTransitionSchema, keys: List<String> = listOf("a", "b", "c"), animateSize: AnimationSpecSchema? = null, tallB: Boolean = false): TileSchemaBuilderScope.() -> Unit = {
    editResult(prefix, "Pick a key")
    caption("${prefix}_log", "Triggers: none yet")
    caption("${prefix}_cancelled", "Cancelled: no")
    AnimatedContent(
        id = "${prefix}_tile",
        currentKey = "a",
        transition = transition,
        animateSize = animateSize,
        events = {
            logTriggers(
                "${prefix}_log",
                EventTriggers.onAnimationStart() to "Triggers: start",
                EventTriggers.onAnimationEnd() to "Triggers: start, end",
                EventTriggers.onAnimationCancel() to "Triggers: start, cancel",
            )
            setText(EventTriggers.onAnimationCancel(), "${prefix}_cancelled", "Cancelled: yes")
        }
    ) {
        content("a") { square("A") }
        content("b") { if (tallB) panel("B", 120) else square("B") }
        content("c") { square("C") }
    }
    if (tallB) caption("${prefix}_below", "I am the tile below the content")
    editButtons {
        keys.forEach { key ->
            editButton("Key $key", tonal = false) {
                setTileField(EventTriggers.onClick(), "${prefix}_tile", "currentKey", key)
                setText(EventTriggers.onClick(), "${prefix}_result", "currentKey = $key")
            }
        }
    }
}

private val crossfade = ContentTransitionSchema(
    enter = kotlinx.collections.immutable.persistentListOf(EnterTransitionSchema.FadeIn(AnimationSpecSchema.Tween(600, 0, EasingType.LINEAR))),
    exit = kotlinx.collections.immutable.persistentListOf(ExitTransitionSchema.FadeOut(AnimationSpecSchema.Tween(600, 0, EasingType.LINEAR))),
)

private fun animatedContentEditorial() = ShowroomEditorial(
    summary = "Swaps one piece of content for another by key, with a transition between them.",
    overview = "AnimatedContent holds a list of `contents`, each a key with its own tiles, and shows the entry whose key equals `currentKey`. When `currentKey` changes to another key, the old entry leaves with the `exit` transitions and the new one enters with the `enter` transitions. A crossfade is a fade in plus a fade out, and `fadeThrough()` builds one.\n\n" +
        "The key is changed by the server, usually with `UpdateTiles` on `currentKey`. A key that matches no entry shows nothing and logs a warning on the client, and two entries with the same key use the first. Setting `currentKey` to the value it already has runs no transition. The animation control events do nothing on this tile.",
    use = listOf(
        "Loading, content and error states of one area.",
        "Tabs whose body should fade or slide.",
        "A value that changes in place, such as a counter label.",
    ),
    avoid = listOf(
        "Showing and hiding one thing: AnimatedVisibility is simpler.",
        "Moving or rotating a tile: AnimatedTransform does that.",
    ),
    related = listOf(tileRelation("AnimatedVisibility"), tileRelation("AnimatedTransform"), eventRelation("UpdateTiles")),
    mainDemo = contentDemo("ac_m", crossfade),
    replacesVariations = true,
    useCases = listOf(
        ShowroomUseCase(
            title = "Only the size animates",
            scenario = "No transition between the entries: `animateSize` alone grows or shrinks the tile to the size of the entry that arrives. Key B is taller.",
            code = """
                AnimatedContent(
                    currentKey = "a",
                    animateSize = AnimationSpecSchema.Tween(durationMillis = 700, delayMillis = 0, easing = EasingType.FAST_OUT_SLOW_IN)
                ) {
                    content("a") { /* short */ }
                    content("b") { /* tall */ }
                }
            """.trimIndent(),
            demo = contentDemo("ac_uc_size", ContentTransitionSchema(), animateSize = sizeSpec, tallB = true)
        ),
        ShowroomUseCase(
            title = "Loading, then content",
            scenario = "A region that shows a placeholder and crossfades to the result.",
            code = """
                AnimatedContent(id = "area", currentKey = "loading", transition = fadeThrough()) {
                    content("loading") { /* spinner */ }
                    content("done") { /* result */ }
                }
                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = {
                    update(tileId = "area", updateData = inlineTileUpdateData("currentKey" to "done"))
                })
            """.trimIndent(),
            demo = contentDemo("ac_uc1", fadeThrough(500))
        ),
        ShowroomUseCase(
            title = "Slides in a direction",
            scenario = "The new entry enters from the side while the old one leaves the other way.",
            code = """
                transition = ContentTransitionSchema(
                    enter = persistentListOf(EnterTransitionSchema.SlideInHorizontally()),
                    exit = persistentListOf(ExitTransitionSchema.SlideOutHorizontally())
                )
            """.trimIndent(),
            demo = contentDemo(
                "ac_uc2",
                ContentTransitionSchema(
                    enter = kotlinx.collections.immutable.persistentListOf(EnterTransitionSchema.SlideInHorizontally(fade)),
                    exit = kotlinx.collections.immutable.persistentListOf(ExitTransitionSchema.SlideOutHorizontally(fade))
                )
            )
        ),
        ShowroomUseCase(
            title = "A swap with no transition",
            scenario = "Empty lists replace the content at once.",
            code = """
                AnimatedContent(currentKey = "a") { /* entries */ }
            """.trimIndent(),
            demo = contentDemo("ac_uc3", ContentTransitionSchema())
        ),
    ),
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "currentKey and contents",
            signature = "String · required   ·   content(key) { tiles }",
            description = "`contents` is the list of entries, each a key and its tiles. The entry whose key equals `currentKey` is shown. A `currentKey` that matches no entry shows nothing and logs a warning, and when two entries share a key the first is used. Setting the key it already has does nothing.",
            demo = {
                editResult("ac_ck", "Key a is shown")
                AnimatedContent(id = "ac_ck_tile", currentKey = "a", transition = crossfade) {
                    content("a") { square("A") }
                    content("dup") { square("first") }
                    content("dup") { square("second") }
                }
                editButtons {
                    editButton("a") { setTileField(EventTriggers.onClick(), "ac_ck_tile", "currentKey", "a"); setText(EventTriggers.onClick(), "ac_ck_result", "Key a: its own entry") }
                    editButton("dup", tonal = false) { setTileField(EventTriggers.onClick(), "ac_ck_tile", "currentKey", "dup"); setText(EventTriggers.onClick(), "ac_ck_result", "Key dup: the first entry wins") }
                    editButton("nothing", tonal = false) { setTileField(EventTriggers.onClick(), "ac_ck_tile", "currentKey", "nothing"); setText(EventTriggers.onClick(), "ac_ck_result", "Key with no entry: nothing is shown") }
                    editButton("empty text", tonal = false) { setTileField(EventTriggers.onClick(), "ac_ck_tile", "currentKey", ""); setText(EventTriggers.onClick(), "ac_ck_result", "Empty key: nothing is shown") }
                }
            },
            code = """
                AnimatedContent(currentKey = "a") {
                    content("a") { /* tiles */ }
                    content("b") { /* tiles */ }
                }
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "transition",
            signature = "ContentTransitionSchema · enter and exit lists · default empty",
            description = "The transitions of the swap: `enter` runs on the new entry and `exit` on the old one, each list combined. `fadeThrough(durationMillis)` is a ready crossfade. With both lists empty the content is replaced at once.",
            reference = listOf(
                ShowroomProperty("enter", "List<EnterTransitionSchema> · empty", "", "Transitions of the entry that appears."),
                ShowroomProperty("exit", "List<ExitTransitionSchema> · empty", "", "Transitions of the entry that leaves."),
            ),
            demo = contentDemo("ac_tr", crossfade),
            code = """
                transition = fadeThrough(durationMillis = 600)
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "animateSize",
            signature = "AnimationSpecSchema? · default null",
            description = "Makes the real measured size of the tile animate between the size of the entry that leaves and the size of the one that enters, so the tiles below follow progressively. Without it the size changes at once, even if `transition` fades or slides. Key B is taller than A and C in this demo. The content is clipped to the animated size, and when both entries measure the same nothing visible happens.",
            demo = {
                caption("ac_as_off_title", "Without animateSize: the line below jumps")
                contentDemo("ac_as_off", crossfade, tallB = true)()
                caption("ac_as_on_title", "With animateSize: the line below follows")
                contentDemo("ac_as_on", crossfade, animateSize = sizeSpec, tallB = true)()
            },
            code = """
                AnimatedContent(
                    currentKey = "a",
                    transition = fadeThrough(),
                    animateSize = AnimationSpecSchema.Tween(durationMillis = 700, delayMillis = 0, easing = EasingType.FAST_OUT_SLOW_IN)
                ) {
                    content("a") { /* short */ }
                    content("b") { /* tall */ }
                }
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "Triggers",
            signature = "OnAnimationStart · OnAnimationEnd · OnAnimationCancel",
            description = "Start fires when a swap begins, End when it finishes, Cancel when another change of `currentKey` interrupts it. Change the key twice quickly: the Cancelled line flips to yes, and the Triggers line ends on the new transition.",
            demo = contentDemo("ac_tg", ContentTransitionSchema(
                enter = kotlinx.collections.immutable.persistentListOf(EnterTransitionSchema.FadeIn(AnimationSpecSchema.Tween(1500, 0, EasingType.LINEAR))),
                exit = kotlinx.collections.immutable.persistentListOf(ExitTransitionSchema.FadeOut(AnimationSpecSchema.Tween(1500, 0, EasingType.LINEAR)))
            )),
            code = """
                AnimatedContent(events = { UpdateTiles(trigger = EventTriggers.onAnimationEnd(), ...) }, ...) { /* entries */ }
            """.trimIndent()
        ),
    ),
)

private fun controlDemo(prefix: String, extra: TileSchemaBuilderScope.() -> Unit = {}): TileSchemaBuilderScope.() -> Unit = {
    editResult(prefix, "Press a button")
    AnimatedTransform(
        id = "${prefix}_tile",
        from = animatedValues(translationX = 0f),
        to = animatedValues(translationX = 160f),
        spec = AnimationSpecSchema.Tween(3000, 0, EasingType.LINEAR)
    ) { square("A") }
    extra()
}

private fun playAnimationEditorial() = ShowroomEditorial(
    summary = "Starts an AnimatedTransform, or shows or hides an AnimatedVisibility.",
    overview = "PlayAnimation sends a play command to the tile with the given `tileId`, over the broadcast channel of the screen. An AnimatedTransform starts its run, an AnimatedVisibility shows its children (or hides them when `reverse` is true), and any other tile ignores it. " +
        "The event is fire-and-forget: `onSuccess` fires right after the command is sent, with no data, whether or not a tile has that id.\n\n" +
        "`fromStart` decides what happens when the animation is not idle, `reverse` runs the iteration backwards, and `speed` scales the timing of a tween.",
    use = listOf("A button that starts an animation.", "Opening and closing an AnimatedVisibility panel.", "Replaying an animation that has finished."),
    avoid = listOf("Knowing whether the tile exists or has played: the event cannot tell.", "Changing the content of an AnimatedContent: update its `currentKey`."),
    related = listOf(eventRelation("PauseAnimation"), eventRelation("StopAnimation"), tileRelation("AnimatedTransform")),
    mainDemo = controlDemo("pa_m") {
        editButtons { editButton("Play") { play("pa_m_tile", "pa_m_result", label = "PlayAnimation sent") } }
    },
    replacesVariations = true,
    useCases = listOf(
        ShowroomUseCase(
            title = "Replay",
            scenario = "A tile that moves and a button that plays it again from the start.",
            code = "PlayAnimation(trigger = EventTriggers.onClick(), tileId = \"tile\")",
            demo = controlDemo("pa_uc1") { editButtons { editButton("Replay") { play("pa_uc1_tile", "pa_uc1_result", label = "Restarted from the start") } } }
        ),
        ShowroomUseCase(
            title = "Fast forward",
            scenario = "The same animation at triple speed.",
            code = "PlayAnimation(trigger = EventTriggers.onClick(), tileId = \"tile\", speed = 3f)",
            demo = controlDemo("pa_uc2") { editButtons { editButton("Play at 3x") { play("pa_uc2_tile", "pa_uc2_result", speed = 3f, label = "speed = 3: one second instead of three") } } }
        ),
        ShowroomUseCase(
            title = "Backwards",
            scenario = "Runs the iteration from the end to the start.",
            code = "PlayAnimation(trigger = EventTriggers.onClick(), tileId = \"tile\", reverse = true)",
            demo = controlDemo("pa_uc3") { editButtons { editButton("Play reverse") { play("pa_uc3_tile", "pa_uc3_result", reverse = true, label = "reverse = true: from the end back to the start") } } }
        ),
    ),
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "tileId",
            signature = "String · required",
            description = "The id of the tile to play. An id that no tile on the screen has, or the id of a tile that is not animated, does nothing, and `onSuccess` still fires.",
            demo = {
                editResult("pa_id", "Press a button")
                SimpleText(id = "pa_id_text", text = "A text tile with the id pa_id_text", typography = typographyBodyMedium())
                AnimatedTransform(id = "pa_id_tile", from = animatedValues(translationX = 0f), to = animatedValues(translationX = 160f), spec = slowTween) { square("A") }
                editButtons {
                    editButton("Its own id") { play("pa_id_tile", "pa_id_result", label = "Id pa_id_tile: the tile played · onSuccess") }
                    editButton("Unknown id", tonal = false) { play("pa_id_none", "pa_id_result", label = "Id pa_id_none, no such tile: nothing moved · onSuccess") }
                    editButton("A text tile", tonal = false) { play("pa_id_text", "pa_id_result", label = "Id pa_id_text, a text: nothing moved · onSuccess") }
                    editButton("Stop", tonal = false) { StopAnimation(trigger = EventTriggers.onClick(), tileId = "pa_id_tile") }
                }
            },
            code = "PlayAnimation(trigger = EventTriggers.onClick(), tileId = \"no-such-tile\")"
        ),
        ShowroomPropertyGuide(
            name = "fromStart",
            signature = "Boolean · default true",
            description = "`true` restarts from the beginning whatever the state. `false` leaves a running animation alone, resumes a paused one, continues an idle one from the progress it holds (firing start) and restarts a finished one.",
            demo = {
                editResult("pa_fs", "Press Play, then Pause, then the others")
                AnimatedTransform(id = "pa_fs_tile", from = animatedValues(translationX = 0f), to = animatedValues(translationX = 160f), spec = AnimationSpecSchema.Tween(4000, 0, EasingType.LINEAR)) { square("A") }
                editButtons {
                    editButton("Play") { play("pa_fs_tile", "pa_fs_result", label = "Play (fromStart = true)") }
                    editButton("Pause", tonal = false) { PauseAnimation(trigger = EventTriggers.onClick(), tileId = "pa_fs_tile") }
                    editButton("Play, fromStart = false", tonal = false) { play("pa_fs_tile", "pa_fs_result", fromStart = false, label = "fromStart = false: resumes where it paused") }
                }
            },
            code = "PlayAnimation(trigger = EventTriggers.onClick(), tileId = \"tile\", fromStart = false)"
        ),
        ShowroomPropertyGuide(
            name = "reverse",
            signature = "Boolean · default false",
            description = "On an AnimatedTransform it runs the iteration backwards, from the `to` values to the `from` values. On an AnimatedVisibility it hides instead of showing.",
            demo = {
                editResult("pa_rv", "Press a button")
                AnimatedTransform(id = "pa_rv_tile", from = animatedValues(translationX = 0f), to = animatedValues(translationX = 160f), spec = slowTween) { square("T") }
                AnimatedVisibility(id = "pa_rv_vis", visible = true, enter = listOf(EnterTransitionSchema.FadeIn(fade)), exit = listOf(ExitTransitionSchema.FadeOut(fade))) { square("V") }
                editButtons {
                    editButton("Play both") { play("pa_rv_tile", "pa_rv_result", label = "Forward: the transform moves, the visibility shows"); play("pa_rv_vis", "pa_rv_result", label = "Forward: the transform moves, the visibility shows") }
                    editButton("Reverse both", tonal = false) { play("pa_rv_tile", "pa_rv_result", reverse = true, label = "Reverse: the transform runs back, the visibility hides"); play("pa_rv_vis", "pa_rv_result", reverse = true, label = "Reverse: the transform runs back, the visibility hides") }
                }
            },
            code = "PlayAnimation(trigger = EventTriggers.onClick(), tileId = \"tile\", reverse = true)"
        ),
        ShowroomPropertyGuide(
            name = "speed",
            signature = "Float · default 1",
            description = "Multiplies the pace of a tween: 2 takes half the time. A spring ignores it. A value of 0, negative or NaN counts as 1.",
            demo = {
                editResult("pa_sd", "Three seconds at speed 1")
                AnimatedTransform(id = "pa_sd_tile", from = animatedValues(translationX = 0f), to = animatedValues(translationX = 160f), spec = AnimationSpecSchema.Tween(3000, 0, EasingType.LINEAR)) { square("T") }
                AnimatedTransform(id = "pa_sd_spring", from = animatedValues(translationX = 0f), to = animatedValues(translationX = 160f), spec = AnimationSpecSchema.Spring(1f, 200f)) { square("S") }
                editButtons {
                    listOf(0.5f, 1f, 3f, 0f).forEach { speed ->
                        editButton("speed $speed", tonal = false) {
                            play("pa_sd_tile", "pa_sd_result", speed = speed, label = "speed = $speed on the tween")
                            play("pa_sd_spring", "pa_sd_result", speed = speed, label = "speed = $speed on the tween")
                        }
                    }
                }
            },
            code = "PlayAnimation(trigger = EventTriggers.onClick(), tileId = \"tile\", speed = 2f)"
        ),
    ),
)

private fun pauseAnimationEditorial() = ShowroomEditorial(
    summary = "Freezes an AnimatedTransform at its current progress.",
    overview = "PauseAnimation freezes the AnimatedTransform with the given `tileId`: the tile stays where it is, and the time it had left is kept for `ResumeAnimation`. It does nothing when the animation is not running (idle, already paused or finished), fires no animation trigger on the tile, and `onSuccess` fires right after the command is sent in every case.",
    use = listOf("A pause button on a long animation.", "Holding an animation while a dialog is open."),
    avoid = listOf("Stopping for good: StopAnimation resets or keeps and ends the run.", "AnimatedVisibility and AnimatedContent: they ignore it."),
    related = listOf(eventRelation("ResumeAnimation"), eventRelation("PlayAnimation"), tileRelation("AnimatedTransform")),
    mainDemo = controlDemo("pz_m") {
        editButtons {
            editButton("Play") { play("pz_m_tile", "pz_m_result", label = "PlayAnimation sent") }
            editButton("Pause", tonal = false) { PauseAnimation(trigger = EventTriggers.onClick(), tileId = "pz_m_tile", events = { setText(EventTriggers.onSuccess(), "pz_m_result", "Paused where it was") }) }
            editButton("Resume", tonal = false) { ResumeAnimation(trigger = EventTriggers.onClick(), tileId = "pz_m_tile", events = { setText(EventTriggers.onSuccess(), "pz_m_result", "Resumed with the time it had left") }) }
        }
    },
    replacesVariations = true,
    useCases = listOf(
        ShowroomUseCase(
            title = "Pause and resume",
            scenario = "Two buttons around a long animation.",
            code = "PauseAnimation(trigger = EventTriggers.onClick(), tileId = \"tile\")",
            demo = controlDemo("pz_uc1") {
                editButtons {
                    editButton("Play") { play("pz_uc1_tile", "pz_uc1_result", label = "Playing") }
                    editButton("Pause", tonal = false) { PauseAnimation(trigger = EventTriggers.onClick(), tileId = "pz_uc1_tile") }
                    editButton("Resume", tonal = false) { ResumeAnimation(trigger = EventTriggers.onClick(), tileId = "pz_uc1_tile") }
                }
            }
        ),
        ShowroomUseCase(
            title = "Pausing while idle",
            scenario = "Pausing a tile that never played changes nothing.",
            code = "PauseAnimation(trigger = EventTriggers.onClick(), tileId = \"tile\")",
            demo = controlDemo("pz_uc2") {
                editButtons { editButton("Pause now") { PauseAnimation(trigger = EventTriggers.onClick(), tileId = "pz_uc2_tile", events = { setText(EventTriggers.onSuccess(), "pz_uc2_result", "Nothing was running: nothing changed · onSuccess") }) } }
            }
        ),
        ShowroomUseCase(
            title = "Pausing a loop",
            scenario = "An infinite animation that can be held.",
            code = "AnimatedTransform(iterations = infiniteIterations(), autoPlay = true, ...) { }",
            demo = {
                AnimatedTransform(id = "pz_uc3_tile", preset = spin(durationMillis = 2000), autoPlay = true) { square("↻") }
                editButtons {
                    editButton("Pause") { PauseAnimation(trigger = EventTriggers.onClick(), tileId = "pz_uc3_tile") }
                    editButton("Resume", tonal = false) { ResumeAnimation(trigger = EventTriggers.onClick(), tileId = "pz_uc3_tile") }
                }
            }
        ),
    ),
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "tileId",
            signature = "String · required",
            description = "The id of the AnimatedTransform to freeze. An id with no tile, or a tile that is not an AnimatedTransform, does nothing and `onSuccess` still fires.",
            demo = controlDemo("pz_id") {
                editButtons {
                    editButton("Play") { play("pz_id_tile", "pz_id_result", label = "Playing") }
                    editButton("Pause its id", tonal = false) { PauseAnimation(trigger = EventTriggers.onClick(), tileId = "pz_id_tile", events = { setText(EventTriggers.onSuccess(), "pz_id_result", "Paused · onSuccess") }) }
                    editButton("Pause an unknown id", tonal = false) { PauseAnimation(trigger = EventTriggers.onClick(), tileId = "pz_id_none", events = { setText(EventTriggers.onSuccess(), "pz_id_result", "No such tile: the animation kept running · onSuccess") }) }
                }
            },
            code = "PauseAnimation(trigger = EventTriggers.onClick(), tileId = \"no-such-tile\")"
        ),
    ),
)

private fun resumeAnimationEditorial() = ShowroomEditorial(
    summary = "Continues a paused AnimatedTransform from where it stopped.",
    overview = "ResumeAnimation continues the AnimatedTransform with the given `tileId` from where it was frozen, spending exactly the time it had left. It does nothing unless the animation is paused (a running, idle or finished one is left alone), does not fire `OnAnimationStart` since it is the same run, and `onSuccess` fires right after the command is sent. " +
        "A `SeekAnimation` also leaves the animation paused, so resume continues from the sought position.",
    use = listOf("The second half of a pause button.", "Playing from a position chosen with SeekAnimation."),
    avoid = listOf("Starting from the beginning: PlayAnimation does that.", "A tile that is not paused: it does nothing."),
    related = listOf(eventRelation("PauseAnimation"), eventRelation("SeekAnimation"), tileRelation("AnimatedTransform")),
    mainDemo = controlDemo("rs_m") {
        editButtons {
            editButton("Play") { play("rs_m_tile", "rs_m_result", label = "Playing") }
            editButton("Pause", tonal = false) { PauseAnimation(trigger = EventTriggers.onClick(), tileId = "rs_m_tile") }
            editButton("Resume", tonal = false) { ResumeAnimation(trigger = EventTriggers.onClick(), tileId = "rs_m_tile", events = { setText(EventTriggers.onSuccess(), "rs_m_result", "ResumeAnimation sent") }) }
        }
    },
    replacesVariations = true,
    useCases = listOf(
        ShowroomUseCase(
            title = "Resume after a pause",
            scenario = "The animation picks up where it was frozen.",
            code = "ResumeAnimation(trigger = EventTriggers.onClick(), tileId = \"tile\")",
            demo = controlDemo("rs_uc1") {
                editButtons {
                    editButton("Play") { play("rs_uc1_tile", "rs_uc1_result", label = "Playing") }
                    editButton("Pause", tonal = false) { PauseAnimation(trigger = EventTriggers.onClick(), tileId = "rs_uc1_tile") }
                    editButton("Resume", tonal = false) { ResumeAnimation(trigger = EventTriggers.onClick(), tileId = "rs_uc1_tile") }
                }
            }
        ),
        ShowroomUseCase(
            title = "Play from a chosen position",
            scenario = "Seek to the middle, then resume.",
            code = "SeekAnimation(tileId = \"tile\", fraction = 0.5f)  →  ResumeAnimation(tileId = \"tile\")",
            demo = controlDemo("rs_uc2") {
                editButtons {
                    editButton("Seek 0.5") { SeekAnimation(trigger = EventTriggers.onClick(), tileId = "rs_uc2_tile", fraction = 0.5f) }
                    editButton("Resume", tonal = false) { ResumeAnimation(trigger = EventTriggers.onClick(), tileId = "rs_uc2_tile") }
                }
            }
        ),
        ShowroomUseCase(
            title = "Resuming when nothing is paused",
            scenario = "Resume on a running animation changes nothing.",
            code = "ResumeAnimation(trigger = EventTriggers.onClick(), tileId = \"tile\")",
            demo = controlDemo("rs_uc3") {
                editButtons {
                    editButton("Play") { play("rs_uc3_tile", "rs_uc3_result", label = "Playing") }
                    editButton("Resume now", tonal = false) { ResumeAnimation(trigger = EventTriggers.onClick(), tileId = "rs_uc3_tile", events = { setText(EventTriggers.onSuccess(), "rs_uc3_result", "It was not paused: nothing changed · onSuccess") }) }
                }
            }
        ),
    ),
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "tileId",
            signature = "String · required",
            description = "The id of the AnimatedTransform to continue. An id with no tile does nothing and `onSuccess` still fires.",
            demo = controlDemo("rs_id") {
                editButtons {
                    editButton("Play") { play("rs_id_tile", "rs_id_result", label = "Playing") }
                    editButton("Pause", tonal = false) { PauseAnimation(trigger = EventTriggers.onClick(), tileId = "rs_id_tile") }
                    editButton("Resume an unknown id", tonal = false) { ResumeAnimation(trigger = EventTriggers.onClick(), tileId = "rs_id_none", events = { setText(EventTriggers.onSuccess(), "rs_id_result", "No such tile: it stayed paused · onSuccess") }) }
                    editButton("Resume its id", tonal = false) { ResumeAnimation(trigger = EventTriggers.onClick(), tileId = "rs_id_tile", events = { setText(EventTriggers.onSuccess(), "rs_id_result", "Resumed · onSuccess") }) }
                }
            },
            code = "ResumeAnimation(trigger = EventTriggers.onClick(), tileId = \"no-such-tile\")"
        ),
    ),
)

private fun stopAnimationEditorial() = ShowroomEditorial(
    summary = "Stops a running or paused AnimatedTransform, back to its start or where it is.",
    overview = "StopAnimation ends the run of the AnimatedTransform with the given `tileId`. With `reset = true` the tile returns to its `from` values; with `reset = false` it stays at the progress it reached. " +
        "The tile fires `OnAnimationCancel` when it was running or paused. A second stop, or a stop on an idle or finished animation, does nothing. `onSuccess` fires right after the command is sent in every case.",
    use = listOf("A stop button on a loop.", "Returning a tile to its resting look.", "Keeping the position reached with `reset = false`."),
    avoid = listOf("Holding the animation to continue: PauseAnimation keeps the time left.", "AnimatedVisibility and AnimatedContent: they ignore it."),
    related = listOf(eventRelation("PauseAnimation"), eventRelation("PlayAnimation"), tileRelation("AnimatedTransform")),
    mainDemo = controlDemo("sp_m") {
        editButtons {
            editButton("Play") { play("sp_m_tile", "sp_m_result", label = "Playing") }
            editButton("Stop", tonal = false) { StopAnimation(trigger = EventTriggers.onClick(), tileId = "sp_m_tile", events = { setText(EventTriggers.onSuccess(), "sp_m_result", "Stopped and reset") }) }
        }
    },
    replacesVariations = true,
    useCases = listOf(
        ShowroomUseCase(
            title = "Stop a loop",
            scenario = "A spinner that a button stops.",
            code = "StopAnimation(trigger = EventTriggers.onClick(), tileId = \"spinner\")",
            demo = {
                AnimatedTransform(id = "sp_uc1_tile", preset = spin(), autoPlay = true) { square("↻") }
                editButtons { editButton("Stop") { StopAnimation(trigger = EventTriggers.onClick(), tileId = "sp_uc1_tile") } }
            }
        ),
        ShowroomUseCase(
            title = "Stop and keep the place",
            scenario = "The tile stays where it was when stopped.",
            code = "StopAnimation(trigger = EventTriggers.onClick(), tileId = \"tile\", reset = false)",
            demo = controlDemo("sp_uc2") {
                editButtons {
                    editButton("Play") { play("sp_uc2_tile", "sp_uc2_result", label = "Playing") }
                    editButton("Stop, reset = false", tonal = false) { StopAnimation(trigger = EventTriggers.onClick(), tileId = "sp_uc2_tile", reset = false) }
                }
            }
        ),
        ShowroomUseCase(
            title = "Stopping twice",
            scenario = "The second stop changes nothing and fires no cancel.",
            code = "StopAnimation(trigger = EventTriggers.onClick(), tileId = \"tile\")",
            demo = controlDemo("sp_uc3") {
                editButtons {
                    editButton("Play") { play("sp_uc3_tile", "sp_uc3_result", label = "Playing") }
                    editButton("Stop", tonal = false) { StopAnimation(trigger = EventTriggers.onClick(), tileId = "sp_uc3_tile", events = { setText(EventTriggers.onSuccess(), "sp_uc3_result", "Stop sent") }) }
                }
            }
        ),
    ),
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "tileId",
            signature = "String · required",
            description = "The id of the AnimatedTransform to stop. An id with no tile does nothing and `onSuccess` still fires.",
            demo = controlDemo("sp_id") {
                editButtons {
                    editButton("Play") { play("sp_id_tile", "sp_id_result", label = "Playing") }
                    editButton("Stop an unknown id", tonal = false) { StopAnimation(trigger = EventTriggers.onClick(), tileId = "sp_id_none", events = { setText(EventTriggers.onSuccess(), "sp_id_result", "No such tile: it kept running · onSuccess") }) }
                    editButton("Stop its id", tonal = false) { StopAnimation(trigger = EventTriggers.onClick(), tileId = "sp_id_tile", events = { setText(EventTriggers.onSuccess(), "sp_id_result", "Stopped · onSuccess") }) }
                }
            },
            code = "StopAnimation(trigger = EventTriggers.onClick(), tileId = \"no-such-tile\")"
        ),
        ShowroomPropertyGuide(
            name = "reset",
            signature = "Boolean · default true",
            description = "`true` returns the tile to its `from` values and to the first iteration. `false` keeps the progress it reached, so `PlayAnimation` with `fromStart = false` continues from there.",
            demo = controlDemo("sp_rs") {
                editButtons {
                    editButton("Play") { play("sp_rs_tile", "sp_rs_result", label = "Playing") }
                    editButton("Stop, reset", tonal = false) { StopAnimation(trigger = EventTriggers.onClick(), tileId = "sp_rs_tile", reset = true, events = { setText(EventTriggers.onSuccess(), "sp_rs_result", "reset = true: back to the start") }) }
                    editButton("Stop, keep", tonal = false) { StopAnimation(trigger = EventTriggers.onClick(), tileId = "sp_rs_tile", reset = false, events = { setText(EventTriggers.onSuccess(), "sp_rs_result", "reset = false: stayed where it was") }) }
                    editButton("Continue", tonal = false) { play("sp_rs_tile", "sp_rs_result", fromStart = false, label = "Continued from the kept progress") }
                }
            },
            code = "StopAnimation(trigger = EventTriggers.onClick(), tileId = \"tile\", reset = false)"
        ),
    ),
)

private fun seekAnimationEditorial() = ShowroomEditorial(
    summary = "Moves an AnimatedTransform to a point of its iteration without playing it.",
    overview = "SeekAnimation sets the time position of the AnimatedTransform with the given `tileId` to `fraction`, a number from 0 to 1 within the iteration, and leaves the animation paused there. The tile shows the frame of that position at once; `ResumeAnimation` continues from it. " +
        "The fraction is clamped to 0..1 (NaN counts as 0), and the easing of the spec still shapes what is drawn, so the position is a position in time, not in the drawn values. It fires no animation trigger on the tile, and `onSuccess` fires right after the command is sent.",
    use = listOf("A scrubber or a stepper driven by buttons.", "Showing a still frame of an animation.", "Starting a run from the middle."),
    avoid = listOf("Playing: SeekAnimation leaves the tile paused.", "AnimatedVisibility and AnimatedContent: they ignore it."),
    related = listOf(eventRelation("ResumeAnimation"), eventRelation("PauseAnimation"), tileRelation("AnimatedTransform")),
    mainDemo = controlDemo("sk_m") {
        editButtons {
            listOf(0f, 0.25f, 0.5f, 1f).forEach { fraction ->
                editButton("$fraction", tonal = false) { SeekAnimation(trigger = EventTriggers.onClick(), tileId = "sk_m_tile", fraction = fraction, events = { setText(EventTriggers.onSuccess(), "sk_m_result", "fraction = $fraction") }) }
            }
        }
    },
    replacesVariations = true,
    useCases = listOf(
        ShowroomUseCase(
            title = "A stepper",
            scenario = "Four buttons that place the tile on four positions.",
            code = "SeekAnimation(trigger = EventTriggers.onClick(), tileId = \"tile\", fraction = 0.25f)",
            demo = controlDemo("sk_uc1") {
                editButtons { listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { fraction -> editButton("$fraction", tonal = false) { SeekAnimation(trigger = EventTriggers.onClick(), tileId = "sk_uc1_tile", fraction = fraction) } } }
            }
        ),
        ShowroomUseCase(
            title = "Seek, then play on",
            scenario = "Jump to the middle and continue from there.",
            code = "SeekAnimation(fraction = 0.5f)  →  ResumeAnimation()",
            demo = controlDemo("sk_uc2") {
                editButtons {
                    editButton("Seek 0.5") { SeekAnimation(trigger = EventTriggers.onClick(), tileId = "sk_uc2_tile", fraction = 0.5f) }
                    editButton("Resume", tonal = false) { ResumeAnimation(trigger = EventTriggers.onClick(), tileId = "sk_uc2_tile") }
                }
            }
        ),
        ShowroomUseCase(
            title = "Seek while playing",
            scenario = "A seek during a run freezes it at the new position.",
            code = "SeekAnimation(trigger = EventTriggers.onClick(), tileId = \"tile\", fraction = 0.9f)",
            demo = controlDemo("sk_uc3") {
                editButtons {
                    editButton("Play") { play("sk_uc3_tile", "sk_uc3_result", label = "Playing") }
                    editButton("Seek 0.9", tonal = false) { SeekAnimation(trigger = EventTriggers.onClick(), tileId = "sk_uc3_tile", fraction = 0.9f, events = { setText(EventTriggers.onSuccess(), "sk_uc3_result", "Paused at 0.9") }) }
                }
            }
        ),
    ),
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "tileId",
            signature = "String · required",
            description = "The id of the AnimatedTransform to move. An id with no tile does nothing and `onSuccess` still fires.",
            demo = controlDemo("sk_id") {
                editButtons {
                    editButton("Its own id") { SeekAnimation(trigger = EventTriggers.onClick(), tileId = "sk_id_tile", fraction = 0.5f, events = { setText(EventTriggers.onSuccess(), "sk_id_result", "Moved to 0.5 · onSuccess") }) }
                    editButton("Unknown id", tonal = false) { SeekAnimation(trigger = EventTriggers.onClick(), tileId = "sk_id_none", fraction = 1f, events = { setText(EventTriggers.onSuccess(), "sk_id_result", "No such tile: it did not move · onSuccess") }) }
                }
            },
            code = "SeekAnimation(trigger = EventTriggers.onClick(), tileId = \"no-such-tile\", fraction = 1f)"
        ),
        ShowroomPropertyGuide(
            name = "fraction",
            signature = "Float · required",
            description = "The time position in the iteration, from 0 (the start) to 1 (the end). A value outside the range is clamped and NaN counts as 0.",
            demo = controlDemo("sk_fr") {
                editButtons {
                    listOf(-1f, 0.5f, 7f).forEach { fraction ->
                        editButton("$fraction", tonal = false) { SeekAnimation(trigger = EventTriggers.onClick(), tileId = "sk_fr_tile", fraction = fraction, events = { setText(EventTriggers.onSuccess(), "sk_fr_result", "fraction = $fraction") }) }
                    }
                }
            },
            code = "SeekAnimation(trigger = EventTriggers.onClick(), tileId = \"tile\", fraction = 7f)"
        ),
    ),
)
