package com.example.ui.components

import android.content.Intent
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatMessageBubble(
    message: MessageEntity,
    isStreamingMessage: Boolean,
    cubeSpeed: Float,
    onCopy: (String) -> Unit,
    onRegenerate: (MessageEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalLiquidGlass.current
    val context = LocalContext.current
    val isUser = message.role == "user"
    var showCubeAfterReply by remember(message.id) { mutableStateOf(false) }
    var showMore by remember(message.id) { mutableStateOf(false) }
    var showReactions by remember(message.id) { mutableStateOf(false) }
    var selectedReaction by remember(message.id) { mutableStateOf<String?>(null) }
    var vote by remember(message.id) { mutableStateOf<String?>(null) }
    var pinned by remember(message.id) { mutableStateOf(false) }
    var tts by remember(message.id) { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(message.id) {
        val engine = TextToSpeech(context) { }
        tts = engine
        onDispose {
            engine.stop()
            engine.shutdown()
            tts = null
        }
    }
    LaunchedEffect(isStreamingMessage, message.id) {
        if (!isUser && !isStreamingMessage && message.content.isNotBlank()) {
            showCubeAfterReply = true
            kotlinx.coroutines.delay(2_000L)
            showCubeAfterReply = false
        }
    }

    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
    ) {
        if (!isUser && (isStreamingMessage || showCubeAfterReply)) {
            CubeLoader(
                size = 26.dp,
                state = CubeLoaderState.GENERATING,
                speedMultiplier = (cubeSpeed * 2.0f).coerceIn(1.7f, 2.0f),
                interactive = false,
            )
        } else if (!isUser && !isStreamingMessage && message.content.isNotEmpty()) {
            Row(
                modifier = Modifier.padding(start = 2.dp, bottom = 5.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { showMore = !showMore }
                    .padding(horizontal = 3.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("□  More...", color = glass.textTertiary, style = MaterialTheme.typography.labelMedium)
                Icon(Icons.Rounded.ExpandMore, contentDescription = if (showMore) "Show less" else "Show more",
                    tint = glass.textTertiary, modifier = Modifier.size(17.dp))
            }
        }

        val bubbleShape = if (isUser) {
            RoundedCornerShape(topStart = 22.dp, topEnd = 8.dp, bottomStart = 22.dp, bottomEnd = 22.dp)
        } else RoundedCornerShape(topStart = 8.dp, topEnd = 22.dp, bottomStart = 22.dp, bottomEnd = 22.dp)

        Box(
            modifier = Modifier.widthIn(max = if (isUser) 330.dp else 760.dp).then(
                if (isUser) Modifier.clip(bubbleShape)
                    .background(Brush.linearGradient(listOf(glass.userBubbleFill.copy(alpha = 0.32f), glass.userBubbleFill)))
                    .border(1.dp, Color(0xFF34363A), bubbleShape).padding(horizontal = 15.dp, vertical = 12.dp)
                else Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
            ),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (message.attachmentLabel != null) {
                    Text("📎  ${message.attachmentLabel}", color = glass.textSecondary,
                        style = MaterialTheme.typography.labelMedium)
                }
                if (message.content.isEmpty() && isStreamingMessage) {
                    Text("Thinking…", color = glass.textSecondary)
                } else {
                    val formatted = formatGlassMarkdown(
                        text = message.content + if (isStreamingMessage) " ▎" else "",
                        primaryColor = if (isUser) glass.textPrimary else Color(0xFF9EDFFF),
                        accentColor = Color(0xFF9EDFFF),
                        codeBg = Color(0xFF202328),
                    )
                    Text(
                        text = formatted,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isUser) glass.textPrimary else Color(0xFF9EDFFF),
                        modifier = Modifier.combinedClickable(
                            onClick = {},
                            onDoubleClick = { if (!isUser && !isStreamingMessage) showReactions = !showReactions },
                        ),
                    )
                }
                if (showReactions && !isUser && !isStreamingMessage) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf("❤️", "😂", "👍", "🤔", "🎉", "😮").forEach { emoji ->
                            Text(emoji, modifier = Modifier.clickable {
                                selectedReaction = if (selectedReaction == emoji) null else emoji
                                showReactions = false
                            }.padding(3.dp), style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
                selectedReaction?.let { Text(it, style = MaterialTheme.typography.titleMedium) }

                if (!isUser && !isStreamingMessage && message.content.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = { onCopy(message.content) }) {
                            Icon(Icons.Rounded.ContentCopy, "Copy", tint = glass.textSecondary, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = {
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"; putExtra(Intent.EXTRA_TEXT, message.content)
                            }
                            context.startActivity(Intent.createChooser(send, "Share CubeX response"))
                        }) {
                            Icon(Icons.Rounded.Share, "Share", tint = glass.textSecondary, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { tts?.speak(message.content, TextToSpeech.QUEUE_FLUSH, null, message.id) }) {
                            Icon(Icons.Rounded.VolumeUp, "Read aloud", tint = glass.textSecondary, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { vote = if (vote == "up") null else "up" }) {
                            Icon(Icons.Rounded.ThumbUp, "Like", tint = if (vote == "up") Color(0xFF9EDFFF) else glass.textSecondary, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { vote = if (vote == "down") null else "down" }) {
                            Icon(Icons.Rounded.ThumbDown, "Dislike", tint = if (vote == "down") Color(0xFF9EDFFF) else glass.textSecondary, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onRegenerate(message) }) {
                            Icon(Icons.Rounded.Refresh, "Regenerate", tint = glass.textSecondary, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { pinned = !pinned }) {
                            Icon(Icons.Rounded.PushPin, "Pin response", tint = if (pinned) Color(0xFF9EDFFF) else glass.textSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                    if (showMore) {
                        Text(
                            text = buildString {
                                append("CubeX Nano · ")
                                append(message.tokenEstimate)
                                append(" tokens")
                                message.latencyMs?.let { append(" · ${it}ms") }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.textTertiary,
                        )
                    }
                }
            }
        }
    }
}
difier = Modifier.size(18.dp),
                                )
                            }
                            IconButton(
                                onClick = { onRegenerate(message) },
                                modifier = Modifier.testTag("regenerate_message_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.action_regenerate),
                                    tint = glass.textSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
        if (isUser) {
            val normalized = message.content.lowercase()
            val aiReaction = when {
                listOf("haha", "lol", "😂", "🤣", "joke", "funny").any { it in normalized } -> "😂"
                listOf("love", "thanks", "thank you", "❤️", "miss you").any { it in normalized } -> "❤️"
                message.content.trim().endsWith("?") -> "🤔"
                else -> "👍"
            }
            Text(
                text = aiReaction,
                modifier = Modifier.padding(top = 3.dp, end = 7.dp),
                style = MaterialTheme.typography.labelLarge,
                color = glass.textSecondary,
            )
        }
    }
}

private fun formatGlassMarkdown(
    text: String,
    primaryColor: Color,
    accentColor: Color,
    codeBg: Color,
): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                val end = text.indexOf("**", i + 2)
                if (end != -1) {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = primaryColor)) {
                        append(text.substring(i + 2, end))
                    }
                    i = end + 2
                } else {
                    append(text[i])
                    i++
                }
            }
            text[i] == '`' -> {
                val end = text.indexOf('`', i + 1)
                if (end != -1) {
                    withStyle(
                        SpanStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = accentColor,
                            background = codeBg,
                        ),
                    ) {
                        append(" ${text.substring(i + 1, end)} ")
                    }
                    i = end + 1
                } else {
                    append(text[i])
                    i++
                }
            }
            else -> {
                append(text[i])
                i++
            }
        }
    }
}

