package dev.catbit.mosaic.client.ui.sdui.foundation.events

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CancellableEventsHolder {

    private val runningJobs = mutableMapOf<String, Job>()

    fun runEvents(
        cancellableEventId: String,
        executionBlock: suspend () -> Unit
    ) {
        runningJobs.remove(cancellableEventId)?.cancel()
        val cancellableJob = CoroutineScope(
            context = Dispatchers.Main.immediate + SupervisorJob()
        ).launch(start = CoroutineStart.LAZY) {
            executionBlock()
        }
        runningJobs[cancellableEventId] = cancellableJob
        cancellableJob.invokeOnCompletion {
            if (runningJobs[cancellableEventId] === cancellableJob) {
                runningJobs.remove(cancellableEventId)
            }
        }
        cancellableJob.start()
    }

    fun cancelEvents(
        cancellableEventId: String
    ): Result<Unit> = runningJobs[cancellableEventId]?.let { cancellableJob ->
        cancellableJob.cancel()
        runningJobs.remove(cancellableEventId)
        Result.success(Unit)
    } ?: Result.failure(
        NoSuchElementException("No running events registered under '$cancellableEventId'")
    )
}