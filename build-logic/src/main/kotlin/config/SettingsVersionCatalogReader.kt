package config

import dev.eav.tomlkt.Toml
import dev.eav.tomlkt.TomlElement
import dev.eav.tomlkt.TomlLiteral
import dev.eav.tomlkt.TomlTable
import dev.eav.tomlkt.asTomlTable
import org.gradle.api.initialization.Settings

class SettingsVersionCatalogReader(private val settings: Settings, private val path: String = "gradle/libs.versions.toml") {
    private val tomlContentProvider = settings.providers.fileContents(settings.layout.settingsDirectory.file(path)).asText

    val versions = VersionAccessor()
    val pluginIds = PluginIdAccessor()
    val plugins = PluginAccessor()

    private val rootTable: TomlTable by lazy {
        val text = tomlContentProvider.orNull ?: error("Failed to read '$path'. Ensure the file exists.")
        try {
            Toml.parseToTomlTable(text)
        } catch (e: Exception) {
            error("Malformed TOML syntax in '$path': ${e.message}")
        }
    }

    private val versionTable: TomlTable? get() = rootTable["versions"]?.asTomlTable()
    private val pluginsTable: TomlTable? get() = rootTable["plugins"]?.asTomlTable()

    private fun normalise(alias: String): String = alias.replace("-", ".").replace("_", ".")

    private fun TomlTable.getNormalised(alias: String): TomlElement? {
        val target = normalise(alias)
        return entries.firstOrNull { normalise(it.key) == target }?.value
    }

    private fun TomlElement.extractString(): String? {
        return when (this) {
            is TomlLiteral -> this.content
            else -> this.toString().removeSurrounding("\"").removeSurrounding("'") // fixme idk if this is needed
        }
    }

    inner class VersionAccessor {
        fun getOrNull(alias: String): String? {
            val table = versionTable ?: return null
            val versionElement = table.getNormalised(alias) ?: return null

            return when (versionElement) {
                is TomlTable -> (versionElement["strictly"] ?: versionElement["require"] ?: versionElement["prefer"])?.extractString()
                else -> versionElement.extractString()
            }
        }

        operator fun get(alias: String): String = requireNotNull(getOrNull(alias)) {
            "Version alias '$alias' was not found in version catalog"
        }
    }

    inner class PluginIdAccessor {
        fun getOrNull(alias: String): String? {
            val table = pluginsTable ?: return null
            val pluginElement = table.getNormalised(alias) ?: return null

            return when (pluginElement) {
                is TomlTable -> pluginElement["id"]?.extractString() ?: error("Plugin alias '$alias' is missing required 'id' attribute")
                else -> pluginElement.extractString()?.substringBefore(':')
            }
        }

        operator fun get(alias: String): String = requireNotNull(getOrNull(alias)) {
            "Plugin ID for alias '$alias' was not found in version catalog"
        }
    }

    inner class PluginAccessor {
        fun getOrNull(alias: String): CatalogPlugin? {
            val id = pluginIds.getOrNull(alias) ?: return null
            val table = pluginsTable ?: return null
            val pluginElement = table.getNormalised(alias) ?: return null

            return when (pluginElement) {
                is TomlTable -> {
                    val version = pluginElement["version"]?.let { v ->
                        when (v) {
                            is TomlTable -> {
                                val resolved = (v["strictly"] ?: v["require"] ?: v["prefer"])?.extractString()
                                resolved ?: v["ref"]?.extractString()?.let { ref ->
                                    versions.getOrNull(ref) ?: error("Plugin alias '$alias' references unknown version.ref '$ref'")
                                }
                            }
                            else -> v.extractString()
                        }
                    } ?: pluginElement["version.ref"]?.extractString()?.let { ref ->
                        versions.getOrNull(ref) ?: error("Plugin alias '$alias' references unknown version.ref '$ref'")
                    } ?: error("Plugin alias '$alias' must define either a 'version' or 'version.ref'")
                    CatalogPlugin(id, version)
                }
                else -> {
                    val shorthand = pluginElement.extractString() ?: return null
                    val version = shorthand.substringAfter(':', "").ifEmpty {
                        error("Invalid plugin shorthand notation '$shorthand' for alias '$alias'. Expected 'plugin.id:version'.")
                    }
                    CatalogPlugin(id, version)
                }
            }
        }

        operator fun get(alias: String): CatalogPlugin = requireNotNull(getOrNull(alias)) {
            "Plugin alias '$alias' was not found in version catalog"
        }
    }

    data class CatalogPlugin(val id: String, val version: String)
}