package fabric.plugin.project

import org.gradle.api.provider.Property

abstract class LoomCompatRootInfo {
    abstract val buildFile: Property<String>
}
