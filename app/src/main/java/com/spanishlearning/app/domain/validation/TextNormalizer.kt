package com.spanishlearning.app.domain.validation

import java.text.Normalizer

/**
 * Normaliza texto em espanhol para comparação na validação de perguntas/respostas.
 *
 * Remove acentos/diacríticos (ex: "cómo" -> "como", "español" -> "espanol"),
 * expande contrações do espanhol ("al" -> "a el", "del" -> "de el"),
 * remove pontuação (incluindo "¿" e "¡") e compacta espaços.
 *
 * Requisitos: 10.1–10.4
 */
class TextNormalizer {

    private val contractions: Map<String, String> = mapOf(
        "al" to "a el",
        "del" to "de el"
    )

    /**
     * Normaliza o texto: converte para minúsculas, remove diacríticos,
     * expande contrações do espanhol, remove pontuação e compacta espaços.
     */
    fun normalize(text: String): String {
        return text
            .trim()
            .lowercase()
            .stripDiacritics()
            .expandContractions()
            .replace(Regex("[^a-z0-9\\s]"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun String.stripDiacritics(): String {
        val decomposed = Normalizer.normalize(this, Normalizer.Form.NFD)
        return decomposed.replace(DIACRITICS_REGEX, "")
    }

    private fun String.expandContractions(): String {
        var result = this
        contractions.entries
            .sortedByDescending { it.key.length }
            .forEach { (contraction, expansion) ->
                result = result.replace(
                    Regex("\\b${Regex.escape(contraction)}\\b"),
                    expansion
                )
            }
        return result
    }

    /**
     * Extrai palavras-chave do texto, removendo stop words em espanhol e palavras curtas.
     */
    fun extractKeywords(text: String): Set<String> {
        val stopWords = setOf(
            "el", "la", "los", "las", "un", "una", "unos", "unas",
            "es", "son", "esta", "estan", "de", "en", "a", "y", "o"
        )
        return normalize(text)
            .split(" ")
            .filter { it.length > 2 && it !in stopWords }
            .toSet()
    }

    companion object {
        private val DIACRITICS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")
    }
}
