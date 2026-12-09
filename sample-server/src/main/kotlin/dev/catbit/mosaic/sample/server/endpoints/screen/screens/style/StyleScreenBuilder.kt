package dev.catbit.mosaic.sample.server.endpoints.screen.screens.style

import dev.catbit.mosaic.server.builder.color.themeColorSurfaceVariant
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.server.builder.style.blurStop
import dev.catbit.mosaic.server.builder.style.dialogAppearance
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.tile.builders.image.AsyncImage
import dev.catbit.mosaic.server.builder.tile.builders.image.cropContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.urlImageModel
import dev.catbit.mosaic.server.builder.style.horizontalBlurGradient
import dev.catbit.mosaic.server.builder.style.radialBlurGradient
import dev.catbit.mosaic.server.builder.style.rectangleBlurEdge
import dev.catbit.mosaic.server.builder.style.shapeBlurEdge
import dev.catbit.mosaic.server.builder.style.unboundedBlurEdge
import dev.catbit.mosaic.server.builder.style.uniformBlur
import dev.catbit.mosaic.server.builder.style.verticalBlurGradient
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.overlays.dialog.DismissDialog
import dev.catbit.mosaic.server.builder.event.builders.overlays.dialog.DisplayDialog
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledButton
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TileModeSchema
import dev.catbit.mosaic.sample.core.schemas.tiles.code.CodeViewerTileSchema
import dev.catbit.mosaic.sample.server.dsl.tiles.code.CodeViewer
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.UnderConstructionBadge
import dev.catbit.mosaic.sample.server.endpoints.screen.ScreenBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorErrorContainer
import dev.catbit.mosaic.server.builder.color.themeColorInverseOnSurface
import dev.catbit.mosaic.server.builder.color.themeColorInverseSurface
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimary
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSurface
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOutline
import dev.catbit.mosaic.server.builder.color.themeColorOutlineVariant
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryFixed
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryFixedDim
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryFixed
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryFixedDim
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainer
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHigh
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerLowest
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceTint
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryFixed
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryFixedDim
import dev.catbit.mosaic.server.builder.placement.alignToBottomEnd
import dev.catbit.mosaic.server.builder.placement.alignToBottomStart
import dev.catbit.mosaic.server.builder.placement.alignToTopStart
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyDisplaySmall
import dev.catbit.mosaic.server.builder.typography.typographyLabelLarge
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.placement.alignToTopEnd
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.style.horizontalGradient
import dev.catbit.mosaic.server.builder.style.linearGradient
import dev.catbit.mosaic.server.builder.style.offset
import dev.catbit.mosaic.server.builder.style.radialGradient
import dev.catbit.mosaic.server.builder.style.sweepGradient
import dev.catbit.mosaic.server.builder.style.verticalGradient
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.server.builder.tile.invisible
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge
import dev.catbit.mosaic.server.builder.typography.typographyDisplayMedium
import dev.catbit.mosaic.server.builder.typography.typographyHeadlineSmall
import dev.catbit.mosaic.server.builder.typography.typographyLabelMedium
import dev.catbit.mosaic.server.builder.typography.typographyLabelSmall
import io.ktor.server.routing.RoutingCall

/**
 * Visual identity ported from m3.material.io: dark blob hero (mirrors About/Tiles/Events/Get
 * started/Mechanisms/Extend), then each topic as a big headline + prose paragraph + optional live
 * preview + code sample directly on the page background — not boxed into small uniform cards.
 *
 * Topics cover every field of `StyleSchema` (size, margin, padding, background, border, clip,
 * windowInsets, alpha, rotate, scale, translate, shadow, blur, aspectRatio, zIndex) plus the adjacent concepts a `style { }` block interacts with: visibility, theme
 * tokens and transitions.
 */
private data class StyleTopic(
    val title: String,
    val description: String,
    val code: String,
    val demo: (TileSchemaBuilderScope.() -> Unit)? = null
)

/** Small labelled swatch used by the live previews. */
private fun TileSchemaBuilderScope.DemoLabel(text: String) {
    SimpleText(
        text = text,
        typography = typographyLabelSmall(),
        color = color(themeColorOnSurfaceVariant())
    )
}

private fun TileSchemaBuilderScope.SwatchRow(vararg swatches: ColorSchema) {
    Row(
        style = { size(width = fillHorizontally(), height = fixedVertically(40)) },
        arrangement = arrangeHorizontallySpacedBy(8)
    ) {
        swatches.forEach { swatch ->
            Box(
                style = {
                    size(width = weightHorizontally(1f), height = fillVertically())
                    clip(roundedCornerShape(all = 8))
                    background(swatch)
                }
            ) {}
        }
    }
}

private const val GLASS_DIALOG_ID = "glass-receive-dialog"

private const val BLUR_PHOTO_URL = "https://picsum.photos/id/1015/960/540"

