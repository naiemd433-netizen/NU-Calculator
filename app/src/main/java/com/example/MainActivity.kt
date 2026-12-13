package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.onGoogleSignInClicked
import com.example.auth.signOutGoogle
import com.example.data.AcademicRecordRepository
import com.example.data.UserPreferencesRepository
import com.example.data.local.LocalRecordRepository
import com.example.data.local.NuCgpaDatabase
import com.example.i18n.AppStringsProvider
import com.example.model.AppLanguage
import com.example.ui.CgpaViewModel
import com.example.ui.RecordsUiState
import com.example.ui.components.DepartmentPickerDialog
import com.example.ui.components.LanguageTogglePill
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.NuRulesScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.SimulatorScreen
import com.example.ui.screens.YearDetailScreen
import com.example.ui.theme.NuCgpaTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

enum class NuTab {
    DASHBOARD,
    SIMULATOR,
    RULES,
    SETTINGS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val prefsRepository = remember(context) {
                UserPreferencesRepository(context.applicationContext)
            }
            val language by prefsRepository.languageFlow
                .collectAsStateWithLifecycle(initialValue = AppLanguage.BANGLA)
            val scope = rememberCoroutineScope()

            NuCgpaTheme(language = language) {
                AppNavigation(
                    language = language,
                    onSelectLanguage = { lang ->
                        scope.launch { prefsRepository.setLanguage(lang) }
                    },
                    prefsRepository = prefsRepository
                )
            }
        }
    }
}

