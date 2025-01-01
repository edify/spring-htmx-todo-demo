package cr.edify.demo.todo.todos.repository

import arrow.core.raise.Effect
import arrow.core.raise.catch
import arrow.core.raise.effect
import cr.edify.demo.jooq.tables.Todos.Companion.TODOS
import cr.edify.demo.todo.errors.DataAccessError
import cr.edify.demo.todo.errors.IntegrityConstraintViolationError
import cr.edify.demo.todo.errors.NotFoundError
import cr.edify.demo.todo.errors.UnknownDataAccessError
import cr.edify.demo.todo.todos.model.Todo
import cr.edify.demo.todo.todos.model.toRecord
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.DSLContext
import org.jooq.exception.IntegrityConstraintViolationException
import org.jooq.exception.NoDataFoundException
import org.springframework.stereotype.Repository
import reactor.kotlin.core.publisher.toMono
import java.util.UUID

@Repository
class TodosRepositoryImpl(private val jooq: DSLContext) : TodosRepository {
    override suspend fun save(todo: Todo): Effect<DataAccessError, Todo> {
        return effect {
            catch({
                jooq.insertInto(TODOS).set(todo.toRecord())
                    .returning().toMono().awaitSingle().into(Todo::class.java)
            }) { t: Throwable ->
                when (t) {
                    is IntegrityConstraintViolationException -> raise(IntegrityConstraintViolationError(t))
                    else -> raise(UnknownDataAccessError(t))
                }
            }
        }
    }

    override suspend fun findAll(): Effect<DataAccessError, List<Todo>> {
        return effect {
            catch({
                jooq.selectFrom(TODOS)
                    .orderBy(TODOS.CREATED_AT.asc())
                    .asFlow()
                    .map { it.into(Todo::class.java) }
                    .toList()
            }) { t: Throwable -> raise(UnknownDataAccessError(t)) }
        }
    }

    override suspend fun delete(id: UUID): Effect<DataAccessError, UUID> {
        return effect {
            catch({
                jooq.delete(TODOS).where(TODOS.ID.eq(id)).returning(TODOS.ID).toMono().awaitSingle().id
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
                jooq.update(TODOS).set(todo.toRecord())
                    .where(TODOS.ID.eq(todo.id)).returning().toMono().awaitSingle().into(Todo::class.java)
            }) { t: Throwable ->
                when (t) {
                    is IntegrityConstraintViolationException -> raise(IntegrityConstraintViolationError(t))
                    else -> raise(UnknownDataAccessError(t))
                }
            }
        }
    }
}
