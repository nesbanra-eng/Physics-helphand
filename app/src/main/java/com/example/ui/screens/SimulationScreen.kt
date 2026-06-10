package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.Chapter
import com.example.domain.model.ChapterData
import com.example.domain.model.QuizQuestion
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.ChatMessage
import com.example.ui.viewmodel.PhysicsViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimulationScreen(
    viewModel: PhysicsViewModel,
    modifier: Modifier = Modifier
) {
    val chapter = viewModel.selectedChapter ?: return
    var activeTabIdx by remember { mutableStateOf(0) } // 0 = Concept, 1 = Simulator, 2 = Quiz

    val screenBg = if (viewModel.backgroundImageUri != null) Color.Transparent else Slate950

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = chapter.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "CBSE Class ${chapter.classLevel} • Physics",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Indigo400,
                            letterSpacing = 1.sp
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = screenBg
                )
            )
        },
        containerColor = screenBg,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // M3 Subtitle Tabs themed to match Elegant Dark
            TabRow(
                selectedTabIndex = activeTabIdx,
                containerColor = Slate900,
                contentColor = Indigo400,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[activeTabIdx]),
                        color = Indigo400
                    )
                }
            ) {
                Tab(
                    selected = activeTabIdx == 0,
                    onClick = { activeTabIdx = 0 },
                    text = { Text("1. Learn & AI", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.School, contentDescription = null) }
                )
                Tab(
                    selected = activeTabIdx == 1,
                    onClick = { activeTabIdx = 1 },
                    text = { Text("2. Simulate", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.QueryStats, contentDescription = null) }
                )
                Tab(
                    selected = activeTabIdx == 2,
                    onClick = { activeTabIdx = 2 },
                    text = { Text("3. Quiz Test", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.Assignment, contentDescription = null) }
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (activeTabIdx) {
                    0 -> ConceptLearningTab(chapter = chapter, viewModel = viewModel)
                    1 -> ActiveSimulationTab(chapter = chapter, viewModel = viewModel)
                    2 -> AssessmentQuizTab(chapter = chapter, viewModel = viewModel)
                }
            }
        }
    }
}

