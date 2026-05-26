package com.example.data

import kotlinx.coroutines.flow.Flow

class NutritionRepository(private val db: AppDatabase) {
    val userProfile: Flow<UserProfileEntity?> = db.userProfileDao().getProfile()
    val allWeights: Flow<List<WeightLogEntity>> = db.weightLogDao().getAllWeights()
    val allCustomFoods: Flow<List<CustomFoodEntity>> = db.customFoodDao().getAllCustomFoods()

    suspend fun insertProfile(profile: UserProfileEntity) {
        db.userProfileDao().insertProfile(profile)
    }

    fun getFoodsForDay(date: String): Flow<List<FoodLogEntity>> = db.foodLogDao().getFoodsForDay(date)
    fun getFoodsSince(startDate: String): Flow<List<FoodLogEntity>> = db.foodLogDao().getFoodsSince(startDate)

    suspend fun insertFood(food: FoodLogEntity) {
        db.foodLogDao().insertFood(food)
    }

    suspend fun deleteFood(id: Int) {
        db.foodLogDao().deleteFood(id)
    }

    fun getWaterForDay(date: String): Flow<List<WaterLogEntity>> = db.waterLogDao().getWaterForDay(date)

    suspend fun insertWater(water: WaterLogEntity) {
        db.waterLogDao().insertWater(water)
    }

    suspend fun deleteWater(id: Int) {
        db.waterLogDao().deleteWater(id)
    }

    suspend fun insertWeight(weight: WeightLogEntity) {
        db.weightLogDao().insertWeight(weight)
    }

    fun getExerciseForDay(date: String): Flow<List<ExerciseLogEntity>> = db.exerciseLogDao().getExerciseForDay(date)

    suspend fun insertExercise(exercise: ExerciseLogEntity) {
        db.exerciseLogDao().insertExercise(exercise)
    }

    suspend fun deleteExercise(id: Int) {
        db.exerciseLogDao().deleteExercise(id)
    }

    suspend fun insertCustomFood(food: CustomFoodEntity) {
        db.customFoodDao().insertCustomFood(food)
    }
}
