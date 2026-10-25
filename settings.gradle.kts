pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/") { name = "Fabric" }
        maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
        maven("https://maven.kikugie.dev/snapshots/") { name = "KikuGie Snapshots" }
        maven("https://maven.kikugie.dev/releases/") { name = "KikuGie Releases" }
    }
    includeBuild("build-logic")
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
    id("dev.kikugie.stonecutter") version "0.10-alpha.12"
    id("stonecutter-settings")
}

dependencyResolutionManagement {
    repositories {
        maven("https://maven.kikugie.dev/snapshots/") { name = "KikuGie Snapshots" }
    }
    versionCatalogs {
        create("ft") { from("dev.kikugie.fletching-table:fletching-table.catalog:0.2-SNAPSHOT") }
    }
}

rootProject.name = "multiloader-template"