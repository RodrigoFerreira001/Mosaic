package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import kotlinx.datetime.LocalDateTime
import dev.catbit.mosaic.core.data.schemas.event.events.data.EvaluateDataEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomProperty
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.data.batchAccessMode
import dev.catbit.mosaic.server.builder.data.fullAccessMode
import dev.catbit.mosaic.server.builder.data.inlineData
import dev.catbit.mosaic.server.builder.data.screenPlainData
import dev.catbit.mosaic.server.builder.data.singleAccessMode
import dev.catbit.mosaic.server.builder.data.tile
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.data.*
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.floatRange
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Slider
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Switch
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyBodySmall

private class Probe(val label: String, val expression: EvaluateDataEventSchema.Expression)

private val widthFull: dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope.() -> Unit = {
    size(width = fillHorizontally(), height = wrapVertically())
}

private fun TileSchemaBuilderScope.probeRows(prefix: String, probes: List<Probe>) {
    probes.forEachIndexed { index, probe ->
        SimpleText(
            id = "${prefix}_$index",
            text = "${probe.label}   →   not run",
            typography = typographyBodyMedium(),
            style = widthFull
        )
    }
}

private fun EventSchemaBuilderScope.runProbes(trigger: EventTrigger, prefix: String, probes: List<Probe>) {
    probes.forEachIndexed { index, probe ->
        EvaluateData(
            trigger = trigger,
            expression = probe.expression,
            events = {
                setText(EventTriggers.onSuccess(), "${prefix}_$index", "${probe.label}   →   true")
                setText(EventTriggers.onFailure(), "${prefix}_$index", "${probe.label}   →   false")
            }
        )
    }
}

private fun TileSchemaBuilderScope.hint(text: String) {
    SimpleText(
        text = text,
        typography = typographyBodySmall(),
        color = color(themeColorOnSurfaceVariant()),
        style = widthFull
    )
}

private fun operation(name: String, operand: String, description: String) =
    ShowroomProperty(name = name, type = operand, default = "", description = description)

private val operationHeaders = Triple("Operation", "Applies to", "True when")

private val stringProbes = listOf(
    Probe("isBlank()", incomingData().isBlank()),
    Probe("isNotBlank()", incomingData().isNotBlank()),
    Probe("isEqualsTo(\"admin\")", incomingData().isEqualsTo("admin")),
    Probe("equalsIgnoreCase(\"admin\")", incomingData().equalsIgnoreCase("admin")),
    Probe("isLengthBiggerThanOrEquals(8)", incomingData().isLengthBiggerThanOrEquals(8)),
    Probe("isLengthEqualsTo(5)", incomingData().isLengthEqualsTo(5)),
    Probe("containsSubstring(\"@\")", incomingData().containsSubstring("@")),
    Probe("startsWith(\"http\")", incomingData().startsWith("http")),
    Probe("endsWith(\".com\")", incomingData().endsWith(".com")),
    Probe("matchesRegex(\"^[0-9]{5}$\")", incomingData().matchesRegex("^[0-9]{5}$")),
)

private val sliderProbes = listOf(
    Probe("isBiggerThanOrEquals(50f)  (Float)", incomingData().isBiggerThanOrEquals(50f)),
    Probe("isSmallerThan(20f)  (Float)", incomingData().isSmallerThan(20f)),
    Probe("isEqualsTo(50f)  (Float)", incomingData().isEqualsTo(50f)),
    Probe("isBiggerThanOrEquals(50.0)  (Double)", incomingData().isBiggerThanOrEquals(50.0)),
    Probe("isBiggerThanOrEquals(50)  (Int)", incomingData().isBiggerThanOrEquals(50)),
    Probe("isBiggerThanOrEquals(50L)  (Long)", incomingData().isBiggerThanOrEquals(50L)),
)

private fun inlineValue(key: String, value: Any) = dataSourceData(inlineData(key to value), singleAccessMode(key))

private val inlineNumberProbes = listOf(
    Probe("42 -> isIntEven()", inlineValue("n", 42).isIntEven()),
    Probe("42 -> isIntOdd()", inlineValue("n", 42).isIntOdd()),
    Probe("42 -> isEqualsTo(42)  (Int)", inlineValue("n", 42).isEqualsTo(42)),
    Probe("42 -> isEqualsTo(42L)  (Long)", inlineValue("n", 42).isEqualsTo(42L)),
    Probe("42 -> isBiggerThan(40)  (Int)", inlineValue("n", 42).isBiggerThan(40)),
    Probe("2.5 -> isSmallerThan(3.0)  (Double)", inlineValue("d", 2.5).isSmallerThan(3.0)),
    Probe("2.5 -> isSmallerThan(3f)  (Float)", inlineValue("d", 2.5).isSmallerThan(3f)),
)

private val inlineUser = inlineData("name" to "Ana", "role" to "admin", "age" to 31, "active" to true)

