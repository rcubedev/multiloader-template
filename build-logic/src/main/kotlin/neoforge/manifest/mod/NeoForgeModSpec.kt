package neoforge.manifest.mod

import version.VersionRange

interface NeoForgeModSpec {
    val id: String
    val namespace: String
    val version: String
    val displayName: String
    val description: String?
    val logoFile: String?
    val logoBlur: Boolean
    val updateJsonUrl: String?
    val modUrl: String?
    val credits: String?
    val authors: String
    val displayUrl: String?
    val enumExtensions: String?
    val javaRange: VersionRange?
    val featureFlags: String?
}
