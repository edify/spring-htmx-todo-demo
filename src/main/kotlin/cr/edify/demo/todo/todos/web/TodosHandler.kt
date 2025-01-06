package cr.edify.demo.todo.todos.web

import arrow.core.raise.fold
import cr.edify.demo.todo.common.model.Id
import cr.edify.demo.todo.config.security.AuthenticationFacade
import cr.edify.demo.todo.todos.model.CreateTodoDto
import cr.edify.demo.todo.todos.model.Todo
import cr.edify.demo.todo.todos.model.UpdateTodoDto
import cr.edify.demo.todo.todos.service.TodosService
import cr.edify.demo.todo.todos.web.components.editTodoComponent
import cr.edify.demo.todo.todos.web.components.todosComponent
import cr.edify.demo.todo.web.AbstractHandler
import io.github.oshai.kotlinlogging.KotlinLogging
import io.micrometer.core.instrument.kotlin.asContextElement
import io.micrometer.observation.ObservationRegistry
import org.springframework.context.annotation.Bean
import org.springframework.http.MediaType.APPLICATION_JSON
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.server.ServerRequest
import org.springframework.web.reactive.function.server.ServerResponse
import org.springframework.web.reactive.function.server.awaitBody
import org.springframework.web.reactive.function.server.buildAndAwait
import org.springframework.web.reactive.function.server.coRouter
import java.net.URI
import java.util.UUID

private val logger = KotlinLogging.logger {}

private const val ID = "id"

@Component
class TodosHandler(
    private val todosService: TodosService,
    private val observationRegistry: ObservationRegistry,
    private val authenticationFacade: AuthenticationFacade
) :
    AbstractHandler() {
    @Bean
    fun router() = coRouter {
        context { observationRegistry.asContextElement() }
        GET("/", ::index)
        GET("/todos", ::all)
        accept(APPLICATION_JSON).nest {
            POST("/todos", ::create)
            DELETE("/todos/{$ID}", ::delete)
            PUT("/todos/{$ID}", ::update)
        }
    }

    suspend fun index(req: ServerRequest): ServerResponse {
        return ServerResponse.temporaryRedirect(URI("/todos")).buildAndAwait()
    }

    suspend fun all(req: ServerRequest): ServerResponse {
        return todosService.findAllByOwner().fold(::handleError) { todos ->
            withCsrfToken(req) { csrfToken ->
                respondHtml { todosComponent(todos, csrfToken) }
            }
        }
    }

    suspend fun create(req: ServerRequest): ServerResponse {
        return todosService.create(req.awaitBody<CreateTodoDto>()).fold(::handleError) { todo: Todo ->
            withCsrfToken(req) { csrfToken -> respondHtmlFragment { editTodoComponent(todo, csrfToken) } }
        }
    }

    suspend fun delete(req: ServerRequest): ServerResponse {
        val id = Id(UUID.fromString(req.pathVariable(ID)))

        return todosService.delete(id).fold(::handleError) { ServerResponse.ok().buildAndAwait() }
    }

    suspend fun update(req: ServerRequest): ServerResponse {
        val id = UUID.fromString(req.pathVariable(ID))

        return todosService.update(req.awaitBody<UpdateTodoDto>()).fold(::handleError) { todo: Todo ->
            withCsrfToken(req) { csrfToken -> respondHtmlFragment { editTodoComponent(todo, csrfToken) } }
        }
    }
}