private val mapProbes = listOf(
    Probe("isMapNotEmpty()", dataSourceData(inlineUser, fullAccessMode()).isMapNotEmpty()),
    Probe("isMapSizeEqualsTo(4)", dataSourceData(inlineUser, fullAccessMode()).isMapSizeEqualsTo(4)),
    Probe("isMapSizeBiggerThan(4)", dataSourceData(inlineUser, fullAccessMode()).isMapSizeBiggerThan(4)),
    Probe("containsKey(\"role\")", dataSourceData(inlineUser, fullAccessMode()).containsKey("role")),
    Probe("containsKey(\"email\")", dataSourceData(inlineUser, fullAccessMode()).containsKey("email")),
    Probe("containsValue(\"Ana\")", dataSourceData(inlineUser, fullAccessMode()).containsValue("Ana")),
    Probe("valueAtKeyEquals(\"role\", \"admin\")", dataSourceData(inlineUser, fullAccessMode()).valueAtKeyEquals("role", "admin")),
    Probe("valueAtKey(\"name\").isNotBlank()", dataSourceData(inlineUser, fullAccessMode()).valueAtKey("name").isNotBlank()),
    Probe("valueAtKey(\"age\").isBiggerThan(18)", dataSourceData(inlineUser, fullAccessMode()).valueAtKey("age").isBiggerThan(18)),
    Probe("valueAtKey(\"active\").isTrue()", dataSourceData(inlineUser, fullAccessMode()).valueAtKey("active").isTrue()),
    Probe("valueAtKey(\"email\").isNull()", dataSourceData(inlineUser, fullAccessMode()).valueAtKey("email").isNull()),
)

private val inlineTags = inlineData("tags" to listOf("kotlin", "compose", "sdui"))

private val listProbes = listOf(
    Probe("isListNotEmpty()", dataSourceData(inlineTags, singleAccessMode("tags")).isListNotEmpty()),
    Probe("isListSizeEqualsTo(3)", dataSourceData(inlineTags, singleAccessMode("tags")).isListSizeEqualsTo(3)),
    Probe("isListSizeBiggerThan(3)", dataSourceData(inlineTags, singleAccessMode("tags")).isListSizeBiggerThan(3)),
    Probe("listContains(\"compose\")", dataSourceData(inlineTags, singleAccessMode("tags")).listContains("compose")),
    Probe("listContainsAll(listOf(\"kotlin\", \"sdui\"))", dataSourceData(inlineTags, singleAccessMode("tags")).listContainsAll(listOf("kotlin", "sdui"))),
    Probe("listContainsAll(listOf(\"kotlin\", \"java\"))", dataSourceData(inlineTags, singleAccessMode("tags")).listContainsAll(listOf("kotlin", "java"))),
    Probe("listContainsAny(listOf(\"java\", \"sdui\"))", dataSourceData(inlineTags, singleAccessMode("tags")).listContainsAny(listOf("java", "sdui"))),
)

private val dateProbes = listOf(
    Probe("\"2026-12-12T10:00:00\" -> isWeekend()", inlineValue("when", "2026-12-12T10:00:00").isWeekend()),
    Probe("\"2026-12-14T10:00:00\" -> isWeekday()", inlineValue("when", "2026-12-14T10:00:00").isWeekday()),
    Probe("\"2026-12-14T10:00:00\" -> isWeekend()", inlineValue("when", "2026-12-14T10:00:00").isWeekend()),
    Probe("\"2026-12-14T10:00:00\" -> isBefore(2026-12-15T00:00)", inlineValue("when", "2026-12-14T10:00:00").isBefore(LocalDateTime(2026, 12, 15, 0, 0))),
    Probe("\"2026-12-14T10:00:00\" -> isAfter(2026-12-15T00:00)", inlineValue("when", "2026-12-14T10:00:00").isAfter(LocalDateTime(2026, 12, 15, 0, 0))),
    Probe("\"tomorrow\" -> isWeekday()", inlineValue("when", "tomorrow").isWeekday()),
)

internal fun evaluateDataGuide() = listOf(
    expressionGuide(),
    incomingDataGuide(),
    dataSourcesGuide(),
    accessModesGuide(),
    stringOperationsGuide(),
    numberOperationsGuide(),
    booleanAndNullGuide(),
    mapOperationsGuide(),
    listOperationsGuide(),
    dateOperationsGuide(),
    combinatorsGuide(),
    branchesGuide(),
)

private fun expressionGuide() = ShowroomPropertyGuide(
    name = "expression",
    signature = "Expression · required",
    description = "The question. An expression is a tree: the leaves compare one value with something, and and, or and not combine leaves into bigger questions. " +
        "It is evaluated when the event runs, left to right, and stops early as soon as the answer is known (the right side of an and is skipped when the left is false, and of an or when the left is true).",
    points = listOf(
        "A leaf is built from a value and an operation: incomingData().isNotBlank().",
        "Two leaves joined: leaf1 and leaf2, or leaf1 or leaf2. Both are infix functions, so they read like the sentence they mean.",
        "Negation wraps an expression: not(leaf). It has no infix form.",
        "and and or have the same precedence and group from the left. Use parentheses whenever you mix them.",
    ),
    demo = {
        Slider(
            id = "eg_expr_slider",
            value = 50f,
            valueRange = floatRange(0f, 100f),
            style = widthFull,
            events = {
                EvaluateData(
                    trigger = EventTriggers.onValueChanged(),
                    expression = incomingData().isBiggerThanOrEquals(20f) and incomingData().isSmallerThan(80f),
                    events = {
                        setText(EventTriggers.onSuccess(), "eg_expr_line", "Inside the range 20 to 79: onSuccess")
                        setText(EventTriggers.onFailure(), "eg_expr_line", "Outside the range: onFailure")
                    }
                )
            }
        )
        SimpleText(id = "eg_expr_line", text = "Move the slider across 20 and 80", typography = typographyBodyMedium(), style = widthFull)
    },
    code = """
        Slider(
            value = 50f,
            valueRange = floatRange(0f, 100f),
            events = {
                EvaluateData(
                    trigger = EventTriggers.onValueChanged(),
                    expression = incomingData().isBiggerThanOrEquals(20f) and incomingData().isSmallerThan(80f),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onSuccess(),
                            updates = { update("line", inlineTileUpdateData("text" to "Inside the range")) }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onFailure(),
                            updates = { update("line", inlineTileUpdateData("text" to "Outside the range")) }
                        )
                    }
                )
            }
        )
    """.trimIndent()
)

