package ru.tracker.bot.core.aspect

import com.pengrad.telegrambot.model.Message
import io.github.oshai.kotlinlogging.KotlinLogging
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.annotation.Pointcut
import org.springframework.stereotype.Component
import ru.tracker.bot.core.service.RedirectMessageService

private val logger = KotlinLogging.logger {}

@Aspect
@Component
class MessageHandlerAspect(
    private val redirectMessageService: RedirectMessageService,
) {
    @Pointcut("execution(* ru.tracker.bot.core.handler.message.MessageHandler.handleMessage(..) )")
    fun handleMessageMethod() { }

    @Around("handleMessageMethod()")
    fun aroundHandleMessageMethod(joinPoint: ProceedingJoinPoint): Any? {
        val message = joinPoint.args[0] as Message
        logger.info { "Пришло новое сообщение: $message" }

        if (redirectMessageService.tryRedirectMessage(message)) {
            return null
        }

        return joinPoint.proceed()
    }

}