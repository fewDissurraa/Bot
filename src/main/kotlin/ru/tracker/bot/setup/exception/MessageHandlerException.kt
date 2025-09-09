package ru.tracker.bot.setup.exception

abstract class AbstractMessageHandlerException(message: String) : RuntimeException(message)

class UnknownCommandException(command: String) : AbstractMessageHandlerException("Неизвестная команда: $command")