package com.spanishlearning.app.domain.validation

import com.spanishlearning.app.domain.model.Correction
import com.spanishlearning.app.domain.model.ErrorType
import com.spanishlearning.app.domain.model.QuestionType

/**
 * Resultado da verificação de estrutura gramatical de uma pergunta.
 *
 * Requisito 2.4: GrammarParser verifica estrutura gramatical da pergunta em espanhol.
 */
data class StructureCheckResult(
    val isValid: Boolean,
    val errorType: ErrorType?,
    val corrections: List<Correction>
)

/**
 * Analisa e verifica a estrutura gramatical das perguntas em espanhol formuladas pelo usuário.
 *
 * Requisitos:
 * - 1.4: Suporte a todos os 13 tipos de perguntas
 * - 2.2: Detectar o tipo gramatical da pergunta submetida
 * - 2.4: Verificar estrutura gramatical em espanhol
 */
class GrammarParser {

    /**
     * Mapeamento de palavras interrogativas em espanhol (normalizadas, sem acentos)
     * para seus QuestionTypes.
     * Ordenado por comprimento decrescente em detectQuestionType para evitar colisões.
     */
    private val whWords: Map<String, QuestionType> = mapOf(
        "por que" to QuestionType.WH_WHY,
        "porque" to QuestionType.WH_WHY,
        "que" to QuestionType.WH_WHAT,
        "donde" to QuestionType.WH_WHERE,
        "adonde" to QuestionType.WH_WHERE,
        "cuando" to QuestionType.WH_WHEN,
        "quienes" to QuestionType.WH_WHO,
        "quien" to QuestionType.WH_WHO,
        "cuantos" to QuestionType.WH_HOW_MANY,
        "cuantas" to QuestionType.WH_HOW_MANY,
        "cuanto" to QuestionType.WH_HOW_MUCH,
        "cuanta" to QuestionType.WH_HOW_MUCH,
        "como" to QuestionType.WH_HOW,
        "cuales" to QuestionType.WH_WHICH,
        "cual" to QuestionType.WH_WHICH
    )

    private val leadingPrepositions: Set<String> = setOf(
        "en", "de", "a", "con", "para", "por", "sobre", "desde", "hasta", "hacia", "entre"
    )

    /**
     * Detecta o tipo gramatical de uma pergunta normalizada em espanhol.
     *
     * A verificação segue a seguinte ordem:
     * 1. Perguntas interrogativas (Wh-words em espanhol, por comprimento decrescente)
     * 2. Perguntas com preposição inicial ("¿De dónde...?", "¿Para qué...?", "¿Con quién...?")
     * 3. Tag questions ("..., ¿verdad?", "..., ¿no?", "..., ¿cierto?")
     * 4. Indirect questions ("¿Podrías decirme...?", "¿Sabes...?")
     * 5. Fallback para YES_NO (em espanhol perguntas Sim/Não não exigem auxiliar especial)
     *
     * Precondição: normalized é string normalizada (lowercase, sem acentos, sem pontuação)
     */
    fun detectQuestionType(normalized: String): QuestionType {
        val sortedWh = whWords.entries.sortedByDescending { it.key.length }
        sortedWh.forEach { (word, type) ->
            if (normalized == word || normalized.startsWith("$word ")) return type
        }

        // Verificar perguntas com preposição inicial (ex: "De donde eres", "Para que sirve", "Con quien hablas")
        val firstWord = normalized.split(" ").firstOrNull() ?: ""
        if (firstWord in leadingPrepositions && normalized.contains(" ")) {
            val withoutPrep = normalized.substringAfter(" ")
            sortedWh.forEach { (word, type) ->
                if (withoutPrep == word || withoutPrep.startsWith("$word ")) return type
            }
        }

        // Verificar Tag questions
        if (isTagQuestion(normalized)) return QuestionType.TAG

        // Verificar Indirect questions
        if (isIndirectQuestion(normalized)) return QuestionType.INDIRECT

        return QuestionType.YES_NO
    }

    /**
     * Verifica a estrutura gramatical da pergunta com base no tipo esperado.
     *
     * Precondição: normalized é string normalizada (lowercase, sem pontuação extra)
     */
    fun checkStructure(
        normalized: String,
        expectedType: QuestionType
    ): StructureCheckResult {
        val tokens = normalized.split(" ").filter { it.isNotEmpty() }
        return when (expectedType) {
            QuestionType.YES_NO, QuestionType.CHOICE -> checkYesNoStructure(tokens)
            QuestionType.TAG -> checkTagStructure(tokens)
            QuestionType.INDIRECT -> checkIndirectStructure(tokens)
            else -> checkWhStructure(tokens, expectedType)
        }
    }

