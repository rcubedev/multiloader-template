package publish

import changelog.ChangelogPlaceholders
import changelog.ChangelogReader
import dotenv.DotEnv
import manifest.ManifestDsl
import me.modmuss50.mpp.ReleaseType
import model.ModData
import org.gradle.api.file.ProjectLayout
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.kotlin.dsl.newInstance
import javax.inject.Inject

@ManifestDsl
abstract class PublishSpec @Inject constructor(modData: ModData, env: DotEnv) {

    @get:Inject
    protected abstract val objects: ObjectFactory

    @get:Inject
    protected abstract val layout: ProjectLayout

    internal abstract val modrinthStaging: Property<Boolean> // read at config time by ModPublisher
    abstract val modrinthProjectId: Property<String>
    abstract val modrinthToken: Property<String>
    abstract val curseforgeProjectId: Property<String>
    abstract val curseforgeToken: Property<String>
    abstract val changelog: Property<String>
    abstract val changelogPlaceholders: MapProperty<String, String>
    abstract val releaseType: Property<ReleaseType>
    abstract val dryRun: Property<Boolean>

    init {
        modrinthStaging.convention(env.isTrue("PUB_MODRINTH_STAGING")).finalizeValueOnRead()
        modrinthProjectId.convention(env["PUB_MODRINTH_PROJECT_ID"]).finalizeValueOnRead()
        modrinthToken.convention(env["PUB_MODRINTH_TOKEN"]).finalizeValueOnRead()
        curseforgeProjectId.convention(env["PUB_CURSEFORGE_PROJECT_ID"]).finalizeValueOnRead()
        curseforgeToken.convention(env["PUB_CURSEFORGE_TOKEN"]).finalizeValueOnRead()
        changelogPlaceholders.convention(ChangelogPlaceholders.forMod(modData)).finalizeValueOnRead()

        val changelogText = objects.newInstance<ChangelogReader>()
            .read(layout.settingsDirectory.file("CHANGELOG.md"), changelogPlaceholders)

        changelog.convention(changelogText).finalizeValueOnRead()
        releaseType.convention(ReleaseTypes.provider(modData.version, env)).finalizeValueOnRead()
        dryRun.convention(
            env.isTrue("PUB_MODS_ENABLE").zip(env.isTrue("PUB_DRY_RUN")) { enabled, dry -> !enabled || dry }
        ).finalizeValueOnRead()
    }
}
