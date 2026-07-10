package ru.pronin_s_v.quizzardbackend.service

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Service

@Service
class EmailService(
    private val mailSender: JavaMailSender,
    @Value("\${app.mail.enabled}") private val enabled: Boolean,
    @Value("\${app.mail.from}") private val from: String,
) {

    private val log = LoggerFactory.getLogger(EmailService::class.java)

    fun sendInvitation(to: String, quizTitle: String, link: String) {
        send(
            to = to,
            subject = "Приглашение пройти тест: $quizTitle",
            text = """
                Здравствуйте!

                Вас пригласили пройти тест «$quizTitle».

                Ссылка для прохождения (одноразовая):
                $link

                — Quizzard
            """.trimIndent(),
        )
    }

    fun sendResult(
        to: String,
        quizTitle: String,
        correctCount: Int,
        totalCount: Int,
        resultLink: String,
    ) {
        val percent = if (totalCount == 0) 0 else correctCount * 100 / totalCount
        send(
            to = to,
            subject = "Результат теста: $quizTitle",
            text = """
                Здравствуйте!

                Вы прошли тест «$quizTitle».

                Результат: $correctCount из $totalCount ($percent%)

                Подробности:
                $resultLink

                — Quizzard
            """.trimIndent(),
        )
    }

    private fun send(to: String, subject: String, text: String) {
        if (!enabled) {
            log.info("Почта отключена. Письмо для {}: {}", to, subject)
            return
        }

        mailSender.send(
            SimpleMailMessage().apply {
                setFrom(from)
                setTo(to)
                setSubject(subject)
                setText(text)
            },
        )
        log.info("Письмо отправлено: {} — {}", to, subject)
    }
}
