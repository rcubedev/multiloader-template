package neoforge.manifest.mod.main

import neoforge.manifest.mod.NeoForgeModSpec
import neoforge.manifest.mod.creditsOf
import version.VersionRange

class MainModSpec(
    private val builder: MainModBuilder,
) : NeoForgeModSpec {
    override val id: String by builder::id
    override val namespace: String get() = builder.namespace.ifEmpty { builder.id }
    override val version: String by builder::version
    override val displayName: String by builder::displayName
    override val description: String? by builder::description
    override val logoFile: String? by builder::logoFile
    override val logoBlur: Boolean by builder::logoBlur
    override val updateJsonUrl: String? by builder::updateJsonUrl
    override val modUrl: String? by builder::modUrl
    override val credits: String
        get() = creditsOf(builder.credits, builder.contributors)
    override val authors: String get() = builder.authors.joinToString(", ")
    override val displayUrl: String? by builder::displayUrl
    override val enumExtensions: String? by builder::enumExtensions
    override val javaRange: VersionRange? by builder::javaRange
    override val featureFlags: String? by builder::featureFlags
}
