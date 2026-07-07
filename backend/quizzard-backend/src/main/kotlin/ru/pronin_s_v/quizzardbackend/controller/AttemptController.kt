package ru.pronin_s_v.quizzardbackend.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.pronin_s_v.quizzardbackend.dto.attempt.AttemptDetailResponse
import ru.pronin_s_v.quizzardbackend.service.AttemptResultService

@RestController
@RequestMapping("/api/attempts")
class AttemptController(
    private val attemptResultService: AttemptResultService,
) {

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): AttemptDetailResponse =
        attemptResultService.getAttemptDetail(id)
}
