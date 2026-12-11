package changelog

internal object ChangelogSection {
    private const val SEPARATOR = "---"

    fun extract(text: String): String {
        val lines = text.lines()
        val separator = lines.indexOfFirst { it.trim() == SEPARATOR }
        return lines.drop(separator + 1).joinToString("\n").trim()
    }
}
