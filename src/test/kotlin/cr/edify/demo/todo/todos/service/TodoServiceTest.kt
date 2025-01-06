package cr.edify.demo.todo.todos.service

/*
class TodoServiceTest : FunSpec({
    val repository = mockk<TodosRepository>()
    val authenticationFacade = mockk<AuthenticationFacade>()
    val service = TodosServiceImpl(repository, authenticationFacade)
    val todo = Todo(UuidCreator.getTimeOrderedEpoch(), "task", "id", false)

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
            val result = service.update(Todo(UuidCreator.getTimeOrderedEpoch(), "", "id",false))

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
            coEvery { repository.findAllByOwnerId("id") } returns effect { todos }

            service.findAllByOwner().toEither().shouldBeRight().shouldBe(todos)

            coVerify { repository.findAllByOwnerId("id") }
        }

        test("should bubble up any Error returned by the repository") {
            val error = UnknownDataAccessError(Throwable())
            coEvery { repository.findAllByOwnerId("id") } returns effect { raise(error) }

            service.findAllByOwner().toEither().shouldBeLeft(error)

            coVerify { repository.findAllByOwnerId("id") }
        }
    }
})
*/

