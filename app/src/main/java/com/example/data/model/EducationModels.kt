package com.example.data.model

data class SubjectItem(
    val name: String,
    val icon: String,
    val description: String
)

data class DoubtSolution(
    val question: String,
    val subject: String,
    val understanding: String,
    val keyConcept: String,
    val hint1: String,
    val hint2: String,
    val hint3: String,
    val stepByStep: List<String>,
    val finalAnswer: String,
    val whyCorrect: String,
    val similarExample: String,
    val practiceQuestion: String
)

data class ProblemCoachState(
    val problemTitle: String,
    val difficulty: String, // Easy, Medium, Hard, Expert
    val problemStatement: String,
    val knownInfo: List<String>,
    val unknownInfo: List<String>,
    val recommendedMethods: List<String>,
    val guidedPrompt: String = "What do you think the first step should be?",
    val hints: List<String>,
    val steps: List<String>,
    val solution: String,
    val practiceProblem: String
)

data class SubjectTopicGuide(
    val subject: String,
    val topic: String,
    val simpleExplanation: String,
    val detailedExplanation: String,
    val realLifeExample: String,
    val keyFormulas: List<String>,
    val visualSummary: String,
    val practiceProblems: List<String>,
    val revisionNotes: List<String>
)

data class LearningPack(
    val title: String,
    val sourceText: String,
    val summary: String,
    val keyPoints: List<String>,
    val definitions: List<Pair<String, String>>,
    val formulas: List<String>,
    val mcqs: List<QuizQuestion>,
    val flashcards: List<Pair<String, String>>,
    val studyPlan: List<String>
)

data class VideoLearningResult(
    val videoUrl: String,
    val spokenLanguage: String,
    val targetLanguage: String,
    val originalTitle: String,
    val transcriptSnippet: String,
    val translatedTranscript: String,
    val keyTakeaways: List<String>,
    val generatedNotes: String,
    val quizQuestions: List<QuizQuestion>
)

data class VisualConceptDiagram(
    val conceptTitle: String,
    val mainIdea: String,
    val steps: List<VisualStep>,
    val keyTerms: List<Pair<String, String>>,
    val summary: String
)

data class VisualStep(
    val stepNumber: Int,
    val title: String,
    val description: String,
    val badge: String
)

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class TranslationResult(
    val originalText: String,
    val sourceLang: String,
    val targetLang: String,
    val translatedText: String,
    val simplifiedText: String
)
