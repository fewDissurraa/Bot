package ru.tracker.bot.core.observer

import jakarta.annotation.PostConstruct
import org.springframework.stereotype.Component
import ru.tracker.bot.core.manager.UpdateCoroutineManager

private const val START_AMOUNT_OF_COROUTINES = 5

@Component
class CoroutineObserver(
    private val updateCoroutineManager: UpdateCoroutineManager,
) {

    @PostConstruct
    fun launchCoroutines() = updateCoroutineManager.launchUpdateCoroutines(START_AMOUNT_OF_COROUTINES)
}