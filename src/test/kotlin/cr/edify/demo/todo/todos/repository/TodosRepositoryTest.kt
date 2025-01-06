package cr.edify.demo.todo.todos.repository

/*
class TodosRepositoryTest : FunSpec({
    coroutineTestScope = true

    val todo = Todo(UuidCreator.getTimeOrderedEpoch(), "task", "ownerId", false)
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

            val result = repository.findAllByOwnerId("id")

            result.toEither().shouldBeRight().toList().shouldBeEmpty()

            verify { databaseClient.sql(selectSQL) }
            verify { mockExecStep.bindValues(emptyList<Any>()) }
            verify { mockExecStep.mapProperties(Todo::class.java) }
            verify { fetchSpec.all() }
        }

        test("find all should return all todos") {
            val todos = listOf(
                Todo(UuidCreator.getTimeOrderedEpoch(), "task1", "id", false),
                Todo(UuidCreator.getTimeOrderedEpoch(), "task2", "id", false),
                Todo(UuidCreator.getTimeOrderedEpoch(), "task3", "id", false)
            )
            val mockExecStep = mockk<GenericExecuteSpec>()
            val fetchSpec = mockk<RowsFetchSpec<Todo>>()
            every { databaseClient.sql(selectSQL) } returns mockExecStep
            every { mockExecStep.bindValues(emptyList<Any>()) } returns mockExecStep
            every { mockExecStep.mapProperties(Todo::class.java) } returns fetchSpec
            every { fetchSpec.all() } returns Flux.fromIterable(todos)

            val result = repository.findAllByOwnerId("id")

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

            val result = repository.findAllByOwnerId("id")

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


 */
