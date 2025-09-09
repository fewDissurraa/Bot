package ru.tracker.bot.core.service

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.*
import org.springframework.stereotype.Component
import ru.tracker.bot.core.provider.channel.UpdateChannelProvider
import ru.tracker.bot.setup.properties.BotProperties

private val logger = KotlinLogging.logger {}

@Component
class UpdatePollingComponent(
    private val telegramService: TelegramService,
    private val updateChannelProvider: UpdateChannelProvider,
    private val coroutineScope: CoroutineScope,

    botProperties: BotProperties,
) {
    private val limit = botProperties.polling!!.limit
    private val timeout = botProperties.polling!!.timeout
    private val delay = botProperties.polling!!.rate.toLong()

    private var lastUpdateId: Int = -1

    /**
     * @see ru.tracker.bot.setup.config.CoroutineConfig.updateCoroutineLaunchingAction
     */
    fun startPollUpdates() {
        logger.debug { "Получаем последний updateId" }
        lastUpdateId = runBlocking(Dispatchers.IO) {
            telegramService.getUpdates(-1, 1, timeout)
                .map { it.updateId() }
                .maxOrNull() ?: 0
        }
        logger.debug { "Последний updateId получен: $lastUpdateId" }

        logger.debug { "Запускаем получение обновлений через polling" }
        coroutineScope.launch {
            while (true) {
                val updates = try {
                    telegramService.getUpdates(lastUpdateId + 1, limit, timeout)
                } catch (e: Exception) {
                    logger.error(e) { "Во время получения updates произошла ошибка" }
                    continue
                }

                if (updates.isEmpty()) {
                    continue
                }

                lastUpdateId = updates.last().updateId()
                updates.forEach { updateChannelProvider.send(it) }
                delay(delay)
            }
        }
        logger.info { "Получение обновлений через polling запущено" }
    }
}