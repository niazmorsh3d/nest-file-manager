package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SdCard
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.AudioFile
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material.icons.outlined.SelectAll
import androidx.compose.material.icons.outlined.VideoFile
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import coil.compose.AsyncImage
import com.example.data.ClipboardMode
import com.example.data.FileCategory
import com.example.data.FileClipboard
import com.example.data.FileItem
import com.example.data.FileRepository
import com.example.data.InstalledAppInfo
import com.example.data.LibraryCategory
import com.example.data.RecycleBinItem
import com.example.data.SortOption
import com.example.data.UserPreferences
import com.example.data.ZipCompressRequest
import com.example.data.ZipPreviewInfo
import com.example.ui.FilesDestination
import com.example.ui.MainUiState
import com.example.ui.theme.LocalAppPalette
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FilesTabContent(
  uiState: MainUiState,
  prefs: UserPreferences,
  onOpenMainStorage: () -> Unit,
  onOpenAppWorkspace: () -> Unit,
  onOpenSdCard: () -> Unit,
  onOpenDownloads: () -> Unit,
  onOpenApps: () -> Unit,
  onOpenLocker: () -> Unit,
  onOpenRecycleBin: () -> Unit,
  onNavigateUp: () -> Boolean,
  onOpenFileOrFolder: (FileItem, List<FileItem>) -> Unit,
  onToggleSelect: (String) -> Unit,
  onClearSelection: () -> Unit,
  onSelectAll: () -> Unit,
  onSetGridView: (Boolean) -> Unit,
  onToggleHiddenFiles: () -> Unit,
  onSelectSort: (SortOption) -> Unit,
  onCreateNewFolder: () -> Unit,
  onCreateNewTextFile: () -> Unit,
  onRefresh: () -> Unit,
  onRenameFile: (FileItem, String) -> Unit,
  onCopyOrMove: (List<FileItem>, ClipboardMode) -> Unit,
  onMoveToLocker: (List<FileItem>) -> Unit,
  onPasteHere: () -> Unit,
  onClearClipboard: () -> Unit,
  onDeleteToRecycleBin: (List<FileItem>) -> Unit,
  onOpenInTextEditor: (File) -> Unit,
  onShareFile: (File) -> Unit,
  onExtractZip: (FileItem) -> Unit,
  onCompressZip: (List<FileItem>) -> Unit,
  onRestoreRecycleItem: (RecycleBinItem) -> Unit,
  onDeleteForeverRecycleItem: (RecycleBinItem) -> Unit,
  onEmptyRecycleBin: () -> Unit,
  onToggleSystemApps: () -> Unit,
  onLaunchApp: (String) -> Unit,
  onOpenAppInfo: (String) -> Unit,
  onRequestAllFilesAccess: () -> Unit,
) {
  BackHandler(enabled = uiState.filesDestination !is FilesDestination.LocationsRoot) {
    onNavigateUp()
  }

  Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
    when (val dest = uiState.filesDestination) {
      is FilesDestination.LocationsRoot -> {
        FilesLocationsRoot(
          hasSdCard = uiState.hasSdCard,
          recycleBinEnabled = prefs.recycleBinEnabled,
          recycleBinCount = uiState.storageStats.recycleBinCount,
          onOpenMainStorage = onOpenMainStorage,
          onOpenSdCard = onOpenSdCard,
          onOpenDownloads = onOpenDownloads,
          onOpenApps = onOpenApps,
          onOpenLocker = onOpenLocker,
          onOpenRecycleBin = onOpenRecycleBin,
          onOpenWorkspace = onOpenAppWorkspace,
        )
      }

      is FilesDestination.DirectoryBrowser -> {
        DirectoryBrowserView(
          title = dest.rootTitle,
          directory = dest.directory,
          files = uiState.directoryFiles,
          isLoading = uiState.isLoadingDirectory,
          hasAllFilesAccess = uiState.hasAllFilesAccess,
          selectedPaths = uiState.selectedPaths,
          clipboard = uiState.clipboard,
          prefs = prefs,
          onNavigateUp = { onNavigateUp() },
          onOpenAppWorkspace = onOpenAppWorkspace,
          onRequestAllFilesAccess = onRequestAllFilesAccess,
          onOpenItem = { item -> onOpenFileOrFolder(item, uiState.directoryFiles) },
          onToggleSelect = onToggleSelect,
          onClearSelection = onClearSelection,
          onSelectAll = onSelectAll,
          onSetGridView = onSetGridView,
          onToggleHiddenFiles = onToggleHiddenFiles,
          onSelectSort = onSelectSort,
          onCreateNewFolder = onCreateNewFolder,
          onCreateNewTextFile = onCreateNewTextFile,
          onRefresh = onRefresh,
          onRenameFile = onRenameFile,
          onCopyOrMove = onCopyOrMove,
          onMoveToLocker = onMoveToLocker,
          onPasteHere = onPasteHere,
          onClearClipboard = onClearClipboard,
          onDeleteToRecycleBin = onDeleteToRecycleBin,
          onOpenInTextEditor = onOpenInTextEditor,
          onShareFile = onShareFile,
          onExtractZip = onExtractZip,
          onCompressZip = onCompressZip,
        )
      }

      is FilesDestination.CategoryBrowser -> {
        CategoryBrowserView(
          category = dest.category,
          files = uiState.categoryFiles,
          isLoading = uiState.isLoadingCategory,
          recycleBinEnabled = prefs.recycleBinEnabled,
          onBack = { onNavigateUp() },
          onOpenFile = { item -> onOpenFileOrFolder(item, uiState.categoryFiles) },
          onOpenInTextEditor = onOpenInTextEditor,
          onShareFile = onShareFile,
          onMoveToLocker = onMoveToLocker,
          onDeleteToRecycleBin = onDeleteToRecycleBin,
          onExtractZip = onExtractZip,
          onCompressZip = onCompressZip,
        )
      }

      is FilesDestination.AppsManager -> {
        AppsManagerView(
          apps = uiState.installedApps,
          isLoading = uiState.isLoadingApps,
          includeSystemApps = uiState.includeSystemApps,
          onToggleSystemApps = onToggleSystemApps,
          onBack = { onNavigateUp() },
          onLaunchApp = onLaunchApp,
          onAppInfo = onOpenAppInfo,
        )
      }

      is FilesDestination.RecycleBin -> {
        RecycleBinView(
          items = uiState.recycleBinItems,
          onBack = { onNavigateUp() },
          onRestore = onRestoreRecycleItem,
          onDeleteForever = onDeleteForeverRecycleItem,
          onEmptyAll = onEmptyRecycleBin,
        )
      }

      is FilesDestination.SearchResults -> {
        SearchResultsView(
          query = dest.query,
          results = uiState.searchResults,
          recycleBinEnabled = prefs.recycleBinEnabled,
          onBack = { onNavigateUp() },
          onOpenItem = { item -> onOpenFileOrFolder(item, uiState.searchResults) },
          onOpenInTextEditor = onOpenInTextEditor,
          onShareFile = onShareFile,
          onExtractZip = onExtractZip,
          onCompressZip = onCompressZip,
        )
      }
    }
  }
}

