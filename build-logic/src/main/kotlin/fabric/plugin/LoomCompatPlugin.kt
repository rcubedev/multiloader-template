package fabric.plugin

// Heavily based on KikuGie/loom-back-compat, under the "Unlicense" licence
// Link: https://codeberg.org/KikuGie/loom-back-compat/src/commit/fea4018c9741f2a255ad8a133e0a2ccc8e7bcc92/src/main/kotlin/dev/kikugie/loomx/LoomCompatPlugin.kt

import dev.kikugie.stonecutter.build.StonecutterBuildExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.Dependency
import org.gradle.api.initialization.Settings
import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.plugins.UnknownPluginException
import org.gradle.api.provider.Property
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.TaskProvider
import org.gradle.jvm.tasks.Jar
import org.gradle.kotlin.dsl.*
import org.gradle.kotlin.dsl.get
import java.io.Serializable

private const val EXTENSION_NAME: String = "loomx"

private const val UNOBF_STATE_KEY: String = "$EXTENSION_NAME.unobfuscated"
private const val REMAP_STATE_KEY: String = "$EXTENSION_NAME.obfuscated"

private const val UNOBF_PLUGIN_KEY = "$EXTENSION_NAME.loom_unobf_plugin"
private const val REMAP_PLUGIN_KEY = "$EXTENSION_NAME.loom_remap_plugin"

private const val UNOBF_PLUGIN_DEFAULT = "net.fabricmc.fabric-loom"
private const val REMAP_PLUGIN_DEFAULT = "net.fabricmc.fabric-loom-remap"

private const val STONECUTTER_PLUGIN = "dev.kikugie.stonecutter"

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

abstract class LoomCompatProjectExtension(private val project: Project) {
    private val variantContainer: LoomCompatVariantSelectorContainer? = project.gradle.extensions.findByType<LoomCompatVariantSelectorContainer>()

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
        try {
            plugins.apply(id)
        } catch (_: UnknownPluginException) {
            error("""
                Plugin dependency for $id is not defined.
                Make sure you have declared it with 'apply false' in file://${rootProject.buildFile.absolutePath}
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

abstract class LoomCompatSettingsExtension(private val settings: Settings) {
    private val variantContainer: LoomCompatVariantSelectorContainer = settings.gradle.extensions.findByType<LoomCompatVariantSelectorContainer>()
        ?: settings.gradle.extensions.create("LoomCompatVariantSelector")

    fun unobfuscated(selector: LoomCompatVariantSelectorContainer.LoomVariantSelector) {
        variantContainer.loomVariantSelector.set(selector)
    }
}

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

abstract class LoomCompatVariantSelectorContainer {
    abstract val loomVariantSelector: Property<LoomVariantSelector>

    fun interface LoomVariantSelector : Serializable {
        fun Project.isUnobfuscated(): Boolean
    }
}

private fun Project.getUnobfPlugin(): String = when {
    extra.has(UNOBF_PLUGIN_KEY) -> checkNotNull(extra[UNOBF_PLUGIN_KEY]?.toString()) {
        "Expected property '$UNOBF_PLUGIN_KEY' to be a String, found null"
    }
    else -> UNOBF_PLUGIN_DEFAULT
}

private fun Project.getRemapPlugin(): String = when {
    extra.has(REMAP_PLUGIN_KEY) -> checkNotNull(extra[REMAP_PLUGIN_KEY]?.toString()) {
        "Expected property '$REMAP_PLUGIN_KEY' to be a String, found null"
    }
    else -> REMAP_PLUGIN_DEFAULT
}