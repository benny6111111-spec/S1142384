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
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.vision.digitalink.recognition.*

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

fun recognize(strokes: List<List<Offset>>, target: String, show: (String) -> Unit) {
    val ink = Ink.builder()
    strokes.forEach { points ->
        val stroke = Ink.Stroke.builder()
        points.forEach { stroke.addPoint(Ink.Point.create(it.x, it.y)) }
        ink.addStroke(stroke.build())
    }
    val id = DigitalInkRecognitionModelIdentifier.fromLanguageTag("zxx-Zsym-x-autodraw") ?: return
    val model = DigitalInkRecognitionModel.builder(id).build()
    show("辨識中（第一次需下載模型）...")
    RemoteModelManager.getInstance()
        .download(model, DownloadConditions.Builder().build())
        .addOnSuccessListener {
            val recognizer = DigitalInkRecognition.getClient(
                DigitalInkRecognizerOptions.builder(model).build()
            )
            recognizer.recognize(ink.build())
                .addOnSuccessListener { result ->
                    val text = result.candidates.firstOrNull()?.text ?: "無法辨識"
                    val answer = target.substringAfter("(").substringBefore(")")
                    val judge = if (text.equals(answer, ignoreCase = true)) "答對了！" else "與題目不符！"
                    show("辨識結果: $text，$judge")
                }
                .addOnFailureListener { show("辨識失敗: ${it.message}") }
        }
        .addOnFailureListener { show("模型下載失敗: ${it.message}") }
}

@Composable
fun ExamScreen(modifier: Modifier = Modifier) {
    val hint = "請在畫布塗鴉，再按「辨識」"
    var target by remember { mutableStateOf("") }
    var message by remember { mutableStateOf(hint) }
    val strokes = remember { mutableStateListOf<SnapshotStateList<Offset>>() }

    Row(modifier = modifier.fillMaxSize()) {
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

        Column(modifier = Modifier.weight(1f).fillMaxHeight().padding(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = {
                    if (strokes.isEmpty()) message = "請先塗鴉"
                    else recognize(strokes, target) { message = it }
                }) { Text("辨識") }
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