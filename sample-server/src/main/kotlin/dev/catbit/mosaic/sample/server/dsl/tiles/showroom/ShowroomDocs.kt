package dev.catbit.mosaic.sample.server.dsl.tiles.showroom

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.core.triggers.BuiltInTriggerRegistry
import dev.catbit.mosaic.sample.core.schemas.tiles.code.CodeViewerTileSchema
import dev.catbit.mosaic.sample.server.dsl.tiles.code.CodeViewer
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorErrorContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnErrorContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimary
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSurface
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOutlineVariant
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainer
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerLow
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.navigation.NavigateUp
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToTop
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.text.boldFontWeight
import dev.catbit.mosaic.server.builder.text.semiBoldFontWeight
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.divider.HorizontalDivider
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.grouping.AdaptiveVisibility
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleFromMedium
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleUntilMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleSmall
import dev.catbit.mosaic.server.builder.text.ellipsisTextOverflow
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.image.Icon
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyBodySmall
import dev.catbit.mosaic.server.builder.text.stepBasedAutoSize
import dev.catbit.mosaic.server.builder.typography.typographyDisplaySmall
import dev.catbit.mosaic.server.builder.typography.typographyHeadlineMedium
import dev.catbit.mosaic.server.builder.typography.typographyLabelLarge
import dev.catbit.mosaic.server.builder.typography.typographyLabelMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleLarge
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium

const val SHOWROOM_CONTENT_MAX_WIDTH = 1000

enum class ShowroomKind(val label: String, val destination: String, val icon: String) {
    TILE(label = "Tile", destination = "tileDetails", icon = "widgets"),
    EVENT(label = "Event", destination = "eventDetails", icon = "bolt"),
}

enum class ShowroomCalloutKind(val icon: String) {
    INFO("info"),
    TIP("lightbulb"),
    WARNING("warning"),
}

data class ShowroomProperty(
    val name: String,
    val type: String,
    val default: String,
    val description: String,
)

data class ShowroomRelation(
    val name: String,
    val kind: ShowroomKind,
    val description: String? = null,
)

class ShowroomUseCase(
    val title: String,
    val scenario: String,
    val code: String,
    val demo: TileSchemaBuilderScope.() -> Unit,
)

class ShowroomPropertyGuide(
    val name: String,
    val signature: String,
    val description: String,
    val points: List<String> = emptyList(),
    val reference: List<ShowroomProperty> = emptyList(),
    val referenceHeaders: Triple<String, String, String> = Triple("Property", "Type · default", "What it does"),
    val demo: (TileSchemaBuilderScope.() -> Unit)? = null,
    val code: String? = null,
)

class ShowroomCalloutContent(
    val kind: ShowroomCalloutKind,
    val text: String,
)

fun tileRelation(name: String, description: String? = null) =
    ShowroomRelation(name = name, kind = ShowroomKind.TILE, description = description)

fun eventRelation(name: String, description: String? = null) =
    ShowroomRelation(name = name, kind = ShowroomKind.EVENT, description = description)

fun TileSchemaBuilderScope.ShowroomPageHeader(
    title: String,
    kind: ShowroomKind,
    category: String,
    summary: String,
) {
    Column(
        style = {
            size(width = fillHorizontally(), height = wrapVertically())
            clip(themeShape(themeShapeExtraExtraLarge()))
            background(color(themeColorPrimaryContainer()))
            padding(horizontal = 20, vertical = 24)
        },
        arrangement = arrangeVerticallySpacedBy(14)
    ) {
        FlowRow(
            style = { size(width = fillHorizontally(), height = wrapVertically()) },
            horizontalArrangement = arrangeHorizontallySpacedBy(8),
            verticalArrangement = arrangeVerticallySpacedBy(8)
        ) {
            ShowroomPill(
                text = kind.label,
                iconName = kind.icon,
                container = themeColorPrimary(),
                content = themeColorOnPrimary(),
            )
            ShowroomPill(
                text = category,
                iconName = null,
                container = themeColorSecondaryContainer(),
                content = themeColorOnSecondaryContainer(),
            )
        }
        SimpleText(
            text = title,
            typography = typographyDisplaySmall(),
            fontWeight = boldFontWeight(),
            color = color(themeColorOnPrimaryContainer()),
            maxLines = 1,
            autoSize = stepBasedAutoSize(minFontSize = 18f, maxFontSize = 36f, stepSize = 1f),
            style = { size(width = fillHorizontally(), height = wrapVertically()) }
        )
        SimpleText(
            text = summary,
            typography = typographyBodyLarge(),
            color = color(themeColorOnPrimaryContainer()),
            style = { size(width = fillHorizontally(), height = wrapVertically()) }
        )
    }
}

