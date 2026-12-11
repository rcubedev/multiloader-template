plugins {
    id("mod-module")
    id("fabric-loom-compat")
    alias(ft.plugins.mixin)
}

repositories {
    exclusive("https://maven2.bai.lol", "BadAsIntended") {
        includeGroup("lol.bai")
    }
}

loom {
    splitEnvironmentSourceSets()

    decompilerOptions.named("vineflower") {
        options.put("mark-corresponding-synthetics", "1") // adds lambda names
    }

    /*interfaceInjection {
        enableDependencyInterfaceInjection = false
    }*/
}

fletchingTable {
    mixins.configure(sourceSets.main) {
        mixin("${modData.id}.mixins.json")
    }
    mixins.configure(sourceSets["client"]) {
        mixin("${modData.id}.client.mixins.json") {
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

    compileOnly("lol.bai:fabric-loader-environment:0.0.1")

    loaderLibraries("net.fabricmc:sponge-mixin:0.14.0+mixin.0.8.6")

    compileOnly("io.github.llamalad7:mixinextras-common:0.3.5")
    annotationProcessor("io.github.llamalad7:mixinextras-common:0.3.5")
}

if (!loomx.isUnobfuscated) {
    tasks.named("remapJar") {
        enabled = false
    }
}
tasks.named("jar") {
    enabled = false
}
