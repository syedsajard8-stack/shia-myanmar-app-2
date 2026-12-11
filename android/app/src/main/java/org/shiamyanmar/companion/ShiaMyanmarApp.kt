package org.shiamyanmar.companion

import android.app.Application
import org.shiamyanmar.companion.data.local.ShiaMyanmarDatabase
import org.shiamyanmar.companion.data.preferences.UserPreferencesRepository
import org.shiamyanmar.companion.data.repository.DemoFoundationRepository

class AppContainer(application: Application) {
    val database: ShiaMyanmarDatabase by lazy {
        ShiaMyanmarDatabase.getInstance(application)
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(application)
    }

    val demoFoundationRepository: DemoFoundationRepository by lazy {
        DemoFoundationRepository()
    }
}

class ShiaMyanmarApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