private fun incomingDataGuide() = ShowroomPropertyGuide(
    name = "incomingData()",
    signature = "Value · the payload of the event that ran before",
    description = "Reads the data the parent event or the tile trigger handed over. What it holds depends on who fired the trigger, and the type decides which operations can be true.",
    points = listOf(
        "A Button onClick carries nothing: incomingData is null.",
        "A TextField onTextChanged carries the whole text as a String, including the empty string.",
        "A Slider onValueChanged carries a Float.",
        "After EvaluateData itself, both onSuccess and onFailure forward the same incomingData, so a chain of checks can keep reading it.",
    ),
    demo = {
        Button(
            id = "eg_in_button",
            text = "Tap me",
            buttonType = filledTonalButton(),
            events = {
                EvaluateData(
                    trigger = EventTriggers.onClick(),
                    expression = incomingData().isNull(),
                    events = {
                        setText(EventTriggers.onSuccess(), "eg_in_button_line", "onClick: incomingData is null")
                        setText(EventTriggers.onFailure(), "eg_in_button_line", "onClick: incomingData is not null")
                    }
                )
            }
        )
        SimpleText(id = "eg_in_button_line", text = "onClick: not run yet", typography = typographyBodyMedium(), style = widthFull)
        TextField(
            id = "eg_in_field",
            label = "Type, then clear the field",
            style = widthFull,
            events = {
                EvaluateData(
                    trigger = EventTriggers.onTextChanged(),
                    expression = incomingData().isNotNull(),
                    events = {
                        setText(EventTriggers.onSuccess(), "eg_in_field_line", "onTextChanged: incomingData is a String, even when empty")
                        setText(EventTriggers.onFailure(), "eg_in_field_line", "onTextChanged: incomingData is null")
                    }
                )
            }
        )
        SimpleText(id = "eg_in_field_line", text = "onTextChanged: not run yet", typography = typographyBodyMedium(), style = widthFull)
    },
    code = """
        Button(
            text = "Tap me",
            events = {
                EvaluateData(
                    trigger = EventTriggers.onClick(),
                    expression = incomingData().isNull(),
                    events = { /* onSuccess: a tap carries no data */ }
                )
            }
        )
        TextField(
            label = "Type, then clear the field",
            events = {
                EvaluateData(
                    trigger = EventTriggers.onTextChanged(),
                    expression = incomingData().isNotNull(),
                    events = { /* onSuccess: the text, even empty */ }
                )
            }
        )
    """.trimIndent()
)

private val sourcesReference = listOf(
    operation("inlineData(\"k\" to v, ...)", "Literal map", "A map written in the event itself. Nothing is stored. Entries whose value is null are left out when read in full."),
    operation("screenPlainData()", "Screen memory", "Flat key and value store tied to the current screen. Cleared when the screen is left."),
    operation("screenSegmentedData(segmentId)", "Screen memory, grouped", "Same, separated into named segments so unrelated flows do not share keys."),
    operation("applicationPlainData()", "App memory", "Flat store shared by every screen until the app process ends. Not persisted."),
    operation("applicationSegmentedData(segmentId)", "App memory, grouped", "App-wide, grouped by segment. Not persisted."),
    operation("plainDataBase()", "Local database", "Flat store kept in the local database. Survives restarts."),
    operation("segmentedDataBase(segmentId)", "Local database, grouped", "Database store under a segment. Read with the same segmentId used to write."),
    operation("screenNavigationData()", "Navigation arguments", "Read only. The arguments the screen received through Navigate."),
    operation("tile(tileId, dataKey)", "A tile's value", "Read only. Asks the tile on screen for its current value, such as a TextField text. A tile with no value yields null."),
)

