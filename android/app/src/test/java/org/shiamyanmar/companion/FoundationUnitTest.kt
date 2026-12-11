package org.shiamyanmar.companion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.shiamyanmar.companion.core.localization.AppLanguage
import org.shiamyanmar.companion.data.repository.DemoFoundationRepository
import org.shiamyanmar.companion.domain.model.AppThemeMode

class FoundationUnitTest {

    @Test
    fun appLanguage_mapsCodesAndRtlCorrectly() {
        assertEquals(AppLanguage.BURMESE, AppLanguage.fromCode("my"))
        assertEquals(AppLanguage.ARABIC, AppLanguage.fromCode("ar"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("unknown"))
        assertTrue(AppLanguage.ARABIC.isRtl)
    }

    @Test
    fun appThemeMode_mapsStorageKeysCorrectly() {
        assertEquals(AppThemeMode.DARK, AppThemeMode.fromKey("dark"))
        assertEquals(AppThemeMode.SYSTEM, AppThemeMode.fromKey("system"))
        assertEquals(AppThemeMode.LIGHT, AppThemeMode.fromKey("invalid"))
    }

    @Test
    fun demoFoundationRepository_marksSampleDataExplicitly() {
        val snapshot = DemoFoundationRepository().getDemoDashboardSnapshot()
        assertTrue(snapshot.isDemonstrationOnly)
        assertEquals(6, snapshot.prayers.size)
    }
}
