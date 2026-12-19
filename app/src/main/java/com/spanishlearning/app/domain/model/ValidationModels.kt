package com.spanishlearning.app.domain.model

/**
 * Status resultante da validação de uma pergunta do usuário.
 * Requisito 2.9: ValidationEngine retorna score em [0, 100] para qualquer entrada.
 */
enum class ValidationStatus {
    CORRECT,    // Totalmente correta
    PARTIAL,    // Parcialmente correta (aceita com penalidade)
    INCORRECT,  // Incorreta
    TOO_CLOSE   // Quase certa (threshold especial para dicas)
}

/**
 * Tipo de erro gramatical ou semântico detectado na pergunta do usuário.
 * Cada tipo de erro inclui informações para feedback educativo.
 */
enum class ErrorType {
    WRONG_QUESTION_TYPE,
    MISSING_AUX_VERB,
    WRONG_AUX_VERB,
    WRONG_WH_WORD,
    INVERTED_WORD_ORDER,
    MISSING_QUESTION_MARK,
    SEMANTIC_MISMATCH,
    EXTRA_WORDS,
    TENSE_MISMATCH;

    /**
     * Nome legível do tipo de erro em português brasileiro.
     */
    fun displayName(): String = when (this) {
        WRONG_QUESTION_TYPE  -> "Tipo de pergunta incorreto"
        MISSING_AUX_VERB     -> "Verbo auxiliar ausente"
        WRONG_AUX_VERB       -> "Verbo auxiliar incorreto"
        WRONG_WH_WORD        -> "Palavra interrogativa incorreta"
        INVERTED_WORD_ORDER  -> "Ordem das palavras invertida"
        MISSING_QUESTION_MARK -> "Ponto de interrogação ausente"
        SEMANTIC_MISMATCH    -> "Sentido diferente do esperado"
        EXTRA_WORDS          -> "Palavras extras desnecessárias"
        TENSE_MISMATCH       -> "Tempo verbal incorreto"
    }

    /**
     * Explicação detalhada do erro com dicas para correção.
     * Usado para feedback educativo mais rico.
     */
    fun detailedExplanation(): String = when (this) {
        WRONG_QUESTION_TYPE -> """
            |Você usou um tipo de pergunta diferente do esperado.
            |
            |📚 Tipos de perguntas em espanhol:
            |• Perguntas Sim/Não: começam diretamente com o verbo ou sujeito (¿Hablas español?, ¿Te gusta el café?)
            |• Perguntas interrogativas: começam com Qué, Dónde, Cuándo, Por qué, Quién, Cómo, etc.
            |
            |💡 Dica: Verifique se a resposta pede "sim/não" ou uma informação específica.
        """.trimMargin()

        MISSING_AUX_VERB -> """
            |Verifique a estrutura verbal da sua pergunta.
            |
            |📚 Regra: Em espanhol, não é necessário verbo auxiliar como no inglês, mas o verbo principal deve estar corretamente conjugado.
            |
            |💡 Dica: Observe se o verbo concorda com o sujeito e o tempo verbal da resposta.
        """.trimMargin()

        WRONG_AUX_VERB -> """
            |O verbo ou concordância não combina com o tempo verbal ou sujeito.
            |
            |📚 Dica: Verifique se o verbo concorda com o sujeito (yo, tú, él/ella, nosotros, ustedes) e o tempo verbal da resposta.
        """.trimMargin()

        WRONG_WH_WORD -> """
            |A palavra interrogativa não corresponde à informação pedida.
            |
            |📚 Uso correto em espanhol:
            |• Qué → coisas, definições, ações ("O quê")
            |• Cuál / Cuáles → seleção ou nome ("Qual / Quais")
            |• Dónde / Adónde → lugar ("Onde / Para onde")
            |• Cuándo → tempo ("Quando")
            |• Por qué → razão ("Por quê")
            |• Quién / Quiénes → pessoa ("Quem")
            |• Cómo → modo, maneira ("Como")
            |• Cuánto / Cuántos → quantidade ("Quanto / Quantos")
            |
            |💡 Dica: Identifique que tipo de informação está sendo pedida na resposta.
        """.trimMargin()

        INVERTED_WORD_ORDER -> """
            |A estrutura ou ordem das palavras na sua pergunta precisa de ajuste.
            |
            |📚 Ordem comum em perguntas em espanhol:
            |• Sim/Não: ¿Verbo + (sujeito) + complemento?
            |• Interrogativa: ¿Palavra interrogativa + verbo + (sujeito) + complemento?
            |
            |Exemplos:
            |• ✅ "¿Te gusta el café?"
            |• ✅ "¿Dónde vive ella?"
            |
            |💡 Dica: Em espanhol, o sujeito frequentemente é omitido ou vem após o verbo em perguntas.
        """.trimMargin()

        MISSING_QUESTION_MARK -> """
            |Sua pergunta está sem os pontos de interrogação.
            |
            |📚 Regra: Em espanhol, perguntas usam "¿" no início e "?" no final.
            |
            |💡 Dica: Não esqueça de usar "¿...?" nas suas perguntas!
        """.trimMargin()

        SEMANTIC_MISMATCH -> """
            |O sentido da sua pergunta não corresponde à resposta esperada.
            |
            |📚 Dica: Releia a resposta fornecida e pense:
            |• Que informação essa resposta está dando?
            |• Qual pergunta levaria naturalmente a essa resposta?
            |
            |Exemplo:
            |• Resposta: "Tengo 25 años."
            |• Pergunta esperada: "¿Cuántos años tienes?"
            |
            |💡 Dica: A pergunta deve fazer sentido como algo que alguém realmente perguntaria.
        """.trimMargin()

        EXTRA_WORDS -> """
            |Sua pergunta contém palavras desnecessárias ou redundantes.
            |
            |📚 Em espanhol, perguntas devem ser diretas e naturais:
            |• ✅ "¿Cómo te llamas?"
            |• ❌ "¿Cómo es que tu nombre se llama?"
            |
            |💡 Dica: Revise se todas as palavras são realmente necessárias.
        """.trimMargin()

        TENSE_MISMATCH -> """
            |O tempo verbal da sua pergunta não corresponde ao da resposta.
            |
            |📚 O tempo verbal da pergunta deve coincidir com a resposta:
            |
            |• Resposta no presente → pergunta no presente
            |  "Trabajo aquí." → "¿Dónde trabajas?"
            |
            |• Resposta no passado → pergunta no passado
            |  "Trabajé allí." → "¿Dónde trabajaste?"
            |
            |• Resposta no futuro → pergunta no futuro
            |  "Iré mañana." → "¿Cuándo irás?"
            |
            |💡 Dica: Identifique o tempo verbal na resposta e use o mesmo na pergunta.
        """.trimMargin()
    }

