package ru.pronin_s_v.quizzardbackend.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import ru.pronin_s_v.quizzardbackend.domain.entity.Attempt
import java.util.Optional

interface AttemptRepository : JpaRepository<Attempt, Long> {

    fun findByResultToken(resultToken: String): Optional<Attempt>

    fun findAllByQuizIdOrderByCompletedAtDesc(quizId: Long): List<Attempt>

    @Query("SELECT a FROM Attempt a WHERE a.id = :attemptId AND a.quiz.owner.id = :ownerId")
    fun findByIdAndQuizOwnerId(attemptId: Long, ownerId: Long): Optional<Attempt>
}
