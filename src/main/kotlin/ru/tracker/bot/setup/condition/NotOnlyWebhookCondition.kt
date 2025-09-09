package ru.tracker.bot.setup.condition

import org.springframework.context.annotation.Condition
import org.springframework.context.annotation.ConditionContext
import org.springframework.core.type.AnnotatedTypeMetadata
import org.springframework.stereotype.Component
import ru.tracker.bot.setup.properties.BotProperties
import ru.tracker.bot.setup.properties.OnSetError
import ru.tracker.bot.setup.properties.UpdateReceiveMethod

/**
 * Условие, указывающее на то, нужно ли создавать [UpdatePollingComponent](ru.tracker.bot.core.service.UpdatePollingComponent)
 *
 * [UpdatePollingComponent](ru.tracker.bot.core.service.UpdatePollingComponent) нужен если:
 * - [UpdateReceiveMethod] = [UpdateReceiveMethod.POLLING] (используем только polling)
 * - [UpdateReceiveMethod] = [UpdateReceiveMethod.WEBHOOK] и [OnSetError] = [OnSetError.START_POLLING] (используем polling в случае ошибки установки webhook'a)
 */
@Component
class NotOnlyWebhookCondition(
    private val botProperties: BotProperties,
) : Condition {

    override fun matches(context: ConditionContext, metadata: AnnotatedTypeMetadata): Boolean =
        botProperties.updateReceiveMethod == UpdateReceiveMethod.POLLING ||
                botProperties.webhook!!.onSetError == OnSetError.START_POLLING
}