package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.events.security.RequestPermissionEventSchema.Permissions

/**
 * Simulated device resources a session starts with. The session can change each of them while
 * the app runs ([MosaicTestSession.resources]).
 *
 * - [diskQuotaBytes]: space the app may use for its files (saved files, downloads to disk) and its
 *   local database. A file write that would exceed it fails with `IOException("No space left on
 *   device")`, the error a full disk gives, so `SaveFile` fires `OnFailure`, `DownloadFileToDisk`
 *   fires `OnInsufficientDiskSpace` (the client recognizes the message), and no file is left behind; the database gets the space left when it opens (SQLite `max_page_count`) and fails
 *   writes beyond it with SQLite's own "database or disk is full". `null` means no limit.
 * - [deniedPermissions]: permissions `RequestPermission` gets denied; a request that includes any of
 *   them fires `OnPermissionsDenied` and `OnFailure`. Every other permission is granted.
 * - [cameraAvailable]: when `false`, `TakePicture` fails (`OnFailure`), the way a device without a
 *   usable camera does. When `true`, the camera returns [cameraImage] at once.
 * - [connectivity]: when `false`, every request fails as a refused connection, including
 *   `CheckIfHasInternetConnection`, independently of the [NetworkProfile].
 *
 * The client has no code that reacts to available memory, so there is no memory setting.
 */
data class DeviceResources(
    val diskQuotaBytes: Long? = null,
    val deniedPermissions: Set<Permissions> = emptySet(),
    val cameraAvailable: Boolean = true,
    val cameraImage: ByteArray? = null,
    val connectivity: Boolean = true
)
