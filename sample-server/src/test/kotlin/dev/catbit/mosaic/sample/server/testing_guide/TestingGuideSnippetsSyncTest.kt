package dev.catbit.mosaic.sample.server.testing_guide

import dev.catbit.mosaic.sample.core.schemas.tiles.code.CodeViewerTileSchema
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.GRADLE_SETUP_KTS
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.GRADLE_SETUP_TOML
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.testingPages
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.testingSnippets
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

class TestingGuideSnippetsSyncTest {

    private val sources = File("src/test/kotlin/dev/catbit/mosaic/sample/server/testing_guide")
    private val moduleSources = listOf(File("../mosaic-server-test/src/test/kotlin/dev/catbit/mosaic/server/test/snippets/CustomComponentsSnippetsTest.kt"))
    private val region = Regex(
        """^[ \t]*// region (\S+)[ \t]*\n(.*?)^[ \t]*// endregion[ \t]*$""",
        setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.MULTILINE)
    )

    private fun regions(): Map<String, String> = (sources.listFiles { file -> file.extension == "kt" }.orEmpty().sortedBy { it.name } + moduleSources)
        .flatMap { file -> region.findAll(file.readText()).map { it.groupValues[1] to it.groupValues[2].trimIndent() }.toList() }
        .toMap()

    private fun pageBlocks(): List<Pair<String, String>> = testingPages.flatMap { page ->
        page.sections.flatMap { section ->
            section.variants.map { page.title to it.code } +
                section.examples.filter { it.language == CodeViewerTileSchema.Language.KOTLIN }.map { page.title to it.code }
        }
    }

    @Test
    fun `the generated snippets are the regions of the testing guide tests`() {
        val fresh = regions()
        val stale = (fresh.keys + testingSnippets.keys).filter { fresh[it] != testingSnippets[it] }
        if (stale.isNotEmpty()) {
            fail("Snippets out of date: $stale. Run sample-server/tools/generate_testing_snippets.py")
        }
    }

    @Test
    fun `every Kotlin block on a Testing page is a compiled snippet, and every snippet is shown`() {
        val snippets = testingSnippets.values.toSet()
        val notCompiled = pageBlocks().filter { (_, code) -> code != GRADLE_SETUP_KTS && code !in snippets }
        if (notCompiled.isNotEmpty()) {
            fail("Code on these pages is not a compiled snippet:\n" + notCompiled.joinToString("\n") { (page, code) -> "  $page: ${code.lineSequence().first()}" })
        }
        val shown = pageBlocks().map { it.second }.toSet()
        val unused = testingSnippets.filterValues { it !in shown }.keys
        if (unused.isNotEmpty()) fail("Snippets no Testing page shows: $unused")
    }

    @Test
    fun `the setup blocks are the ones the README documents`() {
        val readme = File("../README.md").readText()
        assertTrue(GRADLE_SETUP_TOML in readme, "The TOML setup block on the Overview page differs from README.md")
        assertTrue(GRADLE_SETUP_KTS in readme, "The Gradle setup block on the Overview page differs from README.md")
    }
}
