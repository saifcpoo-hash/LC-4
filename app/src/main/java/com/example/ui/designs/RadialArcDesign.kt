package com.example.ui.designs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.LoanCalculator
import com.example.ui.LoanCalculatorUiState
import com.example.ui.theme.AllocationDeductionDark
import com.example.ui.theme.AllocationDeductionLight
import com.example.ui.theme.LocalLcColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun RadialArcTopBar(
  onOpenSettings: () -> Unit,
  onOpenCalculator: () -> Unit,
  onSecretLongPress: () -> Unit = {},
  isSecretProfitOpen: Boolean = false,
  secretProfitValue: Double = 0.0,
  onDismissSecretProfit: () -> Unit = {},
) {
  val lcColors = LocalLcColors.current
  val settingsDescription = stringResource(R.string.settings_content_description)
  val calculatorDescription = stringResource(R.string.calculator_content_description)
  val glassBg =
    if (lcColors.isDark) MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
    else Color.White.copy(alpha = 0.76f)

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .windowInsetsPadding(WindowInsets.statusBars)
        .padding(horizontal = 16.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = RoundedCornerShape(100),
        color = glassBg,
        border = BorderStroke(1.dp, lcColors.cardBorder.copy(alpha = 0.85f)),
        shadowElevation = 2.dp,
        modifier = Modifier.onTwoSecondHold(onSecretLongPress),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Box(
            modifier =
              Modifier.size(9.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(lcColors.brandDeep, lcColors.brandAccent))),
          )
          Text(
            text = stringResource(R.string.brand_title),
            style = MaterialTheme.typography.titleMedium.copy(
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = 1.4.sp,
            ),
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }

      SecretProfitInlinePill(
        visible = isSecretProfitOpen,
        profitValue = secretProfitValue,
        onDismiss = onDismissSecretProfit,
        modifier = Modifier.weight(1f),
        cornerRadius = 16,
        surfaceColor = glassBg,
        borderColor = lcColors.cardBorder.copy(alpha = 0.85f),
      )
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = CircleShape,
        color = glassBg,
        border = BorderStroke(1.dp, lcColors.cardBorder.copy(alpha = 0.85f)),
        shadowElevation = 2.dp,
      ) {
        IconButton(
          onClick = onOpenCalculator,
          modifier = Modifier.testTag("open_calculator_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Calculate,
            contentDescription = calculatorDescription,
            tint = lcColors.brand.takeIf { !lcColors.isDark } ?: lcColors.brandAccent,
            modifier = Modifier.size(21.dp),
          )
        }
      }

      Surface(
        shape = CircleShape,
        color = glassBg,
        border = BorderStroke(1.dp, lcColors.cardBorder.copy(alpha = 0.85f)),
        shadowElevation = 2.dp,
      ) {
        IconButton(
          onClick = onOpenSettings,
          modifier = Modifier.testTag("open_settings_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Palette,
            contentDescription = settingsDescription,
            tint = lcColors.brand.takeIf { !lcColors.isDark } ?: lcColors.brandAccent,
            modifier = Modifier.size(21.dp),
          )
        }
      }
    }
  }
}

@Composable
fun RadialArcContent(
  uiState: LoanCalculatorUiState,
  isExpanded: Boolean,
  focusRequester: FocusRequester,
  onPrincipalDigitsChanged: (String) -> Unit,
  onClearPrincipal: () -> Unit,
  onToggleMonthsPicker: () -> Unit,
  onSelectMonths: (Int) -> Unit,
) {
  if (isExpanded) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(22.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        SmartRadialGaugeHero(uiState = uiState, onToggleMonthsPicker = onToggleMonthsPicker)
        SmartInsightCards(uiState = uiState)
      }
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        SmartControlCapsule(
          uiState = uiState,
          focusRequester = focusRequester,
          onPrincipalDigitsChanged = onPrincipalDigitsChanged,
          onClearPrincipal = onClearPrincipal,
          onToggleMonthsPicker = onToggleMonthsPicker,
          onSelectMonths = onSelectMonths,
        )
      }
    }
  } else {
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      SmartRadialGaugeHero(uiState = uiState, onToggleMonthsPicker = onToggleMonthsPicker)
      SmartInsightCards(uiState = uiState)
      SmartControlCapsule(
        uiState = uiState,
        focusRequester = focusRequester,
        onPrincipalDigitsChanged = onPrincipalDigitsChanged,
        onClearPrincipal = onClearPrincipal,
        onToggleMonthsPicker = onToggleMonthsPicker,
        onSelectMonths = onSelectMonths,
      )
    }
  }
}