private val styleTopics = listOf(
    StyleTopic(
        title = "Anatomy of style { }",
        description = "Every tile accepts a style { } block that describes a StyleSchema. The client " +
            "always applies the properties in this order, and the order matters: clip comes before " +
            "background (which is why a background ends up already clipped), and border is drawn " +
            "over the background, before the inner padding. size is the only required field in the " +
            "schema; inside the builder it defaults to wrap/wrap, while StyleSchema.default() uses " +
            "fill/fill. All dimensions are Int in dp.",
        code = """
            // Application order on the client (Modifier.styledWith):
            // 1. windowInsets  — pushes away from system bars / IME
            // 2. margin        — outer space
            // 3. size          — width and height
            // 4. aspectRatio   — proportion, after size
            // 5. align / matchParentSize / zIndex — position and drawing order in the parent
            // 6. alpha, rotate, scale, translate — one graphics layer around the tile's box
            // 7. shadow        — before the clip, so the clip stays inside its shape
            // 8. clip          — shape clipping
            // 9. background    — fill (already clipped by clip)
            // 10. onClick      — injected by the tile, with the hand cursor; not part of the schema
            // 11. border       — drawn over the background
            // 12. padding      — inner space, inside the border

            style = {
                windowInsets(windowInsetsSystemBars())
                margin(horizontal = 16, top = 8, bottom = 8)
                size(width = fillHorizontally(), height = wrapVertically())
                clip(roundedCornerShape(all = 16))
                background(color(themeColorSurfaceContainer()))
                border(color = color(themeColorOutline()), thickness = 1)
                padding(horizontal = 16, vertical = 12)
            }
        """.trimIndent()
    ),
    StyleTopic(
        title = "Size — width",
        description = "fillHorizontally() takes up all the available width and accepts an optional " +
            "max (a ceiling in dp, not a fixed width). wrapHorizontally() shrinks to fit the content. " +
            "fixedHorizontally(dp) locks in an exact value. weightHorizontally(f), spanHorizontally(n) " +
            "and flexHorizontally(...) depend on the parent container — see the topics ahead.",
        code = """
            size(width = fillHorizontally())            // full width
            size(width = fillHorizontally(max = 400))   // full width, at most 400dp
            size(width = wrapHorizontally())            // sized to content
            size(width = fixedHorizontally(200))        // exactly 200dp
            size(width = weightHorizontally(1f))        // only inside Row / FlowRow
            size(width = spanHorizontally(2))           // only inside Grid
            size(width = flexHorizontally(grow = 1f))   // only inside FlexBox
        """.trimIndent(),
        demo = {
            DemoLabel("fillHorizontally()")
            Box(
                style = {
                    size(width = fillHorizontally(), height = fixedVertically(28))
                    clip(roundedCornerShape(all = 6))
                    background(color(themeColorPrimaryContainer()))
                }
            ) {}
            DemoLabel("fillHorizontally(max = 160)")
            Box(
                style = {
                    size(width = fillHorizontally(max = 160), height = fixedVertically(28))
                    clip(roundedCornerShape(all = 6))
                    background(color(themeColorSecondaryContainer()))
                }
            ) {}
            DemoLabel("fixedHorizontally(96)")
            Box(
                style = {
                    size(width = fixedHorizontally(96), height = fixedVertically(28))
                    clip(roundedCornerShape(all = 6))
                    background(color(themeColorTertiaryContainer()))
                }
            ) {}
            DemoLabel("wrapHorizontally() — shrinks to fit the text")
            Box(
                style = {
                    size(width = wrapHorizontally(), height = wrapVertically())
                    clip(roundedCornerShape(all = 6))
                    background(color(themeColorErrorContainer()))
                    padding(horizontal = 12, vertical = 6)
                }
            ) {
                SimpleText(text = "content", typography = typographyLabelMedium())
            }
        }
    ),
    StyleTopic(
        title = "Size — height",
        description = "Mirrors width: fillVertically() (with an optional max), wrapVertically() and " +
            "fixedVertically(dp). weightVertically(f) only works inside a Column, spanVertically(n) " +
            "inside a Grid, and fillRowHeight(fraction) inside a FlowRow — the latter makes the tile " +
            "take up a fraction of the height of the row it landed in.",
        code = """
            size(height = fillVertically())            // full height
            size(height = fillVertically(max = 300))   // full height, at most 300dp
            size(height = wrapVertically())            // sized to content
            size(height = fixedVertically(56))         // exactly 56dp
            size(height = weightVertically(1f))        // only inside Column
            size(height = spanVertically(2))           // only inside Grid
            size(height = fillRowHeight())             // 100% of the row height (FlowRow)
            size(height = fillRowHeight(0.5f))         // 50% of the row height (FlowRow)
        """.trimIndent(),
        demo = {
            Row(
                style = { size(width = fillHorizontally(), height = fixedVertically(90)) },
                arrangement = arrangeHorizontallySpacedBy(8)
            ) {
                Box(
                    style = {
                        size(width = fixedHorizontally(72), height = fillVertically())
                        clip(roundedCornerShape(all = 6))
                        background(color(themeColorPrimaryContainer()))
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "fill", typography = typographyLabelSmall())
                }
                Box(
                    style = {
                        size(width = fixedHorizontally(72), height = fixedVertically(48))
                        clip(roundedCornerShape(all = 6))
                        background(color(themeColorSecondaryContainer()))
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "fixed 48", typography = typographyLabelSmall())
                }
                Box(
                    style = {
                        size(width = fixedHorizontally(72), height = wrapVertically())
                        clip(roundedCornerShape(all = 6))
                        background(color(themeColorTertiaryContainer()))
                        padding(horizontal = 8, vertical = 8)
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "wrap", typography = typographyLabelSmall())
                }
            }
        }
    ),
    StyleTopic(
        title = "Size — weight inside Row and Column",
        description = "weightHorizontally(f) distributes the remaining horizontal space among the " +
            "children of a Row (or FlowRow), proportionally to the value. weightVertically(f) does " +
            "the same on the vertical axis inside a Column. Outside these containers the value is " +
            "simply ignored — it's not an error, it just has no effect.",
        code = """
            Row(
                style = { size(width = fillHorizontally(), height = fixedVertically(48)) }
            ) {
                Box(style = { size(width = weightHorizontally(1f), height = fillVertically()) }) {}
                Box(style = { size(width = weightHorizontally(2f), height = fillVertically()) }) {}
                Box(style = { size(width = fixedHorizontally(64), height = fillVertically()) }) {}
            }
        """.trimIndent(),
        demo = {
            Row(
                style = { size(width = fillHorizontally(), height = fixedVertically(44)) },
                arrangement = arrangeHorizontallySpacedBy(8)
            ) {
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(roundedCornerShape(all = 6))
                        background(color(themeColorPrimaryContainer()))
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "weight 1f", typography = typographyLabelSmall())
                }
                Box(
                    style = {
                        size(width = weightHorizontally(2f), height = fillVertically())
                        clip(roundedCornerShape(all = 6))
                        background(color(themeColorSecondaryContainer()))
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "weight 2f", typography = typographyLabelSmall())
                }
                Box(
                    style = {
                        size(width = fixedHorizontally(64), height = fillVertically())
                        clip(roundedCornerShape(all = 6))
                        background(color(themeColorTertiaryContainer()))
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "64dp", typography = typographyLabelSmall())
                }
            }
        }
    ),
    StyleTopic(
        title = "Size — span (Grid) and flex (FlexBox)",
        description = "spanHorizontally(n) makes an item occupy n columns of a Grid, spanVertically(n) n rows. " +
            "flexHorizontally(...) exposes the full Flexbox model inside a FlexBox: grow (how much " +
            "it grows into free space), shrink (how much it shrinks when space is tight), basis " +
            "(base size: flexBasisAuto(), flexBasisFixed(dp) or flexBasisFraction(0f..1f)), " +
            "alignSelf (alignment on the cross axis) and order (visual order, independent of " +
            "declaration order).",
        code = """
            // Grid — item spanning 2 columns
            Grid(columns = gridFixed(3)) {
                Box(style = { size(width = spanHorizontally(2), height = fixedVertically(80)) }) {}
                Box(style = { size(width = wrapHorizontally(), height = fixedVertically(80)) }) {}
            }

            // FlexBox — full control
            style = {
                size(
                    width = flexHorizontally(
                        grow = 1f,
                        shrink = 0f,
                        basis = flexBasisFraction(0.5f),  // or flexBasisAuto() / flexBasisFixed(120)
                        alignSelf = flexAlignSelfCenter(), // Auto, Start, Center, End, Stretch, Baseline
                        order = 2
                    ),
                    height = wrapVertically()
                )
            }
        """.trimIndent()
    ),
    StyleTopic(
        title = "Padding — inner spacing",
        description = "padding() is the space between the tile's edge and its content: it sits " +
            "inside the background and inside the border. There are three overloads " +
            "(horizontal/vertical, horizontal/top/bottom, and all four sides) — there's no " +
            "single-argument overload: padding(16) doesn't compile.",
        code = """
            padding(horizontal = 16, vertical = 8)              // start/end = 16, top/bottom = 8
            padding(horizontal = 16, top = 8, bottom = 24)      // mixed
            padding(top = 8, end = 16, bottom = 8, start = 16)  // four explicit sides
            // padding(16)  ← DOES NOT EXIST, won't compile
        """.trimIndent(),
        demo = {
            Row(
                style = { size(width = fillHorizontally(), height = wrapVertically()) },
                arrangement = arrangeHorizontallySpacedBy(8),
                alignment = alignVerticallyToCenter()
            ) {
                Box(
                    style = {
                        size(width = wrapHorizontally(), height = wrapVertically())
                        clip(roundedCornerShape(all = 8))
                        background(color(themeColorPrimaryContainer()))
                    }
                ) {
                    SimpleText(
                        text = "no padding",
                        typography = typographyLabelMedium(),
                        color = color(themeColorOnPrimaryContainer())
                    )
                }
                Box(
                    style = {
                        size(width = wrapHorizontally(), height = wrapVertically())
                        clip(roundedCornerShape(all = 8))
                        background(color(themeColorTertiaryContainer()))
                        padding(horizontal = 20, vertical = 12)
                    }
                ) {
                    SimpleText(
                        text = "padding(20, 12)",
                        typography = typographyLabelMedium(),
                        color = color(themeColorOnTertiaryContainer())
                    )
                }
            }
        }
    ),
    StyleTopic(
        title = "Margin — outer spacing",
        description = "margin() is the space between the tile and its neighbors: it sits outside " +
            "the background, so the background color doesn't paint that area. It has exactly the " +
            "same three overloads as padding and likewise doesn't accept a single argument. Note " +
            "that margin is applied before size, so a fillHorizontally() already accounts for the " +
            "margins.",
        code = """
            margin(horizontal = 24, vertical = 0)
            margin(horizontal = 24, top = 0, bottom = 8)
            margin(top = 8, end = 0, bottom = 16, start = 0)
            // margin(16)  ← DOES NOT EXIST, won't compile
        """.trimIndent(),
        demo = {
            Box(
                style = {
                    size(width = fillHorizontally(), height = wrapVertically())
                    clip(roundedCornerShape(all = 8))
                    background(color(themeColorSurfaceContainerHigh()))
                }
            ) {
                Box(
                    style = {
                        size(width = fillHorizontally(), height = fixedVertically(40))
                        margin(horizontal = 24, top = 12, bottom = 12)
                        clip(roundedCornerShape(all = 6))
                        background(color(themeColorPrimaryContainer()))
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(
                        text = "margin(horizontal = 24, top = 12, bottom = 12)",
                        typography = typographyLabelSmall(),
                        color = color(themeColorOnPrimaryContainer())
                    )
                }
            }
        }
    ),
    StyleTopic(
        title = "Background — solid color",
        description = "background() takes a BackgroundSchema. The most common case is a solid " +
            "color, and for that there's the shortcut background(color(...)), which also accepts " +
            "an optional alpha (0f..1f) multiplying the opacity of the whole fill. Use " +
            "color(themeColorX()) to follow the Material 3 theme (automatic light/dark) and " +
            "color(hex = \"#RRGGBB\") or color(r, g, b, alpha) when the color needs to be fixed.",
        code = """
            background(color(themeColorSurfaceContainer()))            // shortcut for SolidColor
            background(color(themeColorPrimary()), alpha = 0.12f)      // with transparency
            background(solidColor(color(hex = "#FF5722"), alpha = 0.5f)) // explicit form
        """.trimIndent(),
        demo = {
            Row(
                style = { size(width = fillHorizontally(), height = fixedVertically(56)) },
                arrangement = arrangeHorizontallySpacedBy(8)
            ) {
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(roundedCornerShape(all = 8))
                        background(color(themeColorPrimary()))
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "alpha 1f", typography = typographyLabelSmall(), color = color(themeColorOnPrimary()))
                }
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(roundedCornerShape(all = 8))
                        background(color(themeColorPrimary()), alpha = 0.5f)
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "alpha 0.5f", typography = typographyLabelSmall())
                }
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(roundedCornerShape(all = 8))
                        background(color(themeColorPrimary()), alpha = 0.15f)
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "alpha 0.15f", typography = typographyLabelSmall())
                }
            }
        }
    ),
    StyleTopic(
        title = "Background — gradients",
        description = "Besides solid color, background() accepts five gradients that mirror " +
            "Compose's Brush factories: verticalGradient, horizontalGradient, linearGradient (any " +
            "two points), radialGradient (circular) and sweepGradient (angular, starting at 3 " +
            "o'clock and rotating clockwise). Each has two overloads: a list of evenly distributed " +
            "colors, or stop-to-color pairs with explicit positions.",
        code = """
            // Evenly distributed colors
            background(verticalGradient(listOf(color(themeColorPrimary()), color(themeColorTertiary()))))

            // Explicit positions (0f..1f along the gradient axis)
            background(
                verticalGradient(
                    0f to color(themeColorPrimary()),
                    0.3f to color(themeColorSecondary()),
                    1f to color(themeColorTertiary())
                )
            )

            background(horizontalGradient(listOf(color(...), color(...))))
            background(linearGradient(listOf(color(...), color(...))))        // diagonal, corner to corner
            background(radialGradient(listOf(color(...), color(...))))        // centered circle
            background(sweepGradient(listOf(color(...), color(...), color(...))))
        """.trimIndent(),
        demo = {
            Row(
                style = { size(width = fillHorizontally(), height = fixedVertically(72)) },
                arrangement = arrangeHorizontallySpacedBy(8)
            ) {
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(roundedCornerShape(all = 8))
                        background(
                            verticalGradient(
                                listOf(color(themeColorPrimary()), color(themeColorTertiary()))
                            )
                        )
                    }
                ) {}
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(roundedCornerShape(all = 8))
                        background(
                            horizontalGradient(
                                listOf(color(themeColorPrimary()), color(themeColorTertiary()))
                            )
                        )
                    }
                ) {}
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(roundedCornerShape(all = 8))
                        background(
                            linearGradient(
                                listOf(color(themeColorPrimary()), color(themeColorTertiary()))
                            )
                        )
                    }
                ) {}
            }
            Row(
                style = { size(width = fillHorizontally(), height = fixedVertically(72)) },
                arrangement = arrangeHorizontallySpacedBy(8)
            ) {
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(roundedCornerShape(all = 8))
                        background(
                            radialGradient(
                                listOf(color(themeColorTertiary()), color(themeColorPrimary()))
                            )
                        )
                    }
                ) {}
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(circleShape())
                        background(
                            sweepGradient(
                                listOf(
                                    color(themeColorPrimary()),
                                    color(themeColorTertiary()),
                                    color(themeColorPrimary())
                                )
                            )
                        )
                    }
                ) {}
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(roundedCornerShape(all = 8))
                        background(
                            verticalGradient(
                                0f to color(themeColorPrimary()),
                                0.3f to color(themeColorSecondaryContainer()),
                                1f to color(themeColorTertiary())
                            )
                        )
                    }
                ) {}
            }
        }
    ),
    StyleTopic(
        title = "Background — geometry and tileMode",
        description = "All the geometry of gradients is optional and in dp. When omitted, Compose's " +
            "default applies, resolved only at draw time: end/endX/endY become the opposite edge, " +
            "center becomes the tile's center and radius becomes the largest radius that fits. " +
            "That's what lets the server describe the gradient without knowing the tile's size. " +
            "When the gradient ends before the edge, tileMode decides what happens with the " +
            "remaining space: CLAMP repeats the last color, REPEATED restarts it, MIRROR mirrors it " +
            "and DECAL leaves it transparent.",
        code = """
            // Gradient that ends at 60dp, repeating in bands
            background(
                horizontalGradient(
                    listOf(color(themeColorPrimary()), color(themeColorTertiary())),
                    startX = 0,
                    endX = 60,
                    tileMode = TileModeSchema.REPEATED   // or CLAMP / MIRROR / DECAL
                )
            )

            // Linear between two arbitrary points
            background(
                linearGradient(
                    listOf(color(themeColorPrimary()), color(themeColorTertiary())),
                    start = offset(x = 0, y = 0),
                    end = offset(x = 120, y = 60)
                )
            )

            // Offset radial, with explicit radius
            background(
                radialGradient(
                    listOf(color(themeColorTertiary()), color(themeColorPrimary())),
                    center = offset(x = 40, y = 40),
                    radius = 80
                )
            )

            // offset() with an omitted axis = opposite edge (Offset.Infinite)
            background(linearGradient(listOf(color(...), color(...)), end = offset(x = 200)))

            // alpha works the same way for gradients
            background(verticalGradient(listOf(color(...), color(...)), alpha = 0.4f))
        """.trimIndent(),
        demo = {
            DemoLabel("horizontalGradient(endX = 60, tileMode = REPEATED)")
            Box(
                style = {
                    size(width = fillHorizontally(), height = fixedVertically(48))
                    clip(roundedCornerShape(all = 8))
                    background(
                        horizontalGradient(
                            listOf(color(themeColorPrimary()), color(themeColorTertiary())),
                            endX = 60,
                            tileMode = TileModeSchema.REPEATED
                        )
                    )
                }
            ) {}
            DemoLabel("horizontalGradient(endX = 60, tileMode = MIRROR)")
            Box(
                style = {
                    size(width = fillHorizontally(), height = fixedVertically(48))
                    clip(roundedCornerShape(all = 8))
                    background(
                        horizontalGradient(
                            listOf(color(themeColorPrimary()), color(themeColorTertiary())),
                            endX = 60,
                            tileMode = TileModeSchema.MIRROR
                        )
                    )
                }
            ) {}
            DemoLabel("radialGradient(center = offset(40, 24), radius = 80)")
            Box(
                style = {
                    size(width = fillHorizontally(), height = fixedVertically(48))
                    clip(roundedCornerShape(all = 8))
                    background(
                        radialGradient(
                            listOf(color(themeColorTertiary()), color(themeColorPrimary())),
                            center = offset(x = 40, y = 24),
                            radius = 80
                        )
                    )
                }
            ) {}
            DemoLabel("linearGradient(start = offset(0, 0), end = offset(120, 48))")
            Box(
                style = {
                    size(width = fillHorizontally(), height = fixedVertically(48))
                    clip(roundedCornerShape(all = 8))
                    background(
                        linearGradient(
                            listOf(color(themeColorPrimary()), color(themeColorTertiary())),
                            start = offset(x = 0, y = 0),
                            end = offset(x = 120, y = 48)
                        )
                    )
                }
            ) {}
        }
    ),
    StyleTopic(
        title = "Border",
        description = "Draws a border over the background, with color, thickness in dp and an " +
            "optional radius. Note: radius is a RadiusSchema, not an Int — use radius(topStart = " +
            "..., topEnd = ..., bottomStart = ..., bottomEnd = ...). Without radius, the border is " +
            "rectangular.",
        code = """
            border(color = color(themeColorOutline()), thickness = 1)

            border(
                color = color(themeColorPrimary()),
                thickness = 2,
                radius = radius(topStart = 12, topEnd = 12, bottomStart = 12, bottomEnd = 12)
            )

            // border(color = ..., thickness = 1, radius = 12)  ← does NOT compile: radius is a RadiusSchema
        """.trimIndent(),
        demo = {
            Row(
                style = { size(width = fillHorizontally(), height = fixedVertically(56)) },
                arrangement = arrangeHorizontallySpacedBy(8)
            ) {
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        border(color = color(themeColorOutline()), thickness = 1)
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "1dp, straight", typography = typographyLabelSmall())
                }
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        border(
                            color = color(themeColorPrimary()),
                            thickness = 2,
                            radius = radius(topStart = 16, topEnd = 16, bottomStart = 16, bottomEnd = 16)
                        )
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "2dp, r16", typography = typographyLabelSmall())
                }
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        border(
                            color = color(themeColorTertiary()),
                            thickness = 3,
                            radius = radius(topStart = 20, topEnd = 0, bottomStart = 0, bottomEnd = 20)
                        )
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "mixed corners", typography = typographyLabelSmall())
                }
            }
        }
    ),
    StyleTopic(
        title = "Clip and Shape",
        description = "clip() clips the tile — and, since it comes before background in the " +
            "application order, it also clips the fill. circleShape() and rectangleShape() have no " +
            "parameters; roundedCornerShape() and cutCornerShape() take a uniform overload (all), " +
            "per-corner sizes, or a ready-made RadiusSchema. The percent variants size each corner as " +
            "a percentage of the shorter side (50 gives a pill at any size), and themeShape() reads a " +
            "token from MaterialTheme.shapes, so it follows the host's theme. Corners are " +
            "direction-aware: topStart/topEnd flip in RTL. Negative sizes resolve as 0 and percents " +
            "are clamped to 0..100.",
        code = """
            clip(circleShape())
            clip(rectangleShape())
            clip(roundedCornerShape(all = 16))
            clip(roundedCornerShape(topStart = 16, topEnd = 16, bottomStart = 0, bottomEnd = 0))
            clip(roundedCornerShape(radius = radius(topStart = 8, topEnd = 8, bottomStart = 8, bottomEnd = 8)))
            clip(cutCornerShape(all = 12))
            clip(roundedCornerPercentShape(all = 50))
            clip(cutCornerPercentShape(topStart = 25, topEnd = 25, bottomStart = 0, bottomEnd = 0))
            clip(themeShape(themeShapeMedium()))
        """.trimIndent(),
        demo = {
            Row(
                style = { size(width = fillHorizontally(), height = fixedVertically(64)) },
                arrangement = arrangeHorizontallySpacedBy(8)
            ) {
                Box(
                    style = {
                        size(width = fixedHorizontally(64), height = fillVertically())
                        clip(circleShape())
                        background(color(themeColorPrimaryContainer()))
                    }
                ) {}
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(rectangleShape())
                        background(color(themeColorSecondaryContainer()))
                    }
                ) {}
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(roundedCornerShape(all = 16))
                        background(color(themeColorTertiaryContainer()))
                    }
                ) {}
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(roundedCornerShape(topStart = 24, topEnd = 0, bottomStart = 0, bottomEnd = 24))
                        background(color(themeColorErrorContainer()))
                    }
                ) {}
            }

            DemoLabel("Cut, percent and theme shapes")
            Row(
                style = { size(width = fillHorizontally(), height = fixedVertically(64)) },
                arrangement = arrangeHorizontallySpacedBy(8)
            ) {
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(cutCornerShape(all = 12))
                        background(color(themeColorPrimaryContainer()))
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "cut 12", typography = typographyLabelSmall())
                }
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(roundedCornerPercentShape(all = 50))
                        background(color(themeColorSecondaryContainer()))
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "pill 50%", typography = typographyLabelSmall())
                }
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(cutCornerPercentShape(topStart = 25, topEnd = 25, bottomStart = 0, bottomEnd = 0))
                        background(color(themeColorTertiaryContainer()))
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "cut 25%", typography = typographyLabelSmall())
                }
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(themeShape(themeShapeLarge()))
                        background(color(themeColorErrorContainer()))
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "theme large", typography = typographyLabelSmall())
                }
            }
        }
    ),
    StyleTopic(
        title = "Clip vs. border radius",
        description = "These are independent things and easy to mix up. clip() rounds the content " +
            "and the background; border(radius = ...) rounds only the border stroke. For a card " +
            "with both a rounded background and a rounded border, use both with the same radius — " +
            "clip alone leaves the border straight over a rounded background, and border alone " +
            "leaves the background bleeding at the corners.",
        code = """
            // Correct card: clip + border with the same radius
            style = {
                clip(roundedCornerShape(all = 16))
                background(color(themeColorSurfaceContainer()))
                border(
                    color = color(themeColorOutline()),
                    thickness = 1,
                    radius = radius(topStart = 16, topEnd = 16, bottomStart = 16, bottomEnd = 16)
                )
            }
        """.trimIndent(),
        demo = {
            Row(
                style = { size(width = fillHorizontally(), height = fixedVertically(64)) },
                arrangement = arrangeHorizontallySpacedBy(8)
            ) {
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        background(color(themeColorSurfaceContainerHigh()))
                        border(
                            color = color(themeColorOutline()),
                            thickness = 1,
                            radius = radius(topStart = 16, topEnd = 16, bottomStart = 16, bottomEnd = 16)
                        )
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "border only", typography = typographyLabelSmall())
                }
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(roundedCornerShape(all = 16))
                        background(color(themeColorSurfaceContainerHigh()))
                        border(color = color(themeColorOutline()), thickness = 1)
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "clip only", typography = typographyLabelSmall())
                }
                Box(
                    style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(roundedCornerShape(all = 16))
                        background(color(themeColorSurfaceContainerHigh()))
                        border(
                            color = color(themeColorOutline()),
                            thickness = 1,
                            radius = radius(topStart = 16, topEnd = 16, bottomStart = 16, bottomEnd = 16)
                        )
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "both", typography = typographyLabelSmall())
                }
            }
        }
    ),
    StyleTopic(
        title = "Window Insets",
        description = "Applies the system areas' spacing as padding on the tile, before any other " +
            "property. Use it at the screen root. Only one inset type can be declared per style " +
            "{ } — to cover both the status bar and the navigation bar at once, use " +
            "windowInsetsSystemBars(). On screens with a text field, a container with " +
            "windowInsetsIme() tracks the keyboard.",
        code = """
            windowInsets(windowInsetsSystemBars())      // status bar + navigation bar
            windowInsets(windowInsetsStatusBar())
            windowInsets(windowInsetsNavigationBar())
            windowInsets(windowInsetsIme())             // keyboard
            windowInsets(windowInsetsCaptionBar())      // title bar (desktop / freeform)
            windowInsets(windowInsetsDisplayCutout())   // notch / camera cutout
            windowInsets(windowInsetsWaterfall())       // curved edges
        """.trimIndent()
    ),
    StyleTopic(
        title = "Visibility",
        description = "Controls whether a tile is rendered, via the visibility parameter (present " +
            "on every tile builder, not inside style { }). visible() is the default. invisible() " +
            "hides the tile but keeps the space it occupied in the layout — equivalent to CSS's " +
            "visibility: hidden. gone() removes the tile from the layout entirely, as if it didn't " +
            "exist. Changing visibility at runtime is done via UpdateTiles.",
        code = """
            Box(
                id = "banner",
                visibility = gone(),           // or invisible() / visible()
                style = { size(width = fillHorizontally(), height = fixedVertically(48)) }
            )

            // Toggling at runtime:
            UpdateTiles(
                trigger = EventTriggers.onClick(),
                updates = {
                    update(tileId = "banner", updateData = inlineTileUpdateData("visibility" to "GONE"))
                }
            )
        """.trimIndent(),
        demo = {
            Row(
                style = { size(width = fillHorizontally(), height = fixedVertically(48)) },
                arrangement = arrangeHorizontallySpacedBy(8)
            ) {
                Box(
                    style = {
                        size(width = fixedHorizontally(80), height = fillVertically())
                        clip(roundedCornerShape(all = 6))
                        background(color(themeColorPrimaryContainer()))
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "visible", typography = typographyLabelSmall())
                }
                Box(
                    visibility = invisible(),
                    style = {
                        size(width = fixedHorizontally(80), height = fillVertically())
                        clip(roundedCornerShape(all = 6))
                        background(color(themeColorErrorContainer()))
                    }
                ) {}
                Box(
                    visibility = gone(),
                    style = {
                        size(width = fixedHorizontally(80), height = fillVertically())
                        clip(roundedCornerShape(all = 6))
                        background(color(themeColorErrorContainer()))
                    }
                ) {}
                Box(
                    style = {
                        size(width = fixedHorizontally(80), height = fillVertically())
                        clip(roundedCornerShape(all = 6))
                        background(color(themeColorTertiaryContainer()))
                    },
                    alignment = alignToCenter()
                ) {
                    SimpleText(text = "after", typography = typographyLabelSmall())
                }
            }
            DemoLabel(
                "The gap between the two blocks is the invisible() one — it still takes up 80dp. " +
                    "gone() leaves no trace."
            )
        }
    ),
    StyleTopic(
        title = "Animation Transitions",
        description = "Define how a screen enters/exits the composition — used in Graph's " +
            "defaultTransition/transition and entry (navigation), and in animated content. All of " +
            "them return a ContentTransitionSchema and accept an optional animationSpec (Tween() " +
            "by default, or Spring()) to adjust duration and curve.",
        code = """
            slideInFromRightTransition()   slideInFromLeftTransition()
            slideInFromBottomTransition()  slideInFromTopTransition()
            slideOutToRightTransition()    slideOutToLeftTransition()
            slideOutToBottomTransition()   slideOutToTopTransition()
            slideHorizontalTransition()    slideVerticalTransition()
            fadeTransition()               fadeAndSlideHorizontalTransition()
            slideOverTransition()          // new screen slides over the previous one, which stays still

            // Usage in a Graph:
            Graph(
                startEntryId = "home",
                defaultTransition = slideOverTransition(),
                defaultPopTransition = fadeTransition(animationSpec = AnimationSpecSchema.Spring()),
                entries = { /* ... */ }
            )
        """.trimIndent()
    ),
    StyleTopic(
        title = "Theme Colors and Typography",
        description = "themeColorX() and typographyX() follow the app's Material 3 design tokens " +
            "— they switch automatically between light/dark and react to SetTheme at runtime. " +
            "Always prefer these tokens over a fixed color(\"#hex\"), except when the color really " +
            "needs to stay the same in both modes. A theme color can also carry its own alpha: " +
            "color(themeColorX(), alpha = 0.38f) applies it to the resolved role, while " +
            "background(color, alpha = ...) multiplies the opacity of the whole fill.",
        code = """
            // Colors — all available M3 roles:
            themeColorPrimary()            themeColorOnPrimary()
            themeColorPrimaryContainer()   themeColorOnPrimaryContainer()
            themeColorSecondary()          themeColorOnSecondary()
            themeColorSecondaryContainer() themeColorOnSecondaryContainer()
            themeColorTertiary()           themeColorOnTertiary()
            themeColorTertiaryContainer()  themeColorOnTertiaryContainer()
            themeColorError()              themeColorOnError()
            themeColorErrorContainer()     themeColorOnErrorContainer()
            themeColorBackground()         themeColorOnBackground()
            themeColorSurface()            themeColorOnSurface()
            themeColorSurfaceVariant()     themeColorOnSurfaceVariant()
            themeColorOutline()            themeColorOutlineVariant()
            themeColorScrim()
            themeColorInverseSurface()     themeColorInverseOnSurface()   themeColorInversePrimary()
            themeColorSurfaceDim()         themeColorSurfaceBright()
            themeColorSurfaceContainerLowest()   themeColorSurfaceContainerLow()
            themeColorSurfaceContainer()         themeColorSurfaceContainerHigh()
            themeColorSurfaceContainerHighest()
            themeColorSurfaceTint()

            // Fixed roles — the same value in light and dark theme:
            themeColorPrimaryFixed()       themeColorPrimaryFixedDim()
            themeColorOnPrimaryFixed()     themeColorOnPrimaryFixedVariant()
            themeColorSecondaryFixed()     themeColorSecondaryFixedDim()
            themeColorOnSecondaryFixed()   themeColorOnSecondaryFixedVariant()
            themeColorTertiaryFixed()      themeColorTertiaryFixedDim()
            themeColorOnTertiaryFixed()    themeColorOnTertiaryFixedVariant()

            // Other ways to specify color:
            color(themeColorOnSurface(), alpha = 0.38f)  // theme role with alpha
            color(hex = "#FF5722")            // 6 or 8 chars (#AARRGGBB)
            color(r = 1f, g = 0f, b = 0f, alpha = 1f)

            // Typography — the 15 M3 roles:
            typographyDisplayLarge()   typographyDisplayMedium()   typographyDisplaySmall()
            typographyHeadlineLarge()  typographyHeadlineMedium()  typographyHeadlineSmall()
            typographyTitleLarge()     typographyTitleMedium()     typographyTitleSmall()
            typographyBodyLarge()      typographyBodyMedium()      typographyBodySmall()
            typographyLabelLarge()     typographyLabelMedium()     typographyLabelSmall()
        """.trimIndent(),
        demo = {
            DemoLabel("Fixed roles: primary, primaryDim, secondary, secondaryDim, tertiary, tertiaryDim")
            SwatchRow(
                color(themeColorPrimaryFixed()),
                color(themeColorPrimaryFixedDim()),
                color(themeColorSecondaryFixed()),
                color(themeColorSecondaryFixedDim()),
                color(themeColorTertiaryFixed()),
                color(themeColorTertiaryFixedDim())
            )
            DemoLabel("surfaceTint, then onSurface with alpha 1f, 0.6f, 0.38f and 0.12f")
            SwatchRow(
                color(themeColorSurfaceTint()),
                color(themeColorOnSurface()),
                color(themeColorOnSurface(), alpha = 0.6f),
                color(themeColorOnSurface(), alpha = 0.38f),
                color(themeColorOnSurface(), alpha = 0.12f)
            )
        }
    ),
    StyleTopic(
        title = "Component appearance — colors and elevation",
        description = "The Material 3 components take a colors and an elevation parameter that no tile " +
            "exposes yet. The schemas that will carry them already exist and mirror Compose: one per " +
            "Compose type (ButtonColors serves all five buttons, FilterChip and InputChip have their own " +
            "because their factories differ), every color a color(...) so hex, RGBA, theme roles and " +
            "theme roles with alpha all work, and every elevation an elevation(...) in dp or in a Material " +
            "3 level. A component's own border is a borderStroke(color, thickness), drawn along the component's shape; it is not the border() of style { }, which wraps the whole tile box and has its own radius. Anything left out keeps the Compose default of that component and variant. These " +
            "are building blocks: a tile accepts them once its parity change wires them in, and its " +
            "detail page on the Tiles screen shows them working.",
        code = """
            borderStroke(color = color(themeColorOutline()), thickness = 2)  // a component's own border, along its shape
            elevation(2)                     // dp
            elevation(elevationLevel1())     // Material 3 level 1 = 1dp (levels 0..5 = 0, 1, 3, 6, 8, 12 dp)

            buttonColors(
                containerColor = color(themeColorPrimaryContainer()),
                disabledContentColor = color(themeColorOnSurface(), alpha = 0.38f)
            )
            filterChipColors(iconColor = color(themeColorTertiary()))
            inputChipColors(leadingIconColor = color(themeColorTertiary()), trailingIconColor = color(themeColorError()))
            textFieldColors(selectionColors = textSelectionColors(handleColor = color(themeColorPrimary())))

            buttonElevation(pressedElevation = elevation(4))
            cardElevation(defaultElevation = elevation(elevationLevel2()))
            floatingActionButtonElevation(hoveredElevation = elevation(10))
        """.trimIndent()
    ),
    StyleTopic(
        title = "Effects — alpha, rotate, scale, translate",
        description = "alpha fades the whole tile and its children (it is not the alpha of a background, which only " +
            "fades the fill; when both are set they multiply). rotate turns the tile by clockwise degrees, scale " +
            "grows or shrinks it (y defaults to x) and translate moves what is drawn by dp, all around the tile's " +
            "center and after its margin and size. None of them changes the space the tile takes in its parent, " +
            "so the neighbors stay where they were, and a click lands where the tile is drawn.",
        code = """
            style = { alpha(0.4f) }
            style = { rotate(45f) }
            style = { scale(x = 1.3f) }               // scale(x = 2f, y = 0.5f) for each axis
            style = { translate(x = 12, y = 8) }      // dp, positive to the end and down
        """.trimIndent(),
        demo = {
            DemoLabel("alpha 0.4, rotate 45, scale 1.3 and translate (12, 8), each beside an untouched tile")
            Row(
                style = { size(width = fillHorizontally(), height = fixedVertically(100)) },
                arrangement = arrangeHorizontallySpacedBy(24)
            ) {
                listOf<StyleSchemaBuilderScope.() -> Unit>(
                    { alpha(0.4f) }, { rotate(45f) }, { scale(x = 1.3f) }, { translate(x = 12, y = 8) }
                ).forEach { effect ->
                    Box(style = {
                        size(width = fixedHorizontally(56), height = fixedVertically(56))
                        clip(roundedCornerShape(all = 8))
                        background(color(themeColorPrimary()))
                        effect()
                    }) {}
                }
            }
        }
    ),
    StyleTopic(
        title = "Shadow",
        description = "shadow(elevation, shape, clip, ambientColor, spotColor) mirrors Modifier.shadow. It is drawn " +
            "before the clip and the background, so they stay inside its shape. shape left out follows the " +
            "style's clip and is a rectangle without one. clip left out follows Compose: the content is cut to " +
            "the shape whenever the elevation is above zero, so pass clip = false to keep a child that overflows.",
        code = """
            style = { shadow(elevation(8)) }
            style = { shadow(elevation(12), roundedCornerShape(all = 16)) }
            style = { shadow(elevation(8), circleShape(), clip = false) }
        """.trimIndent(),
        demo = {
            Row(
                style = { size(width = fillHorizontally(), height = fixedVertically(88)) },
                arrangement = arrangeHorizontallySpacedBy(24)
            ) {
                listOf<StyleSchemaBuilderScope.() -> Unit>(
                    { shadow(elevation(8)) },
                    { shadow(elevation(12), roundedCornerShape(all = 16)) },
                    { shadow(elevation(8), circleShape(), clip = false) }
                ).forEach { shadowEffect ->
                    Box(style = {
                        size(width = fixedHorizontally(64), height = fixedVertically(64))
                        background(color(themeColorSecondaryContainer()))
                        shadowEffect()
                    }) {}
                }
            }
        }
    ),
    StyleTopic(
        title = "blur",
        description = "blur(radius, edgeTreatment) is the Compose Modifier.blur: it softens what the tile draws " +
            "itself (background, border, text, images and children) and never what is behind it. blur(8) is a " +
            "uniform blur, uniformBlur(radius, radiusY) a directional one, and verticalBlurGradient, " +
            "horizontalBlurGradient, linearBlurGradient and radialBlurGradient make a progressive blur from 2 to 16 " +
            "blurStop(fraction, radius). It is applied after alpha, rotate, scale and translate, so the shadow, clip, " +
            "background, border and children are all blurred, and its opacity is the style's alpha. The edge " +
            "treatment is rectangleBlurEdge() (the default), unboundedBlurEdge() or shapeBlurEdge(shape). A uniform " +
            "blur needs Android 12 and a gradient Android 13; below that the tile is drawn sharp. A gradient radius " +
            "is capped at 150px, and a custom shader mask is not serializable.",
        code = """
            style = { blur(8) }
            style = { blur(radius = uniformBlur(radius = 12, radiusY = 2)) }
            style = { blur(radius = verticalBlurGradient(startRadius = 0, endRadius = 16)) }
            style = {
                blur(
                    radius = verticalBlurGradient(
                        listOf(blurStop(0f, 20), blurStop(0.3f, 0), blurStop(0.7f, 0), blurStop(1f, 20))
                    ),
                    edgeTreatment = unboundedBlurEdge()
                )
            }
            style = { blur(radius = radialBlurGradient(startRadius = 0, endRadius = 16)) }
            style = { blur(radius = uniformBlur(8), edgeTreatment = shapeBlurEdge(roundedCornerShape(all = 12))) }
        """.trimIndent(),
        demo = {
            DemoLabel("sharp, then blur(8), then uniformBlur(12, radiusY = 2)")
            Row(
                style = { size(width = fillHorizontally(), height = fixedVertically(72)) },
                arrangement = arrangeHorizontallySpacedBy(16)
            ) {
                listOf<StyleSchemaBuilderScope.() -> Unit>(
                    {},
                    { blur(8) },
                    { blur(radius = uniformBlur(radius = 12, radiusY = 2)) }
                ).forEach { effect ->
                    Box(style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(roundedCornerShape(all = 8))
                        background(color(themeColorSurfaceVariant()))
                        effect()
                    }) {
                        Box(style = {
                            size(width = fixedHorizontally(32), height = fixedVertically(32))
                            margin(horizontal = 20, vertical = 20)
                            clip(circleShape())
                            background(color(themeColorPrimary()))
                        }) {}
                    }
                }
            }
            DemoLabel("progressive: verticalBlurGradient(0 to 16), horizontalBlurGradient(16 to 0), radialBlurGradient(0 to 16)")
            Row(
                style = { size(width = fillHorizontally(), height = fixedVertically(96)) },
                arrangement = arrangeHorizontallySpacedBy(16)
            ) {
                listOf(
                    verticalBlurGradient(startRadius = 0, endRadius = 16),
                    horizontalBlurGradient(startRadius = 16, endRadius = 0),
                    radialBlurGradient(startRadius = 0, endRadius = 16)
                ).forEach { radius ->
                    Box(style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        clip(roundedCornerShape(all = 8))
                        background(color(themeColorTertiaryContainer()))
                        blur(radius = radius, edgeTreatment = shapeBlurEdge(ShapeSchema.RoundedCornerRectangle(RadiusSchema(8, 8, 8, 8))))
                    }) {
                        Column(
                            style = { size(width = fillHorizontally(), height = fillVertically()) },
                            arrangement = arrangeVerticallySpacedBy(6)
                        ) {
                            repeat(4) {
                                Box(style = {
                                    size(width = fillHorizontally(), height = fixedVertically(12))
                                    margin(horizontal = 10)
                                    background(color(themeColorTertiary()))
                                }) {}
                            }
                        }
                    }
                }
            }
            DemoLabel("a photo: sharp, blur(12), then blur(24) with unboundedBlurEdge()")
            Row(
                style = { size(width = fillHorizontally(), height = fixedVertically(120)) },
                arrangement = arrangeHorizontallySpacedBy(16)
            ) {
                listOf<StyleSchemaBuilderScope.() -> Unit>(
                    {},
                    { blur(12) },
                    { blur(radius = uniformBlur(24), edgeTreatment = unboundedBlurEdge()) }
                ).forEach { effect ->
                    Box(style = { size(width = weightHorizontally(1f), height = fillVertically()) }) {
                        AsyncImage(
                            model = urlImageModel(BLUR_PHOTO_URL),
                            contentScale = cropContentScale(),
                            style = {
                                size(width = fillHorizontally(), height = fillVertically())
                                margin(horizontal = 16, vertical = 16)
                                effect()
                            }
                        )
                    }
                }
            }
            DemoLabel("progressive photo: the top is sharp and the blur grows toward the bottom, with a sharp label on top")
            Box(style = { size(width = fillHorizontally(), height = fixedVertically(220)) }) {
                AsyncImage(
                    model = urlImageModel(BLUR_PHOTO_URL),
                    contentScale = cropContentScale(),
                    style = {
                        size(width = fillHorizontally(), height = fillVertically())
                        clip(roundedCornerShape(all = 16))
                        blur(
                            radius = verticalBlurGradient(
                                listOf(blurStop(0f, 0), blurStop(0.5f, 0), blurStop(1f, 24))
                            ),
                            edgeTreatment = shapeBlurEdge(ShapeSchema.RoundedCornerRectangle(RadiusSchema(16, 16, 16, 16)))
                        )
                    }
                )
                SimpleText(
                    text = "Progressive blur over a photo",
                    typography = typographyTitleMedium(),
                    color = color(themeColorOnSurface()),
                    style = {
                        align(alignToBottomStart())
                        margin(horizontal = 16, vertical = 16)
                    }
                )
            }
            DemoLabel("a photo behind a sharp panel: horizontalBlurGradient(0 to 24) fades the photo toward the end")
            Box(style = { size(width = fillHorizontally(), height = fixedVertically(140)) }) {
                AsyncImage(
                    model = urlImageModel(BLUR_PHOTO_URL),
                    contentScale = cropContentScale(),
                    style = {
                        size(width = fillHorizontally(), height = fillVertically())
                        clip(roundedCornerShape(all = 16))
                        blur(radius = horizontalBlurGradient(startRadius = 0, endRadius = 24))
                    }
                )
            }
            DemoLabel("edge treatment on a blur(8): rectangle (default), unbounded, shape")
            Row(
                style = { size(width = fillHorizontally(), height = fixedVertically(72)) },
                arrangement = arrangeHorizontallySpacedBy(16)
            ) {
                listOf(
                    rectangleBlurEdge(),
                    unboundedBlurEdge(),
                    shapeBlurEdge(ShapeSchema.RoundedCornerRectangle(RadiusSchema(16, 16, 16, 16)))
                ).forEach { edge ->
                    Box(style = {
                        size(width = weightHorizontally(1f), height = fillVertically())
                        margin(horizontal = 8, vertical = 8)
                        background(color(themeColorPrimary()))
                        blur(radius = uniformBlur(8), edgeTreatment = edge)
                    }) {}
                }
            }
        }
    ),
    StyleTopic(
        title = "Liquid glass card",
        description = "A frosted-glass card in the iOS style, built only from style fields: the backdrop is a " +
            "diagonal linearGradient with three radialGradient orbs softened by blur(unbounded), so their glow " +
            "bleeds past their bounds. The card is a translucent linearGradient (white at 38% to 10% alpha) under " +
            "clip, with a 1dp white border at 45% alpha and a blurred white highlight inside it that " +
            "the clip keeps inside the shape. The pills inside reuse the same recipe with lower alpha and are clickable: Send shows a snackbar and Receive opens a dialog with the same glass look: its surface is transparent and the content carries the gradient, border and clip. blur is a " +
            "surface blur: it softens what a tile draws, not what is behind it, so the frosted look comes from the " +
            "alpha gradient over a soft backdrop rather than from blurring the backdrop through the card.",
        code = """
            Box(style = {
                size(width = fillHorizontally(), height = fixedVertically(340))
                clip(roundedCornerShape(all = 32))
                background(linearGradient(
                    0f to color(hex = "#1B1464"), 0.5f to color(hex = "#7B2FA8"), 1f to color(hex = "#F0546F"),
                    start = offset(0, 0), end = offset(400, 340)
                ))
            }) {
                Box(style = {
                    size(width = fixedHorizontally(200), height = fixedVertically(200))
                    align(alignToTopStart())
                    background(radialGradient(listOf(color(r = 0.2f, g = 0.8f, b = 1f), color(r = 0.2f, g = 0.8f, b = 1f, alpha = 0f))))
                    blur(radius = uniformBlur(32), edgeTreatment = unboundedBlurEdge())
                }) {}

                Box(style = {
                    size(width = fillHorizontally(), height = wrapVertically())
                    align(alignToCenter())
                    margin(horizontal = 24)
                    clip(roundedCornerShape(all = 28))
                    background(linearGradient(
                        0f to color(r = 1f, g = 1f, b = 1f, alpha = 0.38f),
                        1f to color(r = 1f, g = 1f, b = 1f, alpha = 0.10f),
                        start = offset(0, 0), end = offset(320, 240)
                    ))
                    border(color(r = 1f, g = 1f, b = 1f, alpha = 0.45f), thickness = 1, radius = radius(28, 28, 28, 28))
                }) {
                    Box(style = {
                        size(width = fixedHorizontally(120), height = fixedVertically(120))
                        align(alignToTopStart())
                        clip(circleShape())
                        background(color(r = 1f, g = 1f, b = 1f, alpha = 0.35f))
                        blur(radius = uniformBlur(28), edgeTreatment = unboundedBlurEdge())
                    }) {}
                    Column(style = {
                        size(width = fillHorizontally(), height = wrapVertically())
                        padding(horizontal = 20, vertical = 20)
                    }) {
                        // title, balance and two pills with the same recipe at lower alpha
                    }
                }
            }
        """.trimIndent(),
        demo = {
            val white = { alpha: Float -> color(r = 1f, g = 1f, b = 1f, alpha = alpha) }
            Box(
                style = {
                    size(width = fillHorizontally(), height = fixedVertically(340))
                    clip(roundedCornerShape(all = 32))
                    background(
                        linearGradient(
                            0f to color(hex = "#1B1464"),
                            0.5f to color(hex = "#7B2FA8"),
                            1f to color(hex = "#F0546F"),
                            start = offset(0, 0),
                            end = offset(400, 340)
                        )
                    )
                }
            ) {
                listOf(
                    Triple(alignToTopStart(), 200, color(r = 0.2f, g = 0.8f, b = 1f)),
                    Triple(alignToBottomEnd(), 220, color(r = 1f, g = 0.55f, b = 0.2f)),
                    Triple(alignToTopEnd(), 120, color(r = 1f, g = 0.9f, b = 0.3f))
                ).forEach { (alignment, size, orb) ->
                    Box(style = {
                        size(width = fixedHorizontally(size), height = fixedVertically(size))
                        align(alignment)
                        background(
                            radialGradient(
                                listOf(
                                    orb,
                                    when (orb) {
                                        is ColorSchema.Rgba -> color(r = orb.r, g = orb.g, b = orb.b, alpha = 0f)
                                        else -> orb
                                    }
                                )
                            )
                        )
                        blur(radius = uniformBlur(32), edgeTreatment = unboundedBlurEdge())
                    }) {}
                }
                Box(
                    style = {
                        size(width = fillHorizontally(), height = wrapVertically())
                        align(alignToCenter())
                        margin(horizontal = 24)
                        clip(roundedCornerShape(all = 28))
                        background(
                            linearGradient(
                                0f to white(0.38f),
                                1f to white(0.10f),
                                start = offset(0, 0),
                                end = offset(320, 240)
                            )
                        )
                        border(white(0.45f), thickness = 1, radius = RadiusSchema(28, 28, 28, 28))
                    }
                ) {
                    Box(style = {
                        size(width = fixedHorizontally(120), height = fixedVertically(120))
                        align(alignToTopStart())
                        background(white(0.35f))
                        clip(circleShape())
                        blur(radius = uniformBlur(28), edgeTreatment = unboundedBlurEdge())
                    }) {}
                    Column(
                        style = {
                            size(width = fillHorizontally(), height = wrapVertically())
                            padding(horizontal = 20, vertical = 20)
                        },
                        arrangement = arrangeVerticallySpacedBy(12)
                    ) {
                    SimpleText(
                        text = "Liquid Glass",
                        typography = typographyLabelLarge(),
                        color = white(0.8f)
                    )
                    SimpleText(
                        text = "R$ 2.480,50",
                        typography = typographyDisplaySmall(),
                        color = white(1f)
                    )
                    SimpleText(
                        text = "Available balance",
                        typography = typographyBodyMedium(),
                        color = white(0.7f)
                    )
                    Row(
                        style = { size(width = fillHorizontally(), height = fixedVertically(44)) },
                        arrangement = arrangeHorizontallySpacedBy(12)
                    ) {
                        listOf("Send", "Receive").forEach { label ->
                            Box(
                                style = {
                                    size(width = weightHorizontally(1f), height = fillVertically())
                                    clip(roundedCornerShape(all = 22))
                                    background(white(0.22f))
                                    border(white(0.4f), thickness = 1, radius = RadiusSchema(22, 22, 22, 22))
                                },
                                events = {
                                    if (label == "Send") {
                                        DisplaySnackbar(
                                            trigger = EventTriggers.onClick(),
                                            message = "R$ 120,00 sent",
                                            actionLabel = "Undo"
                                        )
                                    } else {
                                        DisplayDialog(
                                            trigger = EventTriggers.onClick(),
                                            dialogId = GLASS_DIALOG_ID,
                                            appearance = dialogAppearance(
                                                shape = ShapeSchema.RoundedCornerRectangle(RadiusSchema(28, 28, 28, 28)),
                                                containerColor = color(r = 1f, g = 1f, b = 1f, alpha = 0f),
                                                tonalElevation = elevation(0)
                                            ),
                                            tiles = {
                                                Column(
                                                    style = {
                                                        size(width = fillHorizontally(), height = wrapVertically())
                                                        clip(roundedCornerShape(all = 28))
                                                        background(
                                                            linearGradient(
                                                                0f to color(r = 0.48f, g = 0.18f, b = 0.66f, alpha = 0.78f),
                                                                1f to color(r = 0.94f, g = 0.33f, b = 0.44f, alpha = 0.62f),
                                                                start = offset(0, 0),
                                                                end = offset(320, 240)
                                                            )
                                                        )
                                                        border(white(0.45f), thickness = 1, radius = RadiusSchema(28, 28, 28, 28))
                                                        padding(horizontal = 24, vertical = 24)
                                                    },
                                                    arrangement = arrangeVerticallySpacedBy(12)
                                                ) {
                                                    SimpleText(
                                                        text = "Receive money",
                                                        typography = typographyHeadlineSmall(),
                                                        color = white(1f)
                                                    )
                                                    SimpleText(
                                                        text = "Share your key so someone can send you R$ 120,00.",
                                                        typography = typographyBodyMedium(),
                                                        color = white(0.8f)
                                                    )
                                                    Button(
                                                        text = "Done",
                                                        buttonType = filledButton(),
                                                        events = {
                                                            DismissDialog(
                                                                trigger = EventTriggers.onClick(),
                                                                dialogId = GLASS_DIALOG_ID
                                                            )
                                                        }
                                                    )
                                                }
                                            }
                                        )
                                    }
                                },
                                alignment = alignToCenter()
                            ) {
                                SimpleText(
                                    text = label,
                                    typography = typographyLabelLarge(),
                                    color = white(1f)
                                )
                            }
                        }
                    }
                    }
                }
            }
        }
    ),
    StyleTopic(
        title = "aspectRatio and zIndex",
        description = "aspectRatio(ratio) keeps width divided by height, resolved after size: a tile that fills the " +
            "width and wraps the height gets its height from the ratio. A ratio of zero or less is ignored, and so " +
            "is it with matchParentSize or when both dimensions are fixed. zIndex orders overlapping children of " +
            "the same parent: a higher value is drawn over a lower one, without changing layout.",
        code = """
            size(width = fillHorizontally(), height = wrapVertically())
            aspectRatio(ratio = 16f / 9f)

            // two overlapping children of a Box: the first is drawn over the second
            style = { zIndex(1f) }
        """.trimIndent(),
        demo = {
            DemoLabel("aspectRatio 16:9 on a tile that fills the width")
            Box(style = {
                size(width = fillHorizontally(), height = wrapVertically())
                aspectRatio(ratio = 16f / 9f)
                clip(roundedCornerShape(all = 8))
                background(color(themeColorTertiaryContainer()))
            }) {}
            DemoLabel("zIndex 1 on the first child, which overlaps the second")
            Box(style = { size(width = fixedHorizontally(120), height = fixedVertically(80)) }) {
                Box(style = {
                    size(width = fixedHorizontally(72), height = fixedVertically(72))
                    zIndex(1f)
                    clip(roundedCornerShape(all = 8))
                    background(color(themeColorPrimary()))
                }) {}
                Box(style = {
                    size(width = fixedHorizontally(72), height = fixedVertically(72))
                    margin(top = 8, start = 40)
                    clip(roundedCornerShape(all = 8))
                    background(color(themeColorTertiary()))
                }) {}
            }
        }
    ),
    StyleTopic(
        title = "Hand cursor on clickable tiles",
        description = "Any tile with an OnClick or OnLongPress event installs one click handler in styledWith, and " +
            "that same place now shows the hand cursor while a pointer hovers over the tile. It is a desktop and web " +
            "affordance: touch platforms have no pointer and look the same. A tile with no click event keeps the " +
            "arrow.",
        code = """
            Box(
                style = { size(width = fixedHorizontally(120), height = fixedVertically(56)) },
                events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Clicked") }
            ) { }
        """.trimIndent(),
        demo = {
            DemoLabel("hover each box on desktop or web: only the first one shows the hand")
            Row(
                style = { size(width = fillHorizontally(), height = fixedVertically(56)) },
                arrangement = arrangeHorizontallySpacedBy(16)
            ) {
                Box(
                    style = {
                        size(width = fixedHorizontally(120), height = fixedVertically(56))
                        clip(roundedCornerShape(all = 8))
                        background(color(themeColorPrimary()))
                    },
                    events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Clicked") }
                ) {}
                Box(style = {
                    size(width = fixedHorizontally(120), height = fixedVertically(56))
                    clip(roundedCornerShape(all = 8))
                    background(color(themeColorSurfaceVariant()))
                }) {}
            }
        }
    ),
    StyleTopic(
        title = "Dynamic Theme (SetTheme / ResetTheme)",
        description = "SetTheme swaps the whole app's M3 colors at runtime, defining a pair of " +
            "schemes (light and dark) via colorsScheme(lightColorScheme, darkColorScheme), each " +
            "built with colorScheme(...) — one hex color per role from the table above. The effect " +
            "is global: every screen using themeColorX() reflects the change immediately, on any " +
            "screen, not just the current one. ResetTheme undoes it and reverts to the app's " +
            "default theme. See the details of these two events on the Events screen.",
        code = """
            SetTheme(
                trigger = EventTriggers.onClick(),
                colorsScheme = colorsScheme(
                    lightColorScheme = colorScheme(
                        primary = "#6750A4", onPrimary = "#FFFFFF",
                        primaryContainer = "#EADDFF", onPrimaryContainer = "#21005D",
                        // ... one hex entry per ColorScheme role
                    ),
                    darkColorScheme = colorScheme(
                        primary = "#D0BCFF", onPrimary = "#381E72",
                        primaryContainer = "#4F378B", onPrimaryContainer = "#EADDFF",
                        // ...
                    )
                )
            )

            ResetTheme(trigger = EventTriggers.onClick())
        """.trimIndent()
    ),
)

