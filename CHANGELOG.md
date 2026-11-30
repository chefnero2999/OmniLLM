# Changelog

All notable changes to OmniLLM are documented in this file.

## [v3.4.0] — 2026-11-30

### Hardening & Security
- **SSRF Protection in AgentEngine**: Replaced literal prefix matching with complete `InetAddress.getAllByName` IP resolution check, rejecting loopback, RFC1918 site-local, link-local, multicast, any-local (0.0.0.0, ::), and unique-local IPv6 (fc00::/7).
- **Hard Port & Protocol Enforcement**: Allowed only port 443 with HTTPS.
- **Redirect Re-Validation**: Re-checks target host IP classification across up to 3 redirects.
- **Streaming Response Cap**: Stream-parsed with a hard 3 MB ceiling preventing heap exhaustion.
- **Network Security Configuration**: Added `network_security_config.xml` with `cleartextTrafficPermitted="false"`.
- **Manifest URL Hardening**: Remote manifests reject non-HTTPS URLs with unsigned manifest warnings documented.
- **Sandboxed Agent Limit Messaging**: Clarified file split instructions on oversized files.

### Testing & Verification
- **Automated CI/CD**: Added GitHub Actions workflows for continuous integration (`ci.yml`) and automated release publishing (`release.yml`).
- **OkHttp MockWebServer Suite**: Added comprehensive mock tests for `KeylessCloudRouter` (429 rate limit failover, malformed HTML/JSON responses).
- **Download Integrity Verification**: Added tests ensuring SHA-256 mismatch rejection and deletion.
- **Autonomous Agent Loop Bounds**: Verified `MAX_TURNS` (24) bounds and tool-less nudge recovery.
- **Storage & Schema Tests**: Added tests for Schema 2 migration, forward compatibility, thread search, and backup encryption.

### Rendering & Chat Quality
- **Pure-Kotlin Markdown & Math AST**: Native Compose parser for Markdown headings, blockquotes, bullet and numbered lists, Compose-based tables, display math (`$$...$$`), and inline math (`$...$`).
- **Confirmation Link Dialog**: External links prompt for user confirmation before opening the system browser.
- **Assistant Message Actions**: 1-tap Copy Markdown action on assistant messages.
- **Thread Management**: Thread renaming, thread pinning (pinned threads sort first), thread duplication, and single thread deletion with confirmation.
- **Cross-Thread Global Search**: Search across message bodies and thread titles on disk.
- **Turn Branching**: Message editing preserves alternate branches with version navigation (`< 1/3 >`).
- **Streaming Resilience**: Interrupted network streams preserve partial responses with actionable retry.

### Privacy, Features & Hygiene
- **In-App Privacy Transparency**: Detailed list of exact outbound endpoints (OVHcloud, LLM7, Pollinations, DuckDuckGo, HuggingFace).
- **In-App Issue & Feedback Reporting**: Prefilled GitHub issue links for bugs and feature requests without personal emails.
- **Passphrase-Protected Encrypted Backup**: AES-256-GCM backup bundles with PBKDF2WithHmacSHA256 key derivation.
- **Optional Fact Memory & System Prompt Presets**: Saved system prompt presets and local-only fact memory.
- **Accessibility & Contrast**: Content descriptions added for icon buttons and contrast compliance across Obsidian and Frost themes.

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
