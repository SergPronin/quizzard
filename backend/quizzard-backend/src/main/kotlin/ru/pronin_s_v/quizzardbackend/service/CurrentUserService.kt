package ru.pronin_s_v.quizzardbackend.service

import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Service
import ru.pronin_s_v.quizzardbackend.domain.entity.User
import ru.pronin_s_v.quizzardbackend.exception.InvalidQuizStructureException
import ru.pronin_s_v.quizzardbackend.repository.UserRepository

@Service
class CurrentUserService(
    private val userRepository: UserRepository,
) {

    fun getCurrentUser(): User {
        val email = SecurityContextHolder.getContext().authentication?.name
            ?: throw InvalidQuizStructureException("Пользователь не авторизован")
        return userRepository.findByEmail(email)
            .orElseThrow { InvalidQuizStructureException("Пользователь не найден") }
    }
}
