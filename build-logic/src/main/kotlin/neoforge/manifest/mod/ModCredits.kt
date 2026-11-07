package neoforge.manifest.mod

// todo check if neoforge formats newline well
//  else do [CREDITS] (Contributors: [CONTRIBUTORS])
//  or [CREDITS]. Contributors: [CONTRIBUTORS]
internal fun creditsOf(credits: String?, contributors: List<String>): String = listOfNotNull(
    credits,
    contributors.takeIf { it.isNotEmpty() }?.let { "Contributors: ${it.joinToString(", ")}" },
).joinToString("\n")
