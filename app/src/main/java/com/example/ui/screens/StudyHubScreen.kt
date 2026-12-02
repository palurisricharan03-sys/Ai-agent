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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.ui.viewmodel.ScreenNav
import com.example.ui.viewmodel.TechLearnViewModel

@Composable
fun StudyHubScreen(
    viewModel: TechLearnViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabTitles = listOf("Subject Explorer", "Notes to Pack", "Video Learning", "Visual Concept", "Translate")

    Column(modifier = modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = TechIndigoPrimary,
            edgePadding = 16.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = TechIndigoPrimary
                )
            }
        ) {
            tabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 13.sp,
                            color = if (selectedTab == index) TechIndigoPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )
            }
        }

        when (selectedTab) {
            0 -> SubjectExplorerContent(viewModel)
            1 -> NotesToPackContent(viewModel)
            2 -> VideoLearningContent(viewModel)
            3 -> VisualConceptContent(viewModel)
            4 -> TranslationContent(viewModel)
        }
    }
}

// Sub-Tab 1: Subject Explorer
@Composable
fun SubjectExplorerContent(viewModel: TechLearnViewModel) {
    val selectedSubject by viewModel.selectedSubject.collectAsState()
    val topicInput by viewModel.subjectTopicInput.collectAsState()
    val guide by viewModel.subjectGuide.collectAsState()
    val isLoading by viewModel.isLoadingSubjectGuide.collectAsState()

    val subjects = listOf("Physics", "Mathematics", "Chemistry", "Biology", "Computer Science", "Python", "AI/ML")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(subjects) { sub ->
                    FilterChip(
                        selected = (selectedSubject == sub),
                        onClick = {
                            viewModel.selectedSubject.value = sub
                            viewModel.loadSubjectGuide(sub, topicInput)
                        },
                        label = { Text(sub, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TechEmerald,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = topicInput,
                    onValueChange = { viewModel.subjectTopicInput.value = it },
                    placeholder = { Text("Topic (e.g. Newton's Laws, Binary Trees)", fontSize = 13.sp) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { viewModel.loadSubjectGuide(selectedSubject, topicInput) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TechEmerald)
                ) {
                    Text("Explore", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (isLoading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = TechEmerald)
                }
            }
        } else if (guide != null) {
            val g = guide!!
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "${g.subject}: ${g.topic}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TechEmerald
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = g.simpleExplanation, style = MaterialTheme.typography.bodyMedium)

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "💡 Real-Life Example:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TechAmber
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = g.realLifeExample, fontSize = 12.sp, lineHeight = 18.sp)

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "📐 Key Formulas:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TechCyanSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        g.keyFormulas.forEach { f ->
                            Text(text = "• $f", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "📝 Revision Notes:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TechIndigoPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        g.revisionNotes.forEach { r ->
                            Text(text = "• $r", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// Sub-Tab 2: Notes to Learning Pack
@Composable
fun NotesToPackContent(viewModel: TechLearnViewModel) {
    val title by viewModel.packTitleInput.collectAsState()
    val text by viewModel.packTextInput.collectAsState()
    val pack by viewModel.learningPack.collectAsState()
    val isGenerating by viewModel.isGeneratingPack.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Text / PDF / Notes to Learning Pack",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TechIndigoPrimary
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Generates: Summary, Key Points, Definitions, Formulas, MCQs, Flashcards, Study Plan.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { viewModel.packTitleInput.value = it },
                        label = { Text("Pack Title") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = text,
                        onValueChange = { viewModel.packTextInput.value = it },
                        label = { Text("Paste raw notes or textbook excerpt") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.generateLearningPack() },
                        enabled = text.isNotBlank() && !isGenerating,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TechIndigoPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text("Generate Learning Pack", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (pack != null) {
            val p = pack!!
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = p.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Button(
                                onClick = { viewModel.saveLearningPackAsNote() },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = TechEmerald)
                            ) {
                                Icon(imageVector = Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Save Note", fontSize = 11.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Summary: ${p.summary}", fontSize = 12.sp, lineHeight = 18.sp)

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = "Key Points:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TechCyanSecondary)
                        p.keyPoints.forEach { pt -> Text(text = "• $pt", fontSize = 12.sp) }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = "Definitions:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TechAmber)
                        p.definitions.forEach { (term, def) ->
                            Text(text = "• $term: $def", fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { viewModel.startQuiz(p.mcqs) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Start Interactive Quiz (${p.mcqs.size} MCQs)")
                        }
                    }
                }
            }
        }
    }
}

// Sub-Tab 3: Video Language Learning
@Composable
fun VideoLearningContent(viewModel: TechLearnViewModel) {
    val url by viewModel.videoUrlInput.collectAsState()
    val sourceLang by viewModel.videoSourceLang.collectAsState()
    val targetLang by viewModel.videoTargetLang.collectAsState()
    val result by viewModel.videoLearningResult.collectAsState()
    val isProcessing by viewModel.isProcessingVideo.collectAsState()

    val targetLanguages = listOf("English", "Telugu", "Hindi", "Tamil", "Kannada", "Spanish", "French", "German")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.VideoLibrary, contentDescription = null, tint = TechRose)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI Video Language Converter",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TechRose
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Paste a supported educational video link. Tech Learn AI extracts speech, translates it into your language, produces an audio narration, key notes, and a quiz.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = url,
                        onValueChange = { viewModel.videoUrlInput.value = it },
                        label = { Text("Video Link (YouTube, Lecture, etc.)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = "Target Language:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                        items(targetLanguages) { lang ->
                            FilterChip(
                                selected = (targetLang == lang),
                                onClick = { viewModel.videoTargetLang.value = lang },
                                label = { Text(lang, fontSize = 12.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.processVideoLink() },
                        enabled = url.isNotBlank() && !isProcessing,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TechRose),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text("Convert Video into Lesson", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (result != null) {
            val r = result!!
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = r.originalTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🎧 Multilingual AI Voice Narration (${r.targetLanguage})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TechRose
                            )
                            IconButton(onClick = { viewModel.speakText(r.translatedTranscript) }) {
                                Icon(imageVector = Icons.Default.VolumeUp, contentDescription = "Listen", tint = TechRose)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = r.translatedTranscript,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Key Takeaways:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TechCyanSecondary)
                        r.keyTakeaways.forEach { k -> Text(text = "• $k", fontSize = 12.sp) }

                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { viewModel.startQuiz(r.quizQuestions) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Test Video Understanding (Quiz)")
                        }
                    }
                }
            }
        }
    }
}

// Sub-Tab 4: Visual Concept
@Composable
fun VisualConceptContent(viewModel: TechLearnViewModel) {
    val concept by viewModel.visualConceptInput.collectAsState()
    val diagram by viewModel.visualDiagram.collectAsState()
    val isGenerating by viewModel.isGeneratingVisual.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Text to Visual Concept Learning",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TechEmerald
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Translates concepts into a visual flowchart, annotated diagram stages, and interactive component nodes.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row {
                        OutlinedTextField(
                            value = concept,
                            onValueChange = { viewModel.visualConceptInput.value = it },
                            placeholder = { Text("e.g., Photosynthesis, Transformer Attention, Heart Blood Circulation", fontSize = 12.sp) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { viewModel.loadVisualConcept(concept) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = TechEmerald)
                        ) {
                            Text("Visualize")
                        }
                    }
                }
            }
        }

        if (diagram != null) {
            val d = diagram!!
            item {
                Text(
                    text = "Concept Schematic: ${d.conceptTitle}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }

            items(d.steps) { step ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(TechEmerald.copy(alpha = 0.4f))
                    )
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(TechEmerald),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "${step.stepNumber}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = step.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(TechEmerald.copy(alpha = 0.15f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(text = step.badge, fontSize = 10.sp, color = TechEmerald, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = step.description, fontSize = 12.sp, lineHeight = 18.sp)
                        }
                    }
                }
            }
        }
    }
}

