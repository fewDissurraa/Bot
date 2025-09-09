package ru.tracker.bot.setup.web.security.filter

import io.github.oshai.kotlinlogging.KotlinLogging
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import ru.tracker.bot.setup.constants.WEBHOOK_PATH
import ru.tracker.bot.setup.properties.BotProperties
import java.net.URI

private val log = KotlinLogging.logger {}

private const val SECRET_TOKEN_HEADER_NAME = "X-Telegram-Bot-Api-Secret-Token"

@Component
class WebhookSecretTokenFilter(botProperties: BotProperties) : OncePerRequestFilter() {
    private val secretToken = botProperties.secretToken

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val uri = URI.create(request.requestURI)
        if (WEBHOOK_PATH != uri.path) {
            return filterChain.doFilter(request, response)
        }

        val secretTokenHeaderValue = request.getHeader(SECRET_TOKEN_HEADER_NAME)
        if (secretToken != secretTokenHeaderValue) {
            log.warn { "Получили update, но заголовок $SECRET_TOKEN_HEADER_NAME не валидный" }
        }

        return filterChain.doFilter(request, response)
    }
}