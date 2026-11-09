package version

import dev.kikugie.semver.data.SemanticVersion
import org.gradle.api.Action

interface VersionRangeBuilder {

    // ^version
    fun supportsMajor(version: String): VersionRangeBuilder

    // ~version
    fun supportsMinor(version: String): VersionRangeBuilder

    // >=version
    fun atLeast(version: String): VersionRangeBuilder

    // >version
    fun above(version: String): VersionRangeBuilder

    // <=max
    fun atMost(version: String): VersionRangeBuilder

    // <version
    fun below(version: String): VersionRangeBuilder

    // ||
    fun or(block: Action<in VersionRangeBuilder>): VersionRangeBuilder

    fun build(): VersionRange

    companion object {
        fun create(): VersionRangeBuilder = VersionRangeBuilderImpl()

        fun build(block: Action<in VersionRangeBuilder>): VersionRange =
            create().apply { block.execute(this) }.build()
    }
}

internal class VersionRangeBuilderImpl : VersionRangeBuilder {
    private val groups = mutableListOf(mutableListOf<VersionRange>())
    private val currentGroup = groups.first()

    private fun add(range: VersionRange): VersionRangeBuilder {
        currentGroup += range
        return this
    }

    override fun supportsMajor(version: String): VersionRangeBuilder = add(VersionRangeBase.Caret(parse(version)))

    override fun supportsMinor(version: String): VersionRangeBuilder = add(VersionRangeBase.Tilde(parse(version)))

    override fun atLeast(version: String): VersionRangeBuilder = add(VersionRangeBase.GreaterOrEqual(parse(version)))

    override fun above(version: String): VersionRangeBuilder = add(VersionRangeBase.Greater(parse(version)))

    override fun atMost(version: String): VersionRangeBuilder = add(VersionRangeBase.LessOrEqual(parse(version)))

    override fun below(version: String): VersionRangeBuilder = add(VersionRangeBase.Less(parse(version)))

    override fun or(block: Action<in VersionRangeBuilder>): VersionRangeBuilder {
        val alternative = VersionRangeBuilderImpl()
        block.execute(alternative)

        require(alternative.groups.all { it.isNotEmpty() }) {
            "OR groups must contain at least one constraint"
        }

        groups += alternative.groups
        return this
    }

    override fun build(): VersionRange {
        val alternatives = groups.map { VersionRange.intersect(*it.toTypedArray()) }
        return when (alternatives.size) {
            0 -> VersionRange.NONE
            1 -> alternatives.single()
            else -> VersionRangeBase.Union(alternatives)
        }
    }

    private fun parse(version: String): SemanticVersion = SemanticVersion.parse(version)
}