package ru.pronin_s_v.quizzardbackend.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import ru.pronin_s_v.quizzardbackend.dto.common.ErrorResponse

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ErrorResponse> {
        val errors = ex.bindingResult.fieldErrors.associate { field ->
            field.field to (field.defaultMessage ?: "Некорректное значение")
        }
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse(message = "Ошибка валидации", errors = errors))
    }

    @ExceptionHandler(EmailAlreadyExistsException::class)
    fun handleEmailExists(ex: EmailAlreadyExistsException): ResponseEntity<ErrorResponse> =
        ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(ErrorResponse(message = ex.message ?: "Email уже занят"))

    @ExceptionHandler(InvalidCredentialsException::class, BadCredentialsException::class)
    fun handleBadCredentials(ex: Exception): ResponseEntity<ErrorResponse> =
        ResponseEntity
            .status(HttpStatus.UNAUTHORIZED)
            .body(ErrorResponse(message = "Неверный email или пароль"))

    @ExceptionHandler(QuizNotFoundException::class)
    fun handleQuizNotFound(ex: QuizNotFoundException): ResponseEntity<ErrorResponse> =
        ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse(message = ex.message ?: "Тест не найден"))

    @ExceptionHandler(InvalidQuizStructureException::class)
    fun handleInvalidQuizStructure(ex: InvalidQuizStructureException): ResponseEntity<ErrorResponse> =
        ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse(message = ex.message ?: "Некорректная структура теста"))

    @ExceptionHandler(InvitationNotFoundException::class)
    fun handleInvitationNotFound(ex: InvitationNotFoundException): ResponseEntity<ErrorResponse> =
        ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse(message = ex.message ?: "Приглашение не найдено"))

    @ExceptionHandler(AttemptNotFoundException::class)
    fun handleAttemptNotFound(ex: AttemptNotFoundException): ResponseEntity<ErrorResponse> =
        ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse(message = ex.message ?: "Попытка не найдена"))

    @ExceptionHandler(ResultNotFoundException::class)
    fun handleResultNotFound(ex: ResultNotFoundException): ResponseEntity<ErrorResponse> =
        ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse(message = ex.message ?: "Результат не найден"))

    @ExceptionHandler(InvitationAlreadyUsedException::class)
    fun handleInvitationAlreadyUsed(ex: InvitationAlreadyUsedException): ResponseEntity<ErrorResponse> =
        ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(ErrorResponse(message = ex.message ?: "Приглашение уже использовано"))

    @ExceptionHandler(InvalidAttemptException::class)
    fun handleInvalidAttempt(ex: InvalidAttemptException): ResponseEntity<ErrorResponse> =
        ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(ErrorResponse(message = ex.message ?: "Некорректные ответы"))

    @ExceptionHandler(Exception::class)
    fun handleGeneric(ex: Exception): ResponseEntity<ErrorResponse> =
        ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorResponse(message = "Внутренняя ошибка сервера"))
}
