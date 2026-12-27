package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.Subject
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "al_marks_prefs")

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val targetOverall: Double = 75.0,
    val targetPhysics: Double = 75.0,
    val targetChemistry: Double = 75.0,
    val targetMaths: Double = 75.0,
    val savedTeachers: List<String> = emptyList(),
) {
    fun targetFor(subject: Subject): Double = when (subject) {
        Subject.PHYSICS -> targetPhysics
        Subject.CHEMISTRY -> targetChemistry
        Subject.COMBINED_MATHS -> targetMaths
    }
}

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val TARGET_OVERALL = doublePreferencesKey("target_overall")
        val TARGET_PHYSICS = doublePreferencesKey("target_physics")
        val TARGET_CHEMISTRY = doublePreferencesKey("target_chemistry")
        val TARGET_MATHS = doublePreferencesKey("target_maths")
        val SAVED_TEACHERS = stringSetPreferencesKey("saved_teachers")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME_MODE]
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.SYSTEM
        val overall = prefs[Keys.TARGET_OVERALL] ?: 75.0
        UserPreferences(
            themeMode = theme,
            targetOverall = overall,
            targetPhysics = prefs[Keys.TARGET_PHYSICS] ?: overall,
            targetChemistry = prefs[Keys.TARGET_CHEMISTRY] ?: overall,
            targetMaths = prefs[Keys.TARGET_MATHS] ?: overall,
            savedTeachers = (prefs[Keys.SAVED_TEACHERS] ?: emptySet())
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .sortedWith(String.CASE_INSENSITIVE_ORDER),
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setOverallTarget(target: Double, applyToAllSubjects: Boolean = false) {
        val clamped = target.coerceIn(35.0, 100.0)
        context.dataStore.edit {
            it[Keys.TARGET_OVERALL] = clamped
            if (applyToAllSubjects) {
                it[Keys.TARGET_PHYSICS] = clamped
                it[Keys.TARGET_CHEMISTRY] = clamped
                it[Keys.TARGET_MATHS] = clamped
            }
        }
    }

    suspend fun setSubjectTarget(subject: Subject, target: Double) {
        val clamped = target.coerceIn(35.0, 100.0)
        context.dataStore.edit {
            when (subject) {
                Subject.PHYSICS -> it[Keys.TARGET_PHYSICS] = clamped
                Subject.CHEMISTRY -> it[Keys.TARGET_CHEMISTRY] = clamped
                Subject.COMBINED_MATHS -> it[Keys.TARGET_MATHS] = clamped
            }
        }
    }

    suspend fun addTeacher(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SAVED_TEACHERS] ?: emptySet()
            if (current.none { it.equals(trimmed, ignoreCase = true) }) {
                prefs[Keys.SAVED_TEACHERS] = current + trimmed
            }
        }
    }

    suspend fun addTeachers(names: Collection<String>) {
        val clean = names.map { it.trim() }.filter { it.isNotEmpty() }
        if (clean.isEmpty()) return
        context.dataStore.edit { prefs ->
            val result = (prefs[Keys.SAVED_TEACHERS] ?: emptySet()).toMutableSet()
            clean.forEach { candidate ->
                if (result.none { it.equals(candidate, ignoreCase = true) }) {
                    result.add(candidate)
                }
            }
            prefs[Keys.SAVED_TEACHERS] = result
        }
    }

    suspend fun removeTeacher(name: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.SAVED_TEACHERS] ?: emptySet()
            prefs[Keys.SAVED_TEACHERS] = current.filterNot { it.equals(name, ignoreCase = true) }.toSet()
        }
    }

    suspend fun replacePreferences(
        overall: Double?,
        physics: Double?,
        chemistry: Double?,
        maths: Double?,
        teachers: List<String>?,
    ) {
        context.dataStore.edit { prefs ->
            overall?.let { prefs[Keys.TARGET_OVERALL] = it.coerceIn(35.0, 100.0) }
            physics?.let { prefs[Keys.TARGET_PHYSICS] = it.coerceIn(35.0, 100.0) }
            chemistry?.let { prefs[Keys.TARGET_CHEMISTRY] = it.coerceIn(35.0, 100.0) }
            maths?.let { prefs[Keys.TARGET_MATHS] = it.coerceIn(35.0, 100.0) }
            teachers?.let { list ->
                val result = (prefs[Keys.SAVED_TEACHERS] ?: emptySet()).toMutableSet()
                list.map { it.trim() }.filter { it.isNotEmpty() }.forEach { candidate ->
                    if (result.none { it.equals(candidate, ignoreCase = true) }) {
                        result.add(candidate)
                    }
                }
                prefs[Keys.SAVED_TEACHERS] = result
            }
        }
    }
}
