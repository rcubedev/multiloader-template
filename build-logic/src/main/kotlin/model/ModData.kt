package model

import config.ModuleConfig
import model.version.VersionData
import org.gradle.api.GradleException
import kotlin.text.toInt
import kotlin.text.uppercase

class ModData(val config: ModuleConfig) {
    val mc: String get() = config.version
    val java: Int get() = config["java_version"].toInt()

    val module: String get() = config.module

    val id: String get() = config["mod.id"].also {
        if (!MOD_ID.matches(it)) throw GradleException("Invalid mod.id '$it': use 2-64 lowercase letters, digits or underscores, starting with a letter.")
    }
    val archiveName: String get() = config.getOrNull("mod.archive_name") ?: id
    val name: String get() = config["mod.name"]
    val version: String get() = config["mod.version"]
    val description: String get() = config["mod.description"]
    val license: String get() = config["mod.license"]
    val environment: Side get() {
        val sideStr = config["mod.environment"].uppercase()
        try {
            return Side.valueOf(sideStr)
        } catch (e: IllegalArgumentException) {
            throw GradleException("Unknown side for mod environment: $sideStr. Supported sides: ${Side.entries}", e)
        }
    }

    val group: String get() = config["mod.group"]

    val authors: List<String> get() = config.getList("mod.authors")
    val contributors: List<String> get() = config.getListOrNull("mod.contributors") ?: emptyList()

    val github: String get() = config["mod.github"]
    val issues: String get() = config.getOrNull("mod.issues") ?: "${github.removeSuffix("/")}/issues"

    val versions: VersionData get() = VersionData(this)

    companion object {
        private val MOD_ID = Regex("^[a-z][a-z0-9_]{1,63}$")
    }
}
