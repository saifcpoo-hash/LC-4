package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.LoanRates
import com.example.ui.theme.DEFAULT_COLOR_INDEX
import com.example.ui.theme.LcPalettes
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.loanDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "lc_loan_preferences")

data class LcPreferences(
  val rates: LoanRates = LoanRates.Default,
  val colorIndex: Int = DEFAULT_COLOR_INDEX,
  val isDarkMode: Boolean = false,
  val designIndex: Int = DEFAULT_DESIGN_INDEX,
  val shakeToResetEnabled: Boolean = true,
  val volumeDurationEnabled: Boolean = true,
)

const val DEFAULT_DESIGN_INDEX = 0
const val DESIGN_STYLE_COUNT = 5

fun defaultColorForDesign(designIndex: Int): Int =
  when (designIndex) {
    0 -> 3 // رقمي -> أسود
    1 -> 0 // هجين -> أردوازي
    2 -> 2 // ذكي -> جرافيت
    3 -> 0 // كلاسيكي -> أردوازي
    4 -> 1 // عصري -> اخضر
    else -> DEFAULT_COLOR_INDEX
  }

class LoanPreferencesRepository(private val context: Context) {

  private object Keys {
    val FS_RATE = doublePreferencesKey("fs_rate")
    val TRAINING_RATE = doublePreferencesKey("training_rate")
    val COMMISSION_RATE = doublePreferencesKey("commission_rate")
    val COLOR_INDEX = intPreferencesKey("color_index")
    val COLOR_INDEX_SCHEMA = intPreferencesKey("color_index_schema")
    val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
    val DESIGN_INDEX = intPreferencesKey("design_index")
    val DESIGN_INDEX_SCHEMA = intPreferencesKey("design_index_schema")
    val PREF_VERSION = intPreferencesKey("pref_version")
    val SHAKE_TO_RESET = booleanPreferencesKey("shake_to_reset")
    val VOLUME_DURATION = booleanPreferencesKey("volume_duration")
  }

  private fun migrateLegacyDesignIndex(rawDesign: Int): Int =
    when (rawDesign) {
      0, 1, 2 -> rawDesign
      5 -> 3
      else -> DEFAULT_DESIGN_INDEX
    }

  private fun migrateLegacyColorIndex(rawColor: Int): Int =
    when (rawColor) {
      0, 1 -> rawColor
      3 -> 2
      4 -> 3
      else -> DEFAULT_COLOR_INDEX
    }

  val preferencesFlow: Flow<LcPreferences> =
    context.loanDataStore.data
      .catch { exception ->
        if (exception is IOException) {
          emit(emptyPreferences())
        } else {
          throw exception
        }
      }
      .map { prefs ->
        val fs =
          prefs[Keys.FS_RATE]?.takeIf { it.isFinite() && it >= 0.0 } ?: LoanRates.Default.fs
        val training =
          prefs[Keys.TRAINING_RATE]?.takeIf { it.isFinite() && it >= 0.0 }
            ?: LoanRates.Default.training
        val commission =
          prefs[Keys.COMMISSION_RATE]?.takeIf { it.isFinite() && it >= 0.0 }
            ?: LoanRates.Default.commission
        val prefVersion = prefs[Keys.PREF_VERSION] ?: 0
        val rawColor = prefs[Keys.COLOR_INDEX] ?: DEFAULT_COLOR_INDEX
        val colorSchema = prefs[Keys.COLOR_INDEX_SCHEMA] ?: 1
        val safeColor =
          if (prefVersion < CURRENT_PREF_VERSION) {
            DEFAULT_COLOR_INDEX
          } else if (colorSchema < CURRENT_COLOR_SCHEMA) {
            migrateLegacyColorIndex(rawColor)
          } else {
            if (rawColor in LcPalettes.indices) rawColor else DEFAULT_COLOR_INDEX
          }
        val isDark =
          if (prefVersion < CURRENT_PREF_VERSION) false else (prefs[Keys.IS_DARK_MODE] ?: false)
        val rawDesign = prefs[Keys.DESIGN_INDEX] ?: DEFAULT_DESIGN_INDEX
        val designSchema = prefs[Keys.DESIGN_INDEX_SCHEMA] ?: 1
        val safeDesign =
          if (prefVersion < CURRENT_PREF_VERSION) {
            DEFAULT_DESIGN_INDEX
          } else if (designSchema < CURRENT_DESIGN_SCHEMA) {
            migrateLegacyDesignIndex(rawDesign)
          } else {
            if (rawDesign in 0 until DESIGN_STYLE_COUNT) rawDesign else DEFAULT_DESIGN_INDEX
          }
        LcPreferences(
          rates = LoanRates(fs = fs, training = training, commission = commission),
          colorIndex = safeColor,
          isDarkMode = isDark,
          designIndex = safeDesign,
          shakeToResetEnabled = prefs[Keys.SHAKE_TO_RESET] ?: true,
          volumeDurationEnabled = prefs[Keys.VOLUME_DURATION] ?: true,
        )
      }

  suspend fun saveRates(rates: LoanRates) {
    context.loanDataStore.edit { prefs ->
      prefs[Keys.FS_RATE] = rates.fs
      prefs[Keys.TRAINING_RATE] = rates.training
      prefs[Keys.COMMISSION_RATE] = rates.commission
    }
  }

