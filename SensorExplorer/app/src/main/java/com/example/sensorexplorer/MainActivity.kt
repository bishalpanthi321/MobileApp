package com.example.sensorexplorer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

// ── Light Cream Palette ───────────────────────────────────────────────────────
private val BG          = Color(0xFFF5F0E8)
private val SURFACE     = Color(0xFFFFFFFF)
private val SURFACE_ALT = Color(0xFFF0EBE1)
private val BORDER      = Color(0xFFDDD6C8)
private val TEXT_PRI    = Color(0xFF1A2332)
private val TEXT_SEC    = Color(0xFF5A6A7A)
private val TEXT_LABEL  = Color(0xFF8A9BB0)
private val ACCENT      = Color(0xFF1565C0)
private val HEADER_BG   = Color(0xFF1A2332)

private val ACC_HIGH    = Color(0xFF2E7D32)
private val ACC_MED     = Color(0xFFE65100)
private val ACC_LOW     = Color(0xFFC62828)
private val ACC_UNREL   = Color(0xFF6A1B9A)
private val ACC_NONE    = Color(0xFF546E7A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SensorDashboardScreen() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SensorDashboardScreen(vm: SensorViewModel = viewModel()) {
    val sensorList by vm.sensorDataList.collectAsStateWithLifecycle()
    val isPaused   by vm.isPaused.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HEADER_BG)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Sensor Explorer",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 21.sp,
                            color = Color(0xFFF5F0E8)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "${sensorList.size} sensors detected",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            color = Color(0xFF8A9BB0)
                        )
                    }

                    val btnBg by animateColorAsState(
                        if (isPaused) Color(0xFFC62828) else Color(0xFF1565C0),
                        animationSpec = tween(300), label = "btn"
                    )
                    Button(
                        onClick = { vm.togglePause() },
                        colors = ButtonDefaults.buttonColors(containerColor = btnBg),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Text(
                            if (isPaused) "▶  Resume" else "⏸  Pause",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                val statusBg  = if (isPaused) Color(0xFFC62828).copy(alpha = 0.2f)
                else          Color(0xFF2E7D32).copy(alpha = 0.2f)
                val statusDot = if (isPaused) Color(0xFFEF9A9A) else Color(0xFF81C784)
                val statusMsg = if (isPaused) "Updates paused" else "Live — updating in real time"

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusBg)
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(statusDot)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        statusMsg,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = statusDot
                    )
                }
            }
        },
        containerColor = BG
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 12.dp, end = 12.dp,
                top = padding.calculateTopPadding() + 10.dp,
                bottom = 20.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(sensorList, key = { it.sensor.name + it.sensor.type }) { data ->
                SensorCard(data)
            }
        }
    }
}

@Composable
fun SensorCard(data: SensorData) {
    val (accColor, accLabel) = when (data.accuracy) {
        "High"       -> ACC_HIGH  to "● High"
        "Medium"     -> ACC_MED   to "● Medium"
        "Low"        -> ACC_LOW   to "● Low"
        "Unreliable" -> ACC_UNREL to "● Unreliable"
        else         -> ACC_NONE  to "○ No Contact"
    }

    val typeLabel = getSensorTypeLabel(data.sensor.type)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SURFACE)
            .border(1.dp, BORDER, RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // ── Sensor Name + Accuracy Badge ──────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                data.sensor.name,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = TEXT_PRI,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(accColor.copy(alpha = 0.10f))
                    .border(1.dp, accColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    accLabel,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = accColor
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // ── VENDOR + TYPE side by side, each in their own card ────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetaCard(
                label = "VENDOR",
                value = data.sensor.vendor,
                modifier = Modifier.weight(1f)
            )
            MetaCard(
                label = "TYPE",
                value = typeLabel,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(12.dp))

        HorizontalDivider(color = BORDER, thickness = 1.dp)

        Spacer(Modifier.height(12.dp))

        // ── Live sensor values — chunked into rows of 3 ───────────────────
        if (data.values.isEmpty()) {
            Text(
                "Awaiting sensor data…",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = TEXT_LABEL
            )
        } else {
            val axisLabels = when {
                data.values.size >= 3 ->
                    listOf("X", "Y", "Z") + (3 until data.values.size).map { "[$it]" }
                data.values.size == 2 -> listOf("A", "B")
                else -> listOf("VAL")
            }

            val chunks = axisLabels.zip(data.values).chunked(3)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                chunks.forEach { chunk ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        chunk.forEach { (axis, value) ->
                            ValueBox(
                                axis = axis,
                                value = value,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        // Fill empty slots in last row so boxes keep even width
                        repeat(3 - chunk.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetaCard(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(SURFACE_ALT)
            .border(1.dp, BORDER, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            label,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = TEXT_LABEL,
            letterSpacing = 1.5.sp
        )
        Spacer(Modifier.height(3.dp))
        Text(
            value,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = TEXT_PRI,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ValueBox(axis: String, value: Float, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(SURFACE_ALT)
            .border(1.dp, BORDER, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            axis,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            color = ACCENT,
            letterSpacing = 2.sp
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "%.3f".format(value),
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = TEXT_PRI
        )
    }
}

fun getSensorTypeLabel(type: Int): String = when (type) {
    1  -> "Accelerometer"
    2  -> "Mag Field"
    3  -> "Orientation"
    4  -> "Gyroscope"
    5  -> "Light"
    6  -> "Pressure"
    7  -> "Temperature"
    8  -> "Proximity"
    9  -> "Gravity"
    10 -> "Linear Accel"
    11 -> "Rotation Vec"
    12 -> "Humidity"
    13 -> "Ambient Temp"
    14 -> "Mag Uncalib"
    15 -> "Game Rotation"
    16 -> "Gyro Uncalib"
    17 -> "Sig Motion"
    18 -> "Step Detector"
    19 -> "Step Counter"
    20 -> "Geo Rotation"
    21 -> "Heart Rate"
    28 -> "Heart Beat"
    32 -> "Accel Uncalib"
    else -> "Type #$type"
}