package com.example.ui.designs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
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
import com.example.ui.theme.DeductionAmberOnDark
import com.example.ui.theme.LocalLcColors
import kotlin.math.roundToInt

/**
 * Design 5: Gradient Detail Card (Restored V1).
 * Features the deep gradient "تفاصيل القرض" summary card with translucent white
 * stacked inner rows, circular slider badges, and a full-width pill share button.
 */
@Composable
fun GradientDetailsTopBar(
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

  Row(
    modifier =
      Modifier.fillMaxWidth()
        .windowInsetsPadding(WindowInsets.statusBars)
        .padding(horizontal = 16.dp, vertical = 12.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.padding(start = 14.dp)
            .minimumInteractiveComponentSize()
            .onTwoSecondHold(onSecretLongPress),
        contentAlignment = Alignment.CenterStart,
      ) {
        Text(
          text = stringResource(R.string.brand_title),
          style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 0.8.sp),
          color = MaterialTheme.colorScheme.onBackground,
        )
      }

      SecretProfitInlinePill(
        visible = isSecretProfitOpen,
        profitValue = secretProfitValue,
        onDismiss = onDismissSecretProfit,
        modifier = Modifier.weight(1f),
        cornerRadius = 14,
      )
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, lcColors.cardBorder),
        shadowElevation = 2.dp,
      ) {
        IconButton(
          onClick = onOpenCalculator,
          modifier = Modifier.testTag("open_calculator_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Calculate,
            contentDescription = calculatorDescription,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp),
          )
        }
      }

      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, lcColors.cardBorder),
        shadowElevation = 2.dp,
      ) {
        IconButton(
          onClick = onOpenSettings,
          modifier = Modifier.testTag("open_settings_button"),
        ) {
          Icon(
            imageVector = Icons.Outlined.Settings,
            contentDescription = settingsDescription,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp),
          )
        }
      }
    }
  }
}

@Composable
fun GradientDetailsContent(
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
      horizontalArrangement = Arrangement.spacedBy(18.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        GradientHeroSummaryCard(uiState = uiState)
      }
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        GradientInputPanel(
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
    ) {
      GradientHeroSummaryCard(uiState = uiState)
      GradientInputPanel(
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
private fun GradientHeroSummaryCard(uiState: LoanCalculatorUiState) {
  val lcColors = LocalLcColors.current
  val calc = uiState.calculation
  val principalAmount = LoanCalculator.parsePrincipal(uiState.principalDigits)
  val dash = stringResource(R.string.dash_placeholder)
  val emptyValue = zeroOrDash(uiState.isZeroed, dash)
  val brandColor by animateColorAsState(targetValue = lcColors.brand, label = "gdHeroBrand")
  val brandDeepColor by animateColorAsState(targetValue = lcColors.brandDeep, label = "gdHeroDeep")
  val shadowTint = brandDeepColor.copy(alpha = if (lcColors.isDark) 0.45f else 0.28f)
  val durationText = rememberDurationText(uiState.selectedMonths)

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .shadow(
          elevation = 16.dp,
          shape = RoundedCornerShape(28.dp),
          ambientColor = shadowTint,
          spotColor = shadowTint,
        )
        .clip(RoundedCornerShape(28.dp))
        .background(Brush.linearGradient(listOf(brandDeepColor, brandColor)))
        .drawBehind {
          drawCircle(
            color = Color.White.copy(alpha = 0.08f),
            radius = size.width * 0.36f,
            center = Offset(size.width * 0.08f, size.height * 0.10f),
          )
          drawCircle(
            color = Color.White.copy(alpha = 0.06f),
            radius = size.width * 0.28f,
            center = Offset(size.width * 0.92f, size.height * 0.88f),
          )
        }
        .padding(20.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = stringResource(R.string.results_summary_title),
        style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
        color = Color.White,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(12.dp))

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(100),
            color = Color.White.copy(alpha = 0.20f),
          ) {
            Text(
              text = durationText,
              style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
              color = Color.White,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
          }

          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
              text = if (principalAmount > 0.0) LoanCalculator.formatAmount(principalAmount) else emptyValue,
              style =
                MaterialTheme.typography.titleLarge.copy(
                  fontSize = 22.sp,
                  fontWeight = FontWeight.ExtraBold,
                  fontFeatureSettings = "tnum",
                ),
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.testTag("principal_summary_value"),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 4.dp)) {
          GradientDetailRow(
            label = stringResource(R.string.training_rehab_deduction_label),
            value = if (calc.isValid) LoanCalculator.formatAmount(calc.totalDeductions) else emptyValue,
            valueTestTag = "deductions_value",
            valueColor = DeductionAmberOnDark,
          )
          HorizontalDivider(color = Color.White.copy(alpha = 0.14f), thickness = 1.dp)
          GradientDetailRow(
            label = stringResource(R.string.net_amount_label),
            value = if (calc.isValid) LoanCalculator.formatAmount(calc.netAmount) else emptyValue,
            valueTestTag = "net_amount_value",
            isEmphasized = true,
          )
          HorizontalDivider(color = Color.White.copy(alpha = 0.14f), thickness = 1.dp)
          GradientDetailRow(
            label = stringResource(R.string.total_repayment_label),
            value = if (calc.isValid) LoanCalculator.formatAmount(calc.totalRepayment) else emptyValue,
            valueTestTag = "total_repayment_value",
          )
          HorizontalDivider(color = Color.White.copy(alpha = 0.14f), thickness = 1.dp)
          GradientDetailRow(
            label = stringResource(R.string.monthly_total_label),
            value = if (calc.isValid) LoanCalculator.formatAmount(calc.monthlyTotal) else emptyValue,
            valueTestTag = "monthly_total_value",
            isEmphasized = true,
          )
        }
      }
    }
  }
}

