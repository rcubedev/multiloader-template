plugins {
    `kotlin-dsl`
    kotlin("plugin.serialization") version embeddedKotlinVersion
}

repositories {
    mavenCentral()
    gradlePluginPortal()
    maven("https://maven.kikugie.dev/snapshots/") { name = "KikuGie Snapshots" }
    maven("https://maven.kikugie.dev/releases/") { name = "KikuGie Releases" }
}

dependencies {
    implementation(libs.kikugie.stonecutter)
    implementation(libs.modmuss50.modPublishPlugin)
    implementation(libs.serialization.json)
    implementation(libs.serialization.toml)
}

gradlePlugin {
    plugins {
        register("stonecutterSettings") {
            id = "stonecutter-settings"
            implementationClass = "plugin.StonecutterSettingsPlugin"
        }

        register("modModule") {
            id = "mod-module"
            implementationClass = "plugin.ModModulePlugin"
        }

        register("modPlatform") {
            id = "mod-platform"
            implementationClass = "platform.plugin.ModPlatformPlugin"
        }

        register("modSplitSources") {
            id = "mod-split-sources"
            implementationClass = "plugin.ModSplitSourcesPlugin"
        }

        register("loomCompat") {
            id = "fabric-loom-compat"
            implementationClass = "fabric.plugin.LoomCompatPlugin"
        }

        register("dotenv") {
            id = "dotenv"
            implementationClass = "dotenv.plugin.DotEnvPlugin"
        }
    }
}
