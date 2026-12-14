package com.example.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppThemeMode
import com.example.data.CleanReport
import com.example.data.ClipboardMode
import com.example.data.FileCategory
import com.example.data.FileClipboard
import com.example.data.FileItem
import com.example.data.FileRepository
import com.example.data.InstalledAppInfo
import com.example.data.LibraryCategory
import com.example.data.LocalWifiFileServer
import com.example.data.MainTab
import com.example.data.RecycleBinItem
import com.example.data.SortOption
import com.example.data.StartupDirectory
import com.example.data.StorageStats
import com.example.data.ThemePreferencesRepository
import com.example.data.UserPreferences
import com.example.data.WifiServerState
import com.example.data.ZipCompressRequest
import com.example.data.ZipPreviewInfo
import com.example.player.AudioPlayerManager
import com.example.player.AudioPlayerState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

sealed interface FilesDestination {
  data object LocationsRoot : FilesDestination
  data class DirectoryBrowser(val directory: File, val rootTitle: String) : FilesDestination
  data class CategoryBrowser(val category: LibraryCategory) : FilesDestination
  data object AppsManager : FilesDestination
  data object RecycleBin : FilesDestination
  data class SearchResults(val query: String) : FilesDestination
}

sealed interface ActiveViewer {
  data class PictureViewer(val images: List<FileItem>, val initialIndex: Int) : ActiveViewer
  data class TextEditor(val file: File, val initialContent: String) : ActiveViewer
}

data class MountedSafFolder(
  val name: String,
  val uri: Uri,
)

