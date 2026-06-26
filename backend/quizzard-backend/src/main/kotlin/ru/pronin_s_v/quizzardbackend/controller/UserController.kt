package ru.pronin_s_v.quizzardbackend.controller

import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

data class MeResponse(val email: String)

@RestController
@RequestMapping("/api/users")
class UserController {

    @GetMapping("/me")
    fun me(@AuthenticationPrincipal user: UserDetails): MeResponse =
        MeResponse(email = user.username)
}