private fun TileSchemaBuilderScope.ShowroomPill(
    text: String,
    iconName: String?,
    container: ColorSchema.Theme.Color,
    content: ColorSchema.Theme.Color,
) {
    Row(
        style = {
            clip(circleShape())
            background(color(container))
            padding(horizontal = 12, vertical = 6)
        },
        arrangement = arrangeHorizontallySpacedBy(6),
        alignment = alignVerticallyToCenter()
    ) {
        iconName?.let { Icon(icon = icon(name = it, size = 16, color = color(content))) }
        SimpleText(
            text = text,
            typography = typographyLabelLarge(),
            color = color(content)
        )
    }
}

fun TileSchemaBuilderScope.ShowroomSection(
    title: String,
    description: String? = null,
    content: TileSchemaBuilderScope.() -> Unit,
) {
    Column(
        style = { size(width = fillHorizontally(), height = wrapVertically()) },
        arrangement = arrangeVerticallySpacedBy(16)
    ) {
        Column(
            style = { size(width = fillHorizontally(), height = wrapVertically()) },
            arrangement = arrangeVerticallySpacedBy(6)
        ) {
            SimpleText(
                text = title,
                typography = typographyHeadlineMedium(),
                fontWeight = semiBoldFontWeight(),
            )
            description?.let {
                SimpleText(
                    text = it,
                    typography = typographyBodyLarge(),
                    color = color(themeColorOnSurfaceVariant()),
                    style = { size(width = fillHorizontally(), height = wrapVertically()) }
                )
            }
        }
        content()
    }
}

fun TileSchemaBuilderScope.ShowroomWhenToUse(use: List<String>, avoid: List<String>) {
    FlowRow(
        style = { size(width = fillHorizontally(), height = wrapVertically()) },
        horizontalArrangement = arrangeHorizontallySpacedBy(16),
        verticalArrangement = arrangeVerticallySpacedBy(16),
    ) {
        ShowroomBulletCard(
            title = "Use when",
            iconName = "check_circle",
            items = use,
            container = themeColorSecondaryContainer(),
            content = themeColorOnSecondaryContainer(),
        )
        ShowroomBulletCard(
            title = "Avoid when",
            iconName = "cancel",
            items = avoid,
            container = themeColorErrorContainer(),
            content = themeColorOnErrorContainer(),
        )
    }
}

private fun TileSchemaBuilderScope.ShowroomBulletCard(
    title: String,
    iconName: String,
    items: List<String>,
    container: ColorSchema.Theme.Color,
    content: ColorSchema.Theme.Color,
) {
    Column(
        style = {
            size(width = fillHorizontally(max = 408), height = wrapVertically())
            clip(themeShape(themeShapeExtraLarge()))
            background(color(container))
            padding(horizontal = 20, vertical = 20)
        },
        arrangement = arrangeVerticallySpacedBy(10)
    ) {
        Row(arrangement = arrangeHorizontallySpacedBy(8), alignment = alignVerticallyToCenter()) {
            Icon(icon = icon(name = iconName, size = 22, color = color(content)))
            SimpleText(
                text = title,
                typography = typographyTitleMedium(),
                fontWeight = semiBoldFontWeight(),
                color = color(content)
            )
        }
        items.forEach { item ->
            SimpleText(
                text = "•  $item",
                typography = typographyBodyMedium(),
                color = color(content),
                style = { size(width = fillHorizontally(), height = wrapVertically()) }
            )
        }
    }
}

