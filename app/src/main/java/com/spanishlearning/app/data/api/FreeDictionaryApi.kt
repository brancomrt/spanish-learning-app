package com.spanishlearning.app.data.api

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Cliente para a Free Dictionary API.
 * https://dictionaryapi.dev/
 *
 * API 100% gratuita, sem necessidade de chave.
 * Retorna definições, fonética e URLs de áudio para palavras.
 */
@Singleton
class FreeDictionaryApi internal constructor(
    private val baseUrl: String = BASE_URL,
    private val httpGet: (String) -> Pair<Int, String>? = ::defaultHttpGet
) {

    @Inject
    constructor() : this(BASE_URL, ::defaultHttpGet)

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    /**
     * Busca informações de uma palavra, incluindo URL de áudio.
     *
     * @param word Palavra em espanhol
     * @return WordInfo com dados da palavra ou null se não encontrada
     */
    suspend fun getWordInfo(word: String): WordInfo? = withContext(Dispatchers.IO) {
        try {
            val cleanWord = word.lowercase().trim().replace(Regex("[^\\p{L}]"), "")
            if (cleanWord.isBlank()) return@withContext null

            val encodedWord = java.net.URLEncoder.encode(cleanWord, "UTF-8")
            val response = httpGet("$baseUrl/$encodedWord") ?: return@withContext null
            val (statusCode, body) = response

            if (statusCode == HttpURLConnection.HTTP_OK) {
                parseResponse(body)
            } else {
                Log.w(TAG, "Word not found: $word (HTTP $statusCode)")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching word info for '$word': ${e.message}")
            null
        }
    }

    internal fun parseResponse(response: String): WordInfo? {
        val entries = json.decodeFromString<List<DictionaryEntry>>(response)
        val entry = entries.firstOrNull() ?: return null

        val audioUrl = entry.phonetics
            .mapNotNull { it.audio }
            .filter { it.isNotBlank() }
            .firstOrNull { it.contains("es") }
            ?: entry.phonetics.mapNotNull { it.audio }.filter { it.isNotBlank() }.firstOrNull()

        val phonetic = entry.phonetic
            ?: entry.phonetics.mapNotNull { it.text }.firstOrNull()

        val definition = entry.meanings.firstOrNull()?.definitions?.firstOrNull()?.definition
        val partOfSpeech = entry.meanings.firstOrNull()?.partOfSpeech

        return WordInfo(
            word = entry.word,
            phonetic = phonetic,
            audioUrl = audioUrl?.let { normalizeUrl(it) },
            definition = definition,
            partOfSpeech = partOfSpeech
        )
    }

    /**
     * Normaliza URL de áudio (adiciona https: se necessário).
     */
    private fun normalizeUrl(url: String): String {
        return when {
            url.startsWith("//") -> "https:$url"
            url.startsWith("http") -> url
            else -> "https://$url"
        }
    }

    companion object {
        private const val TAG = "FreeDictionaryApi"
        private const val BASE_URL = "https://api.dictionaryapi.dev/api/v2/entries/es"

        private fun defaultHttpGet(requestUrl: String): Pair<Int, String>? {
            val url = URL(requestUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            val code = connection.responseCode
            val body = if (code == HttpURLConnection.HTTP_OK) {
                connection.inputStream.bufferedReader().readText()
            } else {
                ""
            }
            return code to body
        }
    }
}

/**
 * Informações simplificadas de uma palavra.
 */
data class WordInfo(
    val word: String,
    val phonetic: String?,
    val audioUrl: String?,
    val definition: String?,
    val partOfSpeech: String?
)

// ═══════════════════════════════════════════════════════════════════════════
// Modelos de resposta da API
// ═══════════════════════════════════════════════════════════════════════════

@Serializable
data class DictionaryEntry(
    val word: String,
    val phonetic: String? = null,
    val phonetics: List<Phonetic> = emptyList(),
    val meanings: List<Meaning> = emptyList()
)

@Serializable
data class Phonetic(
    val text: String? = null,
    val audio: String? = null
)

@Serializable
data class Meaning(
    val partOfSpeech: String? = null,
    val definitions: List<Definition> = emptyList()
)

@Serializable
data class Definition(
    val definition: String? = null,
    val example: String? = null
)
