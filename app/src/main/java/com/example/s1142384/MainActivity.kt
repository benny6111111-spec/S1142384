package com.example.s1142384

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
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
    val hint = "請在畫布塗鴉，再按「辨識」"
    var target by remember { mutableStateOf("") }
    var message by remember { mutableStateOf(hint) }
    val strokes = remember { mutableStateListOf<SnapshotStateList<Offset>>() }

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
                Button(onClick = {
                    strokes.clear()
                    message = hint
                }) { Text("清除") }
                Spacer(modifier = Modifier.width(20.dp))
                Text(message)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(2.dp, Color.Blue)
                    .clipToBounds()
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { start ->
                                message = ""
                                strokes.add(mutableStateListOf(start))
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                strokes.lastOrNull()?.add(change.position)
                            }
                        )
                    }
            ) {
                strokes.forEach { points ->
                    val path = Path()
                    path.moveTo(points.first().x, points.first().y)
                    points.forEach { path.lineTo(it.x, it.y) }
                    drawPath(
                        path = path,
                        color = Color.Black,
                        style = Stroke(width = 8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
        }
    }
}