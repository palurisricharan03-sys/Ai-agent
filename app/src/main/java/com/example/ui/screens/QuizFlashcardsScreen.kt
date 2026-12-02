package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FlashcardEntity
import com.example.data.model.QuizQuestion
import com.example.ui.theme.TechAmber
import com.example.ui.theme.TechCyanSecondary
import com.example.ui.theme.TechEmerald
import com.example.ui.theme.TechIndigoPrimary
import com.example.ui.theme.TechRose
import com.example.ui.viewmodel.TechLearnViewModel

@Composable
fun QuizFlashcardsScreen(
    viewModel: TechLearnViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = TechAmber,
            edgePadding = 16.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = TechAmber
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Active Quiz", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Interactive Flashcards", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            )
        }

        if (selectedTab == 0) {
            ActiveQuizSection(viewModel)
        } else {
            FlashcardsSection(viewModel)
        }
    }
}

@Composable
fun ActiveQuizSection(viewModel: TechLearnViewModel) {
    val quizList by viewModel.activeQuizList.collectAsState()
    val currentIndex by viewModel.currentQuizIndex.collectAsState()
    val selectedOption by viewModel.selectedQuizAnswerIndex.collectAsState()
    val isSubmitted by viewModel.isQuizSubmitted.collectAsState()
    val scoreCount by viewModel.quizScoreCount.collectAsState()

    val defaultQuiz = remember {
        listOf(
            QuizQuestion(
                question = "What is Newton's First Law of Motion primarily known as?",
                options = listOf("The Law of Acceleration", "The Law of Inertia", "The Law of Gravity", "The Law of Action-Reaction"),
                correctIndex = 1,
                explanation = "Newton's First Law states that an object at rest stays at rest and an object in motion continues in motion with constant velocity unless acted upon by an external force (Inertia)."
            ),
            QuizQuestion(
                question = "In Python, which built-in data type is immutable?",
                options = listOf("List", "Dictionary", "Tuple", "Set"),
                correctIndex = 2,
                explanation = "Tuples are immutable sequences in Python; once created, their elements cannot be changed, added, or removed."
            ),
            QuizQuestion(
                question = "During photosynthesis, from which molecule is oxygen gas (O₂) released?",
                options = listOf("Carbon dioxide (CO₂)", "Water (H₂O)", "Glucose", "Chlorophyll"),
                correctIndex = 1,
                explanation = "During the light reactions, photolysis splits water molecules (H₂O) into protons, electrons, and oxygen gas."
            )
        )
    }

    val currentQuizList = if (quizList.isNotEmpty()) quizList else defaultQuiz
    val currentQ = currentQuizList.getOrNull(currentIndex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (currentQ != null) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Question ${currentIndex + 1} of ${currentQuizList.size}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(TechAmber.copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Score: $scoreCount",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TechAmber
                        )
                    }
                }
            }

            // Question Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Text(
                        text = currentQ.question,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            lineHeight = 24.sp
                        ),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            // Options
            items(currentQ.options.indices.toList()) { optIdx ->
                val optionText = currentQ.options[optIdx]
                val isSelected = selectedOption == optIdx
                val isCorrect = isSubmitted && optIdx == currentQ.correctIndex
                val isWrongSelection = isSubmitted && isSelected && optIdx != currentQ.correctIndex

                val borderColor = when {
                    isCorrect -> TechEmerald
                    isWrongSelection -> TechRose
                    isSelected -> TechIndigoPrimary
                    else -> MaterialTheme.colorScheme.outline
                }

                val bgColor = when {
                    isCorrect -> TechEmerald.copy(alpha = 0.15f)
                    isWrongSelection -> TechRose.copy(alpha = 0.15f)
                    isSelected -> TechIndigoPrimary.copy(alpha = 0.1f)
                    else -> MaterialTheme.colorScheme.surface
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { viewModel.selectQuizAnswer(optIdx) }
                        .testTag("quiz_option_$optIdx"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = bgColor),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(borderColor)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) TechIndigoPrimary else MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${('A' + optIdx)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }

            // Explanation Card if submitted
            if (isSubmitted) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (selectedOption == currentQ.correctIndex) "✅ Correct!" else "❌ Incorrect",
                                fontWeight = FontWeight.Bold,
                                color = if (selectedOption == currentQ.correctIndex) TechEmerald else TechRose,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = currentQ.explanation, fontSize = 12.sp, lineHeight = 18.sp)
                        }
                    }
                }
            }

            // Action Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (!isSubmitted) {
                        Button(
                            onClick = { viewModel.submitQuizAnswer() },
                            enabled = selectedOption != null,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TechAmber),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Submit Answer", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = { viewModel.nextQuizQuestion() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TechIndigoPrimary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (currentIndex < currentQuizList.size - 1) "Next Question →" else "Complete Quiz & View Results",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FlashcardsSection(viewModel: TechLearnViewModel) {
    val cards by viewModel.flashcards.collectAsState()
    val isFlipped by viewModel.isFlashcardFlipped.collectAsState()
    val currentIndex by viewModel.currentCardIndex.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var newTopic by remember { mutableStateOf("") }
    var newQuestion by remember { mutableStateOf("") }
    var newAnswer by remember { mutableStateOf("") }

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "flashcard_rotation"
    )

    val currentCard = cards.getOrNull(currentIndex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Flashcard ${currentIndex + 1} of ${cards.size}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TechCyanSecondary)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Black)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Card", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (currentCard != null) {
            // Flip Flashcard Box
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 12f * density
                        }
                        .clickable { viewModel.isFlashcardFlipped.value = !viewModel.isFlashcardFlipped.value }
                        .testTag("flip_flashcard"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (rotation > 90f) TechIndigoPrimary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
                    ),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(
                            if (rotation > 90f) TechIndigoPrimary else MaterialTheme.colorScheme.outline
                        )
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (rotation <= 90f) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(TechCyanSecondary.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(text = currentCard.topic, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TechCyanSecondary)
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = currentCard.question,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        lineHeight = 24.sp
                                    )
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "👆 Tap card to flip answer",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.graphicsLayer { rotationY = 180f }
                            ) {
                                Text(
                                    text = "ANSWER:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TechIndigoPrimary
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = currentCard.answer,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        textAlign = TextAlign.Center,
                                        lineHeight = 22.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Learning Status categorization buttons: Known, Review, Difficult
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.updateFlashcardStatus(currentCard, "known")
                            if (currentIndex < cards.size - 1) viewModel.currentCardIndex.value += 1
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TechEmerald),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Known ✓", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            viewModel.updateFlashcardStatus(currentCard, "review")
                            if (currentIndex < cards.size - 1) viewModel.currentCardIndex.value += 1
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TechAmber),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Review ↻", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            viewModel.updateFlashcardStatus(currentCard, "difficult")
                            if (currentIndex < cards.size - 1) viewModel.currentCardIndex.value += 1
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TechRose),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Difficult ⚡", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Navigation Previous / Next
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = {
                            if (currentIndex > 0) {
                                viewModel.currentCardIndex.value -= 1
                                viewModel.isFlashcardFlipped.value = false
                            }
                        },
                        enabled = currentIndex > 0,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("← Prev")
                    }

                    OutlinedButton(
                        onClick = {
                            if (currentIndex < cards.size - 1) {
                                viewModel.currentCardIndex.value += 1
                                viewModel.isFlashcardFlipped.value = false
                            }
                        },
                        enabled = currentIndex < cards.size - 1,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Next →")
                    }
                }
            }
        }

        // Add Flashcard dialog / card inline
        if (showAddDialog) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Create Custom Flashcard", fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newTopic,
                            onValueChange = { newTopic = it },
                            label = { Text("Topic (e.g. Biology)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = newQuestion,
                            onValueChange = { newQuestion = it },
                            label = { Text("Question / Concept") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = newAnswer,
                            onValueChange = { newAnswer = it },
                            label = { Text("Answer / Definition") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = { showAddDialog = false }) { Text("Cancel") }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (newQuestion.isNotBlank() && newAnswer.isNotBlank()) {
                                        viewModel.addFlashcard(newTopic.ifBlank { "General" }, newQuestion, newAnswer)
                                        showAddDialog = false
                                        newTopic = ""
                                        newQuestion = ""
                                        newAnswer = ""
                                    }
                                }
                            ) { Text("Save Card") }
                        }
                    }
                }
            }
        }
    }
}
