package com.orbo

import android.app.Application
import com.orbo.shared.profile.ProfileRepository
import com.orbo.shared.profile.ProfileSeeder
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Hilt root. Features and shared/ get their dependencies by constructor injection (S-02 §1 DIP). */
@HiltAndroidApp
class OrboApplication : Application() {
    @Inject lateinit var profiles: ProfileRepository
    @Inject lateinit var seeder: ProfileSeeder

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch { seeder.seedIfEmpty(profiles) }
    }
}
