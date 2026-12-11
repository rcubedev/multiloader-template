package platform.model

import config.ModuleConfig

enum class PlatformType(val module: String, val friendlyName: String) {
    FABRIC("fabric", "Fabric"),
    NEOFORGE("neoforge", "NeoForge");

    companion object {
        private val byId = entries.associateBy { it.module }

        fun resolve(config: ModuleConfig): PlatformType {
            val platform = config.module
            return byId[config.module] ?: error("Unknown platform '${config.module}'. Known platforms: ${byId.keys}")
        }
    }
}
