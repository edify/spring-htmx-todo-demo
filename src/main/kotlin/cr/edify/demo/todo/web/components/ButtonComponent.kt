package cr.edify.demo.todo.web.components

import kotlinx.html.ButtonType
import kotlinx.html.button

sealed class ButtonColor(val cssClass: String)

data object ButtonBlue : ButtonColor("btn-primary")
data object ButtonRed : ButtonColor("btn-danger")

fun WebComponent.submitButton(label: String, color: ButtonColor) {
    button(classes = listOf("btn", color.cssClass).joinToString(" ")) {
        type = ButtonType.submit
        +label
    }
}
