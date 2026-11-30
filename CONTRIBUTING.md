# Contributing to OmniLLM

Thank you for your interest in contributing to OmniLLM!

## Development Guidelines
- Always create a branch from `main` (e.g. `feat/your-feature` or `fix/your-bug`). Never push directly to `main`.
- Open a Pull Request for code review.

## Verification Gates
Before opening or merging a PR, verify that the following gates pass cleanly:
```bash
# 1. Run unit tests
./gradlew testDebugUnitTest

# 2. Build debug APK
./gradlew assembleDebug -Pomni.usePrebuilt=true

# 3. Verify screen wiring audit
python3 tools/audit_wiring.py
```

## Security & Secrets
- Never commit private keys, keystores, or API tokens.
- All contributions must adhere to the Apache 2.0 license.
