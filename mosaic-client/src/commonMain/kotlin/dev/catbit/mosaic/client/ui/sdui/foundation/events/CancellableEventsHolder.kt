package dev.catbit.mosaic.client.ui.sdui.foundation.events

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CancellableEventsHolder {

    private class Entry(val job: Job, val screenOwner: Any?)

    private val runningJobs = mutableMapOf<String, Entry>()

    fun runEvents(
        cancellableEventId: String,
        screenOwner: Any? = null,
        executionBlock: suspend () -> Unit
    ) {
        runningJobs.remove(cancellableEventId)?.job?.cancel()
        val cancellableJob = CoroutineScope(
            context = Dispatchers.Main.immediate + SupervisorJob()
        ).launch(start = CoroutineStart.LAZY) {
            executionBlock()
        }
        runningJobs[cancellableEventId] = Entry(cancellableJob, screenOwner)
        cancellableJob.invokeOnCompletion {
            if (runningJobs[cancellableEventId]?.job === cancellableJob) {
                runningJobs.remove(cancellableEventId)
            }
        }
        cancellableJob.start()
    }

    fun cancelEvents(
        cancellableEventId: String
    ): Result<Unit> = runningJobs[cancellableEventId]?.let { entry ->
        entry.job.cancel()
        runningJobs.remove(cancellableEventId)
        Result.success(Unit)
    } ?: Result.failure(
        NoSuchElementException("No running events registered under '$cancellableEventId'")
    )

    fun cancelEventsOwnedBy(screenOwner: Any) {
        runningJobs.entries
            .filter { it.value.screenOwner === screenOwner }
            .forEach { (id, entry) ->
                entry.job.cancel()
                runningJobs.remove(id)
            }
    }
}
