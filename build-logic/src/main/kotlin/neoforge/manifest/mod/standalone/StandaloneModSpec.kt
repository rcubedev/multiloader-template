package neoforge.manifest.mod.standalone

import neoforge.manifest.mod.NeoForgeModSpec
import version.VersionRange

data class StandaloneModSpec(
    override val id: String,
    override val namespace: String,
    override val version: String,
    override val displayName: String,
    override val description: String?,
    override val logoFile: String?,
    override val logoBlur: Boolean,
    override val updateJsonUrl: String?,
    override val modUrl: String?,
    override val credits: String?,
    override val authors: String,
    override val displayUrl: String?,
    override val enumExtensions: String?,
    override val javaRange: VersionRange?,
    override val featureFlags: String?
) : NeoForgeModSpec
