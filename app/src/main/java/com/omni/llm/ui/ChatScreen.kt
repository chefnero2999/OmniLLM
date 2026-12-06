package com.omni.llm.ui

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.launch
import com.omni.llm.ui.theme.OmniPalette
import com.omni.llm.util.Formatters
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    state: ChatViewModel.UiState,
    onSend: (String) -> Unit,
    onStop: () -> Unit,
    onDismissBanner: () -> Unit,
    onEnableCloud: () -> Unit,
    onDismissCloudOffer: () -> Unit,
    onOpenPicker: () -> Unit,
    onClosePicker: () -> Unit,
    onFilterCategory: (com.omni.llm.data.ModelCatalog.Category?) -> Unit,
    onPickModel: (String) -> Unit,
    onToggleContextSource: (String) -> Unit,
    onOpenContextSheet: () -> Unit,
    onCloseContextSheet: () -> Unit,
    onAskClear: () -> Unit,
    onDismissClear: () -> Unit,
    onConfirmClear: () -> Unit,
    onRetry: (Long) -> Unit,
    onStopGeneration: () -> Unit,
    onRegenerate: () -> Unit,
    onOpenSearch: () -> Unit = {},
    onCloseSearch: () -> Unit = {},
    onUpdateSearch: (String) -> Unit = {},
    onStartDuel: (String) -> Unit = {},
    onStopDuel: () -> Unit = {},
    onVoteArena: (String) -> Unit = {},
    onRunStudio: (String, String, Float, Float, Int) -> Unit = { _, _, _, _, _ -> },
    onStopStudio: () -> Unit = {},
    onToggleDeepWeb: () -> Unit = {},
    onToggleConcise: () -> Unit = {},
    onAttachUri: (Uri) -> Unit = {},
    onRemoveAttachment: (String) -> Unit = {},
    onEditAndResend: (Long, String) -> Unit = { _, _ -> },
    onRenameThread: (String, String) -> Unit = { _, _ -> },
    onPinThread: (String, Boolean) -> Unit = { _, _ -> },
    onDeleteThread: (String) -> Unit = {},
    onDuplicateThread: (String) -> Unit = {},
    onGlobalSearch: (String) -> Unit = {},
    onSelectPersona: (String) -> Unit = {},
    onCompressContext: () -> Unit = {},
    onSwitchBranch: (Long, Int) -> Unit = { _, _ -> },
    onSelectAutoModel: () -> Unit = {},
    onOpenInForge: (String) -> Unit = {},
) {
    var input by remember { mutableStateOf("") }
    // 0 = Obsidian Volt Workspace, 1 = Arena Duel, 2 = AI Studio
    var hubMode by remember { mutableStateOf(0) }
    var showVoiceOverlay by remember { mutableStateOf(false) }
    var attachMenuOpen by remember { mutableStateOf(false) }
    var editingMsg by remember { mutableStateOf<ChatViewModel.Message?>(null) }
    var threadToDelete by remember { mutableStateOf<com.omni.llm.data.ChatStore.Summary?>(null) }
    var threadToRename by remember { mutableStateOf<com.omni.llm.data.ChatStore.Summary?>(null) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    val context = LocalContext.current
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    val onCopy: (String) -> Unit = { text ->
        clipboard.setText(androidx.compose.ui.text.AnnotatedString(text))
        android.widget.Toast.makeText(context, "Copied to clipboard", android.widget.Toast.LENGTH_SHORT).show()
    }

    // Real Text-to-Speech engine for Read Aloud
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = Locale.getDefault()
                ttsReady = true
            }
        }
        instance
    }
    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                tts.stop()
                tts.shutdown()
            }
        }
    }
    val onSpeak: (String) -> Unit = { text ->
        if (ttsReady) {
            val clean = text.replace(Regex("```[\\s\\S]*?```"), "Code block.")
                .replace(Regex("[*_`#]"), " ")
                .take(3000)
            tts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "omni-tts")
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(onAttachUri) }

    val docPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let(onAttachUri) }

    val listState = rememberLazyListState()
    LaunchedEffect(state.messages.size, state.messages.lastOrNull()?.content?.length) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    if (state.pickerOpen) {
        ModelPickerSheet(
            title = "Pick a model",
            subtitle = "Each model keeps its own Workspace timeline.",
            selectedKey = state.activeModel?.threadKey,
            category = state.pickerCategory,
            onCategory = onFilterCategory,
            onPick = { onPickModel(it.threadKey) },
            onClose = onClosePicker,
            threadSummary = state.threadSummary,
            unrestricted = state.settingsUnrestricted,
        )
        return
    }

    if (state.contextSheetOpen) {
        ContextBridgeSheet(
            activeKey = state.activeModel?.threadKey.orEmpty(),
            selected = state.contextSources,
            candidates = state.readableThreads,
            onToggle = onToggleContextSource,
            onClose = onCloseContextSheet,
        )
        return
    }

    if (state.confirmingClear) {
        AlertDialog(
            onDismissRequest = onDismissClear,
            title = { Text("Clear this Workspace?") },
            text = {
                Text(
                    "Deletes the chat history for ${state.activeModel?.name ?: "this model"} only. " +
                        "Other models remain untouched."
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmClear) { Text("Delete", color = OmniPalette.danger) }
            },
            dismissButton = { TextButton(onClick = onDismissClear) { Text("Keep") } },
        )
    }

    editingMsg?.let { target ->
        var draft by remember(target.id) { mutableStateOf(target.content) }
        AlertDialog(
            onDismissRequest = { editingMsg = null },
            title = { Text("Edit & Resend") },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 6,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        editingMsg = null
                        onEditAndResend(target.id, draft)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                ) { Text("Resend") }
            },
            dismissButton = { TextButton(onClick = { editingMsg = null }) { Text("Cancel") } },
        )
    }

    val pulseTransition = rememberInfiniteTransition(label = "VoltPulse")
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "DotAlpha",
    )

    if (threadToDelete != null) {
        val target = threadToDelete!!
        AlertDialog(
            onDismissRequest = { threadToDelete = null },
            title = { Text("Delete Conversation?") },
            text = { Text("Delete \"${target.title}\"? This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteThread(target.key)
                        threadToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = OmniPalette.danger),
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { threadToDelete = null }) { Text("Cancel") } },
        )
    }

    if (threadToRename != null) {
        val target = threadToRename!!
        var titleDraft by remember(target.key) { mutableStateOf(target.title) }
        AlertDialog(
            onDismissRequest = { threadToRename = null },
            title = { Text("Rename Conversation") },
            text = {
                OutlinedTextField(
                    value = titleDraft,
                    onValueChange = { titleDraft = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (titleDraft.isNotBlank()) onRenameThread(target.key, titleDraft)
                    threadToRename = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { threadToRename = null }) { Text("Cancel") } },
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.width(300.dp),
            ) {
                Column(Modifier.fillMaxSize().padding(14.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Conversations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        FilledTonalButton(
                            onClick = {
                                onAskClear()
                                drawerScope.launch { drawerState.close() }
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "New Chat", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New", fontSize = 12.sp)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = state.globalSearchQuery,
                        onValueChange = onGlobalSearch,
                        placeholder = { Text("Search all chats…", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(Modifier.height(10.dp))

                    // Personas quick-switcher + Auto Model
                    Text("PERSONAS & ROUTING", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        AssistChip(
                            onClick = {
                                onSelectAutoModel()
                                drawerScope.launch { drawerState.close() }
                            },
                            label = { Text("✦ Auto (Best)", fontSize = 11.sp) },
                        )
                        listOf("default" to "Default", "coder" to "Coder", "tutor" to "Tutor", "creative" to "Creative").forEach { (id, label) ->
                            val selected = state.activePersonaId == id
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectPersona(id) },
                                label = { Text(label, fontSize = 11.sp) },
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    Spacer(Modifier.height(8.dp))

                    if (state.globalSearchQuery.isNotBlank()) {
                        Text("SEARCH RESULTS (${state.globalSearchResults.size})", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(state.globalSearchResults) { hit ->
                                Surface(
                                    onClick = {
                                        onPickModel(hit.threadKey)
                                        drawerScope.launch { drawerState.close() }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(Modifier.padding(10.dp)) {
                                        Text(hit.threadTitle, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(hit.messageSnippet, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    } else {
                        Text("SAVED THREADS (${state.allThreads.size})", fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(6.dp))
                        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(state.allThreads, key = { it.key }) { t ->
                                var menuOpen by remember { mutableStateOf(false) }
                                val isActive = state.activeModel?.threadKey == t.key
                                Surface(
                                    onClick = {
                                        onPickModel(t.key)
                                        drawerScope.launch { drawerState.close() }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (t.pinned) {
                                            Icon(Icons.Filled.PushPin, contentDescription = "Pinned", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(6.dp))
                                        }
                                        Column(Modifier.weight(1f)) {
                                            Text(t.title, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("${t.key.substringAfter("|")} · ${t.count} msgs", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Box {
                                            IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(28.dp)) {
                                                Icon(Icons.Filled.MoreVert, contentDescription = "Thread options", modifier = Modifier.size(16.dp))
                                            }
                                            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                                DropdownMenuItem(
                                                    text = { Text(if (t.pinned) "Unpin" else "Pin to top") },
                                                    onClick = { menuOpen = false; onPinThread(t.key, !t.pinned) }
                                                )
                                                DropdownMenuItem(
                                                    text = { Text("Rename") },
                                                    onClick = { menuOpen = false; threadToRename = t }
                                                )
                                                DropdownMenuItem(
                                                    text = { Text("Duplicate") },
                                                    onClick = { menuOpen = false; onDuplicateThread(t.key) }
                                                )
                                                DropdownMenuItem(
                                                    text = { Text("Delete", color = OmniPalette.danger) },
                                                    onClick = { menuOpen = false; threadToDelete = t }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            if (state.searchOpen && hubMode == 0) {
                TopAppBar(
                    title = {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = onUpdateSearch,
                            placeholder = { Text("Search Workspace timeline...") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                        )
                    },
                    actions = {
                        IconButton(onClick = onCloseSearch) {
                            Icon(Icons.Filled.Close, contentDescription = "Close search")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                )
            } else {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    // Clean Borderless Top Bar (ChatGPT / Claude / Gemini blend)
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        IconButton(
                            onClick = { drawerScope.launch { drawerState.open() } },
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(Icons.Filled.Menu, contentDescription = "Conversations menu", modifier = Modifier.size(22.dp))
                        }

                        Surface(
                            onClick = { onOpenPicker() },
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        ) {
                            Row(
                                Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(
                                            (if (state.busy) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary).copy(
                                                alpha = if (state.busy) dotAlpha else 1f
                                            )
                                        )
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    state.activeModel?.name ?: "Local Engine",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.width(2.dp))
                                Icon(
                                    Icons.Filled.ArrowDropDown,
                                    contentDescription = "Switch model",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onAskClear, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Filled.Add, contentDescription = "New Chat", modifier = Modifier.size(22.dp))
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Hub Segmented Switcher
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        QuickModePill("Timeline", active = hubMode == 0, tint = MaterialTheme.colorScheme.primary, onClick = { hubMode = 0 })
                        QuickModePill("⚔️ Arena Duel", active = hubMode == 1, tint = OmniPalette.copper, onClick = { hubMode = 1 })
                        QuickModePill("🎛️ Studio", active = hubMode == 2, tint = MaterialTheme.colorScheme.secondary, onClick = { hubMode = 2 })
                        if (hubMode == 0 && state.messages.isNotEmpty()) {
                            QuickModePill("+ New", active = false, tint = MaterialTheme.colorScheme.primary, onClick = onAskClear)
                            QuickModePill("📤 Export", active = false, tint = MaterialTheme.colorScheme.onSurfaceVariant, onClick = {
                                val conversationText = state.messages
                                    .filter { it.role != "system" }
                                    .joinToString("\n\n") { "${if (it.role == "user") "YOU" else "AI"}: ${it.content}" }
                                if (conversationText.isNotBlank()) {
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        putExtra(Intent.EXTRA_TEXT, conversationText)
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Export Workspace"))
                                }
                            })
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (hubMode == 0) {
                Column(
                    Modifier
                        .background(MaterialTheme.colorScheme.background)
                        .imePadding()
                ) {
                    ContextMeter(state)

                    // Floating Scroll-to-Bottom Pill
                    androidx.compose.animation.AnimatedVisibility(
                        visible = listState.canScrollForward && state.messages.isNotEmpty(),
                        modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 4.dp),
                    ) {
                        Surface(
                            onClick = {
                                drawerScope.launch {
                                    listState.animateScrollToItem(state.messages.lastIndex)
                                }
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shadowElevation = 4.dp,
                        ) {
                            Text(
                                "↓ Latest",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            )
                        }
                    }

                    // Slash Command Templates popup when typing "/"
                    androidx.compose.animation.AnimatedVisibility(visible = input.startsWith("/") && !input.contains(" ")) {
                        Row(
                            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(
                                "/imagine" to "/imagine ",
                                "/summarize" to "Summarize the following concisely:\n",
                                "/fix" to "Find and fix any bugs in this code:\n",
                                "/explain" to "Explain this clearly in simple terms:\n",
                                "/translate" to "Translate this to English naturally:\n",
                            ).forEach { (cmd, template) ->
                                AssistChip(
                                    onClick = { input = template },
                                    label = { Text(cmd, fontSize = 11.sp) },
                                )
                            }
                        }
                    }

                    // Smooth Deep Research step indicator
                    androidx.compose.animation.AnimatedVisibility(visible = state.busy && state.deepWebEnabled) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp),
                        ) {
                            Row(
                                Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularProgressIndicator(Modifier.size(13.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("Searching web & reading sources…", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                        }
                    }

                    // Clean Floating Composer
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Column(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            // Pending Uploaded Attachments Tray
                            if (state.pendingAttachments.isNotEmpty()) {
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .padding(bottom = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    state.pendingAttachments.forEach { att ->
                                        AttachmentTrayChip(
                                            attachment = att,
                                            onRemove = { onRemoveAttachment(att.id) },
                                        )
                                    }
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { attachMenuOpen = true },
                                    modifier = Modifier.size(36.dp),
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "Tools & Attach", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                                }

                                OutlinedTextField(
                                    value = input,
                                    onValueChange = { input = it },
                                    modifier = Modifier.weight(1f),
                                    placeholder = {
                                        Text(
                                            when {
                                                state.pendingAttachments.isNotEmpty() -> "Ask about your attached file(s)..."
                                                state.deepWebEnabled -> "Ask anything — live web search ON..."
                                                else -> "Command OmniLLM or attach files..."
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                        )
                                    },
                                    maxLines = 8,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color.Transparent,
                                        unfocusedBorderColor = Color.Transparent,
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                    ),
                                )

                                Spacer(Modifier.width(4.dp))
                                if (state.busy) {
                                    FilledIconButton(
                                        onClick = onStop,
                                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = OmniPalette.danger),
                                        modifier = Modifier.size(40.dp),
                                    ) {
                                        Icon(Icons.Filled.Stop, contentDescription = "Stop", tint = Color.White)
                                    }
                                } else {
                                    val canSend = input.isNotBlank() || state.pendingAttachments.isNotEmpty()
                                    FilledIconButton(
                                        onClick = {
                                            val textToSend = input
                                            input = ""
                                            onSend(textToSend)
                                        },
                                        enabled = canSend,
                                        colors = IconButtonDefaults.filledIconButtonColors(
                                            containerColor = if (canSend) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = if (canSend) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        ),
                                        modifier = Modifier.size(40.dp),
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (hubMode) {
                1 -> ArenaDuelScreen(
                    state = state,
                    onStartDuel = onStartDuel,
                    onStopDuel = onStopDuel,
                    onVote = onVoteArena,
                )
                2 -> AiStudioCanvasScreen(
                    state = state,
                    onRunInference = onRunStudio,
                    onStopInference = onStopStudio,
                )
                else -> Column(Modifier.fillMaxSize()) {
                    state.banner?.let { banner ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = OmniPalette.copper.copy(alpha = 0.16f)),
                            border = BorderStroke(1.dp, OmniPalette.copper.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                        ) {
                            Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(banner, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                IconButton(onClick = onDismissBanner, modifier = Modifier.size(28.dp)) { Text("✕") }
                            }
                        }
                    }

                    if (state.offerCloudToggle) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text("Unlock Cloud Models + Vision + Deep Web", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "Keyless open-weight cloud fleet (DeepSeek, Qwen3-VL, GPT-OSS, Gemma) with image & file analysis — zero account needed.",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = onEnableCloud,
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                                    ) { Text("Enable Cloud") }
                                    TextButton(onClick = onDismissCloudOffer) { Text("Later") }
                                }
                            }
                        }
                    }

                    val displayMessages = state.filteredMessages ?: state.messages
                    if (displayMessages.isEmpty()) {
                        if (state.filteredMessages != null) {
                            Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text("No matches for \"${state.searchQuery}\"", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            EmptyStateV3(state) { starter -> onSend(starter) }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            items(displayMessages, key = { it.id }) { message ->
                                TimelineSpineEntry(
                                    message = message,
                                    onRetry = onRetry,
                                    onStop = onStopGeneration,
                                    onCopy = onCopy,
                                    onSpeak = onSpeak,
                                    onEdit = { editingMsg = message },
                                    onOpenUrl = { url ->
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                        }
                                    },
                                )
                            }
                            if (!state.busy && displayMessages.any { it.role == "assistant" } && state.filteredMessages == null) {
                                item {
                                    Row(
                                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        listOf("Make it shorter", "Explain simply", "Continue").forEach { chip ->
                                            AssistChip(
                                                onClick = {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onSend(chip)
                                                },
                                                label = { Text(chip, fontSize = 11.sp) },
                                            )
                                        }
                                        if (state.messages.size > 6) {
                                            AssistChip(
                                                onClick = onCompressContext,
                                                label = { Text("Compress thread", fontSize = 11.sp) },
                                            )
                                        }
                                    }
                                    TextButton(onClick = onRegenerate, modifier = Modifier.fillMaxWidth()) {
                                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.secondary)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Regenerate last turn", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (attachMenuOpen) {
                androidx.compose.material3.ModalBottomSheet(
                    onDismissRequest = { attachMenuOpen = false },
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Tools & Attachments", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            onClick = { attachMenuOpen = false; imagePicker.launch(arrayOf("image/*")) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("📷 Upload Image (Vision AI)", Modifier.padding(14.dp), fontSize = 14.sp)
                        }
                        Surface(
                            onClick = { attachMenuOpen = false; docPicker.launch(arrayOf("text/*", "application/pdf", "application/json", "*/*")) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("📄 Upload PDF / Document / Code", Modifier.padding(14.dp), fontSize = 14.sp)
                        }
                        Surface(
                            onClick = { onToggleDeepWeb(); attachMenuOpen = false },
                            shape = RoundedCornerShape(12.dp),
                            color = if (state.deepWebEnabled) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(if (state.deepWebEnabled) "🌐 Deep Web Search: ON" else "🌐 Deep Web Search: OFF", Modifier.padding(14.dp), fontSize = 14.sp)
                        }
                        Surface(
                            onClick = { onToggleConcise(); attachMenuOpen = false },
                            shape = RoundedCornerShape(12.dp),
                            color = if (state.conciseMode) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(if (state.conciseMode) "⚡ Concise Mode: ON" else "⚡ Concise Mode: OFF", Modifier.padding(14.dp), fontSize = 14.sp)
                        }
                        Surface(
                            onClick = { attachMenuOpen = false; onOpenContextSheet() },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("🔗 Cross-Thread Context Bridge", Modifier.padding(14.dp), fontSize = 14.sp)
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }

            if (showVoiceOverlay) {
                LiveVoiceOverlay(
                    onDismiss = { showVoiceOverlay = false },
                    onSendQuery = { spoken ->
                        showVoiceOverlay = false
                        hubMode = 0
                        onSend(spoken)
                    }
                )
            }
        }
    }
    }
}

@Composable
private fun AttachmentTrayChip(
    attachment: ChatViewModel.Attachment,
    onRemove: () -> Unit,
) {
    val thumb = remember(attachment.base64DataUrl) {
        attachment.base64DataUrl?.let { url ->
            runCatching {
                val b64 = url.substringAfter("base64,", "")
                val bytes = Base64.decode(b64, Base64.DEFAULT)
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
            }.getOrNull()
        }
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (attachment.isImage) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
    ) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (thumb != null) {
                Image(
                    bitmap = thumb,
                    contentDescription = attachment.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(28.dp).clip(RoundedCornerShape(6.dp)),
                )
                Spacer(Modifier.width(6.dp))
            } else {
                Text(if (attachment.isImage) "🖼️" else "📄", fontSize = 14.sp)
                Spacer(Modifier.width(6.dp))
            }
            Column {
                Text(
                    attachment.name,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    if (attachment.isImage) "Vision Ready" else "${(attachment.sizeBytes / 1024).coerceAtLeast(1)} KB",
                    fontSize = 9.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(6.dp))
            Icon(
                Icons.Filled.Close,
                contentDescription = "Remove attachment",
                modifier = Modifier.size(16.dp).clickable { onRemove() },
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EmptyStateV3(
    state: ChatViewModel.UiState,
    onSelectStarter: (String) -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            "COMMAND DECK READY",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.2.sp,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            state.activeModel?.name ?: "OmniLLM Hybrid Engine",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Attach images, PDFs, or code below · Toggle Deep Web for cited live answers · Switch to Arena or Studio anytime.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(18.dp))
        val starters = listOf(
            "🎮 Create a self-contained Neon Brick Breaker game in HTML5" to "Interactive HTML5 Game",
            "💻 Explain Android Compose StateFlow concurrency best practices" to "Architecture Deep Dive",
            "🧠 Compare Local Quantized GGUF vs Cloud Reasoning models" to "Hybrid AI Analysis",
        )
        starters.forEach { (prompt, subtitle) ->
            Surface(
                onClick = { onSelectStarter(prompt) },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            ) {
                Row(
                    Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(width = 3.dp, height = 28.dp)
                            .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(2.dp))
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(prompt, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(subtitle, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TimelineSpineEntry(
    message: ChatViewModel.Message,
    onRetry: (Long) -> Unit,
    onStop: () -> Unit,
    onCopy: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onEdit: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenInForge: (String) -> Unit = {},
) {
    val isUser = message.role == "user"
    val railColor = when {
        message.isError -> OmniPalette.danger
        isUser -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.secondary
    }

    Column(
        Modifier
            .fillMaxWidth()
            .then(
                if (isUser) {
                    Modifier
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                } else {
                    Modifier.padding(vertical = 4.dp)
                }
            )
            .combinedClickable(onClick = {}, onLongClick = { onCopy(message.content) }),
    ) {
        Column(Modifier.fillMaxWidth()) {
            // Subtle Header Label + Actions
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (isUser) "You" else (message.modelName ?: "OmniLLM"),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (message.isError) OmniPalette.danger else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (!isUser && message.tokensPerSec > 0.0) {
                    Text(
                        String.format(Locale.US, "%.1f tok/s", message.tokensPerSec),
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                    Spacer(Modifier.width(8.dp))
                }
                if (isUser) {
                    if (message.branches.size > 1) {
                        Text(
                            "${message.branchIndex + 1}/${message.branches.size}",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                    }
                    ActionIcon(Icons.Filled.ContentCopy, "Copy", MaterialTheme.colorScheme.onSurfaceVariant) { onCopy(message.content) }
                    ActionIcon(Icons.Filled.Edit, "Edit & Resend", MaterialTheme.colorScheme.primary, onEdit)
                } else if (message.streaming) {
                    ActionIcon(Icons.Filled.Stop, "Stop", OmniPalette.danger, onStop)
                } else {
                    ActionIcon(Icons.AutoMirrored.Filled.VolumeUp, "Read Aloud", MaterialTheme.colorScheme.primary) { onSpeak(message.content) }
                    ActionIcon(Icons.Filled.Refresh, "Retry", MaterialTheme.colorScheme.secondary) { onRetry(message.id) }
                    ActionIcon(Icons.Filled.ContentCopy, "Copy Markdown", MaterialTheme.colorScheme.primary) { onCopy(message.content) }
                }
            }

            Spacer(Modifier.height(4.dp))

            // Attached files / images on user turn
            if (message.attachments.isNotEmpty()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    message.attachments.forEach { att ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Text(
                                (if (att.isImage) "🖼️ " else "📄 ") + att.name,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            // Collapsible Thought Process
            if (message.thinking.isNotBlank()) {
                var expanded by remember { mutableStateOf(false) }
                Surface(
                    onClick = { expanded = !expanded },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                ) {
                    Column(Modifier.padding(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("🧠 Reasoning trace", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.secondary)
                            Text(if (expanded) "Hide" else "Show", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (expanded) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                message.thinking.trim(),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            if (message.content.isEmpty() && message.streaming) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(8.dp))
                    Text("Streaming response...", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                // Split markdown text & ```code``` blocks into dedicated Obsidian Code Decks
                RichTimelineBody(
                    content = message.content,
                    isError = message.isError,
                    streaming = message.streaming,
                    onCopyCode = onCopy,
                    onOpenUrl = onOpenUrl,
                    onOpenInForge = onOpenInForge,
                )
            }

            // Web Search Citations (Warm Copper pills)
            if (message.citations.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    message.citations.forEach { cite ->
                        Surface(
                            onClick = { onOpenUrl(cite.url) },
                            shape = RoundedCornerShape(8.dp),
                            color = OmniPalette.copper.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, OmniPalette.copper.copy(alpha = 0.4f)),
                        ) {
                            Text(
                                "🌐 ${cite.title.take(28)}",
                                fontSize = 10.sp,
                                color = OmniPalette.copper,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            message.footer?.let { footer ->
                var showStats by remember { mutableStateOf(false) }
                val words = remember(message.content) { message.content.trim().split(Regex("\\s+")).count { it.isNotEmpty() } }
                val estTokens = remember(message.content) { (message.content.length / 3.6).toInt() }
                Spacer(Modifier.height(4.dp))
                Text(
                    if (showStats) "$footer · $words words · ~$estTokens tokens" else footer,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable { showStats = !showStats },
                )
            }
        }
    }
}

private sealed interface Segment {
    data class Prose(val text: String) : Segment
    data class Code(val lang: String, val code: String) : Segment
}

@Composable
private fun RichTimelineBody(
    content: String,
    isError: Boolean,
    streaming: Boolean,
    onCopyCode: (String) -> Unit,
    onOpenUrl: (String) -> Unit = {},
    onOpenInForge: (String) -> Unit = {},
) {
    val segments = remember(content) {
        val list = mutableListOf<Segment>()
        var idx = 0
        while (idx < content.length) {
            val open = content.indexOf("```", idx)
            if (open == -1) {
                val tail = content.substring(idx).trim()
                if (tail.isNotEmpty()) list += Segment.Prose(tail)
                break
            }
            if (open > idx) {
                val before = content.substring(idx, open).trim()
                if (before.isNotEmpty()) list += Segment.Prose(before)
            }
            val close = content.indexOf("```", open + 3)
            if (close == -1) {
                val rest = content.substring(open + 3)
                val firstLine = rest.substringBefore("\n", "").trim()
                val body = if (rest.contains("\n")) rest.substringAfter("\n") else rest
                list += Segment.Code(firstLine.ifEmpty { "code" }, body)
                break
            } else {
                val inside = content.substring(open + 3, close)
                val firstLine = inside.substringBefore("\n", "").trim()
                val body = if (inside.contains("\n")) inside.substringAfter("\n") else inside
                list += Segment.Code(firstLine.ifEmpty { "code" }, body.trimEnd())
                idx = close + 3
            }
        }
        if (list.isEmpty()) list += Segment.Prose(content)
        list
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        segments.forEach { seg ->
            when (seg) {
                is Segment.Prose -> FormattedText(
                    text = if (streaming && seg == segments.last()) "${seg.text} ▍" else seg.text,
                    color = if (isError) OmniPalette.danger else MaterialTheme.colorScheme.onBackground,
                    onOpenUrl = onOpenUrl,
                )
                is Segment.Code -> {
                    var showArtifact by remember { mutableStateOf(false) }
                    var showRawCode by remember { mutableStateOf(false) }
                    var wrapCode by remember { mutableStateOf(false) }
                    val isHtml = seg.lang.equals("html", true) ||
                        seg.code.contains("<!doctype html", true) ||
                        seg.code.contains("<html", true)
                    if (isHtml && !streaming && !showRawCode) {
                        Surface(
                            onClick = { showArtifact = true },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(
                                        Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text("⚡", fontSize = 15.sp)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text("Interactive HTML App", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                        Text("Tap to run live preview", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        "Forge",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.clickable { onOpenInForge(seg.code) },
                                    )
                                    Text(
                                        "Code",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.clickable { showRawCode = true },
                                    )
                                    Text("Open ›", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    } else {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF0A0E16),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    seg.lang.uppercase(),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (isHtml && !streaming) {
                                        Row(
                                            Modifier.clickable { showArtifact = true },
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                                            Text("RUN LIVE", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    Text(
                                        if (wrapCode) "Scroll" else "Wrap",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.clickable { wrapCode = !wrapCode },
                                    )
                                    Row(
                                        Modifier.clickable { onCopyCode(seg.code) },
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text("Copy", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            val highlighted = remember(seg.code) { highlightCode(seg.code) }
                            Text(
                                highlighted,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (wrapCode) Modifier else Modifier.horizontalScroll(rememberScrollState()))
                                    .padding(10.dp),
                            )
                        }
                    }
                    }
                    if (showArtifact) {
                        ArtifactPreviewDialog(html = seg.code, onDismiss = { showArtifact = false })
                    }
                }
            }
        }
    }
}

@Composable
private fun ContextMeter(state: ChatViewModel.UiState) {
    val fraction = state.contextFraction
    val color: Color = when {
        fraction > 0.9f -> OmniPalette.danger
        fraction > 0.7f -> OmniPalette.copper
        else -> MaterialTheme.colorScheme.primary
    }
    Column(Modifier.fillMaxWidth()) {
        if (state.contextLimit > 0) {
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = color,
            )
        }
    }
}

private val CODE_KEYWORDS = setOf(
    "fun", "val", "var", "if", "else", "for", "while", "return", "class", "object", "interface",
    "import", "package", "when", "true", "false", "null", "def", "async", "await", "function",
    "const", "let", "export", "from", "try", "catch", "throw", "new", "this", "public", "private"
)

private fun highlightCode(code: String): androidx.compose.ui.text.AnnotatedString {
    val base = Color(0xFFDBE6FF)
    val kwColor = Color(0xFF7DD3FC)
    val strColor = Color(0xFF86EFAC)
    val cmtColor = Color(0xFF64748B)
    return buildAnnotatedString {
        var i = 0
        val n = code.length
        while (i < n) {
            if (code.startsWith("//", i) || (code[i] == '#' && (i == 0 || code[i - 1] == '\n'))) {
                val end = code.indexOf('\n', i).let { if (it == -1) n else it }
                withStyle(SpanStyle(color = cmtColor)) { append(code.substring(i, end)) }
                i = end
                continue
            }
            if (code[i] == '"' || code[i] == '\'') {
                val q = code[i]
                var end = i + 1
                while (end < n && code[end] != q && code[end] != '\n') {
                    if (code[end] == '\\' && end + 1 < n) end++
                    end++
                }
                if (end < n && code[end] == q) end++
                withStyle(SpanStyle(color = strColor)) { append(code.substring(i, end)) }
                i = end
                continue
            }
            if (code[i].isLetter() || code[i] == '_') {
                var end = i + 1
                while (end < n && (code[end].isLetterOrDigit() || code[end] == '_')) end++
                val word = code.substring(i, end)
                withStyle(SpanStyle(color = if (word in CODE_KEYWORDS) kwColor else base)) { append(word) }
                i = end
                continue
            }
            withStyle(SpanStyle(color = base)) { append(code[i]) }
            i++
        }
    }
}

@Composable
private fun FormattedText(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    onOpenUrl: ((String) -> Unit)? = null,
) {
    val inlineCodeColor = MaterialTheme.colorScheme.primary
    val inlineCodeBg = MaterialTheme.colorScheme.surfaceVariant
    val mathColor = OmniPalette.copper
    val blocks = remember(text) { MarkdownParser.parse(text) }

    var confirmUrl by remember { mutableStateOf<String?>(null) }
    if (confirmUrl != null) {
        AlertDialog(
            onDismissRequest = { confirmUrl = null },
            title = { Text("Open External Link?") },
            text = { Text("Do you want to open this link in your browser?\n\n${confirmUrl}") },
            confirmButton = {
                TextButton(onClick = {
                    val target = confirmUrl
                    confirmUrl = null
                    if (target != null) onOpenUrl?.invoke(target)
                }) { Text("Open") }
            },
            dismissButton = {
                TextButton(onClick = { confirmUrl = null }) { Text("Cancel") }
            }
        )
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        blocks.forEach { block ->
            when (block) {
                is MarkdownBlock.Heading -> {
                    val fontSize = when (block.level) {
                        1 -> 20.sp
                        2 -> 17.sp
                        3 -> 15.sp
                        else -> 14.sp
                    }
                    Text(
                        text = block.text,
                        fontSize = fontSize,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
                    )
                }
                is MarkdownBlock.Blockquote -> {
                    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                        Box(Modifier.width(3.dp).height(24.dp).background(MaterialTheme.colorScheme.secondary))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = block.text,
                            style = MaterialTheme.typography.bodyMedium,
                            fontStyle = FontStyle.Italic,
                            color = color.copy(alpha = 0.85f),
                        )
                    }
                }
                is MarkdownBlock.BulletItem -> {
                    Row(Modifier.fillMaxWidth().padding(start = 4.dp, top = 2.dp)) {
                        Text("• ", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(4.dp))
                        RenderInlineSpans(block.text, color, inlineCodeColor, inlineCodeBg, mathColor) { confirmUrl = it }
                    }
                }
                is MarkdownBlock.NumberedItem -> {
                    Row(Modifier.fillMaxWidth().padding(start = 4.dp, top = 2.dp)) {
                        Text("${block.number}. ", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(4.dp))
                        RenderInlineSpans(block.text, color, inlineCodeColor, inlineCodeBg, mathColor) { confirmUrl = it }
                    }
                }
                is MarkdownBlock.DisplayMath -> {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, OmniPalette.copper.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    ) {
                        Text(
                            text = block.math,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = OmniPalette.copper,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
                is MarkdownBlock.Table -> {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        // Header
                        Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(6.dp)) {
                            block.headers.forEach { h ->
                                Text(h, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                            }
                        }
                        // Rows
                        block.rows.forEachIndexed { rIdx, row ->
                            Row(Modifier.fillMaxWidth().background(if (rIdx % 2 == 0) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)).padding(6.dp)) {
                                row.forEach { cell ->
                                    Text(cell, fontSize = 11.sp, color = color, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
                is MarkdownBlock.Paragraph -> {
                    RenderInlineSpans(block.text, color, inlineCodeColor, inlineCodeBg, mathColor) { confirmUrl = it }
                }
                is MarkdownBlock.CodeBlock -> {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF0A0E16),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                    ) {
                        Text(
                            block.code,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.5.sp,
                            color = Color(0xFFDBE6FF),
                            modifier = Modifier.padding(8.dp).horizontalScroll(rememberScrollState())
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RenderInlineSpans(
    text: String,
    color: Color,
    codeColor: Color,
    codeBg: Color,
    mathColor: Color,
    onLinkClick: (String) -> Unit,
) {
    val inlines = remember(text) { MarkdownParser.parseInlines(text) }
    val annotated = remember(inlines, color, codeColor, codeBg, mathColor) {
        buildAnnotatedString {
            inlines.forEach { span ->
                when (span) {
                    is InlineSpan.Plain -> append(span.text)
                    is InlineSpan.Bold -> withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(span.text) }
                    is InlineSpan.Italic -> withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(span.text) }
                    is InlineSpan.Code -> withStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = codeBg, color = codeColor, fontSize = 12.sp)) { append(" ${span.text} ") }
                    is InlineSpan.Math -> withStyle(SpanStyle(fontFamily = FontFamily.Monospace, color = mathColor, fontWeight = FontWeight.SemiBold)) { append(span.text) }
                    is InlineSpan.Link -> {
                        pushLink(
                            androidx.compose.ui.text.LinkAnnotation.Url(
                                url = span.url,
                                styles = androidx.compose.ui.text.TextLinkStyles(
                                    style = SpanStyle(
                                        color = codeColor,
                                        textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline,
                                    )
                                ),
                                linkInteractionListener = { onLinkClick(span.url) },
                            )
                        )
                        append(span.text)
                        pop()
                    }
                }
            }
        }
    }
    Text(
        text = annotated,
        style = MaterialTheme.typography.bodyMedium.copy(color = color, lineHeight = 21.sp),
    )
}

@Composable
private fun ActionIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    IconButton(onClick = onClick, modifier = Modifier.size(26.dp)) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(14.dp))
    }
}

@Composable
fun ArtifactPreviewDialog(
    html: String,
    onDismiss: () -> Unit,
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(540.dp),
        ) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⚡", fontSize = 16.sp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Live Artifact Runner",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Text("✕", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(Color(0xFF0A0E16))
                ) {
                    val webViewHolder = remember { mutableStateOf<android.webkit.WebView?>(null) }
                    DisposableEffect(Unit) {
                        onDispose {
                            webViewHolder.value?.let { wv ->
                                (wv.parent as? android.view.ViewGroup)?.removeView(wv)
                                wv.destroy()
                            }
                            webViewHolder.value = null
                        }
                    }
                    androidx.compose.ui.viewinterop.AndroidView(
                        factory = { ctx ->
                            android.webkit.WebView(ctx).apply {
                                webViewHolder.value = this
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.allowFileAccess = false
                                settings.allowContentAccess = false
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                loadDataWithBaseURL("https://local.artifact", html, "text/html", "UTF-8", null)
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}
