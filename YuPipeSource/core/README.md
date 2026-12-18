<div align="center">

  <h1>YuPipe Core</h1>

  <p align="center">
    <strong>InnerTube API client for YouTube Music.</strong>
    <br />
    <em>The core library powering <a href="https://github.com/MuwMx/YuPipe">YuPipe</a> â€” a high-performance, privacy-focused YouTube Music client for Android. Forked from <a href="https://github.com/rukamori/YuPipe">YuPipe</a>.</em>
  </p>

  <p align="center">
    <img src="https://img.shields.io/github/v/release/MuwMx/YuPipe?style=for-the-badge&color=6366f1&labelColor=1e1e2e&logo=github" alt="Latest Version" />
    <img src="https://img.shields.io/github/license/MuwMx/YuPipe?style=for-the-badge&color=6366f1&labelColor=1e1e2e" alt="License" />
    <img src="https://img.shields.io/badge/Language-Kotlin-7f52ff?style=for-the-badge&logo=kotlin&color=6366f1&labelColor=1e1e2e" alt="Kotlin" />
    <img src="https://img.shields.io/badge/Runtime-JVM-6366f1?style=for-the-badge&logo=openjdk&labelColor=1e1e2e" alt="JVM" />
    <img src="https://img.shields.io/github/stars/MuwMx/YuPipe?style=for-the-badge&color=6366f1&labelColor=1e1e2e&logo=github" alt="Stars" />
  </p>

  <a href="https://star-history.com/#MuwMx/YuPipe&Date">
    <picture>
      <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=MuwMx/YuPipe&type=Date&theme=dark" />
      <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=MuwMx/YuPipe&type=Date" />
      <img alt="Star History Chart" src="https://api.star-history.com/svg?repos=MuwMx/YuPipe&type=Date" width="600" />
    </picture>
  </a>

</div>

## Overview

