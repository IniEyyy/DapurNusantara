package com.dapurnusantara.data.remote

data class ParsedIngredient(
    val nama: String,
    val measure: String?
)

object IngredientParser {

    fun parse(lines: List<String>): List<ParsedIngredient> = lines.mapNotNull { raw ->
        val line = raw.trim()
        if (line.isBlank()) return@mapNotNull null

        val comma = line.indexOf(',')
        val nama = (if (comma > 0) line.substring(0, comma) else line).trim().lowercase()
        if (nama.isBlank()) return@mapNotNull null

        val measure = if (comma > 0) {
            line.substring(comma + 1).trim().takeIf { it.isNotBlank() }
        } else {
            null
        }
        ParsedIngredient(nama = nama, measure = measure)
    }.distinctBy { it.nama }

    fun toSearchText(ingredients: List<ParsedIngredient>): String =
        ingredients.joinToString(" ") { ingredient ->
            val padanan = translationsFor(ingredient.nama)
            if (padanan.isEmpty()) ingredient.nama else "${ingredient.nama} ${padanan.joinToString(" ")}"
        }.lowercase()

    private fun translationsFor(name: String): List<String> {
        val values = IngredientTranslations.EN_TO_ID.entries
            .filter { (key, _) ->
                Regex("\\b${Regex.escape(key)}(?:s|es)?\\b").containsMatchIn(name)
            }
            .sortedByDescending { it.key.length }
            .map { it.value }
            .distinct()

        val accepted = mutableListOf<String>()
        values.forEach { value ->
            if (accepted.none { it.contains(value) }) accepted.add(value)
        }
        return accepted
    }
}
