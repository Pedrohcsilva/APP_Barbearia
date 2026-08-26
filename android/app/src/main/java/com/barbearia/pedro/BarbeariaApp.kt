package com.barbearia.pedro

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class annotated with @HiltAndroidApp to enable
 * Hilt dependency injection across the entire application.
 */
@HiltAndroidApp
class BarbeariaApp : Application()
