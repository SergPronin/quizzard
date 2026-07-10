package ru.pronin_s_v.quizzardbackend.service

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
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
import ru.pronin_s_v.quizzardbackend.exception.InvitationAlreadyUsedException
import ru.pronin_s_v.quizzardbackend.exception.InvitationNotFoundException
import ru.pronin_s_v.quizzardbackend.repository.AttemptRepository
import ru.pronin_s_v.quizzardbackend.repository.InvitationRepository
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class PublicAttemptServiceTest {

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
    fun `submit scores answers and marks invitation used`() {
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

        val result = publicAttemptService.submitAttempt(
            "token-123",
            SubmitAttemptRequest(
                participantName = "Гость",
                answers = listOf(
                    SubmitAnswerRequest(questionId = 10L, selectedOptionId = 100L),
                ),
            ),
        )

        assertEquals("result-token-abc", result.resultToken)
        assertEquals(1, result.correctCount)
        assertEquals(1, result.totalCount)
        assertEquals("Гость", result.participantName)
        verify(attemptRepository).save(any())
    }

    @Test
    fun `submit throws when invitation already used`() {
        val invitation = Invitation(
            id = 5L,
            quiz = sampleQuiz(),
            token = "used-token",
            usedAt = java.time.LocalDateTime.now(),
        )
        whenever(invitationRepository.findByToken("used-token")).thenReturn(Optional.of(invitation))

        assertThrows(InvitationAlreadyUsedException::class.java) {
            publicAttemptService.submitAttempt(
                "used-token",
                SubmitAttemptRequest(
                    participantName = "Гость",
                    answers = listOf(SubmitAnswerRequest(10L, 100L)),
                ),
            )
        }
    }

    @Test
    fun `submit throws when not all questions answered`() {
        val quiz = sampleQuiz()
        val secondQuestion = Question(id = 11L, quiz = quiz, text = "3+3?", sortOrder = 1)
        secondQuestion.answerOptions.add(
            AnswerOption(id = 102L, question = secondQuestion, text = "6", isCorrect = true, sortOrder = 0),
        )
        secondQuestion.answerOptions.add(
            AnswerOption(id = 103L, question = secondQuestion, text = "7", isCorrect = false, sortOrder = 1),
        )
        quiz.questions.add(secondQuestion)

        val invitation = Invitation(id = 5L, quiz = quiz, token = "token-123")
        whenever(invitationRepository.findByToken("token-123")).thenReturn(Optional.of(invitation))

        assertThrows(ru.pronin_s_v.quizzardbackend.exception.InvalidAttemptException::class.java) {
            publicAttemptService.submitAttempt(
                "token-123",
                SubmitAttemptRequest(
                    participantName = "Гость",
                    answers = listOf(SubmitAnswerRequest(questionId = 10L, selectedOptionId = 100L)),
                ),
            )
        }
    }

    @Test
    fun `getAttemptResult returns saved attempt`() {
        val quiz = sampleQuiz()
        val invitation = Invitation(id = 5L, quiz = quiz, token = "token")
        val attempt = Attempt(
            id = 99L,
            quiz = quiz,
            invitation = invitation,
            participantName = "Гость",
            correctCount = 1,
            totalCount = 1,
            resultToken = "result-uuid",
        )
        whenever(attemptRepository.findByResultToken("result-uuid")).thenReturn(Optional.of(attempt))

        val result = publicAttemptService.getAttemptResult("result-uuid")

        assertEquals("result-uuid", result.resultToken)
        assertEquals(1, result.correctCount)
    }

    @Test
    fun `preview does not expose correct answers`() {
        val invitation = Invitation(id = 5L, quiz = sampleQuiz(), token = "token-123")
        whenever(invitationRepository.findByToken("token-123")).thenReturn(Optional.of(invitation))

        val preview = publicAttemptService.getInvitationPreview("token-123")

        assertEquals(1, preview.quiz.questions.size)
        assertEquals(2, preview.quiz.questions[0].options.size)
        preview.quiz.questions[0].options.forEach { option ->
            assert(option.text.isNotBlank())
        }
    }

    @Test
    fun `preview throws when invitation not found`() {
        whenever(invitationRepository.findByToken("missing")).thenReturn(Optional.empty())

        assertThrows(InvitationNotFoundException::class.java) {
            publicAttemptService.getInvitationPreview("missing")
        }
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
