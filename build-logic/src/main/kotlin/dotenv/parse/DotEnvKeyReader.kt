package dotenv.parse

import dotenv.DotEnvKey

internal class DotEnvKeyReader(private val cursor: DotEnvCursor) {

    fun read(): String {
        val startLine = cursor.line

        if (cursor.startsWith("export") && cursor.peek(6)?.isWhitespace() == true) {
            cursor.skip(6)
            cursor.skipHorizontalWhitespace()
        }

        val start = cursor.index
        while (!cursor.isLineEnd() && cursor.peek() != '=') cursor.skip()

        require(cursor.peek() == '=') { "Expected KEY=value at line $startLine" }

        val key = cursor.substring(start).trim()
        require(DotEnvKey.PATTERN.matches(key)) { "Invalid dotenv key '$key' at line $startLine" }

        cursor.skip()
        cursor.skipHorizontalWhitespace()
        return key
    }
}
