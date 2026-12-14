package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MainTab
import com.example.ui.ActiveViewer
import com.example.ui.FilesDestination
import com.example.ui.MainViewModel
import com.example.ui.screens.CompressZipDialog
import com.example.ui.screens.ExtractZipDialog
import com.example.ui.screens.FilesTabContent
import com.example.ui.screens.FullAudioPlayerOverlay
import com.example.ui.screens.HomeTabContent
import com.example.ui.screens.MiniAudioPlayerBar
import com.example.ui.screens.PictureViewerScreen
import com.example.ui.screens.SettingsTabContent
import com.example.ui.screens.StorageCleanerSheet
import com.example.ui.screens.TextEditorScreen
import com.example.ui.screens.ToolsTabContent
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.NovaFilesTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      NovaFilesRootApp()
    }
  }
}

@Composable
fun NovaFilesRootApp(viewModel: MainViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val prefs by viewModel.userPreferences.collectAsStateWithLifecycle()
  val audioState by viewModel.audioState.collectAsStateWithLifecycle()
  val wifiState by viewModel.wifiServerState.collectAsStateWithLifecycle()

  val context = LocalContext.current
  val snackbarHostState = remember { SnackbarHostState() }

  var createDialogMode by remember { mutableStateOf<CreateMode?>(null) }
  var askedNotificationPermission by remember { mutableStateOf(false) }

  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { _ -> }

  LaunchedEffect(audioState.currentTrack != null) {
    if (audioState.currentTrack != null &&
      !askedNotificationPermission &&
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    ) {
      val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
      if (!granted) {
        askedNotificationPermission = true
        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      }
    }
  }

  LaunchedEffect(uiState.snackbarMessage) {
    val msg = uiState.snackbarMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.consumeMessage()
    }
  }

  BackHandler(
    enabled = uiState.activeViewer == null &&
      !audioState.isExpanded &&
      uiState.currentTab != MainTab.HOME &&
      !(uiState.currentTab == MainTab.FILES && uiState.filesDestination !is FilesDestination.LocationsRoot)
  ) {
    viewModel.selectTab(MainTab.HOME)
  }

  NovaFilesTheme(
    themeMode = prefs.themeMode,
    customThemeColorArgb = prefs.customThemeColorArgb,
    customFolderColorArgb = prefs.customFolderColorArgb,
    customBackgroundColorArgb = prefs.customBackgroundColorArgb,
  ) {
    val palette = LocalAppPalette.current

    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              colors = listOf(
                palette.bgTopGlow,
                palette.bgMid,
                palette.bgBottom,
              )
            )
          )
    ) {
      Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
          Column(modifier = Modifier.fillMaxWidth()) {
            if (audioState.currentTrack != null && !audioState.isExpanded) {
              MiniAudioPlayerBar(
                state = audioState,
                onExpand = { viewModel.audioPlayer.setExpanded(true) },
                onTogglePlayPause = { viewModel.audioPlayer.togglePlayPause() },
                onNext = { viewModel.audioPlayer.playNext() },
                onClose = { viewModel.audioPlayer.stopAndDismiss() },
              )
            }
            AppBottomNavBar(
              currentTab = uiState.currentTab,
              onSelectTab = viewModel::selectTab,
            )
          }
        },
      ) { innerPadding ->
        Box(
          modifier =
            Modifier.fillMaxSize()
              .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
          when (uiState.currentTab) {
            MainTab.HOME -> {
              HomeTabContent(
                uiState = uiState,
                recycleBinEnabled = prefs.recycleBinEnabled,
                onSearchQueryChange = viewModel::updateSearchQuery,
                onSubmitSearch = viewModel::submitSearchToFilesTab,
                onOpenSettingsTab = { viewModel.selectTab(MainTab.SETTINGS) },
                onOpenInternalStorage = viewModel::openMainStorage,
                onOpenSdCard = viewModel::openSdCard,
                onOpenRecycleBin = viewModel::openRecycleBin,
                onOpenCategory = viewModel::openLibraryCategory,
                onOpenDownloads = viewModel::openDownloads,
                onOpenApps = viewModel::openAppsManager,
                onOpenSearchResult = viewModel::openFileItem,
              )
            }

            MainTab.FILES -> {
              FilesTabContent(
                uiState = uiState,
                prefs = prefs,
                onOpenMainStorage = viewModel::openMainStorage,
                onOpenAppWorkspace = viewModel::openAppWorkspace,
                onOpenSdCard = viewModel::openSdCard,
                onOpenDownloads = viewModel::openDownloads,
                onOpenApps = viewModel::openAppsManager,
                onOpenLocker = viewModel::openLocker,
                onOpenRecycleBin = viewModel::openRecycleBin,
                onNavigateUp = viewModel::navigateUpInFiles,
                onOpenFileOrFolder = viewModel::openFileItem,
                onToggleSelect = viewModel::toggleFileSelection,
                onClearSelection = viewModel::clearSelection,
                onSelectAll = viewModel::selectAllInCurrentDir,
                onSetGridView = viewModel::setGridView,
                onToggleHiddenFiles = viewModel::toggleShowHiddenFiles,
                onSelectSort = viewModel::setSortOption,
                onCreateNewFolder = { createDialogMode = CreateMode.FOLDER },
                onCreateNewTextFile = { createDialogMode = CreateMode.TEXT_FILE },
                onRefresh = viewModel::reloadCurrentView,
                onRenameFile = viewModel::renameFile,
                onCopyOrMove = viewModel::setClipboard,
                onMoveToLocker = viewModel::moveToLocker,
                onPasteHere = viewModel::pasteClipboardHere,
                onClearClipboard = viewModel::clearClipboard,
                onDeleteToRecycleBin = viewModel::moveSelectedToRecycleBin,
                onOpenInTextEditor = viewModel::openTextFile,
                onShareFile = viewModel::shareFile,
                onExtractZip = viewModel::extractArchive,
                onCompressZip = viewModel::requestCompressZip,
                onRestoreRecycleItem = viewModel::restoreRecycleItem,
                onDeleteForeverRecycleItem = viewModel::deleteRecycleItemPermanently,
                onEmptyRecycleBin = viewModel::emptyRecycleBin,
                onToggleSystemApps = viewModel::toggleIncludeSystemApps,
                onLaunchApp = viewModel::launchApp,
                onOpenAppInfo = viewModel::openAppInfo,
                onRequestAllFilesAccess = viewModel::openAllFilesAccessSettings,
              )
            }

            MainTab.TOOLS -> {
              ToolsTabContent(
                uiState = uiState,
                wifiState = wifiState,
                recycleBinEnabled = prefs.recycleBinEnabled,
                onOpenApps = viewModel::openAppsManager,
                onOpenRecycleBin = viewModel::openRecycleBin,
                onOpenLocker = viewModel::openLocker,
                onOpenCleaner = viewModel::openCleanerSheet,
                onOpenCategory = viewModel::openLibraryCategory,
                onCreateNewTextFile = { createDialogMode = CreateMode.TEXT_FILE },
                onToggleWifiServer = viewModel::toggleWifiFileServer,
                onCopyUrl = viewModel::postMessage,
                onMountSafFolder = viewModel::addMountedSafFolder,
              )
            }

            MainTab.SETTINGS -> {
              SettingsTabContent(
                prefs = prefs,
                hasAllFilesAccess = uiState.hasAllFilesAccess,
                onSelectThemeMode = viewModel::setThemeMode,
                onSelectCustomThemeColor = viewModel::setCustomThemeColor,
                onSelectCustomFolderColor = viewModel::setCustomFolderColor,
                onSelectCustomBackgroundColor = viewModel::setCustomBackgroundColor,
                onSelectStartupDirectory = viewModel::setStartupDirectory,
                onToggleBuiltInImageViewer = viewModel::toggleBuiltInImageViewer,
                onToggleBuiltInAudioPlayer = viewModel::toggleBuiltInAudioPlayer,
                onToggleRecycleBin = viewModel::toggleRecycleBinEnabled,
                onToggleHiddenFiles = viewModel::toggleShowHiddenFiles,
                onToggleGridView = viewModel::toggleGridView,
                onSelectGridColumns = viewModel::setGridColumns,
                onSelectSort = viewModel::setSortOption,
                onRequestAllFilesAccess = viewModel::openAllFilesAccessSettings,
              )
            }
          }
        }
      }

      when (val viewer = uiState.activeViewer) {
        is ActiveViewer.PictureViewer -> {
          PictureViewerScreen(
            images = viewer.images,
            initialIndex = viewer.initialIndex,
            onClose = viewModel::closeActiveViewer,
            onShare = viewModel::shareFile,
            onDelete = viewModel::deleteImageFromViewer,
          )
        }
        is ActiveViewer.TextEditor -> {
          TextEditorScreen(
            file = viewer.file,
            initialContent = viewer.initialContent,
            onSave = viewModel::saveEditedText,
            onClose = viewModel::closeActiveViewer,
          )
        }
        null -> Unit
      }

      if (audioState.currentTrack != null && audioState.isExpanded) {
        FullAudioPlayerOverlay(
          state = audioState,
          onCollapse = { viewModel.audioPlayer.setExpanded(false) },
          onTogglePlayPause = { viewModel.audioPlayer.togglePlayPause() },
          onSeekTo = { pos -> viewModel.audioPlayer.seekTo(pos) },
          onNext = { viewModel.audioPlayer.playNext() },
          onPrevious = { viewModel.audioPlayer.playPrevious() },
          onToggleShuffle = { viewModel.audioPlayer.toggleShuffle() },
          onCycleRepeat = { viewModel.audioPlayer.cycleRepeatMode() },
          onCycleSpeed = { viewModel.audioPlayer.cyclePlaybackSpeed() },
          onSelectTrack = { track ->
            viewModel.audioPlayer.playTrack(track, audioState.playlist, expandPlayer = true)
          },
        )
      }

      if (uiState.showCleanSheet) {
        StorageCleanerSheet(
          report = uiState.cleanReport,
          isAnalyzing = uiState.isAnalyzingClean,
          recycleBinEnabled = prefs.recycleBinEnabled,
          onClean = viewModel::runCleaner,
          onDismiss = viewModel::closeCleanerSheet,
        )
      }

      createDialogMode?.let { mode ->
        CreateItemDialog(
          mode = mode,
          onConfirm = { name ->
            createDialogMode = null
            when (mode) {
              CreateMode.FOLDER -> viewModel.createFolder(name)
              CreateMode.TEXT_FILE -> viewModel.createAndOpenTextFile(name)
            }
          },
          onDismiss = { createDialogMode = null },
        )
      }

      uiState.pendingExtractZip?.let { preview ->
        ExtractZipDialog(
          preview = preview,
          isExtracting = uiState.isExtractingZip,
          hasAllFilesAccess = uiState.hasAllFilesAccess,
          onConfirm = { extractToWorkspace, createSubfolder ->
            viewModel.confirmExtractZip(
              zipFile = preview.zipFile,
              extractToWorkspace = extractToWorkspace,
              createSubfolder = createSubfolder,
            )
          },
          onRequestAllFilesAccess = viewModel::openAllFilesAccessSettings,
          onDismiss = viewModel::dismissZipExtractDialog,
        )
      }

      uiState.pendingCompressZip?.let { request ->
        CompressZipDialog(
          request = request,
          isCompressing = uiState.isCompressingZip,
          hasAllFilesAccess = uiState.hasAllFilesAccess,
          onConfirm = { archiveName, saveToWorkspace ->
            viewModel.confirmCompressZip(
              items = request.items,
              archiveName = archiveName,
              saveToWorkspace = saveToWorkspace,
            )
          },
          onRequestAllFilesAccess = viewModel::openAllFilesAccessSettings,
          onDismiss = viewModel::dismissCompressZipDialog,
        )
      }
    }
  }
}

