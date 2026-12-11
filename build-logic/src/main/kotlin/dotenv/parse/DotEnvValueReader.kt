package dotenv.parse

internal class DotEnvValueReader(private val cursor: DotEnvCursor) {
    private val quoted = DotEnvQuotedValueReader(cursor)
    private val unquoted = DotEnvUnquotedValueReader(cursor)

    fun read(): DotEnvValue = when (cursor.peek()) {
        null, '\r', '\n' -> DotEnvValue("", interpolate = true)
        '\'', '"', '`' -> quoted.read()
        else -> unquoted.read()
    }
}
