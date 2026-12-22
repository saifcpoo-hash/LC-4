package com.example.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.sqrt
import com.example.ui.components.CalculatorDialog
import com.example.ui.components.SettingsDialog
import com.example.ui.designs.GeoPulseContent
import com.example.ui.designs.GeoPulseShareBottomBar
import com.example.ui.designs.GeoPulseTopBar
import com.example.ui.designs.GradientDetailsContent
import com.example.ui.designs.GradientDetailsShareBottomBar
import com.example.ui.designs.GradientDetailsTopBar
import com.example.ui.designs.PureSilverContent
import com.example.ui.designs.PureSilverShareBottomBar
import com.example.ui.designs.PureSilverTopBar
import com.example.ui.designs.RadialArcContent
import com.example.ui.designs.RadialArcShareBottomBar
import com.example.ui.designs.RadialArcTopBar
import com.example.ui.designs.SmartPassContent
import com.example.ui.designs.SmartPassShareBottomBar
import com.example.ui.designs.SmartPassTopBar
import com.example.ui.designs.shareLoanSummary
import com.example.ui.theme.ChronoCanvasDark
import com.example.ui.theme.ChronoCanvasLight
import com.example.ui.theme.LocalLcColors

@Composable
fun LoanCalculatorScreen(
  uiState: LoanCalculatorUiState,
  isSplashVisible: Boolean,
  onPrincipalDigitsChanged: (String) -> Unit,
  onClearPrincipal: () -> Unit,
  onShakeReset: () -> Unit,
  onToggleMonthsPicker: () -> Unit,
  onDismissMonthsPicker: () -> Unit,
  onSelectMonths: (Int) -> Unit,
  onOpenSettings: () -> Unit,
  onCloseSettings: () -> Unit,
  onOpenCalculator: () -> Unit,
  onCloseCalculator: () -> Unit,
  onSelectColor: (Int) -> Unit,
  onSelectDarkMode: (Boolean) -> Unit,
  onSelectDesignStyle: (Int) -> Unit,
  onToggleShakeToReset: (Boolean) -> Unit,
  onToggleVolumeDuration: (Boolean) -> Unit,
  onSaveSettings: () -> Unit,
  onShowSecretProfit: () -> Unit,
  onDismissSecretProfit: () -> Unit,
) {
  val lcColors = LocalLcColors.current
  val context = LocalContext.current
  val focusManager = LocalFocusManager.current
  val keyboardController = LocalSoftwareKeyboardController.current
  val hapticFeedback = LocalHapticFeedback.current
  val principalFocusRequester = remember { FocusRequester() }
  val outsideInteractionSource = remember { MutableInteractionSource() }

  val handleToggleMonthsPicker = {
    focusManager.clearFocus(force = true)
    keyboardController?.hide()
    onToggleMonthsPicker()
  }
  val handleSelectMonths: (Int) -> Unit = { months ->
    focusManager.clearFocus(force = true)
    keyboardController?.hide()
    onSelectMonths(months)
  }
  val handleOpenCalculator = {
    focusManager.clearFocus(force = true)
    keyboardController?.hide()
    onOpenCalculator()
  }

  LaunchedEffect(uiState.isMonthsPickerOpen) {
    if (uiState.isMonthsPickerOpen) {
      focusManager.clearFocus(force = true)
      keyboardController?.hide()
    }
  }

  ShakeToResetObserver(
    enabled =
      uiState.shakeToResetEnabled &&
        !uiState.isSettingsOpen &&
        !uiState.isCalculatorOpen &&
        !isSplashVisible,
    onShake = {
      focusManager.clearFocus(force = true)
      keyboardController?.hide()
      hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
      onShakeReset()
    },
  )

  val brandMain by animateColorAsState(targetValue = lcColors.brand, label = "bgMain")
  val brandAccent by animateColorAsState(targetValue = lcColors.brandAccent, label = "bgAccent")
  val brandDeep by animateColorAsState(targetValue = lcColors.brandDeep, label = "bgDeep")

  BackHandler(enabled = uiState.isMonthsPickerOpen) {
    onDismissMonthsPicker()
  }

  BackHandler(enabled = uiState.isSecretProfitOpen) {
    onDismissSecretProfit()
  }

  val liveSecretProfit =
    if (uiState.calculation.isValid) {
      uiState.calculation.totalDeductions + uiState.calculation.totalFee
    } else {
      0.0
    }

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            if (uiState.designIndex == 4) {
              if (lcColors.isDark) ChronoCanvasDark else ChronoCanvasLight
            } else {
              MaterialTheme.colorScheme.background
            },
          )
          .drawBehind {
            when (uiState.designIndex) {
              0 -> {
                // Crisp subtle architectural glow behind Smart Pass ticket
                drawCircle(
                  brush =
                    Brush.radialGradient(
                      colors =
                        listOf(
                          brandMain.copy(alpha = if (lcColors.isDark) 0.22f else 0.10f),
                          Color.Transparent,
                        ),
                      center = Offset(size.width * 0.5f, size.height * 0.08f),
                      radius = size.width * 0.85f,
                    ),
                  center = Offset(size.width * 0.5f, size.height * 0.08f),
                  radius = size.width * 0.85f,
                )
              }
              1 -> {
                // Soft flat geometric circles for GeoPulse hybrid
                drawCircle(
                  color = brandMain.copy(alpha = if (lcColors.isDark) 0.14f else 0.08f),
                  radius = size.width * 0.45f,
                  center = Offset(size.width * 0.05f, size.height * 0.08f),
                )
                drawCircle(
                  color = brandMain.copy(alpha = if (lcColors.isDark) 0.10f else 0.06f),
                  radius = size.width * 0.34f,
                  center = Offset(size.width * 0.96f, size.height * 0.72f),
                )
              }
              2 -> {
                // Layered aurora radial orbs for Radial Arc
                drawCircle(
                  brush =
                    Brush.radialGradient(
                      colors = listOf(brandMain.copy(alpha = if (lcColors.isDark) 0.30f else 0.16f), Color.Transparent),
                      center = Offset(size.width * 0.5f, size.height * 0.14f),
                      radius = size.width * 0.78f,
                    ),
                  center = Offset(size.width * 0.5f, size.height * 0.14f),
                  radius = size.width * 0.78f,
                )
                drawCircle(
                  brush =
                    Brush.radialGradient(
                      colors = listOf(brandAccent.copy(alpha = if (lcColors.isDark) 0.22f else 0.14f), Color.Transparent),
                      center = Offset(size.width * 0.08f, size.height * 0.42f),
                      radius = size.width * 0.62f,
                    ),
                  center = Offset(size.width * 0.08f, size.height * 0.42f),
                  radius = size.width * 0.62f,
                )
                drawCircle(
                  brush =
                    Brush.radialGradient(
                      colors = listOf(brandDeep.copy(alpha = if (lcColors.isDark) 0.24f else 0.08f), Color.Transparent),
                      center = Offset(size.width * 0.92f, size.height * 0.85f),
                      radius = size.width * 0.72f,
                    ),
                  center = Offset(size.width * 0.92f, size.height * 0.85f),
                  radius = size.width * 0.72f,
                )
              }
              4 -> {
                // Chrono: precision dot-matrix drafting canvas + subtle ambient glow
                drawCircle(
                  brush =
                    Brush.radialGradient(
                      colors =
                        listOf(
                          brandMain.copy(alpha = if (lcColors.isDark) 0.24f else 0.11f),
                          Color.Transparent,
                        ),
                      center = Offset(size.width * 0.5f, size.height * 0.18f),
                      radius = size.width * 0.92f,
                    ),
                  center = Offset(size.width * 0.5f, size.height * 0.18f),
                  radius = size.width * 0.92f,
                )
                val step = 22.dp.toPx()
                val dotColor =
                  if (lcColors.isDark) Color.White.copy(alpha = 0.06f)
                  else Color(0xFF141C24).copy(alpha = 0.065f)
                val dotR = 1.dp.toPx()
                var y = step * 0.5f
                while (y < size.height) {
                  var x = step * 0.5f
                  while (x < size.width) {
                    drawCircle(color = dotColor, radius = dotR, center = Offset(x, y))
                    x += step
                  }
                  y += step
                }
              }
              else -> {
                // Subtle classic top highlight
                drawCircle(
                  brush =
                    Brush.radialGradient(
                      colors = listOf(brandMain.copy(alpha = if (lcColors.isDark) 0.18f else 0.09f), Color.Transparent),
                      center = Offset(size.width * 0.8f, size.height * 0.06f),
                      radius = size.width * 0.85f,
                    ),
                  center = Offset(size.width * 0.8f, size.height * 0.06f),
                  radius = size.width * 0.85f,
                )
              }
            }
          },
    ) {
      Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
          when (uiState.designIndex) {
            0 ->
              SmartPassTopBar(
                onOpenSettings = onOpenSettings,
                onOpenCalculator = handleOpenCalculator,
                onSecretLongPress = onShowSecretProfit,
                isSecretProfitOpen = uiState.isSecretProfitOpen,
                secretProfitValue = liveSecretProfit,
                onDismissSecretProfit = onDismissSecretProfit,
              )
            1 ->
              GeoPulseTopBar(
                onOpenSettings = onOpenSettings,
                onOpenCalculator = handleOpenCalculator,
                onSecretLongPress = onShowSecretProfit,
                isSecretProfitOpen = uiState.isSecretProfitOpen,
                secretProfitValue = liveSecretProfit,
                onDismissSecretProfit = onDismissSecretProfit,
              )
            2 ->
              RadialArcTopBar(
                onOpenSettings = onOpenSettings,
                onOpenCalculator = handleOpenCalculator,
                onSecretLongPress = onShowSecretProfit,
                isSecretProfitOpen = uiState.isSecretProfitOpen,
                secretProfitValue = liveSecretProfit,
                onDismissSecretProfit = onDismissSecretProfit,
              )
            4 ->
              PureSilverTopBar(
                onOpenSettings = onOpenSettings,
                onOpenCalculator = handleOpenCalculator,
                onSecretLongPress = onShowSecretProfit,
                isSecretProfitOpen = uiState.isSecretProfitOpen,
                secretProfitValue = liveSecretProfit,
                onDismissSecretProfit = onDismissSecretProfit,
              )
            else ->
              GradientDetailsTopBar(
                onOpenSettings = onOpenSettings,
                onOpenCalculator = handleOpenCalculator,
                onSecretLongPress = onShowSecretProfit,
                isSecretProfitOpen = uiState.isSecretProfitOpen,
                secretProfitValue = liveSecretProfit,
                onDismissSecretProfit = onDismissSecretProfit,
              )
          }
        },
        bottomBar = {
          when (uiState.designIndex) {
            0 ->
              SmartPassShareBottomBar(
                uiState = uiState,
                onShare = { summary -> shareLoanSummary(context, summary) },
              )
            1 ->
              GeoPulseShareBottomBar(
                uiState = uiState,
                onShare = { summary -> shareLoanSummary(context, summary) },
              )
            2 ->
              RadialArcShareBottomBar(
                uiState = uiState,
                onShare = { summary -> shareLoanSummary(context, summary) },
              )
            4 ->
              PureSilverShareBottomBar(
                uiState = uiState,
                onShare = { summary -> shareLoanSummary(context, summary) },
              )
            else ->
              GradientDetailsShareBottomBar(
                uiState = uiState,
                onShare = { summary -> shareLoanSummary(context, summary) },
              )
          }
        },
      ) { innerPadding ->
        BoxWithConstraints(
          modifier =
            Modifier.fillMaxSize()
              .padding(innerPadding)
              .clickable(
                interactionSource = outsideInteractionSource,
                indication = null,
              ) {
                if (uiState.isMonthsPickerOpen) {
                  onDismissMonthsPicker()
                }
                if (uiState.isSecretProfitOpen) {
                  onDismissSecretProfit()
                }
                focusManager.clearFocus()
              },
        ) {
          val isExpanded = maxWidth >= 840.dp
          val scrollState = rememberScrollState()
          val onClear = {
            onClearPrincipal()
            principalFocusRequester.requestFocus()
          }
          Column(
            modifier =
              Modifier.fillMaxSize()
                .verticalScroll(scrollState)
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Box(
              modifier = Modifier.widthIn(max = if (isExpanded) 1040.dp else 620.dp).fillMaxWidth(),
            ) {
              Crossfade(
                targetState = uiState.designIndex,
                animationSpec = tween(260),
                label = "designCrossfade",
              ) { styleIndex ->
                when (styleIndex) {
                  0 ->
                    SmartPassContent(
                      uiState = uiState,
                      isExpanded = isExpanded,
                      focusRequester = principalFocusRequester,
                      onPrincipalDigitsChanged = onPrincipalDigitsChanged,
                      onClearPrincipal = onClear,
                      onToggleMonthsPicker = handleToggleMonthsPicker,
                      onSelectMonths = handleSelectMonths,
                    )
                  1 ->
                    GeoPulseContent(
                      uiState = uiState,
                      isExpanded = isExpanded,
                      focusRequester = principalFocusRequester,
                      onPrincipalDigitsChanged = onPrincipalDigitsChanged,
                      onClearPrincipal = onClear,
                      onToggleMonthsPicker = handleToggleMonthsPicker,
                      onSelectMonths = handleSelectMonths,
                    )
                  2 ->
                    RadialArcContent(
                      uiState = uiState,
                      isExpanded = isExpanded,
                      focusRequester = principalFocusRequester,
                      onPrincipalDigitsChanged = onPrincipalDigitsChanged,
                      onClearPrincipal = onClear,
                      onToggleMonthsPicker = handleToggleMonthsPicker,
                      onSelectMonths = handleSelectMonths,
                    )
                  4 ->
                    PureSilverContent(
                      uiState = uiState,
                      isExpanded = isExpanded,
                      focusRequester = principalFocusRequester,
                      onPrincipalDigitsChanged = onPrincipalDigitsChanged,
                      onClearPrincipal = onClear,
                      onToggleMonthsPicker = handleToggleMonthsPicker,
                      onSelectMonths = handleSelectMonths,
                    )
                  else ->
                    GradientDetailsContent(
                      uiState = uiState,
                      isExpanded = isExpanded,
                      focusRequester = principalFocusRequester,
                      onPrincipalDigitsChanged = onPrincipalDigitsChanged,
                      onClearPrincipal = onClear,
                      onToggleMonthsPicker = handleToggleMonthsPicker,
                      onSelectMonths = handleSelectMonths,
                    )
                }
              }
            }

            Spacer(modifier = Modifier.height(14.dp))
          }
        }
      }

      if (uiState.isSettingsOpen) {
        SettingsDialog(
          uiState = uiState,
          onSelectColor = onSelectColor,
          onSelectDarkMode = onSelectDarkMode,
          onSelectDesignStyle = onSelectDesignStyle,
          onToggleShakeToReset = onToggleShakeToReset,
          onToggleVolumeDuration = onToggleVolumeDuration,
          onSave = onSaveSettings,
          onDismiss = onCloseSettings,
        )
      }

      if (uiState.isCalculatorOpen) {
        CalculatorDialog(
          onDismiss = onCloseCalculator,
        )
      }
    }
  }
}

