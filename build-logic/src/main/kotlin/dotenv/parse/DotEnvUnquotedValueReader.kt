package dotenv.parse

internal class DotEnvUnquotedValueReader(private val cursor: DotEnvCursor) {

    fun read(): DotEnvValue {
        val start = cursor.index
        while (!cursor.isLineEnd() && !startsComment(start)) cursor.skip()

        val value = cursor.substring(start).trimEnd()
        cursor.skipLine()

        return DotEnvValue(value, interpolate = true)
    }

    private fun startsComment(start: Int): Boolean =
        cursor.peek() == '#' && cursor.index > start && cursor.peek(-1)?.isWhitespace() == true
}
