package io.github.npeersab.deskbridge.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.github.npeersab.deskbridge.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "deskbridge_prefs")

data class ControlSettings(
    val pointerSensitivity: Float = 1.4f,
    val scrollSensitivity: Float = 1.2f,
    val naturalScrolling: Boolean = false,
    val tapToClick: Boolean = true,
    val showEdgeScrollBar: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val keepScreenOn: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val lastDeviceAddress: String? = null
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val POINTER_SENSITIVITY = floatPreferencesKey("pointer_sensitivity")
        val SCROLL_SENSITIVITY = floatPreferencesKey("scroll_sensitivity")
        val NATURAL_SCROLLING = booleanPreferencesKey("natural_scrolling")
        val TAP_TO_CLICK = booleanPreferencesKey("tap_to_click")
        val EDGE_SCROLL_BAR = booleanPreferencesKey("edge_scroll_bar")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val LAST_DEVICE_ADDRESS = stringPreferencesKey("last_device_address")
    }

    val settingsFlow: Flow<ControlSettings> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val themeMode = runCatching { ThemeMode.valueOf(themeStr) }.getOrDefault(ThemeMode.SYSTEM)
        ControlSettings(
            pointerSensitivity = prefs[Keys.POINTER_SENSITIVITY] ?: 1.4f,
            scrollSensitivity = prefs[Keys.SCROLL_SENSITIVITY] ?: 1.2f,
            naturalScrolling = prefs[Keys.NATURAL_SCROLLING] ?: false,
            tapToClick = prefs[Keys.TAP_TO_CLICK] ?: true,
            showEdgeScrollBar = prefs[Keys.EDGE_SCROLL_BAR] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            themeMode = themeMode,
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: true,
            lastDeviceAddress = prefs[Keys.LAST_DEVICE_ADDRESS]
        )
    }

    suspend fun updatePointerSensitivity(value: Float) {
        context.dataStore.edit { it[Keys.POINTER_SENSITIVITY] = value.coerceIn(0.4f, 3.0f) }
    }

    suspend fun updateScrollSensitivity(value: Float) {
        context.dataStore.edit { it[Keys.SCROLL_SENSITIVITY] = value.coerceIn(0.4f, 2.5f) }
    }

    suspend fun updateNaturalScrolling(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NATURAL_SCROLLING] = enabled }
    }

    suspend fun updateTapToClick(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TAP_TO_CLICK] = enabled }
    }

    suspend fun updateEdgeScrollBar(enabled: Boolean) {
        context.dataStore.edit { it[Keys.EDGE_SCROLL_BAR] = enabled }
    }

    suspend fun updateHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun updateKeepScreenOn(enabled: Boolean) {
        context.dataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun updateDynamicColor(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun saveLastDeviceAddress(address: String?) {
        context.dataStore.edit { prefs ->
            if (address == null) prefs.remove(Keys.LAST_DEVICE_ADDRESS)
            else prefs[Keys.LAST_DEVICE_ADDRESS] = address
        }
    }
}