private fun dataSourcesGuide() = ShowroomPropertyGuide(
    name = "dataSourceData(dataSource, accessMode)",
    signature = "Value · read from a store when the event runs",
    description = "Instead of the incomingData, the leaf reads a value from a data source. The dataSource says where to look, the accessMode (next card) says how much to take. " +
        "This is how a button can validate fields that were typed earlier, or check a flag stored by another event, without any data passing through the chain.",
    points = listOf(
        "The read happens at the moment the event runs, so it sees the latest value.",
        "Reading a key that was never written gives null. The operation then answers false, except isNull(), which answers true.",
    ),
    reference = sourcesReference,
    referenceHeaders = Triple("Source", "Where it lives", "Behavior"),
    demo = {
        TextField(id = "eg_src_field", label = "Name", style = widthFull)
        FlowRow(style = widthFull, horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
            Button(
                text = "Check the field",
                buttonType = filledTonalButton(),
                events = {
                    EvaluateData(
                        trigger = EventTriggers.onClick(),
                        expression = dataSourceData(tile("eg_src_field", "value"), singleAccessMode("value")).isNotBlank(),
                        events = {
                            setText(EventTriggers.onSuccess(), "eg_src_line", "tile(...): the field has text")
                            setText(EventTriggers.onFailure(), "eg_src_line", "tile(...): the field is empty or blank")
                        }
                    )
                }
            )
            Button(
                text = "Save a flag",
                buttonType = textButton(),
                events = {
                    UpdateData(
                        trigger = EventTriggers.onClick(),
                        updates = { update(screenPlainData(), inlineUpdateData("eg_flag" to true)) }
                    )
                }
            )
            Button(
                text = "Check the flag",
                buttonType = filledTonalButton(),
                events = {
                    EvaluateData(
                        trigger = EventTriggers.onClick(),
                        expression = dataSourceData(screenPlainData(), singleAccessMode("eg_flag")).isTrue(),
                        events = {
                            setText(EventTriggers.onSuccess(), "eg_src_line", "screenPlainData(): flag is true")
                            setText(EventTriggers.onFailure(), "eg_src_line", "screenPlainData(): flag was never saved")
                        }
                    )
                }
            )
            Button(
                text = "Clear the flag",
                buttonType = textButton(),
                events = {
                    UpdateData(
                        trigger = EventTriggers.onClick(),
                        updates = { update(screenPlainData(), explicitNullUpdateData("eg_flag")) }
                    )
                }
            )
        }
        SimpleText(id = "eg_src_line", text = "Nothing checked yet", typography = typographyBodyMedium(), style = widthFull)
    },
    code = """
        TextField(id = "name", label = "Name")
        Button(
            text = "Check the field",
            events = {
                EvaluateData(
                    trigger = EventTriggers.onClick(),
                    expression = dataSourceData(tile("name", "value"), singleAccessMode("value")).isNotBlank(),
                    events = { /* onSuccess / onFailure */ }
                )
            }
        )
        Button(
            text = "Save a flag",
            events = {
                UpdateData(
                    trigger = EventTriggers.onClick(),
                    updates = { update(screenPlainData(), inlineUpdateData("flag" to true)) }
                )
            }
        )
        Button(
            text = "Check the flag",
            events = {
                EvaluateData(
                    trigger = EventTriggers.onClick(),
                    expression = dataSourceData(screenPlainData(), singleAccessMode("flag")).isTrue(),
                    events = { /* onSuccess / onFailure */ }
                )
            }
        )
    """.trimIndent()
)

private val accessReference = listOf(
    operation("singleAccessMode(dataId)", "One key", "The value stored under dataId. A key that was never written reads as null and does not fail the event."),
    operation("fullAccessMode()", "Every key", "A Map of everything in the source. For a tile source it is a map with the single entry of that tile. Use it with the map operations."),
    operation("batchAccessMode(dataIds)", "Several keys", "A Map with only the listed keys. Keys without a value are left out of the map."),
    operation("batchAccessMode(dataIds, unwrapValuesToList = true)", "Several keys", "A List of the values found, instead of a Map, in the order of the map."),
)

private val accessProbes = listOf(
    Probe("single(\"role\").isEqualsTo(\"admin\")", dataSourceData(inlineUser, singleAccessMode("role")).isEqualsTo("admin")),
    Probe("single(\"email\").isNull()", dataSourceData(inlineUser, singleAccessMode("email")).isNull()),
    Probe("full().isMapSizeEqualsTo(4)", dataSourceData(inlineUser, fullAccessMode()).isMapSizeEqualsTo(4)),
    Probe("batch([\"name\", \"role\"]).isMapSizeEqualsTo(2)", dataSourceData(inlineUser, batchAccessMode(listOf("name", "role"))).isMapSizeEqualsTo(2)),
    Probe("batch([\"name\", \"email\"]).isMapSizeEqualsTo(2)", dataSourceData(inlineUser, batchAccessMode(listOf("name", "email"))).isMapSizeEqualsTo(2)),
    Probe("batch([\"name\", \"role\"], unwrap).isListSizeEqualsTo(2)", dataSourceData(inlineUser, batchAccessMode(listOf("name", "role"), unwrapValuesToList = true)).isListSizeEqualsTo(2)),
)

private fun accessModesGuide() = ShowroomPropertyGuide(
    name = "accessMode",
    signature = "AccessModeSchema · required with dataSourceData",
    description = "How much of the data source the leaf takes, and therefore the type the operation will see: single gives the raw value, full and batch give a Map, and batch with unwrapValuesToList gives a List. " +
        "Choose it so the operation matches the type, because a mismatch is false.",
    reference = accessReference,
    referenceHeaders = Triple("Mode", "Reads", "What the operation receives"),
    demo = {
        Button(
            text = "Evaluate",
            buttonType = filledTonalButton(),
            events = {
                runProbes(
                    EventTriggers.onClick(), "eg_acc",
                    accessProbes
                )
            }
        )
        probeRows("eg_acc", accessProbes)
                hint("The source is inlineData(\"name\" to \"Ana\", \"role\" to \"admin\", \"age\" to 31, \"active\" to true).")
    },
    code = """
        val user = inlineData("name" to "Ana", "role" to "admin", "age" to 31, "active" to true)

        dataSourceData(user, singleAccessMode("role")).isEqualsTo("admin")
        dataSourceData(user, singleAccessMode("email")).isNull()
        dataSourceData(user, fullAccessMode()).isMapSizeEqualsTo(4)
        dataSourceData(user, batchAccessMode(listOf("name", "role"))).isMapSizeEqualsTo(2)
        dataSourceData(user, batchAccessMode(listOf("name", "email"))).isMapSizeEqualsTo(2)
        dataSourceData(user, batchAccessMode(listOf("name", "role"), unwrapValuesToList = true)).isListSizeEqualsTo(2)
    """.trimIndent()
)

