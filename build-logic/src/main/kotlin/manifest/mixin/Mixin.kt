package manifest.mixin

import manifest.ManifestDsl
import org.gradle.api.Named
import javax.inject.Inject

@ManifestDsl
abstract class Mixin @Inject constructor() : Named
