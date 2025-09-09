package ru.tracker.bot.setup.annotation

import jakarta.validation.Constraint
import jakarta.validation.Payload
import ru.tracker.bot.setup.validator.BotPropertiesValidator
import kotlin.reflect.KClass

@Constraint(validatedBy = [BotPropertiesValidator::class])
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.RUNTIME)
annotation class ValidatedBotProperties(
    val message: String = "BotProperties validation failed",
    val groups: Array<KClass<*>> = [],
    val payload: Array<KClass<out Payload>> = []
)