@Composable
private fun SmartRadialGaugeHero(
  uiState: LoanCalculatorUiState,
  onToggleMonthsPicker: () -> Unit,
) {
  val lcColors = LocalLcColors.current
  val calc = uiState.calculation
  val principalAmount = LoanCalculator.parsePrincipal(uiState.principalDigits)
  val dash = stringResource(R.string.dash_placeholder)
  val emptyValue = zeroOrDash(uiState.isZeroed, dash)
  val dedColor = if (lcColors.isDark) AllocationDeductionDark else AllocationDeductionLight
  val durationText = rememberDurationText(uiState.selectedMonths)

  val totalVolume =
    if (calc.isValid) (calc.netAmount + calc.totalDeductions + calc.totalFee).coerceAtLeast(1.0)
    else 1.0
  val targetNetFraction =
    if (calc.isValid) (calc.netAmount / totalVolume).toFloat().coerceIn(0.05f, 0.99f) else 0f
  val targetCostFraction =
    if (calc.isValid) ((calc.totalDeductions + calc.totalFee) / totalVolume).toFloat().coerceIn(0f, 0.95f)
    else 0f

  val animatedNet by animateFloatAsState(
    targetValue = targetNetFraction,
    animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
    label = "netArc",
  )
  val animatedCost by animateFloatAsState(
    targetValue = targetCostFraction,
    animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
    label = "costArc",
  )

  val brandMain by animateColorAsState(targetValue = lcColors.brand, label = "ringMain")
  val brandAccent by animateColorAsState(targetValue = lcColors.brandAccent, label = "ringAccent")
  val brandDeep by animateColorAsState(targetValue = lcColors.brandDeep, label = "ringDeep")
  val trackBg =
    if (lcColors.isDark) Color.White.copy(alpha = 0.08f)
    else lcColors.brandDeep.copy(alpha = 0.10f)
  val glassCoreBg =
    if (lcColors.isDark) MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
    else Color.White.copy(alpha = 0.86f)

  Column(
    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(modifier = Modifier.size(236.dp), contentAlignment = Alignment.Center) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val outerStroke = 15.dp.toPx()
        val innerStroke = 7.dp.toPx()
        val pad = outerStroke / 2f + 4.dp.toPx()
        val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
        val topLeft = Offset(pad, pad)
        val startAngle = 135f
        val maxSweep = 270f

        drawArc(
          color = trackBg,
          startAngle = startAngle,
          sweepAngle = maxSweep,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = outerStroke, cap = StrokeCap.Round),
        )

        val innerPad = pad + 18.dp.toPx()
        val innerSize = Size(size.width - innerPad * 2f, size.height - innerPad * 2f)
        val innerTopLeft = Offset(innerPad, innerPad)
        drawArc(
          color = trackBg.copy(alpha = trackBg.alpha * 0.6f),
          startAngle = startAngle,
          sweepAngle = maxSweep,
          useCenter = false,
          topLeft = innerTopLeft,
          size = innerSize,
          style = Stroke(width = innerStroke, cap = StrokeCap.Round),
        )

        val netSweep = maxSweep * animatedNet
        if (netSweep > 1f) {
          drawArc(
            brush = Brush.sweepGradient(listOf(brandDeep, brandMain, brandAccent, brandMain)),
            startAngle = startAngle,
            sweepAngle = netSweep,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = outerStroke, cap = StrokeCap.Round),
          )
          val tipRad = ((startAngle + netSweep) * PI / 180.0)
          val cx = size.width / 2f + (arcSize.width / 2f) * cos(tipRad).toFloat()
          val cy = size.height / 2f + (arcSize.height / 2f) * sin(tipRad).toFloat()
          drawCircle(color = Color.White, radius = 4.5.dp.toPx(), center = Offset(cx, cy))
        }

        val costSweep = (maxSweep * animatedCost * 2.2f).coerceAtMost(maxSweep)
        if (costSweep > 1f) {
          drawArc(
            color = dedColor,
            startAngle = startAngle,
            sweepAngle = costSweep,
            useCenter = false,
            topLeft = innerTopLeft,
            size = innerSize,
            style = Stroke(width = innerStroke, cap = StrokeCap.Round),
          )
        }
      }

      Surface(
        shape = CircleShape,
        color = glassCoreBg,
        border = BorderStroke(1.dp, lcColors.cardBorder.copy(alpha = 0.7f)),
        shadowElevation = 6.dp,
        modifier = Modifier.size(164.dp),
      ) {
        Column(
          modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Text(
            text = stringResource(R.string.summary_principal_label),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.5.sp),
            color = lcColors.mutedInk,
            maxLines = 1,
          )
          Spacer(modifier = Modifier.height(4.dp))
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
              text = if (principalAmount > 0.0) LoanCalculator.formatAmount(principalAmount) else emptyValue,
              style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum",
              ),
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.testTag("principal_summary_value"),
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          Surface(
            onClick = onToggleMonthsPicker,
            shape = RoundedCornerShape(100),
            color = lcColors.softContainer,
            border = BorderStroke(1.dp, lcColors.brand.copy(alpha = 0.25f)),
            modifier = Modifier.minimumInteractiveComponentSize(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = null,
                tint = lcColors.onSoftContainer,
                modifier = Modifier.size(12.dp),
              )
              Text(
                text = durationText,
                style = MaterialTheme.typography.labelSmall.copy(
                  fontWeight = FontWeight.Bold,
                  fontFeatureSettings = "tnum",
                ),
                color = lcColors.onSoftContainer,
                maxLines = 1,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SmartControlCapsule(
  uiState: LoanCalculatorUiState,
  focusRequester: FocusRequester,
  onPrincipalDigitsChanged: (String) -> Unit,
  onClearPrincipal: () -> Unit,
  onToggleMonthsPicker: () -> Unit,
  onSelectMonths: (Int) -> Unit,
) {
  val lcColors = LocalLcColors.current
  val context = LocalContext.current
  val hapticFeedback = LocalHapticFeedback.current
  val focusManager = LocalFocusManager.current
  val transformation = remember { DottedIntegerVisualTransformation() }
  val loanAmountDescription = stringResource(R.string.loan_amount_label)
  val monthsGridDescription = stringResource(R.string.months_grid_description)
  var isFocused by remember { mutableStateOf(false) }

  val currentPrincipal = LoanCalculator.parsePrincipal(uiState.principalDigits)
  val currentMillions =
    (currentPrincipal / 1_000_000.0).roundToInt().coerceIn(MIN_SLIDER_MILLIONS, MAX_SLIDER_MILLIONS)

  val glassBg =
    if (lcColors.isDark) MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
    else Color.White.copy(alpha = 0.86f)
  val inputBorder by animateColorAsState(
    targetValue = if (isFocused) lcColors.brand else lcColors.fieldBorder,
    label = "capsuleInputBorder",
  )

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = glassBg,
    border = BorderStroke(1.dp, lcColors.cardBorder),
    shadowElevation = 10.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          onClick = onToggleMonthsPicker,
          shape = RoundedCornerShape(14.dp),
          color = if (uiState.isMonthsPickerOpen) lcColors.brand else lcColors.softContainer,
          border =
            BorderStroke(1.dp, if (uiState.isMonthsPickerOpen) lcColors.brand else lcColors.fieldBorder.copy(alpha = 0.6f)),
          modifier =
            Modifier.widthIn(min = 66.dp)
              .height(48.dp)
              .semantics { contentDescription = monthsGridDescription }
              .testTag("months_picker_button"),
        ) {
          Box(
            modifier = Modifier.padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = uiState.selectedMonths.toString(),
              style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum",
              ),
              color = if (uiState.isMonthsPickerOpen) Color.White else lcColors.onSoftContainer,
              maxLines = 1,
            )
          }
        }

        Box(
          modifier =
            Modifier.weight(1f)
              .height(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(lcColors.subtleSurface)
              .border(if (isFocused) 2.dp else 1.dp, inputBorder, RoundedCornerShape(14.dp))
              .padding(horizontal = 14.dp),
          contentAlignment = Alignment.Center,
        ) {
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
              if (uiState.principalDigits.isEmpty()) {
                Text(
                  text =
                    if (uiState.isZeroed) stringResource(R.string.zero_placeholder)
                    else stringResource(R.string.loan_amount_placeholder),
                  style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                  color = lcColors.mutedInk,
                  textAlign = TextAlign.End,
                  maxLines = 1,
                  modifier = Modifier.fillMaxWidth(),
                )
              }
              BasicTextField(
                value = uiState.principalDigits,
                onValueChange = onPrincipalDigitsChanged,
                singleLine = true,
                visualTransformation = transformation,
                textStyle =
                  MaterialTheme.typography.titleMedium.copy(
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    fontFeatureSettings = "tnum",
                  ),
                cursorBrush = SolidColor(lcColors.brand),
                keyboardOptions =
                  KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                modifier =
                  Modifier.fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onFocusChanged { isFocused = it.isFocused }
                    .semantics { contentDescription = loanAmountDescription }
                    .testTag("principal_input"),
              )
            }
          }
        }

        Surface(
          onClick = onClearPrincipal,
          shape = RoundedCornerShape(14.dp),
          color = lcColors.softContainer,
          border = BorderStroke(1.dp, lcColors.fieldBorder.copy(alpha = 0.6f)),
          modifier = Modifier.size(48.dp).testTag("clear_principal_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = stringResource(R.string.clear_amount_description),
              tint = lcColors.onSoftContainer,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      AnimatedVisibility(
        visible = uiState.isMonthsPickerOpen,
        enter = fadeIn() + expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
        exit = fadeOut() + shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
      ) {
        SharedMonthsGrid(
          selectedMonths = uiState.selectedMonths,
          onSelectMonth = onSelectMonths,
          useCircles = true,
        )
      }

      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy((-10).dp),
      ) {
        RadialGradientSlider(
          label = stringResource(R.string.slider_amount_badge),
          value = currentMillions.toFloat(),
          onValueChange = { raw ->
            val nextMillions = raw.roundToInt().coerceIn(MIN_SLIDER_MILLIONS, MAX_SLIDER_MILLIONS)
            val nextDigits = "${nextMillions}000000"
            if (uiState.principalDigits != nextDigits) {
              performSliderTick(context, hapticFeedback)
              onPrincipalDigitsChanged(nextDigits)
            }
          },
          valueRange = MIN_SLIDER_MILLIONS.toFloat()..MAX_SLIDER_MILLIONS.toFloat(),
          steps = MAX_SLIDER_MILLIONS - MIN_SLIDER_MILLIONS - 1,
          isZeroed = uiState.isZeroed,
        )

        RadialGradientSlider(
          label = stringResource(R.string.slider_duration_badge),
          value = uiState.selectedMonths.coerceIn(LoanCalculator.MIN_MONTHS, LoanCalculator.MAX_MONTHS).toFloat(),
          onValueChange = { raw ->
            val nextMonths = raw.roundToInt().coerceIn(LoanCalculator.MIN_MONTHS, LoanCalculator.MAX_MONTHS)
            if (nextMonths != uiState.selectedMonths) {
              performSliderTick(context, hapticFeedback)
              onSelectMonths(nextMonths)
            }
          },
          valueRange = LoanCalculator.MIN_MONTHS.toFloat()..LoanCalculator.MAX_MONTHS.toFloat(),
          steps = LoanCalculator.MAX_MONTHS - LoanCalculator.MIN_MONTHS - 1,
          isZeroed = uiState.selectedMonths <= 0,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RadialGradientSlider(
  label: String,
  value: Float,
  onValueChange: (Float) -> Unit,
  valueRange: ClosedFloatingPointRange<Float>,
  steps: Int,
  isZeroed: Boolean = false,
) {
  val lcColors = LocalLcColors.current
  val fraction =
    if (isZeroed) 0f
    else ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start)).coerceIn(0f, 1f)

  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(100),
      color = lcColors.softContainer,
      border = BorderStroke(1.dp, lcColors.fieldBorder.copy(alpha = 0.6f)),
      modifier = Modifier.size(width = 44.dp, height = 24.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium.copy(
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
          ),
          color = lcColors.onSoftContainer,
          maxLines = 1,
        )
      }
    }
    Slider(
      value = value,
      onValueChange = onValueChange,
      valueRange = valueRange,
      steps = steps,
      colors =
        SliderDefaults.colors(
          thumbColor = lcColors.brandDeep,
          activeTrackColor = Color.Transparent,
          inactiveTrackColor = Color.Transparent,
          activeTickColor = Color.Transparent,
          inactiveTickColor = Color.Transparent,
        ),
      thumb = {
        Box(
          modifier =
            Modifier.size(18.dp)
              .shadow(2.dp, CircleShape)
              .background(Color.White, CircleShape)
              .border(2.dp, lcColors.brand, CircleShape),
        )
      },
      track = {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(4.dp)
              .clip(RoundedCornerShape(2.dp))
              .background(lcColors.cardBorder.copy(alpha = 0.7f)),
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth(fraction.coerceAtLeast(0.02f))
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Brush.horizontalGradient(listOf(lcColors.brandAccent, lcColors.brandDeep))),
          )
        }
      },
      modifier = Modifier.weight(1f).height(48.dp),
    )
  }
}

