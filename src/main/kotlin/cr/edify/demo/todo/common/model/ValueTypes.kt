package cr.edify.demo.todo.common.model

import java.util.UUID

@JvmInline
value class Id(val value: UUID) {
    override fun toString(): String = value.toString()
}

@JvmInline
value class UserId(val value: String) {
    override fun toString(): String = value
}
