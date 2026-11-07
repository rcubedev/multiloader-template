package manifest

import manifest.dependency.DependencyBuilder
import manifest.dependency.DependencySpec
import manifest.dependency.basic.BasicDependencySpec
import manifest.mixin.MixinBuilder
import manifest.mixin.basic.BasicMixinSpec
import manifest.mixin.MixinSpec
import model.DepType
import model.ModData
import model.Side

@ManifestDsl
abstract class ModManifestSpec(modData: ModData) {
    var id: String = modData.id
    var name: String = modData.name
    var version: String = modData.version
    var description: String = modData.description
    var license: String = modData.license
    var environment: Side = modData.environment
    var icon: String? = null

    var homepage: String? = null
    var sources: String? = modData.github
    var issues: String? = modData.issues

    var provides: List<String> = emptyList()

    internal val authors = modData.authors.toMutableList()
    internal val contributors = modData.contributors.toMutableList()
    internal val mixins = mutableListOf<MixinSpec>()
    internal val dependencies = mutableListOf<DependencySpec>()

    fun author(name: String) {
        authors += name
    }

    fun authors(vararg names: String) {
        authors.addAll(names)
    }

    fun contributor(name: String) {
        contributors += name
    }

    fun contributors(vararg names: String) {
        contributors.addAll(names)
    }

    fun dependency(id: String, type: DepType = DepType.REQUIRED, range: String? = null, reason: String? = null) {
        dependencies += BasicDependencySpec(id, type, range, reason)
    }

    fun mixin(config: String) {
        mixins += BasicMixinSpec(config)
    }

    internal fun <B : MixinBuilder<*>> addMixin(builder: B, configure: B.() -> Unit) {
        mixins += builder.apply(configure).build()
    }

    internal fun <D : DependencyBuilder<*>> addDependency(builder: D, configure: D.() -> Unit) {
        dependencies += builder.apply(configure).build()
    }
}
