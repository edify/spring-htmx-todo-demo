package cr.edify.demo.todo.config.security

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity
import org.springframework.security.config.web.server.ServerHttpSecurity
import org.springframework.security.config.web.server.invoke
import org.springframework.security.web.server.SecurityWebFilterChain

@Configuration
@EnableWebFluxSecurity
class SpringSecurityConfiguration {

    @Bean
    fun filterChain(http: ServerHttpSecurity): SecurityWebFilterChain {
        return http {
            authorizeExchange {
                authorize("/actuator/info", permitAll)
                authorize("/actuator/health", permitAll)
                authorize("/actuator/health/*", permitAll)
                authorize("/actuator/prometheus", permitAll)
                authorize(anyExchange, authenticated)
            }
            oauth2Login { }
        }
    }
}
