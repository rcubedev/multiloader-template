package dotenv.expand

import dotenv.DotEnvKey
import dotenv.expand.operator.DotEnvOperator
import dotenv.expand.operator.DotEnvOperators

internal class DotEnvExpressionParser {
    private val operators: List<DotEnvOperator> = DotEnvOperators.ALL

    fun parse(source: String): DotEnvExpression {
        val keyEnd = source.indexOfFirst { it != '_' && !it.isLetterOrDigit() }.let {
            if (it < 0) source.length else it
        }
        val key = source.substring(0, keyEnd)

        require(DotEnvKey.PATTERN.matches(key)) { invalid(source) }

        if (keyEnd == source.length) return DotEnvExpression(key, null, "")

        val operator = operators.firstOrNull { source.startsWith(it.token, keyEnd) }
            ?: throw IllegalArgumentException(invalid(source))

        return DotEnvExpression(key, operator, source.substring(keyEnd + operator.token.length))
    }

    private fun invalid(source: String) = "Invalid dotenv variable reference: \${$source}"
}
