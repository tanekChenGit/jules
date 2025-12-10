package com.example.werewolf_bot

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class WerewolfTelegramBotApplication

fun main(args: Array<String>) {
	runApplication<WerewolfTelegramBotApplication>(*args)
}
