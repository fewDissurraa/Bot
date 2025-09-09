package ru.tracker.bot

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.EnableAspectJAutoProxy

@SpringBootApplication
@EnableAspectJAutoProxy
class BotApplication

fun main(args: Array<String>) {
    runApplication<BotApplication>(*args)
    println()
}
