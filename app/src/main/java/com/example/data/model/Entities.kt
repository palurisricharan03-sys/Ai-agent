package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conversationId: String = "default",
    val sender: String, // "user" or "ai"
    val text: String,
    val subject: String = "All Subjects",
    val language: String = "English",
    val learningStyle: String = "Simple explanation",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "study_notes")
data class StudyNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String,
    val summary: String,
    val keyPointsJson: String, // JSON or newline separated list
    val formulas: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "flashcards")
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val topic: String,
    val question: String,
    val answer: String,
    val status: String = "new" // "new", "known", "review", "difficult"
)

@Entity(tableName = "quiz_records")
data class QuizRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val topic: String,
    val score: Int,
    val total: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val id: Int = 1,
    val questionsSolved: Int = 14,
    val topicsLearned: Int = 6,
    val studyMinutes: Int = 185,
    val streakDays: Int = 5,
    val aiMessagesUsed: Int = 7,
    val aiMessagesLimit: Int = 25,
    val docQuotaUsed: Int = 2,
    val docQuotaLimit: Int = 5,
    val videoQuotaUsed: Int = 1,
    val videoQuotaLimit: Int = 3,
    val voiceMinutesUsed: Int = 8,
    val voiceMinutesLimit: Int = 30,
    val planType: String = "Free" // "Free", "Student", "Pro"
)
