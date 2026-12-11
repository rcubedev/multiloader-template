package dotenv.parse

internal object DotEnvParser {

    fun parse(text: String): Map<String, DotEnvValue> {
        val cursor = DotEnvCursor(text)
        val keys = DotEnvKeyReader(cursor)
        val values = DotEnvValueReader(cursor)

        return buildMap {
            while (true) {
                cursor.skipHorizontalWhitespace()

                when (cursor.peek()) {
                    null -> break
                    '\r', '\n' -> cursor.consumeNewLine()
                    '#' -> cursor.skipLine()
                    else -> put(keys.read(), values.read())
                }
            }
        }
    }
}
