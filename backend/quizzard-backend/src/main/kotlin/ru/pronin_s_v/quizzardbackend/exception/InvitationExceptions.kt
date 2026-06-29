package ru.pronin_s_v.quizzardbackend.exception

class InvitationNotFoundException(token: String) :
    RuntimeException("Приглашение не найдено: $token")

class InvitationAlreadyUsedException :
    RuntimeException("Приглашение уже использовано")

class InvalidAttemptException(message: String) :
    RuntimeException(message)
