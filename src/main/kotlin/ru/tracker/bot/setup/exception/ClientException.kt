package ru.tracker.bot.setup.exception

abstract class AbstractClientException(message: String?) : RuntimeException(message)

class TelegramClientException(message: String) : AbstractClientException(message)
