package ru.mks14.notebook.platform

import org.koin.core.module.Module

interface ShareManager {
    fun send(data: String)
}

expect fun sharePlatformModule() : Module
