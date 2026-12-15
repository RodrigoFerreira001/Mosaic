package dev.catbit.mosaic.sample.server.endpoints.screen.screens.style

import dev.catbit.mosaic.core.data.schemas.animation.AnimationSpecSchema
import dev.catbit.mosaic.core.data.schemas.animation.ContentTransitionSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.animation.fadeAndSlideHorizontalTransition
import dev.catbit.mosaic.server.builder.animation.fadeTransition
import dev.catbit.mosaic.server.builder.animation.slideHorizontalReverseTransition
import dev.catbit.mosaic.server.builder.animation.slideHorizontalTransition
import dev.catbit.mosaic.server.builder.animation.slideOutToBottomTransition
import dev.catbit.mosaic.server.builder.animation.slideOutToRightTransition
import dev.catbit.mosaic.server.builder.animation.slideOverTransition
import dev.catbit.mosaic.server.builder.animation.slideVerticalTransition
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorOutlineVariant
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.navigation.NavigateUp
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToCenter
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.radius
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeMedium
import dev.catbit.mosaic.server.builder.text.boldFontWeight
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlexBox
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexWrap
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NestedNavigationGraph
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyLabelLarge
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium

private class TransitionCase(
    val key: String,
    val title: String,
    val push: ContentTransitionSchema,
    val pop: ContentTransitionSchema,
)

private val transitionCases = listOf(
    TransitionCase("horizontal", "slideHorizontal + slideHorizontalReverse", slideHorizontalTransition(), slideHorizontalReverseTransition()),
    TransitionCase("over", "slideOver + slideOutToRight", slideOverTransition(), slideOutToRightTransition()),
    TransitionCase("fade", "fade + fade", fadeTransition(), fadeTransition()),
    TransitionCase("fade_slide", "fadeAndSlideHorizontal + fade", fadeAndSlideHorizontalTransition(), fadeTransition()),
    TransitionCase("vertical", "slideVertical + slideOutToBottom", slideVerticalTransition(), slideOutToBottomTransition()),
    TransitionCase(
        "spring",
        "slideOver on a bouncy Spring",
        slideOverTransition(AnimationSpecSchema.Spring(dampingRatio = 0.45f, stiffness = 200f)),
        slideOutToRightTransition(AnimationSpecSchema.Spring(dampingRatio = 0.45f, stiffness = 200f))
    ),
)

private fun TileSchemaBuilderScope.TransitionScreen(label: String, action: String, navigatorId: String, forward: Boolean) {
    Box(
        alignment = alignToCenter(),
        style = {
            size(width = fillHorizontally(), height = fillVertically())
            background(color(if (forward) themeColorPrimaryContainer() else themeColorSecondaryContainer()))
        }
    ) {
        Column(
            style = { size(width = wrapHorizontally(), height = wrapVertically()) },
            arrangement = arrangeVerticallySpacedBy(10),
            alignment = alignHorizontallyToCenter()
        ) {
            SimpleText(
                text = label,
                typography = typographyTitleMedium(),
                color = color(if (forward) themeColorOnPrimaryContainer() else themeColorOnSecondaryContainer())
            )
            Button(
                text = action,
                buttonType = filledTonalButton(),
                events = {
                    if (forward) {
                        Navigate(trigger = EventTriggers.onClick(), navigatorId = navigatorId, destination = "b")
                    } else {
                        NavigateUp(trigger = EventTriggers.onClick(), navigatorId = navigatorId)
                    }
                }
            )
        }
    }
}

private fun TileSchemaBuilderScope.TransitionCard(case: TransitionCase) {
    val navigatorId = "style_transition_" + case.key
    Column(
        style = { size(width = flexHorizontally(grow = 1f, basis = flexBasisFixed(250)), height = wrapVertically()) },
        arrangement = arrangeVerticallySpacedBy(8)
    ) {
        SimpleText(
            text = case.title,
            typography = typographyLabelLarge(),
            fontWeight = boldFontWeight(),
            color = color(themeColorOnSurfaceVariant()),
            style = { size(width = fillHorizontally(), height = wrapVertically()) }
        )
        Box(
            style = {
                size(width = fillHorizontally(), height = fixedVertically(150))
                clip(themeShape(themeShapeMedium()))
                border(color = color(themeColorOutlineVariant()), thickness = 1, radius = radius(12, 12, 12, 12))
            }
        ) {
            NestedNavigationGraph(
                style = { size(width = fillHorizontally(), height = fillVertically()) },
                navigatorId = navigatorId,
                startEntryId = "a",
                defaultTransition = case.push,
                defaultPopTransition = case.pop,
                entries = {
                    entry(
                        screenId = "a",
                        initialEvents = {},
                        initialTiles = { TransitionScreen("Screen A", "Next", navigatorId, forward = true) }
                    )
                    entry(
                        screenId = "b",
                        initialEvents = {},
                        initialTiles = { TransitionScreen("Screen B", "Back", navigatorId, forward = false) }
                    )
                }
            )
        }
    }
}

fun TileSchemaBuilderScope.TransitionLab() {
    FlexBox(
        style = { size(width = fillHorizontally(), height = wrapVertically()) },
        wrap = flexWrap(),
        columnGap = 16,
        rowGap = 16
    ) {
        transitionCases.forEach { TransitionCard(it) }
        repeat(2) {
            Box(style = { size(width = flexHorizontally(grow = 1f, basis = flexBasisFixed(250)), height = fixedVertically(0)) })
        }
    }
}
