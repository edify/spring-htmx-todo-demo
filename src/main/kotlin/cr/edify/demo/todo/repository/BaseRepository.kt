package cr.edify.demo.todo.repository

import org.jooq.AttachableQueryPart
import org.jooq.DSLContext
import org.jooq.conf.ParamType
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.r2dbc.core.DatabaseClient.GenericExecuteSpec
import org.springframework.r2dbc.core.awaitRowsUpdated

abstract class BaseRepository(protected val jooq: DSLContext, private val databaseClient: DatabaseClient) {

    private fun jooqToSql(query: AttachableQueryPart): GenericExecuteSpec {
        val sql = query.getSQL(ParamType.NAMED)
        val bindingValues = query.bindValues

        return databaseClient.sql(sql).bindValues(bindingValues)
    }

    protected fun query(
        q: DSLContext.() -> AttachableQueryPart,
    ): GenericExecuteSpec {
        return jooqToSql(jooq.q())
    }

    protected suspend fun updateQuery(q: DSLContext.() -> AttachableQueryPart): Long {
        return jooqToSql(jooq.q()).fetch().awaitRowsUpdated()
    }
}
