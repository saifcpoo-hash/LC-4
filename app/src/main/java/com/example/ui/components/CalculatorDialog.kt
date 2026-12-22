package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.theme.LocalLcColors
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

@Composable
fun CalculatorDialog(
  onDismiss: () -> Unit,
) {
  val lcColors = LocalLcColors.current
  val errorLabel = stringResource(R.string.calculator_error)
  val backspaceDescription = stringResource(R.string.calculator_backspace_description)

  var currentInput by rememberSaveable { mutableStateOf("0") }
  var storedOperand by rememberSaveable { mutableStateOf<String?>(null) }
  var pendingOperator by rememberSaveable { mutableStateOf<String?>(null) }
  var expressionLine by rememberSaveable { mutableStateOf("") }
  var resetOnNextDigit by rememberSaveable { mutableStateOf(false) }
  var hasError by rememberSaveable { mutableStateOf(false) }

  fun clearAll() {
    currentInput = "0"
    storedOperand = null
    pendingOperator = null
    expressionLine = ""
    resetOnNextDigit = false
    hasError = false
  }

  fun onDigit(digit: String) {
    if (hasError) {
      clearAll()
    }
    if (resetOnNextDigit) {
      currentInput = if (digit == "00" || digit == "0") "0" else digit
      resetOnNextDigit = false
      return
    }
    if (currentInput == "0") {
      currentInput = if (digit == "00" || digit == "0") "0" else digit
    } else if (currentInput.replace(".", "").length < 14) {
      val next = currentInput + digit
      currentInput =
        if (next.replace(".", "").length <= 14) next else currentInput
    }
  }

  fun onDecimalPoint() {
    if (hasError) {
      clearAll()
    }
    if (resetOnNextDigit) {
      currentInput = "0."
      resetOnNextDigit = false
      return
    }
    if (!currentInput.contains(".")) {
      currentInput += "."
    }
  }

  fun onBackspace() {
    if (hasError) {
      clearAll()
      return
    }
    if (resetOnNextDigit) {
      currentInput = "0"
      resetOnNextDigit = false
      return
    }
    currentInput =
      if (currentInput.length <= 1 || (currentInput.length == 2 && currentInput.startsWith("-"))) {
        "0"
      } else {
        currentInput.dropLast(1)
      }
  }

  fun evaluate(lhsRaw: String, op: String, rhsRaw: String): String? {
    val lhs = lhsRaw.toBigDecimalOrNull() ?: return null
    val rhs = rhsRaw.toBigDecimalOrNull() ?: return null
    val result =
      when (op) {
        "+" -> lhs.add(rhs)
        "-" -> lhs.subtract(rhs)
        "×" -> lhs.multiply(rhs)
        "÷" -> {
          if (rhs.compareTo(BigDecimal.ZERO) == 0) return null
          lhs.divide(rhs, MathContext.DECIMAL64)
        }
        else -> rhs
      }
    return normalizeBigDecimal(result)
  }

  fun onOperator(op: String) {
    if (hasError) {
      clearAll()
      return
    }
    if (storedOperand != null && pendingOperator != null && !resetOnNextDigit) {
      val computed = evaluate(storedOperand!!, pendingOperator!!, currentInput)
      if (computed == null) {
        hasError = true
        currentInput = errorLabel
        storedOperand = null
        pendingOperator = null
        expressionLine = ""
        resetOnNextDigit = true
        return
      }
      storedOperand = computed
      currentInput = computed
    } else {
      storedOperand = currentInput
    }
    pendingOperator = op
    expressionLine = "${formatCalcNumber(storedOperand!!)} $op"
    resetOnNextDigit = true
  }

  fun onPercent() {
    if (hasError) return
    val current = currentInput.toBigDecimalOrNull() ?: return
    val computed =
      if (storedOperand != null && (pendingOperator == "+" || pendingOperator == "-")) {
        val base = storedOperand!!.toBigDecimalOrNull() ?: BigDecimal.ZERO
        base.multiply(current).divide(BigDecimal(100), MathContext.DECIMAL64)
      } else {
        current.divide(BigDecimal(100), MathContext.DECIMAL64)
      }
    currentInput = normalizeBigDecimal(computed)
    resetOnNextDigit = true
  }

  fun onEquals() {
    if (hasError) return
    val lhs = storedOperand ?: return
    val op = pendingOperator ?: return
    val rhs = currentInput
    val computed = evaluate(lhs, op, rhs)
    if (computed == null) {
      hasError = true
      currentInput = errorLabel
      storedOperand = null
      pendingOperator = null
      expressionLine = ""
      resetOnNextDigit = true
      return
    }
    expressionLine = "${formatCalcNumber(lhs)} $op ${formatCalcNumber(rhs)} ="
    currentInput = computed
    storedOperand = null
    pendingOperator = null
    resetOnNextDigit = true
  }

  val formattedDisplay = if (hasError) errorLabel else formatCalcNumber(currentInput)
  val displayFontSize =
    when {
      formattedDisplay.length > 14 -> 24.sp
      formattedDisplay.length > 10 -> 30.sp
      else -> 36.sp
    }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier =
        Modifier.widthIn(max = 396.dp)
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 16.dp),
      shape = RoundedCornerShape(26.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, lcColors.cardBorder),
      shadowElevation = 22.dp,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = lcColors.softContainer,
              modifier = Modifier.size(34.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.Calculate,
                  contentDescription = null,
                  tint = lcColors.brandDeep,
                  modifier = Modifier.size(19.dp),
                )
              }
            }
            Text(
              text = stringResource(R.string.calculator_title),
              style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
              color = MaterialTheme.colorScheme.onSurface,
            )
          }

          Surface(
            shape = CircleShape,
            color = lcColors.subtleSurface,
            border = BorderStroke(1.dp, lcColors.cardBorder),
          ) {
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("close_calculator_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = stringResource(R.string.close_button),
                tint = lcColors.labelInk,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }

        // Display Panel
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = lcColors.subtleSurface,
          border = BorderStroke(1.dp, lcColors.cardBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
              Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = expressionLine.ifEmpty { " " },
                  style =
                    MaterialTheme.typography.bodySmall.copy(
                      fontWeight = FontWeight.SemiBold,
                      fontFeatureSettings = "tnum",
                    ),
                  color = lcColors.mutedInk,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  textAlign = TextAlign.End,
                  modifier = Modifier.fillMaxWidth(),
                )
                Text(
                  text = formattedDisplay,
                  style =
                    MaterialTheme.typography.headlineMedium.copy(
                      fontSize = displayFontSize,
                      fontWeight = FontWeight.ExtraBold,
                      fontFeatureSettings = "tnum",
                    ),
                  color = if (hasError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  textAlign = TextAlign.End,
                  modifier = Modifier.fillMaxWidth().testTag("calculator_display"),
                )
              }
            }
          }
        }

        // Keypad (strictly LTR mathematical arrangement)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              CalcKeyButton(
                label = "C",
                tone = CalcKeyTone.Action,
                onClick = ::clearAll,
                testTag = "calc_key_clear",
                modifier = Modifier.weight(1f),
              )
              CalcIconKeyButton(
                onClick = ::onBackspace,
                contentDescription = backspaceDescription,
                testTag = "calc_key_backspace",
                modifier = Modifier.weight(1f),
              ) { tint ->
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Backspace,
                  contentDescription = backspaceDescription,
                  tint = tint,
                  modifier = Modifier.size(20.dp),
                )
              }
              CalcKeyButton(
                label = "%",
                tone = CalcKeyTone.Action,
                onClick = ::onPercent,
                testTag = "calc_key_percent",
                modifier = Modifier.weight(1f),
              )
              CalcKeyButton(
                label = "÷",
                tone = CalcKeyTone.Operator,
                isActive = pendingOperator == "÷" && resetOnNextDigit,
                onClick = { onOperator("÷") },
                testTag = "calc_key_divide",
                modifier = Modifier.weight(1f),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              CalcKeyButton("7", onClick = { onDigit("7") }, modifier = Modifier.weight(1f))
              CalcKeyButton("8", onClick = { onDigit("8") }, modifier = Modifier.weight(1f))
              CalcKeyButton("9", onClick = { onDigit("9") }, modifier = Modifier.weight(1f))
              CalcKeyButton(
                label = "×",
                tone = CalcKeyTone.Operator,
                isActive = pendingOperator == "×" && resetOnNextDigit,
                onClick = { onOperator("×") },
                testTag = "calc_key_multiply",
                modifier = Modifier.weight(1f),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              CalcKeyButton("4", onClick = { onDigit("4") }, modifier = Modifier.weight(1f))
              CalcKeyButton("5", onClick = { onDigit("5") }, modifier = Modifier.weight(1f))
              CalcKeyButton("6", onClick = { onDigit("6") }, modifier = Modifier.weight(1f))
              CalcKeyButton(
                label = "-",
                tone = CalcKeyTone.Operator,
                isActive = pendingOperator == "-" && resetOnNextDigit,
                onClick = { onOperator("-") },
                testTag = "calc_key_minus",
                modifier = Modifier.weight(1f),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              CalcKeyButton("1", onClick = { onDigit("1") }, modifier = Modifier.weight(1f))
              CalcKeyButton("2", onClick = { onDigit("2") }, modifier = Modifier.weight(1f))
              CalcKeyButton("3", onClick = { onDigit("3") }, modifier = Modifier.weight(1f))
              CalcKeyButton(
                label = "+",
                tone = CalcKeyTone.Operator,
                isActive = pendingOperator == "+" && resetOnNextDigit,
                onClick = { onOperator("+") },
                testTag = "calc_key_plus",
                modifier = Modifier.weight(1f),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              CalcKeyButton("00", onClick = { onDigit("00") }, modifier = Modifier.weight(1f))
              CalcKeyButton("0", onClick = { onDigit("0") }, modifier = Modifier.weight(1f))
              CalcKeyButton(".", onClick = ::onDecimalPoint, modifier = Modifier.weight(1f))
              CalcKeyButton(
                label = "=",
                tone = CalcKeyTone.Equals,
                onClick = ::onEquals,
                testTag = "calc_key_equals",
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }
    }
  }
}

private enum class CalcKeyTone {
  Digit,
  Action,
  Operator,
  Equals,
}

@Composable
private fun CalcKeyButton(
  label: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  tone: CalcKeyTone = CalcKeyTone.Digit,
  isActive: Boolean = false,
  testTag: String? = null,
) {
  val lcColors = LocalLcColors.current
  val bg =
    when (tone) {
      CalcKeyTone.Equals -> lcColors.brandDeep
      CalcKeyTone.Operator -> if (isActive) lcColors.brand else lcColors.softContainer
      CalcKeyTone.Action -> lcColors.subtleSurface
      CalcKeyTone.Digit -> MaterialTheme.colorScheme.surface
    }
  val contentColor =
    when (tone) {
      CalcKeyTone.Equals -> Color.White
      CalcKeyTone.Operator -> if (isActive) Color.White else lcColors.brandDeep
      CalcKeyTone.Action -> if (label == "C") MaterialTheme.colorScheme.error else lcColors.labelInk
      CalcKeyTone.Digit -> MaterialTheme.colorScheme.onSurface
    }
  val borderColor =
    when (tone) {
      CalcKeyTone.Equals -> lcColors.brandDeep
      CalcKeyTone.Operator -> lcColors.brand.copy(alpha = 0.35f)
      else -> lcColors.cardBorder
    }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = bg,
    border = BorderStroke(1.dp, borderColor),
    shadowElevation = if (tone == CalcKeyTone.Digit) 1.dp else 0.dp,
    modifier =
      modifier
        .heightIn(min = 56.dp)
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = label,
        style =
          MaterialTheme.typography.titleMedium.copy(
            fontSize = if (tone == CalcKeyTone.Operator || tone == CalcKeyTone.Equals) 22.sp else 19.sp,
            fontWeight = FontWeight.Bold,
            fontFeatureSettings = "tnum",
          ),
        color = contentColor,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun CalcIconKeyButton(
  onClick: () -> Unit,
  contentDescription: String,
  testTag: String,
  modifier: Modifier = Modifier,
  iconContent: @Composable (Color) -> Unit,
) {
  val lcColors = LocalLcColors.current
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = lcColors.subtleSurface,
    border = BorderStroke(1.dp, lcColors.cardBorder),
    modifier =
      modifier
        .heightIn(min = 56.dp)
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .semantics { this.contentDescription = contentDescription }
        .testTag(testTag),
  ) {
    Box(contentAlignment = Alignment.Center) {
      iconContent(lcColors.labelInk)
    }
  }
}

private fun normalizeBigDecimal(value: BigDecimal): String {
  val stripped = value.stripTrailingZeros()
  val normalized = if (stripped.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else stripped
  val plain = normalized.toPlainString()
  return if (plain.length > 16) {
    normalized.round(MathContext(10, RoundingMode.HALF_UP)).stripTrailingZeros().toPlainString()
  } else {
    plain
  }
}

private fun formatCalcNumber(raw: String): String {
  if (raw.isEmpty()) return "0"
  val isNegative = raw.startsWith("-")
  val unsigned = if (isNegative) raw.substring(1) else raw
  val dotIndex = unsigned.indexOf('.')
  val intPart = if (dotIndex >= 0) unsigned.substring(0, dotIndex) else unsigned
  val fracPart = if (dotIndex >= 0) unsigned.substring(dotIndex) else ""
  val intVal = intPart.toBigIntegerOrNull()
  val formattedInt =
    if (intVal != null) {
      val symbols = DecimalFormatSymbols(Locale.US)
      DecimalFormat("#,###", symbols).format(intVal)
    } else {
      intPart
    }
  return (if (isNegative) "-" else "") + formattedInt + fracPart
}