data class MainUiState(
  val currentTab: MainTab = MainTab.HOME,
  val filesDestination: FilesDestination = FilesDestination.LocationsRoot,
  val storageStats: StorageStats = StorageStats(),
  val hasAllFilesAccess: Boolean = false,
  val hasSdCard: Boolean = false,
  val directoryFiles: List<FileItem> = emptyList(),
  val isLoadingDirectory: Boolean = false,
  val selectedPaths: Set<String> = emptySet(),
  val clipboard: FileClipboard? = null,
  val categoryFiles: List<FileItem> = emptyList(),
  val isLoadingCategory: Boolean = false,
  val libraryCounts: Map<LibraryCategory, Int> = emptyMap(),
  val installedApps: List<InstalledAppInfo> = emptyList(),
  val includeSystemApps: Boolean = false,
  val isLoadingApps: Boolean = false,
  val recycleBinItems: List<RecycleBinItem> = emptyList(),
  val searchQuery: String = "",
  val searchResults: List<FileItem> = emptyList(),
  val activeViewer: ActiveViewer? = null,
  val showCleanSheet: Boolean = false,
  val cleanReport: CleanReport? = null,
  val isAnalyzingClean: Boolean = false,
  val mountedSafFolders: List<MountedSafFolder> = emptyList(),
  val pendingExtractZip: ZipPreviewInfo? = null,
  val isExtractingZip: Boolean = false,
  val pendingCompressZip: ZipCompressRequest? = null,
  val isCompressingZip: Boolean = false,
  val snackbarMessage: String? = null,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

  val repository = FileRepository(application)
  private val prefsRepo = ThemePreferencesRepository(application)
  val audioPlayer = AudioPlayerManager.getInstance(application)
  private val wifiServer = LocalWifiFileServer(application)

  val userPreferences: StateFlow<UserPreferences> =
    prefsRepo.preferencesFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.Eagerly,
      initialValue = UserPreferences(),
    )

  val audioState: StateFlow<AudioPlayerState> = audioPlayer.state
  val wifiServerState: StateFlow<WifiServerState> = wifiServer.state

  private val _uiState = MutableStateFlow(MainUiState())
  val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

  private var lastDirectoryRoot: File = repository.getMainStorageRoot()

  init {
    viewModelScope.launch {
      repository.ensureStarterWorkspace()
      val initialPrefs = prefsRepo.preferencesFlow.first()
      when (initialPrefs.startupDirectory) {
        StartupDirectory.INTERNAL -> openMainStorage()
        StartupDirectory.EXTERNAL -> {
          val sd = repository.getSdCardRoot()
          if (sd != null) {
            lastDirectoryRoot = sd
            openDirectory(sd, "SD Card")
          } else {
            postMessage("External storage (SD Card) not detected; showing Home.")
          }
        }
        StartupDirectory.HOME -> Unit
      }
      refreshAllStats()
    }
  }

  fun refreshAllStats() {
    viewModelScope.launch {
      val stats = repository.getStorageStats()
      val hasAccess = repository.hasAllFilesAccess()
      val sdRoot = repository.getSdCardRoot()
      val counts = repository.getLibraryCounts()
      _uiState.update {
        it.copy(
          storageStats = stats,
          hasAllFilesAccess = hasAccess,
          hasSdCard = sdRoot != null,
          libraryCounts = counts,
        )
      }
    }
  }

  fun selectTab(tab: MainTab) {
    _uiState.update {
      it.copy(
        currentTab = tab,
        selectedPaths = emptySet(),
      )
    }
  }

  fun toggleGridView() {
    viewModelScope.launch {
      prefsRepo.setGridView(!userPreferences.value.isGridView)
    }
  }

  fun setGridView(enabled: Boolean) {
    viewModelScope.launch {
      prefsRepo.setGridView(enabled)
    }
  }

  fun setGridColumns(columns: Int) {
    viewModelScope.launch {
      prefsRepo.setGridColumns(columns)
    }
  }

  fun toggleShowHiddenFiles() {
    viewModelScope.launch {
      prefsRepo.setShowHiddenFiles(!userPreferences.value.showHiddenFiles)
      reloadCurrentView()
    }
  }

  fun setSortOption(sort: SortOption) {
    viewModelScope.launch {
      prefsRepo.setSortOption(sort)
      reloadCurrentView()
    }
  }

  fun setThemeMode(mode: AppThemeMode) {
    viewModelScope.launch {
      prefsRepo.setThemeMode(mode)
    }
  }

  fun setCustomThemeColor(argb: Long?) {
    viewModelScope.launch {
      prefsRepo.setCustomThemeColor(argb)
    }
  }

  fun setCustomFolderColor(argb: Long?) {
    viewModelScope.launch {
      prefsRepo.setCustomFolderColor(argb)
    }
  }

  fun setCustomBackgroundColor(argb: Long?) {
    viewModelScope.launch {
      prefsRepo.setCustomBackgroundColor(argb)
    }
  }

  fun toggleBuiltInImageViewer() {
    viewModelScope.launch {
      prefsRepo.setUseBuiltInImageViewer(!userPreferences.value.useBuiltInImageViewer)
    }
  }

  fun toggleBuiltInAudioPlayer() {
    viewModelScope.launch {
      val next = !userPreferences.value.useBuiltInAudioPlayer
      prefsRepo.setUseBuiltInAudioPlayer(next)
      if (!next && audioState.value.currentTrack != null) {
        audioPlayer.stopAndDismiss()
      }
    }
  }

  fun setStartupDirectory(directory: StartupDirectory) {
    viewModelScope.launch {
      prefsRepo.setStartupDirectory(directory)
    }
  }

  fun toggleRecycleBinEnabled() {
    viewModelScope.launch {
      val next = !userPreferences.value.recycleBinEnabled
      prefsRepo.setRecycleBinEnabled(next)
      if (!next && _uiState.value.filesDestination is FilesDestination.RecycleBin) {
        _uiState.update { it.copy(filesDestination = FilesDestination.LocationsRoot) }
      }
    }
  }

  // --- Navigation into Storage / Categories ---

  fun openMainStorage() {
    val root = repository.getMainStorageRoot()
    lastDirectoryRoot = root
    openDirectory(root, "Internal Storage")
  }

  fun openAppWorkspace() {
    val ws = repository.appWorkspaceDir
    lastDirectoryRoot = ws
    openDirectory(ws, "Workspace")
  }

  fun openLocker() {
    val locker = repository.lockerDir
    lastDirectoryRoot = locker
    openDirectory(locker, "Private Locker")
  }

  fun openSdCard() {
    val sd = repository.getSdCardRoot()
    if (sd != null) {
      lastDirectoryRoot = sd
      openDirectory(sd, "SD Card")
    } else {
      postMessage("No physical SD Card detected. You can mount an external drive below.")
    }
  }

  fun openDownloads() {
    val dl = repository.getDownloadsDir()
    lastDirectoryRoot = dl
    openDirectory(dl, "Downloads")
  }

  fun openDirectory(directory: File, rootTitle: String? = null) {
    val title = rootTitle
      ?: (_uiState.value.filesDestination as? FilesDestination.DirectoryBrowser)?.rootTitle
      ?: directory.name
    _uiState.update {
      it.copy(
        currentTab = MainTab.FILES,
        filesDestination = FilesDestination.DirectoryBrowser(directory, title),
        isLoadingDirectory = true,
        selectedPaths = emptySet(),
      )
    }
    viewModelScope.launch {
      val prefs = userPreferences.value
      val files = repository.listFiles(directory, prefs.showHiddenFiles, prefs.sortOption)
      _uiState.update {
        it.copy(
          directoryFiles = files,
          isLoadingDirectory = false,
          hasAllFilesAccess = repository.hasAllFilesAccess(),
        )
      }
    }
  }

  fun openLibraryCategory(category: LibraryCategory) {
    _uiState.update {
      it.copy(
        currentTab = MainTab.FILES,
        filesDestination = FilesDestination.CategoryBrowser(category),
        isLoadingCategory = true,
        selectedPaths = emptySet(),
      )
    }
    viewModelScope.launch {
      val files = repository.listLibraryFiles(category)
      _uiState.update { it.copy(categoryFiles = files, isLoadingCategory = false) }
    }
  }

  fun openAppsManager() {
    _uiState.update {
      it.copy(
        currentTab = MainTab.FILES,
        filesDestination = FilesDestination.AppsManager,
        isLoadingApps = true,
      )
    }
    loadApps(_uiState.value.includeSystemApps)
  }

  fun toggleIncludeSystemApps() {
    val next = !_uiState.value.includeSystemApps
    _uiState.update { it.copy(includeSystemApps = next, isLoadingApps = true) }
    loadApps(next)
  }

  private fun loadApps(includeSystem: Boolean) {
    viewModelScope.launch {
      val apps = repository.listInstalledApps(includeSystem)
      _uiState.update { it.copy(installedApps = apps, isLoadingApps = false) }
    }
  }

  fun openRecycleBin() {
    if (!userPreferences.value.recycleBinEnabled) {
      postMessage("Recycle Bin is turned off in Settings")
      return
    }
    _uiState.update {
      it.copy(
        currentTab = MainTab.FILES,
        filesDestination = FilesDestination.RecycleBin,
      )
    }
    reloadRecycleBin()
  }

  private fun reloadRecycleBin() {
    viewModelScope.launch {
      val items = repository.listRecycleBinItems()
      _uiState.update { it.copy(recycleBinItems = items) }
      refreshAllStats()
    }
  }

  fun navigateUpInFiles(): Boolean {
    if (_uiState.value.selectedPaths.isNotEmpty()) {
      _uiState.update { it.copy(selectedPaths = emptySet()) }
      return true
    }
    return when (val dest = _uiState.value.filesDestination) {
      is FilesDestination.LocationsRoot -> false
      is FilesDestination.DirectoryBrowser -> {
        val parent = dest.directory.parentFile
        val isAtRoot = dest.directory.absolutePath == lastDirectoryRoot.absolutePath ||
          dest.directory.absolutePath == repository.appWorkspaceDir.absolutePath ||
          dest.directory.absolutePath == repository.lockerDir.absolutePath ||
          dest.directory.absolutePath == repository.getMainStorageRoot().absolutePath ||
          dest.directory.absolutePath == repository.getDownloadsDir().absolutePath ||
          parent == null || !parent.canRead()
        if (isAtRoot) {
          _uiState.update { it.copy(filesDestination = FilesDestination.LocationsRoot) }
        } else {
          openDirectory(parent, dest.rootTitle)
        }
        true
      }
      is FilesDestination.CategoryBrowser,
      is FilesDestination.AppsManager,
      is FilesDestination.RecycleBin,
      is FilesDestination.SearchResults -> {
        _uiState.update {
          it.copy(
            filesDestination = FilesDestination.LocationsRoot,
            searchQuery = "",
          )
        }
        true
      }
    }
  }

  // --- Search ---

  fun updateSearchQuery(query: String) {
    _uiState.update { it.copy(searchQuery = query) }
    if (query.isBlank()) {
      _uiState.update { it.copy(searchResults = emptyList()) }
      return
    }
    viewModelScope.launch {
      val results = repository.searchFiles(
        root = repository.getMainStorageRoot(),
        query = query,
        showHidden = userPreferences.value.showHiddenFiles,
      )
      _uiState.update {
        it.copy(searchResults = results)
      }
    }
  }

  fun submitSearchToFilesTab() {
    val q = _uiState.value.searchQuery.trim()
    if (q.isEmpty()) return
    _uiState.update {
      it.copy(
        currentTab = MainTab.FILES,
        filesDestination = FilesDestination.SearchResults(q),
      )
    }
  }

  // --- File Selection & Operations ---

  fun toggleFileSelection(path: String) {
    _uiState.update { state ->
      val next = state.selectedPaths.toMutableSet()
      if (!next.add(path)) next.remove(path)
      state.copy(selectedPaths = next)
    }
  }

  fun clearSelection() {
    _uiState.update { it.copy(selectedPaths = emptySet()) }
  }

  fun selectAllInCurrentDir() {
    _uiState.update { state ->
      state.copy(selectedPaths = state.directoryFiles.map { it.path }.toSet())
    }
  }

  fun createFolder(name: String) {
    val dir = (_uiState.value.filesDestination as? FilesDestination.DirectoryBrowser)?.directory
      ?: repository.appWorkspaceDir
    viewModelScope.launch {
      repository.createFolder(dir, name)
        .onSuccess {
          postMessage("Created folder \"$name\"")
          reloadCurrentView()
        }
        .onFailure { postMessage(it.message ?: "Unable to create folder") }
    }
  }

  fun createAndOpenTextFile(name: String) {
    val dir = (_uiState.value.filesDestination as? FilesDestination.DirectoryBrowser)?.directory
      ?: repository.appWorkspaceDir
    viewModelScope.launch {
      repository.createTextFile(dir, name, "")
        .onSuccess { file ->
          reloadCurrentView()
          openTextFile(file)
        }
        .onFailure { postMessage(it.message ?: "Unable to create file") }
    }
  }

  fun renameFile(item: FileItem, newName: String) {
    viewModelScope.launch {
      repository.renameFile(item.file, newName)
        .onSuccess {
          postMessage("Renamed to \"$newName\"")
          reloadCurrentView()
        }
        .onFailure { postMessage(it.message ?: "Rename failed") }
    }
  }

  fun setClipboard(items: List<FileItem>, mode: ClipboardMode) {
    _uiState.update {
      it.copy(
        clipboard = FileClipboard(items, mode),
        selectedPaths = emptySet(),
      )
    }
    postMessage("${items.size} item(s) ready to ${if (mode == ClipboardMode.COPY) "copy" else "move"}")
  }

  fun pasteClipboardHere() {
    val cb = _uiState.value.clipboard ?: return
    val target = (_uiState.value.filesDestination as? FilesDestination.DirectoryBrowser)?.directory ?: return
    viewModelScope.launch {
      repository.copyOrMoveFiles(
        items = cb.files.map { it.file },
        targetDir = target,
        move = cb.mode == ClipboardMode.MOVE,
      ).onSuccess { count ->
        _uiState.update { it.copy(clipboard = null) }
        postMessage("${if (cb.mode == ClipboardMode.COPY) "Copied" else "Moved"} $count item(s)")
        reloadCurrentView()
        refreshAllStats()
      }.onFailure {
        postMessage(it.message ?: "Operation failed")
      }
    }
  }

  fun clearClipboard() {
    _uiState.update { it.copy(clipboard = null) }
  }

  fun moveToLocker(items: List<FileItem>) {
    viewModelScope.launch {
      repository.copyOrMoveFiles(
        items = items.map { it.file },
        targetDir = repository.lockerDir,
        move = true,
      ).onSuccess { count ->
        _uiState.update { it.copy(selectedPaths = emptySet()) }
        postMessage("Moved $count item(s) to Private Locker")
        reloadCurrentView()
        refreshAllStats()
      }.onFailure {
        postMessage(it.message ?: "Unable to move to Locker")
      }
    }
  }

  fun moveSelectedToRecycleBin(items: List<FileItem>) {
    val files = items.map { it.file }
    viewModelScope.launch {
      if (userPreferences.value.recycleBinEnabled) {
        repository.moveToRecycleBin(files)
          .onSuccess { count ->
            _uiState.update { it.copy(selectedPaths = emptySet()) }
            postMessage("Moved $count item(s) to Recycle Bin")
            reloadCurrentView()
            refreshAllStats()
          }
          .onFailure { postMessage(it.message ?: "Delete failed") }
      } else {
        repository.deleteFilesPermanently(files)
          .onSuccess { count ->
            _uiState.update { it.copy(selectedPaths = emptySet()) }
            postMessage("Permanently deleted $count item(s)")
            reloadCurrentView()
            refreshAllStats()
          }
          .onFailure { postMessage(it.message ?: "Delete failed") }
      }
    }
  }

  fun extractArchive(item: FileItem) {
    viewModelScope.launch {
      repository.inspectZip(item.file)
        .onSuccess { preview ->
          _uiState.update { it.copy(pendingExtractZip = preview, isExtractingZip = false) }
        }
        .onFailure {
          postMessage(it.message ?: "Unable to read ${item.name}")
        }
    }
  }

  fun dismissZipExtractDialog() {
    if (_uiState.value.isExtractingZip) return
    _uiState.update { it.copy(pendingExtractZip = null) }
  }

  fun confirmExtractZip(
    zipFile: File,
    extractToWorkspace: Boolean,
    createSubfolder: Boolean,
  ) {
    val targetDir = if (extractToWorkspace) {
      repository.getExtractedWorkspaceDir()
    } else {
      zipFile.parentFile ?: repository.getExtractedWorkspaceDir()
    }
    _uiState.update { it.copy(isExtractingZip = true) }
    viewModelScope.launch {
      repository.extractZip(zipFile, targetDir, createSubfolder)
        .onSuccess { result ->
          _uiState.update { it.copy(pendingExtractZip = null, isExtractingZip = false) }
          postMessage("Extracted ${result.extractedFiles} file(s) to ${result.outputDirectory.name}")
          openDirectory(result.outputDirectory, result.outputDirectory.name)
          refreshAllStats()
        }
        .onFailure { err ->
          _uiState.update { it.copy(isExtractingZip = false) }
          postMessage(err.message ?: "Unable to extract archive")
        }
    }
  }

  fun requestCompressZip(items: List<FileItem>) {
    if (items.isEmpty()) return
    val suggestedName = if (items.size == 1) {
      val item = items.first()
      val base = if (item.isDirectory) item.name else item.file.nameWithoutExtension.ifBlank { item.name }
      "$base.zip"
    } else {
      val parentName = items.first().file.parentFile?.name?.takeIf { it.isNotBlank() } ?: "Archive"
      "${parentName}_bundle.zip"
    }
    val canWriteParent = items.first().file.parentFile?.canWrite() == true
    _uiState.update {
      it.copy(
        pendingCompressZip = ZipCompressRequest(
          items = items,
          suggestedName = suggestedName,
          canWriteParent = canWriteParent,
        ),
        isCompressingZip = false,
      )
    }
  }

  fun dismissCompressZipDialog() {
    if (_uiState.value.isCompressingZip) return
    _uiState.update { it.copy(pendingCompressZip = null) }
  }

  fun confirmCompressZip(
    items: List<FileItem>,
    archiveName: String,
    saveToWorkspace: Boolean,
  ) {
    val parentDir = items.firstOrNull()?.file?.parentFile
    val targetDir = if (saveToWorkspace || parentDir == null) {
      repository.appWorkspaceDir
    } else {
      parentDir
    }
    _uiState.update { it.copy(isCompressingZip = true) }
    viewModelScope.launch {
      repository.compressToZip(items.map { it.file }, targetDir, archiveName)
        .onSuccess { result ->
          _uiState.update {
            it.copy(
              pendingCompressZip = null,
              isCompressingZip = false,
              selectedPaths = emptySet(),
            )
          }
          postMessage("Created ${result.zipFile.name} (${result.fileCount} file(s))")
          val currentDir = (_uiState.value.filesDestination as? FilesDestination.DirectoryBrowser)?.directory
          if (currentDir?.absolutePath == targetDir.absolutePath) {
            reloadCurrentView()
          } else {
            openDirectory(targetDir, targetDir.name)
          }
          refreshAllStats()
        }
        .onFailure { err ->
          _uiState.update { it.copy(isCompressingZip = false) }
          postMessage(err.message ?: "Unable to compress to ZIP")
        }
    }
  }

  fun restoreRecycleItem(item: RecycleBinItem) {
    viewModelScope.launch {
      repository.restoreFromRecycleBin(item)
        .onSuccess {
          postMessage("Restored \"${item.originalName}\"")
          reloadRecycleBin()
        }
        .onFailure { postMessage(it.message ?: "Restore failed") }
    }
  }

  fun deleteRecycleItemPermanently(item: RecycleBinItem) {
    viewModelScope.launch {
      repository.deletePermanently(item)
        .onSuccess {
          postMessage("Permanently deleted \"${item.originalName}\"")
          reloadRecycleBin()
        }
        .onFailure { postMessage(it.message ?: "Delete failed") }
    }
  }

  fun emptyRecycleBin() {
    viewModelScope.launch {
      repository.emptyRecycleBin()
        .onSuccess { count ->
          postMessage("Emptied $count item(s) from Recycle Bin")
          reloadRecycleBin()
        }
    }
  }

  // --- Opening Files in Built-in Viewers ---

  fun openFileItem(item: FileItem, siblingPool: List<FileItem>) {
    if (item.isDirectory) {
      openDirectory(item.file)
      return
    }
    when (item.category) {
      FileCategory.AUDIO -> {
        if (userPreferences.value.useBuiltInAudioPlayer) {
          val audioTracks = siblingPool.filter { it.category == FileCategory.AUDIO }
            .ifEmpty { listOf(item) }
          audioPlayer.playTrack(item, audioTracks, expandPlayer = true)
        } else {
          launchExternalViewer(item.file)
        }
      }
      FileCategory.IMAGE -> {
        if (userPreferences.value.useBuiltInImageViewer) {
          val images = siblingPool.filter { it.category == FileCategory.IMAGE }
            .ifEmpty { listOf(item) }
          val index = images.indexOfFirst { it.path == item.path }.coerceAtLeast(0)
          _uiState.update { it.copy(activeViewer = ActiveViewer.PictureViewer(images, index)) }
        } else {
          launchExternalViewer(item.file)
        }
      }
      FileCategory.TEXT -> {
        openTextFile(item.file)
      }
      FileCategory.ARCHIVE -> {
        if (item.extension == "zip") {
          extractArchive(item)
        } else {
          launchExternalViewer(item.file)
        }
      }
      else -> {
        launchExternalViewer(item.file)
      }
    }
  }

  fun openTextFile(file: File) {
    viewModelScope.launch {
      repository.readTextContent(file)
        .onSuccess { text ->
          _uiState.update { it.copy(activeViewer = ActiveViewer.TextEditor(file, text)) }
        }
        .onFailure { postMessage(it.message ?: "Unable to read text file") }
    }
  }

  fun saveEditedText(file: File, newContent: String, onSaved: () -> Unit = {}) {
    viewModelScope.launch {
      repository.saveTextContent(file, newContent)
        .onSuccess {
          _uiState.update { state ->
            val updatedViewer = (state.activeViewer as? ActiveViewer.TextEditor)?.copy(initialContent = newContent)
            state.copy(activeViewer = updatedViewer)
          }
          postMessage("Saved ${file.name}")
          reloadCurrentView()
          onSaved()
        }
        .onFailure { postMessage(it.message ?: "Failed to save file") }
    }
  }

  fun closeActiveViewer() {
    _uiState.update { it.copy(activeViewer = null) }
  }

  fun deleteImageFromViewer(item: FileItem) {
    val useRecycleBin = userPreferences.value.recycleBinEnabled
    viewModelScope.launch {
      val result = if (useRecycleBin) {
        repository.moveToRecycleBin(listOf(item.file))
      } else {
        repository.deleteFilesPermanently(listOf(item.file))
      }
      result.onSuccess {
        val viewer = _uiState.value.activeViewer as? ActiveViewer.PictureViewer
        if (viewer != null) {
          val remaining = viewer.images.filter { it.path != item.path }
          if (remaining.isEmpty()) {
            _uiState.update { it.copy(activeViewer = null) }
          } else {
            val nextIndex = viewer.initialIndex.coerceIn(0, remaining.lastIndex)
            _uiState.update { it.copy(activeViewer = ActiveViewer.PictureViewer(remaining, nextIndex)) }
          }
        }
        postMessage(
          if (useRecycleBin) "Moved ${item.name} to Recycle Bin"
          else "Permanently deleted ${item.name}"
        )
        reloadCurrentView()
        refreshAllStats()
      }
    }
  }

  private fun launchExternalViewer(file: File) {
    val ctx = getApplication<Application>()
    try {
      val intent = repository.createOpenIntent(file).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      ctx.startActivity(intent)
    } catch (_: Exception) {
      if (file.length() < 512 * 1024L) {
        openTextFile(file)
      } else {
        postMessage("No app found to open ${file.name}")
      }
    }
  }

  fun shareFile(file: File) {
    val ctx = getApplication<Application>()
    try {
      val intent = Intent.createChooser(repository.createShareIntent(file), "Share ${file.name}").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      ctx.startActivity(intent)
    } catch (_: Exception) {
      postMessage("Unable to share ${file.name}")
    }
  }

  fun launchApp(packageName: String) {
    val ctx = getApplication<Application>()
    val intent = ctx.packageManager.getLaunchIntentForPackage(packageName)
    if (intent != null) {
      intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      ctx.startActivity(intent)
    } else {
      openAppInfo(packageName)
    }
  }

  fun openAppInfo(packageName: String) {
    val ctx = getApplication<Application>()
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
      data = Uri.parse("package:$packageName")
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    ctx.startActivity(intent)
  }

  fun openAllFilesAccessSettings() {
    val ctx = getApplication<Application>()
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
        data = Uri.parse("package:${ctx.packageName}")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      ctx.startActivity(intent)
    }
  }

  // --- Storage Cleaner ---

  fun openCleanerSheet() {
    _uiState.update { it.copy(showCleanSheet = true, isAnalyzingClean = true) }
    viewModelScope.launch {
      val report = repository.analyzeCleanable()
      _uiState.update { it.copy(cleanReport = report, isAnalyzingClean = false) }
    }
  }

  fun closeCleanerSheet() {
    _uiState.update { it.copy(showCleanSheet = false) }
  }

  fun runCleaner(
    cleanCache: Boolean,
    cleanTemp: Boolean,
    cleanEmptyFolders: Boolean,
    cleanRecycleBin: Boolean,
  ) {
    val report = _uiState.value.cleanReport ?: return
    viewModelScope.launch {
      val freed = repository.executeClean(
        cleanCache = cleanCache,
        cleanTemp = cleanTemp,
        cleanEmptyFolders = cleanEmptyFolders,
        cleanRecycleBin = cleanRecycleBin,
        report = report,
      )
      _uiState.update { it.copy(showCleanSheet = false) }
      postMessage("Cleaned ${FileRepository.formatBytes(freed)}")
      reloadCurrentView()
      refreshAllStats()
    }
  }

  // --- Network & SAF ---

  fun toggleWifiFileServer(shareWorkspaceOnly: Boolean = false) {
    if (wifiServer.state.value.isRunning) {
      wifiServer.stop()
      postMessage("Wi-Fi File Share stopped")
    } else {
      val root = if (shareWorkspaceOnly) repository.appWorkspaceDir else repository.getMainStorageRoot()
      wifiServer.start(root, viewModelScope)
    }
  }

  fun addMountedSafFolder(uri: Uri) {
    val ctx = getApplication<Application>()
    try {
      ctx.contentResolver.takePersistableUriPermission(
        uri,
        Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
      )
    } catch (_: Exception) {
    }
    val name = uri.lastPathSegment?.substringAfterLast(':')?.ifBlank { "External Folder" } ?: "External Folder"
    _uiState.update { state ->
      val updated = (state.mountedSafFolders + MountedSafFolder(name, uri)).distinctBy { it.uri }
      state.copy(mountedSafFolders = updated)
    }
    postMessage("Mounted \"$name\"")
  }

  fun reloadCurrentView() {
    when (val dest = _uiState.value.filesDestination) {
      is FilesDestination.DirectoryBrowser -> openDirectory(dest.directory, dest.rootTitle)
      is FilesDestination.CategoryBrowser -> openLibraryCategory(dest.category)
      is FilesDestination.RecycleBin -> reloadRecycleBin()
      is FilesDestination.AppsManager -> loadApps(_uiState.value.includeSystemApps)
      is FilesDestination.SearchResults -> updateSearchQuery(dest.query)
      FilesDestination.LocationsRoot -> Unit
    }
    refreshAllStats()
  }

  fun postMessage(msg: String) {
    _uiState.update { it.copy(snackbarMessage = msg) }
  }

  fun consumeMessage() {
    _uiState.update { it.copy(snackbarMessage = null) }
  }

  override fun onCleared() {
    super.onCleared()
    wifiServer.stop()
  }
}