private val stringReference = listOf(
    operation("isBlank()", "String", "Empty, or only spaces and line breaks."),
    operation("isNotBlank()", "String", "Has at least one visible character."),
    operation("isEqualsTo(target: String)", "String", "Exactly equal to target, upper and lower case matter."),
    operation("equalsIgnoreCase(target)", "String", "Equal to target ignoring case."),
    operation("isLengthEqualsTo(n)", "String", "Number of characters equals n."),
    operation("isLengthBiggerThan(n)", "String", "More characters than n."),
    operation("isLengthBiggerThanOrEquals(n)", "String", "At least n characters."),
    operation("isLengthSmallerThan(n)", "String", "Fewer characters than n."),
    operation("isLengthSmallerThanOrEquals(n)", "String", "At most n characters."),
    operation("containsSubstring(substring)", "String", "The text has substring anywhere, case sensitive."),
    operation("startsWith(prefix)", "String", "The text begins with prefix."),
    operation("endsWith(suffix)", "String", "The text ends with suffix."),
    operation("matchesRegex(regex)", "String", "The whole text matches the regular expression. Add ^ and $ for clarity, partial matches are not enough."),
)

private fun stringOperationsGuide() = ShowroomPropertyGuide(
    name = "String operations",
    signature = "13 operations · the value must be a String",
    description = "The family for validating text fields. Every operation answers false when the value is not a String, including null, so check emptiness first and give it its own message. " +
        "Type in the field below to see every operation answer at once.",
    reference = stringReference,
    referenceHeaders = operationHeaders,
    demo = {
        TextField(
            id = "eg_str_field",
            label = "Try: admin, ADMIN, a@b.com, https://x.com, 12345, or leave it empty",
            style = widthFull,
            events = { runProbes(EventTriggers.onTextChanged(), "eg_str", stringProbes) }
        )
        probeRows("eg_str", stringProbes)
    },
    code = """
        TextField(
            label = "Email",
            events = {
                EvaluateData(
                    trigger = EventTriggers.onTextChanged(),
                    expression = incomingData().isBlank(),
                    events = { /* onSuccess: ask for an email */ }
                )
                EvaluateData(
                    trigger = EventTriggers.onTextChanged(),
                    expression = incomingData().isNotBlank() and incomingData().containsSubstring("@") and incomingData().endsWith(".com"),
                    events = { /* onSuccess: looks valid */ }
                )
            }
        )
    """.trimIndent()
)

private val numberReference = listOf(
    operation("isEqualsTo(target)", "Int, Long, Float, Double", "Equal to target. The overload is chosen by the type of target: 50 is Int, 50L is Long, 50f is Float, 50.0 is Double."),
    operation("isBiggerThan(target)", "Int, Long, Float, Double", "Strictly greater than target."),
    operation("isBiggerThanOrEquals(target)", "Int, Long, Float, Double", "Greater than or equal to target."),
    operation("isSmallerThan(target)", "Int, Long, Float, Double", "Strictly less than target."),
    operation("isSmallerThanOrEquals(target)", "Int, Long, Float, Double", "Less than or equal to target."),
    operation("isIntEven()", "Int", "An even Int. Only Int has even and odd."),
    operation("isIntOdd()", "Int", "An odd Int."),
)

private fun numberOperationsGuide() = ShowroomPropertyGuide(
    name = "Number operations",
    signature = "Int, Long, Float, Double · the type of the value must match exactly",
    description = "The comparisons come in four numeric flavors that look identical in code, and the runtime type of the value decides which one can be true. " +
        "A Slider gives a Float, so only the Float versions answer; comparing it with an Int target is false even when the numbers look equal. This is the most common reason for a comparison that never succeeds.",
    points = listOf(
        "Pick the target type to match the source: 50f for a slider, 50 for an Int.",
        "Text fields give Strings. There is no conversion, so typing 42 into a TextField never satisfies a numeric comparison.",
    ),
    reference = numberReference,
    referenceHeaders = operationHeaders,
    demo = {
        Slider(
            id = "eg_num_slider",
            value = 50f,
            valueRange = floatRange(0f, 100f),
            style = widthFull,
            events = { runProbes(EventTriggers.onValueChanged(), "eg_num", sliderProbes) }
        )
        probeRows("eg_num", sliderProbes)
        Button(
            text = "Evaluate fixed values",
            buttonType = filledTonalButton(),
            events = { runProbes(EventTriggers.onClick(), "eg_numi", inlineNumberProbes) }
        )
        probeRows("eg_numi", inlineNumberProbes)
        hint("The second list reads numbers written in the event itself with inlineData, so it shows the type each arrives as: a whole number is an Int and a decimal is a Double, which is why the Long and Float comparisons are false.")
    },
    code = """
        Slider(
            value = 50f,
            valueRange = floatRange(0f, 100f),
            events = {
                EvaluateData(
                    trigger = EventTriggers.onValueChanged(),
                    expression = incomingData().isBiggerThanOrEquals(50f),
                    events = { /* true for the Float target */ }
                )
                EvaluateData(
                    trigger = EventTriggers.onValueChanged(),
                    expression = incomingData().isBiggerThanOrEquals(50),
                    events = { /* never true: the value is a Float, the target is an Int */ }
                )
            }
        )
    """.trimIndent()
)

