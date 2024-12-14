package cr.edify.demo.todo.todos.web

import arrow.core.raise.fold
import arrow.core.raise.getOrElse
import arrow.core.raise.mapError
import arrow.core.raise.toEither
import cr.edify.demo.todo.todos.model.Todo
import cr.edify.demo.todo.todos.service.TodosService
import cr.edify.demo.todo.todos.web.components.editTodoComponent
import cr.edify.demo.todo.todos.web.components.todosComponent
import cr.edify.demo.todo.web.AbstractHandler
import kotlinx.coroutines.flow.Flow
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

@Component
class TodosHandler(private val todosService: TodosService) : AbstractHandler() {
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

    suspend fun index(req: ServerRequest): ServerResponse {
        return ServerResponse.temporaryRedirect(URI("/todos")).buildAndAwait()
    }

    suspend fun all(req: ServerRequest): ServerResponse {
        return todosService.findAll().fold(::handleError) { todos: Flow<Todo> ->
            withCsrfToken(req) { csrfToken ->
                respondHtml { todosComponent(todos, csrfToken) }
            }
        }
    }

    suspend fun create(req: ServerRequest): ServerResponse {
        return todosService.create(req.awaitBody<TodoForm>().task).fold(::handleError) { todo: Todo ->
            withCsrfToken(req) { csrfToken -> respondHtmlFragment { editTodoComponent(todo, csrfToken) } }
        }
    }

    suspend fun delete(req: ServerRequest): ServerResponse {
        val id = UUID.fromString(req.pathVariable("id"))

        return todosService.delete(id).fold(::handleError) { ServerResponse.ok().buildAndAwait() }
    }

    suspend fun update(req: ServerRequest): ServerResponse {
        val id = UUID.fromString(req.pathVariable("id"))

        return todosService.update(req.awaitBody<TodoForm>().toTodo(id)).fold(::handleError) { todo: Todo ->
            withCsrfToken(req) { csrfToken -> respondHtmlFragment { editTodoComponent(todo, csrfToken) } }
        }
    }
}
