package com.humdam.app

import com.humdam.app.data.FontSizeTier
import com.humdam.app.data.UserPrefs
import com.humdam.app.util.PinSecurityHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PinSecurityHelperTest {

    @Test
    fun saltedPinHash_verifiesCorrectPinAndRejectsWrongPin() {
        val hashed = PinSecurityHelper.hashSecret("4821")
        assertTrue(PinSecurityHelper.verifySecret("4821", hashed.hash, hashed.salt))
        assertFalse(PinSecurityHelper.verifySecret("1234", hashed.hash, hashed.salt))
        assertFalse(PinSecurityHelper.verifySecret("", hashed.hash, hashed.salt))
    }

    @Test
    fun distinctSaltsProduceDifferentHashesForSamePin() {
        val first = PinSecurityHelper.hashSecret("9090")
        val second = PinSecurityHelper.hashSecret("9090")
        assertNotEquals(first.salt, second.salt)
        assertNotEquals(first.hash, second.hash)
        assertTrue(PinSecurityHelper.verifySecret("9090", first.hash, first.salt))
        assertTrue(PinSecurityHelper.verifySecret("9090", second.hash, second.salt))
    }

    @Test
    fun generateRecoveryKey_followsEightCharHumanFriendlyFormat() {
        val key = PinSecurityHelper.generateRecoveryKey()
        assertTrue(key.matches(Regex("^[23456789ABCDEFGHJKMNPQRSTUVWXYZ]{4}-[23456789ABCDEFGHJKMNPQRSTUVWXYZ]{4}$")))
        val normalized = PinSecurityHelper.normalizeRecoveryKey(" $key ")
        assertEquals(8, normalized.length)
        assertFalse(normalized.contains("-"))
    }

    @Test
    fun userPrefs_hashesPinClearsPlaintextAndSupportsRecovery() {
        val base = UserPrefs()
            .withHashedPin("7319", enable = true)
            .withRecoveryQuestion("Favorite tea?", "  Cardamom  Chai ")
        val recoveryKey = PinSecurityHelper.generateRecoveryKey()
        val withRecovery = base.withRecoveryKeyHash(recoveryKey)

        assertTrue(withRecovery.isPinLockActive())
        assertEquals("", withRecovery.pinCode)
        assertTrue(withRecovery.verifyPin("7319"))
        assertFalse(withRecovery.verifyPin("0000"))

        assertTrue(withRecovery.hasRecoveryConfigured())
        assertTrue(withRecovery.verifyRecoveryAnswer("cardamom chai"))
        assertFalse(withRecovery.verifyRecoveryAnswer("coffee"))

        assertTrue(withRecovery.verifyRecoveryKey(recoveryKey.lowercase().replace("-", " ")))
        assertFalse(withRecovery.verifyRecoveryKey("AAAA-BBBB"))
    }

    @Test
    fun legacyPlaintextPin_verifiesDuringPreMigrationWindow() {
        val legacyPrefs = UserPrefs(pinEnabled = true, pinCode = "2580")
        assertTrue(legacyPrefs.isPinLockActive())
        assertTrue(legacyPrefs.verifyPin("2580"))
        assertFalse(legacyPrefs.verifyPin("1111"))
    }

    @Test
    fun fontSizeTier_selectsNearestAccessibleTier() {
        assertEquals(FontSizeTier.SMALL, FontSizeTier.fromScale(0.88f))
        assertEquals(FontSizeTier.STANDARD, FontSizeTier.fromScale(1.0f))
        assertEquals(FontSizeTier.LARGE, FontSizeTier.fromScale(1.15f))
        assertEquals(FontSizeTier.EXTRA_LARGE, FontSizeTier.fromScale(1.32f))
    }
}
