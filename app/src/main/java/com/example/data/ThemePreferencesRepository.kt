package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nova_files_prefs")

enum class AppThemeMode(val title: String, val subtitle: String) {
  SYSTEM("System", "Auto Light / Dark"),
  GRAY("Gray", "Neutral gray"),
  LIGHT("Light", "Bright daylight");

  companion object {
    fun fromKey(key: String?): AppThemeMode =
      entries.firstOrNull { it.name == key } ?: SYSTEM
  }
}

enum class StartupDirectory(val title: String, val subtitle: String) {
  HOME("Home", "Dashboard"),
  INTERNAL("Internal", "Main storage"),
  EXTERNAL("External", "SD Card");

  companion object {
    fun fromKey(key: String?): StartupDirectory =
      entries.firstOrNull { it.name == key } ?: HOME
  }
}

data class UserPreferences(
  val isGridView: Boolean = false,
  val gridColumns: Int = 4,
  val showHiddenFiles: Boolean = false,
  val sortOption: SortOption = SortOption.NAME_ASC,
  val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
  val customThemeColorArgb: Long? = null,
  val customFolderColorArgb: Long? = null,
  val customBackgroundColorArgb: Long? = null,
  val useBuiltInImageViewer: Boolean = true,
  val useBuiltInAudioPlayer: Boolean = true,
  val recycleBinEnabled: Boolean = true,
  val startupDirectory: StartupDirectory = StartupDirectory.HOME,
)

class ThemePreferencesRepository(private val context: Context) {

  private object Keys {
    val GRID_VIEW = booleanPreferencesKey("grid_view")
    val GRID_COLUMNS = intPreferencesKey("grid_columns")
    val SHOW_HIDDEN = booleanPreferencesKey("show_hidden")
    val SORT_OPTION = stringPreferencesKey("sort_option")
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val CUSTOM_THEME_COLOR = androidx.datastore.preferences.core.longPreferencesKey("custom_theme_color")
    val CUSTOM_FOLDER_COLOR = androidx.datastore.preferences.core.longPreferencesKey("custom_folder_color")
    val CUSTOM_BACKGROUND_COLOR = androidx.datastore.preferences.core.longPreferencesKey("custom_background_color")
    val BUILTIN_IMAGE_VIEWER = booleanPreferencesKey("builtin_image_viewer")
    val BUILTIN_AUDIO_PLAYER = booleanPreferencesKey("builtin_audio_player")
    val RECYCLE_BIN_ENABLED = booleanPreferencesKey("recycle_bin_enabled")
    val STARTUP_DIRECTORY = stringPreferencesKey("startup_directory")
  }

  val preferencesFlow: Flow<UserPreferences> =
    context.dataStore.data.map { prefs ->
      UserPreferences(
        isGridView = prefs[Keys.GRID_VIEW] ?: false,
        gridColumns = (prefs[Keys.GRID_COLUMNS] ?: 4).coerceIn(2, 6),
        showHiddenFiles = prefs[Keys.SHOW_HIDDEN] ?: false,
        sortOption = SortOption.fromKey(prefs[Keys.SORT_OPTION]),
        themeMode = AppThemeMode.fromKey(prefs[Keys.THEME_MODE]),
        customThemeColorArgb = prefs[Keys.CUSTOM_THEME_COLOR],
        customFolderColorArgb = prefs[Keys.CUSTOM_FOLDER_COLOR],
        customBackgroundColorArgb = prefs[Keys.CUSTOM_BACKGROUND_COLOR],
        useBuiltInImageViewer = prefs[Keys.BUILTIN_IMAGE_VIEWER] ?: true,
        useBuiltInAudioPlayer = prefs[Keys.BUILTIN_AUDIO_PLAYER] ?: true,
        recycleBinEnabled = prefs[Keys.RECYCLE_BIN_ENABLED] ?: true,
        startupDirectory = StartupDirectory.fromKey(prefs[Keys.STARTUP_DIRECTORY]),
      )
    }

  suspend fun setGridView(enabled: Boolean) {
    context.dataStore.edit { it[Keys.GRID_VIEW] = enabled }
  }

  suspend fun setGridColumns(columns: Int) {
    context.dataStore.edit { it[Keys.GRID_COLUMNS] = columns.coerceIn(2, 6) }
  }

  suspend fun setShowHiddenFiles(show: Boolean) {
    context.dataStore.edit { it[Keys.SHOW_HIDDEN] = show }
  }

  suspend fun setSortOption(sort: SortOption) {
    context.dataStore.edit { it[Keys.SORT_OPTION] = sort.name }
  }

  suspend fun setThemeMode(mode: AppThemeMode) {
    context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setCustomThemeColor(argb: Long?) {
    context.dataStore.edit { prefs ->
      if (argb == null) prefs.remove(Keys.CUSTOM_THEME_COLOR)
      else prefs[Keys.CUSTOM_THEME_COLOR] = argb or 0xFF000000L
    }
  }

  suspend fun setCustomFolderColor(argb: Long?) {
    context.dataStore.edit { prefs ->
      if (argb == null) prefs.remove(Keys.CUSTOM_FOLDER_COLOR)
      else prefs[Keys.CUSTOM_FOLDER_COLOR] = argb or 0xFF000000L
    }
  }

  suspend fun setCustomBackgroundColor(argb: Long?) {
    context.dataStore.edit { prefs ->
      if (argb == null) prefs.remove(Keys.CUSTOM_BACKGROUND_COLOR)
      else prefs[Keys.CUSTOM_BACKGROUND_COLOR] = argb or 0xFF000000L
    }
  }

  suspend fun setUseBuiltInImageViewer(enabled: Boolean) {
    context.dataStore.edit { it[Keys.BUILTIN_IMAGE_VIEWER] = enabled }
  }

  suspend fun setUseBuiltInAudioPlayer(enabled: Boolean) {
    context.dataStore.edit { it[Keys.BUILTIN_AUDIO_PLAYER] = enabled }
  }

  suspend fun setRecycleBinEnabled(enabled: Boolean) {
    context.dataStore.edit { it[Keys.RECYCLE_BIN_ENABLED] = enabled }
  }

  suspend fun setStartupDirectory(directory: StartupDirectory) {
    context.dataStore.edit { it[Keys.STARTUP_DIRECTORY] = directory.name }
  }
}
