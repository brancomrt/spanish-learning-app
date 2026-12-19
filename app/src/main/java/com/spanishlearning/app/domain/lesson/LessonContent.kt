package com.spanishlearning.app.domain.lesson

import com.spanishlearning.app.domain.model.QuestionType

/**
 * Conteúdo de uma MiniLesson gramatical para um tipo de pergunta específico em espanhol.
 *
 * Requisito 15.9: definido inteiramente em código Kotlin.
 * Requisito 15.10: cobre todos os 13 QuestionTypes suportados.
 * Requisito 15.11: explicações em português; fórmulas e exemplos em espanhol.
 */
sealed class LessonContent(
    val questionType: QuestionType,
    val titlePt: String,
    val ruleExplanationPt: String,
    val structuralFormula: String,
    val examples: List<String>,
    val britishVsAmerican: String? = null
) {
    // ---- Interrogativas ----

    object WhatLesson : LessonContent(
        questionType = QuestionType.WH_WHAT,
        titlePt = "Perguntas com QUÉ",
        ruleExplanationPt = "Usamos '¿Qué...?' para perguntar sobre coisas, definições ou ações em geral. " +
            "Em espanhol, não existe verbo auxiliar como 'do/does' — o verbo principal é conjugado diretamente. " +
            "Lembre-se de usar sempre '¿' no início e '?' no fim.",
        structuralFormula = "¿Qué + verbo conjugado + (complemento)?",
        examples = listOf(
            "¿Qué haces en tu tiempo libre?",
            "¿Qué es esto?"
        ),
        britishVsAmerican = """
            🇪🇸 "Qué" pergunta sobre objetos/definições: "¿Qué es esto?"
            🇲🇽 Em muitas regiões da América Latina também se ouve "¿Qué pasa?" no dia a dia.
            
            Atenção: para perguntar o nome, o natural em espanhol é "¿Cómo te llamas?" ou "¿Cuál es tu nombre?".
        """.trimIndent()
    )

    object WhereLesson : LessonContent(
        questionType = QuestionType.WH_WHERE,
        titlePt = "Perguntas com DÓNDE",
        ruleExplanationPt = "Usamos '¿Dónde...?' para perguntar sobre lugar ou localização (sempre com acento em perguntas). " +
            "Para direção/destino, podemos usar '¿Adónde...?'. " +
            "Funciona igualmente no presente, passado e futuro.",
        structuralFormula = "¿(Preposición) + dónde + verbo conjugado + (sujeto)?",
        examples = listOf(
            "¿Dónde vives?",
            "¿Dónde está la estación más cercana?"
        )
    )

    object WhenLesson : LessonContent(
        questionType = QuestionType.WH_WHEN,
        titlePt = "Perguntas com CUÁNDO",
        ruleExplanationPt = "Usamos '¿Cuándo...?' para perguntar sobre tempo, data ou momento. " +
            "Em perguntas diretas ou indiretas, 'cuándo' sempre leva acento gráfico. " +
            "O verbo vem logo após a palavra interrogativa.",
        structuralFormula = "¿Cuándo + verbo conjugado + (sujeto) + (complemento)?",
        examples = listOf(
            "¿Cuándo empieza la clase?",
            "¿Cuándo naciste?"
        )
    )

    object WhoLesson : LessonContent(
        questionType = QuestionType.WH_WHO,
        titlePt = "Perguntas com QUIÉN",
        ruleExplanationPt = "Usamos '¿Quién...?' (singular) ou '¿Quiénes...?' (plural) para perguntar sobre pessoas. " +
            "Quando precedido por preposição (a, de, con, para), ela vem antes de 'quién'. " +
            "O verbo concorda em número com o sujeito.",
        structuralFormula = "¿(Preposición) + quién/quiénes + verbo conjugado?",
        examples = listOf(
            "¿Quién es tu profesor de español?",
            "¿Quién te llamó esta mañana?"
        )
    )

    object WhyLesson : LessonContent(
        questionType = QuestionType.WH_WHY,
        titlePt = "Perguntas com POR QUÉ",
        ruleExplanationPt = "Usamos '¿Por qué...?' (separado e com acento) para perguntar sobre motivos ou razões. " +
            "Na resposta, usamos 'Porque...' (junto e sem acento). " +
            "É uma distinção ortográfica muito importante no espanhol.",
        structuralFormula = "¿Por qué + verbo conjugado + (sujeto) + (complemento)?",
        examples = listOf(
            "¿Por qué llegas tarde hoy?",
            "¿Por qué se fue tan temprano?"
        )
    )

    object HowLesson : LessonContent(
        questionType = QuestionType.WH_HOW,
        titlePt = "Perguntas com CÓMO",
        ruleExplanationPt = "Usamos '¿Cómo...?' para perguntar sobre maneira, modo, estado ou nome ('¿Cómo te llamas?'). " +
            "Assim como os demais interrogativos, sempre leva acento em perguntas. " +
            "É uma das palavras mais usadas na conversação em espanhol.",
        structuralFormula = "¿Cómo + verbo conjugado + (sujeto) + (complemento)?",
        examples = listOf(
            "¿Cómo vas al trabajo?",
            "¿Cómo estuvo tu día hoy?"
        )
    )

    object HowMuchLesson : LessonContent(
        questionType = QuestionType.WH_HOW_MUCH,
        titlePt = "Perguntas com CUÁNTO / CUÁNTA",
        ruleExplanationPt = "Usamos '¿Cuánto...?' (masculino) ou '¿Cuánta...?' (feminino) para substantivos incontáveis e preços. " +
            "Diferente do inglês, em espanhol o interrogativo concorda em gênero com o substantivo. " +
            "Para perguntar preços, podemos usar '¿Cuánto cuesta?' ou '¿Cuánto es?'.",
        structuralFormula = "¿Cuánto/a + (sustantivo) + verbo conjugado?",
        examples = listOf(
            "¿Cuánto cuesta este libro?",
            "¿Cuánto tiempo tenemos?"
        ),
        britishVsAmerican = """
            🇪🇸 España: "¿Cuánto vale?" e "¿Cuánto cuesta?" são muito comuns (euros €).
            🇲🇽 México / LATAM: "¿Cuánto cuesta?" e "¿Cuánto es?" são os mais usados.
        """.trimIndent()
    )

    object HowManyLesson : LessonContent(
        questionType = QuestionType.WH_HOW_MANY,
        titlePt = "Perguntas com CUÁNTOS / CUÁNTAS",
        ruleExplanationPt = "Usamos '¿Cuántos...?' (masculino) ou '¿Cuántas...?' (feminino) para perguntar sobre quantidades contáveis. " +
            "O interrogativo e o substantivo ficam no plural e concordam em gênero. " +
            "Para perguntar idade, usa-se '¿Cuántos años tienes?'.",
        structuralFormula = "¿Cuántos/as + sustantivo plural + verbo conjugado?",
        examples = listOf(
            "¿Cuántas personas hay en tu familia?",
            "¿Cuántos libros leíste el año pasado?"
        )
    )

    object WhichLesson : LessonContent(
        questionType = QuestionType.WH_WHICH,
        titlePt = "Perguntas com CUÁL / CUÁLES",
        ruleExplanationPt = "Usamos '¿Cuál...?' ou '¿Cuáles...?' para perguntar sobre uma escolha entre opções ou identificar algo específico. " +
            "Diferente do português, '¿Cuál es tu nombre?' e '¿Cuál es tu número?' são muito mais comuns que 'Qué'. " +
            "Na Espanha, antes de substantivo costuma-se preferir '¿Qué...?' ('¿Qué color prefieres?').",
        structuralFormula = "¿Cuál / Cuáles + verbo conjugado + (complemento)?",
        examples = listOf(
            "¿Cuál es tu color favorito?",
            "¿Cuáles son tus opciones?"
        )
    )

    // ---- Outros tipos de pergunta ----

    object YesNoLesson : LessonContent(
        questionType = QuestionType.YES_NO,
        titlePt = "Perguntas de Sim ou Não",
        ruleExplanationPt = "As perguntas de Sim ou Não em espanhol NÃO precisam de verbo auxiliar como no inglês. " +
            "Muitas vezes têm a mesma ordem de uma frase afirmativa, mudando apenas a entonação e os sinais '¿...?'. " +
            "A resposta começa com 'Sí' ou 'No'.",
        structuralFormula = "¿Verbo conjugado + (sujeto) + complemento?",
        examples = listOf(
            "¿Hablas español?",
            "¿Eres estudiante?"
        )
    )

    object TagLesson : LessonContent(
        questionType = QuestionType.TAG,
        titlePt = "Perguntas de Confirmação (Tag)",
        ruleExplanationPt = "Em espanhol, perguntas de confirmação adicionam expressões curtas ao final da frase, após uma vírgula. " +
            "As mais usadas são '¿verdad?', '¿no?' e '¿cierto?'. " +
            "Diferente do inglês, a forma é invariável — não muda conforme o verbo ou tempo verbal.",
        structuralFormula = "Afirmación + , + ¿verdad? / ¿no? / ¿cierto?",
        examples = listOf(
            "Hace frío hoy, ¿verdad?",
            "Te gusta el café, ¿no?"
        ),
        britishVsAmerican = """
            🇪🇸 España: "¿no?" e "¿verdad?" são muito comuns no cotidiano.
            🇲🇽 México / LATAM: "¿verdad?", "¿no?" e "¿cierto?" são amplamente usados.
        """.trimIndent()
    )

    object IndirectLesson : LessonContent(
        questionType = QuestionType.INDIRECT,
        titlePt = "Perguntas Indiretas",
        ruleExplanationPt = "As perguntas indiretas são mais educadas e formais do que as diretas. " +
            "Começam com expressões como '¿Podrías decirme...?', '¿Sabes...?' ou 'Quisiera saber...'. " +
            "Lembre-se de manter o acento na palavra interrogativa interna (dónde, cuándo, qué).",
        structuralFormula = "Frase introductoria + interrogativo + sujeto + verbo?",
        examples = listOf(
            "¿Podrías decirme dónde está la biblioteca?",
            "¿Sabes qué hora es?"
        ),
        britishVsAmerican = """
            🇪🇸 España: "¿Me podría decir...?" (usted) ou "¿Me puedes decir...?" (tú).
            🇲🇽 LATAM: "¿Podría decirme...?" e "¿Disculpe, sabe...?" são formas muito educadas.
        """.trimIndent()
    )

    object ChoiceLesson : LessonContent(
        questionType = QuestionType.CHOICE,
        titlePt = "Perguntas de Escolha (¿A o B?)",
        ruleExplanationPt = "As perguntas de escolha apresentam duas ou mais alternativas ligadas pela conjunção 'o' (ou 'u' antes de palavras que começam com som 'o'). " +
            "Seguem a mesma estrutura das perguntas diretas, oferecendo opções claras ao ouvinte.",
        structuralFormula = "¿Verbo + opción A + o + opción B?",
        examples = listOf(
            "¿Prefieres té o café?",
            "¿Quieres estudiar por la mañana o por la tarde?"
        )
    )
}
