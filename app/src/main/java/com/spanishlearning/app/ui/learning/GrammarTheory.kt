package com.spanishlearning.app.ui.learning

/**
 * Conteúdo teórico para cada conceito gramatical de espanhol.
 * Mapeado a partir do campo grammar_focus dos exercícios.
 */
data class GrammarTheory(
    val title: String,
    val explanation: String,
    val structure: String,
    val examples: List<String>,
    val tip: String? = null,
    val britishVsAmerican: String? = null
)

object GrammarTheoryProvider {

    fun getTheory(grammarFocus: String): GrammarTheory {
        val key = grammarFocus.lowercase().trim()
        return theories.entries
            .firstOrNull { key.contains(it.key) }
            ?.value
            ?: defaultTheory(grammarFocus)
    }

    private fun defaultTheory(focus: String) = GrammarTheory(
        title = focus.split("-").first().trim()
            .split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } },
        explanation = "Este exercício foca em: $focus.",
        structure = "Observe a conjugação verbal e o uso dos sinais de interrogação ¿...?.",
        examples = emptyList()
    )

    private val theories: Map<String, GrammarTheory> = mapOf(

        "presente" to GrammarTheory(
            title = "Presente de Indicativo",
            explanation = "Usado para fatos, hábitos, rotinas e verdades gerais em espanhol. Os verbos regulares terminam em -ar, -er ou -ir.",
            structure = """
                (+) (Sujeto) + verbo conjugado
                (-) (Sujeto) + no + verbo conjugado
                (?) ¿Verbo conjugado + (sujeto)?
            """.trimIndent(),
            examples = listOf(
                "Trabajo desde casa todos los días.",
                "Ella no toma café.",
                "¿Hablas español?",
                "¿Dónde vives?"
            ),
            tip = "Na maioria das vezes o pronome (yo, tú, nosotros) é omitido porque a terminação do verbo já indica a pessoa.",
            britishVsAmerican = """
                🇪🇸 España: Usa "vosotros" (vosotros habláis / trabajáis) para "vocês".
                🇲🇽 Latinoamérica: Usa "ustedes" (ustedes hablan / trabajan) para "vocês".
            """.trimIndent()
        ),

        "ser" to GrammarTheory(
            title = "Verbo Ser vs Estar",
            explanation = "O espanhol distingue 'ser' (identidade, profissão, origem, características permanentes) de 'estar' (localização, estados temporários, emoções).",
            structure = """
                Ser: soy, eres, es, somos, sois, son
                Estar: estoy, estás, está, estamos, estáis, están
            """.trimIndent(),
            examples = listOf(
                "Soy ingeniero y vivo en Madrid.",
                "¿De dónde eres?",
                "Estoy muy contento hoy.",
                "¿Dónde está la estación?"
            ),
            tip = "Localização física sempre usa ESTAR: 'Madrid está en España' (mesmo sendo permanente!)."
        ),

        "estar" to GrammarTheory(
            title = "Estar + Gerundio (Presente Contínuo)",
            explanation = "Usado para ações acontecendo neste exato momento. Forma-se com o verbo 'estar' conjugado + gerúndio (-ando / -iendo).",
            structure = """
                (+) Estar (presente) + verbo (-ando / -iendo)
                (?) ¿Estar + verbo (-ando / -iendo)?
            """.trimIndent(),
            examples = listOf(
                "Estoy estudiando español ahora.",
                "¿Qué estás haciendo?",
                "El servidor está funcionando bien."
            ),
            tip = "Diferente do português, nunca use 'estar a + infinitivo' no espanhol padrão — use gerúndio."
        ),

        "preterito" to GrammarTheory(
            title = "Pretérito Indefinido e Perfeito",
            explanation = "Usados para ações no passado. O Indefinido expressa ações pontuais concluídas (ayer, el año pasado); o Perfeito (he + particípio) conecta com o presente.",
            structure = """
                Indefinido (-ar): -é, -aste, -ó, -amos, -asteis, -aron
                Perfecto: he / has / ha + participio (-ado / -ido)
            """.trimIndent(),
            examples = listOf(
                "Ayer fui al mercado.",
                "¿Dónde trabajaste el año pasado?",
                "¿Has visitado Barcelona alguna vez?"
            ),
            tip = "Irregulares comuns no indefinido: ir/ser → fui, hacer → hice, tener → tuve.",
            britishVsAmerican = """
                🇪🇸 España: Usa muito Pretérito Perfecto para ações de hoje ("Hoy he desayunado café").
                🇲🇽 Latinoamérica: Prefere Pretérito Indefinido mesmo para ações recentes ("Hoy desayuné café").
            """.trimIndent()
        ),

        "futuro" to GrammarTheory(
            title = "Futuro Simple e Ir a + Infinitivo",
            explanation = "Para planos próximos usa-se 'ir a + infinitivo'. O Futuro Simple expressa planos futuros, previsões ou suposições.",
            structure = """
                Planes: ir (presente) + a + infinitivo
                Futuro: infinitivo + -é, -ás, -á, -emos, -éis, -án
            """.trimIndent(),
            examples = listOf(
                "¿Cuándo vas a viajar?",
                "Mañana hablaré con el equipo.",
                "¿A qué hora empezará la reunión?"
            ),
            tip = "Na fala cotidiana, 'voy a + infinitivo' é muito frequente."
        ),

        "modal" to GrammarTheory(
            title = "Verbos Modais (Poder, Deber, Tener que)",
            explanation = "Expressam capacidade, permissão, obrigação ou conselho. São seguidos diretamente pelo verbo no infinitivo.",
            structure = """
                Poder / Deber / Querer + infinitivo
                Tener que + infinitivo (obrigação)
            """.trimIndent(),
            examples = listOf(
                "¿Puedes ayudarme, por favor?",
                "Debemos revisar el código hoy.",
                "¿Tengo que enviar el informe ahora?"
            ),
            tip = "'Tener que + infinitivo' equivale a 'ter que' no português."
        ),

        "tag" to GrammarTheory(
            title = "Perguntas de Confirmação (Tag Questions)",
            explanation = "Adicionam confirmação curta ao final de uma frase usando '¿verdad?', '¿no?' ou '¿cierto?'.",
            structure = """
                Oración + , + ¿verdad? / ¿no? / ¿cierto?
            """.trimIndent(),
            examples = listOf(
                "Hace buen tiempo hoy, ¿verdad?",
                "Te gusta la música, ¿no?",
                "Ya terminaste el proyecto, ¿cierto?"
            ),
            tip = "Não varia conforme o verbo nem o tempo verbal."
        ),

        "comparat" to GrammarTheory(
            title = "Comparativos e Superlativos",
            explanation = "Comparam qualidades com 'más... que', 'menos... que' e 'tan... como'. Irregulares: mejor (melhor), peor (pior), mayor, menor.",
            structure = """
                Superioridad: más + adjetivo + que
                Igualdad: tan + adjetivo + como
                Superlativo: el/la + más + adjetivo
            """.trimIndent(),
            examples = listOf(
                "Este sistema es más rápido que el anterior.",
                "¿Cuál es el mejor restaurante de la ciudad?"
            ),
            tip = "Nunca diga 'más bueno' para qualidade — use 'mejor'."
        ),

        "subjuntivo" to GrammarTheory(
            title = "Presente de Subjuntivo",
            explanation = "Usado para desejos, dúvidas, recomendações, emoções e hipóteses após expressões como 'espero que', 'ojalá', 'quiero que', 'es importante que'.",
            structure = """
                Verbos -ar → terminações com -e (hable, hables...)
                Verbos -er/-ir → terminações com -a (coma, viva...)
            """.trimIndent(),
            examples = listOf(
                "Espero que tengas un buen día.",
                "¿Quieres que te ayude con eso?",
                "Es necesario que revisemos los datos."
            ),
            tip = "Regra prática: troque a vogal temática da conjugação normal (-ar usa E; -er/-ir usa A)."
        ),

        "devops" to GrammarTheory(
            title = "DevOps e Cloud na LATAM",
            explanation = "Na América Latina, termos como deploy, staging, container e pipeline convivem com verbos e substantivos próprios do espanhol técnico.",
            structure = """
                Deploy: hacer el despliegue / hacer deploy
                Staging: entorno de pruebas / preproducción
                Contenedor: descargar la imagen del contenedor
            """.trimIndent(),
            examples = listOf(
                "Vamos a hacer el despliegue en producción.",
                "Sube los cambios al entorno de pruebas.",
                "Descarga la última imagen del contenedor."
            ),
            tip = "Lembre-se: salvar arquivo é 'guardar el archivo' (nunca 'salvar').",
            britishVsAmerican = """
                🇪🇸 España: ordenador, móvil, fichero.
                🇲🇽 LATAM: computadora, celular, archivo, respaldo (backup).
            """.trimIndent()
        ),

        "soporte" to GrammarTheory(
            title = "Suporte Técnico e Incidentes (LATAM)",
            explanation = "Vocabulário direto usado em chamados, alertas de produção e troca de credenciais na América Latina.",
            structure = """
                Ticket / Incidencia: Se abrió una incidencia...
                Fallo / Error / Bug: Hay un fallo crítico...
                Contraseña / Clave: Cambia la contraseña...
            """.trimIndent(),
            examples = listOf(
                "Se abrió una incidencia por caída del servicio.",
                "Hay un fallo crítico en el servidor.",
                "Cambia la contraseña de acceso."
            ),
            tip = "Para backup use 'respaldo' ou 'copia de seguridad'."
        ),

        "falsos cognatos" to GrammarTheory(
            title = "Falsos Cognatos em TI (PT ↔ ES)",
            explanation = "Algumas palavras parecidas com o português têm outro sentido em espanhol técnico.",
            structure = """
                Salvar arquivo → Guardar (não 'salvar')
                Backup → Respaldo / Copia de seguridad
                Computador → Computadora (LATAM)
            """.trimIndent(),
            examples = listOf(
                "Guarda el archivo de configuración.",
                "¿Ya hiciste el respaldo de la base de datos?"
            ),
            tip = "Evite 'salvar el archivo' — em espanhol, 'salvar' significa resgatar de perigo."
        ),

        "entrevistas" to GrammarTheory(
            title = "Entrevistas Técnicas & Soft Skills",
            explanation = "Em processos seletivos na LATAM, combine termos de arquitetura/DevOps com comunicação clara e habilidades blandas.",
            structure = """
                Entrevista técnica + habilidades blandas
                Flujo de trabajo (workflow) + métricas DORA
            """.trimIndent(),
            examples = listOf(
                "En la entrevista técnica expliqué nuestro flujo de trabajo.",
                "Evaluaron tanto arquitectura como habilidades blandas."
            ),
            tip = "Estude documentação oficial em espanhol (como Microsoft Learn e glossários AWS LATAM)."
        )
    )
}
