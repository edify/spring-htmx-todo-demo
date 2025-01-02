package cr.edify.demo.todo.config.jooq

import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.jooq.impl.DefaultConfiguration
import org.springframework.boot.autoconfigure.jooq.JooqProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
@EnableConfigurationProperties(JooqProperties::class)
class JooqConfig {

    @Bean
    fun dslContext(configuration: org.jooq.Configuration): DSLContext {
        return DSL.using(configuration)
    }

    @Bean
    fun jooqConfiguration(
        properties: JooqProperties,
    ): DefaultConfiguration {
        System.setProperty("org.jooq.no-logo", "true")
        System.setProperty("org.jooq.no-tips", "true")

        return DefaultConfiguration().apply {
            set(properties.sqlDialect)
        }
    }
}