    /**
     * Exemplo prático do erro com correção.
     */
    fun exampleWithCorrection(): Pair<String, String> = when (this) {
        WRONG_QUESTION_TYPE -> Pair(
            "¿Qué vives en Brasil?",
            "¿Vives en Brasil?"
        )
        MISSING_AUX_VERB -> Pair(
            "¿Dónde tú?",
            "¿Dónde vives?"
        )
        WRONG_AUX_VERB -> Pair(
            "¿Ella gustan el café?",
            "¿A ella le gusta el café?"
        )
        WRONG_WH_WORD -> Pair(
            "¿Cuándo te llamas?",
            "¿Cómo te llamas?"
        )
        INVERTED_WORD_ORDER -> Pair(
            "¿Dónde trabaja qué?",
            "¿Dónde trabaja ella?"
        )
        MISSING_QUESTION_MARK -> Pair(
            "Como te llamas",
            "¿Cómo te llamas?"
        )
        SEMANTIC_MISMATCH -> Pair(
            "¿Cómo es tu nombre?",
            "¿Cuál es tu nombre?"
        )
        EXTRA_WORDS -> Pair(
            "¿Qué es lo que es tu nombre?",
            "¿Cuál es tu nombre?"
        )
        TENSE_MISMATCH -> Pair(
            "¿Dónde trabajas? (para resposta no passado)",
            "¿Dónde trabajaste?"
        )
    }
}

/**
 * Sugestão de correção para um erro detectado na pergunta do usuário.
 */
data class Correction(
    val type: ErrorType,
    val messageKey: String,
    val suggestion: String
)

/**
 * Dica progressiva para auxiliar o usuário a formular a pergunta correta.
 * Requisito 3.2: dicas reveladas progressivamente por hintOrder.
 */
data class Hint(
    val id: Long = 0,
    val exerciseId: Long,
    val hintOrder: Int,       // 1 = mais suave, N = mais revelador
    val hintText: String,
    val hintType: HintType
)

/**
 * Categoria de dica conforme sua revelação.
 */
enum class HintType {
    STRUCTURAL,  // Dica sobre a estrutura gramatical
    VOCABULARY,  // Dica sobre o vocabulário necessário
    GRAMMAR,     // Dica sobre a regra gramatical
    ANSWER       // Dica reveladora (exibe parte da resposta)
}

/**
 * Resultado completo da validação de uma pergunta do usuário.
 * Requisito 2.9: score sempre em [0, 100].
 */
data class ValidationResult(
    val status: ValidationStatus,
    val score: Int,                     // 0–100
    val matchedAnswer: AcceptedAnswer?,
    val errorType: ErrorType?,
    val corrections: List<Correction>,
    val hints: List<Hint>
)
