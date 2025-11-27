package com.example.lab9

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

// 1. Hàm hiện thông báo (Đã thêm dòng @SuppressLint để tắt báo lỗi đỏ quyền hạn)
@SuppressLint("MissingPermission")

fun makeStatusNotification(message: String, context: Context) {
    // Tạo kênh thông báo cho Android đời mới
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val name = "Blur-O-Matic"
        val description = "Thông báo tiến độ"
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel("blur_channel", name, importance)
        channel.description = description

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager?.createNotificationChannel(channel)
    }

    // Tạo nội dung thông báo
    val builder = NotificationCompat.Builder(context, "blur_channel")
        .setSmallIcon(android.R.drawable.ic_menu_camera)
        .setContentTitle("Lab9 - WorkManager")
        .setContentText(message)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setVibrate(LongArray(0))

    // Hiển thị thông báo
    try {
        NotificationManagerCompat.from(context).notify(1, builder.build())
    } catch (e: SecurityException) {
        // Bỏ qua lỗi nếu chưa cấp quyền (để app không bị crash)
        e.printStackTrace()
    }
}

// 2. Hàm làm mờ ảnh (Giả lập)
fun blurBitmap(bitmap: Bitmap, context: Context, blurLevel: Int): Bitmap {
    // Chỉnh lại thông số scale cho nó "nát" hơn
    val scale = when(blurLevel) {
        1 -> 0.3f   // Mờ ít: Giữ lại 30% (Cũ là 50%)
        2 -> 0.1f   // Mờ vừa: Giữ lại 10% (Cũ là 30%)
        else -> 0.01f // Mờ siêu nhiều: Giữ lại 1% thôi (Cũ là 10%) -> Đảm bảo mờ tịt!
    }

    val width = Math.round(bitmap.width * scale)
    val height = Math.round(bitmap.height * scale)

    // Bước 1: Thu nhỏ cực bé
    val inputBitmap = Bitmap.createScaledBitmap(bitmap, width, height, false)
    // Bước 2: Phóng to lại kích thước cũ -> Ảnh sẽ bị vỡ hạt tung tóe
    val outputBitmap = Bitmap.createScaledBitmap(inputBitmap, bitmap.width, bitmap.height, false)

    return outputBitmap
}
// 3. Hàm lưu ảnh vào file
fun writeBitmapToFile(applicationContext: Context, bitmap: Bitmap): Uri {
    val name = String.format("blur-filter-output-%s.png", UUID.randomUUID().toString())
    val outputDir = File(applicationContext.filesDir, "blur_outputs")
    if (!outputDir.exists()) {
        outputDir.mkdirs()
    }
    val outputFile = File(outputDir, name)
    var out: FileOutputStream? = null
    try {
        out = FileOutputStream(outputFile)
        bitmap.compress(Bitmap.CompressFormat.PNG, 0 /* Ignored for PNG */, out)
    } finally {
        out?.let {
            try {
                it.close()
            } catch (ignore: Exception) {
            }
        }
    }
    return Uri.fromFile(outputFile)
}