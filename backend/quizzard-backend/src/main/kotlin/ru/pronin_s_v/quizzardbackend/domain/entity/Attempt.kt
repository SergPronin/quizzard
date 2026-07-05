package ru.pronin_s_v.quizzardbackend.domain.entity

import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "attempts")
class Attempt(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quiz_id", nullable = false)
    var quiz: Quiz,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invitation_id", nullable = false)
    var invitation: Invitation,

    @Column(name = "participant_name", nullable = false)
    var participantName: String,

    @Column(name = "participant_email")
    var participantEmail: String? = null,

    @Column(name = "correct_count", nullable = false)
    var correctCount: Int,

    @Column(name = "total_count", nullable = false)
    var totalCount: Int,

    @Column(name = "completed_at", nullable = false)
    val completedAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "result_token", nullable = false, unique = true)
    val resultToken: String = UUID.randomUUID().toString(),

    @OneToMany(mappedBy = "attempt", cascade = [CascadeType.ALL], orphanRemoval = true)
    var answers: MutableList<AttemptAnswer> = mutableListOf(),
)
