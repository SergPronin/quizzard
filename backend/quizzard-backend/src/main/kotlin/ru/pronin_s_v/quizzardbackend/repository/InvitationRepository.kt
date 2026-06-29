package ru.pronin_s_v.quizzardbackend.repository

import org.springframework.data.jpa.repository.JpaRepository
import ru.pronin_s_v.quizzardbackend.domain.entity.Invitation
import java.util.Optional

interface InvitationRepository : JpaRepository<Invitation, Long> {

    fun findByToken(token: String): Optional<Invitation>
}