// ---------------------- TAB 1: THE CONCEPT & AI TUTOR ----------------------
@Composable
fun ConceptLearningTab(
    chapter: Chapter,
    viewModel: PhysicsViewModel
) {
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    var chatInput by remember { mutableStateOf("") }
    val listState = rememberScrollState()

    val isWall = viewModel.backgroundImageUri != null
    val cardBg = if (isWall) Slate900.copy(alpha = 0.75f) else Slate900
    val innerBg = if (isWall) Slate950.copy(alpha = 0.55f) else Slate950
    val formulaCardBg = if (isWall) Slate900.copy(alpha = 0.8f) else Slate900

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(listState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Learning Objectives Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Slate800, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "LEARNING OBJECTIVES",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Sky400,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                chapter.learningObjectives.forEach { objective ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("•", color = Sky400, fontWeight = FontWeight.Bold)
                        Text(
                            text = objective,
                            fontSize = 13.sp,
                            color = Slate200
                        )
                    }
                }
            }
        }

        // Equation Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = formulaCardBg),
            border = BorderStroke(1.dp, Indigo500.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "CORE FORMULA MATRICES",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Indigo400,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .background(innerBg, RoundedCornerShape(12.dp))
                        .padding(14.dp)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = chapter.formulaSymbol.replace("\\", ""),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF34D399),
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = chapter.formulaExplanation,
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Real-world application Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "EVERYDAY NATURAL EXAMPLE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF38BDF8)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Color(0xFF38BDF8)
                    )
                    Text(
                        text = chapter.realLifeExample,
                        fontSize = 13.sp,
                        color = Color(0xFFE2E8F0)
                    )
                }
            }
        }

        // Physics Guru AI Tutor Chat Segment (Personalized with User Face & Voice Speaking)
        val tutorCardBg = if (isWall) Color(0xFF111827).copy(alpha = 0.75f) else Color(0xFF111827)
        val chatBoxBg = if (isWall) Color(0xFF0F172A).copy(alpha = 0.65f) else Color(0xFF0F172A)

        val infiniteTransition = rememberInfiniteTransition(label = "voice_visualizer")
        val voicePulseScale by if (viewModel.isSpeaking) {
            infiniteTransition.animateFloat(
                initialValue = 1.0f,
                targetValue = 1.22f,
                animationSpec = infiniteRepeatable(
                    animation = tween(400, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "voice_pulse"
            )
        } else {
            remember { mutableStateOf(1.0f) }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, Color(0xFFA78BFA).copy(alpha = if (viewModel.isSpeaking) 0.85f else 0.4f), RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = tutorCardBg)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Speaking Glowing Avatar Frame (Your Face!)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(44.dp)
                        ) {
                            if (viewModel.isSpeaking) {
                                Box(
                                    modifier = Modifier
                                        .size((36 * voicePulseScale).dp)
                                        .background(Color(0xFFA78BFA).copy(alpha = 0.25f), CircleShape)
                                        .border(1.5.dp, Color(0xFFA78BFA).copy(alpha = 0.5f), CircleShape)
                                )
                            }

                            val bitmap = remember(viewModel.backgroundImageUri) {
                                try {
                                    android.graphics.BitmapFactory.decodeFile(viewModel.backgroundImageUri)
                                } catch (e: Exception) {
                                    null
                                }
                            }

                            if (bitmap != null) {
                                androidx.compose.foundation.Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "My Portrait Avatar",
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .border(2.dp, Color(0xFFA78BFA), CircleShape),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(Color(0xFFA78BFA).copy(alpha = 0.15f), CircleShape)
                                        .border(1.5.dp, Color(0xFFA78BFA), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Face,
                                        contentDescription = "Default Face Profile",
                                        tint = Color(0xFFA78BFA),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "ARNAB • PHYSICS TUTOR",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFA78BFA)
                                )
                                if (viewModel.isSpeaking) {
                                    Text(
                                        text = "SPEAKING",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF34D399),
                                        modifier = Modifier
                                            .background(Color(0xFF34D399).copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Answers class queries in my voice",
                                fontSize = 10.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }

                    // TTS Voice & Audio Wave Control Toolbar
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (viewModel.isSpeaking) {
                            IconButton(
                                onClick = { viewModel.stopSpeaking() },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeOff,
                                    contentDescription = "Stop Speech Synthesis",
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else if (chatMessages.any { it.isGuru }) {
                            IconButton(
                                onClick = {
                                    val lastResponse = chatMessages.lastOrNull { it.isGuru }?.message
                                    if (lastResponse != null) {
                                        viewModel.speak(lastResponse)
                                    }
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Read Aloud My Last Answer",
                                    tint = Color(0xFFA78BFA),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                viewModel.stopSpeaking()
                                viewModel.clearChatHistory()
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset Lab QA Discussion",
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Chat Messages Container
                Box(
                    modifier = Modifier
                        .height(240.dp)
                        .background(chatBoxBg, RoundedCornerShape(12.dp))
                        .padding(8.dp)
                ) {
                    val scrollState = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        chatMessages.forEach { msg ->
                            val msgBg = if (msg.isGuru) {
                                if (isWall) Color(0xFF1E293B).copy(alpha = 0.8f) else Color(0xFF1E293B)
                            } else {
                                Color(0xFF312E81)
                            }
                            val align = if (msg.isGuru) Alignment.Start else Alignment.End
                            val labelColor = if (msg.isGuru) Color(0xFFA78BFA) else Color(0xFF38BDF8)
                            val labelText = if (msg.isGuru) "Tutor Arnab" else "You"

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalAlignment = align
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (msg.isGuru) {
                                        // Display custom face next to messages!
                                        val rowBitmap = remember(viewModel.backgroundImageUri) {
                                            try {
                                                android.graphics.BitmapFactory.decodeFile(viewModel.backgroundImageUri)
                                            } catch (e: Exception) {
                                                null
                                            }
                                        }
                                        if (rowBitmap != null) {
                                            androidx.compose.foundation.Image(
                                                bitmap = rowBitmap.asImageBitmap(),
                                                contentDescription = null,
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clip(CircleShape),
                                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.Face,
                                                contentDescription = null,
                                                tint = Color(0xFFA78BFA),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = labelText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = labelColor
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .padding(top = 4.dp)
                                        .background(msgBg, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                        .widthIn(max = 260.dp)
                                ) {
                                    Text(
                                        text = msg.message,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        if (viewModel.isChatLoading) {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF1E293B), RoundedCornerShape(12.dp))
                                    .padding(8.dp)
                                    .width(80.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Thinking...",
                                    fontSize = 11.sp,
                                    color = Color(0xFFA78BFA),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Auto scroll chat to bottom when message arrives
                    LaunchedEffect(chatMessages.size, viewModel.isChatLoading) {
                        scrollState.scrollTo(scrollState.maxValue)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Input Box
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it },
                        placeholder = { Text("Ask why gravity behaves so...", fontSize = 13.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFA78BFA),
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedContainerColor = Color(0xFF0F172A),
                            unfocusedContainerColor = Color(0xFF0F172A),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            if (chatInput.isNotBlank()) {
                                viewModel.stopSpeaking()
                                viewModel.sendMessageToTutor(chatInput)
                                chatInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA78BFA)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("send_button"),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = Color(0xFF0F172A)
                        )
                    }
                }
            }
        }
    }
}


// ---------------------- TAB 2: INTERACTIVE SIMULATORS ----------------------
@Composable
fun ActiveSimulationTab(
    chapter: Chapter,
    viewModel: PhysicsViewModel
) {
    val scrollState = rememberScrollState()
    var simCompletedXpAwarded by remember { mutableStateOf(false) }
    val isWall = viewModel.backgroundImageUri != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Render the correct Canvas Simulation and sliders based on chapter selection
        when (chapter.id) {
            "projectile_motion" -> ProjectileSimulation(
                isWall = isWall,
                onInteraction = {
                    if (!simCompletedXpAwarded) {
                        viewModel.awardXP(40, "projectile_level_1")
                        simCompletedXpAwarded = true
                    }
                }
            )
            "shm" -> ShimSimulation(
                isWall = isWall,
                onInteraction = {
                    if (!simCompletedXpAwarded) {
                        viewModel.awardXP(40, "shm_level_1")
                        simCompletedXpAwarded = true
                    }
                }
            )
            "coulombs_law" -> CoulombSimulation(
                isWall = isWall,
                onInteraction = {
                    if (!simCompletedXpAwarded) {
                        viewModel.awardXP(40, "coulomb_level_1")
                        simCompletedXpAwarded = true
                    }
                }
            )
            "ray_optics" -> RayOpticsSimulation(
                isWall = isWall,
                onInteraction = {
                    if (!simCompletedXpAwarded) {
                        viewModel.awardXP(40, "optics_level_1")
                        simCompletedXpAwarded = true
                    }
                }
            )
            else -> {
                // Default: Fallback Ohm's law simulator
                DefaultOhmSimulator(
                    isWall = isWall,
                    onInteraction = {
                        if (!simCompletedXpAwarded) {
                            viewModel.awardXP(40, "ohms_level_1")
                            simCompletedXpAwarded = true
                        }
                    }
                )
            }
        }
    }
}


// 1. PROJECTILE MOTION ENGINE
@Composable
fun ProjectileSimulation(isWall: Boolean = false, onInteraction: () -> Unit) {
    var u by remember { mutableStateOf(20f) } // 5 to 40
    var angleTheta by remember { mutableStateOf(45f) } // 10 to 80
    var gravityG by remember { mutableStateOf(10f) }   // 5 to 20

    // Compute parameters
    val rad = Math.toRadians(angleTheta.toDouble())
    val maxHeight = ((u * u * sin(rad) * sin(rad)) / (2 * gravityG)).toFloat()
    val range = ((u * u * sin(2 * rad)) / gravityG).toFloat()
    val timeOfFlight = ((2 * u * sin(rad)) / gravityG).toFloat()

    // Animation progress
    var animProgress by remember { mutableStateOf(0f) }
    var isPlaying by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var animationJob by remember { mutableStateOf<Job?>(null) }

    fun startLaunch() {
        onInteraction()
        animationJob?.cancel()
        isPlaying = true
        animProgress = 0f
        animationJob = scope.launch {
            val steps = 100
            for (step in 0..steps) {
                animProgress = step.toFloat() / steps
                delay(15)
            }
            isPlaying = false
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = if (isWall) Color(0xFF1E293B).copy(alpha = 0.72f) else Color(0xFF1E293B)),
        border = BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "PROJECTILE TRAJECTORY LAB",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF38BDF8)
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Canvas Animation (2D Coordinate System)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(if (isWall) Color(0xFF0F172A).copy(alpha = 0.55f) else Color(0xFF0F172A), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val canvasW = size.width
                    val canvasH = size.height
                    val padding = 30f

                    // Draw grid/coordinates
                    drawLine(
                        color = Color(0xFF334155),
                        start = Offset(padding, canvasH - padding),
                        end = Offset(canvasW - padding, canvasH - padding),
                        strokeWidth = 3f
                    )
                    drawLine(
                        color = Color(0xFF334155),
                        start = Offset(padding, padding),
                        end = Offset(padding, canvasH - padding),
                        strokeWidth = 3f
                    )

                    // Trajectory plotting: y(x) = x * tan(θ) - (g * x^2) / (2 * u^2 * cos^2(θ))
                    val trajectoryPath = Path()
                    trajectoryPath.moveTo(padding, canvasH - padding)

                    // Find scaling coefficients
                    val xMaxDisplay = max(range * 1.2f, 10f)
                    val yMaxDisplay = max(maxHeight * 1.5f, 5f)
                    val scaleX = (canvasW - 2 * padding) / xMaxDisplay
                    val scaleY = (canvasH - 2 * padding) / yMaxDisplay

                    val numPoints = 100
                    for (i in 0..numPoints) {
                        val currX = (i.toFloat() / numPoints) * range
                        if (currX <= range) {
                            val currY = currX * tan(rad).toFloat() - (gravityG * currX * currX) / (2 * u * u * cos(rad).toFloat() * cos(rad).toFloat())
                            val pX = padding + currX * scaleX
                            val pY = canvasH - padding - currY * scaleY
                            trajectoryPath.lineTo(pX, pY)
                        }
                    }

                    drawPath(
                        path = trajectoryPath,
                        color = Color(0xFF38BDF8).copy(alpha = 0.5f),
                        style = Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)))
                    )

                    // Animate Ball position
                    if (animProgress > 0) {
                        val animatedX = animProgress * range
                        val animatedY = animatedX * tan(rad).toFloat() - (gravityG * animatedX * animatedX) / (2 * u * u * cos(rad).toFloat() * cos(rad).toFloat())
                        val bulletX = padding + animatedX * scaleX
                        val bulletY = canvasH - padding - animatedY * scaleY

                        // Draw projectile ball
                        drawCircle(
                            color = Color(0xFF34D399),
                            radius = 12f,
                            center = Offset(bulletX, bulletY)
                        )

                        // Draw instantaneous velocity vector arrow!
                        val vx = u * cos(rad).toFloat()
                        val vy = u * sin(rad).toFloat() - gravityG * (animProgress * timeOfFlight)
                        val angle = atan2(vy.toDouble(), vx.toDouble())
                        val arrowLength = 50f
                        val arrowX = bulletX + arrowLength * cos(angle).toFloat()
                        val arrowY = bulletY - arrowLength * sin(angle).toFloat()

                        drawLine(
                            color = Color(0xFFFBBF24),
                            start = Offset(bulletX, bulletY),
                            end = Offset(arrowX, arrowY),
                            strokeWidth = 4f
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Launch button
            Button(
                onClick = { startLaunch() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Launch, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isPlaying) "Re-launch Projectile" else "Launch Projectile Ball",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sliders & Values
            SimSlider(
                label = "Initial Speed u (${u.toInt()} m/s)",
                valRange = 10f..40f,
                value = u,
                onValueChange = { u = it; onInteraction() }
            )
            SimSlider(
                label = "Launch Angle θ (${angleTheta.toInt()}°)",
                valRange = 10f..80f,
                value = angleTheta,
                onValueChange = { angleTheta = it; onInteraction() }
            )
            SimSlider(
                label = "Local Gravity g (${gravityG.toInt()} m/s²)",
                valRange = 5f..20f,
                value = gravityG,
                onValueChange = { gravityG = it; onInteraction() }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Calculated Parameters Dashboard
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatField(name = "Max Height (H)", valStr = String.format("%.2fm", maxHeight), modifier = Modifier.weight(1f))
                StatField(name = "Range (R)", valStr = String.format("%.2fm", range), modifier = Modifier.weight(1f))
                StatField(name = "Time of Flight (T)", valStr = String.format("%.2fs", timeOfFlight), modifier = Modifier.weight(1f))
            }
        }
    }
}


// 2. SIMPLE HARMONIC MOTION (SHM) SPRING ENGINE
@Composable
fun ShimSimulation(isWall: Boolean = false, onInteraction: () -> Unit) {
    var m by remember { mutableStateOf(2.0f) } // 0.5 to 5.0 kg
    var k by remember { mutableStateOf(40f) }   // 10 to 100 N/m
    var aMax by remember { mutableStateOf(40f) } // Amplitude

    // SHM calculations
    val omega = sqrt(k / m)
    val timePeriod = (2 * PI / omega)

    // Animation timer ticker
    val infiniteTransition = rememberInfiniteTransition(label = "shm_ticker")
    val tickerTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = timePeriod.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (timePeriod * 1000).toInt(), easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shm_ticker_time"
    )

    // Compute dynamic parameters at current tick
    val displacementX = aMax * cos(omega * tickerTime)
    val instantaneousVelocity = -aMax * omega * sin(omega * tickerTime)
    val instantaneousAccel = -aMax * omega * omega * cos(omega * tickerTime)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = if (isWall) Color(0xFF1E293B).copy(alpha = 0.72f) else Color(0xFF1E293B)),
        border = BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "SPRING-MASS MECHANICAL RESONATOR",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFA78BFA)
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Spring Canvas rendering
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .background(if (isWall) Color(0xFF0F172A).copy(alpha = 0.55f) else Color(0xFF0F172A), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val canvasW = size.width
                    val canvasH = size.height

                    val fixedWallX = 40f
                    val meanPosX = canvasW / 2f
                    val currentMassX = meanPosX + displacementX

                    // 1. Draw heavy rigid wall lines
                    drawLine(
                        color = Color(0xFFF43F5E),
                        start = Offset(fixedWallX, 20f),
                        end = Offset(fixedWallX, canvasH - 20f),
                        strokeWidth = 6f
                    )
                    // Draw decorative hash marks along the fixed wall
                    for (y in 20..(canvasH - 20).toInt() step 15) {
                        drawLine(
                            color = Color(0xFFF43F5E).copy(alpha = 0.5f),
                            start = Offset(fixedWallX, y.toFloat()),
                            end = Offset(fixedWallX - 12f, y + 8f),
                            strokeWidth = 2f
                        )
                    }

                    // 2. Draw supporting horizontal guideline / ground track
                    drawLine(
                        color = Color(0xFF334155),
                        start = Offset(fixedWallX, canvasH / 2f + 40f),
                        end = Offset(canvasW - 20f, canvasH / 2f + 40f),
                        strokeWidth = 2f
                    )

                    // 3. Draw Spring coil lines connecting wall to block
                    val springPath = Path()
                    springPath.moveTo(fixedWallX, canvasH / 2f)
                    val coils = 12
                    val springLength = currentMassX - fixedWallX

                    for (i in 0..coils) {
                        val xi = fixedWallX + (i.toFloat() / coils) * springLength
                        val yi = if (i == 0 || i == coils) {
                            canvasH / 2f
                        } else {
                            canvasH / 2f + (if (i % 2 == 0) -30f else 30f)
                        }
                        springPath.lineTo(xi, yi)
                    }

                    drawPath(
                        path = springPath,
                        color = Color(0xFFA78BFA),
                        style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    // 4. Draw Mass Block Card
                    val boxW = 80f
                    val boxH = 60f
                    drawRect(
                        color = Color(0xFF38BDF8),
                        topLeft = Offset(currentMassX, canvasH / 2f - boxH / 2f),
                        size = Size(boxW, boxH)
                    )

                    // Draw mass label text on the block
                    // Since drawText requires native canvas, we draw a small decorative weight symbol
                    drawCircle(
                        color = Color(0xFF0F172A),
                        radius = 12f,
                        center = Offset(currentMassX + boxW / 2f, canvasH / 2f)
                    )

                    // 5. Draw Mean / equilibrium position marker line
                    drawLine(
                        color = Color(0xFF34D399).copy(alpha = 0.5f),
                        start = Offset(meanPosX + boxW / 2f, canvasH / 2f - 40f),
                        end = Offset(meanPosX + boxW / 2f, canvasH / 2f + 40f),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f))
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sliders
            SimSlider(
                label = "Load Mass m (${String.format("%.1f", m)} kg)",
                valRange = 0.5f..5.0f,
                value = m,
                onValueChange = { m = it; onInteraction() }
            )
            SimSlider(
                label = "Spring Stiffness k (${k.toInt()} N/m)",
                valRange = 10f..100f,
                value = k,
                onValueChange = { k = it; onInteraction() }
            )
            SimSlider(
                label = "Amplitude A (${aMax.toInt()} mm)",
                valRange = 15f..60f,
                value = aMax,
                onValueChange = { aMax = it; onInteraction() }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Dynamic Parameters Readout
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatField(name = "Displacement X", valStr = String.format("%.1fmm", displacementX), modifier = Modifier.weight(1f))
                StatField(name = "Velocity v", valStr = String.format("%.1fm/s", instantaneousVelocity / 15f), modifier = Modifier.weight(1f))
                StatField(name = "Acceleration a", valStr = String.format("%.1fm/s²", instantaneousAccel / 200f), modifier = Modifier.weight(1f))
            }
        }
    }
}


// 3. COULOMB'S electrostatic FORCE ENGINE
@Composable
fun CoulombSimulation(isWall: Boolean = false, onInteraction: () -> Unit) {
    var q1 by remember { mutableStateOf(5.0f) } // -10.0 to +10.0 uC
    var q2 by remember { mutableStateOf(-5.0f) } // -10.0 to +10.0 uC
    var r by remember { mutableStateOf(250f) }   // Distance 100 to 450 px

    // Compute Force force: F = k * |q1 * q2| / r^2
    // Let's scale constant for visualization
    val kConstant = 1200000f
    val fMagnitude = (kConstant * abs(q1 * q2)) / (r * r)
    val isAttractive = (q1 * q2) < 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = if (isWall) Color(0xFF1E293B).copy(alpha = 0.72f) else Color(0xFF1E293B)),
        border = BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "COULOMB ELECTROSTATIC FORCE FIELD",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF38BDF8)
            )
            Spacer(modifier = Modifier.height(12.dp))

            // 1. Force visualizer Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .background(if (isWall) Color(0xFF0F172A).copy(alpha = 0.55f) else Color(0xFF0F172A), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val canvasH = size.height
                    val canvasW = size.width

                    // Position of Charge 1 (left centered)
                    val q1X = canvasW / 2f - r / 2f
                    val q1Y = canvasH / 2f

                    // Position of Charge 2 (right centered)
                    val q2X = canvasW / 2f + r / 2f
                    val q2Y = canvasH / 2f

                    // Render field lines or potential glow
                    if (isAttractive) {
                        // Draw attractive field loops connecting them
                        val loopForce = min(fMagnitude, 40f)
                        for (i in 1..4) {
                            val path = Path()
                            path.moveTo(q1X, q1Y)
                            // quadratic bezier curve connecting charges
                            val ctrlX = canvasW / 2f
                            val ctrlY = q1Y + (if (i % 2 == 0) -20f else 20f) * i * 1.5f
                            path.quadraticTo(ctrlX, ctrlY, q2X, q2Y)
                            drawPath(
                                path = path,
                                color = Color(0xFF10B981).copy(alpha = 0.15f),
                                style = Stroke(width = 3f)
                            )
                        }
                    }

                    // Draw Charge 1 Sphere
                    val radius1 = 20f + abs(q1) * 1.5f
                    val color1 = if (q1 >= 0) Color(0xFFEF4444) else Color(0xFF3B82F6)
                    drawCircle(
                        color = color1,
                        radius = radius1,
                        center = Offset(q1X, q1Y)
                    )
                    // Draw Charge label
                    drawCircle(
                        color = Color.White,
                        radius = 4f,
                        center = Offset(q1X, q1Y)
                    )

                    // Draw Charge 2 Sphere
                    val radius2 = 20f + abs(q2) * 1.5f
                    val color2 = if (q2 >= 0) Color(0xFFEF4444) else Color(0xFF3B82F6)
                    drawCircle(
                        color = color2,
                        radius = radius2,
                        center = Offset(q2X, q2Y)
                    )
                    // Draw Charge label
                    drawCircle(
                        color = Color.White,
                        radius = 4f,
                        center = Offset(q2X, q2Y)
                    )

                    // 2. Draw Force vectors (Arrows viz)
                    val arrowScaleFactor = min(fMagnitude * 50f, 150f)
                    if (arrowScaleFactor > 5f) {
                        if (isAttractive) {
                            // q1 force vector arrows pointing right towards q2
                            drawForceArrow(
                                from = Offset(q1X + radius1 + 8f, q1Y),
                                to = Offset(q1X + radius1 + 8f + arrowScaleFactor, q1Y),
                                color = Color(0xFF34D399)
                            )
                            // q2 force vector arrow pointing left towards q1
                            drawForceArrow(
                                from = Offset(q2X - radius2 - 8f, q2Y),
                                to = Offset(q2X - radius2 - 8f - arrowScaleFactor, q2Y),
                                color = Color(0xFF34D399)
                            )
                        } else {
                            // Repulsive vector arrows pointing outwards
                            drawForceArrow(
                                from = Offset(q1X - radius1 - 8f, q1Y),
                                to = Offset(q1X - radius1 - 8f - arrowScaleFactor, q1Y),
                                color = Color(0xFFEF4444)
                            )
                            drawForceArrow(
                                from = Offset(q2X + radius2 + 8f, q2Y),
                                to = Offset(q2X + radius2 + 8f + arrowScaleFactor, q2Y),
                                color = Color(0xFFEF4444)
                            )
                        }
                    }

                    // Dimension distance line below
                    val markerY = canvasH - 30f
                    drawLine(
                        color = Color(0xFF64748B),
                        start = Offset(q1X, markerY),
                        end = Offset(q2X, markerY),
                        strokeWidth = 2f
                    )
                    // Tick bars
                    drawLine(color = Color(0xFF64748B), start = Offset(q1X, markerY - 8f), end = Offset(q1X, markerY + 8f), strokeWidth = 2f)
                    drawLine(color = Color(0xFF64748B), start = Offset(q2X, markerY - 8f), end = Offset(q2X, markerY + 8f), strokeWidth = 2f)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Graphing visualizer - Real-time plot F vs r (Inverse square!)
            Text(
                text = "FORCE ANALYSIS VS DISTANCE PLOT",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF94A3B8)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(Color(0xFF0F172A), RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Draw axis axes
                    drawLine(Color(0xFF334155), Offset(10f, 10f), Offset(10f, h - 10f), 2f)
                    drawLine(Color(0xFF334155), Offset(10f, h - 10f), Offset(w - 10f, h - 10f), 2f)

                    // Draw Coulomb 1/r² curve
                    val path = Path()
                    path.moveTo(20f, 15f)
                    val xMin = 100f
                    val xMax = 450f
                    val samplePoints = 50
                    for (i in 0..samplePoints) {
                        val sampleR = xMin + (i.toFloat() / samplePoints) * (xMax - xMin)
                        // F = scale / r^2
                        val sampleF = (kConstant * abs(q1 * q2)) / (sampleR * sampleR)
                        val xOffset = 10f + (sampleR / 450f) * (w - 30f)
                        val yOffset = h - 10f - min((sampleF / 10f) * (h - 20f), h - 15f)
                        if (i == 0) path.moveTo(xOffset, yOffset) else path.lineTo(xOffset, yOffset)
                    }

                    drawPath(path, color = Color(0xFFA78BFA), style = Stroke(width = 3f))

                    // Draw highlight dot at current distance r coordinates
                    val currX = 10f + (r / 450f) * (w - 30f)
                    val currY = h - 10f - min((fMagnitude / 10f) * (h - 20f), h - 15f)
                    drawCircle(Color(0xFF34D399), radius = 6f, center = Offset(currX, currY))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Controls Sliders
            SimSlider(
                label = "Charge q1 (${String.format("%.1f", q1)} μC)",
                valRange = -10f..10f,
                value = q1,
                onValueChange = { q1 = it; onInteraction() }
            )
            SimSlider(
                label = "Charge q2 (${String.format("%.1f", q2)} μC)",
                valRange = -10f..10f,
                value = q2,
                onValueChange = { q2 = it; onInteraction() }
            )
            SimSlider(
                label = "Distance (r) (${r.toInt()} pm)",
                valRange = 100f..450f,
                value = r,
                onValueChange = { r = it; onInteraction() }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Numeric Outcome Displays
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatField(
                    name = "Interaction Type",
                    valStr = if (isAttractive) "ATTRACTIVE (Force < 0)" else "REPULSIVE (Force > 0)",
                    modifier = Modifier.weight(1.5f)
                )
                StatField(
                    name = "Force Magnitude F",
                    valStr = String.format("%.2f N", fMagnitude),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// Arrow helper extension for Coulomb vector visualization
private fun DrawScope.drawForceArrow(from: Offset, to: Offset, color: Color) {
    drawLine(color = color, start = from, end = to, strokeWidth = 4f)
    val angle = atan2((to.y - from.y).toDouble(), (to.x - from.x).toDouble())
    val arrowSize = 14f

    val arrowP1 = Offset(
        to.x - arrowSize * cos(angle + Math.PI / 6).toFloat(),
        to.y - arrowSize * sin(angle + Math.PI / 6).toFloat()
    )
    val arrowP2 = Offset(
        to.x - arrowSize * cos(angle - Math.PI / 6).toFloat(),
        to.y - arrowSize * sin(angle - Math.PI / 6).toFloat()
    )

    drawLine(color = color, start = to, end = arrowP1, strokeWidth = 3f)
    drawLine(color = color, start = to, end = arrowP2, strokeWidth = 3f)
}


// 4. RAY OPTICS INTERACTIVE LENS RAY-TRACING
@Composable
fun RayOpticsSimulation(isWall: Boolean = false, onInteraction: () -> Unit) {
    var uObj by remember { mutableStateOf(200f) }   // Object distance u from lens
    var fFocal by remember { mutableStateOf(100f) } // Focal length (Positive = Convex, Negative = Concave)

    // Ray Optics calculation: Thin Lens Equation: 1/v - 1/u = 1/f -> 1/v = 1/f + 1/u -> 1/v = (u + f)/(u*f)
    // Note that standard lens convention u is negative inside calculation
    val standardU = -uObj
    val imageV = if (standardU + fFocal != 0f) {
        (standardU * fFocal) / (standardU + fFocal)
    } else {
        1000f // Infinity
    }
    // Magnification m = v / u (which becomes imageHeight = magnification * objectHeight)
    val magnification = if (standardU != 0f) imageV / standardU else 1f

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = if (isWall) Color(0xFF1E293B).copy(alpha = 0.72f) else Color(0xFF1E293B)),
        border = BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "THIN LENS RAY TRACING LAB",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE2E8F0)
            )
            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(if (isWall) Color(0xFF0F172A).copy(alpha = 0.55f) else Color(0xFF0F172A), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val H = size.height
                    val W = size.width

                    val opticalCenter = W / 2f
                    val axisY = H / 2f

                    // Draw horizontal principal axis
                    drawLine(Color(0xFF334155).copy(alpha = 0.5f), Offset(10f, axisY), Offset(W - 10f, axisY), 3f)

                    // Draw lens center vertical line
                    drawLine(Color(0xFF64748B), Offset(opticalCenter, 20f), Offset(opticalCenter, H - 20f), 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f)))

                    // Draw focal point markers
                    val focusColor = Color(0xFFA78BFA)
                    drawCircle(focusColor, radius = 5f, center = Offset(opticalCenter - fFocal, axisY))
                    drawCircle(focusColor, radius = 5f, center = Offset(opticalCenter + fFocal, axisY))
                    drawCircle(focusColor, radius = 5f, center = Offset(opticalCenter - 2 * fFocal, axisY))
                    drawCircle(focusColor, radius = 5f, center = Offset(opticalCenter + 2 * fFocal, axisY))

                    // Draw Convex vs Concave glass curvature guide
                    if (fFocal >= 0) {
                        // Curved bulging arrow representations of convex biconcave lens
                        val lensPath = Path()
                        lensPath.moveTo(opticalCenter - 15f, axisY - 70f)
                        lensPath.quadraticTo(opticalCenter, axisY, opticalCenter - 15f, axisY + 70f)
                        lensPath.lineTo(opticalCenter + 15f, axisY + 70f)
                        lensPath.quadraticTo(opticalCenter, axisY, opticalCenter + 15f, axisY - 70f)
                        lensPath.close()
                        drawPath(lensPath, Color(0xFF38BDF8).copy(alpha = 0.25f))
                    } else {
                        // Concave inward curve representation
                        val lensPath = Path()
                        lensPath.moveTo(opticalCenter - 20f, axisY - 70f)
                        lensPath.lineTo(opticalCenter + 20f, axisY - 70f)
                        lensPath.quadraticTo(opticalCenter, axisY, opticalCenter + 20f, axisY + 70f)
                        lensPath.lineTo(opticalCenter - 20f, axisY + 70f)
                        lensPath.quadraticTo(opticalCenter, axisY, opticalCenter - 20f, axisY - 70f)
                        lensPath.close()
                        drawPath(lensPath, Color(0xFFEF4444).copy(alpha = 0.2f))
                    }

                    // Draw Object (vertical arrow at opticalCenter - u)
                    val objHeight = 50f
                    val objX = opticalCenter - uObj
                    val objTopY = axisY - objHeight
                    drawLine(Color(0xFF34D399), Offset(objX, axisY), Offset(objX, objTopY), 4f)
                    // object arrow head
                    drawLine(Color(0xFF34D399), Offset(objX, objTopY), Offset(objX - 6f, objTopY + 12f), 3f)
                    drawLine(Color(0xFF34D399), Offset(objX, objTopY), Offset(objX + 6f, objTopY + 12f), 3f)

                    // Draw Ray 1: Parallel, then through focus
                    val rayParallelColor = Color(0xFFFBBF24)
                    drawLine(rayParallelColor.copy(alpha = 0.8f), Offset(objX, objTopY), Offset(opticalCenter, objTopY), 3f)
                    drawLine(rayParallelColor.copy(alpha = 0.8f), Offset(opticalCenter, objTopY), Offset(opticalCenter + fFocal, axisY), 3f)

                    // Draw Image arrow, if v exists and fits display boundaries
                    val isVirtual = imageV < 0
                    val imgX = opticalCenter + imageV
                    val imgHeight = objHeight * magnification
                    val imgTopY = axisY - imgHeight

                    val displayImgX = max(min(imgX, W - 20f), 20f)
                    val displayImgTopY = min(max(imgTopY, 15f), H - 15f)

                    val imgColor = if (isVirtual) Color(0xFFEF4444) else Color(0xFF38BDF8)
                    // Draw Image body
                    drawLine(
                        color = imgColor,
                        start = Offset(displayImgX, axisY),
                        end = Offset(displayImgX, displayImgTopY),
                        strokeWidth = 4f,
                        pathEffect = if (isVirtual) PathEffect.dashPathEffect(floatArrayOf(5f,5f)) else null
                    )

                    // Image arrow head (handling erect vs inverted orientation)
                    val headDir = if (imgHeight >= 0) -1f else 1f
                    drawLine(imgColor, Offset(displayImgX, displayImgTopY), Offset(displayImgX - 6f, displayImgTopY - headDir * 12f), 3f)
                    drawLine(imgColor, Offset(displayImgX, displayImgTopY), Offset(displayImgX + 6f, displayImgTopY - headDir * 12f), 3f)

                    // Ray 2: Through optical center O straight
                    drawLine(Color(0xFFF43F5E).copy(alpha = 0.8f), Offset(objX, objTopY), Offset(opticalCenter, axisY), 2.5f)
                    drawLine(Color(0xFFF43F5E).copy(alpha = 0.8f), Offset(opticalCenter, axisY), Offset(displayImgX, displayImgTopY), 2.5f)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sliders Controls
            SimSlider(
                label = "Object Distance u (${uObj.toInt()} cm)",
                valRange = 50f..300f,
                value = uObj,
                onValueChange = { uObj = it; onInteraction() }
            )
            SimSlider(
                label = "Lens Focal f (${fFocal.toInt()} cm)",
                valRange = 40f..180f,
                value = fFocal,
                onValueChange = { fFocal = it; onInteraction() }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Calculated Outputs
            val description = if (imageV < 0) "VIRTUAL, ERECT, MAGNIFIED" else "REAL, INVERTED"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatField(name = "Image Location v", valStr = String.format("%.1f cm", imageV), modifier = Modifier.weight(1f))
                StatField(name = "Linear Magnification (m)", valStr = String.format("%.2f x", magnification), modifier = Modifier.weight(1f))
                StatField(name = "Visual Properties", valStr = description, modifier = Modifier.weight(1.5f))
            }
        }
    }
}


