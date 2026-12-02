package com.example.data.repository

import android.content.Context
import android.speech.tts.TextToSpeech
import com.example.data.api.AiEducationService
import com.example.data.local.AppDatabase
import com.example.data.model.ChatMessageEntity
import com.example.data.model.FlashcardEntity
import com.example.data.model.QuizRecordEntity
import com.example.data.model.StudyNoteEntity
import com.example.data.model.UserProgressEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.Locale

class TechLearnRepository(
    private val context: Context,
    private val database: AppDatabase = AppDatabase.getDatabase(context),
    val aiService: AiEducationService = AiEducationService()
) {
    private val chatDao = database.chatDao()
    private val notesDao = database.notesDao()
    private val flashcardDao = database.flashcardDao()
    private val progressDao = database.progressDao()

    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                try {
                    if (status == TextToSpeech.SUCCESS) {
                        tts?.language = Locale.US
                        isTtsReady = true
                    }
                } catch (_: Throwable) {
                    isTtsReady = false
                }
            }
        } catch (_: Throwable) {
            tts = null
            isTtsReady = false
        }

        // Initialize default user progress and demo flashcards if not present
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val progress = progressDao.getProgress().firstOrNull()
                if (progress == null) {
                    progressDao.setProgress(
                        UserProgressEntity(
                            id = 1,
                            questionsSolved = 18,
                            topicsLearned = 8,
                            studyMinutes = 145,
                            streakDays = 5,
                            aiMessagesUsed = 6,
                            aiMessagesLimit = 25,
                            docQuotaUsed = 1,
                            docQuotaLimit = 5,
                            videoQuotaUsed = 1,
                            videoQuotaLimit = 3,
                            voiceMinutesUsed = 4,
                            voiceMinutesLimit = 30,
                            planType = "Free"
                        )
                    )

                    flashcardDao.insertAll(
                        listOf(
                            FlashcardEntity(
                                topic = "Physics",
                                question = "What is Newton's Second Law of Motion?",
                                answer = "Force equals mass times acceleration: F = m × a (or rate of change of linear momentum dp/dt).",
                                status = "known"
                            ),
                            FlashcardEntity(
                                topic = "Computer Science",
                                question = "What is the worst-case time complexity of QuickSort?",
                                answer = "O(n²) when the pivot selection is unbalanced, but O(n log n) on average.",
                                status = "review"
                            ),
                            FlashcardEntity(
                                topic = "Chemistry",
                                question = "What is Le Chatelier's Principle?",
                                answer = "If a dynamic equilibrium is disturbed by changing conditions, the position of equilibrium shifts to counteract the change.",
                                status = "difficult"
                            ),
                            FlashcardEntity(
                                topic = "Mathematics",
                                question = "What is Euler's Formula relating complex analysis and trigonometry?",
                                answer = "e^(iθ) = cos(θ) + i sin(θ). For θ = π, it gives Euler's Identity: e^(iπ) + 1 = 0.",
                                status = "known"
                            )
                        )
                    )
                }
            } catch (_: Throwable) {
                // Safeguard against SQLite/Room initial state issues
            }
        }
    }

    // Chat operations
    fun getChatMessages(convId: String = "default"): Flow<List<ChatMessageEntity>> =
        chatDao.getMessagesForConversation(convId)

    suspend fun sendChatMessage(
        text: String,
        subject: String,
        language: String,
        learningStyle: String,
        convId: String = "default"
    ): String {
        // Save user message
        chatDao.insertMessage(
            ChatMessageEntity(
                conversationId = convId,
                sender = "user",
                text = text,
                subject = subject,
                language = language,
                learningStyle = learningStyle
            )
        )

        // Increment quota
        incrementUsage(aiMessages = 1)

        // Generate AI response
        val response = aiService.sendChatMessage(text, subject, language, learningStyle)

        // Save AI message
        chatDao.insertMessage(
            ChatMessageEntity(
                conversationId = convId,
                sender = "ai",
                text = response,
                subject = subject,
                language = language,
                learningStyle = learningStyle
            )
        )

        return response
    }

    suspend fun clearChat() {
        chatDao.clearAllMessages()
    }

    // Notes operations
    fun getAllNotes(): Flow<List<StudyNoteEntity>> = notesDao.getAllNotes()

    suspend fun saveNote(title: String, subject: String, summary: String, keyPoints: String, formulas: String = "") {
        notesDao.insertNote(
            StudyNoteEntity(
                title = title,
                subject = subject,
                summary = summary,
                keyPointsJson = keyPoints,
                formulas = formulas
            )
        )
        incrementUsage(topicsLearned = 1)
    }

    suspend fun deleteNote(note: StudyNoteEntity) = notesDao.deleteNote(note)

    // Flashcard operations
    fun getAllFlashcards(): Flow<List<FlashcardEntity>> = flashcardDao.getAllFlashcards()

    suspend fun updateFlashcardStatus(card: FlashcardEntity, newStatus: String) {
        flashcardDao.updateFlashcard(card.copy(status = newStatus))
    }

    suspend fun addFlashcard(topic: String, question: String, answer: String) {
        flashcardDao.insertFlashcard(
            FlashcardEntity(
                topic = topic,
                question = question,
                answer = answer,
                status = "new"
            )
        )
    }

    // Progress and plans
    fun getUserProgress(): Flow<UserProgressEntity?> = progressDao.getProgress()

    suspend fun upgradePlan(newPlan: String) {
        val current = progressDao.getProgress().firstOrNull() ?: UserProgressEntity()
        val updated = when (newPlan) {
            "Student" -> current.copy(
                planType = "Student (₹49/mo)",
                aiMessagesLimit = 500,
                docQuotaLimit = 100,
                videoQuotaLimit = 50,
                voiceMinutesLimit = 300
            )
            "Pro" -> current.copy(
                planType = "Pro (₹99/mo)",
                aiMessagesLimit = 2000,
                docQuotaLimit = 500,
                videoQuotaLimit = 200,
                voiceMinutesLimit = 1000
            )
            else -> current.copy(
                planType = "Free",
                aiMessagesLimit = 25,
                docQuotaLimit = 5,
                videoQuotaLimit = 3,
                voiceMinutesLimit = 30
            )
        }
        progressDao.setProgress(updated)
    }

    suspend fun incrementUsage(
        aiMessages: Int = 0,
        docQuota: Int = 0,
        videoQuota: Int = 0,
        voiceMins: Int = 0,
        questionsSolved: Int = 0,
        topicsLearned: Int = 0
    ) {
        val current = progressDao.getProgress().firstOrNull() ?: UserProgressEntity()
        val updated = current.copy(
            aiMessagesUsed = current.aiMessagesUsed + aiMessages,
            docQuotaUsed = current.docQuotaUsed + docQuota,
            videoQuotaUsed = current.videoQuotaUsed + videoQuota,
            voiceMinutesUsed = current.voiceMinutesUsed + voiceMins,
            questionsSolved = current.questionsSolved + questionsSolved,
            topicsLearned = current.topicsLearned + topicsLearned
        )
        progressDao.setProgress(updated)
    }

    // Quiz records
    fun getQuizRecords(): Flow<List<QuizRecordEntity>> = progressDao.getAllQuizRecords()

    suspend fun recordQuizScore(topic: String, score: Int, total: Int) {
        progressDao.insertQuizRecord(
            QuizRecordEntity(
                topic = topic,
                score = score,
                total = total
            )
        )
        incrementUsage(questionsSolved = total)
    }

    // TTS Control
    fun speak(text: String, speed: Float = 1.0f) {
        try {
            if (!isTtsReady || tts == null) return
            val cleanText = text.replace(Regex("[#*`$]"), " ").trim()
            tts?.setSpeechRate(speed)
            tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "TechLearnTTS")
        } catch (_: Throwable) {
            // TTS error ignored safely
        }
    }

    fun stopSpeaking() {
        try {
            tts?.stop()
        } catch (_: Throwable) {
            // Ignore
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Throwable) {
            // Ignore
        }
    }

    // Privacy & Account Data Deletion
    suspend fun deleteUserData(deleteConversations: Boolean, deleteNotes: Boolean, deleteCards: Boolean) {
        if (deleteConversations) chatDao.clearAllMessages()
        if (deleteNotes) notesDao.clearAllNotes()
        if (deleteCards) flashcardDao.clearAllFlashcards()
    }
}