fun TileSchemaBuilderScope.ShowroomCallout(kind: ShowroomCalloutKind, text: String) {
    val container = when (kind) {
        ShowroomCalloutKind.INFO -> themeColorSecondaryContainer()
        ShowroomCalloutKind.TIP -> themeColorTertiaryContainer()
        ShowroomCalloutKind.WARNING -> themeColorErrorContainer()
    }
    val content = when (kind) {
        ShowroomCalloutKind.INFO -> themeColorOnSecondaryContainer()
        ShowroomCalloutKind.TIP -> themeColorOnTertiaryContainer()
        ShowroomCalloutKind.WARNING -> themeColorOnErrorContainer()
    }
    Row(
        style = {
            size(width = fillHorizontally(), height = wrapVertically())
            clip(themeShape(themeShapeLarge()))
            background(color(container))
            padding(horizontal = 16, vertical = 14)
        },
        arrangement = arrangeHorizontallySpacedBy(12),
        alignment = alignVerticallyToTop()
    ) {
        Icon(icon = icon(name = kind.icon, size = 22, color = color(content)))
        SimpleText(
            text = text,
            typography = typographyBodyMedium(),
            color = color(content),
            style = { size(width = fillHorizontally(), height = wrapVertically()) }
        )
    }
}

fun TileSchemaBuilderScope.ShowroomDocCode(code: String, title: String? = null, language: CodeViewerTileSchema.Language = CodeViewerTileSchema.Language.KOTLIN, showHeader: Boolean = true) {
    CodeViewer(
        code = code.trimIndent(),
        language = language,
        theme = CodeViewerTileSchema.Theme.ATOM_ONE,
        title = if (!showHeader) null else title ?: when (language) {
            CodeViewerTileSchema.Language.KOTLIN -> "Kotlin DSL"
            CodeViewerTileSchema.Language.SHELL -> "Shell"
            CodeViewerTileSchema.Language.TOML -> "TOML"
            CodeViewerTileSchema.Language.JSON -> "JSON"
            else -> "Text"
        },
        style = {
            size(width = fillHorizontally(), height = wrapVertically())
            clip(themeShape(themeShapeLarge()))
        }
    )
}

fun TileSchemaBuilderScope.ShowroomUseCaseCard(index: Int, useCase: ShowroomUseCase) {
    Column(
        style = {
            size(width = fillHorizontally(), height = wrapVertically())
            clip(themeShape(themeShapeExtraLarge()))
            background(color(themeColorSurfaceContainerLow()))
            padding(horizontal = 16, vertical = 16)
        },
        arrangement = arrangeVerticallySpacedBy(14)
    ) {
        Row(arrangement = arrangeHorizontallySpacedBy(12), alignment = alignVerticallyToCenter()) {
            Box(
                style = {
                    size(width = fixedHorizontally(32), height = fixedVertically(32))
                    clip(circleShape())
                    background(color(themeColorPrimaryContainer()))
                },
                alignment = alignToCenter()
            ) {
                SimpleText(
                    text = index.toString(),
                    typography = typographyLabelLarge(),
                    fontWeight = boldFontWeight(),
                    color = color(themeColorOnPrimaryContainer())
                )
            }
            SimpleText(
                text = useCase.title,
                typography = typographyTitleMedium(),
                fontWeight = semiBoldFontWeight(),
                style = { size(width = weightHorizontally(1f), height = wrapVertically()) }
            )
        }
        SimpleText(
            text = useCase.scenario,
            typography = typographyBodyMedium(),
            color = color(themeColorOnSurfaceVariant()),
            style = { size(width = fillHorizontally(), height = wrapVertically()) }
        )
        Column(
            style = {
                size(width = fillHorizontally(), height = wrapVertically())
                clip(themeShape(themeShapeLarge()))
                background(color(themeColorSurfaceContainer()))
                padding(horizontal = 12, vertical = 14)
            },
            arrangement = arrangeVerticallySpacedBy(12),
            tiles = useCase.demo
        )
        ShowroomDocCode(code = useCase.code, title = "Kotlin DSL")
    }
}

private const val PROPERTY_NAME_WEIGHT = 1.1f
private const val PROPERTY_TYPE_WEIGHT = 1.2f
private const val PROPERTY_DESCRIPTION_WEIGHT = 2f

