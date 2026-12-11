package dotenv.parse

internal object DotEnvEscapes {

    fun read(cursor: DotEnvCursor): String {
        require(!cursor.atEnd) { "Unterminated escape at line ${cursor.line}" }

        return when (val escaped = cursor.next()) {
            'n' -> "\n"
            'r' -> "\r"
            't' -> "\t"
            '"' -> "\""
            '\\' -> "\\"
            else -> "\\$escaped"
        }
    }
}
