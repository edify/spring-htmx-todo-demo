package cr.edify.demo.todo.config.security

import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.ReactiveSecurityContextHolder
import org.springframework.stereotype.Component

@Component
class AuthenticationFacadeImpl : AuthenticationFacade {
    override suspend fun getAuthentication(): Authentication {
        return ReactiveSecurityContextHolder.getContext()
            .map { secContext -> secContext.authentication }
            .awaitSingle()
    }
}
