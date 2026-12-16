package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "master_calc_prefs")

data class UserPrefs(
    val isRadMode: Boolean = false,
    val isSciMode: Boolean = false,
    val isHindi: Boolean = false
)

class CalculatorRepository(
    private val historyDao: HistoryDao,
    private val noteDao: NoteDao,
    private val context: Context
) {
    private object PrefKeys {
        val IS_RAD_MODE = booleanPreferencesKey("is_rad_mode")
        val IS_SCI_MODE = booleanPreferencesKey("is_sci_mode")
        val IS_HINDI = booleanPreferencesKey("is_hindi")
    }

    val history: Flow<List<HistoryEntity>> = historyDao.getRecentHistory()
    val notes: Flow<List<NoteEntity>> = noteDao.getAllNotes()

    val prefs: Flow<UserPrefs> = context.dataStore.data.map { p ->
        UserPrefs(
            isRadMode = p[PrefKeys.IS_RAD_MODE] ?: false,
            isSciMode = p[PrefKeys.IS_SCI_MODE] ?: false,
            isHindi = p[PrefKeys.IS_HINDI] ?: false
        )
    }

    suspend fun addHistory(expression: String, resultFormatted: String, resultRaw: String) {
        historyDao.insertHistory(
            HistoryEntity(
                expression = expression,
                resultFormatted = resultFormatted,
                resultRaw = resultRaw
            )
        )
        historyDao.trimToMax40()
    }

    suspend fun clearHistory() {
        historyDao.clearAll()
    }

    suspend fun addNote(text: String) {
        val sanitized = text.trim().take(120)
        if (sanitized.isNotEmpty()) {
            noteDao.insertNote(NoteEntity(text = sanitized))
        }
    }

    suspend fun toggleNote(id: Long, currentCompleted: Boolean) {
        noteDao.setCompleted(id, !currentCompleted)
    }

    suspend fun deleteNote(id: Long) {
        noteDao.deleteById(id)
    }

    suspend fun clearNotes() {
        noteDao.clearAll()
    }

    suspend fun setRadMode(isRad: Boolean) {
        context.dataStore.edit { it[PrefKeys.IS_RAD_MODE] = isRad }
    }

    suspend fun setSciMode(isSci: Boolean) {
        context.dataStore.edit { it[PrefKeys.IS_SCI_MODE] = isSci }
    }

    suspend fun setHindi(isHindi: Boolean) {
        context.dataStore.edit { it[PrefKeys.IS_HINDI] = isHindi }
    }
}
