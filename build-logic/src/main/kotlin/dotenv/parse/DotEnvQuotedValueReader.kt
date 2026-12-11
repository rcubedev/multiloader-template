package dotenv.parse

internal class DotEnvQuotedValueReader(private val cursor: DotEnvCursor) {

    fun read(): DotEnvValue {
        val quote = cursor.next()
        val startLine = cursor.line
        val result = StringBuilder()

        while (!cursor.atEnd) {
            val char = cursor.next()

            when (char) {
                quote -> {
                    finish()
                    return DotEnvValue(result.toString(), interpolate = quote != '\'')
                }
                '\\' if quote == '"' -> result.append(DotEnvEscapes.read(cursor))
                '\r', '\n' -> {
                    cursor.finishNewLine(char)
                    result.append('\n')
                }
                else -> result.append(char)
            }
        }

        error("Unterminated quote value starting at line $startLine")
    }

    private fun finish() {
        cursor.skipHorizontalWhitespace()

        if (cursor.peek() == '#') {
            cursor.skipLine()
        } else {
            require(cursor.isLineEnd()) { "Unexpected content after quoted value at line ${cursor.line}" }
        }
    }
}
