package ru.mks14.notebook.platform

import org.koin.core.module.Module
import org.koin.dsl.module

class ShareManagerImpl : ShareManager {
    override fun send(data: String) {
        TODO("Not yet implemented")
    }

}

actual fun sharePlatformModule(): Module = module {
    factory<ShareManager> {
        ShareManagerImpl()
    }
}