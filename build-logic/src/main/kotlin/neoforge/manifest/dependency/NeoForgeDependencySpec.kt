package neoforge.manifest.dependency

import manifest.dependency.DependencySpec
import model.dependency.DependencyType
import model.Side
import version.VersionRange

data class NeoForgeDependencySpec(override val id: String, override val type: DependencyType,
                                  override val range: VersionRange, override val reason: String,
                                  val side: Side) : DependencySpec
