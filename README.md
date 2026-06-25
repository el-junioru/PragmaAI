# PragmaAI

On-device AI agent for Android, powered by **Gemma 2B** via MediaPipe.

## Features

- 🤖 Fully on-device LLM — no internet required for inference
- 🎙️ Voice input support
- 3D interactive robot assistant
- Home screen widget
- Dark sci-fi UI with neon aesthetics

## Requirements

- Android 9+ (API 28)
- ARM64 device recommended
- ~1.5GB free storage for the model

## Setup

1. Clone the repo and open in Android Studio
2. Build & run on device
3. On first launch, download the Gemma 2B model from Settings

## Stack

- Kotlin + Jetpack Compose
- MediaPipe Tasks GenAI
- Three.js (3D robot viewer)
- DataStore, WorkManager, Glance (widget)
