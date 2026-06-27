package ru.pronin_s_v.quizzardbackend.repository

import org.springframework.data.jpa.repository.JpaRepository
import ru.pronin_s_v.quizzardbackend.domain.entity.Quiz
import java.util.Optional

interface QuizRepository : JpaRepository<Quiz, Long> {

    fun findAllByOwnerIdOrderByUpdatedAtDesc(ownerId: Long): List<Quiz>

    fun findByIdAndOwnerId(id: Long, ownerId: Long): Optional<Quiz>
}
