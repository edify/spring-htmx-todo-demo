package cr.edify.demo.todo.todos.repository

import cr.edify.demo.todo.todos.model.Todo
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface TodosRepository {
    suspend fun save(todo: Todo): Todo
    fun findAll(): Flow<Todo>
    suspend fun delete(id: UUID)
    suspend fun update(todo: Todo): Todo
}
