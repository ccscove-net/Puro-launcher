package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.hardware.camera2.CameraManager
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.signOut
import com.example.data.AppRepository
import com.example.data.LauncherCloudRepository
import com.example.data.LauncherPreferencesRepository
import com.example.data.SystemLauncherExecutor
import com.example.ui.screens.AppDrawerScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.GesturesScreen
import com.example.ui.screens.HiddenAppsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrganizeFavoritesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PuroLauncherTheme
import com.example.ui.viewmodel.LauncherUiEvent
import com.example.ui.viewmodel.LauncherViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableSharedFlow

object PuroRoutes {
    const val HOME = "home"
    const val DRAWER = "drawer?focusSearch={focusSearch}"
    const val SETTINGS = "settings"
    const val ORGANIZE = "organize"
    const val HIDDEN = "hidden"
    const val GESTURES = "gestures"

    fun drawer(focusSearch: Boolean) = "drawer?focusSearch=$focusSearch"
}

class MainActivity : ComponentActivity() {

    private val homePressSignal = MutableSharedFlow<Unit>(extraBufferCapacity = 2)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE),
            navigationBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE)
        )

        setContent {
            PuroLauncherTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PureWhite),
                    color = PureWhite
                ) {
                    AppNavigation(homePressSignal = homePressSignal)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            homePressSignal.tryEmit(Unit)
        }
    }
}

@Composable
fun AppNavigation(homePressSignal: MutableSharedFlow<Unit>) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            }
        )
    } else {
        val uid = user.uid
        key(uid) {
            AuthenticatedLauncherHost(
                currentUserId = uid,
                userEmail = user.email,
                homePressSignal = homePressSignal
            )
        }
    }
}

