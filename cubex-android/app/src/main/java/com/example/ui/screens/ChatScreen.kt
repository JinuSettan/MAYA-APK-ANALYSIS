package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.getBottom
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.database.MessageEntity
import com.example.core.inference.AiModelSpec
import com.example.core.preferences.CubeXSettings
import com.example.ui.components.ChatMessageBubble
import com.example.ui.components.CubeLoader
import com.example.ui.components.CubeLoaderState
import com.example.ui.components.CubeXOfficialLogo
import com.example.ui.components.GlassMessageComposer
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.ModelSelectorSheet
import com.example.ui.state.StagedAttachment
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.StatusPreview
import com.example.ui.theme.StatusWarning

private val StarterPrompts = listOf(
    "Explain CubeX architecture",
    "How does CubeLoader work?",
    "Show 2026 UI design system",
    "Compare GGUF vs FANG Engine",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    messages: List<MessageEntity>,
    models: List<AiModelSpec>,
    selectedModel: AiModelSpec,
    settings: CubeXSettings,
    composerText: String,
    stagedAttachment: StagedAttachment?,
    isStreaming: Boolean,
    cubeState: CubeLoaderState,
    showMenuButton: Boolean,
    onOpenMenu: () -> Unit,
    onNewChat: () -> Unit,
    onComposerChange: (String) -> Unit,
    onStageAttachment: (String, String) -> Unit,
    onClearAttachment: () -> Unit,
    onSendPrompt: (String?) -> Unit,
    onStopStreaming: () -> Unit,
    onRegenerate: (MessageEntity) -> Unit,
    onSelectModel: (String) -> Unit,
    onTogglePreviewSimulator: (Boolean) -> Unit,
    onOpenModelManager: () -> Unit,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalLiquidGlass.current
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val density = LocalDensity.current
    val imeBottom = WindowInsets.ime.getBottom(density)
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val listState = rememberLazyListState()
    var showModelSheet by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            val label = uri.lastPathSegment?.substringAfterLast('/') ?: "Selected image"
            onStageAttachment(uri.toString(), label)
        }
    }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                val merged = if (composerText.isBlank()) spoken else "$composerText $spoken"
                onComposerChange(merged)
            }
        }
    }

    val voiceUnavailableMsg = stringResource(R.string.voice_unavailable)
    val copiedMsg = stringResource(R.string.copied_to_clipboard)

    LaunchedEffect(messages.size, messages.lastOrNull()?.content?.length, imeBottom) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Floating Liquid Glass Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showMenuButton) {
                    LiquidGlassSurface(
                        shape = CircleShape,
                        elevated = true,
                        modifier = Modifier.testTag("open_menu_button"),
                    ) {
                        IconButton(onClick = onOpenMenu) {
                            Icon(
                                imageVector = Icons.Rounded.Menu,
                                contentDescription = stringResource(R.string.action_open_menu),
                                tint = glass.textPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                }

                CubeXOfficialLogo(
                    size = 34.dp,
                    cornerRadius = 8.dp,
                    modifier = Modifier.testTag("chat_header_logo"),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "CubeX AI",
                        style = MaterialTheme.typography.titleLarge,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(R.string.brand_company),
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.textTertiary,
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                LiquidGlassSurface(
                    shape = CircleShape,
                    elevated = true,
                    accentBorder = true,
                    onClick = { showModelSheet = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("model_selector_chip"),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .padding(0.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            androidx.compose.foundation.Canvas(modifier = Modifier.size(7.dp)) {
                                drawCircle(
                                    color = if (settings.previewSimulatorEnabled) StatusPreview else StatusWarning,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = selectedModel.shortName,
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.textPrimary,
                            maxLines = 1,
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Select model",
                            tint = glass.accent.bright,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                LiquidGlassSurface(
                    shape = CircleShape,
                    elevated = true,
                    modifier = Modifier.testTag("new_chat_button"),
                ) {
                    IconButton(onClick = onNewChat) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.action_new_chat),
                            tint = glass.accent.bright,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }

        // Main Content Region
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 760.dp),
        ) {
            if (messages.isEmpty()) {
                // Heroic Empty State featuring the interactive 3D Rubik's Cube centerpiece
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    CubeLoader(
                        size = 204.dp,
                        state = cubeState,
                        speedMultiplier = settings.cubeSpeedMultiplier,
                        interactive = true,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.chat_empty_title),
                        style = MaterialTheme.typography.displayMedium,
                        color = glass.textPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.chat_empty_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(max = 310.dp),
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        StarterPrompts.forEach { prompt ->
                            LiquidGlassSurface(
                                shape = RoundedCornerShape(18.dp),
                                onClick = { onSendPrompt(prompt) },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                modifier = Modifier.testTag("starter_prompt_chip"),
                            ) {
                                Text(
                                    text = prompt,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = glass.textPrimary,
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    itemsIndexed(
                        items = messages,
                        key = { _, msg -> msg.id },
                    ) { index, message ->
                        ChatMessageBubble(
                            message = message,
                            isStreamingMessage = isStreaming && index == messages.lastIndex && message.role == "assistant",
                            cubeSpeed = settings.cubeSpeedMultiplier,
                            onCopy = { text ->
                                clipboard.setText(AnnotatedString(text))
                                onToast(copiedMsg)
                            },
                            onRegenerate = onRegenerate,
                        )
                    }
                }
            }
        }

        // Composer docked bottom
        GlassMessageComposer(
            text = composerText,
            stagedAttachment = stagedAttachment,
            isStreaming = isStreaming,
            previewModeActive = settings.previewSimulatorEnabled,
            onTextChange = onComposerChange,
            onAttachClick = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            },
            onClearAttachment = onClearAttachment,
            onVoiceClick = {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(
                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
                    )
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to CubeX AI")
                }
                val resolved = intent.resolveActivity(context.packageManager)
                if (resolved != null) {
                    voiceLauncher.launch(intent)
                } else {
                    onToast(voiceUnavailableMsg)
                }
            },
            onSendClick = {
                keyboardController?.hide()
                onSendPrompt(null)
            },
            onStopClick = onStopStreaming,
            modifier = Modifier.widthIn(max = 760.dp),
        )
    }

    if (showModelSheet) {
        ModelSelectorSheet(
            models = models,
            selectedModelId = selectedModel.id,
            previewSimulatorEnabled = settings.previewSimulatorEnabled,
            onSelectModel = onSelectModel,
            onTogglePreviewSimulator = onTogglePreviewSimulator,
            onOpenModelManager = onOpenModelManager,
            onDismiss = { showModelSheet = false },
        )
    }
}
