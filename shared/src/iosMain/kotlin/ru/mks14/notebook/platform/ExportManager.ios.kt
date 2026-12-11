package ru.mks14.notebook.platform

import org.koin.core.module.Module
import org.koin.dsl.module

actual fun exportManagerModule(): Module = module {
    single<ExportManager> { ExportManagerImpl() }
}
