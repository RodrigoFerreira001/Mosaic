package dev.catbit.mosaic.client.logger

import dev.catbit.mosaic.test.testCase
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
    fun eachShortcutLogsAtItsLevel() = testCase {
        val logger = given { Recording(Level.DEBUG) }

        whenever {
            logger.debug("d")
            logger.info("i")
            logger.warn("w")
            logger.error("e")
        }

        then { assertEquals(listOf(Level.DEBUG to "d", Level.INFO to "i", Level.WARNING to "w", Level.ERROR to "e"), logger.shown) }
    }

    @Test
    fun messagesBelowTheLoggerLevelAreDropped() = testCase {
        val logger = given { Recording(Level.WARNING) }

        whenever {
            logger.debug("d")
            logger.info("i")
            logger.warn("w")
            logger.log(Level.ERROR, "e")
        }

        then {
            assertEquals(listOf(Level.WARNING to "w", Level.ERROR to "e"), logger.shown)
            assertFalse(logger.isAt(Level.INFO))
            assertTrue(logger.isAt(Level.ERROR))
        }
    }

    @Test
    fun aLazyMessageIsBuiltOnlyWhenItIsShown() = testCase {
        val logger = given { Recording(Level.INFO) }
        val built = given { mutableListOf<String>() }

        whenever {
            logger.log(Level.DEBUG) { "hidden".also { built += it } }
            logger.log(Level.INFO) { "shown".also { built += it } }
        }

        then {
            assertEquals(listOf("shown"), built)
            assertEquals(listOf(Level.INFO to "shown"), logger.shown)
        }
    }

    @Test
    fun noneShowsNothing() = testCase {
        val logger = given { Recording(Level.NONE) }

        whenever { logger.error("e") }

        then { assertEquals(emptyList(), logger.shown) }
    }
}
