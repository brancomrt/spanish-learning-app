package com.spanishlearning.app.domain.model

/**
 * Tipos gramaticais de perguntas suportados pelo aplicativo.
 * Requisito 1.4: suporte a 13 tipos de perguntas.
 */
enum class QuestionType {
    WH_WHAT,      // What is your name?
    WH_WHERE,     // Where do you live?
    WH_WHEN,      // When did it happen?
    WH_WHO,       // Who called you?
    WH_WHY,       // Why are you late?
    WH_HOW,       // How do you feel?
    WH_HOW_MUCH,  // How much does it cost?
    WH_HOW_MANY,  // How many people are there?
    WH_WHICH,     // Which one do you prefer?
    YES_NO,       // Do you like coffee?
    TAG,          // You like coffee, don't you?
    INDIRECT,     // Could you tell me where he lives?
    CHOICE;       // Do you prefer tea or coffee?

    fun displayName(): String = when (this) {
        WH_WHAT     -> "Pergunta (Qué)"
        WH_WHERE    -> "Pergunta (Dónde)"
        WH_WHEN     -> "Pergunta (Cuándo)"
        WH_WHO      -> "Pergunta (Quién)"
        WH_WHY      -> "Pergunta (Por qué)"
        WH_HOW      -> "Pergunta (Cómo)"
        WH_HOW_MUCH -> "Pergunta (Cuánto/a)"
        WH_HOW_MANY -> "Pergunta (Cuántos/as)"
        WH_WHICH    -> "Pergunta (Cuál)"
        YES_NO      -> "Pergunta Sim/Não"
        TAG         -> "Tag question"
        INDIRECT    -> "Pergunta indireta"
        CHOICE      -> "Pergunta de escolha"
    }
}
