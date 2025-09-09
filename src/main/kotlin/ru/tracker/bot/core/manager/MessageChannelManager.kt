package ru.tracker.bot.core.manager

import com.pengrad.telegrambot.model.Message
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.channels.Channel
import org.springframework.stereotype.Component
import java.util.concurrent.ConcurrentMap

private val logger = KotlinLogging.logger {}

@Component
class MessageChannelManager(
    private val messageChannels: ConcurrentMap<Long, Channel<Message>>,
) {

    fun openChannelForChatId(chatId: Long, capacity: Int = 1) {
        logger.debug { "Открываем канал для chatId = $chatId" }
        if (isChannelForChatIdExisting(chatId)) {
            return
        }

        messageChannels[chatId] = Channel(capacity)
        logger.debug { "Канал для chatId = $chatId открыт" }
    }

    fun closeChannelForChatId(chatId: Long) {
        messageChannels.remove(chatId)?.close()
    }

    fun isChannelForChatIdExisting(chatId: Long) = messageChannels.containsKey(chatId)
}