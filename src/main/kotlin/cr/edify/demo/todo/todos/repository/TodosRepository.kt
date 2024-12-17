package cr.edify.demo.todo.todos.repository

import arrow.core.raise.Effect
import cr.edify.demo.todo.errors.DataAccessError
import cr.edify.demo.todo.todos.model.Todo
import java.util.UUID

interface TodosRepository {
    suspend fun save(todo: Todo): Effect<DataAccessError, Todo>
    suspend fun findAll(): Effect<DataAccessError, List<Todo>>
    suspend fun delete(id: UUID): Effect<DataAccessError, UUID>
    suspend fun update(todo: Todo): Effect<DataAccessError, Todo>
}
