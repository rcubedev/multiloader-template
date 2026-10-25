package version.ext

import dev.kikugie.semver.data.SemanticVersion

// this sets major to specified value, resets minor, patch and metadata
fun SemanticVersion.setMajor(block: (Int) -> Int): SemanticVersion {
    val currentMajor = componentAt(0)
    return SemanticVersion(listOf(block(currentMajor)))
}

// this sets minor to specified value, keeps major the same, resets patch and metadata
fun SemanticVersion.setMinor(block: (Int) -> Int): SemanticVersion {
    val currentMinor = componentAt(1)
    return SemanticVersion(listOf(componentAt(0), block(currentMinor)))
}

// this sets patch to specified value, keeps major and minor the same, resets metadata
fun SemanticVersion.setPatch(block: (Int) -> Int): SemanticVersion {
    val currentPatch = componentAt(2)
    return SemanticVersion(listOf(componentAt(0), componentAt(1), block(currentPatch)))
}

// this sets (n-1)th comp to specified value, keeps prior components the same, resets metadata
fun SemanticVersion.setComponent(component: Int, block: (Int) -> Int): SemanticVersion {
    val currentComponent = componentAt(component)
    val newComponents = mutableListOf<Int>()

    for (i in 0 until component) {
        newComponents += componentAt(i)
    }
    newComponents += block(currentComponent)

    return SemanticVersion(newComponents)
}