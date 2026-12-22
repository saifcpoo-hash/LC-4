package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ActivationRepository
import com.example.data.ActivationStatus
import com.example.data.ActivationVerifier
import com.example.data.DEFAULT_DESIGN_INDEX
import com.example.data.DESIGN_STYLE_COUNT
import com.example.data.LoanPreferencesRepository
import com.example.data.defaultColorForDesign
import com.example.model.LoanCalculationResult
import com.example.model.LoanCalculator
import com.example.model.LoanRates
import com.example.ui.theme.DEFAULT_COLOR_INDEX
import com.example.ui.theme.LcPalettes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoanCalculatorUiState(
  val activationStatus: ActivationStatus = ActivationStatus.Loading,
  val activationPasscodeInput: String = "",
  val activationConfirmInput: String = "",
  val activationError: String? = null,
  val isSubmittingActivation: Boolean = false,
  val principalDigits: String = LoanCalculator.DEFAULT_PRINCIPAL_DIGITS,
  val selectedMonths: Int = LoanCalculator.MIN_MONTHS,
  val isMonthsPickerOpen: Boolean = false,
  val rates: LoanRates = LoanRates.Default,
  val colorIndex: Int = DEFAULT_COLOR_INDEX,
  val isDarkMode: Boolean = false,
  val designIndex: Int = DEFAULT_DESIGN_INDEX,
  val calculation: LoanCalculationResult =
    LoanCalculator.calculate(
      principal = LoanCalculator.parsePrincipal(LoanCalculator.DEFAULT_PRINCIPAL_DIGITS),
      months = LoanCalculator.MIN_MONTHS,
      rates = LoanRates.Default,
    ),
  val isSettingsOpen: Boolean = false,
  val isCalculatorOpen: Boolean = false,
  val shakeToResetEnabled: Boolean = true,
  val volumeDurationEnabled: Boolean = true,
  val isZeroed: Boolean = false,
  val isSecretProfitOpen: Boolean = false,
  val secretProfitValue: Double = 0.0,
)

