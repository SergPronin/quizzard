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
import ru.pronin_s_v.quizzardbackend.dto.attempt.AttemptResultResponse
import ru.pronin_s_v.quizzardbackend.dto.invitation.InvitationPreviewResponse
import ru.pronin_s_v.quizzardbackend.dto.invitation.PublicQuizResponse
import ru.pronin_s_v.quizzardbackend.exception.GlobalExceptionHandler
import ru.pronin_s_v.quizzardbackend.service.PublicAttemptService

class PublicControllerTest {

    private lateinit var mockMvc: MockMvc
    private val publicAttemptService: PublicAttemptService = mock()

    @BeforeEach
    fun setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(PublicController(publicAttemptService))
            .setControllerAdvice(GlobalExceptionHandler())
            .build()
    }

    @Test
    fun `get invitation preview`() {
        whenever(publicAttemptService.getInvitationPreview("token-1")).thenReturn(
            InvitationPreviewResponse(
                token = "token-1",
                quiz = PublicQuizResponse(title = "Quiz", questions = emptyList()),
            ),
        )

        mockMvc.get("/api/public/invitations/token-1").andExpect {
            status { isOk() }
            jsonPath("$.token") { value("token-1") }
            jsonPath("$.quiz.title") { value("Quiz") }
        }
    }

    @Test
    fun `submit attempt returns result`() {
        whenever(publicAttemptService.submitAttempt(any(), any())).thenReturn(
            AttemptResultResponse(
                resultToken = "result-1",
                quizTitle = "Quiz",
                participantName = "Guest",
                participantEmail = null,
                correctCount = 1,
                totalCount = 1,
                completedAt = "2026-07-01T10:00:00",
                answers = emptyList(),
            ),
        )

        mockMvc.post("/api/public/invitations/token-1/submit") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"participantName":"Guest","answers":[{"questionId":1,"selectedOptionId":10}]}"""
        }.andExpect {
            status { isCreated() }
            jsonPath("$.resultToken") { value("result-1") }
        }
    }

    @Test
    fun `get result by token`() {
        whenever(publicAttemptService.getAttemptResult("result-1")).thenReturn(
            AttemptResultResponse(
                resultToken = "result-1",
                quizTitle = "Quiz",
                participantName = "Guest",
                participantEmail = null,
                correctCount = 2,
                totalCount = 3,
                completedAt = "2026-07-01T10:00:00",
                answers = emptyList(),
            ),
        )

        mockMvc.get("/api/public/results/result-1").andExpect {
            status { isOk() }
            jsonPath("$.correctCount") { value(2) }
        }
    }
}
