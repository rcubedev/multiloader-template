plugins {
    id("mod-platform")
    id("mod-split-sources")
    alias(libs.plugins.neoforged.modDevGradle)
    alias(ft.plugins.mixin)
}

neoForge {
    enable {
        version = modData.dependencies["neoforge"].version
    }

    parchment {
        modData.dependencies.getOrNull("parchment")?.let {
            mappingsVersion = it.version
            minecraftVersion = modData.mc
        }
    }

    runs {
        register("client") {
            client()
            gameDirectory = rootProject.layout.projectDirectory.dir("run/client")
            ideName = "NeoForge Client (${project.path})"
            programArgument("--username=Dev")
        }
        register("server") {
            server()
            gameDirectory = rootProject.layout.projectDirectory.dir("run/server")
            ideName = "NeoForge Server (${project.path})"
        }
    }
}

splitSources {
    configureClient { neoForge.addModdingDependenciesTo(it) }
}

fletchingTable {
    mixins.configure(sourceSets.main) {
        mixin("${modData.id}.neoforge.mixins.json")
    }
    mixins.configure(sourceSets.client) {
        mixin("${modData.id}.client.neoforge.mixins.json") {
            env("CLIENT")
        }
    }
}

dependencies {
}