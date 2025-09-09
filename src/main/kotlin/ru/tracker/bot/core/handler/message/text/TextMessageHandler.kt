package ru.tracker.bot.core.handler.message.text

import com.pengrad.telegrambot.model.Message
import java.util.Locale
import org.springframework.stereotype.Component
import ru.tracker.bot.setup.exception.UnknownCommandException
import ru.tracker.bot.core.handler.message.text.command.CommandMessageHandler

private const val COMMAND_PREFIX = "/"
private const val DEFAULT_MESSAGE = "Я не знаю, как реагировать на твое сообщение"

@Component
class TextMessageHandler(
    commandMessageHandlerList: List<CommandMessageHandler>,
) {
    private val commandMessageHandlers = commandMessageHandlerList.associateBy { it.command }

    suspend fun handleTextMessage(message: Message): String? {
        val text = message.text()

        return when {
            isCommand(text) -> {
                val command = extractCommand(text)
                val handler = commandMessageHandlers[command] ?: throw UnknownCommandException(command)
                handler.handleCommandMessage(message)
            }

             else -> DEFAULT_MESSAGE
        }
    }

    private fun isCommand(text: String) = text.startsWith(COMMAND_PREFIX)

    private fun extractCommand(text: String): String {
        val firstWhitespaceIndex = text.indexOf(' ')
        val endIndex = if (firstWhitespaceIndex == -1) text.length else firstWhitespaceIndex

        // Под капотом проверка if (beginIndex == 0 && endIndex == length) return this;
        return text.substring(0, endIndex).lowercase(Locale.getDefault())
    }
}