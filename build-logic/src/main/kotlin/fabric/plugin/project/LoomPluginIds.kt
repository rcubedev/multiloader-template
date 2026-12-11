package fabric.plugin.project

import fabric.plugin.REMAP_PLUGIN_DEFAULT
import fabric.plugin.REMAP_PLUGIN_KEY
import fabric.plugin.UNOBF_PLUGIN_DEFAULT
import fabric.plugin.UNOBF_PLUGIN_KEY
import org.gradle.api.Project
import org.gradle.kotlin.dsl.extra

internal fun Project.getUnobfPlugin(): String = when {
    extra.has(UNOBF_PLUGIN_KEY) -> checkNotNull(extra[UNOBF_PLUGIN_KEY]?.toString()) {
        "Expected property '$UNOBF_PLUGIN_KEY' to be a String, found null"
    }
    else -> UNOBF_PLUGIN_DEFAULT
}

internal fun Project.getRemapPlugin(): String = when {
    extra.has(REMAP_PLUGIN_KEY) -> checkNotNull(extra[REMAP_PLUGIN_KEY]?.toString()) {
        "Expected property '$REMAP_PLUGIN_KEY' to be a String, found null"
    }
    else -> REMAP_PLUGIN_DEFAULT
}
