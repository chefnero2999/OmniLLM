package com.omni.llm.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.omni.llm.ui.theme.ACCENT_OPTIONS
import com.omni.llm.ui.theme.FONT_OPTIONS
import com.omni.llm.ui.theme.OmniPalette
import kotlinx.coroutines.launch
import com.omni.llm.util.Formatters
import java.util.Locale
import kotlin.math.roundToInt

private data class ChangelogEntry(
    val version: String,
    val title: String,
    val date: String,
    val badge: String,
    val notes: List<String>,
)

private val BUILD_CHANGELOGS = listOf(
    ChangelogEntry(
        version = "v4.2.0",
        title = "Chat & Forge Realignment, Crimson Rose Default, & Global Typography",
        date = "2026-12-07",
        badge = "LATEST",
        notes = listOf(
            "Renamed Workspace to Chat and Core to Settings, with Web Search, Concise Mode, and Context Reading enabled by default.",
            "Moved Arena Duel and AI Studio directly into the Forge tab, removed Image Fleet and floating starter chips, and added one-tap Copy Files.",
            "Removed the 'Needs an account' section from Model Picker.",
            "Simplified Typography to System (default), Bold Display, Clean Sans, Studio Medium, and Editorial Serif enforced app-wide.",
            "Set Crimson Rose as the default accent color, removed Midnight theme mode, and polished Privacy & Honesty wording and alignment.",
        ),
    ),
    ChangelogEntry(
        version = "v4.1.0",
        title = "Inline /imagine, Favorite Models, Scroll Pill & Custom Endpoint",
        date = "2026-12-06",
        badge = "PREVIOUS",
        notes = listOf(
            "Added inline /imagine <prompt> command in Chat to generate Flux images directly in your thread.",
            "Added Favorite / Star Models in ModelPicker pinning your top models to the top.",
            "Added Floating '↓ Latest' Scroll-to-Bottom pill in Chat when scrolled up.",
            "Added Custom OpenAI-Compatible Endpoint (LAN / Ollama) configuration in Settings.",
        ),
    ),
    ChangelogEntry(
        version = "v4.0.1",
        title = "Edge-to-Edge UI, Slash Commands, Token Batching & Forge Templates",
        date = "2026-12-05",
        badge = "PREVIOUS",
        notes = listOf(
            "Enabled Edge-to-Edge full-screen rendering across Android system bars.",
            "Added '/' slash command prompt templates (/summarize, /fix, /explain, /translate) in Chat.",
            "Added 45ms streaming token batching in ChatViewModel for 60fps scroll smoothness.",
            "Added pulsing streaming cursor (▍), code block Wrap/Scroll toggle, and tap-to-reveal message stats.",
            "Replaced deprecated ClickableText with Compose LinkAnnotation.Url.",
            "Added 1-tap Forge starter templates and Vault cache cleaner.",
        ),
    ),
    ChangelogEntry(
        version = "v3.8.0",
        title = "Cloud-First Onboarding, Tools Sheet, 11 Fonts & Live Cloud Ping",
        date = "2026-12-03",
        badge = "PREVIOUS",
        notes = listOf(
            "Revamped first-launch onboarding with smooth animations, Cloud-First defaults, and fixed the cloud toggle bug.",
            "Added live Keyless Cloud provider ping (OVH, LLM7, Pollinations) in the Model Picker.",
            "Replaced cluttered composer pills with a clean '+' Tools Bottom Sheet and live Deep Research status indicator.",
            "Removed 'Obsidian' theme naming in favor of Midnight Dark, expanded to 11 app-wide fonts and 11 theme accents.",
            "Wired real Export (JSON/Markdown), AES-256-GCM Encrypted Backup, and GitHub Update Checker in Settings.",
        ),
    ),
    ChangelogEntry(
        version = "v3.7.0",
        title = "Auto Routing & Forge Jump",
        date = "2026-12-02",
        badge = "PREVIOUS",
        notes = listOf(
            "Added Smart Auto (Best) model routing in the Conversations Drawer.",
            "Added 1-tap 'Forge' jump on HTML Artifact cards to refine apps in the Forge simulator.",
        ),
    ),
    ChangelogEntry(
        version = "v3.6.0",
        title = "Artifact Cards, Syntax Highlighting & Polish",
        date = "2026-12-02",
        badge = "PREVIOUS",
        notes = listOf(
            "Added Claude-style compact Artifact Cards for interactive HTML/JS previews with a raw code toggle.",
            "Added lightweight syntax highlighting for Kotlin, Python, JS, and HTML code blocks.",
            "Updated documentation and release metadata for v3.6.0.",
        ),
    ),
    ChangelogEntry(
        version = "v3.5.0",
        title = "Minimalist Workspace UI, Conversations Drawer & Personas",
        date = "2026-12-01",
        badge = "PREVIOUS",
        notes = listOf(
            "Added top-left Conversations Drawer (☰) with swipe-to-open, per-model isolated threads, Pin/Rename/Duplicate/Delete, and global search.",
            "Added Personas quick-switcher (Default, Coder, Tutor, Creative) inside the drawer.",
            "Redesigned Chat UI with clean Claude/ChatGPT-style bubbles, borderless top bar, and streamlined floating composer.",
            "Added 1-tap follow-up chips and one-tap thread compression.",
            "Upgraded onboarding to a 3-screen skippable flow and added model deletion & reset confirmations.",
        ),
    ),
    ChangelogEntry(
        version = "v3.4.0",
        title = "Native Markdown AST, Thread Management, Edit Branching & Security Hardening",
        date = "2026-11-30",
        badge = "PREVIOUS",
        notes = listOf(
            "Native Jetpack Compose Markdown & Math AST rendering for headings, lists, tables, and math decks.",
            "Thread lifecycle management: pin to top, rename, duplicate, and disk-wide global search.",
            "Message turn branching: edit previous prompts while retaining alternate versions and navigation.",
            "Resilient streaming recovery preserving partial answers with instant retry on connection drops.",
            "Hardened agent URL fetching with comprehensive SSRF protection and 3 MB streaming ceiling.",
            "Network security config enforcing strict HTTPS and port 443 application-wide.",
            "In-app network transparency viewer and prefilled GitHub bug reporting.",
            "Passphrase-protected AES-256-GCM encrypted backup and restore.",
        ),
    ),
    ChangelogEntry(
        version = "v3.3.1",
        title = "POSIX Zip Export, Resilient Agent Checkpoints & UX Polish",
        date = "2026-11-29",
        badge = "PREVIOUS",
        notes = listOf(
            "Standardized Project ZIP archives to POSIX-compliant paths with buffered I/O streams and validation.",
            "Added + New Project pill in Forge Workbench and fixed checkpoint resumption without re-typing prompt.",
            "Added full SelectionContainer text selection across Arena Duel, AI Studio, and Forge activity logs.",
            "Added 1-tap Copy Log in Forge and 1-tap Copy File in the project file inspector.",
            "Added 1-tap Clipboard Paste & Clear in Vault GGUF URL dialog with automatic whitespace trimming.",
        ),
    ),
    ChangelogEntry(
        version = "v3.3.0",
        title = "Self-Healing Forge, Quick New Chat & Release Optimization",
        date = "2026-11-28",
        badge = "PREVIOUS",
        notes = listOf(
            "Added 1-tap Self-Healing Console Auto-Fix in Forge Simulator when JS runtime errors occur.",
            "Added Quick '+ New' Workspace thread reset pill and cleaner Compose deprecation-free builds.",
            "Bumped app versionCode to 33 (v3.3.0) with R8-shrunk signed Release APK.",
        ),
    ),
    ChangelogEntry(
        version = "v3.2",
        title = "Unified Obsidian/Frost V3, 200K Window & Core Customization",
        date = "2026-11-26",
        badge = "PREVIOUS",
        notes = listOf(
            "Carried the V3 Telemetry Capsule & Timeline aesthetic cleanly across Vault (Models), Forge (Build), and Core (Settings).",
            "Fixed Light Mode contrast across all surfaces + added live Accent Color & Typography Font Pickers.",
            "Fixed Unrestricted Mode DataStore persistence so it stays enabled across reloads.",
            "Expanded Context Length & Max Answer Length up to 200,000 tokens with live RAM/limit warnings past 8,000 tokens.",
            "Redesigned About & Credits for chefnero2999 and introduced this Changelog viewer.",
        ),
    ),
    ChangelogEntry(
        version = "v3.1",
        title = "Obsidian Volt V3 Workspace & Multimodal Upload Engine",
        date = "2026-11-26",
        badge = "MAJOR",
        notes = listOf(
            "Fixed persistent cloud-mode 'No model is loaded' post-generation error in ChatViewModel.",
            "Replaced generic chat bubbles with a Vertical Timeline Spine, Obsidian Code Deck cards, and ▶ RUN LIVE artifacts.",
            "Added Image/Vision uploads (auto-routed to Qwen3-VL) + PDF/Document text extraction + Live Deep Web Search citations.",
            "Added Android TextToSpeech Read Aloud, Edit & Resend, and live Arena/Studio execution.",
        ),
    ),
    ChangelogEntry(
        version = "v2.0",
        title = "Autonomous Forge, Live Voice & Multi-Image Fleet",
        date = "2026-11-23",
        badge = "ENGINE",
        notes = listOf(
            "Added multi-model keyless image generator (Flux, Turbo, Sana, Realism, Anime, 3D) with persistence.",
            "Wired SpeechRecognizer live voice overlay and fixed idle WakeLock battery drain in LlmService.",
        ),
    ),
    ChangelogEntry(
        version = "v1.0",
        title = "OmniLLM Hybrid Foundation",
        date = "2026-11-18",
        badge = "BASE",
        notes = listOf(
            "Built isolated :llm inference service over llama.cpp (arm64-v8a SIMD + Vulkan) with keyless cloud router.",
        ),
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: SettingsViewModel.UiState,
    onContextLength: (Int) -> Unit,
    onGpuLayers: (Int) -> Unit,
    onThreads: (Int) -> Unit,
    onBatchSize: (Int) -> Unit,
    onMmap: (Boolean) -> Unit,
    onMlock: (Boolean) -> Unit,
    onFlashAttention: (Boolean) -> Unit,
    onQ8Kv: (Boolean) -> Unit,
    onSpeculativeEnabled: (Boolean) -> Unit,
    onDraftModel: (String?) -> Unit,
    onDraftTokens: (Int) -> Unit,
    onTemperature: (Float) -> Unit,
    onTopP: (Float) -> Unit,
    onMaxTokens: (Int) -> Unit,
    onSystemPrompt: (String) -> Unit,
    onCloudEnabled: (Boolean) -> Unit,
    onAutoSwitchModels: (Boolean) -> Unit,
    onUnrestrictedMode: (Boolean) -> Unit,
    onThemeMode: (String) -> Unit = {},
    onAccentColor: (String) -> Unit = {},
    onFontFamily: (String) -> Unit = {},
    onApplyDefaults: () -> Unit,
    onPanic: () -> Unit,
    onClearCrashLog: () -> Unit,
    onDismissNotice: () -> Unit,
) {
    // 0 = Controls, 1 = Changelog, 2 = Credits
    var subTab by remember { mutableStateOf(0) }
    var advanced by remember { mutableStateOf(false) }
    var confirmPanic by remember { mutableStateOf(false) }
    var confirmGpu by remember { mutableStateOf(false) }
    var confirmResetDefaultsStep by remember { mutableStateOf(0) }
    var confirmClearAllStep by remember { mutableStateOf(0) }
    var promptEditing by remember { mutableStateOf(false) }
    var promptDraft by remember { mutableStateOf(state.settings.systemPrompt) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("CORE CONFIGURATION", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Engine, Appearance, Changelogs & Attribution", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuickModePill("⚙️ Controls", active = subTab == 0, tint = MaterialTheme.colorScheme.primary, onClick = { subTab = 0 })
                    QuickModePill("🛡️ Privacy & Honesty", active = subTab == 3, tint = OmniPalette.ok, onClick = { subTab = 3 })
                    QuickModePill("🐞 Report / Feedback", active = subTab == 4, tint = OmniPalette.danger, onClick = { subTab = 4 })
                    QuickModePill("📜 Changelog", active = subTab == 1, tint = MaterialTheme.colorScheme.secondary, onClick = { subTab = 1 })
                    QuickModePill("✨ About & Credits", active = subTab == 2, tint = OmniPalette.copper, onClick = { subTab = 2 })
                }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (subTab) {
                1 -> ChangelogPane()
                2 -> CreditsPane()
                3 -> PrivacyPane()
                4 -> BugReportPane(context = LocalContext.current)
                else -> {
                    state.settings.pendingCrashNotice?.let { notice ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = OmniPalette.danger.copy(alpha = 0.14f)),
                            border = BorderStroke(1.dp, OmniPalette.danger.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text("Crash recovered", fontWeight = FontWeight.Bold, color = OmniPalette.danger)
                                Text(notice, style = MaterialTheme.typography.bodySmall)
                                TextButton(onClick = onDismissNotice) { Text("Got it") }
                            }
                        }
                    }

                    if (state.needsReload) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = OmniPalette.copper.copy(alpha = 0.14f)),
                            border = BorderStroke(1.dp, OmniPalette.copper.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text("Reload required", fontWeight = FontWeight.Bold, color = OmniPalette.copper)
                                Text(
                                    "Engine parameters apply on next model load in the Vault tab.",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }

                    // Appearance: Theme + Accent + Font Picker
                    SectionCard("Appearance & Typography") {
                        Text("Theme Mode", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("system" to "System", "light" to "Frost Light").forEach { (mode, label) ->
                                val selected = state.themeMode == mode
                                if (selected) {
                                    Button(onClick = { onThemeMode(mode) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                                        Text(label, fontSize = 11.sp, maxLines = 1)
                                    }
                                } else {
                                    OutlinedButton(onClick = { onThemeMode(mode) }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                                        Text(label, fontSize = 11.sp, maxLines = 1)
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                        Text("Accent Color", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ACCENT_OPTIONS.forEach { opt ->
                                val selected = state.accentColor == opt.id
                                val swatch = opt.darkPrimary
                                Surface(
                                    onClick = { onAccentColor(opt.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) swatch else MaterialTheme.colorScheme.outline),
                                ) {
                                    Row(
                                        Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            Modifier
                                                .size(14.dp)
                                                .clip(CircleShape)
                                                .background(swatch)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(opt.label, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                        Text("Font Family", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FONT_OPTIONS.forEach { (id, label) ->
                                val selected = state.fontFamily == id
                                val previewFamily = com.omni.llm.ui.theme.fontFamilyFor(id)
                                Surface(
                                    onClick = { onFontFamily(id) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                                ) {
                                    Text(
                                        label,
                                        fontFamily = previewFamily,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Device
                    SectionCard("Device Hardware") {
                        InfoRow("Model", state.profile.model)
                        InfoRow("RAM", String.format(Locale.US, "%.1f GB total · %.1f GB free", state.profile.totalRamGb, state.profile.availRamGb))
                        InfoRow("Cores", "${state.profile.cores} (${state.profile.performanceCores} performance)")
                        InfoRow("Thermals", containerThermalLabel(state))
                        InfoRow("GPU (Vulkan)", if (state.gpuAvailable) "Available" else "Not compiled")
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { confirmResetDefaultsStep = 1 }, shape = RoundedCornerShape(10.dp)) {
                                Text("Reset to defaults")
                            }
                            OutlinedButton(
                                onClick = { confirmClearAllStep = 1 },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = OmniPalette.danger)
                            ) {
                                Text("Clear all app data")
                            }
                        }
                    }

                    // Routing, Modes & Token Limits (up to 200,000!)
                    SectionCard("Inference & Token Limits") {
                        SwitchRow(
                            title = "Cloud fallback",
                            description = "Keyless cloud models (DeepSeek, Qwen3-VL, GPT-OSS) active when no local GGUF is loaded.",
                            checked = state.settings.cloudFallbackEnabled,
                            onChange = onCloudEnabled,
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        SwitchRow(
                            title = "Auto-switch models",
                            description = "Automatically rotates to another free model if rate-limited.",
                            checked = state.settings.autoSwitchModels,
                            onChange = onAutoSwitchModels,
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        SwitchRow(
                            title = "Unrestricted mode",
                            description = "Unlocked by default. Uses unfiltered system prompt and prioritizes uncensored local models. Persisted cleanly.",
                            checked = state.settings.unrestrictedMode,
                            onChange = onUnrestrictedMode,
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                        SliderRow(
                            title = "Temperature",
                            description = "Higher = more creative, lower = more deterministic.",
                            value = state.settings.temperature,
                            valueRange = 0f..1.5f,
                            steps = 14,
                            label = Formatters.compact(state.settings.temperature),
                            onChange = onTemperature,
                        )
                        SliderRow(
                            title = "Top-P",
                            description = "Nucleus sampling cutoff (default 0.9).",
                            value = state.settings.topP,
                            valueRange = 0.1f..1f,
                            steps = 8,
                            label = Formatters.compact(state.settings.topP),
                            onChange = onTopP,
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                        // Max Answer Length up to 200,000
                        SliderRow(
                            title = "Max answer length",
                            description = "Output token cap per response (up to 200,000).",
                            value = state.settings.maxTokens.toFloat(),
                            valueRange = 256f..200_000f,
                            steps = 0,
                            label = "${state.settings.maxTokens} tokens",
                            onChange = { onMaxTokens(((it / 256f).roundToInt() * 256).coerceIn(256, 200_000)) },
                        )
                        TokenPresetRow(
                            presets = listOf(1024 to "1K", 4096 to "4K", 8000 to "8K", 32000 to "32K", 128000 to "128K", 200000 to "200K"),
                            current = state.settings.maxTokens,
                            onSelect = onMaxTokens,
                        )
                        if (state.settings.maxTokens > 8_000) {
                            TokenWarningBanner("Max answer length is ${state.settings.maxTokens} (> 8,000 tokens). Some free cloud providers enforce lower output caps or may take longer to finish.")
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                        // Context Length up to 200,000
                        SliderRow(
                            title = "Context length",
                            description = "Total prompt + answer window (up to 200,000 tokens). Estimated local KV: ${Formatters.bytes(state.kvEstimateBytes)}.",
                            value = state.settings.contextLength.toFloat(),
                            valueRange = 512f..200_000f,
                            steps = 0,
                            label = "${state.settings.contextLength} tok",
                            onChange = { onContextLength(((it / 512f).roundToInt() * 512).coerceIn(512, 200_000)) },
                        )
                        TokenPresetRow(
                            presets = listOf(2048 to "2K", 4096 to "4K", 8000 to "8K", 32000 to "32K", 128000 to "128K", 200000 to "200K"),
                            current = state.settings.contextLength,
                            onSelect = onContextLength,
                        )
                        if (state.settings.contextLength > 8_000) {
                            TokenWarningBanner("Context length is ${state.settings.contextLength} (> 8,000 tokens). Recommended for long cloud models (DeepSeek V4.1 1M / Gemini); high values on local GGUF can trigger Android OOM kills.")
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("System prompt", fontWeight = FontWeight.Medium)
                                Text(
                                    state.settings.systemPrompt.take(90) + if (state.settings.systemPrompt.length > 90) "…" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TextButton(onClick = { promptDraft = state.settings.systemPrompt; promptEditing = true }) {
                                Text("Edit")
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { advanced = !advanced },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(if (advanced) "Hide Engine Danger Zone" else "Engine Tuning (Danger Zone)")
                        Icon(if (advanced) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null)
                    }

                    AnimatedVisibility(visible = advanced) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SectionCard("Memory & KV Cache") {
                                SwitchRow(
                                    title = "Memory-map the model (mmap)",
                                    description = "Zero-copy file-backed weights. Keeps OOM killer away.",
                                    checked = state.settings.useMmap,
                                    onChange = onMmap,
                                )
                                SwitchRow(
                                    title = "Lock model in RAM (mlock)",
                                    description = "Pins weights in RAM. Disable on 4–6 GB devices.",
                                    checked = state.settings.useMlock,
                                    onChange = onMlock,
                                )
                                SwitchRow(
                                    title = "Quantised KV cache (Q8)",
                                    description = "Halves KV cache RAM when Flash Attention is active.",
                                    checked = state.settings.q8KvCache,
                                    onChange = onQ8Kv,
                                )
                            }

                            SectionCard("Speculative Decoding") {
                                SwitchRow(
                                    title = "Use a draft model",
                                    description = "Small draft model proposes tokens for faster verification.",
                                    checked = state.settings.speculativeEnabled,
                                    onChange = onSpeculativeEnabled,
                                )
                                if (state.settings.speculativeEnabled) {
                                    val chosen = state.settings.draftModelId
                                    if (state.draftCandidates.isEmpty()) {
                                        Text("Download a smaller GGUF in Vault first.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    } else {
                                        state.draftCandidates.forEach { entry ->
                                            val selected = entry.id == chosen
                                            Row(
                                                Modifier.fillMaxWidth().clickable { onDraftModel(if (selected) null else entry.id) },
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                RadioButton(selected = selected, onClick = { onDraftModel(if (selected) null else entry.id) })
                                                Column(Modifier.weight(1f)) {
                                                    Text(entry.name, fontSize = 13.sp)
                                                    Text("${entry.quantization} · ${Formatters.bytes(entry.fileSizeBytes)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }
                                    }
                                    SliderRow(
                                        title = "Draft tokens per pass",
                                        description = "Candidates proposed per verification pass.",
                                        value = state.settings.draftTokens.toFloat(),
                                        valueRange = 2f..8f,
                                        steps = 5,
                                        label = "${state.settings.draftTokens} tokens",
                                        onChange = { onDraftTokens(it.roundToInt()) },
                                    )
                                }
                            }

                            SectionCard("Hardware Acceleration") {
                                SliderRow(
                                    title = "GPU offload layers",
                                    description = if (!state.gpuAvailable) "Vulkan backend unavailable on this runtime; CPU mode enforced." else "Vulkan GPU layers (increase by 5 safely).",
                                    value = state.settings.gpuLayers.toFloat(),
                                    valueRange = 0f..(state.caps.maxGpuLayers.coerceAtLeast(1)).toFloat(),
                                    steps = ((state.caps.maxGpuLayers.coerceAtLeast(1) / 5) - 1).coerceAtLeast(0),
                                    label = "${state.settings.gpuLayers} / ${state.caps.maxGpuLayers}",
                                    onChange = { raw ->
                                        val snapped = ((raw / 5f).roundToInt() * 5).coerceIn(0, state.caps.maxGpuLayers.coerceAtLeast(0))
                                        if (snapped > 0 && !state.gpuAvailable) confirmGpu = true else onGpuLayers(snapped)
                                    },
                                    enabled = state.gpuAvailable,
                                )
                                SwitchRow(
                                    title = "Flash attention",
                                    description = "Disabled automatically when GPU layers > 0.",
                                    checked = state.settings.flashAttention,
                                    onChange = onFlashAttention,
                                    enabled = state.settings.gpuLayers == 0,
                                )
                                SliderRow(
                                    title = "CPU Threads",
                                    description = "Performance threads for local GGUF generation.",
                                    value = state.settings.threads.toFloat(),
                                    valueRange = 1f..SettingsViewModel.maxSliderThreads(state.profile).toFloat(),
                                    steps = (SettingsViewModel.maxSliderThreads(state.profile) - 2).coerceAtLeast(0),
                                    label = "${state.settings.threads} threads",
                                    onChange = { onThreads(it.roundToInt()) },
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    SettingsViewModel.BATCH_STEPS.forEach { size ->
                                        val selected = state.settings.batchSize == size
                                        Button(
                                            onClick = { onBatchSize(size) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                                contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                        ) { Text(size.toString(), fontSize = 12.sp) }
                                    }
                                }
                            }

                            SectionCard("Diagnostics & Recovery") {
                                Text(state.backendReport, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (state.crashLog.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(state.crashLog, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                                    TextButton(onClick = onClearCrashLog) { Text("Clear crash log") }
                                }
                                Button(
                                    onClick = { confirmPanic = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = OmniPalette.danger, contentColor = Color.White),
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                ) { Text("Panic Reset (CPU Safe Defaults)") }
                            }
                        }
                    }

                    BackupAndUpdateCard(context = LocalContext.current)

                    state.info?.let {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    if (confirmResetDefaultsStep == 1) {
        AlertDialog(
            onDismissRequest = { confirmResetDefaultsStep = 0 },
            title = { Text("Reset to default settings?") },
            text = { Text("Step 1 of 2: This will reset all your inference, context, and UI preferences back to system defaults. Continue?") },
            confirmButton = { TextButton(onClick = { confirmResetDefaultsStep = 2 }) { Text("Next") } },
            dismissButton = { TextButton(onClick = { confirmResetDefaultsStep = 0 }) { Text("Cancel") } },
        )
    } else if (confirmResetDefaultsStep == 2) {
        AlertDialog(
            onDismissRequest = { confirmResetDefaultsStep = 0 },
            title = { Text("Final Confirmation") },
            text = { Text("Step 2 of 2: Are you completely sure you want to revert all settings to defaults?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmResetDefaultsStep = 0
                    onApplyDefaults()
                }) { Text("Confirm Reset") }
            },
            dismissButton = { TextButton(onClick = { confirmResetDefaultsStep = 0 }) { Text("Cancel") } },
        )
    }

    if (confirmClearAllStep == 1) {
        AlertDialog(
            onDismissRequest = { confirmClearAllStep = 0 },
            title = { Text("Clear all app data?") },
            text = { Text("Step 1 of 2: This will delete all cached settings, reset configurations, and purge diagnostic logs. Downloaded models are preserved.") },
            confirmButton = {
                TextButton(
                    onClick = { confirmClearAllStep = 2 },
                    colors = ButtonDefaults.textButtonColors(contentColor = OmniPalette.danger)
                ) { Text("Proceed") }
            },
            dismissButton = { TextButton(onClick = { confirmClearAllStep = 0 }) { Text("Cancel") } },
        )
    } else if (confirmClearAllStep == 2) {
        AlertDialog(
            onDismissRequest = { confirmClearAllStep = 0 },
            title = { Text("Permanently Clear Data?") },
            text = { Text("Step 2 of 2: This action cannot be undone. Are you certain you want to clear all app data?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmClearAllStep = 0
                        onApplyDefaults()
                        onClearCrashLog()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = OmniPalette.danger)
                ) { Text("Clear All Data") }
            },
            dismissButton = { TextButton(onClick = { confirmClearAllStep = 0 }) { Text("Cancel") } },
        )
    }

    if (confirmPanic) {
        AlertDialog(
            onDismissRequest = { confirmPanic = false },
            title = { Text("Unload and reset?") },
            text = { Text("Unloads the model and resets expert settings to CPU-safe defaults. Files on disk are kept.") },
            confirmButton = { TextButton(onClick = { confirmPanic = false; onPanic() }) { Text("Reset") } },
            dismissButton = { TextButton(onClick = { confirmPanic = false }) { Text("Cancel") } },
        )
    }

    if (confirmGpu) {
        AlertDialog(
            onDismissRequest = { confirmGpu = false },
            title = { Text("Vulkan backend unavailable") },
            text = { Text("No compatible Vulkan backend detected on this device; running CPU-only.") },
            confirmButton = { TextButton(onClick = { confirmGpu = false }) { Text("OK") } },
        )
    }

    if (promptEditing) {
        AlertDialog(
            onDismissRequest = { promptEditing = false },
            title = { Text("System prompt") },
            text = {
                OutlinedTextField(
                    value = promptDraft,
                    onValueChange = { promptDraft = it },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = { TextButton(onClick = { promptEditing = false; onSystemPrompt(promptDraft) }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { promptEditing = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun ChangelogPane() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BUILD_CHANGELOGS.forEachIndexed { index, entry ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, if (index == 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (index == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Text(
                                    entry.version,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (index == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(entry.badge, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                        }
                        Text(entry.date, fontFamily = FontFamily.Monospace, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(entry.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    entry.notes.forEach { note ->
                        Row(Modifier.fillMaxWidth()) {
                            Text("▸ ", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(note, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 17.sp)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun CreditsPane() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Creator Hero Badge
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("APP CREATOR & LEAD DESIGNER", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, letterSpacing = 1.sp)
                Spacer(Modifier.height(6.dp))
                Text("chefnero2999", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Conceived, directed, and designed OmniLLM — including the V3 UI system, multimodal command dock, Forge app workflow, and hybrid keyless routing.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp,
                )
            }
        }

        SectionCard("Open-Source Runtime & Infrastructure") {
            InfoRow("Local Inference Core", "llama.cpp (open-source community)")
            InfoRow("Cloud Inference Routing", "Public keyless open-weight endpoints")
            InfoRow("Image Generation Fleet", "Pollinations / Flux / Sana")
            InfoRow("Target ABI", "arm64-v8a (SIMD + Vulkan)")
            InfoRow("App License", "Apache 2.0")
        }
    }
}

@Composable
private fun BackupAndUpdateCard(context: android.content.Context) {
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val store = remember(context) { com.omni.llm.data.ChatStore(context) }
    var updateStatus by remember { mutableStateOf<String?>(null) }
    var latestReleaseUrl by remember { mutableStateOf<String?>(null) }
    var checkingUpdate by remember { mutableStateOf(false) }
    var showEncryptDialog by remember { mutableStateOf(false) }
    var passphrase by remember { mutableStateOf("") }

    fun shareText(title: String, body: String) {
        val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(android.content.Intent.EXTRA_SUBJECT, title)
            putExtra(android.content.Intent.EXTRA_TEXT, body)
        }
        runCatching { context.startActivity(android.content.Intent.createChooser(intent, title)) }
    }

    SectionCard("Backups, Export & Updates") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    scope.launch {
                        val md = store.exportToMarkdown(null)
                        shareText("OmniLLM Chats (Markdown)", md)
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
            ) { Text("Export MD", fontSize = 12.sp) }

            OutlinedButton(
                onClick = {
                    scope.launch {
                        val js = store.exportToJson(null)
                        shareText("OmniLLM Chats (JSON)", js)
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
            ) { Text("Export JSON", fontSize = 12.sp) }
        }

        OutlinedButton(
            onClick = { passphrase = ""; showEncryptDialog = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
        ) { Text("Create Encrypted Backup (AES-256-GCM)", fontSize = 12.sp) }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

        val epPrefs = remember(context) { context.getSharedPreferences("omni_custom_endpoint", android.content.Context.MODE_PRIVATE) }
        var customUrl by remember { mutableStateOf(epPrefs.getString("url", "") ?: "") }
        Text("Custom OpenAI-Compatible Endpoint (LAN / Ollama)", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = customUrl,
                onValueChange = { customUrl = it },
                placeholder = { Text("http://192.168.1.10:11434/v1", fontSize = 12.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = {
                    epPrefs.edit().putString("url", customUrl.trim()).apply()
                    android.widget.Toast.makeText(context, "Saved custom endpoint", android.widget.Toast.LENGTH_SHORT).show()
                },
                shape = RoundedCornerShape(10.dp),
            ) { Text("Save", fontSize = 12.sp) }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

        Button(
            onClick = {
                if (checkingUpdate) return@Button
                checkingUpdate = true
                updateStatus = "Checking GitHub Releases…"
                scope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    val res = runCatching {
                        val url = java.net.URL("https://api.github.com/repos/chefnero2999/OmniLLM/releases/latest")
                        val conn = (url.openConnection() as java.net.HttpURLConnection).apply {
                            connectTimeout = 8_000
                            readTimeout = 8_000
                            setRequestProperty("Accept", "application/vnd.github+json")
                            setRequestProperty("User-Agent", "OmniLLM-Android")
                        }
                        val text = conn.inputStream.bufferedReader().readText()
                        val tag = Regex("\"tag_name\"\\s*:\\s*\"([^\"]+)\"").find(text)?.groupValues?.get(1) ?: "unknown"
                        val html = Regex("\"html_url\"\\s*:\\s*\"([^\"]+)\"").find(text)?.groupValues?.get(1)
                        tag to html
                    }
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                        checkingUpdate = false
                        res.onSuccess { (tag, html) ->
                            latestReleaseUrl = html
                            updateStatus = if (tag == "v3.8.0") "You are on the latest release ($tag)." else "Latest on GitHub: $tag (tap below to open)"
                        }.onFailure {
                            updateStatus = "Update check failed: ${it.message ?: "network error"}"
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
        ) {
            Text(if (checkingUpdate) "Checking…" else "Check for App Updates")
        }

        updateStatus?.let { msg ->
            Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            latestReleaseUrl?.let { link ->
                TextButton(onClick = {
                    runCatching { context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(link))) }
                }) { Text("Open GitHub Release") }
            }
        }
    }

    if (showEncryptDialog) {
        AlertDialog(
            onDismissRequest = { showEncryptDialog = false },
            title = { Text("Encrypt Backup") },
            text = {
                Column {
                    Text("Enter a passphrase to encrypt all chats with AES-256-GCM:", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = passphrase,
                        onValueChange = { passphrase = it },
                        placeholder = { Text("Passphrase") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = passphrase.length >= 4,
                    onClick = {
                        val pass = passphrase.toCharArray()
                        showEncryptDialog = false
                        scope.launch {
                            store.createEncryptedBackup(pass).onSuccess { bundle ->
                                shareText("OmniLLM Encrypted Backup", bundle)
                            }
                        }
                    },
                ) { Text("Encrypt & Share") }
            },
            dismissButton = { TextButton(onClick = { showEncryptDialog = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun PrivacyPane() {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, OmniPalette.ok.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Privacy & Network Transparency",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OmniPalette.ok,
                )
                Text(
                    "No accounts, no analytics, and no hidden trackers.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    "Local GGUF models run 100% offline on your device. When you use Keyless Cloud, requests are sent only to the endpoints listed below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 19.sp,
                )
            }
        }

        SectionCard("Remote Endpoints") {
            InfoRow("OVHcloud AI", "https://*.endpoints.kepler.ai.cloud.ovh.net")
            InfoRow("LLM7 Gateway", "https://api.llm7.io/v1")
            InfoRow("Pollinations AI", "https://text.pollinations.ai & image.pollinations.ai")
            InfoRow("Web Search", "https://html.duckduckgo.com (user-initiated)")
            InfoRow("Model Vault", "https://huggingface.co (direct GGUF downloads)")
        }

        SectionCard("Security Guarantees") {
            InfoRow("Cleartext HTTP", "Disabled app-wide")
            InfoRow("Local Storage", "Isolated app sandbox")
            InfoRow("Telemetry SDKs", "None included")
        }
    }
}

@Composable
private fun BugReportPane(context: android.content.Context) {
    val pm = context.packageManager
    val pkgInfo = runCatching { pm.getPackageInfo(context.packageName, 0) }.getOrNull()
    val versionName = pkgInfo?.versionName ?: "3.4.0"
    val versionCode = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
        pkgInfo?.longVersionCode ?: 35L
    } else {
        @Suppress("DEPRECATION")
        pkgInfo?.versionCode?.toLong() ?: 35L
    }
    val androidVer = "Android ${android.os.Build.VERSION.RELEASE} (SDK ${android.os.Build.VERSION.SDK_INT})"
    val deviceModel = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}"

    val prefilledBug = "### App Version\n$versionName ($versionCode)\n\n### Device\n$deviceModel\n\n### OS\n$androidVer\n\n### Description\n"

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("🐞 FEEDBACK & ISSUE TRACKING", fontFamily = FontFamily.Monospace, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                Text("Public Issues & Security Reporting", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "All bug reports, feature suggestions, and security audits go directly to the GitHub repository. " +
                        "No personal email address is used.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        SectionCard("Prefilled Diagnostics Preview") {
            Text(prefilledBug, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    val encodedBody = java.net.URLEncoder.encode(prefilledBug, "UTF-8")
                    val url = "https://github.com/chefnero2999/OmniLLM/issues/new?template=bug_report.md&body=$encodedBody"
                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Open GitHub Bug Report")
            }
            Spacer(Modifier.height(4.dp))
            OutlinedButton(
                onClick = {
                    val url = "https://github.com/chefnero2999/OmniLLM/issues/new?template=feature_request.md"
                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Open Feature Request")
            }
            Spacer(Modifier.height(4.dp))
            OutlinedButton(
                onClick = {
                    val url = "https://github.com/chefnero2999/OmniLLM/security"
                    val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
                    runCatching { context.startActivity(intent) }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Report a Security Vulnerability")
            }
        }
    }
}

@Composable
private fun TokenPresetRow(
    presets: List<Pair<Int, String>>,
    current: Int,
    onSelect: (Int) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        presets.forEach { (value, label) ->
            val selected = current == value
            Surface(
                onClick = { onSelect(value) },
                shape = RoundedCornerShape(8.dp),
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
            ) {
                Text(
                    label,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun TokenWarningBanner(text: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = OmniPalette.copper.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, OmniPalette.copper.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Warning, contentDescription = null, tint = OmniPalette.copper, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text(text, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface, lineHeight = 15.sp)
        }
    }
}

private fun containerThermalLabel(state: SettingsViewModel.UiState): String {
    val status = state.profile.thermalStatus
    return when {
        status >= 4 -> "Critical ($status)"
        status >= 3 -> "Severe ($status)"
        status >= 2 -> "Moderate ($status) — threads halved"
        status >= 1 -> "Light ($status)"
        else -> "Nominal"
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                title.uppercase(),
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold,
            )
            content()
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange, enabled = enabled)
    }
}

@Composable
private fun SliderRow(
    title: String,
    description: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    label: String,
    onChange: (Float) -> Unit,
    enabled: Boolean = true,
) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(title, fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(label, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
        Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onChange,
            valueRange = valueRange,
            steps = steps.coerceAtLeast(0),
            enabled = enabled,
        )
    }
}
