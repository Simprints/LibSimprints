package com.simprints.libsimprints

import android.os.Parcel
import androidx.core.os.bundleOf
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IdentificationTest {
    @Test
    fun `test identification parcelling`() {
        val expected = Identification("case-id", 99, Tier.TIER_1)
        val actual = bundleOf("test" to expected).getParcelable<Identification>("test")

        assertEquals(expected, actual)
    }

    @Test
    fun `test verification confidence`() {
        val identification = Identification("case-id", 42, Tier.TIER_2)

        assertEquals(42.0f, identification.getConfidence())
    }

    @Test
    fun `test sorting`() {
        val topId = Identification("top-id", 99, Tier.TIER_1)
        val midId1 = Identification("first-mid-id", 51, Tier.TIER_3)
        val midId2 = Identification("second-mid-id", 51, Tier.TIER_3)
        val lowId = Identification("low-id", 2, Tier.TIER_5)

        val descendingOrder = listOf(topId, midId1, midId2, lowId)
        val sortedList = listOf(midId1, lowId, topId, midId2).sorted()

        for (i in descendingOrder.indices) {
            assertEquals(descendingOrder[i], sortedList[i])
        }
    }

    @Test
    fun `unknown tier ordinal falls back to the lowest tier`() {
        listOf(-1, Tier.entries.size).forEach { ordinal ->
            val parcel = Parcel.obtain()
            parcel.writeString("case-id")
            parcel.writeInt(99)
            parcel.writeInt(ordinal)
            parcel.setDataPosition(0)

            assertEquals(Identification("case-id", 99, Tier.TIER_5), Identification.CREATOR.createFromParcel(parcel))
            parcel.recycle()
        }
    }
}
