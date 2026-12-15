package dev.catbit.mosaic.sample.server.endpoints.screen.screens.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.server.builder.color.*
import dev.catbit.mosaic.server.builder.event.builders.overlays.dialog.DismissDialog
import dev.catbit.mosaic.server.builder.event.builders.overlays.dialog.DisplayDialog
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.placement.*
import dev.catbit.mosaic.server.builder.style.*
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.*
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.*

private const val GLASS_DIALOG_ID = "glass-receive-dialog"

private fun TileSchemaBuilderScope.BlurScene(style: StyleSchemaBuilderScope.() -> Unit) {
    Box(
        style = {
            size(width = fillHorizontally(), height = fillVertically())
            style()
        }
    ) {
        Box(style = {
            matchParentSize()
            background(verticalGradient(0f to color(hex = "#2D7FF9"), 0.65f to color(hex = "#9AD7FF"), 1f to color(hex = "#FFE3B3")))
        }) {}
        Box(style = {
            size(width = fixedHorizontally(44), height = fixedVertically(44))
            align(alignToTopEnd())
            margin(horizontal = 10, vertical = 10)
            clip(circleShape())
            background(color(hex = "#FFD34D"))
        }) {}
        Box(style = {
            size(width = fillHorizontally(), height = fixedVertically(70))
            align(alignToBottomStart())
            margin(start = 0, bottom = 0)
            clip(roundedCornerShape(topStart = 80, topEnd = 120, bottomStart = 0, bottomEnd = 0))
            background(color(hex = "#2F7D4F"))
        }) {}
        Box(style = {
            size(width = fillHorizontally(max = 120), height = fixedVertically(46))
            align(alignToBottomEnd())
            clip(roundedCornerShape(topStart = 70, topEnd = 40, bottomStart = 0, bottomEnd = 0))
            background(color(hex = "#1E5B3A"))
        }) {}
    }
}

fun TileSchemaBuilderScope.GlassCardDemo() {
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
