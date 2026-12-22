package com.example

import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ActivationRepository
import com.example.data.ActivationStatus
import com.example.data.LoanPreferencesRepository
import com.example.ui.LoanCalculatorScreen
import com.example.ui.LoanCalculatorViewModel
import com.example.ui.components.ActivationScreen
import com.example.ui.components.LaunchSplashOverlay
import com.example.ui.theme.LcTheme

class MainActivity : ComponentActivity() {

  private val repository by lazy { LoanPreferencesRepository(applicationContext) }
  private val activationRepository by lazy { ActivationRepository(applicationContext) }
  private val viewModel: LoanCalculatorViewModel by viewModels {
    LoanCalculatorViewModel.factory(repository, activationRepository)
  }

  private var isSplashShowing = true

  override fun dispatchKeyEvent(event: KeyEvent): Boolean {
    val state = viewModel.uiState.value
    val canAdjustDuration =
      !isSplashShowing &&
        state.activationStatus == ActivationStatus.Unlocked &&
        !state.isSettingsOpen &&
        !state.isCalculatorOpen &&
        state.volumeDurationEnabled

    if (canAdjustDuration &&
      (event.keyCode == KeyEvent.KEYCODE_VOLUME_UP || event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN)
    ) {
      if (event.action == KeyEvent.ACTION_DOWN) {
        val delta = if (event.keyCode == KeyEvent.KEYCODE_VOLUME_UP) 1 else -1
        if (viewModel.onStepMonths(delta)) {
          performVolumeStepTick()
        }
      }
      return true
    }
    return super.dispatchKeyEvent(event)
  }

  private fun performVolumeStepTick() {
    val vibrator =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (getSystemService(VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
      } else {
        @Suppress("DEPRECATION")
        getSystemService(VIBRATOR_SERVICE) as? Vibrator
      }
    if (vibrator != null && vibrator.hasVibrator()) {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator.vibrate(VibrationEffect.createOneShot(10L, 90))
      } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(10L)
      }
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
    )
    setContent {
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()

      var splashTimerDone by rememberSaveable { mutableStateOf(false) }
      val showSplash = !splashTimerDone || uiState.activationStatus == ActivationStatus.Loading
      SideEffect { isSplashShowing = showSplash }
      val useDarkBars = !showSplash && uiState.isDarkMode

      DisposableEffect(useDarkBars) {
        enableEdgeToEdge(
          statusBarStyle =
            if (useDarkBars) {
              SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
              SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            },
          navigationBarStyle =
            if (useDarkBars) {
              SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
              SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            },
        )
        onDispose {}
      }

      LcTheme(paletteIndex = uiState.colorIndex, darkTheme = uiState.isDarkMode) {
        Box(modifier = Modifier.fillMaxSize()) {
          when (uiState.activationStatus) {
            ActivationStatus.Loading -> {
              Box(
                modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
              )
            }

            ActivationStatus.NeedsSetup,
            ActivationStatus.Locked -> {
              val emptyError = stringResource(R.string.activation_empty_error)
              val invalidError = stringResource(R.string.activation_invalid_error)
              val mismatchError = stringResource(R.string.activation_setup_mismatch_error)
              val cooldownErrorFormat = stringResource(R.string.activation_cooldown_error)

              ActivationScreen(
                isSetupMode = uiState.activationStatus == ActivationStatus.NeedsSetup,
                passcodeInput = uiState.activationPasscodeInput,
                confirmPasscodeInput = uiState.activationConfirmInput,
                errorMessage = uiState.activationError,
                isSubmitting = uiState.isSubmittingActivation,
                onPasscodeChanged = viewModel::onActivationPasscodeChanged,
                onConfirmPasscodeChanged = viewModel::onActivationConfirmChanged,
                onSubmit = {
                  viewModel.onSubmitActivation(
                    emptyError = emptyError,
                    invalidError = invalidError,
                    mismatchError = mismatchError,
                    cooldownErrorFormat = cooldownErrorFormat,
                  )
                },
              )
            }

            ActivationStatus.Unlocked -> {
              LoanCalculatorScreen(
                uiState = uiState,
                isSplashVisible = showSplash,
                onPrincipalDigitsChanged = viewModel::onPrincipalDigitsChanged,
                onClearPrincipal = viewModel::onClearPrincipal,
                onShakeReset = viewModel::onShakeReset,
                onToggleMonthsPicker = viewModel::onToggleMonthsPicker,
                onDismissMonthsPicker = viewModel::onDismissMonthsPicker,
                onSelectMonths = viewModel::onSelectMonths,
                onOpenSettings = viewModel::onOpenSettings,
                onCloseSettings = viewModel::onCloseSettings,
                onOpenCalculator = viewModel::onOpenCalculator,
                onCloseCalculator = viewModel::onCloseCalculator,
                onSelectColor = viewModel::onSelectColor,
                onSelectDarkMode = viewModel::onSelectDarkMode,
                onSelectDesignStyle = viewModel::onSelectDesignStyle,
                onToggleShakeToReset = viewModel::onToggleShakeToReset,
                onToggleVolumeDuration = viewModel::onToggleVolumeDuration,
                onSaveSettings = viewModel::onSaveSettings,
                onShowSecretProfit = viewModel::showSecretProfit,
                onDismissSecretProfit = viewModel::dismissSecretProfit,
              )
            }
          }

          AnimatedVisibility(
            visible = showSplash,
            exit = fadeOut(animationSpec = tween(durationMillis = 320)),
          ) {
            LaunchSplashOverlay(
              onSplashFinished = { splashTimerDone = true },
            )
          }
        }
      }
    }
  }
}