private data class LocationEntry(
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
  val onClick: () -> Unit,
  val tag: String,
)

@Composable
private fun FilesLocationsRoot(
  hasSdCard: Boolean,
  recycleBinEnabled: Boolean,
  recycleBinCount: Int,
  onOpenMainStorage: () -> Unit,
  onOpenSdCard: () -> Unit,
  onOpenDownloads: () -> Unit,
  onOpenApps: () -> Unit,
  onOpenLocker: () -> Unit,
  onOpenRecycleBin: () -> Unit,
  onOpenWorkspace: () -> Unit,
) {
  val palette = LocalAppPalette.current
  val entries = buildList {
    add(LocationEntry("Internal Storage", "Browse device folders and files", Icons.Default.Smartphone, onOpenMainStorage, "loc_internal"))
    add(
      LocationEntry(
        "SD Card",
        if (hasSdCard) "Removable SD card storage" else "Tap to check removable storage",
        Icons.Default.SdCard,
        onOpenSdCard,
        "loc_sd",
      )
    )
    add(LocationEntry("Downloads", "Downloaded files and installers", Icons.Default.Download, onOpenDownloads, "loc_downloads"))
    add(LocationEntry("Workspace", "Starter music, images, and text notes", Icons.Outlined.FolderOpen, onOpenWorkspace, "loc_workspace"))
    add(LocationEntry("App Manager", "Inspect and launch installed apps", Icons.Default.Android, onOpenApps, "loc_apps"))
    add(LocationEntry("Private Locker", "Hidden & protected files", Icons.Default.Lock, onOpenLocker, "loc_locker"))
    if (recycleBinEnabled) {
      add(LocationEntry("Recycle Bin", "$recycleBinCount deleted item(s)", Icons.Default.Delete, onOpenRecycleBin, "loc_trash"))
    }
  }

  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      Text(
        text = "Files",
        color = palette.textPrimary,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(bottom = 6.dp),
      )
    }
    items(entries) { entry ->
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.cardSurface,
        border = BorderStroke(1.dp, palette.cardBorder),
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = entry.onClick)
            .testTag(entry.tag),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = palette.iconBoxBg,
            modifier = Modifier.size(44.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(entry.icon, contentDescription = entry.title, tint = palette.accentCyan)
            }
          }
          Spacer(Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(entry.title, color = palette.textPrimary, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold)
            Text(entry.subtitle, color = palette.textSecondary, fontSize = 12.5.sp)
          }
        }
      }
    }
  }
}

