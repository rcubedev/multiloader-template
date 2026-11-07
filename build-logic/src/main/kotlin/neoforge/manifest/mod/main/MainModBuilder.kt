package neoforge.manifest.mod.main

import neoforge.manifest.NeoForgeManifestSpec
import neoforge.manifest.mod.NeoForgeModBuilder
import neoforge.manifest.mod.NeoForgeModSpec
import version.VersionRange

class MainModBuilder(private val spec: NeoForgeManifestSpec) : NeoForgeModBuilder {
    override val id: String by spec::id
    override val version: String by spec::version

    override var namespace: String = ""
    override var displayName: String by spec::name
    override var description: String?
        get() = spec.description
        set(value) { spec.description = value.orEmpty() }

    override var credits: String? = null // [Credits]

    override var logoFile: String? by spec::icon
    override var logoBlur: Boolean = false

    override var displayUrl: String? by spec::homepage
    override var modUrl: String? = null
    override var updateJsonUrl: String? = null

    override var enumExtensions: String? = null
    override var featureFlags: String? = null

    internal val javaRange: VersionRange? by spec::javaRange
    internal val authors: List<String> get() = spec.authors
    internal val contributors: List<String> get() = spec.contributors

    internal val builtSpec: MainModSpec = MainModSpec(this)

    override fun build(): NeoForgeModSpec = builtSpec

    override fun java(range: VersionRange): NeoForgeModBuilder = apply {
        spec.java(range)
    }

    override fun authors(vararg names: String): NeoForgeModBuilder = apply {
        spec.authors(*names)
    }

    override fun contributors(vararg names: String): NeoForgeModBuilder = apply {
        spec.contributors(*names)
    }
}
