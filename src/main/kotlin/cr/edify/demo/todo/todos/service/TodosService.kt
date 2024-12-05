package cr.edify.demo.todo.todos.service

import cr.edify.demo.todo.todos.model.Todo
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface TodosService {
    suspend fun create(task: String): Todo
    suspend fun update(todo: Todo): Todo
    suspend fun delete(id: UUID)
    fun findAll(): Flow<Todo>
}
