package ru.pronin_s_v.quizzardbackend.repository

import org.springframework.data.jpa.repository.JpaRepository
import ru.pronin_s_v.quizzardbackend.domain.entity.User
import java.util.Optional

interface UserRepository : JpaRepository<User, Long> {

    fun findByEmail(email: String): Optional<User>

    fun existsByEmail(email: String): Boolean
}