private val boolProbes = listOf(
    Probe("isTrue()", dataSourceData(screenPlainData(), singleAccessMode("eg_bool")).isTrue()),
    Probe("isFalse()", dataSourceData(screenPlainData(), singleAccessMode("eg_bool")).isFalse()),
    Probe("isNull()", dataSourceData(screenPlainData(), singleAccessMode("eg_bool")).isNull()),
    Probe("isNotNull()", dataSourceData(screenPlainData(), singleAccessMode("eg_bool")).isNotNull()),
)

private fun booleanAndNullGuide() = ShowroomPropertyGuide(
    name = "Boolean and null operations",
    signature = "isTrue() · isFalse() · isNull() · isNotNull()",
    description = "isTrue and isFalse apply only to a real Boolean, so a missing flag is neither: isTrue is false and isFalse is false too. " +
        "That makes the gate pattern safe, because a flag that was never set does not count as accepted. isNull and isNotNull are the only operations that can answer true for a missing value, which is how you detect a key that was never written or a tile with no value.",
    points = listOf(
        "isTrue: the value is the Boolean true. isFalse: the value is the Boolean false, not merely absent.",
        "isNull: no value at all. isNotNull: any value, including an empty string.",
        "A TextField with no text is null when read through tile(...), and an empty String when it arrives as incomingData.",
    ),
    demo = {
        Switch(
            id = "eg_bool_switch",
            events = {
                UpdateData(trigger = EventTriggers.onCheck(), updates = { update(screenPlainData(), inlineUpdateData("eg_bool" to true)) })
                UpdateData(trigger = EventTriggers.onUncheck(), updates = { update(screenPlainData(), inlineUpdateData("eg_bool" to false)) })
            }
        )
        FlowRow(style = widthFull, horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
            Button(
                text = "Evaluate",
                buttonType = filledTonalButton(),
                events = {
                    runProbes(EventTriggers.onClick(), "eg_bool", boolProbes)
                }
            )
        }
        probeRows("eg_bool", boolProbes)
        hint("Evaluate before touching the switch: the flag was never written, so isTrue and isFalse are both false and only isNull is true. Then toggle the switch and evaluate again.")
    },
    code = """
        Switch(
            events = {
                UpdateData(
                    trigger = EventTriggers.onCheck(),
                    updates = { update(screenPlainData(), inlineUpdateData("accepted" to true)) }
                )
                UpdateData(
                    trigger = EventTriggers.onUncheck(),
                    updates = { update(screenPlainData(), inlineUpdateData("accepted" to false)) }
                )
            }
        )
        EvaluateData(
            trigger = EventTriggers.onClick(),
            expression = dataSourceData(screenPlainData(), singleAccessMode("accepted")).isTrue(),
            events = { /* onSuccess: go on, onFailure: the flag is false or was never written */ }
        )
        EvaluateData(
            trigger = EventTriggers.onClick(),
            expression = dataSourceData(screenPlainData(), singleAccessMode("accepted")).isNull(),
            events = { /* onSuccess: the switch was never touched */ }
        )
    """.trimIndent()
)

private val mapReference = listOf(
    operation("isMapEmpty()", "Map", "The map has no entries."),
    operation("isMapNotEmpty()", "Map", "The map has at least one entry."),
    operation("isMapSizeEqualsTo(size)", "Map", "Exactly size entries."),
    operation("isMapSizeBiggerThan(size)", "Map", "More than size entries."),
    operation("isMapSizeBiggerThanOrEquals(size)", "Map", "At least size entries."),
    operation("isMapSizeSmallerThan(size)", "Map", "Fewer than size entries."),
    operation("isMapSizeSmallerThanOrEquals(size)", "Map", "At most size entries."),
    operation("containsKey(key)", "Map", "The map has an entry named key, even if its value is empty."),
    operation("containsValue(value)", "Map", "Some entry has exactly this value."),
    operation("valueAtKeyEquals(key, value)", "Map", "The entry at key equals value. Compared with equals, so the types must agree."),
    operation("valueAtKey(key).<operation>()", "Map", "Focuses one entry and applies any string, number, boolean, null or date operation to it. The key being absent makes the answer false, except isNull() which is the way to test for absence."),
)

private fun mapOperationsGuide() = ShowroomPropertyGuide(
    name = "Map operations",
    signature = "Map · reading with fullAccessMode or batchAccessMode",
    description = "Validate a whole record at once. A map arrives when you read a source in full or in batch, so it is how you validate several fields of a form in one expression: " +
        "valueAtKey(\"email\").matchesRegex(...) and valueAtKey(\"name\").isNotBlank(). valueAtKey is the bridge between the map operations and every other family.",
    reference = mapReference,
    referenceHeaders = operationHeaders,
    demo = {
        Button(
            text = "Evaluate",
            buttonType = filledTonalButton(),
            events = { runProbes(EventTriggers.onClick(), "eg_map", mapProbes) }
        )
        probeRows("eg_map", mapProbes)
        hint("The record is inlineData(\"name\" to \"Ana\", \"role\" to \"admin\", \"age\" to 31, \"active\" to true).")
    },
    code = """
        val user = inlineData("name" to "Ana", "role" to "admin", "age" to 31, "active" to true)

        dataSourceData(user, fullAccessMode()).containsKey("role")
        dataSourceData(user, fullAccessMode()).valueAtKeyEquals("role", "admin")
        dataSourceData(user, fullAccessMode()).valueAtKey("age").isBiggerThan(18)
        dataSourceData(user, fullAccessMode()).valueAtKey("email").isNull()

        EvaluateData(
            trigger = EventTriggers.onClick(),
            expression = dataSourceData(user, fullAccessMode()).valueAtKey("name").isNotBlank() and
                dataSourceData(user, fullAccessMode()).valueAtKey("age").isBiggerThan(18),
            events = { /* onSuccess: the record is valid */ }
        )
    """.trimIndent()
)

