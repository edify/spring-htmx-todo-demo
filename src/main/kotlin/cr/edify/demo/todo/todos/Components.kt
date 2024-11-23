package cr.edify.demo.todo.todos

import cr.edify.demo.todo.web.components.Component
import kotlinx.html.ButtonType
import kotlinx.html.button
import kotlinx.html.checkBoxInput
import kotlinx.html.div
import kotlinx.html.form
import kotlinx.html.h1
import kotlinx.html.hiddenInput
import kotlinx.html.id
import kotlinx.html.label
import kotlinx.html.textInput
import org.springframework.security.web.server.csrf.CsrfToken

fun Component.todosComponent(todos: List<Todo>, csrfToken: CsrfToken) {
    div {
        h1 { +"My Todos" }
        div {
            form(classes = "todos-form") {
                attributes["hx-on::after-request"] = "this.reset()"
                attributes["hx-target"] = "#todos"
                attributes["hx-post"] = "/todos"
                attributes["hx-swap"] = "beforeend"
                div {
                    label(classes = "visually-hidden") {
                        attributes["for"] = "task"
                        +"Task"
                    }
                    textInput(name = "task", classes = "new-task") {
                        id = "task"
                        placeholder = "Have fun!"
                        required = true
                    }
                    hiddenInput(name = "completed") {
                        value = "false"
                    }
                    hiddenInput(name = csrfToken.parameterName) { value = csrfToken.token }
                }
                div {
                    button(type = ButtonType.submit, classes = "btn btn-primary") { +"Add" }
                }
            }
        }
        div(classes = "todos-list") {
            id = "todos"
            todos.forEach { todo ->
                editTodoComponent(todo, csrfToken)
            }
        }
    }
}

fun Component.editTodoComponent(todo: Todo, csrfToken: CsrfToken) {
    div(classes = "todo") {
        id = "todo-${todo.id}"
        div {
            form(classes = "visually-hidden") {
                attributes["hx-put"] = "/todos/${todo.id}"
                attributes["hx-target"] = "div#todo-${todo.id}"
                attributes["hx-swap"] = "outerHTML"
                attributes["hx-trigger"] = "click from:input[name='cb-todo-${todo.id}']"

                hiddenInput(name = "task") { value = todo.task }
                hiddenInput(name = "completed") { value = (!todo.completed).toString() }
                hiddenInput(name = csrfToken.parameterName) { value = csrfToken.token }
            }
            checkBoxInput(name = "cb-todo-${todo.id}") {
                attributes["id"] = "cb-todo-${todo.id}"
                if (todo.completed) {
                    attributes["checked"] = "true"
                }
            }
            label(classes = if (todo.completed) "strikeout" else "") {
                attributes["for"] = "cb-todo-${todo.id}"
                +todo.task
            }
        }
        div {
            form {
                attributes["hx-post"] = "/todos/${todo.id}"
                attributes["hx-target"] = "div#todo-${todo.id}"
                attributes["hx-swap"] = "delete"

                hiddenInput(name = "_method") { value = "delete" }
                hiddenInput(name = csrfToken.parameterName) { value = csrfToken.token }

                button(classes = "btn btn-danger") {
                    type = ButtonType.submit
                    +"Delete"
                }
            }
        }
    }
}