  suspend fun saveColorIndex(colorIndex: Int) {
    val safeColor = if (colorIndex in LcPalettes.indices) colorIndex else DEFAULT_COLOR_INDEX
    context.loanDataStore.edit { prefs ->
      prefs[Keys.COLOR_INDEX] = safeColor
      prefs[Keys.COLOR_INDEX_SCHEMA] = CURRENT_COLOR_SCHEMA
      prefs[Keys.PREF_VERSION] = CURRENT_PREF_VERSION
    }
  }

  suspend fun saveDarkMode(isDarkMode: Boolean) {
    context.loanDataStore.edit { prefs ->
      prefs[Keys.IS_DARK_MODE] = isDarkMode
      prefs[Keys.PREF_VERSION] = CURRENT_PREF_VERSION
    }
  }

  suspend fun saveDesignIndex(designIndex: Int) {
    val safeDesign = if (designIndex in 0 until DESIGN_STYLE_COUNT) designIndex else DEFAULT_DESIGN_INDEX
    context.loanDataStore.edit { prefs ->
      prefs[Keys.DESIGN_INDEX] = safeDesign
      prefs[Keys.DESIGN_INDEX_SCHEMA] = CURRENT_DESIGN_SCHEMA
      prefs[Keys.PREF_VERSION] = CURRENT_PREF_VERSION
    }
  }

  suspend fun saveDesignAndColor(designIndex: Int, colorIndex: Int) {
    val safeDesign = if (designIndex in 0 until DESIGN_STYLE_COUNT) designIndex else DEFAULT_DESIGN_INDEX
    val safeColor = if (colorIndex in LcPalettes.indices) colorIndex else DEFAULT_COLOR_INDEX
    context.loanDataStore.edit { prefs ->
      prefs[Keys.DESIGN_INDEX] = safeDesign
      prefs[Keys.DESIGN_INDEX_SCHEMA] = CURRENT_DESIGN_SCHEMA
      prefs[Keys.COLOR_INDEX] = safeColor
      prefs[Keys.COLOR_INDEX_SCHEMA] = CURRENT_COLOR_SCHEMA
      prefs[Keys.PREF_VERSION] = CURRENT_PREF_VERSION
    }
  }

  suspend fun saveShakeToReset(enabled: Boolean) {
    context.loanDataStore.edit { prefs ->
      prefs[Keys.SHAKE_TO_RESET] = enabled
    }
  }

  suspend fun saveVolumeDuration(enabled: Boolean) {
    context.loanDataStore.edit { prefs ->
      prefs[Keys.VOLUME_DURATION] = enabled
    }
  }

  suspend fun resetLegacyAppearanceOnce() {
    context.loanDataStore.edit { prefs ->
      if ((prefs[Keys.PREF_VERSION] ?: 0) < CURRENT_PREF_VERSION) {
        prefs[Keys.COLOR_INDEX] = DEFAULT_COLOR_INDEX
        prefs[Keys.COLOR_INDEX_SCHEMA] = CURRENT_COLOR_SCHEMA
        prefs[Keys.IS_DARK_MODE] = false
        prefs[Keys.DESIGN_INDEX] = DEFAULT_DESIGN_INDEX
        prefs[Keys.DESIGN_INDEX_SCHEMA] = CURRENT_DESIGN_SCHEMA
        prefs[Keys.PREF_VERSION] = CURRENT_PREF_VERSION
      } else {
        if ((prefs[Keys.DESIGN_INDEX_SCHEMA] ?: 1) < CURRENT_DESIGN_SCHEMA) {
          val rawDesign = prefs[Keys.DESIGN_INDEX] ?: DEFAULT_DESIGN_INDEX
          prefs[Keys.DESIGN_INDEX] = migrateLegacyDesignIndex(rawDesign)
          prefs[Keys.DESIGN_INDEX_SCHEMA] = CURRENT_DESIGN_SCHEMA
        }
        if ((prefs[Keys.COLOR_INDEX_SCHEMA] ?: 1) < CURRENT_COLOR_SCHEMA) {
          val rawColor = prefs[Keys.COLOR_INDEX] ?: DEFAULT_COLOR_INDEX
          prefs[Keys.COLOR_INDEX] = migrateLegacyColorIndex(rawColor)
          prefs[Keys.COLOR_INDEX_SCHEMA] = CURRENT_COLOR_SCHEMA
        }
      }
    }
  }

  suspend fun restoreDefaults() {
    context.loanDataStore.edit { prefs ->
      prefs[Keys.FS_RATE] = LoanRates.Default.fs
      prefs[Keys.TRAINING_RATE] = LoanRates.Default.training
      prefs[Keys.COMMISSION_RATE] = LoanRates.Default.commission
      prefs[Keys.COLOR_INDEX] = DEFAULT_COLOR_INDEX
      prefs[Keys.COLOR_INDEX_SCHEMA] = CURRENT_COLOR_SCHEMA
      prefs[Keys.IS_DARK_MODE] = false
      prefs[Keys.DESIGN_INDEX] = DEFAULT_DESIGN_INDEX
      prefs[Keys.DESIGN_INDEX_SCHEMA] = CURRENT_DESIGN_SCHEMA
      prefs[Keys.PREF_VERSION] = CURRENT_PREF_VERSION
      prefs[Keys.SHAKE_TO_RESET] = true
      prefs[Keys.VOLUME_DURATION] = true
    }
  }

  private companion object {
    const val CURRENT_PREF_VERSION = 4
    const val CURRENT_DESIGN_SCHEMA = 2
    const val CURRENT_COLOR_SCHEMA = 2
  }
}
