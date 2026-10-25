package model

import config.ModuleConfig
import org.gradle.api.GradleException
import version.VersionRange
import version.VersionRangeParser

@JvmInline
value class DependencyData(val modData: ModData) {
    private val config: ModuleConfig get() = modData.config

    companion object {
        private val VERSION_PLACEHOLDER = Regex("""(\\*)\$\{VERSION}""")
    }

    private val injected: Map<String, Pair<String, Side>> get() = mapOf(
        "minecraft" to (modData.mc to Side.BOTH),
        "java" to (modData.java.toString() to Side.BOTH)
    )

    val minecraft: Dependency get() = this["minecraft"]

    val java: Dependency get() = this["java"]

    val all: Map<String, Dependency> get() = getDependencyNames().mapNotNull { name -> getOrNull(name)?.let { name to it } }.toMap()

    val explicit: Map<String, Dependency> get() =
        getDependencyNames().mapNotNull { name -> getOrNull(name, allowMissingRange = false)?.let { name to it } }.toMap()

    fun getOrNull(name: String, allowMissingRange: Boolean = true): Dependency? {
        val version = getVersionOrNull(name) ?: return null
        val range = resolveVersionRange(name, version, allowMissingRange) ?: return null
        val side = getSide(name)
        return Dependency(name, version, range, side)
    }

    operator fun get(name: String): Dependency = requireNotNull(getOrNull(name)) {
        "No such dependency '$name'"
    }

    private fun getVersionOrNull(name: String): String? {
        return injected[name]?.first ?: config.getOrNull("deps.$name.version")
    }

    private fun resolveVersionRange(name: String, version: String, allowMissingRange: Boolean): VersionRange? {
        val template = config.getOrNull("deps.$name.supported_range") ?: run {
            if (!allowMissingRange) return null
            config.project.logger.warn("No supported_range found for deps.$name at deps.$name.supported_range, falling back to >=$version")
            $$">=${VERSION}"
        }

        val rawRange = resolveTemplate(template, version)
        return VersionRangeParser.parse(rawRange)
    }

    private fun getSide(name: String): Side {
        config.getOrNull("deps.$name.side")?.uppercase()?.let { sideStr ->
            try {
                return Side.valueOf(sideStr)
            } catch (e: IllegalArgumentException) {
                throw GradleException("Unknown side '$sideStr' for dependency '$name'. Supported sides: ${Side.entries}", e)
            }
        }
        return injected[name]?.second ?: return Side.BOTH
    }

    private fun getDependencyNames(): Set<String> {
        val depsMap = config.rawOrNull("deps")?.asMap() ?: return injected.keys
        return injected.keys + depsMap.keys
    }

    private fun resolveTemplate(template: String, version: String): String = VERSION_PLACEHOLDER.replace(template) { match ->
        val slashes = match.groupValues[1].length
        val prefix = "\\".repeat(slashes / 2)
        val escaped = slashes % 2 != 0
        prefix + if (escaped) $$"${VERSION}" else version
    }
}

data class Dependency(val name: String, val version: String, val range: VersionRange, val side: Side)

enum class Side {
    BOTH,
    CLIENT,
    SERVER
}