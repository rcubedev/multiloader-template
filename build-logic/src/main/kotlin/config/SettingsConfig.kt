package config

import dev.kikugie.stonecutter.data.deserialization.SCElement
import dev.kikugie.stonecutter.data.deserialization.SCNull
import dev.kikugie.stonecutter.data.deserialization.SCPrimitive
import dev.kikugie.stonecutter.settings.StonecutterSettingsExtension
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
class SettingsConfig(private val stonecutter: StonecutterSettingsExtension) {

    // only works for SCNull/SCPrimitive; other types should be obtained via #getList or #raw
    fun getOrNull(key: String, targetModule: String = "", version: String = ""): String? = when (val it = rawOrNull(key, targetModule, version)) {
        is SCNull -> null
        is SCPrimitive -> it.toString()
        else -> null
    }

    operator fun get(key: String, targetModule: String = "", version: String = ""): String = requireNotNull(getOrNull(key, targetModule, version)) {
        "No such property '$key' for '$targetModule' and version '$version'"
    }


    fun getListOrNull(key: String, targetModule: String = "", version: String = ""): List<String>? {
        return rawOrNull(key, targetModule, version)?.asList()?.map { it.toString() }
    }

    fun getList(key: String, targetModule: String = "", version: String = ""): List<String> = requireNotNull(getListOrNull(key, targetModule, version)) {
        "No such list property '$key' for '$targetModule' and version '$version'"
    }


    fun rawOrNull(key: String, targetModule: String = "", version: String = ""): SCElement? {
        val container = stonecutter.properties

        if (targetModule.isNotEmpty() && version.isNotEmpty()) {
            val moduleChain = getInheritChain(targetModule)
            for (module in moduleChain) {
                container.rawOrNull("$module.$version.$key")?.let { return it }
            }
        }

        if (version.isNotEmpty()) {
            container.rawOrNull("$version.$key")?.let { return it }
        }

        if (targetModule.isNotEmpty()) {
            val moduleChain = getInheritChain(targetModule)
            for (module in moduleChain) {
                container.rawOrNull("$module.$key")?.let { return it }
            }
        }

        return container.rawOrNull(key)
    }

    fun raw(key: String, targetModule: String = "", version: String = ""): SCElement = requireNotNull(rawOrNull(key, targetModule, version)) {
        "No such property '$key' for '$targetModule' and version '$version'"
    }


    private data class TraversalFrame(val node: String, val ancestors: Set<String>)

    // includes target module too
    fun getInheritChain(targetModule: String): SequencedSet<String> {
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