    /**
     * Em espanhol, perguntas Sim/Não não requerem verbo auxiliar como "do/does":
     * basta uma frase verbal completa com ao menos 2 tokens (ex: "¿Hablas español?", "¿Te gusta el café?").
     */
    private fun checkYesNoStructure(tokens: List<String>): StructureCheckResult {
        val isValid = tokens.size >= 2
        return StructureCheckResult(
            isValid = isValid,
            errorType = if (!isValid) ErrorType.INVERTED_WORD_ORDER else null,
            corrections = if (!isValid) listOf(
                Correction(
                    type = ErrorType.INVERTED_WORD_ORDER,
                    messageKey = "error_incomplete_question",
                    suggestion = "A pergunta está incompleta. Formule uma frase completa em espanhol."
                )
            ) else emptyList()
        )
    }

    /**
     * Verifica se a pergunta interrogativa possui estrutura suficiente em espanhol.
     * Aceita formas como "¿Qué haces?", "¿Dónde vives?", "¿Por qué llegaste tarde?",
     * "¿Cuántos libros tienes?".
     */
    private fun checkWhStructure(
        tokens: List<String>,
        type: QuestionType
    ): StructureCheckResult {
        val effectiveTokens = if (tokens.firstOrNull() in leadingPrepositions) {
            tokens.drop(1)
        } else {
            tokens
        }

        val minTokens = if (type == QuestionType.WH_WHY && effectiveTokens.take(2) == listOf("por", "que")) 3 else 2
        if (effectiveTokens.size < minTokens) {
            return StructureCheckResult(
                isValid = false,
                errorType = ErrorType.INVERTED_WORD_ORDER,
                corrections = listOf(
                    Correction(
                        type = ErrorType.INVERTED_WORD_ORDER,
                        messageKey = "error_incomplete_question",
                        suggestion = "A pergunta está incompleta."
                    )
                )
            )
        }

        return StructureCheckResult(
            isValid = true,
            errorType = null,
            corrections = emptyList()
        )
    }

    private fun checkTagStructure(tokens: List<String>): StructureCheckResult {
        val isValid = isTagQuestion(tokens.joinToString(" "))
        return StructureCheckResult(
            isValid = isValid,
            errorType = if (!isValid) ErrorType.INVERTED_WORD_ORDER else null,
            corrections = if (!isValid) listOf(
                Correction(
                    type = ErrorType.INVERTED_WORD_ORDER,
                    messageKey = "error_tag_structure",
                    suggestion = "Tag questions em espanhol terminam com confirmação: ..., ¿verdad? / ¿no? / ¿cierto?"
                )
            ) else emptyList()
        )
    }

    private fun checkIndirectStructure(tokens: List<String>): StructureCheckResult {
        val isValid = tokens.size >= 4
        return StructureCheckResult(
            isValid = isValid,
            errorType = if (!isValid) ErrorType.INVERTED_WORD_ORDER else null,
            corrections = if (!isValid) listOf(
                Correction(
                    type = ErrorType.INVERTED_WORD_ORDER,
                    messageKey = "error_indirect_incomplete",
                    suggestion = "Perguntas indiretas devem ser completas. Ex: ¿Podrías decirme dónde vive?"
                )
            ) else emptyList()
        )
    }

    /**
     * Verifica se o texto corresponde ao padrão de Tag question em espanhol.
     * Suporta texto bruto com vírgula/pontuação e texto normalizado.
     */
    fun isTagQuestion(text: String): Boolean {
        val tagWithComma = Regex(
            """.+,\s*[¿]?\s*(verdad|cierto|no es verdad|no es cierto|no es asi|no es así|o no|no|si|sí)[?]?\s*$""",
            RegexOption.IGNORE_CASE
        )
        if (tagWithComma.containsMatchIn(text)) return true

        val tagNormalized = Regex(
            """.+\s+(verdad|cierto|no es verdad|no es cierto|no es asi|o no|no)\s*$""",
            RegexOption.IGNORE_CASE
        )
        return tagNormalized.containsMatchIn(text)
    }

    /**
     * Verifica se o texto corresponde ao padrão de pergunta indireta em espanhol.
     */
    fun isIndirectQuestion(text: String): Boolean {
        val indirectStarters = listOf(
            "podrias decirme",
            "podria decirme",
            "podrias confirmarme",
            "podria confirmarme",
            "podrias explicarme",
            "podrias indicarme",
            "puedes decirme",
            "me puedes decir",
            "me podrias decir",
            "me podria decir",
            "sabes",
            "sabria decirme",
            "disculpa sabes",
            "disculpe sabe",
            "me pregunto",
            "quisiera saber",
            "me gustaria saber"
        )
        return indirectStarters.any { text.startsWith(it) }
    }

    /**
     * Gera sugestões de correção para o tipo de pergunta incorreto.
     */
    fun suggestTypeCorrection(
        normalized: String,
        expectedType: QuestionType
    ): List<Correction> = listOf(
        Correction(
            type = ErrorType.WRONG_QUESTION_TYPE,
            messageKey = "error_wrong_type",
            suggestion = "Este exercício espera uma ${expectedType.displayName()}."
        )
    )
}
