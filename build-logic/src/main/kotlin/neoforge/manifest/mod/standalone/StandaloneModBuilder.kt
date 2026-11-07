package neoforge.manifest.mod.standalone

import neoforge.manifest.mod.NeoForgeModBuilder
import neoforge.manifest.mod.creditsOf
import version.VersionRange

class StandaloneModBuilder(override val id: String, override val version: String) : NeoForgeModBuilder {
    override var namespace: String = id
    override var displayName: String = id
    override var description: String? = null
    override var credits: String? = null
    override var logoFile: String? = null
    override var logoBlur: Boolean = false
    override var displayUrl: String? = null
    override var modUrl: String? = null
    override var updateJsonUrl: String? = null
    override var enumExtensions: String? = null
    override var featureFlags: String? = null

    internal var javaRange: VersionRange? = null
    internal val authors = mutableListOf<String>()
    internal val contributors = mutableListOf<String>()

    override fun build() = StandaloneModSpec(
        id = id,
        namespace = namespace,
        version = version,
        displayName = displayName,
        description = description,
        logoFile = logoFile,
        logoBlur = logoBlur,
        updateJsonUrl = updateJsonUrl,
        modUrl = modUrl,
        credits = creditsOf(credits, contributors),
        authors = authors.joinToString(", ").ifEmpty { "Unknown" },
        displayUrl = displayUrl,
        enumExtensions = enumExtensions,
        javaRange = javaRange,
        featureFlags = featureFlags
    )

    override fun java(range: VersionRange) = apply {
        javaRange = range
    }

    override fun authors(vararg names: String): NeoForgeModBuilder = apply {
        authors.addAll(names)
    }

    override fun contributors(vararg names: String): NeoForgeModBuilder = apply {
        contributors.addAll(names)
    }
}
