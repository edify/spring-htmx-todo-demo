package cr.edify.demo.todo.todos.service

import arrow.core.raise.Effect
import arrow.core.raise.effect
import arrow.core.raise.ensure
import com.github.f4b6a3.uuid.UuidCreator
import cr.edify.demo.todo.errors.EmptyTask
import cr.edify.demo.todo.errors.Error
import cr.edify.demo.todo.todos.model.Todo
import cr.edify.demo.todo.todos.repository.TodosRepository
import kotlinx.coroutines.flow.Flow
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class TodosServiceImpl(private val todosRepository: TodosRepository) : TodosService {
    override suspend fun create(task: String): Effect<Error, Todo> {
        return effect {
            ensure(task.isNotBlank()) { EmptyTask }
            todosRepository.save(Todo(UuidCreator.getTimeOrderedEpoch(), task, false)).bind()
        }
    }

    override suspend fun update(todo: Todo): Effect<Error, Todo> {
        return effect {
            ensure(todo.task.isNotBlank()) { EmptyTask }
            todosRepository.update(todo).bind()
        }
    }

    override suspend fun delete(id: UUID): Effect<Error, Unit> {
        return todosRepository.delete(id)
    }

    override fun findAll(): Effect<Error, Flow<Todo>> {
        return todosRepository.findAll()
    }
}
