package cr.edify.demo.todo.todos

import com.github.f4b6a3.uuid.UuidCreator
import kotlinx.coroutines.flow.Flow
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class TodosServiceImpl(private val todosRepository: TodosRepository) : TodosService {
    override suspend fun create(task: String): Todo {
        return todosRepository.save(Todo(UuidCreator.getTimeOrderedEpoch(), task, false))
    }

    override suspend fun update(todo: Todo): Todo {
        return todosRepository.update(todo)
    }

    override suspend fun delete(id: UUID) {
        todosRepository.delete(id)
    }

    override fun findAll(): Flow<Todo> {
        return todosRepository.findAll()
    }
}
