package cr.edify.demo.todo.todos.web.components

import cr.edify.demo.todo.todos.model.Todo
import cr.edify.demo.todo.web.components.ButtonBlue
import cr.edify.demo.todo.web.components.ButtonRed
import cr.edify.demo.todo.web.components.HxDelete
import cr.edify.demo.todo.web.components.HxPost
import cr.edify.demo.todo.web.components.HxPut
import cr.edify.demo.todo.web.components.HxSwapBeforeEnd
import cr.edify.demo.todo.web.components.HxSwapDelete
import cr.edify.demo.todo.web.components.WebComponent
import cr.edify.demo.todo.web.components.btn
import cr.edify.demo.todo.web.components.htmxForm
import kotlinx.coroutines.runBlocking
import kotlinx.html.checkBoxInput
import kotlinx.html.div
import kotlinx.html.h1
import kotlinx.html.hiddenInput
import kotlinx.html.id
import kotlinx.html.label
import kotlinx.html.textInput
import org.springframework.security.web.server.csrf.CsrfToken
import java.util.Optional

fun WebComponent.todosComponent(todos: List<Todo>, csrfToken: CsrfToken) {
    h1 { +"My Todos" }
    div {
        htmxForm(
            classes = "todos-form",
            hxMethod = HxPost,
            hxTarget = "#todos",
            hxSwap = HxSwapBeforeEnd,
            hxAfterRequest = Optional.of("this.reset()"),
            action = "/todos",
            csrfToken = csrfToken
        ) {
            div {
                label(classes = "visually-hidden") {
                    attributes["for"] = "task"
                    +"Task"
                }
                textInput(name = "task", classes = "new-task") {
                    id = "task"
                    placeholder = "Have fun!"
                    //required = true
                }
                hiddenInput(name = "completed") {
                    value = "false"
                }
            }
            div {
                btn("Add", ButtonBlue)
            }
        }
    }
    div(classes = "todos-list") {
        id = "todos"
        runBlocking {
            todos.forEach { todo -> editTodoComponent(todo, csrfToken) }
        }
    }
}

fun WebComponent.editTodoComponent(todo: Todo, csrfToken: CsrfToken) {
    div(classes = "todo") {
        id = "todo-${todo.id}"
        div {
            htmxForm(
                classes = "visually-hidden",
                hxMethod = HxPut,
                hxTarget = "div#todo-${todo.id}",
                hxTrigger = Optional.of("click from:input[name='cb-todo-${todo.id}']"),
                action = "/todos/${todo.id}",
                csrfToken = csrfToken
            ) {
                hiddenInput(name = "id") { value = todo.id.value.toString() }
                hiddenInput(name = "ownerId") { value = todo.ownerId.value }
                hiddenInput(name = "task") { value = todo.task }
                hiddenInput(name = "completed") { value = (!todo.completed).toString() }
            }
            checkBoxInput(name = "cb-todo-${todo.id}") {
                id = "cb-todo-${todo.id}"
                checked = todo.completed
            }
            label(classes = if (todo.completed) "strikeout" else "") {
                attributes["for"] = "cb-todo-${todo.id}"
                +todo.task
            }
        }
        div {
            htmxForm(
                hxMethod = HxDelete,
                hxTarget = "div#todo-${todo.id}",
                hxSwap = HxSwapDelete,
                action = "/todos/${todo.id}",
                csrfToken = csrfToken
            ) { btn("Delete", ButtonRed) }
        }
    }
}

