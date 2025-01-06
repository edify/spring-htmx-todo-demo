package cr.edify.demo.todo.todos.model

import cr.edify.demo.todo.common.model.Id
import cr.edify.demo.todo.common.model.UserId

data class Todo(val id: Id, val task: String, val ownerId: UserId, val completed: Boolean)
