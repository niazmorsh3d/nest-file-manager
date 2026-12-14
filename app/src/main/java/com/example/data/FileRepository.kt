package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.storage.StorageManager
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.text.DecimalFormat
import java.util.Properties
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlin.math.PI
import kotlin.math.sin

class FileRepository(private val context: Context) {

  private val recycleBinDir: File
    get() = File(context.filesDir, ".nova_recycle_bin").apply { if (!exists()) mkdirs() }

  val lockerDir: File
    get() = File(context.filesDir, "PrivateLocker").apply { if (!exists()) mkdirs() }

  val appWorkspaceDir: File
    get() {
      val base = context.getExternalFilesDir(null) ?: context.filesDir
      return File(base, "NovaWorkspace").apply { if (!exists()) mkdirs() }
    }

  fun hasAllFilesAccess(): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      Environment.isExternalStorageManager()
    } else {
      true
    }

  fun getMainStorageRoot(): File {
    val ext = Environment.getExternalStorageDirectory()
    return if (ext != null && ext.exists() && ext.canRead()) ext else appWorkspaceDir
  }

  fun getDownloadsDir(): File {
    val sysDownloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
    return if (sysDownloads != null && sysDownloads.exists() && sysDownloads.canRead()) {
      sysDownloads
    } else {
      File(appWorkspaceDir, "Downloads").apply { if (!exists()) mkdirs() }
    }
  }

  fun getSdCardRoot(): File? {
    val storageManager = context.getSystemService(Context.STORAGE_SERVICE) as? StorageManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && storageManager != null) {
      for (volume in storageManager.storageVolumes) {
        if (volume.isRemovable && !volume.isPrimary) {
          val dir = volume.directory
          if (dir != null && dir.exists() && dir.canRead()) return dir
        }
      }
    }
    val extDirs = context.getExternalFilesDirs(null)
    if (extDirs.size > 1) {
      val removable = extDirs[1]
      if (removable != null && removable.exists()) {
        // Walk up to volume root if readable, else return app dir on SD
        var cur: File? = removable
        while (cur?.parentFile != null && cur.parentFile?.canRead() == true) {
          if (cur.parentFile?.absolutePath == "/storage") break
          cur = cur.parentFile
        }
        return cur ?: removable
      }
    }
    return null
  }

  suspend fun ensureStarterWorkspace() = withContext(Dispatchers.IO) {
    val marker = File(appWorkspaceDir, ".workspace_initialized")
    if (marker.exists()) return@withContext

    val docsDir = File(appWorkspaceDir, "Documents").apply { mkdirs() }
    val musicDir = File(appWorkspaceDir, "Music").apply { mkdirs() }
    val picsDir = File(appWorkspaceDir, "Pictures").apply { mkdirs() }
    val dlDir = File(appWorkspaceDir, "Downloads").apply { mkdirs() }

    // Seed real text files for Text Editor
    File(docsDir, "Welcome_Nest.txt").writeText(
      """
      Welcome to Nest (Version 2026)
      ==============================

      Built-in Tools Ready to Use:
      1. Built-in Audio Music Player — continues in background with notification controls.
      2. Built-in Picture Viewer — pinch to zoom, swipe left/right, rotate & inspect images.
      3. Built-in Text Editor — edit .txt, .md, .json, .xml, .kt files with line numbers & find/replace.
      4. ZIP Archive Tools — compress files or folders to .zip and extract .zip archives.
      5. Theme & Viewer Settings — choose System, Soft Dark, or Light theme, Startup Directory, and Recycle Bin.
      """.trimIndent()
    )

    File(docsDir, "project_notes.md").writeText(
      """
      # Quick Notes

      - [x] Circular storage rings & file type cards
      - [x] System, Soft Dark & Light themes
      - [x] Background Music Player with notification controls
      - [x] Built-in Picture Viewer with swipe, zoom & rotation
      - [x] Compress & extract ZIP archives
      """.trimIndent()
    )

    File(dlDir, "sample_config.json").writeText(
      """
      {
        "app": "Nest",
        "version": "2026",
        "license": "GPL-3.0"
      }
      """.trimIndent()
    )

    // Seed real playable WAV audio tracks for Built-in Music Player
    writeAmbientWav(File(musicDir, "Ocean_Breeze_Chimes.wav"), baseFreq = 261.63, tempoHz = 2.0, durationSec = 8)
    writeAmbientWav(File(musicDir, "Midnight_Arpeggio.wav"), baseFreq = 220.0, tempoHz = 3.0, durationSec = 8)

    // Seed real PNG artwork for Built-in Picture Viewer
    writeSamplePng(
      File(picsDir, "Cyan_Horizon.png"),
      startColor = Color.rgb(30, 163, 211),
      endColor = Color.rgb(42, 94, 232),
      accentColor = Color.argb(95, 255, 255, 255),
    )
    writeSamplePng(
      File(picsDir, "Sunset_Ember.png"),
      startColor = Color.rgb(245, 130, 13),
      endColor = Color.rgb(219, 39, 119),
      accentColor = Color.argb(95, 255, 236, 179),
    )

    marker.writeText("1")
  }

  private fun writeAmbientWav(file: File, baseFreq: Double, tempoHz: Double, durationSec: Int) {
    val sampleRate = 22050
    val numSamples = sampleRate * durationSec
    val pcm = ByteArray(numSamples * 2)
    val scale = doubleArrayOf(1.0, 1.25, 1.5, 1.875, 2.0, 1.5)

    for (i in 0 until numSamples) {
      val t = i.toDouble() / sampleRate
      val noteIdx = ((t * tempoHz).toInt()) % scale.size
      val freq = baseFreq * scale[noteIdx]
      val localT = (t * tempoHz) % 1.0
      val env = (1.0 - localT) * (if (localT < 0.05) localT / 0.05 else 1.0)
      val fadeOut = if (t > durationSec - 0.6) (durationSec - t) / 0.6 else 1.0
      val sample =
        (0.55 * sin(2.0 * PI * freq * t) +
          0.25 * sin(2.0 * PI * (freq * 0.5) * t) +
          0.15 * sin(2.0 * PI * (freq * 1.5) * t)) * env * fadeOut
      val s16 = (sample.coerceIn(-1.0, 1.0) * 24000).toInt().toShort()
      pcm[i * 2] = (s16.toInt() and 0xFF).toByte()
      pcm[i * 2 + 1] = ((s16.toInt() shr 8) and 0xFF).toByte()
    }

    val byteRate = sampleRate * 2
    val totalDataLen = pcm.size + 36
    val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
      put("RIFF".toByteArray())
      putInt(totalDataLen)
      put("WAVE".toByteArray())
      put("fmt ".toByteArray())
      putInt(16)
      putShort(1)
      putShort(1)
      putInt(sampleRate)
      putInt(byteRate)
      putShort(2)
      putShort(16)
      put("data".toByteArray())
      putInt(pcm.size)
    }.array()

    FileOutputStream(file).use { out ->
      out.write(header)
      out.write(pcm)
    }
  }

  private fun writeSamplePng(file: File, startColor: Int, endColor: Int, accentColor: Int) {
    val w = 960
    val h = 720
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), startColor, endColor, Shader.TileMode.CLAMP)
    }
    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

    val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
    canvas.drawCircle(w * 0.28f, h * 0.35f, 180f, circlePaint)
    canvas.drawCircle(w * 0.72f, h * 0.65f, 240f, circlePaint)

    FileOutputStream(file).use { out ->
      bmp.compress(Bitmap.CompressFormat.PNG, 95, out)
    }
    bmp.recycle()
  }

  suspend fun getStorageStats(): StorageStats = withContext(Dispatchers.IO) {
    val root = Environment.getExternalStorageDirectory() ?: context.filesDir
    val stat = StatFs(root.absolutePath)
    val total = stat.totalBytes
    val free = stat.availableBytes
    val used = (total - free).coerceAtLeast(0L)
    val percent = if (total > 0) ((used.toDouble() / total.toDouble()) * 100.0).toInt().coerceIn(0, 100) else 0

    val recycleItems = listRecycleBinItems()

    val appsCount = try {
      @Suppress("DEPRECATION")
      context.packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
        .count { (it.flags and ApplicationInfo.FLAG_SYSTEM) == 0 }
    } catch (_: Exception) {
      0
    }

    val sdRoot = getSdCardRoot()
    var sdTotal = 0L
    var sdUsed = 0L
    var sdFree = 0L
    var sdPercent = 0
    if (sdRoot != null) {
      try {
        val sdStat = StatFs(sdRoot.absolutePath)
        sdTotal = sdStat.totalBytes
        sdFree = sdStat.availableBytes
        sdUsed = (sdTotal - sdFree).coerceAtLeast(0L)
        sdPercent = if (sdTotal > 0) ((sdUsed.toDouble() / sdTotal.toDouble()) * 100.0).toInt().coerceIn(0, 100) else 0
      } catch (_: Exception) {
      }
    }

    val downloadsCount = getDownloadsDir().listFiles()?.count { !it.name.startsWith(".") } ?: 0
    val lockerCount = lockerDir.listFiles()?.count { !it.name.startsWith(".") } ?: 0

    StorageStats(
      totalBytes = total,
      usedBytes = used,
      freeBytes = free,
      usedPercent = percent,
      hasSdCard = sdRoot != null,
      sdTotalBytes = sdTotal,
      sdUsedBytes = sdUsed,
      sdFreeBytes = sdFree,
      sdUsedPercent = sdPercent,
      downloadsCount = downloadsCount,
      appsCount = appsCount,
      recycleBinCount = recycleItems.size,
      recycleBinBytes = recycleItems.sumOf { it.sizeBytes },
      lockerCount = lockerCount,
    )
  }

  suspend fun getLibraryCounts(): Map<LibraryCategory, Int> = withContext(Dispatchers.IO) {
    val imagesSeen = HashSet<String>()
    val videosSeen = HashSet<String>()
    val audioSeen = HashSet<String>()
    val docsSeen = HashSet<String>()

    fun queryMediaPaths(uri: Uri, target: HashSet<String>) {
      try {
        context.contentResolver.query(
          uri,
          arrayOf(MediaStore.MediaColumns.DATA),
          null,
          null,
          null,
        )?.use { cursor ->
          val dataCol = cursor.getColumnIndex(MediaStore.MediaColumns.DATA)
          if (dataCol >= 0) {
            while (cursor.moveToNext()) {
              val path = cursor.getString(dataCol)
              if (!path.isNullOrBlank()) target.add(path)
            }
          }
        }
      } catch (_: Exception) {
      }
    }

    queryMediaPaths(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, imagesSeen)
    queryMediaPaths(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, videosSeen)
    queryMediaPaths(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, audioSeen)

    val scanRoots = buildList {
      add(appWorkspaceDir)
      val ext = Environment.getExternalStorageDirectory()
      if (ext != null && ext.exists() && ext.canRead()) add(ext)
    }.distinctBy { it.absolutePath }

    for (root in scanRoots) {
      root.walkTopDown()
        .onEnter { dir -> !dir.name.startsWith(".") && dir.name != "Android" }
        .take(3000)
        .forEach { file ->
          if (!file.isFile || file.name.startsWith(".")) return@forEach
          when (categorizeFile(file)) {
            FileCategory.IMAGE -> imagesSeen.add(file.absolutePath)
            FileCategory.VIDEO -> videosSeen.add(file.absolutePath)
            FileCategory.AUDIO -> audioSeen.add(file.absolutePath)
            FileCategory.TEXT, FileCategory.PDF -> docsSeen.add(file.absolutePath)
            else -> Unit
          }
        }
    }

    mapOf(
      LibraryCategory.IMAGES to imagesSeen.size,
      LibraryCategory.VIDEOS to videosSeen.size,
      LibraryCategory.AUDIO to audioSeen.size,
      LibraryCategory.DOCUMENTS to docsSeen.size,
    )
  }

  suspend fun listFiles(
    directory: File,
    showHidden: Boolean,
    sortOption: SortOption,
  ): List<FileItem> = withContext(Dispatchers.IO) {
    val raw = directory.listFiles()?.toList().orEmpty()
    val filtered = raw.filter { file ->
      if (!showHidden && file.name.startsWith(".")) return@filter false
      true
    }
    val mapped = filtered.map { toFileItem(it) }
    sortFileItems(mapped, sortOption)
  }

  fun toFileItem(file: File): FileItem {
    val isDir = file.isDirectory
    val ext = if (isDir) "" else file.extension.lowercase()
    val count = if (isDir) file.list()?.size ?: 0 else 0
    return FileItem(
      file = file,
      name = file.name,
      path = file.absolutePath,
      isDirectory = isDir,
      sizeBytes = if (isDir) 0L else file.length(),
      lastModified = file.lastModified(),
      extension = ext,
      category = if (isDir) FileCategory.FOLDER else categorizeFile(file),
      childCount = count,
    )
  }

  private fun sortFileItems(items: List<FileItem>, sortOption: SortOption): List<FileItem> {
    val dirs = items.filter { it.isDirectory }
    val files = items.filter { !it.isDirectory }
    val comparator = when (sortOption) {
      SortOption.NAME_ASC -> compareBy<FileItem> { it.name.lowercase() }
      SortOption.NAME_DESC -> compareByDescending<FileItem> { it.name.lowercase() }
      SortOption.DATE_DESC -> compareByDescending<FileItem> { it.lastModified }
      SortOption.SIZE_DESC -> compareByDescending<FileItem> { it.sizeBytes }
      SortOption.TYPE -> compareBy<FileItem> { it.extension }.thenBy { it.name.lowercase() }
    }
    return dirs.sortedWith(comparator) + files.sortedWith(comparator)
  }

  suspend fun searchFiles(root: File, query: String, showHidden: Boolean): List<FileItem> =
    withContext(Dispatchers.IO) {
      if (query.isBlank()) return@withContext emptyList()
      val q = query.trim().lowercase()
      val results = mutableListOf<FileItem>()
      val roots = listOf(root, appWorkspaceDir).distinctBy { it.absolutePath }
      for (r in roots) {
        r.walkTopDown()
          .onEnter { dir -> showHidden || !dir.name.startsWith(".") }
          .take(2500)
          .forEach { f ->
            if (f != r && f.name.lowercase().contains(q)) {
              results.add(toFileItem(f))
            }
          }
      }
      results.distinctBy { it.path }.take(150)
    }

  suspend fun listLibraryFiles(category: LibraryCategory): List<FileItem> = withContext(Dispatchers.IO) {
    val seen = HashSet<String>()
    val collected = mutableListOf<FileItem>()

    fun addIfMatch(file: File) {
      if (!file.exists() || !file.isFile || file.name.startsWith(".")) return
      if (seen.contains(file.absolutePath)) return
      val cat = categorizeFile(file)
      val matches = when (category) {
        LibraryCategory.IMAGES -> cat == FileCategory.IMAGE
        LibraryCategory.AUDIO -> cat == FileCategory.AUDIO
        LibraryCategory.VIDEOS -> cat == FileCategory.VIDEO
        LibraryCategory.DOCUMENTS -> cat == FileCategory.TEXT || cat == FileCategory.PDF
      }
      if (matches) {
        seen.add(file.absolutePath)
        collected.add(toFileItem(file))
      }
    }

    // 1. Scan MediaStore for media categories when available
    val mediaUri = when (category) {
      LibraryCategory.IMAGES -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
      LibraryCategory.AUDIO -> MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
      LibraryCategory.VIDEOS -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
      else -> null
    }
    if (mediaUri != null) {
      try {
        context.contentResolver.query(
          mediaUri,
          arrayOf(MediaStore.MediaColumns.DATA),
          null,
          null,
          "${MediaStore.MediaColumns.DATE_MODIFIED} DESC"
        )?.use { cursor ->
          val dataCol = cursor.getColumnIndex(MediaStore.MediaColumns.DATA)
          if (dataCol >= 0) {
            while (cursor.moveToNext()) {
              val path = cursor.getString(dataCol)
              if (!path.isNullOrBlank()) addIfMatch(File(path))
            }
          }
        }
      } catch (_: Exception) {
        // Fallback to filesystem scan below
      }
    }

    // 2. Scan NovaWorkspace and accessible external storage directories
    val scanRoots = buildList {
      add(appWorkspaceDir)
      val ext = Environment.getExternalStorageDirectory()
      if (ext != null && ext.exists() && ext.canRead()) add(ext)
    }.distinctBy { it.absolutePath }

    for (root in scanRoots) {
      root.walkTopDown()
        .onEnter { dir -> !dir.name.startsWith(".") && dir.name != "Android" }
        .take(3000)
        .forEach { addIfMatch(it) }
    }

    collected.sortedByDescending { it.lastModified }
  }

  suspend fun createFolder(parent: File, name: String): Result<File> = withContext(Dispatchers.IO) {
    runCatching {
      val clean = name.trim()
      require(clean.isNotEmpty() && !clean.contains("/")) { "Invalid folder name" }
      val target = File(parent, clean)
      require(!target.exists()) { "Folder already exists" }
      check(target.mkdirs()) { "Unable to create folder in ${parent.name}" }
      target
    }
  }

  suspend fun createTextFile(parent: File, name: String, content: String = ""): Result<File> =
    withContext(Dispatchers.IO) {
      runCatching {
        val clean = name.trim()
        require(clean.isNotEmpty() && !clean.contains("/")) { "Invalid file name" }
        val finalName = if (clean.contains(".")) clean else "$clean.txt"
        val target = File(parent, finalName)
        require(!target.exists()) { "File already exists" }
        target.writeText(content)
        target
      }
    }

  suspend fun renameFile(file: File, newName: String): Result<File> = withContext(Dispatchers.IO) {
    runCatching {
      val clean = newName.trim()
      require(clean.isNotEmpty() && !clean.contains("/")) { "Invalid name" }
      val target = File(file.parentFile, clean)
      require(!target.exists()) { "An item named '$clean' already exists" }
      check(file.renameTo(target)) { "Failed to rename ${file.name}" }
      target
    }
  }

  suspend fun copyOrMoveFiles(
    items: List<File>,
    targetDir: File,
    move: Boolean,
  ): Result<Int> = withContext(Dispatchers.IO) {
    runCatching {
      var count = 0
      for (src in items) {
        if (!src.exists()) continue
        if (src.absolutePath == targetDir.absolutePath) continue
        if (src.isDirectory && targetDir.absolutePath.startsWith(src.absolutePath + File.separator)) {
          throw IllegalArgumentException("Cannot copy/move a folder into itself")
        }
        val dest = uniqueDestination(targetDir, src.name)
        if (move) {
          if (!src.renameTo(dest)) {
            src.copyRecursively(dest, overwrite = false)
            src.deleteRecursively()
          }
        } else {
          src.copyRecursively(dest, overwrite = false)
        }
        count++
      }
      count
    }
  }

  private fun uniqueDestination(dir: File, name: String): File {
    var candidate = File(dir, name)
    if (!candidate.exists()) return candidate
    val base = name.substringBeforeLast('.', name)
    val ext = if (name.contains('.')) "." + name.substringAfterLast('.') else ""
    var idx = 1
    while (candidate.exists()) {
      candidate = File(dir, "${base}_($idx)$ext")
      idx++
    }
    return candidate
  }

  fun getExtractedWorkspaceDir(): File =
    File(appWorkspaceDir, "Extracted").apply { if (!exists()) mkdirs() }

  suspend fun inspectZip(zipFile: File): Result<ZipPreviewInfo> = withContext(Dispatchers.IO) {
    runCatching {
      require(zipFile.exists() && zipFile.canRead()) { "Cannot read ${zipFile.name}" }
      var count = 0
      var totalBytes = 0L
      val samples = mutableListOf<String>()

      ZipInputStream(BufferedInputStream(FileInputStream(zipFile))).use { zis ->
        var entry = zis.nextEntry
        while (entry != null) {
          val clean = entry.name.replace('\\', '/').trimStart('/')
          if (clean.isNotEmpty() && clean != "." && !entry.isDirectory) {
            count++
            if (entry.size > 0L) totalBytes += entry.size
            if (samples.size < 5) samples.add(clean)
          }
          zis.closeEntry()
          entry = zis.nextEntry
        }
      }

      val parent = zipFile.parentFile
      val canWriteParent = parent != null && parent.canWrite()
      ZipPreviewInfo(
        zipFile = zipFile,
        entryCount = count,
        totalUncompressedBytes = totalBytes,
        sampleEntries = samples,
        canWriteParent = canWriteParent,
      )
    }
  }

  suspend fun extractZip(
    zipFile: File,
    destDir: File,
    createSubfolder: Boolean = true,
  ): Result<ZipExtractResult> = withContext(Dispatchers.IO) {
    runCatching {
      require(zipFile.exists() && zipFile.canRead()) { "Cannot read ${zipFile.name}" }
      if (!destDir.exists()) destDir.mkdirs()
      val outDir = if (createSubfolder) {
        uniqueDestination(destDir, zipFile.nameWithoutExtension.ifBlank { "extracted" })
      } else {
        destDir
      }
      check(outDir.exists() || outDir.mkdirs()) {
        "Cannot write to ${destDir.name}. Grant All Files Access or extract to Workspace."
      }
      val canonicalDest = outDir.canonicalPath
      var extractedCount = 0

      ZipInputStream(BufferedInputStream(FileInputStream(zipFile))).use { zis ->
        var entry = zis.nextEntry
        while (entry != null) {
          val cleanName = entry.name.replace('\\', '/').trimStart('/')
          if (cleanName.isNotEmpty() && cleanName != "." && cleanName != "./") {
            val outFile = File(outDir, cleanName)
            val canonicalOut = outFile.canonicalPath
            if (canonicalOut != canonicalDest && !canonicalOut.startsWith(canonicalDest + File.separator)) {
              throw SecurityException("Unsafe zip entry: ${entry.name}")
            }
            if (entry.isDirectory) {
              outFile.mkdirs()
            } else {
              outFile.parentFile?.mkdirs()
              FileOutputStream(outFile).use { fos ->
                zis.copyTo(fos)
              }
              extractedCount++
            }
          }
          zis.closeEntry()
          entry = zis.nextEntry
        }
      }
      ZipExtractResult(extractedFiles = extractedCount, outputDirectory = outDir)
    }
  }

  suspend fun compressToZip(
    sources: List<File>,
    destDir: File,
    archiveName: String,
  ): Result<ZipCompressResult> = withContext(Dispatchers.IO) {
    runCatching {
      val validSources = sources.filter { it.exists() && it.canRead() }
      require(validSources.isNotEmpty()) { "No readable files or folders selected" }

      val cleanBase = archiveName.trim()
        .replace("/", "_")
        .replace("\\", "_")
        .ifBlank { "archive" }
      val finalName = if (cleanBase.lowercase().endsWith(".zip")) cleanBase else "$cleanBase.zip"

      if (!destDir.exists()) destDir.mkdirs()
      check(destDir.canWrite()) {
        "Cannot write to ${destDir.name}. Grant All Files Access or save to Workspace."
      }

      val outZip = uniqueDestination(destDir, finalName)
      val outCanonical = outZip.canonicalPath
      val buffer = ByteArray(8192)
      var fileCount = 0

      try {
        ZipOutputStream(java.io.BufferedOutputStream(FileOutputStream(outZip))).use { zos ->
          fun writeEntry(file: File, entryPath: String) {
            if (file.canonicalPath == outCanonical) return
            val normalizedPath = entryPath.replace('\\', '/').trimStart('/')
            if (normalizedPath.isEmpty()) return

            if (file.isDirectory) {
              val dirEntryName = if (normalizedPath.endsWith("/")) normalizedPath else "$normalizedPath/"
              zos.putNextEntry(ZipEntry(dirEntryName))
              zos.closeEntry()
              val children = file.listFiles() ?: return
              for (child in children) {
                writeEntry(child, "$normalizedPath/${child.name}")
              }
            } else if (file.isFile) {
              zos.putNextEntry(ZipEntry(normalizedPath))
              FileInputStream(file).use { fis ->
                var read: Int
                while (fis.read(buffer).also { read = it } != -1) {
                  zos.write(buffer, 0, read)
                }
              }
              zos.closeEntry()
              fileCount++
            }
          }

          for (src in validSources) {
            writeEntry(src, src.name)
          }
        }
      } catch (e: Exception) {
        outZip.delete()
        throw e
      }

      ZipCompressResult(fileCount = fileCount, zipFile = outZip)
    }
  }

  suspend fun readTextContent(file: File): Result<String> = withContext(Dispatchers.IO) {
    runCatching {
      require(file.length() <= 5L * 1024L * 1024L) { "File is too large for built-in editor (> 5 MB)" }
      file.readText()
    }
  }

  suspend fun saveTextContent(file: File, content: String): Result<Unit> = withContext(Dispatchers.IO) {
    runCatching {
      file.writeText(content)
    }
  }

  // --- Recycle Bin Operations ---

  suspend fun moveToRecycleBin(files: List<File>): Result<Int> = withContext(Dispatchers.IO) {
    runCatching {
      var moved = 0
      for (file in files) {
        if (!file.exists()) continue
        val id = UUID.randomUUID().toString()
        val stored = File(recycleBinDir, id)
        val meta = File(recycleBinDir, "$id.meta")
        val size = if (file.isDirectory) file.walkTopDown().filter { it.isFile }.sumOf { it.length() } else file.length()
        val isDir = file.isDirectory

        val props = Properties().apply {
          setProperty("originalName", file.name)
          setProperty("originalPath", file.absolutePath)
          setProperty("sizeBytes", size.toString())
          setProperty("trashedAt", System.currentTimeMillis().toString())
          setProperty("isDirectory", isDir.toString())
        }

        val movedOk = file.renameTo(stored) || run {
          file.copyRecursively(stored, overwrite = true)
          file.deleteRecursively()
        }
        if (movedOk) {
          FileOutputStream(meta).use { props.store(it, null) }
          moved++
        }
      }
      moved
    }
  }

  suspend fun deleteFilesPermanently(files: List<File>): Result<Int> = withContext(Dispatchers.IO) {
    runCatching {
      var deleted = 0
      for (file in files) {
        if (file.exists() && file.deleteRecursively()) {
          deleted++
        }
      }
      deleted
    }
  }

  suspend fun listRecycleBinItems(): List<RecycleBinItem> = withContext(Dispatchers.IO) {
    val metas = recycleBinDir.listFiles { f -> f.name.endsWith(".meta") } ?: emptyArray()
    metas.mapNotNull { meta ->
      val id = meta.name.removeSuffix(".meta")
      val stored = File(recycleBinDir, id)
      if (!stored.exists()) {
        meta.delete()
        return@mapNotNull null
      }
      val props = Properties()
      FileInputStream(meta).use { props.load(it) }
      RecycleBinItem(
        id = id,
        storedFile = stored,
        metaFile = meta,
        originalName = props.getProperty("originalName", stored.name),
        originalPath = props.getProperty("originalPath", ""),
        sizeBytes = props.getProperty("sizeBytes")?.toLongOrNull() ?: 0L,
        trashedAt = props.getProperty("trashedAt")?.toLongOrNull() ?: 0L,
        isDirectory = props.getProperty("isDirectory")?.toBooleanStrictOrNull() ?: stored.isDirectory,
      )
    }.sortedByDescending { it.trashedAt }
  }

  suspend fun restoreFromRecycleBin(item: RecycleBinItem): Result<File> = withContext(Dispatchers.IO) {
    runCatching {
      val orig = File(item.originalPath)
      val parent = orig.parentFile?.takeIf { it.exists() || it.mkdirs() } ?: appWorkspaceDir
      val target = uniqueDestination(parent, item.originalName)
      val restored = item.storedFile.renameTo(target) || run {
        item.storedFile.copyRecursively(target, overwrite = false)
        item.storedFile.deleteRecursively()
      }
      check(restored) { "Could not restore ${item.originalName}" }
      item.metaFile.delete()
      target
    }
  }

  suspend fun deletePermanently(item: RecycleBinItem): Result<Unit> = withContext(Dispatchers.IO) {
    runCatching {
      item.storedFile.deleteRecursively()
      item.metaFile.delete()
      Unit
    }
  }

  suspend fun emptyRecycleBin(): Result<Int> = withContext(Dispatchers.IO) {
    runCatching {
      val items = listRecycleBinItems()
      items.forEach {
        it.storedFile.deleteRecursively()
        it.metaFile.delete()
      }
      items.size
    }
  }

  // --- Cleaner ---

  suspend fun analyzeCleanable(): CleanReport = withContext(Dispatchers.IO) {
    val cacheFiles = context.cacheDir.walkTopDown().filter { it.isFile }.toList()
    val cacheBytes = cacheFiles.sumOf { it.length() }

    val tempFiles = mutableListOf<File>()
    val emptyFolders = mutableListOf<File>()
    val scanRoots = listOfNotNull(appWorkspaceDir, Environment.getExternalStorageDirectory()?.takeIf { it.canRead() })
      .distinctBy { it.absolutePath }

    for (root in scanRoots) {
      root.walkTopDown()
        .onEnter { dir -> !dir.name.startsWith(".") && dir.name != "Android" }
        .take(1500)
        .forEach { f ->
          if (f.isFile && (f.extension.lowercase() in setOf("tmp", "bak", "log"))) {
            tempFiles.add(f)
          } else if (f.isDirectory && f != root && (f.list()?.isEmpty() == true)) {
            emptyFolders.add(f)
          }
        }
    }

    val binItems = listRecycleBinItems()
    CleanReport(
      cacheBytes = cacheBytes,
      cacheFiles = cacheFiles,
      tempBytes = tempFiles.sumOf { it.length() },
      tempFiles = tempFiles,
      emptyFolders = emptyFolders,
      recycleBinBytes = binItems.sumOf { it.sizeBytes },
      recycleBinCount = binItems.size,
    )
  }

  suspend fun executeClean(
    cleanCache: Boolean,
    cleanTemp: Boolean,
    cleanEmptyFolders: Boolean,
    cleanRecycleBin: Boolean,
    report: CleanReport,
  ): Long = withContext(Dispatchers.IO) {
    var freed = 0L
    if (cleanCache) {
      report.cacheFiles.forEach { f ->
        val len = f.length()
        if (f.delete()) freed += len
      }
    }
    if (cleanTemp) {
      report.tempFiles.forEach { f ->
        val len = f.length()
        if (f.delete()) freed += len
      }
    }
    if (cleanEmptyFolders) {
      report.emptyFolders.forEach { dir ->
        if (dir.isDirectory && dir.list()?.isEmpty() == true) {
          dir.delete()
        }
      }
    }
    if (cleanRecycleBin) {
      freed += report.recycleBinBytes
      emptyRecycleBin()
    }
    freed
  }

  // --- Installed Apps ---

  suspend fun listInstalledApps(includeSystem: Boolean = false): List<InstalledAppInfo> =
    withContext(Dispatchers.IO) {
      val pm = context.packageManager
      @Suppress("DEPRECATION")
      val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
      apps.mapNotNull { info ->
        val isSystem = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0
        if (!includeSystem && isSystem) return@mapNotNull null
        val label = pm.getApplicationLabel(info)?.toString() ?: info.packageName
        val pkgInfo = try {
          @Suppress("DEPRECATION")
          pm.getPackageInfo(info.packageName, 0)
        } catch (_: Exception) {
          null
        }
        val apkFile = File(info.sourceDir)
        val icon = try {
          pm.getApplicationIcon(info)
        } catch (_: Exception) {
          null
        }
        InstalledAppInfo(
          appName = label,
          packageName = info.packageName,
          versionName = pkgInfo?.versionName ?: "1.0",
          apkSizeBytes = if (apkFile.exists()) apkFile.length() else 0L,
          apkPath = info.sourceDir,
          isSystemApp = isSystem,
          icon = icon,
        )
      }.sortedBy { it.appName.lowercase() }
    }

  fun createShareIntent(file: File): Intent {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val mime = getMimeType(file)
    return Intent(Intent.ACTION_SEND).apply {
      type = mime
      putExtra(Intent.EXTRA_STREAM, uri)
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
  }

  fun createOpenIntent(file: File): Intent {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val mime = getMimeType(file)
    return Intent(Intent.ACTION_VIEW).apply {
      setDataAndType(uri, mime)
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
  }

  companion object {
    private val IMAGE_EXTS = setOf("jpg", "jpeg", "png", "webp", "gif", "bmp", "heic", "heif")
    private val AUDIO_EXTS = setOf("mp3", "wav", "ogg", "m4a", "flac", "aac", "opus", "wma")
    private val VIDEO_EXTS = setOf("mp4", "mkv", "avi", "mov", "webm", "3gp", "flv")
    private val TEXT_EXTS = setOf(
      "txt", "md", "json", "xml", "kt", "java", "py", "js", "ts", "html", "css",
      "csv", "log", "ini", "conf", "yaml", "yml", "properties", "gradle", "sh", "c", "cpp", "h"
    )
    private val ARCHIVE_EXTS = setOf("zip", "rar", "7z", "tar", "gz", "bz2", "xz")

    fun categorizeFile(file: File): FileCategory {
      if (file.isDirectory) return FileCategory.FOLDER
      return when (file.extension.lowercase()) {
        in IMAGE_EXTS -> FileCategory.IMAGE
        in AUDIO_EXTS -> FileCategory.AUDIO
        in VIDEO_EXTS -> FileCategory.VIDEO
        in TEXT_EXTS -> FileCategory.TEXT
        in ARCHIVE_EXTS -> FileCategory.ARCHIVE
        "apk" -> FileCategory.APK
        "pdf" -> FileCategory.PDF
        else -> FileCategory.OTHER
      }
    }

    fun getMimeType(file: File): String {
      val ext = file.extension.lowercase()
      return MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "*/*"
    }

    fun formatBytes(bytes: Long): String {
      if (bytes <= 0L) return "0 B"
      val units = arrayOf("B", "KB", "MB", "GB", "TB")
      val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt().coerceIn(0, units.lastIndex)
      val value = bytes / Math.pow(1024.0, digitGroups.toDouble())
      val fmt = if (digitGroups >= 2) DecimalFormat("#.##") else DecimalFormat("#.#")
      return "${fmt.format(value)} ${units[digitGroups]}"
    }

    fun formatCompactGb(bytes: Long): String {
      val gb = bytes.toDouble() / (1024.0 * 1024.0 * 1024.0)
      return if (gb >= 1.0) {
        "${DecimalFormat("#.#").format(gb)} GB"
      } else {
        formatBytes(bytes)
      }
    }
  }
}
