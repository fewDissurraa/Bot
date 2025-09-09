package ru.tracker.bot.core.handler.message

import com.pengrad.telegrambot.model.Message
import org.slf4j.MDC
import org.springframework.beans.factory.annotation.Autowired
import ru.tracker.bot.core.service.RedirectMessageService
import ru.tracker.bot.setup.constants.CHAT_ID_MDC_KEY

abstract class MultiStateMessageHandler {

    @Autowired
    private lateinit var redirectMessageService: RedirectMessageService

    /**
     * Ожидает следующее сообщение от пользователя
     *
     * @param messageText - текст сообщения, которое будет отправлено пользователю
     * @param isLastAwaitedMessage - флаг, указывающий, что это последнее ожидаемое сообщение
     *
     * @return - сообщение от пользователя
     */
    protected suspend fun awaitNextMessage(
        messageText: String? = null,
        isLastAwaitedMessage: Boolean = true
    ): Message? {
        val chatId = MDC.get(CHAT_ID_MDC_KEY).toLong()
        return redirectMessageService.awaitMessageFromChatId(chatId, messageText, isLastAwaitedMessage)
    }
}