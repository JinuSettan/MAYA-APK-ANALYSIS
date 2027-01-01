package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.database.ConversationEntity
import com.example.ui.components.AmbientCausticBackdrop
import com.example.ui.components.CubeLoader
import com.example.ui.components.CubeLoaderState
import com.example.ui.components.GlassDivider
import com.example.ui.components.GlassSectionHeader
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AppearanceScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.DeveloperScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.ModelManagerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.state.CubeXViewModel
import com.example.ui.theme.LocalLiquidGlass
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CubeXAppShell(viewModel: CubeXViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val selectedModel by viewModel.selectedModel.collectAsStateWithLifecycle()
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val filteredConversations by viewModel.filteredConversations.collectAsStateWithLifecycle()
    val messages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val composerText by viewModel.composerText.collectAsStateWithLifecycle()
    val stagedAttachment by viewModel.stagedAttachment.collectAsStateWithLifecycle()
    val isStreaming by viewModel.isStreaming.collectAsStateWithLifecycle()
    val cubeState by viewModel.cubeState.collectAsStateWithLifecycle()
    val historyQuery by viewModel.historySearchQuery.collectAsStateWithLifecycle()
    val activeConversationId by viewModel.activeConversationId.collectAsStateWithLifecycle()
    val modelInstallState by viewModel.modelInstallState.collectAsStateWithLifecycle()

    var currentDestination by rememberSaveable { mutableStateOf(CubeXDestination.CHAT) }
    var activeToast by remember { mutableStateOf<String?>(null) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(modelInstallState.ready) {
        if (modelInstallState.ready) currentDestination = CubeXDestination.CHAT
    }

    LaunchedEffect(Unit) {
        viewModel.toastEvent.collect { msg ->
            activeToast = msg
            delay(2400L)
            if (activeToast == msg) activeToast = null
        }
    }

    // Proper Android Back-Button handling for secondary screens & open drawer
    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }
    BackHandler(enabled = !drawerState.isOpen && currentDestination != CubeXDestination.CHAT) {
        currentDestination = CubeXDestination.CHAT
    }

    val navigateTo: (CubeXDestination) -> Unit = { destination ->
        currentDestination = destination
        scope.launch {
            if (drawerState.isOpen) drawerState.close()
        }
    }

    AmbientCausticBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 840.dp

            val screenContent: @Composable () -> Unit = {
                AnimatedContent(
                    targetState = currentDestination,
                    transitionSpec = {
                        val forward = targetState.ordinal > initialState.ordinal
                        val enterOffset = if (forward) 60 else -60
                        val exitOffset = if (forward) -40 else 40
                        (fadeIn(tween(220)) + slideInHorizontally(tween(240)) { enterOffset }) togetherWith
                            (fadeOut(tween(180)) + slideOutHorizontally(tween(200)) { exitOffset })
                    },
                    label = "cubex_nav_transition",
                ) { destination ->
                    when (destination) {
                        CubeXDestination.CHAT -> ChatScreen(
                            messages = messages,
                            models = viewModel.models,
                            selectedModel = selectedModel,
                            settings = settings,
                            composerText = composerText,
                            stagedAttachment = stagedAttachment,
                            isStreaming = isStreaming,
                            cubeState = cubeState,
                            showMenuButton = !isExpanded,
                            onOpenMenu = { scope.launch { drawerState.open() } },
                            onNewChat = viewModel::startNewChat,
                            onComposerChange = viewModel::updateComposerText,
                            onStageAttachment = viewModel::stageAttachment,
                            onClearAttachment = viewModel::clearAttachment,
                            onSendPrompt = viewModel::sendPrompt,
                            onStopStreaming = viewModel::stopStreaming,
                            onRegenerate = viewModel::regenerateLastResponse,
                            onSelectModel = viewModel::selectModel,
                            onTogglePreviewSimulator = { enabled ->
                                viewModel.updateSettings { it.copy(previewSimulatorEnabled = enabled) }
                            },
                            onOpenModelManager = { navigateTo(CubeXDestination.MODELS) },
                            onToast = viewModel::notifyMessage,
                        )

                        CubeXDestination.HISTORY -> HistoryScreen(
                            conversations = filteredConversations,
                            searchQuery = historyQuery,
                            cubeSpeed = settings.cubeSpeedMultiplier,
                            onSearchChange = viewModel::updateHistorySearch,
                            onOpenConversation = { id ->
                                viewModel.openConversation(id)
                                navigateTo(CubeXDestination.CHAT)
                            },
                            onRenameConversation = viewModel::renameConversation,
                            onTogglePin = viewModel::togglePin,
                            onDeleteConversation = viewModel::deleteConversation,
                            onClearAll = viewModel::clearAllHistory,
                            onBack = { navigateTo(CubeXDestination.CHAT) },
                        )

                        CubeXDestination.MODELS -> ModelManagerScreen(
                            models = viewModel.models,
                            settings = settings,
                            onSelectModel = viewModel::selectModel,
                            onTogglePreviewSimulator = { enabled ->
                                viewModel.updateSettings { it.copy(previewSimulatorEnabled = enabled) }
                            },
                            installState = modelInstallState,
                            onInstallCubeXModel = viewModel::installCubeXModel,
                            onUpdateCustomProvider = { endpoint, modelName ->
                                viewModel.updateSettings {
                                    it.copy(
                                        customProviderEndpoint = endpoint,
                                        customProviderModelName = modelName,
                                    )
                                }
                            },
                            onBack = { navigateTo(CubeXDestination.CHAT) },
                        )

                        CubeXDestination.SETTINGS -> SettingsScreen(
                            settings = settings,
                            onUpdateSettings = viewModel::updateSettings,
                            onClearHistory = viewModel::clearAllHistory,
                            onResetDefaults = viewModel::resetSettingsDefaults,
                            onBack = { navigateTo(CubeXDestination.CHAT) },
                        )

                        CubeXDestination.APPEARANCE -> AppearanceScreen(
                            settings = settings,
                            onSelectMode = viewModel::setAppearanceMode,
                            onSelectAccent = viewModel::setAccentPreset,
                            onUpdateSettings = viewModel::updateSettings,
                            onBack = { navigateTo(CubeXDestination.CHAT) },
                        )

                        CubeXDestination.ABOUT -> AboutScreen(
                            onBack = { navigateTo(CubeXDestination.CHAT) },
                        )

                        CubeXDestination.DEVELOPER -> DeveloperScreen(
                            onBack = { navigateTo(CubeXDestination.CHAT) },
                        )
                    }
                }
            }

            if (isExpanded) {
                val glass = LocalLiquidGlass.current
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        containerColor = glass.glassFill.copy(alpha = 0.72f),
                        contentColor = glass.textPrimary,
                        modifier = Modifier
                            .fillMaxHeight()
                            .border(
                                width = 0.75.dp,
                                color = glass.divider,
                            ),
                        header = {
                            Box(modifier = Modifier.padding(top = 12.dp, bottom = 12.dp)) {
                                CubeLoader(
                                    size = 44.dp,
                                    state = if (isStreaming) CubeLoaderState.GENERATING else CubeLoaderState.IDLE,
                                    speedMultiplier = settings.cubeSpeedMultiplier,
                                    interactive = false,
                                )
                            }
                        },
                    ) {
                        CubeXDestination.entries.forEach { dest ->
                            val selected = currentDestination == dest
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.titleRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.titleRes).substringAfter("CubeX ").substringBefore(" Info"),
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = glass.accent.bright,
                                    selectedTextColor = glass.accent.bright,
                                    indicatorColor = glass.accent.primary.copy(alpha = 0.2f),
                                    unselectedIconColor = glass.textSecondary,
                                    unselectedTextColor = glass.textTertiary,
                                ),
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        screenContent()
                    }
                }
            } else {
                ModalNavigationDrawer(
                    drawerState = drawerState,
                    scrimColor = Color.Black.copy(alpha = 0.62f),
                    drawerContent = {
                        CubeXGlassDrawerContent(
                            currentDestination = currentDestination,
                            recentConversations = conversations.take(5),
                            activeConversationId = activeConversationId,
                            cubeSpeed = settings.cubeSpeedMultiplier,
                            isStreaming = isStreaming,
                            onNavigate = navigateTo,
                            onNewChat = {
                                viewModel.startNewChat()
                                navigateTo(CubeXDestination.CHAT)
                            },
                            onOpenConversation = { id ->
                                viewModel.openConversation(id)
                                navigateTo(CubeXDestination.CHAT)
                            },
                        )
                    },
                ) {
                    screenContent()
                }
            }

            // Liquid Glass floating toast indicator
            AnimatedVisibility(
                visible = activeToast != null,
                enter = fadeIn(tween(180)) + slideInVertically { -it },
                exit = fadeOut(tween(180)) + slideOutVertically { -it },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 64.dp, start = 24.dp, end = 24.dp),
            ) {
                val glass = LocalLiquidGlass.current
                activeToast?.let { toastText ->
                    LiquidGlassSurface(
                        shape = CircleShape,
                        elevated = true,
                        accentBorder = true,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp),
                    ) {
                        Text(
                            text = toastText,
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CubeXGlassDrawerContent(
    currentDestination: CubeXDestination,
    recentConversations: List<ConversationEntity>,
    activeConversationId: String?,
    cubeSpeed: Float,
    isStreaming: Boolean,
    onNavigate: (CubeXDestination) -> Unit,
    onNewChat: () -> Unit,
    onOpenConversation: (String) -> Unit,
) {
    val glass = LocalLiquidGlass.current

    ModalDrawerSheet(
        drawerContainerColor = if (glass.isDark) Color(0xF2040B1D) else Color(0xF5F0F6FF),
        drawerContentColor = glass.textPrimary,
        drawerShape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
        modifier = Modifier
            .width(304.dp)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(glass.accent.bright.copy(alpha = 0.48f), glass.glassBorderBottom),
                ),
                shape = RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            // Brand header with mini live cube
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            ) {
                CubeLoader(
                    size = 46.dp,
                    state = if (isStreaming) CubeLoaderState.GENERATING else CubeLoaderState.IDLE,
                    speedMultiplier = cubeSpeed,
                    interactive = false,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "CubeX AI",
                        style = MaterialTheme.typography.titleLarge,
                        color = glass.textPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stringResource(R.string.brand_edition),
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.accent.bright,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LiquidGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drawer_new_chat_button"),
                shape = RoundedCornerShape(16.dp),
                elevated = true,
                accentBorder = true,
                onClick = onNewChat,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = glass.accent.bright,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_new_chat),
                        style = MaterialTheme.typography.labelLarge,
                        color = glass.textPrimary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                item { GlassSectionHeader("Workspace") }

                items(CubeXDestination.entries, key = { it.route }) { dest ->
                    val selected = currentDestination == dest
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) glass.accent.primary.copy(alpha = 0.18f)
                                else Color.Transparent,
                            )
                            .border(
                                width = if (selected) 1.dp else 0.dp,
                                color = if (selected) glass.accent.bright.copy(alpha = 0.36f) else Color.Transparent,
                                shape = RoundedCornerShape(14.dp),
                            )
                            .clickable { onNavigate(dest) }
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                            .testTag("drawer_nav_${dest.route}"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = null,
                            tint = if (selected) glass.accent.bright else glass.textSecondary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(dest.titleRes),
                            style = MaterialTheme.typography.titleSmall,
                            color = if (selected) glass.textPrimary else glass.textSecondary,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        )
                    }
                }

                if (recentConversations.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(10.dp))
                        GlassDivider()
                        Spacer(modifier = Modifier.height(6.dp))
                        GlassSectionHeader("Recent Threads")
                    }
                    items(recentConversations, key = { "recent_${it.id}" }) { convo ->
                        val active = convo.id == activeConversationId && currentDestination == CubeXDestination.CHAT
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) glass.glassFillStrong else Color.Transparent)
                                .clickable { onOpenConversation(convo.id) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (active) glass.accent.bright else glass.textTertiary),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = convo.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (active) glass.textPrimary else glass.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            GlassDivider()
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "CubeX Labs Inc. · cubex-ui",
                style = MaterialTheme.typography.labelSmall,
                color = glass.textTertiary,
                modifier = Modifier.padding(horizontal = 6.dp),
            )
        }
    }
}
