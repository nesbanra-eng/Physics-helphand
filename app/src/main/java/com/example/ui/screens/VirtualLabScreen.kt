package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.LabObservationEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.PhysicsViewModel
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VirtualLabScreen(
    viewModel: PhysicsViewModel,
    modifier: Modifier = Modifier
) {
    val chapter = viewModel.selectedChapter ?: return
    val observations by viewModel.getObservationsForExperiment(chapter.id).collectAsStateWithLifecycle(initialValue = emptyList())

    var voltDialSetting by remember { mutableStateOf(4.0f) } // 1 to 10 V
    val circuitResistance = when (chapter.id) {
        "ohms_law" -> 20.0f
        "projectile_motion" -> 50.0f // representation
        "shm" -> 15.0f
        "coulombs_law" -> 10.0f
        else -> 30.0f
    }
    val currentReadout = voltDialSetting / circuitResistance

    // Viva state
    var selectedVivaAns by remember { mutableStateOf<Int?>(null) }
    var vivaSolved by remember { mutableStateOf(false) }

    val screenBg = if (viewModel.backgroundImageUri != null) Color.Transparent else Slate950
    val isWall = viewModel.backgroundImageUri != null
    val cardBg = if (isWall) Slate900.copy(alpha = 0.72f) else Slate900

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "VIRTUAL PHYSICS LAB",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Emerald500,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = "${chapter.title} Experiment",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = screenBg)
            )
        },
        containerColor = screenBg,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(screenBg)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
        ) {
            // Lab Introduction Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Slate800, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg)
                ) {
                    Row(
                        modifier = Modifier.padding(20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Science,
                            contentDescription = null,
                            tint = Emerald500,
                            modifier = Modifier.size(36.dp)
                        )
                        Column {
                            Text(
                                text = "EXPERIMENTAL OBJECTIVE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Emerald500
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Perform a controlled sweep of input values to construct an empirical database, calculate physical properties, and cross-validate laws against theoretical assumptions.",
                                fontSize = 13.sp,
                                color = Slate200
                            )
                        }
                    }
                }
            }

            // Workbench controls
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    border = BorderStroke(1.dp, Slate800)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "INTERACTIVE SIGNAL SOURCE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Emerald500,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Double Gauges (Voltmeter / Ammeter visualizers)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LabGauge(
                                name = "VOLTMETER (V)",
                                reading = String.format("%.2f V", voltDialSetting),
                                angleFraction = voltDialSetting / 10f,
                                modifier = Modifier.weight(1f)
                            )
                            LabGauge(
                                name = "AMMETER (A)",
                                reading = String.format("%.3e A", currentReadout),
                                angleFraction = (currentReadout * circuitResistance.toFloat()) / 10f,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Voltage Dial slider
                        Text(
                            text = "Source Amplitude (V_in): ${String.format("%.1fv", voltDialSetting)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Slider(
                            value = voltDialSetting,
                            onValueChange = { voltDialSetting = it },
                            valueRange = 1.0f..10.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = Emerald500,
                                activeTrackColor = Emerald500,
                                inactiveTrackColor = Slate800
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Trigger buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.recordObservation(
                                        experimentId = chapter.id,
                                        variableName = "Voltage",
                                        variableValue = voltDialSetting.toDouble(),
                                        observedName = "Current",
                                        observedValue = currentReadout.toDouble(),
                                        calculatedName = "Resistance",
                                        calculatedValue = circuitResistance.toDouble()
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Emerald500),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Record Point", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = { viewModel.clearObservations(chapter.id) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Rose500),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Rose500),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Clear Data", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Results Table
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Slate800, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "EMPIRICAL OBSERVATION TABLE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate200
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        if (observations.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No recorded findings. Dial values and click 'Record Point' above to generate reports.",
                                    fontSize = 12.sp,
                                    color = Slate500,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            // Header Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isWall) Slate950.copy(alpha = 0.65f) else Slate950)
                                    .padding(vertical = 8.dp, horizontal = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                TableCell(text = "Trial #", weight = 1f, isHeader = true)
                                TableCell(text = "Voltage (V)", weight = 2f, isHeader = true)
                                TableCell(text = "Current (A)", weight = 2f, isHeader = true)
                                TableCell(text = "Calc R (Ω)", weight = 2f, isHeader = true)
                            }

                            // Dynamic Entries
                            Column {
                                observations.take(10).forEachIndexed { index, obs ->
                                    val rawRowBg = if (index % 2 == 0) Slate900 else Slate950
                                    val rowBg = if (isWall) rawRowBg.copy(alpha = 0.55f) else rawRowBg
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(rowBg)
                                            .padding(vertical = 8.dp, horizontal = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        TableCell(text = "${index + 1}", weight = 1f)
                                        TableCell(text = String.format("%.2fV", obs.variableValue), weight = 2f)
                                        TableCell(text = String.format("%.4fA", obs.observedValue), weight = 2f)
                                        TableCell(text = String.format("%.1f Ω", obs.calculatedValue), weight = 2f)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Real-time Visual Regression Slope Graph
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isWall) Color(0xFF1E293B).copy(alpha = 0.72f) else Color(0xFF1E293B))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "EMPIRICAL SLOPE GRAPH (V vs I)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE2E8F0)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .background(if (isWall) Color(0xFF0F172A).copy(alpha = 0.55f) else Color(0xFF0F172A), RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                val padding = 30f

                                // Draw sub grids
                                drawLine(Color(0xFF334155), Offset(padding, h - padding), Offset(w - padding, h - padding), 2f)
                                drawLine(Color(0xFF334155), Offset(padding, padding), Offset(padding, h - padding), 2f)

                                if (observations.isNotEmpty()) {
                                    // Scale coords based on max voltage (10) and max current (10/resistance)
                                    val scaleX = (w - 2 * padding) / 0.5f // max current around 0.5A
                                    val scaleY = (h - 2 * padding) / 10f

                                    // Render data points
                                    observations.forEach { obs ->
                                        val pX = padding + obs.observedValue.toFloat() * scaleX
                                        val pY = h - padding - obs.variableValue.toFloat() * scaleY

                                        if (pX in padding..(w - padding) && pY in padding..(h - padding)) {
                                            drawCircle(
                                                color = Color(0xFF10B981),
                                                radius = 6f,
                                                center = Offset(pX, pY)
                                            )
                                        }
                                    }

                                    // Render line of regression
                                    val linePath = Path()
                                    linePath.moveTo(padding, h - padding)
                                    val maxValObs = observations.maxByOrNull { it.variableValue }
                                    if (maxValObs != null) {
                                        val endPX = padding + maxValObs.observedValue.toFloat() * scaleX
                                        val endPY = h - padding - maxValObs.variableValue.toFloat() * scaleY
                                        drawLine(
                                            color = Color(0xFF38BDF8),
                                            start = Offset(padding, h - padding),
                                            end = Offset(endPX, endPY),
                                            strokeWidth = 3f
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Oral Viva Concept verification
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isWall) Color(0xFF1E293B).copy(alpha = 0.72f) else Color(0xFF1E293B)),
                    border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "LAB ORAL VIVA CHALLENGE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "If we increase the temperature of a metallic resistance conductor significantly inside the lab, how will its resistance values shift?",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        val vivaOptions = listOf(
                            "Resistance is invariant to thermal parameters",
                            "Resistance increases due to high lattice scattering collisions",
                            "Resistance drops down linearly to zero",
                            "Resistance becomes imaginary"
                        )

                        vivaOptions.forEachIndexed { index, option ->
                            val isCorrect = index == 1
                            val rawCardColor = when {
                                vivaSolved && isCorrect -> Color(0xFF065F46)
                                selectedVivaAns == index && !isCorrect -> Color(0xFF7F1D1D)
                                selectedVivaAns == index -> Color(0xFF1E1E38)
                                else -> Color(0xFF0F172A)
                            }
                            val cardColor = if (isWall) rawCardColor.copy(alpha = 0.65f) else rawCardColor
                            val cardBorder = when {
                                vivaSolved && isCorrect -> Color(0xFF10B981)
                                selectedVivaAns == index && !isCorrect -> Color(0xFFEF4444)
                                selectedVivaAns == index -> Color(0xFF6366F1)
                                else -> Color(0xFF334155)
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(cardColor)
                                    .border(1.dp, cardBorder, RoundedCornerShape(10.dp))
                                    .clickable(enabled = !vivaSolved) {
                                        selectedVivaAns = index
                                        if (isCorrect) {
                                            viewModel.awardXP(30, "viva_conquered")
                                            vivaSolved = true
                                        }
                                    }
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = option, fontSize = 13.sp, color = Color.White, modifier = Modifier.weight(1f))
                                    if (vivaSolved && isCorrect) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF10B981))
                                    }
                                }
                            }
                        }

                        if (vivaSolved) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Viva Explanation: In metallic conductors, higher temperature increases kinetic agitation of lattice atoms, triggering more frequent electron collisions and scattering. This hinders the uniform electron flow, thereby increasing electrical resistance.",
                                fontSize = 12.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LabGauge(
    name: String,
    reading: String,
    angleFraction: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Color(0xFF0F172A), RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFF334155), RoundedCornerShape(16.dp))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = name, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
            Spacer(modifier = Modifier.height(8.dp))

            // Gauge needle Canvas representation
            Box(modifier = Modifier.size(70.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Math dial arc limits
                    val centerPt = Offset(w / 2f, h - 10f)
                    drawArc(
                        color = Color(0xFF1E293B),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(10f, 10f),
                        size = Size(w - 20f, h),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f)
                    )

                    // Draw green safety sweep limits
                    drawArc(
                        color = Color(0xFF10B981),
                        startAngle = 180f,
                        sweepAngle = 180f * angleFraction.coerceIn(0f..1f),
                        useCenter = false,
                        topLeft = Offset(10f, 10f),
                        size = Size(w - 20f, h),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f)
                    )

                    // Dial ticker needle vector
                    val needleAngleRad = Math.PI + angleFraction.coerceIn(0f..1f) * Math.PI
                    val needleLen = w / 2f - 14f
                    val endNeedleX = centerPt.x + needleLen * cos(needleAngleRad).toFloat()
                    val endNeedleY = centerPt.y + needleLen * sin(needleAngleRad).toFloat()

                    drawLine(
                        color = Color(0xFFF43F5E),
                        start = centerPt,
                        end = Offset(endNeedleX, endNeedleY),
                        strokeWidth = 3f
                    )
                    // Dial center pin holding pin
                    drawCircle(Color.White, radius = 5f, center = centerPt)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(text = reading, fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.White, fontFamily = FontFamily.Monospace)
        }
    }
}

@Composable
fun RowScope.TableCell(
    text: String,
    weight: Float,
    isHeader: Boolean = false
) {
    Text(
        text = text,
        modifier = Modifier.weight(weight).padding(4.dp),
        fontSize = if (isHeader) 11.sp else 12.sp,
        fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
        color = if (isHeader) Color(0xFF38BDF8) else Color.White,
        textAlign = TextAlign.Center
    )
}
