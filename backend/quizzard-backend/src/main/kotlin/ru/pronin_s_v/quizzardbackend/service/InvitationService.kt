package ru.pronin_s_v.quizzardbackend.service

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.pronin_s_v.quizzardbackend.domain.entity.Invitation
import ru.pronin_s_v.quizzardbackend.dto.invitation.InvitationResponse
import ru.pronin_s_v.quizzardbackend.exception.QuizNotFoundException
import ru.pronin_s_v.quizzardbackend.repository.InvitationRepository
import ru.pronin_s_v.quizzardbackend.repository.QuizRepository
import ru.pronin_s_v.quizzardbackend.repository.UserRepository
import java.util.UUID

@Service
class InvitationService(
    private val invitationRepository: InvitationRepository,
    private val quizRepository: QuizRepository,
    private val userRepository: UserRepository,
    @Value("\${app.invitation.base-url}") private val invitationBaseUrl: String,
) {

    @Transactional
    fun createForQuiz(quizId: Long): InvitationResponse {
        val owner = getCurrentUser()
        val quiz = quizRepository.findByIdAndOwnerId(quizId, owner.id!!)
            .orElseThrow { QuizNotFoundException(quizId) }

        val token = UUID.randomUUID().toString()
        val invitation = invitationRepository.save(
            Invitation(quiz = quiz, token = token),
        )

        return InvitationResponse(
            token = invitation.token,
            link = "$invitationBaseUrl/${invitation.token}",
            createdAt = invitation.createdAt.toString(),
        )
    }

    private fun getCurrentUser() =
        SecurityHelper.getCurrentUser(userRepository)
}
