package ru.pronin_s_v.quizzardbackend.controller

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import ru.pronin_s_v.quizzardbackend.dto.auth.AuthResponse
import ru.pronin_s_v.quizzardbackend.exception.GlobalExceptionHandler
import ru.pronin_s_v.quizzardbackend.service.AuthService

class AuthControllerTest {

    private lateinit var mockMvc: MockMvc
    private val authService: AuthService = mock()

    @BeforeEach
    fun setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(AuthController(authService))
            .setControllerAdvice(GlobalExceptionHandler())
            .build()
    }

    @Test
    fun `register returns token`() {
        whenever(authService.register(any())).thenReturn(
            AuthResponse(token = "jwt-token", email = "test@example.com"),
        )

        mockMvc.post("/api/auth/register") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"test@example.com","password":"password123"}"""
        }.andExpect {
            status { isCreated() }
            jsonPath("$.token") { value("jwt-token") }
            jsonPath("$.email") { value("test@example.com") }
        }
    }

    @Test
    fun `login returns token`() {
        whenever(authService.login(any())).thenReturn(
            AuthResponse(token = "jwt-token", email = "test@example.com"),
        )

        mockMvc.post("/api/auth/login") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"test@example.com","password":"password123"}"""
        }.andExpect {
            status { isOk() }
            jsonPath("$.token") { value("jwt-token") }
        }
    }

    @Test
    fun `register validates email`() {
        mockMvc.post("/api/auth/register") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"bad","password":"password123"}"""
        }.andExpect {
            status { isBadRequest() }
        }
    }
}