private fun TileSchemaBuilderScope.StyleTopicSection(topic: StyleTopic) {
    Column(
        style = {
            size(width = fillHorizontally(), height = wrapVertically())
        },
        arrangement = arrangeVerticallySpacedBy(12)
    ) {
        SimpleText(
            text = topic.title,
            typography = typographyHeadlineSmall()
        )
        SimpleText(
            text = topic.description,
            typography = typographyBodyLarge(),
            color = color(themeColorOnSurfaceVariant())
        )
        topic.demo?.let { demo ->
            Column(
                style = {
                    size(width = fillHorizontally(), height = wrapVertically())
                    clip(roundedCornerShape(all = 16))
                    background(color(themeColorSurfaceContainer()))
                    border(
                        color = color(themeColorOutlineVariant()),
                        thickness = 1,
                        radius = radius(topStart = 16, topEnd = 16, bottomStart = 16, bottomEnd = 16)
                    )
                    padding(horizontal = 16, vertical = 16)
                },
                arrangement = arrangeVerticallySpacedBy(8)
            ) {
                demo()
            }
        }
        CodeViewer(
            code = topic.code,
            language = CodeViewerTileSchema.Language.KOTLIN,
            theme = CodeViewerTileSchema.Theme.ATOM_ONE,
            style = {
                size(width = fillHorizontally(), height = wrapVertically())
            }
        )
    }
}

