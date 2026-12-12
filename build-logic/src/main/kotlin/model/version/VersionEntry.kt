package model.version

import model.Side
import org.gradle.api.GradleException
import version.VersionRange

data class VersionEntry(val name: String, val version: String, val range: VersionRange?, val side: Side,
                        val modrinth: String?, val curseforge: String?, val modrinthVersion: String? = null) {
    val requiredRange: VersionRange
        get() = range ?: throw GradleException("'$name' has no range")

    fun withRange(template: VersionTemplate, mc: String): VersionEntry = copy(range = template.toRange(version, mc))

    fun named(id: String): VersionEntry = copy(name = id)
}
