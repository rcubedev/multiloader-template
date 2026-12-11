package fabric.plugin

// Heavily based on KikuGie/loom-back-compat, under the "Unlicense" licence
// Link: https://codeberg.org/KikuGie/loom-back-compat/src/commit/fea4018c9741f2a255ad8a133e0a2ccc8e7bcc92/src/main/kotlin/dev/kikugie/loomx/LoomCompatPlugin.kt

import fabric.plugin.dependency.LoomCompatDependencyExtension
import fabric.plugin.project.LoomCompatProjectExtension
import fabric.plugin.settings.LoomCompatSettingsExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.initialization.Settings
import org.gradle.api.plugins.ExtensionAware
import org.gradle.kotlin.dsl.create

abstract class LoomCompatPlugin : Plugin<ExtensionAware> {
    override fun apply(target: ExtensionAware): Unit = when(target) {
        is Project -> target.configureProject()
        is Settings -> target.configureSettings()
        else -> throw UnsupportedOperationException("$EXTENSION_NAME can only be applied to settings and projects, but it was applied to: ${target::class.qualifiedName}")
    }

    private fun Project.configureProject() {
        val extension = extensions.create<LoomCompatProjectExtension>(EXTENSION_NAME, this)
        dependencies.extensions.create<LoomCompatDependencyExtension>(EXTENSION_NAME, project, extension.isUnobfuscated)
    }

    private fun Settings.configureSettings() {
        extensions.create<LoomCompatSettingsExtension>(EXTENSION_NAME, this)
    }
}
