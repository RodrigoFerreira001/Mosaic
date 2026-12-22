package dev.catbit.mosaic.client.logger

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MosaicLoggerTest {

    private class Recording(level: Level) : MosaicLogger(level) {
        val shown = mutableListOf<Pair<Level, String>>()

        override fun display(level: Level, msg: String) {
            shown += level to msg
        }
    }

    @Test
    fun eachShortcutLogsAtItsLevel() {
        val logger = Recording(Level.DEBUG)

        logger.debug("d")
        logger.info("i")
        logger.warn("w")
        logger.error("e")

        assertEquals(listOf(Level.DEBUG to "d", Level.INFO to "i", Level.WARNING to "w", Level.ERROR to "e"), logger.shown)
    }

    @Test
    fun messagesBelowTheLoggerLevelAreDropped() {
        val logger = Recording(Level.WARNING)

        logger.debug("d")
        logger.info("i")
        logger.warn("w")
        logger.log(Level.ERROR, "e")

        assertEquals(listOf(Level.WARNING to "w", Level.ERROR to "e"), logger.shown)
        assertFalse(logger.isAt(Level.INFO))
        assertTrue(logger.isAt(Level.ERROR))
    }

    @Test
    fun aLazyMessageIsBuiltOnlyWhenItIsShown() {
        val logger = Recording(Level.INFO)
        val built = mutableListOf<String>()

        logger.log(Level.DEBUG) { "hidden".also { built += it } }
        logger.log(Level.INFO) { "shown".also { built += it } }

        assertEquals(listOf("shown"), built)
        assertEquals(listOf(Level.INFO to "shown"), logger.shown)
    }

    @Test
    fun noneShowsNothing() {
        val logger = Recording(Level.NONE)

        logger.error("e")

        assertEquals(emptyList(), logger.shown)
    }
}
