package ru.tracker.bot.setup.util

fun setShutdownHook(block: () -> Unit) = Runtime.getRuntime().addShutdownHook(Thread(block))