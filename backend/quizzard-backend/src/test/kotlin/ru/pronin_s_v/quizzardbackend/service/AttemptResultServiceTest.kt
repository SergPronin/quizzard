package ru.pronin_s_v.quizzardbackend.service

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.whenever
import ru.pronin_s_v.quizzardbackend.domain.entity.Attempt
import ru.pronin_s_v.quizzardbackend.domain.entity.Quiz
import ru.pronin_s_v.quizzardbackend.domain.entity.User
import ru.pronin_s_v.quizzardbackend.exception.AttemptNotFoundException
import ru.pronin_s_v.quizzardbackend.exception.QuizNotFoundException
import ru.pronin_s_v.quizzardbackend.repository.AttemptRepository
import ru.pronin_s_v.quizzardbackend.repository.QuizRepository
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class AttemptResultServiceTest {

    @Mock
    private lateinit var attemptRepository: AttemptRepository

    @Mock
    private lateinit var quizRepository: QuizRepository

    @Mock
    private lateinit var currentUserService: CurrentUserService

    @InjectMocks
    private lateinit var attemptResultService: AttemptResultService

    private val owner = User(id = 1L, email = "owner@test.com", passwordHash = "hash")

    @Test
    fun `getQuizStats calculates average score`() {
        whenever(currentUserService.getCurrentUser()).thenReturn(owner)
        whenever(quizRepository.findByIdAndOwnerId(1L, 1L)).thenReturn(Optional.of(Quiz(id = 1L, owner = owner, title = "Quiz")))
        whenever(attemptRepository.findAllByQuizIdOrderByCompletedAtDesc(1L)).thenReturn(
            listOf(
                Attempt(id = 1L, quiz = Quiz(id = 1L, owner = owner, title = "Q"), invitation = mockInvitation(), participantName = "A", correctCount = 2, totalCount = 2, resultToken = "t1"),
                Attempt(id = 2L, quiz = Quiz(id = 1L, owner = owner, title = "Q"), invitation = mockInvitation(), participantName = "B", correctCount = 1, totalCount = 2, resultToken = "t2"),
            ),
        )

        val stats = attemptResultService.getQuizStats(1L)

        assertEquals(2, stats.totalAttempts)
        assertEquals(75.0, stats.averageScorePercent)
    }

    @Test
    fun `getAttemptDetail throws when not owner`() {
        whenever(currentUserService.getCurrentUser()).thenReturn(owner)
        whenever(attemptRepository.findByIdAndQuizOwnerId(99L, 1L)).thenReturn(Optional.empty())

        assertThrows(AttemptNotFoundException::class.java) {
            attemptResultService.getAttemptDetail(99L)
        }
    }

    @Test
    fun `getQuizStats throws when quiz not found`() {
        whenever(currentUserService.getCurrentUser()).thenReturn(owner)
        whenever(quizRepository.findByIdAndOwnerId(99L, 1L)).thenReturn(Optional.empty())

        assertThrows(QuizNotFoundException::class.java) {
            attemptResultService.getQuizStats(99L)
        }
    }

    private fun mockInvitation() =
        ru.pronin_s_v.quizzardbackend.domain.entity.Invitation(
            id = 1L,
            quiz = Quiz(id = 1L, owner = owner, title = "Q"),
            token = "inv-token",
        )
}
