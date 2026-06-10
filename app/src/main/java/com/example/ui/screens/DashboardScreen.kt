package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.Chapter
import com.example.domain.model.ChapterData
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.PhysicsViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    viewModel: PhysicsViewModel,
    modifier: Modifier = Modifier
) {
    val userProgress by viewModel.userProgress.collectAsStateWithLifecycle()
    var selectedClassFilter by remember { mutableStateOf<Int?>(null) } // null = All, 11 = Class 11, 12 = Class 12

    // Daily physics challenge state
    var dailySolved by remember { mutableStateOf(false) }
    var selectedDailyAnswer by remember { mutableStateOf<Int?>(null) }
    var showExplanation by remember { mutableStateOf(false) }

    val xp = userProgress?.xp ?: 0
    val streak = userProgress?.streak ?: 1
    val completedList = userProgress?.completedChapters?.split(",")?.filter { it.isNotEmpty() } ?: emptyList()
    val badges = userProgress?.unlockedBadges?.split(",")?.filter { it.isNotEmpty() } ?: emptyList()

    val screenBg = if (viewModel.backgroundImageUri != null) Color.Transparent else Slate950

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(screenBg) // Elegant Dark Slate background or transparent
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
    ) {
        // Core Hub Title Block
        item {
            HeaderSection(viewModel = viewModel)
        }

        // Gamification Dashboard Card
        item {
            StatsCard(xp = xp, streak = streak, badgeCount = badges.size, badges = badges)
        }

        // Personalise Canvas Card (Wallpaper Selection)
        item {
            PersonaliseCanvasCard(viewModel = viewModel)
        }

        // Daily Challenge Card
        item {
            DailyChallengeCard(
                solved = dailySolved,
                selectedOption = selectedDailyAnswer,
                showExplanation = showExplanation,
                onAnswerSelected = { ansIndex ->
                    if (!dailySolved) {
                        selectedDailyAnswer = ansIndex
                        if (ansIndex == 1) { // Correct: Mass remains constant
                            viewModel.awardXP(50, "daily_solved")
                            dailySolved = true
                        }
                        showExplanation = true
                    }
                }
            )
        }

        // Syllabi Filter Tabs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterTabButton(
                    text = "All Chapters",
                    selected = selectedClassFilter == null,
                    onClick = { selectedClassFilter = null },
                    modifier = Modifier.weight(1f)
                )
                FilterTabButton(
                    text = "CBSE Class 11",
                    selected = selectedClassFilter == 11,
                    onClick = { selectedClassFilter = 11 },
                    modifier = Modifier.weight(1f)
                )
                FilterTabButton(
                    text = "CBSE Class 12",
                    selected = selectedClassFilter == 12,
                    onClick = { selectedClassFilter = 12 },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // NCERT Chapters List
        val filteredChapters = ChapterData.chapters.filter {
            selectedClassFilter == null || it.classLevel == selectedClassFilter
        }

        items(filteredChapters) { chapter ->
            val isCompleted = completedList.contains(chapter.id)
            ChapterCard(
                chapter = chapter,
                isCompleted = isCompleted,
                onSelectSim = {
                    viewModel.selectChapter(chapter, AppScreen.SIMULATION)
                },
                onSelectLab = {
                    viewModel.selectChapter(chapter, AppScreen.VIRTUAL_LAB)
                }
            )
        }
    }
}

