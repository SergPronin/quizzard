package ru.pronin_s_v.quizzardbackend.exception

class AttemptNotFoundException(attemptId: Long) :
    RuntimeException("Результат с id=$attemptId не найден")
