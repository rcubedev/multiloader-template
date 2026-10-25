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
            runDirectory = rootProject.layout.projectDirectory.dir("run/client")
            programArguments.add("--username=Dev")
            generateRunConfig = true
        }
        named("server") {
            server()
            displayName = "Fabric Server"
            runDirectory = rootProject.layout.projectDirectory.dir("run/server")
            generateRunConfig = true
        }
    }
}
val SourceSetContainer.client: NamedDomainObjectProvider<SourceSet> get() = this.named("client")

fletchingTable {
    fabric.configure(sourceSets.main) {
        sourceSet(sourceSets.client)
    }

    mixins.configure(sourceSets.main) {
        mixin("${modData.id}.fabric.mixins.json")
    }

    mixins.configure(sourceSets.client) {
        mixin("${modData.id}.client.fabric.mixins.json") {
            env("CLIENT")
        }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${modData.mc}")
    if (!project.loomx.isUnobfuscated) {
        mappings(loom.layered {
            officialMojangMappings()
            modData.dependencies.getOrNull("parchment")?.version?.let { parchmentVersion ->
                parchment("org.parchmentmc.data:parchment-${modData.mc}:$parchmentVersion@zip")
            }
        })
    }

    modImplementation("net.fabricmc:fabric-loader:${modData.dependencies["fabricloader"].version}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${modData.dependencies["fabric-api"].version}+${modData.mc}")
}