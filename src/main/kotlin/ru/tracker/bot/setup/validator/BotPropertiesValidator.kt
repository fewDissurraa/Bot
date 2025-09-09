package ru.tracker.bot.setup.validator

import jakarta.validation.ConstraintValidator
import jakarta.validation.ConstraintValidatorContext
import ru.tracker.bot.setup.annotation.ValidatedBotProperties
import ru.tracker.bot.setup.properties.BotProperties
import ru.tracker.bot.setup.properties.OnSetError
import ru.tracker.bot.setup.properties.UpdateReceiveMethod

class BotPropertiesValidator : ConstraintValidator<ValidatedBotProperties, BotProperties> {

    override fun isValid(botProperties: BotProperties, context: ConstraintValidatorContext): Boolean {
        context.disableDefaultConstraintViolation()
        when (botProperties.updateReceiveMethod) {
            UpdateReceiveMethod.POLLING -> {
                if (botProperties.polling == null) {
                    context.buildConstraintViolationWithTemplate("Настройки polling'а неопределенны")
                        .addPropertyNode("polling")
                        .addConstraintViolation()
                    return false
                }
            }

            UpdateReceiveMethod.WEBHOOK -> {
                if (botProperties.webhook == null) {
                    context.buildConstraintViolationWithTemplate("Настройки webhook'а неопределенны")
                        .addPropertyNode("webhook")
                        .addConstraintViolation()
                    return false
                }

                if (botProperties.webhook!!.onSetError == OnSetError.START_POLLING && botProperties.polling == null) {
                    context.buildConstraintViolationWithTemplate(
                        "Настройки polling'а неопределенны. " +
                                "Определите настройки polling'a или установите bot.webhook.onSetError на INTERRUPT"
                    )
                        .addConstraintViolation()
                    return false
                }
            }
        }
        return true
    }
}