fun TileSchemaBuilderScope.ShowroomPropertyTable(
    rows: List<ShowroomProperty>,
    headers: Triple<String, String, String> = Triple("Property", "Type · default", "What it does"),
) {
    AdaptiveVisibility(
        widthVisibility = widthVisibleUntilMedium(),
        style = { size(width = fillHorizontally(), height = wrapVertically()) }
    ) {
        Column(
            style = {
                size(width = fillHorizontally(), height = wrapVertically())
                clip(themeShape(themeShapeLarge()))
                background(color(themeColorSurfaceContainerLow()))
            }
        ) {
            rows.forEachIndexed { index, row ->
                if (index > 0) HorizontalDivider(color = color(themeColorOutlineVariant()))
                Column(
                    style = { size(width = fillHorizontally(), height = wrapVertically()); padding(horizontal = 16, vertical = 12) },
                    arrangement = arrangeVerticallySpacedBy(4)
                ) {
                    SimpleText(
                        text = row.name,
                        typography = typographyTitleSmall(),
                        fontWeight = semiBoldFontWeight(),
                        color = color(themeColorPrimary()),
                        style = { size(width = fillHorizontally(), height = wrapVertically()) }
                    )
                    SimpleText(
                        text = if (row.default.isBlank()) row.type else "${row.type} · ${row.default}",
                        typography = typographyBodySmall(),
                        color = color(themeColorOnSurfaceVariant()),
                        style = { size(width = fillHorizontally(), height = wrapVertically()) }
                    )
                    SimpleText(
                        text = row.description,
                        typography = typographyBodyMedium(),
                        style = { size(width = fillHorizontally(), height = wrapVertically()) }
                    )
                }
            }
        }
    }
    AdaptiveVisibility(
        widthVisibility = widthVisibleFromMedium(),
        style = { size(width = fillHorizontally(), height = wrapVertically()) }
    ) {
        Column(
            style = {
                size(width = fillHorizontally(), height = wrapVertically())
                clip(themeShape(themeShapeLarge()))
                background(color(themeColorSurfaceContainerLow()))
            }
        ) {
            ShowroomPropertyRow(name = headers.first, type = headers.second, description = headers.third, header = true)
            rows.forEach { row ->
                HorizontalDivider(color = color(themeColorOutlineVariant()))
                ShowroomPropertyRow(name = row.name, type = if (row.default.isBlank()) row.type else "${row.type} · ${row.default}", description = row.description, header = false)
            }
        }
    }
}

private fun TileSchemaBuilderScope.ShowroomPropertyRow(
    name: String,
    type: String,
    description: String,
    header: Boolean,
) {
    Row(
        style = {
            size(width = fillHorizontally(), height = wrapVertically())
            if (header) background(color(themeColorSurfaceContainer()))
            padding(horizontal = 16, vertical = 12)
        },
        arrangement = arrangeHorizontallySpacedBy(12),
        alignment = alignVerticallyToTop()
    ) {
        SimpleText(
            text = name,
            typography = if (header) typographyLabelLarge() else typographyBodyMedium(),
            fontWeight = semiBoldFontWeight(),
            color = color(if (header) themeColorOnSurfaceVariant() else themeColorPrimary()),
            style = { size(width = weightHorizontally(PROPERTY_NAME_WEIGHT), height = wrapVertically()) }
        )
        SimpleText(
            text = type,
            typography = if (header) typographyLabelLarge() else typographyBodySmall(),
            color = color(themeColorOnSurfaceVariant()),
            style = { size(width = weightHorizontally(PROPERTY_TYPE_WEIGHT), height = wrapVertically()) }
        )
        SimpleText(
            text = description,
            typography = if (header) typographyLabelLarge() else typographyBodySmall(),
            color = color(if (header) themeColorOnSurfaceVariant() else themeColorOnSurface()),
            style = { size(width = weightHorizontally(PROPERTY_DESCRIPTION_WEIGHT), height = wrapVertically()) }
        )
    }
}

fun TileSchemaBuilderScope.ShowroomTriggers(wireName: String, notes: Map<String, String> = emptyMap(), details: String? = null) {
    val fired = BuiltInTriggerRegistry[wireName]?.fired.orEmpty()
    if (fired.isEmpty()) {
        ShowroomParagraph(details ?: "Fires no triggers.")
        return
    }
    Column(
        style = { size(width = fillHorizontally(), height = wrapVertically()) },
        arrangement = arrangeVerticallySpacedBy(10)
    ) {
        details?.let { ShowroomParagraph(it) }
        fired.forEach { firedTrigger ->
            Row(
                style = {
                    size(width = fillHorizontally(), height = wrapVertically())
                    clip(themeShape(themeShapeMedium()))
                    background(color(themeColorSurfaceContainerLow()))
                    padding(horizontal = 16, vertical = 12)
                },
                arrangement = arrangeHorizontallySpacedBy(12),
                alignment = alignVerticallyToCenter()
            ) {
                ShowroomPill(
                    text = firedTrigger.trigger,
                    iconName = "bolt",
                    container = themeColorSecondaryContainer(),
                    content = themeColorOnSecondaryContainer(),
                )
                val note = notes[firedTrigger.trigger]
                    ?: firedTrigger.itemList?.let { "Carries the id of an item of `$it`." }
                note?.let {
                    SimpleText(
                        text = it,
                        typography = typographyBodySmall(),
                        color = color(themeColorOnSurfaceVariant()),
                        style = { size(width = fillHorizontally(), height = wrapVertically()) }
                    )
                }
            }
        }
    }
}

