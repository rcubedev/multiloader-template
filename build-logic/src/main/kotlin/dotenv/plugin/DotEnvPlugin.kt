package dotenv.plugin

import dotenv.DotEnv
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.Directory
import org.gradle.api.initialization.Settings
import org.gradle.api.plugins.ExtensionAware

abstract class DotEnvPlugin : Plugin<ExtensionAware> {
    override fun apply(target: ExtensionAware) {
        when (target) {
            is Settings -> register(target, target.layout.settingsDirectory)
            is Project -> register(target, target.layout.settingsDirectory)
            else -> throw UnsupportedOperationException("dotenv can only be applied to settings and projects, but it was applied to: ${target::class.qualifiedName}")
        }
    }

    private fun register(target: ExtensionAware, directory: Directory) {
        target.extensions.create("dotenv", DotEnv::class.java, directory.file(".env"))
    }
}
