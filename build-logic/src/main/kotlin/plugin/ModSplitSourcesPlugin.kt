package plugin

import ext.registerExtending
import org.gradle.api.NamedDomainObjectProvider
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.SourceSet
import org.gradle.jvm.tasks.Jar
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.named

abstract class SplitSourcesExtension {
    internal lateinit var client: NamedDomainObjectProvider<SourceSet>
    fun configureClient(action: (SourceSet) -> Unit) {
        client.configure { action(this) }
    }
}

abstract class ModSplitSourcesPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val extension = project.extensions.create("splitSources", SplitSourcesExtension::class.java)
        val sourceSets = project.extensions.getByType<JavaPluginExtension>().sourceSets

        val client = sourceSets.registerExtending("client", sourceSets.named("main"), project.configurations)
        extension.client = client

        project.tasks.named<Jar>("jar") { from(client.map { it.output }) }

        if ("sourcesJar" in project.tasks.names) {
            project.tasks.named<Jar>("sourcesJar") { from(client.map { it.allSource }) }
        }
    }
}