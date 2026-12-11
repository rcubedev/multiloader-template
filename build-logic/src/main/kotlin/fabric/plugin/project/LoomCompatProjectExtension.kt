package fabric.plugin.project

import dev.kikugie.stonecutter.build.StonecutterBuildExtension
import fabric.plugin.EXTENSION_NAME
import fabric.plugin.REMAP_STATE_KEY
import fabric.plugin.STONECUTTER_PLUGIN
import fabric.plugin.UNOBF_STATE_KEY
import fabric.plugin.variant.LoomCompatVariantSelectorContainer
import org.gradle.api.Project
import org.gradle.api.plugins.UnknownPluginException
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.TaskProvider
import org.gradle.jvm.tasks.Jar
import org.gradle.kotlin.dsl.findByType
import org.gradle.kotlin.dsl.provideDelegate
import org.gradle.kotlin.dsl.the

abstract class LoomCompatProjectExtension(private val project: Project) {
    private val variantContainer: LoomCompatVariantSelectorContainer? = project.extensions.findByType<LoomCompatVariantSelectorContainer>()

    val isUnobfuscated: Boolean = project.isUnobfuscated()
    val modJar: TaskProvider<Jar> by lazy { project.jarTask("jar") }
    val modSourcesJar: TaskProvider<Jar> by lazy { project.jarTask("sourcesJar") }

    init {
        if (isUnobfuscated) project.configureUnobfLoom()
        else project.configureRemapLoom()
    }

    private fun Project.configureUnobfLoom() {
        tryApplyLoom(getUnobfPlugin())

        the<SourceSetContainer>().all {
            setupConfigurationAliases(this)
        }

        configurations.register("mappings") {
            isCanBeResolved = false
            isCanBeConsumed = false
        }

        configurations.register("namedElements") {
            extendsFrom(configurations.named("apiElements"))
            isCanBeResolved = false
            isCanBeConsumed = true
        }
    }

    private fun Project.configureRemapLoom() {
        tryApplyLoom(getRemapPlugin())
    }

    private fun Project.setupConfigurationAliases(sourceSet: SourceSet) {
        fun create(name: String) = with(configurations) {
            if (name !in names) return@with

            val configuration = register("mod${name.replaceFirstChar(Char::uppercaseChar)}")
            named(name) { extendsFrom(configuration) }
        }

        create(sourceSet.apiConfigurationName)
        create(sourceSet.implementationConfigurationName)
        create(sourceSet.compileOnlyConfigurationName)
        create(sourceSet.compileOnlyApiConfigurationName)
        create(sourceSet.runtimeOnlyConfigurationName)
        if (SourceSet.isMain(sourceSet)) create("localRuntime")
    }

    private fun Project.tryApplyLoom(id: String) {
        val rootBuildFile = extensions.findByType<LoomCompatRootInfo>()?.buildFile?.orNull
        try {
            plugins.apply(id)
        } catch (_: UnknownPluginException) {
            error("""
                Plugin dependency for $id is not defined.
                Make sure you have declared it with 'apply false' in ${rootBuildFile?.let { "file://$it" } ?: "the root project's plugins block."}
            """.trimIndent())
        }
    }

    private fun Project.isUnobfuscated(): Boolean {
        val hasUnobfProp = hasProperty(UNOBF_STATE_KEY)
        val hasRemapProp = hasProperty(REMAP_STATE_KEY)

        if (hasUnobfProp && hasRemapProp)
            error("Cannot specify both '$UNOBF_STATE_KEY' property and '$REMAP_STATE_KEY' property simultaneously. Choose one.")

        return when {
            hasUnobfProp -> checkNotNull(property(UNOBF_STATE_KEY)?.toString()?.toBooleanStrictOrNull()) {
                "Property $UNOBF_STATE_KEY is not a boolean"
            }

            hasRemapProp -> !checkNotNull(property(REMAP_STATE_KEY)?.toString()?.toBooleanStrictOrNull()) {
                "Property $REMAP_STATE_KEY is not a boolean"
            }

            else -> fetchVariantFromSettingsContainer() ?: stonecutterVariantOrNull() ?: cannotFindLoomVariant()
        }
    }

    private fun Project.fetchVariantFromSettingsContainer(): Boolean? {
        val selector = variantContainer?.loomVariantSelector?.orNull ?: return null
        return with(selector) { isUnobfuscated() } // fixme resolves to other ext func
    }

    private fun Project.stonecutterVariantOrNull(): Boolean? {
        if (!plugins.hasPlugin(STONECUTTER_PLUGIN)) return null
        return try {
            val build = the<StonecutterBuildExtension>()
            build.current.parsed >= "26"
        } catch (_: ClassNotFoundException) {
            null
        }
    }

    private fun cannotFindLoomVariant(): Nothing {
        error("""
            Could not find which Fabric Loom variant to use.

            Resolve this by doing one of the following:
            - Declare either project property '$UNOBF_STATE_KEY'=true|false or '$REMAP_STATE_KEY'=true|false
            - Apply the plugin to 'settings.gradle(.kts)' and configure a variant selector with `$EXTENSION_NAME.unobfuscated { this: Project -> ... }`
            - Apply Stonecutter and ensure the version format is compatible
            """.trimIndent())
    }

    private fun Project.jarTask(name: String): TaskProvider<Jar> {
        if (isUnobfuscated) return tasks.named(name, Jar::class.java)
        return tasks.named("remap${name.replaceFirstChar(Char::uppercaseChar)}", Jar::class.java)
    }
}
