package platform

import config.ModuleConfig
import fabric.manifest.FabricManifestGenerator
import manifest.ManifestGenerator
import neoforge.manifest.NeoForgeManifestGenerator
import platform.model.PlatformType

sealed class Platform(val type: PlatformType) {

    abstract val manifestGenerator: ManifestGenerator

    object Fabric : Platform(PlatformType.FABRIC) {
        override val manifestGenerator: ManifestGenerator get() = FabricManifestGenerator
    }

    object NeoForge : Platform(PlatformType.NEOFORGE) {
        override val manifestGenerator: ManifestGenerator get() = NeoForgeManifestGenerator
    }

    companion object {
        private val all by lazy { listOf(Fabric, NeoForge).associateBy { it.type } }

        operator fun get(platformType: PlatformType): Platform = all[platformType] ?: error("Platform '$platformType' is not implemented yet")

        fun resolve(config: ModuleConfig): Platform = get(PlatformType.resolve(config))
    }
}
