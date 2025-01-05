package cr.edify.demo.todo.todos.repository

import arrow.core.raise.toEither
import com.github.f4b6a3.uuid.UuidCreator
import cr.edify.demo.todo.errors.IntegrityConstraintViolationError
import cr.edify.demo.todo.errors.NotFoundError
import cr.edify.demo.todo.errors.UnknownDataAccessError
import cr.edify.demo.todo.todos.model.Todo
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.equals.shouldBeEqual
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeTypeOf
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.jooq.SQLDialect
import org.jooq.impl.DSL
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.dao.EmptyResultDataAccessException
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.r2dbc.core.DatabaseClient.GenericExecuteSpec
import org.springframework.r2dbc.core.FetchSpec
import org.springframework.r2dbc.core.RowsFetchSpec
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

class TodosRepositoryTest : FunSpec({
    coroutineTestScope = true

    val todo = Todo(UuidCreator.getTimeOrderedEpoch(), "task", false)
    val jooq = DSL.using(SQLDialect.POSTGRES)
    val databaseClient = mockk<DatabaseClient>()
    val repository: TodosRepository = TodosRepositoryImpl(jooq, databaseClient)

    val insertSQL =
        "insert into \"public\".\"todos\" (\"id\", \"task\", \"completed\") values (cast(:1 as uuid), :2, :3)"
    val selectSQL =
        "select \"public\".\"todos\".\"id\", \"public\".\"todos\".\"task\", \"public\".\"todos\".\"completed\", \"public\".\"todos\".\"created_at\" from \"public\".\"todos\" order by \"public\".\"todos\".\"created_at\" asc"
    val deleteSQL =
        "delete from \"public\".\"todos\" where \"public\".\"todos\".\"id\" = cast(:1 as uuid) returning \"public\".\"todos\".\"id\""
    val updateSQL =
        "update \"public\".\"todos\" set \"id\" = cast(:1 as uuid), \"task\" = :2, \"completed\" = :3 where \"public\".\"todos\".\"id\" = cast(:4 as uuid) returning \"public\".\"todos\".\"id\", \"public\".\"todos\".\"task\", \"public\".\"todos\".\"completed\", \"public\".\"todos\".\"created_at\""

    beforeEach {
        System.setProperty("org.jooq.no-logo", "true")
        System.setProperty("org.jooq.no-tips", "true")

        clearAllMocks()
    }

    context("save") {
        test("saving a todo without errors should return the same todo") {
            val mockExecStep = mockk<GenericExecuteSpec>()
            val fetchSpec = mockk<FetchSpec<Map<String, Any>>>()
            every { databaseClient.sql(insertSQL) } returns mockExecStep
            every { mockExecStep.bindValues(listOf(todo.id, todo.task, todo.completed)) } returns mockExecStep
            every { mockExecStep.fetch() } returns fetchSpec
            every { fetchSpec.rowsUpdated() } returns Mono.just(1L)

            repository.save(todo).toEither().shouldBeRight(1L)

            verify { databaseClient.sql(insertSQL) }
            verify { mockExecStep.bindValues(listOf(todo.id, todo.task, todo.completed)) }
            verify { mockExecStep.fetch() }
            verify { fetchSpec.rowsUpdated() }
        }

        test("saving a todo should return IntegrityConstraintViolationError if DataIntegrityViolationException is thrown") {
            val e = DataIntegrityViolationException("some constraint violation")
            val mockExecStep = mockk<GenericExecuteSpec>()
            val fetchSpec = mockk<FetchSpec<Map<String, Any>>>()
            every { databaseClient.sql(insertSQL) } returns mockExecStep
            every { mockExecStep.bindValues(listOf(todo.id, todo.task, todo.completed)) } returns mockExecStep
            every { mockExecStep.fetch() } returns fetchSpec
            every { fetchSpec.rowsUpdated() } returns Mono.error(e)

            repository.save(todo).toEither().shouldBeLeft()
                .shouldBeTypeOf<IntegrityConstraintViolationError>().cause.shouldBe(e)

            verify { databaseClient.sql(insertSQL) }
            verify { mockExecStep.bindValues(listOf(todo.id, todo.task, todo.completed)) }
            verify { mockExecStep.fetch() }
            verify { fetchSpec.rowsUpdated() }
        }


        test("saving a todo should return UnknownDataAccessError if an unhandled exception is thrown") {
            val e = Exception("some error")
            val mockExecStep = mockk<GenericExecuteSpec>()
            val fetchSpec = mockk<FetchSpec<Map<String, Any>>>()
            every { databaseClient.sql(insertSQL) } returns mockExecStep
            every { mockExecStep.bindValues(listOf(todo.id, todo.task, todo.completed)) } returns mockExecStep
            every { mockExecStep.fetch() } returns fetchSpec
            every { fetchSpec.rowsUpdated() } returns Mono.error(e)

            repository.save(todo).toEither().shouldBeLeft()
                .shouldBeTypeOf<UnknownDataAccessError>().cause.shouldBe(e)

            verify { databaseClient.sql(insertSQL) }
            verify { mockExecStep.bindValues(listOf(todo.id, todo.task, todo.completed)) }
            verify { mockExecStep.fetch() }
            verify { fetchSpec.rowsUpdated() }
        }
    }

    context("findAll") {
        test("find all should return an empty result when no data available") {
            val mockExecStep = mockk<GenericExecuteSpec>()
            val fetchSpec = mockk<RowsFetchSpec<Todo>>()
            every { databaseClient.sql(selectSQL) } returns mockExecStep
            every { mockExecStep.bindValues(emptyList<Any>()) } returns mockExecStep
            every { mockExecStep.mapProperties(Todo::class.java) } returns fetchSpec
            every { fetchSpec.all() } returns Flux.empty()

            val result = repository.findAll()

            result.toEither().shouldBeRight().toList().shouldBeEmpty()

            verify { databaseClient.sql(selectSQL) }
            verify { mockExecStep.bindValues(emptyList<Any>()) }
            verify { mockExecStep.mapProperties(Todo::class.java) }
            verify { fetchSpec.all() }
        }

        test("find all should return all todos") {
            val todos = listOf(
                Todo(UuidCreator.getTimeOrderedEpoch(), "task1", false),
                Todo(UuidCreator.getTimeOrderedEpoch(), "task2", false),
                Todo(UuidCreator.getTimeOrderedEpoch(), "task3", false)
            )
            val mockExecStep = mockk<GenericExecuteSpec>()
            val fetchSpec = mockk<RowsFetchSpec<Todo>>()
            every { databaseClient.sql(selectSQL) } returns mockExecStep
            every { mockExecStep.bindValues(emptyList<Any>()) } returns mockExecStep
            every { mockExecStep.mapProperties(Todo::class.java) } returns fetchSpec
            every { fetchSpec.all() } returns Flux.fromIterable(todos)

            val result = repository.findAll()

            result.toEither().shouldBeRight().toList().shouldNotBeEmpty().shouldContainAll(todos)

            verify { databaseClient.sql(selectSQL) }
            verify { mockExecStep.bindValues(emptyList<Any>()) }
            verify { mockExecStep.mapProperties(Todo::class.java) }
            verify { fetchSpec.all() }
        }

        test("find all should return UnknownDataAccessError an unhandled exception is thrown") {
            val e = Exception("some error")
            val mockExecStep = mockk<GenericExecuteSpec>()
            val fetchSpec = mockk<RowsFetchSpec<Todo>>()
            every { databaseClient.sql(selectSQL) } returns mockExecStep
            every { mockExecStep.bindValues(emptyList<Any>()) } returns mockExecStep
            every { mockExecStep.mapProperties(Todo::class.java) } returns fetchSpec
            every { fetchSpec.all() } returns Flux.error(e)

            val result = repository.findAll()

            result.toEither().shouldBeLeft().shouldBeTypeOf<UnknownDataAccessError>().cause.shouldBe(e)

            verify { databaseClient.sql(selectSQL) }
            verify { mockExecStep.bindValues(emptyList<Any>()) }
            verify { mockExecStep.mapProperties(Todo::class.java) }
            verify { fetchSpec.all() }
        }
    }

    context("delete") {
        test("delete should delete a todo if it exists") {
            val todoId = UuidCreator.getTimeOrderedEpoch()
            val mockExecStep = mockk<GenericExecuteSpec>()
            val fetchSpec = mockk<FetchSpec<Map<String, Any>>>()
            every { databaseClient.sql(deleteSQL) } returns mockExecStep
            every { mockExecStep.bindValues(listOf(todoId)) } returns mockExecStep
            every { mockExecStep.fetch() } returns fetchSpec
            every { fetchSpec.rowsUpdated() } returns Mono.just(1L)

            val result = repository.delete(todoId)

            result.toEither().shouldBeRight().shouldBeEqual(1L)

            verify { databaseClient.sql(deleteSQL) }
            verify { mockExecStep.bindValues(listOf(todoId)) }
            verify { mockExecStep.fetch() }
            verify { fetchSpec.rowsUpdated() }
        }
        test("delete should return NotFoundError if no todo exist with the given id") {
            val todoId = UuidCreator.getTimeOrderedEpoch()
            val mockExecStep = mockk<GenericExecuteSpec>()
            val fetchSpec = mockk<FetchSpec<Map<String, Any>>>()
            every { databaseClient.sql(deleteSQL) } returns mockExecStep
            every { mockExecStep.bindValues(listOf(todoId)) } returns mockExecStep
            every { mockExecStep.fetch() } returns fetchSpec
            every { fetchSpec.rowsUpdated() } returns Mono.error(EmptyResultDataAccessException(1))

            val result = repository.delete(todoId)

            result.toEither().shouldBeLeft().shouldBeTypeOf<NotFoundError>()

            verify { databaseClient.sql(deleteSQL) }
            verify { mockExecStep.bindValues(listOf(todoId)) }
            verify { mockExecStep.fetch() }
            verify { fetchSpec.rowsUpdated() }
        }

        test("delete should return IntegrityConstraintViolationError if DataIntegrityViolationException is thrown") {
            val todoId = UuidCreator.getTimeOrderedEpoch()
            val e = DataIntegrityViolationException("some error")
            val mockExecStep = mockk<GenericExecuteSpec>()
            val fetchSpec = mockk<FetchSpec<Map<String, Any>>>()
            every { databaseClient.sql(deleteSQL) } returns mockExecStep
            every { mockExecStep.bindValues(listOf(todoId)) } returns mockExecStep
            every { mockExecStep.fetch() } returns fetchSpec
            every { fetchSpec.rowsUpdated() } returns Mono.error(e)

            val result = repository.delete(todoId)

            result.toEither().shouldBeLeft().shouldBeTypeOf<IntegrityConstraintViolationError>()

            verify { databaseClient.sql(deleteSQL) }
            verify { mockExecStep.bindValues(listOf(todoId)) }
            verify { mockExecStep.fetch() }
            verify { fetchSpec.rowsUpdated() }
        }

        test("delete should return UnknownDataAccessError if an unhandled exception is thrown") {
            val todoId = UuidCreator.getTimeOrderedEpoch()
            val e = Exception("some error")
            val mockExecStep = mockk<GenericExecuteSpec>()
            val fetchSpec = mockk<FetchSpec<Map<String, Any>>>()
            every { databaseClient.sql(deleteSQL) } returns mockExecStep
            every { mockExecStep.bindValues(listOf(todoId)) } returns mockExecStep
            every { mockExecStep.fetch() } returns fetchSpec
            every { fetchSpec.rowsUpdated() } returns Mono.error(e)

            val result = repository.delete(todoId)

            result.toEither().shouldBeLeft().shouldBeTypeOf<UnknownDataAccessError>().cause.shouldBe(e)

            verify { databaseClient.sql(deleteSQL) }
            verify { mockExecStep.bindValues(listOf(todoId)) }
            verify { mockExecStep.fetch() }
            verify { fetchSpec.rowsUpdated() }
        }
    }

    context("update") {
        test("updating a todo without errors should return rows affected count") {
            val mockExecStep = mockk<GenericExecuteSpec>()
            val fetchSpec = mockk<FetchSpec<Map<String, Any>>>()
            every { databaseClient.sql(updateSQL) } returns mockExecStep
            every { mockExecStep.bindValues(listOf(todo.id, todo.task, todo.completed, todo.id)) } returns mockExecStep
            every { mockExecStep.fetch() } returns fetchSpec
            every { fetchSpec.rowsUpdated() } returns Mono.just(1L)

            repository.update(todo).toEither().shouldBeRight(1L)

            verify { databaseClient.sql(updateSQL) }
            verify { mockExecStep.bindValues(listOf(todo.id, todo.task, todo.completed, todo.id)) }
            verify { mockExecStep.fetch() }
            verify { fetchSpec.rowsUpdated() }
        }

        test("updating a todo should return IntegrityConstraintViolationError if DataIntegrityViolationException is thrown") {
            val mockExecStep = mockk<GenericExecuteSpec>()
            val fetchSpec = mockk<FetchSpec<Map<String, Any>>>()
            val e = DataIntegrityViolationException("some error")
            every { databaseClient.sql(updateSQL) } returns mockExecStep
            every { mockExecStep.bindValues(listOf(todo.id, todo.task, todo.completed, todo.id)) } returns mockExecStep
            every { mockExecStep.fetch() } returns fetchSpec
            every { fetchSpec.rowsUpdated() } returns Mono.error(e)

            repository.update(todo).toEither().shouldBeLeft()
                .shouldBeTypeOf<IntegrityConstraintViolationError>().cause.shouldBe(e)

            verify { databaseClient.sql(updateSQL) }
            verify { mockExecStep.bindValues(listOf(todo.id, todo.task, todo.completed, todo.id)) }
            verify { mockExecStep.fetch() }
            verify { fetchSpec.rowsUpdated() }
        }

        test("updating a todo should return UnknownDataAccessError if an unhandled exception is thrown") {
            val mockExecStep = mockk<GenericExecuteSpec>()
            val fetchSpec = mockk<FetchSpec<Map<String, Any>>>()
            val e = Exception("some error")
            every { databaseClient.sql(updateSQL) } returns mockExecStep
            every { mockExecStep.bindValues(listOf(todo.id, todo.task, todo.completed, todo.id)) } returns mockExecStep
            every { mockExecStep.fetch() } returns fetchSpec
            every { fetchSpec.rowsUpdated() } returns Mono.error(e)

            repository.update(todo).toEither().shouldBeLeft().shouldBeTypeOf<UnknownDataAccessError>().cause.shouldBe(e)

            verify { databaseClient.sql(updateSQL) }
            verify { mockExecStep.bindValues(listOf(todo.id, todo.task, todo.completed, todo.id)) }
            verify { mockExecStep.fetch() }
            verify { fetchSpec.rowsUpdated() }
        }
    }
})
