package model.version

import version.VersionRange
import version.VersionRangeParser

@JvmInline
value class VersionTemplate(val raw: String) {

    fun resolve(version: String, mc: String): String = PLACEHOLDER.replace(raw) { match ->
        val slashes = match.groupValues[1].length
        val prefix = "\\".repeat(slashes / 2)
        val name = match.groupValues[2]
        val escaped = slashes % 2 != 0
        prefix + if (escaped) "\${$name}" else if (name == VERSION) version else mc
    }

    fun toRange(version: String, mc: String): VersionRange = VersionRangeParser.parse(resolve(version, mc))

    companion object {
        private const val VERSION = "VERSION"
        private const val MC_VERSION = "MC_VERSION"
        private val PLACEHOLDER = Regex("""(\\*)\$\{($VERSION|$MC_VERSION)}""")
    }
}
