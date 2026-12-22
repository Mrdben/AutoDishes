package com.mrdben.autodishes.familygraphs.data

private val nicknameTitles = listOf(
    "爷爷" to "爷", "奶奶" to "奶", "姥爷" to "爷", "姥姥" to "姥",
    "外公" to "公", "外婆" to "婆", "叔叔" to "叔", "阿姨" to "姨",
    "伯伯" to "伯", "舅舅" to "舅", "老师" to "师", "姑姑" to "姑",
    "老板" to "老",
)

private fun nicknameCandidates(name: String): List<String> {
    val cleanName = name.trim()
        .replace(Regex("[（(][^（）()]*[）)]$"), "")
        .replace(Regex("[\\s\\u3000]+"), "")
    if (cleanName.isEmpty()) return listOf("家")

    val title = nicknameTitles.firstOrNull { cleanName.endsWith(it.first) }
    val candidates = if (title != null) {
        val stem = cleanName.removeSuffix(title.first)
        if (stem.isEmpty()) listOf(title.second)
        else listOf(
            "${stem.last()}${title.second}",
            "${stem.first()}${title.second}",
            stem.takeLast(2),
            "${stem.first()}${stem.last()}"
        )
    } else {
        when (cleanName.length) {
            1 -> listOf(cleanName)
            2 -> if (cleanName.first() in "老小大") listOf(cleanName)
                 else listOf(cleanName.last().toString(), cleanName)
            else -> listOf(
                cleanName.takeLast(2),
                "${cleanName.first()}${cleanName.last()}",
                cleanName.take(2),
                "${cleanName[1]}${cleanName.last()}"
            )
        }
    }
    return candidates.filter { it.isNotEmpty() }.distinct()
}

/**
 * Generates a default nickname once when an elder is written to the local database.
 * Pass nicknames already stored for the same user, excluding the elder being edited.
 * If every short candidate is taken, the first candidate is returned; the user can edit it.
 */
fun elderAvatarLabel(name: String, existingNicknames: Collection<String>): String {
    val used = existingNicknames.map { it.trim() }.toSet()
    val candidates = nicknameCandidates(name)
    return candidates.firstOrNull { it !in used } ?: candidates.first()
}
