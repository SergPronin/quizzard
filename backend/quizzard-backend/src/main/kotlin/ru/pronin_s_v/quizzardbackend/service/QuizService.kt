package ru.pronin_s_v.quizzardbackend.service

import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.pronin_s_v.quizzardbackend.domain.entity.AnswerOption
import ru.pronin_s_v.quizzardbackend.domain.entity.Question
import ru.pronin_s_v.quizzardbackend.domain.entity.Quiz
import ru.pronin_s_v.quizzardbackend.domain.entity.User
import ru.pronin_s_v.quizzardbackend.dto.quiz.AnswerOptionResponse
import ru.pronin_s_v.quizzardbackend.dto.quiz.CreateQuizRequest
import ru.pronin_s_v.quizzardbackend.dto.quiz.QuestionRequest
import ru.pronin_s_v.quizzardbackend.dto.quiz.QuestionResponse
import ru.pronin_s_v.quizzardbackend.dto.quiz.QuizResponse
import ru.pronin_s_v.quizzardbackend.dto.quiz.QuizSummaryResponse
import ru.pronin_s_v.quizzardbackend.dto.quiz.UpdateQuizRequest
import ru.pronin_s_v.quizzardbackend.exception.InvalidQuizStructureException
import ru.pronin_s_v.quizzardbackend.exception.QuizNotFoundException
import ru.pronin_s_v.quizzardbackend.repository.QuizRepository
import ru.pronin_s_v.quizzardbackend.repository.UserRepository
import java.time.LocalDateTime

@Service
class QuizService(
    private val quizRepository: QuizRepository,
    private val userRepository: UserRepository,
) {

    @Transactional(readOnly = true)
    fun getAllForCurrentUser(): List<QuizSummaryResponse> =
        getCurrentUser().let { owner ->
            quizRepository.findAllByOwnerIdOrderByUpdatedAtDesc(owner.id!!)
                .map { it.toSummary() }
        }

    @Transactional(readOnly = true)
    fun getByIdForCurrentUser(id: Long): QuizResponse =
        findOwnedQuiz(id).toResponse()

    @Transactional
    fun create(request: CreateQuizRequest): QuizResponse {
        validateQuizStructure(request.questions)
        val owner = getCurrentUser()
        val quiz = Quiz(owner = owner, title = request.title.trim())
        applyQuestions(quiz, request.questions)
        return quizRepository.save(quiz).toResponse()
    }

    @Transactional
    fun update(id: Long, request: UpdateQuizRequest): QuizResponse {
        validateQuizStructure(request.questions)
        val quiz = findOwnedQuiz(id)
        quiz.title = request.title.trim()
        quiz.updatedAt = LocalDateTime.now()
        quiz.questions.clear()
        applyQuestions(quiz, request.questions)
        return quizRepository.save(quiz).toResponse()
    }

    @Transactional
    fun delete(id: Long) {
        val quiz = findOwnedQuiz(id)
        quizRepository.delete(quiz)
    }

    private fun findOwnedQuiz(id: Long): Quiz {
        val ownerId = getCurrentUser().id!!
        return quizRepository.findByIdAndOwnerId(id, ownerId)
            .orElseThrow { QuizNotFoundException(id) }
    }

    private fun getCurrentUser(): User {
        val email = SecurityContextHolder.getContext().authentication?.name
            ?: throw InvalidQuizStructureException("Пользователь не авторизован")
        return userRepository.findByEmail(email)
            .orElseThrow { InvalidQuizStructureException("Пользователь не найден") }
    }

    private fun validateQuizStructure(questions: List<QuestionRequest>) {
        questions.forEachIndexed { index, question ->
            if (question.options.size < 2) {
                throw InvalidQuizStructureException(
                    "Вопрос ${index + 1}: нужно минимум 2 варианта ответа",
                )
            }
            val correctCount = question.options.count { it.isCorrect }
            if (correctCount != 1) {
                throw InvalidQuizStructureException(
                    "Вопрос ${index + 1}: должен быть ровно один правильный ответ",
                )
            }
        }
    }

    private fun applyQuestions(quiz: Quiz, questions: List<QuestionRequest>) {
        questions.forEachIndexed { questionIndex, questionDto ->
            val question = Question(
                quiz = quiz,
                text = questionDto.text.trim(),
                sortOrder = questionIndex,
            )
            questionDto.options.forEachIndexed { optionIndex, optionDto ->
                question.answerOptions.add(
                    AnswerOption(
                        question = question,
                        text = optionDto.text.trim(),
                        isCorrect = optionDto.isCorrect,
                        sortOrder = optionIndex,
                    ),
                )
            }
            quiz.questions.add(question)
        }
    }

    private fun Quiz.toSummary() = QuizSummaryResponse(
        id = id!!,
        title = title,
        createdAt = createdAt.toString(),
        updatedAt = updatedAt.toString(),
        questionCount = questions.size,
    )

    private fun Quiz.toResponse() = QuizResponse(
        id = id!!,
        title = title,
        createdAt = createdAt.toString(),
        updatedAt = updatedAt.toString(),
        questions = questions.map { it.toResponse() },
    )

    private fun Question.toResponse() = QuestionResponse(
        id = id!!,
        text = text,
        sortOrder = sortOrder,
        options = answerOptions.map { it.toResponse() },
    )

    private fun AnswerOption.toResponse() = AnswerOptionResponse(
        id = id!!,
        text = text,
        isCorrect = isCorrect,
        sortOrder = sortOrder,
    )
}
