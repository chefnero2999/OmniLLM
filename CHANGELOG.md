# Changelog

All notable changes to OmniLLM are documented in this file.

## [v4.1.0] — 2026-12-06

### Workspace, Picker & Settings
- **Inline `/imagine` Command**: Type `/imagine <prompt>` in normal Chat to generate Flux images directly in your conversation thread.
- **Favorite / Star Models**: Star your top models in `ModelPicker` to pin them to a `★ FAVORITES` section at the top.
- **Floating `↓ Latest` Pill**: Appears smoothly when you scroll up during a long reply.
- **Custom OpenAI-Compatible Endpoint**: Configure a LAN / Ollama / LM Studio endpoint URL in Settings.

## [v4.0.1] — 2026-12-05

### Performance, UI & Workspace
- **Edge-to-Edge Display**: Enabled `enableEdgeToEdge()` for modern full-screen status and navigation bars.
- **45ms Streaming Token Batching**: Batches fast cloud stream UI updates in `ChatViewModel` to eliminate scroll stutter and reduce battery usage.
- **`/` Slash Prompt Templates**: Typing `/` in the chat composer surfaces quick templates (`/summarize`, `/fix`, `/explain`, `/translate`).
- **Code Block Word-Wrap Toggle & Streaming Cursor**: Added `Wrap`/`Scroll` toggle on code decks, pulsing `▍` cursor while streaming, tap-to-reveal word/token stats, and migrated links to `LinkAnnotation.Url`.
- **Forge Starter Templates & Vault Cache Cleaner**: Added 1-tap project templates in Forge and a 1-tap temp/image cache cleaner in Vault.

## [v3.8.0] — 2026-12-03

### Cloud-First & Onboarding
- **Revamped First-Launch Onboarding**: Fixed the cloud toggle exit bug and redesigned the 3-screen flow with smooth transitions and a Cloud-First default path.
- **Live Cloud Provider Ping**: Added a 1-tap **Test Cloud** ping in `ModelPicker` showing live latency for OVH, LLM7, and Pollinations.

### Workspace, Themes & Settings
- **Clean `+` Tools Bottom Sheet**: Moved Deep Web Search, Concise Mode, Vision/PDF uploads, and Context Bridge into a single `+` modal sheet.
- **Deep Research Step Indicator**: Smooth animated status bar when Deep Web Search is active.
- **11 App-Wide Fonts & 11 Accents**: Replaced "Obsidian Dark" with "Midnight Dark", and expanded to 11 system font families and 11 theme accents.
- **Backups, Export & Update Checker**: Wired Export (Markdown/JSON), AES-256-GCM Encrypted Backup, and GitHub Releases update checking in Settings.

## [v3.7.0] — 2026-12-02

### Workspace & Routing
- **Smart Auto (Best) Model Mode**: Added one-tap Auto routing in the Conversations Drawer to pick the top agent-ready model.
- **Open in Forge**: Added a 1-tap **Forge** shortcut on HTML Artifact cards to jump straight into the Forge simulator.

## [v3.6.0] — 2026-12-02

### Workspace & Rendering
- **Claude-Style Artifact Cards**: Interactive HTML/JS code blocks now render as compact, tappable Artifact cards (*Interactive HTML App · Tap to run live preview*) with an optional raw code toggle.
- **Syntax-Highlighted Code Blocks**: Lightweight keyword, string, and comment highlighting for Kotlin, Python, JavaScript, and HTML code blocks.

## [v3.5.0] — 2026-12-01

### Workspace & Navigation Overhaul
- **Top-Left Conversations Drawer (`☰`)**: Swipe-to-open drawer keeping every model's conversations isolated and saved until deleted, with Pin to top, Rename, Duplicate, and Delete.
- **Disk-Wide Global Search**: Search across all saved threads and titles directly from the Conversations Drawer.
- **Personas Quick-Switcher**: Switch between Default, Coder, Tutor, and Creative personas from the drawer.
- **Minimalist Chat UI**: Removed heavy borders, vertical timeline rails, and loud monospace headers in favor of clean ChatGPT/Claude-style bubbles, a borderless top bar, and a streamlined floating composer.
- **1-Tap Follow-Up Chips & Context Compression**: Quick follow-up actions (*Make it shorter*, *Explain simply*, *Continue*) and one-tap thread compression.

### Onboarding & Safety Confirmations
- **3-Screen Skippable Onboarding**: Clean first-run flow covering on-device privacy, keyless cloud routing, and model setup.
- **Deletion & Reset Confirmations**: Confirmation dialogs before deleting downloaded GGUF models, plus two-step confirmation for resetting defaults or clearing app data.
- **Prebuilt Binary Checksums**: Added `CHECKSUMS.sha256` for `libomnillm.so`.

## [v3.4.0] — 2026-11-30

### Rendering & Workspace Quality
- **Native Markdown AST**: Pure-Kotlin Compose AST parser supporting headings, blockquotes, bullet and numbered lists, and Compose table grids.
- **Math Formatting**: Clean styled monospace blocks for inline (`$...$`) and display (`$$...$$`) math formulas.
- **Link Confirmation**: Added tap confirmation dialogs before opening external URLs in the browser.
- **Actionable Copying**: Added 1-tap Copy Markdown action on assistant messages.

