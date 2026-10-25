package version

import dev.kikugie.semver.data.SemanticVersion
import version.ext.setComponent
import version.ext.setMajor
import version.ext.setMinor
import version.ext.setPatch

sealed interface RangeBound {
    data class Finite(val version: SemanticVersion, val inclusive: Boolean) : RangeBound
    object Infinite : RangeBound

    companion object {
        val INFINITE: Infinite by lazy { Infinite }
    }
}

sealed interface VersionRange {
    fun toSemVer(): SemverRange
    fun toMaven(): MavenVersionRange
    operator fun contains(version: SemanticVersion): Boolean

    interface Continuous : VersionRange {
        val min: RangeBound
        val max: RangeBound

        override fun toSemVer(): SemverRange.Continuous
        override fun toMaven(): MavenVersionRange.Continuous
    }

    interface Union : VersionRange {
        val ranges: List<VersionRange>

        override fun toSemVer(): SemverRange.Union
        override fun toMaven(): MavenVersionRange.Union
    }

    companion object {
        val ANY: Continuous by lazy { VersionRangeBase.Any() }
        val NONE: Union by lazy { VersionRangeBase.None() }

        fun intersect(vararg ranges: VersionRange): VersionRange {
            if (ranges.isEmpty()) return ANY

            val continuousLists = ranges.map { VersionRangeAlgorithms.flattenContinuous(it) }
            if (continuousLists.any { it.isEmpty() }) return NONE

            val continuousRanges = VersionRangeAlgorithms.cartesianProduct(continuousLists)
                .map { VersionRangeAlgorithms.computeStrictestContinuous(it) }

            val validRanges = continuousRanges.filter { !VersionRangeAlgorithms.isContinuousEmpty(it.min, it.max) }

            return when {
                validRanges.isEmpty() -> NONE
                validRanges.size == 1 -> validRanges.first()
                else -> VersionRangeBase.Union(validRanges)
            }
        }
    }
}

sealed interface SemverRange : VersionRange {
    val value: String
    override fun toSemVer(): SemverRange = this

    interface Continuous : SemverRange, VersionRange.Continuous {
        override fun toSemVer(): Continuous = this
    }

    interface Union : SemverRange, VersionRange.Union {
        override val ranges: List<SemverRange>
        override fun toSemVer(): Union = this
    }
}

sealed interface MavenVersionRange : VersionRange {
    val value: String
    override fun toMaven(): MavenVersionRange = this

    interface Continuous : MavenVersionRange, VersionRange.Continuous {
        override fun toMaven(): Continuous = this
    }

    interface Union : MavenVersionRange, VersionRange.Union {
        override val ranges: List<MavenVersionRange>
        override fun toMaven(): Union = this
    }
}

internal object VersionRangeAlgorithms {

    fun flattenContinuous(range: VersionRange): List<VersionRange.Continuous> {
        return when (range) {
            is VersionRange.Continuous ->
                if (isContinuousEmpty(range.min, range.max)) emptyList()
                else listOf(range)

            is VersionRange.Union -> range.ranges.flatMap(::flattenContinuous)
        }
    }

    fun isContinuousEmpty(min: RangeBound, max: RangeBound): Boolean {
        return min is RangeBound.Finite &&
                max is RangeBound.Finite &&
                (min.version > max.version || (min.version == max.version && (!min.inclusive || !max.inclusive)))
    }

    fun cartesianProduct(lists: List<List<VersionRange.Continuous>>): List<List<VersionRange.Continuous>> {
        if (lists.isEmpty()) return listOf(emptyList())
        val head = lists.first()
        val tail = cartesianProduct(lists.drop(1))
        return head.flatMap { h -> tail.map { t -> listOf(h) + t } }
    }

    fun computeStrictestContinuous(continuousTerms: List<VersionRange.Continuous>): VersionRange.Continuous {
        var currentMin: RangeBound = RangeBound.INFINITE
        var currentMax: RangeBound = RangeBound.INFINITE

        for (term in continuousTerms) {
            currentMin = strictestMin(currentMin, term.min)
            currentMax = strictestMax(currentMax, term.max)
        }

        return VersionRangeBase.Intersection(currentMin, currentMax)
    }

    fun strictestMin(a: RangeBound, b: RangeBound): RangeBound = when {
        a is RangeBound.Infinite -> b
        b is RangeBound.Infinite -> a
        a is RangeBound.Finite && b is RangeBound.Finite -> {
            when {
                a.version > b.version -> a
                b.version > a.version -> b
                else -> RangeBound.Finite(a.version, a.inclusive && b.inclusive)
            }
        }
        else -> error("Unreachable version.RangeBound state: $a and $b")
    }

