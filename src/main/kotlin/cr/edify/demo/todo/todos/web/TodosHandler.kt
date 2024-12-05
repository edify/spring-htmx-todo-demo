package cr.edify.demo.todo.todos.web

import cr.edify.demo.todo.todos.service.TodosService
import cr.edify.demo.todo.todos.web.components.editTodoComponent
import cr.edify.demo.todo.todos.web.components.todosComponent
import cr.edify.demo.todo.web.components.appComponent
import cr.edify.demo.todo.web.components.buildFragment
import cr.edify.demo.todo.web.components.buildHtml
import kotlinx.coroutines.reactive.awaitFirst
import kotlinx.coroutines.runBlocking
import org.springframework.context.annotation.Bean
import org.springframework.http.MediaType.APPLICATION_JSON
import org.springframework.http.MediaType.TEXT_HTML
import org.springframework.security.web.server.csrf.CsrfToken
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.server.ServerRequest
import org.springframework.web.reactive.function.server.ServerResponse
import org.springframework.web.reactive.function.server.awaitBody
import org.springframework.web.reactive.function.server.bodyValueAndAwait
import org.springframework.web.reactive.function.server.buildAndAwait
import org.springframework.web.reactive.function.server.coRouter
import reactor.core.publisher.Mono
import java.net.URI
import java.util.UUID

@Component
class TodosHandler(private val todosService: TodosService) {
    @Bean
    fun router() = coRouter {
        GET("/", ::index)
        GET("/todos", ::all)
        accept(APPLICATION_JSON).nest {
            POST("/todos", ::create)
            DELETE("/todos/{id}", ::delete)
            PUT("/todos/{id}", ::update)
        }
    }

    @Suppress("UNCHECKED_CAST")
    fun getCsrfToken(req: ServerRequest): CsrfToken {
        val csrfToken = req.attribute(CsrfToken::class.java.name).map { it as Mono<CsrfToken> }
        return runBlocking { csrfToken.get().awaitFirst() }
    }

    suspend fun index(req: ServerRequest): ServerResponse {
        return ServerResponse.temporaryRedirect(URI("/todos")).buildAndAwait()
    }

    suspend fun all(req: ServerRequest): ServerResponse {
        val todos = todosService.findAll()

        return ServerResponse.ok().contentType(TEXT_HTML).bodyValueAndAwait(buildHtml {
            appComponent { todosComponent(todos, getCsrfToken(req)) }
        })
    }

    suspend fun create(req: ServerRequest): ServerResponse {
        val newTodo = todosService.create(req.awaitBody<TodoForm>().task)

        return ServerResponse.ok().contentType(TEXT_HTML)
            .bodyValueAndAwait(buildFragment { editTodoComponent(newTodo, getCsrfToken(req)) })
    }

    suspend fun delete(req: ServerRequest): ServerResponse {
        val id = UUID.fromString(req.pathVariable("id"))

        todosService.delete(id)

        return ServerResponse.ok().contentType(TEXT_HTML).buildAndAwait()
    }

    suspend fun update(req: ServerRequest): ServerResponse {
        val id = UUID.fromString(req.pathVariable("id"))
        val todo = todosService.update(req.awaitBody<TodoForm>().toTodo(id))

        return ServerResponse.ok().contentType(TEXT_HTML)
            .bodyValueAndAwait(buildFragment { editTodoComponent(todo, getCsrfToken(req)) })
    }
}