@Composable
fun HeaderSection(viewModel: PhysicsViewModel) {
    val studentName = viewModel.studentName ?: "Student"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "NCERT CLASS 11 & 12 • PHYSICS",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Indigo400,
                letterSpacing = 2.5.sp
            )
            Text(
                text = "${studentName}'s Lab",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = (-0.5).sp
            )
            Text(
                text = "Welcome back, $studentName! Tap profile avatar to switch accounts.",
                fontSize = 12.sp,
                color = Slate400
            )
        }

        // Circular Face Portrait avatar in dashboard header!
        val bitmap = remember(viewModel.backgroundImageUri) {
            try {
                android.graphics.BitmapFactory.decodeFile(viewModel.backgroundImageUri)
            } catch (e: Exception) {
                null
            }
        }

        Box(
            modifier = Modifier
                .size(56.dp)
                .background(Slate900, CircleShape)
                .border(2.dp, Indigo500, CircleShape)
                .clickable {
                    viewModel.logout()
                },
            contentAlignment = Alignment.Center
        ) {
            if (bitmap != null) {
                androidx.compose.foundation.Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "My Portrait Profile. Tap to log out.",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            } else {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Face,
                        contentDescription = "Default Scholar voice profile. Tap to log out.",
                        tint = Indigo400,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StatsCard(xp: Int, streak: Int, badgeCount: Int, badges: List<String>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Slate800, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Slate900),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MY LAB PROGRESS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Indigo400,
                    letterSpacing = 1.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ElectricBolt,
                        contentDescription = "Streak Icon",
                        tint = Amber500
                    )
                    Text(
                        text = "$streak Day Streak",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Amber500
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // XP Score
                StatSubCard(
                    icon = Icons.Default.EmojiEvents,
                    iconTint = Amber500,
                    value = "$xp",
                    label = "Total XP Points",
                    modifier = Modifier.weight(1f)
                )

                // Badges Badge
                StatSubCard(
                    icon = Icons.Default.Shield,
                    iconTint = Indigo400,
                    value = "$badgeCount",
                    label = "Achievements",
                    modifier = Modifier.weight(1f)
                )
            }

            if (badges.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Unlocked Badges",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate400,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    badges.forEach { badge ->
                        val (icon, color) = when (badge) {
                            "Field Wizard" -> Icons.Default.Bolt to Amber500
                            "Kinematics King" -> Icons.Default.DirectionsRun to Sky400
                            "Optics Pioneer" -> Icons.Default.Visibility to Indigo400
                            "Energy Spark" -> Icons.Default.Star to Emerald500
                            else -> Icons.Default.WorkspacePremium to Rose400
                        }
                        BadgeBubble(name = badge, icon = icon, tint = color)
                    }
                }
            }
        }
    }
}

@Composable
fun StatSubCard(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Slate950, RoundedCornerShape(16.dp))
            .border(1.dp, Slate800, RoundedCornerShape(16.dp))
            .padding(12.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
            Text(
                text = label,
                fontSize = 11.sp,
                color = Slate500,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun BadgeBubble(name: String, icon: ImageVector, tint: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .background(tint.copy(alpha = 0.15f), RoundedCornerShape(32.dp))
            .border(1.dp, tint.copy(alpha = 0.4f), RoundedCornerShape(32.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = name,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun DailyChallengeCard(
    solved: Boolean,
    selectedOption: Int?,
    showExplanation: Boolean,
    onAnswerSelected: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, if (solved) Emerald500 else Indigo500, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Slate900)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = "Daily Icon",
                        tint = Indigo400
                    )
                    Text(
                        text = "CONCEPT CHALLENGE OF THE DAY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Indigo400,
                        letterSpacing = 1.sp
                    )
                }

                if (solved) {
                    Box(
                        modifier = Modifier
                            .background(Emerald500.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .border(1.dp, Emerald500.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "+50 XP Gained",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Emerald500
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "When an astronaut travels from Earth to Moon, how do their Mass and Weight variables transform?",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(12.dp))

            val options = listOf(
                "Both mass and weight decrease on the Moon",
                "Mass remains constant, weight decreases to 1/6th",
                "Weight remains constant, mass increases",
                "Both parameters remain strictly identical"
            )

            options.forEachIndexed { index, option ->
                val cardColor = when {
                    solved && index == 1 -> Color(0xFF065F46)
                    selectedOption == index && index != 1 -> Color(0xFF7F1D1D)
                    selectedOption == index -> Slate800
                    else -> Slate950
                }
                val actualBorder = if (solved && index == 1) Emerald500 else if (selectedOption == index && index != 1) Rose500 else Slate800

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(cardColor, RoundedCornerShape(12.dp))
                        .border(1.dp, actualBorder, RoundedCornerShape(12.dp))
                        .clickable(enabled = !solved) { onAnswerSelected(index) }
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = option,
                            fontSize = 13.sp,
                            color = if (solved && index == 1) Color(0xFFD1FAE5) else Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        if (solved && index == 1) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Correct",
                                tint = Emerald500
                            )
                        } else if (selectedOption == index && index != 1) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Incorrect",
                                tint = Rose500
                            )
                        }
                    }
                }
            }

            if (showExplanation) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Explanation: Mass is the measure of the actual amount of matter in a body, which is constant everywhere. Weight depends on gravity (W = m * g). Since moon's gravity is 1/6th of earth, weight decreases while mass is invariant.",
                    fontSize = 12.sp,
                    color = Slate400
                )
            }
        }
    }
}

