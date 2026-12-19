package com.spanishlearning.app.data.api

import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldStartWith
import kotlinx.coroutines.test.runTest

/**
 * Testes para FreeDictionaryApi usando respostas HTTP simuladas determinísticas.
 */
class FreeDictionaryApiTest : DescribeSpec({

    val fixtures = mapOf(
        "hola" to """
            [
              {
                "word": "hola",
                "phonetic": "/ˈo.la/",
                "phonetics": [
                  {
                    "text": "/ˈo.la/",
                    "audio": "//example.com/audio/es/hola.mp3"
                  }
                ],
                "meanings": [
                  {
                    "partOfSpeech": "interjection",
                    "definitions": [
                      { "definition": "Saludo común en español." }
                    ]
                  }
                ]
              }
            ]
        """.trimIndent(),
        "libro" to """
            [
              {
                "word": "libro",
                "phonetic": "/ˈli.βɾo/",
                "phonetics": [],
                "meanings": [
                  {
                    "partOfSpeech": "noun",
                    "definitions": [
                      { "definition": "Conjunto de hojas impresas encuadernadas." }
                    ]
                  }
                ]
              }
            ]
        """.trimIndent(),
        "correr" to """
            [
              {
                "word": "correr",
                "phonetic": "/koˈreɾ/",
                "phonetics": [],
                "meanings": [
                  {
                    "partOfSpeech": "verb",
                    "definitions": [
                      { "definition": "Desplazarse rápidamente." }
                    ]
                  }
                ]
              }
            ]
        """.trimIndent()
    )

    val api = FreeDictionaryApi(
        baseUrl = "https://mock.dictionaryapi.local/api/v2/entries/es",
        httpGet = { requestUrl ->
            val word = requestUrl.substringAfterLast("/")
            val body = fixtures[word]
            if (body != null) 200 to body else 404 to """{"title":"No Definitions Found"}"""
        }
    )

    describe("getWordInfo") {

        it("deve retornar informações para palavras comuns em espanhol") {
            runTest {
                val result = api.getWordInfo("hola")

                result.shouldNotBeNull()
                result.word shouldBe "hola"
            }
        }

        it("deve retornar null para palavras inexistentes") {
            runTest {
                val result = api.getWordInfo("xyznotaword123")

                result.shouldBeNull()
            }
        }

        it("deve retornar null para strings vazias") {
            runTest {
                val result = api.getWordInfo("")

                result.shouldBeNull()
            }
        }

        it("deve retornar null para strings com apenas espaços") {
            runTest {
                val result = api.getWordInfo("   ")

                result.shouldBeNull()
            }
        }

        it("deve lidar com palavras com caracteres especiais") {
            runTest {
                val result = api.getWordInfo("hola!")

                result.shouldNotBeNull()
                result.word shouldBe "hola"
            }
        }

        it("deve retornar definição") {
            runTest {
                val result = api.getWordInfo("libro")

                result.shouldNotBeNull()
                result.definition.shouldNotBeNull()
            }
        }

        it("deve retornar part of speech") {
            runTest {
                val result = api.getWordInfo("correr")

                result.shouldNotBeNull()
                result.partOfSpeech.shouldNotBeNull()
            }
        }

        it("deve ser case-insensitive") {
            runTest {
                val lowercase = api.getWordInfo("hola")
                val uppercase = api.getWordInfo("HOLA")
                val mixed = api.getWordInfo("HoLa")

                lowercase.shouldNotBeNull()
                uppercase.shouldNotBeNull()
                mixed.shouldNotBeNull()

                lowercase.word shouldBe uppercase.word
                lowercase.word shouldBe mixed.word
            }
        }
    }

    describe("URL normalization") {

        it("deve normalizar URLs que começam com //") {
            runTest {
                val result = api.getWordInfo("hola")

                result?.audioUrl.shouldNotBeNull()
                result?.audioUrl!! shouldStartWith "https://"
            }
        }
    }
})
