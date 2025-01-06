package cr.edify.demo.todo.todos.service

import arrow.core.raise.Effect
import cr.edify.demo.todo.common.model.Id
import cr.edify.demo.todo.errors.Error
import cr.edify.demo.todo.todos.model.CreateTodoDto
import cr.edify.demo.todo.todos.model.Todo
import cr.edify.demo.todo.todos.model.UpdateTodoDto

interface TodosService {
    suspend fun create(createTodoDto: CreateTodoDto): Effect<Error, Todo>
    suspend fun update(updateTodoDto: UpdateTodoDto): Effect<Error, Todo>
    suspend fun delete(id: Id): Effect<Error, Id>
    suspend fun findAllByOwner(): Effect<Error, List<Todo>>
}
