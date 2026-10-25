package plugin

import config.SettingsConfig
import dev.kikugie.stonecutter.settings.StonecutterSettingsExtension
import org.gradle.api.Plugin
import org.gradle.api.initialization.Settings

class StonecutterSettingsPlugin : Plugin<Settings> {
    override fun apply(settings: Settings) {
        settings.extensions.configure<StonecutterSettingsExtension>("stonecutter") {
            kotlinController.set(true)
            centralScript.set("build.gradle.kts")

            val config = SettingsConfig(this)
            val versions = config.getList("versions")
            val modules = config.getList("modules")

            create(settings.rootProject) {
                versions(*versions.toTypedArray())

                val versionEnabledModules = versions.associateWith { ver ->
                    config.getListOrNull("enabled_modules", version = ver)?.toSet()
                }

                val moduleToValidVersions = modules.associateWith { module ->
                    val parents = config.getInheritChain(module).apply { removeFirst() }

                    versions.filter { ver ->
                        val enabledModules = versionEnabledModules[ver]
                        val isEnabled = enabledModules == null || module in enabledModules

                        if (isEnabled) {
                            val allParentsActive = parents.all { parent ->
                                enabledModules == null || parent in enabledModules
                            }

                            require(allParentsActive) {
                                "Module '$module' is enabled for version '$ver', but one or more of its inherited " +
                                        "parents are not active for this version."
                            }
                        }
                        isEnabled
                    }
                }

                moduleToValidVersions.forEach { (module, validVersions) ->
                    if (validVersions.isNotEmpty()) {
                        branch(module) {
                            versions(*validVersions.toTypedArray())
                        }
                    }
                }
            }
        }
    }
}