class LoanCalculatorViewModel(
  private val repository: LoanPreferencesRepository,
  private val activationRepository: ActivationRepository,
) : ViewModel() {

  private val _uiState = MutableStateFlow(LoanCalculatorUiState())
  val uiState: StateFlow<LoanCalculatorUiState> = _uiState.asStateFlow()

  private var failedAttempts = 0
  private var cooldownUntilMs = 0L

  init {
    viewModelScope.launch {
      repository.resetLegacyAppearanceOnce()
    }

    viewModelScope.launch {
      activationRepository.activationStatusFlow.collect { status ->
        _uiState.update { state ->
          if (status == ActivationStatus.Unlocked) {
            state.copy(
              activationStatus = status,
              activationPasscodeInput = "",
              activationConfirmInput = "",
              activationError = null,
              isSubmittingActivation = false,
            )
          } else {
            state.copy(activationStatus = status)
          }
        }
      }
    }

    viewModelScope.launch {
      repository.preferencesFlow.collect { prefs ->
        _uiState.update { state ->
          val fixedRates = LoanRates.Default
          val updatedCalc =
            LoanCalculator.calculate(
              principal = LoanCalculator.parsePrincipal(state.principalDigits),
              months = state.selectedMonths,
              rates = fixedRates,
            )
          state.copy(
            rates = fixedRates,
            colorIndex = prefs.colorIndex,
            isDarkMode = prefs.isDarkMode,
            designIndex = prefs.designIndex,
            shakeToResetEnabled = prefs.shakeToResetEnabled,
            volumeDurationEnabled = prefs.volumeDurationEnabled,
            calculation = updatedCalc,
          )
        }
      }
    }
  }

  fun onActivationPasscodeChanged(value: String) {
    _uiState.update { it.copy(activationPasscodeInput = value, activationError = null) }
  }

  fun onActivationConfirmChanged(value: String) {
    _uiState.update { it.copy(activationConfirmInput = value, activationError = null) }
  }

  fun onSubmitActivation(
    emptyError: String,
    invalidError: String,
    mismatchError: String,
    cooldownErrorFormat: String,
  ) {
    val state = _uiState.value
    if (state.isSubmittingActivation) return

    val now = System.currentTimeMillis()
    if (now < cooldownUntilMs) {
      val remainingSeconds = ((cooldownUntilMs - now + 999L) / 1000L).toInt().coerceAtLeast(1)
      _uiState.update {
        it.copy(activationError = String.format(cooldownErrorFormat, remainingSeconds))
      }
      return
    }

    val passcode = ActivationVerifier.normalizePasscode(state.activationPasscodeInput)
    if (passcode.isEmpty()) {
      _uiState.update { it.copy(activationError = emptyError) }
      return
    }

    if (state.activationStatus == ActivationStatus.NeedsSetup) {
      val confirm = ActivationVerifier.normalizePasscode(state.activationConfirmInput)
      if (passcode != confirm) {
        _uiState.update { it.copy(activationError = mismatchError) }
        return
      }
      _uiState.update { it.copy(isSubmittingActivation = true, activationError = null) }
      viewModelScope.launch {
        val ok = activationRepository.setupLocalPasscodeAndActivate(passcode)
        _uiState.update {
          it.copy(
            isSubmittingActivation = false,
            activationError = if (ok) null else invalidError,
          )
        }
      }
      return
    }

    _uiState.update { it.copy(isSubmittingActivation = true, activationError = null) }
    viewModelScope.launch {
      val verified = activationRepository.verifyAndActivate(passcode)
      if (verified) {
        failedAttempts = 0
        cooldownUntilMs = 0L
        _uiState.update {
          it.copy(
            isSubmittingActivation = false,
            activationPasscodeInput = "",
            activationConfirmInput = "",
            activationError = null,
          )
        }
      } else {
        failedAttempts++
        if (failedAttempts >= MAX_ATTEMPTS_BEFORE_COOLDOWN) {
          cooldownUntilMs = System.currentTimeMillis() + COOLDOWN_DURATION_MS
          failedAttempts = 0
        }
        val remaining = cooldownUntilMs - System.currentTimeMillis()
        val message =
          if (remaining > 0) {
            val seconds = ((remaining + 999L) / 1000L).toInt().coerceAtLeast(1)
            String.format(cooldownErrorFormat, seconds)
          } else {
            invalidError
          }
        _uiState.update {
          it.copy(
            isSubmittingActivation = false,
            activationError = message,
          )
        }
      }
    }
  }

  fun onPrincipalDigitsChanged(digits: String) {
    val sanitized = LoanCalculator.extractPrincipalDigits(digits)
    _uiState.update { state ->
      state.copy(
        principalDigits = sanitized,
        isZeroed = false,
        calculation =
          LoanCalculator.calculate(
            principal = LoanCalculator.parsePrincipal(sanitized),
            months = state.selectedMonths,
            rates = state.rates,
          ),
      )
    }
  }

  fun onClearPrincipal() {
    _uiState.update { state ->
      state.copy(
        principalDigits = "",
        isZeroed = false,
        calculation =
          LoanCalculator.calculate(
            principal = 0.0,
            months = state.selectedMonths,
            rates = state.rates,
          ),
      )
    }
  }

  fun onShakeReset() {
    if (!_uiState.value.shakeToResetEnabled) return
    _uiState.update { state ->
      state.copy(
        principalDigits = "",
        selectedMonths = 0,
        isMonthsPickerOpen = false,
        isZeroed = true,
        calculation = LoanCalculationResult(isValid = false),
      )
    }
  }

  fun onStepMonths(delta: Int): Boolean {
    val state = _uiState.value
    if (!state.volumeDurationEnabled) return false
    val current = state.selectedMonths
    val next =
      if (current < LoanCalculator.MIN_MONTHS) {
        if (delta > 0) LoanCalculator.MIN_MONTHS else return false
      } else {
        (current + delta).coerceIn(LoanCalculator.MIN_MONTHS, LoanCalculator.MAX_MONTHS)
      }
    if (next == current && !state.isZeroed) return false
    _uiState.update { s ->
      s.copy(
        selectedMonths = next,
        isZeroed = false,
        calculation =
          LoanCalculator.calculate(
            principal = LoanCalculator.parsePrincipal(s.principalDigits),
            months = next,
            rates = s.rates,
          ),
      )
    }
    return true
  }

  fun onToggleMonthsPicker() {
    _uiState.update { it.copy(isMonthsPickerOpen = !it.isMonthsPickerOpen) }
  }

  fun onDismissMonthsPicker() {
    _uiState.update { it.copy(isMonthsPickerOpen = false) }
  }

  fun onSelectMonths(months: Int) {
    val clamped = months.coerceIn(LoanCalculator.MIN_MONTHS, LoanCalculator.MAX_MONTHS)
    _uiState.update { state ->
      state.copy(
        selectedMonths = clamped,
        isMonthsPickerOpen = false,
        isZeroed = false,
        calculation =
          LoanCalculator.calculate(
            principal = LoanCalculator.parsePrincipal(state.principalDigits),
            months = clamped,
            rates = state.rates,
          ),
      )
    }
  }

  fun onOpenSettings() {
    _uiState.update { state ->
      state.copy(
        isSettingsOpen = true,
        isCalculatorOpen = false,
        isMonthsPickerOpen = false,
      )
    }
  }

  fun onCloseSettings() {
    _uiState.update { it.copy(isSettingsOpen = false) }
  }

  fun onOpenCalculator() {
    _uiState.update { state ->
      state.copy(
        isCalculatorOpen = true,
        isSettingsOpen = false,
        isMonthsPickerOpen = false,
      )
    }
  }

  fun onCloseCalculator() {
    _uiState.update { it.copy(isCalculatorOpen = false) }
  }

  fun showSecretProfit() {
    val state = _uiState.value
    if (state.isSecretProfitOpen) {
      _uiState.update { it.copy(isSecretProfitOpen = false) }
      return
    }
    val principal = LoanCalculator.parsePrincipal(state.principalDigits)
    val calc = state.calculation
    val totalProfit = if (calc.isValid && principal > 0.0) {
      calc.totalDeductions + calc.totalFee
    } else {
      0.0
    }
    _uiState.update { it.copy(isSecretProfitOpen = true, secretProfitValue = totalProfit) }
  }

  fun dismissSecretProfit() {
    _uiState.update { it.copy(isSecretProfitOpen = false) }
  }

  fun onSelectColor(index: Int) {
    if (index !in LcPalettes.indices) return
    _uiState.update { it.copy(colorIndex = index) }
    viewModelScope.launch { repository.saveColorIndex(index) }
  }

  fun onSelectDarkMode(isDarkMode: Boolean) {
    _uiState.update { it.copy(isDarkMode = isDarkMode) }
    viewModelScope.launch { repository.saveDarkMode(isDarkMode) }
  }

  fun onSelectDesignStyle(index: Int) {
    if (index !in 0 until DESIGN_STYLE_COUNT) return
    val defaultColor = defaultColorForDesign(index)
    _uiState.update { it.copy(designIndex = index, colorIndex = defaultColor) }
    viewModelScope.launch { repository.saveDesignAndColor(index, defaultColor) }
  }

  fun onToggleShakeToReset(enabled: Boolean) {
    _uiState.update { it.copy(shakeToResetEnabled = enabled) }
    viewModelScope.launch { repository.saveShakeToReset(enabled) }
  }

  fun onToggleVolumeDuration(enabled: Boolean) {
    _uiState.update { it.copy(volumeDurationEnabled = enabled) }
    viewModelScope.launch { repository.saveVolumeDuration(enabled) }
  }

  fun onSaveSettings() {
    val state = _uiState.value
    _uiState.update { it.copy(isSettingsOpen = false) }
    viewModelScope.launch {
      repository.saveColorIndex(state.colorIndex)
      repository.saveDarkMode(state.isDarkMode)
      repository.saveDesignIndex(state.designIndex)
      repository.saveShakeToReset(state.shakeToResetEnabled)
      repository.saveVolumeDuration(state.volumeDurationEnabled)
    }
  }

  companion object {
    private const val MAX_ATTEMPTS_BEFORE_COOLDOWN = 5
    private const val COOLDOWN_DURATION_MS = 15_000L

    fun factory(
      repository: LoanPreferencesRepository,
      activationRepository: ActivationRepository,
    ): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return LoanCalculatorViewModel(repository, activationRepository) as T
        }
      }
  }
}
