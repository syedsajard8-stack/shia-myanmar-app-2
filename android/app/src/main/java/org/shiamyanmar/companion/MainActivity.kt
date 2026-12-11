package org.shiamyanmar.companion

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.shiamyanmar.companion.core.designsystem.ShiaMyanmarTheme
import org.shiamyanmar.companion.domain.model.UserPreferences
import org.shiamyanmar.companion.navigation.ShiaMyanmarNavHost

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as ShiaMyanmarApp).container

        setContent {
            val userPreferences by appContainer.userPreferencesRepository.preferencesFlow
                .collectAsStateWithLifecycle(initialValue = UserPreferences())

            ShiaMyanmarTheme(
                themeMode = userPreferences.themeMode,
                language = userPreferences.language
            ) {
                ShiaMyanmarNavHost(appContainer = appContainer)
            }
        }
    }
}
