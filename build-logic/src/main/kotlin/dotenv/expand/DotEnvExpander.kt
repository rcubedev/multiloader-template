package dotenv.expand

internal class DotEnvExpander(
    private val lookup: (String) -> String?,
    private val expressions: DotEnvExpressionParser = DotEnvExpressionParser()
) {
    fun expand(value: String): String = buildString {
        var index = 0

        while (index < value.length) {
            val next = value.getOrNull(index + 1)

            when {
                value[index] == '\\' && next == '$' -> {
                    append('$')
                    index += 2
                }

                value[index] != '$' -> append(value[index++])

                next == '{' -> {
                    val end = DotEnvBraceMatcher.findClosing(value, index + 2)
                        ?: error("Unclosed variable expression in '$value'")

                    append(evaluate(expressions.parse(value.substring(index + 2, end))))

                    index = end + 1
                }

                next != null && (next == '_' || next.isLetter()) -> {
                    var end = index + 2
                    while (end < value.length && (value[end] == '_' || value[end].isLetterOrDigit())) end++
                    append(lookup(value.substring(index + 1, end)).orEmpty())
                    index = end
                }

                else -> append(value[index++])
            }
        }
    }

    private fun evaluate(expression: DotEnvExpression): String {
        val value = lookup(expression.key)
        val operator = expression.operator ?: return value.orEmpty()
        return operator.apply(expression.key, value) {
            expand(expression.argument)
        }
    }
}