// FALLBACK: DEFAULT OHM'S LAW INTERACTIVE LAB (Class 12 Electromagnetism)
@Composable
fun DefaultOhmSimulator(isWall: Boolean = false, onInteraction: () -> Unit) {
    var voltageInput by remember { mutableStateOf(5.0f) } // 0V to 15V
    var resistanceChoice by remember { mutableStateOf(50f) } // 10 to 100 Ohms

    val currentOutput = voltageInput / resistanceChoice

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = if (isWall) Color(0xFF1E293B).copy(alpha = 0.72f) else Color(0xFF1E293B)),
        border = BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "VOLTMETER & AMMETER CIRCUIT BENCH",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE2E8F0)
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Render a circuit schematics / interactive breadboard mockup
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(if (isWall) Color(0xFF0F172A).copy(alpha = 0.55f) else Color(0xFF0F172A), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    val cx = w / 2f
                    val cy = h / 2f

                    // Draw an elliptical loop representing the wire loop
                    drawOval(
                        color = Color(0xFF64748B),
                        topLeft = Offset(40f, 40f),
                        size = Size(w - 80f, h - 80f),
                        style = Stroke(width = 4f)
                    )

                    // Draw Battery Symbol (top)
                    val batteryX = cx
                    val batteryY = 40f
                    drawLine(Color(0xFF34D399), Offset(batteryX - 15f, batteryY), Offset(batteryX + 15f, batteryY), 6f)
                    drawLine(Color(0xFF34D399), Offset(batteryX - 25f, batteryY + 10f), Offset(batteryX + 25f, batteryY + 10f), 3f)

                    // Draw Voltmeter Circle (bottom)
                    val voltX = cx
                    val voltY = h - 40f
                    drawCircle(Color(0xFF38BDF8), radius = 20f, center = Offset(voltX, voltY))
                    // Draw Resistor zig-zag (left)
                    val resX = 40f
                    val resY = cy
                    val resPath = Path()
                    resPath.moveTo(resX, resY - 20f)
                    resPath.lineTo(resX - 10f, resY - 10f)
                    resPath.lineTo(resX + 10f, resY)
                    resPath.lineTo(resX - 10f, resY + 10f)
                    resPath.lineTo(resX + 10f, resY + 20f)
                    drawPath(resPath, Color(0xFFEF4444), style = Stroke(width = 4f, join = StrokeJoin.Miter))

                    // Dynamic electrons visual (moving dots representing current)
                    val numElectrons = 5
                    val currentTimeMillis = System.currentTimeMillis()
                    val speedScale = max(currentOutput * 1200f, 400f)
                    val loopProgress = (currentTimeMillis % speedScale.toLong()) / speedScale

                    for (i in 0 until numElectrons) {
                        val phase = (loopProgress + (i.toFloat() / numElectrons)) % 1.0f
                        // Project along ellipse
                        val tRad = phase * 2 * PI
                        val elX = cx + (w / 2f - 40f) * cos(tRad).toFloat()
                        val elY = cy + (h / 2f - 40f) * sin(tRad).toFloat()
                        drawCircle(Color(0xFFFBFE3B), radius = 6f, center = Offset(elX, elY))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sliders Controls
            SimSlider(
                label = "Input Electric Voltage V (${voltageInput} Volts)",
                valRange = 1.0f..15.0f,
                value = voltageInput,
                onValueChange = { voltageInput = it; onInteraction() }
            )
            SimSlider(
                label = "Circuit Resistance R (${resistanceChoice.toInt()} Ohms)",
                valRange = 10f..150f,
                value = resistanceChoice,
                onValueChange = { resistanceChoice = it; onInteraction() }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Outputs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatField(name = "Resultant Current (I)", valStr = String.format("%.3f Amps", currentOutput), modifier = Modifier.weight(1f))
                StatField(name = "Electric Power P", valStr = String.format("%.2f Watts", voltageInput * currentOutput), modifier = Modifier.weight(1f))
            }
        }
    }
}


