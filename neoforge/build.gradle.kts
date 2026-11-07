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
            gameDirectory = layout.settingsDirectory.dir("run/client")
            ideName = "NeoForge Client (${path})"
            sourceSet = sourceSets.client
            programArgument("--username=Dev")
        }
        register("server") {
            server()
            gameDirectory = layout.settingsDirectory.dir("run/server")
            ideName = "NeoForge Server (${path})"
        }
    }

    mods {
        register(modData.id) {
            sourceSet(sourceSets.main.get())
            sourceSet(sourceSets.client.get())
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
