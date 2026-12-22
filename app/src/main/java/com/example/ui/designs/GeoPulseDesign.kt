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
import androidx.compose.foundation.layout.width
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
import com.example.ui.theme.DeductionAmberOnDark
import com.example.ui.theme.LocalLcColors
import kotlin.math.roundToInt

@Composable
fun GeoPulseTopBar(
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
        .padding(horizontal = 16.dp, vertical = 10.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Row(
      modifier = Modifier.weight(1f),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.minimumInteractiveComponentSize()
            .onTwoSecondHold(onSecretLongPress),
        contentAlignment = Alignment.CenterStart,
      ) {
        Text(
          text = stringResource(R.string.brand_title),
          style = MaterialTheme.typography.headlineSmall.copy(
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 2.sp,
          ),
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
        border = BorderStroke(1.dp, lcColors.fieldBorder),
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
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, lcColors.fieldBorder),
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
fun GeoPulseContent(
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
      horizontalArrangement = Arrangement.spacedBy(20.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Column(
        modifier = Modifier.weight(1.05f),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        GeoHybridHeroCard(uiState = uiState)
        GeoMedallionStatRow(uiState = uiState)
      }
      Column(
        modifier = Modifier.weight(0.95f),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        GeoControlPanel(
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
      GeoHybridHeroCard(uiState = uiState)
      GeoMedallionStatRow(uiState = uiState)
      GeoControlPanel(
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
private fun GeoHybridHeroCard(uiState: LoanCalculatorUiState) {
  val lcColors = LocalLcColors.current
  val calc = uiState.calculation
  val principalAmount = LoanCalculator.parsePrincipal(uiState.principalDigits)
  val dash = stringResource(R.string.dash_placeholder)
  val emptyValue = zeroOrDash(uiState.isZeroed, dash)
  val durationText = rememberDurationText(uiState.selectedMonths)

  val brandDeep by animateColorAsState(targetValue = lcColors.brandDeep, label = "geoDeep")
  val brandMain by animateColorAsState(targetValue = lcColors.brand, label = "geoMain")

  val totalVolume =
    if (calc.isValid) (calc.netAmount + calc.totalDeductions + calc.totalFee).coerceAtLeast(1.0)
    else 1.0
  val targetNetFrac =
    if (calc.isValid) (calc.netAmount / totalVolume).toFloat().coerceIn(0.05f, 0.99f) else 0f
  val animatedNet by animateFloatAsState(
    targetValue = targetNetFrac,
    animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
    label = "geoRingArc",
  )

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .shadow(
          elevation = 14.dp,
          shape = RoundedCornerShape(24.dp),
          ambientColor = brandDeep.copy(alpha = if (lcColors.isDark) 0.5f else 0.28f),
          spotColor = brandDeep.copy(alpha = if (lcColors.isDark) 0.5f else 0.28f),
        )
        .clip(RoundedCornerShape(24.dp))
        .background(Brush.linearGradient(listOf(brandDeep, brandMain)))
        .drawBehind {
          drawCircle(
            color = Color.White.copy(alpha = 0.06f),
            radius = size.height * 0.65f,
            center = Offset(size.width * 0.06f, size.height * 0.1f),
          )
        }
        .padding(horizontal = 16.dp, vertical = 18.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            shape = RoundedCornerShape(100),
            color = Color.White.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
          ) {
            Text(
              text = durationText,
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
              ),
              color = Color.White.copy(alpha = 0.94f),
              maxLines = 1,
              softWrap = false,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
          Spacer(modifier = Modifier.width(6.dp))
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
              text = if (principalAmount > 0.0) LoanCalculator.formatAmount(principalAmount) else emptyValue,
              style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum",
              ),
              color = Color.White,
              textAlign = TextAlign.Start,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false).testTag("principal_summary_value"),
            )
          }
        }

        HorizontalDivider(color = Color.White.copy(alpha = 0.16f), thickness = 1.dp)

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(R.string.training_study_deduction_label),
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 10.5.sp,
              lineHeight = 13.sp,
              fontWeight = FontWeight.SemiBold,
            ),
            color = Color.White.copy(alpha = 0.80f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          Spacer(modifier = Modifier.width(6.dp))
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
              text = if (calc.isValid) LoanCalculator.formatAmount(calc.totalDeductions) else emptyValue,
              style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 16.5.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum",
              ),
              color = DeductionAmberOnDark,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              textAlign = TextAlign.Start,
              modifier = Modifier.testTag("deductions_hero_value"),
            )
          }
        }
      }

      Box(modifier = Modifier.size(104.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val stroke = 8.dp.toPx()
          val pad = stroke / 2f + 2.dp.toPx()
          val arcSize = Size(size.width - pad * 2f, size.height - pad * 2f)
          val topLeft = Offset(pad, pad)
          drawArc(
            color = Color.White.copy(alpha = 0.16f),
            startAngle = -90f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke),
          )
          if (animatedNet > 0.01f) {
            drawArc(
              color = Color.White,
              startAngle = -90f,
              sweepAngle = 360f * animatedNet,
              useCenter = false,
              topLeft = topLeft,
              size = arcSize,
              style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
          }
        }

        Surface(
          shape = CircleShape,
          color = brandDeep.copy(alpha = 0.55f),
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
          modifier = Modifier.size(78.dp),
        ) {}
      }
    }
  }
}

