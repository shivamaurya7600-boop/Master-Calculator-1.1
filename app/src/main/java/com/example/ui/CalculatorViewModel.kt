package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CalculatorRepository
import com.example.data.HistoryEntity
import com.example.data.MasterCalcDatabase
import com.example.data.NoteEntity
import com.example.domain.CalcErrorType
import com.example.domain.CalculatorEngine
import com.example.domain.DiscountCalculator
import com.example.domain.EmiCalculator
import com.example.domain.EvalResult
import com.example.domain.UnitCategory
import com.example.domain.UnitConverter
import com.example.domain.UnitItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class DrawerTab {
    HISTORY,
    UNITS,
    EMI,
    DISCOUNT,
    NOTES
}

data class UnitConverterState(
    val category: UnitCategory = UnitCategory.LENGTH,
    val fromUnit: UnitItem = UnitConverter.unitsFor(UnitCategory.LENGTH)[0],
    val toUnit: UnitItem = UnitConverter.unitsFor(UnitCategory.LENGTH)[1],
    val fromInput: String = "1000",
    val toInput: String = "1"
)

data class EmiState(
    val principalInput: String = "500000",
    val rateInput: String = "8.5",
    val tenureInput: String = "5",
    val isYears: Boolean = true
)

data class DiscountState(
    val originalInput: String = "1000",
    val discountPercentInput: String = "20"
)

