package com.example.ui.viewmodel

import android.hardware.camera2.CameraManager
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.FavoriteKind
import com.example.data.FavoriteSlot
import com.example.data.GestureAction
import com.example.data.GestureBinding
import com.example.data.GestureTrigger
import com.example.data.HomeLayoutMode
import com.example.data.Icon3DStyle
import com.example.data.InstalledApp
import com.example.data.LauncherCloudRepository
import com.example.data.LauncherPreferences
import com.example.data.LauncherPreferencesRepository
import com.example.data.QuickFunctionType
import com.example.data.SystemLauncherExecutor
import com.google.firebase.firestore.FirebaseFirestoreException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface LauncherUiEvent {
    data class OpenDrawer(val focusSearch: Boolean = false) : LauncherUiEvent
    data object OpenSettings : LauncherUiEvent
    data object OpenHiddenApps : LauncherUiEvent
    data class ShowMessage(val text: String) : LauncherUiEvent
}

sealed interface CloudSyncState {
    data object Loading : CloudSyncState
    data class Synced(val email: String?) : CloudSyncState
    data class Error(val message: String) : CloudSyncState
}

@Immutable
data class LauncherUiState(
    val isLoadingApps: Boolean = true,
    val allApps: List<InstalledApp> = emptyList(),
    val visibleApps: List<InstalledApp> = emptyList(),
    val hiddenApps: List<InstalledApp> = emptyList(),
    val appsByPackage: Map<String, InstalledApp> = emptyMap(),
    val preferences: LauncherPreferences = LauncherPreferences(),
    val currentTimeText: String = "",
    val currentDateText: String = "",
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val isTorchOn: Boolean = false,
    val isDefaultHome: Boolean = false,
    val userEmail: String? = null,
    val cloudSyncState: CloudSyncState = CloudSyncState.Loading
)

