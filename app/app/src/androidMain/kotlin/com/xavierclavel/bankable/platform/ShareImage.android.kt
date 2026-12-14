package com.xavierclavel.bankable.platform

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.core.content.FileProvider
import java.io.File

// Must match the provider's authority and path in AndroidManifest.xml / res/xml/shared_files.xml.
private const val SHARED_DIR = "shared"

actual fun shareImage(image: ImageBitmap, fileName: String, chooserTitle: String) {
    val context = AppContext.currentActivity ?: AppContext.appContext
    val dir = File(context.cacheDir, SHARED_DIR).apply { mkdirs() }
    val file = File(dir, fileName)
    file.outputStream().use { image.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it) }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(send, chooserTitle)
    if (context !is Activity) chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(chooser)
}
