<div align="center">

# OmniLLM

**Private, Zero-Account AI Workspace for Android**  
Run local GGUF models 100% offline with `llama.cpp` or route seamlessly across keyless cloud models — no sign-up, no tracking, no mandatory API keys.

[![Latest Release](https://img.shields.io/github/v/release/chefnero2999/OmniLLM?style=for-the-badge&color=E11D48)](https://github.com/chefnero2999/OmniLLM/releases/latest)
[![Platform](https://img.shields.io/badge/Android-9.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/chefnero2999/OmniLLM/releases)
[![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)

[Download Signed APK](https://github.com/chefnero2999/OmniLLM/releases/latest) · [Report a Bug](https://github.com/chefnero2999/OmniLLM/issues)

</div>

---

## ✨ Why OmniLLM?

Most AI apps force you into accounts, subscriptions, telemetry, or cloud-only lock-in. **OmniLLM** gives you a complete, Material 3 AI workstation on your phone:

- **100% Offline Local Inference**: Download or import `.gguf` models directly in **Vault** and run them on-device via `llama.cpp` with configurable threads, GPU layers, flash attention, and Q8 KV cache.
- **Zero-Key Cloud Routing**: Built-in keyless cloud routing with live provider health probes, automatic rate-limit backoff, and optional **BYOK** (Groq, Gemini, OpenRouter) slots.
- **Strict Offline Mode**: One tap in **Settings → Providers** blocks all outbound network requests.

---

## 🚀 Key Features

### 💬 Chat, Voice & Mind-Maps
- **OmniLive Voice Mode**: Type `/` in Chat and tap **`/live`** for a full-screen pulsing-orb voice conversation.
- **Interactive Mind-Map Explorer**: Tap **`Map`** on any AI reply to browse headings and key points as a tappable tree — tap any node to expand it.
- **Slash Workflows**: Type `/` for **`/imagine`**, **`/research`**, **`/catchup`** (summarizes clipboard into Key Takeaways & Action Items), **`/podcast`** (2-voice Host & Guest script), **`/summarize`**, **`/fix`**, **`/explain`**, and **`/translate`**.
- **20+ Personas & Share Codes**: Curated built-in personas, persona-aware starter cards, custom persona creator, and `OMNI-PERSONA:` share codes.
- **3-Theme PNG Share Cards**: Long-press any reply to export it as a styled image card, save to Vault Snippets, pin a memory fact, edit & branch, or read aloud.

### ⚡ Interactive Canvas & Mini-Apps
- **Live HTML & SVG Previewer**: Tap **`Open ›`** on any HTML/CSS/JS or SVG code block to run it in a sandboxed interactive preview.
- **Live Tweak Bar**: Iterate on generated apps directly inside the preview (*"make it dark mode"*, *"add a reset button"*).
- **Pinned Mini-Apps**: Tap the **Pin** icon in Live Preview to save any generated tool to **Vault → Mini-Apps** for instant offline reuse.

### 📚 On-Device RAG Knowledge Base & Vault
- **OmniVault Docs (RAG)**: Import `.pdf`, `.txt`, `.md`, `.json`, or code files in **Vault → Docs (RAG)** for local chunking, retrieval, and source citations — works offline and online.
- **1-Tap Hardware Benchmark & Auto-Tuner**: Open **Vault → Mini-Apps** and tap **`1-Tap Hardware Benchmark & Auto-Tune`** for recommended threads, GPU layers, and batch size.
- **Saved Snippets & Storage Meter**: Save code blocks and replies in **Vault → Snippets** with one-tap Copy and Use in Chat.

### 🧪 Studio, Arena & System Integration
- **AI Studio Canvas**: Test system prompts, temperature, top-p, and max tokens with TTFT & throughput stats.
- **Arena Duel**: Side-by-side blind model comparison with an AI Judge and persistent leaderboard.
- **Ask OmniLLM System Action**: Highlight text in any Android app (or use the Share sheet) to Explain, Summarize, Translate, or Rewrite.
- **Home Screen Widget & Quick Settings Tile**: 1-tap **Ask OmniLLM** and **Voice** shortcuts.
- **In-App Updater & Analytics**: Check for signed releases, download/install APKs directly in-app, and track tokens/sec & local vs. cloud usage in **Settings → Changelog**.

---

## 📦 Installation

1. Download the latest signed APK (`OmniLLM-v4.7.0-release-signed.apk`) from [GitHub Releases](https://github.com/chefnero2999/OmniLLM/releases/latest).
2. Install directly on Android 9.0+ (signed with the official maintainer key `CN=chefnero2999` — existing users can upgrade without uninstalling).

---

## 🛠️ Building from Source

```bash
git clone https://github.com/chefnero2999/OmniLLM.git
cd OmniLLM
./gradlew testDebugUnitTest assembleRelease
```

> Requires **JDK 17** and Android SDK 35.
