package com.example.ui.designs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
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
import com.example.ui.theme.ChronoAmberLed
import com.example.ui.theme.ChronoCopperDark
import com.example.ui.theme.ChronoCopperLight
import com.example.ui.theme.ChronoDeckDark
import com.example.ui.theme.ChronoDeckLight
import com.example.ui.theme.ChronoFeeLed
import com.example.ui.theme.DeductionAmberOnDark
import com.example.ui.theme.ChronoInkDark
import com.example.ui.theme.ChronoInkLight
import com.example.ui.theme.ChronoLedgerDark
import com.example.ui.theme.ChronoLedgerLight
import com.example.ui.theme.ChronoMonolithBottomDark
import com.example.ui.theme.ChronoMonolithBottomLight
import com.example.ui.theme.ChronoMonolithTopDark
import com.example.ui.theme.ChronoMonolithTopLight
import com.example.ui.theme.ChronoMutedDark
import com.example.ui.theme.ChronoMutedLight
import com.example.ui.theme.ChronoSlotDark
import com.example.ui.theme.LocalLcColors
import kotlin.math.roundToInt

@Immutable
private data class ChronoTokens(
  val monolithTop: Color,
  val monolithBottom: Color,
  val monolithBorder: Color,
  val monolithInk: Color,
  val monolithMuted: Color,
  val ledgerBg: Color,
  val ledgerBorder: Color,
  val deckBg: Color,
  val deckBorder: Color,
  val slotBg: Color,
  val slotBorder: Color,
  val ink: Color,
  val muted: Color,
  val copper: Color,
  val brand: Color,
  val brandDeep: Color,
  val brandAccent: Color,
  val isDark: Boolean,
)

@Composable
private fun rememberChronoTokens(): ChronoTokens {
  val lc = LocalLcColors.current
  return remember(lc) {
    if (lc.isDark) {
      ChronoTokens(
        monolithTop = lerp(ChronoMonolithTopDark, lc.brandDeep, 0.22f),
        monolithBottom = ChronoMonolithBottomDark,
        monolithBorder = Color.White.copy(alpha = 0.14f),
        monolithInk = Color(0xFFF6F8FB),
        monolithMuted = Color.White.copy(alpha = 0.56f),
        ledgerBg = ChronoLedgerDark,
        ledgerBorder = Color.White.copy(alpha = 0.10f),
        deckBg = ChronoDeckDark,
        deckBorder = Color.White.copy(alpha = 0.09f),
        slotBg = ChronoSlotDark,
        slotBorder = Color.White.copy(alpha = 0.14f),
        ink = ChronoInkDark,
        muted = ChronoMutedDark,
        copper = ChronoCopperDark,
        brand = lc.brand,
        brandDeep = lc.brandDeep,
        brandAccent = lc.brandAccent,
        isDark = true,
      )
    } else {
      ChronoTokens(
        monolithTop = lerp(ChronoMonolithTopLight, lc.brandDeep, 0.24f),
        monolithBottom = ChronoMonolithBottomLight,
        monolithBorder = Color.White.copy(alpha = 0.16f),
        monolithInk = Color(0xFFF8FAFC),
        monolithMuted = Color.White.copy(alpha = 0.62f),
        ledgerBg = ChronoLedgerLight,
        ledgerBorder = Color(0xFF141C24).copy(alpha = 0.10f),
        deckBg = lerp(ChronoDeckLight, lc.softContainer, 0.18f),
        deckBorder = Color(0xFF141C24).copy(alpha = 0.11f),
        slotBg = Color.White,
        slotBorder = Color(0xFF141C24).copy(alpha = 0.16f),
        ink = ChronoInkLight,
        muted = ChronoMutedLight,
        copper = ChronoCopperLight,
        brand = lc.brand,
        brandDeep = lc.brandDeep,
        brandAccent = lc.brandAccent,
        isDark = false,
      )
    }
  }
}

/**
 * Design 4: Chrono Instrument Console (عصري).
 * Original dark-monolith telemetry stage + asymmetric bento ledger + tactile studio-mixer faders.
 */
