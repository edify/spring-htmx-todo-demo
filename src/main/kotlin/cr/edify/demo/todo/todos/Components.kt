package cr.edify.demo.todo.todos

import cr.edify.demo.todo.web.components.Component
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.runBlocking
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

fun Component.todosComponent(todos: Flow<Todo>, csrfToken: CsrfToken) {
    div {
        h1 { +"My Todos" }
        div {
            form(classes = "todos-form") {
                attributes["hx-on::after-request"] = "this.reset()"
                attributes["hx-target"] = "#todos"
                attributes["hx-post"] = "/todos"
                attributes["hx-swap"] = "beforeend"
                attributes["hx-ext"] = "json-enc"
                attributes["hx-headers"] = "{\"${csrfToken.headerName}\": \"${csrfToken.token}\"}"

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
                }
                div {
                    button(type = ButtonType.submit, classes = "btn btn-primary") { +"Add" }
                }
            }
        }
        div(classes = "todos-list") {
            id = "todos"
            runBlocking {
                todos.collect { todo ->
                    editTodoComponent(todo, csrfToken)
                }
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
                attributes["hx-headers"] = "{\"${csrfToken.headerName}\": \"${csrfToken.token}\"}"
                attributes["hx-ext"] = "json-enc"

                hiddenInput(name = "task") { value = todo.task }
                hiddenInput(name = "completed") { value = (!todo.completed).toString() }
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
                attributes["hx-delete"] = "/todos/${todo.id}"
                attributes["hx-target"] = "div#todo-${todo.id}"
                attributes["hx-swap"] = "delete"
                attributes["hx-headers"] = "{\"${csrfToken.headerName}\": \"${csrfToken.token}\"}"
                attributes["hx-ext"] = "json-enc"

                button(classes = "btn btn-danger") {
                    type = ButtonType.submit
                    +"Delete"
                }
            }
        }
    }
}
