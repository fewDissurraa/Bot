package ru.tracker.web.clients.builder

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ru.tracker.web.clients.properties.DefaultHttpClientInfo
import ru.tracker.web.clients.properties.HttpClientAuthenticationInfo
import ru.tracker.web.clients.properties.HttpClientInfo
import java.time.Duration

class WebClientBuilder(
    defaultHttpClientInfo: DefaultHttpClientInfo?,
    httpClientInfo: HttpClientInfo,
) {

    private var connectTimeout: Duration = httpClientInfo.connectTimeout
        ?: defaultHttpClientInfo?.connectTimeout
        ?: Duration.ofSeconds(10)

    private var readTimeout: Duration = httpClientInfo.readTimeout
        ?: defaultHttpClientInfo?.readTimeout
        ?: Duration.ofSeconds(10)

    private var headers: MutableMap<String, String> = HashMap<String, String>().apply {
        if (defaultHttpClientInfo != null) {
            putAll(defaultHttpClientInfo.headers)
        }
        putAll(httpClientInfo.headers)
    }.also {
        httpClientInfo.authentication?.let { resolvedAuthentication(it) }
    }

    private val baseUrl: String = httpClientInfo.baseUrl

    fun headers(headers: MutableMap<String, String>) : WebClientBuilder {
        this.headers = headers
        return this
    }

    fun addHeader(key: String, value: String) : WebClientBuilder {
        this.headers.put(key, value)
        return this
    }

    fun addHeaders(pairs: Iterable<Pair<String, String>>) : WebClientBuilder {
        pairs.forEach { (key, value) -> this.headers.put(key, value) }
        return this
    }

    fun connectTimeout(connectTimeout: Duration) : WebClientBuilder {
        this.connectTimeout = connectTimeout
        return this
    }

    fun readTimeout(readTimeout: Duration) : WebClientBuilder {
        this.readTimeout = readTimeout
        return this
    }

    fun <T> build(clazz: Class<T>) : T =
        Retrofit.Builder()
            .client(createClient())
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(clazz)

    private fun createClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(connectTimeout)
            .readTimeout(readTimeout)
            .addInterceptor { chain ->
                val original = chain.request()
                val builder = original.newBuilder()

                headers.forEach { (key, value) -> builder.addHeader(key, value) }

                val request = builder.build()
                chain.proceed(request)
            }
            .build()
    }

    private fun resolvedAuthentication(authentication: HttpClientAuthenticationInfo) {
        when (authentication.type) {
            "basic" -> headers.put("Authorization", "Basic ${authentication.username!!}:${authentication.password!!}")
            "bearer" -> headers.put("Authorization", "Bearer ${authentication.token!!}")
            else -> throw IllegalArgumentException("Неизвестный тип авторизации: ${authentication.type}")
        }
    }


}