package ru.pronin_s_v.quizzardbackend.service

import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.pronin_s_v.quizzardbackend.domain.entity.User
import ru.pronin_s_v.quizzardbackend.dto.auth.AuthResponse
import ru.pronin_s_v.quizzardbackend.dto.auth.LoginRequest
import ru.pronin_s_v.quizzardbackend.dto.auth.RegisterRequest
import ru.pronin_s_v.quizzardbackend.exception.EmailAlreadyExistsException
import ru.pronin_s_v.quizzardbackend.exception.InvalidCredentialsException
import ru.pronin_s_v.quizzardbackend.repository.UserRepository
import ru.pronin_s_v.quizzardbackend.security.JwtService

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService,
    private val authenticationManager: AuthenticationManager,
) {

    @Transactional
    fun register(request: RegisterRequest): AuthResponse {
        val email = request.email.trim().lowercase()

        if (userRepository.existsByEmail(email)) {
            throw EmailAlreadyExistsException(email)
        }

        val user = userRepository.save(
            User(
                email = email,
                passwordHash = checkNotNull(passwordEncoder.encode(request.password)),
            ),
        )

        val token = jwtService.generateToken(user.email, user.id!!)
        return AuthResponse(token = token, email = user.email)
    }

    fun login(request: LoginRequest): AuthResponse {
        val email = request.email.trim().lowercase()

        try {
            authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken(email, request.password),
            )
        } catch (_: Exception) {
            throw InvalidCredentialsException()
        }

        val user = userRepository.findByEmail(email)
            .orElseThrow { InvalidCredentialsException() }

        val token = jwtService.generateToken(user.email, user.id!!)
        return AuthResponse(token = token, email = user.email)
    }
}
