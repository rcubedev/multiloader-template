package platform

import model.ModData
import org.gradle.api.Project

data class PlatformContext(
    val project: Project,
    val modData: ModData
)
