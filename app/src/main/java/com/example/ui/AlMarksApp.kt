package com.example.ui

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.core.view.WindowCompat
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.DateUtils
import com.example.data.model.PaperEntry
import com.example.data.model.Subject
import com.example.data.model.ThemeMode
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.LogPaperSheet
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AlMarksTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val title: String,
    val subtitle: String,
) {
    OVERVIEW(
        labelRes = R.string.nav_overview,
        selectedIcon = Icons.Rounded.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        title = "AL Marks",
        subtitle = "G.C.E. A/L Paper Tracker",
    ),
    ANALYTICS(
        labelRes = R.string.nav_analytics,
        selectedIcon = Icons.Rounded.Analytics,
        unselectedIcon = Icons.Outlined.Analytics,
        title = "Analytics",
        subtitle = "Trends & weakness finder",
    ),
    HISTORY(
        labelRes = R.string.nav_history,
        selectedIcon = Icons.Rounded.History,
        unselectedIcon = Icons.Outlined.History,
        title = "History",
        subtitle = "Search, filter & edit papers",
    ),
    SETTINGS(
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        title = "Settings",
        subtitle = "Goals, theme & backups",
    ),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlMarksApp(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val useDarkTheme = when (state.prefs.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by remember { mutableStateOf(AppTab.OVERVIEW) }
    var showLogSheet by remember { mutableStateOf(false) }
    var editingPaper by remember { mutableStateOf<PaperEntry?>(null) }
    var sheetInitialSubject by remember { mutableStateOf<Subject?>(null) }

    // Zero-permission Storage Access Framework launchers for backup export & import
    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val json = viewModel.buildJsonExport()
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }.isSuccess
                }
                viewModel.emitMessage(if (ok) "JSON backup exported" else "Could not write JSON backup")
            }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val csv = viewModel.buildCsvExport()
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(csv.toByteArray(Charsets.UTF_8))
                        }
                    }.isSuccess
                }
                viewModel.emitMessage(if (ok) "CSV spreadsheet exported" else "Could not write CSV file")
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val content = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    }.getOrNull()
                }
                if (content != null) {
                    viewModel.importBackupContent(content)
                } else {
                    viewModel.emitMessage("Could not read selected file")
                }
            }
        }
    }

    // Observe transient snackbar messages + Undo delete
    LaunchedEffect(viewModel) {
        viewModel.messages.collect { msg ->
            when (msg) {
                is UiMessage.Info -> {
                    snackbarHostState.showSnackbar(
                        message = msg.text,
                        duration = SnackbarDuration.Short,
                    )
                }
                is UiMessage.Deleted -> {
                    val result = snackbarHostState.showSnackbar(
                        message = "Deleted ${msg.paper.displayTitle}",
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Long,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.restorePaper(msg.paper)
                    }
                }
            }
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !useDarkTheme
            controller.isAppearanceLightNavigationBars = !useDarkTheme
        }
    }

    AlMarksTheme(darkTheme = useDarkTheme) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            val useRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            FloatingActionButton(
                                onClick = {
                                    editingPaper = null
                                    sheetInitialSubject = null
                                    showLogSheet = true
                                },
                                modifier = Modifier
                                    .padding(top = 8.dp, bottom = 12.dp)
                                    .testTag("rail_fab_log_paper"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.action_log_paper),
                                )
                            }
                        },
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background,
                                scrolledContainerColor = MaterialTheme.colorScheme.surface,
                            ),
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (currentTab == AppTab.OVERVIEW) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = "A/L",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                ),
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                    }
                                    Column {
                                        Text(
                                            text = currentTab.title,
                                            style = MaterialTheme.typography.headlineMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                        Text(
                                            text = currentTab.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { viewModel.toggleQuickTheme(useDarkTheme) },
                                    modifier = Modifier.testTag("top_bar_theme_toggle"),
                                ) {
                                    Icon(
                                        imageVector = if (useDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                        contentDescription = stringResource(R.string.action_toggle_theme),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            },
                        )
                    },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 2.dp,
                            ) {
                                AppTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes),
                                            )
                                        },
                                        label = { Text(stringResource(tab.labelRes)) },
                                        modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                                    )
                                }
                            }
                        }
                    },
                    floatingActionButton = {
                        if (!useRail && currentTab != AppTab.SETTINGS) {
                            ExtendedFloatingActionButton(
                                onClick = {
                                    editingPaper = null
                                    sheetInitialSubject = null
                                    showLogSheet = true
                                },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                    )
                                },
                                text = { Text(stringResource(R.string.action_log_paper)) },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.testTag("fab_log_paper"),
                            )
                        }
                    },
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        Crossfade(targetState = currentTab, label = "tab_transition") { tab ->
                            when (tab) {
                                AppTab.OVERVIEW -> DashboardScreen(
                                    stats = state.dashboardStats,
                                    prefs = state.prefs,
                                    onLogPaper = { subj ->
                                        editingPaper = null
                                        sheetInitialSubject = subj
                                        showLogSheet = true
                                    },
                                    onEditPaper = { paper ->
                                        editingPaper = paper
                                        sheetInitialSubject = null
                                        showLogSheet = true
                                    },
                                    onOpenAnalytics = { currentTab = AppTab.ANALYTICS },
                                    onOpenHistory = { currentTab = AppTab.HISTORY },
                                    onLoadSampleData = { viewModel.loadSampleData() },
                                )
                                AppTab.ANALYTICS -> AnalyticsScreen(
                                    snapshot = state.analyticsSnapshot,
                                    prefs = state.prefs,
                                    filterMode = state.analyticsFilterMode,
                                    selectedTeacher = state.analyticsTeacher,
                                    availableTeachers = state.availableTeachers,
                                    onFilterModeChange = viewModel::setAnalyticsFilterMode,
                                    onTeacherSelect = viewModel::setAnalyticsTeacher,
                                    onBack = { currentTab = AppTab.OVERVIEW },
                                )
                                AppTab.HISTORY -> HistoryScreen(
                                    allPapers = state.papers,
                                    availableTeachers = state.availableTeachers,
                                    onEditPaper = { paper ->
                                        editingPaper = paper
                                        sheetInitialSubject = null
                                        showLogSheet = true
                                    },
                                    onDeletePaper = viewModel::deletePaper,
                                    onBack = { currentTab = AppTab.OVERVIEW },
                                )
                                AppTab.SETTINGS -> SettingsScreen(
                                    prefs = state.prefs,
                                    totalPapers = state.papers.size,
                                    onThemeModeChange = viewModel::setThemeMode,
                                    onOverallTargetChange = viewModel::setOverallTarget,
                                    onSubjectTargetChange = viewModel::setSubjectTarget,
                                    onAddTeacher = viewModel::addTeacher,
                                    onRemoveTeacher = viewModel::removeTeacher,
                                    onExportJson = {
                                        exportJsonLauncher.launch("al_marks_backup_${DateUtils.todayIso()}.json")
                                    },
                                    onExportCsv = {
                                        exportCsvLauncher.launch("al_marks_papers_${DateUtils.todayIso()}.csv")
                                    },
                                    onImportBackup = {
                                        importLauncher.launch(
                                            arrayOf("application/json", "text/csv", "text/comma-separated-values", "text/plain", "*/*")
                                        )
                                    },
                                    onLoadSampleData = { viewModel.loadSampleData() },
                                    onClearAllData = { viewModel.clearAllData() },
                                    onBack = { currentTab = AppTab.OVERVIEW },
                                )
                            }
                        }
                    }
                }
            }

            if (showLogSheet) {
                LogPaperSheet(
                    editingPaper = editingPaper,
                    initialSubject = sheetInitialSubject,
                    savedTeachers = state.availableTeachers,
                    onDismiss = {
                        showLogSheet = false
                        editingPaper = null
                    },
                    onSave = { entry ->
                        viewModel.savePaper(entry)
                        showLogSheet = false
                        editingPaper = null
                    },
                )
            }
        }
    }
}