private val listReference = listOf(
    operation("isListEmpty()", "List", "No elements."),
    operation("isListNotEmpty()", "List", "At least one element."),
    operation("isListSizeEqualsTo(size)", "List", "Exactly size elements."),
    operation("isListSizeBiggerThan(size)", "List", "More than size elements."),
    operation("isListSizeBiggerThanOrEquals(size)", "List", "At least size elements."),
    operation("isListSizeSmallerThan(size)", "List", "Fewer than size elements."),
    operation("isListSizeSmallerThanOrEquals(size)", "List", "At most size elements."),
    operation("listContains(value)", "List", "The list holds value."),
    operation("listContainsAll(items)", "List", "Every item of items is in the list."),
    operation("listContainsAny(items)", "List", "At least one item of items is in the list."),
    operation("inList(list)", "Any value", "The reverse question: the value itself is one of list. Works on a String, a number or any other value, not only on lists."),
)

private fun listOperationsGuide() = ShowroomPropertyGuide(
    name = "List operations",
    signature = "List · and inList for any value",
    description = "listContains, listContainsAll and listContainsAny test a list value, such as the result of reading several keys unwrapped. " +
        "inList is the one that works the other way around and is the most useful in forms: does this value belong to a fixed set, for instance a role or a country code.",
    reference = listReference,
    referenceHeaders = operationHeaders,
    demo = {
        Button(
            text = "Evaluate the tags list",
            buttonType = filledTonalButton(),
            events = { runProbes(EventTriggers.onClick(), "eg_list", listProbes) }
        )
        probeRows("eg_list", listProbes)
        hint("The list is inlineData(\"tags\" to listOf(\"kotlin\", \"compose\", \"sdui\")), read with singleAccessMode(\"tags\").")
        TextField(
            id = "eg_in_list",
            label = "Role: type admin, editor or viewer",
            style = widthFull,
            events = {
                EvaluateData(
                    trigger = EventTriggers.onTextChanged(),
                    expression = incomingData().inList(listOf("admin", "editor", "viewer")),
                    events = {
                        setText(EventTriggers.onSuccess(), "eg_in_list_line", "inList: a known role")
                        setText(EventTriggers.onFailure(), "eg_in_list_line", "inList: not one of admin, editor, viewer")
                    }
                )
            }
        )
        SimpleText(id = "eg_in_list_line", text = "inList: type a role", typography = typographyBodyMedium(), style = widthFull)
    },
    code = """
        val tags = inlineData("tags" to listOf("kotlin", "compose", "sdui"))

        dataSourceData(tags, singleAccessMode("tags")).listContains("compose")
        dataSourceData(tags, singleAccessMode("tags")).listContainsAll(listOf("kotlin", "sdui"))
        dataSourceData(tags, singleAccessMode("tags")).listContainsAny(listOf("java", "sdui"))

        TextField(
            label = "Role",
            events = {
                EvaluateData(
                    trigger = EventTriggers.onTextChanged(),
                    expression = incomingData().inList(listOf("admin", "editor", "viewer")),
                    events = { /* onSuccess: a known role */ }
                )
            }
        )
    """.trimIndent()
)

private val dateReference = listOf(
    operation("isEqualTo(dateTime)", "LocalDateTime", "The same instant as dateTime."),
    operation("isBefore(dateTime)", "LocalDateTime", "Earlier than dateTime."),
    operation("isAfter(dateTime)", "LocalDateTime", "Later than dateTime."),
    operation("isWeekend()", "LocalDateTime", "Falls on a Saturday or Sunday."),
    operation("isWeekday()", "LocalDateTime", "Falls from Monday to Friday."),
)

private fun dateOperationsGuide() = ShowroomPropertyGuide(
    name = "Date and time operations",
    signature = "kotlinx LocalDateTime · the value is a LocalDateTime or an ISO-8601 local date-time string",
    description = "These operations compare a date and time. The value can be a LocalDateTime or an ISO-8601 local date-time string such as 2026-12-14T10:30:00, which is what JSON and the date and time pickers produce, so a date read from a data source works as it is. " +
        "Text that is not an ISO local date-time, a null and any other type answer false, and nothing throws. The dateTime you compare against is a LocalDateTime written on the server.",
    reference = dateReference,
    referenceHeaders = operationHeaders,
    demo = {
        Button(
            text = "Evaluate dates",
            buttonType = filledTonalButton(),
            events = { runProbes(EventTriggers.onClick(), "eg_date", dateProbes) }
        )
        probeRows("eg_date", dateProbes)
        hint("2026-12-12 is a Saturday and 2026-12-14 is a Monday. The last probe is not a date, so it answers false.")
    },
    code = """
        EvaluateData(
            trigger = EventTriggers.onClick(),
            expression = dataSourceData(inlineData("when" to "2026-12-12T10:00:00"), singleAccessMode("when")).isWeekend(),
            events = { /* onSuccess: 2026-12-12 is a Saturday */ }
        )
        EvaluateData(
            trigger = EventTriggers.onClick(),
            expression = dataSourceData(inlineData("when" to "2026-12-14T10:00:00"), singleAccessMode("when"))
                .isBefore(LocalDateTime(2026, 12, 15, 0, 0)),
            events = { /* onSuccess: earlier than the 15th */ }
        )
    """.trimIndent()
)

