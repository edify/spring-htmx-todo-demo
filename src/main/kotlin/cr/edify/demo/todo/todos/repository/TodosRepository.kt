package cr.edify.demo.todo.todos.repository

import arrow.core.raise.Effect
import cr.edify.demo.todo.common.model.Id
import cr.edify.demo.todo.common.model.UserId
import cr.edify.demo.todo.errors.DataAccessError
import cr.edify.demo.todo.todos.model.Todo

interface TodosRepository {
    suspend fun save(todo: Todo): Effect<DataAccessError, Long>
    suspend fun findAllByOwnerId(ownerId: UserId): Effect<DataAccessError, List<Todo>>
    suspend fun delete(id: Id): Effect<DataAccessError, Long>
    suspend fun update(todo: Todo): Effect<DataAccessError, Long>
}
