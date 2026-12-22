package com.example.s1142384

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
    Row(modifier = modifier.fillMaxSize()) {
        // 左邊：標題和動物
        Column(modifier = Modifier.width(160.dp)) {
            Text("動物塗鴉 (張丞翔)")
            Spacer(modifier = Modifier.height(20.dp))
            Text("上下捲動，點選動物")
            Spacer(modifier = Modifier.height(20.dp))
            Column {
                listOf(R.drawable.fish, R.drawable.sheep, R.drawable.dove).forEach { id ->
                    Image(
                        painter = painterResource(id = id),
                        contentDescription = null,
                        modifier = Modifier.size(150.dp)
                    )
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