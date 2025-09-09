package ru.tracker.web.clients.properties

import java.time.Duration
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.NestedConfigurationProperty

@ConfigurationProperties(prefix = "web-clients")
data class WebClientsProperties(
    @NestedConfigurationProperty
    val default: DefaultHttpClientInfo?,

    @NestedConfigurationProperty
    val clients: Map<String, HttpClientInfo> = mutableMapOf(),
)

class DefaultHttpClientInfo(
    val connectTimeout: Duration?,
    val readTimeout: Duration?,
    val headers: Map<String, String> = mutableMapOf(),
)

data class HttpClientInfo(
    val baseUrl: String,
    val connectTimeout: Duration?,
    val readTimeout: Duration?,
    val headers: Map<String, String> = mutableMapOf(),
    val authentication: HttpClientAuthenticationInfo?,
)

data class HttpClientAuthenticationInfo(
    val type: String,
    val username: String?,
    val password: String?,
    val token: String?,
)
