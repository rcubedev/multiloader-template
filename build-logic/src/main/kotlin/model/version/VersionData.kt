package model.version

import config.ModuleConfig
import model.ModData
import model.Side
import org.gradle.api.GradleException
import version.VersionRange
import version.VersionRangeParser

@JvmInline
value class VersionData(val modData: ModData) {
    private val config: ModuleConfig get() = modData.config

    private val injected: Map<String, Pair<String, Side>> get() = mapOf(
        "minecraft" to (modData.mc to Side.BOTH),
        "java" to (modData.java.toString() to Side.BOTH)
    )

    val minecraft: VersionEntry get() = this["minecraft"]

    val java: VersionEntry get() = this["java"]

    val all: Map<String, VersionEntry> get() = getDependencyNames().mapNotNull { name -> getOrNull(name)?.let { name to it } }.toMap()

    //todo: remove?
    val explicit: Map<String, VersionEntry> get() =
        getDependencyNames().mapNotNull { name -> getOrNull(name)?.let { name to it } }.toMap()

    fun getOrNull(name: String): VersionEntry? {
        val version = getVersionOrNull(name) ?: return null
        val range = resolveVersionRange(name, version) ?: return null
        val side = getSide(name)
        return VersionEntry(name, version, range, side)
    }

    operator fun get(name: String): VersionEntry = getOrNull(name) ?: throw GradleException("No such version entry '$name'. Known entries: ${all.keys.sorted()}")

    private fun getVersionOrNull(name: String): String? {
        return injected[name]?.first ?: config.getOrNull("deps.$name.version")
    }

    private fun resolveVersionRange(name: String, version: String): VersionRange? =
        config.getOrNull("deps.$name.supported_range")?.let { VersionTemplate(it).toRange(version) }

    private fun getSide(name: String): Side =
        config.getOrNull("deps.$name.side")?.uppercase()?.let { sideStr ->
            try {
                return Side.valueOf(sideStr)
            } catch (e: IllegalArgumentException) {
                throw GradleException("Unknown side '$sideStr' for version entry '$name'. Supported sides: ${Side.entries}", e)
            }
        } ?: injected[name]?.second ?: Side.BOTH

    private fun getDependencyNames(): Set<String> {
        val depsMap = config.rawOrNull("deps")?.asMap() ?: return injected.keys
        return injected.keys + depsMap.keys
    }
}
