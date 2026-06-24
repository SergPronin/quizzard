package ru.pronin_s_v.quizzardbackend

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class QuizzardBackendApplication

fun main(args: Array<String>) {
	runApplication<QuizzardBackendApplication>(*args)
}
