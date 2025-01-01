package cr.edify.demo.todo

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.testcontainers.containers.GenericContainer
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.grafana.LgtmStackContainer
import org.testcontainers.utility.DockerImageName

@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    fun postgresContainer(): PostgreSQLContainer<*> {
        return PostgreSQLContainer(DockerImageName.parse("postgres:17.2-alpine"))
            .withReuse(true)
            .withCreateContainerCmdModifier { cmd -> cmd.withHostName("spring-todo-postgresql") }
    }

    @Bean
    @ServiceConnection(name = "redis")
    fun redisContainer(): GenericContainer<*> {
        return GenericContainer(DockerImageName.parse("redis:7.4.1-alpine"))
            .withExposedPorts(6379)
            .withReuse(true)
            .withCreateContainerCmdModifier { cmd -> cmd.withHostName("spring-todo-redis") }
    }

    @Bean
    @ServiceConnection
    fun otlpContainer(): LgtmStackContainer {
        return LgtmStackContainer("grafana/otel-lgtm:0.8.1")
            .withReuse(true)
            .withCreateContainerCmdModifier { cmd -> cmd.withHostName("spring-todo-grafana") }
    }
}
