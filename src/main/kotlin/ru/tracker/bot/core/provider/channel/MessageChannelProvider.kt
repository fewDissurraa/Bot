package ru.tracker.bot.core.provider.channel

import com.pengrad.telegrambot.model.Message
import java.util.concurrent.ConcurrentMap
import kotlinx.coroutines.channels.Channel
import org.springframework.stereotype.Component

@Component
class MessageChannelProvider(
    private val messageChannels: ConcurrentMap<Long, Channel<Message>>,
) {

    fun send(chatId: Long, message: Message): Boolean = messageChannels[chatId]?.trySend(message)?.isSuccess ?: false

    suspend fun receive(chatId: Long): Message? = messageChannels[chatId]?.receiveCatching()?.getOrNull()
}