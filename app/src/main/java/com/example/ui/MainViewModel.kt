package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.backup.BackupManager
import com.example.data.local.AlMarksDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.local.UserPreferences
import com.example.data.model.AnalyticsFilterMode
import com.example.data.model.PaperEntry
import com.example.data.model.Subject
import com.example.data.model.ThemeMode
import com.example.data.repository.PaperRepository
import com.example.data.sample.SampleDataGenerator
import com.example.ui.analytics.AnalyticsEngine
import com.example.ui.analytics.AnalyticsSnapshot
import com.example.ui.analytics.DashboardStats
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiMessage {
    data class Info(val text: String) : UiMessage
    data class Deleted(val paper: PaperEntry) : UiMessage
}

data class AlMarksUiState(
    val papers: List<PaperEntry> = emptyList(),
    val prefs: UserPreferences = UserPreferences(),
    val dashboardStats: DashboardStats = AnalyticsEngine.computeDashboard(emptyList()),
    val analyticsSnapshot: AnalyticsSnapshot = AnalyticsEngine.computeAnalytics(
        emptyList(),
        AnalyticsFilterMode.ALL,
        null,
    ),
    val analyticsFilterMode: AnalyticsFilterMode = AnalyticsFilterMode.ALL,
    val analyticsTeacher: String? = null,
    val availableTeachers: List<String> = emptyList(),
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val paperRepository = PaperRepository(
        AlMarksDatabase.getInstance(application).paperDao()
    )
    private val prefsRepository = PreferencesRepository(application)

    private val filterModeFlow = MutableStateFlow(AnalyticsFilterMode.ALL)
    private val selectedTeacherFlow = MutableStateFlow<String?>(null)

    private val _messages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 4)
    val messages = _messages.asSharedFlow()

    val uiState: StateFlow<AlMarksUiState> = combine(
        paperRepository.allPapers,
        prefsRepository.preferencesFlow,
        filterModeFlow,
        selectedTeacherFlow,
    ) { papers, prefs, filterMode, teacher ->
        val teachersFromPapers = papers.mapNotNull { it.teacherName?.trim()?.takeIf(String::isNotEmpty) }
        val mergedTeachers = (prefs.savedTeachers + teachersFromPapers)
            .distinctBy { it.lowercase() }
            .sortedWith(String.CASE_INSENSITIVE_ORDER)
        val activeTeacher = teacher?.takeIf { cand -> mergedTeachers.any { it.equals(cand, ignoreCase = true) } }

        AlMarksUiState(
            papers = papers,
            prefs = prefs,
            dashboardStats = AnalyticsEngine.computeDashboard(papers),
            analyticsSnapshot = AnalyticsEngine.computeAnalytics(papers, filterMode, activeTeacher),
            analyticsFilterMode = filterMode,
            analyticsTeacher = activeTeacher,
            availableTeachers = mergedTeachers,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AlMarksUiState(),
    )

    fun setAnalyticsFilterMode(mode: AnalyticsFilterMode) {
        filterModeFlow.value = mode
    }

    fun setAnalyticsTeacher(teacher: String?) {
        selectedTeacherFlow.value = teacher
    }

    fun savePaper(entry: PaperEntry) {
        viewModelScope.launch {
            if (entry.id == 0L) {
                paperRepository.insert(entry)
                _messages.emit(UiMessage.Info("Saved ${entry.displayTitle}"))
            } else {
                paperRepository.update(entry)
                _messages.emit(UiMessage.Info("Updated ${entry.displayTitle}"))
            }
            entry.teacherName?.let { prefsRepository.addTeacher(it) }
        }
    }

    fun deletePaper(entry: PaperEntry) {
        viewModelScope.launch {
            paperRepository.delete(entry)
            _messages.emit(UiMessage.Deleted(entry))
        }
    }

    fun restorePaper(entry: PaperEntry) {
        viewModelScope.launch {
            paperRepository.insert(entry)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepository.setThemeMode(mode) }
    }

    fun toggleQuickTheme(currentlyDark: Boolean) {
        setThemeMode(if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK)
    }

    fun setOverallTarget(target: Double) {
        viewModelScope.launch { prefsRepository.setOverallTarget(target, applyToAllSubjects = false) }
    }

    fun setSubjectTarget(subject: Subject, target: Double) {
        viewModelScope.launch { prefsRepository.setSubjectTarget(subject, target) }
    }

    fun addTeacher(name: String) {
        viewModelScope.launch { prefsRepository.addTeacher(name) }
    }

    fun removeTeacher(name: String) {
        viewModelScope.launch {
            prefsRepository.removeTeacher(name)
            if (selectedTeacherFlow.value.equals(name, ignoreCase = true)) {
                selectedTeacherFlow.value = null
            }
        }
    }

    fun loadSampleData() {
        viewModelScope.launch {
            val samples = SampleDataGenerator.buildSamplePapers()
            paperRepository.insertAll(samples)
            prefsRepository.addTeachers(SampleDataGenerator.sampleTeachers)
            _messages.emit(UiMessage.Info("Loaded ${samples.size} sample A/L papers"))
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            paperRepository.deleteAll()
            _messages.emit(UiMessage.Info("All paper records cleared"))
        }
    }

    suspend fun buildJsonExport(): String {
        val papers = paperRepository.getAllOnce()
        return BackupManager.exportToJson(papers, uiState.value.prefs)
    }

    suspend fun buildCsvExport(): String {
        val papers = paperRepository.getAllOnce()
        return BackupManager.exportToCsv(papers)
    }

    fun importBackupContent(content: String) {
        viewModelScope.launch {
            val result = BackupManager.importBackup(content)
            result.onSuccess { payload ->
                if (payload.papers.isEmpty()) {
                    _messages.emit(UiMessage.Info("No paper entries found in backup file"))
                    return@onSuccess
                }
                paperRepository.insertAll(payload.papers)
                prefsRepository.replacePreferences(
                    overall = payload.targetOverall,
                    physics = payload.targetPhysics,
                    chemistry = payload.targetChemistry,
                    maths = payload.targetMaths,
                    teachers = payload.teachers.takeIf { it.isNotEmpty() },
                )
                _messages.emit(UiMessage.Info("Imported ${payload.papers.size} paper${if (payload.papers.size == 1) "" else "s"}"))
            }.onFailure { err ->
                _messages.emit(UiMessage.Info("Import failed: ${err.message ?: "Invalid file"}"))
            }
        }
    }

    fun emitMessage(text: String) {
        viewModelScope.launch { _messages.emit(UiMessage.Info(text)) }
    }
}
