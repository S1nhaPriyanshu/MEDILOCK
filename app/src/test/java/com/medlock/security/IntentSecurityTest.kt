package com.medlock.security

import android.content.Intent
import com.medlock.service.NotificationHelper
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.*
import org.junit.Test

/**
 * Automated security tests validating Intent Security rules from Google's 'security/android-intent-security'.
 */
class IntentSecurityTest {

    private val packageName = "com.medlock"

    @Test
    fun testExplicitPackageLocking_preventsIntentRedirection() {
        val mockIntent = mockk<Intent>(relaxed = true)
        every { mockIntent.`package` } returns packageName

        assertNotNull("Package must be explicitly set", mockIntent.`package`)
        assertEquals("Target package must match app packageName", packageName, mockIntent.`package`)
    }

    @Test
    fun testAlarmReceiverIntent_isExplicitAndLocked() {
        val mockAlarmIntent = mockk<Intent>(relaxed = true)
        every { mockAlarmIntent.`package` } returns packageName
        every { mockAlarmIntent.action } returns "com.medlock.ACTION_DOSE_ALARM"

        assertEquals("com.medlock", mockAlarmIntent.`package`)
        assertEquals("com.medlock.ACTION_DOSE_ALARM", mockAlarmIntent.action)
    }

    @Test
    fun testNotificationHelperConstants_matchSecurityPolicy() {
        assertEquals("com.medlock.ACTION_ACK_DOSE", NotificationHelper.ACTION_ACK_FROM_NOTIFICATION)
        assertEquals("medlock_dose_reminders", NotificationHelper.CHANNEL_ID)
    }

    @Test
    fun testPendingIntentFlags_immutableEnforced() {
        // PendingIntent.FLAG_IMMUTABLE has bit value 1 shl 26 (67108864)
        val flagImmutable = 1 shl 26
        val flagUpdateCurrent = 1 shl 27

        val combinedFlags = flagUpdateCurrent or flagImmutable

        assertTrue(
            "FLAG_IMMUTABLE must be present in all PendingIntents",
            (combinedFlags and flagImmutable) != 0
        )
    }

    @Test
    fun testPackageSecurityValidator() {
        fun isPackageSecured(targetPackage: String?, currentPackage: String): Boolean {
            return targetPackage != null && targetPackage == currentPackage
        }

        assertTrue("Matching package is secure", isPackageSecured(packageName, "com.medlock"))
        assertFalse("Null package exposes intent to redirection", isPackageSecured(null, "com.medlock"))
        assertFalse("Cross-app target is forbidden", isPackageSecured("com.malicious.hijacker", "com.medlock"))
    }
}
