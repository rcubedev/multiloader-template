package manifest

import model.ModData
import org.gradle.api.file.Directory
import org.gradle.api.plugins.ExtensionContainer
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.TaskContainer
import org.gradle.api.tasks.TaskProvider

interface ManifestGenerator {
    fun register(extensions: ExtensionContainer, tasks: TaskContainer, modData: ModData, outputDir: Provider<Directory>): TaskProvider<*>
}
