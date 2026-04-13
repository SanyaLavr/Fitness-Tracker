package com.example.mindmuscle.presentation.coach

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.mindmuscle.R
import com.example.mindmuscle.components.LogoutConfirmationDialog
import com.example.mindmuscle.components.MainTabTopBar
import com.example.mindmuscle.components.SectionLabel
import com.example.mindmuscle.data.local.entities.ChatMessageEntity
import com.example.mindmuscle.ui.theme.AccentCyan
import com.example.mindmuscle.ui.theme.BgCard2
import com.example.mindmuscle.ui.theme.BgPrimary
import com.example.mindmuscle.ui.theme.BorderColor
import com.example.mindmuscle.ui.theme.TextSecondary
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiCoachScreen(
    onLogout: () -> Unit,
    viewModel: AiCoachViewModel = hiltViewModel()
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BgPrimary,
        contentWindowInsets = WindowInsets(0),
        topBar = { MainTabTopBar(onLogoutClick = { showLogoutDialog = true }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        val messages by viewModel.messages.collectAsState()
        val clipboard = LocalClipboardManager.current

        LaunchedEffect(viewModel.errorMessage) {
            val msg = viewModel.errorMessage ?: return@LaunchedEffect
            snackbarHostState.showSnackbar(message = msg)
            viewModel.clearError()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionLabel(stringResource(R.string.screen_coach_section))
            Text(stringResource(R.string.screen_coach_subtitle), style = MaterialTheme.typography.headlineSmall)

            TabRow(
                selectedTabIndex = viewModel.selectedTab,
                containerColor = BgPrimary,
                contentColor = AccentCyan
            ) {
                Tab(
                    selected = viewModel.selectedTab == 0,
                    onClick = { viewModel.setTab(0) },
                    text = { Text("Чат") }
                )
                Tab(
                    selected = viewModel.selectedTab == 1,
                    onClick = { viewModel.setTab(1) },
                    text = { Text("Генерация") }
                )
            }

            when (viewModel.selectedTab) {
                0 -> {
                    ChatTab(
                        messages = messages,
                        inputText = viewModel.inputText,
                        isLoading = viewModel.isLoading,
                        onInputChange = viewModel::onInputChange,
                        onSend = viewModel::sendMessage,
                        onClearHistory = viewModel::clearHistory
                    )
                }
                else -> {
                    GenerateTab(
                        isGenerating = viewModel.isGenerating,
                        result = viewModel.generatedResult,
                        onGenerateWorkout = viewModel::generateWorkout,
                        onGenerateNutrition = viewModel::generateNutrition,
                        onCloseResult = viewModel::clearResult,
                        onCopy = { text -> clipboard.setText(AnnotatedString(text)) }
                    )
                }
            }
        }
    }

    LogoutConfirmationDialog(
        visible = showLogoutDialog,
        onDismiss = { showLogoutDialog = false },
        onConfirmLogout = onLogout
    )
}

@Composable
private fun ChatTab(
    messages: List<ChatMessageEntity>,
    inputText: String,
    isLoading: Boolean,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit,
    onClearHistory: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = onClearHistory,
                colors = ButtonDefaults.textButtonColors(contentColor = AccentCyan)
            ) {
                Text("Очистить историю")
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(BgCard2, RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.messageId }) { msg ->
                    ChatBubble(message = msg)
                }
                item {
                    if (isLoading) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            CircularProgressIndicator(
                                color = AccentCyan,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = onInputChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Написать сообщение...") },
                enabled = !isLoading,
                maxLines = 4
            )
            IconButton(
                onClick = onSend,
                enabled = !isLoading && inputText.isNotBlank()
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Отправить",
                    tint = AccentCyan
                )
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessageEntity) {
    val isUser = message.role == "user"
    val bubbleColor = if (isUser) AccentCyan.copy(alpha = 0.18f) else BgPrimary
    val border = if (isUser) AccentCyan else BorderColor
    val align = if (isUser) Arrangement.End else Arrangement.Start

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = align) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .background(bubbleColor, RoundedCornerShape(16.dp))
                    .border(1.dp, border, RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        Text(
            text = formatTime(message.timestamp),
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
private fun GenerateTab(
    isGenerating: Boolean,
    result: String?,
    onGenerateWorkout: () -> Unit,
    onGenerateNutrition: () -> Unit,
    onCloseResult: () -> Unit,
    onCopy: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GenerateCard(
                title = "🏋️ Сгенерировать тренировку",
                subtitle = "AI составит план на неделю",
                buttonText = "Создать",
                onClick = onGenerateWorkout,
                enabled = !isGenerating,
                modifier = Modifier.weight(1f)
            )
            GenerateCard(
                title = "🥗 Сгенерировать рацион",
                subtitle = "AI составит план питания на день",
                buttonText = "Создать",
                onClick = onGenerateNutrition,
                enabled = !isGenerating,
                modifier = Modifier.weight(1f)
            )
        }

        if (isGenerating) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(color = AccentCyan)
                Text("ИИ генерирует...", color = TextSecondary)
            }
        }

        if (result != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgCard2, RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Результат",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onCopy(result) }) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Копировать",
                            tint = AccentCyan
                        )
                    }
                }

                val scroll = rememberScrollState()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp, max = 360.dp)
                        .verticalScroll(scroll)
                        .padding(top = 6.dp)
                ) {
                    Text(text = result, style = MaterialTheme.typography.bodySmall)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onCloseResult,
                        colors = ButtonDefaults.textButtonColors(contentColor = AccentCyan)
                    ) {
                        Text("Закрыть")
                    }
                }
            }
        }
    }
}

@Composable
private fun GenerateCard(
    title: String,
    subtitle: String,
    buttonText: String,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(BgCard2, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        TextButton(
            onClick = onClick,
            enabled = enabled,
            colors = ButtonDefaults.textButtonColors(contentColor = AccentCyan)
        ) {
            Text(buttonText)
        }
    }
}

private val TIME_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.systemDefault())

private fun formatTime(timestamp: Long): String {
    return TIME_FORMATTER.format(Instant.ofEpochMilli(timestamp))
}
