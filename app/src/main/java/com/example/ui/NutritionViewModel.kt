package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiClient
import com.example.api.ParsedFoodItem
import com.example.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalCoroutinesApi::class)
class NutritionViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = NutritionRepository(db)

    private val _currentDate = MutableStateFlow(getTodayDateString())
    val currentDate: StateFlow<String> = _currentDate.asStateFlow()

    val userProfile: StateFlow<UserProfileEntity?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val weights: StateFlow<List<WeightLogEntity>> = repository.allWeights
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customFoods: StateFlow<List<CustomFoodEntity>> = repository.allCustomFoods
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Reactive streams powered by selected date
    val foodLogs: StateFlow<List<FoodLogEntity>> = _currentDate
        .flatMapLatest { date -> repository.getFoodsForDay(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val waterLogs: StateFlow<List<WaterLogEntity>> = _currentDate
        .flatMapLatest { date -> repository.getWaterForDay(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val exerciseLogs: StateFlow<List<ExerciseLogEntity>> = _currentDate
        .flatMapLatest { date -> repository.getExerciseForDay(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI Smart search flow
    private val _isAiSearching = MutableStateFlow(false)
    val isAiSearching: StateFlow<Boolean> = _isAiSearching.asStateFlow()

    private val _aiSearchResults = MutableStateFlow<List<ParsedFoodItem>>(emptyList())
    val aiSearchResults: StateFlow<List<ParsedFoodItem>> = _aiSearchResults.asStateFlow()

    private val _aiRecommendation = MutableStateFlow("")
    val aiRecommendation: StateFlow<String> = _aiRecommendation.asStateFlow()

    private val _isLoadingSuggestions = MutableStateFlow(false)
    val isLoadingSuggestions: StateFlow<Boolean> = _isLoadingSuggestions.asStateFlow()

    fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun changeDate(offsetDays: Int) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        try {
            val date = sdf.parse(_currentDate.value) ?: Date()
            val cal = Calendar.getInstance()
            cal.time = date
            cal.add(Calendar.DAY_OF_YEAR, offsetDays)
            _currentDate.value = sdf.format(cal.time)
        } catch (e: Exception) {
            _currentDate.value = getTodayDateString()
        }
    }

    fun setDateToToday() {
        _currentDate.value = getTodayDateString()
    }

    fun setupUserProfile(
        name: String,
        weight: Float,
        height: Float,
        age: Int,
        gender: String,
        goal: String
    ) {
        viewModelScope.launch {
            // MIFflin-St Jeor calculation
            val isMale = gender.lowercase() == "male"
            val bmr = if (isMale) {
                10 * weight + 6.25 * height - 5 * age + 5
            } else {
                10 * weight + 6.25 * height - 5 * age - 161
            }
            val tdee = bmr * 1.375 // Active factor

            val targetCalories = when (goal) {
                "WEIGHT_LOSS" -> (tdee - 500).coerceAtLeast(1200.0).toInt()
                "WEIGHT_GAIN" -> (tdee + 400).toInt()
                "MUSCLE_BUILDING" -> (tdee + 200).toInt()
                else -> tdee.toInt() // MAINTENANCE
            }

            // Standard macro divisions based on fitness goal
            val (proteinRatio, carbsRatio, fatsRatio) = when (goal) {
                "WEIGHT_LOSS" -> Triple(0.30, 0.40, 0.30)
                "WEIGHT_GAIN" -> Triple(0.20, 0.55, 0.25)
                "MUSCLE_BUILDING" -> Triple(0.35, 0.40, 0.25)
                else -> Triple(0.25, 0.50, 0.25) // MAINTENANCE
            }

            // 1g Protein = 4 kcal, 1g Carbs = 4 kcal, 1g Fats = 9 kcal
            val dailyProtein = ((targetCalories * proteinRatio) / 4).toInt()
            val dailyCarbs = ((targetCalories * carbsRatio) / 4).toInt()
            val dailyFats = ((targetCalories * fatsRatio) / 9).toInt()

            val profile = UserProfileEntity(
                name = name,
                weightKg = weight,
                heightCm = height,
                age = age,
                gender = gender,
                goal = goal,
                dailyCalorieGoal = targetCalories,
                dailyProteinGoal = dailyProtein,
                dailyCarbsGoal = dailyCarbs,
                dailyFatsGoal = dailyFats,
                dailyWaterGoalMl = 2500,
                language = userProfile.value?.language ?: "en",
                isDarkTheme = userProfile.value?.isDarkTheme ?: false
            )
            repository.insertProfile(profile)

            // Insert initial default weight representation
            repository.insertWeight(
                WeightLogEntity(
                    weightKg = weight,
                    dateString = getTodayDateString()
                )
            )
        }
    }

    fun updateProfileLanguage(lang: String) {
        viewModelScope.launch {
            val current = userProfile.value ?: return@launch
            repository.insertProfile(current.copy(language = lang))
        }
    }

    fun updateProfileTheme(isDark: Boolean) {
        viewModelScope.launch {
            val current = userProfile.value ?: return@launch
            repository.insertProfile(current.copy(isDarkTheme = isDark))
        }
    }

    fun logFood(
        name: String,
        nameTamil: String,
        mealType: String,
        calories: Double,
        protein: Double,
        carbs: Double,
        fats: Double,
        fiber: Double,
        sugar: Double,
        sodium: Double,
        quantity: Double,
        unit: String
    ) {
        viewModelScope.launch {
            repository.insertFood(
                FoodLogEntity(
                    name = name,
                    nameTamil = nameTamil,
                    mealType = mealType,
                    calories = calories,
                    protein = protein,
                    carbs = carbs,
                    fats = fats,
                    fiber = fiber,
                    sugar = sugar,
                    sodium = sodium,
                    quantity = quantity,
                    unit = unit,
                    dateString = _currentDate.value
                )
            )
        }
    }

    fun deleteFoodLog(id: Int) {
        viewModelScope.launch {
            repository.deleteFood(id)
        }
    }

    fun logWater(amountMl: Int) {
        viewModelScope.launch {
            repository.insertWater(
                WaterLogEntity(
                    amountMl = amountMl,
                    dateString = _currentDate.value
                )
            )
        }
    }

    fun deleteWaterLog(id: Int) {
        viewModelScope.launch {
            repository.deleteWater(id)
        }
    }

    fun logExercise(activity: String, caloriesBurned: Int) {
        viewModelScope.launch {
            repository.insertExercise(
                ExerciseLogEntity(
                    activityName = activity,
                    caloriesBurned = caloriesBurned,
                    dateString = _currentDate.value
                )
            )
        }
    }

    fun deleteExerciseLog(id: Int) {
        viewModelScope.launch {
            repository.deleteExercise(id)
        }
    }

    fun logWeight(weight: Float) {
        viewModelScope.launch {
            repository.insertWeight(
                WeightLogEntity(
                    weightKg = weight,
                    dateString = _currentDate.value
                )
            )
            // also update core profile weight
            val currentProfile = userProfile.value
            if (currentProfile != null) {
                setupUserProfile(
                    name = currentProfile.name,
                    weight = weight,
                    height = currentProfile.heightCm,
                    age = currentProfile.age,
                    gender = currentProfile.gender,
                    goal = currentProfile.goal
                )
            }
        }
    }

    fun addCustomFood(
        name: String,
        nameTamil: String,
        calories: Double,
        protein: Double,
        carbs: Double,
        fats: Double,
        fiber: Double,
        sugar: Double,
        sodium: Double,
        defaultQuantity: Double,
        defaultUnit: String
    ) {
        viewModelScope.launch {
            repository.insertCustomFood(
                CustomFoodEntity(
                    name = name,
                    nameTamil = nameTamil,
                    calories = calories,
                    protein = protein,
                    carbs = carbs,
                    fats = fats,
                    fiber = fiber,
                    sugar = sugar,
                    sodium = sodium,
                    defaultQuantity = defaultQuantity,
                    defaultUnit = defaultUnit
                )
            )
        }
    }

    fun performAiSmartSearch(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            _isAiSearching.value = true
            try {
                val results = GeminiClient.parseMealQuery(query)
                _aiSearchResults.value = results
            } catch (e: Exception) {
                _aiSearchResults.value = emptyList()
            } finally {
                _isAiSearching.value = false
            }
        }
    }

    fun clearAiSearchResults() {
        _aiSearchResults.value = emptyList()
    }

    fun addAiParsedFoodsToLog(mealType: String) {
        viewModelScope.launch {
            _aiSearchResults.value.forEach { item ->
                repository.insertFood(
                    FoodLogEntity(
                        name = item.name,
                        nameTamil = item.nameTamil,
                        mealType = mealType,
                        calories = item.calories,
                        protein = item.protein,
                        carbs = item.carbs,
                        fats = item.fats,
                        fiber = item.fiber,
                        sugar = item.sugar,
                        sodium = item.sodium,
                        quantity = item.quantity,
                        unit = item.unit,
                        dateString = _currentDate.value
                    )
                )
            }
            _aiSearchResults.value = emptyList()
        }
    }

    fun fetchAiSuggestions() {
        val profile = userProfile.value ?: return
        val currentFoods = foodLogs.value
        val currentExercises = exerciseLogs.value

        viewModelScope.launch {
            _isLoadingSuggestions.value = true
            _aiRecommendation.value = ""
            try {
                val foodsString = currentFoods.joinToString("\n") {
                    "- ${it.name} (${it.quantity} ${it.unit}): ${it.calories} kcal, P/C/F: ${it.protein}/${it.carbs}/${it.fats}g"
                }
                val exercisesString = currentExercises.joinToString("\n") {
                    "- ${it.activityName}: burned ${it.caloriesBurned} kcal"
                }

                val historyLogs = """
                    Current Day's Food Logs:
                    $foodsString
                    
                    Current Day's Exercise Logs:
                    $exercisesString
                """.trimIndent()

                val suggestion = GeminiClient.suggestMealPlan(
                    userGoal = profile.goal,
                    userWeight = profile.weightKg,
                    extraLogs = historyLogs
                )
                _aiRecommendation.value = suggestion
            } catch (e: Exception) {
                _aiRecommendation.value = "Failed to load personalized AI suggestions. Check your internet connection."
            } finally {
                _isLoadingSuggestions.value = false
            }
        }
    }
}
