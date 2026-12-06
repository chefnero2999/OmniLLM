<div align="center">

<img src="docs/banner.jpg" alt="OmniLLM Banner" width="100%" />

<br /><br />

[![Release](https://img.shields.io/badge/release-v4.1.0-B8FF3C?style=flat-square&labelColor=1F2937)](https://github.com/chefnero2999/OmniLLM/releases/latest)
[![License](https://img.shields.io/badge/license-Apache_2.0-4F7CFF?style=flat-square&labelColor=1F2937)](LICENSE)
[![Platform](https://img.shields.io/badge/android-9.0%2B%20(arm64--v8a)-10B981?style=flat-square&labelColor=1F2937)](https://github.com/chefnero2999/OmniLLM/releases)

**[Download APK (v4.1.0)](https://github.com/chefnero2999/OmniLLM/releases/download/v4.1.0/OmniLLM-v4.1.0-release-signed.apk)** · [Releases](https://github.com/chefnero2999/OmniLLM/releases) · [Obtainium-Ready](https://obtainium.imranr.dev/) · [Support](SUPPORT.md) · [Security](SECURITY.md) · [Contributing](CONTRIBUTING.md)

</div>

---

**OmniLLM** is an Android AI workspace built for instant, zero-setup chat. Use free keyless cloud models (DeepSeek V3, Qwen 2.5, GPT-OSS, Kimi) out of the box, or load quantized GGUF weights locally via `llama.cpp` (`arm64-v8a` SIMD & Vulkan) for 100% offline inference. No accounts, no API keys, and no telemetry.

Maintained by [chefnero2999](https://github.com/chefnero2999).

---

## Screenshots

| Workspace | Forge | Vault | Settings |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/workspace.png" width="190" alt="Workspace" /> | <img src="docs/screenshots/forge.png" width="190" alt="Forge" /> | <img src="docs/screenshots/vault.png" width="190" alt="Vault" /> | <img src="docs/screenshots/core.png" width="190" alt="Settings" /> |

---

## Features

### Workspace & Conversations
- **Conversations Drawer**: Swipe from the left edge or tap the menu icon to manage model-isolated threads. Pin, rename, duplicate, or delete conversations, and search across all saved threads on disk.
- **Personas**: Switch between Default, Coder, Tutor, and Creative system prompts directly from the drawer.
- **Markdown & Math**: Native Jetpack Compose parser for headings, blockquotes, lists, tables, inline/display math (`$...$`, `$$...$$`), and confirmation-guarded external links.
- **Artifact Cards & Code Blocks**: HTML/JS outputs collapse into tappable preview cards with a raw-code toggle. Code blocks include lightweight syntax highlighting for Kotlin, Python, JavaScript, and HTML.
- **Edit Branching & Stream Recovery**: Editing an earlier prompt keeps previous branches accessible (`1/2`), and interrupted network streams preserve partial responses with a retry button.

### Forge (Autonomous Builder)
- **Sandboxed Tool Loop**: 24-turn agent loop with isolated file read/write/delete operations and `fetch_url` web grounding.
- **Live WebView Simulator**: Run generated HTML/JS apps on-device with one-tap console error self-healing.
- **ZIP Export**: Package any project into a POSIX-compliant `.zip` archive.

### Dual Execution Engine
| Mode | Runtime / Providers | Details |
| :--- | :--- | :--- |
| **Local** | `llama.cpp` (`arm64-v8a` SIMD + Vulkan) | Runs completely offline. Model downloads are verified via SHA-256. |
| **Keyless Cloud** | OVHcloud, LLM7, Pollinations | Automatic rate-limit failover across DeepSeek, Qwen, GPT-OSS, Flux, and Sana. |

### Privacy & Security
- **Zero Telemetry**: No analytics or crash-reporting SDKs. An in-app Privacy screen lists every outbound endpoint.
- **Network Hardening**: Cleartext HTTP is disabled app-wide (`network_security_config.xml`). `fetch_url` validates DNS/IP addresses against SSRF ranges and caps responses at 3 MB.
- **Encrypted Backups**: Opt-in AES-256-GCM conversation backups using `PBKDF2WithHmacSHA256` key derivation.

---

## Building from Source

### Device Requirements
- **OS**: Android 9.0 (API 28) or newer
- **Architecture**: `arm64-v8a`
- **Memory**: 4 GB+ RAM for 1B local models; 6 GB+ recommended for 3B models (Keyless Cloud requires < 100 MB)

### Build Machine Requirements
- **JDK**: 17 (Eclipse Adoptium Temurin 17 recommended)
- **Android SDK**: `compileSdk 35`
- **Memory**: Minimum 2 GB Gradle heap when building with prebuilt native libraries:
  ```bash
  ./gradlew assembleDebug -Pomni.usePrebuilt=true
  ```

---

## License

### Apache License, Version 2.0
OmniLLM is licensed under the **Apache License, Version 2.0**. See [LICENSE](LICENSE) for the full text.

- **Permissions**: Commercial use, modification, distribution, patent use, and private use.
- **Conditions**: Include the original copyright notice, license text, and state significant changes.
- **Limitations**: Provided "as is" without warranty or liability; no trademark rights granted.

### Third-Party Attributions
- **[llama.cpp](https://github.com/ggerganov/llama.cpp)** (MIT) — C/C++ LLM inference engine.
- **Jetpack Compose & AndroidX** (Apache 2.0) — UI toolkit and Android architecture libraries.
- **OkHttp** (Apache 2.0) — HTTP client and streaming transport.
- **Kotlinx Serialization & Coroutines** (Apache 2.0) — JSON persistence and async runtime.
