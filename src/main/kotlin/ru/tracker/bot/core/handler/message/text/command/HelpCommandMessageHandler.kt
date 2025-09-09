package ru.tracker.bot.core.handler.message.text.command

import com.pengrad.telegrambot.model.Message
import org.springframework.stereotype.Component

private const val HELP_MESSAGE_TEXT = """
/help - вывод списка доступных команд
/list - показать список отслеживаемых ссылок
/track - начать отслеживание ссылки
/untrack - прекратить отслеживание ссылки
"""

@Component
class HelpCommandMessageHandler : CommandMessageHandler {

    override val command = "/help"

    suspend override fun handleCommandMessage(message: Message) = HELP_MESSAGE_TEXT
}