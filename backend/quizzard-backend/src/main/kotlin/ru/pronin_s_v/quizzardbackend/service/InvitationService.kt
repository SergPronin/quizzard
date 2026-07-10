package ru.pronin_s_v.quizzardbackend.service

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.pronin_s_v.quizzardbackend.domain.entity.Invitation
import ru.pronin_s_v.quizzardbackend.dto.invitation.CreateInvitationRequest
import ru.pronin_s_v.quizzardbackend.dto.invitation.InvitationResponse
import ru.pronin_s_v.quizzardbackend.exception.QuizNotFoundException
import ru.pronin_s_v.quizzardbackend.repository.InvitationRepository
import ru.pronin_s_v.quizzardbackend.repository.QuizRepository
import java.util.UUID

@Service
class InvitationService(
    private val invitationRepository: InvitationRepository,
    private val quizRepository: QuizRepository,
    private val currentUserService: CurrentUserService,
    private val emailService: EmailService,
    @Value("\${app.invitation.base-url}") private val invitationBaseUrl: String,
) {

    @Transactional
    fun createForQuiz(quizId: Long, request: CreateInvitationRequest? = null): InvitationResponse {
        val owner = getCurrentUser()
        val quiz = quizRepository.findByIdAndOwnerId(quizId, owner.id!!)
            .orElseThrow { QuizNotFoundException(quizId) }

        val token = UUID.randomUUID().toString()
        val invitation = invitationRepository.save(
            Invitation(quiz = quiz, token = token),
        )

        val link = "$invitationBaseUrl/${invitation.token}"
        val recipientEmail = request?.recipientEmail?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }
        val emailSent = recipientEmail?.let { email ->
            emailService.sendInvitation(email, quiz.title, link)
            true
        } ?: false

        return InvitationResponse(
            token = invitation.token,
            link = link,
            createdAt = invitation.createdAt.toString(),
            emailSent = emailSent,
        )
    }

    private fun getCurrentUser() = currentUserService.getCurrentUser()
}
