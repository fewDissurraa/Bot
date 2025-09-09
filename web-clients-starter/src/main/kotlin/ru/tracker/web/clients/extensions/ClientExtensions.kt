package ru.tracker.web.clients.extensions

import retrofit2.Response

fun Response<*>.isUnsuccessful() = code() != 200