@Composable
private fun DirectoryBrowserView(
  title: String,
  directory: File,
  files: List<FileItem>,
  isLoading: Boolean,
  hasAllFilesAccess: Boolean,
  selectedPaths: Set<String>,
  clipboard: FileClipboard?,
  prefs: UserPreferences,
  onNavigateUp: () -> Unit,
  onOpenAppWorkspace: () -> Unit,
  onRequestAllFilesAccess: () -> Unit,
  onOpenItem: (FileItem) -> Unit,
  onToggleSelect: (String) -> Unit,
  onClearSelection: () -> Unit,
  onSelectAll: () -> Unit,
  onSetGridView: (Boolean) -> Unit,
  onToggleHiddenFiles: () -> Unit,
  onSelectSort: (SortOption) -> Unit,
  onCreateNewFolder: () -> Unit,
  onCreateNewTextFile: () -> Unit,
  onRefresh: () -> Unit,
  onRenameFile: (FileItem, String) -> Unit,
  onCopyOrMove: (List<FileItem>, ClipboardMode) -> Unit,
  onMoveToLocker: (List<FileItem>) -> Unit,
  onPasteHere: () -> Unit,
  onClearClipboard: () -> Unit,
  onDeleteToRecycleBin: (List<FileItem>) -> Unit,
  onOpenInTextEditor: (File) -> Unit,
  onShareFile: (File) -> Unit,
  onExtractZip: (FileItem) -> Unit,
  onCompressZip: (List<FileItem>) -> Unit,
) {
  val palette = LocalAppPalette.current
  var viewMenuExpanded by remember { mutableStateOf(false) }
  var sortMenuExpanded by remember { mutableStateOf(false) }
  var renameTarget by remember { mutableStateOf<FileItem?>(null) }
  var propertiesTarget by remember { mutableStateOf<FileItem?>(null) }
  var showInlineSearch by remember(directory.absolutePath) { mutableStateOf(false) }
  var inlineSearchQuery by remember(directory.absolutePath) { mutableStateOf("") }

  val displayedFiles = remember(files, showInlineSearch, inlineSearchQuery) {
    if (!showInlineSearch || inlineSearchQuery.isBlank()) files
    else files.filter { it.name.contains(inlineSearchQuery.trim(), ignoreCase = true) }
  }

  val isSelectionMode = selectedPaths.isNotEmpty()
  val selectedItems = remember(displayedFiles, selectedPaths) {
    displayedFiles.filter { selectedPaths.contains(it.path) }
  }

  Column(modifier = Modifier.fillMaxSize()) {
    if (isSelectionMode) {
      Surface(color = palette.cardSurfaceAlt, border = BorderStroke(1.dp, palette.cardBorder)) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(onClick = onClearSelection) {
            Icon(Icons.Default.Close, contentDescription = "Cancel selection", tint = palette.textPrimary)
          }
          Text(
            text = "${selectedPaths.size} selected",
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary,
            modifier = Modifier.weight(1f),
          )
          IconButton(onClick = onSelectAll) {
            Icon(Icons.Outlined.SelectAll, contentDescription = "Select all", tint = palette.accentCyan)
          }
          IconButton(onClick = { onCopyOrMove(selectedItems, ClipboardMode.COPY) }) {
            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = palette.accentCyan)
          }
          IconButton(onClick = { onCopyOrMove(selectedItems, ClipboardMode.MOVE) }) {
            Icon(Icons.Default.DriveFileMove, contentDescription = "Move", tint = palette.accentCyan)
          }
          IconButton(onClick = { onMoveToLocker(selectedItems) }) {
            Icon(Icons.Default.Lock, contentDescription = "Move to Locker", tint = palette.accentCyan)
          }
          IconButton(
            onClick = { onCompressZip(selectedItems) },
            modifier = Modifier.testTag("selection_compress_zip"),
          ) {
            Icon(Icons.Outlined.Archive, contentDescription = "Compress to ZIP", tint = palette.accentCyan)
          }
          IconButton(onClick = { onDeleteToRecycleBin(selectedItems) }) {
            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
          }
        }
      }
    } else {
      // Top Title Bar with Search & Refresh
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onNavigateUp, modifier = Modifier.testTag("browser_back_button")) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.accentCyan)
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = directory.name.ifBlank { title },
            color = palette.textPrimary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = directory.absolutePath,
            color = palette.textSecondary,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        IconButton(
          onClick = {
            showInlineSearch = !showInlineSearch
            if (!showInlineSearch) inlineSearchQuery = ""
          },
          modifier = Modifier.testTag("browser_search_button"),
        ) {
          Icon(
            imageVector = if (showInlineSearch) Icons.Default.Close else Icons.Default.Search,
            contentDescription = "Search in folder",
            tint = if (showInlineSearch) palette.accentCyan else palette.textSecondary,
          )
        }
        IconButton(
          onClick = onRefresh,
          modifier = Modifier.testTag("browser_refresh_button"),
        ) {
          Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = "Refresh folder",
            tint = palette.textSecondary,
          )
        }
      }

      // Permanently Visible Quick Action Bar: New Folder, New Text, Grid/List, Sort
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        BrowserToolbarChip(
          label = "Folder",
          icon = Icons.Outlined.CreateNewFolder,
          modifier = Modifier.weight(1f).testTag("action_new_folder"),
          onClick = onCreateNewFolder,
        )
        BrowserToolbarChip(
          label = "Text",
          icon = Icons.Outlined.NoteAdd,
          modifier = Modifier.weight(1f).testTag("action_new_text"),
          onClick = onCreateNewTextFile,
        )
        Box(modifier = Modifier.weight(1f)) {
          BrowserToolbarChip(
            label = "View",
            icon = if (prefs.isGridView) Icons.Default.GridView else Icons.Default.ViewList,
            modifier = Modifier.fillMaxWidth().testTag("action_view_menu"),
            onClick = { viewMenuExpanded = true },
          )
          DropdownMenu(expanded = viewMenuExpanded, onDismissRequest = { viewMenuExpanded = false }) {
            DropdownMenuItem(
              text = {
                Text(
                  "List",
                  fontWeight = if (!prefs.isGridView) FontWeight.Bold else FontWeight.Normal,
                )
              },
              leadingIcon = {
                Icon(
                  Icons.Default.ViewList,
                  contentDescription = null,
                  tint = if (!prefs.isGridView) palette.accentCyan else palette.textSecondary,
                )
              },
              trailingIcon = if (!prefs.isGridView) {
                { Icon(Icons.Default.Check, contentDescription = null, tint = palette.accentCyan) }
              } else null,
              onClick = {
                viewMenuExpanded = false
                onSetGridView(false)
              },
              modifier = Modifier.testTag("view_option_list"),
            )
            DropdownMenuItem(
              text = {
                Text(
                  "Grid",
                  fontWeight = if (prefs.isGridView) FontWeight.Bold else FontWeight.Normal,
                )
              },
              leadingIcon = {
                Icon(
                  Icons.Default.GridView,
                  contentDescription = null,
                  tint = if (prefs.isGridView) palette.accentCyan else palette.textSecondary,
                )
              },
              trailingIcon = if (prefs.isGridView) {
                { Icon(Icons.Default.Check, contentDescription = null, tint = palette.accentCyan) }
              } else null,
              onClick = {
                viewMenuExpanded = false
                onSetGridView(true)
              },
              modifier = Modifier.testTag("view_option_grid"),
            )
            HorizontalDivider(color = palette.divider)
            DropdownMenuItem(
              text = {
                Text(
                  text = if (prefs.showHiddenFiles) "Hide Hidden Files" else "Show Hidden Files",
                  fontWeight = if (prefs.showHiddenFiles) FontWeight.Bold else FontWeight.Normal,
                )
              },
              leadingIcon = {
                Icon(
                  imageVector = if (prefs.showHiddenFiles) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                  contentDescription = null,
                  tint = if (prefs.showHiddenFiles) palette.accentCyan else palette.textSecondary,
                )
              },
              trailingIcon = if (prefs.showHiddenFiles) {
                { Icon(Icons.Default.Check, contentDescription = null, tint = palette.accentCyan) }
              } else null,
              onClick = {
                viewMenuExpanded = false
                onToggleHiddenFiles()
              },
              modifier = Modifier.testTag("view_option_hidden"),
            )
          }
        }
        Box(modifier = Modifier.weight(1f)) {
          BrowserToolbarChip(
            label = "Sort",
            icon = Icons.AutoMirrored.Outlined.Sort,
            modifier = Modifier.fillMaxWidth().testTag("action_sort"),
            onClick = { sortMenuExpanded = true },
          )
          DropdownMenu(expanded = sortMenuExpanded, onDismissRequest = { sortMenuExpanded = false }) {
            SortOption.entries.forEach { opt ->
              DropdownMenuItem(
                text = {
                  Text(
                    opt.label,
                    fontWeight = if (opt == prefs.sortOption) FontWeight.Bold else FontWeight.Normal,
                  )
                },
                onClick = {
                  sortMenuExpanded = false
                  onSelectSort(opt)
                },
              )
            }
          }
        }
      }

      if (showInlineSearch) {
        OutlinedTextField(
          value = inlineSearchQuery,
          onValueChange = { inlineSearchQuery = it },
          singleLine = true,
          placeholder = { Text("Search files & folders here...") },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = palette.accentCyan) },
          trailingIcon = {
            if (inlineSearchQuery.isNotEmpty()) {
              IconButton(onClick = { inlineSearchQuery = "" }) {
                Icon(Icons.Default.Close, contentDescription = "Clear")
              }
            }
          },
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 6.dp)
              .testTag("browser_inline_search_input"),
        )
      }
    }

    if (clipboard != null) {
      Surface(color = palette.cardSurfaceAlt) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${clipboard.files.size} item(s) ready to paste",
            color = palette.textPrimary,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
          )
          TextButton(onClick = onClearClipboard) { Text("Cancel") }
          Button(onClick = onPasteHere) {
            Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text("Paste Here")
          }
        }
      }
    }

    if (isLoading) {
      Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = palette.accentCyan)
      }
    } else if (displayedFiles.isEmpty()) {
      Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(
            Icons.Outlined.FolderOpen,
            contentDescription = null,
            tint = palette.textSecondary,
            modifier = Modifier.size(64.dp),
          )
          Spacer(Modifier.height(12.dp))
          Text(
            text = if (showInlineSearch && inlineSearchQuery.isNotBlank()) {
              "No matching files found"
            } else if (!hasAllFilesAccess && !directory.absolutePath.contains("NovaWorkspace") && !directory.absolutePath.contains("PrivateLocker")) {
              "Storage access needed"
            } else {
              "This folder is empty"
            },
            color = palette.textPrimary,
            style = MaterialTheme.typography.titleMedium,
          )
          Spacer(Modifier.height(6.dp))
          if (!(showInlineSearch && inlineSearchQuery.isNotBlank()) &&
            !hasAllFilesAccess &&
            !directory.absolutePath.contains("NovaWorkspace") &&
            !directory.absolutePath.contains("PrivateLocker")
          ) {
            Text(
              "Grant All Files Access to view folders in this storage.",
              color = palette.textSecondary,
              style = MaterialTheme.typography.bodyMedium,
              textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              Button(onClick = onRequestAllFilesAccess) { Text("Grant Access") }
              TextButton(onClick = onOpenAppWorkspace) { Text("Open Workspace") }
            }
          } else {
            Text(
              "Use Folder or Text above to create a new item.",
              color = palette.textSecondary,
              style = MaterialTheme.typography.bodyMedium,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    } else if (prefs.isGridView) {
      val gridCols = prefs.gridColumns.coerceIn(2, 6)
      LazyVerticalGrid(
        columns = GridCells.Fixed(gridCols),
        contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(displayedFiles, key = { it.path }) { item ->
          FileGridCard(
            item = item,
            columnCount = gridCols,
            isSelected = selectedPaths.contains(item.path),
            onClick = { if (isSelectionMode) onToggleSelect(item.path) else onOpenItem(item) },
            onLongClick = { onToggleSelect(item.path) },
          )
        }
      }
    } else {
      LazyColumn(
        contentPadding = PaddingValues(bottom = 24.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(displayedFiles, key = { it.path }) { item ->
          FileListRow(
            item = item,
            isSelected = selectedPaths.contains(item.path),
            isSelectionMode = isSelectionMode,
            recycleBinEnabled = prefs.recycleBinEnabled,
            onClick = { if (isSelectionMode) onToggleSelect(item.path) else onOpenItem(item) },
            onLongClick = { onToggleSelect(item.path) },
            onRename = { renameTarget = item },
            onCopy = { onCopyOrMove(listOf(item), ClipboardMode.COPY) },
            onMove = { onCopyOrMove(listOf(item), ClipboardMode.MOVE) },
            onMoveToLocker = { onMoveToLocker(listOf(item)) },
            onDelete = { onDeleteToRecycleBin(listOf(item)) },
            onOpenText = { onOpenInTextEditor(item.file) },
            onShare = { onShareFile(item.file) },
            onExtract = { onExtractZip(item) },
            onCompressZip = { onCompressZip(listOf(item)) },
            onProperties = { propertiesTarget = item },
          )
        }
      }
    }
  }

  renameTarget?.let { target ->
    RenameFileDialog(
      currentName = target.name,
      onConfirm = { newName ->
        renameTarget = null
        onRenameFile(target, newName)
      },
      onDismiss = { renameTarget = null },
    )
  }

  propertiesTarget?.let { target ->
    FilePropertiesDialog(item = target, onDismiss = { propertiesTarget = null })
  }
}

@Composable
private fun CategoryBrowserView(
  category: LibraryCategory,
  files: List<FileItem>,
  isLoading: Boolean,
  recycleBinEnabled: Boolean,
  onBack: () -> Unit,
  onOpenFile: (FileItem) -> Unit,
  onOpenInTextEditor: (File) -> Unit,
  onShareFile: (File) -> Unit,
  onMoveToLocker: (List<FileItem>) -> Unit,
  onDeleteToRecycleBin: (List<FileItem>) -> Unit,
  onExtractZip: (FileItem) -> Unit,
  onCompressZip: (List<FileItem>) -> Unit,
) {
  val palette = LocalAppPalette.current
  Column(modifier = Modifier.fillMaxSize()) {
    Surface(color = palette.cardSurface) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("category_back_button")) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.accentCyan)
        }
        Text(
          text = "${category.title} (${files.size})",
          color = palette.textPrimary,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
        )
      }
    }
    HorizontalDivider(color = palette.divider)

    if (isLoading) {
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = palette.accentCyan)
      }
    } else if (files.isEmpty()) {
      Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text("No ${category.title.lowercase()} found.", color = palette.textSecondary)
      }
    } else if (category == LibraryCategory.IMAGES) {
      LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(files, key = { it.path }) { img ->
          Box(
            modifier =
              Modifier.aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp))
                .clickable { onOpenFile(img) }
          ) {
            AsyncImage(
              model = img.file,
              contentDescription = img.name,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          }
        }
      }
    } else {
      LazyColumn(contentPadding = PaddingValues(bottom = 88.dp)) {
        items(files, key = { it.path }) { item ->
          FileListRow(
            item = item,
            isSelected = false,
            isSelectionMode = false,
            recycleBinEnabled = recycleBinEnabled,
            onClick = { onOpenFile(item) },
            onLongClick = {},
            onRename = {},
            onCopy = {},
            onMove = {},
            onMoveToLocker = { onMoveToLocker(listOf(item)) },
            onDelete = { onDeleteToRecycleBin(listOf(item)) },
            onOpenText = { onOpenInTextEditor(item.file) },
            onShare = { onShareFile(item.file) },
            onExtract = { onExtractZip(item) },
            onCompressZip = { onCompressZip(listOf(item)) },
            onProperties = {},
          )
          HorizontalDivider(color = palette.divider.copy(alpha = 0.55f))
        }
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileListRow(
  item: FileItem,
  isSelected: Boolean,
  isSelectionMode: Boolean,
  recycleBinEnabled: Boolean = true,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
  onRename: () -> Unit,
  onCopy: () -> Unit,
  onMove: () -> Unit,
  onMoveToLocker: () -> Unit,
  onDelete: () -> Unit,
  onOpenText: () -> Unit,
  onShare: () -> Unit,
  onExtract: () -> Unit,
  onCompressZip: () -> Unit = {},
  onProperties: () -> Unit,
) {
  val palette = LocalAppPalette.current
  var menuOpen by remember { mutableStateOf(false) }

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .background(
          if (isSelected) palette.accentCyan.copy(alpha = 0.14f)
          else Color.Transparent
        )
        .combinedClickable(onClick = onClick, onLongClick = onLongClick)
        .padding(horizontal = 16.dp, vertical = 13.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (isSelectionMode) {
      Checkbox(checked = isSelected, onCheckedChange = { onClick() })
      Spacer(Modifier.width(6.dp))
    }

    FileIconBadge(item = item, sizeDp = if (item.isDirectory) 48 else 44)

    Spacer(Modifier.width(16.dp))

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = item.name,
        color = palette.textPrimary,
        fontSize = if (item.isDirectory) 16.sp else 15.sp,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      val subtitle = if (item.isDirectory) {
        "${item.childCount} item(s)"
      } else {
        "${FileRepository.formatBytes(item.sizeBytes)} • ${formatDate(item.lastModified)}"
      }
      Text(
        text = subtitle,
        color = palette.textSecondary,
        style = MaterialTheme.typography.bodyMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Box {
      IconButton(onClick = { menuOpen = true }) {
        Icon(Icons.Default.MoreVert, contentDescription = "File options", tint = palette.textSecondary)
      }
      DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
        if (!item.isDirectory) {
          DropdownMenuItem(
            text = { Text("Open in Text Editor") },
            onClick = {
              menuOpen = false
              onOpenText()
            },
          )
          if (item.extension == "zip") {
            DropdownMenuItem(
              text = { Text("Extract ZIP Here") },
              onClick = {
                menuOpen = false
                onExtract()
              },
            )
          }
          DropdownMenuItem(
            text = { Text("Share") },
            onClick = {
              menuOpen = false
              onShare()
            },
          )
        }
        DropdownMenuItem(
          text = { Text("Compress to ZIP") },
          onClick = {
            menuOpen = false
            onCompressZip()
          },
        )
        DropdownMenuItem(
          text = { Text("Rename") },
          onClick = {
            menuOpen = false
            onRename()
          },
        )
        DropdownMenuItem(
          text = { Text("Copy") },
          onClick = {
            menuOpen = false
            onCopy()
          },
        )
        DropdownMenuItem(
          text = { Text("Move") },
          onClick = {
            menuOpen = false
            onMove()
          },
        )
        DropdownMenuItem(
          text = { Text("Move to Locker") },
          onClick = {
            menuOpen = false
            onMoveToLocker()
          },
        )
        DropdownMenuItem(
          text = { Text(if (recycleBinEnabled) "Move to Recycle Bin" else "Delete Permanently") },
          onClick = {
            menuOpen = false
            onDelete()
          },
        )
        DropdownMenuItem(
          text = { Text("Properties") },
          onClick = {
            menuOpen = false
            onProperties()
          },
        )
      }
    }
  }
}

@Composable
private fun BrowserToolbarChip(
  label: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  val palette = LocalAppPalette.current
  Row(
    modifier =
      modifier
        .clip(RoundedCornerShape(10.dp))
        .clickable(onClick = onClick)
        .padding(horizontal = 6.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = palette.accentCyan,
      modifier = Modifier.size(18.dp),
    )
    Spacer(Modifier.width(5.dp))
    Text(
      text = label,
      color = palette.textPrimary,
      fontSize = 12.sp,
      fontWeight = FontWeight.Medium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileGridCard(
  item: FileItem,
  columnCount: Int,
  isSelected: Boolean,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
) {
  val palette = LocalAppPalette.current
  val iconSize = when {
    columnCount <= 2 -> 64
    columnCount == 3 -> 56
    columnCount == 4 -> 50
    else -> 42
  }
  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(if (isSelected) palette.accentCyan.copy(alpha = 0.16f) else Color.Transparent)
        .combinedClickable(onClick = onClick, onLongClick = onLongClick)
        .padding(horizontal = 4.dp, vertical = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(contentAlignment = Alignment.TopEnd) {
      FileIconBadge(item = item, sizeDp = if (item.isDirectory) iconSize else (iconSize - 6))
      if (isSelected) {
        Icon(
          Icons.Default.CheckCircle,
          contentDescription = "Selected",
          tint = palette.accentCyan,
          modifier = Modifier.size(16.dp),
        )
      }
    }
    Spacer(Modifier.height(5.dp))
    Text(
      text = item.name,
      color = palette.textPrimary,
      fontSize = if (columnCount >= 5) 11.sp else 12.sp,
      lineHeight = if (columnCount >= 5) 13.sp else 15.sp,
      fontWeight = FontWeight.Medium,
      textAlign = TextAlign.Center,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
    Text(
      text = if (item.isDirectory) "${item.childCount} items" else FileRepository.formatBytes(item.sizeBytes),
      color = palette.textSecondary,
      fontSize = 10.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun FileIconBadge(item: FileItem, sizeDp: Int) {
  val palette = LocalAppPalette.current
  if (item.category == FileCategory.IMAGE) {
    AsyncImage(
      model = item.file,
      contentDescription = item.name,
      contentScale = ContentScale.Crop,
      modifier = Modifier.size(sizeDp.dp).clip(RoundedCornerShape(10.dp)),
    )
    return
  }

  if (item.category == FileCategory.FOLDER) {
    Icon(
      imageVector = Icons.Default.Folder,
      contentDescription = item.name,
      tint = palette.folderColor,
      modifier = Modifier.size(sizeDp.dp),
    )
    return
  }

  val icon = when (item.category) {
    FileCategory.FOLDER -> Icons.Default.Folder
    FileCategory.AUDIO -> Icons.Outlined.AudioFile
    FileCategory.VIDEO -> Icons.Outlined.VideoFile
    FileCategory.TEXT -> Icons.Outlined.Description
    FileCategory.ARCHIVE -> Icons.Outlined.Archive
    FileCategory.APK -> Icons.Default.Android
    FileCategory.PDF -> Icons.Outlined.PictureAsPdf
    FileCategory.IMAGE -> Icons.Outlined.Image
    FileCategory.OTHER -> Icons.Outlined.InsertDriveFile
  }

  Surface(
    shape = RoundedCornerShape(11.dp),
    color = palette.iconBoxBg,
    border = BorderStroke(1.dp, palette.cardBorder),
    modifier = Modifier.size(sizeDp.dp),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = icon,
        contentDescription = item.name,
        tint = palette.accentCyan,
        modifier = Modifier.size((sizeDp * 0.54f).dp),
      )
    }
  }
}

@Composable
private fun AppsManagerView(
  apps: List<InstalledAppInfo>,
  isLoading: Boolean,
  includeSystemApps: Boolean,
  onToggleSystemApps: () -> Unit,
  onBack: () -> Unit,
  onLaunchApp: (String) -> Unit,
  onAppInfo: (String) -> Unit,
) {
  val palette = LocalAppPalette.current
  Column(modifier = Modifier.fillMaxSize()) {
    Surface(color = palette.cardSurface) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onBack) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.accentCyan)
        }
        Text(
          text = "App Manager (${apps.size})",
          color = palette.textPrimary,
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.weight(1f),
        )
        Text("System", color = palette.textSecondary, style = MaterialTheme.typography.labelSmall)
        Spacer(Modifier.width(6.dp))
        Switch(checked = includeSystemApps, onCheckedChange = { onToggleSystemApps() })
      }
    }
    HorizontalDivider(color = palette.divider)

    if (isLoading) {
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = palette.accentCyan)
      }
    } else {
      LazyColumn(contentPadding = PaddingValues(bottom = 80.dp)) {
        items(apps, key = { it.packageName }) { app ->
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clickable { onLaunchApp(app.packageName) }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            val bmp = remember(app.packageName) {
              app.icon?.toBitmap(width = 96, height = 96)?.asImageBitmap()
            }
            if (bmp != null) {
              Image(
                bitmap = bmp,
                contentDescription = app.appName,
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)),
              )
            } else {
              Box(
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(palette.iconBoxBg),
                contentAlignment = Alignment.Center,
              ) {
                Icon(Icons.Default.Android, contentDescription = null, tint = palette.accentCyan)
              }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(app.appName, color = palette.textPrimary, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
              Text(
                "v${app.versionName} • ${FileRepository.formatBytes(app.apkSizeBytes)}",
                color = palette.textSecondary,
                style = MaterialTheme.typography.bodyMedium,
              )
            }
            TextButton(onClick = { onAppInfo(app.packageName) }) {
              Text("Info")
            }
          }
          HorizontalDivider(color = palette.divider.copy(alpha = 0.55f))
        }
      }
    }
  }
}

