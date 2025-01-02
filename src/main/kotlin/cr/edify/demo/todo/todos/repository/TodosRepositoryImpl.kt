package cr.edify.demo.todo.todos.repository

import arrow.core.raise.Effect
import arrow.core.raise.catch
import arrow.core.raise.effect
import cr.edify.demo.jooq.tables.Todos.Companion.TODOS
import cr.edify.demo.todo.errors.DataAccessError
import cr.edify.demo.todo.errors.IntegrityConstraintViolationError
import cr.edify.demo.todo.errors.NotFoundError
import cr.edify.demo.todo.errors.UnknownDataAccessError
import cr.edify.demo.todo.repository.BaseRepository
import cr.edify.demo.todo.todos.model.Todo
import cr.edify.demo.todo.todos.model.toRecord
import io.r2dbc.spi.ConnectionFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import org.jooq.DSLContext
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.dao.EmptyResultDataAccessException
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.r2dbc.core.awaitRowsUpdated
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class TodosRepositoryImpl(private val jooq: DSLContext, databaseClient: DatabaseClient) :
    TodosRepository, BaseRepository(databaseClient) {

    override suspend fun save(todo: Todo): Effect<DataAccessError, Long> {
        return effect {
            catch({
                query(jooq.insertInto(TODOS).set(todo.toRecord())).fetch().awaitRowsUpdated()
            }) { t: Throwable ->
                when (t) {
                    is DataIntegrityViolationException -> raise(IntegrityConstraintViolationError(t))
                    else -> raise(UnknownDataAccessError(t))
                }
            }
        }
    }

    override suspend fun findAll(): Effect<DataAccessError, List<Todo>> {
        return effect {
            catch({
                query(jooq.selectFrom(TODOS).orderBy(TODOS.CREATED_AT.asc()))
                    .mapProperties(Todo::class.java).all().asFlow().toList()
            }) { t: Throwable -> raise(UnknownDataAccessError(t)) }
        }
    }

    override suspend fun delete(id: UUID): Effect<DataAccessError, Long> {
        return effect {
            catch({
                query(jooq.delete(TODOS).where(TODOS.ID.eq(id)).returning(TODOS.ID))
                    .fetch()
                    .awaitRowsUpdated()
            }) { t: Throwable ->
                when (t) {
                    is EmptyResultDataAccessException -> raise(NotFoundError)
                    is DataIntegrityViolationException -> raise(IntegrityConstraintViolationError(t))
                    else -> raise(UnknownDataAccessError(t))
                }
            }
        }
    }

    override suspend fun update(todo: Todo): Effect<DataAccessError, Long> {
        return effect {
            catch({
                query(jooq.update(TODOS).set(todo.toRecord()).where(TODOS.ID.eq(todo.id)).returning())
                    .fetch()
                    .awaitRowsUpdated()
            }) { t: Throwable ->
                when (t) {
                    is DataIntegrityViolationException -> raise(IntegrityConstraintViolationError(t))
                    else -> raise(UnknownDataAccessError(t))
                }
            }
        }
    }
}
