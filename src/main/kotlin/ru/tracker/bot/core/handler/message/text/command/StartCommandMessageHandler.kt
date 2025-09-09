package ru.tracker.bot.core.handler.message.text.command

import com.pengrad.telegrambot.model.Message
import org.springframework.stereotype.Component

private const val HELLO_MESSAGE = """
Привет, %s! Я бот для отслеживания изменений контента на GitHub и StackOverflow
Для просмотра доступных команд введи /help
"""

@Component
class StartCommandMessageHandler : CommandMessageHandler  {

    override val command = "/start"

    override suspend fun handleCommandMessage(message: Message): String {
        return HELLO_MESSAGE.format(message.from().firstName())
    }
}