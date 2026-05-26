package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.NutritionViewModel
import com.example.ui.Translations
import com.example.ui.components.WeightHistoryGraph
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: NutritionViewModel = viewModel()
            val profile by viewModel.userProfile.collectAsState()
            val isDark = profile?.isDarkTheme ?: false

            com.example.ui.theme.MyApplicationTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (profile == null) {
                        OnboardingScreen(viewModel)
                    } else {
                        MainScreenLayout(viewModel, profile!!)
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingScreen(viewModel: NutritionViewModel) {
    var name by remember { mutableStateOf("") }
    var weightStr by remember { mutableStateOf("") }
    var heightStr by remember { mutableStateOf("") }
    var ageStr by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Male") }
    var goal by remember { mutableStateOf("WEIGHT_LOSS") }
    var language by remember { mutableStateOf("en") }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .statusBarsPadding()
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        
        // Brand Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Health Logo",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Harshan's Nutritracker",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Language Toggle Badge
        Button(
            onClick = { language = if (language == "en") "ta" else "en" },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            shape = RoundedCornerShape(20.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(text = if (language == "en") "மாற்று / Switch to Tamil" else "Switch to English", fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = Translations.get("setup_title", language),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(Translations.get("your_name", language)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("name_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = weightStr,
                    onValueChange = { weightStr = it },
                    label = { Text(Translations.get("your_weight", language)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weight_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = heightStr,
                    onValueChange = { heightStr = it },
                    label = { Text(Translations.get("your_height", language)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("height_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = ageStr,
                    onValueChange = { ageStr = it },
                    label = { Text(Translations.get("your_age", language)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("age_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Gender Toggle
                Text(
                    text = Translations.get("gender", language),
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    val isMale = gender == "Male"
                    Button(
                        onClick = { gender = "Male" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isMale) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (isMale) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .padding(end = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(Translations.get("male", language))
                    }
                    Button(
                        onClick = { gender = "Female" },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isMale) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (!isMale) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .padding(start = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(Translations.get("female", language))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Fitness Goal Selector
                Text(
                    text = Translations.get("fitness_goal", language),
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                val goals = listOf(
                    "WEIGHT_LOSS" to "goal_weight_loss",
                    "WEIGHT_GAIN" to "goal_weight_gain",
                    "MUSCLE_BUILDING" to "goal_muscle_building",
                    "MAINTENANCE" to "goal_maintenance"
                )

                goals.forEach { (gKey, labelKey) ->
                    val isSelected = goal == gKey
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .background(
                                color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { goal = gKey }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { goal = gKey },
                            colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = Translations.get(labelKey, language),
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val w = weightStr.toFloatOrNull()
                        val h = heightStr.toFloatOrNull()
                        val a = ageStr.toIntOrNull()
                        if (name.isBlank() || w == null || h == null || a == null) {
                            Toast.makeText(context, "Please configure all attributes correctly", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.setupUserProfile(name, w, h, a, gender, goal)
                            viewModel.updateProfileLanguage(language)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("initialize_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(text = Translations.get("save_profile", language), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun MainScreenLayout(viewModel: NutritionViewModel, profile: UserProfileEntity) {
    var selectedTab by remember { mutableStateOf(0) }
    val language = profile.language

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        topBar = {
            TopAppBarCompact(viewModel, profile)
        },
        bottomBar = {
            NavigationBarCompact(selectedTab, language) { tab ->
                selectedTab = tab
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> DashboardView(viewModel, profile)
                1 -> LogFoodView(viewModel, profile)
                2 -> RecipesView(viewModel, profile)
                3 -> ProfileSettingsView(viewModel, profile)
            }
        }
    }
}

@Composable
fun TopAppBarCompact(viewModel: NutritionViewModel, profile: UserProfileEntity) {
    val language = profile.language
    val isDark = profile.isDarkTheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .border(
                width = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                shape = RoundedCornerShape(0.dp)
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = Translations.get("app_title", language),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Welcome, ${profile.name}!",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            // Theme Toggle Button
            IconButton(
                onClick = { viewModel.updateProfileTheme(!isDark) }
            ) {
                Icon(
                    imageVector = if (isDark) Icons.Default.Star else Icons.Default.Info,
                    contentDescription = "Theme Switch",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Language Pill
            Button(
                onClick = { viewModel.updateProfileLanguage(if (language == "en") "ta" else "en") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(text = if (language == "en") "தமிழ்" else "EN", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun NavigationBarCompact(selectedTab: Int, language: String, onNavigate: (Int) -> Unit) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp
    ) {
        val menuItems = listOf(
            Triple(0, Translations.get("home", language), Icons.Default.Home),
            Triple(1, Translations.get("log", language), Icons.Default.Search),
            Triple(2, Translations.get("recipes", language), Icons.Default.Favorite),
            Triple(3, Translations.get("profile", language), Icons.Default.Person)
        )

        menuItems.forEach { (index, title, icon) ->
            val isSelected = selectedTab == index
            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(index) },
                icon = { Icon(imageVector = icon, contentDescription = title) },
                label = { Text(title, fontSize = 10.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                ),
                modifier = Modifier.testTag("nav_btn_$index")
            )
        }
    }
}

@Composable
fun DashboardView(viewModel: NutritionViewModel, profile: UserProfileEntity) {
    val language = profile.language
    val selectedDate by viewModel.currentDate.collectAsState()

    val foodLogs by viewModel.foodLogs.collectAsState()
    val waterLogs by viewModel.waterLogs.collectAsState()
    val exerciseLogs by viewModel.exerciseLogs.collectAsState()

    val totalConsumedCalories = foodLogs.sumOf { it.calories }
    val totalBurnedCalories = exerciseLogs.sumOf { it.caloriesBurned }
    val goalCalories = profile.dailyCalorieGoal
    val remainingCalories = (goalCalories - totalConsumedCalories + totalBurnedCalories).coerceAtLeast(0.0)

    val totalProtein = foodLogs.sumOf { it.protein }
    val totalCarbs = foodLogs.sumOf { it.carbs }
    val totalFats = foodLogs.sumOf { it.fats }

    val totalWaterMl = waterLogs.sumOf { it.amountMl }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        // Historical Date Navigation Row
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.changeDate(-1) }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Prev Day", tint = MaterialTheme.colorScheme.primary)
                    }
                    Text(
                        text = selectedDate,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (selectedDate != viewModel.getTodayDateString()) {
                            TextButton(
                                onClick = { viewModel.setDateToToday() },
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text("Today", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        IconButton(onClick = { viewModel.changeDate(1) }) {
                            Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Next Day", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // Circular Progress Graphic
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Calorie Target Tracker",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    CircularCalorieTracker(
                        consumed = totalConsumedCalories,
                        goal = goalCalories.toDouble(),
                        remaining = remainingCalories,
                        burned = totalBurnedCalories.toDouble(),
                        language = language
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 4 Indicators
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IndicatorPill("Goal", "$goalCalories", Color.Gray)
                        IndicatorPill("Consumed", "${totalConsumedCalories.toInt()}", MaterialTheme.colorScheme.primary)
                        IndicatorPill("Burned", "$totalBurnedCalories", Color(0xFF00796B))
                        IndicatorPill("Remaining", "${remainingCalories.toInt()}", Color(0xFFE53935))
                    }
                }
            }
        }

        // Macros Breakdown linear bars
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Macro Nutrients Status",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    MacroProgressBar(
                        title = Translations.get("protein", language),
                        consumed = totalProtein,
                        target = profile.dailyProteinGoal.toDouble(),
                        color = Color(0xFF2E7D32),
                        unit = "g"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    MacroProgressBar(
                        title = Translations.get("carbs", language),
                        consumed = totalCarbs,
                        target = profile.dailyCarbsGoal.toDouble(),
                        color = Color(0xFFE65100),
                        unit = "g"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    MacroProgressBar(
                        title = Translations.get("fats", language),
                        consumed = totalFats,
                        target = profile.dailyFatsGoal.toDouble(),
                        color = Color(0xFFFBC02D),
                        unit = "g"
                    )
                }
            }
        }

        // Water Card
        item {
            WaterTrackerCard(totalWaterMl, profile.dailyWaterGoalMl, language, viewModel)
        }

        // Exercise Card
        item {
            ExerciseTrackerCard(exerciseLogs, language, viewModel)
        }

        // Daily Meals checklist
        item {
            MealDashboardSection("Breakfast", foodLogs.filter { it.mealType == "Breakfast" }, language, viewModel)
        }
        item {
            MealDashboardSection("Lunch", foodLogs.filter { it.mealType == "Lunch" }, language, viewModel)
        }
        item {
            MealDashboardSection("Dinner", foodLogs.filter { it.mealType == "Dinner" }, language, viewModel)
        }
        item {
            MealDashboardSection("Snack", foodLogs.filter { it.mealType == "Snack" }, language, viewModel)
        }
    }
}

@Composable
fun CircularCalorieTracker(
    consumed: Double,
    goal: Double,
    remaining: Double,
    burned: Double,
    language: String
) {
    val sweepAngle = animateFloatAsState(
        targetValue = if (goal > 0) ((consumed / goal) * 360.0).coerceAtMost(360.0).toFloat() else 0f,
        label = "Target progress"
    )

    Box(
        modifier = Modifier.size(160.dp),
        contentAlignment = Alignment.Center
    ) {
        val colorScheme = MaterialTheme.colorScheme
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeThick = 12.dp.toPx()
            val drawSize = size.width - strokeThick
            
            // Background arc
            drawArc(
                color = Color.LightGray.copy(alpha = 0.25f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(strokeThick / 2, strokeThick / 2),
                size = Size(drawSize, drawSize),
                style = Stroke(width = strokeThick, cap = StrokeCap.Round)
            )

            // Consumed arc
            drawArc(
                color = colorScheme.primary,
                startAngle = -90f,
                sweepAngle = sweepAngle.value,
                useCenter = false,
                topLeft = Offset(strokeThick / 2, strokeThick / 2),
                size = Size(drawSize, drawSize),
                style = Stroke(width = strokeThick, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${remaining.toInt()}",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = Translations.get("remaining", language),
                fontSize = 11.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "kcal",
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun IndicatorPill(label: String, valStr: String, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .height(4.dp)
                .width(28.dp)
                .background(color, RoundedCornerShape(2.dp))
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
        Text(text = valStr, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun MacroProgressBar(title: String, consumed: Double, target: Double, color: Color, unit: String) {
    val progress = if (target > 0) (consumed / target).coerceAtMost(1.0).toFloat() else 0f
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(
                text = "${consumed.toInt()}$unit / ${target.toInt()}$unit",
                fontSize = 11.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Bold
            )
        }
        LinearProgressIndicator(
            progress = progress,
            color = color,
            trackColor = color.copy(alpha = 0.15f),
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )
    }
}

@Composable
fun WaterTrackerCard(consumedMl: Int, goalMl: Int, language: String, viewModel: NutritionViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star, // Water droplet substitute
                        contentDescription = "Water",
                        tint = Color(0xFF1E88E5),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = Translations.get("water_intake", language),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "$consumedMl / $goalMl ml",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E88E5)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Glass visual meter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // A glass represents 250ml. Draw up to 10 glasses
                val loggedGlasses = consumedMl / 250
                for (i in 1..10) {
                    val isActive = i <= loggedGlasses
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Glass $i",
                        tint = if (isActive) Color(0xFF1E88E5) else Color.LightGray.copy(alpha = 0.4f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { viewModel.logWater(250) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).padding(end = 4.dp)
                ) {
                    Text("+250 ml", fontSize = 12.sp)
                }
                Button(
                    onClick = { viewModel.logWater(500) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1565C0)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f).padding(start = 4.dp)
                ) {
                    Text("+500 ml", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun ExerciseTrackerCard(
    exercises: List<ExerciseLogEntity>,
    language: String,
    viewModel: NutritionViewModel
) {
    var desc by remember { mutableStateOf("") }
    var caloriesStr by remember { mutableStateOf("") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info, // Exercise indicator substituter
                        contentDescription = "Exercise",
                        tint = Color(0xFF00796B),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = Translations.get("calories_burned", language),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "${exercises.sumOf { it.caloriesBurned }} kcal",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00796B)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Form to log exercise
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    placeholder = { Text("Walk / Gym / Yoga", fontSize = 12.sp) },
                    modifier = Modifier.weight(1.5f).padding(end = 4.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = caloriesStr,
                    onValueChange = { caloriesStr = it },
                    placeholder = { Text("kcal", fontSize = 12.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(0.9f).padding(horizontal = 4.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                IconButton(
                    onClick = {
                        val cal = caloriesStr.toIntOrNull()
                        if (desc.isNotBlank() && cal != null) {
                            viewModel.logExercise(desc, cal)
                            desc = ""
                            caloriesStr = ""
                        }
                    },
                    modifier = Modifier.background(Color(0xFF00796B), RoundedCornerShape(8.dp)),
                    colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Exercise")
                }
            }

            if (exercises.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = Translations.get("exercise_logs", language),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
                Column(modifier = Modifier.padding(top = 4.dp)) {
                    exercises.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = item.activityName, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "-${item.caloriesBurned} kcal",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF00796B)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                IconButton(
                                    onClick = { viewModel.deleteExerciseLog(item.id) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Log",
                                        tint = Color.Red.copy(alpha = 0.7f),
                                        modifier = Modifier.size(16.dp)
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

@Composable
fun MealDashboardSection(
    mealType: String,
    logs: List<FoodLogEntity>,
    language: String,
    viewModel: NutritionViewModel
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val localMealName = Translations.get(mealType.lowercase(), language)
                    Text(
                        text = localMealName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${logs.sumOf { it.calories }.toInt()} kcal",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ArrowBack else Icons.Default.ArrowForward,
                    contentDescription = "Expand details",
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    if (logs.isEmpty()) {
                        Text(
                            text = Translations.get("no_foods_logged", language),
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                        )
                    } else {
                        logs.forEach { log ->
                            val displayName = if (language == "ta" && log.nameTamil.isNotEmpty()) {
                                log.nameTamil
                            } else {
                                log.name
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1.5f)) {
                                    Text(text = displayName, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${log.quantity} ${log.unit} | P:${log.protein.toInt()}g C:${log.carbs.toInt()}g F:${log.fats.toInt()}g",
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${log.calories.toInt()} kcal",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    IconButton(
                                        onClick = { viewModel.deleteFoodLog(log.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = Color.Red.copy(alpha = 0.6f),
                                            modifier = Modifier.size(16.dp)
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
}

@Composable
fun LogFoodView(viewModel: NutritionViewModel, profile: UserProfileEntity) {
    val language = profile.language
    val standardFoods = SouthIndianFoodDb.foods
    val customFoods by viewModel.customFoods.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var activeLogTab by remember { mutableStateOf(0) } // 0: Standard, 1: Custom

    var aiSearchText by remember { mutableStateOf("") }
    val isAiSearching by viewModel.isAiSearching.collectAsState()
    val aiParsedResults by viewModel.aiSearchResults.collectAsState()

    // Popup log sheet properties
    var showLogDialog by remember { mutableStateOf(false) }
    var selectedFoodItemForLog by remember { mutableStateOf<FoodItem?>(null) }
    var logDialogQuantity by remember { mutableStateOf("1.0") }
    var logDialogMealType by remember { mutableStateOf("Breakfast") }

    // Barcode scanner simulator state
    var showBarcodeScannerSimulator by remember { mutableStateOf(false) }
    var isBarcodeScanning by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    if (showLogDialog && selectedFoodItemForLog != null) {
        AlertDialog(
            onDismissRequest = { showLogDialog = false },
            title = {
                val dn = if (language == "ta") selectedFoodItemForLog!!.nameTamil else selectedFoodItemForLog!!.name
                Text(text = "Log $dn as Meal", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = logDialogQuantity,
                        onValueChange = { logDialogQuantity = it },
                        label = { Text(Translations.get("quantity", language)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Unit: ${selectedFoodItemForLog!!.defaultUnit}", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    val meals = listOf("Breakfast", "Lunch", "Dinner", "Snack")
                    meals.forEach { item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { logDialogMealType = item }
                                .padding(vertical = 4.dp)
                        ) {
                            RadioButton(
                                selected = logDialogMealType == item,
                                onClick = { logDialogMealType = item },
                                colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = Translations.get(item.lowercase(), language), fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val qty = logDialogQuantity.toDoubleOrNull() ?: 1.0
                        val f = selectedFoodItemForLog!!
                        val multiplyFactor = qty / f.defaultQuantity
                        viewModel.logFood(
                            name = f.name,
                            nameTamil = f.nameTamil,
                            mealType = logDialogMealType,
                            calories = f.calories * multiplyFactor,
                            protein = f.protein * multiplyFactor,
                            carbs = f.carbs * multiplyFactor,
                            fats = f.fats * multiplyFactor,
                            fiber = f.fiber * multiplyFactor,
                            sugar = f.sugar * multiplyFactor,
                            sodium = f.sodium * multiplyFactor,
                            quantity = qty,
                            unit = f.defaultUnit
                        )
                        showLogDialog = false
                    }
                ) {
                    Text(Translations.get("add_meal", language))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        // AI SMART SEARCH PROMPT CARD
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "AI Search",
                            tint = Color(0xFFC2185B),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI Smart Natural Language Entry",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC1185B)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = aiSearchText,
                        onValueChange = { aiSearchText = it },
                        placeholder = { Text(Translations.get("ai_search_hint", language), fontSize = 12.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_search_input"),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            viewModel.performAiSmartSearch(aiSearchText)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC2185B)),
                        shape = RoundedCornerShape(8.dp),
                        enabled = !isAiSearching && aiSearchText.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().testTag("ai_search_btn")
                    ) {
                        Text(
                            text = if (isAiSearching) "Analyzing Components..." else "Parse & Sync via AI",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Progress Loader
                    if (isAiSearching) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color(0xFFC2185B), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = Translations.get("ai_parsing", language), fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        }
                    }

                    // AI Parsing outputs
                    if (aiParsedResults.isNotEmpty() && !isAiSearching) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = Translations.get("ai_results", language),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC2185B)
                        )
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            aiParsedResults.forEach { log ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF0F5)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val parseName = if (language == "ta" && log.nameTamil.isNotEmpty()) log.nameTamil else log.name
                                        Column {
                                            Text(text = parseName, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = "${log.quantity} ${log.unit} | P:${log.protein.toInt()}g C:${log.carbs.toInt()}g F:${log.fats.toInt()}g",
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                        }
                                        Text(
                                            text = "${log.calories.toInt()} kcal",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        // Add to Day checklist helper
                        var syncMealType by remember { mutableStateOf("Breakfast") }
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                            val listMeals = listOf("Breakfast", "Lunch", "Dinner", "Snack")
                            listMeals.forEach { ml ->
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { syncMealType = ml }) {
                                    RadioButton(selected = syncMealType == ml, onClick = { syncMealType = ml }, colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFC2185B)))
                                    Text(Translations.get(ml.lowercase(), language), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            Button(
                                onClick = { viewModel.addAiParsedFoodsToLog(syncMealType) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f).padding(end = 4.dp)
                            ) {
                                Text("Approve & Log All", fontSize = 12.sp)
                            }
                            Button(
                                onClick = { viewModel.clearAiSearchResults() },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.weight(1f).padding(start = 4.dp)
                            ) {
                                Text("Discard", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // BARCODE SCANNER SIMULATOR
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info, // Scanner simulator
                                contentDescription = "Scanner",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = Translations.get("barcode_scanner", language),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Button(
                        onClick = {
                            showBarcodeScannerSimulator = !showBarcodeScannerSimulator
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(Translations.get("scan_barcode", language))
                    }

                    AnimatedVisibility(visible = showBarcodeScannerSimulator) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                                .background(Color.Black, RoundedCornerShape(12.dp))
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (isBarcodeScanning) {
                                CircularProgressIndicator(color = Color.Green)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Decoding item barcodes from camera sensor...", color = Color.White, fontSize = 12.sp)
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(200.dp, 100.dp)
                                        .border(2.dp, Color.Green, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Custom red scan line
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(2.dp)
                                            .background(Color.Red)
                                    )
                                    Text("PLACE BARCODE IN BOX", color = Color.Green, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        isBarcodeScanning = true
                                        coroutineScope.launch {
                                            kotlinx.coroutines.delay(1500)
                                            isBarcodeScanning = false
                                            val milletDosa = FoodItem("High Iron Millet Dosa Product", "ஊட்டச்சத்து கேழ்வரகு தயாரிப்பு", 180.0, 5.5, 34.0, 4.0, 3.2, 0.4, 180.0, 1.0, "piece")
                                            selectedFoodItemForLog = milletDosa
                                            logDialogQuantity = "1.0"
                                            showLogDialog = true
                                            showBarcodeScannerSimulator = false
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Green, contentColor = Color.Black),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(Translations.get("dummy_scan", language), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // FOOD DATABASE DIRECTORY SECTION
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "South Indian Nutritional Library",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(Translations.get("search_food", language), fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("search_food_input"),
                        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search icon") },
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Tab selector between Predefined vs Customs
                    Row(modifier = Modifier.fillMaxWidth()) {
                        val activeColor = MaterialTheme.colorScheme.primary
                        val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        TextButton(
                            onClick = { activeLogTab = 0 },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = Translations.get("db_foods_tab", language),
                                fontWeight = FontWeight.Bold,
                                color = if (activeLogTab == 0) activeColor else inactiveColor
                            )
                        }
                        TextButton(
                            onClick = { activeLogTab = 1 },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = Translations.get("custom_foods_tab", language),
                                fontWeight = FontWeight.Bold,
                                color = if (activeLogTab == 1) activeColor else inactiveColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Filtered checklist
                    val filteredDBFoods = standardFoods.filter {
                        it.name.contains(searchQuery, ignoreCase = true) ||
                        it.nameTamil.contains(searchQuery, ignoreCase = true)
                    }

                    val filteredCustomFoods = customFoods.filter {
                        it.name.contains(searchQuery, ignoreCase = true) ||
                        it.nameTamil.contains(searchQuery, ignoreCase = true)
                    }

                    Column {
                        if (activeLogTab == 0) {
                            filteredDBFoods.take(8).forEach { item ->
                                FoodLibraryListItem(item, language) {
                                    selectedFoodItemForLog = item
                                    logDialogQuantity = "${item.defaultQuantity}"
                                    showLogDialog = true
                                }
                            }
                        } else {
                            if (filteredCustomFoods.isEmpty()) {
                                Text(
                                    text = "No custom foods stored yet.",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                    textAlign = TextAlign.Center
                                )
                            } else {
                                filteredCustomFoods.forEach { custom ->
                                    val dbConvert = FoodItem(
                                        name = custom.name,
                                        nameTamil = custom.nameTamil,
                                        calories = custom.calories,
                                        protein = custom.protein,
                                        carbs = custom.carbs,
                                        fats = custom.fats,
                                        fiber = custom.fiber,
                                        sugar = custom.sugar,
                                        sodium = custom.sodium,
                                        defaultQuantity = custom.defaultQuantity,
                                        defaultUnit = custom.defaultUnit
                                    )
                                    FoodLibraryListItem(dbConvert, language) {
                                        selectedFoodItemForLog = dbConvert
                                        logDialogQuantity = "${dbConvert.defaultQuantity}"
                                        showLogDialog = true
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ADD MANUAL FOOD ENTRY FORM
        item {
            ManualFoodEntryForm(language, viewModel)
        }
    }
}

@Composable
fun FoodLibraryListItem(item: FoodItem, language: String, onSelection: () -> Unit) {
    val fName = if (language == "ta" && item.nameTamil.isNotEmpty()) item.nameTamil else item.name
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelection() }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1.5f)) {
            Text(text = fName, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "${item.defaultQuantity} ${item.defaultUnit} | P:${item.protein.toInt()}g C:${item.carbs.toInt()}g F:${item.fats.toInt()}g",
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${item.calories.toInt()} kcal",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Log",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
}

@Composable
fun ManualFoodEntryForm(language: String, viewModel: NutritionViewModel) {
    var rawName by remember { mutableStateOf("") }
    var rawNameTa by remember { mutableStateOf("") }
    var cStr by remember { mutableStateOf("") }
    var pStr by remember { mutableStateOf("") }
    var crStr by remember { mutableStateOf("") }
    var fStr by remember { mutableStateOf("") }
    var fibStr by remember { mutableStateOf("") }
    var sugStr by remember { mutableStateOf("") }
    var sodStr by remember { mutableStateOf("") }
    var qtyStr by remember { mutableStateOf("100") }
    var unitStr by remember { mutableStateOf("g") }

    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = Translations.get("manual_entry", language),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            OutlinedTextField(
                value = rawName,
                onValueChange = { rawName = it },
                label = { Text(Translations.get("food_name", language)) },
                modifier = Modifier.fillMaxWidth().testTag("manual_name_input"),
                singleLine = true,
                shape = RoundedCornerShape(8.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = rawNameTa,
                onValueChange = { rawNameTa = it },
                label = { Text(Translations.get("food_name_ta", language)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(8.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = cStr,
                    onValueChange = { cStr = it },
                    label = { Text(Translations.get("calories", language), fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).padding(end = 4.dp).testTag("manual_cal_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = pStr,
                    onValueChange = { pStr = it },
                    label = { Text("Protein (g)", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp).testTag("manual_p_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = crStr,
                    onValueChange = { crStr = it },
                    label = { Text("Carb (g)", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).padding(end = 4.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = fStr,
                    onValueChange = { fStr = it },
                    label = { Text("Fat (g)", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = qtyStr,
                    onValueChange = { qtyStr = it },
                    label = { Text("Base Qty", fontSize = 11.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f).padding(end = 4.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                OutlinedTextField(
                    value = unitStr,
                    onValueChange = { unitStr = it },
                    label = { Text("Unit (g/piece)", fontSize = 11.sp) },
                    modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            
            // Expand extra micronutrients
            var showMicros by remember { mutableStateOf(false) }
            TextButton(
                onClick = { showMicros = !showMicros },
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(text = if (showMicros) "Hide Micros" else "Configure Micros (Fiber / Sodium / Sugar)", fontSize = 12.sp)
            }

            AnimatedVisibility(visible = showMicros) {
                Column {
                    OutlinedTextField(
                        value = fibStr,
                        onValueChange = { fibStr = it },
                        label = { Text("Fiber (g)", fontSize = 12.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = sugStr,
                        onValueChange = { sugStr = it },
                        label = { Text("Sugar (g)", fontSize = 12.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = sodStr,
                        onValueChange = { sodStr = it },
                        label = { Text("Sodium (mg)", fontSize = 12.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val cal = cStr.toDoubleOrNull()
                    val prot = pStr.toDoubleOrNull() ?: 0.0
                    val carb = crStr.toDoubleOrNull() ?: 0.0
                    val fat = fStr.toDoubleOrNull() ?: 0.0
                    val fib = fibStr.toDoubleOrNull() ?: 0.0
                    val sug = sugStr.toDoubleOrNull() ?: 0.0
                    val sod = sodStr.toDoubleOrNull() ?: 0.0
                    val qty = qtyStr.toDoubleOrNull() ?: 100.0

                    if (rawName.isBlank() || cal == null) {
                        Toast.makeText(context, "Please configure Food Name and Calories correctly", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.addCustomFood(
                            name = rawName,
                            nameTamil = rawNameTa,
                            calories = cal,
                            protein = prot,
                            carbs = carb,
                            fats = fat,
                            fiber = fib,
                            sugar = sug,
                            sodium = sod,
                            defaultQuantity = qty,
                            defaultUnit = unitStr
                        )
                        Toast.makeText(context, "Saved successfully into database!", Toast.LENGTH_SHORT).show()
                        // Reset inputs
                        rawName = ""
                        rawNameTa = ""
                        cStr = ""
                        pStr = ""
                        crStr = ""
                        fStr = ""
                        fibStr = ""
                        sugStr = ""
                        sodStr = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("save_manual_food_btn"),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(Translations.get("add_custom", language), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun RecipesView(viewModel: NutritionViewModel, profile: UserProfileEntity) {
    val language = profile.language
    val recipes = SouthIndianFoodDb.recipes

    var expandedRecipeIndex by remember { mutableStateOf<Int?>(null) }
    var selectedMealForLogRecipe by remember { mutableStateOf("Breakfast") }

    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        item {
            Text(
                text = "Healthy South Indian Recipes Directory",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 14.dp)
            )
        }

        items(recipes.size) { index ->
            val recipe = recipes[index]
            val isExpanded = expandedRecipeIndex == index

            val rName = if (language == "ta") recipe.nameTamil else recipe.name
            val rDesc = if (language == "ta") recipe.descriptionTamil else recipe.description

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = rName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${Translations.get("prep_time", language)}: ${recipe.prepTimeMinutes} ${Translations.get("mins", language)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = rDesc,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Brief nutrition indicators
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        BriefNutrientPill("CAL", "${recipe.calories.toInt()}")
                        BriefNutrientPill("PROT", "${recipe.protein.toInt()}g")
                        BriefNutrientPill("CARB", "${recipe.carbs.toInt()}g")
                        BriefNutrientPill("FATS", "${recipe.fats.toInt()}g")
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { expandedRecipeIndex = if (isExpanded) null else index },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = if (isExpanded) "Hide Guide" else "View Ingredients & Method", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    AnimatedVisibility(visible = isExpanded) {
                        Column {
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Ingredients
                            Text(
                                text = Translations.get("ingredients", language),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            val ingredients = if (language == "ta") recipe.ingredientsTamil else recipe.ingredients
                            ingredients.forEach { ingredient ->
                                Row(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(imageVector = Icons.Default.Check, contentDescription = "bullet", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = ingredient, fontSize = 12.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Instructions
                            Text(
                                text = Translations.get("instructions", language),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            val steps = if (language == "ta") recipe.instructionsTamil else recipe.instructions
                            steps.forEachIndexed { i, step ->
                                Row(modifier = Modifier.padding(vertical = 4.dp)) {
                                    Text(
                                        text = "${i + 1}.",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(end = 6.dp)
                                    )
                                    Text(text = step, fontSize = 12.sp, modifier = Modifier.weight(1f))
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Logging to selected day
                            Text(
                                text = "Log this meal directly to your Day:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                                val listMeals = listOf("Breakfast", "Lunch", "Dinner", "Snack")
                                listMeals.forEach { ml ->
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { selectedMealForLogRecipe = ml }) {
                                        RadioButton(selected = selectedMealForLogRecipe == ml, onClick = { selectedMealForLogRecipe = ml }, colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary))
                                        Text(Translations.get(ml.lowercase(), language), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    viewModel.logFood(
                                        name = recipe.name,
                                        nameTamil = recipe.nameTamil,
                                        mealType = selectedMealForLogRecipe,
                                        calories = recipe.calories,
                                        protein = recipe.protein,
                                        carbs = recipe.carbs,
                                        fats = recipe.fats,
                                        fiber = recipe.fiber,
                                        sugar = 0.0,
                                        sodium = 0.0,
                                        quantity = 1.0,
                                        unit = "serving"
                                    )
                                    Toast.makeText(context, "Recipe meal logged to Day log!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(Translations.get("add_to_log", language))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BriefNutrientPill(indicator: String, valStr: String) {
    Box(
        modifier = Modifier
            .background(Color.LightGray.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = indicator, fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            Text(text = valStr, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ProfileSettingsView(viewModel: NutritionViewModel, profile: UserProfileEntity) {
    val language = profile.language

    var eName by remember { mutableStateOf(profile.name) }
    var eWeight by remember { mutableStateOf("${profile.weightKg}") }
    var eHeight by remember { mutableStateOf("${profile.heightCm}") }
    var eAge by remember { mutableStateOf("${profile.age}") }
    var eGender by remember { mutableStateOf(profile.gender) }
    var eGoal by remember { mutableStateOf(profile.goal) }

    val weightsLog by viewModel.weights.collectAsState()
    var newWeightStr by remember { mutableStateOf("") }

    val aiRecommendation by viewModel.aiRecommendation.collectAsState()
    val isLoadingSuggestions by viewModel.isLoadingSuggestions.collectAsState()

    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        // WEIGHT TRACKER GRAPH CARD
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = Translations.get("weight_progress", language),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Interactive weight logger input
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newWeightStr,
                            onValueChange = { newWeightStr = it },
                            placeholder = { Text("ie: 72.5", fontSize = 12.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            label = { Text(Translations.get("log_weight", language), fontSize = 11.sp) },
                            modifier = Modifier
                                .weight(1.5f)
                                .padding(end = 6.dp)
                                .testTag("weight_log_input"),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )
                        Button(
                            onClick = {
                                val wVal = newWeightStr.toFloatOrNull()
                                if (wVal != null) {
                                    viewModel.logWeight(wVal)
                                    newWeightStr = ""
                                    Toast.makeText(context, "Weight entry registered", Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("log_weight_btn")
                        ) {
                            Text("Register", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    WeightHistoryGraph(
                        weights = weightsLog,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // AI NUTRITIONAL MEAL TIPS ADVISOR
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "AI Star",
                            tint = Color(0xFFC2185B),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = Translations.get("ai_suggestions", language),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC2185B)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (aiRecommendation.isNotEmpty()) {
                        Text(
                            text = aiRecommendation,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                            lineHeight = 18.sp,
                            modifier = Modifier
                                .background(Color(0xFFFFF0F5), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Button(
                        onClick = { viewModel.fetchAiSuggestions() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC2185B)),
                        shape = RoundedCornerShape(8.dp),
                        enabled = !isLoadingSuggestions,
                        modifier = Modifier.fillMaxWidth().testTag("get_ai_tips_btn")
                    ) {
                        Text(
                            text = if (isLoadingSuggestions) Translations.get("loading_ai_tips", language) else Translations.get("get_ai_tips", language),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // EDIT PROFILE ATTRIBUTES
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = Translations.get("edit_profile", language),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = eName,
                        onValueChange = { eName = it },
                        label = { Text(Translations.get("your_name", language)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = eWeight,
                            onValueChange = { eWeight = it },
                            label = { Text("Weight (kg)", fontSize = 12.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f).padding(end = 4.dp),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )
                        OutlinedTextField(
                            value = eHeight,
                            onValueChange = { eHeight = it },
                            label = { Text("Height (cm)", fontSize = 12.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = eAge,
                        onValueChange = { eAge = it },
                        label = { Text(Translations.get("your_age", language)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Goal Selector dropdown substitute
                    Text(text = "Goal Target Objective:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    val goalsOptions = listOf(
                        "WEIGHT_LOSS" to "goal_weight_loss",
                        "WEIGHT_GAIN" to "goal_weight_gain",
                        "MUSCLE_BUILDING" to "goal_muscle_building",
                        "MAINTENANCE" to "goal_maintenance"
                    )
                    goalsOptions.forEach { (gKey, labelKey) ->
                        val isSelected = eGoal == gKey
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { eGoal = gKey }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { eGoal = gKey },
                                colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = Translations.get(labelKey, language), fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            val w = eWeight.toFloatOrNull()
                            val h = eHeight.toFloatOrNull()
                            val a = eAge.toIntOrNull()
                            if (eName.isNotBlank() && w != null && h != null && a != null) {
                                viewModel.setupUserProfile(eName, w, h, a, eGender, eGoal)
                                Toast.makeText(context, "Fitness Targets Adjusted", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("update_profile_btn"),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Recalculate Energy Targets", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
