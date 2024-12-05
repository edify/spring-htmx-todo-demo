package cr.edify.demo.todo.todos

import com.ninjasquad.springmockk.MockkBean
import cr.edify.demo.todo.TestcontainersConfiguration
import cr.edify.demo.todo.todos.service.TodosService
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.ApplicationContext
import org.springframework.context.annotation.Import
import org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.mockOidcLogin
import org.springframework.security.test.web.reactive.server.SecurityMockServerConfigurers.springSecurity
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.reactive.server.WebTestClient

@SpringBootTest
@Import(TestcontainersConfiguration::class)
@ActiveProfiles("local")
class TodosControllerTests {

    @MockkBean
    private lateinit var todosService: TodosService

    private lateinit var client: WebTestClient

    @BeforeEach
    fun setup(context: ApplicationContext) {
        client = WebTestClient.bindToApplicationContext(context)
            .apply(springSecurity())
            .apply(mockOidcLogin())
            .build()
    }

    @Test
    @DisplayName("GET / should redirect to to /todos")
    fun testIndex() {
        client.get().uri("/").exchange()
            .expectHeader().location("/todos")
            .expectStatus().is3xxRedirection
    }
}
