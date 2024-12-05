package cr.edify.demo.todo.todos.repository

import cr.edify.demo.jooq.tables.Todos.Companion.TODOS
import cr.edify.demo.jooq.tables.records.TodosRecord
import cr.edify.demo.todo.todos.model.Todo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitSingle
import org.jooq.DSLContext
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class TodosRepositoryImpl(private val jooq: DSLContext) : TodosRepository {
    override suspend fun save(todo: Todo): Todo {
        return jooq.insertInto(TODOS).set(TodosRecord(todo.id, todo.task, todo.completed))
            .returning().awaitSingle().into(Todo::class.java)
    }

    override fun findAll(): Flow<Todo> {
        return jooq.select(TODOS).from(TODOS)
            .orderBy(TODOS.CREATED_AT.asc()).asFlow()
            .map { r -> r.into(Todo::class.java) }
    }

    override suspend fun delete(id: UUID) {
        jooq.delete(TODOS).where(TODOS.ID.eq(id)).awaitSingle()
    }

    override suspend fun update(todo: Todo): Todo {
        return jooq.update(TODOS).set(TodosRecord(todo.id, todo.task, todo.completed))
            .where(TODOS.ID.eq(todo.id)).returning().awaitSingle().into(Todo::class.java)
    }
}
