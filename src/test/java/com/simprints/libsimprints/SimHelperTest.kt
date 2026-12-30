@file:Suppress("DEPRECATION")

package com.simprints.libsimprints

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SimHelperTest {
    @Test
    fun `all intents target Simprints ID`() {
        val helper = SimHelper("project-id", "user-id")

        listOf(
            helper.register("module-id"),
            helper.identify("module-id"),
            helper.verify("module-id", "guid"),
            helper.confirmIdentity("session-id", "guid"),
            helper.registerLastBiometrics("module-id", "session-id"),
        ).forEach { assertEquals("com.simprints.id", it.`package`) }
    }
}
