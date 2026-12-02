package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.TechAmber
import com.example.ui.theme.TechCyanSecondary
import com.example.ui.theme.TechEmerald
import com.example.ui.theme.TechIndigoPrimary
import com.example.ui.theme.TechRose
import com.example.ui.viewmodel.TechLearnViewModel

@Composable
fun ProfilePlansScreen(
    viewModel: TechLearnViewModel,
    modifier: Modifier = Modifier
) {
    val progress by viewModel.userProgress.collectAsState()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showAdminDashboard by remember { mutableStateOf(false) }
    var progressiveHintsEnabled by remember { mutableStateOf(true) }
    var audioNarrationEnabled by remember { mutableStateOf(true) }

    val userPlan = progress?.planType ?: "Free"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // User Profile Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = CardDefaults.outlinedCardBorder().copy(
                    brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outline)
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(TechIndigoPrimary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🎓", fontSize = 28.sp)
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Student Scholar",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Active Plan: $userPlan",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TechEmerald
                        )
                        Text(
                            text = "Member since September 2026",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Learning Stats Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📊 Learning Progress & Activity",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TechIndigoPrimary
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ProgressStatItem("Streak", "${progress?.streakDays ?: 5} Days", TechAmber)
                        ProgressStatItem("Solved", "${progress?.questionsSolved ?: 18}", TechEmerald)
                        ProgressStatItem("Topics", "${progress?.topicsLearned ?: 8}", TechCyanSecondary)
                        ProgressStatItem("Study Mins", "${progress?.studyMinutes ?: 145}m", TechIndigoPrimary)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Subject Performance:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "• Physics (Strong)", fontSize = 12.sp, color = TechEmerald, fontWeight = FontWeight.SemiBold)
                        Text(text = "• Calculus (Strong)", fontSize = 12.sp, color = TechEmerald, fontWeight = FontWeight.SemiBold)
                        Text(text = "• Chemistry (Needs Review)", fontSize = 12.sp, color = TechAmber, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Quotas & Usage Breakdown
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "⚡ Quotas & Resource Usage",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    QuotaBar("AI Chat & Doubts", progress?.aiMessagesUsed ?: 6, progress?.aiMessagesLimit ?: 25, TechIndigoPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    QuotaBar("Doc / Notes Packs", progress?.docQuotaUsed ?: 1, progress?.docQuotaLimit ?: 5, TechCyanSecondary)
                    Spacer(modifier = Modifier.height(8.dp))
                    QuotaBar("Video Minutes", progress?.videoQuotaUsed ?: 1, progress?.videoQuotaLimit ?: 3, TechRose)
                    Spacer(modifier = Modifier.height(8.dp))
                    QuotaBar("Audio Narration Mins", progress?.voiceMinutesUsed ?: 4, progress?.voiceMinutesLimit ?: 30, TechEmerald)
                }
            }
        }

        // Plans Section
        item {
            Text(
                text = "Upgrade Plan for More Quota",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
        }

        // Free Plan Card
        item {
            PlanCard(
                title = "Free Starter",
                price = "₹0",
                features = listOf(
                    "25 AI messages / day",
                    "5 Document packs",
                    "3 Video summaries",
                    "30 min Audio narration"
                ),
                isCurrent = userPlan == "Free",
                accentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                onSelect = { viewModel.upgradePlan("Free") }
            )
        }

        // Student Plan Card (Prominent - ₹49/mo)
        item {
            PlanCard(
                title = "Student Super Learner",
                price = "₹49 / month",
                badge = "MOST POPULAR",
                features = listOf(
                    "500 AI messages / day",
                    "100 Document packs",
                    "50 Video language conversions",
                    "300 mins Audio narration",
                    "Unlimited Doubt Solver hints"
                ),
                isCurrent = userPlan.startsWith("Student"),
                accentColor = TechEmerald,
                onSelect = { viewModel.upgradePlan("Student") }
            )
        }

        // Pro Plan Card (₹99/mo)
        item {
            PlanCard(
                title = "Pro Scholar",
                price = "₹99 / month",
                features = listOf(
                    "2000 AI messages / day",
                    "500 Document packs",
                    "200 Video language conversions",
                    "1000 mins Audio narration",
                    "Priority ultra-fast AI inference"
                ),
                isCurrent = userPlan.startsWith("Pro"),
                accentColor = TechIndigoPrimary,
                onSelect = { viewModel.upgradePlan("Pro") }
            )
        }

        // Safety, Academic Integrity & Privacy
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Security, contentDescription = null, tint = TechEmerald)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Safety, Ethics & Academic Integrity",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = TechEmerald
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tech Learn AI adheres to strict educational safety standards. Passwords and credentials are never stored in plaintext. Prompts promoting academic dishonesty or harmful content are filtered. You maintain 100% control of your data.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TechRose)
                    ) {
                        Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Delete Learning History & Data")
                    }
                }
            }
        }

        // Admin Dashboard Toggle
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.AdminPanelSettings, contentDescription = null, tint = TechCyanSecondary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Admin Platform Dashboard",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Button(
                            onClick = { showAdminDashboard = !showAdminDashboard },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TechCyanSecondary)
                        ) {
                            Text(if (showAdminDashboard) "Hide" else "View", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    AnimatedVisibility(visible = showAdminDashboard) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Total Active Learners:", fontSize = 12.sp)
                                Text(text = "12,480", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TechCyanSecondary)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "AI Requests Handled Today:", fontSize = 12.sp)
                                Text(text = "94,320", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TechEmerald)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Model Latency:", fontSize = 12.sp)
                                Text(text = "420 ms (Gemini 3.5 Flash)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Server Health:", fontSize = 12.sp)
                                Text(text = "99.98% Operational", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TechEmerald)
                            }
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Progressive Hints Mode", fontSize = 12.sp)
                                Switch(
                                    checked = progressiveHintsEnabled,
                                    onCheckedChange = { progressiveHintsEnabled = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = TechIndigoPrimary)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "AI TTS Audio Synthesis", fontSize = 12.sp)
                                Switch(
                                    checked = audioNarrationEnabled,
                                    onCheckedChange = { audioNarrationEnabled = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = TechCyanSecondary)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Delete Data Confirmation Dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Data & Learning History") },
            text = {
                Text("Are you sure you want to delete all stored chat sessions, saved study notes, and flashcards? This action cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteAccountData(deleteChats = true, deleteNotes = true, deleteCards = true)
                        showDeleteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TechRose)
                ) {
                    Text("Delete Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ProgressStatItem(label: String, value: String, accentColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = accentColor)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun QuotaBar(label: String, used: Int, limit: Int, barColor: Color) {
    val fraction = (used.toFloat() / limit).coerceIn(0f, 1f)
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(text = "$used / $limit", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = barColor)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(CircleShape),
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
fun PlanCard(
    title: String,
    price: String,
    features: List<String>,
    isCurrent: Boolean,
    accentColor: Color,
    badge: String? = null,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(
                if (isCurrent) accentColor else MaterialTheme.colorScheme.outline
            )
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    if (badge != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(TechEmerald.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(text = badge, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TechEmerald)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    Text(text = title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
                Text(text = price, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = accentColor)
            }

            Spacer(modifier = Modifier.height(10.dp))
            features.forEach { f ->
                Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = f, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onSelect,
                enabled = !isCurrent,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isCurrent) "Current Active Plan ✓" else "Choose $title",
                    fontWeight = FontWeight.Bold,
                    color = if (accentColor == TechEmerald) Color.White else Color.White
                )
            }
        }
    }
}