fun TileSchemaBuilderScope.ShowroomRelatedCards(relations: List<ShowroomRelation>) {
    if (relations.isEmpty()) return
    FlowRow(
        style = { size(width = fillHorizontally(), height = wrapVertically()) },
        horizontalArrangement = arrangeHorizontallySpacedBy(12),
        verticalArrangement = arrangeVerticallySpacedBy(12),
    ) {
        relations.forEach { relation -> ShowroomRelatedCard(relation) }
    }
}

private fun TileSchemaBuilderScope.ShowroomRelatedCard(relation: ShowroomRelation) {
    Column(
        style = {
            size(width = fillHorizontally(max = 300), height = wrapVertically())
            clip(themeShape(themeShapeLarge()))
            background(color(themeColorSurfaceContainerLow()))
            padding(horizontal = 16, vertical = 14)
        },
        events = {
            Navigate(
                trigger = EventTriggers.onClick(),
                navigatorId = "root",
                destination = ShowroomNavigation.destination(relation.kind.destination),
                data = mapOf("event" to relation.name)
            )
        },
        arrangement = arrangeVerticallySpacedBy(6)
    ) {
        Row(arrangement = arrangeHorizontallySpacedBy(8), alignment = alignVerticallyToCenter()) {
            Icon(icon = icon(name = relation.kind.icon, size = 18, color = color(themeColorPrimary())))
            SimpleText(
                text = relation.name,
                typography = typographyTitleSmall(),
                fontWeight = semiBoldFontWeight(),
                maxLines = 2,
                overflow = ellipsisTextOverflow(),
                style = { size(width = weightHorizontally(1f), height = wrapVertically()) }
            )
        }
        SimpleText(
            text = relation.description ?: relation.kind.label,
            typography = typographyLabelMedium(),
            color = color(themeColorOnSurfaceVariant()),
            style = { size(width = fillHorizontally(), height = wrapVertically()) }
        )
    }
}

fun TileSchemaBuilderScope.ShowroomPropertyGuideCard(guide: ShowroomPropertyGuide) {
    Column(
        style = {
            size(width = fillHorizontally(), height = wrapVertically())
            clip(themeShape(themeShapeExtraLarge()))
            background(color(themeColorSurfaceContainerLow()))
            padding(horizontal = 16, vertical = 16)
        },
        arrangement = arrangeVerticallySpacedBy(12)
    ) {
        SimpleText(
            text = guide.name,
            typography = typographyTitleMedium(),
            fontWeight = semiBoldFontWeight(),
            style = { size(width = fillHorizontally(), height = wrapVertically()) }
        )
        SimpleText(
            text = guide.signature,
            typography = typographyLabelLarge(),
            color = color(themeColorPrimary()),
            style = { size(width = fillHorizontally(), height = wrapVertically()) }
        )
        SimpleText(
            text = guide.description,
            typography = typographyBodyMedium(),
            color = color(themeColorOnSurfaceVariant()),
            style = { size(width = fillHorizontally(), height = wrapVertically()) }
        )
        guide.points.forEach { point ->
            SimpleText(
                text = "•  $point",
                typography = typographyBodyMedium(),
                color = color(themeColorOnSurfaceVariant()),
                style = { size(width = fillHorizontally(), height = wrapVertically()) }
            )
        }
        if (guide.reference.isNotEmpty()) ShowroomPropertyTable(rows = guide.reference, headers = guide.referenceHeaders)
        guide.demo?.let { demo ->
            Column(
                style = {
                    size(width = fillHorizontally(), height = wrapVertically())
                    clip(themeShape(themeShapeLarge()))
                    background(color(themeColorSurfaceContainer()))
                    padding(horizontal = 12, vertical = 14)
                },
                arrangement = arrangeVerticallySpacedBy(12),
                tiles = demo
            )
        }
        guide.code?.let { ShowroomDocCode(code = it, title = "Kotlin DSL") }
    }
}

