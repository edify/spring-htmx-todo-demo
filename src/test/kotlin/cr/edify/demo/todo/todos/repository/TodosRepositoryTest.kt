package cr.edify.demo.todo.todos.repository

import arrow.core.raise.toEither
import com.github.f4b6a3.uuid.UuidCreator
import cr.edify.demo.jooq.tables.references.TODOS
import cr.edify.demo.todo.errors.IntegrityConstraintViolationError
import cr.edify.demo.todo.errors.NotFoundError
import cr.edify.demo.todo.errors.UnknownDataAccessError
import cr.edify.demo.todo.todos.model.Todo
import cr.edify.demo.todo.todos.model.toRecord
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.equals.shouldBeEqual
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeTypeOf
import org.jooq.SQLDialect
import org.jooq.exception.DataAccessException
import org.jooq.exception.IntegrityConstraintViolationException
import org.jooq.exception.NoDataFoundException
import org.jooq.impl.DSL
import org.jooq.tools.jdbc.MockConnection
import org.jooq.tools.jdbc.MockDataProvider
import org.jooq.tools.jdbc.MockExecuteContext
import org.jooq.tools.jdbc.MockResult
import java.util.UUID

class TodosRepositoryTest : FunSpec({
    coroutineTestScope = true

    val todo = Todo(UuidCreator.getTimeOrderedEpoch(), "task", false)
    val insertSQL =
        "insert into \"public\".\"todos\" (\"id\", \"task\", \"completed\") values (cast(? as uuid), ?, ?) returning \"public\".\"todos\".\"id\", \"public\".\"todos\".\"task\", \"public\".\"todos\".\"completed\", \"public\".\"todos\".\"created_at\""
    val selectSQL =
        "select \"public\".\"todos\".\"id\", \"public\".\"todos\".\"task\", \"public\".\"todos\".\"completed\", \"public\".\"todos\".\"created_at\" from \"public\".\"todos\" order by \"public\".\"todos\".\"created_at\" asc"
    val deleteSQL =
        "delete from \"public\".\"todos\" where \"public\".\"todos\".\"id\" = cast(? as uuid) returning \"public\".\"todos\".\"id\""
    val updateSQL =
        "update \"public\".\"todos\" set \"id\" = cast(? as uuid), \"task\" = ?, \"completed\" = ? where \"public\".\"todos\".\"id\" = cast(? as uuid) returning \"public\".\"todos\".\"id\", \"public\".\"todos\".\"task\", \"public\".\"todos\".\"completed\", \"public\".\"todos\".\"created_at\""

    fun assertUpdateQueryAndBindings(context: MockExecuteContext) {
        context.sql().shouldBe(updateSQL)
        context.batch().shouldBeFalse()
        context.bindings().size.shouldBe(4)
        context.bindings()[0].shouldBe(todo.id)
        context.bindings()[1].shouldBe(todo.task)
        context.bindings()[2].shouldBe(todo.completed)
        context.bindings()[3].shouldBe(todo.id)
    }

    fun assertInsertQueryAndBindings(context: MockExecuteContext) {
        context.sql().shouldBe(insertSQL)
        context.batch().shouldBeFalse()
        context.bindings().size.shouldBe(3)
        context.bindings()[0].shouldBe(todo.id)
        context.bindings()[1].shouldBe(todo.task)
        context.bindings()[2].shouldBe(todo.completed)
    }

    fun assertSelectQueryAndBindings(context: MockExecuteContext) {
        context.sql().shouldBe(selectSQL)
        context.batch().shouldBeFalse()
    }

    fun assertDeleteQueryAndBindings(context: MockExecuteContext) {
        context.sql().shouldBe(deleteSQL)
        context.batch().shouldBeFalse()
    }

    fun withMockDataProvider(mockDataProvider: MockDataProvider): TodosRepository {
        val mockConnection = MockConnection(mockDataProvider)
        val jooq = DSL.using(mockConnection, SQLDialect.POSTGRES)
        return TodosRepositoryImpl(jooq)
    }

    context("save") {
        test("saving a todo without errors should return the same todo") {
            val repository = withMockDataProvider { context ->
                assertInsertQueryAndBindings(context)
                arrayOf(MockResult(todo.toRecord()))
            }

            repository.save(todo).toEither().shouldBeRight(todo)
        }

        test("saving a todo should return IntegrityConstraintViolationError if IntegrityConstraintViolationException is thrown") {
            val e = IntegrityConstraintViolationException("some constraint violation")
            val repository = withMockDataProvider { context ->
                assertInsertQueryAndBindings(context)
                throw e
            }

            repository.save(todo).toEither().shouldBeLeft()
                .shouldBeTypeOf<IntegrityConstraintViolationError>().cause.shouldBe(e)
        }

        test("saving a todo should return UnknownDataAccessError if an unhandled exception is thrown") {
            val e = DataAccessException("some error")
            val repository = withMockDataProvider { context ->
                assertInsertQueryAndBindings(context)
                throw e
            }

            repository.save(todo).toEither().shouldBeLeft()
                .shouldBeTypeOf<UnknownDataAccessError>().cause.shouldBe(e)
        }
    }

    context("findAll") {
        test("find all should return an empty result when no data available") {
            val repository = withMockDataProvider {
                val dsl = DSL.using(SQLDialect.POSTGRES)

                assertSelectQueryAndBindings(it)
                arrayOf(MockResult(0, dsl.newResult(TODOS)))
            }

            val result = repository.findAll()

            result.toEither().shouldBeRight().shouldBeEmpty()
        }

        test("find all should return all todos") {
            val todos = listOf(
                Todo(UuidCreator.getTimeOrderedEpoch(), "task1", false),
                Todo(UuidCreator.getTimeOrderedEpoch(), "task2", false),
                Todo(UuidCreator.getTimeOrderedEpoch(), "task3", false)
            )
            val repository = withMockDataProvider { context ->
                val dsl = DSL.using(SQLDialect.POSTGRES)
                val result = dsl.newResult(TODOS)

                assertSelectQueryAndBindings(context)
                todos.map(Todo::toRecord).forEach { r -> result.add(r) }
                arrayOf(MockResult(3, result))
            }

            val result = repository.findAll()

            result.toEither().shouldBeRight().shouldNotBeEmpty().shouldContainAll(todos)
        }

        test("find all should return UnknownDataAccessError an unhandled exception is thrown") {
            val e = DataAccessException("some error")
            val repository = withMockDataProvider { context ->
                assertSelectQueryAndBindings(context)
                throw e
            }

            val result = repository.findAll()

            result.toEither().shouldBeLeft().shouldBeTypeOf<UnknownDataAccessError>().cause.shouldBe(e)
        }
    }

    context("delete") {
        test("delete should delete a todo if it exists") {
            val todoId = UuidCreator.getTimeOrderedEpoch()
            val repository = withMockDataProvider { context ->
                val dsl = DSL.using(SQLDialect.POSTGRES)
                val result = dsl.newResult(TODOS.ID)

                assertDeleteQueryAndBindings(context)
                context.bindings()[0].shouldBeTypeOf<UUID>().shouldBeEqual(todoId)

                result.add(dsl.newRecord(TODOS.ID).values(context.bindings()[0] as UUID))
                arrayOf(MockResult(1, result))
            }

            val result = repository.delete(todoId)

            result.toEither().shouldBeRight().shouldBeEqual(todoId)
        }

        test("delete should return NotFoundError if no todo exist with the given id") {
            val todoId = UuidCreator.getTimeOrderedEpoch()
            val repository = withMockDataProvider { context ->
                val dsl = DSL.using(SQLDialect.POSTGRES)
                val result = dsl.newResult(TODOS.ID)

                assertDeleteQueryAndBindings(context)
                context.bindings()[0].shouldBeTypeOf<UUID>().shouldBeEqual(todoId)

                arrayOf(MockResult(0, result))
            }

            val result = repository.delete(todoId)

            result.toEither().shouldBeLeft().shouldBeTypeOf<NotFoundError>()
        }

        test("delete should return NotFoundError if NoDataFoundException is thrown") {
            val todoId = UuidCreator.getTimeOrderedEpoch()
            val e = NoDataFoundException("some error")
            val repository = withMockDataProvider { context ->
                assertDeleteQueryAndBindings(context)
                context.bindings()[0].shouldBeTypeOf<UUID>().shouldBeEqual(todoId)

                throw e
            }

            val result = repository.delete(todoId)

            result.toEither().shouldBeLeft().shouldBeTypeOf<NotFoundError>()
        }

        test("delete should return IntegrityConstraintViolationError if IntegrityConstraintViolationException is thrown") {
            val todoId = UuidCreator.getTimeOrderedEpoch()
            val e = IntegrityConstraintViolationException("some error")
            val repository = withMockDataProvider { context ->
                assertDeleteQueryAndBindings(context)
                context.bindings()[0].shouldBeTypeOf<UUID>().shouldBeEqual(todoId)

                throw e
            }

            val result = repository.delete(todoId)

            result.toEither().shouldBeLeft().shouldBeTypeOf<IntegrityConstraintViolationError>()
        }

        test("delete should return UnknownDataAccessError if an unhandled exception is thrown") {
            val todoId = UuidCreator.getTimeOrderedEpoch()
            val e = Exception("some error")
            val repository = withMockDataProvider { context ->
                assertDeleteQueryAndBindings(context)
                context.bindings()[0].shouldBeTypeOf<UUID>().shouldBeEqual(todoId)

                throw e
            }

            val result = repository.delete(todoId)

            result.toEither().shouldBeLeft().shouldBeTypeOf<UnknownDataAccessError>().cause.shouldBe(e)
        }
    }

    context("update") {
        test("updating a todo without errors should return the same todo") {
            val repository = withMockDataProvider { context ->
                assertUpdateQueryAndBindings(context)
                arrayOf(MockResult(todo.toRecord()))
            }

            repository.update(todo).toEither().shouldBeRight(todo)
        }

        test("updating a todo should return IntegrityConstraintViolationError if IntegrityConstraintViolationException is thrown") {
            val e = IntegrityConstraintViolationException("some constraint violation")
            val repository = withMockDataProvider { context ->
                assertUpdateQueryAndBindings(context)
                throw e
            }

            repository.update(todo).toEither().shouldBeLeft()
                .shouldBeTypeOf<IntegrityConstraintViolationError>().cause.shouldBe(e)
        }

        test("updating a todo should return UnknownDataAccessError if an unhandled exception is thrown") {
            val e = DataAccessException("some error")
            val repository = withMockDataProvider { context ->
                assertUpdateQueryAndBindings(context)
                throw e
            }

            repository.update(todo).toEither().shouldBeLeft()
                .shouldBeTypeOf<UnknownDataAccessError>().cause.shouldBe(e)
        }
    }
})
