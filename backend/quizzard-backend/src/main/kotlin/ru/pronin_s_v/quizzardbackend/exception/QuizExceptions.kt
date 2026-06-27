package ru.pronin_s_v.quizzardbackend.exception

class QuizNotFoundException(id: Long) :
    RuntimeException("Тест с id=$id не найден")

class InvalidQuizStructureException(message: String) :
    RuntimeException(message)
