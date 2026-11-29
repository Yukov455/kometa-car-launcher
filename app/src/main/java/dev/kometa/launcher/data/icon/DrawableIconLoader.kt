package dev.kometa.launcher.data.icon

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import dev.kometa.launcher.presentation.AppIconLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DrawableIconLoader(context: Context) : AppIconLoader {
    private val packageManager = context.applicationContext.packageManager

    override suspend fun load(packageName: String): ImageBitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val drawable = packageManager.getApplicationIcon(packageName)
            val size = 128
            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, size, size)
            drawable.draw(canvas)
            bitmap.asImageBitmap()
        }.getOrNull()
    }
}