@Composable
fun PureSilverTopBar(
  onOpenSettings: () -> Unit,
  onOpenCalculator: () -> Unit,
  onSecretLongPress: () -> Unit = {},
  isSecretProfitOpen: Boolean = false,
  secretProfitValue: Double = 0.0,
  onDismissSecretProfit: () -> Unit = {},
) {
  val t = rememberChronoTokens()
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
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = t.ledgerBg,
        border = BorderStroke(1.dp, t.ledgerBorder),
        shadowElevation = if (t.isDark) 0.dp else 3.dp,
        modifier = Modifier.onTwoSecondHold(onSecretLongPress),
      ) {
        Box(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = stringResource(R.string.brand_title),
            style =
              MaterialTheme.typography.titleSmall.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.2.sp,
              ),
            color = t.ink,
          )
        }
      }

      SecretProfitInlinePill(
        visible = isSecretProfitOpen,
        profitValue = secretProfitValue,
        onDismiss = onDismissSecretProfit,
        modifier = Modifier.weight(1f),
        cornerRadius = 12,
        surfaceColor = t.ledgerBg,
        borderColor = t.ledgerBorder,
        textColor = t.ink,
      )
    }

    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        shape = CircleShape,
        color = t.ledgerBg,
        border = BorderStroke(1.dp, t.ledgerBorder),
        shadowElevation = if (t.isDark) 0.dp else 3.dp,
        modifier =
          Modifier.size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onOpenCalculator)
            .semantics { contentDescription = calculatorDescription }
            .testTag("open_calculator_button"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Outlined.Calculate,
            contentDescription = null,
            tint = t.ink,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      Surface(
        shape = CircleShape,
        color = t.ledgerBg,
        border = BorderStroke(1.dp, t.ledgerBorder),
        shadowElevation = if (t.isDark) 0.dp else 3.dp,
        modifier =
          Modifier.size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onOpenSettings)
            .semantics { contentDescription = settingsDescription }
            .testTag("open_settings_button"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Outlined.Settings,
            contentDescription = null,
            tint = t.ink,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}

@Composable
fun PureSilverContent(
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
        modifier = Modifier.weight(1.06f),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        ChronoMonolithStage(uiState = uiState)
        ChronoLedgerBento(uiState = uiState)
      }
      Box(modifier = Modifier.weight(0.94f)) {
        ChronoFaderDeck(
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
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      ChronoMonolithStage(uiState = uiState)
      ChronoLedgerBento(uiState = uiState)
      ChronoFaderDeck(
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
private fun ChronoMonolithStage(uiState: LoanCalculatorUiState) {
  val t = rememberChronoTokens()
  val calc = uiState.calculation
  val principalAmount = LoanCalculator.parsePrincipal(uiState.principalDigits)
  val dash = stringResource(R.string.dash_placeholder)
  val emptyValue = zeroOrDash(uiState.isZeroed, dash)
  val durationSuffix =
    if (uiState.selectedMonths >= 11) stringResource(R.string.month_singular_suffix)
    else stringResource(R.string.month_plural_suffix)

  val totalOutflow = (calc.totalRepayment).coerceAtLeast(1.0)
  val netRatio = if (calc.isValid) (calc.netAmount / totalOutflow).toFloat().coerceIn(0f, 1f) else 0f
  val dedRatio =
    if (calc.isValid) (calc.totalDeductions / totalOutflow).toFloat().coerceIn(0f, 1f - netRatio)
    else 0f
  val amountFrac =
    if (calc.isValid) {
      ((principalAmount - 1_000_000.0) / 49_000_000.0).toFloat().coerceIn(0f, 1f)
    } else 0f

  val monolithBrush = remember(t) {
    Brush.linearGradient(listOf(t.monolithTop, t.monolithBottom))
  }

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .shadow(
          elevation = if (t.isDark) 0.dp else 12.dp,
          shape = RoundedCornerShape(22.dp),
          ambientColor = t.brandDeep.copy(alpha = 0.30f),
          spotColor = t.brandDeep.copy(alpha = 0.28f),
        )
        .clip(RoundedCornerShape(22.dp))
        .background(monolithBrush)
        .border(1.dp, t.monolithBorder, RoundedCornerShape(22.dp))
        .padding(horizontal = 16.dp, vertical = 14.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Live 32-segment LED allocation bar
      ChronoSegmentedLedBar(
        netRatio = netRatio,
        deductionRatio = dedRatio,
        isValid = calc.isValid,
        netColor = t.brandAccent,
        deductionColor = ChronoAmberLed,
        feeColor = ChronoFeeLed,
        inactiveColor = Color.White.copy(alpha = 0.10f),
      )

      // Asymmetric Dual Readout: Giant Principal | Vertical Divider | Duration Capsule
      Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
          Text(
            text = stringResource(R.string.summary_principal_label),
            style = MaterialTheme.typography.labelMedium.copy(
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
            ),
            color = t.monolithMuted,
          )
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
              text = if (principalAmount > 0.0) LoanCalculator.formatAmount(principalAmount) else emptyValue,
              style = MaterialTheme.typography.displaySmall.copy(
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.6).sp,
                fontFeatureSettings = "tnum",
              ),
              color = t.monolithInk,
              textAlign = TextAlign.End,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.fillMaxWidth().testTag("principal_summary_value"),
            )
          }
        }

        Box(
          modifier =
            Modifier.width(1.dp)
              .fillMaxHeight(0.84f)
              .background(Color.White.copy(alpha = 0.15f)),
        )

        Surface(
          shape = CircleShape,
          color = Color.White.copy(alpha = 0.08f),
          border = BorderStroke(1.dp, t.brandAccent.copy(alpha = 0.45f)),
          modifier = Modifier.size(52.dp),
        ) {
          Column(
            modifier = Modifier.padding(3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Text(
              text = uiState.selectedMonths.toString(),
              style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 16.5.sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum",
              ),
              color = t.brandAccent,
              maxLines = 1,
            )
            Text(
              text = durationSuffix,
              style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.5.sp,
                fontWeight = FontWeight.SemiBold,
              ),
              color = t.monolithMuted,
              maxLines = 1,
            )
          }
        }
      }

      // Precision graduated ruler with gliding indicator needle
      ChronoRulerNeedle(
        fraction = amountFrac,
        isValid = calc.isValid,
        majorTickColor = Color.White.copy(alpha = 0.36f),
        minorTickColor = Color.White.copy(alpha = 0.14f),
        needleColor = t.brandAccent,
      )
    }
  }
}