class LauncherViewModel(
    private val appRepo: AppRepository,
    private val prefsRepo: LauncherPreferencesRepository,
    private val cloudRepo: LauncherCloudRepository,
    val executor: SystemLauncherExecutor,
    private val currentUserId: String,
    private val userEmail: String?,
    private val cameraManager: CameraManager?,
    private val batteryReader: () -> Pair<Int, Boolean>
) : ViewModel() {

    private val _allApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    private val _isLoadingApps = MutableStateFlow(true)
    private val _timeText = MutableStateFlow("")
    private val _dateText = MutableStateFlow("")
    private val _batteryPercent = MutableStateFlow(100)
    private val _isCharging = MutableStateFlow(false)
    private val _isTorchOn = MutableStateFlow(false)
    private val _isDefaultHome = MutableStateFlow(false)
    private val _cloudSyncOverride = MutableStateFlow<CloudSyncState?>(null)

    private var hasSeededInitialCloud = false

    private val _events = MutableSharedFlow<LauncherUiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<LauncherUiEvent> = _events.asSharedFlow()

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == executor.findBackFlashCameraId()) {
                _isTorchOn.value = enabled
            }
        }
    }

    private data class SystemSnapshot(
        val timeText: String,
        val dateText: String,
        val batteryPercent: Int,
        val isCharging: Boolean,
        val isTorchOn: Boolean,
        val isDefaultHome: Boolean
    )

    private val clockAndBatteryFlow = combine(
        _timeText,
        _dateText,
        _batteryPercent
    ) { timeText, dateText, batteryPercent ->
        Triple(timeText, dateText, batteryPercent)
    }

    private val hardwareStatusFlow = combine(
        _isCharging,
        _isTorchOn,
        _isDefaultHome
    ) { isCharging, isTorchOn, isDefaultHome ->
        Triple(isCharging, isTorchOn, isDefaultHome)
    }

    private val systemSnapshotFlow = combine(
        clockAndBatteryFlow,
        hardwareStatusFlow
    ) { clockBattery, hardware ->
        SystemSnapshot(
            timeText = clockBattery.first,
            dateText = clockBattery.second,
            batteryPercent = clockBattery.third,
            isCharging = hardware.first,
            isTorchOn = hardware.second,
            isDefaultHome = hardware.third
        )
    }

    // Two-tier Kotlin Flow error unwrapping for Firestore real-time profile sync
    private val cloudObserverStateFlow: StateFlow<CloudSyncState> = cloudRepo.observeProfile(currentUserId)
        .map<_, CloudSyncState> { remoteProfile ->
            if (remoteProfile == null) {
                if (!hasSeededInitialCloud) {
                    hasSeededInitialCloud = true
                    val localPrefs = prefsRepo.preferencesFlow.first()
                    val seedResult = cloudRepo.saveProfile(currentUserId, localPrefs)
                    seedResult.fold(
                        onSuccess = { CloudSyncState.Synced(userEmail) },
                        onFailure = { err ->
                            CloudSyncState.Error(err.localizedMessage ?: "No se pudo inicializar respaldo en la nube")
                        }
                    )
                } else {
                    CloudSyncState.Synced(userEmail)
                }
            } else {
                val localPrefs = prefsRepo.preferencesFlow.first()
                val merged = cloudRepo.toLauncherPreferences(
                    profile = remoteProfile,
                    honorGuideDismissed = localPrefs.honorGuideDismissed
                )
                if (merged != localPrefs) {
                    prefsRepo.applyCloudPreferences(merged)
                }
                CloudSyncState.Synced(userEmail)
            }
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing launcher cloud profile", rootError)
            emit(CloudSyncState.Error(rootError.localizedMessage ?: "Error al sincronizar con Firestore"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = CloudSyncState.Loading
        )

    private val effectiveCloudStateFlow = combine(
        cloudObserverStateFlow,
        _cloudSyncOverride
    ) { observed, override ->
        override ?: observed
    }

    val uiState: StateFlow<LauncherUiState> = combine(
        _isLoadingApps,
        _allApps,
        prefsRepo.preferencesFlow,
        systemSnapshotFlow,
        effectiveCloudStateFlow
    ) { loading, apps, prefs, sys, cloudState ->
        val appMap = apps.associateBy { it.packageName }
        val hiddenSet = prefs.hiddenPackages
        val visible = apps.filter { it.packageName !in hiddenSet }
        val hidden = apps.filter { it.packageName in hiddenSet }

        LauncherUiState(
            isLoadingApps = loading,
            allApps = apps,
            visibleApps = visible,
            hiddenApps = hidden,
            appsByPackage = appMap,
            preferences = prefs,
            currentTimeText = sys.timeText,
            currentDateText = sys.dateText,
            batteryPercent = sys.batteryPercent,
            isCharging = sys.isCharging,
            isTorchOn = sys.isTorchOn,
            isDefaultHome = sys.isDefaultHome,
            userEmail = userEmail,
            cloudSyncState = cloudState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = LauncherUiState(userEmail = userEmail)
    )

    init {
        refreshApps()
        refreshSystemStatus()
        runCatching {
            cameraManager?.registerTorchCallback(torchCallback, Handler(Looper.getMainLooper()))
        }
    }

    override fun onCleared() {
        super.onCleared()
        runCatching { cameraManager?.unregisterTorchCallback(torchCallback) }
    }

    fun refreshApps(forceReloadIcons: Boolean = false) {
        viewModelScope.launch {
            _isLoadingApps.value = true
            val loaded = appRepo.loadInstalledApps(forceRefreshIcons = forceReloadIcons)
            _allApps.value = loaded
            _isLoadingApps.value = false
        }
    }

    fun refreshSystemStatus() {
        refreshClock(uiState.value.preferences.use24HourClock)
        refreshBattery()
        _isDefaultHome.value = executor.isDefaultLauncher()
    }

    fun refreshClock(use24Hour: Boolean = uiState.value.preferences.use24HourClock) {
        val now = Date()
        val timePattern = if (use24Hour) "HH:mm" else "h:mm a"
        val timeFmt = SimpleDateFormat(timePattern, Locale.getDefault())
        val dateFmt = SimpleDateFormat("EEEE · d MMM", Locale("es", "ES"))
        _timeText.value = timeFmt.format(now)
        _dateText.value = dateFmt.format(now).uppercase(Locale("es", "ES"))
    }

    fun refreshBattery() {
        val (pct, charging) = batteryReader()
        _batteryPercent.value = pct
        _isCharging.value = charging
    }

    fun toggleTorch() {
        val target = !_isTorchOn.value
        val result = executor.setTorchEnabled(target)
        result.onSuccess { newState ->
            _isTorchOn.value = newState
            _events.tryEmit(
                LauncherUiEvent.ShowMessage(
                    if (newState) "Linterna encendida" else "Linterna apagada"
                )
            )
        }.onFailure {
            _events.tryEmit(LauncherUiEvent.ShowMessage("Flash no disponible en este dispositivo"))
        }
    }

    fun launchFavorite(slot: FavoriteSlot) {
        when (slot.kind) {
            FavoriteKind.FUNCTION -> {
                val fn = slot.functionType ?: return
                val launched = executor.launchQuickFunction(fn) { toggleTorch() }
                if (!launched) {
                    _events.tryEmit(LauncherUiEvent.ShowMessage("No se encontró la función ${slot.label}"))
                }
            }
            FavoriteKind.APP -> {
                val pkg = slot.packageName ?: return
                val activity = uiState.value.appsByPackage[pkg]?.activityName
                if (!executor.launchApp(pkg, activity)) {
                    _events.tryEmit(LauncherUiEvent.ShowMessage("No se pudo abrir ${slot.label}"))
                }
            }
        }
    }

    fun launchApp(app: InstalledApp) {
        if (!executor.launchApp(app.packageName, app.activityName)) {
            _events.tryEmit(LauncherUiEvent.ShowMessage("No se pudo abrir ${app.label}"))
        }
    }

    fun executeGesture(trigger: GestureTrigger) {
        val binding = uiState.value.preferences.gestures[trigger] ?: return
        when (binding.action) {
            GestureAction.OPEN_DRAWER -> _events.tryEmit(LauncherUiEvent.OpenDrawer(focusSearch = false))
            GestureAction.QUICK_SEARCH -> _events.tryEmit(LauncherUiEvent.OpenDrawer(focusSearch = true))
            GestureAction.TOGGLE_TORCH -> toggleTorch()
            GestureAction.OPEN_CAMERA -> executor.launchQuickFunction(QuickFunctionType.CAMERA) {}
            GestureAction.OPEN_PHONE -> executor.launchQuickFunction(QuickFunctionType.PHONE) {}
            GestureAction.OPEN_MESSAGES -> executor.launchQuickFunction(QuickFunctionType.MESSAGES) {}
            GestureAction.OPEN_ALARMS -> executor.launchQuickFunction(QuickFunctionType.ALARMS) {}
            GestureAction.EXPAND_NOTIFICATIONS -> {
                if (!executor.expandNotificationShade()) {
                    _events.tryEmit(LauncherUiEvent.OpenDrawer(focusSearch = true))
                }
            }
            GestureAction.OPEN_HIDDEN_APPS -> _events.tryEmit(LauncherUiEvent.OpenHiddenApps)
            GestureAction.OPEN_LAUNCHER_SETTINGS -> _events.tryEmit(LauncherUiEvent.OpenSettings)
            GestureAction.LAUNCH_APP -> {
                val pkg = binding.targetPackageName
                if (pkg != null) {
                    val activity = uiState.value.appsByPackage[pkg]?.activityName
                    if (!executor.launchApp(pkg, activity)) {
                        _events.tryEmit(
                            LauncherUiEvent.ShowMessage(
                                "No se pudo abrir ${binding.targetAppLabel ?: pkg}"
                            )
                        )
                    }
                }
            }
            GestureAction.NONE -> Unit
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            _cloudSyncOverride.value = CloudSyncState.Loading
            val currentPrefs = prefsRepo.preferencesFlow.first()
            cloudRepo.saveProfile(currentUserId, currentPrefs).fold(
                onSuccess = {
                    _cloudSyncOverride.value = CloudSyncState.Synced(userEmail)
                    _events.tryEmit(LauncherUiEvent.ShowMessage("Respaldo sincronizado"))
                },
                onFailure = { err ->
                    _cloudSyncOverride.value = CloudSyncState.Error(
                        err.localizedMessage ?: "Error al sincronizar"
                    )
                }
            )
        }
    }

    private fun pushPrefsToCloud() {
        viewModelScope.launch {
            val latest = prefsRepo.preferencesFlow.first()
            cloudRepo.saveProfile(currentUserId, latest).fold(
                onSuccess = { _cloudSyncOverride.value = CloudSyncState.Synced(userEmail) },
                onFailure = { err ->
                    _cloudSyncOverride.value = CloudSyncState.Error(
                        err.localizedMessage ?: "Sin conexión para respaldo"
                    )
                }
            )
        }
    }

    fun setAppHidden(packageName: String, hidden: Boolean) {
        viewModelScope.launch {
            prefsRepo.setAppHidden(packageName, hidden)
            if (hidden) {
                val currentFavs = prefsRepo.preferencesFlow.first().favorites
                val cleaned = currentFavs.filterNot {
                    it.kind == FavoriteKind.APP && it.packageName == packageName
                }
                if (cleaned.size != currentFavs.size) {
                    prefsRepo.saveFavorites(cleaned)
                }
            }
            pushPrefsToCloud()
        }
    }

    fun toggleFavoriteApp(app: InstalledApp) {
        viewModelScope.launch {
            val current = prefsRepo.preferencesFlow.first().favorites.toMutableList()
            val slotId = "app_${app.packageName}"
            val existingIdx = current.indexOfFirst { it.id == slotId }
            if (existingIdx >= 0) {
                current.removeAt(existingIdx)
                _events.tryEmit(LauncherUiEvent.ShowMessage("${app.label} quitada de acceso rápido"))
            } else {
                current.add(
                    FavoriteSlot(
                        id = slotId,
                        kind = FavoriteKind.APP,
                        label = app.label,
                        subtitle = "Aplicación",
                        packageName = app.packageName
                    )
                )
                _events.tryEmit(LauncherUiEvent.ShowMessage("${app.label} añadida a acceso rápido"))
            }
            prefsRepo.saveFavorites(current)
            pushPrefsToCloud()
        }
    }

    fun toggleFavoriteFunction(fn: QuickFunctionType) {
        viewModelScope.launch {
            val current = prefsRepo.preferencesFlow.first().favorites.toMutableList()
            val existingIdx = current.indexOfFirst { it.id == fn.id }
            if (existingIdx >= 0) {
                current.removeAt(existingIdx)
            } else {
                current.add(
                    FavoriteSlot(
                        id = fn.id,
                        kind = FavoriteKind.FUNCTION,
                        label = fn.label,
                        subtitle = fn.subtitle,
                        functionType = fn
                    )
                )
            }
            prefsRepo.saveFavorites(current)
            pushPrefsToCloud()
        }
    }

    fun removeFavorite(slotId: String) {
        viewModelScope.launch {
            val updated = prefsRepo.preferencesFlow.first().favorites.filterNot { it.id == slotId }
            prefsRepo.saveFavorites(updated)
            pushPrefsToCloud()
        }
    }

    fun moveFavoriteUp(slotId: String) {
        viewModelScope.launch {
            val list = prefsRepo.preferencesFlow.first().favorites.toMutableList()
            val idx = list.indexOfFirst { it.id == slotId }
            if (idx > 0) {
                val item = list.removeAt(idx)
                list.add(idx - 1, item)
                prefsRepo.saveFavorites(list)
                pushPrefsToCloud()
            }
        }
    }

    fun moveFavoriteDown(slotId: String) {
        viewModelScope.launch {
            val list = prefsRepo.preferencesFlow.first().favorites.toMutableList()
            val idx = list.indexOfFirst { it.id == slotId }
            if (idx in 0 until list.lastIndex) {
                val item = list.removeAt(idx)
                list.add(idx + 1, item)
                prefsRepo.saveFavorites(list)
                pushPrefsToCloud()
            }
        }
    }

    fun updateGesture(
        trigger: GestureTrigger,
        action: GestureAction,
        targetPackageName: String? = null,
        targetAppLabel: String? = null
    ) {
        viewModelScope.launch {
            prefsRepo.saveGesture(
                GestureBinding(
                    trigger = trigger,
                    action = action,
                    targetPackageName = targetPackageName,
                    targetAppLabel = targetAppLabel
                )
            )
            pushPrefsToCloud()
        }
    }

    fun resetDefaultGestures() {
        viewModelScope.launch {
            prefsRepo.resetDefaultGestures()
            pushPrefsToCloud()
            _events.tryEmit(LauncherUiEvent.ShowMessage("Gestos restablecidos"))
        }
    }

    fun setLayoutMode(mode: HomeLayoutMode) {
        viewModelScope.launch {
            prefsRepo.setLayoutMode(mode)
            pushPrefsToCloud()
        }
    }

    fun setIcon3DStyle(style: Icon3DStyle) {
        viewModelScope.launch {
            prefsRepo.setIcon3DStyle(style)
            pushPrefsToCloud()
        }
    }

    fun setShowBatteryPercent(show: Boolean) {
        viewModelScope.launch {
            prefsRepo.setShowBatteryPercent(show)
            pushPrefsToCloud()
        }
    }

    fun setUse24HourClock(use24h: Boolean) {
        viewModelScope.launch {
            prefsRepo.setUse24HourClock(use24h)
            refreshClock(use24h)
            pushPrefsToCloud()
        }
    }

    fun setShowGridLabels(show: Boolean) {
        viewModelScope.launch {
            prefsRepo.setShowGridLabels(show)
            pushPrefsToCloud()
        }
    }

    fun dismissHonorGuide() {
        viewModelScope.launch { prefsRepo.dismissHonorGuide() }
    }

    private companion object {
        const val TAG = "LauncherVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
