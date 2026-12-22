package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.LoanCalculatorUiState
import com.example.ui.theme.ChronoAmberLed
import com.example.ui.theme.ChronoFeeLed
import com.example.ui.theme.ChronoLedgerLight
import com.example.ui.theme.ChronoMonolithTopLight
import com.example.ui.theme.LcPalettes
import com.example.ui.theme.LocalLcColors

@Composable
fun SettingsDialog(
  uiState: LoanCalculatorUiState,
  onSelectColor: (Int) -> Unit,
  onSelectDarkMode: (Boolean) -> Unit,
  onSelectDesignStyle: (Int) -> Unit,
  onToggleShakeToReset: (Boolean) -> Unit,
  onToggleVolumeDuration: (Boolean) -> Unit,
  onSave: () -> Unit,
  onDismiss: () -> Unit,
) {
  val lcColors = LocalLcColors.current

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier =
        Modifier.widthIn(max = 460.dp)
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 20.dp),
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, lcColors.cardBorder),
      shadowElevation = 20.dp,
    ) {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Box(
                modifier = Modifier.size(10.dp).clip(CircleShape).background(lcColors.brandAccent),
              )
              Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
            Text(
              text = stringResource(R.string.settings_saved_hint),
              style = MaterialTheme.typography.labelSmall,
              color = lcColors.mutedInk,
            )
          }
          Surface(
            shape = CircleShape,
            color = lcColors.subtleSurface,
            border = BorderStroke(1.dp, lcColors.cardBorder),
          ) {
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("close_settings_button"),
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

        // Dedicated Themes & Designs Card (all 5 saved designs)
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = lcColors.subtleSurface.copy(alpha = 0.72f),
          border = BorderStroke(1.dp, lcColors.cardBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = stringResource(R.string.settings_themes_card_title),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = lcColors.labelInk,
            )
            DesignStyleSelectorGrid(
              selectedIndex = uiState.designIndex,
              onSelect = onSelectDesignStyle,
            )
          }
        }

        // Colors & Light/Dark Mode Card
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = lcColors.subtleSurface.copy(alpha = 0.72f),
          border = BorderStroke(1.dp, lcColors.cardBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = stringResource(R.string.settings_colors_card_title),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = lcColors.labelInk,
            )

            Column(
              modifier = Modifier.fillMaxWidth(),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              LcPalettes.chunked(4).forEach { rowPalettes ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  rowPalettes.forEach { palette ->
                    val isSelected = palette.index == uiState.colorIndex
                    val label = stringResource(palette.nameRes)
                    Surface(
                      shape = RoundedCornerShape(14.dp),
                      color = if (isSelected) lcColors.softContainer else MaterialTheme.colorScheme.surface,
                      border =
                        BorderStroke(
                          width = if (isSelected) 2.dp else 1.dp,
                          color = if (isSelected) lcColors.brand else lcColors.fieldBorder.copy(alpha = 0.7f),
                        ),
                      modifier =
                        Modifier.weight(1f)
                          .heightIn(min = 76.dp)
                          .clip(RoundedCornerShape(14.dp))
                          .clickable { onSelectColor(palette.index) }
                          .testTag("theme_color_${palette.index}"),
                    ) {
                      Column(
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                      ) {
                        Box(
                          modifier =
                            Modifier.fillMaxWidth()
                              .height(32.dp)
                              .clip(RoundedCornerShape(9.dp))
                              .background(
                                Brush.linearGradient(listOf(palette.deep, palette.main)),
                              )
                              .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(9.dp))
                              .padding(horizontal = 5.dp),
                        ) {
                          Box(
                            modifier =
                              Modifier.align(Alignment.CenterStart)
                                .size(width = 12.dp, height = 3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color.White.copy(alpha = 0.85f)),
                          )
                          Box(
                            modifier =
                              Modifier.align(Alignment.CenterEnd)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(palette.deep.copy(alpha = 0.65f))
                                .border(
                                  width = 1.5.dp,
                                  color = if (isSelected) Color.White else Color.White.copy(alpha = 0.72f),
                                  shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                          ) {
                            if (isSelected) {
                              Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = label,
                                tint = Color.White,
                                modifier = Modifier.size(11.dp),
                              )
                            } else {
                              Box(
                                modifier = Modifier.size(5.dp).clip(CircleShape).background(palette.accent),
                              )
                            }
                          }
                        }

                        Text(
                          text = label,
                          style = MaterialTheme.typography.bodySmall,
                          fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                          color =
                            if (isSelected) lcColors.onSoftContainer
                            else MaterialTheme.colorScheme.onSurface,
                          maxLines = 1,
                          overflow = TextOverflow.Ellipsis,
                        )
                      }
                    }
                  }
                }
              }
            }

            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, lcColors.cardBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                ThemeModeOptionButton(
                  label = stringResource(R.string.theme_mode_light),
                  isSelected = !uiState.isDarkMode,
                  icon = if (!uiState.isDarkMode) Icons.Rounded.LightMode else Icons.Outlined.LightMode,
                  onClick = { onSelectDarkMode(false) },
                  testTag = "theme_mode_light",
                  modifier = Modifier.weight(1f),
                )
                ThemeModeOptionButton(
                  label = stringResource(R.string.theme_mode_dark),
                  isSelected = uiState.isDarkMode,
                  icon = if (uiState.isDarkMode) Icons.Rounded.DarkMode else Icons.Outlined.DarkMode,
                  onClick = { onSelectDarkMode(true) },
                  testTag = "theme_mode_dark",
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }

        // Controls Card: Shake to Reset & Volume Buttons Duration
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = lcColors.subtleSurface.copy(alpha = 0.72f),
          border = BorderStroke(1.dp, lcColors.cardBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = stringResource(R.string.settings_controls_card_title),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
              color = lcColors.labelInk,
            )

            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, lcColors.cardBorder),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.fillMaxWidth()) {
                SettingsToggleRow(
                  title = stringResource(R.string.settings_shake_reset_title),
                  subtitle = stringResource(R.string.settings_shake_reset_subtitle),
                  icon = Icons.Rounded.Vibration,
                  checked = uiState.shakeToResetEnabled,
                  onCheckedChange = onToggleShakeToReset,
                  testTag = "switch_shake_reset",
                )
                HorizontalDivider(
                  color = lcColors.cardBorder.copy(alpha = 0.7f),
                  modifier = Modifier.padding(horizontal = 12.dp),
                )
                SettingsToggleRow(
                  title = stringResource(R.string.settings_volume_duration_title),
                  subtitle = stringResource(R.string.settings_volume_duration_subtitle),
                  icon = Icons.AutoMirrored.Rounded.VolumeUp,
                  checked = uiState.volumeDurationEnabled,
                  onCheckedChange = onToggleVolumeDuration,
                  testTag = "switch_volume_duration",
                )
              }
            }
          }
        }

        // About Card: Designed by C.A Saif Ali Hussein & L.C V3.0 2026
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = lcColors.subtleSurface.copy(alpha = 0.72f),
          border = BorderStroke(1.dp, lcColors.cardBorder),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {

            Text(
              text = stringResource(R.string.about_designer),
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = stringResource(R.string.about_version),
              style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
              color = lcColors.brand,
            )
          }
        }

        Button(
          onClick = onSave,
          shape = RoundedCornerShape(16.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = lcColors.brandDeep,
              contentColor = Color.White,
            ),
          modifier =
            Modifier.fillMaxWidth()
              .heightIn(min = 52.dp)
              .testTag("save_settings_button"),
        ) {
          Text(
            text = stringResource(R.string.save_button),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
private fun SettingsToggleRow(
  title: String,
  subtitle: String,
  icon: ImageVector,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  val lcColors = LocalLcColors.current
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .heightIn(min = 60.dp)
        .clickable { onCheckedChange(!checked) }
        .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(10.dp),
      color = if (checked) lcColors.softContainer else lcColors.subtleSurface,
      modifier = Modifier.size(36.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = if (checked) lcColors.brandDeep else lcColors.mutedInk,
          modifier = Modifier.size(19.dp),
        )
      }
    }

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
        color = lcColors.mutedInk,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }

    Switch(
      checked = checked,
      onCheckedChange = onCheckedChange,
      colors =
        SwitchDefaults.colors(
          checkedThumbColor = Color.White,
          checkedTrackColor = lcColors.brandDeep,
          uncheckedThumbColor = lcColors.mutedInk,
          uncheckedTrackColor = lcColors.subtleSurface,
          uncheckedBorderColor = lcColors.fieldBorder,
        ),
      modifier = Modifier.testTag(testTag),
    )
  }
}

