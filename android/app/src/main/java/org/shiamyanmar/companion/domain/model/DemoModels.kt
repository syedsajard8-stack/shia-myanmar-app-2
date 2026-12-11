package org.shiamyanmar.companion.domain.model

/**
 * Demonstration-only models for Phase 1 foundation shell.
 * Explicitly labeled as sample UI data and never presented as real astronomical or religious outputs.
 */
data class DemoPrayerItem(
    val id: String,
    val labelResKey: String,
    val sampleTime: String,
    val isNextSample: Boolean = false
)

data class DemoDashboardSnapshot(
    val sampleGregorianDate: String,
    val sampleHijriDate: String,
    val sampleLocation: String,
    val nextPrayerNameKey: String,
    val nextPrayerSampleTime: String,
    val nextPrayerSampleCountdown: String,
    val prayers: List<DemoPrayerItem>,
    val isDemonstrationOnly: Boolean = true
)
