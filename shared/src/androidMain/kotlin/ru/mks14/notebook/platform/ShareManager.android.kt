package ru.mks14.notebook.platform

import android.content.Context
import android.content.Intent
import androidx.core.app.ShareCompat
import org.koin.core.module.Module
import org.koin.dsl.module

class ShareManagerImpl(private val context: Context) : ShareManager {
    override fun send(data: String) {
        val intent = ShareCompat.IntentBuilder(context)
            .setType("text/plain")
            .setText(data)
            .createChooserIntent()
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        context.startActivity(intent)
    }
}

actual fun sharePlatformModule(): Module = module {
    factory<ShareManager> {
        ShareManagerImpl(get())
    }
}