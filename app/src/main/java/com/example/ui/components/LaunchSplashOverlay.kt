package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SplashBgColor = Color(0xFFF2F4F8)
private val SplashCapColor = Color(0xFF2B3038)
private val SplashTailColor = Color(0xFF565D68)

@Composable
fun LaunchSplashOverlay(
  onSplashFinished: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val logoAlpha = remember { Animatable(0f) }
  val logoScale = remember { Animatable(0.86f) }
  val capsAlpha = remember { Animatable(0f) }
  var expandWordmark by remember { mutableStateOf(false) }

  val wordGap by
    animateDpAsState(
      targetValue = if (expandWordmark) 7.dp else 1.dp,
      animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
      label = "splashWordGap",
    )

  LaunchedEffect(Unit) {
    // 1. Fast fade + subtle scale in of the floating logo & capital letters "LC"
    val logoAnim = launch {
      logoAlpha.animateTo(1f, animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing))
    }
    val scaleAnim = launch {
      logoScale.animateTo(1f, animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing))
    }
    val capsAnim = launch {
      delay(90)
      capsAlpha.animateTo(1f, animationSpec = tween(durationMillis = 230, easing = FastOutSlowInEasing))
    }
    logoAnim.join()
    scaleAnim.join()
    capsAnim.join()

    // 2. Reveal "oan" out from L and "alculator" out from C side-by-side
    delay(80)
    expandWordmark = true

    // 3. Complete the 1.5s launch hold before crossfading into the app
    delay(1100)
    onSplashFinished()
  }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(SplashBgColor)
        .testTag("launch_splash_overlay"),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Image(
        painter = painterResource(id = R.drawable.lc_launcher_icon),
        contentDescription = stringResource(R.string.app_name),
        contentScale = ContentScale.Fit,
        modifier =
          Modifier.size(116.dp)
            .scale(logoScale.value)
            .alpha(logoAlpha.value),
      )

      Spacer(modifier = Modifier.height(14.dp))

      // Strictly LTR so "L" + "oan" and "C" + "alculator" read "Loan Calculator" cleanly
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
          verticalAlignment = Alignment.Bottom,
          horizontalArrangement = Arrangement.Center,
          modifier = Modifier.alpha(capsAlpha.value),
        ) {
          Text(
            text = "L",
            style =
              MaterialTheme.typography.headlineMedium.copy(
                fontSize = 27.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.2).sp,
              ),
            color = SplashCapColor,
          )
          AnimatedVisibility(
            visible = expandWordmark,
            enter =
              expandHorizontally(
                expandFrom = Alignment.Start,
                animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
              ) +
                fadeIn(
                  animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
                ),
          ) {
            Text(
              text = "oan",
              style =
                MaterialTheme.typography.headlineMedium.copy(
                  fontSize = 24.sp,
                  fontWeight = FontWeight.SemiBold,
                  letterSpacing = 0.sp,
                ),
              color = SplashTailColor,
              maxLines = 1,
            )
          }

          Spacer(modifier = Modifier.width(wordGap))

          Text(
            text = "C",
            style =
              MaterialTheme.typography.headlineMedium.copy(
                fontSize = 27.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.2).sp,
              ),
            color = SplashCapColor,
          )
          AnimatedVisibility(
            visible = expandWordmark,
            enter =
              expandHorizontally(
                expandFrom = Alignment.Start,
                animationSpec = tween(durationMillis = 540, delayMillis = 60, easing = FastOutSlowInEasing),
              ) +
                fadeIn(
                  animationSpec = tween(durationMillis = 380, delayMillis = 60, easing = FastOutSlowInEasing),
                ),
          ) {
            Text(
              text = "alculator",
              style =
                MaterialTheme.typography.headlineMedium.copy(
                  fontSize = 24.sp,
                  fontWeight = FontWeight.SemiBold,
                  letterSpacing = 0.sp,
                ),
              color = SplashTailColor,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}