@Composable
private fun GeoMedallionStatRow(uiState: LoanCalculatorUiState) {
  val lcColors = LocalLcColors.current
  val calc = uiState.calculation
  val dash = stringResource(R.string.dash_placeholder)
  val emptyValue = zeroOrDash(uiState.isZeroed, dash)

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      GeoStatRectangle(
        label = stringResource(R.string.net_amount_label),
        value = if (calc.isValid) LoanCalculator.formatAmount(calc.netAmount) else emptyValue,
        valueTestTag = "net_amount_value",
        modifier = Modifier.weight(1f),
      )
      GeoStatRectangle(
        label = stringResource(R.string.total_repayment_label),
        value = if (calc.isValid) LoanCalculator.formatAmount(calc.totalRepayment) else emptyValue,
        valueTestTag = "total_repayment_value",
        modifier = Modifier.weight(1f),
      )
    }

    Surface(
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, lcColors.cardBorder),
      shadowElevation = 3.dp,
      modifier = Modifier.fillMaxWidth().heightIn(min = 66.dp),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
      ) {
        Text(
          text = stringResource(R.string.monthly_total_label),
          style = MaterialTheme.typography.titleSmall.copy(
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
          ),
          color = lcColors.mutedInk,
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
          Text(
            text = if (calc.isValid) LoanCalculator.formatAmount(calc.monthlyTotal) else emptyValue,
            style = MaterialTheme.typography.headlineSmall.copy(
              fontSize = 19.sp,
              fontWeight = FontWeight.ExtraBold,
              fontFeatureSettings = "tnum",
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().testTag("monthly_total_value"),
          )
        }
      }
    }
  }
}

@Composable
private fun GeoStatRectangle(
  label: String,
  value: String,
  valueTestTag: String,
  modifier: Modifier = Modifier,
) {
  val lcColors = LocalLcColors.current
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, lcColors.cardBorder),
    shadowElevation = 3.dp,
    modifier = modifier.heightIn(min = 64.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium.copy(
          fontSize = 11.5.sp,
          fontWeight = FontWeight.SemiBold,
        ),
        color = lcColors.mutedInk,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
          text = value,
          style = MaterialTheme.typography.titleMedium.copy(
            fontSize = 16.5.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFeatureSettings = "tnum",
          ),
          color = MaterialTheme.colorScheme.onSurface,
          textAlign = TextAlign.Center,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.fillMaxWidth().testTag(valueTestTag),
        )
      }
    }
  }
}

@Composable
private fun GeoControlPanel(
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

  val inputBorder by animateColorAsState(
    targetValue = if (isFocused) lcColors.brand else lcColors.fieldBorder,
    label = "geoInputBorder",
  )

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, lcColors.cardBorder),
    shadowElevation = 6.dp,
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
          shape = RoundedCornerShape(100),
          color = lcColors.subtleSurface,
          border =
            BorderStroke(1.dp, if (uiState.isMonthsPickerOpen) lcColors.brand else lcColors.fieldBorder),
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
              color = if (uiState.isMonthsPickerOpen) lcColors.brand else lcColors.labelInk,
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
          shape = CircleShape,
          color = lcColors.subtleSurface,
          border = BorderStroke(1.dp, lcColors.fieldBorder),
          modifier = Modifier.size(48.dp).testTag("clear_principal_button"),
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
        GeoSliderRow(
          badgeText = stringResource(R.string.slider_amount_badge),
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

        GeoSliderRow(
          badgeText = stringResource(R.string.slider_duration_badge),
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
private fun GeoSliderRow(
  badgeText: String,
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
      shape = CircleShape,
      color = lcColors.softContainer,
      border = BorderStroke(1.dp, lcColors.fieldBorder),
      modifier = Modifier.size(32.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Text(
          text = badgeText,
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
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
          thumbColor = lcColors.brand,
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
              .background(lcColors.brandDeep, CircleShape)
              .border(1.5.dp, Color.White, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(lcColors.brandAccent))
        }
      },
      track = {
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(4.dp)
              .clip(RoundedCornerShape(2.dp))
              .background(lcColors.cardBorder),
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth(fraction.coerceAtLeast(0.02f))
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Brush.horizontalGradient(listOf(lcColors.brandAccent, lcColors.brand))),
          )
        }
      },
      modifier = Modifier.weight(1f).height(48.dp),
    )
  }
}

@Composable
fun GeoPulseShareBottomBar(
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
      shape = RoundedCornerShape(18.dp),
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
