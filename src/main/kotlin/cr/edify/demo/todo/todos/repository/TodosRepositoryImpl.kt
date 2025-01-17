package cr.edify.demo.todo.todos.repository

import arrow.core.raise.Effect
import arrow.core.raise.catch
import arrow.core.raise.effect
import cr.edify.demo.jooq.tables.Todos.Companion.TODOS
import cr.edify.demo.todo.common.model.Id
import cr.edify.demo.todo.common.model.UserId
import cr.edify.demo.todo.common.r2dbc.awaitList
import cr.edify.demo.todo.common.r2dbc.todoMappingFunction
import cr.edify.demo.todo.errors.DataAccessError
import cr.edify.demo.todo.errors.IntegrityConstraintViolationError
import cr.edify.demo.todo.errors.NotFoundError
import cr.edify.demo.todo.errors.UnknownDataAccessError
import cr.edify.demo.todo.repository.BaseRepository
import cr.edify.demo.todo.todos.model.Todo
import cr.edify.demo.todo.todos.model.toRecord
import org.jooq.DSLContext
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.dao.EmptyResultDataAccessException
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
class TodosRepositoryImpl(jooqDslContext: DSLContext, databaseClient: DatabaseClient) :
    TodosRepository, BaseRepository(jooqDslContext, databaseClient) {

    override suspend fun save(todo: Todo): Effect<DataAccessError, Long> {
        return effect {
            catch({
                updateQuery { insertInto(TODOS).set(todo.toRecord()).returning() }
            }) { t: Throwable ->
                when (t) {
                    is DataIntegrityViolationException -> raise(IntegrityConstraintViolationError(t))
                    else -> raise(UnknownDataAccessError(t))
                }
            }
        }
    }

    override suspend fun findAllByOwnerId(ownerId: UserId): Effect<DataAccessError, List<Todo>> {
        return effect {
            catch({
                query {
                    selectFrom(TODOS)
                        .where(TODOS.OWNER_ID.eq(ownerId.value))
                        .orderBy(TODOS.CREATED_AT.asc())
                }.awaitList(todoMappingFunction)
            }) { t: Throwable -> raise(UnknownDataAccessError(t)) }
        }
    }

    override suspend fun delete(id: Id): Effect<DataAccessError, Long> {
        return effect {
            catch({
                updateQuery { delete(TODOS).where(TODOS.ID.eq(id.value)).returning() }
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
                updateQuery {
                    update(TODOS).set(todo.toRecord())
                        .where(TODOS.ID.eq(todo.id.value)).returning()
                }
            }) { t: Throwable ->
                when (t) {
                    is DataIntegrityViolationException -> raise(IntegrityConstraintViolationError(t))
                    else -> raise(UnknownDataAccessError(t))
                }
            }
        }
    }
}
