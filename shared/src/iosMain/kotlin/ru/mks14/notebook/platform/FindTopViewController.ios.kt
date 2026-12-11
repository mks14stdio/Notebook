package ru.mks14.notebook.platform

import platform.UIKit.UIApplication
import platform.UIKit.UIViewController
import platform.UIKit.UIWindow

internal fun findTopViewController(): UIViewController? {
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
