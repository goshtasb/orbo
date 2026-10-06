package com.orbo

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Hilt root. Features and shared/ get their dependencies by constructor injection (S-02 §1 DIP). */
@HiltAndroidApp
class OrboApplication : Application()