// Sub-Tab 5: Translation
@Composable
fun TranslationContent(viewModel: TechLearnViewModel) {
    val text by viewModel.translationInput.collectAsState()
    val targetLang by viewModel.translationTargetLang.collectAsState()
    val result by viewModel.translationResult.collectAsState()
    val isTranslating by viewModel.isTranslating.collectAsState()

    val langOptions = listOf("Telugu", "Hindi", "Tamil", "Kannada", "Malayalam", "Spanish", "French", "German")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Translate, contentDescription = null, tint = TechCyanSecondary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Multilingual Learning Translator",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TechCyanSecondary
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Translate formulas, terms, and complex explanations into your mother tongue while keeping terminology crystal-clear.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = text,
                        onValueChange = { viewModel.translationInput.value = it },
                        placeholder = { Text("Paste English notes, questions, or definitions...", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Translate to:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                        items(langOptions) { l ->
                            FilterChip(
                                selected = (targetLang == l),
                                onClick = { viewModel.translationTargetLang.value = l },
                                label = { Text(l, fontSize = 12.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.translateText() },
                        enabled = text.isNotBlank() && !isTranslating,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TechCyanSecondary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isTranslating) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.Black, strokeWidth = 2.dp)
                        } else {
                            Text("Translate & Simplify", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (result != null) {
            val res = result!!
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Translated Text (${res.targetLang}):",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = TechCyanSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = res.translatedText, fontSize = 13.sp, lineHeight = 20.sp)

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Simplified Student Explanation:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = TechEmerald
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = res.simplifiedText, fontSize = 12.sp, lineHeight = 18.sp)
                    }
                }
            }
        }
    }
}
