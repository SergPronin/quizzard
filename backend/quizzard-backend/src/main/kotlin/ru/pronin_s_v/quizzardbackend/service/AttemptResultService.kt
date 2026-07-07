package ru.pronin_s_v.quizzardbackend.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.pronin_s_v.quizzardbackend.domain.entity.Attempt
import ru.pronin_s_v.quizzardbackend.dto.attempt.AttemptAnswerResultResponse
import ru.pronin_s_v.quizzardbackend.dto.attempt.AttemptDetailResponse
import ru.pronin_s_v.quizzardbackend.dto.attempt.AttemptSummaryResponse
import ru.pronin_s_v.quizzardbackend.dto.attempt.QuizStatsResponse
import ru.pronin_s_v.quizzardbackend.exception.AttemptNotFoundException
import ru.pronin_s_v.quizzardbackend.exception.QuizNotFoundException
import ru.pronin_s_v.quizzardbackend.repository.AttemptRepository
import ru.pronin_s_v.quizzardbackend.repository.QuizRepository
import kotlin.math.roundToInt

@Service
class AttemptResultService(
    private val attemptRepository: AttemptRepository,
    private val quizRepository: QuizRepository,
    private val currentUserService: CurrentUserService,
) {

    @Transactional(readOnly = true)
    fun getQuizStats(quizId: Long): QuizStatsResponse {
        val quiz = findOwnedQuiz(quizId)
        val attempts = attemptRepository.findAllByQuizIdOrderByCompletedAtDesc(quizId)
        val average = if (attempts.isEmpty()) {
            0.0
        } else {
            val sumPercent = attempts.sumOf { attempt ->
                attempt.correctCount.toDouble() / attempt.totalCount * 100
            }
            (sumPercent / attempts.size * 10).roundToInt() / 10.0
        }
        return QuizStatsResponse(
            quizId = quiz.id!!,
            title = quiz.title,
            totalAttempts = attempts.size,
            averageScorePercent = average,
        )
    }

    @Transactional(readOnly = true)
    fun getAttemptsForQuiz(quizId: Long): List<AttemptSummaryResponse> {
        findOwnedQuiz(quizId)
        return attemptRepository.findAllByQuizIdOrderByCompletedAtDesc(quizId)
            .map { it.toSummary() }
    }

    @Transactional(readOnly = true)
    fun getAttemptDetail(attemptId: Long): AttemptDetailResponse {
        val ownerId = currentUserService.getCurrentUser().id!!
        val attempt = attemptRepository.findByIdAndQuizOwnerId(attemptId, ownerId)
            .orElseThrow { AttemptNotFoundException(attemptId) }
        return attempt.toDetail()
    }

    private fun findOwnedQuiz(quizId: Long) =
        quizRepository.findByIdAndOwnerId(quizId, currentUserService.getCurrentUser().id!!)
            .orElseThrow { QuizNotFoundException(quizId) }

    private fun Attempt.toSummary() = AttemptSummaryResponse(
        attemptId = id!!,
        participantName = participantName,
        participantEmail = participantEmail,
        correctCount = correctCount,
        totalCount = totalCount,
        completedAt = completedAt.toString(),
    )

    private fun Attempt.toDetail() = AttemptDetailResponse(
        attemptId = id!!,
        quizId = quiz.id!!,
        quizTitle = quiz.title,
        participantName = participantName,
        participantEmail = participantEmail,
        correctCount = correctCount,
        totalCount = totalCount,
        completedAt = completedAt.toString(),
        answers = toAnswerResults(),
    )

    private fun Attempt.toAnswerResults(): List<AttemptAnswerResultResponse> =
        answers.map { attemptAnswer ->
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
        }
}
