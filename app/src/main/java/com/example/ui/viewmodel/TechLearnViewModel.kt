package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ChatMessageEntity
import com.example.data.model.DoubtSolution
import com.example.data.model.FlashcardEntity
import com.example.data.model.LearningPack
import com.example.data.model.ProblemCoachState
import com.example.data.model.QuizQuestion
import com.example.data.model.StudyNoteEntity
import com.example.data.model.SubjectTopicGuide
import com.example.data.model.TranslationResult
import com.example.data.model.UserProgressEntity
import com.example.data.model.VideoLearningResult
import com.example.data.model.VisualConceptDiagram
import com.example.data.repository.TechLearnRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ScreenNav {
    HOME,
    CHAT,
    DOUBT_SOLVER,
    PROBLEM_COACH,
    SUBJECT_LEARNING,
    STUDY_PACK,
    VIDEO_LEARNING,
    VISUAL_LEARNING,
    TRANSLATION,
    QUIZ_FLASHCARDS,
    PROFILE_PLANS
}

class TechLearnViewModel(application: Application) : AndroidViewModel(application) {
    val repository = TechLearnRepository(application)

    // Current Screen
    private val _currentScreen = MutableStateFlow(ScreenNav.HOME)
    val currentScreen: StateFlow<ScreenNav> = _currentScreen.asStateFlow()

    // Status Message / Toast banner
    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    // 1. Data Streams from Room
    val chatMessages: StateFlow<List<ChatMessageEntity>> = repository.getChatMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val studyNotes: StateFlow<List<StudyNoteEntity>> = repository.getAllNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val flashcards: StateFlow<List<FlashcardEntity>> = repository.getAllFlashcards()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProgress: StateFlow<UserProgressEntity?> = repository.getUserProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // 2. Chat Screen State
    val chatInput = MutableStateFlow("")
    val selectedSubject = MutableStateFlow("All Subjects")
    val selectedLanguage = MutableStateFlow("English")
    val selectedLearningStyle = MutableStateFlow("Simple explanation")
    val isChatLoading = MutableStateFlow(false)

    // 3. Doubt Solver State
    val doubtInput = MutableStateFlow("")
    val doubtSolution = MutableStateFlow<DoubtSolution?>(null)
    val unlockedHintLevel = MutableStateFlow(0) // 0: None, 1: Hint 1, 2: Hint 2, 3: Hint 3, 4: Full solution
    val isSolvingDoubt = MutableStateFlow(false)

    // 4. Problem Coach State
    val coachTopicInput = MutableStateFlow("")
    val coachDifficulty = MutableStateFlow("Medium")
    val coachSession = MutableStateFlow<ProblemCoachState?>(null)
    val studentStepInput = MutableStateFlow("")
    val coachFeedback = MutableStateFlow<String?>(null)
    val revealedCoachHints = MutableStateFlow(0)
    val isEvaluatingCoach = MutableStateFlow(false)

    // 5. Subject Learning State
    val subjectTopicInput = MutableStateFlow("Newton's Laws")
    val subjectGuide = MutableStateFlow<SubjectTopicGuide?>(null)
    val isLoadingSubjectGuide = MutableStateFlow(false)

    // 6. Text/PDF to Learning Pack State
    val packTitleInput = MutableStateFlow("Operating Systems & Deadlocks")
    val packTextInput = MutableStateFlow("A deadlock occurs when a set of processes are blocked because each process is holding a resource and waiting for another resource held by another process. Four necessary conditions for deadlock are: Mutual exclusion, Hold and wait, No preemption, and Circular wait.")
    val learningPack = MutableStateFlow<LearningPack?>(null)
    val isGeneratingPack = MutableStateFlow(false)

    // 7. Video Language Learning State
    val videoUrlInput = MutableStateFlow("https://www.youtube.com/watch?v=aircAruvnKk")
    val videoSourceLang = MutableStateFlow("Auto Detect")
    val videoTargetLang = MutableStateFlow("English")
    val videoLearningResult = MutableStateFlow<VideoLearningResult?>(null)
    val isProcessingVideo = MutableStateFlow(false)

    // 8. Text to Visual Learning State
    val visualConceptInput = MutableStateFlow("Explain photosynthesis")
    val visualDiagram = MutableStateFlow<VisualConceptDiagram?>(null)
    val isGeneratingVisual = MutableStateFlow(false)
    val activeVisualStep = MutableStateFlow(1)

    // 9. Translation Tool State
    val translationInput = MutableStateFlow("")
    val translationTargetLang = MutableStateFlow("Telugu")
    val translationResult = MutableStateFlow<TranslationResult?>(null)
    val isTranslating = MutableStateFlow(false)

