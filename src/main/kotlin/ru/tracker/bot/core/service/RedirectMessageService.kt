package ru.tracker.bot.core.service

import com.pengrad.telegrambot.model.Message
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlin.time.Duration
import kotlinx.coroutines.withTimeoutOrNull
import org.springframework.stereotype.Service
import ru.tracker.bot.core.manager.MessageChannelManager
import ru.tracker.bot.core.provider.channel.MessageChannelProvider

private val TIMEOUT = Duration.parse("PT2M").inWholeMilliseconds

private val logger = KotlinLogging.logger {}

@Service
class RedirectMessageService(
    private val messageChannelManager: MessageChannelManager,
    private val messageChannelProvider: MessageChannelProvider,
    private val telegramService: TelegramService,
) {
    /**
     * @return true, если сообщение было перенаправлено, иначе false
     */
    fun tryRedirectMessage(message: Message): Boolean {
        if (isMessageAwaited(message)) {
            return messageChannelProvider.send(message.chat().id(), message)
        }

        return false
    }

    fun isMessageAwaited(message: Message) = messageChannelManager.isChannelForChatIdExisting(message.chat().id())

    suspend fun awaitMessageFromChatId(
        chatId: Long,
        text: String? = null,
        closeAfterReceiving: Boolean = true,
    ): Message? {
        if (text != null) {
            telegramService.sendMessage(chatId, text)
        }

        messageChannelManager.openChannelForChatId(chatId)

        // Если получили null, значит либо таймаут, либо ошибка при получении сообщения
        // В любом из случаев закрываем канал, если надо
        logger.info { "Ждем сообщение от chatId = $chatId в течение $TIMEOUT ms" }
        return withTimeoutOrNull(TIMEOUT) {
            messageChannelProvider.receive(chatId)
        }.also {
            if (it == null || closeAfterReceiving) {
                messageChannelManager.closeChannelForChatId(chatId)
            }
        }
    }
}