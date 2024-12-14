package cr.edify.demo.todo.web

import cr.edify.demo.todo.errors.Error
import cr.edify.demo.todo.errors.NotFoundError
import cr.edify.demo.todo.errors.ValidationError
import cr.edify.demo.todo.web.components.WebComponent
import cr.edify.demo.todo.web.components.appComponent
import cr.edify.demo.todo.web.components.buildFragment
import cr.edify.demo.todo.web.components.buildHtml
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR
import org.springframework.http.MediaType.TEXT_HTML
import org.springframework.security.web.server.csrf.CsrfToken
import org.springframework.web.reactive.function.server.ServerRequest
import org.springframework.web.reactive.function.server.ServerResponse
import org.springframework.web.reactive.function.server.buildAndAwait
import reactor.core.publisher.Mono

abstract class AbstractHandler {
    @Suppress("UNCHECKED_CAST")
    protected suspend fun withCsrfToken(
        req: ServerRequest,
        block: suspend (CsrfToken) -> ServerResponse
    ): ServerResponse {
        val csrfToken = req.attribute(CsrfToken::class.java.name).map { it as Mono<CsrfToken> }.get().awaitSingle()
        return block(csrfToken)
    }

    protected suspend fun handleError(e: Error): ServerResponse {
        return when (e) {
            is ValidationError -> ServerResponse.badRequest().buildAndAwait()
            is NotFoundError -> ServerResponse.notFound().buildAndAwait()
            else -> ServerResponse.status(INTERNAL_SERVER_ERROR).buildAndAwait()
        }
    }

    protected suspend fun respondHtml(rootComponent: WebComponent.() -> Unit): ServerResponse {
        return ServerResponse.ok().contentType(TEXT_HTML)
            .bodyValue(buildHtml { appComponent(template = rootComponent) }).awaitSingle()
    }

    protected suspend fun respondHtmlFragment(rootComponent: WebComponent.() -> Unit): ServerResponse {
        return ServerResponse.ok().contentType(TEXT_HTML).bodyValue(buildFragment(rootComponent)).awaitSingle()
    }
}
