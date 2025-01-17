package cr.edify.demo.todo.common.r2dbc

import io.r2dbc.spi.Readable
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.TableField
import org.springframework.r2dbc.core.DatabaseClient

fun <T> Readable.get(jooqField: TableField<*, T?>): T {
    return this.get(jooqField.name, jooqField.type)!!
}

suspend fun <T> DatabaseClient.GenericExecuteSpec.awaitList(mappingFunction: MappingFunction<T>): List<T> {
    return this.map(mappingFunction).all().collectList().awaitSingle()
}
