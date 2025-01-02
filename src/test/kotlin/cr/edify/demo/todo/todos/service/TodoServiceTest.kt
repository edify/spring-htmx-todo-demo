package cr.edify.demo.todo.todos.service

import arrow.core.raise.effect
import arrow.core.raise.toEither
import com.github.f4b6a3.uuid.UuidCreator
import cr.edify.demo.todo.errors.EmptyTask
import cr.edify.demo.todo.errors.UnknownDataAccessError
import cr.edify.demo.todo.todos.model.Todo
import cr.edify.demo.todo.todos.repository.TodosRepository
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.equals.shouldBeEqual
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeTypeOf
import io.mockk.Called
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.toList
import java.util.UUID

class TodoServiceTest : FunSpec({
    val repository = mockk<TodosRepository>()
    val service = TodosServiceImpl(repository)
    val todo = Todo(UuidCreator.getTimeOrderedEpoch(), "task", false)

    beforeEach {
        clearAllMocks()
    }

    context("create") {
        test("saving a valid todo should return the created todo") {
            val todoSlot = slot<Todo>()
            coEvery { repository.save(capture(todoSlot)) } returns effect { 1 }

            val result = service.create("task")

            result.toEither().shouldBeRight().shouldBeEqual(todoSlot.captured)

            coVerify { repository.save(todoSlot.captured) }
        }

        test("saving an invalid todo should return a ValidationError") {
            val result = service.create("")

            result.toEither().shouldBeLeft().shouldBeTypeOf<EmptyTask>()

            coVerify { repository wasNot Called }
        }

        test("saving should bubble up any Error returned by the repository") {
            val todoSlot = slot<Todo>()
            val error = UnknownDataAccessError(Throwable())
            coEvery { repository.save(capture(todoSlot)) } returns effect { raise(error) }

            service.create("task").toEither().shouldBeLeft().shouldBe(error)

            coVerify { repository.save(todoSlot.captured) }
        }
    }

    context("update") {
        test("updating a valid todo should return the created todo") {
            coEvery { repository.update(todo) } returns effect { 1 }

            service.update(todo).toEither().shouldBeRight().shouldBeEqual(todo)

            coVerify { repository.update(todo) }
        }

        test("updating an invalid todo should return a ValidationError") {
            val result = service.update(Todo(UuidCreator.getTimeOrderedEpoch(), "", false))

            result.toEither().shouldBeLeft().shouldBeTypeOf<EmptyTask>()

            coVerify { repository wasNot Called }
        }

        test("updating should bubble up any Error returned by the repository") {
            val error = UnknownDataAccessError(Throwable())
            coEvery { repository.update(todo) } returns effect { raise(error) }

            service.update(todo).toEither().shouldBeLeft().shouldBe(error)

            coVerify { repository.update(todo) }
        }
    }

    context("delete") {
        test("deleting an valid todo should return the deleted todo id") {
            val id = UUID.randomUUID()
            coEvery { repository.delete(id) } returns effect { 1 }

            service.delete(id).toEither().shouldBeRight(id)

            coVerify { repository.delete(id) }
        }

        test("deleting should bubble up any Error returned by the repository") {
            val id = UUID.randomUUID()
            val error = UnknownDataAccessError(Throwable())
            coEvery { repository.delete(id) } returns effect { raise(error) }

            service.delete(id).toEither().shouldBeLeft(error)

            coVerify { repository.delete(id) }
        }
    }

    context("findAll") {
        test("should return all todos") {
            val todos = listOf(todo)
            coEvery { repository.findAll() } returns effect { todos }

            service.findAll().toEither().shouldBeRight().shouldBe(todos)

            coVerify { repository.findAll() }
        }

        test("should bubble up any Error returned by the repository") {
            val error = UnknownDataAccessError(Throwable())
            coEvery { repository.findAll() } returns effect { raise(error) }

            service.findAll().toEither().shouldBeLeft(error)

            coVerify { repository.findAll() }
        }
    }
})


