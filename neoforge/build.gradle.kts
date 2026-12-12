plugins {
    id("mod-platform")
    id("mod-split-sources")
    alias(libs.plugins.neoforged.modDevGradle)
    alias(ft.plugins.mixin)
}

neoForge {
    enable {
        version = modData.versions["neoforge"].version
    }

    parchment {
        modData.versions.getOrNull("parchment")?.let {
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
        mixin("${modData.id}.mixins.json")
        mixin("${modData.id}.neoforge.mixins.json", "neoforge")
    }
    mixins.configure(sourceSets.client) {
        mixin("${modData.id}.client.mixins.json") {
            env("CLIENT")
        }
        mixin("${modData.id}.client.neoforge.mixins.json", "neoforge") {
            env("CLIENT")
        }
    }
}

dependencies {
}

platform {
    dependencies {
        required(modData.versions.minecraft)
        required(modData.versions["neoforge"])
    }
}
