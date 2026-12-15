package dev.catbit.mosaic.client.exceptions

/**
 * Thrown by the network layer when a request's `url` is `null` and `NetworkParametersHolder` has
 * no staged URL to fall back to either: `SetIncomingDataToNetworkParamsHolderUrl` was supposed to
 * cover it but either wasn't chained, or staged a value some other network event already
 * consumed first. Applies to `SendNetworkRequest`, `DownloadFile`, `DownloadFileToDisk`,
 * `DownloadFileToMemory` and `UploadFile`.
 */
class MissingRequestUrlException : Throwable(
    "No URL available: the schema url is null and no url was set in the NetworkParametersHolder"
)
