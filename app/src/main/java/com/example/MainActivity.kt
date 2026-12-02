package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.TechLearnTopBar
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.DoubtSolverScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProblemCoachScreen
import com.example.ui.screens.ProfilePlansScreen
import com.example.ui.screens.QuizFlashcardsScreen
import com.example.ui.screens.StudyHubScreen
import com.example.ui.theme.TechCyanSecondary
import com.example.ui.theme.TechEmerald
import com.example.ui.theme.TechIndigoPrimary
import com.example.ui.theme.TechLearnTheme
import com.example.ui.viewmodel.ScreenNav
import com.example.ui.viewmodel.TechLearnViewModel

data class NavItem(
    val screen: ScreenNav,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

class MainActivity : ComponentActivity() {
    private val viewModel: TechLearnViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            enableEdgeToEdge()
        } catch (_: Throwable) {
            // Edge-to-edge fallback
        }
        setContent {
            TechLearnTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainApp(viewModel)
                }
            }
        }
    }
}

@Composable
fun MainApp(viewModel: TechLearnViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val progress by viewModel.userProgress.collectAsState()
    val bannerMsg by viewModel.statusBanner.collectAsState()

    // Handle back button to return to Home screen
    BackHandler(enabled = currentScreen != ScreenNav.HOME) {
        viewModel.navigateTo(ScreenNav.HOME)
    }

    val navItems = listOf(
        NavItem(ScreenNav.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
        NavItem(ScreenNav.CHAT, "Ask AI", Icons.Filled.Chat, Icons.Outlined.Chat, "nav_chat"),
        NavItem(ScreenNav.DOUBT_SOLVER, "Doubt", Icons.Filled.Lightbulb, Icons.Outlined.Lightbulb, "nav_doubt"),
        NavItem(ScreenNav.STUDY_PACK, "Study", Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_study"),
        NavItem(ScreenNav.PROFILE_PLANS, "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TechLearnTopBar(
                streakDays = progress?.streakDays ?: 5,
                planType = progress?.planType ?: "Free",
                onStreakClick = { viewModel.navigateTo(ScreenNav.PROFILE_PLANS) },
                onPlanClick = { viewModel.navigateTo(ScreenNav.PROFILE_PLANS) }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                navItems.forEach { item ->
                    val isSelected = when (item.screen) {
                        ScreenNav.HOME -> currentScreen == ScreenNav.HOME
                        ScreenNav.CHAT -> currentScreen == ScreenNav.CHAT
                        ScreenNav.DOUBT_SOLVER -> currentScreen == ScreenNav.DOUBT_SOLVER || currentScreen == ScreenNav.PROBLEM_COACH
                        ScreenNav.STUDY_PACK -> currentScreen in listOf(ScreenNav.STUDY_PACK, ScreenNav.SUBJECT_LEARNING, ScreenNav.VIDEO_LEARNING, ScreenNav.VISUAL_LEARNING, ScreenNav.TRANSLATION, ScreenNav.QUIZ_FLASHCARDS)
                        ScreenNav.PROFILE_PLANS -> currentScreen == ScreenNav.PROFILE_PLANS
                        else -> false
                    }

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { viewModel.navigateTo(item.screen) },
                        icon = {
                            androidx.compose.material3.Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = TechIndigoPrimary,
                            selectedTextColor = TechIndigoPrimary,
                            indicatorColor = TechIndigoPrimary.copy(alpha = 0.15f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag(item.tag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                ScreenNav.HOME -> HomeScreen(viewModel)
                ScreenNav.CHAT -> ChatScreen(viewModel)
                ScreenNav.DOUBT_SOLVER -> DoubtSolverScreen(viewModel)
                ScreenNav.PROBLEM_COACH -> ProblemCoachScreen(viewModel)
                ScreenNav.SUBJECT_LEARNING,
                ScreenNav.STUDY_PACK,
                ScreenNav.VIDEO_LEARNING,
                ScreenNav.VISUAL_LEARNING,
                ScreenNav.TRANSLATION -> StudyHubScreen(viewModel)
                ScreenNav.QUIZ_FLASHCARDS -> QuizFlashcardsScreen(viewModel)
                ScreenNav.PROFILE_PLANS -> ProfilePlansScreen(viewModel)
            }

            // Notification Banner Overlay
            AnimatedVisibility(
                visible = bannerMsg != null,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                if (bannerMsg != null) {
                    Snackbar(
                        action = {
                            TextButton(onClick = { viewModel.dismissBanner() }) {
                                Text("OK", color = TechCyanSecondary)
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = bannerMsg ?: "", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