@Composable
private fun SmartInsightCards(uiState: LoanCalculatorUiState) {
  val lcColors = LocalLcColors.current
  val calc = uiState.calculation
  val dash = stringResource(R.string.dash_placeholder)
  val emptyValue = zeroOrDash(uiState.isZeroed, dash)
  val dedColor = if (lcColors.isDark) AllocationDeductionDark else AllocationDeductionLight
  val glassBg =
    if (lcColors.isDark) MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
    else Color.White.copy(alpha = 0.86f)

  Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      InsightTile(
        label = stringResource(R.string.net_amount_label),
        value = if (calc.isValid) LoanCalculator.formatAmount(calc.netAmount) else emptyValue,
        valueColor = lcColors.brand.takeIf { !lcColors.isDark } ?: lcColors.brandAccent,
        bgColor = glassBg,
        testTag = "net_amount_value",
        modifier = Modifier.weight(1f),
      )
      InsightTile(
        label = stringResource(R.string.training_rehab_deduction_label),
        value = if (calc.isValid) LoanCalculator.formatAmount(calc.totalDeductions) else emptyValue,
        valueColor = dedColor,
        bgColor = glassBg,
        testTag = "deductions_value",
        modifier = Modifier.weight(1f),
      )
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      InsightTile(
        label = stringResource(R.string.total_repayment_label),
        value = if (calc.isValid) LoanCalculator.formatAmount(calc.totalRepayment) else emptyValue,
        valueColor = MaterialTheme.colorScheme.onSurface,
        bgColor = glassBg,
        testTag = "total_repayment_value",
        modifier = Modifier.weight(1f),
      )
      InsightTile(
        label = stringResource(R.string.monthly_total_label),
        value = if (calc.isValid) LoanCalculator.formatAmount(calc.monthlyTotal) else emptyValue,
        valueColor = MaterialTheme.colorScheme.onSurface,
        bgColor = glassBg,
        testTag = "monthly_total_value",
        modifier = Modifier.weight(1f),
      )
    }
  }
}

