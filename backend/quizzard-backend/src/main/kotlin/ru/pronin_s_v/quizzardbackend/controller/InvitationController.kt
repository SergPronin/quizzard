package ru.pronin_s_v.quizzardbackend.controller

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import ru.pronin_s_v.quizzardbackend.dto.invitation.CreateInvitationRequest
import ru.pronin_s_v.quizzardbackend.dto.invitation.InvitationResponse
import ru.pronin_s_v.quizzardbackend.service.InvitationService

@RestController
@RequestMapping("/api/quizzes/{quizId}/invitations")
class InvitationController(
    private val invitationService: InvitationService,
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @PathVariable quizId: Long,
        @Valid @RequestBody(required = false) request: CreateInvitationRequest?,
    ): InvitationResponse = invitationService.createForQuiz(quizId, request)
}
