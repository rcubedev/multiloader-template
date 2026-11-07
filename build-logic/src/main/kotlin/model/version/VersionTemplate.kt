package model.version

import version.VersionRange
import version.VersionRangeParser

@JvmInline
value class VersionTemplate(val raw: String) {

    fun resolve(version: String): String = PLACEHOLDER.replace(raw) { match ->
        val slashes = match.groupValues[1].length
        val prefix = "\\".repeat(slashes / 2)
        val escaped = slashes % 2 != 0
        prefix + if (escaped) $$"${VERSION}" else version
    }

    fun toRange(version: String): VersionRange = VersionRangeParser.parse(resolve(version))

    companion object {
        private val PLACEHOLDER = Regex("""(\\*)\$\{VERSION}""")
    }
}
