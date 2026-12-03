package ru.mks14.notebook

import android.os.Build
import org.koin.core.module.Module
import org.koin.dsl.module
import ru.mks14.notebook.data.db.DriverFactory


actual fun getPlatform(): Module = module {
    single<DriverFactory> {
        DriverFactory(get())
    }
}