@Composable
private fun ThemeModeOptionButton(
  label: String,
  isSelected: Boolean,
  icon: ImageVector,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val lcColors = LocalLcColors.current
  val containerColor by
    animateColorAsState(
      targetValue = if (isSelected) lcColors.softContainer else Color.Transparent,
      label = "modeSegmentBg",
    )

  Surface(
    shape = RoundedCornerShape(10.dp),
    color = containerColor,
    border = if (isSelected) BorderStroke(1.dp, lcColors.brand.copy(alpha = 0.4f)) else null,
    modifier =
      modifier
        .heightIn(min = 48.dp)
        .clip(RoundedCornerShape(10.dp))
        .clickable(onClick = onClick)
        .testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = if (isSelected) lcColors.onSoftContainer else lcColors.mutedInk,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
        color = if (isSelected) lcColors.onSoftContainer else lcColors.mutedInk,
        maxLines = 1,
      )
    }
  }
}

private data class DesignOptionSpec(
  val index: Int,
  val labelRes: Int,
)

@Composable
private fun DesignStyleSelectorGrid(
  selectedIndex: Int,
  onSelect: (Int) -> Unit,
) {
  val lcColors = LocalLcColors.current
  val options =
    listOf(
      DesignOptionSpec(0, R.string.design_style_ticket),
      DesignOptionSpec(4, R.string.design_style_pure_silver),
      DesignOptionSpec(2, R.string.design_style_radial),
      DesignOptionSpec(1, R.string.design_style_hybrid),
      DesignOptionSpec(3, R.string.design_style_gradient_details),
    )

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    options.chunked(2).forEach { rowOptions ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        rowOptions.forEach { option ->
          val isSelected = selectedIndex == option.index
          val label = stringResource(option.labelRes)
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (isSelected) lcColors.softContainer else MaterialTheme.colorScheme.surface,
            border =
              BorderStroke(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) lcColors.brand else lcColors.fieldBorder.copy(alpha = 0.7f),
              ),
            modifier =
              Modifier.weight(1f)
                .heightIn(min = 56.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable { onSelect(option.index) }
                .testTag("design_style_${option.index}"),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(9.dp),
            ) {
              DesignMiniPreview(styleIndex = option.index, isSelected = isSelected)
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
              ) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  color =
                    if (isSelected) lcColors.onSoftContainer
                    else MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                if (isSelected) {
                  Text(
                    text = stringResource(R.string.settings_active_badge),
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontSize = 10.sp,
                      fontWeight = FontWeight.Bold,
                    ),
                    color = lcColors.brand,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DesignMiniPreview(styleIndex: Int, isSelected: Boolean) {
  val lcColors = LocalLcColors.current
  val primary = if (isSelected) lcColors.brandDeep else lcColors.brand
  val accent = lcColors.brandAccent
  val paper = MaterialTheme.colorScheme.surface

  Box(
    modifier =
      Modifier.size(width = 42.dp, height = 34.dp)
        .clip(RoundedCornerShape(8.dp))
        .background(paper)
        .border(1.dp, lcColors.cardBorder, RoundedCornerShape(8.dp)),
    contentAlignment = Alignment.Center,
  ) {
    when (styleIndex) {
      0 -> {
        Column(modifier = Modifier.size(width = 42.dp, height = 34.dp)) {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(17.dp)
                .background(Brush.linearGradient(listOf(primary, lcColors.brand))),
          )
          Box(
            modifier = Modifier.fillMaxWidth().height(17.dp).padding(horizontal = 5.dp),
            contentAlignment = Alignment.Center,
          ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
              Box(modifier = Modifier.weight(0.65f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(primary))
              Box(modifier = Modifier.weight(0.2f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFFB87D4B)))
              Box(modifier = Modifier.weight(0.15f).height(4.dp).clip(RoundedCornerShape(2.dp)).background(accent))
            }
          }
        }
      }
      1 -> {
        Box(
          modifier =
            Modifier.size(width = 42.dp, height = 34.dp)
              .background(Brush.linearGradient(listOf(primary, lcColors.brand)))
              .padding(horizontal = 4.dp),
        ) {
          Column(
            modifier = Modifier.align(Alignment.CenterStart),
            verticalArrangement = Arrangement.spacedBy(2.5.dp),
          ) {
            Box(modifier = Modifier.size(width = 13.dp, height = 3.dp).clip(RoundedCornerShape(1.dp)).background(Color.White))
            Box(modifier = Modifier.size(width = 9.dp, height = 2.dp).clip(RoundedCornerShape(1.dp)).background(accent))
          }
          Box(
            modifier =
              Modifier.align(Alignment.CenterEnd)
                .size(14.dp)
                .clip(CircleShape)
                .border(2.dp, Color.White, CircleShape),
          )
        }
      }
      2 -> {
        Canvas(modifier = Modifier.size(26.dp)) {
          val stroke = 3.dp.toPx()
          val pad = stroke / 2f
          val sz = Size(size.width - pad * 2f, size.height - pad * 2f)
          drawArc(
            color = accent.copy(alpha = 0.35f),
            startAngle = 135f,
            sweepAngle = 270f,
            useCenter = false,
            topLeft = Offset(pad, pad),
            size = sz,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
          )
          drawArc(
            color = primary,
            startAngle = 135f,
            sweepAngle = 205f,
            useCenter = false,
            topLeft = Offset(pad, pad),
            size = sz,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
          )
        }
      }
      4 -> {
        // Chrono Instrument Console mini-preview: dark monolith + LED strip + accent ribbon + fader deck
        Column(
          modifier =
            Modifier.size(width = 42.dp, height = 34.dp)
              .background(Color(0xFFECEFF3))
              .padding(3.dp),
          verticalArrangement = Arrangement.spacedBy(2.5.dp),
        ) {
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(3.5.dp))
                .background(ChronoMonolithTopLight)
                .padding(horizontal = 3.dp, vertical = 2.5.dp),
            verticalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(1.5.dp),
            ) {
              Box(modifier = Modifier.weight(0.55f).height(2.dp).clip(RoundedCornerShape(1.dp)).background(accent))
              Box(modifier = Modifier.weight(0.22f).height(2.dp).clip(RoundedCornerShape(1.dp)).background(ChronoAmberLed))
              Box(modifier = Modifier.weight(0.23f).height(2.dp).clip(RoundedCornerShape(1.dp)).background(ChronoFeeLed))
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Box(modifier = Modifier.size(width = 14.dp, height = 3.dp).clip(RoundedCornerShape(1.dp)).background(Color.White))
              Box(
                modifier =
                  Modifier.size(width = 7.dp, height = 4.dp)
                    .clip(RoundedCornerShape(1.5.dp))
                    .border(0.7.dp, accent, RoundedCornerShape(1.5.dp)),
              )
            }
          }
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(5.5.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Brush.horizontalGradient(listOf(primary, lcColors.brand))),
          )
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(2.5.dp))
                .background(ChronoLedgerLight)
                .padding(horizontal = 2.5.dp),
            contentAlignment = Alignment.Center,
          ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
              Box(modifier = Modifier.weight(1f).height(2.dp).clip(RoundedCornerShape(1.dp)).background(ChronoAmberLed))
              Box(modifier = Modifier.weight(1f).height(2.dp).clip(RoundedCornerShape(1.dp)).background(primary))
            }
          }
        }
      }
      else -> {
        // Gradient details card with translucent stacked rows
        Box(
          modifier =
            Modifier.size(width = 42.dp, height = 34.dp)
              .background(Brush.linearGradient(listOf(primary, lcColors.brand)))
              .padding(horizontal = 4.dp, vertical = 4.dp),
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .height(8.dp)
                  .clip(RoundedCornerShape(3.dp))
                  .background(Color.White.copy(alpha = 0.24f)),
            )
            Column(
              modifier =
                Modifier.fillMaxWidth()
                  .clip(RoundedCornerShape(3.dp))
                  .background(Color.White.copy(alpha = 0.14f))
                  .padding(horizontal = 3.dp, vertical = 2.5.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Box(modifier = Modifier.fillMaxWidth().height(2.dp).clip(RoundedCornerShape(1.dp)).background(Color.White.copy(alpha = 0.75f)))
              Box(modifier = Modifier.fillMaxWidth(0.8f).height(2.dp).clip(RoundedCornerShape(1.dp)).background(Color.White.copy(alpha = 0.65f)))
              Box(modifier = Modifier.fillMaxWidth(0.65f).height(2.dp).clip(RoundedCornerShape(1.dp)).background(Color.White.copy(alpha = 0.8f)))
            }
          }
        }
      }
    }
  }
}
