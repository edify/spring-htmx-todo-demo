package cr.edify.demo.todo.web.components

import kotlinx.html.ScriptCrossorigin
import kotlinx.html.body
import kotlinx.html.div
import kotlinx.html.head
import kotlinx.html.html
import kotlinx.html.lang
import kotlinx.html.link
import kotlinx.html.meta
import kotlinx.html.script
import kotlinx.html.title

fun Component.appComponent(title: String = "TODOS", template: Component.() -> Unit) {
    html {
        lang = "en"
        head {
            meta(charset = "utf-8")
            meta(name = "viewport", content = "width=device-width, initial-scale=1.0")
            script {
                src = "https://unpkg.com/htmx.org@2.0.3"
                integrity = "sha384-0895/pl2MU10Hqc6jd4RvrthNlDiE9U1tWmX7WRESftEDRosgxNsQG/Ze9YMRzHq"
                crossorigin = ScriptCrossorigin.anonymous
            }
            script {
                src = "https://unpkg.com/htmx-ext-json-enc@2.0.1/json-enc.js"
            }
            link(rel = "stylesheet", type = "text/css", href = "/index.css")
            title { +title }
        }
        body {
            div(classes = "container") {
                template()
            }
        }
    }
}
