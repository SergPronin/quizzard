package ru.pronin_s_v.quizzardbackend.dto.quiz

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.Size

data class AnswerOptionRequest(
    @field:NotBlank(message = "Текст варианта ответа обязателен")
    val text: String,

    val isCorrect: Boolean = false,
)

data class QuestionRequest(
    @field:NotBlank(message = "Текст вопроса обязателен")
    val text: String,

    @field:NotEmpty(message = "У вопроса должен быть хотя бы один вариант ответа")
    @field:Valid
    val options: List<AnswerOptionRequest>,
)

data class CreateQuizRequest(
    @field:NotBlank(message = "Название теста обязательно")
    @field:Size(max = 255, message = "Название не должно превышать 255 символов")
    val title: String,

    @field:NotEmpty(message = "Тест должен содержать хотя бы один вопрос")
    @field:Valid
    val questions: List<QuestionRequest>,
)

data class UpdateQuizRequest(
    @field:NotBlank(message = "Название теста обязательно")
    @field:Size(max = 255, message = "Название не должно превышать 255 символов")
    val title: String,

    @field:NotEmpty(message = "Тест должен содержать хотя бы один вопрос")
    @field:Valid
    val questions: List<QuestionRequest>,
)

data class AnswerOptionResponse(
    val id: Long,
    val text: String,
    val isCorrect: Boolean,
    val sortOrder: Int,
)

data class QuestionResponse(
    val id: Long,
    val text: String,
    val sortOrder: Int,
    val options: List<AnswerOptionResponse>,
)

data class QuizResponse(
    val id: Long,
    val title: String,
    val createdAt: String,
    val updatedAt: String,
    val questions: List<QuestionResponse>,
)

data class QuizSummaryResponse(
    val id: Long,
    val title: String,
    val createdAt: String,
    val updatedAt: String,
    val questionCount: Int,
)
