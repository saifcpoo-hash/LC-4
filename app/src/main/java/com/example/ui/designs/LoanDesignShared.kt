package com.example.ui.designs

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.LoanCalculator
import com.example.ui.LoanCalculatorUiState
import com.example.ui.theme.LocalLcColors
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal const val MIN_SLIDER_MILLIONS = 1
internal const val MAX_SLIDER_MILLIONS = 50
internal val QUICK_DURATION_STEPS = listOf(12, 18, 24, 36, 40)
internal val QUICK_AMOUNT_MILLIONS = listOf(5, 10, 15, 25, 40)

internal class DottedIntegerVisualTransformation : VisualTransformation {
  override fun filter(text: AnnotatedString): TransformedText {
    val digits = text.text
    if (digits.isEmpty()) {
      return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
    }
    val formatted = LoanCalculator.formatDottedInteger(digits)
    val origToTrans = IntArray(digits.length + 1)
    val transToOrig = IntArray(formatted.length + 1)
    var origIdx = 0
    for (t in formatted.indices) {
      transToOrig[t] = origIdx
      if (formatted[t] != '.') {
        origToTrans[origIdx] = t
        origIdx++
      }
    }
    origToTrans[digits.length] = formatted.length
    transToOrig[formatted.length] = digits.length

    val mapping =
      object : OffsetMapping {
        override fun originalToTransformed(offset: Int): Int {
          return origToTrans[offset.coerceIn(0, digits.length)]
        }

        override fun transformedToOriginal(offset: Int): Int {
          return transToOrig[offset.coerceIn(0, formatted.length)]
        }
      }
    return TransformedText(AnnotatedString(formatted), mapping)
  }
}

@Composable
internal fun rememberDurationText(months: Int): String {
  val suffix =
    if (months >= 11) stringResource(R.string.month_singular_suffix)
    else stringResource(R.string.month_plural_suffix)
  return "${months.coerceAtLeast(0)} $suffix"
}

internal fun zeroOrDash(isZeroed: Boolean, dash: String): String =
  if (isZeroed) "0" else dash

@Composable
internal fun rememberShareSummaryText(uiState: LoanCalculatorUiState): String {
  val calc = uiState.calculation
  val principalAmount = LoanCalculator.parsePrincipal(uiState.principalDigits)
  val durationText = rememberDurationText(uiState.selectedMonths)
  val principalLine =
    stringResource(R.string.share_principal_line, LoanCalculator.formatAmount(principalAmount))
  val durationLine = stringResource(R.string.share_duration_line, durationText)
  val netLine =
    stringResource(R.string.share_net_line, LoanCalculator.formatAmount(calc.netAmount))
  val totalRepaidLine =
    stringResource(
      R.string.share_total_repaid_line,
      LoanCalculator.formatAmount(calc.totalRepayment),
    )
  val monthlyLine =
    stringResource(R.string.share_monthly_line, LoanCalculator.formatAmount(calc.monthlyTotal))
  return listOf(principalLine, durationLine, netLine, totalRepaidLine, monthlyLine)
    .joinToString(separator = "\n")
}

@Composable
internal fun SharedMonthsGrid(
  selectedMonths: Int,
  onSelectMonth: (Int) -> Unit,
  useCircles: Boolean = false,
) {
  val lcColors = LocalLcColors.current
  val cellShape = if (useCircles) CircleShape else RoundedCornerShape(12.dp)
  val containerShape = if (useCircles) RoundedCornerShape(18.dp) else RoundedCornerShape(16.dp)

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = containerShape,
    color = lcColors.subtleSurface,
    border = BorderStroke(1.dp, lcColors.cardBorder),
  ) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
      BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
        val columns =
          when {
            maxWidth < 290.dp -> 4
            maxWidth < 360.dp -> 5
            else -> 6
          }
        val months = remember {
          (LoanCalculator.MIN_MONTHS..LoanCalculator.MAX_MONTHS).toList()
        }
        val rows = remember(columns) { months.chunked(columns) }

        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          rows.forEach { rowMonths ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(
                if (useCircles) 6.dp else 7.dp,
                Alignment.CenterHorizontally,
              ),
            ) {
              rowMonths.forEach { month ->
                val isSelected = month == selectedMonths
                Surface(
                  shape = cellShape,
                  color =
                    if (isSelected) lcColors.brandDeep
                    else MaterialTheme.colorScheme.surface,
                  border =
                    BorderStroke(
                      width = 1.dp,
                      color = if (isSelected) lcColors.brandDeep else lcColors.cardBorder,
                    ),
                  modifier =
                    (if (useCircles) {
                      Modifier.minimumInteractiveComponentSize().size(44.dp)
                    } else {
                      Modifier.weight(1f).height(48.dp)
                    })
                      .clip(cellShape)
                      .clickable { onSelectMonth(month) }
                      .testTag("month_cell_$month"),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Text(
                      text = month.toString(),
                      style = MaterialTheme.typography.labelMedium.copy(
                        fontFeatureSettings = "tnum",
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                      ),
                      color =
                        if (isSelected) Color.White
                        else MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
              repeat(columns - rowMonths.size) {
                if (useCircles) {
                  Spacer(modifier = Modifier.size(44.dp))
                } else {
                  Spacer(modifier = Modifier.weight(1f))
                }
              }
            }
          }
        }
      }
    }
  }
}