    fun strictestMax(a: RangeBound, b: RangeBound): RangeBound = when {
        a is RangeBound.Infinite -> b
        b is RangeBound.Infinite -> a
        a is RangeBound.Finite && b is RangeBound.Finite -> {
            when {
                a.version < b.version -> a
                b.version < a.version -> b
                else -> RangeBound.Finite(a.version, a.inclusive && b.inclusive)
            }
        }
        else -> error("Unreachable version.RangeBound state: $a and $b")
    }
}

internal sealed class VersionRangeBase : VersionRange {

    class Any : VersionRangeBase(), VersionRange.Continuous {
        private val semVerRange by lazy { AnySemVer() }
        private val mavenRange by lazy { AnyMaven() }

        override val min: RangeBound get() = RangeBound.INFINITE
        override val max: RangeBound get() = RangeBound.INFINITE

        override fun toSemVer(): SemverRange.Continuous = semVerRange
        override fun toMaven(): MavenVersionRange.Continuous = mavenRange
        override fun contains(version: SemanticVersion): Boolean = true

        inner class AnySemVer : SemverRange.Continuous, VersionRange.Continuous by this@Any {
            override val value: String get() = "*"
            override fun toSemVer(): SemverRange.Continuous = this
        }

        inner class AnyMaven : MavenVersionRange.Continuous, VersionRange.Continuous by this@Any {
            override val value: String get() = "(,)"
            override fun toMaven(): MavenVersionRange.Continuous = this
        }
    }

    class None : VersionRangeBase(), VersionRange.Union {
        private val semVerRange by lazy { NoneSemVer() }
        private val mavenRange by lazy { NoneMaven() }

        override fun toSemVer(): SemverRange.Union = semVerRange
        override fun toMaven(): MavenVersionRange.Union = mavenRange
        override fun contains(version: SemanticVersion): Boolean = false
        override val ranges: List<VersionRange> = emptyList()

        inner class NoneSemVer : SemverRange.Union, VersionRange.Union by this@None {
            override val value: String get() = "<0"
            override val ranges: List<SemverRange> = emptyList()
            override fun toSemVer(): SemverRange.Union = this
        }

        inner class NoneMaven : MavenVersionRange.Union, VersionRange.Union by this@None {
            override val value: String get() = "(0,0)"
            override val ranges: List<MavenVersionRange> = emptyList()
            override fun toMaven(): MavenVersionRange.Union = this
        }
    }

    data class Intersection(override val min: RangeBound, override val max: RangeBound) : VersionRangeBase(), VersionRange.Continuous {
        private val semVerRange by lazy { IntersectionSemVer() }
        private val mavenRange by lazy { IntersectionMaven() }

        override fun toSemVer(): SemverRange.Continuous = semVerRange
        override fun toMaven(): MavenVersionRange.Continuous = mavenRange

        override fun contains(version: SemanticVersion): Boolean {
            val minMatch = when (val b = min) {
                is RangeBound.Finite -> if (b.inclusive) version >= b.version else version > b.version
                is RangeBound.Infinite -> true
            }
            val maxMatch = when (val b = max) {
                is RangeBound.Finite -> if (b.inclusive) version <= b.version else version < b.version
                is RangeBound.Infinite -> true
            }
            return minMatch && maxMatch
        }

        inner class IntersectionSemVer : SemverRange.Continuous, VersionRange.Continuous by this@Intersection {
            override val value: String by lazy {
                val minStr = when (val b = min) {
                    is RangeBound.Finite -> if (b.inclusive) ">=${b.version}" else ">${b.version}"
                    is RangeBound.Infinite -> null
                }
                val maxStr = when (val b = max) {
                    is RangeBound.Finite -> if (b.inclusive) "<=${b.version}" else "<${b.version}"
                    is RangeBound.Infinite -> null
                }
                listOfNotNull(minStr, maxStr).takeIf { it.isNotEmpty() }?.joinToString(" ") ?: "*"
            }
            override fun toSemVer(): SemverRange.Continuous = this
        }

        inner class IntersectionMaven : MavenVersionRange.Continuous, VersionRange.Continuous by this@Intersection {
            override val value: String by lazy {
                val (minText, minInc) = when (val b = min) {
                    is RangeBound.Finite -> b.version.toString() to b.inclusive
                    is RangeBound.Infinite -> "" to false
                }
                val (maxText, maxInc) = when (val b = max) {
                    is RangeBound.Finite -> b.version.toString() to b.inclusive
                    is RangeBound.Infinite -> "" to false
                }

                val minBracket = if (minInc) "[" else "("
                val maxBracket = if (maxInc) "]" else ")"
                "$minBracket$minText,$maxText$maxBracket"
            }
            override fun toMaven(): MavenVersionRange.Continuous = this
        }
    }

