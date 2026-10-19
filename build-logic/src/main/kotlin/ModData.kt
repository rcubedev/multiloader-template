import org.gradle.api.GradleException

@JvmInline
value class ModData(val config: ProjectConfig) {
    val mc: String get() = config.version
    val java: Int get() = config["java_version"].toInt()

    val id: String get() = config["mod.id"]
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

    val dependencies: DependencyData get() = DependencyData(this)
}

sealed class MetadataGenerator(val modData: ModData) {
    abstract val replacer: Map<String, String>

    sealed class TopLevelMetadata(modData: ModData) : MetadataGenerator(modData) {
        class FabricTopLevelMetadata(modData: ModData) : TopLevelMetadata(modData) {
            override val replacer: Map<String, String> = mapOf(
                "environment" to when(modData.environment) {
                    Side.BOTH -> "*"
                    Side.CLIENT -> "client"
                    Side.SERVER -> "server"
                }
            )
        }

        class NeoForgeTopLevelMetadata(modData: ModData) : TopLevelMetadata(modData) {
            override val replacer: Map<String, String> = mapOf("environment" to modData.environment.name)
        }
    }

    class CommonTopLevelMetadata(modData: ModData) : MetadataGenerator(modData) {
        override val replacer: Map<String, String> = mapOf(
            "id" to modData.id,
            "name" to modData.name,
            "version" to modData.version,
            "description" to modData.description,
            "license" to modData.license,
            "group" to modData.group,

            "github" to modData.github,
            "issues" to modData.issues,
        )
    }

    sealed class AuthorsMetadata(modData: ModData) : MetadataGenerator(modData) {
        val authors get() = modData.authors

        class FabricAuthorsMetadata(modData: ModData) : AuthorsMetadata(modData) {
            override val replacer: Map<String, String> = mapOf(
                "authors" to authors.joinToString(",\n        ") { "\"$it\"" }
            )
        }

        class NeoForgeAuthorsMetadata(modData: ModData) : AuthorsMetadata(modData) {
            override val replacer: Map<String, String> = mapOf(
                "authors" to authors.joinToString(", ")
            )
        }
    }

    sealed class ContributorMetadata(modData: ModData) : MetadataGenerator(modData) {
        val contributors get() = modData.contributors

        class FabricContributorMetadata(modData: ModData) : ContributorMetadata(modData) {
            override val replacer: Map<String, String> = mapOf(
                "contributors" to contributors.joinToString(",\n        ") { "\"$it\"" }
            )
        }

        class NeoForgeContributorMetadata(modData: ModData) : ContributorMetadata(modData) {
            override val replacer: Map<String, String> = mapOf(
                "contributors" to if (contributors.isNotEmpty()) { "Contributors: ${contributors.joinToString(", ")}" } else ""
            )
        }
    }

    sealed class DependencyMetadata(modData: ModData) : MetadataGenerator(modData) {
        val dependencies get() = modData.dependencies

        class FabricDependencyMetadata(modData: ModData) : DependencyMetadata(modData) {
            val depsJson get() = dependencies.explicit.entries.joinToString(",\n    ") { (name, dep) ->
                "\"$name\": \"${dep.range.toSemVer().value}\""
            }
            override val replacer: Map<String, String> = mapOf("dependencies" to depsJson)
        }

        class NeoForgeDependencyMetadata(modData: ModData) : DependencyMetadata(modData) {
            val depsToml get() = dependencies.explicit.entries.joinToString("\n\n") { (name, dep) ->
                """
                [[dependencies.${modData.id}]]
                modId = "$name"
                type = "required"
                versionRange = "${dep.range.toMaven().value}"
                ordering = "NONE"
                side = "${dep.side}"
                """.trimIndent()
            }
            override val replacer: Map<String, String> = mapOf("dependencies" to depsToml)
        }
    }

    sealed class CompositeMetadata(modData: ModData) : MetadataGenerator(modData) {
        override val replacer: Map<String, String> get() = metadata.flatMap { it.replacer.entries }.associate { it.key to it.value }
        open val metadata: List<MetadataGenerator> = listOf(CommonTopLevelMetadata(modData))

        class FabricCompositeMetadata(modData: ModData) : CompositeMetadata(modData) {
            override val metadata: List<MetadataGenerator> = super.metadata + listOf(
                TopLevelMetadata.FabricTopLevelMetadata(modData), AuthorsMetadata.FabricAuthorsMetadata(modData),
                ContributorMetadata.FabricContributorMetadata(modData), DependencyMetadata.FabricDependencyMetadata(modData)
            )
        }

        class NeoForgeCompositeMetadata(modData: ModData) : CompositeMetadata(modData) {
            override val metadata: List<MetadataGenerator> = super.metadata + listOf(
                TopLevelMetadata.NeoForgeTopLevelMetadata(modData), AuthorsMetadata.NeoForgeAuthorsMetadata(modData),
                ContributorMetadata.NeoForgeContributorMetadata(modData), DependencyMetadata.NeoForgeDependencyMetadata(modData)
            )
        }
    }
}