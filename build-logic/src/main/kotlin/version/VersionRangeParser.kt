package version

import dev.kikugie.semver.data.SemanticVersion

object VersionRangeParser {

    private val WHITESPACE_REGEX = Regex("\\s+")
    private val WILDCARD_REGEX = Regex("\\.[xX*]")
    private val TRAILING_WILDCARD_CHECK_REGEX = Regex("[xX*]\\.")
    private val STANDALONE_WILDCARD_REGEX = Regex("^[xX*]$")

    private const val OR = "||"

    fun parse(input: String): VersionRange {
        val trimmed = input.trim()
        if (trimmed.isEmpty() || STANDALONE_WILDCARD_REGEX.matches(trimmed)) return VersionRange.ANY

        if (trimmed.contains(OR)) {
            val branches = trimmed.split(OR).map { parseBranch(it.trim()) }
            return VersionRangeBase.Union(branches)
        }
        return parseBranch(trimmed)
    }

    private fun parseBranch(branch: String): VersionRange {
        if (branch.isEmpty() || STANDALONE_WILDCARD_REGEX.matches(branch)) return VersionRange.ANY

        val terms = branch.split(WHITESPACE_REGEX).mapNotNull { token ->
            if (token.isBlank() || STANDALONE_WILDCARD_REGEX.matches(token)) return@mapNotNull null
            parseTerm(token)
        }

        return when {
            terms.isEmpty() -> VersionRange.ANY
            terms.size == 1 -> terms.first()
            else -> VersionRange.intersect(*terms.toTypedArray())
        }
    }

    private fun parseTerm(token: String): VersionRange {
        var s = token.trim()
        var operator = VersionOperator.EQUALS

        for (op in VersionOperator.sorted) {
            if (s.startsWith(op.symbol)) {
                operator = op
                s = s.substring(op.symbol.length).trim()
                break
            }
        }

        if (WILDCARD_REGEX.containsMatchIn(s)) {
            if (operator != VersionOperator.EQUALS) {
                throw IllegalArgumentException("Wildcard version ranges require equality or no operator: $token")
            }
            return parseWildcard(s)
        }

        val version = SemanticVersion.parse(s)
        return when (operator) {
            VersionOperator.CARET -> VersionRangeBase.Caret(version)
            VersionOperator.TILDE -> VersionRangeBase.Tilde(version)
            VersionOperator.GREATER_EQUALS -> VersionRangeBase.GreaterOrEqual(version)
            VersionOperator.GREATER -> VersionRangeBase.Greater(version)
            VersionOperator.LESS_EQUALS -> VersionRangeBase.LessOrEqual(version)
            VersionOperator.LESS -> VersionRangeBase.Less(version)
            VersionOperator.EQUALS -> VersionRangeBase.Intersection(
                RangeBound.Finite(version, true),
                RangeBound.Finite(version, true)
            )
        }
    }

    private fun parseWildcard(versionStr: String): VersionRange {
        if (versionStr.contains(TRAILING_WILDCARD_CHECK_REGEX)) {
            throw IllegalArgumentException("Wildcards must be at the end of a version string: $versionStr")
        }
        val cleaned = versionStr.replace(WILDCARD_REGEX, "")

        val baseVersion = SemanticVersion.parse(cleaned)
        val components = baseVersion.components

        return when (components.size) {
            1 -> VersionRangeBase.Caret(baseVersion)
            2 -> VersionRangeBase.Tilde(baseVersion)

            else -> {
                val nextComponents = components.toMutableList()
                nextComponents[nextComponents.size - 1]++
                val upperVersion = SemanticVersion(nextComponents)

                VersionRange.intersect(
                    VersionRangeBase.GreaterOrEqual(baseVersion),
                    VersionRangeBase.Less(upperVersion)
                )
            }
        }
    }
}

internal enum class VersionOperator(val symbol: String) {
    // order is important! multi char ops MUST come before single char ops (e.g. try >= before >)
    CARET("^"),
    TILDE("~"),
    GREATER_EQUALS(">="),
    GREATER(">"),
    LESS_EQUALS("<="),
    LESS("<"),
    EQUALS("=");

    companion object {
        val sorted by lazy { entries.sorted().sortedByDescending { it.symbol.length } }
    }
}