@Composable
fun GlassMessageComposer(
    text: String,
    stagedAttachment: StagedAttachment?,
    isStreaming: Boolean,
    onTextChange: (String) -> Unit,
    onAttachClick: () -> Unit,
    onClearAttachment: () -> Unit,
    onVoiceClick: () -> Unit,
    onSendClick: () -> Unit,
    onStopClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalLiquidGlass.current
    val canSend = text.isNotBlank() || stagedAttachment != null

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AnimatedVisibility(
            visible = stagedAttachment != null,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            stagedAttachment?.let { attachment ->
                LiquidGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    elevated = true,
                    accentBorder = true,
                    contentPadding = PaddingValues(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = null,
                            tint = glass.accent.bright,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = attachment.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = onClearAttachment,
                            modifier = Modifier.testTag("clear_attachment_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove attachment",
                                tint = glass.textSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        LiquidGlassSurface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            elevated = true,
            accentBorder = canSend || isStreaming,
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
            ) {
                IconButton(
                    onClick = onAttachClick,
                    modifier = Modifier.testTag("attach_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AttachFile,
                        contentDescription = stringResource(R.string.action_attach_file),
                        tint = glass.textSecondary,
                        modifier = Modifier.size(21.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 12.dp, horizontal = 2.dp),
                ) {
                    if (text.isEmpty()) {
                        Text(
                            text = stringResource(R.string.composer_placeholder),
                            style = MaterialTheme.typography.bodyLarge,
                            color = glass.textTertiary,
                        )
                    }
                    BasicTextField(
                        value = text,
                        onValueChange = onTextChange,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = glass.textPrimary),
                        cursorBrush = SolidColor(glass.accent.bright),
                        maxLines = 5,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Send,
                        ),
                        keyboardActions = KeyboardActions(
                            onSend = { if (canSend && !isStreaming) onSendClick() },
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("composer_input"),
                    )
                }

                IconButton(
                    onClick = onVoiceClick,
                    modifier = Modifier.testTag("voice_input_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = stringResource(R.string.action_voice_input),
                        tint = glass.textSecondary,
                        modifier = Modifier.size(21.dp),
                    )
                }

                if (isStreaming) {
                    Box(
                        modifier = Modifier
                            .padding(end = 2.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(glass.accent.primary.copy(alpha = 0.24f))
                            .border(1.dp, glass.accent.bright.copy(alpha = 0.7f), CircleShape)
                            .clickable(onClick = onStopClick)
                            .testTag("stop_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Stop,
                            contentDescription = stringResource(R.string.action_stop_streaming),
                            tint = glass.accent.bright,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .padding(end = 2.dp)
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                brush = if (canSend) {
                                    Brush.linearGradient(
                                        colors = listOf(glass.accent.bright, glass.accent.primary, glass.accent.deep),
                                    )
                                } else {
                                    Brush.linearGradient(
                                        colors = listOf(glass.glassFillStrong, glass.glassFill),
                                    )
                                },
                            )
                            .clickable(enabled = canSend, onClick = onSendClick)
                            .testTag("send_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = stringResource(R.string.action_send_message),
                            tint = if (canSend) Color(0xFF03050A) else glass.textTertiary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }


    }
}
