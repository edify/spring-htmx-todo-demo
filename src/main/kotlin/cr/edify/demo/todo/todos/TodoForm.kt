package cr.edify.demo.todo.todos

import java.util.UUID

data class TodoForm(val task: String, val completed: Boolean) {
    fun toTodo(id: UUID): Todo {
        return Todo(id, task, completed)
    }
}
