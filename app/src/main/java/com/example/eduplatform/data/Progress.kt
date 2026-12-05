package com.example.eduplatform.data

import androidx.room.Entity

@Entity(tableName = "lesson_done", primaryKeys = ["userName", "lessonId"])
data class LessonDone(
    val userName: String,
    val lessonId: Int,
    val courseId: Int
)

@Entity(tableName = "course_test", primaryKeys = ["userName", "courseId"])
data class CourseTestResult(
    val userName: String,
    val courseId: Int,
    val score: Int,
    val total: Int
)

fun CourseTestResult.isPassed(): Boolean = total > 0 && score * 100 >= 80 * total