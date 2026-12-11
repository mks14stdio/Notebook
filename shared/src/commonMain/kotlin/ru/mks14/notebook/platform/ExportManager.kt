package ru.mks14.notebook.platform

import org.koin.core.module.Module

interface ExportManager {
    suspend fun export(
        filename: String,
        content: String,
        mimeType: String,
    ): Boolean
}

expect fun exportManagerModule(): Module