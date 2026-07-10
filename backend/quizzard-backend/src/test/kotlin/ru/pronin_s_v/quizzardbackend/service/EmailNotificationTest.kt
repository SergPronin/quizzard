package ru.pronin_s_v.quizzardbackend.service

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import ru.pronin_s_v.quizzardbackend.domain.entity.AnswerOption
import ru.pronin_s_v.quizzardbackend.domain.entity.Attempt
import ru.pronin_s_v.quizzardbackend.domain.entity.Invitation
import ru.pronin_s_v.quizzardbackend.domain.entity.Question
import ru.pronin_s_v.quizzardbackend.domain.entity.Quiz
import ru.pronin_s_v.quizzardbackend.domain.entity.User
import ru.pronin_s_v.quizzardbackend.dto.attempt.SubmitAnswerRequest
import ru.pronin_s_v.quizzardbackend.dto.attempt.SubmitAttemptRequest
import ru.pronin_s_v.quizzardbackend.repository.AttemptRepository
import ru.pronin_s_v.quizzardbackend.repository.InvitationRepository
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class EmailNotificationTest {

    @Mock
    private lateinit var invitationRepository: InvitationRepository

    @Mock
    private lateinit var attemptRepository: AttemptRepository

    @Mock
    private lateinit var emailService: EmailService

    private lateinit var publicAttemptService: PublicAttemptService

    private val owner = User(id = 1L, email = "owner@test.com", passwordHash = "hash")

    @BeforeEach
    fun setUp() {
        publicAttemptService = PublicAttemptService(
            invitationRepository,
            attemptRepository,
            emailService,
            "http://localhost:5173/result",
        )
    }

    @Test
    fun `submit sends result email when participant email provided`() {
        val quiz = sampleQuiz()
        val invitation = Invitation(id = 5L, quiz = quiz, token = "token-123")
        whenever(invitationRepository.findByToken("token-123")).thenReturn(Optional.of(invitation))
        whenever(attemptRepository.save(any())).thenAnswer { invocation ->
            invocation.getArgument<Attempt>(0).let { attempt ->
                Attempt(
                    id = 99L,
                    quiz = attempt.quiz,
                    invitation = attempt.invitation,
                    participantName = attempt.participantName,
                    participantEmail = attempt.participantEmail,
                    correctCount = attempt.correctCount,
                    totalCount = attempt.totalCount,
                    resultToken = "result-token-abc",
                    answers = attempt.answers,
                )
            }
        }

        publicAttemptService.submitAttempt(
            "token-123",
            SubmitAttemptRequest(
                participantName = "Гость",
                participantEmail = "guest@test.com",
                answers = listOf(SubmitAnswerRequest(questionId = 10L, selectedOptionId = 100L)),
            ),
        )

        verify(emailService).sendResult(
            eq("guest@test.com"),
            eq("Quiz"),
            eq(1),
            eq(1),
            eq("http://localhost:5173/result/result-token-abc"),
        )
    }

    private fun sampleQuiz(): Quiz {
        val quiz = Quiz(id = 1L, owner = owner, title = "Quiz")
        val question = Question(id = 10L, quiz = quiz, text = "2+2?", sortOrder = 0)
        question.answerOptions.add(
            AnswerOption(id = 100L, question = question, text = "4", isCorrect = true, sortOrder = 0),
        )
        question.answerOptions.add(
            AnswerOption(id = 101L, question = question, text = "5", isCorrect = false, sortOrder = 1),
        )
        quiz.questions.add(question)
        return quiz
    }
}
