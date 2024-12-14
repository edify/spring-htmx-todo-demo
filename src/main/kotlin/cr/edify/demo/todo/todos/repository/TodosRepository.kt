package cr.edify.demo.todo.todos.repository

import arrow.core.raise.Effect
import cr.edify.demo.todo.errors.DataAccessError
import cr.edify.demo.todo.todos.model.Todo
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface TodosRepository {
    suspend fun save(todo: Todo): Effect<DataAccessError, Todo>
    fun findAll(): Effect<DataAccessError, Flow<Todo>>
    suspend fun delete(id: UUID): Effect<DataAccessError, Unit>
    suspend fun update(todo: Todo): Effect<DataAccessError, Todo>
}
