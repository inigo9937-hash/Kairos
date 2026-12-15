package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KairosDao {

  @Query("SELECT COUNT(*) FROM classrooms")
  suspend fun classroomCount(): Int

  @Query("SELECT * FROM teachers WHERE email = :email LIMIT 1")
  suspend fun findTeacherByEmail(email: String): TeacherEntity?

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertTeacher(teacher: TeacherEntity)

  @Query("SELECT * FROM classrooms ORDER BY createdAt ASC")
  fun observeClassrooms(): Flow<List<ClassroomEntity>>

  @Query("SELECT * FROM classrooms WHERE UPPER(code) = UPPER(:code) LIMIT 1")
  suspend fun findClassroomByCode(code: String): ClassroomEntity?

  @Query("SELECT * FROM classrooms WHERE id = :id LIMIT 1")
  suspend fun findClassroomById(id: String): ClassroomEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertClassroom(classroom: ClassroomEntity)

  @Update
  suspend fun updateClassroom(classroom: ClassroomEntity)

  @Query("SELECT * FROM students WHERE classroomId = :classroomId ORDER BY studentCode ASC")
  fun observeStudentsInClassroom(classroomId: String): Flow<List<StudentEntity>>

  @Query("SELECT * FROM students WHERE classroomId = :classroomId ORDER BY studentCode ASC")
  suspend fun getStudentsInClassroom(classroomId: String): List<StudentEntity>

  @Query("SELECT * FROM students WHERE id = :studentId LIMIT 1")
  fun observeStudent(studentId: String): Flow<StudentEntity?>

  @Query("SELECT * FROM students WHERE id = :studentId LIMIT 1")
  suspend fun getStudentById(studentId: String): StudentEntity?

  @Query("SELECT * FROM students WHERE classroomId = :classroomId AND UPPER(studentCode) = UPPER(:studentCode) LIMIT 1")
  suspend fun findStudentByCode(classroomId: String, studentCode: String): StudentEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertStudents(students: List<StudentEntity>)

  @Update
  suspend fun updateStudent(student: StudentEntity)

  @Query("SELECT * FROM mastery WHERE studentId = :studentId")
  fun observeStudentMastery(studentId: String): Flow<List<MasteryEntity>>

  @Query("SELECT * FROM mastery WHERE studentId = :studentId")
  suspend fun getStudentMastery(studentId: String): List<MasteryEntity>

  @Query("SELECT * FROM mastery WHERE studentId IN (SELECT id FROM students WHERE classroomId = :classroomId)")
  fun observeClassroomMastery(classroomId: String): Flow<List<MasteryEntity>>

  @Query("SELECT * FROM mastery WHERE studentId IN (SELECT id FROM students WHERE classroomId = :classroomId)")
  suspend fun getClassroomMastery(classroomId: String): List<MasteryEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertMastery(items: List<MasteryEntity>)

  @Query("SELECT * FROM learning_events WHERE classroomId = :classroomId ORDER BY timestamp DESC LIMIT 200")
  fun observeClassroomEvents(classroomId: String): Flow<List<LearningEventEntity>>

  @Query("SELECT * FROM learning_events WHERE studentId = :studentId ORDER BY timestamp DESC LIMIT 60")
  fun observeStudentEvents(studentId: String): Flow<List<LearningEventEntity>>

  @Query("SELECT * FROM learning_events WHERE classroomId = :classroomId ORDER BY timestamp DESC")
  suspend fun getAllClassroomEvents(classroomId: String): List<LearningEventEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertEvent(event: LearningEventEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertEvents(events: List<LearningEventEntity>)

  @Query("SELECT * FROM family_links WHERE UPPER(token) = UPPER(:token) LIMIT 1")
  suspend fun findFamilyLink(token: String): FamilyLinkEntity?

  @Query("SELECT * FROM family_links WHERE studentId = :studentId ORDER BY createdAt DESC LIMIT 1")
  fun observeLatestFamilyLink(studentId: String): Flow<FamilyLinkEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertFamilyLink(link: FamilyLinkEntity)

  @Query("SELECT * FROM transversal_projects WHERE classroomId = :classroomId ORDER BY isActiveForClass DESC, createdAt DESC")
  fun observeClassroomProjects(classroomId: String): Flow<List<TransversalProjectEntity>>

  @Query("SELECT COUNT(*) FROM transversal_projects WHERE classroomId = :classroomId")
  suspend fun countClassroomProjects(classroomId: String): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProject(project: TransversalProjectEntity)

  @Query("UPDATE transversal_projects SET isActiveForClass = CASE WHEN id = :projectId THEN 1 ELSE 0 END WHERE classroomId = :classroomId")
  suspend fun setActiveProjectForClassroom(classroomId: String, projectId: String)

  @Query("DELETE FROM transversal_projects WHERE id = :projectId")
  suspend fun deleteProject(projectId: String)

  @Query("SELECT * FROM project_evaluations WHERE classroomId = :classroomId")
  fun observeClassroomProjectEvaluations(classroomId: String): Flow<List<ProjectEvaluationEntity>>

  @Query("SELECT COUNT(*) FROM project_evaluations WHERE classroomId = :classroomId")
  suspend fun countClassroomProjectEvaluations(classroomId: String): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProjectEvaluation(evaluation: ProjectEvaluationEntity)

  @Query("DELETE FROM project_evaluations WHERE projectId = :projectId")
  suspend fun deleteEvaluationsForProject(projectId: String)

  // RGPD Art. 17: Right to erasure for a student's personal learning trace
  @Query("DELETE FROM mastery WHERE studentId = :studentId")
  suspend fun deleteStudentMastery(studentId: String)

  @Query("DELETE FROM learning_events WHERE studentId = :studentId")
  suspend fun deleteStudentEvents(studentId: String)

  @Query("DELETE FROM family_links WHERE studentId = :studentId")
  suspend fun deleteStudentFamilyLinks(studentId: String)

  @Query("DELETE FROM project_evaluations WHERE studentId = :studentId")
  suspend fun deleteStudentProjectEvaluations(studentId: String)
}
