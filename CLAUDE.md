# CLAUDE.md — ALDI AI CLIPPER (Android Kotlin + Jetpack Compose)

Panduan konteks proyek untuk **Claude / Claude Code** agar langsung memahami arsitektur, desain, fitur utama, keamanan, dan perintah build/test pada folder proyek ini.

---

## 1. Ringkasan Proyek
- **Nama Aplikasi:** ALDI AI CLIPPER (`Video Editing Studio • V10 FULL PRO`)
- **Application ID:** `com.aistudio.aiclipper.vkxmqz`
- **Namespace:** `com.example`
- **Bahasa & UI:** Kotlin, Jetpack Compose (Material 3, edge-to-edge, adaptive Bento / NavigationRail layout)
- **Min / Target / Compile SDK:** `minSdk = 24`, `targetSdk = 36`, `compileSdk = 36.1`
- **Media Engine:** AndroidX Media3 (`ExoPlayer`, `Transformer`, `Effect`, `PlayerView`) + `MediaMetadataRetriever`
- **Cloud & AI:** Firebase Auth (Google Sign-In via Jetpack Credential Manager), Cloud Firestore, Firebase App Check, dan Firebase AI Logic (`Firebase.ai`)

---

## 2. Fitur Utama yang Sudah Terimplementasi
1. **Import Video & Tautan Media Sosial**
   - Pemilih video galeri tanpa izin penyimpanan luas (`PickVisualMedia` & fallback `OpenDocument`).
   - Dukungan link **YouTube, TikTok, Instagram, Facebook, X/Twitter, Threads, Vimeo**, dan link langsung `.mp4`/`.m3u8` melalui `SocialLinkResolver.kt`, `UrlSecurityValidator.kt`, dan `ExternalLinkOpener.kt`.
   - Pemutar tautan media sosial di dalam aplikasi (`SocialLinkPreviewCard` di `ClipperComponents.kt`) dengan mode **Embed** (beserta header `Referer` & third-party cookies), fallback **Halaman Web**, dan pembukaan eksternal ke browser/aplikasi asli.
2. **Clip Editor & Timeline Manual**
   - Pemutaran real-time (`MainVideoPlayer.kt`) + kontrol playhead, slider rentang trim, thumbnail filmstrip, preset rasio (`9:16`, `4:5`, `1:1`, `16:9`), filter warna (`VideoFilterEffects.kt`), dan transisi (`VideoTransitionEffects.kt`).
3. **Subtitle Studio & Hook Overlay**
   - Multi-baris subtitle (`SubtitleCue`), edit waktu/teks, warna teks/latar, transparansi, posisi, ekspor file `.srt`, serta intro hook overlay (`CaptionOverlayEffect.kt`).
4. **AI Auto Clip & Analisis Adegan Lokal**
   - Analisis highlight berbasis Cloud AI (`FirebaseAiClipperRepository.kt`) dengan antarmuka `AiClipperRepository.kt`.
   - Deteksi perubahan adegan visual langsung di perangkat (local highlight scanner) di `ClipperViewModel.kt`.
5. **Export Studio, Web Portal & Antrean Batch**
   - Ekspor klip MP4 / WebM (VP9) langsung ke Galeri HP (`MediaStore` / `VideoMediaProcessor.kt`).
   - Antrean pemrosesan batch (`BatchQueueScreen.kt` + `BatchCompletionNotifier`).
   - Mode Web Portal lokal (`WebPortalScreen.kt` + asset web `index.html`).

---

## 3. Struktur File Penting

