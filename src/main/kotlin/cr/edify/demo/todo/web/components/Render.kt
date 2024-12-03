package cr.edify.demo.todo.web.components

import kotlinx.html.TagConsumer
import kotlinx.html.stream.appendHTML

typealias Component = TagConsumer<*>

fun buildHtml(rootComponent: Component.() -> Unit) = StringBuilder().apply {
    appendLine("<!DOCTYPE html>")
    appendHTML().rootComponent()
}.toString()

fun buildFragment(rootComponent: Component.() -> Unit) = StringBuilder().apply {
    appendHTML().rootComponent()
}.toString()
