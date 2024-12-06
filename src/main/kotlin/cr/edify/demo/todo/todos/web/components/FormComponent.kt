package cr.edify.demo.todo.todos.web.components

import cr.edify.demo.todo.web.components.Component
import kotlinx.html.form
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.springframework.security.web.server.csrf.CsrfToken
import java.util.Optional

sealed class HxSwap(val type: String)

data object HxSwapBeforeEnd : HxSwap("beforeend")
data object HxSwapOuterHTML : HxSwap("outerHTML")
data object HxSwapDelete : HxSwap("delete")

sealed class HxMethod(val method: String)

data object HxPost : HxMethod("hx-post")
data object HxPut : HxMethod("hx-put")
data object HxDelete : HxMethod("hx-delete")

fun Component.htmxForm(
    classes: String = "",
    hxMethod: HxMethod = HxPost,
    hxTarget: String,
    hxTrigger: Optional<String> = Optional.empty(),
    hxSwap: HxSwap = HxSwapOuterHTML,
    hxAfterRequest: Optional<String> = Optional.empty(),
    action: String,
    headers: Map<String, String> = emptyMap(),
    csrfToken: CsrfToken,
    children: Component.() -> Unit
) {
    val hxHeaders = mutableMapOf(csrfToken.headerName to JsonPrimitive(csrfToken.token))
    hxHeaders.putAll(headers.mapValues { JsonPrimitive(it.value) })

    form(classes = classes) {
        hxAfterRequest.ifPresent { hxAfterRequest -> attributes["hx-on::after-request"] = hxAfterRequest }
        attributes["hx-target"] = hxTarget
        attributes[hxMethod.method] = action
        attributes["hx-swap"] = hxSwap.type
        attributes["hx-headers"] = JsonObject(hxHeaders).toString()
        attributes["hx-ext"] = "json-enc"
        hxTrigger.ifPresent { hxTrigger -> attributes["hx-trigger"] = hxTrigger }
        children()
    }
}
