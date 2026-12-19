@file:OptIn(io.kotest.common.ExperimentalKotest::class)

package com.spanishlearning.app.domain.validation

import com.spanishlearning.app.domain.model.QuestionType
import io.kotest.core.spec.style.FreeSpec
import io.kotest.property.Arb
import io.kotest.property.PropTestConfig
import io.kotest.property.arbitrary.element
import io.kotest.property.forAll

/**
 * Property-based tests for [GrammarParser.detectQuestionType] (Spanish).
 */
class GrammarParserPropertyTest : FreeSpec({

    val parser = GrammarParser()

    val whWhatStarters = listOf("que es", "que haces", "que pasa", "que quieres")
    val whWhereStarters = listOf("donde vives", "donde esta", "adonde vas", "de donde eres")
    val whWhenStarters = listOf("cuando empieza", "cuando llegaste", "cuando es la reunion")
    val whWhoStarters = listOf("quien es", "quien llamo", "quienes son", "con quien hablas")
    val whWhyStarters = listOf("por que llegas tarde", "por que preguntas", "porque dices eso")
    val whHowStarters = listOf("como estas", "como te llamas", "como vas al trabajo")
    val whHowMuchStarters = listOf("cuanto cuesta", "cuanta agua hay", "cuanto tiempo tenemos")
    val whHowManyStarters = listOf("cuantos anos tienes", "cuantas personas hay", "cuantos libros leiste")
    val whWhichStarters = listOf("cual es tu nombre", "cuales prefieres", "cual quieres")

    val yesNoStarters = listOf(
        "hablas espanol", "te gusta el cafe", "vives en madrid",
        "eres estudiante", "tienes tiempo", "puedes ayudarme"
    )

    val tagExamples = listOf(
        "te gusta el cafe, verdad",
        "ella esta aqui, no",
        "hace frio hoy, cierto",
        "ya terminaste, no es verdad",
        "vienes manana, o no"
    )

    val indirectStarters = listOf(
        "podrias decirme donde vive",
        "sabes que hora es",
        "me puedes decir cuanto cuesta",
        "me pregunto por que salio temprano",
        "quisiera saber como llegar"
    )

    "Propriedade 6 - WH_WHAT: strings com 'que' são detectadas como WH_WHAT" {
        forAll(PropTestConfig(iterations = 200), Arb.element(whWhatStarters)) { starter ->
            parser.detectQuestionType(starter) == QuestionType.WH_WHAT
        }
    }

    "Propriedade 6 - WH_WHERE: strings com 'donde' são detectadas como WH_WHERE" {
        forAll(PropTestConfig(iterations = 200), Arb.element(whWhereStarters)) { starter ->
            parser.detectQuestionType(starter) == QuestionType.WH_WHERE
        }
    }

    "Propriedade 6 - WH_WHEN: strings com 'cuando' são detectadas como WH_WHEN" {
        forAll(PropTestConfig(iterations = 200), Arb.element(whWhenStarters)) { starter ->
            parser.detectQuestionType(starter) == QuestionType.WH_WHEN
        }
    }

    "Propriedade 6 - WH_WHO: strings com 'quien' são detectadas como WH_WHO" {
        forAll(PropTestConfig(iterations = 200), Arb.element(whWhoStarters)) { starter ->
            parser.detectQuestionType(starter) == QuestionType.WH_WHO
        }
    }

    "Propriedade 6 - WH_WHY: strings com 'por que' são detectadas como WH_WHY" {
        forAll(PropTestConfig(iterations = 200), Arb.element(whWhyStarters)) { starter ->
            parser.detectQuestionType(starter) == QuestionType.WH_WHY
        }
    }

    "Propriedade 6 - WH_HOW: strings com 'como' são detectadas como WH_HOW" {
        forAll(PropTestConfig(iterations = 200), Arb.element(whHowStarters)) { starter ->
            parser.detectQuestionType(starter) == QuestionType.WH_HOW
        }
    }

    "Propriedade 6 - WH_HOW_MUCH: strings com 'cuanto/cuanta' são detectadas como WH_HOW_MUCH" {
        forAll(PropTestConfig(iterations = 200), Arb.element(whHowMuchStarters)) { starter ->
            parser.detectQuestionType(starter) == QuestionType.WH_HOW_MUCH
        }
    }

    "Propriedade 6 - WH_HOW_MANY: strings com 'cuantos/cuantas' são detectadas como WH_HOW_MANY" {
        forAll(PropTestConfig(iterations = 200), Arb.element(whHowManyStarters)) { starter ->
            parser.detectQuestionType(starter) == QuestionType.WH_HOW_MANY
        }
    }

    "Propriedade 6 - WH_WHICH: strings com 'cual/cuales' são detectadas como WH_WHICH" {
        forAll(PropTestConfig(iterations = 200), Arb.element(whWhichStarters)) { starter ->
            parser.detectQuestionType(starter) == QuestionType.WH_WHICH
        }
    }

    "Propriedade 6 - YES_NO: perguntas diretas em espanhol são detectadas como YES_NO" {
        forAll(PropTestConfig(iterations = 200), Arb.element(yesNoStarters)) { starter ->
            parser.detectQuestionType(starter) == QuestionType.YES_NO
        }
    }

    "Propriedade 6 - TAG: strings com padrão de tag question em espanhol são detectadas como TAG" {
        forAll(PropTestConfig(iterations = 200), Arb.element(tagExamples)) { example ->
            parser.detectQuestionType(example) == QuestionType.TAG
        }
    }

    "Propriedade 6 - INDIRECT: strings com starters indiretos em espanhol são detectadas como INDIRECT" {
        forAll(PropTestConfig(iterations = 200), Arb.element(indirectStarters)) { example ->
            parser.detectQuestionType(example) == QuestionType.INDIRECT
        }
    }

    "Propriedade 6 - CHOICE: perguntas de escolha compartilham estrutura YES_NO" {
        val choiceExamples = listOf(
            "prefieres te o cafe",
            "quieres ir hoy o manana",
            "estudias por la manana o por la tarde"
        )
        forAll(PropTestConfig(iterations = 200), Arb.element(choiceExamples)) { example ->
            parser.detectQuestionType(example) == QuestionType.YES_NO
        }
    }
})