@Composable
private fun RecycleBinView(
  items: List<RecycleBinItem>,
  onBack: () -> Unit,
  onRestore: (RecycleBinItem) -> Unit,
  onDeleteForever: (RecycleBinItem) -> Unit,
  onEmptyAll: () -> Unit,
) {
  val palette = LocalAppPalette.current
  Column(modifier = Modifier.fillMaxSize()) {
    Surface(color = palette.cardSurface) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onBack) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.accentCyan)
        }
        Text(
          text = "Recycle Bin (${items.size})",
          color = palette.textPrimary,
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.weight(1f),
        )
        if (items.isNotEmpty()) {
          TextButton(onClick = onEmptyAll) {
            Text("Empty All", color = MaterialTheme.colorScheme.error)
          }
        }
      }
    }
    HorizontalDivider(color = palette.divider)

    if (items.isEmpty()) {
      Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(
            Icons.Default.Delete,
            contentDescription = null,
            tint = palette.textSecondary,
            modifier = Modifier.size(56.dp),
          )
          Spacer(Modifier.height(12.dp))
          Text("Recycle Bin is empty", color = palette.textPrimary, style = MaterialTheme.typography.titleMedium)
          Text(
            "Deleted files stay here until restored or permanently deleted.",
            color = palette.textSecondary,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
          )
        }
      }
    } else {
      LazyColumn(contentPadding = PaddingValues(bottom = 80.dp)) {
        items(items, key = { it.id }) { item ->
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = if (item.isDirectory) Icons.Default.Folder else Icons.Outlined.InsertDriveFile,
              contentDescription = null,
              tint = if (item.isDirectory) palette.folderColor else palette.accentCyan,
              modifier = Modifier.size(36.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(item.originalName, color = palette.textPrimary, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
              Text(
                "${FileRepository.formatBytes(item.sizeBytes)} • Deleted ${formatDate(item.trashedAt)}",
                color = palette.textSecondary,
                style = MaterialTheme.typography.bodyMedium,
              )
            }
            IconButton(onClick = { onRestore(item) }) {
              Icon(Icons.Outlined.RestoreFromTrash, contentDescription = "Restore", tint = palette.accentCyan)
            }
            IconButton(onClick = { onDeleteForever(item) }) {
              Icon(Icons.Outlined.DeleteForever, contentDescription = "Delete forever", tint = MaterialTheme.colorScheme.error)
            }
          }
          HorizontalDivider(color = palette.divider.copy(alpha = 0.55f))
        }
      }
    }
  }
}

