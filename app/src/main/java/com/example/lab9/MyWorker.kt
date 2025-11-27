package com.example.lab9

import android.content.Context
import android.graphics.BitmapFactory
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf // Để gửi dữ liệu ra ngoài
import kotlinx.coroutines.delay

class MyWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        val appContext = applicationContext

        // 1. LẤY DỮ LIỆU ĐƯỢC GỬI VÀO
        // Nếu không tìm thấy thì mặc định là 1
        val blurLevel = inputData.getInt("KEY_BLUR_LEVEL", 1)

        makeStatusNotification("Đang làm mờ mức độ $blurLevel...", appContext)

        return try {
            val picture = BitmapFactory.decodeResource(appContext.resources, R.drawable.cupcake)

            // 2. GỌI HÀM LÀM MỜ VỚI CẤP ĐỘ ĐÃ CHỌN
            val output = blurBitmap(picture, appContext, blurLevel)

            val outputUri = writeBitmapToFile(appContext, output)

            makeStatusNotification("Xong rồi! Mức $blurLevel", appContext)

            val outputData = workDataOf("KEY_IMAGE_URI" to outputUri.toString())
            Result.success(outputData)
        } catch (throwable: Throwable) {
            Result.failure()
        }
    }
}