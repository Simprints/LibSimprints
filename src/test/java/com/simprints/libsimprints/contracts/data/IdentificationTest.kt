package com.simprints.libsimprints.contracts.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.simprints.libsimprints.contracts.data.Identification.Companion.toJson
import junit.framework.TestCase.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IdentificationTest {
    @Test
    fun `test enrolment parcelling`() {
        val expected = listOf(
            Identification("case1", 99f, ConfidenceBand.HIGH),
            Identification("case2", 70f, ConfidenceBand.MEDIUM),
            Identification("case3", 50f, ConfidenceBand.LOW),
            Identification("case4", 30f, ConfidenceBand.NONE),
            Identification("case5", 30f, ConfidenceBand.HIGH, isLinkedToCredential = true),
            Identification("case6", 30f, ConfidenceBand.LOW, isLinkedToCredential = false, isCredentialVerified = true),
        )
        val actual = Identification.fromJson(expected.toJson())

        assertEquals(expected, actual)
    }

    @Test
    fun `unknown confidence band falls back to none and keeps other results`() {
        val actual = Identification.fromJson(
            """[
                {"guid":"case1","confidence":99,"confidenceBand":"UNKNOWN"},
                {"guid":"case2","confidence":70,"confidenceBand":"MEDIUM"}
            ]""",
        )

        assertEquals(
            listOf(
                Identification("case1", 99f, ConfidenceBand.NONE),
                Identification("case2", 70f, ConfidenceBand.MEDIUM),
            ),
            actual,
        )
    }
}