@Composable
private fun SearchResultsView(
  query: String,
  results: List<FileItem>,
  recycleBinEnabled: Boolean,
  onBack: () -> Unit,
  onOpenItem: (FileItem) -> Unit,
  onOpenInTextEditor: (File) -> Unit,
  onShareFile: (File) -> Unit,
  onExtractZip: (FileItem) -> Unit,
  onCompressZip: (List<FileItem>) -> Unit,
) {
  val palette = LocalAppPalette.current
  Column(modifier = Modifier.fillMaxSize()) {
    Surface(color = palette.cardSurface) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onBack) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.accentCyan)
        }
        Text(
          text = "Results for \"$query\" (${results.size})",
          color = palette.textPrimary,
          style = MaterialTheme.typography.titleMedium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    HorizontalDivider(color = palette.divider)
    if (results.isEmpty()) {
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("No matching files found.", color = palette.textSecondary)
      }
    } else {
      LazyColumn(contentPadding = PaddingValues(bottom = 80.dp)) {
        items(results, key = { it.path }) { item ->
          FileListRow(
            item = item,
            isSelected = false,
            isSelectionMode = false,
            recycleBinEnabled = recycleBinEnabled,
            onClick = { onOpenItem(item) },
            onLongClick = {},
            onRename = {},
            onCopy = {},
            onMove = {},
            onMoveToLocker = {},
            onDelete = {},
            onOpenText = { onOpenInTextEditor(item.file) },
            onShare = { onShareFile(item.file) },
            onExtract = { onExtractZip(item) },
            onCompressZip = { onCompressZip(listOf(item)) },
            onProperties = {},
          )
          HorizontalDivider(color = palette.divider.copy(alpha = 0.55f))
        }
      }
    }
  }
}