### Thread Management & Editing
- **Thread Organization**: Support for pinning threads to top, renaming titles, duplicating threads, and single-thread deletion.
- **Multi-Thread Global Search**: Instant keyword search across all conversation histories and titles stored on disk.
- **Turn Version Branching**: Editing a previous prompt preserves the original turn and allows switching between versions.
- **Streaming Recovery**: Preserves partial responses on interrupted network streams with an instant retry action.

### Security & Engine Hardening
- **SSRF Protection in Agent Engine**: Resolved DNS hostname checking via `InetAddress.getAllByName`, rejecting loopback, RFC1918 private subnets, link-local, multicast, and IPv6 unique-local addresses.
- **Strict HTTPS & Port 443 Enforcement**: Disabled cleartext traffic application-wide via `network_security_config.xml`.
- **Stream Buffering Cap**: Added a 3 MB stream ceiling to prevent heap exhaustion during large response downloads.
- **Remote Manifest Integrity**: Enforced HTTPS for remote manifest endpoints with unsigned manifest warnings.

### Privacy, Utilities & Localization
- **Network Transparency**: Added in-app Privacy viewer detailing every outbound endpoint (OVHcloud, LLM7, Pollinations, DuckDuckGo, HuggingFace).
- **Encrypted Local Backups**: Opt-in passphrase-protected conversation export and restore using AES-256-GCM.
- **System Prompt Presets & Local Memory**: Added quick system prompt presets (Concise, Coding, Creative) and optional local fact memory.
- **Direct GitHub Issue Templates**: Added prefilled bug reporting and feature request screens with device diagnostics.
- **Localization**: Extracted UI strings into `strings.xml` and added starter Spanish (`values-es`) and Hindi (`values-hi`) translations.

---

## [v3.3.1] — 2026-11-29
- **POSIX-Compliant ZIP Export**: Fixed directory path separators in `ProjectExport` so extracted project archives work seamlessly across Linux, macOS, and Windows. Added buffered I/O streams and validation check if an empty directory is triggered.
- **`filesSlug` Null Safety**: Resolved the export target in `MainActivity` using `filesSlug ?: activeSlug` so projects can be exported from both the Simulator and Workbench without errors.
- **Resilient Agent Checkpoint Resumption**: Updated `AgentViewModel` and `build(resume = true)` so resuming an interrupted build does not require re-typing the prompt and preserves existing logs.
- **`+ New` Project Pill**: Added a button to start a fresh project in Forge Workbench without having to manually delete the active project.
- **Universal Selection & Clipboard Actions**:
  - `SelectionContainer` across Arena Duel, AI Studio, and Forge activity logs.
  - 1-tap **Copy Log** button in Forge.
  - 1-tap **Copy File** action in the Project File viewer.
  - Dynamic **Paste / Clear** action in the Vault GGUF URL dialog.
- **Core Settings Badge Cleanup**: Corrected duplicate `LATEST` badges and documented all v3.3.1 updates in the in-app Changelog.

---

## [v3.3.0] — 2026-11-28
- **Self-Healing Forge Simulator**: Added 1-tap auto-fix prompt generation when JavaScript errors occur inside the webview preview.
- **Quick '+ New' Thread Reset**: Added quick reset pills across chat and project tabs.
- **R8 Release Optimization**: Shrunk release APK down to ~28 MB with baseline profile mapping and proguard stripping.
- **Real-Device Screenshots**: Updated GitHub gallery with high-resolution captures from physical devices.

---

## [v3.2.0] — 2026-11-26
- **Obsidian / Frost V3 UI**: Applied the telemetry capsule and vertical timeline styling across Vault, Forge, and Core.
- **Theme & Font Engine**: Added live Accent Color Pickers and custom Typography Font Pickers.
- **200K Token Context Support**: Expanded context and max tokens up to 200,000 tokens with proactive memory warnings.
- **In-App Changelog & Creator Credits**: Dedicated About & Credits screen honoring creator `chefnero2999`.

---

## [v3.1.0] — 2026-11-26
- **Multimodal & Vision Uploads**: Automatic routing of visual queries to Qwen 2.5 VL.
- **Obsidian Code Decks & Live Artifacts**: Inline interactive HTML runners in conversation threads.
- **Document Text Extractor**: Ingest text files and PDFs directly into the context buffer.
- **Live Voice & TTS**: Integrated Android SpeechRecognizer and TextToSpeech read aloud.

---

## [v3.0.0] — 2026-11-24
- **Arena Duel & AI Studio**: Side-by-side model comparison arena with blind voting and specialized studio prompts.

---

## [v2.0.0] — 2026-11-23
- **Autonomous Forge Engine**: Added the 24-turn autonomous agent loop with file-system sandboxing.
- **Multi-Model Image Generator**: Added Flux, Turbo, Sana, and Anime image creation options.
- **Idle WakeLock Protection**: Eliminated background battery drain in long-running local models.

---

## [v1.0.0] — 2026-11-18
- **OmniLLM Foundation**: Initial release featuring the dual keyless cloud failover router and offline `llama.cpp` inference engine.
