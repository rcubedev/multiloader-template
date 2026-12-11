package dotenv.parse

internal class DotEnvCursor(text: String) {
    private val text = text.removePrefix("\uFEFF")

    var index = 0
        private set
    var line = 1
        private set

    val atEnd: Boolean get() = index >= text.length

    fun peek(offset: Int = 0): Char? = text.getOrNull(index + offset)

    fun next(): Char = text[index++]

    fun skip(count: Int = 1) {
        index += count
    }

    fun startsWith(prefix: String): Boolean = text.startsWith(prefix, index)

    fun substring(start: Int): String = text.substring(start, index)

    fun isLineEnd(): Boolean = peek().let { it == null || it == '\r' || it == '\n' }

    fun skipHorizontalWhitespace() {
        while (peek() == ' ' || peek() == '\t') index++
    }

    fun skipLine() {
        while (!isLineEnd()) index++
    }

    fun consumeNewLine() = finishNewLine(next())

    fun finishNewLine(char: Char) {
        if (char == '\r' && peek() == '\n') index++
        line++
    }
}
