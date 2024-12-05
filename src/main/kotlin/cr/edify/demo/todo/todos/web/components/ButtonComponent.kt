package cr.edify.demo.todo.todos.web.components

import cr.edify.demo.todo.web.components.Component
import kotlinx.html.ButtonType
import kotlinx.html.button

sealed class ButtonColor(val cssClass: String)

data object ButtonBlue : ButtonColor("btn-primary")
data object ButtonRed : ButtonColor("btn-danger")

fun Component.submitButton(label: String, color: ButtonColor) {
    val cssClasses = listOf("btn", color.cssClass)

    button(classes = cssClasses.joinToString(" ")) {
        type = ButtonType.submit
        +label
    }
}
