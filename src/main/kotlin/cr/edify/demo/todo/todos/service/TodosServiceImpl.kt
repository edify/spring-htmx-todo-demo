package cr.edify.demo.todo.todos.service

import arrow.core.raise.Effect
import arrow.core.raise.effect
import arrow.core.raise.ensure
import arrow.core.raise.fold
import com.github.f4b6a3.uuid.UuidCreator
import cr.edify.demo.todo.common.model.Id
import cr.edify.demo.todo.common.model.UserId
import cr.edify.demo.todo.config.security.AuthenticationFacade
import cr.edify.demo.todo.errors.EmptyTask
import cr.edify.demo.todo.errors.Error
import cr.edify.demo.todo.todos.model.CreateTodoDto
import cr.edify.demo.todo.todos.model.Todo
import cr.edify.demo.todo.todos.model.UpdateTodoDto
import cr.edify.demo.todo.todos.repository.TodosRepository
import org.springframework.stereotype.Service

@Service
class TodosServiceImpl(
    private val todosRepository: TodosRepository,
    private val authenticationFacade: AuthenticationFacade
) : TodosService {
    override suspend fun create(createTodoDto: CreateTodoDto): Effect<Error, Todo> = effect {
        ensure(createTodoDto.task.isNotBlank()) { EmptyTask }
        val ownerId = authenticationFacade.getAuthentication().name
        val todo = createTodoDto.toTodo(
            Id(UuidCreator.getTimeOrderedEpoch()), UserId(ownerId)
        )
        todosRepository.save(
            createTodoDto.toTodo(Id(UuidCreator.getTimeOrderedEpoch()), UserId(ownerId))
        ).fold(::raise) { todo }
    }

    override suspend fun update(updateTodoDto: UpdateTodoDto): Effect<Error, Todo> = effect {
        ensure(updateTodoDto.task.isNotBlank()) { EmptyTask }
        val todoToUpdate = updateTodoDto.toTodo()
        todosRepository.update(todoToUpdate).fold(::raise) { todoToUpdate }
    }

    override suspend fun delete(id: Id): Effect<Error, Id> = effect {
        todosRepository.delete(id).fold(::raise) { id }
    }

    override suspend fun findAllByOwner(): Effect<Error, List<Todo>> = effect {
        val ownerId = UserId(authenticationFacade.getAuthentication().name)
        todosRepository.findAllByOwnerId(ownerId).bind()
    }
}
