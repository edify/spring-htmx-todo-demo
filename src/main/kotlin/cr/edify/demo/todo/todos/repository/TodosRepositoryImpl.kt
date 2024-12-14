package cr.edify.demo.todo.todos.repository

import arrow.core.raise.Effect
import arrow.core.raise.catch
import arrow.core.raise.effect
import cr.edify.demo.jooq.tables.Todos.Companion.TODOS
import cr.edify.demo.jooq.tables.records.TodosRecord
import cr.edify.demo.todo.errors.DataAccessError
import cr.edify.demo.todo.errors.IntegrityConstraintViolationError
import cr.edify.demo.todo.errors.NotFoundError
import cr.edify.demo.todo.errors.UnknownDataAccessError
import cr.edify.demo.todo.todos.model.Todo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitSingle
import org.jooq.DSLContext
import org.jooq.exception.IntegrityConstraintViolationException
import org.jooq.exception.NoDataFoundException
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class TodosRepositoryImpl(private val jooq: DSLContext) : TodosRepository {
    override suspend fun save(todo: Todo): Effect<DataAccessError, Todo> {
        return effect {
            catch({
                jooq.insertInto(TODOS).set(TodosRecord(todo.id, todo.task, todo.completed))
                    .returning().awaitSingle().into(Todo::class.java)
            }) { t: Throwable ->
                when (t) {
                    is IntegrityConstraintViolationException -> raise(IntegrityConstraintViolationError(t))
                    else -> raise(UnknownDataAccessError(t))
                }
            }
        }
    }

    override fun findAll(): Effect<DataAccessError, Flow<Todo>> {
        return effect {
            catch({
                jooq.select(TODOS).from(TODOS)
                    .orderBy(TODOS.CREATED_AT.asc()).asFlow()
                    .map { it.into(Todo::class.java) }
            }) { t: Throwable -> raise(UnknownDataAccessError(t)) }
        }
    }

    override suspend fun delete(id: UUID): Effect<DataAccessError, Unit> {
        return effect {
            catch({
                jooq.delete(TODOS).where(TODOS.ID.eq(id)).returning().awaitSingle()
            }) { t: Throwable ->
                when (t) {
                    is NoSuchElementException -> raise(NotFoundError)
                    is NoDataFoundException -> raise(NotFoundError)
                    is IntegrityConstraintViolationException -> raise(IntegrityConstraintViolationError(t))
                    else -> raise(UnknownDataAccessError(t))
                }
            }
        }
    }

    override suspend fun update(todo: Todo): Effect<DataAccessError, Todo> {
        return effect {
            catch({
                jooq.update(TODOS).set(TodosRecord(todo.id, todo.task, todo.completed))
                    .where(TODOS.ID.eq(todo.id)).returning().awaitSingle().into(Todo::class.java)
            }) { t: Throwable ->
                when (t) {
                    is IntegrityConstraintViolationException -> raise(IntegrityConstraintViolationError(t))
                    else -> raise(UnknownDataAccessError(t))
                }
            }
        }
    }
}