data class CalculatorUiState(
    val expression: String = "",
    val livePreview: String? = null,
    val justEvaluated: Boolean = false,
    val isSciMode: Boolean = false,
    val isRadMode: Boolean = false,
    val isInvMode: Boolean = false,
    val isHindi: Boolean = false,
    val activeDrawer: DrawerTab? = null,
    val errorType: CalcErrorType? = null,
    val showCopiedToast: Boolean = false,
    val history: List<HistoryEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val unitState: UnitConverterState = UnitConverterState(),
    val emiState: EmiState = EmiState(),
    val discountState: DiscountState = DiscountState()
)

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val database = MasterCalcDatabase.getInstance(application)
    private val repository = CalculatorRepository(
        historyDao = database.historyDao(),
        noteDao = database.noteDao(),
        context = application
    )

    private val _coreState = MutableStateFlow(CalculatorUiState())
    private var errorJob: Job? = null
    private var toastJob: Job? = null

    val uiState: StateFlow<CalculatorUiState> = combine(
        _coreState,
        repository.prefs,
        repository.history,
        repository.notes
    ) { core, prefs, history, notes ->
        val preview = CalculatorEngine.evaluateLivePreview(core.expression, prefs.isRadMode)
        core.copy(
            livePreview = preview,
            isRadMode = prefs.isRadMode,
            isSciMode = prefs.isSciMode,
            isHindi = prefs.isHindi,
            history = history,
            notes = notes
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CalculatorUiState()
    )

    // --- Core Calculator Input ---

    fun onDigit(digit: Char) {
        _coreState.update { state ->
            val updated = CalculatorEngine.appendDigit(state.expression, digit, state.justEvaluated)
            state.copy(expression = updated, justEvaluated = false, errorType = null)
        }
    }

    fun onDecimal() {
        _coreState.update { state ->
            val updated = CalculatorEngine.appendDecimal(state.expression, state.justEvaluated)
            state.copy(expression = updated, justEvaluated = false, errorType = null)
        }
    }

    fun onOperator(op: Char) {
        _coreState.update { state ->
            val updated = CalculatorEngine.appendOperator(state.expression, op, state.justEvaluated)
            state.copy(expression = updated, justEvaluated = false, errorType = null)
        }
    }

    fun onParenthesis() {
        _coreState.update { state ->
            val updated = CalculatorEngine.appendParenthesis(state.expression, state.justEvaluated)
            state.copy(expression = updated, justEvaluated = false, errorType = null)
        }
    }

    fun onPercent() {
        _coreState.update { state ->
            val updated = CalculatorEngine.appendPercent(state.expression)
            state.copy(expression = updated, justEvaluated = false, errorType = null)
        }
    }

    fun onToggleSign() {
        _coreState.update { state ->
            val updated = CalculatorEngine.toggleSign(state.expression, state.justEvaluated)
            state.copy(expression = updated, justEvaluated = false, errorType = null)
        }
    }

    fun onClear() {
        errorJob?.cancel()
        _coreState.update { state ->
            state.copy(expression = "", justEvaluated = false, errorType = null)
        }
    }

    fun onBackspace() {
        _coreState.update { state ->
            if (state.justEvaluated) {
                state.copy(expression = "", justEvaluated = false, errorType = null)
            } else {
                state.copy(
                    expression = CalculatorEngine.backspace(state.expression),
                    errorType = null
                )
            }
        }
    }

    fun onSciToken(token: String) {
        _coreState.update { state ->
            val updated = CalculatorEngine.appendToken(state.expression, token, state.justEvaluated)
            state.copy(expression = updated, justEvaluated = false, errorType = null)
        }
    }

    fun onSquare() {
        _coreState.update { state ->
            val updated = CalculatorEngine.appendSquare(state.expression)
            state.copy(expression = updated, justEvaluated = false, errorType = null)
        }
    }

    fun onFactorial() {
        _coreState.update { state ->
            val updated = CalculatorEngine.appendFactorial(state.expression)
            state.copy(expression = updated, justEvaluated = false, errorType = null)
        }
    }

    fun onEquals() {
        val snapshot = uiState.value
        val rawExpr = snapshot.expression.trim()
        if (rawExpr.isEmpty()) return

        val cleanedExpr = CalculatorEngine.prepareForEvaluation(rawExpr)
        if (cleanedExpr.isEmpty()) return

        when (val result = CalculatorEngine.evaluate(cleanedExpr, snapshot.isRadMode)) {
            is EvalResult.Success -> {
                _coreState.update {
                    it.copy(
                        expression = result.raw,
                        justEvaluated = true,
                        errorType = null
                    )
                }
                if (cleanedExpr != result.raw) {
                    viewModelScope.launch {
                        repository.addHistory(
                            expression = cleanedExpr,
                            resultFormatted = result.formatted,
                            resultRaw = result.raw
                        )
                    }
                }
            }
            is EvalResult.Error -> {
                triggerError(result.errorType)
            }
        }
    }

    private fun triggerError(errorType: CalcErrorType) {
        errorJob?.cancel()
        _coreState.update { it.copy(errorType = errorType) }
        errorJob = viewModelScope.launch {
            delay(2200L)
            _coreState.update { it.copy(errorType = null) }
        }
    }

    fun onCopiedToClipboard() {
        toastJob?.cancel()
        _coreState.update { it.copy(showCopiedToast = true) }
        toastJob = viewModelScope.launch {
            delay(1800L)
            _coreState.update { it.copy(showCopiedToast = false) }
        }
    }

    // --- Modes & Preferences ---

    fun toggleSciMode() {
        val next = !uiState.value.isSciMode
        viewModelScope.launch {
            repository.setSciMode(next)
        }
    }

    fun toggleRadMode() {
        val next = !uiState.value.isRadMode
        viewModelScope.launch {
            repository.setRadMode(next)
        }
    }

    fun toggleInvMode() {
        _coreState.update { it.copy(isInvMode = !it.isInvMode) }
    }

    fun toggleLanguage() {
        val next = !uiState.value.isHindi
        viewModelScope.launch {
            repository.setHindi(next)
        }
    }

    // --- Drawers ---

    fun toggleDrawer(tab: DrawerTab) {
        _coreState.update { state ->
            val next = if (state.activeDrawer == tab) null else tab
            state.copy(activeDrawer = next)
        }
    }

    fun closeDrawer() {
        _coreState.update { it.copy(activeDrawer = null) }
    }

    fun injectResultIntoCalculator(rawValue: String) {
        val sanitized = CalculatorEngine.stripCommas(rawValue).replace('-', '−')
        if (sanitized.isBlank()) return
        _coreState.update { state ->
            val nextExpr = if (state.expression.isEmpty() || state.justEvaluated) {
                sanitized
            } else {
                val last = state.expression.last()
                if (last in setOf('+', '−', '×', '÷', '^', '(')) {
                    state.expression + sanitized
                } else {
                    sanitized
                }
            }
            state.copy(
                expression = nextExpr,
                justEvaluated = false,
                activeDrawer = null,
                errorType = null
            )
        }
    }

    // --- History Actions ---

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    // --- Unit Converter Actions ---

    fun selectUnitCategory(category: UnitCategory) {
        val units = UnitConverter.unitsFor(category)
        val from = units[0]
        val to = units.getOrElse(1) { units[0] }
        val inputVal = 1.0
        val converted = UnitConverter.convert(inputVal, category, from, to)
        _coreState.update {
            it.copy(
                unitState = UnitConverterState(
                    category = category,
                    fromUnit = from,
                    toUnit = to,
                    fromInput = CalculatorEngine.formatRawNumber(inputVal).replace('−', '-'),
                    toInput = CalculatorEngine.formatRawNumber(converted).replace('−', '-')
                )
            )
        }
    }

    fun updateUnitFromInput(text: String) {
        _coreState.update { state ->
            val u = state.unitState
            val parsed = text.toDoubleOrNull()
            val newTo = if (parsed != null) {
                val converted = UnitConverter.convert(parsed, u.category, u.fromUnit, u.toUnit)
                CalculatorEngine.formatRawNumber(converted).replace('−', '-')
            } else {
                ""
            }
            state.copy(unitState = u.copy(fromInput = text, toInput = newTo))
        }
    }

    fun updateUnitToInput(text: String) {
        _coreState.update { state ->
            val u = state.unitState
            val parsed = text.toDoubleOrNull()
            val newFrom = if (parsed != null) {
                val converted = UnitConverter.convert(parsed, u.category, u.toUnit, u.fromUnit)
                CalculatorEngine.formatRawNumber(converted).replace('−', '-')
            } else {
                ""
            }
            state.copy(unitState = u.copy(toInput = text, fromInput = newFrom))
        }
    }

    fun selectFromUnit(unit: UnitItem) {
        _coreState.update { state ->
            val u = state.unitState
            val parsed = u.fromInput.toDoubleOrNull()
            val newTo = if (parsed != null) {
                val converted = UnitConverter.convert(parsed, u.category, unit, u.toUnit)
                CalculatorEngine.formatRawNumber(converted).replace('−', '-')
            } else ""
            state.copy(unitState = u.copy(fromUnit = unit, toInput = newTo))
        }
    }

    fun selectToUnit(unit: UnitItem) {
        _coreState.update { state ->
            val u = state.unitState
            val parsed = u.fromInput.toDoubleOrNull()
            val newTo = if (parsed != null) {
                val converted = UnitConverter.convert(parsed, u.category, u.fromUnit, unit)
                CalculatorEngine.formatRawNumber(converted).replace('−', '-')
            } else ""
            state.copy(unitState = u.copy(toUnit = unit, toInput = newTo))
        }
    }

    fun swapUnits() {
        _coreState.update { state ->
            val u = state.unitState
            val newFromUnit = u.toUnit
            val newToUnit = u.fromUnit
            val parsed = u.fromInput.toDoubleOrNull()
            val newTo = if (parsed != null) {
                val converted = UnitConverter.convert(parsed, u.category, newFromUnit, newToUnit)
                CalculatorEngine.formatRawNumber(converted).replace('−', '-')
            } else ""
            state.copy(
                unitState = u.copy(
                    fromUnit = newFromUnit,
                    toUnit = newToUnit,
                    toInput = newTo
                )
            )
        }
    }

    // --- EMI Actions ---

    fun updateEmiPrincipal(text: String) {
        _coreState.update { it.copy(emiState = it.emiState.copy(principalInput = text)) }
    }

    fun updateEmiRate(text: String) {
        _coreState.update { it.copy(emiState = it.emiState.copy(rateInput = text)) }
    }

    fun updateEmiTenure(text: String) {
        _coreState.update { it.copy(emiState = it.emiState.copy(tenureInput = text)) }
    }

    fun setEmiTenureUnit(isYears: Boolean) {
        _coreState.update { it.copy(emiState = it.emiState.copy(isYears = isYears)) }
    }

    // --- Discount Actions ---

    fun updateDiscountOriginal(text: String) {
        _coreState.update { it.copy(discountState = it.discountState.copy(originalInput = text)) }
    }

    fun updateDiscountPercent(text: String) {
        _coreState.update { it.copy(discountState = it.discountState.copy(discountPercentInput = text)) }
    }

    // --- Notes Actions ---

    fun addNote(text: String) {
        viewModelScope.launch {
            repository.addNote(text)
        }
    }

    fun toggleNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.toggleNote(note.id, note.isCompleted)
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.deleteNote(note.id)
        }
    }

    fun clearAllNotes() {
        viewModelScope.launch {
            repository.clearNotes()
        }
    }
}
