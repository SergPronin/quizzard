package ru.pronin_s_v.quizzardbackend.dto.attempt

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty

data class SubmitAnswerRequest(
    val questionId: Long,
    val selectedOptionId: Long,
)

data class SubmitAttemptRequest(
    @field:NotBlank(message = "Имя участника обязательно")
    val participantName: String,

    val participantEmail: String? = null,

    @field:NotEmpty(message = "Нужно ответить хотя бы на один вопрос")
    @field:Valid
    val answers: List<SubmitAnswerRequest>,
)

data class AttemptAnswerResultResponse(
    val questionId: Long,
    val questionText: String,
    val selectedOptionId: Long,
    val selectedOptionText: String,
    val correctOptionId: Long,
    val correctOptionText: String,
    val isCorrect: Boolean,
)

data class AttemptResultResponse(
    val resultToken: String,
    val quizTitle: String,
    val participantName: String,
    val participantEmail: String?,
    val correctCount: Int,
    val totalCount: Int,
    val completedAt: String,
    val answers: List<AttemptAnswerResultResponse>,
)

data class AttemptDetailResponse(
    val attemptId: Long,
    val quizId: Long,
    val quizTitle: String,
    val participantName: String,
    val participantEmail: String?,
    val correctCount: Int,
    val totalCount: Int,
    val completedAt: String,
    val answers: List<AttemptAnswerResultResponse>,
)

data class AttemptSummaryResponse(
    val attemptId: Long,
    val participantName: String,
    val participantEmail: String?,
    val correctCount: Int,
    val totalCount: Int,
    val completedAt: String,
)

data class QuizStatsResponse(
    val quizId: Long,
    val title: String,
    val totalAttempts: Int,
    val averageScorePercent: Double,
)
