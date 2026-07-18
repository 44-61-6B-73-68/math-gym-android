package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextStyle

// --- MAIN COMPOSE APP WRAPPER ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuantGymApp(viewModel: QuantViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val profile by viewModel.userProfile.collectAsState()
    val dailyProgress by viewModel.dailyProgress.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TrendingUp,
                            contentDescription = "Logo",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "MATH GYM",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }
                },
                navigationIcon = {
                    if (currentScreen != QuantScreen.Dashboard) {
                        IconButton(
                            onClick = { viewModel.navigateTo(QuantScreen.Dashboard) },
                            modifier = Modifier.testTag("back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                actions = {
                    // Quick profile status
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = "Streak",
                            tint = Color(0xFFFF9500),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "${profile.streak}d",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFFFF9500),
                            modifier = Modifier.padding(start = 2.dp, end = 12.dp)
                        )
                        Box(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), shape = CircleShape)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Lvl ${profile.level}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            if (currentScreen == QuantScreen.Dashboard || currentScreen == QuantScreen.SkillTree || currentScreen == QuantScreen.AICoach || currentScreen == QuantScreen.Techniques || currentScreen == QuantScreen.MistakesLedger) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    NavigationBarItem(
                        selected = currentScreen == QuantScreen.Dashboard,
                        onClick = { viewModel.navigateTo(QuantScreen.Dashboard) },
                        icon = { Icon(Icons.Filled.Dashboard, "Dashboard") },
                        label = { Text("DNA") },
                        modifier = Modifier.testTag("nav_dashboard")
                    )
                    NavigationBarItem(
                        selected = currentScreen == QuantScreen.SkillTree,
                        onClick = { viewModel.navigateTo(QuantScreen.SkillTree) },
                        icon = { Icon(Icons.Filled.AccountTree, "Skill Tree") },
                        label = { Text("Tree") },
                        modifier = Modifier.testTag("nav_skill_tree")
                    )
                    NavigationBarItem(
                        selected = currentScreen == QuantScreen.Techniques,
                        onClick = { viewModel.navigateTo(QuantScreen.Techniques) },
                        icon = { Icon(Icons.Filled.Lightbulb, "Techniques") },
                        label = { Text("Hacks") },
                        modifier = Modifier.testTag("nav_techniques")
                    )
                    NavigationBarItem(
                        selected = currentScreen == QuantScreen.MistakesLedger,
                        onClick = { viewModel.navigateTo(QuantScreen.MistakesLedger) },
                        icon = { Icon(Icons.Filled.Error, "Mistakes") },
                        label = { Text("Mistakes") },
                        modifier = Modifier.testTag("nav_mistakes")
                    )
                    NavigationBarItem(
                        selected = currentScreen == QuantScreen.AICoach,
                        onClick = { viewModel.navigateTo(QuantScreen.AICoach) },
                        icon = { Icon(Icons.Filled.Psychology, "AI Coach") },
                        label = { Text("Coach") },
                        modifier = Modifier.testTag("nav_ai_coach")
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "ScreenTransition"
            ) { targetScreen ->
                when (targetScreen) {
                    is QuantScreen.Dashboard -> DashboardScreen(profile, dailyProgress, viewModel)
                    is QuantScreen.SkillTree -> SkillTreeScreen(profile, viewModel)
                    is QuantScreen.MentalMathGym -> MentalMathGymScreen(viewModel)
                    is QuantScreen.SpeedRound -> SpeedRoundScreen(viewModel)
                    is QuantScreen.MarketPattern -> MarketPatternGameScreen(viewModel)
                    is QuantScreen.OptionIntuition -> OptionIntuitionGameScreen(viewModel)
                    is QuantScreen.ProbDungeon -> ProbabilityDungeonScreen(viewModel)
                    is QuantScreen.CustomDrillSetup -> CustomDrillSetupScreen(viewModel)
                    is QuantScreen.CustomDrill -> CustomDrillScreen(viewModel)
                    is QuantScreen.AICoach -> AICoachScreen(viewModel)
                    is QuantScreen.Achievements -> AchievementsScreen(viewModel)
                    is QuantScreen.Techniques -> TechniquesScreen(viewModel)
                    is QuantScreen.MistakesLedger -> MistakesLedgerScreen(viewModel)
                }
            }
        }
    }
}

