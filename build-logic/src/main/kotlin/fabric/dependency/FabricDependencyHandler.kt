package fabric.dependency

import dependency.Dependency
import dependency.DependencyHandler
import javax.inject.Inject

abstract class FabricDependencyHandler @Inject constructor() : DependencyHandler<Dependency>(Dependency::class.java)
