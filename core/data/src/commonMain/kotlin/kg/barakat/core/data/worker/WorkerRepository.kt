package kg.barakat.core.data.worker

import kg.barakat.core.model.NewWorker
import kg.barakat.core.model.WorkerInvite

interface WorkerRepository {
    suspend fun invite(worker: NewWorker): Result<WorkerInvite>
}