@Composable
private fun RenameFileDialog(
  currentName: String,
  onConfirm: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  var name by remember { mutableStateOf(currentName) }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Rename") },
    text = {
      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        singleLine = true,
        label = { Text("New name") },
      )
    },
    confirmButton = {
      Button(onClick = { if (name.isNotBlank()) onConfirm(name.trim()) }) {
        Text("Save")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}

@Composable
private fun FilePropertiesDialog(
  item: FileItem,
  onDismiss: () -> Unit,
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(item.name) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Type: ${if (item.isDirectory) "Folder" else item.extension.uppercase().ifBlank { "File" }}")
        Text("Size: ${if (item.isDirectory) "${item.childCount} items" else FileRepository.formatBytes(item.sizeBytes)}")
        Text("Modified: ${formatDate(item.lastModified)}")
        Text("Path: ${item.path}", style = MaterialTheme.typography.bodySmall)
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) { Text("Close") }
    },
  )
}

fun formatDate(millis: Long): String {
  if (millis <= 0L) return "Unknown"
  return SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(millis))
}

@Composable
fun ExtractZipDialog(
  preview: ZipPreviewInfo,
  isExtracting: Boolean,
  hasAllFilesAccess: Boolean,
  onConfirm: (extractToWorkspace: Boolean, createSubfolder: Boolean) -> Unit,
  onRequestAllFilesAccess: () -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalAppPalette.current
  var extractToWorkspace by remember(preview.zipFile.absolutePath) {
    mutableStateOf(!preview.canWriteParent)
  }
  var createSubfolder by remember(preview.zipFile.absolutePath) {
    mutableStateOf(true)
  }

  AlertDialog(
    onDismissRequest = { if (!isExtracting) onDismiss() },
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Outlined.Archive, contentDescription = null, tint = palette.accentCyan)
        Text(
          text = "Extract ZIP",
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = preview.zipFile.name,
          fontWeight = FontWeight.SemiBold,
          color = palette.textPrimary,
        )
        Text(
          text = "${preview.entryCount} file(s) • ${FileRepository.formatBytes(preview.totalUncompressedBytes)}",
          fontSize = 12.5.sp,
          color = palette.textSecondary,
        )

        if (preview.sampleEntries.isNotEmpty()) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = palette.iconBoxBg,
            border = BorderStroke(1.dp, palette.cardBorder),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
              preview.sampleEntries.forEach { entry ->
                Text(
                  text = "• $entry",
                  fontSize = 11.5.sp,
                  color = palette.textSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              if (preview.entryCount > preview.sampleEntries.size) {
                Text(
                  text = "+ ${preview.entryCount - preview.sampleEntries.size} more...",
                  fontSize = 11.sp,
                  color = palette.accentCyan,
                )
              }
            }
          }
        }

        Text("Destination", fontWeight = FontWeight.Medium, fontSize = 13.sp, color = palette.textPrimary)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          val onAccentText = if (palette.accentCyan.luminance() > 0.45f) Color(0xFF0A1418) else Color.White
          val currentSelected = !extractToWorkspace
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (currentSelected) palette.accentCyan else palette.iconBoxBg,
            border = BorderStroke(1.dp, if (currentSelected) palette.accentCyan else palette.cardBorder),
            modifier =
              Modifier.weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .clickable(enabled = !isExtracting && preview.canWriteParent) {
                  extractToWorkspace = false
                }
                .testTag("extract_dest_current"),
          ) {
            Text(
              text = if (preview.canWriteParent) "Current Folder" else "Current (Locked)",
              color = if (currentSelected) onAccentText else palette.textPrimary.copy(alpha = if (preview.canWriteParent) 1f else 0.45f),
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            )
          }

          val wsSelected = extractToWorkspace
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (wsSelected) palette.accentCyan else palette.iconBoxBg,
            border = BorderStroke(1.dp, if (wsSelected) palette.accentCyan else palette.cardBorder),
            modifier =
              Modifier.weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .clickable(enabled = !isExtracting) { extractToWorkspace = true }
                .testTag("extract_dest_workspace"),
          ) {
            Text(
              text = "Workspace",
              color = if (wsSelected) onAccentText else palette.textPrimary,
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            )
          }
        }

        if (!preview.canWriteParent && !hasAllFilesAccess) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "Current folder needs storage access.",
              fontSize = 11.5.sp,
              color = palette.textSecondary,
              modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onRequestAllFilesAccess) {
              Text("Grant")
            }
          }
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth().clickable(enabled = !isExtracting) { createSubfolder = !createSubfolder },
        ) {
          Checkbox(
            checked = createSubfolder,
            onCheckedChange = { if (!isExtracting) createSubfolder = it },
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = "Create subfolder (${preview.zipFile.nameWithoutExtension}/)",
            fontSize = 12.5.sp,
            color = palette.textPrimary,
          )
        }

        if (isExtracting) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = palette.accentCyan)
            Text("Extracting files...", fontSize = 12.5.sp, color = palette.textSecondary)
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(extractToWorkspace, createSubfolder) },
        enabled = !isExtracting,
        modifier = Modifier.testTag("confirm_extract_zip_button"),
      ) {
        Text(if (isExtracting) "Extracting..." else "Extract")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, enabled = !isExtracting) {
        Text("Cancel")
      }
    },
  )
}

