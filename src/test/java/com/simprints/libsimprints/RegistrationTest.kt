package com.simprints.libsimprints

import android.os.Parcel
import androidx.core.os.bundleOf
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RegistrationTest {
    @Test
    fun `test registration parcelling`() {
        val expected = Registration("case-id")
        val actual = bundleOf("test" to expected).getParcelable<Registration>("test")

        assertEquals(expected, actual)
    }

    @Test
    fun `test registration with templates parcelling`() {
        val expected = Registration("case-id").apply {
            setTemplate(FingerIdentifier.LEFT_THUMB, byteArrayOf(1, 2, 3))
            setTemplate(FingerIdentifier.RIGHT_THUMB, byteArrayOf(4, 5))
        }

        assertEquals(expected, readRegistration { expected.writeToParcel(this, 0) })
    }

    @Test
    fun `skips templates with unknown finger`() {
        val actual = readRegistration {
            writeString("case-id")
            writeInt(2)
            writeTemplate(FingerIdentifier.entries.size, 3, byteArrayOf(1, 2, 3))
            writeTemplate(FingerIdentifier.LEFT_THUMB.ordinal, 2, byteArrayOf(4, 5))
        }

        val expected = Registration("case-id").apply { setTemplate(FingerIdentifier.LEFT_THUMB, byteArrayOf(4, 5)) }
        assertEquals(expected, actual)
    }

    @Test
    fun `ignores templates with invalid size`() {
        listOf(-1, 1, Int.MAX_VALUE).forEach { size ->
            val actual = readRegistration {
                writeString("case-id")
                writeInt(1)
                writeTemplate(FingerIdentifier.LEFT_THUMB.ordinal, size, byteArrayOf(1, 2, 3))
            }

            assertEquals(Registration("case-id"), actual)
        }
    }

    @Test(timeout = 5_000)
    fun `stops reading when template count exceeds the data`() {
        val actual = readRegistration {
            writeString("case-id")
            writeInt(Int.MAX_VALUE)
            writeTemplate(FingerIdentifier.LEFT_THUMB.ordinal, 2, byteArrayOf(1, 2))
        }

        val expected = Registration("case-id").apply { setTemplate(FingerIdentifier.LEFT_THUMB, byteArrayOf(1, 2)) }
        assertEquals(expected, actual)
    }

    private fun Parcel.writeTemplate(
        fingerOrdinal: Int,
        size: Int,
        template: ByteArray,
    ) {
        writeInt(fingerOrdinal)
        writeInt(size)
        writeByteArray(template)
    }

    private fun readRegistration(write: Parcel.() -> Unit): Registration? {
        val parcel = Parcel.obtain()
        try {
            parcel.write()
            parcel.setDataPosition(0)
            return Registration.CREATOR.createFromParcel(parcel)
        } finally {
            parcel.recycle()
        }
    }
}
