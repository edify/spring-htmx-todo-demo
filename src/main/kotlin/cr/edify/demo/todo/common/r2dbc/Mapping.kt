package cr.edify.demo.todo.common.r2dbc

import cr.edify.demo.jooq.tables.Todos.Companion.TODOS
import cr.edify.demo.todo.common.model.Id
import cr.edify.demo.todo.common.model.UserId
import cr.edify.demo.todo.todos.model.Todo
import io.r2dbc.spi.Readable
import java.util.function.Function

typealias MappingFunction<T> = Function<Readable, T>

val todoMappingFunction = MappingFunction { readable ->
    Todo(
        Id(readable.get(TODOS.ID)),
        readable.get(TODOS.TASK),
        UserId(readable.get(TODOS.OWNER_ID)),
        readable.get(TODOS.COMPLETED)
    )
}