@Composable
fun FilterTabButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(99.dp)) // pill shape
            .background(if (selected) Indigo500 else Slate900)
            .border(1.dp, if (selected) Indigo400 else Slate800.copy(alpha = 0.5f), RoundedCornerShape(99.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else Slate400,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ChapterCard(
    chapter: Chapter,
    isCompleted: Boolean,
    onSelectSim: () -> Unit,
    onSelectLab: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, if (isCompleted) Emerald500.copy(alpha = 0.5f) else Slate800, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Slate900)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "UNIT: ${chapter.unit.uppercase()}",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Sky400,
                    letterSpacing = 1.sp
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val badgeColor = when (chapter.difficulty) {
                        "Easy" -> Emerald500
                        "Medium" -> Amber500
                        else -> Rose400
                    }
                    Box(
                        modifier = Modifier
                            .background(badgeColor.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                            .border(1.dp, badgeColor.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = chapter.difficulty,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor
                        )
                    }

                    if (isCompleted) {
                        Box(
                            modifier = Modifier
                                .background(Emerald500.copy(alpha = 0.15f), CircleShape)
                                .padding(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Completed",
                                tint = Emerald500,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = chapter.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = (-0.3).sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = chapter.conceptSummary,
                fontSize = 13.sp,
                color = Slate400,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onSelectSim,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Indigo500),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Simulate",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Simulations", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onSelectLab,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Emerald500),
                    border = BorderStroke(1.dp, Emerald500),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Science,
                        contentDescription = "Virtual Lab",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Virtual Lab", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PersonaliseCanvasCard(viewModel: PhysicsViewModel) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: android.net.Uri? ->
        if (uri != null) {
            viewModel.selectAndCopyBackgroundImage(uri)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Slate800, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Slate900)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = "Canvas Icon",
                        tint = Indigo400
                    )
                    Text(
                        text = "APP CANVAS WALLPAPER",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Indigo400,
                        letterSpacing = 1.sp
                    )
                }

                if (viewModel.backgroundImageUri != null) {
                    Box(
                        modifier = Modifier
                            .background(Emerald500.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .border(1.dp, Emerald500.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "ACTIVE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Emerald500
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Personalise your virtual laboratory and simulation space by selecting your custom background photo.",
                fontSize = 13.sp,
                color = Slate400
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (viewModel.backgroundImageUri == null) {
                // Not set state
                Button(
                    onClick = { launcher.launch("image/*") },
                    colors = ButtonDefaults.buttonColors(containerColor = Indigo500),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = "Gallery",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Upload My Photo",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                // Set state controls (Thumbnail, Opacity slider, Reset)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Small thumbnail preview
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
                            contentDescription = "Background Thumb",
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, Slate800, RoundedCornerShape(8.dp)),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Slate950)
                                .border(1.dp, Slate800, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = Slate500)
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Blend Opacity",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate400
                        )
                        Slider(
                            value = viewModel.backgroundOpacity,
                            onValueChange = { viewModel.updateBackgroundOpacity(it) },
                            valueRange = 0.05f..0.60f,
                            colors = SliderDefaults.colors(
                                thumbColor = Indigo400,
                                activeTrackColor = Indigo400,
                                inactiveTrackColor = Slate800
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { launcher.launch("image/*") },
                        colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Change", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Change Photo", fontSize = 12.sp, color = Color.White)
                    }

                    OutlinedButton(
                        onClick = { viewModel.clearBackgroundImage() },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Rose500),
                        border = BorderStroke(1.dp, Rose500),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset Default", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
