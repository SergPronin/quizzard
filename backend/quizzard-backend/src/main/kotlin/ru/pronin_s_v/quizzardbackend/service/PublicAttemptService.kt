package ru.pronin_s_v.quizzardbackend.service

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.pronin_s_v.quizzardbackend.domain.entity.Attempt
import ru.pronin_s_v.quizzardbackend.domain.entity.AttemptAnswer
import ru.pronin_s_v.quizzardbackend.domain.entity.Invitation
import ru.pronin_s_v.quizzardbackend.domain.entity.Question
import ru.pronin_s_v.quizzardbackend.domain.entity.Quiz
import ru.pronin_s_v.quizzardbackend.dto.attempt.AttemptAnswerResultResponse
import ru.pronin_s_v.quizzardbackend.dto.attempt.AttemptResultResponse
import ru.pronin_s_v.quizzardbackend.dto.attempt.SubmitAttemptRequest
import ru.pronin_s_v.quizzardbackend.dto.invitation.InvitationPreviewResponse
import ru.pronin_s_v.quizzardbackend.dto.invitation.PublicAnswerOptionResponse
import ru.pronin_s_v.quizzardbackend.dto.invitation.PublicQuestionResponse
import ru.pronin_s_v.quizzardbackend.dto.invitation.PublicQuizResponse
import ru.pronin_s_v.quizzardbackend.exception.InvalidAttemptException
import ru.pronin_s_v.quizzardbackend.exception.InvitationAlreadyUsedException
import ru.pronin_s_v.quizzardbackend.exception.InvitationNotFoundException
import ru.pronin_s_v.quizzardbackend.exception.ResultNotFoundException
import ru.pronin_s_v.quizzardbackend.repository.AttemptRepository
import ru.pronin_s_v.quizzardbackend.repository.InvitationRepository
import java.time.LocalDateTime

@Service
class PublicAttemptService(
    private val invitationRepository: InvitationRepository,
    private val attemptRepository: AttemptRepository,
    private val emailService: EmailService,
    @Value("\${app.invitation.result-base-url}") private val resultBaseUrl: String,
) {

    @Transactional(readOnly = true)
    fun getInvitationPreview(token: String): InvitationPreviewResponse {
        val invitation = findActiveInvitation(token)
        val quiz = invitation.quiz
        return InvitationPreviewResponse(
            token = invitation.token,
            quiz = quiz.toPublicResponse(),
        )
    }

    @Transactional
    fun submitAttempt(token: String, request: SubmitAttemptRequest): AttemptResultResponse {
        val invitation = findActiveInvitation(token)
        val quiz = invitation.quiz
        val questions = quiz.questions

        if (questions.isEmpty()) {
            throw InvalidAttemptException("Тест не содержит вопросов")
        }

        validateAnswers(questions, request)

        var correctCount = 0
        val attempt = Attempt(
            quiz = quiz,
            invitation = invitation,
            participantName = request.participantName.trim(),
            participantEmail = request.participantEmail?.trim()?.takeIf { it.isNotEmpty() },
            correctCount = 0,
            totalCount = questions.size,
        )

        val answersByQuestionId = request.answers.associateBy { it.questionId }

        questions.forEach { question ->
            val selectedOptionId = answersByQuestionId.getValue(question.id!!).selectedOptionId
            val selectedOption = question.answerOptions.first { it.id == selectedOptionId }
            val correctOption = question.answerOptions.first { it.isCorrect }
            val isCorrect = selectedOption.isCorrect

            if (isCorrect) {
                correctCount++
            }

            attempt.answers.add(
                AttemptAnswer(
                    attempt = attempt,
                    question = question,
                    selectedOption = selectedOption,
                    isCorrect = isCorrect,
                ),
            )
        }

        attempt.correctCount = correctCount
        invitation.usedAt = LocalDateTime.now()

        val savedAttempt = attemptRepository.save(attempt)
        request.participantEmail?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }?.let { email ->
            emailService.sendResult(
                to = email,
                quizTitle = quiz.title,
                correctCount = correctCount,
                totalCount = questions.size,
                resultLink = "$resultBaseUrl/${savedAttempt.resultToken}",
            )
        }
        return savedAttempt.toResultResponse()
    }

    @Transactional(readOnly = true)
    fun getAttemptResult(resultToken: String): AttemptResultResponse {
        val attempt = attemptRepository.findByResultToken(resultToken)
            .orElseThrow { ResultNotFoundException() }
        return attempt.toResultResponse()
    }

    private fun findActiveInvitation(token: String): Invitation {
        val invitation = invitationRepository.findByToken(token)
            .orElseThrow { InvitationNotFoundException(token) }

        if (invitation.isUsed) {
            throw InvitationAlreadyUsedException()
        }

        return invitation
    }

    private fun validateAnswers(questions: List<Question>, request: SubmitAttemptRequest) {
        if (request.answers.size != questions.size) {
            throw InvalidAttemptException("Нужно ответить на все вопросы теста")
        }

        val questionIds = questions.map { it.id!! }.toSet()
        val submittedQuestionIds = request.answers.map { it.questionId }

        if (submittedQuestionIds.toSet().size != submittedQuestionIds.size) {
            throw InvalidAttemptException("Нельзя отвечать на один вопрос дважды")
        }

        if (submittedQuestionIds.toSet() != questionIds) {
            throw InvalidAttemptException("Переданы ответы на неизвестные вопросы")
        }

        request.answers.forEach { answer ->
            val question = questions.first { it.id == answer.questionId }
            val optionBelongsToQuestion = question.answerOptions.any { it.id == answer.selectedOptionId }
            if (!optionBelongsToQuestion) {
                throw InvalidAttemptException(
                    "Вариант ответа ${answer.selectedOptionId} не относится к вопросу ${answer.questionId}",
                )
            }
        }
    }

    private fun Quiz.toPublicResponse() = PublicQuizResponse(
        title = title,
        questions = questions.map { question ->
            PublicQuestionResponse(
                id = question.id!!,
                text = question.text,
                sortOrder = question.sortOrder,
                options = question.answerOptions.map { option ->
                    PublicAnswerOptionResponse(
                        id = option.id!!,
                        text = option.text,
                        sortOrder = option.sortOrder,
                    )
                },
            )
        },
    )

    private fun Attempt.toResultResponse(): AttemptResultResponse {
        val quiz = this.quiz
        return AttemptResultResponse(
            resultToken = resultToken,
            quizTitle = quiz.title,
            participantName = participantName,
            participantEmail = participantEmail,
            correctCount = correctCount,
            totalCount = totalCount,
            completedAt = completedAt.toString(),
            answers = answers.map { attemptAnswer ->
                val question = attemptAnswer.question
                val correctOption = question.answerOptions.first { it.isCorrect }
                AttemptAnswerResultResponse(
                    questionId = question.id!!,
                    questionText = question.text,
                    selectedOptionId = attemptAnswer.selectedOption.id!!,
                    selectedOptionText = attemptAnswer.selectedOption.text,
                    correctOptionId = correctOption.id!!,
                    correctOptionText = correctOption.text,
                    isCorrect = attemptAnswer.isCorrect,
                )
            },
        )
    }
}
