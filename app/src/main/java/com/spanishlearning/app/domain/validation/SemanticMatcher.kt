package com.spanishlearning.app.domain.validation

/**
 * Calcula similaridade semântica entre dois textos normalizados em espanhol.
 *
 * Combina Jaccard similarity (peso 60%) com bigram similarity (peso 40%)
 * para produzir um score de correspondência entre textos.
 *
 * Requisito 10.5: combinação Jaccard 60% + bigrams 40%
 * Requisito 10.6: retorna 1.0f para strings idênticas
 * Requisito 10.7: é simétrico — score(a, b) == score(b, a)
 */
class SemanticMatcher {

    /**
     * Mapa conservador de sinônimos e equivalências comuns em espanhol (normalizados, sem acentos).
     * Aplicado de forma simétrica em ambos os textos antes do cálculo de
     * Jaccard e bigramas para aceitar variações naturais de vocabulário (ex: ES vs LATAM).
     */
    private val synonyms: Map<String, String> = mapOf(
        "profesion" to "trabajo",
        "ocupacion" to "trabajo",
        "empleo" to "trabajo",
        "precio" to "costo",
        "valor" to "costo",
        "empezar" to "comenzar",
        "iniciar" to "comenzar",
        "terminar" to "finalizar",
        "acabar" to "finalizar",
        "grande" to "enorme",
        "pequeno" to "chico",
        "pequena" to "chica",
        "filme" to "pelicula",
        "adquirir" to "comprar",
        "asistir" to "ayudar",
        "requerir" to "necesitar",
        "hogar" to "casa",
        "vivienda" to "casa",
        "conversar" to "hablar",
        "platicar" to "hablar",
        "pueblo" to "ciudad",
        "contento" to "feliz",
        "alegre" to "feliz",
        "infeliz" to "triste",
        "cierto" to "correcto",
        "equivocado" to "incorrecto",
        "veloz" to "rapido",
        "carro" to "coche",
        "auto" to "coche",
        "automovil" to "coche",
        "chicos" to "ninos",
        "celular" to "telefono",
        "movil" to "telefono",
        "fotografia" to "foto",
        "imagen" to "foto",
        "contestacion" to "respuesta",
        "fallo" to "error",
        "equivocacion" to "error",
        "inconveniente" to "problema",
        "manera" to "forma",
        "metodo" to "forma",
        "motivo" to "razon",
        "causa" to "razon",
        "agenda" to "horario",
        "companero" to "colega",
        "gerente" to "jefe",
        "comprador" to "cliente",
        // TI / DevOps (LATAM)
        "deploy" to "despliegue",
        "respaldo" to "backup",
        "ticket" to "incidencia",
        "clave" to "contrasena",
        "fallo" to "error",
        "bug" to "error",
        "cargar" to "subir",
        "computadora" to "equipo",
        "archivo" to "fichero",
        "staging" to "preproduccion",
        // Cotidiano e viagens (ES vs LATAM)
        "pasaje" to "boleto",
        "billete" to "boleto",
        "equipaje" to "maleta",
        "cuarto" to "habitacion",
        "camarero" to "mesero",
        "renta" to "alquiler",
        "apartamento" to "departamento",
        "doctor" to "medico",
        "email" to "correo",
        "colonia" to "barrio",
        "talle" to "talla",
        "comprobante" to "recibo"
    )

    private val optionalFillers: Set<String> = setOf("un", "una", "el", "la")

    /**
     * Calcula score de similaridade entre dois textos normalizados.
     */
    fun score(text1: String, text2: String): Float {
        if (text1 == text2) return 1.0f
        if (text1.isEmpty() || text2.isEmpty()) return 0.0f

        val tokens1 = canonicalizeTokens(text1)
        val tokens2 = canonicalizeTokens(text2)
        if (tokens1 == tokens2) return 1.0f

        val words1 = tokens1.toSet()
        val words2 = tokens2.toSet()

        val intersection = words1.intersect(words2).size.toFloat()
        val union = words1.union(words2).size.toFloat()
        val jaccardScore = intersection / union

        val bigrams1 = toBigrams(tokens1)
        val bigrams2 = toBigrams(tokens2)
        val bigramIntersection = bigrams1.intersect(bigrams2).size.toFloat()
        val bigramUnion = maxOf(bigrams1.size, bigrams2.size).toFloat()
        val bigramScore = if (bigramUnion > 0) bigramIntersection / bigramUnion else 0f

        return (jaccardScore * 0.6f + bigramScore * 0.4f).coerceIn(0f, 1f)
    }

    private fun canonicalizeTokens(text: String): List<String> {
        val mapped = text.split(" ")
            .filter { it.isNotEmpty() }
            .map { token -> synonyms[token] ?: token }
        val withoutFillers = mapped.filter { it !in optionalFillers }
        return if (withoutFillers.isNotEmpty()) withoutFillers else mapped
    }

    private fun toBigrams(words: List<String>): Set<String> =
        words.zipWithNext { a, b -> "$a $b" }.toSet()
}
