package ru.pronin_s_v.quizzardbackend.dto.common

data class ErrorResponse(
    val message: String,
    val errors: Map<String, String>? = null,
)
