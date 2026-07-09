package ru.pronin_s_v.quizzardbackend.service

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import ru.pronin_s_v.quizzardbackend.domain.entity.AnswerOption
import ru.pronin_s_v.quizzardbackend.domain.entity.Question
import ru.pronin_s_v.quizzardbackend.domain.entity.Quiz
import ru.pronin_s_v.quizzardbackend.domain.entity.User
import ru.pronin_s_v.quizzardbackend.dto.quiz.AnswerOptionRequest
import ru.pronin_s_v.quizzardbackend.dto.quiz.CreateQuizRequest
import ru.pronin_s_v.quizzardbackend.dto.quiz.QuestionRequest
import ru.pronin_s_v.quizzardbackend.exception.InvalidQuizStructureException
import ru.pronin_s_v.quizzardbackend.exception.QuizNotFoundException
import ru.pronin_s_v.quizzardbackend.repository.QuizRepository
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class QuizServiceTest {

    @Mock
    private lateinit var quizRepository: QuizRepository

    @Mock
    private lateinit var currentUserService: CurrentUserService

    @InjectMocks
    private lateinit var quizService: QuizService

    private val owner = User(id = 1L, email = "owner@test.com", passwordHash = "hash")

    @AfterEach
    fun tearDown() {
        SecurityContextHolder.clearContext()
    }

    @Test
    fun `create saves quiz with questions`() {
        loginAs(owner.email)
        whenever(currentUserService.getCurrentUser()).thenReturn(owner)
        whenever(quizRepository.save(any())).thenAnswer { invocation ->
            val source = invocation.getArgument<Quiz>(0)
            val savedQuiz = Quiz(
                id = 10L,
                owner = source.owner,
                title = source.title,
                createdAt = source.createdAt,
                updatedAt = source.updatedAt,
            )
            val sourceQuestion = source.questions.first()
            val savedQuestion = Question(
                id = 100L,
                quiz = savedQuiz,
                text = sourceQuestion.text,
                sortOrder = sourceQuestion.sortOrder,
            )
            sourceQuestion.answerOptions.forEachIndexed { index, option ->
                savedQuestion.answerOptions.add(
                    AnswerOption(
                        id = (200L + index),
                        question = savedQuestion,
                        text = option.text,
                        isCorrect = option.isCorrect,
                        sortOrder = option.sortOrder,
                    ),
                )
            }
            savedQuiz.questions.add(savedQuestion)
            savedQuiz
        }

        val response = quizService.create(sampleCreateRequest())

        assertEquals(10L, response.id)
        assertEquals("Kotlin basics", response.title)
        assertEquals(1, response.questions.size)
        assertEquals(2, response.questions[0].options.size)
        verify(quizRepository).save(any())
    }

    @Test
    fun `create throws when question has less than two options`() {
        val request = CreateQuizRequest(
            title = "Bad quiz",
            questions = listOf(
                QuestionRequest(
                    text = "Question?",
                    options = listOf(AnswerOptionRequest(text = "Only one", isCorrect = true)),
                ),
            ),
        )

        assertThrows(InvalidQuizStructureException::class.java) {
            quizService.create(request)
        }
    }

    @Test
    fun `create throws when question has no correct answer`() {
        val request = CreateQuizRequest(
            title = "Bad quiz",
            questions = listOf(
                QuestionRequest(
                    text = "Question?",
                    options = listOf(
                        AnswerOptionRequest(text = "A", isCorrect = false),
                        AnswerOptionRequest(text = "B", isCorrect = false),
                    ),
                ),
            ),
        )

        assertThrows(InvalidQuizStructureException::class.java) {
            quizService.create(request)
        }
    }

    @Test
    fun `getById throws when quiz not found for owner`() {
        loginAs(owner.email)
        whenever(currentUserService.getCurrentUser()).thenReturn(owner)
        whenever(quizRepository.findByIdAndOwnerId(99L, 1L)).thenReturn(Optional.empty())

        assertThrows(QuizNotFoundException::class.java) {
            quizService.getByIdForCurrentUser(99L)
        }
    }

    private fun sampleCreateRequest() = CreateQuizRequest(
        title = "Kotlin basics",
        questions = listOf(
            QuestionRequest(
                text = "What is val?",
                options = listOf(
                    AnswerOptionRequest(text = "Mutable variable", isCorrect = false),
                    AnswerOptionRequest(text = "Read-only variable", isCorrect = true),
                ),
            ),
        ),
    )

    private fun loginAs(email: String) {
        SecurityContextHolder.getContext().authentication =
            UsernamePasswordAuthenticationToken(email, null, emptyList())
    }
}
