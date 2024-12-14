package cr.edify.demo.todo.errors

sealed interface Error

sealed class ValidationError : Error
data object EmptyTask : ValidationError()

sealed class DataAccessError : Error
data class IntegrityConstraintViolationError(val cause: Throwable) : DataAccessError()
data class UnknownDataAccessError(val cause: Throwable) : DataAccessError()
data object NotFoundError : DataAccessError()
