package neoforge.manifest.dependency

import manifest.dependency.DependencySpec
import model.DepType
import model.Side

data class NeoForgeDependencySpec(override val id: String, override val type: DepType, override val range: String?,
                                  override val reason: String?, val side: Side) : DependencySpec
