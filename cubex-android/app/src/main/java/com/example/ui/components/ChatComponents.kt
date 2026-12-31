package com.example.ui.components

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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.database.MessageEntity
import com.example.core.inference.ActivityLogCodec
import com.example.ui.state.StagedAttachment
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.StatusPreview
import com.example.ui.theme.StatusWarning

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
    val isUser = message.role == "user"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
    ) {
        if (!isUser) {
            val timelineEntries = androidx.compose.runtime.remember(message.activityLogJson) {
                ActivityLogCodec.decode(message.activityLogJson)
            }
            if (timelineEntries.isNotEmpty() || isStreamingMessage) {
                ActivityTimelinePanel(
                    entries = timelineEntries,
                    isActive = isStreamingMessage,
                    isSimulatedPreview = message.isSimulatedPreview,
                    modifier = Modifier
                        .widthIn(max = 330.dp)
                        .padding(bottom = 6.dp),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 2.dp, bottom = 5.dp),
            ) {
                CubeLoader(
                    size = 24.dp,
                    state = when {
                        isStreamingMessage -> CubeLoaderState.GENERATING
                        message.status == "error" || message.status == "stopped" -> CubeLoaderState.ERROR
                        message.status == "complete" -> CubeLoaderState.COMPLETED
                        else -> CubeLoaderState.IDLE
                    },
                    speedMultiplier = cubeSpeed,
                    interactive = false,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = message.modelLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = glass.textPrimary,
                )
                Spacer(modifier = Modifier.width(8.dp))
                val badgeLabel = when {
                    message.status == "error" -> "Disconnected"
                    message.status == "stopped" -> "Cancelled"
                    message.isSimulatedPreview -> stringResource(R.string.badge_preview_stream)
                    else -> "Live"
                }
                val badgeColor = if (message.status == "error" || message.status == "stopped") StatusWarning else StatusPreview
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(badgeColor.copy(alpha = 0.14f))
                        .border(0.6.dp, badgeColor.copy(alpha = 0.32f), CircleShape)
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeColor,
                    )
                }
            }
        }

        val bubbleShape = if (isUser) {
            RoundedCornerShape(topStart = 22.dp, topEnd = 8.dp, bottomStart = 22.dp, bottomEnd = 22.dp)
        } else {
            RoundedCornerShape(topStart = 8.dp, topEnd = 22.dp, bottomStart = 22.dp, bottomEnd = 22.dp)
        }

        Box(
            modifier = Modifier
                .widthIn(max = 330.dp)
                .clip(bubbleShape)
                .background(
                    brush = if (isUser) {
                        Brush.linearGradient(
                            colors = listOf(
                                glass.userBubbleFill.copy(alpha = (glass.userBubbleFill.alpha + 0.10f).coerceAtMost(0.42f)),
                                glass.userBubbleFill,
                            ),
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(
                                glass.glassFillStrong,
                                glass.glassFill,
                            ),
                        )
                    },
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = if (isUser) {
                            listOf(glass.userBubbleBorder, glass.refractionCyan.copy(alpha = 0.35f))
                        } else {
                            listOf(glass.glassBorderTop, glass.glassBorderBottom)
                        },
                    ),
                    shape = bubbleShape,
                )
                .padding(horizontal = 15.dp, vertical = 12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (message.attachmentLabel != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(glass.accent.primary.copy(alpha = 0.16f))
                            .border(0.6.dp, glass.accent.bright.copy(alpha = 0.30f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = null,
                            tint = glass.accent.bright,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = message.attachmentLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = glass.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (message.content.isEmpty() && isStreamingMessage) {
                    Text(
                        text = "Awaiting first token…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.textSecondary,
                    )
                } else {
                    val formatted = formatGlassMarkdown(
                        text = message.content + if (isStreamingMessage) " ▎" else "",
                        primaryColor = glass.textPrimary,
                        accentColor = glass.accent.bright,
                        codeBg = glass.accent.primary.copy(alpha = 0.16f),
                    )
                    Text(
                        text = formatted,
                        style = MaterialTheme.typography.bodyLarge,
                        color = glass.textPrimary,
                    )
                }

                if (!isUser && !isStreamingMessage && message.content.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        val meta = buildString {
                            if (message.tokenEstimate > 0) append("${message.tokenEstimate} tokens")
                            if (message.latencyMs != null && message.latencyMs > 0L) {
                                if (isNotEmpty()) append(" · ")
                                append("${message.latencyMs}ms")
                            }
                        }
                        Text(
                            text = meta.ifEmpty { "Local thread" },
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.textTertiary,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onCopy(message.content) },
                                modifier = Modifier.testTag("copy_message_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = stringResource(R.string.action_copy_message),
                                    tint = glass.textSecondary,
                                    modifier = Modifier.size(18.dp),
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
    previewModeActive: Boolean,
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
            .imePadding()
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

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (previewModeActive) {
                stringResource(R.string.composer_preview_notice)
            } else {
                "Direct Engine Mode · No live model connected"
            },
            style = MaterialTheme.typography.labelSmall,
            color = glass.textTertiary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
