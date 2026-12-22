package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.BuildConfig
import com.example.model.LoanCalculator
import java.io.IOException
import java.security.MessageDigest
import java.security.SecureRandom
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.activationDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "lc_activation_prefs")

sealed interface ActivationStatus {
  data object Loading : ActivationStatus
  data object NeedsSetup : ActivationStatus
  data object Locked : ActivationStatus
  data object Unlocked : ActivationStatus
}

object ActivationVerifier {
  const val PLACEHOLDER_CODE = "LC_ACTIVATION_CODE_NOT_SET"
  private val secureRandom = SecureRandom()

  fun isConfiguredCode(code: String?): Boolean {
    val trimmed = code?.trim().orEmpty()
    return trimmed.isNotEmpty() && trimmed != PLACEHOLDER_CODE
  }

  fun normalizePasscode(input: String): String {
    return LoanCalculator.normalizeDigits(input.trim())
  }

  fun generateSaltHex(): String {
    val bytes = ByteArray(16)
    secureRandom.nextBytes(bytes)
    return bytes.toHexString()
  }

  fun hashWithSalt(passcode: String, saltHex: String): String {
    val normalized = normalizePasscode(passcode)
    val digest = MessageDigest.getInstance("SHA-256")
    val payload = "$saltHex:$normalized".toByteArray(Charsets.UTF_8)
    return digest.digest(payload).toHexString()
  }

  fun verifyWithConfiguredCode(input: String, configuredCode: String): Boolean {
    val normalizedInput = normalizePasscode(input)
    val normalizedConfigured = normalizePasscode(configuredCode)
    if (normalizedInput.isEmpty() || normalizedConfigured.isEmpty()) return false
    val digest = MessageDigest.getInstance("SHA-256")
    val inputHash = digest.digest(normalizedInput.toByteArray(Charsets.UTF_8))
    digest.reset()
    val expectedHash = digest.digest(normalizedConfigured.toByteArray(Charsets.UTF_8))
    return MessageDigest.isEqual(inputHash, expectedHash)
  }

  fun verifyWithSaltedHash(input: String, saltHex: String, expectedHashHex: String): Boolean {
    val normalizedInput = normalizePasscode(input)
    if (normalizedInput.isEmpty() || saltHex.isEmpty() || expectedHashHex.isEmpty()) return false
    val inputHash = hashWithSalt(normalizedInput, saltHex).toByteArray(Charsets.UTF_8)
    val expected = expectedHashHex.toByteArray(Charsets.UTF_8)
    return MessageDigest.isEqual(inputHash, expected)
  }

  private fun ByteArray.toHexString(): String {
    val sb = StringBuilder(size * 2)
    for (b in this) {
      val v = b.toInt() and 0xFF
      sb.append(HEX_CHARS[v ushr 4])
      sb.append(HEX_CHARS[v and 0x0F])
    }
    return sb.toString()
  }

  private const val HEX_CHARS = "0123456789abcdef"
}

class ActivationRepository(
  private val context: Context,
  private val configuredCodeProvider: () -> String = { BuildConfig.LC_ACTIVATION_CODE },
) {

  private object Keys {
    val IS_ACTIVATED = booleanPreferencesKey("is_activated")
    val ACTIVATED_SALT = stringPreferencesKey("activated_salt")
    val ACTIVATED_DIGEST = stringPreferencesKey("activated_digest")
    val CLAIMED_SALT = stringPreferencesKey("claimed_salt")
    val CLAIMED_DIGEST = stringPreferencesKey("claimed_digest")
  }

  val activationStatusFlow: Flow<ActivationStatus> =
    context.activationDataStore.data
      .catch { exception ->
        if (exception is IOException) {
          emit(emptyPreferences())
        } else {
          throw exception
        }
      }
      .map { prefs ->
        val configuredCode = configuredCodeProvider()
        val isActivated = prefs[Keys.IS_ACTIVATED] ?: false

        if (ActivationVerifier.isConfiguredCode(configuredCode)) {
          val salt = prefs[Keys.ACTIVATED_SALT].orEmpty()
          val storedDigest = prefs[Keys.ACTIVATED_DIGEST].orEmpty()
          val matchesConfigured =
            isActivated &&
              ActivationVerifier.verifyWithSaltedHash(configuredCode, salt, storedDigest)
          if (matchesConfigured) ActivationStatus.Unlocked else ActivationStatus.Locked
        } else {
          val claimedSalt = prefs[Keys.CLAIMED_SALT].orEmpty()
          val claimedDigest = prefs[Keys.CLAIMED_DIGEST].orEmpty()
          if (claimedSalt.isEmpty() || claimedDigest.isEmpty()) {
            ActivationStatus.NeedsSetup
          } else if (isActivated) {
            ActivationStatus.Unlocked
          } else {
            ActivationStatus.Locked
          }
        }
      }

  suspend fun verifyAndActivate(inputPasscode: String): Boolean {
    val configuredCode = configuredCodeProvider()
    if (ActivationVerifier.isConfiguredCode(configuredCode)) {
      if (!ActivationVerifier.verifyWithConfiguredCode(inputPasscode, configuredCode)) {
        return false
      }
      val salt = ActivationVerifier.generateSaltHex()
      val digest = ActivationVerifier.hashWithSalt(configuredCode, salt)
      context.activationDataStore.edit { prefs ->
        prefs[Keys.IS_ACTIVATED] = true
        prefs[Keys.ACTIVATED_SALT] = salt
        prefs[Keys.ACTIVATED_DIGEST] = digest
      }
      return true
    } else {
      var verified = false
      context.activationDataStore.edit { prefs ->
        val salt = prefs[Keys.CLAIMED_SALT].orEmpty()
        val digest = prefs[Keys.CLAIMED_DIGEST].orEmpty()
        if (ActivationVerifier.verifyWithSaltedHash(inputPasscode, salt, digest)) {
          prefs[Keys.IS_ACTIVATED] = true
          verified = true
        }
      }
      return verified
    }
  }

  suspend fun setupLocalPasscodeAndActivate(passcode: String): Boolean {
    val normalized = ActivationVerifier.normalizePasscode(passcode)
    if (normalized.isEmpty()) return false
    val salt = ActivationVerifier.generateSaltHex()
    val digest = ActivationVerifier.hashWithSalt(normalized, salt)
    context.activationDataStore.edit { prefs ->
      prefs[Keys.CLAIMED_SALT] = salt
      prefs[Keys.CLAIMED_DIGEST] = digest
      prefs[Keys.IS_ACTIVATED] = true
    }
    return true
  }
}
