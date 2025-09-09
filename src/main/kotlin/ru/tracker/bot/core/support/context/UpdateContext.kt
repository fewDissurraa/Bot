package ru.tracker.bot.core.support.context

import com.pengrad.telegrambot.model.Update
import kotlinx.coroutines.ThreadContextElement
import org.slf4j.MDC
import ru.tracker.bot.core.support.context.UpdateHolder.threadLocal
import ru.tracker.bot.setup.constants.CHAT_ID_MDC_KEY
import kotlin.coroutines.CoroutineContext

class UpdateContext(
    private val update: Update,
) : ThreadContextElement<Update?> {
    companion object Key : CoroutineContext.Key<UpdateContext>

    override val key: CoroutineContext.Key<*> = Key

    override fun updateThreadContext(context: CoroutineContext): Update? {
        val previous = threadLocal.get()
        threadLocal.set(update)

        if (update.message() != null) {
            MDC.put(CHAT_ID_MDC_KEY, update.message().chat().id().toString())
        }

        return previous
    }

    override fun restoreThreadContext(context: CoroutineContext, oldState: Update?) {
        threadLocal.set(oldState)
        if (oldState?.message() == null) {
            MDC.remove(CHAT_ID_MDC_KEY)
        } else {
            MDC.put(CHAT_ID_MDC_KEY, update.message().chat().id().toString())
        }
    }
}

private object UpdateHolder {
    val threadLocal: ThreadLocal<Update> = ThreadLocal()
}