@Composable
fun AuthenticatedLauncherHost(
    currentUserId: String,
    userEmail: String?,
    homePressSignal: MutableSharedFlow<Unit>
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: LauncherViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val appContext = app.applicationContext
                val databaseId = appContext.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                val cameraMgr = appContext.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
                val batteryReader: () -> Pair<Int, Boolean> = {
                    val intent = appContext.registerReceiver(
                        null,
                        IntentFilter(Intent.ACTION_BATTERY_CHANGED)
                    )
                    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
                    val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 100
                    val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
                    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL
                    pct to charging
                }

                LauncherViewModel(
                    appRepo = AppRepository(appContext),
                    prefsRepo = LauncherPreferencesRepository(appContext),
                    cloudRepo = LauncherCloudRepository(db),
                    executor = SystemLauncherExecutor(appContext),
                    currentUserId = currentUserId,
                    userEmail = userEmail,
                    cameraManager = cameraMgr,
                    batteryReader = batteryReader
                )
            }
        }
    )

    // Register battery-friendly system receivers ONLY while resumed
    DisposableEffect(lifecycleOwner, viewModel) {
        val timeAndBatteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                when (intent?.action) {
                    Intent.ACTION_TIME_TICK,
                    Intent.ACTION_TIME_CHANGED,
                    Intent.ACTION_TIMEZONE_CHANGED -> viewModel.refreshClock()
                    Intent.ACTION_BATTERY_CHANGED -> viewModel.refreshBattery()
                }
            }
        }
        val packageReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                viewModel.refreshApps(forceReloadIcons = true)
            }
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    viewModel.refreshSystemStatus()
                    val timeBatteryFilter = IntentFilter().apply {
                        addAction(Intent.ACTION_TIME_TICK)
                        addAction(Intent.ACTION_TIME_CHANGED)
                        addAction(Intent.ACTION_TIMEZONE_CHANGED)
                        addAction(Intent.ACTION_BATTERY_CHANGED)
                    }
                    val pkgFilter = IntentFilter().apply {
                        addAction(Intent.ACTION_PACKAGE_ADDED)
                        addAction(Intent.ACTION_PACKAGE_REMOVED)
                        addAction(Intent.ACTION_PACKAGE_CHANGED)
                        addDataScheme("package")
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        context.registerReceiver(
                            timeAndBatteryReceiver,
                            timeBatteryFilter,
                            Context.RECEIVER_NOT_EXPORTED
                        )
                        context.registerReceiver(
                            packageReceiver,
                            pkgFilter,
                            Context.RECEIVER_NOT_EXPORTED
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        context.registerReceiver(timeAndBatteryReceiver, timeBatteryFilter)
                        @Suppress("DEPRECATION")
                        context.registerReceiver(packageReceiver, pkgFilter)
                    }
                }
                Lifecycle.Event.ON_PAUSE -> {
                    runCatching { context.unregisterReceiver(timeAndBatteryReceiver) }
                    runCatching { context.unregisterReceiver(packageReceiver) }
                }
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            runCatching { context.unregisterReceiver(timeAndBatteryReceiver) }
            runCatching { context.unregisterReceiver(packageReceiver) }
        }
    }

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()

    val defaultHomeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshSystemStatus()
    }

    LaunchedEffect(homePressSignal) {
        homePressSignal.collect {
            navController.popBackStack(PuroRoutes.HOME, inclusive = false)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is LauncherUiEvent.OpenDrawer -> {
                    navController.navigate(PuroRoutes.drawer(event.focusSearch)) {
                        launchSingleTop = true
                    }
                }
                LauncherUiEvent.OpenSettings -> {
                    navController.navigate(PuroRoutes.SETTINGS) {
                        launchSingleTop = true
                    }
                }
                LauncherUiEvent.OpenHiddenApps -> {
                    navController.navigate(PuroRoutes.HIDDEN) {
                        launchSingleTop = true
                    }
                }
                is LauncherUiEvent.ShowMessage -> {
                    Toast.makeText(context, event.text, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    DisposableEffect(state.preferences.use24HourClock) {
        viewModel.refreshClock(state.preferences.use24HourClock)
        onDispose {}
    }

    NavHost(
        navController = navController,
        startDestination = PuroRoutes.HOME,
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite),
        enterTransition = { fadeIn(animationSpec = tween(160)) },
        exitTransition = { fadeOut(animationSpec = tween(140)) },
        popEnterTransition = { fadeIn(animationSpec = tween(150)) },
        popExitTransition = { fadeOut(animationSpec = tween(140)) }
    ) {
        composable(PuroRoutes.HOME) {
            HomeScreen(
                state = state,
                onLaunchFavorite = { slot -> viewModel.launchFavorite(slot) },
                onOpenDrawer = { focusSearch ->
                    navController.navigate(PuroRoutes.drawer(focusSearch)) {
                        launchSingleTop = true
                    }
                },
                onOpenSettings = {
                    navController.navigate(PuroRoutes.SETTINGS) {
                        launchSingleTop = true
                    }
                },
                onOpenOrganize = {
                    navController.navigate(PuroRoutes.ORGANIZE) {
                        launchSingleTop = true
                    }
                },
                onTriggerGesture = { trigger -> viewModel.executeGesture(trigger) },
                onDismissHonorGuide = { viewModel.dismissHonorGuide() }
            )
        }

        composable(
            route = PuroRoutes.DRAWER,
            arguments = listOf(
                navArgument("focusSearch") {
                    type = NavType.BoolType
                    defaultValue = false
                }
            ),
            enterTransition = {
                slideInVertically(animationSpec = tween(180)) { it / 5 } + fadeIn(tween(150))
            },
            popExitTransition = {
                slideOutVertically(animationSpec = tween(160)) { it / 5 } + fadeOut(tween(130))
            }
        ) { backStackEntry ->
            val focusSearch = backStackEntry.arguments?.getBoolean("focusSearch") ?: false
            AppDrawerScreen(
                state = state,
                focusSearchOnOpen = focusSearch,
                onBack = { navController.popBackStack() },
                onLaunchApp = { app -> viewModel.launchApp(app) },
                onToggleFavoriteApp = { app -> viewModel.toggleFavoriteApp(app) },
                onHideApp = { app ->
                    viewModel.setAppHidden(app.packageName, true)
                    Toast.makeText(context, "${app.label} ocultada", Toast.LENGTH_SHORT).show()
                },
                onOpenAppInfo = { app -> viewModel.executor.openAppInfo(app.packageName) },
                onOpenHiddenApps = {
                    navController.navigate(PuroRoutes.HIDDEN) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(PuroRoutes.SETTINGS) {
            SettingsScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onRequestDefaultLauncher = {
                    val roleIntent = viewModel.executor.createDefaultHomeRoleIntent()
                    if (roleIntent != null) {
                        defaultHomeLauncher.launch(roleIntent)
                    } else {
                        viewModel.executor.openHomeLauncherSettings()
                    }
                },
                onOpenSystemAppDetails = {
                    viewModel.executor.openAppInfo(context.packageName)
                },
                onOpenOrganize = {
                    navController.navigate(PuroRoutes.ORGANIZE) {
                        launchSingleTop = true
                    }
                },
                onOpenHiddenApps = {
                    navController.navigate(PuroRoutes.HIDDEN) {
                        launchSingleTop = true
                    }
                },
                onOpenGestures = {
                    navController.navigate(PuroRoutes.GESTURES) {
                        launchSingleTop = true
                    }
                },
                onSelectLayoutMode = { mode -> viewModel.setLayoutMode(mode) },
                onSelectIcon3DStyle = { style -> viewModel.setIcon3DStyle(style) },
                onToggleShowBattery = { show -> viewModel.setShowBatteryPercent(show) },
                onToggle24HourClock = { use24h -> viewModel.setUse24HourClock(use24h) },
                onToggleGridLabels = { show -> viewModel.setShowGridLabels(show) },
                onSyncNow = { viewModel.syncNow() },
                onSignOut = { signOut(credentialManager, scope) }
            )
        }

        composable(PuroRoutes.ORGANIZE) {
            OrganizeFavoritesScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onMoveUp = { id -> viewModel.moveFavoriteUp(id) },
                onMoveDown = { id -> viewModel.moveFavoriteDown(id) },
                onRemoveFavorite = { id -> viewModel.removeFavorite(id) },
                onToggleFunction = { fn -> viewModel.toggleFavoriteFunction(fn) },
                onToggleApp = { app -> viewModel.toggleFavoriteApp(app) }
            )
        }

        composable(PuroRoutes.HIDDEN) {
            HiddenAppsScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onSetHidden = { pkg, hidden -> viewModel.setAppHidden(pkg, hidden) },
                onLaunchApp = { app -> viewModel.launchApp(app) }
            )
        }

        composable(PuroRoutes.GESTURES) {
            GesturesScreen(
                state = state,
                onBack = { navController.popBackStack() },
                onUpdateGesture = { trigger, action, pkg, label ->
                    viewModel.updateGesture(trigger, action, pkg, label)
                },
                onResetDefaults = { viewModel.resetDefaultGestures() }
            )
        }
    }
}
