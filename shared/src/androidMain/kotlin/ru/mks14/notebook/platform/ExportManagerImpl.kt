package ru.mks14.notebook.platform

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

class ExportManagerImpl(private val context: Context) : ExportManager {

    private var launcher: ActivityResultLauncher<Intent>? = null
    private var pending: CancellableContinuation<Uri?>? = null

    fun attachLauncher(launcher: ActivityResultLauncher<Intent>) {
        this.launcher = launcher
    }

    fun onActivityResult(resultCode: Int, data: Intent?) {
        val continuation = pending ?: return
        pending = null
        continuation.resume(
            if (resultCode == Activity.RESULT_OK) data?.data else null
        )
    }

    override suspend fun export(
        filename: String,
        content: String,
        mimeType: String,
    ): Boolean {
        val launcher = launcher ?: return false

        val uri = suspendCancellableCoroutine<Uri?> { continuation ->
            pending = continuation
            continuation.invokeOnCancellation { pending = null }
            launcher.launch(
                Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = mimeType
                    putExtra(Intent.EXTRA_TITLE, filename)
                }
            )
        } ?: return false

        return withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(content.toByteArray(Charsets.UTF_8))
                } ?: return@withContext false
                true
            } catch (e: Exception) {
                false
            }
        }
    }
}