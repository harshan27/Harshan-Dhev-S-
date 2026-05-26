package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val weightKg: Float,
    val heightCm: Float,
    val age: Int,
    val gender: String, // Male, Female, Other
    val goal: String, // WEIGHT_LOSS, WEIGHT_GAIN, MUSCLE_BUILDING, MAINTENANCE
    val dailyCalorieGoal: Int,
    val dailyProteinGoal: Int,
    val dailyCarbsGoal: Int,
    val dailyFatsGoal: Int,
    val dailyWaterGoalMl: Int = 2000,
    val language: String = "en", // "en" (English) or "ta" (Tamil)
    val isDarkTheme: Boolean = false
)

@Entity(tableName = "food_log")
data class FoodLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val nameTamil: String = "",
    val mealType: String, // Breakfast, Lunch, Dinner, Snack
    val calories: Double,
    val protein: Double,
    val carbs: Double,
    val fats: Double,
    val fiber: Double,
    val sugar: Double,
    val sodium: Double,
    val quantity: Double,
    val unit: String, // g, cup, piece, serving
    val dateString: String, // YYYY-MM-DD
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "water_log")
data class WaterLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amountMl: Int,
    val dateString: String, // YYYY-MM-DD
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "weight_log")
data class WeightLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val weightKg: Float,
    val dateString: String, // YYYY-MM-DD
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "exercise_log")
data class ExerciseLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val activityName: String,
    val caloriesBurned: Int,
    val dateString: String, // YYYY-MM-DD
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_food")
data class CustomFoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val nameTamil: String = "",
    val calories: Double,
    val protein: Double,
    val carbs: Double,
    val fats: Double,
    val fiber: Double,
    val sugar: Double,
    val sodium: Double,
    val defaultQuantity: Double = 100.0,
    val defaultUnit: String = "g"
)
