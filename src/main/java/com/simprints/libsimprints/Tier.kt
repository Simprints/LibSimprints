package com.simprints.libsimprints

@Deprecated("Replaced by contracts.data.ConfidenceBand")
enum class Tier {
    TIER_1,
    TIER_2,
    TIER_3,
    TIER_4,
    TIER_5,
    ;

    internal companion object {
        /**
         * Falls back to the lowest tier for unknown ordinals.
         */
        fun fromOrdinal(ordinal: Int): Tier = entries.getOrElse(ordinal) { TIER_5 }
    }
}
