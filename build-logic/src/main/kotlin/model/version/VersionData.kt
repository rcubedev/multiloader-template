package model.version

import config.ModuleConfig
import model.ModData
import model.Side
import org.gradle.api.GradleException
import version.VersionRange

class VersionData(private val modData: ModData) {
    private val config: ModuleConfig get() = modData.config

    private val injected: Map<String, Pair<String, Side>> get() = mapOf(
        "minecraft" to (modData.mc to Side.BOTH),
        "java" to (modData.java.toString() to Side.BOTH)
    )

    val minecraft: VersionEntry get() = this["minecraft"]
    val java: VersionEntry get() = this["java"]

    val all: Map<String, VersionEntry> get() = getNames().mapNotNull(::getOrNull).associateBy { it.name }

    operator fun get(name: String): VersionEntry = getOrNull(name)
        ?: throw GradleException("No such version entry '$name'. Known entries: ${all.keys.sorted()}")

    fun getOrNull(name: String): VersionEntry? {
        val version = getVersion(name) ?: return null
        val range = getRange(name, version) ?: return null
        return VersionEntry(name, version, range, getSide(name), getSlug(name, "modrinth"),
            getSlug(name, "curseforge"), getModrinthVersion(name, version))
    }

    private fun getVersion(name: String): String? = injected[name]?.first ?: dep(name, "version")

    private fun getRange(name: String, version: String): VersionRange? =
        config.getOrNull("deps.$name.supported_range")?.let { VersionTemplate(it).toRange(version, modData.mc) }

    private fun getModrinthVersion(name: String, version: String): String? =
        dep(name, "modrinth_version")?.let { VersionTemplate(it).resolve(version, modData.mc) }

    private fun getSide(name: String): Side {
        val value = dep(name, "side") ?: return injected[name]?.second ?: Side.BOTH
        return Side.entries.find { it.name.equals(value, ignoreCase = true) }
            ?: throw GradleException("Unknown side '$value' for version entry '$name'. Supported sides: ${Side.entries}")
    }

    private fun getSlug(name: String, site: String): String? = dep(name, site) ?: dep(name, "slug")

    private fun getNames(): Set<String> = injected.keys + config.rawOrNull("deps")?.asMap()?.keys.orEmpty()

    private fun dep(name: String, key: String): String? = config.getOrNull("deps.$name.$key")
}
