import dev.kikugie.stonecutter.build.StonecutterBuildExtension
import dev.kikugie.stonecutter.data.deserialization.SCElement
import dev.kikugie.stonecutter.data.deserialization.SCNull
import dev.kikugie.stonecutter.data.deserialization.SCPrimitive
import org.gradle.api.Project
import org.gradle.kotlin.dsl.getByType
import java.util.SequencedSet

/* fabric extends [common_top, other_common]
   common_top extends [common_bottom]

   check ordered:
   - fabric.version.key
   - common_top.version.key
   - common_bottom.version.key
   - other_common.version.key
   - version.key
   - fabric.key
   - common_top.version.key
   - common_bottom.version.key
   - other_common.key
   - key
 */
class ProjectConfig(private val project: Project) {
    private val stonecutter = project.extensions.getByType<StonecutterBuildExtension>()

    val version: String get() = stonecutter.current.version
    val module: String get() = stonecutter.branch.id

    // only works for SCNull/SCPrimitive; other types should be obtained via #getList or #raw
    fun getOrNull(key: String, targetModule: String = module): String? = when (val it = rawOrNull(key, targetModule)) {
        is SCNull -> null
        is SCPrimitive -> it.toString()
        else -> null
    }

    operator fun get(key: String, targetModule: String = module): String = requireNotNull(getOrNull(key, targetModule)) {
        "No such property '$key' for '$targetModule'"
    }


    fun getListOrNull(key: String, targetModule: String = module): List<String>? {
        return rawOrNull(key, targetModule)?.asList()?.map { it.toString() }
    }

    fun getList(key: String, targetModule: String = module): List<String> = requireNotNull(getListOrNull(key, targetModule)) {
        "No such list property '$key' for '$targetModule'"
    }


    fun rawOrNull(key: String, targetModule: String = module): SCElement? {
        val container = stonecutter.properties
        val moduleChain = getInheritChain(targetModule)

        for (module in moduleChain) {
            container.rawOrNull(module, version, key)?.let { return it }
        }

        container.rawOrNull(version, key)?.let { return it }

        for (module in moduleChain) {
            container.rawOrNull(module, key)?.let { return it }
        }

        return container.rawOrNull(key)
    }

    fun raw(key: String, targetModule: String = module): SCElement = requireNotNull(rawOrNull(key, targetModule)) {
        "No such property '$key' for '$targetModule'"
    }


    private data class TraversalFrame(val node: String, val ancestors: Set<String>)

    // includes target module too
    fun getInheritChain(targetModule: String = module): SequencedSet<String> {
        val container = stonecutter.properties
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

            val parents: List<String> = when (val rawElement = container.rawOrNull(current, "inherit")) {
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
}