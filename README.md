<div align="center">

<img src="./.github/assets/icon.png" alt="Unzium Logo" width="100"/>

# Unzium

### Your anime. Your rules. Your player.
*An Android media client built from scratch — because watching anime should feel as good as the anime itself.*

[![Preview Build](https://img.shields.io/github/actions/workflow/status/Aniunion/Unzium/preview.yml?branch=preview&label=Preview%20Build&style=flat-square)](https://github.com/Aniunion/Unzium/actions/workflows/preview.yml)
[![Release](https://img.shields.io/github/v/release/Aniunion/Unzium?style=flat-square)](https://github.com/Aniunion/Unzium/releases)
[![Downloads](https://img.shields.io/github/downloads/Aniunion/Unzium/total?style=flat-square)](https://github.com/Aniunion/Unzium/releases)
[![Views](https://komarev.com/ghpvc/?username=Aniunion&repo=Unzium&style=flat-square&color=0877d2)](https://github.com/Aniunion/Unzium)
[![License](https://img.shields.io/github/license/Aniunion/Unzium?label=License&color=0877d2&style=flat-square)](/LICENSE)
</div>

---

## 📖 About Unzium

Most anime apps make you feel like a guest in your own library. Unzium flips that.

It started as a single question: *what would a media player look like if it was built entirely around the viewer?* Not around extension compatibility tables, not around syncing with trackers, not around keeping up with other apps — but purely around the experience of watching. Every feature in Unzium exists because the act of watching anime deserved something better than what was already out there.

Under the hood, Unzium runs on a custom-tuned MPV engine with neural upscaling (Anime4K), real-time motion interpolation, and a filter pipeline you can actually configure without leaving the app. On top of that sits a Jetpack Compose UI built for fluid 120Hz/144Hz scrolling, dynamic cover-based theming, and the kind of micro-detail that you only notice because things *feel* right.

There's no team behind this. No roadmap committee. No feature votes. Just one person deciding what the ideal version of this app looks like — and then building it.

---

## ✨ What Makes It Different

| | Unzium | Typical App |
|---|---|---|
| Neural upscaling (Anime4K) | ✅ Built-in, multi-mode | ❌ |
| Motion interpolation (up to 144fps) | ✅ | ❌ |
| Real-time video filter suite | ✅ | ❌ |
| Dynamic player theming per cover art | ✅ | ❌ |
| 1DM-style multi-threaded downloader | ✅ | Basic |
| HLS/DASH with native FFmpeg muxing | ✅ | ❌ |
| AI Diagnostics assistant | ✅ | ❌ |
| 22 color palette options | ✅ | ❌ |
| Glassmorphism UI (toggleable) | ✅ | ❌ |

---

## Features

<div align="left">

### Full Feature List

* **🎬 Media Player & Video Engine**
  * `Anime4K Neural Shaders` — built-in upscaling quality levels (Fast, Balanced, High) and processing modes (A, B, C, A+, B+, C+) for real-time video upscaling
  * `Motion Interpolation` — temporal interpolation (oversample, mitchell, catmull-rom) generating smooth frames up to 120fps/144fps
  * `MPVFX Filter Suite` — in-player card interface for Debanding, Brightness/Saturation/Contrast/Gamma/Hue/Sharpen, and Anime4K controls
  * `Dynamic Mediacodec Switching` — automatic fallback to software decoding if active filters exceed hardware capability
  * `Adaptive Shader Scaling` — auto-downgrades Anime4K quality on detected frame drops to keep playback smooth
  * `AniSkip Integration` — skippable intros and Netflix-style skip button via the AniSkip database
  * `Filler Episode Skipping` — automatically skips fillers based on tracking data
  * `Native Picture-in-Picture` — background playback with custom PiP controls
  * `Advanced Config & Script Editor` — in-app editor for `mpv.conf` and `input.conf`, with custom script support
  * `Pinch-to-Zoom` — up to 3x zoom with dedicated zoom sheet during playback
  * `On-Demand Subtitles` — load external subtitle files directly into the active session via URI
  * `Default Stream Memory` — remembers preferred hoster and quality per anime
  * `Fluid Playback Gestures` — long-press 2x speed, horizontal slide speed control
  * `Volume Boosting & Pitch Correction` — up to 200% volume with pitch preservation
  * `Custom Aspect Ratios & Sleep Timer`
  * `Custom Player Layout` — fully reorderable action buttons and interface elements

* **📥 Resilient Downloader & Storage**
  * `1DM-Style Downloader` — multi-threaded chunked engine with byte-range splitting
  * `Resilient Part-File Recovery` — per-part verification, 5x retry with exponential backoff
  * `External Downloader Handoff` — pass downloads to 1DM/ADM with headers, filenames, and directories
  * `Native HLS & DASH Engines` — AES-128 decryption, variant resolution, FFmpeg DASH muxing
  * `Pro-Active Stream Pre-fetching` — background URL resolution before you tap Download
  * `Pre-Flight Storage Protection` — checks free space (200MB buffer / 1.5x for FFmpeg) before starting
  * `Early Soft Subtitles Retrieval` — auto-packages VTT/ASS/SRT tracks alongside video
  * `Atomic Directory Assembly` — sandboxed `_tmp` folder isolation prevents partial download clutter
  * `Preload Next Episode` — pre-resolves stream links with network-aware throttling

* **📰 Feed & Personalization**
  * `Category-Styled Feeds` — homepage with custom sections, drag-and-drop ordering
  * `Saved Search Feeds` — pin keyword queries as auto-updating feed rows
  * `Unified Feed Tab` — latest entries from multiple sources at once
  * `Custom Cover Art` — local files or web URLs
  * `Auto Theme Color` — player and UI themed dynamically per cover art
  * `22 Color Palettes` — extensive built-in theme system
  * `Panorama Cover` — full-width wide cover display
  * `Library Folders` — collapsible sub-folders inside categories
  * `UI Container Styles` — card-based layouts switchable per tab
  * `Haze Glassmorphism` — toggleable glass-blur navigation bars

* **📊 Statistics & Maintenance**
  * `Behavioral Watch Statistics` — weekly heatmaps, genre affinity, rolling 30-day activity logs, viewing time patterns
  * `Extension Health Monitoring` — live latency, node status, connection metrics
  * `AI Diagnostics & Assistant` — conversational troubleshooting with exception trace and library context awareness
  * `Unified Rating Distribution` — combined local + tracker score distributions
  * `Extension Repository Source Mapping` — tracks exactly which GitHub repo each extension came from
  * `Diagnostics Report Export` — exports full health report to clipboard
  * `Adaptive Navigation` — suggests layout presets (Default, Minimal, Power) based on connectivity and time of day

</div>

---

## 🛠️ Technical Architecture

Unzium follows **Clean Architecture** to keep business logic, UI, and data cleanly separated:

```
app                   # Entry point, DI configuration
├── core              # Shared helpers, common extensions, base utilities
├── data              # Repositories, SQLDelight DB, OkHttp networking
├── domain            # Business logic, use cases, domain models
├── presentation-core # Compose UI components, themes, design tokens
├── source-api        # Extension API interfaces
└── source-local      # Local storage and media indexers
```

**Stack:**
- 100% Kotlin, Jetpack Compose
- Kotlin Coroutines & Flow for async/state
- SQLDelight for compile-time SQL
- `ewa_lanczossharp` for baseline upscaling
- `Precision.INEXACT` cover scaling → GPU-delegated image processing, no micro-stutter at 120/144Hz

---

## 🚀 Getting Started

### Install (Users)
1. Go to the [Releases](https://github.com/Aniunion/Unzium/releases) tab
2. Download the latest `arm64-v8a` APK
3. Open it on your phone → tap **Install**
4. If prompted: *Settings → Security → Allow from unknown sources*
5. Package ID: `app.unzium` — installs alongside Anikku without conflict

### Build (Developers)
```bash
git clone https://github.com/Aniunion/Unzium.git
cd V1
./gradlew assembleDebug
```

---

## 🤝 Contributing & Support

Found a bug? Have a log to share? Open an issue on [GitHub Issues](https://github.com/Aniunion/Unzium/issues).

---

## 💖 Credits

Unzium builds on the shoulders of these open-source projects:
* [Aniyomi](https://github.com/aniyomiorg/aniyomi) & [Anikku](https://github.com/komikku-app/anikku) — core codebase foundations
* [Anime4K](https://github.com/bloc97/Anime4K) — real-time neural shaders
* [mpvEx](https://github.com/marlboro-advance/mpvEx) — MPV integration patterns

---

## 📄 License

Licensed under the [Apache-2.0 License](LICENSE).

---

<div align="center">
<sub>Designed, directed, and built solo. Every detail intentional.</sub>
</div>
