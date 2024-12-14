package cr.edify.demo.todo.todos.repository

import arrow.core.raise.toEither
import com.github.f4b6a3.uuid.UuidCreator
import cr.edify.demo.jooq.tables.records.TodosRecord
import cr.edify.demo.todo.errors.IntegrityConstraintViolationError
import cr.edify.demo.todo.errors.UnknownDataAccessError
import cr.edify.demo.todo.todos.model.Todo
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeTypeOf
import org.jooq.SQLDialect
import org.jooq.exception.DataAccessException
import org.jooq.exception.IntegrityConstraintViolationException
import org.jooq.impl.DSL
import org.jooq.tools.jdbc.MockConnection
import org.jooq.tools.jdbc.MockDataProvider
import org.jooq.tools.jdbc.MockExecuteContext
import org.jooq.tools.jdbc.MockResult

class TodosRepositoryTest : FunSpec({
    coroutineTestScope = true

    val todo = Todo(UuidCreator.getTimeOrderedEpoch(), "task", false)
    val insertSQL =
        "insert into \"public\".\"todos\" (\"id\", \"task\", \"completed\") values (cast(? as uuid), ?, ?) returning \"public\".\"todos\".\"id\", \"public\".\"todos\".\"task\", \"public\".\"todos\".\"completed\", \"public\".\"todos\".\"created_at\""

    fun assertInsertQueryAndBindings(context: MockExecuteContext) {
        context.sql().shouldBe(insertSQL)
        context.batch().shouldBeFalse()
        context.bindings().size.shouldBe(3)
        context.bindings()[0].shouldBe(todo.id)
        context.bindings()[1].shouldBe(todo.task)
        context.bindings()[2].shouldBe(todo.completed)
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
                arrayOf(MockResult(TodosRecord(todo.id, todo.task, todo.completed)))
            }

            repository.save(todo).toEither().shouldBeRight(todo)
        }

        test("saving a todo that throws IntegrityConstraintViolationException should return IntegrityConstraintViolationError") {
            val e = IntegrityConstraintViolationException("some constraint violation")
            val repository = withMockDataProvider { context ->
                assertInsertQueryAndBindings(context)
                throw e
            }

            repository.save(todo).toEither().shouldBeLeft()
                .shouldBeTypeOf<IntegrityConstraintViolationError>().cause.shouldBe(e)
        }

        test("saving a todo that throws an unknown exception should return UnknownDataAccessError") {
            val e = DataAccessException("some error")
            val repository = withMockDataProvider { context ->
                assertInsertQueryAndBindings(context)
                throw e
            }

            repository.save(todo).toEither().shouldBeLeft()
                .shouldBeTypeOf<UnknownDataAccessError>().cause.shouldBe(e)
        }
    }
})
