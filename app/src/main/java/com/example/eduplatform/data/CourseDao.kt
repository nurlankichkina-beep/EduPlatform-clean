package com.example.eduplatform.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY views DESC")
    fun getAllCourses(): Flow<List<Course>>

    @Query("SELECT * FROM courses WHERE id = :id LIMIT 1")
    suspend fun getCourseById(id: Int): Course?

    @Query("SELECT COUNT(*) FROM courses")
    suspend fun getCourseCount(): Int

    @Query("SELECT * FROM lessons ORDER BY courseId, orderIndex")
    fun getAllLessons(): Flow<List<Lesson>>

    @Query("SELECT * FROM lessons WHERE courseId = :courseId ORDER BY orderIndex ASC")
    fun getLessonsByCourse(courseId: Int): Flow<List<Lesson>>

    @Query("SELECT * FROM lessons WHERE courseId = :courseId ORDER BY orderIndex ASC")
    suspend fun getLessonsOnce(courseId: Int): List<Lesson>

    @Query("SELECT * FROM lessons WHERE id = :id LIMIT 1")
    suspend fun getLessonById(id: Int): Lesson?

    @Query("SELECT * FROM lessons WHERE courseId = :courseId AND orderIndex > :orderIndex ORDER BY orderIndex ASC LIMIT 1")
    suspend fun getNextLesson(courseId: Int, orderIndex: Int): Lesson?

    @Query("UPDATE lessons SET content = :content WHERE id = :id")
    suspend fun updateLessonContent(id: Int, content: String)

    @Query("SELECT * FROM test_questions WHERE lessonId = :lessonId")
    suspend fun getQuestionsByLesson(lessonId: Int): List<TestQuestion>

    @Query("SELECT * FROM test_questions WHERE id = :id LIMIT 1")
    suspend fun getQuestionById(id: Int): TestQuestion?

    @Query("UPDATE courses SET views = views + 1 WHERE id = :courseId")
    suspend fun incrementCourseViews(courseId: Int)

    @Query("SELECT * FROM lesson_done WHERE userName = :userName")
    fun getDone(userName: String): Flow<List<LessonDone>>

    @Query("SELECT * FROM lesson_done WHERE userName = :userName AND lessonId = :lessonId LIMIT 1")
    suspend fun getDoneRow(userName: String, lessonId: Int): LessonDone?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markDone(done: LessonDone)

    @Query("SELECT * FROM course_test WHERE userName = :userName")
    fun getTests(userName: String): Flow<List<CourseTestResult>>

    @Query("SELECT * FROM course_test WHERE userName = :userName AND courseId = :courseId LIMIT 1")
    suspend fun getTest(userName: String, courseId: Int): CourseTestResult?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveTest(result: CourseTestResult)

    @Insert
    suspend fun insertCourse(course: Course): Long

    @Insert
    suspend fun insertLesson(lesson: Lesson): Long

    @Insert
    suspend fun insertTestQuestion(question: TestQuestion): Long
}