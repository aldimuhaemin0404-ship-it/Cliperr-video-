package com.example.domain.model

enum class CloudUpdateStatus {
    UP_TO_DATE,
    SYNCING,
    UPDATED
}

data class CloudAutoUpdateState(
    val autoUpdateEnabled: Boolean = true,
    val isSyncing: Boolean = false,
    val status: CloudUpdateStatus = CloudUpdateStatus.UP_TO_DATE,
    val catalogVersion: String = "2026.11.29",
    val lastSyncedAtMs: Long = 0L,
    val cloudCatalogCount: Int = 6,
    val syncedProjectsCount: Int = 0,
    val syncedExportsCount: Int = 0,
    val latestReleaseNote: String = "Katalog video populer, preset AI Gemini 3.8 Flash, & simpan langsung ke Galeri HP aktif.",
    val installedFromPlayStore: Boolean = false,
    val customFeedUrl: String = "",
    val statusNote: String = "Sinkronisasi Cloud otomatis aktif untuk proyek, klip, dan katalog video."
)
