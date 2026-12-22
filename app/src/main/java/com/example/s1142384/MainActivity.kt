package com.example.s1142384

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.s1142384.ui.theme.S1142384Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            S1142384Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ExamScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun ExamScreen(modifier: Modifier = Modifier) {
    var target by remember { mutableStateOf("") }

    Row(modifier = modifier.fillMaxSize()) {
        // 左邊：標題和動物
        Column(modifier = Modifier.width(160.dp)) {
            Text("動物塗鴉 (張丞翔)")
            Spacer(modifier = Modifier.height(20.dp))
            Text(if (target == "") "上下捲動，點選動物" else "請畫出 $target")
            Spacer(modifier = Modifier.height(20.dp))
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                listOf(
                    R.drawable.fish to "幸福魚 (fish)",
                    R.drawable.sheep to "喜樂羊 (sheep)",
                    R.drawable.dove to "平安鴿 (dove)"
                ).forEach { (id, name) ->
                    Image(
                        painter = painterResource(id = id),
                        contentDescription = name,
                        modifier = Modifier.size(150.dp).clickable { target = name }
                    )
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }

        // 右邊：按鈕和畫布
        Column(modifier = Modifier.weight(1f).fillMaxHeight().padding(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { }) { Text("辨識") }
                Spacer(modifier = Modifier.width(20.dp))
                Button(onClick = { }) { Text("清除") }
                Spacer(modifier = Modifier.width(20.dp))
                Text("請在畫布塗鴉，再按「辨識」")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(2.dp, Color.Blue)
            ) { }
        }
    }
}