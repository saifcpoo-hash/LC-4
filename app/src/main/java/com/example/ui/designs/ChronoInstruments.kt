package com.example.ui.designs

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * 32-segment precision LED proportion bar showing exact allocation of every dinar:
 * Net received (accent), training/rehab deduction (warm copper-amber), and fee/interest (cool slate).
 */
@Composable
internal fun ChronoSegmentedLedBar(
  netRatio: Float,
  deductionRatio: Float,
  isValid: Boolean,
  netColor: Color,
  deductionColor: Color,
  feeColor: Color,
  inactiveColor: Color,
  modifier: Modifier = Modifier,
) {
  val animNet by animateFloatAsState(
    targetValue = if (isValid) netRatio.coerceIn(0f, 1f) else 0f,
    animationSpec = spring(dampingRatio = 0.85f, stiffness = 260f),
    label = "chronoLedNet",
  )
  val animDed by animateFloatAsState(
    targetValue = if (isValid) deductionRatio.coerceIn(0f, 1f) else 0f,
    animationSpec = spring(dampingRatio = 0.85f, stiffness = 260f),
    label = "chronoLedDed",
  )

  Canvas(modifier = modifier.fillMaxWidth().height(8.dp)) {
    val segments = 32
    val gap = 2.6.dp.toPx()
    val segWidth = ((size.width - gap * (segments - 1)) / segments).coerceAtLeast(1f)
    val radius = CornerRadius(2.dp.toPx(), 2.dp.toPx())

    val netCount = (animNet * segments).roundToInt().coerceIn(0, segments)
    val dedCount = (animDed * segments).roundToInt().coerceIn(0, segments - netCount)

    for (i in 0 until segments) {
      val color = when {
        !isValid -> inactiveColor
        i < netCount -> netColor
        i < netCount + dedCount -> deductionColor
        else -> feeColor
      }
      val x = i * (segWidth + gap)
      drawRoundRect(
        color = color,
        topLeft = Offset(x, 0f),
        size = Size(segWidth, size.height),
        cornerRadius = radius,
      )
    }
  }
}

/**
 * Precision graduated ruler scale with a live gliding indicator needle synced to the loan amount.
 */
@Composable
internal fun ChronoRulerNeedle(
  fraction: Float,
  isValid: Boolean,
  majorTickColor: Color,
  minorTickColor: Color,
  needleColor: Color,
  modifier: Modifier = Modifier,
) {
  val animFrac by animateFloatAsState(
    targetValue = if (isValid) fraction.coerceIn(0f, 1f) else 0f,
    animationSpec = spring(dampingRatio = 0.78f, stiffness = 220f),
    label = "chronoNeedle",
  )

  Canvas(modifier = modifier.fillMaxWidth().height(16.dp)) {
    val tickCount = 40
    val padX = 4.dp.toPx()
    val usableW = (size.width - padX * 2f).coerceAtLeast(1f)
    val baseY = size.height

    for (i in 0..tickCount) {
      val t = i / tickCount.toFloat()
      val x = padX + t * usableW
      val isMajor = i % 10 == 0
      val isMid = i % 5 == 0 && !isMajor
      val tickH = when {
        isMajor -> 8.dp.toPx()
        isMid -> 5.5.dp.toPx()
        else -> 3.dp.toPx()
      }
      val dist = abs(t - animFrac)
      val isNearNeedle = isValid && dist < 0.045f
      drawLine(
        color = when {
          isNearNeedle -> needleColor
          isMajor || isMid -> majorTickColor
          else -> minorTickColor
        },
        start = Offset(x, baseY - tickH),
        end = Offset(x, baseY),
        strokeWidth = if (isMajor || isNearNeedle) 1.6.dp.toPx() else 1.dp.toPx(),
      )
    }

    if (isValid) {
      val nx = padX + animFrac * usableW
      val triW = 5.dp.toPx()
      val triH = 5.5.dp.toPx()
      val path = Path().apply {
        moveTo(nx, baseY - 9.5.dp.toPx())
        lineTo(nx - triW, baseY - 9.5.dp.toPx() - triH)
        lineTo(nx + triW, baseY - 9.5.dp.toPx() - triH)
        close()
      }
      drawPath(path = path, color = needleColor)
    }
  }
}

/**
 * Compact vertical cadence meter representing loan duration pace (12..40 months)
 * rendered inside the monthly payment spotlight ribbon.
 */
@Composable
internal fun ChronoInstallmentCadence(
  selectedMonths: Int,
  minMonths: Int,
  maxMonths: Int,
  activeColor: Color,
  inactiveColor: Color,
  modifier: Modifier = Modifier,
) {
  val norm =
    if (selectedMonths <= 0) 0f
    else ((selectedMonths - minMonths).toFloat() / (maxMonths - minMonths).coerceAtLeast(1)).coerceIn(0f, 1f)
  val animNorm by animateFloatAsState(
    targetValue = norm,
    animationSpec = spring(dampingRatio = 0.85f, stiffness = 260f),
    label = "chronoCadence",
  )

  Canvas(modifier = modifier.width(46.dp).height(34.dp)) {
    val bars = 8
    val gap = 2.6.dp.toPx()
    val barW = ((size.width - gap * (bars - 1)) / bars).coerceAtLeast(1.5f)
    val activeBars =
      if (selectedMonths <= 0) 0
      else (1 + (animNorm * (bars - 1)).roundToInt()).coerceIn(1, bars)

    for (i in 0 until bars) {
      val heightFrac = 0.34f + 0.66f * ((i + 1) / bars.toFloat())
      val h = size.height * heightFrac
      val x = i * (barW + gap)
      val y = size.height - h
      drawRoundRect(
        color = if (i < activeBars) activeColor else inactiveColor,
        topLeft = Offset(x, y),
        size = Size(barW, h),
        cornerRadius = CornerRadius(barW / 2f, barW / 2f),
      )
    }
  }
}