private fun combinatorsGuide() = ShowroomPropertyGuide(
    name = "and, or, not",
    signature = "Expression and Expression · Expression or Expression · not(Expression)",
    description = "Combine leaves into one question. and needs both true and or needs one, and both are infix, so they read left to right. not flips an expression and is a normal function call. " +
        "The same combinators are available in the prefix style too: write them as calls when a long chain reads better with parentheses. Always parenthesize when you mix and with or, because they have the same precedence.",
    points = listOf(
        "Password rule: at least 8 characters, and not blank, and with a digit: three leaves with and.",
        "A discounted fare: smaller than 12 or bigger than or equal to 65.",
        "A name is valid when it is not blank and not too long: isNotBlank() and not(isLengthBiggerThan(20)).",
    ),
    demo = {
        TextField(
            id = "eg_comb_field",
            label = "Password: 8+ characters with a digit",
            style = widthFull,
            events = {
                EvaluateData(
                    trigger = EventTriggers.onTextChanged(),
                    expression = incomingData().isBlank(),
                    events = {
                        setText(EventTriggers.onSuccess(), "eg_comb_line", "Enter a password")
                        EvaluateData(
                            trigger = EventTriggers.onFailure(),
                            expression = incomingData().isLengthBiggerThanOrEquals(8) and incomingData().matchesRegex(".*[0-9].*"),
                            events = {
                                setText(EventTriggers.onSuccess(), "eg_comb_line", "Strong enough: both rules hold")
                                EvaluateData(
                                    trigger = EventTriggers.onFailure(),
                                    expression = not(incomingData().isLengthBiggerThanOrEquals(8)),
                                    events = {
                                        setText(EventTriggers.onSuccess(), "eg_comb_line", "Too short: use at least 8 characters")
                                        setText(EventTriggers.onFailure(), "eg_comb_line", "Add a digit")
                                    }
                                )
                            }
                        )
                    }
                )
            }
        )
        SimpleText(id = "eg_comb_line", text = "Enter a password", typography = typographyBodyMedium(), style = widthFull)
    },
    code = """
        TextField(
            label = "Password",
            events = {
                EvaluateData(
                    trigger = EventTriggers.onTextChanged(),
                    expression = incomingData().isBlank(),
                    events = {
                        UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("line", inlineTileUpdateData("text" to "Enter a password")) })
                        EvaluateData(
                            trigger = EventTriggers.onFailure(),
                            expression = incomingData().isLengthBiggerThanOrEquals(8) and incomingData().matchesRegex(".*[0-9].*"),
                            events = {
                                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("line", inlineTileUpdateData("text" to "Strong enough")) })
                                EvaluateData(
                                    trigger = EventTriggers.onFailure(),
                                    expression = not(incomingData().isLengthBiggerThanOrEquals(8)),
                                    events = { /* too short, otherwise add a digit */ }
                                )
                            }
                        )
                    }
                )
            }
        )
    """.trimIndent()
)

private fun branchesGuide() = ShowroomPropertyGuide(
    name = "trigger, events, id",
    signature = "EventTrigger · required · events and id optional",
    description = "trigger decides when the evaluation runs: any trigger works, from onClick to onTextChanged, and onSuccess or onFailure of a previous event. " +
        "events are the children: those declared with onSuccess run when the expression is true and those declared with onFailure run when it is false, and both receive the same incomingData. " +
        "The id is only needed to cancel or reference the event, and defaults to a random one.",
    points = listOf(
        "Children are chained by their own trigger, so one EvaluateData can have several onSuccess children and several onFailure children.",
        "If evaluating throws, onFailure runs with the exception as its data instead of the incomingData.",
    ),
    demo = {
        TextField(
            id = "eg_br_field",
            label = "Type anything, then clear it",
            style = widthFull,
            events = {
                EvaluateData(
                    trigger = EventTriggers.onTextChanged(),
                    expression = incomingData().isNotBlank(),
                    events = {
                        setTextFromIncoming(EventTriggers.onSuccess(), "eg_br_line", "onSuccess forwarded: <||>")
                        setTextFromIncoming(EventTriggers.onFailure(), "eg_br_line", "onFailure forwarded: '<||>'")
                    }
                )
            }
        )
        SimpleText(id = "eg_br_line", text = "Type to see the forwarded value", typography = typographyBodyMedium(), style = widthFull)
    },
    code = """
        TextField(
            label = "Type anything, then clear it",
            events = {
                EvaluateData(
                    trigger = EventTriggers.onTextChanged(),
                    expression = incomingData().isNotBlank(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onSuccess(),
                            updates = { update("line", mappedIncomingTileUpdateData("text" to "onSuccess forwarded: <||>")) }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onFailure(),
                            updates = { update("line", mappedIncomingTileUpdateData("text" to "onFailure forwarded: '<||>'")) }
                        )
                    }
                )
            }
        )
    """.trimIndent()
)
