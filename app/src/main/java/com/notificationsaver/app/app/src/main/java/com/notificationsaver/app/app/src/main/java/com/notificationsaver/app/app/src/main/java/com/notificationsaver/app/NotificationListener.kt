package com.notificationsaver.app

import android.app.Notification
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class NotificationListener : NotificationListenerService() {

    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName == packageName) return

        val notification = sbn.notification ?: return
        val extras = notification.extras

        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()

        var imagePath: String? = null
        val bitmap = extras.getParcelable<Bitmap>(Notification.EXTRA_PICTURE)
            ?: extras.getParcelable(Notification.EXTRA_LARGE_ICON)

        if (bitmap != null) {
            imagePath = saveBitmap(bitmap, sbn.key)
        }

        val appName = try {
            packageManager.getApplicationLabel(
                packageManager.getApplicationInfo(sbn.packageName, 0)
            ).toString()
        } catch (e: PackageManager.NameNotFoundException) {
            sbn.packageName
        }

        val entity = NotificationEntity(
            packageName = sbn.packageName,
            appName = appName,
            title = title,
            text = text,
            bigText = bigText,
            imagePath = imagePath,
            postTime = sbn.postTime,
            key = sbn.key
        )

        scope.launch {
            AppDatabase.getDatabase(this@NotificationListener)
                .notificationDao()
                .insert(entity)
        }
    }

    private fun saveBitmap(bitmap: Bitmap, key: String): String? {
        return try {
            val dir = File(filesDir, "notification_images")
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, "\( {key.hashCode()}_ \){System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
            file.absolutePath
        } catch (e: Exception) {
            Log.e("NotificationListener", "Lỗi lưu ảnh", e)
            null
        }
    }
}
