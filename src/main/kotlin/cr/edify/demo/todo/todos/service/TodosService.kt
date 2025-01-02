package cr.edify.demo.todo.todos.service

import arrow.core.raise.Effect
import cr.edify.demo.todo.errors.Error
import cr.edify.demo.todo.todos.model.Todo
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface TodosService {
    suspend fun create(task: String): Effect<Error, Todo>
    suspend fun update(todo: Todo): Effect<Error, Todo>
    suspend fun delete(id: UUID): Effect<Error, UUID>
    suspend fun findAll(): Effect<Error, List<Todo>>
}
