package ru.tracker.bot.core.resolver

import org.springframework.stereotype.Component
import ru.tracker.bot.setup.exception.AbstractClientException
import ru.tracker.bot.setup.exception.AbstractMessageHandlerException

private const val ERROR_MESSAGE_RESPONSE = "Что-то пошло не так. Попробуй еще раз"

@Component
class ExceptionMessageResolver {

    fun resolve(e: Exception) = when(e) {
        is AbstractMessageHandlerException, is AbstractClientException -> e.message ?: ERROR_MESSAGE_RESPONSE
        else -> ERROR_MESSAGE_RESPONSE
    }
}