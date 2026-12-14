package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
  entities = [
    TeacherEntity::class,
    ClassroomEntity::class,
    StudentEntity::class,
    MasteryEntity::class,
    LearningEventEntity::class,
    FamilyLinkEntity::class,
    TransversalProjectEntity::class,
  ],
  version = 3,
  exportSchema = false,
)
abstract class KairosDatabase : RoomDatabase() {
  abstract fun kairosDao(): KairosDao

  companion object {
    @Volatile
    private var INSTANCE: KairosDatabase? = null

    private val MIGRATION_1_2 = object : Migration(1, 2) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE students ADD COLUMN miScoresCsv TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE students ADD COLUMN teacherAnchorIntelligence TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE students ADD COLUMN teacherTargetIntelligence TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE students ADD COLUMN teacherAdaptationNote TEXT NOT NULL DEFAULT ''")
      }
    }

    private val MIGRATION_2_3 = object : Migration(2, 3) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE classrooms ADD COLUMN gradeCourse TEXT NOT NULL DEFAULT 'EP_5'")
        db.execSQL(
          """
          CREATE TABLE IF NOT EXISTS transversal_projects (
            id TEXT NOT NULL PRIMARY KEY,
            classroomId TEXT NOT NULL,
            title TEXT NOT NULL,
            courseCode TEXT NOT NULL,
            axisCode TEXT NOT NULL,
            subjectsCsv TEXT NOT NULL,
            competencesCsv TEXT NOT NULL,
            stageObjectivesText TEXT NOT NULL,
            specificCompetenciesText TEXT NOT NULL,
            evaluationCriteriaText TEXT NOT NULL,
            saberesBasicosText TEXT NOT NULL,
            drivingQuestion TEXT NOT NULL,
            finalProduct TEXT NOT NULL,
            sessionsCount INTEGER NOT NULL,
            phaseInitial TEXT NOT NULL,
            phaseDevelopment TEXT NOT NULL,
            phaseFinal TEXT NOT NULL,
            duaMeasures TEXT NOT NULL,
            miRolesText TEXT NOT NULL,
            evaluationInstruments TEXT NOT NULL,
            createdAt INTEGER NOT NULL
          )
          """.trimIndent(),
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS index_transversal_projects_classroomId ON transversal_projects(classroomId)")
      }
    }

    fun getInstance(context: Context): KairosDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          KairosDatabase::class.java,
          "kairos_edu.db",
        )
          .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
          .fallbackToDestructiveMigration(dropAllTables = true)
          .build()
          .also { INSTANCE = it }
      }
    }
  }
}
