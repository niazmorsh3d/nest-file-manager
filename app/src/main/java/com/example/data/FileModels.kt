package com.example.data

import android.graphics.drawable.Drawable
import java.io.File

enum class MainTab(val title: String) {
  HOME("Home"),
  FILES("Files"),
  TOOLS("Tools"),
  SETTINGS("Settings"),
}

enum class SortOption(val label: String) {
  NAME_ASC("Name (A–Z)"),
  NAME_DESC("Name (Z–A)"),
  DATE_DESC("Newest first"),
  SIZE_DESC("Largest first"),
  TYPE("Type");

  companion object {
    fun fromKey(key: String?): SortOption =
      entries.firstOrNull { it.name == key } ?: NAME_ASC
  }
}

enum class FileCategory {
  FOLDER,
  IMAGE,
  AUDIO,
  VIDEO,
  TEXT,
  ARCHIVE,
  APK,
  PDF,
  OTHER,
}

data class FileItem(
  val file: File,
  val name: String,
  val path: String,
  val isDirectory: Boolean,
  val sizeBytes: Long,
  val lastModified: Long,
  val extension: String,
  val category: FileCategory,
  val childCount: Int = 0,
)

data class StorageStats(
  val totalBytes: Long = 0L,
  val usedBytes: Long = 0L,
  val freeBytes: Long = 0L,
  val usedPercent: Int = 0,
  val hasSdCard: Boolean = false,
  val sdTotalBytes: Long = 0L,
  val sdUsedBytes: Long = 0L,
  val sdFreeBytes: Long = 0L,
  val sdUsedPercent: Int = 0,
  val downloadsCount: Int = 0,
  val appsCount: Int = 0,
  val recycleBinCount: Int = 0,
  val recycleBinBytes: Long = 0L,
  val lockerCount: Int = 0,
)

enum class LibraryCategory(val title: String) {
  IMAGES("Images"),
  VIDEOS("Videos"),
  AUDIO("Audio"),
  DOCUMENTS("Documents"),
}

data class InstalledAppInfo(
  val appName: String,
  val packageName: String,
  val versionName: String,
  val apkSizeBytes: Long,
  val apkPath: String,
  val isSystemApp: Boolean,
  val icon: Drawable?,
)

data class RecycleBinItem(
  val id: String,
  val storedFile: File,
  val metaFile: File,
  val originalName: String,
  val originalPath: String,
  val sizeBytes: Long,
  val trashedAt: Long,
  val isDirectory: Boolean,
)

data class CleanReport(
  val cacheBytes: Long = 0L,
  val cacheFiles: List<File> = emptyList(),
  val tempBytes: Long = 0L,
  val tempFiles: List<File> = emptyList(),
  val emptyFolders: List<File> = emptyList(),
  val recycleBinBytes: Long = 0L,
  val recycleBinCount: Int = 0,
)

enum class ClipboardMode {
  COPY,
  MOVE,
}

data class FileClipboard(
  val files: List<FileItem>,
  val mode: ClipboardMode,
)

data class ZipPreviewInfo(
  val zipFile: File,
  val entryCount: Int,
  val totalUncompressedBytes: Long,
  val sampleEntries: List<String>,
  val canWriteParent: Boolean,
)

data class ZipExtractResult(
  val extractedFiles: Int,
  val outputDirectory: File,
)

data class ZipCompressRequest(
  val items: List<FileItem>,
  val suggestedName: String,
  val canWriteParent: Boolean,
)

data class ZipCompressResult(
  val fileCount: Int,
  val zipFile: File,
)