    // 10. Quiz & Flashcard Interactive State
    val activeQuizList = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val currentQuizIndex = MutableStateFlow(0)
    val selectedQuizAnswerIndex = MutableStateFlow<Int?>(null)
    val isQuizSubmitted = MutableStateFlow(false)
    val quizScoreCount = MutableStateFlow(0)

    val currentCardIndex = MutableStateFlow(0)
    val isFlashcardFlipped = MutableStateFlow(false)

    // 11. Text To Speech State
    val isTtsPlaying = MutableStateFlow(false)
    val speechSpeed = MutableStateFlow(1.0f)

    init {
        // Pre-load a sample subject guide & visual learning guide
        loadSubjectGuide("Physics", "Newton's Laws")
        loadVisualConcept("Photosynthesis")
    }

    fun navigateTo(screen: ScreenNav) {
        _currentScreen.value = screen
    }

    fun showBanner(msg: String) {
        _statusBanner.value = msg
    }

    fun dismissBanner() {
        _statusBanner.value = null
    }

    // Chat Actions
    fun sendChatMessage() {
        val query = chatInput.value.trim()
        if (query.isBlank()) return
        chatInput.value = ""
        isChatLoading.value = true

        viewModelScope.launch {
            try {
                repository.sendChatMessage(
                    text = query,
                    subject = selectedSubject.value,
                    language = selectedLanguage.value,
                    learningStyle = selectedLearningStyle.value
                )
            } catch (e: Exception) {
                showBanner("Error communicating with AI: ${e.localizedMessage}")
            } finally {
                isChatLoading.value = false
            }
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChat()
            showBanner("Chat history cleared")
        }
    }

    // Doubt Solver Actions
    fun solveDoubt() {
        val q = doubtInput.value.trim()
        if (q.isBlank()) return
        isSolvingDoubt.value = true
        unlockedHintLevel.value = 0

        viewModelScope.launch {
            try {
                val result = repository.aiService.solveDoubtProgressive(q, selectedSubject.value)
                doubtSolution.value = result
                repository.incrementUsage(aiMessages = 1)
            } catch (e: Exception) {
                showBanner("Could not solve doubt: ${e.message}")
            } finally {
                isSolvingDoubt.value = false
            }
        }
    }

    fun unlockNextHint() {
        if (unlockedHintLevel.value < 4) {
            unlockedHintLevel.value += 1
        }
    }

    fun revealFullSolution() {
        unlockedHintLevel.value = 4
    }

    // Problem Coach Actions
    fun startProblemCoach(topic: String = coachTopicInput.value) {
        isEvaluatingCoach.value = true
        revealedCoachHints.value = 0
        studentStepInput.value = ""
        coachFeedback.value = null

        viewModelScope.launch {
            try {
                val session = repository.aiService.getProblemCoachSession(topic, coachDifficulty.value)
                coachSession.value = session
                repository.incrementUsage(aiMessages = 1)
            } catch (e: Exception) {
                showBanner("Coach initialization failed: ${e.message}")
            } finally {
                isEvaluatingCoach.value = false
            }
        }
    }

    fun submitStudentStep() {
        val stepText = studentStepInput.value.trim()
        if (stepText.isBlank()) return
        isEvaluatingCoach.value = true

        viewModelScope.launch {
            kotlinx.coroutines.delay(800) // Realistic thoughtful AI evaluation
            val lower = stepText.lowercase()
            if (lower.contains("v^2") || lower.contains("equation") || lower.contains("formula") || lower.contains("decelerat") || lower.contains("isolate")) {
                coachFeedback.value = "Great logical thinking! Identifying the third kinematic equation connects distance directly without needing time. Now let's calculate the numerical value."
            } else {
                coachFeedback.value = "Interesting start! Consider which variables we already know (u, v, a) and what single formula links them to stopping distance s."
            }
            isEvaluatingCoach.value = false
        }
    }

    fun revealCoachHint() {
        val maxHints = coachSession.value?.hints?.size ?: 3
        if (revealedCoachHints.value < maxHints) {
            revealedCoachHints.value += 1
        }
    }

    // Subject Guide Actions
    fun loadSubjectGuide(subject: String, topic: String) {
        isLoadingSubjectGuide.value = true
        viewModelScope.launch {
            try {
                val guide = repository.aiService.getSubjectTopicGuide(subject, topic)
                subjectGuide.value = guide
            } catch (e: Exception) {
                showBanner("Could not load subject guide: ${e.message}")
            } finally {
                isLoadingSubjectGuide.value = false
            }
        }
    }

    // Learning Pack Actions
    fun generateLearningPack() {
        val text = packTextInput.value.trim()
        if (text.isBlank()) return
        isGeneratingPack.value = true

        viewModelScope.launch {
            try {
                val pack = repository.aiService.generateLearningPack(packTitleInput.value, text)
                learningPack.value = pack
                repository.incrementUsage(docQuota = 1)
                showBanner("Learning Pack generated successfully!")
            } catch (e: Exception) {
                showBanner("Failed to generate pack: ${e.message}")
            } finally {
                isGeneratingPack.value = false
            }
        }
    }