@Composable
fun CompressZipDialog(
  request: ZipCompressRequest,
  isCompressing: Boolean,
  hasAllFilesAccess: Boolean,
  onConfirm: (archiveName: String, saveToWorkspace: Boolean) -> Unit,
  onRequestAllFilesAccess: () -> Unit,
  onDismiss: () -> Unit,
) {
  val palette = LocalAppPalette.current
  var archiveName by remember(request.suggestedName) { mutableStateOf(request.suggestedName) }
  var saveToWorkspace by remember(request.items) { mutableStateOf(!request.canWriteParent) }

  val folderCount = remember(request.items) { request.items.count { it.isDirectory } }
  val fileCount = request.items.size - folderCount
  val summaryText = buildString {
    if (folderCount > 0) append("$folderCount folder(s)")
    if (folderCount > 0 && fileCount > 0) append(" • ")
    if (fileCount > 0) append("$fileCount file(s)")
  }

  AlertDialog(
    onDismissRequest = { if (!isCompressing) onDismiss() },
    title = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(Icons.Outlined.Archive, contentDescription = null, tint = palette.accentCyan)
        Text(
          text = "Compress to ZIP",
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = if (request.items.size == 1) request.items.first().name else "${request.items.size} selected items",
          fontWeight = FontWeight.SemiBold,
          color = palette.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (summaryText.isNotEmpty()) {
          Text(
            text = summaryText,
            fontSize = 12.5.sp,
            color = palette.textSecondary,
          )
        }

        OutlinedTextField(
          value = archiveName,
          onValueChange = { archiveName = it },
          singleLine = true,
          enabled = !isCompressing,
          label = { Text("ZIP file name") },
          modifier = Modifier.fillMaxWidth().testTag("compress_zip_name_input"),
        )

        Text("Destination", fontWeight = FontWeight.Medium, fontSize = 13.sp, color = palette.textPrimary)

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          val onAccentText = if (palette.accentCyan.luminance() > 0.45f) Color(0xFF0A1418) else Color.White
          val currentSelected = !saveToWorkspace
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (currentSelected) palette.accentCyan else palette.iconBoxBg,
            border = BorderStroke(1.dp, if (currentSelected) palette.accentCyan else palette.cardBorder),
            modifier =
              Modifier.weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .clickable(enabled = !isCompressing && request.canWriteParent) {
                  saveToWorkspace = false
                }
                .testTag("compress_dest_current"),
          ) {
            Text(
              text = if (request.canWriteParent) "Current Folder" else "Current (Locked)",
              color = if (currentSelected) onAccentText else palette.textPrimary.copy(alpha = if (request.canWriteParent) 1f else 0.45f),
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            )
          }

          val wsSelected = saveToWorkspace
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (wsSelected) palette.accentCyan else palette.iconBoxBg,
            border = BorderStroke(1.dp, if (wsSelected) palette.accentCyan else palette.cardBorder),
            modifier =
              Modifier.weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .clickable(enabled = !isCompressing) { saveToWorkspace = true }
                .testTag("compress_dest_workspace"),
          ) {
            Text(
              text = "Workspace",
              color = if (wsSelected) onAccentText else palette.textPrimary,
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            )
          }
        }

        if (!request.canWriteParent && !hasAllFilesAccess) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "Current folder needs storage access.",
              fontSize = 11.5.sp,
              color = palette.textSecondary,
              modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onRequestAllFilesAccess) {
              Text("Grant")
            }
          }
        }

        if (isCompressing) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = palette.accentCyan)
            Text("Creating ZIP archive...", fontSize = 12.5.sp, color = palette.textSecondary)
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(archiveName.trim(), saveToWorkspace) },
        enabled = !isCompressing && archiveName.isNotBlank(),
        modifier = Modifier.testTag("confirm_compress_zip_button"),
      ) {
        Text(if (isCompressing) "Compressing..." else "Compress")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, enabled = !isCompressing) {
        Text("Cancel")
      }
    },
  )
}

