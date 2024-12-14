package cr.edify.demo.todo.todos.model

import cr.edify.demo.jooq.tables.records.TodosRecord

fun Todo.toRecord() = TodosRecord(this.id, this.task, this.completed)
