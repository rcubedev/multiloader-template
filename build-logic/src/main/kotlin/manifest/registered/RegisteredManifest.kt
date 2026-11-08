package manifest.registered

import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.TaskProvider

class RegisteredManifest internal constructor(val task: TaskProvider<*>, val outputDir: DirectoryProperty)