@Composable
private fun ChronoLedgerBento(uiState: LoanCalculatorUiState) {
  val t = rememberChronoTokens()
  val calc = uiState.calculation
  val dash = stringResource(R.string.dash_placeholder)
  val emptyValue = zeroOrDash(uiState.isZeroed, dash)

  val spotlightBrush = remember(t.brandDeep, t.brand) {
    Brush.linearGradient(listOf(t.brandDeep, t.brand))
  }

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    // Full-width Spotlight Ribbon: right half centered on the exact same axis as المبلغ المعاد
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .heightIn(min = 46.dp)
          .shadow(
            elevation = if (t.isDark) 0.dp else 4.dp,
            shape = RoundedCornerShape(18.dp),
            ambientColor = t.brand.copy(alpha = 0.25f),
            spotColor = t.brand.copy(alpha = 0.22f),
          )
          .clip(RoundedCornerShape(18.dp))
          .background(spotlightBrush)
          .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
          .padding(vertical = 6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(
          modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text(
            text = stringResource(R.string.training_rehab_deduction_label),
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 11.sp,
              lineHeight = 14.sp,
              fontWeight = FontWeight.SemiBold,
            ),
            color = Color.White.copy(alpha = 0.84f),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
              text = if (calc.isValid) LoanCalculator.formatAmount(calc.totalDeductions) else emptyValue,
              style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 16.5.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum",
              ),
              color = DeductionAmberOnDark,
              textAlign = TextAlign.Center,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.fillMaxWidth().testTag("deductions_value"),
            )
          }
        }
        Box(
          modifier = Modifier.weight(1f).padding(end = 14.dp),
          contentAlignment = Alignment.CenterEnd,
        ) {
          Surface(
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.10f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.34f)),
            modifier = Modifier.size(46.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              ChronoInstallmentCadence(
                selectedMonths = uiState.selectedMonths,
                minMonths = LoanCalculator.MIN_MONTHS,
                maxMonths = LoanCalculator.MAX_MONTHS,
                activeColor = Color.White,
                inactiveColor = Color.White.copy(alpha = 0.28f),
                modifier = Modifier.size(width = 28.dp, height = 18.dp),
              )
            }
          }
        }
      }
    }

    // Editorial Statement Container: Net Received aligned exactly above Total Repayment
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = t.ledgerBg,
      border = BorderStroke(1.dp, t.ledgerBorder),
      shadowElevation = if (t.isDark) 0.dp else 3.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        // Right-half centered Net Received block aligned with المبلغ المعاد
        Row(
          modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(
            modifier =
              Modifier.weight(1f)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Box(
                modifier = Modifier.size(5.dp).clip(CircleShape).background(t.brandAccent),
              )
              Text(
                text = stringResource(R.string.net_amount_label),
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = 11.sp,
                  lineHeight = 14.sp,
                  fontWeight = FontWeight.SemiBold,
                ),
                color = t.muted,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
              Text(
                text = if (calc.isValid) LoanCalculator.formatAmount(calc.netAmount) else emptyValue,
                style = MaterialTheme.typography.titleMedium.copy(
                  fontSize = 16.sp,
                  lineHeight = 20.sp,
                  fontWeight = FontWeight.Black,
                  fontFeatureSettings = "tnum",
                ),
                color = t.ink,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().testTag("net_amount_value"),
              )
            }
          }
          Spacer(modifier = Modifier.weight(1f))
        }

        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(t.ledgerBorder))

        // Split 2-column ledger with Total Repayment (right) and Monthly Payment (left)
        Row(
          modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp).height(IntrinsicSize.Min),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(
            modifier =
              Modifier.weight(1f)
                .padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Box(
                modifier = Modifier.size(5.dp).clip(CircleShape).background(ChronoFeeLed),
              )
              Text(
                text = stringResource(R.string.total_repayment_label),
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = 10.5.sp,
                  lineHeight = 13.sp,
                  fontWeight = FontWeight.SemiBold,
                ),
                color = t.muted,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
              Text(
                text = if (calc.isValid) LoanCalculator.formatAmount(calc.totalRepayment) else emptyValue,
                style = MaterialTheme.typography.titleMedium.copy(
                  fontSize = 15.5.sp,
                  lineHeight = 19.sp,
                  fontWeight = FontWeight.Black,
                  fontFeatureSettings = "tnum",
                ),
                color = t.ink,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().testTag("total_repayment_value"),
              )
            }
          }

          Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(t.ledgerBorder))

          Column(
            modifier =
              Modifier.weight(1f)
                .padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Box(
                modifier = Modifier.size(5.dp).clip(CircleShape).background(t.brandAccent),
              )
              Text(
                text = stringResource(R.string.monthly_total_label),
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = 10.5.sp,
                  lineHeight = 13.sp,
                  fontWeight = FontWeight.SemiBold,
                ),
                color = t.muted,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
              )
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
              Text(
                text = if (calc.isValid) LoanCalculator.formatAmount(calc.monthlyTotal) else emptyValue,
                style = MaterialTheme.typography.titleMedium.copy(
                  fontSize = 15.5.sp,
                  lineHeight = 19.sp,
                  fontWeight = FontWeight.Black,
                  fontFeatureSettings = "tnum",
                ),
                color = if (t.isDark) t.brandAccent else t.brandDeep,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().testTag("monthly_total_value"),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ChronoFaderDeck(
  uiState: LoanCalculatorUiState,
  focusRequester: FocusRequester,
  onPrincipalDigitsChanged: (String) -> Unit,
  onClearPrincipal: () -> Unit,
  onToggleMonthsPicker: () -> Unit,
  onSelectMonths: (Int) -> Unit,
) {
  val t = rememberChronoTokens()
  val context = LocalContext.current
  val hapticFeedback = LocalHapticFeedback.current
  val focusManager = LocalFocusManager.current
  val transformation = remember { DottedIntegerVisualTransformation() }
  val loanAmountDescription = stringResource(R.string.loan_amount_label)
  val monthsGridDescription = stringResource(R.string.months_grid_description)
  val clearDescription = stringResource(R.string.clear_amount_description)
  var isFocused by remember { mutableStateOf(false) }

  val currentPrincipal = LoanCalculator.parsePrincipal(uiState.principalDigits)
  val currentMillions =
    (currentPrincipal / 1_000_000.0).roundToInt().coerceIn(MIN_SLIDER_MILLIONS, MAX_SLIDER_MILLIONS)

  val slotBorder by animateColorAsState(
    targetValue = if (isFocused) t.brand else t.slotBorder,
    label = "chronoSlotBorder",
  )

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = t.deckBg,
    border = BorderStroke(1.dp, t.deckBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Tactile hardware row: [ Wide Duration Dial ] [ Viewfinder Input ] [ Anodized Reset ]
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = if (uiState.isMonthsPickerOpen) t.monolithTop else t.slotBg,
          border =
            BorderStroke(
              width = 1.dp,
              color = if (uiState.isMonthsPickerOpen) t.brandAccent else t.slotBorder,
            ),
          shadowElevation = if (t.isDark) 0.dp else 1.dp,
          modifier =
            Modifier.widthIn(min = 70.dp)
              .height(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .clickable(onClick = onToggleMonthsPicker)
              .semantics { contentDescription = monthsGridDescription }
              .testTag("months_picker_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Box(
              modifier =
                Modifier.width(2.dp)
                  .height(13.dp)
                  .clip(RoundedCornerShape(100))
                  .background(if (uiState.isMonthsPickerOpen) t.brandAccent else t.muted.copy(alpha = 0.45f)),
            )
            Text(
              text = uiState.selectedMonths.toString(),
              style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                fontFeatureSettings = "tnum",
              ),
              color = if (uiState.isMonthsPickerOpen) t.brandAccent else t.ink,
              maxLines = 1,
            )
            Box(
              modifier =
                Modifier.width(2.dp)
                  .height(13.dp)
                  .clip(RoundedCornerShape(100))
                  .background(if (uiState.isMonthsPickerOpen) t.brandAccent else t.muted.copy(alpha = 0.45f)),
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = t.slotBg,
          border = BorderStroke(if (isFocused) 1.6.dp else 1.dp, slotBorder),
          modifier = Modifier.weight(1f).height(48.dp),
        ) {
          Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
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
                    color = t.muted,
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
                      fontWeight = FontWeight.Black,
                      color = t.ink,
                      textAlign = TextAlign.End,
                      fontFeatureSettings = "tnum",
                    ),
                  cursorBrush = SolidColor(t.brand),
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
        }

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = t.monolithTop,
          border = BorderStroke(1.dp, t.monolithBorder),
          shadowElevation = if (t.isDark) 0.dp else 1.dp,
          modifier =
            Modifier.size(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .clickable(onClick = onClearPrincipal)
              .semantics { contentDescription = clearDescription }
              .testTag("clear_principal_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = null,
              tint = t.monolithInk,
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
          useCircles = false,
        )
      }

      // Studio-mixer hardware faders
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy((-2).dp),
      ) {
        ChronoFaderSlider(
          label = stringResource(R.string.slider_amount_badge),
          value = currentMillions.toFloat(),
          valueRange = MIN_SLIDER_MILLIONS.toFloat()..MAX_SLIDER_MILLIONS.toFloat(),
          onValueChange = { raw ->
            val nextMillions = raw.roundToInt().coerceIn(MIN_SLIDER_MILLIONS, MAX_SLIDER_MILLIONS)
            val nextDigits = "${nextMillions}000000"
            if (uiState.principalDigits != nextDigits) {
              performSliderTick(context, hapticFeedback)
              onPrincipalDigitsChanged(nextDigits)
            }
          },
          trackBg = t.slotBg,
          trackBorder = t.slotBorder,
          activeColor = t.brand,
          tickActiveColor = t.brand,
          tickInactiveColor = t.muted.copy(alpha = 0.35f),
          thumbSurface = t.monolithTop,
          thumbBorder = Color.White.copy(alpha = 0.25f),
          labelColor = if (t.isDark) t.brandAccent else t.brandDeep,
          labelBg = t.brand.copy(alpha = if (t.isDark) 0.18f else 0.12f),
          isZeroed = uiState.isZeroed,
        )

        ChronoFaderSlider(
          label = stringResource(R.string.slider_duration_badge),
          value = uiState.selectedMonths.coerceIn(LoanCalculator.MIN_MONTHS, LoanCalculator.MAX_MONTHS).toFloat(),
          valueRange = LoanCalculator.MIN_MONTHS.toFloat()..LoanCalculator.MAX_MONTHS.toFloat(),
          onValueChange = { raw ->
            val nextMonths = raw.roundToInt().coerceIn(LoanCalculator.MIN_MONTHS, LoanCalculator.MAX_MONTHS)
            if (nextMonths != uiState.selectedMonths) {
              performSliderTick(context, hapticFeedback)
              onSelectMonths(nextMonths)
            }
          },
          trackBg = t.slotBg,
          trackBorder = t.slotBorder,
          activeColor = t.copper,
          tickActiveColor = t.copper,
          tickInactiveColor = t.muted.copy(alpha = 0.35f),
          thumbSurface = t.monolithTop,
          thumbBorder = Color.White.copy(alpha = 0.25f),
          labelColor = t.copper,
          labelBg = t.copper.copy(alpha = if (t.isDark) 0.18f else 0.12f),
          isZeroed = uiState.selectedMonths <= 0,
        )
      }
    }
  }
}

