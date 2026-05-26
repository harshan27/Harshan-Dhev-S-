package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfileEntity)
}

@Dao
interface FoodLogDao {
    @Query("SELECT * FROM food_log WHERE dateString = :date ORDER BY timestamp DESC")
    fun getFoodsForDay(date: String): Flow<List<FoodLogEntity>>

    @Query("SELECT * FROM food_log WHERE dateString >= :startDate ORDER BY dateString ASC")
    fun getFoodsSince(startDate: String): Flow<List<FoodLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFood(food: FoodLogEntity)

    @Query("DELETE FROM food_log WHERE id = :id")
    suspend fun deleteFood(id: Int)
}

@Dao
interface WaterLogDao {
    @Query("SELECT * FROM water_log WHERE dateString = :date ORDER BY timestamp DESC")
    fun getWaterForDay(date: String): Flow<List<WaterLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWater(water: WaterLogEntity)

    @Query("DELETE FROM water_log WHERE id = :id")
    suspend fun deleteWater(id: Int)
}

@Dao
interface WeightLogDao {
    @Query("SELECT * FROM weight_log ORDER BY dateString ASC")
    fun getAllWeights(): Flow<List<WeightLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeight(weight: WeightLogEntity)
}

@Dao
interface ExerciseLogDao {
    @Query("SELECT * FROM exercise_log WHERE dateString = :date ORDER BY timestamp DESC")
    fun getExerciseForDay(date: String): Flow<List<ExerciseLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: ExerciseLogEntity)

    @Query("DELETE FROM exercise_log WHERE id = :id")
    suspend fun deleteExercise(id: Int)
}

@Dao
interface CustomFoodDao {
    @Query("SELECT * FROM custom_food ORDER BY name ASC")
    fun getAllCustomFoods(): Flow<List<CustomFoodEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomFood(food: CustomFoodEntity)
}

@Database(
    entities = [
        UserProfileEntity::class,
        FoodLogEntity::class,
        WaterLogEntity::class,
        WeightLogEntity::class,
        ExerciseLogEntity::class,
        CustomFoodEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun foodLogDao(): FoodLogDao
    abstract fun waterLogDao(): WaterLogDao
    abstract fun weightLogDao(): WeightLogDao
    abstract fun exerciseLogDao(): ExerciseLogDao
    abstract fun customFoodDao(): CustomFoodDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "nutritracker_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
