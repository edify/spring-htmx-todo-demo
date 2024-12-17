package cr.edify.demo.todo.web.components

import kotlinx.html.ButtonType
import kotlinx.html.button

sealed class ButtonColor(val cssClass: String)

data object ButtonBlue : ButtonColor("btn-primary")
data object ButtonRed : ButtonColor("btn-danger")

fun WebComponent.btn(label: String, color: ButtonColor, buttonType: ButtonType = ButtonType.submit) {
    button(classes = listOf("btn", color.cssClass).joinToString(" ")) {
        type = buttonType
        +label
    }
}
