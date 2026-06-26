package ru.pronin_s_v.quizzardbackend.dto.auth

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class RegisterRequest(
    @field:Email(message = "Некорректный email")
    @field:NotBlank(message = "Email обязателен")
    val email: String,

    @field:NotBlank(message = "Пароль обязателен")
    @field:Size(min = 8, message = "Пароль должен быть не короче 8 символов")
    val password: String,
)

data class LoginRequest(
    @field:Email(message = "Некорректный email")
    @field:NotBlank(message = "Email обязателен")
    val email: String,

    @field:NotBlank(message = "Пароль обязателен")
    val password: String,
)

data class AuthResponse(
    val token: String,
    val email: String,
)
