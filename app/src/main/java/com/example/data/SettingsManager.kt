package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("infinity_qr_prefs", Context.MODE_PRIVATE)

    private val _theme = MutableStateFlow(getThemePref())
    val theme: StateFlow<String> = _theme.asStateFlow()

    private val _dynamicColor = MutableStateFlow(getDynamicColorPref())
    val dynamicColor: StateFlow<Boolean> = _dynamicColor.asStateFlow()

    private val _soundEnabled = MutableStateFlow(getSoundPref())
    val soundEnabled: StateFlow<Boolean> = _soundEnabled.asStateFlow()

    private val _vibrationEnabled = MutableStateFlow(getVibrationPref())
    val vibrationEnabled: StateFlow<Boolean> = _vibrationEnabled.asStateFlow()

    private val _autoCopy = MutableStateFlow(getAutoCopyPref())
    val autoCopy: StateFlow<Boolean> = _autoCopy.asStateFlow()

    private val _autoOpenLink = MutableStateFlow(getAutoOpenLinkPref())
    val autoOpenLink: StateFlow<Boolean> = _autoOpenLink.asStateFlow()

    private val _autoSave = MutableStateFlow(getAutoSavePref())
    val autoSave: StateFlow<Boolean> = _autoSave.asStateFlow()

    private fun getThemePref() = prefs.getString("theme", "SYSTEM") ?: "SYSTEM"
    private fun getDynamicColorPref() = prefs.getBoolean("dynamic_color", true)
    private fun getSoundPref() = prefs.getBoolean("sound_enabled", true)
    private fun getVibrationPref() = prefs.getBoolean("vibration_enabled", true)
    private fun getAutoCopyPref() = prefs.getBoolean("auto_copy", false)
    private fun getAutoOpenLinkPref() = prefs.getBoolean("auto_open_link", false)
    private fun getAutoSavePref() = prefs.getBoolean("auto_save", true)

    fun setTheme(value: String) {
        prefs.edit().putString("theme", value).apply()
        _theme.value = value
    }

    fun setDynamicColor(value: Boolean) {
        prefs.edit().putBoolean("dynamic_color", value).apply()
        _dynamicColor.value = value
    }

    fun setSoundEnabled(value: Boolean) {
        prefs.edit().putBoolean("sound_enabled", value).apply()
        _soundEnabled.value = value
    }

    fun setVibrationEnabled(value: Boolean) {
        prefs.edit().putBoolean("vibration_enabled", value).apply()
        _vibrationEnabled.value = value
    }

    fun setAutoCopy(value: Boolean) {
        prefs.edit().putBoolean("auto_copy", value).apply()
        _autoCopy.value = value
    }

    fun setAutoOpenLink(value: Boolean) {
        prefs.edit().putBoolean("auto_open_link", value).apply()
        _autoOpenLink.value = value
    }

    fun setAutoSave(value: Boolean) {
        prefs.edit().putBoolean("auto_save", value).apply()
        _autoSave.value = value
    }
}
