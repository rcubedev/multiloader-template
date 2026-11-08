package neoforge.dependency

import dependency.DependencySpec
import model.dependency.DependencyType
import model.Side
import version.VersionRange

data class NeoForgeDependencySpec(override val id: String, override val type: DependencyType,
                                  override val range: VersionRange, override val reason: String,
                                  override val modrinth: String?, override val curseforge: String?, val side: Side) : DependencySpec