```text
├── app/
│   ├── build.gradle.kts                     # Konfigurasi Android, dependencies, signingConfigs, secrets (.env)
│   └── src/main/
│       ├── AndroidManifest.xml              # Permissions, queries http/https/social apps, FileProvider
│       └── java/com/example/
│           ├── MainActivity.kt              # Entry point, AppCheck init, Intent SEND/VIEW link handler
│           ├── data/
│           │   ├── ai/
│           │   │   ├── AiClipperRepository.kt          # Interface & fallback AI
│           │   │   └── FirebaseAiClipperRepository.kt  # Implementasi Firebase AI Logic (Gemini)
│           │   ├── cloud/                              # Sinkronisasi katalog/update cloud
│           │   ├── firebase/
│           │   │   ├── AppCheckInit.kt
│           │   │   ├── CloudModels.kt
│           │   │   ├── FirestoreClipRepository.kt
│           │   │   └── FirestoreErrorHandler.kt
│           │   ├── local/                              # Room database, DAO, Entity, ProjectRepository
│           │   └── network/
│           │       ├── ExternalLinkOpener.kt           # Safe Intent.ACTION_VIEW + chooser + intent:// fallback
│           │       ├── PopularVideosCatalog.kt
│           │       ├── SocialLinkResolver.kt           # Ekstraksi URL, redirect resolver, oEmbed, embed URL
│           │       └── UrlSecurityValidator.kt         # Validasi URL & proteksi SSRF
│           ├── domain/model/                           # ClipModels, BatchQueueModels, CloudAutoUpdateModels, dll.
│           ├── media/
│           │   ├── AudioMoodAnalyzer.kt
│           │   ├── CaptionOverlayEffect.kt
│           │   ├── MediaPlaybackCache.kt
│           │   ├── RoyaltyFreeMusicCatalog.kt
│           │   ├── SocialShareHelper.kt
│           │   ├── VideoFilterEffects.kt
│           │   ├── VideoMediaProcessor.kt              # Ekspor Media3 Transformer, MediaStore Gallery save, WebM
│           │   └── VideoTransitionEffects.kt
│           ├── notifications/                          # Notifikasi selesai antrean batch
│           └── ui/
│               ├── auth/                               # Google Sign-In via CredentialManager
│               ├── components/
│               │   ├── ClipperComponents.kt            # SocialLinkPreviewCard, progress, badges, controls
│               │   ├── FuturisticBrandArt.kt           # Logo & artwork neon
│               │   ├── MainVideoPlayer.kt              # Pemutar Media3 ExoPlayer + filter + range loop
│               │   ├── StudioDashboardCards.kt         # Kartu Bento V10 FULL PRO (Import, Clip, Subtitle, AI, Export)
│               │   └── ...
│               ├── navigation/                         # ClipperNavigation.kt (NavigationBar / NavigationRail + routes)
│               ├── screens/
│               │   ├── StudioScreen.kt                 # Dashboard utama V10 FULL PRO
│               │   ├── ClipEditorScreen.kt             # Editor Studio Pro lengkap
│               │   ├── BatchQueueScreen.kt
│               │   ├── ExportsScreen.kt
│               │   ├── ProjectsScreen.kt
│               │   └── WebPortalScreen.kt
│               ├── state/
│               │   └── ClipperViewModel.kt             # ViewModel utama & state management (StateFlow)
│               └── theme/                              # Dark neon theme (Color.kt, Theme.kt, Type.kt)
├── app/src/test/java/com/example/                      # Unit & Robolectric tests
├── gradle/libs.versions.toml                           # Version catalog
├── firestore.rules & firebase-blueprint.json           # Aturan & skema Firestore
└── .env.example                                        # Template variabel rahasia (Secrets Gradle Plugin)
```

---

## 4. Perintah Build & Pengujian
Jalankan dari root proyek:
- **Unit & Robolectric Test:**
  ```bash
  ./gradlew :app:testDebugUnitTest
  # atau di environment container yang memakai gradle langsung:
  gradle :app:testDebugUnitTest
  ```
- **Compile Debug APK:**
  ```bash
  ./gradlew :app:assembleDebug
  ```
- **Android Lint:**
  ```bash
  ./gradlew :app:lintDebug
  ```

---

## 5. Catatan Penting untuk Perubahan Selanjutnya
1. **Desain UI:** Pertahankan tema **dark neon V10 FULL PRO** (`CosmicBackground`, `NeonPurple`, `FuturisticCyan`, `StudioEmerald`) sesuai `StudioDashboardCards.kt` dan `StudioScreen.kt`.
2. **Keamanan URL:** Semua URL eksternal yang dibuka di OkHttp, WebView, atau `Intent.ACTION_VIEW` wajib melalui `UrlSecurityValidator` agar host lokal/privat (`127.0.0.1`, `localhost`, `10.x`, `192.168.x`, `169.254.x`, skema `file://`/`javascript:`) tetap diblokir.
3. **Jika ingin mengganti AI backend ke Claude (Anthropic):**
   - Implementasikan kelas baru yang mengimplementasikan interface di `app/src/main/java/com/example/data/ai/AiClipperRepository.kt`.
   - Tambahkan variabel `ANTHROPIC_API_KEY` di `.env` / Secrets (diakses lewat `BuildConfig.ANTHROPIC_API_KEY`), jangan hardcode API key di kode sumber.
   - Arahkan instansiasi `aiRepository` di `ClipperViewModel.kt` ke implementasi baru tersebut (tetap sediakan fallback deteksi adegan lokal jika jaringan offline).
4. **Jangan ubah sembarangan:** `signingConfigs` di `app/build.gradle.kts` dan `debug.keystore.base64` diperlukan untuk kompatibilitas tanda tangan APK debug/release.
