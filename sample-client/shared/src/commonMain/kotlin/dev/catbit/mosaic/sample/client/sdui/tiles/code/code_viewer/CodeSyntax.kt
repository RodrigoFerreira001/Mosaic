package dev.catbit.mosaic.sample.client.sdui.tiles.code.code_viewer

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import dev.catbit.mosaic.sample.core.schemas.tiles.code.CodeViewerTileSchema

internal class CodePalette(
    val text: Color,
    val keyword: Color,
    val string: Color,
    val number: Color,
    val comment: Color,
    val call: Color,
    val type: Color,
    val punctuation: Color,
)

private val KEYWORDS = setOf(
    "val", "var", "fun", "class", "object", "interface", "data", "sealed", "enum", "internal", "private", "public",
    "override", "suspend", "return", "if", "else", "when", "for", "while", "in", "is", "as", "import", "package",
    "true", "false", "null", "this", "it", "by", "typealias", "const", "abstract", "open", "companion", "init",
    "try", "catch", "throw", "break", "continue", "plugins", "dependencies", "implementation", "api", "export"
)

private val SHELL_KEYWORDS = setOf("cd", "export", "git", "make", "if", "then", "fi", "echo")

internal fun highlight(code: String, language: CodeViewerTileSchema.Language, palette: CodePalette): AnnotatedString {
    val hashComments = language == CodeViewerTileSchema.Language.SHELL || language == CodeViewerTileSchema.Language.TOML
    val keywords = if (language == CodeViewerTileSchema.Language.SHELL) SHELL_KEYWORDS else KEYWORDS
    val plain = language == CodeViewerTileSchema.Language.DEFAULT
    return buildAnnotatedString {
        var i = 0
        fun emit(text: String, color: Color, weight: FontWeight? = null, italic: Boolean = false) {
            withStyle(
                SpanStyle(
                    color = color,
                    fontWeight = weight,
                    fontStyle = if (italic) FontStyle.Italic else null
                )
            ) { append(text) }
        }
        while (i < code.length) {
            val c = code[i]
            when {
                plain -> {
                    emit(code.substring(i), palette.text)
                    i = code.length
                }
                !hashComments && code.startsWith("//", i) || hashComments && c == '#' && (i == 0 || code[i - 1].isWhitespace()) -> {
                    val end = code.indexOf('\n', i).let { if (it < 0) code.length else it }
                    emit(code.substring(i, end), palette.comment, italic = true)
                    i = end
                }
                c == '"' -> {
                    var j = i + 1
                    while (j < code.length && code[j] != '"' && code[j] != '\n') {
                        if (code[j] == '\\') j++
                        j++
                    }
                    val end = minOf(j + 1, code.length)
                    emit(code.substring(i, end), palette.string)
                    i = end
                }
                c == '[' && language == CodeViewerTileSchema.Language.TOML && (i == 0 || code[i - 1] == '\n') -> {
                    val end = code.indexOf('\n', i).let { if (it < 0) code.length else it }
                    emit(code.substring(i, end), palette.type, FontWeight.Bold)
                    i = end
                }
                c.isDigit() -> {
                    var j = i
                    while (j < code.length && (code[j].isLetterOrDigit() || code[j] == '.' && j + 1 < code.length && code[j + 1].isDigit())) j++
                    emit(code.substring(i, j), palette.number)
                    i = j
                }
                c.isLetter() || c == '_' || c == '@' -> {
                    var j = i + 1
                    while (j < code.length && (code[j].isLetterOrDigit() || code[j] == '_' || code[j] == '-' && language != CodeViewerTileSchema.Language.KOTLIN)) j++
                    val word = code.substring(i, j)
                    val next = code.getOrNull(j)
                    when {
                        c == '@' -> emit(word, palette.type)
                        word in keywords -> emit(word, palette.keyword, FontWeight.Bold)
                        next == '(' -> emit(word, palette.call)
                        word.first().isUpperCase() -> emit(word, palette.type)
                        else -> emit(word, palette.text)
                    }
                    i = j
                }
                c in "(){}[]<>=,.:+-*/|&!?;" -> {
                    emit(c.toString(), palette.punctuation)
                    i++
                }
                else -> {
                    emit(c.toString(), palette.text)
                    i++
                }
            }
        }
    }
}
