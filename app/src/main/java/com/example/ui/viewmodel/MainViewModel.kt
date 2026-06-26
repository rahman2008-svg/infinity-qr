package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.MyQr
import com.example.data.MyQrRepository
import com.example.data.ScanHistory
import com.example.data.ScanRepository
import com.example.data.SettingsManager
import com.example.utils.ToolsHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val scanRepository: ScanRepository,
    private val myQrRepository: MyQrRepository,
    val settingsManager: SettingsManager
) : ViewModel() {

    // --- State Observables ---
    val scanHistory: StateFlow<List<ScanHistory>> = scanRepository.allHistory
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val favorites: StateFlow<List<ScanHistory>> = scanRepository.favorites
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val myQrCodes: StateFlow<List<MyQr>> = myQrRepository.allMyQr
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val myQrFolders: StateFlow<List<String>> = myQrRepository.folders
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Settings flows
    val theme = settingsManager.theme
    val dynamicColor = settingsManager.dynamicColor
    val soundEnabled = settingsManager.soundEnabled
    val vibrationEnabled = settingsManager.vibrationEnabled
    val autoCopy = settingsManager.autoCopy
    val autoOpenLink = settingsManager.autoOpenLink
    val autoSave = settingsManager.autoSave

    // --- Active Scan Result or Temporary State ---
    private val _lastScannedResult = MutableStateFlow<ScanHistory?>(null)
    val lastScannedResult: StateFlow<ScanHistory?> = _lastScannedResult.asStateFlow()

    // --- Database CRUD Actions ---

    fun insertScanHistory(content: String, type: String, format: String) {
        viewModelScope.launch {
            val result = ToolsHelper.validateQrStructure(content)
            val newScan = ScanHistory(
                type = type,
                content = content,
                format = format,
                category = result.category,
                isFavorite = false
            )
            
            _lastScannedResult.value = newScan

            if (autoSave.value) {
                scanRepository.insert(newScan)
            }
        }
    }

    fun saveScannedResultToHistory(scanHistory: ScanHistory) {
        viewModelScope.launch {
            scanRepository.insert(scanHistory)
        }
    }

    fun toggleFavorite(scan: ScanHistory) {
        viewModelScope.launch {
            scanRepository.update(scan.copy(isFavorite = !scan.isFavorite))
        }
    }

    fun updateScanNote(scan: ScanHistory, newNote: String) {
        viewModelScope.launch {
            scanRepository.update(scan.copy(note = newNote))
        }
    }

    fun deleteScan(scan: ScanHistory) {
        viewModelScope.launch {
            scanRepository.delete(scan)
        }
    }

    fun deleteScanById(id: Int) {
        viewModelScope.launch {
            scanRepository.deleteById(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            scanRepository.clearAll()
        }
    }

    fun deleteMultipleScans(ids: List<Int>) {
        viewModelScope.launch {
            scanRepository.deleteMultiple(ids)
        }
    }

    // Generated (My QR) CRUD

    fun saveMyQr(title: String, content: String, type: String, format: String, folder: String) {
        viewModelScope.launch {
            val qr = MyQr(
                title = title,
                content = content,
                type = type,
                format = format,
                folder = if (folder.isBlank()) "General" else folder.trim()
            )
            myQrRepository.insert(qr)
        }
    }

    fun updateMyQr(qr: MyQr) {
        viewModelScope.launch {
            myQrRepository.update(qr)
        }
    }

    fun deleteMyQr(qr: MyQr) {
        viewModelScope.launch {
            myQrRepository.delete(qr)
        }
    }

    fun deleteMyQrById(id: Int) {
        viewModelScope.launch {
            myQrRepository.deleteById(id)
        }
    }

    fun resetLastScannedResult() {
        _lastScannedResult.value = null
    }

    // --- Settings Updates ---
    fun setTheme(mode: String) = settingsManager.setTheme(mode)
    fun setDynamicColor(enabled: Boolean) = settingsManager.setDynamicColor(enabled)
    fun setSoundEnabled(enabled: Boolean) = settingsManager.setSoundEnabled(enabled)
    fun setVibrationEnabled(enabled: Boolean) = settingsManager.setVibrationEnabled(enabled)
    fun setAutoCopy(enabled: Boolean) = settingsManager.setAutoCopy(enabled)
    fun setAutoOpenLink(enabled: Boolean) = settingsManager.setAutoOpenLink(enabled)
    fun setAutoSave(enabled: Boolean) = settingsManager.setAutoSave(enabled)
}

@Suppress("UNCHECKED_CAST")
class MainViewModelFactory(
    private val scanRepository: ScanRepository,
    private val myQrRepository: MyQrRepository,
    private val settingsManager: SettingsManager
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            return MainViewModel(scanRepository, myQrRepository, settingsManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
