package com.xavierclavel.bankable.platform

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import platform.Foundation.NSData
import platform.Foundation.create
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIImage

@OptIn(ExperimentalForeignApi::class)
actual fun shareImage(image: ImageBitmap, fileName: String, chooserTitle: String) {
    val png = Image.makeFromBitmap(image.asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG)?.bytes ?: return
    val data = png.usePinned { NSData.create(bytes = it.addressOf(0), length = png.size.toULong()) }
    val uiImage = UIImage.imageWithData(data) ?: return

    var presenter = keyWindow()?.rootViewController ?: return
    while (presenter.presentedViewController != null) presenter = presenter.presentedViewController!!

    val controller = UIActivityViewController(activityItems = listOf(uiImage), applicationActivities = null)
    // On iPad the sheet is a popover and needs an anchor.
    controller.popoverPresentationController?.sourceView = presenter.view
    presenter.presentViewController(controller, animated = true, completion = null)
}