@Composable
private fun AppBottomNavBar(
  currentTab: MainTab,
  onSelectTab: (MainTab) -> Unit,
) {
  val palette = LocalAppPalette.current
  Surface(
    color = palette.bottomBarBg,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.navigationBarsPadding()) {
      HorizontalDivider(color = palette.divider, thickness = 1.dp)
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        MainTab.entries.forEach { tab ->
          val selected = currentTab == tab
          val icon = when (tab) {
            MainTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
            MainTab.FILES -> if (selected) Icons.Filled.Folder else Icons.Outlined.Folder
            MainTab.TOOLS -> if (selected) Icons.Filled.Build else Icons.Outlined.Build
            MainTab.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
          }
          Column(
            modifier =
              Modifier.weight(1f)
                .clickable { onSelectTab(tab) }
                .padding(vertical = 4.dp)
                .testTag("bottom_tab_${tab.name.lowercase()}"),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(
              imageVector = icon,
              contentDescription = tab.title,
              tint = if (selected) palette.accentCyan else palette.textSecondary,
              modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.height(3.dp))
            Text(
              text = tab.title,
              color = if (selected) palette.accentCyan else palette.textSecondary,
              fontSize = 11.5.sp,
              fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            )
          }
        }
      }
    }
  }
}

private enum class CreateMode {
  FOLDER,
  TEXT_FILE,
}

@Composable
private fun CreateItemDialog(
  mode: CreateMode,
  onConfirm: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  var name by remember { mutableStateOf(if (mode == CreateMode.TEXT_FILE) "note.txt" else "") }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(
          imageVector = if (mode == CreateMode.FOLDER) Icons.Outlined.CreateNewFolder else Icons.Outlined.Description,
          contentDescription = null,
        )
        Spacer(Modifier.width(4.dp))
        Text(if (mode == CreateMode.FOLDER) "Create Folder" else "New Text File")
      }
    },
    text = {
      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        singleLine = true,
        label = { Text(if (mode == CreateMode.FOLDER) "Folder name" else "File name (e.g. note.txt)") },
      )
    },
    confirmButton = {
      Button(onClick = { if (name.isNotBlank()) onConfirm(name.trim()) }) {
        Text("Create")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel") }
    },
  )
}
