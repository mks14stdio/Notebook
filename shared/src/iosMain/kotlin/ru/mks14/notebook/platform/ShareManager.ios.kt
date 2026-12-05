package ru.mks14.notebook.platform

import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow
import platform.UIKit.popoverPresentationController

class ShareManagerImpl : ShareManager {
    @OptIn(ExperimentalForeignApi::class)
    override fun send(data: String) {
        val topController = findTopViewController() ?: return

        val activityViewController = UIActivityViewController(
            activityItems = listOf(data),
            applicationActivities = null
        )

        activityViewController.popoverPresentationController?.apply {
            sourceView = topController.view
            sourceRect = topController.view.bounds
        }

        topController.presentViewController(
            viewControllerToPresent = activityViewController,
            animated = true,
            completion = null
        )
    }

    private fun findTopViewController(): UIViewController? {
        val keyWindow = UIApplication.sharedApplication.windows
            .filterIsInstance<UIWindow>()
            .firstOrNull { it.isKeyWindow() }
            ?: UIApplication.sharedApplication.keyWindow

        var topController = keyWindow?.rootViewController ?: return null
        while (topController.presentedViewController != null) {
            topController = topController.presentedViewController ?: break
        }
        return topController
    }
}

actual fun sharePlatformModule(): Module = module {
    factory<ShareManager> {
        ShareManagerImpl()
    }
}