// --- 1. DASHBOARD SCREEN ---
@Composable
fun QuantHackOfTheDayCard(viewModel: QuantViewModel) {
    val dailyHack by viewModel.dailyMathHack.collectAsState()

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = "Hack of the Day",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "MATH HACK OF THE DAY",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                dailyHack.first,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                dailyHack.second,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun DashboardScreen(
    profile: UserProfile,
    progress: DailyProgress,
    viewModel: QuantViewModel
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Quant Identity Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary
                                    )
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = profile.title.take(1),
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = profile.title.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Math Analyst",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        // XP Bar
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LinearProgressIndicator(
                                progress = { profile.xp / 100f },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(CircleShape),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.background
                            )
                            Text(
                                text = "${profile.xp}/100 XP",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(start = 8.dp),
                                color = LightGrey
                            )
                        }
                    }
                }
            }
        }

        // Hack of the Day
        item {
            QuantHackOfTheDayCard(viewModel)
        }

        // Daily Drills Streak Goals
        item {
            Text(
                text = "DAILY 15-MIN GYM STREAK",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
        item {
            DailyStreakProgress(
                math = progress.mathCompleted,
                prob = progress.probCompleted,
                stats = progress.statsCompleted,
                coding = progress.codingCompleted,
                finance = progress.financeCompleted
            )
        }

        // Quant DNA Radar Chart
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MATH DNA METRICS",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                IconButton(onClick = { viewModel.navigateTo(QuantScreen.Achievements) }) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = "Achievements",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
        item {
            RadarDnaChart(profile = profile)
        }

        // Action panel
        item {
            Button(
                onClick = { viewModel.navigateTo(QuantScreen.SkillTree) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("start_drills_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.PlayArrow, "Play")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "ENTER TRAINING COMPLEX",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// --- 2. SKILL TREE SCREEN ---
@Composable
fun SkillTreeScreen(profile: UserProfile, viewModel: QuantViewModel) {
    val nodes = listOf(
        SkillNode("Custom Math Drill", "Arithmetic custom speed drill settings", 1, "Mental Speed"),
        SkillNode("Mental Math Gym", "Master rapid percentage changes and logarithms", 1, "Mental Speed"),
        SkillNode("Probability", "Unlocks Expected value & Bayes' theorem", 2, "Probability"),
        SkillNode("Statistics", "Unlocks Distributions & Mean reverting formulas", 3, "Statistics"),
        SkillNode("Market Chart Simulator", "3s visual volatility and jump exercises", 4, "Market Intuition"),
        SkillNode("Option Intuition Game", "Master payoff diagrams & premium strategy shapes", 5, "Risk Thinking"),
        SkillNode("Probability Dungeon", "RPG card-style Bayes and EV battles", 6, "Mathematical Reasoning")
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        // Geometric vertical path line matching background line bg-[#E8DEF8]
        Spacer(
            modifier = Modifier
                .fillMaxHeight()
                .width(5.dp)
                .background(Color(0xFFE8DEF8))
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, Color(0xFFE8DEF8)),
                    modifier = Modifier.fillMaxWidth(0.95f)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "MATH SKILL TREE",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Complete preceding nodes to unlock senior topics",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LightGrey,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            items(nodes) { node ->
                val isUnlocked = profile.level >= node.levelRequired
                val isNextUp = isUnlocked && profile.level == node.levelRequired
                
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.TopEnd
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUnlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(
                            width = if (isNextUp) 3.dp else 1.dp,
                            color = if (isNextUp) MaterialTheme.colorScheme.primary else if (isUnlocked) Color(0xFFE8DEF8) else Color.Transparent
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = if (isNextUp) 6.dp else if (isUnlocked) 2.dp else 0.dp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = isUnlocked) {
                                when (node.name) {
                                    "Custom Math Drill" -> {
                                        viewModel.navigateTo(QuantScreen.CustomDrillSetup)
                                    }
                                    "Mental Math Gym" -> {
                                        viewModel.startMentalMathGym()
                                        viewModel.navigateTo(QuantScreen.MentalMathGym)
                                    }
                                    "Probability" -> {
                                        viewModel.startSpeedRound()
                                        viewModel.navigateTo(QuantScreen.SpeedRound)
                                    }
                                    "Statistics" -> {
                                        viewModel.startSpeedRound()
                                        viewModel.navigateTo(QuantScreen.SpeedRound)
                                    }
                                    "Market Chart Simulator" -> {
                                        viewModel.startMarketPatternGame()
                                        viewModel.navigateTo(QuantScreen.MarketPattern)
                                    }
                                    "Option Intuition Game" -> {
                                        viewModel.startOptionIntuitionGame()
                                        viewModel.navigateTo(QuantScreen.OptionIntuition)
                                    }
                                    "Probability Dungeon" -> {
                                        viewModel.startProbabilityDungeon()
                                        viewModel.navigateTo(QuantScreen.ProbDungeon)
                                    }
                                }
                            }
                            .testTag("node_${node.name.lowercase().replace(" ", "_")}")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .background(
                                        color = if (isNextUp) Color.White else if (isUnlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Gray.copy(alpha = 0.1f),
                                        shape = CircleShape
                                    )
                                    .border(
                                        width = if (isNextUp) 4.dp else 1.dp,
                                        color = if (isNextUp) MaterialTheme.colorScheme.primary else if (isUnlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) else Color.Transparent,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isNextUp) {
                                    Text(
                                        text = node.name.take(1).uppercase(),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                        )
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                        contentDescription = if (isUnlocked) "Unlocked" else "Locked",
                                        tint = if (isUnlocked) MaterialTheme.colorScheme.primary else LightGrey,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = node.name,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    ),
                                    color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else LightGrey
                                )
                                Text(
                                    text = node.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LightGrey
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Level required: ${node.levelRequired}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isUnlocked) MaterialTheme.colorScheme.secondary else LightGrey
                                )
                            }
                        }
                    }

                    if (isNextUp) {
                        Box(
                            modifier = Modifier
                                .offset(x = (-12).dp, y = (-8).dp)
                                .background(
                                    color = Color(0xFFFFB4AB), // Coral background
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "NEXT UP",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF690005),
                                    fontSize = 9.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- 3. MENTAL MATH GYM SCREEN ---
@Composable
fun MentalMathGymScreen(viewModel: QuantViewModel) {
    val mathQuestion by viewModel.mathQuestion.collectAsState()
    val mathUserAnswer by viewModel.mathUserAnswer.collectAsState()
    val mathFeedback by viewModel.mathFeedback.collectAsState()
    val mathTimeLeft by viewModel.mathTimeLeft.collectAsState()
    val mathStreak by viewModel.mathStreak.collectAsState()
    val mathDrillCount by viewModel.mathDrillCount.collectAsState()

    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Progress Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "DRILL PROGRESS: $mathDrillCount/5",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                "STREAK: $mathStreak 🔥",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        // Visual Countdown Timer Card
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (mathTimeLeft <= 2) MaterialTheme.colorScheme.error.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "TIME LIMIT",
                    style = MaterialTheme.typography.labelSmall,
                    color = LightGrey
                )
                Text(
                    text = "${mathTimeLeft}s",
                    style = MaterialTheme.typography.displayLarge,
                    color = if (mathTimeLeft <= 2) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Active Question
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mathQuestion,
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Input text field
        OutlinedTextField(
            value = mathUserAnswer,
            onValueChange = { viewModel.mathUserAnswer.value = it },
            placeholder = { Text("Answer...") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .testTag("math_answer_input"),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = LightGrey
            ),
            enabled = mathFeedback.isEmpty()
        )

        // Actions / feedback
        if (mathFeedback.isNotEmpty()) {
            Text(
                text = mathFeedback,
                style = MaterialTheme.typography.titleLarge,
                color = if (mathFeedback.contains("Correct")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            val mathDetailedSolution by viewModel.mathDetailedSolution.collectAsState()
            var showSolution by remember(mathQuestion) { mutableStateOf(false) }

            if (mathDetailedSolution.isNotEmpty()) {
                val context = androidx.compose.ui.platform.LocalContext.current
                Row(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { showSolution = !showSolution },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (showSolution) "HIDE SOLUTION" else "VIEW SOLUTION")
                    }
                    Button(
                        onClick = {
                            val prompt = "Explain this math interview question and its solution step-by-step: Question: $mathQuestion. Solution: $mathDetailedSolution"
                            val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                putExtra(android.content.Intent.EXTRA_TEXT, prompt)
                                type = "text/plain"
                            }
                            val shareIntent = android.content.Intent.createChooser(sendIntent, "Ask AI via...")
                            context.startActivity(shareIntent)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("ASK AI")
                    }
                }

                if (showSolution) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(0.9f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "DETAILED STEP-BY-STEP SOLUTION",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = mathDetailedSolution,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { 
                    keyboardController?.hide()
                    viewModel.nextMathDrill() 
                },
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(48.dp)
                    .testTag("math_next_button")
            ) {
                Text(if (mathDrillCount >= 5) "FINISH SESSION" else "NEXT DRILL")
            }
        } else {
            Button(
                onClick = { 
                    keyboardController?.hide()
                    viewModel.submitMathAnswer(mathUserAnswer) 
                },
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(48.dp)
                    .testTag("math_submit_button")
            ) {
                Text("SUBMIT")
            }
        }
    }
}

// --- 4. QUANT SPEED ROUND SCREEN ---
@Composable
fun SpeedRoundScreen(viewModel: QuantViewModel) {
    val speedQuestion by viewModel.speedQuestion.collectAsState()
    val speedOptions by viewModel.speedOptions.collectAsState()
    val speedFeedback by viewModel.speedFeedback.collectAsState()
    val speedRoundScore by viewModel.speedRoundScore.collectAsState()
    val speedRoundTimer by viewModel.speedRoundTimer.collectAsState()
    val isSpeedRoundActive by viewModel.isSpeedRoundActive.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Top status indicators
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SCORE: $speedRoundScore 🎯",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "TIMER: ${speedRoundTimer}s ⏱️",
                style = MaterialTheme.typography.labelLarge,
                color = if (speedRoundTimer <= 10) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
            )
        }

        if (isSpeedRoundActive) {
            // Active Quiz Round
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = speedQuestion,
                        style = MaterialTheme.typography.titleLarge,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Options list
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                speedOptions.forEach { option ->
                    Button(
                        onClick = { viewModel.submitSpeedAnswer(option) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(52.dp)
                            .testTag("speed_option_$option"),
                        shape = RoundedCornerShape(8.dp),
                        enabled = speedFeedback.isEmpty()
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Feedback popup
            if (speedFeedback.isNotEmpty()) {
                Text(
                    text = speedFeedback,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (speedFeedback.contains("Correct")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                val speedDetailedSolution by viewModel.speedDetailedSolution.collectAsState()
                var showSolution by remember(speedQuestion) { mutableStateOf(false) }

                if (speedDetailedSolution.isNotEmpty()) {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    Row(
                        modifier = Modifier.fillMaxWidth(0.9f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { showSolution = !showSolution },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (showSolution) "HIDE SOLUTION" else "VIEW SOLUTION")
                        }
                        Button(
                            onClick = {
                                val prompt = "Explain this math interview question and its solution step-by-step: Question: $speedQuestion. Solution: $speedDetailedSolution"
                                val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                    putExtra(android.content.Intent.EXTRA_TEXT, prompt)
                                    type = "text/plain"
                                }
                                val shareIntent = android.content.Intent.createChooser(sendIntent, "Ask AI via...")
                                context.startActivity(shareIntent)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("ASK AI")
                        }
                    }

                    if (showSolution) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth(0.9f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "DETAILED STEP-BY-STEP SOLUTION",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = speedDetailedSolution,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Finished Screen Summary
            Text(
                text = "SPEED ROUND OVER",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.primary
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth(0.8f)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("TOTAL SCORE", style = MaterialTheme.typography.labelSmall, color = LightGrey)
                    Text(
                        "$speedRoundScore Questions Correct",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "You earned ${speedRoundScore * 20} XP!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Button(
                onClick = { viewModel.navigateTo(QuantScreen.Dashboard) },
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(48.dp)
                    .testTag("speed_finish_button")
            ) {
                Text("RETURN TO COMPLEX")
            }
        }
    }
}

// --- 5. MARKET PATTERN GAME SCREEN ---
@Composable
fun MarketPatternGameScreen(viewModel: QuantViewModel) {
    val marketChartPoints by viewModel.marketChartPoints.collectAsState()
    val marketChartVisible by viewModel.marketChartVisible.collectAsState()
    val marketSelectedOption by viewModel.marketSelectedOption.collectAsState()
    val marketFeedback by viewModel.marketFeedback.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "MARKET PATTERN GAME",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Observe the financial trajectory and identify its underlying dynamic process",
            style = MaterialTheme.typography.bodyMedium,
            color = LightGrey,
            textAlign = TextAlign.Center
        )

        // Visual chart block or hidden block
        if (marketChartVisible) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                MarketPatternChart(points = marketChartPoints)
                
                // Overlay timer bar
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Transparent),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(
                        "MEMORIZING: 3s TRAJECTORY",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        } else {
            // Trajectory hidden, guess prompt
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.medium)
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), shape = MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.QueryStats,
                        contentDescription = "Hidden",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "TRAJECTORY HIDDEN",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Select process below",
                        style = MaterialTheme.typography.labelSmall,
                        color = LightGrey
                    )
                }
            }
        }

        // Process Guess Options
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            viewModel.marketOptionsList.forEach { option ->
                Button(
                    onClick = { viewModel.submitMarketPattern(option) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (marketSelectedOption == option) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        contentColor = if (marketSelectedOption == option) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(48.dp)
                        .testTag("market_option_${option.lowercase().replace(" ", "_")}"),
                    shape = RoundedCornerShape(8.dp),
                    enabled = marketSelectedOption == null
                ) {
                    Text(option, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Result and explanation
        if (marketFeedback.isNotEmpty()) {
            Text(
                text = marketFeedback,
                style = MaterialTheme.typography.titleMedium,
                color = if (marketFeedback.contains("Perfect")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            val marketDetailedSolution by viewModel.marketDetailedSolution.collectAsState()
            var showSolution by remember(marketFeedback) { mutableStateOf(false) }

            if (marketDetailedSolution.isNotEmpty()) {
                val context = androidx.compose.ui.platform.LocalContext.current
                Row(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { showSolution = !showSolution },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (showSolution) "HIDE SOLUTION" else "VIEW SOLUTION")
                    }
                    Button(
                        onClick = {
                            val prompt = "Explain this market microstructure pattern and its solution: Solution: $marketDetailedSolution"
                            val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                putExtra(android.content.Intent.EXTRA_TEXT, prompt)
                                type = "text/plain"
                            }
                            val shareIntent = android.content.Intent.createChooser(sendIntent, "Ask AI via...")
                            context.startActivity(shareIntent)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("ASK AI")
                    }
                }

                if (showSolution) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(0.9f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "DETAILED STEP-BY-STEP SOLUTION",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = marketDetailedSolution,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(0.9f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { viewModel.nextMarketRound() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("market_next_button")
                ) {
                    Text("NEXT CHART")
                }
                OutlinedButton(
                    onClick = { viewModel.navigateTo(QuantScreen.Dashboard) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("CLOSE")
                }
            }
        }
    }
}

// --- 6. OPTION INTUITION GAME SCREEN ---
@Composable
fun OptionIntuitionGameScreen(viewModel: QuantViewModel) {
    val payoffPoints by viewModel.optionPayoffPoints.collectAsState()
    val optionSelectedOption by viewModel.optionSelectedOption.collectAsState()
    val optionFeedback by viewModel.optionFeedback.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "OPTION INTUITION",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Examine the dynamic portfolio payoff diagram and identify the corresponding strategy configuration",
            style = MaterialTheme.typography.bodyMedium,
            color = LightGrey,
            textAlign = TextAlign.Center
        )

        // Plot custom canvas payoff diagram
        PayoffDiagram(points = payoffPoints)

        // Options List
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            viewModel.optionStrategiesList.forEach { option ->
                Button(
                    onClick = { viewModel.submitOptionStrategy(option) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (optionSelectedOption == option) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        contentColor = if (optionSelectedOption == option) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(48.dp)
                        .testTag("option_strategy_${option.lowercase().replace(" ", "_")}"),
                    shape = RoundedCornerShape(8.dp),
                    enabled = optionSelectedOption == null
                ) {
                    Text(option, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Result feedback
        if (optionFeedback.isNotEmpty()) {
            Text(
                text = optionFeedback,
                style = MaterialTheme.typography.titleMedium,
                color = if (optionFeedback.contains("Splendid")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            val optionDetailedSolution by viewModel.optionDetailedSolution.collectAsState()
            var showSolution by remember(optionFeedback) { mutableStateOf(false) }

            if (optionDetailedSolution.isNotEmpty()) {
                val context = androidx.compose.ui.platform.LocalContext.current
                Row(
                    modifier = Modifier.fillMaxWidth(0.9f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { showSolution = !showSolution },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (showSolution) "HIDE SOLUTION" else "VIEW SOLUTION")
                    }
                    Button(
                        onClick = {
                            val prompt = "Explain this option payoff structure and its detailed solution: Solution: $optionDetailedSolution"
                            val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                putExtra(android.content.Intent.EXTRA_TEXT, prompt)
                                type = "text/plain"
                            }
                            val shareIntent = android.content.Intent.createChooser(sendIntent, "Ask AI via...")
                            context.startActivity(shareIntent)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("ASK AI")
                    }
                }

                if (showSolution) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth(0.9f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "DETAILED STEP-BY-STEP SOLUTION",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = optionDetailedSolution,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(0.9f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { viewModel.nextOptionRound() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("option_next_button")
                ) {
                    Text("NEXT SCHEMATIC")
                }
                OutlinedButton(
                    onClick = { viewModel.navigateTo(QuantScreen.Dashboard) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("CLOSE")
                }
            }
        }
    }
}

// --- 7. PROBABILITY DUNGEON SCREEN ---
@Composable
fun ProbabilityDungeonScreen(viewModel: QuantViewModel) {
    val monsterName by viewModel.dungeonMonsterName.collectAsState()
    val monsterHp by viewModel.dungeonMonsterHp.collectAsState()
    val playerHp by viewModel.dungeonPlayerHp.collectAsState()
    val question by viewModel.dungeonQuestion.collectAsState()
    val options by viewModel.dungeonOptions.collectAsState()
    val feedback by viewModel.dungeonFeedback.collectAsState()
    val level by viewModel.dungeonLevel.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "PROBABILITY DUNGEON",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Floor $level/3 - Solve probability chests to defeat monsters!",
            style = MaterialTheme.typography.bodyMedium,
            color = LightGrey,
            textAlign = TextAlign.Center
        )

        // RPG Health Indicators
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Monster HP
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "👾 $monsterName",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text("$monsterHp/100 HP", style = MaterialTheme.typography.labelSmall)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { monsterHp / 100f },
                        color = Color(0xFFFF5E5B),
                        trackColor = MaterialTheme.colorScheme.background,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                    )
                }

                HorizontalDivider(color = LightGrey.copy(alpha = 0.2f), thickness = 1.dp)

                // Player HP
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "🛡️ Your Health",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text("$playerHp/100 HP", style = MaterialTheme.typography.labelSmall)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { playerHp / 100f },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.background,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                    )
                }
            }
        }

        // Active puzzle chest text
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Probability Chest:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = question,
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 22.sp
                )
            }
        }

        // Interactive Options
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            options.forEach { option ->
                Button(
                    onClick = { viewModel.submitDungeonAnswer(option) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(48.dp)
                        .testTag("dungeon_option_$option"),
                    shape = RoundedCornerShape(8.dp),
                    enabled = feedback.isEmpty()
                ) {
                    Text(option, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Battle output
        if (feedback.isNotEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = feedback,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (feedback.contains("CORRECT") || feedback.contains("VICTORY")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                val dungeonDetailedSolution by viewModel.dungeonDetailedSolution.collectAsState()
                var showSolution by remember(feedback) { mutableStateOf(false) }

                if (dungeonDetailedSolution.isNotEmpty()) {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    Row(
                        modifier = Modifier.fillMaxWidth(0.9f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { showSolution = !showSolution },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (showSolution) "HIDE SOLUTION" else "VIEW SOLUTION")
                        }
                        Button(
                            onClick = {
                                val prompt = "Explain this puzzle from a math interview perspective: Solution: $dungeonDetailedSolution"
                                val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                    putExtra(android.content.Intent.EXTRA_TEXT, prompt)
                                    type = "text/plain"
                                }
                                val shareIntent = android.content.Intent.createChooser(sendIntent, "Ask AI via...")
                                context.startActivity(shareIntent)
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("ASK AI")
                        }
                    }

                    if (showSolution) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth(0.9f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "DETAILED STEP-BY-STEP SOLUTION",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = dungeonDetailedSolution,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = { viewModel.advanceDungeon() },
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(48.dp)
                        .testTag("dungeon_advance_button")
                ) {
                    val buttonText = when {
                        monsterHp <= 0 && level >= 3 -> "CLAIM GLORY & RETURN"
                        playerHp <= 0 -> "RETURN TO GYM (DEFEATED)"
                        monsterHp <= 0 -> "PROCEED TO NEXT FLOOR"
                        else -> "CONTINUE BATTLE"
                    }
                    Text(buttonText)
                }
            }
        }
    }
}

// --- 8. AI MATH COACH SCREEN ---
@Composable
fun AICoachScreen(viewModel: QuantViewModel) {
    val coachFeedback by viewModel.coachFeedback.collectAsState()
    val isLoading by viewModel.isCoachLoading.collectAsState()
    val mistakeLogs by viewModel.mistakeLogs.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "AI MATH COACH",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Personalized analytical mentoring powered by Gemini AI",
            style = MaterialTheme.typography.bodyMedium,
            color = LightGrey,
            textAlign = TextAlign.Center
        )

        // Primary Coach Response Panel
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Psychology,
                        contentDescription = "Coach logo",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = "COACH ADVICE",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                } else {
                    Text(
                        text = coachFeedback,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 24.sp
                    )
                }
            }
        }

        // Mistake logs breakdown
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "RECENT INACCURACIES (${mistakeLogs.size})",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            if (mistakeLogs.isNotEmpty()) {
                TextButton(onClick = { viewModel.clearAllMistakes() }) {
                    Text("Clear Logs", color = MaterialTheme.colorScheme.error)
                }
            }
        }

        if (mistakeLogs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(MaterialTheme.colorScheme.surface, shape = MaterialTheme.shapes.medium),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No recorded mistakes! Clean sheets.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = LightGrey
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                mistakeLogs.take(5).forEach { log ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = log.topic.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = log.subTopic,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Q: ${log.question}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row {
                                Text(
                                    text = "Your Answer: ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = log.userAnswer.ifEmpty { "None" },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row {
                                Text(
                                    text = "Correct Answer: ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = log.correctAnswer,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 9. ACHIEVEMENTS SCREEN ---
@Composable
fun AchievementsScreen(viewModel: QuantViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "ACHIEVEMENTS",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(viewModel.achievements) { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.icon,
                            fontSize = 32.sp,
                            modifier = Modifier.padding(end = 16.dp)
                        )
                        Column {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = LightGrey
                            )
                        }
                    }
                }
            }
        }
    }
}

// Supporting Local Data Classes
data class SkillNode(
    val name: String,
    val description: String,
    val levelRequired: Int,
    val metricCategory: String
)

@Composable
fun TechniquesScreen(viewModel: QuantViewModel) {
    var expandedIndex by remember { mutableStateOf<Int?>(null) }
    
    val allTechniques = listOf(
        TechniqueItem(
            title = "FOIL Mental Multiplication",
            category = "Mental Speed Gym",
            summary = "Solve products like 17 × 18 in under 8 seconds.",
            formula = "(10 + a)(10 + b) = 100 + 10(a+b) + ab",
            trick = "Add the units digit of one number to the other number, multiply by 10, then add the product of the units digits.",
            example = "17 × 18:\n1. 17 + 8 = 25\n2. 25 × 10 = 250\n3. 7 × 8 = 56\n4. 250 + 56 = 306"
        ),
        TechniqueItem(
            title = "Rule of 72 (Compounding)",
            category = "Mental Speed Gym",
            summary = "Estimate compound doubling times instantly.",
            formula = "Doubling Time ≈ 72 / Interest Rate (%)",
            trick = "Divide 72 by the annual percentage rate to find exactly how long it takes to double your capital.",
            example = "Capital growing at 6% per annum:\nDoubling time = 72 / 6 = 12 years."
        ),
        TechniqueItem(
            title = "Expected Values of Trials",
            category = "Probability & Statistics",
            summary = "Solve expectation questions for game and dice events.",
            formula = "E[X] = Sum of (P_i * X_i)",
            trick = "Always calculate the net payoff by weighting each positive or negative outcome by its probability.",
            example = "Coin toss: Head = +10, Tail = -4:\nEV = (0.5 * 10) + (0.5 * -4) = 5 - 2 = +3."
        ),
        TechniqueItem(
            title = "Geometric First Success",
            category = "Mathematical Reasoning",
            summary = "Expected attempts until first success in independent trials.",
            formula = "E[X] = 1 / P",
            trick = "The expected number of trials for a success of probability P is simply its reciprocal.",
            example = "Dungeon door opens with P = 0.25:\nExpected attempts = 1 / 0.25 = 4 attempts."
        ),
        TechniqueItem(
            title = "Bayes' Theorem Shortcut",
            category = "Probability & Bayes",
            summary = "Calculate conditional risk P(A|B) under severe time pressure.",
            formula = "P(A|B) = P(B|A)*P(A) / P(B)",
            trick = "Use tabular counts or frequency formatting instead of abstract fraction calculations.",
            example = "Disease rate 1%, positive test accuracy 99%:\nOut of 10,000 cases, 100 are sick (99 test positive), 9,900 are well (99 test positive).\nTotal positives = 198. Posterior P(Sick|+) = 99 / 198 = 50%."
        ),
        TechniqueItem(
            title = "Mean Reversion OU properties",
            category = "Market Intuition",
            summary = "Understand trading oscillators and reversion parameters.",
            formula = "dx_t = θ(μ - x_t)dt + σdW_t",
            trick = "If price x_t deviates heavily from the historical mean μ, buy/sell targeting a return to mean.",
            example = "Asset mean is $100, current price is $80.\nθ is drift speed. Buy now anticipating convergence back up to $100."
        ),
        TechniqueItem(
            title = "Butterfly Spread Structure",
            category = "Option & Risk Thinking",
            summary = "Forming capped risk range-bound option portfolios.",
            formula = "Long 1 low Call + Short 2 mid Calls + Long 1 high Call",
            trick = "Forms a sharp symmetric upward peak. Highly profitable if stock settles exactly at the mid strike.",
            example = "Long 40 Call, Short two 50 Calls, Long 60 Call.\nPeak profit occurs at $50. Loss capped outside 40-60 range."
        ),
        TechniqueItem(
            title = "Iron Condor Structure",
            category = "Option & Risk Thinking",
            summary = "Forming horizontal high-probability option income credit spreads.",
            formula = "Short Put Spread + Short Call Spread (OTM)",
            trick = "Forms a mesa/flat-topped profile. Perfect for monetizing time decay (theta) in stagnant markets.",
            example = "Sell 45 Put, Buy 35 Put, Sell 55 Call, Buy 65 Call.\nMax profit (mesa top) between 45 and 55. Limited risk."
        )
    )

    val dailySeed = System.currentTimeMillis() / (1000 * 60 * 60 * 24)
    val techniques = remember(dailySeed) {
        val random = java.util.Random(dailySeed)
        allTechniques.shuffled(random).take(5)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "MATH TECHNIQUES & HACKS",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "Master professional mental math shortcuts, options layouts, and HFT estimation patterns.",
            style = MaterialTheme.typography.bodyMedium,
            color = LightGrey,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(techniques) { index, tech ->
                val isExpanded = expandedIndex == index
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedIndex = if (isExpanded) null else index }
                        .testTag("technique_card_$index"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isExpanded) MaterialTheme.colorScheme.primary else LightGrey.copy(alpha = 0.3f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tech.category.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = tech.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Icon(
                                imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = "Expand info",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        
                        Text(
                            text = tech.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = LightGrey,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        
                        if (isExpanded) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = LightGrey.copy(alpha = 0.2f)
                            )
                            
                            Text(
                                text = "THE MATHEMATICAL FORMULA",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = tech.formula,
                                style = MaterialTheme.typography.bodyLarge,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(bottom = 12.dp, top = 2.dp)
                            )
                            
                            Text(
                                text = "THE HACK / INTUITION",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = tech.trick,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(bottom = 12.dp, top = 2.dp)
                            )
                            
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "PRACTICAL RUNTHROUGH",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = tech.example,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class TechniqueItem(
    val title: String,
    val category: String,
    val summary: String,
    val formula: String,
    val trick: String,
    val example: String
)

@Composable
fun MistakesLedgerScreen(viewModel: QuantViewModel) {
    val mistakes by viewModel.mistakeLogs.collectAsState()
    val isReattemptActive by viewModel.isReattemptActive.collectAsState()
    val currentReattemptMistake by viewModel.currentReattemptMistake.collectAsState()
    val reattemptUserAnswer by viewModel.reattemptUserAnswer.collectAsState()
    val reattemptFeedback by viewModel.reattemptFeedback.collectAsState()
    val reattemptTimeLeft by viewModel.reattemptTimeLeft.collectAsState()
    
    var expandedMistakeId by remember { mutableStateOf<Int?>(null) }
    
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CONQUER YOUR MISTAKES",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Review past errors and re-solve them under timed pressure.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LightGrey
                    )
                }
                if (mistakes.isNotEmpty()) {
                    IconButton(
                        onClick = { viewModel.clearAllMistakes() },
                        modifier = Modifier.testTag("clear_mistakes_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
                            contentDescription = "Clear all",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (mistakes.isEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "🎉",
                            fontSize = 48.sp
                        )
                        Text(
                            text = "PERFECT LEDGER",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "No recorded errors! Keep maintaining this exceptional performance across your training sessions.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = LightGrey
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(mistakes, key = { it.id }) { mistake ->
                        val isExpanded = expandedMistakeId == mistake.id
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(width = 1.dp, color = LightGrey.copy(alpha = 0.2f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${mistake.topic.uppercase()} • ${mistake.subTopic.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = mistake.question,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "YOUR ANSWER",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LightGrey
                                        )
                                        Text(
                                            mistake.userAnswer,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.error,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "CORRECT ANSWER",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LightGrey
                                        )
                                        Text(
                                            mistake.correctAnswer,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                                
                                if (isExpanded) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 12.dp),
                                        color = LightGrey.copy(alpha = 0.2f)
                                    )
                                    Text(
                                        "DETAILED MATHEMATICAL SOLUTION",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        mistake.explanation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { expandedMistakeId = if (isExpanded) null else mistake.id },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(if (isExpanded) "HIDE EXPLANATION" else "VIEW SOLUTION")
                                    }
                                    Button(
                                        onClick = { viewModel.startReattempt(mistake) },
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .testTag("resolve_mistake_button_${mistake.id}"),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(Icons.Filled.Timer, contentDescription = "Time", modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("SOLVE TIMED")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        
        // TIMED RE-ATTEMPT OVERLAY / DIALOG
        if (isReattemptActive && currentReattemptMistake != null) {
            val curMistake = currentReattemptMistake!!
            Card(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(24.dp)
                    .clickable(enabled = false) {}, // absorb clicks
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "TIMED CHALLENGE",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { viewModel.closeReattempt() }) {
                            Icon(Icons.Filled.Close, "Close")
                        }
                    }
                    
                    Text(
                        text = "RE-SOLVE ERROR",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                    
                    // Timer Clock
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .background(
                                color = if (reattemptTimeLeft <= 3) MaterialTheme.colorScheme.error.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${reattemptTimeLeft}s",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (reattemptTimeLeft <= 3) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    }
                    
                    // Question
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = curMistake.question,
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(24.dp)
                                .fillMaxWidth()
                        )
                    }
                    
                    // Input Answer
                    OutlinedTextField(
                        value = reattemptUserAnswer,
                        onValueChange = { viewModel.reattemptUserAnswer.value = it },
                        placeholder = { Text("Enter correct answer...") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reattempt_answer_input"),
                        enabled = reattemptFeedback.isEmpty()
                    )
                    
                    // Feedback area
                    if (reattemptFeedback.isNotEmpty()) {
                        Text(
                            text = reattemptFeedback,
                            style = MaterialTheme.typography.titleLarge,
                            color = if (reattemptFeedback.contains("CORRECT")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        
                        Button(
                            onClick = { viewModel.closeReattempt() },
                            modifier = Modifier.fillMaxWidth(0.8f)
                        ) {
                            Text("DONE")
                        }
                    } else {
                        Button(
                            onClick = { viewModel.submitReattemptAnswer(reattemptUserAnswer) },
                            modifier = Modifier
                                .fillMaxWidth(0.8f)
                                .testTag("reattempt_submit_button")
                        ) {
                            Text("SUBMIT")
                        }
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomDrillSetupScreen(viewModel: QuantViewModel) {
    val addMin by viewModel.customAddMin.collectAsState()
    val addMax by viewModel.customAddMax.collectAsState()
    val subMin by viewModel.customSubMin.collectAsState()
    val subMax by viewModel.customSubMax.collectAsState()
    val mulMin by viewModel.customMulMin.collectAsState()
    val mulMax by viewModel.customMulMax.collectAsState()
    val mulMin2 by viewModel.customMulMin2.collectAsState()
    val mulMax2 by viewModel.customMulMax2.collectAsState()
    val divMin by viewModel.customDivMin.collectAsState()
    val divMax by viewModel.customDivMax.collectAsState()
    val divMin2 by viewModel.customDivMin2.collectAsState()
    val divMax2 by viewModel.customDivMax2.collectAsState()
    val duration by viewModel.customDuration.collectAsState()

    val addEnabled by viewModel.customAddEnabled.collectAsState()
    val subEnabled by viewModel.customSubEnabled.collectAsState()
    val mulEnabled by viewModel.customMulEnabled.collectAsState()
    val divEnabled by viewModel.customDivEnabled.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Math Drill Settings") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(QuantScreen.Dashboard) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Addition", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = addEnabled, onCheckedChange = { viewModel.customAddEnabled.value = it })
                    OutlinedTextField(value = addMin.toString(), onValueChange = { viewModel.customAddMin.value = it.toIntOrNull() ?: 0 }, modifier = Modifier.weight(1f), label = { Text("Min") })
                    Text(" to ", modifier = Modifier.padding(horizontal = 8.dp))
                    OutlinedTextField(value = addMax.toString(), onValueChange = { viewModel.customAddMax.value = it.toIntOrNull() ?: 0 }, modifier = Modifier.weight(1f), label = { Text("Max") })
                }
            }
            item {
                Text("Subtraction", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = subEnabled, onCheckedChange = { viewModel.customSubEnabled.value = it })
                    OutlinedTextField(value = subMin.toString(), onValueChange = { viewModel.customSubMin.value = it.toIntOrNull() ?: 0 }, modifier = Modifier.weight(1f), label = { Text("Min") })
                    Text(" to ", modifier = Modifier.padding(horizontal = 8.dp))
                    OutlinedTextField(value = subMax.toString(), onValueChange = { viewModel.customSubMax.value = it.toIntOrNull() ?: 0 }, modifier = Modifier.weight(1f), label = { Text("Max") })
                }
            }
            item {
                Text("Multiplication", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = mulEnabled, onCheckedChange = { viewModel.customMulEnabled.value = it })
                    OutlinedTextField(value = mulMin.toString(), onValueChange = { viewModel.customMulMin.value = it.toIntOrNull() ?: 0 }, modifier = Modifier.weight(1f), label = { Text("Min1") })
                    Text(" to ", modifier = Modifier.padding(horizontal = 4.dp))
                    OutlinedTextField(value = mulMax.toString(), onValueChange = { viewModel.customMulMax.value = it.toIntOrNull() ?: 0 }, modifier = Modifier.weight(1f), label = { Text("Max1") })
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(modifier = Modifier.width(48.dp)) // padding for checkbox
                    Text(" × ", modifier = Modifier.padding(horizontal = 8.dp))
                    OutlinedTextField(value = mulMin2.toString(), onValueChange = { viewModel.customMulMin2.value = it.toIntOrNull() ?: 0 }, modifier = Modifier.weight(1f), label = { Text("Min2") })
                    Text(" to ", modifier = Modifier.padding(horizontal = 4.dp))
                    OutlinedTextField(value = mulMax2.toString(), onValueChange = { viewModel.customMulMax2.value = it.toIntOrNull() ?: 0 }, modifier = Modifier.weight(1f), label = { Text("Max2") })
                }
            }
            item {
                Text("Division", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = divEnabled, onCheckedChange = { viewModel.customDivEnabled.value = it })
                    Text("Divisor: ")
                    OutlinedTextField(value = divMin.toString(), onValueChange = { viewModel.customDivMin.value = it.toIntOrNull() ?: 0 }, modifier = Modifier.weight(1f), label = { Text("Min") })
                    Text(" to ", modifier = Modifier.padding(horizontal = 4.dp))
                    OutlinedTextField(value = divMax.toString(), onValueChange = { viewModel.customDivMax.value = it.toIntOrNull() ?: 0 }, modifier = Modifier.weight(1f), label = { Text("Max") })
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(modifier = Modifier.width(48.dp))
                    Text("Multiplier: ")
                    OutlinedTextField(value = divMin2.toString(), onValueChange = { viewModel.customDivMin2.value = it.toIntOrNull() ?: 0 }, modifier = Modifier.weight(1f), label = { Text("Min") })
                    Text(" to ", modifier = Modifier.padding(horizontal = 4.dp))
                    OutlinedTextField(value = divMax2.toString(), onValueChange = { viewModel.customDivMax2.value = it.toIntOrNull() ?: 0 }, modifier = Modifier.weight(1f), label = { Text("Max") })
                }
            }
            item {
                Text("Duration (Seconds)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = duration.toString(),
                    onValueChange = { viewModel.customDuration.value = it.toIntOrNull() ?: 120 },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Button(
                    onClick = {
                        viewModel.startCustomDrill()
                        viewModel.navigateTo(QuantScreen.CustomDrill)
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text("START DRILL", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomDrillScreen(viewModel: QuantViewModel) {
    val timer by viewModel.customDrillTimer.collectAsState()
    val score by viewModel.customDrillScore.collectAsState()
    val question by viewModel.customDrillQuestion.collectAsState()
    val isActive by viewModel.isCustomDrillActive.collectAsState()
    
    var answerInput by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(question) {
        answerInput = ""
        focusRequester.requestFocus()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Math Drill") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(QuantScreen.CustomDrillSetup) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Score: $score", style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = "${timer}s",
                    style = MaterialTheme.typography.headlineMedium,
                    color = if (timer <= 10) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.height(48.dp))
            
            if (isActive) {
                Text(
                    text = question,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(32.dp))
                OutlinedTextField(
                    value = answerInput,
                    onValueChange = {
                        answerInput = it
                        if (it.trim() == viewModel.customDrillAnswer) {
                            viewModel.submitCustomDrillAnswer(it)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .focusRequester(focusRequester),
                    textStyle = TextStyle(fontSize = 32.sp, textAlign = TextAlign.Center),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    singleLine = true
                )
            } else {
                Text("Time's Up!", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(16.dp))
                Text("Final Score: $score", style = MaterialTheme.typography.headlineLarge)
                Spacer(modifier = Modifier.height(32.dp))
                Button(
                    onClick = {
                        viewModel.startCustomDrill()
                    },
                    modifier = Modifier.fillMaxWidth(0.8f).height(56.dp)
                ) {
                    Text("PLAY AGAIN", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
