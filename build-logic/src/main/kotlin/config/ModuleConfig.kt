package config

import dev.kikugie.stonecutter.build.StonecutterBuildExtension
import dev.kikugie.stonecutter.data.deserialization.SCElement
import dev.kikugie.stonecutter.data.deserialization.SCNull
import dev.kikugie.stonecutter.data.deserialization.SCPrimitive
import org.gradle.api.Project
import org.gradle.kotlin.dsl.getByType
import java.util.SequencedSet

class ModuleConfig(val project: Project) {
    private val stonecutter = project.extensions.getByType<StonecutterBuildExtension>()
    private val properties = stonecutter.properties

    val version: String get() = stonecutter.current.version
    val module: String get() = stonecutter.branch.id

    // only works for SCNull/SCPrimitive; other types should be obtained via #getList or #raw
    fun getOrNull(key: String): String? = properties.getOrNull(key)

    operator fun get(key: String): String = properties[key]

    fun getListOrNull(key: String): List<String>? = rawOrNull(key)?.asList()?.map { it.toString() }

    fun getList(key: String): List<String> = requireNotNull(getListOrNull(key)) {
        "No such list property '$key'"
    }

    fun rawOrNull(key: String): SCElement? = properties.rawOrNull(key)

    fun raw(key: String): SCElement = properties.raw(key)

    private data class TraversalFrame(val node: String, val ancestors: Set<String>)

    // includes target module too
    fun getInheritChain(targetModule: String = module): SequencedSet<String> {
        val chain = linkedSetOf<String>()
        val visited = mutableSetOf<String>()
        val stack = ArrayDeque<TraversalFrame>()

        stack.addLast(TraversalFrame(targetModule, emptySet()))

        while (stack.isNotEmpty()) {
            val frame = stack.removeLast()
            val current = frame.node

            if (current in frame.ancestors) throw IllegalArgumentException("Circular inheritance: chain includes a loop back to '$current'")
            if (!visited.add(current)) continue
            chain.add(current)

            val parents: List<String> = when (val rawElement = properties.rawOrNull(current, "inherit")) {
                null -> emptyList()
                is SCNull -> throw IllegalArgumentException("Property '$current.inherit' must be a list, but found null")
                is SCPrimitive -> throw IllegalArgumentException("Property '$current.inherit' must be a list, but found a primitive: $rawElement")
                else -> rawElement.asListOrNull()?.map { it.toString() } ?: throw IllegalArgumentException("Property '$current.inherit' must be a list, found ${rawElement::class.simpleName}: $rawElement")
            }

            val nextAncestors = frame.ancestors + current
            for (i in parents.indices.reversed()) {
                stack.addLast(TraversalFrame(parents[i], nextAncestors))
            }
        }
        return chain
    }

    fun getParents(targetModule: String = module): SequencedSet<String> = getInheritChain(targetModule).apply { removeFirst() }

    val parents: SequencedSet<String> get() = getParents()
}