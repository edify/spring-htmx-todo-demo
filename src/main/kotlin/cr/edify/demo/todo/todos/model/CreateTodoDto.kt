package cr.edify.demo.todo.todos.model

import cr.edify.demo.todo.common.model.Id
import cr.edify.demo.todo.common.model.UserId


data class CreateTodoDto(val task: String, val completed: Boolean) {
    fun toTodo(id: Id, ownerId: UserId): Todo {
        return Todo(id, task, ownerId, completed)
    }
}
