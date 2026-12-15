package dev.catbit.mosaic.sample.server.endpoints.screen.screens.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPage
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPageSection
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelation
import dev.catbit.mosaic.server.builder.color.*
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.*
import dev.catbit.mosaic.server.builder.style.*
import dev.catbit.mosaic.server.builder.text.ellipsisTextOverflow
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlexBox
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexWrap
import dev.catbit.mosaic.server.builder.tile.builders.image.Icon
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.*

private const val RECIPES_GROUP = "Recipes"
private const val RECIPES_ICON = "auto_awesome"

private fun TileSchemaBuilderScope.ProductCard(name: String, price: String, rating: String, tag: String? = null) {
    Column(
        style = {
            size(width = fillHorizontally(), height = wrapVertically())
            clip(themeShape(themeShapeExtraLarge()))
            background(color(themeColorSurfaceContainerLow()))
            border(color = color(themeColorOutlineVariant()), thickness = 1, radius = radius(28, 28, 28, 28))
        }
    ) {
        Box(style = { size(width = fillHorizontally(), height = wrapVertically()); aspectRatio(4f / 3f) }) {
            Box(style = { matchParentSize(); background(linearGradient(listOf(color(themeColorPrimary()), color(themeColorTertiary())))) })
            if (tag != null) {
                Box(
                    alignment = alignToCenter(),
                    style = {
                        size(width = wrapHorizontally(), height = wrapVertically())
                        align(alignToTopStart())
                        margin(horizontal = 12, vertical = 12)
                        clip(roundedCornerPercentShape(all = 50))
                        background(color(themeColorPrimaryContainer()))
                        padding(horizontal = 12, vertical = 4)
                    }
                ) {
                    SimpleText(text = tag, typography = typographyLabelLarge(), color = color(themeColorOnPrimaryContainer()))
                }
            }
        }
        Row(
            style = { size(width = fillHorizontally(), height = wrapVertically()); padding(horizontal = 16, vertical = 14) },
            alignment = alignVerticallyToCenter()
        ) {
            Column(style = { size(width = weightHorizontally(1f), height = wrapVertically()) }) {
                SimpleText(
                    text = name,
                    typography = typographyTitleMedium(),
                    maxLines = 1,
                    overflow = ellipsisTextOverflow(),
                    style = { size(width = fillHorizontally(), height = wrapVertically()) }
                )
                SimpleText(text = price, typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
            }
            SimpleText(text = rating, typography = typographyLabelLarge(), style = { margin(start = 8) })
        }
    }
}

private fun TileSchemaBuilderScope.Cell(basis: Int, content: TileSchemaBuilderScope.() -> Unit) {
    Box(
        style = { size(width = flexHorizontally(grow = 1f, basis = flexBasisFixed(basis)), height = wrapVertically()) },
        tiles = content
    )
}

val productCardRecipePage = stylePage(
    id = "style_recipe_product_card",
    group = RECIPES_GROUP,
    icon = RECIPES_ICON,
    title = "Product card",
    summary = "A card with an image area that keeps its proportion, a corner tag, and a price block that survives long names.",
    sections = listOf(
        section(
            "What you build",
            "A card is a Column with a shape, a tonal fill and a hairline outline. The image area keeps its proportion with aspectRatio, so the card scales with the column it sits in and never needs a fixed width. The tag sits on the image, aligned to its corner. Below, the name takes the space that is left and the rating keeps its own, so a long name is cut with an ellipsis and never pushes the rating away.",
            "The card is a function with the content as parameters, so the same recipe serves a grid, a carousel and a list. It fills the width of whatever holds it: the container decides how many fit per row."
        ),
        DocPageSection(
            title = "Ingredients",
            table = table(
                "Piece" to 190, "Style fields" to 300, "Why" to 220,
                rows = listOf(
                    listOf("The card", "clip(themeShape(themeShapeExtraLarge())), background(surfaceContainerLow), border(outlineVariant)", "The shape follows the theme. The clip and the border radius are the same value, so the line follows the corners."),
                    listOf("The image area", "size(fill, wrap), aspectRatio(4f / 3f)", "The height comes from the width: no fixed height to break on a narrow column."),
                    listOf("The cover", "matchParentSize(), linearGradient(primary, tertiary)", "Fills the area without enlarging it. A real image would take this place."),
                    listOf("The tag", "align(alignToTopStart()), margin(12), clip(50 percent), padding", "A pill pinned to the corner, drawn only when there is a tag."),
                    listOf("The name", "weightHorizontally(1f), maxLines = 1, ellipsis", "Takes what the rating leaves. A long name is cut, not wrapped over the price."),
                )
            )
        ),
        DocPageSection(
            title = "The recipe on real tiles",
            variants = listOf(
                variant(
                    "One card",
                    "The function and one use. Everything inside is relative: change the width of its parent and the card, the image and the text follow.",
                    """
                    fun TileSchemaBuilderScope.ProductCard(name: String, price: String, rating: String, tag: String? = null) {
                        Column(
                            style = {
                                size(width = fillHorizontally(), height = wrapVertically())
                                clip(themeShape(themeShapeExtraLarge()))
                                background(color(themeColorSurfaceContainerLow()))
                                border(color = color(themeColorOutlineVariant()), thickness = 1, radius = radius(28, 28, 28, 28))
                            }
                        ) {
                            Box(style = { size(width = fillHorizontally(), height = wrapVertically()); aspectRatio(4f / 3f) }) {
                                Box(style = { matchParentSize(); background(linearGradient(listOf(color(themeColorPrimary()), color(themeColorTertiary())))) })
                                if (tag != null) {
                                    Box(
                                        style = {
                                            align(alignToTopStart())
                                            margin(horizontal = 12, vertical = 12)
                                            clip(roundedCornerPercentShape(all = 50))
                                            background(color(themeColorPrimaryContainer()))
                                            padding(horizontal = 12, vertical = 4)
                                        }
                                    ) {
                                        SimpleText(text = tag, color = color(themeColorOnPrimaryContainer()))
                                    }
                                }
                            }
                            Row(style = { padding(horizontal = 16, vertical = 14) }, alignment = alignVerticallyToCenter()) {
                                Column(style = { size(width = weightHorizontally(1f)) }) {
                                    SimpleText(text = name, maxLines = 1, overflow = ellipsisTextOverflow())
                                    SimpleText(text = price, color = color(themeColorOnSurfaceVariant()))
                                }
                                SimpleText(text = rating, style = { margin(start = 8) })
                            }
                        }
                    }

                    ProductCard(name = "Trail backpack", price = "R${'$'} 389", rating = "4.8", tag = "New")
                    """
                ) {
                    Box(style = { size(width = fillHorizontally(max = 320), height = wrapVertically()) }) {
                        ProductCard(name = "Trail backpack", price = "R$ 389", rating = "4.8", tag = "New")
                    }
                },
                variant(
                    "In a responsive grid, with the edge cases",
                    "Three cards in a wrapping FlexBox where every cell starts at 200 dp and grows: three in a row on a desktop, two or one on a phone. The second has a name far too long and the third has no tag. Empty cells at the end keep the last row from stretching a lone card across the whole width. Resize the window to see it reflow.",
                    """
                    FlexBox(wrap = flexWrap(), columnGap = 16, rowGap = 16) {
                        cell { ProductCard(name = "Trail backpack", price = "R${'$'} 389", rating = "4.8", tag = "New") }
                        cell { ProductCard(name = "Ultralight three-season trekking tent for two people", price = "R${'$'} 1.290", rating = "4.6") }
                        cell { ProductCard(name = "Water bottle", price = "R${'$'} 59", rating = "4.9") }
                        repeat(2) {
                            Box(style = { size(width = flexHorizontally(grow = 1f, basis = flexBasisFixed(200)), height = fixedVertically(0)) })
                        }
                    }
                    """
                ) {
                    FlexBox(
                        style = { size(width = fillHorizontally(), height = wrapVertically()) },
                        wrap = flexWrap(),
                        columnGap = 16,
                        rowGap = 16
                    ) {
                        Cell(200) { ProductCard(name = "Trail backpack", price = "R$ 389", rating = "4.8", tag = "New") }
                        Cell(200) { ProductCard(name = "Ultralight three-season trekking tent for two people", price = "R$ 1.290", rating = "4.6") }
                        Cell(200) { ProductCard(name = "Water bottle", price = "R$ 59", rating = "4.9") }
                        repeat(2) {
                            Box(style = { size(width = flexHorizontally(grow = 1f, basis = flexBasisFixed(200)), height = fixedVertically(0)) })
                        }
                    }
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.TIP to "Put the radius in clip and in the border radius with the same value. The corners of the image area are cut by the card's clip, so they need no radius of their own.",
                ShowroomCalloutKind.WARNING to "Do not give the card a fixed width. Let the grid decide: a fixed width that fits a desktop overflows a phone.",
                ShowroomCalloutKind.INFO to "With a real picture, put an AsyncImage where the gradient is and keep the aspectRatio on the area: the space is reserved before the image arrives."
            )
        ),
    ),
    related = listOf(ShowroomRelation("FlexBox", ShowroomKind.TILE, "Lays the cards out and wraps them."))
)

private fun TileSchemaBuilderScope.HeroBanner(title: String, subtitle: String, withScrim: Boolean, light: Boolean = false) {
    Box(style = { size(width = fillHorizontally(), height = fixedVertically(170)); clip(roundedCornerShape(all = 28)) }) {
        Box(
            style = {
                matchParentSize()
                background(
                    linearGradient(
                        if (light) listOf(color(themeColorPrimaryContainer()), color(themeColorTertiaryContainer()))
                        else listOf(color(themeColorTertiary()), color(themeColorPrimary()))
                    )
                )
            }
        )
        if (withScrim) {
            Box(
                style = {
                    matchParentSize()
                    background(verticalGradient(0f to color(themeColorScrim(), alpha = 0f), 1f to color(themeColorScrim(), alpha = 0.6f)))
                }
            )
        }
        Column(
            style = { size(width = fillHorizontally(), height = wrapVertically()); align(alignToBottomStart()); margin(horizontal = 20, vertical = 20) }
        ) {
            SimpleText(
                text = title,
                typography = typographyHeadlineSmall(),
                color = color(hex = "#FFFFFF"),
                style = { size(width = fillHorizontally(), height = wrapVertically()) }
            )
            SimpleText(
                text = subtitle,
                typography = typographyBodyMedium(),
                color = color(hex = "#FFFFFF"),
                style = { size(width = fillHorizontally(), height = wrapVertically()) }
            )
        }
    }
}

val heroRecipePage = stylePage(
    id = "style_recipe_hero",
    group = RECIPES_GROUP,
    icon = RECIPES_ICON,
    title = "Hero banner with legible text",
    summary = "Text over a gradient or a photo stays readable in every theme because a scrim guarantees it, not a lucky color.",
    sections = listOf(
        section(
            "What you build",
            "Three layers in a Box: the gradient (or the photo), a scrim, and the text pinned to a corner. The scrim goes from transparent to the theme's scrim color, so the top stays vivid and the text sits on a darker base. The Box is clipped once and all three layers follow its shape.",
            "The text is the one place where a fixed white is the right answer: it sits over the scrim, which is always dark, in light and in dark mode. A theme role there would change with the mode while the scrim underneath does not."
        ),
        DocPageSection(
            title = "Ingredients",
            table = table(
                "Piece" to 190, "Style fields" to 300, "Why" to 220,
                rows = listOf(
                    listOf("The Box", "size(fill, fixed 170), clip(roundedCornerShape(28))", "One clip for every layer inside. A fixed height gives the banner a stable shape."),
                    listOf("The backdrop", "matchParentSize(), linearGradient", "Covers the Box without enlarging it. A photo goes here."),
                    listOf("The scrim", "matchParentSize(), verticalGradient(0f to scrim at 0, 1f to scrim at 0.6)", "Darkens the bottom only, where the text is."),
                    listOf("The text", "align(alignToBottomStart()), margin(20), fill width", "Pinned to the corner, and wraps inside the margins when it is long."),
                )
            )
        ),
        DocPageSection(
            title = "The recipe on real tiles",
            variants = listOf(
                variant(
                    "With a scrim",
                    "The standard banner. The text is white over the scrim; the gradient shows through at the top.",
                    """
                    Box(style = { size(width = fillHorizontally(), height = fixedVertically(170)); clip(roundedCornerShape(all = 28)) }) {
                        Box(style = { matchParentSize(); background(linearGradient(listOf(color(themeColorTertiary()), color(themeColorPrimary())))) })
                        Box(
                            style = {
                                matchParentSize()
                                background(
                                    verticalGradient(
                                        0f to color(themeColorScrim(), alpha = 0f),
                                        1f to color(themeColorScrim(), alpha = 0.6f)
                                    )
                                )
                            }
                        )
                        Column(style = { align(alignToBottomStart()); margin(horizontal = 20, vertical = 20) }) {
                            SimpleText(text = "Summer sale", typography = typographyHeadlineSmall(), color = color(hex = "#FFFFFF"))
                            SimpleText(text = "Up to 40% off", typography = typographyBodyMedium(), color = color(hex = "#FFFFFF"))
                        }
                    }
                    """
                ) {
                    HeroBanner("Summer sale", "Up to 40% off", withScrim = true)
                },
                variant(
                    "Why the scrim is not optional, and a long title",
                    "The same text over a light gradient, first without the scrim and then with it. Without it the white text nearly disappears. The title in the second is long on purpose: it wraps inside the margins and stays inside the banner.",
                    """
                    HeroBanner(title = "Summer sale", subtitle = "Up to 40% off", withScrim = false)
                    HeroBanner(
                        title = "The biggest summer sale of the year, on everything in the store",
                        subtitle = "Up to 40% off until Sunday",
                        withScrim = true
                    )
                    """
                ) {
                    DemoStack {
                        HeroBanner("Summer sale", "Up to 40% off", withScrim = false, light = true)
                        HeroBanner("The biggest summer sale of the year, on everything in the store", "Up to 40% off until Sunday", withScrim = true, light = true)
                    }
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "Never rely on the gradient alone behind text: a theme change can bring the text color and the gradient too close. The scrim is what makes it safe.",
                ShowroomCalloutKind.TIP to "Keep the scrim at the strength the text needs and no more. 0.6 at the bottom is a good start; raise it for a busy photo.",
                ShowroomCalloutKind.INFO to "A fixed height suits a banner. On a very narrow screen the title wraps to more lines, so leave room: a title of three lines at 170 dp still fits."
            )
        ),
    ),
    related = listOf(ShowroomRelation("AsyncImage", ShowroomKind.TILE, "Loads the photo that goes behind the scrim."))
)

private val settingsRows = listOf(
    Triple("settings", "Notifications", "On"),
    Triple("language", "Language", "English"),
    Triple("palette", "Theme", "System"),
)

private fun TileSchemaBuilderScope.SettingsRow(iconName: String?, label: String, value: String) {
    Row(
        style = { size(width = fillHorizontally(), height = wrapVertically()); padding(horizontal = 20, vertical = 16) },
        arrangement = arrangeHorizontallySpacedBy(16),
        alignment = alignVerticallyToCenter(),
        events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Opened " + label) }
    ) {
        if (iconName != null) {
            Icon(icon = icon(name = iconName, size = 24, color = color(themeColorOnSurfaceVariant())))
        }
        SimpleText(
            text = label,
            typography = typographyBodyLarge(),
            maxLines = 1,
            overflow = ellipsisTextOverflow(),
            style = { size(width = weightHorizontally(1f), height = wrapVertically()) }
        )
        SimpleText(
            text = value,
            typography = typographyBodyMedium(),
            color = color(themeColorOnSurfaceVariant()),
            maxLines = 1,
            overflow = ellipsisTextOverflow(),
            style = { size(width = wrapHorizontally(), height = wrapVertically()) }
        )
    }
}

private fun TileSchemaBuilderScope.Divider(startMargin: Int) {
    Box(
        style = {
            size(width = fillHorizontally(), height = fixedVertically(1))
            margin(start = startMargin)
            background(color(themeColorOutlineVariant()))
        }
    )
}

val groupedListRecipePage = stylePage(
    id = "style_recipe_grouped_list",
    group = RECIPES_GROUP,
    icon = RECIPES_ICON,
    title = "Grouped list with rounded ends",
    summary = "Settings rows in one rounded block with hairline dividers, where the block owns the shape and each row stays plain.",
    sections = listOf(
        section(
            "What you build",
            "Settings screens group related rows into one block. The trick is that the block, not each row, owns the shape: a Column with a clip and a tonal fill, and rows that are plain Rows with padding. Dividers are one-dp Boxes between the rows, so the corners stay clean at the ends. A row is tapped through its own click event without touching the shape.",
            "Each row has a label that takes the space that is left and a value that wraps only its text, both on one line with an ellipsis, so a long label or a long value can never push the other off the screen."
        ),
        DocPageSection(
            title = "Ingredients",
            table = table(
                "Piece" to 190, "Style fields" to 300, "Why" to 220,
                rows = listOf(
                    listOf("The block", "clip(roundedCornerShape(24)), background(surfaceContainerLow)", "Owns the shape, so the first and last rows get rounded corners for free."),
                    listOf("A row", "size(fill, wrap), padding(horizontal 20, vertical 16), a click event", "A plain row. The padding is inside the tap area, so the target is the whole row."),
                    listOf("The label", "weightHorizontally(1f), maxLines = 1, ellipsis", "Takes the room the value leaves."),
                    listOf("The value", "wrapHorizontally(), maxLines = 1, ellipsis, onSurfaceVariant", "As wide as its text, in the quieter color."),
                    listOf("The divider", "size(fill, fixed 1), margin(start), outlineVariant", "A hairline. The start margin lines it up with the text."),
                )
            )
        ),
        DocPageSection(
            title = "The recipe on real tiles",
            variants = listOf(
                variant(
                    "Text rows",
                    "Three rows in one block. Tap any of them: the click event is on the row, and the shape of the block is untouched.",
                    """
                    Column(
                        style = {
                            size(width = fillHorizontally(), height = wrapVertically())
                            clip(roundedCornerShape(all = 24))
                            background(color(themeColorSurfaceContainerLow()))
                        }
                    ) {
                        SettingsRow(label = "Notifications", value = "On")
                        Divider(startMargin = 20)
                        SettingsRow(label = "Language", value = "English")
                        Divider(startMargin = 20)
                        SettingsRow(label = "Theme", value = "System")
                    }
                    """
                ) {
                    Column(
                        style = {
                            size(width = fillHorizontally(), height = wrapVertically())
                            clip(roundedCornerShape(all = 24))
                            background(color(themeColorSurfaceContainerLow()))
                        }
                    ) {
                        settingsRows.forEachIndexed { index, (_, label, value) ->
                            if (index > 0) Divider(startMargin = 20)
                            SettingsRow(null, label, value)
                        }
                    }
                },
                variant(
                    "With icons, a long value and a single row",
                    "The divider starts after the icon: 20 of padding, 24 of icon and 16 of gap make 60. The first row has a value much longer than the space: it is cut with an ellipsis and the label stays whole. The second block shows that a group of one row is still a clean rounded shape.",
                    """
                    Divider(startMargin = 60)
                    SettingsRow(
                        iconName = "language",
                        label = "Language",
                        value = "Portuguese (Brazil), with regional variants"
                    )
                    """
                ) {
                    DemoStack {
                        Column(
                            style = {
                                size(width = fillHorizontally(), height = wrapVertically())
                                clip(roundedCornerShape(all = 24))
                                background(color(themeColorSurfaceContainerLow()))
                            }
                        ) {
                            SettingsRow("language", "Language", "Portuguese (Brazil), with regional variants")
                            Divider(startMargin = 60)
                            SettingsRow("settings", "Notifications", "On")
                        }
                        Column(
                            style = {
                                size(width = fillHorizontally(), height = wrapVertically())
                                clip(roundedCornerShape(all = 24))
                                background(color(themeColorSurfaceContainerLow()))
                            }
                        ) {
                            SettingsRow("palette", "Theme", "System")
                        }
                    }
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.TIP to "Compute the divider's start margin from the row: padding plus icon plus gap. Then it lines up with the text, as in the platform settings.",
                ShowroomCalloutKind.WARNING to "Do not clip each row. Then every row has rounded corners and the group stops reading as one block.",
                ShowroomCalloutKind.INFO to "For a list that scrolls and may be long, put the rows in a LazyColumn and keep the block shape on a container around each group."
            )
        ),
    ),
    related = listOf(ShowroomRelation("Column", ShowroomKind.TILE, "The block that owns the shape."))
)

private fun TileSchemaBuilderScope.StatusPill(text: String, container: ColorSchema.Theme.Color, content: ColorSchema.Theme.Color) {
    Box(
        alignment = alignToCenter(),
        style = {
            size(width = wrapHorizontally(), height = wrapVertically())
            clip(roundedCornerPercentShape(all = 50))
            background(color(container))
            padding(horizontal = 12, vertical = 4)
        }
    ) {
        SimpleText(text = text, typography = typographyLabelMedium(), color = color(content), maxLines = 1)
    }
}

val statusPillRecipePage = stylePage(
    id = "style_recipe_status_pill",
    group = RECIPES_GROUP,
    icon = RECIPES_ICON,
    title = "Status pills",
    summary = "The smallest useful composition: a pill sized by its text, colored by meaning, readable in light and dark.",
    sections = listOf(
        section(
            "What you build",
            "A status pill wraps on both axes so it is as big as its text, clips to 50 percent so it is a pill at any size, and takes a container role with its on color for the text. Using roles instead of hex means the same pill is readable in dark mode, and one function makes every status in the app consistent.",
            "The point of the recipe is the mapping from meaning to role, decided once: success to tertiary, pending to secondary, problem to error, neutral to the surface ladder. Then a status looks the same on every screen without anyone choosing a color."
        ),
        DocPageSection(
            title = "Ingredients",
            table = table(
                "Piece" to 190, "Style fields" to 300, "Why" to 220,
                rows = listOf(
                    listOf("The pill", "size(wrap, wrap), clip(roundedCornerPercentShape(50))", "As big as the text. 50 percent is a pill at any size."),
                    listOf("The fill", "background(container role)", "A container role, never a hex."),
                    listOf("The text", "labelMedium, the container's on role, maxLines = 1", "The pair guaranteed legible by the theme."),
                    listOf("The spacing", "padding(horizontal 12, vertical 4)", "Inside the fill, so the pill grows with the label."),
                )
            )
        ),
        DocPageSection(
            title = "The meaning map",
            table = table(
                "Status" to 150, "Container role" to 270, "Text role" to 280,
                rows = listOf(
                    listOf("Paid, done", "tertiaryContainer", "onTertiaryContainer"),
                    listOf("Pending, in progress", "secondaryContainer", "onSecondaryContainer"),
                    listOf("Overdue, failed", "errorContainer", "onErrorContainer"),
                    listOf("Draft, neutral", "surfaceContainerHighest", "onSurfaceVariant"),
                )
            )
        ),
        DocPageSection(
            title = "The recipe on real tiles",
            variants = listOf(
                variant(
                    "The four statuses and a long label",
                    "The pills sit in a wrapping row, so they flow to the next line on a narrow screen. The last label is long on purpose: the pill just grows, and its text stays on one line.",
                    """
                    fun TileSchemaBuilderScope.StatusPill(text: String, container: ColorSchema.Theme.Color, content: ColorSchema.Theme.Color) {
                        Box(
                            alignment = alignToCenter(),
                            style = {
                                size(width = wrapHorizontally(), height = wrapVertically())
                                clip(roundedCornerPercentShape(all = 50))
                                background(color(container))
                                padding(horizontal = 12, vertical = 4)
                            }
                        ) {
                            SimpleText(text = text, typography = typographyLabelMedium(), color = color(content), maxLines = 1)
                        }
                    }

                    FlowRow(
                        horizontalArrangement = arrangeHorizontallySpacedBy(8),
                        verticalArrangement = arrangeVerticallySpacedBy(8)
                    ) {
                        StatusPill("Paid", themeColorTertiaryContainer(), themeColorOnTertiaryContainer())
                        StatusPill("Pending", themeColorSecondaryContainer(), themeColorOnSecondaryContainer())
                        StatusPill("Overdue", themeColorErrorContainer(), themeColorOnErrorContainer())
                        StatusPill("Draft", themeColorSurfaceContainerHighest(), themeColorOnSurfaceVariant())
                        StatusPill("Awaiting the second approval", themeColorSecondaryContainer(), themeColorOnSecondaryContainer())
                    }
                    """
                ) {
                    FlexBox(
                        style = { size(width = fillHorizontally(), height = wrapVertically()) },
                        wrap = flexWrap(),
                        columnGap = 8,
                        rowGap = 8
                    ) {
                        StatusPill("Paid", themeColorTertiaryContainer(), themeColorOnTertiaryContainer())
                        StatusPill("Pending", themeColorSecondaryContainer(), themeColorOnSecondaryContainer())
                        StatusPill("Overdue", themeColorErrorContainer(), themeColorOnErrorContainer())
                        StatusPill("Draft", themeColorSurfaceContainerHighest(), themeColorOnSurfaceVariant())
                        StatusPill("Awaiting the second approval", themeColorSecondaryContainer(), themeColorOnSecondaryContainer())
                    }
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.TIP to "Reuse the mapping everywhere. When product asks for a new status, they pick a meaning, not a color.",
                ShowroomCalloutKind.WARNING to "A pill must say the status in words. Color alone fails for color-blind users and in grayscale.",
                ShowroomCalloutKind.INFO to "For a pill the person can tap or remove, use a Chip tile: it brings the state layer, the focus and the 48 dp target."
            )
        ),
    ),
    related = listOf(ShowroomRelation("AssistChip", ShowroomKind.TILE, "The tappable cousin of a status pill."))
)

val glassRecipePage = stylePage(
    id = "style_recipe_glass",
    group = RECIPES_GROUP,
    icon = RECIPES_ICON,
    title = "Liquid glass card",
    summary = "A frosted-glass card built only from style fields, with glowing orbs behind it and a dialog that carries the same look.",
    sections = listOf(
        section(
            "What you build",
            "The pieces of the style block compose into a glass card in five layers: a diagonal gradient backdrop, soft radial orbs whose glow spills past their bounds, a translucent gradient surface under a clip, a hairline border, and a blurred highlight that the clip keeps inside the shape.",
            "blur never reads what is behind a tile, so the frosted look is made by the alpha gradient over a soft backdrop, not by blurring the backdrop through the card. That is why the backdrop matters: on a flat surface the same card is a gray rectangle."
        ),
        DocPageSection(
            title = "Ingredients",
            table = table(
                "Layer" to 190, "Style fields" to 330, "Why" to 190,
                rows = listOf(
                    listOf("Backdrop", "clip(roundedCornerShape(32)), linearGradient(three stops, start, end)", "Gives the glass something colorful to be seen against."),
                    listOf("Orbs", "radialGradient(color to transparent), blur(uniformBlur(32), unboundedBlurEdge())", "Soft glows that bleed past their own bounds."),
                    listOf("Glass surface", "clip(28), linearGradient(white 38% to 10%), border(white 45%)", "The translucent fill and the edge that catches the light."),
                    listOf("Highlight", "circleShape(), white 35%, blur(28, unbounded)", "A blurred spot inside the surface, held in by the clip."),
                    listOf("Content", "white text at 100, 80 and 70 percent, pills at 22% fill and 40% border", "Hierarchy by alpha, not by new colors."),
                )
            )
        ),
        DocPageSection(
            title = "The recipe on real tiles",
            demoCaption = "Tap Send for a snackbar and Receive for a dialog with the same glass look",
            demo = { GlassCardDemo() },
        ),
        DocPageSection(
            title = "The surface, in code",
            examples = listOf(
                dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocExample(
                    title = "The glass surface and its highlight",
                    intro = "The rest of the card is the same recipe at lower alpha: the Send and Receive pills use a 22 percent white fill and a 40 percent border.",
                    code = """
                    Box(
                        style = {
                            size(width = fillHorizontally(), height = wrapVertically())
                            align(alignToCenter())
                            margin(horizontal = 24)
                            clip(roundedCornerShape(all = 28))
                            background(
                                linearGradient(
                                    0f to color(r = 1f, g = 1f, b = 1f, alpha = 0.38f),
                                    1f to color(r = 1f, g = 1f, b = 1f, alpha = 0.10f),
                                    start = offset(0, 0),
                                    end = offset(320, 240)
                                )
                            )
                            border(
                                color(r = 1f, g = 1f, b = 1f, alpha = 0.45f),
                                thickness = 1,
                                radius = radius(28, 28, 28, 28)
                            )
                        }
                    ) {
                        Box(
                            style = {
                                size(width = fixedHorizontally(120), height = fixedVertically(120))
                                align(alignToTopStart())
                                clip(circleShape())
                                background(color(r = 1f, g = 1f, b = 1f, alpha = 0.35f))
                                blur(radius = uniformBlur(28), edgeTreatment = unboundedBlurEdge())
                            }
                        )
                        Column(style = { padding(horizontal = 20, vertical = 20) }) {
                            SimpleText(text = "Liquid Glass", typography = typographyLabelLarge())
                            SimpleText(text = "R${'$'} 2.480,50", typography = typographyDisplaySmall())
                            SimpleText(text = "Available balance", typography = typographyBodyMedium())
                        }
                    }
                    """.trimIndent()
                )
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.TIP to "Build it in layers and adjust each layer's alpha, not its colors, to change the mood.",
                ShowroomCalloutKind.WARNING to "Glass needs a colorful backdrop to read as glass. On a flat surface the same card looks like a gray rectangle.",
                ShowroomCalloutKind.INFO to "The dialog is declared by the Receive pill and dismissed by its own button with the same dialogId. Its surface is transparent and its content brings the gradient, the border and the clip."
            )
        ),
    ),
    related = listOf(
        ShowroomRelation("DisplayDialog", ShowroomKind.EVENT, "Opens the glass dialog."),
        ShowroomRelation("DisplaySnackbar", ShowroomKind.EVENT, "The Send confirmation.")
    )
)
