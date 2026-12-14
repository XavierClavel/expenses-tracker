package com.xavierclavel.bankable.platform

import androidx.compose.ui.graphics.ImageBitmap

/**
 * Opens the system share sheet with [image] as a PNG named [fileName]. [chooserTitle]
 * titles the chooser on Android; iOS's share sheet has no title.
 */
expect fun shareImage(image: ImageBitmap, fileName: String, chooserTitle: String)