    fun saveLearningPackAsNote() {
        val pack = learningPack.value ?: return
        viewModelScope.launch {
            repository.saveNote(
                title = pack.title,
                subject = "Study Pack",
                summary = pack.summary,
                keyPoints = pack.keyPoints.joinToString("\n• "),
                formulas = pack.formulas.joinToString(" | ")
            )
            showBanner("Saved to Study Notes!")
        }
    }

    // Video Learning Actions
    fun processVideoLink() {
        val url = videoUrlInput.value.trim()
        if (url.isBlank()) return
        isProcessingVideo.value = true

        viewModelScope.launch {
            try {
                val result = repository.aiService.convertVideoLanguage(url, videoSourceLang.value, videoTargetLang.value)
                videoLearningResult.value = result
                repository.incrementUsage(videoQuota = 1)
                showBanner("Video transcript & multilingual study material ready!")
            } catch (e: Exception) {
                showBanner("Video processing error: ${e.message}")
            } finally {
                isProcessingVideo.value = false
            }
        }
    }

    // Visual Learning Actions
    fun loadVisualConcept(concept: String) {
        isGeneratingVisual.value = true
        viewModelScope.launch {
            try {
                val diagram = repository.aiService.generateVisualConcept(concept)
                visualDiagram.value = diagram
                activeVisualStep.value = 1
            } catch (e: Exception) {
                showBanner("Failed to generate visual concept: ${e.message}")
            } finally {
                isGeneratingVisual.value = false
            }
        }
    }

    // Translation Actions
    fun translateText() {
        val txt = translationInput.value.trim()
        if (txt.isBlank()) return
        isTranslating.value = true

        viewModelScope.launch {
            try {
                val res = repository.aiService.translateEducationalText(txt, translationTargetLang.value)
                translationResult.value = res
            } catch (e: Exception) {
                showBanner("Translation failed: ${e.message}")
            } finally {
                isTranslating.value = false
            }
        }
    }

    // Quiz & Flashcards Actions
    fun startQuiz(questions: List<QuizQuestion>) {
        if (questions.isEmpty()) return
        activeQuizList.value = questions
        currentQuizIndex.value = 0
        selectedQuizAnswerIndex.value = null
        isQuizSubmitted.value = false
        quizScoreCount.value = 0
        navigateTo(ScreenNav.QUIZ_FLASHCARDS)
    }

    fun selectQuizAnswer(index: Int) {
        if (isQuizSubmitted.value) return
        selectedQuizAnswerIndex.value = index
    }

    fun submitQuizAnswer() {
        val selected = selectedQuizAnswerIndex.value ?: return
        val currentQ = activeQuizList.value.getOrNull(currentQuizIndex.value) ?: return
        isQuizSubmitted.value = true
        if (selected == currentQ.correctIndex) {
            quizScoreCount.value += 1
        }
    }

    fun nextQuizQuestion() {
        if (currentQuizIndex.value < activeQuizList.value.size - 1) {
            currentQuizIndex.value += 1
            selectedQuizAnswerIndex.value = null
            isQuizSubmitted.value = false
        } else {
            // Quiz finished, save record
            viewModelScope.launch {
                repository.recordQuizScore(
                    topic = "Quick Quiz",
                    score = quizScoreCount.value,
                    total = activeQuizList.value.size
                )
            }
        }
    }

    fun updateFlashcardStatus(card: FlashcardEntity, status: String) {
        viewModelScope.launch {
            repository.updateFlashcardStatus(card, status)
        }
    }

    fun addFlashcard(topic: String, question: String, answer: String) {
        viewModelScope.launch {
            repository.addFlashcard(topic, question, answer)
            showBanner("New flashcard added!")
        }
    }

    // TTS Audio Narration
    fun speakText(text: String) {
        repository.speak(text, speechSpeed.value)
        isTtsPlaying.value = true
    }

    fun stopSpeaking() {
        repository.stopSpeaking()
        isTtsPlaying.value = false
    }

    fun setSpeechSpeed(speed: Float) {
        speechSpeed.value = speed
    }

    // Plan & Account
    fun upgradePlan(plan: String) {
        viewModelScope.launch {
            repository.upgradePlan(plan)
            showBanner("Successfully upgraded to $plan Plan!")
        }
    }

    fun deleteAccountData(deleteChats: Boolean, deleteNotes: Boolean, deleteCards: Boolean) {
        viewModelScope.launch {
            repository.deleteUserData(deleteChats, deleteNotes, deleteCards)
            showBanner("Requested data has been permanently deleted.")
        }
    }

    override fun onCleared() {
        super.onCleared()
        repository.shutdown()
    }
}
