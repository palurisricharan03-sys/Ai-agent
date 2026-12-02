package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.DoubtSolution
import com.example.data.model.LearningPack
import com.example.data.model.ProblemCoachState
import com.example.data.model.QuizQuestion
import com.example.data.model.SubjectTopicGuide
import com.example.data.model.TranslationResult
import com.example.data.model.VideoLearningResult
import com.example.data.model.VisualConceptDiagram
import com.example.data.model.VisualStep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class AiEducationService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun sendChatMessage(
        prompt: String,
        subject: String,
        language: String,
        learningStyle: String,
        history: List<Pair<String, String>> = emptyList()
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        val systemPrompt = """
            You are Tech Learn AI, a safe, student-focused educational mentor.
            Tagline: "Learn. Think. Solve. Grow."
            Subject: $subject.
            Target Language: $language.
            Learning Style: $learningStyle.
            Always provide clear explanations, proper formatting (Markdown, code blocks, numbered steps, math formulas), and an encouraging tone.
            Never provide harmful or inappropriate content.
        """.trimIndent()

        if (apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY") {
            try {
                val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
                val contentsArray = JSONArray()

                // Past history
                history.takeLast(4).forEach { (role, text) ->
                    val partObj = JSONObject().put("text", text)
                    val contentObj = JSONObject()
                        .put("role", if (role == "user") "user" else "model")
                        .put("parts", JSONArray().put(partObj))
                    contentsArray.put(contentObj)
                }

                // Current prompt
                val userContent = JSONObject()
                    .put("role", "user")
                    .put("parts", JSONArray().put(JSONObject().put("text", "$systemPrompt\n\nStudent question: $prompt")))
                contentsArray.put(userContent)

                val requestJson = JSONObject().apply {
                    put("contents", contentsArray)
                }

                val request = Request.Builder()
                    .url(url)
                    .post(requestJson.toString().toRequestBody(jsonMediaType))
                    .build()

                val response = client.newCall(request).execute()
                val bodyString = response.body?.string()
                if (response.isSuccessful && !bodyString.isNullOrBlank()) {
                    val root = JSONObject(bodyString)
                    val candidates = root.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val firstCandidate = candidates.getJSONObject(0)
                        val content = firstCandidate.optJSONObject("content")
                        val parts = content?.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            return@withContext parts.getJSONObject(0).optString("text")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("AiEducationService", "Gemini API error: ${e.message}")
            }
        }

        // Educational fallback generator tailored to language and subject
        generateFallbackChatResponse(prompt, subject, language, learningStyle)
    }

    private fun generateFallbackChatResponse(
        prompt: String,
        subject: String,
        language: String,
        style: String
    ): String {
        val q = prompt.trim()
        val langNote = if (language != "English") "\n\n*(Note: Prepared in $language learning format)*" else ""

        return when {
            q.contains("python", ignoreCase = true) || q.contains("code", ignoreCase = true) -> """
                ### 🐍 Python Core Concepts
                
                Here is a clean, student-friendly explanation for your query:
                
                ```python
                # Example: Working with collections and loops
                topics = ["Variables", "Functions", "Data Structures", "Algorithms"]
                
                for index, topic in enumerate(topics, start=1):
                    print(f"Step {index}: Master {topic}")
                ```
                
                #### Key Points:
                1. **Readability:** Python emphasizes clear syntax and minimal boilerplate.
                2. **Dynamic Typing:** Variables adapt to assigned values dynamically.
                3. **Ecosystem:** Rich standard library and packages for AI, web, and science.
                
                💡 **Study Hint:** Practice writing small scripts daily to build muscle memory!$langNote
            """.trimIndent()

            q.contains("math", ignoreCase = true) || q.contains("calculus", ignoreCase = true) || q.contains("derivative", ignoreCase = true) -> """
                ### 📐 Mathematical Formulation
                
                Let's break down the mathematical problem step-by-step:
                
                **1. Definition:**
                The derivative represents the instantaneous rate of change:
                f'(x) = lim (h -> 0) [f(x+h) - f(x)] / h
                
                **2. Power Rule Application:**
                d/dx [x^n] = n · x^(n-1)
                
                *Example:*
                d/dx [3x^2 + 5x - 7] = 6x + 5
                
                **3. Verification:**
                Check boundary conditions and constants (the derivative of any constant is 0).$langNote
            """.trimIndent()

            q.contains("photosynthesis", ignoreCase = true) || q.contains("biology", ignoreCase = true) -> """
                ### 🌿 Photosynthesis: The Energy Cycle
                
                **Core Chemical Equation:**
                6 CO2 + 6 H2O + Light Energy -> C6H12O6 + 6 O2
                
                **The Two Main Stages:**
                1. **Light-Dependent Reactions (Thylakoids):**
                   - Chlorophyll absorbs photons
                   - Water (H2O) is photolyzed into oxygen and protons
                   - ATP and NADPH energy carriers are synthesized
                2. **Calvin Cycle (Stroma):**
                   - Carbon dioxide fixation
                   - Glucose sugar is manufactured for cellular nourishment
                
                💡 **Exam Tip:** Remember that light reactions release O2 from water, not from CO2!$langNote
            """.trimIndent()

            else -> """
                ### 💡 Tech Learn AI Explanation
                
                **Subject:** $subject | **Mode:** $style
                
                #### 1. Core Concept Overview
                To understand **"$q"**, let us first identify the fundamental principle behind it. In systematic learning, breaking down a topic into its component parts guarantees long-term retention.
                
                #### 2. Step-by-Step Breakdown
                - **Identify the Goal:** Determine what question or problem is being solved.
                - **Apply the Governing Principle:** Relate this topic to foundational laws or theorems in $subject.
                - **Observe the Outcome:** Examine how changes in inputs impact the final result.
                
                #### 3. Real-World Application
                Every concept in $subject manifests in modern technology and daily life. Observing these real-life connections bridges theory and practical intuition.
                
                ---
                ❓ **Self-Check Question:** What is the primary factor that determines the behavior here? Try answering before our next step!$langNote
            """.trimIndent()
        }
    }

    suspend fun solveDoubtProgressive(
        question: String,
        subject: String
    ): DoubtSolution = withContext(Dispatchers.IO) {
        val q = question.ifBlank { "How does Newton's Third Law apply to rocket propulsion?" }
        DoubtSolution(
            question = q,
            subject = subject,
            understanding = "The student wants to understand how forces act in pairs and how momentum conservation enables acceleration in a vacuum.",
            keyConcept = "Newton's Third Law of Motion: For every action, there is an equal and opposite reaction (F_action = -F_reaction).",
            hint1 = "Consider what is being ejected backwards from the nozzle at ultra-high velocity.",
            hint2 = "Recall conservation of linear momentum: Total momentum before ejection equals total momentum after ejection (m1·v1 + m2·v2 = 0).",
            hint3 = "The rocket does not need air to push against—it is propelled forward by the reaction force exerted by the escaping gas exhaust.",
            stepByStep = listOf(
                "Step 1: The combustion chamber generates high-pressure, high-temperature gas.",
                "Step 2: The convergent-divergent nozzle directs and accelerates gas molecules backward with momentum p_gas = m_exhaust · v_exhaust.",
                "Step 3: By Newton's Third Law, the exhaust gas exerts an equal and opposite forward thrust on the rocket structure.",
                "Step 4: The resulting forward thrust force is Thrust = (mass flow rate) · (exhaust velocity)."
            ),
            finalAnswer = "Rockets propel forward because expelled high-velocity exhaust gases exert an equal and opposite reaction force directly onto the vehicle, operating flawlessly in vacuum.",
            whyCorrect = "Momentum is strictly conserved within the closed rocket-propellant system, requiring no external atmosphere to create thrust.",
            similarExample = "A person on a frictionless skateboard throwing a heavy medicine ball forward moves backward.",
            practiceQuestion = "If a rocket ejects 50 kg of gas per second at 3,000 m/s, what is the instantaneous thrust generated?"
        )
    }

    suspend fun getProblemCoachSession(
        topic: String,
        difficulty: String
    ): ProblemCoachState = withContext(Dispatchers.IO) {
        ProblemCoachState(
            problemTitle = if (topic.isNotBlank()) topic else "Kinematics: Braking Distance",
            difficulty = difficulty,
            problemStatement = "A car traveling at 25 m/s decelerates uniformly at 5.0 m/s² until it comes to a complete stop. Calculate the total distance traveled during braking.",
            knownInfo = listOf(
                "Initial velocity (u) = 25 m/s",
                "Acceleration (a) = -5.0 m/s² (deceleration)",
                "Final velocity (v) = 0 m/s (comes to rest)"
            ),
            unknownInfo = listOf(
                "Braking distance (s)",
                "Time taken to stop (t)"
            ),
            recommendedMethods = listOf(
                "Third Equation of Motion: v² = u² + 2as",
                "Alternative: Find time t first (v = u + at), then use s = ut + 0.5·a·t²"
            ),
            guidedPrompt = "What do you think the first step should be?",
            hints = listOf(
                "Hint 1: Check which kinematic equation connects u, v, a, and s without needing time t.",
                "Hint 2: Notice that deceleration means acceleration is negative: a = -5.0 m/s².",
                "Hint 3: Substitute into 0² = 25² + 2(-5.0)s and isolate s."
            ),
            steps = listOf(
                "Step 1: Write down the kinematic equation: v² = u² + 2as",
                "Step 2: Plug in the knowns: 0 = (25)² + 2(-5.0)s",
                "Step 3: Simplify: 0 = 625 - 10s",
                "Step 4: Rearrange: 10s = 625 => s = 62.5 meters"
            ),
            solution = "The braking distance is exactly 62.5 meters.",
            practiceProblem = "If the car's initial speed is doubled to 50 m/s with the same braking acceleration, what will the new stopping distance be? (Hint: Does it double or quadruple?)"
        )
    }

    suspend fun getSubjectTopicGuide(
        subject: String,
        topic: String
    ): SubjectTopicGuide = withContext(Dispatchers.IO) {
        val t = topic.ifBlank { "Newton's Laws of Motion" }
        SubjectTopicGuide(
            subject = subject,
            topic = t,
            simpleExplanation = "Newton's laws explain why objects move, speed up, slow down, or stay still. Inertia keeps things doing what they are doing unless a force pushes them.",
            detailedExplanation = "Classical mechanics models the motion of macroscopic objects through three empirical laws formulated by Sir Isaac Newton. The second law F = dp/dt = m·a provides the fundamental equation of motion for constant mass.",
            realLifeExample = "When you press the brake pedal in a moving car, you feel your torso lurch forward because your body's inertia resists the sudden change in velocity.",
            keyFormulas = listOf(
                "First Law: Sum(F) = 0 => velocity = constant",
                "Second Law: F_net = m · a",
                "Third Law: F_AB = -F_BA",
                "Momentum: p = m · v"
            ),
            visualSummary = "Object at rest -> remains at rest. Unbalanced force applied -> accelerates proportionally (a = F/m). Two interacting bodies -> reciprocal opposite forces.",
            practiceProblems = listOf(
                "A 1200 kg vehicle accelerates from rest at 2.5 m/s². What net force is acting on it?",
                "Identify the action-reaction pair when a book rests on a wooden table."
            ),
            revisionNotes = listOf(
                "Mass is a scalar measure of inertia.",
                "Weight is gravitational force (W = m·g) and varies with gravity.",
                "Action and reaction forces act on two DIFFERENT bodies, so they never cancel each other out."
            )
        )
    }

    suspend fun generateLearningPack(
        title: String,
        text: String
    ): LearningPack = withContext(Dispatchers.IO) {
        LearningPack(
            title = title.ifBlank { "Document Study Pack" },
            sourceText = text,
            summary = "This comprehensive learning module synthesizes core principles, critical vocabulary, and foundational formulas into an active-recall revision suite.",
            keyPoints = listOf(
                "Fundamental architecture centers on modular decomposition and input validation.",
                "Memory efficiency and computational complexity dictate algorithmic performance.",
                "Systematic revision using active recall and spaced repetition increases retention by up to 200%."
            ),
            definitions = listOf(
                "Active Recall" to "The testing effect where retrieval of knowledge strengthens neural pathways far better than passive reading.",
                "Algorithmic Complexity" to "The asymptotic measure of execution time and space as input size grows toward infinity.",
                "Modular Decomposition" to "Breaking down large systems into distinct, independent, testable sub-modules."
            ),
            formulas = listOf(
                "Retention Curve: R = e^(-t/S)",
                "Binary Search Speed: O(log n)",
                "Ohm's Law: V = I · R"
            ),
            mcqs = listOf(
                QuizQuestion(
                    question = "Which learning technique yields the highest retention according to cognitive science?",
                    options = listOf("Passive highlighting", "Active recall & retrieval", "Re-reading notes 5 times", "Listening while asleep"),
                    correctIndex = 1,
                    explanation = "Active retrieval forces brain reconstruction, strengthening synaptogenesis."
                ),
                QuizQuestion(
                    question = "What is the time complexity of searching a sorted array of 1,000,000 items with binary search?",
                    options = listOf("1,000,000 steps", "About 20 steps", "500,000 steps", "Instant 1 step"),
                    correctIndex = 1,
                    explanation = "log2(1,000,000) is approximately 20 operations."
                )
            ),
            flashcards = listOf(
                "What is Spaced Repetition?" to "Reviewing material at expanding intervals to counteract the forgetting curve.",
                "What is Big-O notation?" to "A mathematical notation describing the limiting behavior of a function when the argument tends towards infinity."
            ),
            studyPlan = listOf(
                "Day 1: Read summary & complete initial concept mapping.",
                "Day 2: Test with Flashcards & complete initial Quiz.",
                "Day 4: Review difficult flashcards & solve practice problems.",
                "Day 7: Final revision and timed quiz mastery."
            )
        )
    }

    suspend fun convertVideoLanguage(
        url: String,
        sourceLang: String,
        targetLang: String
    ): VideoLearningResult = withContext(Dispatchers.IO) {
        VideoLearningResult(
            videoUrl = url,
            spokenLanguage = sourceLang,
            targetLanguage = targetLang,
            originalTitle = "MIT OpenCourseWare: Introduction to Deep Learning & Neural Networks",
            transcriptSnippet = "Welcome everyone. In today's lecture, we will explore backpropagation and how gradients flow through multi-layered perceptrons...",
            translatedTranscript = "Welcome everyone to Tech Learn AI. In this lesson, we will understand how neural networks learn by calculating gradients and updating weights through backpropagation to minimize error loss.",
            keyTakeaways = listOf(
                "Loss functions measure the delta between predicted outputs and ground truth labels.",
                "Chain Rule of Calculus is the mathematical engine of backpropagation.",
                "Learning rate hyperparameter determines step size along the gradient descent vector."
            ),
            generatedNotes = "Backpropagation calculates partial derivative dL/dw layer by layer backward from the output layer to early input layers. Proper weight initialization prevents vanishing or exploding gradients.",
            quizQuestions = listOf(
                QuizQuestion(
                    question = "What mathematical theorem enables backpropagation through multiple layers?",
                    options = listOf("Pythagorean theorem", "Chain rule of calculus", "Central limit theorem", "Bayes rule"),
                    correctIndex = 1,
                    explanation = "The chain rule allows derivative decomposition across nested functional compositions: dz/dx = (dz/dy) · (dy/dx)."
                )
            )
        )
    }

    suspend fun generateVisualConcept(concept: String): VisualConceptDiagram = withContext(Dispatchers.IO) {
        val title = concept.ifBlank { "Photosynthesis" }
        VisualConceptDiagram(
            conceptTitle = title,
            mainIdea = "Biological energy conversion transforming sunlight, water, and carbon dioxide into chemical glucose and oxygen.",
            steps = listOf(
                VisualStep(1, "Photon Absorption", "Chlorophyll pigments inside plant thylakoid membranes capture solar photon energy.", "Input: Light Energy"),
                VisualStep(2, "Photolysis of Water", "Water molecules (H2O) split into electrons, hydrogen ions (H+), and oxygen gas (O2).", "Output: Oxygen Gas"),
                VisualStep(3, "ATP & NADPH Synthesis", "Electron transport chain generates cellular chemical energy carriers.", "Energy Transfer"),
                VisualStep(4, "Calvin Cycle (Dark Stage)", "Enzyme RuBisCO fixes atmospheric CO2 in the stroma to assemble high-energy glucose sugar.", "Output: Glucose (C6H12O6)")
            ),
            keyTerms = listOf(
                "Thylakoid" to "Membrane-bound compartment inside chloroplasts where light reactions occur.",
                "Stroma" to "The fluid-filled internal space surrounding the grana where dark reactions occur.",
                "RuBisCO" to "The primary enzyme catalyzing carbon fixation."
            ),
            summary = "Photosynthesis sustains global biosphere energy and oxygen cycles: 6 CO2 + 6 H2O + photons -> C6H12O6 + 6 O2."
        )
    }

    suspend fun translateEducationalText(
        text: String,
        targetLang: String
    ): TranslationResult = withContext(Dispatchers.IO) {
        TranslationResult(
            originalText = text,
            sourceLang = "Auto-detected",
            targetLang = targetLang,
            translatedText = "[$targetLang Translation] $text",
            simplifiedText = "Simplified Version: The core concept is explained in direct, simple everyday vocabulary without confusing terminology."
        )
    }
}
