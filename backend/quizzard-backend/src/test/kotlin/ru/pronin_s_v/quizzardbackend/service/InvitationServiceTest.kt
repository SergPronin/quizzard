package ru.pronin_s_v.quizzardbackend.service

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import ru.pronin_s_v.quizzardbackend.domain.entity.Invitation
import ru.pronin_s_v.quizzardbackend.domain.entity.Quiz
import ru.pronin_s_v.quizzardbackend.domain.entity.User
import ru.pronin_s_v.quizzardbackend.dto.invitation.CreateInvitationRequest
import ru.pronin_s_v.quizzardbackend.exception.QuizNotFoundException
import ru.pronin_s_v.quizzardbackend.repository.InvitationRepository
import ru.pronin_s_v.quizzardbackend.repository.QuizRepository
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class InvitationServiceTest {

    @Mock
    private lateinit var invitationRepository: InvitationRepository

    @Mock
    private lateinit var quizRepository: QuizRepository

    @Mock
    private lateinit var currentUserService: CurrentUserService

    @Mock
    private lateinit var emailService: EmailService

    private lateinit var invitationService: InvitationService

    private val owner = User(id = 1L, email = "owner@test.com", passwordHash = "hash")

    @BeforeEach
    fun setUp() {
        invitationService = InvitationService(
            invitationRepository,
            quizRepository,
            currentUserService,
            emailService,
            "http://localhost:5173/take",
        )
    }

    @Test
    fun `createForQuiz returns link with token`() {
        val quiz = Quiz(id = 10L, owner = owner, title = "Quiz")
        whenever(currentUserService.getCurrentUser()).thenReturn(owner)
        whenever(quizRepository.findByIdAndOwnerId(10L, 1L)).thenReturn(Optional.of(quiz))
        whenever(invitationRepository.save(any())).thenAnswer { invocation ->
            val source = invocation.getArgument<Invitation>(0)
            Invitation(id = 5L, quiz = source.quiz, token = source.token)
        }

        val response = invitationService.createForQuiz(10L)

        assertEquals("http://localhost:5173/take/${response.token}", response.link)
        assertEquals(false, response.emailSent)
        verify(invitationRepository).save(any())
        verify(emailService, never()).sendInvitation(any(), any(), any())
    }

    @Test
    fun `createForQuiz sends email when recipient provided`() {
        val quiz = Quiz(id = 10L, owner = owner, title = "Kotlin Quiz")
        whenever(currentUserService.getCurrentUser()).thenReturn(owner)
        whenever(quizRepository.findByIdAndOwnerId(10L, 1L)).thenReturn(Optional.of(quiz))
        whenever(invitationRepository.save(any())).thenAnswer { invocation ->
            val source = invocation.getArgument<Invitation>(0)
            Invitation(id = 5L, quiz = source.quiz, token = source.token)
        }

        val response = invitationService.createForQuiz(
            10L,
            CreateInvitationRequest(recipientEmail = "guest@test.com"),
        )

        assertEquals(true, response.emailSent)
        verify(emailService).sendInvitation(
            eq("guest@test.com"),
            eq("Kotlin Quiz"),
            eq("http://localhost:5173/take/${response.token}"),
        )
    }

    @Test
    fun `createForQuiz throws when quiz not owned`() {
        whenever(currentUserService.getCurrentUser()).thenReturn(owner)
        whenever(quizRepository.findByIdAndOwnerId(99L, 1L)).thenReturn(Optional.empty())

        assertThrows(QuizNotFoundException::class.java) {
            invitationService.createForQuiz(99L)
        }
    }
}
