package dotenv.expand

import dotenv.expand.operator.DotEnvOperator

internal data class DotEnvExpression(
    val key: String,
    val operator: DotEnvOperator?,
    val argument: String
)
