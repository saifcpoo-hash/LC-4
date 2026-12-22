package com.example

import com.example.data.ActivationVerifier
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActivationVerifierTest {

  @Test
  fun `placeholder and blank codes are not treated as configured`() {
    assertFalse(ActivationVerifier.isConfiguredCode(null))
    assertFalse(ActivationVerifier.isConfiguredCode(""))
    assertFalse(ActivationVerifier.isConfiguredCode("   "))
    assertFalse(ActivationVerifier.isConfiguredCode(ActivationVerifier.PLACEHOLDER_CODE))
    assertTrue(ActivationVerifier.isConfiguredCode("948201"))
  }

  @Test
  fun `configured code verification supports Arabic and Persian numerals`() {
    assertTrue(ActivationVerifier.verifyWithConfiguredCode("١٢٣٤٥٦", "123456"))
    assertTrue(ActivationVerifier.verifyWithConfiguredCode(" ۱۲۳۴۵۶ ", "123456"))
    assertFalse(ActivationVerifier.verifyWithConfiguredCode("123457", "123456"))
    assertFalse(ActivationVerifier.verifyWithConfiguredCode("", "123456"))
  }

  @Test
  fun `salted hash verifies matching passcode and rejects wrong passcode`() {
    val salt1 = ActivationVerifier.generateSaltHex()
    val salt2 = ActivationVerifier.generateSaltHex()
    assertNotEquals(salt1, salt2)

    val hash = ActivationVerifier.hashWithSalt("MySecret99", salt1)
    assertTrue(ActivationVerifier.verifyWithSaltedHash("MySecret99", salt1, hash))
    assertFalse(ActivationVerifier.verifyWithSaltedHash("WrongSecret", salt1, hash))
    assertFalse(ActivationVerifier.verifyWithSaltedHash("MySecret99", salt2, hash))
  }
}
