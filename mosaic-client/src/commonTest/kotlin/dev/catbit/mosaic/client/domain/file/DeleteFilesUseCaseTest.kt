package dev.catbit.mosaic.client.domain.file

import dev.catbit.mosaic.client.data.repository.MosaicRepository
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.withTestStorage
import kotlinx.coroutines.test.runTest
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class DeleteFilesUseCaseTest : PlatformUiTest() {

    private val dir = "t${Random.nextLong().toULong()}"

    @Test
    fun everyListedFileIsDeleted() = runTest {
        withTestStorage {
            val repository = get<MosaicRepository>()
            repository.saveFile("$dir/a", byteArrayOf(1))
            repository.saveFile("$dir/b", byteArrayOf(2))

            val result = get<DeleteFilesUseCase>()(DeleteFilesUseCase.Params(listOf("$dir/a", "$dir/b")))

            assertTrue(result.isSuccess)
            assertEquals(emptyList(), repository.listFiles(dir).getOrThrow())
        }
    }

    @Test
    fun aMissingFileDoesNotStopTheOthersAndEveryFailureIsReported() = runTest {
        withTestStorage {
            val repository = get<MosaicRepository>()
            repository.saveFile("$dir/a", byteArrayOf(1))

            val result = get<DeleteFilesUseCase>()(DeleteFilesUseCase.Params(listOf("$dir/x", "$dir/a", "$dir/y")))

            val failure = assertIs<NoSuchElementException>(result.exceptionOrNull())
            assertTrue(failure.message.orEmpty().contains("$dir/x"))
            assertEquals(1, failure.suppressedExceptions.size)
            assertTrue(failure.suppressedExceptions.single().message.orEmpty().contains("$dir/y"))
            assertFalse(repository.fileExists("$dir/a").getOrThrow())
        }
    }
}
