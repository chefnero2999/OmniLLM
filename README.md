<div align="center">

# ⚡ OmniLLM Studio

**Autonomous On-Device AI Workstation & Keyless Cloud Hub for Android**

[![Latest Release](https://img.shields.io/badge/Release-v3.6.0-00F0FF?style=for-the-badge&logo=github)](https://github.com/chefnero2999/OmniLLM/releases/latest)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue?style=for-the-badge)](LICENSE)
[![Platform](https://img.shields.io/badge/Android-9.0%2B%20(arm64--v8a)-10B981?style=for-the-badge&logo=android)](https://github.com/chefnero2999/OmniLLM/releases)
[![Zero Keys](https://img.shields.io/badge/API_Keys-Zero_Required-F59E0B?style=for-the-badge)](#)

*Authored, Designed & Directed by **[chefnero2999](https://github.com/chefnero2999)***

[**⬇ Download Latest APK (v3.6.0)**](https://github.com/chefnero2999/OmniLLM/releases/download/v3.6.0/OmniLLM-v3.6.0-release-signed.apk) • [**All Releases**](https://github.com/chefnero2999/OmniLLM/releases) • [**Support**](SUPPORT.md) • [**Security**](SECURITY.md) • [**Contributing**](CONTRIBUTING.md)

</div>

---

## 🌟 Overview

**OmniLLM Studio** is a local-first AI workstation engineered for Android. It combines **100% offline GGUF inference** (`llama.cpp` over ARM64 SIMD & Vulkan) with a **keyless cloud failover router**—delivering autonomous coding, interactive HTML5 app building, multimodal vision, and deep web research with **zero accounts, zero API keys, and zero telemetry**.

```text
"Build a touch-enabled retro space shooter in HTML5 with Web Audio synth sound effects"
                                       ↓
                   Forge Agent plans & writes sandboxed files
                                       ↓
             On-Device WebView Simulator renders & tests live
                                       ↓
            1-Tap POSIX ZIP Export or Interactive Artifact Preview
```

---

## 📸 Real-Device Gallery

| **Workspace (Chat & Artifacts)** | **Forge (Build & Simulator)** | **Vault (Arena & Models)** | **Core (Privacy & Settings)** |
|:---:|:---:|:---:|:---:|
| <img src="docs/screenshots/workspace.png" width="200" alt="Workspace" /> | <img src="docs/screenshots/forge.png" width="200" alt="Forge" /> | <img src="docs/screenshots/vault.png" width="200" alt="Vault" /> | <img src="docs/screenshots/core.png" width="200" alt="Core" /> |

---

## ✨ Key Capabilities

### 💬 Minimalist Workspace & Conversations Drawer
- **Top-Left Conversations Drawer (`☰`)**: Swipe-to-open drawer keeping every model's chat history isolated and saved until deleted—with **Pin to top**, **Rename**, **Duplicate**, and **Delete**.
- **Disk-Wide Global Search**: Search across all saved threads and titles instantaneously.
- **Personas Quick-Switcher**: Switch between **Default**, **Coder**, **Tutor**, and **Creative** system personas right from the drawer.
- **Native Markdown & Math AST**: Pure-Kotlin Jetpack Compose parser supporting headings, blockquotes, bullet/numbered lists, Compose table grids, inline/display math (`$...$`, `$$...$$`), and confirmation-guarded external links.
- **Claude-Style Artifact Cards**: Interactive HTML/JS blocks collapse into clean **`⚡ Interactive HTML App`** cards with 1-tap live execution and a raw code toggle.
- **Syntax-Highlighted Code Decks**: Lightweight keyword, string, and comment highlighting for Kotlin, Python, JavaScript, and HTML.
- **Edit Branching & Stream Recovery**: Editing an earlier prompt preserves alternate versions (`< 1/2 >`), and interrupted streams retain partial answers with 1-tap retry.

### 🤖 Autonomous Forge Agent
- **24-Turn Sandboxed Tool Loop**: Reads, writes, and deletes files inside an isolated project sandbox with `fetch_url` web grounding.
- **Live WebView Simulator**: Preview generated web apps and games on-device with 1-tap console error self-healing.
- **POSIX-Compliant `.zip` Export**: Package and share entire projects cleanly across Linux, macOS, and Windows.

### ⚡ Dual Execution Engine
| Mode | Providers / Runtime | Highlights |
| :--- | :--- | :--- |
| **Offline Local** | `llama.cpp` (`arm64-v8a` SIMD + Vulkan) | 100% private, airplane-mode ready, SHA-256 verified GGUF downloads |
| **Keyless Cloud** | OVHcloud, LLM7, Pollinations | Automatic rate-limit failover, DeepSeek V3/V4.1, Qwen 2.5, GPT-OSS, Flux & Sana images |

### 🛡️ Privacy, Security & Backups
- **Zero Telemetry**: No analytics SDKs, no crash reporters, no accounts. An in-app **Privacy & Network Transparency** screen lists every exact outbound endpoint.
- **Network Hardening**: Cleartext HTTP is disabled app-wide via `network_security_config.xml`, and `fetch_url` enforces strict SSRF IP/DNS validation and a 3 MB stream cap.
- **Encrypted Backups**: Opt-in **AES-256-GCM** conversation backups derived from your passphrase using `PBKDF2WithHmacSHA256`.

---

## 🛠 Building from Source

### Device Requirements
- **OS**: Android 9.0 (API 28) or higher
- **CPU**: 64-bit ARM (`arm64-v8a` with ARMv8.2-A+ dotprod/FP16 recommended)
- **RAM**: 4 GB+ for 1B local models; 6 GB+ recommended for 3B models (Keyless Cloud runs with < 100 MB RAM)
- **GPU (Optional)**: Vulkan 1.1+ capable GPU for hardware offload

### Build Machine Requirements
- **JDK 17** (Eclipse Adoptium Temurin 17 recommended)
- **Android SDK** (`compileSdk 35`)
- **Memory**: Minimum 2 GB heap for Gradle when using prebuilt native binaries:
  ```bash
  ./gradlew assembleDebug -Pomni.usePrebuilt=true
  ```

> [!NOTE]
> **Remote Model Manifests**: The optional `OMNI_MANIFEST_URL` build config enforces HTTPS-only endpoints. Remote manifests are unsigned and should only point to a host controlled by the maintainer.

---

## 📄 License & Attributions

### Apache License, Version 2.0
OmniLLM Studio is licensed under the **Apache License, Version 2.0** (the "License"). You may not use this project except in compliance with the License. A full copy of the License is included in the [LICENSE](LICENSE) file.

Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on an **"AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND**, either express or implied—including, without limitation, any warranties or conditions of **TITLE**, **NON-INFRINGEMENT**, **MERCHANTABILITY**, or **FITNESS FOR A PARTICULAR PURPOSE**.

- **Permissions**: Commercial use, modification, distribution, patent use, and private use.
- **Conditions**: Preservation of copyright and license notices, and documentation of significant changes.
- **Limitations**: No trademark rights granted; no liability or warranty from contributors.

### Open-Source Third-Party Attributions
OmniLLM Studio is built on the shoulders of the open-source community:
- **[llama.cpp](https://github.com/ggerganov/llama.cpp)** (MIT License) — High-performance C/C++ LLM inference engine.
- **Jetpack Compose & AndroidX** (Apache 2.0) — Declarative UI toolkit and lifecycle/datastore libraries.
- **OkHttp** (Apache 2.0) — HTTP client and streaming transport.
- **Kotlinx Serialization & Coroutines** (Apache 2.0) — Asynchronous execution and JSON persistence.
