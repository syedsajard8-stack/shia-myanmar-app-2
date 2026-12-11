package org.shiamyanmar.companion.data.repository

import org.shiamyanmar.companion.domain.model.DemoDashboardSnapshot
import org.shiamyanmar.companion.domain.model.DemoPrayerItem

/**
 * Phase 1 demonstration repository.
 * Provides clearly labeled placeholder schedule structure so UI layout and localization
 * can be verified without fabricating real astronomical or religious outputs.
 */
class DemoFoundationRepository {
    fun getDemoDashboardSnapshot(): DemoDashboardSnapshot {
        return DemoDashboardSnapshot(
            sampleGregorianDate = "Sample Gregorian Date",
            sampleHijriDate = "Sample Hijri Date (Pending Engine)",
            sampleLocation = "Yangon, Myanmar (Sample)",
            nextPrayerNameKey = "maghrib",
            nextPrayerSampleTime = "--:--",
            nextPrayerSampleCountdown = "--:--:--",
            prayers = listOf(
                DemoPrayerItem(id = "fajr", labelResKey = "fajr", sampleTime = "--:--"),
                DemoPrayerItem(id = "sunrise", labelResKey = "sunrise", sampleTime = "--:--"),
                DemoPrayerItem(id = "dhuhr", labelResKey = "dhuhr", sampleTime = "--:--"),
                DemoPrayerItem(id = "asr", labelResKey = "asr", sampleTime = "--:--"),
                DemoPrayerItem(id = "maghrib", labelResKey = "maghrib", sampleTime = "--:--", isNextSample = true),
                DemoPrayerItem(id = "isha", labelResKey = "isha", sampleTime = "--:--")
            ),
            isDemonstrationOnly = true
        )
    }
}
