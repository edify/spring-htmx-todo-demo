package cr.edify.demo.todo.todos

import cr.edify.demo.todo.web.components.appComponent
import cr.edify.demo.todo.web.components.buildHtml
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.http.MediaType.APPLICATION_FORM_URLENCODED_VALUE
import org.springframework.http.MediaType.TEXT_HTML_VALUE
import org.springframework.security.web.server.csrf.CsrfToken
import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.ResponseBody
import reactor.core.publisher.Mono
import java.util.UUID

@Controller
class TodosController(private val todosService: TodosService) {
    @GetMapping("/")
    suspend fun index() = "redirect:/todos"

    @GetMapping("/todos", produces = [TEXT_HTML_VALUE])
    @ResponseBody
    suspend fun all(@ModelAttribute("_csrf") csrfTokenProvider: Mono<CsrfToken>): String {
        val todos = todosService.findAll().toList()
        val csrfToken = csrfTokenProvider.awaitSingle()

        return buildHtml {
            appComponent("TODOS") { todosComponent(todos, csrfToken) }
        }
    }

    @PostMapping(
        "/todos",
        consumes = [APPLICATION_FORM_URLENCODED_VALUE],
        produces = [TEXT_HTML_VALUE]
    )
    @ResponseBody
    suspend fun create(todoForm: TodoForm, @ModelAttribute("_csrf") csrfTokenProvider: Mono<CsrfToken>): String {
        val newTodo = todosService.create(todoForm.task)
        val csrfToken = csrfTokenProvider.awaitSingle()

        return buildHtml { editTodoComponent(newTodo, csrfToken) }
    }

    @DeleteMapping("/todos/{id}")
    @ResponseBody
    suspend fun delete(@PathVariable id: UUID): String {
        todosService.delete(id)
        return ""
    }

    @PutMapping(
        "/todos/{id}",
        consumes = [APPLICATION_FORM_URLENCODED_VALUE],
        produces = [TEXT_HTML_VALUE]
    )
    @ResponseBody
    suspend fun update(
        @PathVariable("id") id: UUID,
        todoForm: TodoForm,
        @ModelAttribute("_csrf") csrfTokenProvider: Mono<CsrfToken>
    ): String {
        val todo = todosService.update(todoForm.toTodo(id))
        val csrfToken = csrfTokenProvider.awaitSingle()

        return buildHtml { editTodoComponent(todo, csrfToken) }
    }
}