object StyleScreenBuilder : ScreenBuilder {

    override fun canBuild(screenId: String) = screenId == "style"

    override suspend fun RoutingCall.build() = Screen(id = "style") {
        Column(
            id = "style_screen_root",
            style = {
                size(width = fillHorizontally(), height = fillVertically())
                windowInsets(windowInsetsSystemBars())
                background(color(themeColorSurfaceContainerLowest()))
                padding(horizontal = 16, top = 16, bottom = 32)
            },
            arrangement = arrangeVerticallySpacedBy(36),
            scrollable = true
        ) {
            // Hero: dark card topped by a big overlapping-blob illustration, same DNA as
            // About/Tiles/Events/Get started/Mechanisms/Extend.
            Column(
                id = "style_hero",
                style = {
                    size(width = fillHorizontally(), height = wrapVertically())
                    clip(roundedCornerShape(all = 28))
                    background(color(themeColorInverseSurface()))
                }
            ) {
                Box(
                    alignment = alignToTopEnd(),
                    style = {
                        size(width = fillHorizontally(), height = fixedVertically(140))
                        background(color(themeColorTertiaryContainer()))
                    }
                ) {
                    UnderConstructionBadge()
                }
                Column(
                    style = {
                        size(width = fillHorizontally(), height = wrapVertically())
                        padding(horizontal = 24, top = 20, bottom = 24)
                    },
                    arrangement = arrangeVerticallySpacedBy(8)
                ) {
                    SimpleText(
                        text = "Style",
                        typography = typographyDisplayMedium(),
                        color = color(themeColorInverseOnSurface())
                    )
                    SimpleText(
                        text = "Every tile accepts a style { } block with properties for size, " +
                            "spacing, appearance and insets. The sections below cover every field " +
                            "of StyleSchema, with a live preview wherever seeing it makes a difference.",
                        typography = typographyBodyLarge(),
                        color = color(themeColorInverseOnSurface())
                    )
                }
            }

            styleTopics.forEach { topic ->
                StyleTopicSection(topic)
            }
        }
    }
}