This is the standalone InnerTube API core originally extracted from [YuPipe](https://github.com/rukamori/YuPipe), now maintained as part of [YuPipe](https://github.com/MuwMx/YuPipe). It provides a complete Ktor-based HTTP client for interacting with YouTube Music's InnerTube API, including request signing, response parsing, proxy rotation, and playback authentication.

## Features

- **Full API Coverage** â€” search, browse, library, playlist management, playback, and account interactions
- **Ktor Client** â€” built on Ktor with OkHttp engine, content negotiation, brotli encoding, and DNS-over-HTTPS
- **Response Parsing** â€” complete set of Kotlinx Serialization models for InnerTube responses
- **Page Parsers** â€” domain-level parsers that transform raw JSON into typed page objects
- **Proxy Rotation** â€” built-in rotating proxy selector with cooldown tracking for failed proxies
- **Playback Auth** â€” PO token management for authenticated playback
- **NewPipe Integration** â€” optional cipher deobfuscation and stream URL extraction via NewPipe Extractor

## Architecture

The diagram below shows how this library fits into the YuPipe app (originally YuPipe) and how data flows through the layers.

```mermaid
flowchart TB
    subgraph Android["YuPipe App (Android)"]
        UI["Jetpack Compose UI<br/>Screens & Components"]
        VM["ViewModels<br/>State holders"]
        SVC["Services<br/>MusicService, Player"]
        DB["Room Database<br/>Local cache"]
    end

    subgraph InnertubeModule[":core:innertube (Standalone JVM Module)"]
        YT["YouTube.kt<br/>(Thin Facade)"]

        subgraph Clients["Domain Clients"]
            SC["SearchClient.kt"]
            BC["BrowseClient.kt"]
            PC["PlayerClient.kt"]
            PLC["PlaylistClient.kt"]
        end

        AUTH["AuthSessionStore.kt<br/>Session, PO Tokens, Proxy"]
        IT["InnerTube.kt<br/>Ktor HTTP Transport"]

        subgraph Models["Models & DTOs"]
            REQ["Request Bodies"]
            RES["Response Models"]
            JSON["InnertubeJson.kt"]
        end

        subgraph Pages["Pages"]
            PARSERS["Page Parsers<br/>(AlbumPage, ArtistPage, etc.)"]
        end

        subgraph Proxy["Proxy Layer"]
            RPS["RotatingProxySelector"]
            RPC["RotatingProxyClient"]
        end
    end

    subgraph External["External Services"]
        YTM["YouTube Music<br/>InnerTube API"]
        NEWPIPE["NewPipe Extractor<br/>Cipher / Streams"]
    end

    UI --> VM --> SVC
    VM --> DB
    SVC --> YT

    YT --> Clients
    YT --> AUTH
    Clients --> IT
    Clients --> AUTH
    AUTH --> IT
    AUTH --> Proxy

    IT --> Models
    IT --> Pages
    IT -->|HTTP / Ktor| YTM
    IT -->|Stream Decryption| NEWPIPE
```

**Data flow:**
1. User interacts with YuPipe's Compose UI
2. ViewModels & Services call `YouTube.*` methods
3. `YouTube` fan-outs to domain clients (`Search/Browse/Player/Playlist`) sharing one `InnerTube` transport via `AuthSessionStore`
4. `InnerTube` builds signed requests, sends them via Ktor to YouTube Music's InnerTube API
5. Raw JSON responses are deserialized into typed response models
6. Page parsers transform structured responses into domain page objects
7. For playback, stream URLs are decrypted via NewPipe Extractor (optional)

## Package Structure

```
core/innertube/src/main/kotlin/com.neui.yupipe/innertube/
â”œâ”€â”€ YouTube.kt                â€” High-level facade (main entry point)
â”œâ”€â”€ AuthSessionStore.kt       â€” Centralized auth state, tokens & proxy configuration
â”œâ”€â”€ SearchClient.kt           â€” Search suggestions and query execution
â”œâ”€â”€ BrowseClient.kt           â€” Catalogs, artist/album details, and browse continuations
â”œâ”€â”€ PlayerClient.kt           â€” Playback resolution, streaming tokens, and queue tracking
â”œâ”€â”€ PlaylistClient.kt         â€” Mutations, playlist creation, and batch track operations
â”œâ”€â”€ InnertubeJson.kt          â€” Pure JSON parsers and response tree extractors
â”œâ”€â”€ InnerTube.kt              â€” Low-level Ktor HTTP client
â”œâ”€â”€ MusicBackend.kt           â€” InnerTube client interface contract
â”œâ”€â”€ PlaybackAuthState.kt      â€” Authentication state model
â”œâ”€â”€ SearchFilter.kt           â€” Search query filters
â”œâ”€â”€ LibraryFilter.kt          â€” Library sorting & filter helpers
â”œâ”€â”€ models/                   â€” DTOs & response deserialization targets
â”œâ”€â”€ pages/                    â€” Response-to-domain page mappers
â”œâ”€â”€ proxy/                    â€” Rotating proxy selectors and fetchers
â””â”€â”€ utils/                    â€” Shared module utilities
```

## Dependencies

- **Ktor Client** 3.5.1 â€” HTTP client core, OkHttp engine, content negotiation, brotli encoding, JSON serialization
- **OkHttp** 5.4.0 â€” DNS-over-HTTPS support
- **Kotlinx Serialization** â€” JSON deserialization
- **NewPipe Extractor** 0.26.3 â€” stream URL extraction, cipher deobfuscation, Bandcamp/SoundCloud search
- **re2j** 1.8 â€” Google RE2 regular expressions
- **Rhino** 1.9.1 â€” JavaScript engine (cipher operations)

## Usage

```kotlin
// Search
val results = YouTube.search("query", SearchFilter.SONGS)

// Browse
val home = YouTube.home()
val album = YouTube.album("browse_id")
val artist = YouTube.artist("browse_id")
val playlist = YouTube.playlist("playlist_id")

// Player
val player = YouTube.player("video_id", "playlist_id", YouTubeClient.WEB)

// Playlist management
YouTube.createPlaylist("My Playlist", "description")
YouTube.addToPlaylist("playlist_id", listOf("video_id"))

// Auth
YouTube.authState = PlaybackAuthState(cookie = "...", visitorData = "...")
```

## License

[GNU General Public License v3.0](LICENSE)
