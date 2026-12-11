package ru.mks14.notebook.platform

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.create
import platform.Foundation.writeToFile
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.darwin.NSObject
import kotlin.coroutines.resume

class ExportManagerImpl : ExportManager {

    // UIKit держит delegate слабо, поэтому храним сильную ссылку до завершения пикера.
    private var pickerDelegate: NSObject? = null

    @OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
    override suspend fun export(
        filename: String,
        content: String,
        mimeType: String
    ): Boolean = withContext(Dispatchers.Main) {
        suspendCancellableCoroutine { continuation ->
            val path = NSTemporaryDirectory() + filename

            val written = NSString.create(string = content)
                .writeToFile(
                    path = path,
                    atomically = true,
                    encoding = NSUTF8StringEncoding,
                    error = null
                )
            if (!written) {
                continuation.resume(false)
                return@suspendCancellableCoroutine
            }

            val picker = UIDocumentPickerViewController(
                forExportingURLs = listOf(NSURL.fileURLWithPath(path)),
                asCopy = true
            )

            val delegate = object : NSObject(), UIDocumentPickerDelegateProtocol {
                override fun documentPicker(
                    controller: UIDocumentPickerViewController,
                    didPickDocumentsAtURLs: List<*>
                ) {
                    pickerDelegate = null
                    if (continuation.isActive) continuation.resume(true)
                }

                override fun documentPickerWasCancelled(
                    controller: UIDocumentPickerViewController
                ) {
                    pickerDelegate = null
                    if (continuation.isActive) continuation.resume(false)
                }
            }

            pickerDelegate = delegate
            picker.delegate = delegate

            val presenter = findTopViewController()
            if (presenter == null) {
                pickerDelegate = null
                continuation.resume(false)
            } else {
                presenter.presentViewController(picker, animated = true, completion = null)
            }
        }
    }
}