@Composable
private fun GradientDetailRow(
  label: String,
  value: String,
  valueTestTag: String,
  isEmphasized: Boolean = false,
  valueColor: Color = Color.White,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = label,
      style =
        MaterialTheme.typography.bodyMedium.copy(
          fontWeight = if (isEmphasized) FontWeight.Bold else FontWeight.SemiBold,
        ),
      color = if (isEmphasized) Color.White else Color.White.copy(alpha = 0.86f),
      modifier = Modifier.weight(1f).padding(end = 10.dp),
    )
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
      Text(
        text = value,
        style =
          MaterialTheme.typography.titleSmall.copy(
            fontSize = if (isEmphasized) 17.sp else 15.5.sp,
            fontWeight = if (isEmphasized) FontWeight.ExtraBold else FontWeight.Bold,
            fontFeatureSettings = "tnum",
          ),
        color = valueColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.testTag(valueTestTag),
      )
    }
  }
}

@Composable
private fun GradientInputPanel(
  uiState: LoanCalculatorUiState,
  focusRequester: FocusRequester,
  onPrincipalDigitsChanged: (String) -> Unit,
  onClearPrincipal: () -> Unit,
  onToggleMonthsPicker: () -> Unit,
  onSelectMonths: (Int) -> Unit,
) {
  val lcColors = LocalLcColors.current
  val focusManager = LocalFocusManager.current
  val transformation = remember { DottedIntegerVisualTransformation() }
  val loanAmountDescription = stringResource(R.string.loan_amount_label)
  val monthsGridDescription = stringResource(R.string.months_grid_description)
  var isFocused by remember { mutableStateOf(false) }

  val shadowTint =
    if (lcColors.isDark) Color.Black.copy(alpha = 0.40f)
    else Color(0xFF0F172A).copy(alpha = 0.07f)

  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .shadow(
          elevation = 8.dp,
          shape = RoundedCornerShape(24.dp),
          ambientColor = shadowTint,
          spotColor = shadowTint,
        ),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, lcColors.cardBorder),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
      val borderColor by
        animateColorAsState(
          targetValue = if (isFocused) lcColors.brand else lcColors.fieldBorder,
          label = "gdAmountBorder",
        )
      val ringColor by
        animateColorAsState(
          targetValue = if (isFocused) lcColors.softContainer else Color.Transparent,
          label = "gdAmountRing",
        )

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
            BorderStroke(
              width = 1.dp,
              color = if (uiState.isMonthsPickerOpen) lcColors.brand else lcColors.fieldBorder,
            ),
          modifier =
            Modifier.widthIn(min = 66.dp)
              .height(48.dp)
              .minimumInteractiveComponentSize()
              .semantics { contentDescription = monthsGridDescription }
              .testTag("months_picker_button"),
        ) {
          Box(
            modifier = Modifier.padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = uiState.selectedMonths.toString(),
              style =
                MaterialTheme.typography.titleMedium.copy(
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
              .border(2.5.dp, ringColor, RoundedCornerShape(16.dp))
              .padding(1.dp)
              .height(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(lcColors.subtleSurface)
              .border(1.dp, borderColor, RoundedCornerShape(14.dp))
              .padding(horizontal = 12.dp),
          contentAlignment = Alignment.Center,
        ) {
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
              modifier = Modifier.fillMaxWidth(),
              contentAlignment = Alignment.CenterEnd,
            ) {
              if (uiState.principalDigits.isEmpty()) {
                Text(
                  text =
                    if (uiState.isZeroed) stringResource(R.string.zero_placeholder)
                    else stringResource(R.string.loan_amount_placeholder),
                  style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                  color = lcColors.mutedInk,
                  textAlign = TextAlign.End,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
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
                    fontSize = 18.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    fontFeatureSettings = "tnum",
                  ),
                cursorBrush = SolidColor(lcColors.brand),
                keyboardOptions =
                  KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                  ),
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
          color = lcColors.subtleSurface,
          border = BorderStroke(1.dp, lcColors.fieldBorder),
          modifier =
            Modifier.size(48.dp)
              .testTag("clear_principal_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = stringResource(R.string.clear_amount_description),
              tint = lcColors.labelInk,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      GradientSlidersSection(
        principalDigits = uiState.principalDigits,
        selectedMonths = uiState.selectedMonths,
        isMonthsGridOpen = uiState.isMonthsPickerOpen,
        onPrincipalDigitsChanged = onPrincipalDigitsChanged,
        onSelectMonth = onSelectMonths,
      )
    }
  }
}

@Composable
private fun GradientSliderBadgeRow(
  badgeText: String,
  content: @Composable () -> Unit,
) {
  val lcColors = LocalLcColors.current
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Surface(
      shape = CircleShape,
      color = lcColors.softContainer,
      border = BorderStroke(1.dp, lcColors.fieldBorder),
      modifier = Modifier.size(32.dp),
    ) {
      Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = badgeText,
          style = MaterialTheme.typography.labelLarge.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
          color = lcColors.onSoftContainer,
          maxLines = 1,
        )
      }
    }
    Box(modifier = Modifier.weight(1f)) {
      content()
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GradientCircularThumbSlider(
  value: Float,
  onValueChange: (Float) -> Unit,
  valueRange: ClosedFloatingPointRange<Float>,
  steps: Int,
) {
  val lcColors = LocalLcColors.current
  val sliderColors =
    SliderDefaults.colors(
      thumbColor = lcColors.brand,
      activeTrackColor = lcColors.brand,
      inactiveTrackColor = lcColors.cardBorder,
      activeTickColor = Color.Transparent,
      inactiveTickColor = Color.Transparent,
    )

  Slider(
    value = value,
    onValueChange = onValueChange,
    valueRange = valueRange,
    steps = steps,
    colors = sliderColors,
    thumb = {
      Box(
        modifier =
          Modifier.size(18.dp)
            .shadow(2.dp, CircleShape)
            .background(lcColors.brand, CircleShape)
            .border(1.5.dp, Color.White, CircleShape),
      )
    },
    track = { sliderState ->
      SliderDefaults.Track(
        sliderState = sliderState,
        colors = sliderColors,
        drawStopIndicator = null,
        thumbTrackGapSize = 0.dp,
        modifier = Modifier.height(4.dp),
      )
    },
    modifier = Modifier.fillMaxWidth().height(48.dp),
  )
}

@Composable
private fun GradientSlidersSection(
  principalDigits: String,
  selectedMonths: Int,
  isMonthsGridOpen: Boolean,
  onPrincipalDigitsChanged: (String) -> Unit,
  onSelectMonth: (Int) -> Unit,
) {
  val context = LocalContext.current
  val hapticFeedback = LocalHapticFeedback.current

  val currentPrincipal = LoanCalculator.parsePrincipal(principalDigits)
  val currentMillions =
    (currentPrincipal / 1_000_000.0).roundToInt().coerceIn(MIN_SLIDER_MILLIONS, MAX_SLIDER_MILLIONS)

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy((-10).dp),
  ) {
    GradientSliderBadgeRow(badgeText = stringResource(R.string.slider_amount_badge)) {
      GradientCircularThumbSlider(
        value = currentMillions.toFloat(),
        onValueChange = { raw ->
          val nextMillions = raw.roundToInt().coerceIn(MIN_SLIDER_MILLIONS, MAX_SLIDER_MILLIONS)
          val nextDigits = "${nextMillions}000000"
          if (principalDigits != nextDigits) {
            performSliderTick(context, hapticFeedback)
            onPrincipalDigitsChanged(nextDigits)
          }
        },
        valueRange = MIN_SLIDER_MILLIONS.toFloat()..MAX_SLIDER_MILLIONS.toFloat(),
        steps = MAX_SLIDER_MILLIONS - MIN_SLIDER_MILLIONS - 1,
      )
    }

    GradientSliderBadgeRow(badgeText = stringResource(R.string.slider_duration_badge)) {
      GradientCircularThumbSlider(
        value = selectedMonths.coerceIn(LoanCalculator.MIN_MONTHS, LoanCalculator.MAX_MONTHS).toFloat(),
        onValueChange = { raw ->
          val nextMonths = raw.roundToInt().coerceIn(LoanCalculator.MIN_MONTHS, LoanCalculator.MAX_MONTHS)
          if (nextMonths != selectedMonths) {
            performSliderTick(context, hapticFeedback)
            onSelectMonth(nextMonths)
          }
        },
        valueRange = LoanCalculator.MIN_MONTHS.toFloat()..LoanCalculator.MAX_MONTHS.toFloat(),
        steps = LoanCalculator.MAX_MONTHS - LoanCalculator.MIN_MONTHS - 1,
      )
    }

    AnimatedVisibility(
      visible = isMonthsGridOpen,
      enter = fadeIn() + expandVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
      exit = fadeOut() + shrinkVertically(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)),
    ) {
      Box(modifier = Modifier.padding(top = 10.dp)) {
        SharedMonthsGrid(
          selectedMonths = selectedMonths,
          onSelectMonth = onSelectMonth,
          useCircles = false,
        )
      }
    }
  }
}

@Composable
fun GradientDetailsShareBottomBar(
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
      color = if (isValid) lcColors.brand else lcColors.secondaryActionBg,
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
