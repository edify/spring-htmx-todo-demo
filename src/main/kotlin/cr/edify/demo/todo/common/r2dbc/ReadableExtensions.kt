package cr.edify.demo.todo.common.r2dbc

import io.r2dbc.spi.Readable
import org.jooq.TableField

fun <T> Readable.get(jooqField: TableField<*, T?>): T {
    return this.get(jooqField.name, jooqField.type)!!
}
