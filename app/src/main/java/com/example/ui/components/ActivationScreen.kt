package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalLcColors

@Composable
fun ActivationScreen(
  isSetupMode: Boolean,
  passcodeInput: String,
  confirmPasscodeInput: String,
  errorMessage: String?,
  isSubmitting: Boolean,
  onPasscodeChanged: (String) -> Unit,
  onConfirmPasscodeChanged: (String) -> Unit,
  onSubmit: () -> Unit,
) {
  val lcColors = LocalLcColors.current
  val focusManager = LocalFocusManager.current
  var showPassword by remember { mutableStateOf(false) }

  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
          .drawBehind {
            drawCircle(
              brush =
                Brush.radialGradient(
                  colors =
                    listOf(
                      lcColors.brand.copy(alpha = if (lcColors.isDark) 0.22f else 0.12f),
                      Color.Transparent,
                    ),
                  center = Offset(size.width * 0.5f, size.height * 0.12f),
                  radius = size.width * 0.9f,
                ),
              center = Offset(size.width * 0.5f, size.height * 0.12f),
              radius = size.width * 0.9f,
            )
          },
    ) {
      Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Surface(
              shape = RoundedCornerShape(100),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, lcColors.cardBorder),
              shadowElevation = 2.dp,
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Surface(
                  shape = CircleShape,
                  color = lcColors.brand,
                  modifier = Modifier.size(26.dp),
                ) {
                  Box(contentAlignment = Alignment.Center) {
                    Icon(
                      imageVector = Icons.Rounded.AccountBalanceWallet,
                      contentDescription = null,
                      tint = Color.White,
                      modifier = Modifier.size(14.dp),
                    )
                  }
                }
                Text(
                  text = stringResource(R.string.brand_title),
                  style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 0.8.sp),
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        },
      ) { innerPadding ->
        Column(
          modifier =
            Modifier.fillMaxSize()
              .padding(innerPadding)
              .verticalScroll(rememberScrollState())
              .imePadding()
              .navigationBarsPadding()
              .padding(horizontal = 16.dp, vertical = 24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          val shadowTint =
            if (lcColors.isDark) Color.Black.copy(alpha = 0.40f)
            else Color(0xFF0F172A).copy(alpha = 0.08f)
          Surface(
            modifier =
              Modifier.widthIn(max = 460.dp)
                .fillMaxWidth()
                .shadow(
                  elevation = 10.dp,
                  shape = RoundedCornerShape(28.dp),
                  ambientColor = shadowTint,
                  spotColor = shadowTint,
                ),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, lcColors.cardBorder),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(22.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Box(
                modifier =
                  Modifier.size(64.dp)
                    .clip(CircleShape)
                    .background(
                      Brush.linearGradient(listOf(lcColors.brandDeep, lcColors.brand)),
                    ),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Lock,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(28.dp),
                )
              }

              Spacer(modifier = Modifier.height(16.dp))

              Text(
                text =
                  stringResource(
                    if (isSetupMode) R.string.activation_setup_title else R.string.activation_title,
                  ),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
              )

              Spacer(modifier = Modifier.height(6.dp))

              Text(
                text =
                  stringResource(
                    if (isSetupMode) R.string.activation_setup_subtitle
                    else R.string.activation_subtitle,
                  ),
                style = MaterialTheme.typography.bodyMedium,
                color = lcColors.mutedInk,
                textAlign = TextAlign.Center,
              )

              Spacer(modifier = Modifier.height(20.dp))

              PasscodeField(
                label = stringResource(R.string.activation_password_label),
                placeholder = stringResource(R.string.activation_password_placeholder),
                value = passcodeInput,
                onValueChange = onPasscodeChanged,
                showPassword = showPassword,
                onToggleVisibility = { showPassword = !showPassword },
                imeAction = if (isSetupMode) ImeAction.Next else ImeAction.Done,
                onImeAction = {
                  if (isSetupMode) {
                    focusManager.moveFocus(FocusDirection.Down)
                  } else {
                    focusManager.clearFocus()
                    onSubmit()
                  }
                },
                testTag = "activation_password_input",
              )

              if (isSetupMode) {
                Spacer(modifier = Modifier.height(14.dp))
                PasscodeField(
                  label = stringResource(R.string.activation_setup_confirm_label),
                  placeholder = stringResource(R.string.activation_password_placeholder),
                  value = confirmPasscodeInput,
                  onValueChange = onConfirmPasscodeChanged,
                  showPassword = showPassword,
                  onToggleVisibility = { showPassword = !showPassword },
                  imeAction = ImeAction.Done,
                  onImeAction = {
                    focusManager.clearFocus()
                    onSubmit()
                  },
                  testTag = "activation_confirm_input",
                )
              }

              AnimatedVisibility(
                visible = errorMessage != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
              ) {
                Surface(
                  modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                  shape = RoundedCornerShape(14.dp),
                  color = MaterialTheme.colorScheme.error.copy(alpha = 0.12f),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.ErrorOutline,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.error,
                      modifier = Modifier.size(20.dp),
                    )
                    Text(
                      text = errorMessage.orEmpty(),
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.error,
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(20.dp))

              Button(
                onClick = {
                  focusManager.clearFocus()
                  onSubmit()
                },
                enabled = !isSubmitting,
                shape = RoundedCornerShape(100),
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = lcColors.brand,
                    contentColor = Color.White,
                  ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                modifier =
                  Modifier.fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("activation_submit_button"),
              ) {
                Text(
                  text =
                    stringResource(
                      if (isSetupMode) R.string.activation_setup_button
                      else R.string.activation_button,
                    ),
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PasscodeField(
  label: String,
  placeholder: String,
  value: String,
  onValueChange: (String) -> Unit,
  showPassword: Boolean,
  onToggleVisibility: () -> Unit,
  imeAction: ImeAction,
  onImeAction: () -> Unit,
  testTag: String,
) {
  val lcColors = LocalLcColors.current
  var isFocused by remember { mutableStateOf(false) }

  Column(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = lcColors.labelInk,
      modifier = Modifier.padding(bottom = 8.dp),
    )

    val borderColor by
      animateColorAsState(
        targetValue = if (isFocused) lcColors.brand else lcColors.cardBorder,
        label = "passcodeBorder",
      )
    val outerRing by
      animateColorAsState(
        targetValue = if (isFocused) lcColors.softContainer else Color.Transparent,
        label = "passcodeRing",
      )

    Row(
      modifier =
        Modifier.fillMaxWidth()
          .border(3.dp, outerRing, RoundedCornerShape(19.dp))
          .padding(1.dp)
          .height(54.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(lcColors.subtleSurface)
          .border(1.dp, borderColor, RoundedCornerShape(16.dp))
          .padding(start = 14.dp, end = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
          modifier = Modifier.weight(1f),
          contentAlignment = Alignment.CenterEnd,
        ) {
          if (value.isEmpty()) {
            Text(
              text = placeholder,
              style = MaterialTheme.typography.bodyMedium,
              color = lcColors.mutedInk,
              textAlign = TextAlign.End,
              maxLines = 1,
              modifier = Modifier.fillMaxWidth(),
            )
          }
          BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            visualTransformation =
              if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            textStyle =
              MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                fontFeatureSettings = "tnum",
              ),
            cursorBrush = SolidColor(lcColors.brand),
            keyboardOptions =
              KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = imeAction,
              ),
            keyboardActions =
              KeyboardActions(
                onNext = { onImeAction() },
                onDone = { onImeAction() },
              ),
            modifier =
              Modifier.fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused }
                .semantics { contentDescription = label }
                .testTag(testTag),
          )
        }
      }

      IconButton(
        onClick = onToggleVisibility,
        modifier = Modifier.testTag("${testTag}_visibility"),
      ) {
        Icon(
          imageVector =
            if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
          contentDescription =
            stringResource(
              if (showPassword) R.string.activation_hide_password
              else R.string.activation_show_password,
            ),
          tint = lcColors.mutedInk,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}
