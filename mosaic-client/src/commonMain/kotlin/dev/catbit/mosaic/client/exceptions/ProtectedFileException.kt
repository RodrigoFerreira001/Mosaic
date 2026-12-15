package dev.catbit.mosaic.client.exceptions

/**
 * Thrown when a file operation targets a file the framework keeps for itself — the local database
 * (`<applicationId>_database.db` and the files SQLite creates next to it). Every file event that
 * reaches such a file fails with it, whether it reads, lists, writes, replaces or deletes.
 *
 * @param fileName the requested path, included in the message.
 */
class ProtectedFileException(fileName: String) : Throwable(
    "'$fileName' is reserved by the framework and cannot be accessed."
)
