<div align="center">

# 🌌 OmniLLM Studio

### Autonomous On-Device & Keyless Cloud AI Agent Workstation for Android

[![Latest Release](https://img.shields.io/github/v/release/chefnero2999/OmniLLM?color=00F5A0&label=Latest%20Release&style=for-the-badge&logo=github)](https://github.com/chefnero2999/OmniLLM/releases/tag/v3.3.1)
[![Platform](https://img.shields.io/badge/Platform-Android%209%2B%20(API%2028%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://android.com)
[![Architecture](https://img.shields.io/badge/Arch-arm64--v8a-blue?style=for-the-badge&logo=arm&logoColor=white)](https://arm.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202024.12.01-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Engine](https://img.shields.io/badge/Local%20Engine-llama.cpp%20b4148-005CED?style=for-the-badge)](https://github.com/ggerganov/llama.cpp)
[![License](https://img.shields.io/badge/License-Apache%202.0-black?style=for-the-badge)](./LICENSE)

**Authored, Designed & Directed by [chefnero2999](https://github.com/chefnero2999)**

[**Download Latest APK (v3.6.0)**](https://github.com/chefnero2999/OmniLLM/releases/download/v3.6.0/OmniLLM-v3.6.0-release-signed.apk) • [**All Releases**](https://github.com/chefnero2999/OmniLLM/releases) • [**Changelog**](CHANGELOG.md) • [**Support**](SUPPORT.md) • [**Architecture**](#-architecture--under-the-hood) • [**Key Features**](#-key-capabilities) • [**Building from Source**](#-building-from-source)

---

</div>

## 🌟 Overview

**OmniLLM Studio** is an autonomous AI agent workstation engineered specifically for mobile devices running Android. It builds functional websites, interactive HTML5 games, and full Android project structures on your phone while delivering local offline LLM inference and keyless cloud generation.

- ⚡ **Zero API Keys. Zero Accounts. Zero Subscriptions.**
- 🤖 **Autonomous Coding Agent (Forge)**: Multi-turn tool loop (`write_file`, `read_file`, `delete_file`, `fetch_url`), real-time on-device WebView simulator with 1-tap console error self-healing, and POSIX-compliant `.zip` exports.
- 💬 **Obsidian & Frost Living Workspace**: Dedicated model threads, multiline code decks with `▶ RUN LIVE` interactive execution, Vision/Multimodal uploads, deep web search citations, and Android TTS read-aloud.
- ⚡ **Dual Execution Engine**: Instant dynamic routing across keyless, zero-quota cloud providers (OVHcloud, LLM7, Pollinations) and 100% offline, private quantized models (`llama.cpp` ARM64 SIMD with optional Vulkan GPU acceleration).

```
"Build a touch-enabled retro space shooter in HTML5 with Web Audio synth sound effects"
                                       ↓
                   Agent plans & writes sandboxed code files
                                       ↓
             On-Device WebView Simulator renders & tests project live
                                       ↓
           1-Tap POSIX ZIP Export or Continuous Interactive Refinement
```

---

## 📸 Real-Device App Screenshots (v3.3.1)

| **Workspace (Chat & Vision)** | **Forge (Build & Simulator)** | **Vault (Arena & Models)** | **Core (Settings & Telemetry)** |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/workspace.png" width="200" alt="Workspace" /> | <img src="docs/screenshots/forge.png" width="200" alt="Forge" /> | <img src="docs/screenshots/vault.png" width="200" alt="Vault" /> | <img src="docs/screenshots/core.png" width="200" alt="Core" /> |

---

## ⚡ Key Capabilities

### 🛠️ 1. Forge: Autonomous Agent Workbench
- **Autonomous Tool-Calling Loop**: Operates up to 24 sequential turns with file tools (`write_file`, `read_file`, `list_files`, `delete_file`, `fetch_url`).
- **Strict Sandbox Containment**: All writes stay isolated inside `filesDir/projects/<slug>`. Traversal attempts (`..`) and absolute path leaks are rejected.
- **Resilient Mid-Task Resume**: Every step saves checkpoints to `.omni/build-state.json`. You can interrupt or resume runs with one tap without re-entering prompts.
- **Self-Healing Web Simulator**: Embedded sandboxed WebView featuring instant JavaScript runtime error capture with a 1-tap **Auto-Fix** prompt generator.
- **POSIX Zip Exporter**: Exports projects as standard `.zip` archives with proper forward-slash path structures for clean extraction on Windows, macOS, and Linux.
- **Project File Inspector**: Built-in tree navigator, code editor, 1-tap file content copying, and project deletion.

### 💬 2. Workspace: Living Multimodal Chat
- **Thread Isolation**: Separate conversations per model key (`providerId|modelId`). Contexts never intermingle.
- **Obsidian Code Decks**: Syntax-highlighted code cards with 1-tap copy and interactive **▶ RUN LIVE** WebView artifacts for HTML/JS projects.
- **Multimodal & Document Ingestion**: Attach images (auto-routed to high-capability vision models like Qwen 2.5 VL) or documents with in-memory text extraction.
- **Live Deep Web Search**: Real-time web retrieval with interactive copper source citation badges.
- **Real-Time Voice & Read Aloud**: Powered by native Android `SpeechRecognizer` for voice prompts and Android `TextToSpeech` for hands-free audio playback.
- **Arena Duel & AI Studio**: Benchmark two models side-by-side with blind voting, or run arbitrary inference parameters in the Studio Canvas.

### 🔒 3. Vault: Offline Local Inference & Fleet Catalog
- **Local llama.cpp Engine**: ARM64-v8a SIMD optimized, zero telemetry, 100% private on-device execution.
- **GGUF Downloader & Integrity Verifier**: Download models from HuggingFace with 1-tap clipboard paste, SHA-256 integrity verification, and import local `.gguf` files.
- **Uncensored & Abliterated Models**: Pre-configured quant profiles for refusal-free development (`Llama 3.2 Abliterated`, `Dolphin 3.0`, `Qwen 2.5`).

### ⚙️ 4. Core: Hardware Diagnostics & Theme Personalization
- **RAM & Hardware Capability Probe**: Real-time probe of available system RAM, CPU cores, Vulkan capability, and recommended context length.
- **Expanded Token Window**: Adjust context windows up to 200,000 tokens with safety warnings for low-RAM devices.
- **Theme Customizer**: Switch between Obsidian Dark and Frost Light themes, choose custom accent colors (Volt, Emerald, Cobalt, Copper, Rose, Gemini Purple), and select custom system fonts.

---

## 📜 Complete Changelog

### [v3.3.1] — 2026-11-29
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

### [v3.3.0] — 2026-11-28
- **Self-Healing Forge Simulator**: Added 1-tap auto-fix prompt generation when JavaScript errors occur inside the webview preview.
- **Quick '+ New' Thread Reset**: Added quick reset pills across chat and project tabs.
- **R8 Release Optimization**: Shrunk release APK down to ~28 MB with baseline profile mapping and proguard stripping.
- **Real-Device Screenshots**: Updated GitHub gallery with high-resolution captures from physical devices.

### [v3.2.0] — 2026-11-26
- **Obsidian / Frost V3 UI**: Applied the telemetry capsule and vertical timeline styling across Vault, Forge, and Core.
- **Theme & Font Engine**: Added live Accent Color Pickers and custom Typography Font Pickers.
- **200K Token Context Support**: Expanded context and max tokens up to 200,000 tokens with proactive memory warnings.
- **In-App Changelog & Creator Credits**: Dedicated About & Credits screen honoring creator `chefnero2999`.

### [v3.1.0] — 2026-11-26
- **Multimodal & Vision Uploads**: Automatic routing of visual queries to Qwen 2.5 VL.
- **Obsidian Code Decks & Live Artifacts**: Inline interactive HTML runners in conversation threads.
- **Document Text Extractor**: Ingest text files and PDFs directly into the context buffer.
- **Live Voice & TTS**: Integrated Android SpeechRecognizer and TextToSpeech read aloud.

### [v2.0.0] — 2026-11-23
- **Autonomous Forge Engine**: Added the 24-turn autonomous agent loop with file-system sandboxing.
- **Multi-Model Image Generator**: Added Flux, Turbo, Sana, and Anime image creation options.
- **Idle WakeLock Protection**: Eliminated background battery drain in long-running local models.

### [v1.0.0] — 2026-11-18
- **OmniLLM Foundation**: Initial release featuring the dual keyless cloud failover router and offline `llama.cpp` inference engine.

---

## 🏗 Architecture & Under the Hood

```
app/src/main/java/com/omni/llm/
├── agent/
│   ├── AgentEngine.kt             # 24-turn autonomous tool loop & state compaction
│   ├── AgentPrompts.kt            # Structured scaffolding prompts
│   ├── AgentToolParser.kt         # Fenced ```tool block parser
│   └── ProjectSandbox.kt          # Filesystem containment & path security
├── data/
│   ├── KeylessCloudRouter.kt      # Dynamic failover routing & rate-limit backoff
│   ├── ModelCatalog.kt            # Free cloud & local GGUF model manifest
│   ├── ModelDownloadManager.kt    # Background downloader with SHA-256 verification
│   ├── ModelRepository.kt         # Local storage & model file management
│   └── SettingsManager.kt         # Jetpack DataStore preferences
├── service/
│   ├── LlmClient.kt               # AIDL IPC client connecting app to :llm process
│   ├── LlmProtocol.kt             # Serialization protocols for IPC streaming
│   └── LlmService.kt              # Foreground service hosting native llama.cpp
└── ui/
    ├── AgentScreen.kt             # Forge workbench, activity pane & web simulator
    ├── ChatScreen.kt              # Workspace chat, timeline spine & code decks
    ├── ArenaDuelScreen.kt         # Side-by-side model comparator & blind voting
    ├── AiStudioCanvasScreen.kt    # Parameter tuning & free-form studio inference
    ├── ModelsScreen.kt            # Vault model manager & GGUF catalog
    ├── SettingsScreen.kt          # Core diagnostics, theme picker & changelog
    └── ProjectExport.kt           # POSIX-compliant project zip packaging
```

---

## 🚀 Model Fleet

### Keyless Cloud Models (Zero Setup, Zero API Keys)
| Provider | Highlights | Best For |
| :--- | :--- | :--- |
| **OVHcloud** | DeepSeek V3/V4.1 Flash (1M ctx), Qwen 2.5 32B, Gemma 2 27B | High-throughput agent execution, reasoning, code generation |
| **LLM7** | GPT-OSS 120B/20B, Kimi K2.7 Code, Codestral | Complex logical reasoning, math, and code refactoring |
| **Pollinations** | GPT-OSS 20B, Sana Image, Flux | Fallback conversational lane & text-to-image synthesis |

### Local On-Device Models (100% Offline & Private)
Runs completely on device hardware via quantized GGUFs:
- **General & Coding**: LLaMA 3.2 1B / 3B, Qwen 2.5 1.5B / 3B
- **Uncensored**: Refusal-free weights (`Llama 3.2 1B/3B Abliterated`, `Qwen 2.5 1.5B Abliterated`, `Dolphin 3.0`)

> [!NOTE]
> **Remote Model Manifest Security**: The optional `OMNI_MANIFEST_URL` build setting allows querying a remote JSON catalog. Remote manifests are unsigned and must only point to an HTTPS endpoint controlled directly by the maintainer.

---

## 🛠 Building from Source

### Device Requirements
- **OS**: Android 9.0 (API 28) or higher
- **CPU**: 64-bit ARM (`arm64-v8a` with ARMv8.2-A+ dotprod/FP16 recommended)
- **RAM**: Minimum 4 GB RAM for 1B models; 6 GB+ recommended for 3B models. Keyless cloud models run with minimal RAM (< 100 MB).
- **GPU (Optional)**: Vulkan 1.1+ capable GPU for hardware acceleration.

### Build Machine Requirements
- **JDK 17+** (Recommended: Eclipse Adoptium Temurin 17)
- **Android SDK** (compileSdk 35)
- **Memory**: Minimum 2 GB heap available for Gradle daemon during compilation with prebuilt native binaries (`-Pomni.usePrebuilt=true`).

```bash
# 1. Clone the repository
git clone https://github.com/chefnero2999/OmniLLM.git
cd OmniLLM

# 2. Specify Android SDK path in local.properties
echo "sdk.dir=C:\\Users\\<YourUser>\\AppData\\Local\\Android\\Sdk" > local.properties

# 3. Compile signed Release APK (uses bundled prebuilt libomnillm.so)
./gradlew assembleRelease "-Pomni.usePrebuilt=true"
```

The output signed release APK will be located at:
`app/build/outputs/apk/release/OmniLLM-v3.3.1-release-signed.apk`

---

## 📄 License & Attribution

Distributed under the **Apache 2.0 License**. See [LICENSE](./LICENSE) for details.

Developed, designed, and directed with ❤️ by **[chefnero2999](https://github.com/chefnero2999)**.
