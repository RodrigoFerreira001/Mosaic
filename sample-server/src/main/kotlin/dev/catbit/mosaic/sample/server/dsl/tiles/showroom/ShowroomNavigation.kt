package dev.catbit.mosaic.sample.server.dsl.tiles.showroom

object ShowroomNavigation {

    private const val ALTERNATE_SUFFIX = "Alt"

    private val currentScreenId = ThreadLocal<String?>()

    fun alternateOf(destination: String) = destination + ALTERNATE_SUFFIX

    fun baseOf(screenId: String) = screenId.removeSuffix(ALTERNATE_SUFFIX)

    fun <T> building(screenId: String, block: () -> T): T {
        val previous = currentScreenId.get()
        currentScreenId.set(screenId)
        try {
            return block()
        } finally {
            currentScreenId.set(previous)
        }
    }

    fun destination(base: String): String =
        if (currentScreenId.get() == base) alternateOf(base) else base
}