    data class Union(override val ranges: List<VersionRange>) : VersionRangeBase(), VersionRange.Union {
        private val semVerRange by lazy {
            if (ranges.isEmpty()) VersionRange.NONE.toSemVer()
            else UnionSemVer()
        }
        private val mavenRange by lazy {
            if (ranges.isEmpty()) VersionRange.NONE.toMaven()
            else UnionMaven()
        }

        override fun toSemVer(): SemverRange.Union = semVerRange
        override fun toMaven(): MavenVersionRange.Union = mavenRange
        override fun contains(version: SemanticVersion): Boolean = if (ranges.isEmpty()) false else ranges.any { version in it }

        inner class UnionSemVer : SemverRange.Union, VersionRange.Union by this@Union {
            override val value: String by lazy { ranges.joinToString(" || ") { it.toSemVer().value } }
            override val ranges: List<SemverRange> by lazy { this@Union.ranges.map { it.toSemVer() } }
            override fun toSemVer(): SemverRange.Union = this
        }

        inner class UnionMaven : MavenVersionRange.Union, VersionRange.Union by this@Union {
            override val value: String by lazy { ranges.joinToString(",") { it.value } }
            override val ranges: List<MavenVersionRange> by lazy { this@Union.ranges.map { it.toMaven() } }
            override fun toMaven(): MavenVersionRange.Union = this
        }
    }

    data class Caret(val v: SemanticVersion) : VersionRangeBase(), VersionRange.Continuous {
        private val upper = when {
            v.componentAt(0) != 0 -> v.setMajor { it + 1 }
            v.componentAt(1) != 0 -> v.setMinor { it + 1 }
            else -> v.setPatch { it + 1 }
        }
        private val semVerRange by lazy { CaretSemVer() }
        private val mavenRange by lazy { CaretMaven() }

        override val min: RangeBound get() = RangeBound.Finite(v, true)
        override val max: RangeBound get() = RangeBound.Finite(upper, false)

        override fun toSemVer(): SemverRange.Continuous = semVerRange
        override fun toMaven(): MavenVersionRange.Continuous = mavenRange
        override fun contains(version: SemanticVersion): Boolean = version in v..<upper

        inner class CaretSemVer : SemverRange.Continuous, VersionRange.Continuous by this@Caret {
            override val value: String get() = "^$v"
            override fun toSemVer(): SemverRange.Continuous = this
        }

        inner class CaretMaven : MavenVersionRange.Continuous, VersionRange.Continuous by this@Caret {
            private val upper: SemanticVersion = when {
                v.componentAt(0) != 0 -> v.setMinor { Int.MAX_VALUE }.setPatch { Int.MAX_VALUE }.setComponent(3) { Int.MAX_VALUE }
                v.componentAt(1) != 0 -> v.setPatch { Int.MAX_VALUE }.setComponent(3) { Int.MAX_VALUE }
                else -> v.setComponent(3) { Int.MAX_VALUE }
            }

            override val value: String get() = "[$v,$upper]"
            override val min: RangeBound get() = RangeBound.Finite(v, true)
            override val max: RangeBound get() = RangeBound.Finite(upper, true)
            override fun toMaven(): MavenVersionRange.Continuous = this
        }
    }

    data class Tilde(val v: SemanticVersion) : VersionRangeBase(), VersionRange.Continuous {
        private val upper = v.setMinor { it + 1 }
        private val semVerRange by lazy { TildeSemVer() }
        private val mavenRange by lazy { TildeMaven() }

        override val min: RangeBound get() = RangeBound.Finite(v, true)
        override val max: RangeBound get() = RangeBound.Finite(upper, false)

        override fun toSemVer(): SemverRange.Continuous = semVerRange
        override fun toMaven(): MavenVersionRange.Continuous = mavenRange
        override fun contains(version: SemanticVersion): Boolean = version in v..<upper

        inner class TildeSemVer : SemverRange.Continuous, VersionRange.Continuous by this@Tilde {
            override val value: String get() = "~$v"
            override fun toSemVer(): SemverRange.Continuous = this
        }

