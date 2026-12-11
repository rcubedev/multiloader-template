package dotenv.expand

internal object DotEnvBraceMatcher {
    fun findClosing(value: String, start: Int): Int? {
        var depth = 1
        var index = start

        while (index < value.length) {
            if (value.startsWith("\${", index)) {
                depth++
                index += 2
                continue
            }

            if (value[index] == '}' && --depth == 0) return index
            index++
        }

        return null
    }
}
