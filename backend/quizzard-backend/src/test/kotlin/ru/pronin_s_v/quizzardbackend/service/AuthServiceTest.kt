package ru.pronin_s_v.quizzardbackend.service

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
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.crypto.password.PasswordEncoder
import ru.pronin_s_v.quizzardbackend.domain.entity.User
import ru.pronin_s_v.quizzardbackend.dto.auth.LoginRequest
import ru.pronin_s_v.quizzardbackend.dto.auth.RegisterRequest
import ru.pronin_s_v.quizzardbackend.exception.EmailAlreadyExistsException
import ru.pronin_s_v.quizzardbackend.exception.InvalidCredentialsException
import ru.pronin_s_v.quizzardbackend.repository.UserRepository
import ru.pronin_s_v.quizzardbackend.security.JwtService
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class AuthServiceTest {

    @Mock
    private lateinit var userRepository: UserRepository

    @Mock
    private lateinit var passwordEncoder: PasswordEncoder

    @Mock
    private lateinit var jwtService: JwtService

    @Mock
    private lateinit var authenticationManager: AuthenticationManager

    @InjectMocks
    private lateinit var authService: AuthService

    @Test
    fun `register saves user and returns token`() {
        val request = RegisterRequest(email = "test@example.com", password = "password123")
        val savedUser = User(id = 1L, email = "test@example.com", passwordHash = "hash")

        whenever(userRepository.existsByEmail("test@example.com")).thenReturn(false)
        whenever(passwordEncoder.encode("password123")).thenReturn("hash")
        whenever(userRepository.save(any())).thenReturn(savedUser)
        whenever(jwtService.generateToken("test@example.com", 1L)).thenReturn("jwt-token")

        val response = authService.register(request)

        assertEquals("jwt-token", response.token)
        assertEquals("test@example.com", response.email)
        verify(userRepository).save(any())
    }

    @Test
    fun `login returns token for valid credentials`() {
        val user = User(id = 1L, email = "test@example.com", passwordHash = "hash")
        whenever(authenticationManager.authenticate(any())).thenReturn(
            UsernamePasswordAuthenticationToken("test@example.com", null, emptyList()),
        )
        whenever(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user))
        whenever(jwtService.generateToken("test@example.com", 1L)).thenReturn("jwt-token")

        val response = authService.login(LoginRequest(email = "test@example.com", password = "password123"))

        assertEquals("jwt-token", response.token)
        assertEquals("test@example.com", response.email)
    }

    @Test
    fun `login throws for invalid credentials`() {
        whenever(authenticationManager.authenticate(any())).thenThrow(RuntimeException("bad creds"))

        assertThrows(InvalidCredentialsException::class.java) {
            authService.login(LoginRequest(email = "test@example.com", password = "wrong"))
        }
    }

    @Test
    fun `register throws when email already exists`() {
        whenever(userRepository.existsByEmail("test@example.com")).thenReturn(true)

        assertThrows(EmailAlreadyExistsException::class.java) {
            authService.register(RegisterRequest(email = "test@example.com", password = "password123"))
        }
    }
}
