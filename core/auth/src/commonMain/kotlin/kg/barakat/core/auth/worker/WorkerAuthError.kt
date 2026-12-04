package kg.barakat.core.auth.worker

enum class WorkerAuthError { InvalidCode, WrongPin, PinLocked, TooManyAttempts, Network }

class WorkerAuthException(val error: WorkerAuthError) : Exception(error.name)
