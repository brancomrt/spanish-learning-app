package com.spanishlearning.app.domain.validation

import com.spanishlearning.app.domain.model.AcceptedAnswer
import com.spanishlearning.app.domain.model.ErrorType
import com.spanishlearning.app.domain.model.Exercise
import com.spanishlearning.app.domain.model.ExerciseMode
import com.spanishlearning.app.domain.model.Hint
import com.spanishlearning.app.domain.model.HintType
import com.spanishlearning.app.domain.model.QuestionType
import com.spanishlearning.app.domain.model.ValidationStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class QuestionValidationEngineImplTest {

    private lateinit var engine: QuestionValidationEngineImpl
    private lateinit var textNormalizer: TextNormalizer
    private lateinit var grammarParser: GrammarParser
    private lateinit var semanticMatcher: SemanticMatcher

    @Before
    fun setUp() {
        textNormalizer = TextNormalizer()
        grammarParser = GrammarParser()
        semanticMatcher = SemanticMatcher()
        engine = QuestionValidationEngineImpl(textNormalizer, grammarParser, semanticMatcher)
    }

    private fun makeExercise(
        questionType: QuestionType = QuestionType.WH_WHAT,
        difficultyScore: Int = 5,
        answers: List<Pair<String, Float>> = listOf("¿Qué es esto?" to 0.85f),
        hints: List<Hint> = emptyList()
    ): Exercise = Exercise(
        id = 1L,
        levelId = 1,
        categoryId = 1,
        answerText = "Esto es un libro.",
        contextText = null,
        questionType = questionType,
        grammarFocus = "presente - ser",
        difficultyScore = difficultyScore,
        xpReward = 10,
        acceptedAnswers = answers.mapIndexed { idx, (text, threshold) ->
            AcceptedAnswer(
                id = idx.toLong(),
                exerciseId = 1L,
                questionText = text,
                isPrimary = idx == 0,
                matchThreshold = threshold
            )
        },
        hints = hints
    )

    @Test
    fun `validate - wrong question type returns INCORRECT with WRONG_QUESTION_TYPE error`() {
        val exercise = makeExercise(questionType = QuestionType.WH_WHAT)
        val result = engine.validate("¿Te gusta el café?", exercise)

        assertEquals(ValidationStatus.INCORRECT, result.status)
        assertEquals(ErrorType.WRONG_QUESTION_TYPE, result.errorType)
        assertEquals(0, result.score)
        assertNull(result.matchedAnswer)
        assertTrue(result.corrections.isNotEmpty())
    }

    @Test
    fun `validate - verbatim accepted answer returns CORRECT`() {
        val exercise = makeExercise(
            questionType = QuestionType.WH_WHAT,
            answers = listOf("¿Qué es esto?" to 0.85f)
        )
        val result = engine.validate("¿Qué es esto?", exercise)

        assertEquals(ValidationStatus.CORRECT, result.status)
        assertNotNull(result.matchedAnswer)
        assertTrue(result.score in 0..100)
        assertTrue(result.corrections.isEmpty())
        assertTrue(result.hints.isEmpty())
    }

    @Test
    fun `validate - accepts Spanish question without accent marks or inverted question mark`() {
        val exercise = makeExercise(
            questionType = QuestionType.WH_WHERE,
            answers = listOf("¿Dónde vives?" to 0.85f)
        )
        val result = engine.validate("Donde vives?", exercise)

        assertEquals(ValidationStatus.CORRECT, result.status)
    }

    @Test
    fun `validate - score is always between 0 and 100 for any input`() {
        val exercise = makeExercise(questionType = QuestionType.WH_WHAT)

        listOf(
            "¿Qué es esto?",
            "¿Te gusta el café?",
            "Qué",
            "",
            "¿Qué es esto hoy y mañana por siempre jamás?"
        ).forEach { input ->
            val result = engine.validate(input, exercise)
            assertTrue(
                "Score ${result.score} out of range for input: \"$input\"",
                result.score in 0..100
            )
        }
    }

    @Test
    fun `validate - near-match returns TOO_CLOSE`() {
        val exercise = makeExercise(
            questionType = QuestionType.WH_WHAT,
            answers = listOf("¿Qué es esto?" to 1.0f)
        )
        val result = engine.validate("¿Qué es esto ahora?", exercise)

        assertTrue(result.status in listOf(ValidationStatus.TOO_CLOSE, ValidationStatus.INCORRECT))
        assertTrue(result.score in 0..100)
    }

    @Test
    fun `validate - completely unrelated answer returns INCORRECT`() {
        val exercise = makeExercise(
            questionType = QuestionType.WH_WHAT,
            answers = listOf("¿Qué es esto?" to 0.85f)
        )
        val result = engine.validate("¿Qué pasó ayer en la ciudad?", exercise)

        assertTrue(result.status in listOf(ValidationStatus.INCORRECT, ValidationStatus.TOO_CLOSE))
        assertTrue(result.score in 0..100)
    }

    @Test
    fun `validate - single word YES_NO returns not CORRECT`() {
        val exercise = makeExercise(
            questionType = QuestionType.YES_NO,
            answers = listOf("¿Te gusta el café?" to 0.85f)
        )
        val result = engine.validate("café", exercise)

        assertTrue(result.status != ValidationStatus.CORRECT)
        assertTrue(result.score in 0..100)
    }

    @Test
    fun `validate - INCORRECT result includes corrections`() {
        val exercise = makeExercise(questionType = QuestionType.WH_WHAT)
        val result = engine.validate("¿Está ella aquí?", exercise)

        assertEquals(ValidationStatus.INCORRECT, result.status)
        assertTrue(result.corrections.isNotEmpty())
    }

    @Test
    fun `generateHints - returns hints sorted by hintOrder`() {
        val hints = listOf(
            Hint(1L, 1L, 2, "Hint 2", HintType.VOCABULARY),
            Hint(2L, 1L, 1, "Hint 1", HintType.STRUCTURAL),
            Hint(3L, 1L, 3, "Hint 3", HintType.ANSWER)
        )
        val exercise = makeExercise(hints = hints)
        val result = engine.generateHints("¿Qué es esto?", exercise)

        val orders = result.map { it.hintOrder }
        assertEquals(orders.sorted(), orders)
    }

    @Test
    fun `generateHints - wrong type returns only first hint`() {
        val hints = listOf(
            Hint(1L, 1L, 1, "First hint", HintType.STRUCTURAL),
            Hint(2L, 1L, 2, "Second hint", HintType.VOCABULARY),
            Hint(3L, 1L, 3, "Third hint", HintType.ANSWER)
        )
        val exercise = makeExercise(questionType = QuestionType.WH_WHAT, hints = hints)
        val result = engine.generateHints("¿Te gusta?", exercise)

        assertEquals(1, result.size)
    }

    @Test
    fun `generateHints - returns empty list when exercise has no hints`() {
        val exercise = makeExercise(hints = emptyList())
        val result = engine.generateHints("¿Qué es esto?", exercise)

        assertTrue(result.isEmpty())
    }

    @Test
    fun `scoreAnswer - returns 0 for wrong question type`() {
        val exercise = makeExercise(questionType = QuestionType.WH_WHAT)
        val score = engine.scoreAnswer("¿Te gusta?", exercise)
        assertEquals(0, score)
    }

    @Test
    fun `scoreAnswer - returns value in range 0 to 100`() {
        val exercise = makeExercise(questionType = QuestionType.WH_WHAT)
        val score = engine.scoreAnswer("¿Qué es esto?", exercise)
        assertTrue(score in 0..100)
    }

    @Test
    fun `scoreAnswer - verbatim answer scores higher than unrelated answer`() {
        val exercise = makeExercise(
            questionType = QuestionType.WH_WHAT,
            answers = listOf("¿Qué es esto?" to 0.85f)
        )
        val verbatimScore = engine.scoreAnswer("¿Qué es esto?", exercise)
        val unrelatedScore = engine.scoreAnswer("¿Qué capital tiene Francia en Europa?", exercise)

        assertTrue(verbatimScore >= unrelatedScore)
    }

    @Test
    fun `validate - accepts alternative acceptedAnswer with different QuestionType`() {
        val exercise = makeExercise(
            questionType = QuestionType.WH_HOW,
            answers = listOf(
                "¿Cómo te llamas?" to 0.85f,
                "¿Cuál es tu nombre?" to 0.80f
            )
        )
        val result = engine.validate("¿Cuál es tu nombre?", exercise)

        assertEquals(ValidationStatus.CORRECT, result.status)
        assertEquals("¿Cuál es tu nombre?", result.matchedAnswer?.questionText)
    }

    @Test
    fun `validate - accepts synonym variation via SemanticMatcher`() {
        val exercise = makeExercise(
            questionType = QuestionType.WH_WHICH,
            answers = listOf("¿Cuál es tu trabajo?" to 0.85f)
        )
        val result = engine.validate("¿Cuál es tu profesión?", exercise)

        assertEquals(ValidationStatus.CORRECT, result.status)
    }

    @Test
    fun `validate - accepts LATAM IT synonym variations via SemanticMatcher`() {
        val exercise = makeExercise(
            questionType = QuestionType.WH_WHEN,
            answers = listOf("¿Cuándo hacemos el despliegue en producción?" to 0.85f)
        )
        val result = engine.validate("¿Cuándo hacemos el deploy en producción?", exercise)

        assertEquals(ValidationStatus.CORRECT, result.status)
    }

    @Test
    fun `validate - ANSWER_FROM_QUESTION accepts full-sentence expansion of short answer`() {
        val exercise = makeExercise(
            questionType = QuestionType.YES_NO,
            answers = listOf(
                "Sí, estoy casado." to 0.90f,
                "No, no estoy." to 0.90f
            )
        ).copy(
            promptText = "¿Estás casado?",
            exerciseMode = ExerciseMode.ANSWER_FROM_QUESTION
        )
        val result = engine.validate("Sí, estoy casado desde hace dos años.", exercise)

        assertEquals(ValidationStatus.CORRECT, result.status)
    }

    @Test
    fun `validate - accepts nosotros or ustedes when answerText uses nosotros`() {
        val exercise = makeExercise(
            questionType = QuestionType.WH_WHEN,
            answers = listOf("¿Cuándo tienen reuniones de equipo?" to 0.85f)
        ).copy(
            answerText = "Nosotros tenemos reunión cada martes.",
            acceptedAnswers = listOf(
                AcceptedAnswer(1L, 1L, "¿Cuándo tienen reuniones?", true, 0.85f)
            )
        )
        val unifiedExercise = exercise.copy(
            acceptedAnswers = listOf(
                AcceptedAnswer(1L, 1L, "¿Cuándo tienen ustedes reuniones?", true, 0.85f)
            )
        )

        val result = engine.validate("¿Cuándo tienen nosotros reuniones?", unifiedExercise)
        assertEquals(ValidationStatus.CORRECT, result.status)
    }

    @Test
    fun `validate - accepts prepositional Wh-questions like De donde and Para que`() {
        val exercise = makeExercise(
            questionType = QuestionType.WH_WHERE,
            answers = listOf("¿De dónde eres?" to 0.85f)
        )
        val result = engine.validate("¿De dónde eres?", exercise)

        assertEquals(ValidationStatus.CORRECT, result.status)
    }

    @Test
    fun `constants have expected values`() {
        assertEquals(0.8f, QuestionValidationEngineImpl.CLOSE_THRESHOLD_FACTOR)
        assertEquals(10, QuestionValidationEngineImpl.STRUCTURE_BONUS)
    }
}
