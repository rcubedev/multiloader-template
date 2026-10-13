plugins {
    `kotlin-dsl`
}

repositories {
    mavenCentral()
    gradlePluginPortal()
    maven("https://maven.kikugie.dev/snapshots/") { name = "KikuGie Snapshots" }
    maven("https://maven.kikugie.dev/releases/") { name = "KikuGie Releases" }
}

dependencies {
    implementation(libs.kikugie.stonecutter)
}

gradlePlugin {
    plugins {
        register("stonecutterSettings") {
            id = "stonecutter-settings"
            implementationClass = "StonecutterSettingsPlugin"
        }

        register("modModule") {
            id = "mod-module"
            implementationClass = "ModModulePlugin"
        }

        register("modPlatform") {
            id = "mod-platform"
            implementationClass = "ModPlatformPlugin"
        }

        register("loomCompat") {
            id = "fabric-loom-compat"
            implementationClass = "LoomCompatPlugin"
        }
    }
}