plugins {
    id("mod-platform")
    id("fabric-loom-compat")
    alias(ft.plugins.mixin)
    alias(ft.plugins.fabric)
}

loom {
    splitEnvironmentSourceSets()

    mods {
        register(modData.id) {
            sourceSet("main")
            sourceSet("client")
        }
    }

    decompilerOptions.named("vineflower") {
        options.put("mark-corresponding-synthetics", "1") // adds lambda names
    }

    runs {
        named("client") {
            client()
            displayName = "Fabric Client"
            runDirectory = layout.settingsDirectory.dir("run/client")
            programArguments.add("--username=Dev")
            generateRunConfig = true
        }
        named("server") {
            server()
            displayName = "Fabric Server"
            runDirectory = layout.settingsDirectory.dir("run/server")
            generateRunConfig = true
        }
    }
}

fletchingTable {
    fabric.configure(sourceSets.main) {
        sourceSet(sourceSets.client)
    }

    mixins.configure(sourceSets.main) {
        mixin("${modData.id}.mixins.json")
        mixin("${modData.id}.fabric.mixins.json", "fabric")
    }

    mixins.configure(sourceSets.client) {
        mixin("${modData.id}.client.mixins.json") {
            env("CLIENT")
        }
        mixin("${modData.id}.client.fabric.mixins.json", "fabric") {
            env("CLIENT")
        }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${modData.mc}")
    if (!project.loomx.isUnobfuscated) {
        mappings(loom.layered {
            officialMojangMappings()
            modData.versions.getOrNull("parchment")?.version?.let { parchmentVersion ->
                parchment("org.parchmentmc.data:parchment-${modData.mc}:$parchmentVersion@zip")
            }
        })
    }

    modImplementation("net.fabricmc:fabric-loader:${modData.versions["fabricloader"].version}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${modData.versions["fabric-api"].version}+${modData.mc}")
}

platform {
    dependencies {
        required(modData.versions.minecraft)
        required(modData.versions["fabricloader"])
        required(modData.versions["fabric-api"])
    }
}
