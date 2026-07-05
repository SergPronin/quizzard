package ru.pronin_s_v.quizzardbackend.exception

class AttemptNotFoundException(attemptId: Long) :
    RuntimeException("Попытка с id=$attemptId не найдена")

class ResultNotFoundException :
    RuntimeException("Результат не найден")