@Composable
fun PureSilverShareBottomBar(
  uiState: LoanCalculatorUiState,
  onShare: (String) -> Unit,
) {
  val t = rememberChronoTokens()
  val isValid = uiState.calculation.isValid
  val summaryText = rememberShareSummaryText(uiState)
  val shareDescription = stringResource(R.string.share_summary_button)

  val barBrush = remember(t, isValid) {
    if (isValid) Brush.linearGradient(listOf(t.monolithTop, t.monolithBottom))
    else Brush.linearGradient(listOf(t.deckBg, t.deckBg))
  }

  Box(
    modifier =
      Modifier.fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 16.dp, vertical = 10.dp),
    contentAlignment = Alignment.Center,
  ) {
    Box(
      modifier =
        Modifier.widthIn(max = 1040.dp)
          .fillMaxWidth()
          .heightIn(min = 56.dp)
          .then(
            if (isValid && !t.isDark) {
              Modifier.shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = t.brandDeep.copy(alpha = 0.30f),
                spotColor = t.brandDeep.copy(alpha = 0.28f),
              )
            } else Modifier,
          )
          .clip(RoundedCornerShape(18.dp))
          .background(barBrush)
          .border(
            width = 1.dp,
            color = if (isValid) t.brandAccent.copy(alpha = 0.42f) else t.deckBorder,
            shape = RoundedCornerShape(18.dp),
          )
          .clickable(enabled = isValid) { onShare(summaryText) }
          .semantics { contentDescription = shareDescription }
          .testTag("share_summary_button"),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.Share,
        contentDescription = null,
        tint = if (isValid) t.monolithInk else t.muted,
        modifier = Modifier.size(21.dp),
      )
    }
  }
}
