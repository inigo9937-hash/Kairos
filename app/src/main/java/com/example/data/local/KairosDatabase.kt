package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    TeacherEntity::class,
    ClassroomEntity::class,
    StudentEntity::class,
    MasteryEntity::class,
    LearningEventEntity::class,
    FamilyLinkEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class KairosDatabase : RoomDatabase() {
  abstract fun kairosDao(): KairosDao

  companion object {
    @Volatile
    private var INSTANCE: KairosDatabase? = null

    fun getInstance(context: Context): KairosDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          KairosDatabase::class.java,
          "kairos_edu.db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}
