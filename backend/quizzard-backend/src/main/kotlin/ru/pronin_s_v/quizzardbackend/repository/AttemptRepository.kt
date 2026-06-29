package ru.pronin_s_v.quizzardbackend.repository

import org.springframework.data.jpa.repository.JpaRepository
import ru.pronin_s_v.quizzardbackend.domain.entity.Attempt

interface AttemptRepository : JpaRepository<Attempt, Long>
