package cr.edify.demo.todo.web.components

import kotlinx.html.TagConsumer
import kotlinx.html.stream.appendHTML

typealias WebComponent = TagConsumer<*>

fun buildHtml(rootComponent: WebComponent.() -> Unit) = StringBuilder().apply {
    appendLine("<!DOCTYPE html>")
    appendHTML().rootComponent()
}.toString()

fun buildFragment(rootComponent: WebComponent.() -> Unit) = StringBuilder().apply {
    appendHTML().rootComponent()
}.toString()