fun TileSchemaBuilderScope.ShowroomSubheading(text: String) {
    SimpleText(
        text = text,
        typography = typographyTitleLarge(),
        fontWeight = semiBoldFontWeight(),
    )
}

fun TileSchemaBuilderScope.ShowroomDetail(
    name: String,
    kind: ShowroomKind,
    overview: String,
    code: String,
    related: List<ShowroomRelation>,
    variations: (TileSchemaBuilderScope.() -> Unit)? = null,
) {
    val catalog = showroomCatalogData(kind, name)
    val editorial = ShowroomEditorialRegistry.find(kind, name)
    val summary = editorial?.summary ?: overview.substringBefore(". ").trimEnd('.') + "."
    val relations = (editorial?.related.orEmpty() + related).distinctBy { it.kind to it.name }

    ShowroomScaffold {
        ShowroomPageHeader(
            title = name,
            kind = kind,
            category = catalog?.category ?: kind.label,
            summary = summary
        )

        ShowroomSection(title = "Overview", description = editorial?.overview ?: overview) {
            editorial?.let { ShowroomWhenToUse(use = it.use, avoid = it.avoid) }
        }

        editorial?.mainDemo?.let { demo ->
            ShowroomSection(
                title = "Try it",
                description = "This is the real ${kind.label.lowercase()}, rendered by the framework it documents."
            ) {
                ShowroomDemoCard(title = "Interactive demo", content = demo)
            }
        }

        if (editorial != null && editorial.useCases.isNotEmpty()) {
            ShowroomSection(
                title = "In a real system",
                description = "Complete scenarios you would ship, each with a working demo and the DSL behind it."
            ) {
                editorial.useCases.forEachIndexed { index, useCase -> ShowroomUseCaseCard(index = index + 1, useCase = useCase) }
            }
        }

        val shownVariations = if (editorial?.replacesVariations == true) editorial.variations else variations
        shownVariations?.let {
            ShowroomSection(
                title = "Examples and variations",
                description = "How each parameter changes the result.",
                content = it
            )
        }

        if (editorial?.replacesVariations != true) {
            ShowroomSection(title = "Code") {
                ShowroomDocCode(code = code, title = "Kotlin DSL")
            }
        }

        catalog?.takeIf { it.properties.isNotEmpty() }?.let { data ->
            ShowroomSection(
                title = "Properties",
                description = "Every parameter of the DSL function, with its type and default."
            ) {
                ShowroomPropertyTable(rows = data.properties)
            }
        }

        if (editorial != null && editorial.propertyGuide.isNotEmpty()) {
            ShowroomSection(
                title = "Every parameter in detail",
                description = "What each parameter accepts, with a live example and the code that produces it."
            ) {
                editorial.propertyGuide.forEach { ShowroomPropertyGuideCard(it) }
            }
        }

        if (editorial != null && editorial.schemas.isNotEmpty()) {
            ShowroomSection(
                title = "Schemas",
                description = "Types this ${kind.label.lowercase()} exposes beyond its own parameters, and how to build them."
            ) {
                editorial.schemas.forEach { schema ->
                    ShowroomSubheading(schema.name)
                    ShowroomParagraph(schema.description)
                    ShowroomPropertyTable(rows = schema.rows)
                }
            }
        }

        ShowroomSection(
            title = "Triggers fired",
            description = "The triggers that start the events you attach to this ${kind.label.lowercase()}."
        ) {
            ShowroomTriggers(wireName = showroomWireName(name), details = catalog?.triggers)
        }

        val callouts = editorial?.callouts.orEmpty() +
            listOfNotNull(catalog?.notes?.let { ShowroomCalloutContent(ShowroomCalloutKind.INFO, it) })
        if (callouts.isNotEmpty()) {
            ShowroomSection(title = "Good to know") {
                callouts.forEach { ShowroomCallout(kind = it.kind, text = it.text) }
            }
        }

        ShowroomSection(
            title = "Related",
            description = "Tiles and events that are usually used together with $name."
        ) {
            ShowroomRelatedCards(relations)
        }
    }
}

private val wireNameOverrides = mapOf(
    "SimpleText" to "Text",
    "ScrollColumnTile" to "ScrollColumn",
    "ScrollRowTile" to "ScrollRow",
    "ScrollPagerTile" to "ScrollPager",
)

private fun showroomWireName(name: String) = wireNameOverrides[name] ?: name
