package cr.edify.demo.todo.todos.web.components

import cr.edify.demo.todo.web.components.Component
import kotlinx.html.form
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
    csrfToken: CsrfToken,
    children: Component.() -> Unit
) {
    form(classes = classes) {
        hxAfterRequest.ifPresent { attributes["hx-on::after-request"] = it }
        attributes["hx-target"] = hxTarget
        attributes[hxMethod.method] = action
        attributes["hx-swap"] = hxSwap.type
        attributes["hx-headers"] = "{\"${csrfToken.headerName}\": \"${csrfToken.token}\"}"
        attributes["hx-ext"] = "json-enc"
        hxTrigger.ifPresent { attributes["hx-trigger"] = it }
        children()
    }
}
