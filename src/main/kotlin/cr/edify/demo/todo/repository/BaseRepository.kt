package cr.edify.demo.todo.repository

import org.jooq.AttachableQueryPart
import org.jooq.conf.ParamType
import org.springframework.r2dbc.core.DatabaseClient

@Suppress("SqlSourceToSinkFlow")
abstract class BaseRepository(private val databaseClient: DatabaseClient) {

    protected fun query(jooqQuery: AttachableQueryPart): DatabaseClient.GenericExecuteSpec {
        val sql = jooqQuery.getSQL(ParamType.NAMED)
        val bindingValues = jooqQuery.bindValues

        return databaseClient.sql(sql).bindValues(bindingValues)
    }
}