internal fun performSliderTick(context: Context, hapticFeedback: HapticFeedback) {
  val vibrator =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
        ?.defaultVibrator
    } else {
      @Suppress("DEPRECATION")
      context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }
  if (vibrator != null && vibrator.hasVibrator()) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      vibrator.vibrate(VibrationEffect.createOneShot(10L, 90))
    } else {
      @Suppress("DEPRECATION")
      vibrator.vibrate(10L)
    }
  } else {
    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
  }
}

internal fun shareLoanSummary(context: Context, summaryText: String) {
  val sendIntent =
    Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, summaryText)
    }
  val chooser =
    Intent.createChooser(sendIntent, context.getString(R.string.share_chooser_title)).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
  try {
    context.startActivity(chooser)
  } catch (_: ActivityNotFoundException) {
    // No share target available on device
  }
}

@Composable
internal fun SecretProfitInlinePill(
  visible: Boolean,
  profitValue: Double,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
  cornerRadius: Int = 14,
  surfaceColor: Color? = null,
  borderColor: Color? = null,
  textColor: Color? = null,
) {
  val lcColors = LocalLcColors.current
  val formattedValue = LoanCalculator.formatAmount(profitValue)
  val bg = surfaceColor ?: MaterialTheme.colorScheme.surface
  val border = borderColor ?: lcColors.cardBorder
  val ink = textColor ?: MaterialTheme.colorScheme.onSurface
  val shape = RoundedCornerShape(cornerRadius.dp)

  Box(
    modifier = modifier.padding(start = 10.dp, end = 10.dp),
    contentAlignment = Alignment.CenterStart,
  ) {
    AnimatedVisibility(
      visible = visible,
      enter =
        expandHorizontally(
          animationSpec = tween(durationMillis = 220),
          expandFrom = Alignment.Start,
        ) + fadeIn(animationSpec = tween(durationMillis = 180)),
      exit =
        shrinkHorizontally(
          animationSpec = tween(durationMillis = 180),
          shrinkTowards = Alignment.Start,
        ) + fadeOut(animationSpec = tween(durationMillis = 140)),
    ) {
      Surface(
        shape = shape,
        color = bg,
        border = BorderStroke(1.dp, border),
        shadowElevation = if (lcColors.isDark) 0.dp else 4.dp,
        modifier =
          Modifier.fillMaxWidth()
            .widthIn(max = 260.dp)
            .minimumInteractiveComponentSize()
            .clip(shape)
            .clickable(onClick = onDismiss)
            .testTag("secret_profit_pill"),
      ) {
        Box(
          modifier = Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 12.dp),
          contentAlignment = Alignment.Center,
        ) {
          CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
              text = formattedValue,
              style =
                MaterialTheme.typography.titleMedium.copy(
                  fontSize = 19.sp,
                  fontWeight = FontWeight.ExtraBold,
                  fontFeatureSettings = "tnum",
                ),
              color = ink,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun Modifier.onTwoSecondHold(
  onTriggered: () -> Unit,
): Modifier {
  val haptic = LocalHapticFeedback.current
  val currentOnTriggered by rememberUpdatedState(onTriggered)
  return this.pointerInput(Unit) {
    coroutineScope {
      awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        val holdJob = launch {
          delay(2000L)
          haptic.performHapticFeedback(HapticFeedbackType.LongPress)
          currentOnTriggered()
        }
        try {
          waitForUpOrCancellation()
        } finally {
          holdJob.cancel()
        }
      }
    }
  }
}
