package ru.tracker.bot.core.manager

import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.springframework.stereotype.Component

private val logger = KotlinLogging.logger {}


/**
 * @see ru.tracker.bot.setup.config.CoroutineConfig.updateCoroutineLaunchingAction
 */
@Component
class UpdateCoroutineManager(
    private val coroutineScope: CoroutineScope,
    private val updateCoroutineLaunchingAction: suspend () -> Unit,
) {
    private val updateJobs = ArrayList<Job>()

    fun launchUpdateCoroutines(count: Int = 1) = repeat(count) {
        val index = updateJobs.size
        coroutineScope.launch {
            logger.info { "Корутина $index запущена" }
            try {
                updateCoroutineLaunchingAction()
            } catch (e: CancellationException) {
                logger.info { "Корутина $index закрыта. Сообщение: ${e.message}" }
            } catch (e: Exception) {
                logger.error(e) { "Произошла непредвиденная ошибка в корутине $index" }
            }
        }.also {
            updateJobs.add(it)
            logger.debug { "Корутина $index добавлена в список updateJobs" }
        }
    }

    fun cancelUpdateCoroutines(count : Int = 1) = repeat(Math.min(count, updateJobs.size)) {
        val index = updateJobs.size - 1
        updateJobs.removeLast().also {
            logger.debug { "Корутина $index убрана из списка updateJobs" }
            logger.info { "Закрываем корутину $index" }
            it.cancel()
        }
    }

    fun cancelAllUpdateCoroutines() = cancelUpdateCoroutines(count = updateJobs.size)
}