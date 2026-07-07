package ru.pronin_s_v.quizzardbackend.controller

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import ru.pronin_s_v.quizzardbackend.dto.attempt.AttemptSummaryResponse
import ru.pronin_s_v.quizzardbackend.dto.attempt.QuizStatsResponse
import ru.pronin_s_v.quizzardbackend.dto.quiz.CreateQuizRequest
import ru.pronin_s_v.quizzardbackend.dto.quiz.QuizResponse
import ru.pronin_s_v.quizzardbackend.dto.quiz.QuizSummaryResponse
import ru.pronin_s_v.quizzardbackend.dto.quiz.UpdateQuizRequest
import ru.pronin_s_v.quizzardbackend.service.AttemptResultService
import ru.pronin_s_v.quizzardbackend.service.QuizService

@RestController
@RequestMapping("/api/quizzes")
class QuizController(
    private val quizService: QuizService,
    private val attemptResultService: AttemptResultService,
) {

    @GetMapping
    fun getAll(): List<QuizSummaryResponse> =
        quizService.getAllForCurrentUser()

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): QuizResponse =
        quizService.getByIdForCurrentUser(id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: CreateQuizRequest): QuizResponse =
        quizService.create(request)

    @PutMapping("/{id}")
    fun update(
        @PathVariable id: Long,
        @Valid @RequestBody request: UpdateQuizRequest,
    ): QuizResponse = quizService.update(id, request)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: Long) {
        quizService.delete(id)
    }

    @GetMapping("/{id}/stats")
    fun getStats(@PathVariable id: Long): QuizStatsResponse =
        attemptResultService.getQuizStats(id)

    @GetMapping("/{id}/attempts")
    fun getAttempts(@PathVariable id: Long): List<AttemptSummaryResponse> =
        attemptResultService.getAttemptsForQuiz(id)
}
