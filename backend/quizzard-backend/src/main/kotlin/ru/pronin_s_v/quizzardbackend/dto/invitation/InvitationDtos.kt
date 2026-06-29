package ru.pronin_s_v.quizzardbackend.dto.invitation

data class InvitationResponse(
    val token: String,
    val link: String,
    val createdAt: String,
)

data class PublicAnswerOptionResponse(
    val id: Long,
    val text: String,
    val sortOrder: Int,
)

data class PublicQuestionResponse(
    val id: Long,
    val text: String,
    val sortOrder: Int,
    val options: List<PublicAnswerOptionResponse>,
)

data class PublicQuizResponse(
    val title: String,
    val questions: List<PublicQuestionResponse>,
)

data class InvitationPreviewResponse(
    val token: String,
    val quiz: PublicQuizResponse,
)
