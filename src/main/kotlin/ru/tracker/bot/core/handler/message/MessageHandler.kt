package ru.tracker.bot.core.handler.message

import com.pengrad.telegrambot.model.Message
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Component
import ru.tracker.bot.core.handler.message.text.TextMessageHandler
import ru.tracker.bot.core.resolver.ExceptionMessageResolver
import ru.tracker.bot.core.service.TelegramService

private const val NOT_TEXT_MESSAGE_RESPONSE = "Я могу принимать только текстовые сообщения"

private val logger = KotlinLogging.logger {}

@Component
class MessageHandler(
    private val textMessageHandler: TextMessageHandler,
    private val telegramService: TelegramService,
    private val exceptionMessageResolver: ExceptionMessageResolver,
) {

    suspend fun handleMessage(message: Message) {
        val response = try {
            if (message.text() == null) {
                NOT_TEXT_MESSAGE_RESPONSE
            }

            textMessageHandler.handleTextMessage(message)
        } catch (e: Exception) {
            exceptionMessageResolver.resolve(e)
        }

        if (response != null) {
            telegramService.sendMessage(message.chat().id(), response)
        }
    }
}