        inner class TildeMaven : MavenVersionRange.Continuous, VersionRange.Continuous by this@Tilde {
            private val upper: SemanticVersion = v.setPatch { Int.MAX_VALUE }.setComponent(3) { Int.MAX_VALUE }

            override val value: String get() = "[$v,$upper]"
            override val min: RangeBound get() = RangeBound.Finite(v, true)
            override val max: RangeBound get() = RangeBound.Finite(upper, true)
            override fun toMaven(): MavenVersionRange.Continuous = this
        }
    }

    data class Greater(val v: SemanticVersion) : VersionRangeBase(), VersionRange.Continuous {
        private val semVerRange by lazy { GreaterSemVer() }
        private val mavenRange by lazy { GreaterMaven() }

        override val min: RangeBound get() = RangeBound.Finite(v, false)
        override val max: RangeBound get() = RangeBound.INFINITE

        override fun toSemVer(): SemverRange.Continuous = semVerRange
        override fun toMaven(): MavenVersionRange.Continuous = mavenRange
        override fun contains(version: SemanticVersion): Boolean = version > v

        inner class GreaterSemVer : SemverRange.Continuous, VersionRange.Continuous by this@Greater {
            override val value: String get() = ">$v"
            override fun toSemVer(): SemverRange.Continuous = this
        }

        inner class GreaterMaven : MavenVersionRange.Continuous, VersionRange.Continuous by this@Greater {
            override val value: String get() = "($v,)"
            override fun toMaven(): MavenVersionRange.Continuous = this
        }
    }

    data class GreaterOrEqual(val v: SemanticVersion) : VersionRangeBase(), VersionRange.Continuous {
        private val semVerRange by lazy { GreaterOrEqualSemVer() }
        private val mavenRange by lazy { GreaterOrEqualMaven() }

        override fun toSemVer(): SemverRange.Continuous = semVerRange
        override fun toMaven(): MavenVersionRange.Continuous = mavenRange
        override fun contains(version: SemanticVersion): Boolean = version >= v

        override val min: RangeBound get() = RangeBound.Finite(v, true)
        override val max: RangeBound get() = RangeBound.INFINITE

        inner class GreaterOrEqualSemVer : SemverRange.Continuous, VersionRange.Continuous by this@GreaterOrEqual {
            override val value: String get() = ">=$v"
            override fun toSemVer(): SemverRange.Continuous = this
        }

        inner class GreaterOrEqualMaven : MavenVersionRange.Continuous, VersionRange.Continuous by this@GreaterOrEqual {
            override val value: String get() = "[$v,)"
            override fun toMaven(): MavenVersionRange.Continuous = this
        }
    }

    data class Less(val v: SemanticVersion) : VersionRangeBase(), VersionRange.Continuous {
        private val semVerRange by lazy { LessSemVer() }
        private val mavenRange by lazy { LessMaven() }

        override fun toSemVer(): SemverRange.Continuous = semVerRange
        override fun toMaven(): MavenVersionRange.Continuous = mavenRange
        override fun contains(version: SemanticVersion): Boolean = version < v

        override val min: RangeBound get() = RangeBound.INFINITE
        override val max: RangeBound get() = RangeBound.Finite(v, false)

        inner class LessSemVer : SemverRange.Continuous, VersionRange.Continuous by this@Less {
            override val value: String get() = "<$v"
            override fun toSemVer(): SemverRange.Continuous = this
        }

        inner class LessMaven : MavenVersionRange.Continuous, VersionRange.Continuous by this@Less {
            override val value: String get() = "(,$v)"
            override fun toMaven(): MavenVersionRange.Continuous = this
        }
    }

    data class LessOrEqual(val v: SemanticVersion) : VersionRangeBase(), VersionRange.Continuous {
        private val semVerRange by lazy { LessOrEqualSemVer() }
        private val mavenRange by lazy { LessOrEqualMaven() }

        override val min: RangeBound get() = RangeBound.INFINITE
        override val max: RangeBound get() = RangeBound.Finite(v, true)

        override fun toSemVer(): SemverRange.Continuous = semVerRange
        override fun toMaven(): MavenVersionRange.Continuous = mavenRange
        override fun contains(version: SemanticVersion): Boolean = version <= v

        inner class LessOrEqualSemVer : SemverRange.Continuous, VersionRange.Continuous by this@LessOrEqual {
            override val value: String get() = "<=$v"
            override fun toSemVer(): SemverRange.Continuous = this
        }

        inner class LessOrEqualMaven : MavenVersionRange.Continuous, VersionRange.Continuous by this@LessOrEqual {
            override val value: String get() = "(,$v]"
            override fun toMaven(): MavenVersionRange.Continuous = this
        }
    }
}