@Composable
fun AppNavigation(
    language: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    prefsRepository: UserPreferencesRepository
) {
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val offlineMode by prefsRepository.offlineModeFlow
        .collectAsStateWithLifecycle(initialValue = false)
    val scope = rememberCoroutineScope()

    val user = currentUser
    if (user == null && !offlineMode) {
        AuthScreen(
            language = language,
            onSelectLanguage = onSelectLanguage,
            onAuthSuccess = {},
            onContinueOffline = {
                scope.launch { prefsRepository.setOfflineMode(true) }
            }
        )
    } else {
        val scopeKey = user?.uid ?: "local_device"
        key(scopeKey) {
            NuCgpaAppShell(
                user = user,
                language = language,
                onSelectLanguage = onSelectLanguage,
                prefsRepository = prefsRepository
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NuCgpaAppShell(
    user: FirebaseUser?,
    language: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    prefsRepository: UserPreferencesRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: CgpaViewModel = viewModel(
        key = user?.uid ?: "local_device",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val localRepo = LocalRecordRepository(NuCgpaDatabase.getInstance(app).nuCgpaDao())
                val cloudRepo = if (user != null) {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    AcademicRecordRepository(FirebaseFirestore.getInstance(databaseId))
                } else {
                    null
                }
                CgpaViewModel(
                    localRepository = localRepo,
                    cloudRepository = cloudRepo,
                    prefsRepository = prefsRepository,
                    currentUserId = user?.uid
                )
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val simulatedRecord by viewModel.simulatedRecord.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()

    val strings = AppStringsProvider.get(language)
    val snackbarHostState = remember { SnackbarHostState() }

    var selectedTab by rememberSaveable { mutableStateOf(NuTab.DASHBOARD) }
    var openedYearNumber by rememberSaveable { mutableStateOf<Int?>(null) }
    var showDepartmentPicker by remember { mutableStateOf(false) }

    LaunchedEffect(actionMessage) {
        actionMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissActionMessage()
        }
    }

    val activeRecord = (uiState as? RecordsUiState.Success)?.activeRecord
    val allRecords = (uiState as? RecordsUiState.Success)?.records ?: emptyList()

    if (openedYearNumber != null && activeRecord != null) {
        val yearEntry = activeRecord.years.firstOrNull { it.yearNumber == openedYearNumber }
        if (yearEntry != null) {
            YearDetailScreen(
                yearEntry = yearEntry,
                strings = strings,
                language = language,
                onBack = { openedYearNumber = null },
                onQuickGradeCourse = { courseId, gradeCode ->
                    viewModel.updateCourseGrade(yearEntry.yearNumber, courseId, gradeCode, null)
                },
                onUpsertCourse = { course ->
                    viewModel.upsertCourse(yearEntry.yearNumber, course)
                },
                onDeleteCourse = { courseId ->
                    viewModel.deleteCourse(yearEntry.yearNumber, courseId)
                },
                onSaveYearResult = {
                    viewModel.saveYearResultExplicitly(
                        yearNumber = yearEntry.yearNumber,
                        confirmationMessage = strings.yearSavedConfirmation(strings.yearLabel(yearEntry.yearNumber))
                    )
                }
            )
            return
        }
    }

    val navItems = listOf(
        Triple(NuTab.DASHBOARD, strings.navDashboard, Icons.Filled.Calculate to Icons.Outlined.Calculate),
        Triple(NuTab.SIMULATOR, strings.navSimulator, Icons.Filled.Tune to Icons.Outlined.Tune),
        Triple(NuTab.RULES, strings.navRules, Icons.AutoMirrored.Filled.MenuBook to Icons.AutoMirrored.Outlined.MenuBook),
        Triple(NuTab.SETTINGS, strings.navSettings, Icons.Filled.Person to Icons.Outlined.Person)
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = strings.appTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.universitySubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        LanguageTogglePill(
                            language = language,
                            onSelectLanguage = onSelectLanguage,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 840.dp)
                            .fillMaxSize()
                    ) {
                        when (selectedTab) {
                            NuTab.DASHBOARD -> DashboardScreen(
                                uiState = uiState,
                                strings = strings,
                                language = language,
                                isMutating = isMutating,
                                onOpenDepartmentPicker = { showDepartmentPicker = true },
                                onLoadOfficialSample = { viewModel.loadOfficialNuExample() },
                                onSwitchMode = { mode -> viewModel.switchCalculationMode(mode) },
                                onOpenYear = { yearNum -> openedYearNumber = yearNum },
                                onUpdateQuickYear = { yearNum, credits, eps ->
                                    viewModel.updateQuickYear(
                                        yearNumber = yearNum,
                                        credits = credits,
                                        earnedPoints = eps,
                                        confirmationMessage = strings.yearSavedConfirmation(strings.yearLabel(yearNum))
                                    )
                                }
                            )

                            NuTab.SIMULATOR -> SimulatorScreen(
                                savedRecord = activeRecord,
                                simulatedRecord = simulatedRecord,
                                strings = strings,
                                language = language,
                                onEnsureDraft = { viewModel.ensureSimulationDraft() },
                                onUpdateSimGrade = { yr, cId, g ->
                                    viewModel.updateSimulatedGrade(yr, cId, g)
                                },
                                onReset = { viewModel.resetSimulation() },
                                onApplyToSaved = { viewModel.applySimulationToSaved() }
                            )

                            NuTab.RULES -> NuRulesScreen(
                                strings = strings,
                                language = language
                            )

                            NuTab.SETTINGS -> ProfileSettingsScreen(
                                user = user,
                                strings = strings,
                                language = language,
                                records = allRecords,
                                activeRecordId = activeRecord?.id,
                                onSelectLanguage = onSelectLanguage,
                                onSelectRecord = { id ->
                                    viewModel.selectRecord(id)
                                    selectedTab = NuTab.DASHBOARD
                                },
                                onDeleteRecord = { id -> viewModel.deleteRecord(id) },
                                onOpenDepartmentPicker = { showDepartmentPicker = true },
                                onLoadOfficialSample = {
                                    viewModel.loadOfficialNuExample()
                                    selectedTab = NuTab.DASHBOARD
                                },
                                onSignInWithGoogle = {
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = {
                                            scope.launch { prefsRepository.setOfflineMode(false) }
                                        },
                                        onAuthError = { msg ->
                                            scope.launch { snackbarHostState.showSnackbar(msg) }
                                        },
                                        scope = scope
                                    )
                                },
                                onSignOut = {
                                    signOutGoogle(
                                        credentialManager = credentialManager,
                                        scope = scope
                                    ) {
                                        scope.launch { prefsRepository.setOfflineMode(false) }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDepartmentPicker) {
        DepartmentPickerDialog(
            strings = strings,
            language = language,
            onDismiss = { showDepartmentPicker = false },
            onConfirmDepartment = { dept, profileName, session ->
                viewModel.createRecordFromDepartment(dept, profileName, session)
                showDepartmentPicker = false
                selectedTab = NuTab.DASHBOARD
            }
        )
    }
}
