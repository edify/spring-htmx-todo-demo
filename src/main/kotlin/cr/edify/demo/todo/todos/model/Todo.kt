package cr.edify.demo.todo.todos.model

import java.util.UUID

data class Todo(val id: UUID, val task: String, val completed: Boolean)
