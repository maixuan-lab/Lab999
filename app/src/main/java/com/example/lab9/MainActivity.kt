package com.example.lab9

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState // Cần cái này để lắng nghe
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import coil.compose.rememberAsyncImagePainter // Dùng thư viện Coil để load ảnh từ file

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var selectedLevel by remember { mutableIntStateOf(1) }
            // Biến lưu trạng thái ID công việc hiện tại
            var workerId by remember { mutableStateOf<java.util.UUID?>(null) }
            // Biến lưu đường dẫn ảnh cuối cùng để hiển thị
            var imageUri by remember { mutableStateOf<Uri?>(null) }

            val context = LocalContext.current
            val workManager = WorkManager.getInstance(context)

            // --- ĐOẠN CODE QUAN TRỌNG: LẮNG NGHE KẾT QUẢ ---
            // Nếu có ID công việc, ta bắt đầu theo dõi nó
            if (workerId != null) {
                val workInfo by workManager.getWorkInfoByIdLiveData(workerId!!).observeAsState()

                // Nếu công việc đã xong (SUCCEEDED)
                if (workInfo?.state == WorkInfo.State.SUCCEEDED) {
                    // Lấy đường dẫn ảnh từ gói hàng outputData
                    val outputUriString = workInfo?.outputData?.getString("KEY_IMAGE_URI")
                    if (!outputUriString.isNullOrEmpty()) {
                        imageUri = Uri.parse(outputUriString)
                    }
                }
            }
            // ------------------------------------------------

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. HIỂN THỊ ẢNH
                // Nếu chưa có ảnh mờ (imageUri == null) thì hiện cái bánh gốc
                if (imageUri == null) {
                    Image(
                        painter = painterResource(id = R.drawable.cupcake),
                        contentDescription = null,
                        modifier = Modifier.size(200.dp)
                    )
                } else {
                    // Nếu có ảnh mờ rồi thì hiện ảnh mờ (Dùng Coil để load ảnh từ đường dẫn Uri)
                    Image(
                        painter = rememberAsyncImagePainter(imageUri),
                        contentDescription = "Ảnh đã làm mờ",
                        modifier = Modifier.size(200.dp)
                    )
                    Text("Đây là ảnh đã làm mờ!", color = MaterialTheme.colorScheme.primary)
                }

                Spacer(modifier = Modifier.height(20.dp))
                Text("Chọn độ mờ:", style = MaterialTheme.typography.titleMedium)

                // 2. CÁC NÚT CHỌN (Sửa lại chỗ này nha)
                Column(horizontalAlignment = Alignment.Start) {
                    // Mức 1: Mờ ít
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = (selectedLevel == 1),
                            onClick = { selectedLevel = 1 }
                        )
                        Text("Mờ ít")
                    }

                    // Mức 2: Mờ vừa (Thêm cái này vào)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = (selectedLevel == 2),
                            onClick = { selectedLevel = 2 }
                        )
                        Text("Mờ vừa")
                    }

                    // Mức 3: Mờ siêu nhiều
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = (selectedLevel == 3),
                            onClick = { selectedLevel = 3 }
                        )
                        Text("Mờ siêu nhiều")
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 3. NÚT BẮT ĐẦU
                Button(onClick = {
                    Toast.makeText(context, "Đang xử lý...", Toast.LENGTH_SHORT).show()

                    // Reset ảnh về ban đầu
                    imageUri = null

                    val data = workDataOf("KEY_BLUR_LEVEL" to selectedLevel)
                    val request = OneTimeWorkRequestBuilder<MyWorker>()
                        .setInputData(data)
                        .build()

                    // Lưu ID công việc lại để "lắng nghe"
                    workerId = request.id

                    workManager.enqueue(request)
                }) {
                    Text("Bắt đầu làm mờ")
                }
            }
        }
    }
}