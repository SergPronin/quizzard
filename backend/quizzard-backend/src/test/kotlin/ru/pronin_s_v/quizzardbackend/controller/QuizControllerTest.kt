package ru.pronin_s_v.quizzardbackend.controller

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import ru.pronin_s_v.quizzardbackend.dto.quiz.QuizResponse
import ru.pronin_s_v.quizzardbackend.dto.quiz.QuizSummaryResponse
import ru.pronin_s_v.quizzardbackend.exception.GlobalExceptionHandler
import ru.pronin_s_v.quizzardbackend.service.AttemptResultService
import ru.pronin_s_v.quizzardbackend.service.QuizService

class QuizControllerTest {

    private lateinit var mockMvc: MockMvc
    private val quizService: QuizService = mock()
    private val attemptResultService: AttemptResultService = mock()

    @BeforeEach
    fun setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(QuizController(quizService, attemptResultService))
            .setControllerAdvice(GlobalExceptionHandler())
            .build()
    }

    @Test
    fun `getAll returns quiz list`() {
        whenever(quizService.getAllForCurrentUser()).thenReturn(
            listOf(
                QuizSummaryResponse(
                    id = 1L,
                    title = "Kotlin",
                    createdAt = "2026-07-01",
                    updatedAt = "2026-07-01",
                    questionCount = 2,
                ),
            ),
        )

        mockMvc.get("/api/quizzes").andExpect {
            status { isOk() }
            jsonPath("$[0].title") { value("Kotlin") }
        }
    }

    @Test
    fun `create quiz returns 201`() {
        whenever(quizService.create(any())).thenReturn(
            QuizResponse(
                id = 1L,
                title = "New Quiz",
                createdAt = "2026-07-01",
                updatedAt = "2026-07-01",
                questions = emptyList(),
            ),
        )

        mockMvc.post("/api/quizzes") {
            contentType = MediaType.APPLICATION_JSON
            content = """
                {
                  "title": "New Quiz",
                  "questions": [{
                    "text": "Q?",
                    "options": [
                      {"text": "A", "isCorrect": true},
                      {"text": "B", "isCorrect": false}
                    ]
                  }]
                }
            """.trimIndent()
        }.andExpect {
            status { isCreated() }
            jsonPath("$.title") { value("New Quiz") }
        }
    }
}