/**
 * Custom hardware studio-mixer fader with graduated ruler ticks, illuminated active track,
 * and a tactile slotted rectangular thumb.
 */
@Composable
internal fun ChronoFaderSlider(
  label: String,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
  trackBg: Color,
  trackBorder: Color,
  activeColor: Color,
  tickActiveColor: Color,
  tickInactiveColor: Color,
  thumbSurface: Color,
  thumbBorder: Color,
  labelColor: Color,
  labelBg: Color,
  isZeroed: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(1f)
  val fraction = if (isZeroed) 0f else ((value - valueRange.start) / span).coerceIn(0f, 1f)
  var trackWidthPx by remember { mutableFloatStateOf(1f) }

  fun dispatchFromX(xPx: Float) {
    // RTL progression: right edge = min value, left edge = max value
    val frac = (1f - (xPx / trackWidthPx.coerceAtLeast(1f))).coerceIn(0f, 1f)
    onValueChange(valueRange.start + frac * span)
  }

  Box(
    modifier = modifier.fillMaxWidth().height(48.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .height(38.dp)
          .clip(RoundedCornerShape(11.dp))
          .background(trackBg)
          .border(1.dp, trackBorder, RoundedCornerShape(11.dp))
          .padding(start = 6.dp, end = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier =
          Modifier.width(56.dp)
            .height(26.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(labelBg),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium.copy(
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
          ),
          color = labelColor,
          maxLines = 1,
        )
      }

      // Use explicit LTR pixel coordinates while mapping RTL (right = min, left = max)
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
          modifier =
            Modifier.weight(1f)
              .height(48.dp)
              .onSizeChanged { trackWidthPx = it.width.toFloat().coerceAtLeast(1f) }
              .pointerInput(valueRange) {
                detectTapGestures { offset -> dispatchFromX(offset.x) }
              }
              .pointerInput(valueRange) {
                detectHorizontalDragGestures { change, _ ->
                  change.consume()
                  dispatchFromX(change.position.x)
                }
              },
          contentAlignment = Alignment.CenterStart,
        ) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            val thumbW = 18.dp.toPx()
            val thumbH = 26.dp.toPx()
            val usableW = (size.width - thumbW).coerceAtLeast(1f)
            val centerY = size.height / 2f
            val railH = 7.dp.toPx()
            val railTop = centerY - railH / 2f
            val railLeft = thumbW / 2f
            val railRight = railLeft + usableW

            // Background recessed rail
            drawRoundRect(
              color = trackBorder.copy(alpha = 0.38f),
              topLeft = Offset(railLeft, railTop),
              size = Size(usableW, railH),
              cornerRadius = CornerRadius(3.5.dp.toPx(), 3.5.dp.toPx()),
            )

            // Active illuminated fill anchored from right to left
            val fillW = (fraction * usableW).coerceAtLeast(3.dp.toPx())
            val fillLeft = (railRight - fillW).coerceAtLeast(railLeft)
            drawRoundRect(
              brush = Brush.horizontalGradient(
                colors = listOf(activeColor, activeColor.copy(alpha = 0.78f)),
                startX = fillLeft,
                endX = railRight,
              ),
              topLeft = Offset(fillLeft, railTop),
              size = Size(fillW, railH),
              cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            )

            // Subtle graduated tick marks below rail (right -> left)
            val ticks = 20
            val tickTop = railTop + railH + 2.5.dp.toPx()
            for (i in 0..ticks) {
              val t = i / ticks.toFloat()
              val tx = railRight - t * usableW
              val isMajor = i % 5 == 0
              val th = if (isMajor) 3.5.dp.toPx() else 2.dp.toPx()
              drawLine(
                color = if (t <= fraction) tickActiveColor else tickInactiveColor,
                start = Offset(tx, tickTop),
                end = Offset(tx, tickTop + th),
                strokeWidth = if (isMajor) 1.1.dp.toPx() else 0.8.dp.toPx(),
              )
            }

            // Sculpted hardware fader thumb moving from right to left
            val thumbLeft = (1f - fraction) * usableW
            val thumbTop = centerY - thumbH / 2f

            // Soft ambient drop shadow under fader cap
            drawRoundRect(
              color = Color.Black.copy(alpha = 0.18f),
              topLeft = Offset(thumbLeft, thumbTop + 1.5.dp.toPx()),
              size = Size(thumbW, thumbH),
              cornerRadius = CornerRadius(5.5.dp.toPx(), 5.5.dp.toPx()),
            )
            // Cap body
            drawRoundRect(
              color = thumbSurface,
              topLeft = Offset(thumbLeft, thumbTop),
              size = Size(thumbW, thumbH),
              cornerRadius = CornerRadius(5.5.dp.toPx(), 5.5.dp.toPx()),
            )
            // Cap border
            drawRoundRect(
              color = thumbBorder,
              topLeft = Offset(thumbLeft, thumbTop),
              size = Size(thumbW, thumbH),
              cornerRadius = CornerRadius(5.5.dp.toPx(), 5.5.dp.toPx()),
              style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.2.dp.toPx()),
            )
            // Glowing center indicator notch (Braun / Leica DNA)
            val slitW = 2.4.dp.toPx()
            val slitH = 9.dp.toPx()
            drawRoundRect(
              color = activeColor,
              topLeft = Offset(thumbLeft + (thumbW - slitW) / 2f, centerY - slitH / 2f),
              size = Size(slitW, slitH),
              cornerRadius = CornerRadius(1.2.dp.toPx(), 1.2.dp.toPx()),
            )
          }
        }
      }
    }
  }
}
