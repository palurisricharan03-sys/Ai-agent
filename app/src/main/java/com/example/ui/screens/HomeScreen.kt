package com.example.ui.screens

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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.TechAmber
import com.example.ui.theme.TechCyanSecondary
import com.example.ui.theme.TechEmerald
import com.example.ui.theme.TechIndigoDark
import com.example.ui.theme.TechIndigoPrimary
import com.example.ui.theme.TechRose
import com.example.ui.viewmodel.ScreenNav
import com.example.ui.viewmodel.TechLearnViewModel

data class ActionCardItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val screen: ScreenNav,
    val accentColor: Color
)

@Composable
fun HomeScreen(
    viewModel: TechLearnViewModel,
    modifier: Modifier = Modifier
) {
    val progress by viewModel.userProgress.collectAsState()

    val actionCards = listOf(
        ActionCardItem("ask_ai", "Ask AI", "Instant answers & explanations", "🤖", ScreenNav.CHAT, TechIndigoPrimary),
        ActionCardItem("solve_problem", "Solve Problem", "Problem-solving coach", "🧠", ScreenNav.PROBLEM_COACH, TechCyanSecondary),
        ActionCardItem("doubt_solver", "Give Me Hint", "Progressive doubt solver", "💡", ScreenNav.DOUBT_SOLVER, TechAmber),
        ActionCardItem("learn_subject", "Learn Subject", "Core curriculum & topics", "📚", ScreenNav.SUBJECT_LEARNING, TechEmerald),
        ActionCardItem("translate", "Translate", "Multilingual learning tools", "🌐", ScreenNav.TRANSLATION, TechCyanSecondary),
        ActionCardItem("video_learning", "Video Learning", "Convert video to lesson & notes", "🎥", ScreenNav.VIDEO_LEARNING, TechRose),
        ActionCardItem("create_notes", "Create Notes", "Text/PDF to learning pack", "📝", ScreenNav.STUDY_PACK, TechIndigoPrimary),
        ActionCardItem("create_quiz", "Create Quiz", "Interactive MCQs & flashcards", "❓", ScreenNav.QUIZ_FLASHCARDS, TechAmber),
        ActionCardItem("visualize", "Visualize", "Concept flowcharts & diagrams", "👁️", ScreenNav.VISUAL_LEARNING, TechEmerald),
        ActionCardItem("listen", "Listen", "Audio voice learning & TTS", "🔊", ScreenNav.CHAT, TechIndigoDark)
    )

    val popularSubjects = listOf(
        "Mathematics" to "📐",
        "Physics" to "⚡",
        "Chemistry" to "🧪",
        "Biology" to "🌿",
        "Computer Science" to "💻",
        "Python" to "🐍",
        "AI/ML" to "🤖",
        "Engineering" to "⚙️"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Section
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hero_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF1E1B4B),
                                    Color(0xFF0F172A),
                                    Color(0xFF022C22).copy(alpha = 0.6f)
                                )
                            )
                        )
                        .border(1.dp, Color(0xFF312E81), RoundedCornerShape(20.dp))
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "STUDENT AI PLATFORM",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TechCyanSecondary,
                                letterSpacing = 1.sp
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(TechAmber.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = TechAmber,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${progress?.streakDays ?: 5} Day Streak",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TechAmber
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Learn. Think. Solve. Grow.",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "One AI learning platform for doubts, subjects, languages, videos and problem solving.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color(0xFFCBD5E1),
                                lineHeight = 20.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Quick stats ribbon
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            HeroStatBadge("Questions", "${progress?.questionsSolved ?: 18}", TechIndigoPrimary)
                            HeroStatBadge("Topics", "${progress?.topicsLearned ?: 8}", TechCyanSecondary)
                            HeroStatBadge("Study Time", "${progress?.studyMinutes ?: 145}m", TechEmerald)
                        }
                    }
                }
            }
        }

        // Quota & Free Plan Usage Status
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outline)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daily Quota Usage (${progress?.planType ?: "Free"})",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Text(
                            text = "${progress?.aiMessagesUsed ?: 6}/${progress?.aiMessagesLimit ?: 25} AI msgs",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val quotaFraction = ((progress?.aiMessagesUsed ?: 6).toFloat() / (progress?.aiMessagesLimit ?: 25)).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { quotaFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = TechIndigoPrimary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Docs: ${progress?.docQuotaUsed ?: 1}/${progress?.docQuotaLimit ?: 5} | Video: ${progress?.videoQuotaUsed ?: 1}/${progress?.videoQuotaLimit ?: 3}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Upgrade ₹49/mo →",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TechEmerald,
                            modifier = Modifier.clickable { viewModel.navigateTo(ScreenNav.PROFILE_PLANS) }
                        )
                    }
                }
            }
        }

        // Subject Explorer Quick Chips
        item {
            Column {
                Text(
                    text = "Explore Subjects",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(popularSubjects) { (sub, emoji) ->
                        Card(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    viewModel.selectedSubject.value = sub
                                    viewModel.subjectTopicInput.value = if (sub == "Physics") "Newton's Laws" else "Core Principles"
                                    viewModel.loadSubjectGuide(sub, viewModel.subjectTopicInput.value)
                                    viewModel.navigateTo(ScreenNav.SUBJECT_LEARNING)
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = emoji, fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = sub,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section Title
        item {
            Text(
                text = "Learning Tools & Modules",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )
        }

        // Action Cards Grid in Column
        items(actionCards.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { card ->
                    ActionCard(
                        item = card,
                        onClick = { viewModel.navigateTo(card.screen) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun HeroStatBadge(label: String, value: String, accentColor: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Text(
                text = label,
                fontSize = 10.sp,
                color = Color.LightGray
            )
        }
    }
}

@Composable
fun ActionCard(
    item: ActionCardItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .testTag("action_card_${item.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outline)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(item.accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = item.emoji, fontSize = 20.sp)
                }
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 15.sp
                ),
                maxLines = 2
            )
        }
    }
}
