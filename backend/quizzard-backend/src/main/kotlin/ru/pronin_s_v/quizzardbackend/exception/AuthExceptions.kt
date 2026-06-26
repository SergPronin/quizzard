package ru.pronin_s_v.quizzardbackend.exception

class EmailAlreadyExistsException(email: String) :
    RuntimeException("Пользователь с email $email уже зарегистрирован")

class InvalidCredentialsException :
    RuntimeException("Неверный email или пароль")
