package com.example.eduplatform.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "test_questions")
data class TestQuestion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val lessonId: Int,
    val question: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val correctOption: String
)