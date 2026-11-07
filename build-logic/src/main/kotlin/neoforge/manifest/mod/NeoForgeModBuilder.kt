package neoforge.manifest.mod

import manifest.ManifestDsl
import model.version.VersionEntry
import version.VersionRange

@ManifestDsl
interface NeoForgeModBuilder {
    val id: String
    val version: String
    var namespace: String
    var displayName: String
    var description: String?
    var credits: String?
    var logoFile: String?
    var logoBlur: Boolean
    var displayUrl: String?
    var modUrl: String?
    var updateJsonUrl: String?
    var enumExtensions: String?
    var featureFlags: String?

    fun build(): NeoForgeModSpec

    fun java(versionEntry: VersionEntry): NeoForgeModBuilder = apply {
        java(versionEntry.requiredRange)
    }

    fun java(range: VersionRange): NeoForgeModBuilder

    fun authors(vararg names: String): NeoForgeModBuilder

    fun contributors(vararg names: String): NeoForgeModBuilder
}
