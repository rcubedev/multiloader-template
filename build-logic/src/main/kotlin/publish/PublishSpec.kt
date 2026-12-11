package publish

import dotenv.DotEnv
import manifest.ManifestDsl
import me.modmuss50.mpp.ReleaseType
import model.ModData
import org.gradle.api.provider.Property
import javax.inject.Inject

@ManifestDsl
abstract class PublishSpec @Inject constructor(modData: ModData, env: DotEnv) {

    abstract val modrinthProjectId: Property<String>
    abstract val modrinthToken: Property<String>
    abstract val curseforgeProjectId: Property<String>
    abstract val curseforgeToken: Property<String>
    abstract val changelog: Property<String>
    abstract val releaseType: Property<ReleaseType>
    abstract val dryRun: Property<Boolean>

    init {
        modrinthProjectId.convention(env["PUB_MODRINTH_PROJECT_ID"]).finalizeValueOnRead()
        modrinthToken.convention(env["PUB_MODRINTH_TOKEN"]).finalizeValueOnRead()
        curseforgeProjectId.convention(env["PUB_CURSEFORGE_PROJECT_ID"]).finalizeValueOnRead()
        curseforgeToken.convention(env["PUB_CURSEFORGE_TOKEN"]).finalizeValueOnRead()
        changelog.finalizeValueOnRead()
        releaseType.convention(releaseTypeOf(modData.version)).finalizeValueOnRead()
        dryRun.convention(
            env.isTrue("PUB_MODS_ENABLE").zip(env.isTrue("PUB_DRY_RUN")) { enabled, dry -> !enabled || dry }
        ).finalizeValueOnRead()
    }

    private fun releaseTypeOf(version: String): ReleaseType {
        val suffix = version.substringAfter('-', "").lowercase()
        return when {
            suffix.startsWith("alpha") -> ReleaseType.ALPHA
            suffix.startsWith("beta") || suffix.startsWith("rc") -> ReleaseType.BETA
            else -> ReleaseType.STABLE
        }
    }
}
