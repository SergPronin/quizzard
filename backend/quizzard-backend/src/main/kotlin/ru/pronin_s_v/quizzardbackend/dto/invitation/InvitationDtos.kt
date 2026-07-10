package ru.pronin_s_v.quizzardbackend.dto.invitation

data class CreateInvitationRequest(
    @field:jakarta.validation.constraints.Email(message = "Некорректный email")
    val recipientEmail: String? = null,
)

data class InvitationResponse(
    val token: String,
    val link: String,
    val createdAt: String,
    val emailSent: Boolean = false,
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