// Resuable slider and outcome components to preserve clean architecture
@Composable
fun SimSlider(
    label: String,
    valRange: ClosedFloatingPointRange<Float>,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valRange,
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFF38BDF8),
                activeTrackColor = Color(0xFF38BDF8)
            )
        )
    }
}

@Composable
fun StatField(name: String, valStr: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(Color(0xFF0F172A), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Column {
            Text(text = name, fontSize = 10.sp, color = Color(0xFF64748B))
            Text(text = valStr, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}


// ---------------------- TAB 3: QUIZ CORE ASSESSMENT AREA ----------------------
@Composable
fun AssessmentQuizTab(
    chapter: Chapter,
    viewModel: PhysicsViewModel
) {
    val quizList = ChapterData.quizzes[chapter.id] ?: return
    var userAnswers by remember { mutableStateOf(mutableMapOf<Int, Int>()) }
    var quizSubmitted by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "ASSESSMENT MODULE & CBSE PYQs",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF38BDF8),
            letterSpacing = 1.sp
        )

        quizList.forEachIndexed { qIdx, question ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                border = BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Question ${qIdx + 1} of ${quizList.size}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF94A3B8)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = question.question,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(11.dp))

                    question.options.forEachIndexed { oIdx, option ->
                        val selected = userAnswers[qIdx] == oIdx
                        val isCorrectOption = question.correctIndex == oIdx
                        val cardBg = when {
                            quizSubmitted && isCorrectOption -> Color(0xFF065F46)
                            quizSubmitted && selected && !isCorrectOption -> Color(0xFF7F1D1D)
                            selected -> Color(0xFF1E1E38)
                            else -> Color(0xFF0F172A)
                        }
                        val cardBorder = when {
                            quizSubmitted && isCorrectOption -> Color(0xFF10B981)
                            quizSubmitted && selected && !isCorrectOption -> Color(0xFFEF4444)
                            selected -> Color(0xFF6366F1)
                            else -> Color(0xFF334155)
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(cardBg)
                                .border(1.dp, cardBorder, RoundedCornerShape(10.dp))
                                .clickable(enabled = !quizSubmitted) {
                                    val map = userAnswers.toMutableMap()
                                    map[qIdx] = oIdx
                                    userAnswers = map
                                }
                                .padding(12.dp)
                        ) {
                            Text(
                                text = option,
                                fontSize = 13.sp,
                                color = Color.White
                            )
                        }
                    }

                    if (quizSubmitted) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF0F172A), RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "Guru Explanation: ${question.explanation}",
                                fontSize = 11    .sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                }
            }
        }

        if (!quizSubmitted) {
            Button(
                onClick = {
                    if (userAnswers.size == quizList.size) {
                        var score = 0
                        quizList.forEachIndexed { idx, q ->
                            if (userAnswers[idx] == q.correctIndex) {
                                score++
                            }
                        }
                        viewModel.saveQuizResult(chapter.id, score, quizList.size)
                        quizSubmitted = true
                    }
                },
                enabled = userAnswers.size == quizList.size,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit Answers & Collect XP", fontWeight = FontWeight.Bold, color = Color.White)
            }
        } else {
            Button(
                onClick = {
                    userAnswers = mutableMapOf()
                    quizSubmitted = false
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3b82f6)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Retry Quiz Practice", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
