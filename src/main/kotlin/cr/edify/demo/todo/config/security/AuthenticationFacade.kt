package cr.edify.demo.todo.config.security

import org.springframework.security.core.Authentication

interface AuthenticationFacade {
    suspend fun getAuthentication(): Authentication
}