@Composable
private fun ShakeToResetObserver(
  enabled: Boolean,
  onShake: () -> Unit,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val currentOnShake by rememberUpdatedState(onShake)

  DisposableEffect(enabled, context, lifecycleOwner) {
    if (!enabled) {
      onDispose {}
    } else {
      val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
      val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
      if (sensorManager == null || accelerometer == null) {
        onDispose {}
      } else {
        var shakeCount = 0
        var lastShakeWindowStartMs = 0L
        var lastPeakMs = 0L
        var lastTriggerMs = 0L

        val listener =
          object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
              val x = event.values[0] / SensorManager.GRAVITY_EARTH
              val y = event.values[1] / SensorManager.GRAVITY_EARTH
              val z = event.values[2] / SensorManager.GRAVITY_EARTH
              val gForce = sqrt(x * x + y * y + z * z)
              if (gForce > 2.85f) {
                val now = System.currentTimeMillis()
                if (now - lastPeakMs < 140L) return
                lastPeakMs = now

                if (now - lastShakeWindowStartMs > 900L) {
                  shakeCount = 0
                  lastShakeWindowStartMs = now
                }
                shakeCount++
                if (shakeCount >= 3 && now - lastTriggerMs > 1400L) {
                  lastTriggerMs = now
                  shakeCount = 0
                  currentOnShake()
                }
              }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
          }

        fun register() {
          sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
        }

        fun unregister() {
          sensorManager.unregisterListener(listener)
        }

        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
          register()
        }

        val observer = LifecycleEventObserver { _, event ->
          when (event) {
            Lifecycle.Event.ON_RESUME -> register()
            Lifecycle.Event.ON_PAUSE -> unregister()
            else -> Unit
          }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
          lifecycleOwner.lifecycle.removeObserver(observer)
          unregister()
        }
      }
    }
  }
}
