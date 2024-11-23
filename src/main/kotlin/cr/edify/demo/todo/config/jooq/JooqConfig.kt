package cr.edify.demo.todo.config.jooq

import io.r2dbc.spi.ConnectionFactory
import org.jooq.ExecuteListenerProvider
import org.jooq.impl.DefaultConfiguration
import org.jooq.impl.DefaultDSLContext
import org.jooq.impl.DefaultExecuteListenerProvider
import org.springframework.beans.factory.ObjectProvider
import org.springframework.boot.autoconfigure.jooq.DefaultConfigurationCustomizer
import org.springframework.boot.autoconfigure.jooq.ExceptionTranslatorExecuteListener
import org.springframework.boot.autoconfigure.jooq.JooqProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.annotation.Order
import org.springframework.r2dbc.connection.TransactionAwareConnectionFactoryProxy
import java.util.Objects

@Configuration
@EnableConfigurationProperties(JooqProperties::class)
class JooqConfig {

    @Bean
    @Order(0)
    fun jooqExceptionTranslatorExecuteListenerProvider(exceptionTranslatorExecuteListener: ExceptionTranslatorExecuteListener): DefaultExecuteListenerProvider {
        return DefaultExecuteListenerProvider(exceptionTranslatorExecuteListener)
    }

    @Bean
    fun jooqExceptionTranslator(): ExceptionTranslatorExecuteListener {
        return ExceptionTranslatorExecuteListener.DEFAULT
    }

    @Bean
    fun dslContext(configuration: org.jooq.Configuration): DefaultDSLContext {
        return DefaultDSLContext(configuration)
    }

    @Bean
    fun jooqConfiguration(
        properties: JooqProperties,
        connectionFactory: ConnectionFactory,
        executeListenerProviders: ObjectProvider<ExecuteListenerProvider>,
        configurationCustomizers: ObjectProvider<DefaultConfigurationCustomizer>
    ): DefaultConfiguration {
        val configuration = DefaultConfiguration()
        configuration.set(TransactionAwareConnectionFactoryProxy(connectionFactory))
        configuration.set(properties.sqlDialect)
        Objects.requireNonNull(configuration)
        configuration.set(*executeListenerProviders.orderedStream().toList().toTypedArray())
        configurationCustomizers.orderedStream()
            .forEach { customizer -> customizer.customize(configuration) }
        return configuration
    }
}
