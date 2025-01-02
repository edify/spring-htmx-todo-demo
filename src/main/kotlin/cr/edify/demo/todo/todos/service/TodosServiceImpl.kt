package cr.edify.demo.todo.todos.service

import arrow.core.raise.Effect
import arrow.core.raise.effect
import arrow.core.raise.ensure
import arrow.core.raise.fold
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
    override suspend fun create(task: String): Effect<Error, Todo> = effect {
        ensure(task.isNotBlank()) { EmptyTask }
        val todo = Todo(UuidCreator.getTimeOrderedEpoch(), task, false)
        todosRepository.save(todo).fold(::raise) { todo }
    }

    override suspend fun update(todo: Todo): Effect<Error, Todo> = effect {
        ensure(todo.task.isNotBlank()) { EmptyTask }
        todosRepository.update(todo).fold(::raise) { todo }
    }

    override suspend fun delete(id: UUID): Effect<Error, UUID> = effect {
        todosRepository.delete(id).fold(::raise) { id }
    }

    override suspend fun findAll(): Effect<Error, List<Todo>> = todosRepository.findAll()
}
