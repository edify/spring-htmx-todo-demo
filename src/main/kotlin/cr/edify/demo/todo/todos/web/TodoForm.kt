package cr.edify.demo.todo.todos.web

import cr.edify.demo.todo.todos.model.Todo
import java.util.UUID


data class TodoForm(val task: String, val completed: Boolean) {
    fun toTodo(id: UUID): Todo {
        return Todo(id, task, completed)
    }
}
