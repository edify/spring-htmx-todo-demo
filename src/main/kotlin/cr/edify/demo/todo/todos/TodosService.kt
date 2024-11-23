package cr.edify.demo.todo.todos

import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface TodosService {
    suspend fun create(task: String): Todo
    suspend fun update(todo: Todo): Todo
    suspend fun delete(id: UUID)
    fun findAll(): Flow<Todo>
}