@Composable
private fun InsightTile(
  label: String,
  value: String,
  valueColor: Color,
  bgColor: Color,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val lcColors = LocalLcColors.current
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = bgColor,
    border = BorderStroke(1.dp, lcColors.cardBorder),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 10.5.sp),
        color = lcColors.mutedInk,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
          text = value,
          style = MaterialTheme.typography.titleSmall.copy(
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFeatureSettings = "tnum",
          ),
          color = valueColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.fillMaxWidth().testTag(testTag),
        )
      }
    }
  }
}

@Composable
fun RadialArcShareBottomBar(
  uiState: LoanCalculatorUiState,
  onShare: (String) -> Unit,
) {
  val lcColors = LocalLcColors.current
  val isValid = uiState.calculation.isValid
  val summaryText = rememberShareSummaryText(uiState)
  val shareDescription = stringResource(R.string.share_summary_button)

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 16.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      onClick = { if (isValid) onShare(summaryText) },
      enabled = isValid,
      shape = RoundedCornerShape(100),
      color = if (isValid) lcColors.brandDeep else lcColors.secondaryActionBg,
      shadowElevation = if (isValid) 8.dp else 0.dp,
      modifier =
        Modifier.widthIn(max = 1040.dp)
          .fillMaxWidth()
          .heightIn(min = 54.dp)
          .testTag("share_summary_button"),
    ) {
      Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.Share,
          contentDescription = shareDescription,
          tint = if (isValid) Color.White else lcColors.mutedInk,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}
