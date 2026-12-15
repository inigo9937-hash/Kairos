package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
  tableName = "teachers",
  indices = [Index(value = ["email"], unique = true)],
)
data class TeacherEntity(
  @PrimaryKey val id: String,
  val email: String,
  val name: String,
  val passwordHash: String,
)

@Entity(
  tableName = "classrooms",
  indices = [Index(value = ["code"], unique = true)],
)
data class ClassroomEntity(
  @PrimaryKey val id: String,
  val teacherId: String,
  val code: String,
  val name: String,
  val createdAt: Long,
  val gradeCourse: String = "EP_5",
)

@Entity(
  tableName = "students",
  indices = [Index(value = ["classroomId", "studentCode"], unique = true)],
)
data class StudentEntity(
  @PrimaryKey val id: String,
  val classroomId: String,
  val studentCode: String,
  val pinCodesCsv: String,
  val avatar: String,
  val interestsCsv: String,
  val preferredFormat: String,
  val isCalibrated: Boolean,
  val effortPoints: Int,
  val badgesCsv: String,
  val mood: String,
  val consecutiveErrors: Int,
  val fatigueFlag: Boolean,
  val practiceMinutesWeek: Int,
  val updatedAt: Long,
  val miScoresCsv: String = "",
  val teacherAnchorIntelligence: String = "",
  val teacherTargetIntelligence: String = "",
  val teacherAdaptationNote: String = "",
  val duaFlagsCsv: String = "",
  val courseDiagnosticSummary: String = "",
)

@Entity(
  tableName = "mastery",
  indices = [Index(value = ["studentId", "skillCode"], unique = true)],
)
data class MasteryEntity(
  @PrimaryKey val id: String,
  val studentId: String,
  val skillCode: String,
  val pMastery: Double,
  val attempts: Int,
  val correctCount: Int,
  val streak: Int,
  val lastPracticedAt: Long,
  val nextReviewAt: Long,
)

@Entity(
  tableName = "learning_events",
  indices = [Index(value = ["classroomId", "timestamp"]), Index(value = ["studentId"])],
)
data class LearningEventEntity(
  @PrimaryKey val id: String,
  val studentId: String,
  val classroomId: String,
  val eventType: String,
  val skillCode: String,
  val formatCode: String,
  val isCorrect: Boolean,
  val errorPatternCode: String,
  val latencyMs: Long,
  val hintsUsed: Int,
  val timestamp: Long,
)

@Entity(tableName = "family_links")
data class FamilyLinkEntity(
  @PrimaryKey val token: String,
  val studentId: String,
  val classroomId: String,
  val createdAt: Long,
  val expiresAt: Long,
  val isRevoked: Boolean,
)

@Entity(
  tableName = "transversal_projects",
  indices = [Index(value = ["classroomId"])],
)
data class TransversalProjectEntity(
  @PrimaryKey val id: String,
  val classroomId: String,
  val title: String,
  val courseCode: String,
  val axisCode: String,
  val subjectsCsv: String,
  val competencesCsv: String,
  val stageObjectivesText: String,
  val specificCompetenciesText: String,
  val evaluationCriteriaText: String,
  val saberesBasicosText: String,
  val drivingQuestion: String,
  val finalProduct: String,
  val sessionsCount: Int,
  val phaseInitial: String,
  val phaseDevelopment: String,
  val phaseFinal: String,
  val duaMeasures: String,
  val miRolesText: String,
  val evaluationInstruments: String,
  val createdAt: Long,
  val isActiveForClass: Boolean = false,
)

@Entity(
  tableName = "project_evaluations",
  indices = [Index(value = ["projectId"]), Index(value = ["classroomId"])],
)
data class ProjectEvaluationEntity(
  @PrimaryKey val id: String,
  val projectId: String,
  val classroomId: String,
  val studentId: String,
  val criteriaLevelsCsv: String,
  val evidenceNote: String,
  val updatedAt: Long,
)
