package ru.pronin_s_v.quizzardbackend.controller

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import ru.pronin_s_v.quizzardbackend.dto.attempt.AttemptResultResponse
import ru.pronin_s_v.quizzardbackend.dto.attempt.SubmitAttemptRequest
import ru.pronin_s_v.quizzardbackend.dto.invitation.InvitationPreviewResponse
import ru.pronin_s_v.quizzardbackend.service.PublicAttemptService

@RestController
@RequestMapping("/api/public")
class PublicController(
    private val publicAttemptService: PublicAttemptService,
) {

    @GetMapping("/invitations/{token}")
    fun getInvitation(@PathVariable token: String): InvitationPreviewResponse =
        publicAttemptService.getInvitationPreview(token)

    @PostMapping("/invitations/{token}/submit")
    @ResponseStatus(HttpStatus.CREATED)
    fun submit(
        @PathVariable token: String,
        @Valid @RequestBody request: SubmitAttemptRequest,
    ): AttemptResultResponse = publicAttemptService.submitAttempt(token, request)

    @GetMapping("/results/{resultToken}")
    fun getAttemptResult(@PathVariable resultToken: String): AttemptResultResponse =
        publicAttemptService.getAttemptResult(resultToken)
}
