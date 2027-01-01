package dev.catbit.mosaic.client.test.support

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * What a test double was given, in order. The client records into it from its own threads while the
 * test reads it, so each read sees the whole list as it was at one moment.
 */
class Recording<T> : AbstractList<T>() {
    private val entries = MutableStateFlow(emptyList<T>())

    override val size get() = entries.value.size

    override fun get(index: Int) = entries.value[index]

    override fun iterator() = entries.value.iterator()

    fun add(entry: T) = entries.update { it + entry }

    operator fun plusAssign(entry: T) = add(entry)

    fun clear() = entries.update { emptyList() }
}
