package fabric.plugin.dependency

import org.gradle.api.Project
import org.gradle.api.artifacts.Dependency
import org.gradle.kotlin.dsl.get
import org.gradle.kotlin.dsl.provideDelegate

abstract class LoomCompatDependencyExtension(private val project: Project, private val unobfuscated: Boolean) {
    private val mappings by lazy {
        //todo support parchment by mimicking loom layered
        val loom = project.extensions["loom"]
        val method = loom::class.java.getMethod("officialMojangMappings")
        method.invoke(loom)
    }

    fun applyMojangMappings(): Dependency? = when {
        unobfuscated -> null
        else -> project.dependencies.add("mappings", mappings)
    }
}
