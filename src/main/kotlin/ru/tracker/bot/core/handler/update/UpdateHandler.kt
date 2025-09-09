package ru.tracker.bot.core.handler.update

import com.pengrad.telegrambot.model.Update
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Component
import ru.tracker.bot.core.handler.message.MessageHandler

private val logger = KotlinLogging.logger { }

@Component
class UpdateHandler(
    private val messageHandler: MessageHandler,
) {

    suspend fun handle(update: Update) {
        val message = update.message() ?: return
        messageHandler.handleMessage(message)
    }
}